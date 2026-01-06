package dao

import database.DatabaseConfig
import model.Pinjaman
import java.time.LocalDate
import java.sql.ResultSet

class PinjamanDAO {
    fun getAll(keyword: String = ""): List<Pinjaman> {
        val list = mutableListOf<Pinjaman>()
        val sql = if (keyword.isEmpty()) {
            """SELECT p.*, a.nama as nama_anggota 
               FROM pinjaman p 
               JOIN anggota a ON p.id_anggota = a.id_anggota 
               ORDER BY p.id_pinjaman DESC"""
        } else {
            """SELECT p.*, a.nama as nama_anggota 
               FROM pinjaman p 
               JOIN anggota a ON p.id_anggota = a.id_anggota 
               WHERE a.nama LIKE ? OR p.status LIKE ? 
               ORDER BY p.id_pinjaman DESC"""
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
                        list.add(rs.toPinjaman())
                    }
                }
            }
        }
        return list
    }

    fun getTunggakan(): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        val sql = """
            SELECT p.id_pinjaman, a.nama, p.total_pinjaman, p.angsuran_per_bulan, p.tenor_bulan,
                   COALESCE(SUM(ag.jumlah_bayar), 0) as total_dibayar,
                   (p.total_pinjaman - COALESCE(SUM(ag.jumlah_bayar), 0)) as sisa_tunggakan,
                   COUNT(ag.id_angsuran) as angsuran_dibayar,
                   (p.tenor_bulan - COUNT(ag.id_angsuran)) as angsuran_tersisa
            FROM pinjaman p
            JOIN anggota a ON p.id_anggota = a.id_anggota
            LEFT JOIN angsuran ag ON p.id_pinjaman = ag.id_pinjaman
            WHERE p.status = 'Aktif'
            GROUP BY p.id_pinjaman
            HAVING sisa_tunggakan > 0
            ORDER BY sisa_tunggakan DESC
        """

        DatabaseConfig.getConnection().use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        list.add(mapOf(
                            "id_pinjaman" to rs.getInt("id_pinjaman"),
                            "nama" to rs.getString("nama"),
                            "total_pinjaman" to rs.getDouble("total_pinjaman"),
                            "total_dibayar" to rs.getDouble("total_dibayar"),
                            "sisa_tunggakan" to rs.getDouble("sisa_tunggakan"),
                            "angsuran_dibayar" to rs.getInt("angsuran_dibayar"),
                            "angsuran_tersisa" to rs.getInt("angsuran_tersisa")
                        ))
                    }
                }
            }
        }
        return list
    }

    fun insert(pinjaman: Pinjaman): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement(
                    """INSERT INTO pinjaman (id_anggota, jumlah_pinjaman, bunga_persen, tenor_bulan, 
                       total_pinjaman, angsuran_per_bulan, status) VALUES (?, ?, ?, ?, ?, ?, ?)"""
                ).use { stmt ->
                    stmt.setInt(1, pinjaman.idAnggota)
                    stmt.setDouble(2, pinjaman.jumlahPinjaman)
                    stmt.setDouble(3, pinjaman.bungaPersen)
                    stmt.setInt(4, pinjaman.tenorBulan)
                    stmt.setDouble(5, pinjaman.totalPinjaman)
                    stmt.setDouble(6, pinjaman.angsuranPerBulan)
                    stmt.setString(7, pinjaman.status)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun updateStatus(idPinjaman: Int, status: String): Boolean {
        return try {
            DatabaseConfig.getConnection().use { conn ->
                conn.prepareStatement("UPDATE pinjaman SET status=? WHERE id_pinjaman=?").use { stmt ->
                    stmt.setString(1, status)
                    stmt.setInt(2, idPinjaman)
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
                conn.prepareStatement("DELETE FROM pinjaman WHERE id_pinjaman=?").use { stmt ->
                    stmt.setInt(1, id)
                    stmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun ResultSet.toPinjaman() = Pinjaman(
        idPinjaman = getInt("id_pinjaman"),
        idAnggota = getInt("id_anggota"),
        namaAnggota = getString("nama_anggota"),
        jumlahPinjaman = getDouble("jumlah_pinjaman"),
        bungaPersen = getDouble("bunga_persen"),
        tenorBulan = getInt("tenor_bulan"),
        totalPinjaman = getDouble("total_pinjaman"),
        angsuranPerBulan = getDouble("angsuran_per_bulan"),
        tanggalPinjam = LocalDate.parse(getString("tanggal_pinjam")),
        status = getString("status")
    )
}