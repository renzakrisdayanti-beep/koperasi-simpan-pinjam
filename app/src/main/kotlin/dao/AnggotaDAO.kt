package dao

import database.DatabaseConfig
import model.Anggota
import java.time.LocalDate
import java.sql.Date
import java.sql.ResultSet

class AnggotaDAO {
    fun getAll(keyword: String = ""): List<Anggota> {
        val list = mutableListOf<Anggota>()
        val sql = if (keyword.isEmpty()) {
            "SELECT * FROM anggota ORDER BY id_anggota DESC"
        } else {
            "SELECT * FROM anggota WHERE no_anggota LIKE ? OR nama LIKE ? OR telepon LIKE ? ORDER BY id_anggota DESC"
        }

        DatabaseConfig.getConnection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                if (keyword.isNotEmpty()) {
                    val searchPattern = "%$keyword%"
                    stmt.setString(1, searchPattern)
                    stmt.setString(2, searchPattern)
                    stmt.setString(3, searchPattern)
                }

                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        list.add(rs.toAnggota())
                    }
                }
            }
        }
        return list
    }

    fun getById(id: Int): Anggota? {
        DatabaseConfig.getConnection().use { conn ->
            conn.prepareStatement("SELECT * FROM anggota WHERE id_anggota = ?").use { stmt ->
                stmt.setInt(1, id)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) return rs.toAnggota()
                }
            }
        }
        return null
    }

    fun insert(anggota: Anggota): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO anggota (no_anggota, nama, alamat, telepon) VALUES (?, ?, ?, ?)"
                ).use { stmt ->
                    stmt.setString(1, anggota.noAnggota)
                    stmt.setString(2, anggota.nama)
                    stmt.setString(3, anggota.alamat)
                    stmt.setString(4, anggota.telepon)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun update(anggota: Anggota): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    "UPDATE anggota SET no_anggota=?, nama=?, alamat=?, telepon=? WHERE id_anggota=?"
                ).use { stmt ->
                    stmt.setString(1, anggota.noAnggota)
                    stmt.setString(2, anggota.nama)
                    stmt.setString(3, anggota.alamat)
                    stmt.setString(4, anggota.telepon)
                    stmt.setInt(5, anggota.idAnggota)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun delete(id: Int): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement("DELETE FROM anggota WHERE id_anggota=?").use { stmt ->
                    stmt.setInt(1, id)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun ResultSet.toAnggota() = Anggota(
        idAnggota = getInt("id_anggota"),
        noAnggota = getString("no_anggota"),
        nama = getString("nama"),
        alamat = getString("alamat"),
        telepon = getString("telepon"),
        tanggalDaftar = LocalDate.parse(getString("tanggal_daftar"))
    )
}
