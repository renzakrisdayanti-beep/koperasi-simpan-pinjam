package ui

import dao.PinjamanDAO
import dao.AnggotaDAO
import model.Pinjaman
import java.awt.*
import java.text.NumberFormat
import java.util.Locale
import javax.swing.*
import javax.swing.table.DefaultTableModel

class PinjamanPanel : JPanel() {
    private val dao = PinjamanDAO()
    private val anggotaDAO = AnggotaDAO()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val tableModel = DefaultTableModel(
        arrayOf("ID", "Nama Anggota", "Jumlah Pinjaman", "Bunga %", "Tenor (Bln)",
            "Total Pinjaman", "Angsuran/Bln", "Tanggal", "Status"),
        0
    )

    private var pinjamanChangeListener: (() -> Unit)? = null

    fun setPinjamanChangeListener(listener: () -> Unit) {
        pinjamanChangeListener = listener
    }

    private val table = JTable(tableModel)

    private val cmbAnggota = JComboBox<String>()
    private val txtJumlah = JTextField(15)
    private val txtBunga = JTextField(15)
    private val txtTenor = JTextField(15)
    private val lblTotalPinjaman = JLabel("Rp 0")
    private val lblAngsuran = JLabel("Rp 0")
    private val txtSearch = JTextField(20)

    private var selectedId: Int? = null
    private val anggotaMap = mutableMapOf<String, Int>()

    init {
        layout = BorderLayout(10, 10)
        border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        add(createFormPanel(), BorderLayout.NORTH)
        add(createTablePanel(), BorderLayout.CENTER)

        loadAnggota()
        loadData()

        // Auto calculate
        val calculateListener = {
            calculatePinjaman()
        }
        txtJumlah.addActionListener { calculateListener() }
        txtBunga.addActionListener { calculateListener() }
        txtTenor.addActionListener { calculateListener() }
    }

