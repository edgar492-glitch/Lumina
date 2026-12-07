package com.example.proyectokotlin

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.proyectokotlin.db.LuminaDatabase
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.io.File
import java.util.Timer
import kotlin.concurrent.schedule

actual fun createLuminaDatabase(): LuminaDatabase {
    val isNewDatabase = !File("lumina.db").exists()
    val driver = JdbcSqliteDriver("jdbc:sqlite:lumina.db")
    if (isNewDatabase) LuminaDatabase.Schema.create(driver)
    // JdbcSqliteDriver does not apply SqlSchema migrations when opening an existing
    // file. Keep this idempotent compatibility step for databases created before
    // ChatMessage was added; AndroidSqliteDriver handles the .sqm migration itself.
    driver.execute(null, """
        CREATE TABLE IF NOT EXISTS ChatMessage (
            id TEXT NOT NULL PRIMARY KEY,
            role TEXT NOT NULL CHECK (role IN ('user', 'model')),
            content TEXT NOT NULL,
            timestamp INTEGER NOT NULL
        )
    """.trimIndent(), 0)
    return LuminaDatabase(driver)
}

actual object SupportActions {
    actual fun call(phone: String) = browse("tel:$phone")
    actual fun message(phone: String) = browse("sms:$phone")
    actual fun copy(phone: String) { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(phone), null) }
    private fun browse(uri: String) { runCatching { java.awt.Desktop.getDesktop().browse(URI(uri)) } }
}

actual class GentleReminderScheduler {
    private var timer: Timer? = null
    private val preferences = java.util.prefs.Preferences.userNodeForPackage(GentleReminderScheduler::class.java)

    actual fun isEnabled(): Boolean = preferences.getBoolean("gentle_reminders_enabled", false)

    actual fun setEnabled(enabled: Boolean) {
        preferences.putBoolean("gentle_reminders_enabled", enabled)
        timer?.cancel(); timer = null
        if (enabled && SystemTray.isSupported()) {
            val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
            val icon = TrayIcon(image, "Lumina").also { it.isImageAutoSize = true }
            runCatching { SystemTray.getSystemTray().add(icon) }
            timer = Timer("lumina-reminder", true).apply {
                schedule(60_000, 24 * 60 * 60 * 1000L) { icon.displayMessage("Lumina", "Respira hondo, no hay prisa hoy.", TrayIcon.MessageType.NONE) }
            }
        }
    }
}
