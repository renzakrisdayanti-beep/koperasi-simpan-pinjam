package org.example.app

import database.DatabaseConfig
import ui.MainFrame
import javax.swing.SwingUtilities
import javax.swing.UIManager

fun main() {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    } catch (e: Exception) {
        e.printStackTrace()
    }

    // Initialize database
    DatabaseConfig.initializeDatabase()

    // Launch application
    SwingUtilities.invokeLater {
        MainFrame().isVisible = true
    }
}