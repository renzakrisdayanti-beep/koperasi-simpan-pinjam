package dao

import database.DatabaseConfig
import model.Angsuran
import java.time.LocalDate
import java.sql.ResultSet

class AngsuranDAO {
    fun getAll(keyword: String = ""): List<Angsuran> {
        val list = mutableListOf<Angsuran>()
        val sql = if (keyword.isEmpty()) {
            """SELECT ag.*, a.nama as nama_anggota 
               FROM angsuran ag 
               JOIN pinjaman p ON ag.id_pinjaman = p.id_pinjaman
               JOIN anggota a ON p.id_anggota = a.id_anggota 
               ORDER BY ag.id_angsuran DESC"""
        } else {
            """SELECT ag.*, a.nama as nama_anggota 
               FROM angsuran ag 
               JOIN pinjaman p ON ag.id_pinjaman = p.id_pinjaman
               JOIN anggota a ON p.id_anggota = a.id_anggota 
               WHERE a.nama LIKE ? 
               ORDER BY ag.id_angsuran DESC"""
        }

        DatabaseConfig.getConnection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                if (keyword.isNotEmpty()) {
                    stmt.setString(1, "%$keyword%")
                }

                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        list.add(rs.toAngsuran())
                    }
                }
            }
        }
        return list
    }

    fun getByPinjaman(idPinjaman: Int): List<Angsuran> {
        val list = mutableListOf<Angsuran>()
        DatabaseConfig.getConnection().use { conn ->
            conn.prepareStatement(
                """SELECT ag.*, a.nama as nama_anggota 
                   FROM angsuran ag 
                   JOIN pinjaman p ON ag.id_pinjaman = p.id_pinjaman
                   JOIN anggota a ON p.id_anggota = a.id_anggota 
                   WHERE ag.id_pinjaman = ? 
                   ORDER BY ag.angsuran_ke"""
            ).use { stmt ->
                stmt.setInt(1, idPinjaman)
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        list.add(rs.toAngsuran())
                    }
                }
            }
        }
        return list
    }

    fun insert(angsuran: Angsuran): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO angsuran (id_pinjaman, angsuran_ke, jumlah_bayar, keterangan) VALUES (?, ?, ?, ?)"
                ).use { stmt ->
                    stmt.setInt(1, angsuran.idPinjaman)
                    stmt.setInt(2, angsuran.angsuranKe)
                    stmt.setDouble(3, angsuran.jumlahBayar)
                    stmt.setString(4, angsuran.keterangan)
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
                conn.prepareStatement("DELETE FROM angsuran WHERE id_angsuran=?").use { stmt ->
                    stmt.setInt(1, id)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun ResultSet.toAngsuran() = Angsuran(
        idAngsuran = getInt("id_angsuran"),
        idPinjaman = getInt("id_pinjaman"),
        namaAnggota = getString("nama_anggota"),
        angsuranKe = getInt("angsuran_ke"),
        jumlahBayar = getDouble("jumlah_bayar"),
        tanggalBayar = LocalDate.parse(getString("tanggal_bayar")),
        keterangan = getString("keterangan") ?: ""
    )
}