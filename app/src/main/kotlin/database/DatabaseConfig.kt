package database

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object DatabaseConfig {
    private const val DB_URL = "jdbc:sqlite:koperasi.db"

    fun getConnection(): Connection {
        return DriverManager.getConnection(DB_URL)
    }

    fun initializeDatabase() {
        val schema = """
            -- Tabel Anggota
            CREATE TABLE IF NOT EXISTS anggota (
                id_anggota INTEGER PRIMARY KEY AUTOINCREMENT,
                no_anggota VARCHAR(20) UNIQUE NOT NULL,
                nama VARCHAR(100) NOT NULL,
                alamat TEXT,
                telepon VARCHAR(20),
                tanggal_daftar DATE DEFAULT CURRENT_DATE
            );
            
            -- Tabel Simpanan
            CREATE TABLE IF NOT EXISTS simpanan (
                id_simpanan INTEGER PRIMARY KEY AUTOINCREMENT,
                id_anggota INTEGER NOT NULL,
                jenis_simpanan VARCHAR(50) NOT NULL,
                jumlah DECIMAL(15,2) NOT NULL,
                tanggal_simpan DATE DEFAULT CURRENT_DATE,
                keterangan TEXT,
                FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
            );
            
            -- Tabel Pinjaman
            CREATE TABLE IF NOT EXISTS pinjaman (
                id_pinjaman INTEGER PRIMARY KEY AUTOINCREMENT,
                id_anggota INTEGER NOT NULL,
                jumlah_pinjaman DECIMAL(15,2) NOT NULL,
                bunga_persen DECIMAL(5,2) NOT NULL,
                tenor_bulan INTEGER NOT NULL,
                total_pinjaman DECIMAL(15,2) NOT NULL,
                angsuran_per_bulan DECIMAL(15,2) NOT NULL,
                tanggal_pinjam DATE DEFAULT CURRENT_DATE,
                status VARCHAR(20) DEFAULT 'Aktif',
                FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
            );
            
            -- Tabel Angsuran
            CREATE TABLE IF NOT EXISTS angsuran (
                id_angsuran INTEGER PRIMARY KEY AUTOINCREMENT,
                id_pinjaman INTEGER NOT NULL,
                angsuran_ke INTEGER NOT NULL,
                jumlah_bayar DECIMAL(15,2) NOT NULL,
                tanggal_bayar DATE DEFAULT CURRENT_DATE,
                keterangan TEXT,
                FOREIGN KEY (id_pinjaman) REFERENCES pinjaman(id_pinjaman)
            );
            
            -- Index untuk performa
            CREATE INDEX IF NOT EXISTS idx_simpanan_anggota ON simpanan(id_anggota);
            CREATE INDEX IF NOT EXISTS idx_pinjaman_anggota ON pinjaman(id_anggota);
            CREATE INDEX IF NOT EXISTS idx_angsuran_pinjaman ON angsuran(id_pinjaman);
        """.trimIndent()

        try {
            getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    schema.split(";").forEach { sql ->
                        if (sql.trim().isNotEmpty()) {
                            stmt.execute(sql)
                        }
                    }
                }
            }
            println("Database initialized successfully")
        } catch (e: SQLException) {
            e.printStackTrace()
        }
    }
}