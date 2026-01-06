package ui

import javax.swing.*
import java.awt.BorderLayout

class MainFrame : JFrame() {
    init {
        title = "Sistem Koperasi Simpan Pinjam"
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(1200, 700)
        setLocationRelativeTo(null)

        val anggotaPanel = AnggotaPanel()
        val simpananPanel = SimpananPanel()
        val pinjamanPanel = PinjamanPanel()
        val angsuranPanel = AngsuranPanel()

        anggotaPanel.setAnggotaChangeListener {
            simpananPanel.reloadAnggota()
            pinjamanPanel.reloadAnggota()
        }

        pinjamanPanel.setPinjamanChangeListener {
            angsuranPanel.reloadPinjaman()
        }

        val tabbedPane = JTabbedPane()
        tabbedPane.addTab("Anggota", anggotaPanel)
        tabbedPane.addTab("Simpanan", simpananPanel)
        tabbedPane.addTab("Pinjaman", pinjamanPanel)
        tabbedPane.addTab("Angsuran", angsuranPanel)
        tabbedPane.addTab("Laporan Tunggakan", LaporanPanel())

        add(tabbedPane, BorderLayout.CENTER)
    }
}

