package ui

import dao.AngsuranDAO
import dao.PinjamanDAO
import model.Angsuran
import java.awt.*
import java.text.NumberFormat
import java.util.Locale
import javax.swing.*
import javax.swing.table.DefaultTableModel

class AngsuranPanel : JPanel() {
    private val dao = AngsuranDAO()
    private val pinjamanDAO = PinjamanDAO()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val tableModel = DefaultTableModel(
        arrayOf("ID", "Nama Anggota", "ID Pinjaman", "Angsuran Ke", "Jumlah Bayar", "Tanggal", "Keterangan"),
        0
    )
    private val table = JTable(tableModel)

    private val cmbPinjaman = JComboBox<String>()
    private val txtAngsuranKe = JTextField(15)
    private val txtJumlahBayar = JTextField(15)
    private val txtKeterangan = JTextField(15)
    private val txtSearch = JTextField(20)

    private var selectedId: Int? = null
    private val pinjamanMap = mutableMapOf<String, Int>()

    init {
        layout = BorderLayout(10, 10)
        border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        add(createFormPanel(), BorderLayout.NORTH)
        add(createTablePanel(), BorderLayout.CENTER)

        loadPinjaman()
        loadData()
    }

    private fun createFormPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        panel.border = BorderFactory.createTitledBorder("Form Angsuran")
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(5, 5, 5, 5)
        }

        addFormField(panel, gbc, 0, "Pinjaman:", cmbPinjaman)
        addFormField(panel, gbc, 1, "Angsuran Ke:", txtAngsuranKe)
        addFormField(panel, gbc, 2, "Jumlah Bayar:", txtJumlahBayar)
        addFormField(panel, gbc, 3, "Keterangan:", txtKeterangan)

        gbc.gridx = 0
        gbc.gridy = 4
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
        return panel
    }

    private fun createTablePanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))
        panel.border = BorderFactory.createTitledBorder("Data Angsuran")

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

    private fun loadPinjaman() {
        cmbPinjaman.removeAllItems()
        pinjamanMap.clear()
        pinjamanDAO.getAll().filter { it.status == "Aktif" }.forEach { pinjaman ->
            val display = "ID ${pinjaman.idPinjaman} - ${pinjaman.namaAnggota}"
            cmbPinjaman.addItem(display)
            pinjamanMap[display] = pinjaman.idPinjaman
        }
    }

    private fun tambahData() {
        if (!validateInput()) return

        val selectedPinjaman = cmbPinjaman.selectedItem as String
        val idPinjaman = pinjamanMap[selectedPinjaman] ?: return

        val angsuran = Angsuran(
            idPinjaman = idPinjaman,
            angsuranKe = txtAngsuranKe.text.toInt(),
            jumlahBayar = txtJumlahBayar.text.toDouble(),
            keterangan = txtKeterangan.text
        )

        if (dao.insert(angsuran)) {
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan")
            resetForm()
            loadData()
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
        }
    }

    private fun resetForm() {
        if (cmbPinjaman.itemCount > 0) cmbPinjaman.selectedIndex = 0
        txtAngsuranKe.text = ""
        txtJumlahBayar.text = ""
        txtKeterangan.text = ""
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
        dao.getAll(keyword).forEach { a ->
            tableModel.addRow(arrayOf(
                a.idAngsuran,
                a.namaAnggota,
                a.idPinjaman,
                a.angsuranKe,
                currencyFormat.format(a.jumlahBayar),
                a.tanggalBayar,
                a.keterangan
            ))
        }
    }

    private fun validateInput(): Boolean {
        if (cmbPinjaman.selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Pilih pinjaman")
            return false
        }
        try {
            if (txtAngsuranKe.text.toInt() <= 0 || txtJumlahBayar.text.toDouble() <= 0) {
                throw Exception()
            }
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(this, "Input tidak valid")
            return false
        }
        return true
    }

    override fun addNotify() {
        super.addNotify()
        loadPinjaman()
    }

    fun reloadPinjaman() {
        loadPinjaman()
    }
}