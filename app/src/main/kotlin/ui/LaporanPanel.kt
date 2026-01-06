package ui

import dao.PinjamanDAO
import java.awt.*
import java.text.NumberFormat
import java.util.Locale
import javax.swing.*
import javax.swing.table.DefaultTableModel

class LaporanPanel : JPanel() {
    private val dao = PinjamanDAO()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    private val tableModel = DefaultTableModel(
        arrayOf("ID Pinjaman", "Nama Anggota", "Total Pinjaman", "Total Dibayar",
            "Sisa Tunggakan", "Angsuran Dibayar", "Angsuran Tersisa"),
        0
    )
    private val table = JTable(tableModel)

    init {
        layout = BorderLayout(10, 10)
        border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val titlePanel = JPanel(FlowLayout(FlowLayout.LEFT))
        titlePanel.add(JLabel("Laporan Tunggakan Pinjaman").apply {
            font = Font("Arial", Font.BOLD, 16)
        })
        titlePanel.add(JButton("Refresh").apply {
            addActionListener { loadData() }
        })
        add(titlePanel, BorderLayout.NORTH)

        table.autoResizeMode = JTable.AUTO_RESIZE_OFF
        table.columnModel.getColumn(0).preferredWidth = 100
        table.columnModel.getColumn(1).preferredWidth = 200
        table.columnModel.getColumn(2).preferredWidth = 120
        table.columnModel.getColumn(3).preferredWidth = 120
        table.columnModel.getColumn(4).preferredWidth = 120
        table.columnModel.getColumn(5).preferredWidth = 120
        table.columnModel.getColumn(6).preferredWidth = 120

        add(JScrollPane(table), BorderLayout.CENTER)

        loadData()
    }

    private fun loadData() {
        tableModel.rowCount = 0
        var totalTunggakan = 0.0

        dao.getTunggakan().forEach { data ->
            val sisa = data["sisa_tunggakan"] as Double
            totalTunggakan += sisa

            tableModel.addRow(arrayOf(
                data["id_pinjaman"],
                data["nama"],
                currencyFormat.format(data["total_pinjaman"]),
                currencyFormat.format(data["total_dibayar"]),
                currencyFormat.format(sisa),
                data["angsuran_dibayar"],
                data["angsuran_tersisa"]
            ))
        }

        // Add summary row
        if (tableModel.rowCount > 0) {
            tableModel.addRow(arrayOf(
                "", "TOTAL TUNGGAKAN", "", "",
                currencyFormat.format(totalTunggakan), "", ""
            ))
        }
    }
}