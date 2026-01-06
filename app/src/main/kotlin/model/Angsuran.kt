package model

import java.time.LocalDate

data class Angsuran(
    val idAngsuran: Int = 0,
    val idPinjaman: Int,
    val namaAnggota: String = "",
    val angsuranKe: Int,
    val jumlahBayar: Double,
    val tanggalBayar: LocalDate = LocalDate.now(),
    val keterangan: String
)