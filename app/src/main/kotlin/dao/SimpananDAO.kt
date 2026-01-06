package dao

import database.DatabaseConfig
import model.Simpanan
import java.sql.Date
import java.time.LocalDate
import java.sql.ResultSet

class SimpananDAO {
    fun getAll(keyword: String = ""): List<Simpanan> {
        val list = mutableListOf<Simpanan>()
        val sql = if (keyword.isEmpty()) {
            """SELECT s.*, a.nama as nama_anggota 
               FROM simpanan s 
               JOIN anggota a ON s.id_anggota = a.id_anggota 
               ORDER BY s.id_simpanan DESC"""
        } else {
            """SELECT s.*, a.nama as nama_anggota 
               FROM simpanan s 
               JOIN anggota a ON s.id_anggota = a.id_anggota 
               WHERE a.nama LIKE ? OR s.jenis_simpanan LIKE ? 
               ORDER BY s.id_simpanan DESC"""
        }

        DatabaseConfig.getConnection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                if (keyword.isNotEmpty()) {
                    val searchPattern = "%$keyword%"
                    stmt.setString(1, searchPattern)
                    stmt.setString(2, searchPattern)
                }

                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        list.add(rs.toSimpanan())
                    }
                }
            }
        }
        return list
    }

    fun insert(simpanan: Simpanan): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO simpanan (id_anggota, jenis_simpanan, jumlah, keterangan) VALUES (?, ?, ?, ?)"
                ).use { stmt ->
                    stmt.setInt(1, simpanan.idAnggota)
                    stmt.setString(2, simpanan.jenisSimpanan)
                    stmt.setDouble(3, simpanan.jumlah)
                    stmt.setString(4, simpanan.keterangan)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun update(simpanan: Simpanan): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    "UPDATE simpanan SET id_anggota=?, jenis_simpanan=?, jumlah=?, keterangan=? WHERE id_simpanan=?"
                ).use { stmt ->
                    stmt.setInt(1, simpanan.idAnggota)
                    stmt.setString(2, simpanan.jenisSimpanan)
                    stmt.setDouble(3, simpanan.jumlah)
                    stmt.setString(4, simpanan.keterangan)
                    stmt.setInt(5, simpanan.idSimpanan)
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
                conn.prepareStatement("DELETE FROM simpanan WHERE id_simpanan=?").use { stmt ->
                    stmt.setInt(1, id)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun ResultSet.toSimpanan() = Simpanan(
        idSimpanan = getInt("id_simpanan"),
        idAnggota = getInt("id_anggota"),
        namaAnggota = getString("nama_anggota"),
        jenisSimpanan = getString("jenis_simpanan"),
        jumlah = getDouble("jumlah"),
        tanggalSimpan = LocalDate.parse(getString("tanggal_simpan")),
        keterangan = getString("keterangan") ?: ""
    )
}