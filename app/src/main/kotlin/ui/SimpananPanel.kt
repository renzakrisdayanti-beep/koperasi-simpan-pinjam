package ui

import dao.SimpananDAO
import dao.AnggotaDAO
import model.Simpanan
import java.awt.*
import java.text.NumberFormat
import java.util.Locale
import javax.swing.*
import javax.swing.table.DefaultTableModel

class SimpananPanel : JPanel() {
    private val dao = SimpananDAO()
    private val anggotaDAO = AnggotaDAO()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val tableModel = DefaultTableModel(
        arrayOf("ID", "Nama Anggota", "Jenis Simpanan", "Jumlah", "Tanggal", "Keterangan"),
        0
    )
    private val table = JTable(tableModel)

    private val cmbAnggota = JComboBox<String>()
    private val cmbJenis = JComboBox(arrayOf("Simpanan Pokok", "Simpanan Wajib", "Simpanan Sukarela"))
    private val txtJumlah = JTextField(15)
    private val txtKeterangan = JTextField(15)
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
    }

    private fun createFormPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        panel.border = BorderFactory.createTitledBorder("Form Simpanan")
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(5, 5, 5, 5)
        }

        addFormField(panel, gbc, 0, "Anggota:", cmbAnggota)
        addFormField(panel, gbc, 1, "Jenis Simpanan:", cmbJenis)
        addFormField(panel, gbc, 2, "Jumlah:", txtJumlah)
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
        panel.border = BorderFactory.createTitledBorder("Data Simpanan")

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

    private fun tambahData() {
        if (!validateInput()) return

        val selectedAnggota = cmbAnggota.selectedItem as String
        val idAnggota = anggotaMap[selectedAnggota] ?: return

        val simpanan = Simpanan(
            idAnggota = idAnggota,
            jenisSimpanan = cmbJenis.selectedItem as String,
            jumlah = txtJumlah.text.toDouble(),
            keterangan = txtKeterangan.text
        )

        if (dao.insert(simpanan)) {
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
        if (cmbAnggota.itemCount > 0) cmbAnggota.selectedIndex = 0
        cmbJenis.selectedIndex = 0
        txtJumlah.text = ""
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
        dao.getAll(keyword).forEach { s ->
            tableModel.addRow(arrayOf(
                s.idSimpanan,
                s.namaAnggota,
                s.jenisSimpanan,
                currencyFormat.format(s.jumlah),
                s.tanggalSimpan,
                s.keterangan
            ))
        }
    }

    private fun validateInput(): Boolean {
        if (cmbAnggota.selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Pilih anggota")
            return false
        }
        try {
            if (txtJumlah.text.toDouble() <= 0) throw Exception()
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(this, "Jumlah tidak valid")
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