    private fun createFormPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        panel.border = BorderFactory.createTitledBorder("Form Pinjaman")
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(5, 5, 5, 5)
        }

        addFormField(panel, gbc, 0, "Anggota:", cmbAnggota)
        addFormField(panel, gbc, 1, "Jumlah Pinjaman:", txtJumlah)
        addFormField(panel, gbc, 2, "Bunga (%):", txtBunga)
        addFormField(panel, gbc, 3, "Tenor (Bulan):", txtTenor)

        gbc.gridx = 0
        gbc.gridy = 4
        gbc.gridwidth = 1
        panel.add(JLabel("Total Pinjaman:"), gbc)
        gbc.gridx = 1
        lblTotalPinjaman.font = Font("Arial", Font.BOLD, 14)
        panel.add(lblTotalPinjaman, gbc)

        gbc.gridx = 0
        gbc.gridy = 5
        panel.add(JLabel("Angsuran/Bulan:"), gbc)
        gbc.gridx = 1
        lblAngsuran.font = Font("Arial", Font.BOLD, 14)
        panel.add(lblAngsuran, gbc)

        gbc.gridx = 0
        gbc.gridy = 6
        gbc.gridwidth = 2
        panel.add(createButtonPanel(), gbc)

        return panel
    }

    private fun addFormField(panel: JPanel, gbc: GridBagConstraints, row: Int, label: String, field: JComponent) {
        gbc.gridx = 0
        gbc.gridy = row
        gbc.gridwidth = 1
        gbc.weightx = 0.0
        panel.add(JLabel(label), gbc)

        gbc.gridx = 1
        gbc.weightx = 1.0
        panel.add(field, gbc)
    }

    private fun createButtonPanel(): JPanel {
        val panel = JPanel(FlowLayout(FlowLayout.LEFT))

        panel.add(JButton("Tambah").apply { addActionListener { tambahData() } })
        panel.add(JButton("Hapus").apply { addActionListener { hapusData() } })
        panel.add(JButton("Reset").apply { addActionListener { resetForm() } })
        panel.add(JButton("Hitung").apply { addActionListener { calculatePinjaman() } })

        return panel
    }

    private fun createTablePanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))
        panel.border = BorderFactory.createTitledBorder("Data Pinjaman")

        val searchPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        searchPanel.add(JLabel("Cari:"))
        searchPanel.add(txtSearch)
        searchPanel.add(JButton("Filter").apply {
            addActionListener { loadData(txtSearch.text) }
        })
        panel.add(searchPanel, BorderLayout.NORTH)

        table.selectionModel.addListSelectionListener {
            if (!it.valueIsAdjusting && table.selectedRow >= 0) {
                selectRow()
            }
        }
        panel.add(JScrollPane(table), BorderLayout.CENTER)

        return panel
    }

    private fun loadAnggota() {
        cmbAnggota.removeAllItems()
        anggotaMap.clear()
        anggotaDAO.getAll().forEach { anggota ->
            val display = "${anggota.noAnggota} - ${anggota.nama}"
            cmbAnggota.addItem(display)
            anggotaMap[display] = anggota.idAnggota
        }
    }

    private fun calculatePinjaman() {
        try {
            val jumlah = txtJumlah.text.toDoubleOrNull() ?: 0.0
            val bunga = txtBunga.text.toDoubleOrNull() ?: 0.0
            val tenor = txtTenor.text.toIntOrNull() ?: 0

            if (jumlah > 0 && tenor > 0) {
                val (total, angsuran) = Pinjaman.hitung(jumlah, bunga, tenor)
                lblTotalPinjaman.text = currencyFormat.format(total)
                lblAngsuran.text = currencyFormat.format(angsuran)
            }
        } catch (e: Exception) {
            lblTotalPinjaman.text = "Rp 0"
            lblAngsuran.text = "Rp 0"
        }
    }

    private fun tambahData() {
        if (!validateInput()) return

        val selectedAnggota = cmbAnggota.selectedItem as String
        val idAnggota = anggotaMap[selectedAnggota] ?: return

        val jumlah = txtJumlah.text.toDouble()
        val bunga = txtBunga.text.toDouble()
        val tenor = txtTenor.text.toInt()
        val (total, angsuran) = Pinjaman.hitung(jumlah, bunga, tenor)

        val pinjaman = Pinjaman(
            idAnggota = idAnggota,
            jumlahPinjaman = jumlah,
            bungaPersen = bunga,
            tenorBulan = tenor,
            totalPinjaman = total,
            angsuranPerBulan = angsuran
        )

        if (dao.insert(pinjaman)) {
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan")
            resetForm()
            loadData()
            pinjamanChangeListener?.invoke()
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan data", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus")
            return
        }

        val confirm = JOptionPane.showConfirmDialog(this, "Yakin akan menghapus data ini?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION)

        if (confirm == JOptionPane.YES_OPTION && dao.delete(selectedId!!)) {
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus")
            resetForm()
            loadData()
            pinjamanChangeListener?.invoke()
        }
    }

    private fun resetForm() {
        if (cmbAnggota.itemCount > 0) cmbAnggota.selectedIndex = 0
        txtJumlah.text = ""
        txtBunga.text = ""
        txtTenor.text = ""
        lblTotalPinjaman.text = "Rp 0"
        lblAngsuran.text = "Rp 0"
        selectedId = null
        table.clearSelection()
    }

    private fun selectRow() {
        val row = table.selectedRow
        if (row >= 0) {
            selectedId = tableModel.getValueAt(row, 0) as Int
        }
    }

    private fun loadData(keyword: String = "") {
        tableModel.rowCount = 0
        dao.getAll(keyword).forEach { p ->
            tableModel.addRow(arrayOf(
                p.idPinjaman,
                p.namaAnggota,
                currencyFormat.format(p.jumlahPinjaman),
                "${p.bungaPersen}%",
                p.tenorBulan,
                currencyFormat.format(p.totalPinjaman),
                currencyFormat.format(p.angsuranPerBulan),
                p.tanggalPinjam,
                p.status
            ))
        }
    }

    private fun validateInput(): Boolean {
        if (cmbAnggota.selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Pilih anggota")
            return false
        }
        try {
            val jumlah = txtJumlah.text.toDouble()
            val tenor = txtTenor.text.toInt()
            if (jumlah <= 0 || tenor <= 0) throw Exception()
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(this, "Input tidak valid")
            return false
        }
        return true
    }
    override fun addNotify() {
        super.addNotify()
        loadAnggota()
    }

    fun reloadAnggota() {
        loadAnggota()
    }
}