package ui

import dao.AnggotaDAO
import model.Anggota
import java.awt.*
import java.text.NumberFormat
import java.util.Locale
import javax.swing.*
import javax.swing.table.DefaultTableModel

class AnggotaPanel : JPanel() {
    private val dao = AnggotaDAO()
    private val tableModel = DefaultTableModel(
        arrayOf("ID", "No Anggota", "Nama", "Alamat", "Telepon", "Tanggal Daftar"),
        0
    )
    private var anggotaChangeListener: (() -> Unit)? = null

    fun setAnggotaChangeListener(listener: () -> Unit) {
        anggotaChangeListener = listener
    }

    private val table = JTable(tableModel)

    private val txtNoAnggota = JTextField(20)
    private val txtNama = JTextField(20)
    private val txtAlamat = JTextField(20)
    private val txtTelepon = JTextField(20)
    private val txtSearch = JTextField(20)

    private var selectedId: Int? = null

    init {
        layout = BorderLayout(10, 10)
        border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        add(createFormPanel(), BorderLayout.NORTH)
        add(createTablePanel(), BorderLayout.CENTER)

        loadData()
    }

    private fun createFormPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        panel.border = BorderFactory.createTitledBorder("Form Anggota")
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(5, 5, 5, 5)
        }

        // Form fields
        addFormField(panel, gbc, 0, "No Anggota:", txtNoAnggota)
        addFormField(panel, gbc, 1, "Nama:", txtNama)
        addFormField(panel, gbc, 2, "Alamat:", txtAlamat)
        addFormField(panel, gbc, 3, "Telepon:", txtTelepon)

        // Buttons
        gbc.gridx = 0
        gbc.gridy = 4
        gbc.gridwidth = 2
        panel.add(createButtonPanel(), gbc)

        return panel
    }

    private fun addFormField(panel: JPanel, gbc: GridBagConstraints, row: Int, label: String, field: JTextField) {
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

        val btnTambah = JButton("Tambah").apply {
            addActionListener { tambahData() }
        }
        val btnUbah = JButton("Ubah").apply {
            addActionListener { ubahData() }
        }
        val btnHapus = JButton("Hapus").apply {
            addActionListener { hapusData() }
        }
        val btnReset = JButton("Reset").apply {
            addActionListener { resetForm() }
        }

        panel.add(btnTambah)
        panel.add(btnUbah)
        panel.add(btnHapus)
        panel.add(btnReset)

        return panel
    }

    private fun createTablePanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))
        panel.border = BorderFactory.createTitledBorder("Data Anggota")

        // Search panel
        val searchPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        searchPanel.add(JLabel("Cari:"))
        searchPanel.add(txtSearch)
        val btnSearch = JButton("Filter").apply {
            addActionListener { loadData(txtSearch.text) }
        }
        searchPanel.add(btnSearch)
        panel.add(searchPanel, BorderLayout.NORTH)

        // Table
        table.selectionModel.addListSelectionListener {
            if (!it.valueIsAdjusting && table.selectedRow >= 0) {
                selectRow()
            }
        }
        panel.add(JScrollPane(table), BorderLayout.CENTER)

        return panel
    }

    private fun tambahData() {
        if (!validateInput()) return

        val anggota = Anggota(
            noAnggota = txtNoAnggota.text,
            nama = txtNama.text,
            alamat = txtAlamat.text,
            telepon = txtTelepon.text
        )

        if (dao.insert(anggota)) {
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan")
            resetForm()
            loadData()
            anggotaChangeListener?.invoke()
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan data", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah")
            return
        }
        if (!validateInput()) return

        val anggota = Anggota(
            idAnggota = selectedId!!,
            noAnggota = txtNoAnggota.text,
            nama = txtNama.text,
            alamat = txtAlamat.text,
            telepon = txtTelepon.text
        )

        if (dao.update(anggota)) {
            JOptionPane.showMessageDialog(this, "Data berhasil diubah")
            resetForm()
            loadData()
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus")
            return
        }

        val confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin akan menghapus data ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        )

        if (confirm == JOptionPane.YES_OPTION && dao.delete(selectedId!!)) {
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus")
            resetForm()
            loadData()
            anggotaChangeListener?.invoke()
        }
    }

    private fun resetForm() {
        txtNoAnggota.text = ""
        txtNama.text = ""
        txtAlamat.text = ""
        txtTelepon.text = ""
        selectedId = null
        table.clearSelection()
    }

    private fun selectRow() {
        val row = table.selectedRow
        if (row >= 0) {
            selectedId = tableModel.getValueAt(row, 0) as Int
            txtNoAnggota.text = tableModel.getValueAt(row, 1) as String
            txtNama.text = tableModel.getValueAt(row, 2) as String
            txtAlamat.text = tableModel.getValueAt(row, 3) as String
            txtTelepon.text = tableModel.getValueAt(row, 4) as String
        }
    }

    private fun loadData(keyword: String = "") {
        tableModel.rowCount = 0
        dao.getAll(keyword).forEach { anggota ->
            tableModel.addRow(arrayOf(
                anggota.idAnggota,
                anggota.noAnggota,
                anggota.nama,
                anggota.alamat,
                anggota.telepon,
                anggota.tanggalDaftar
            ))
        }
    }

    private fun validateInput(): Boolean {
        if (txtNoAnggota.text.isEmpty() || txtNama.text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No Anggota dan Nama harus diisi")
            return false
        }
        return true
    }
}