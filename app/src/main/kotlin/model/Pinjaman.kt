package model

import java.time.LocalDate

data class Pinjaman(
    val idPinjaman: Int = 0,
    val idAnggota: Int,
    val namaAnggota: String = "",
    val jumlahPinjaman: Double,
    val bungaPersen: Double,
    val tenorBulan: Int,
    val totalPinjaman: Double,
    val angsuranPerBulan: Double,
    val tanggalPinjam: LocalDate = LocalDate.now(),
    val status: String = "Aktif"
) {
    companion object {
        fun hitung(jumlahPinjaman: Double, bungaPersen: Double, tenorBulan: Int): Pair<Double, Double> {
            val totalBunga = jumlahPinjaman * (bungaPersen / 100)
            val totalPinjaman = jumlahPinjaman + totalBunga
            val angsuranPerBulan = totalPinjaman / tenorBulan
            return Pair(totalPinjaman, angsuranPerBulan)
        }
    }
}