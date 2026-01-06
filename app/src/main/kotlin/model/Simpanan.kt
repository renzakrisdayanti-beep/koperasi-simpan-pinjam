package model

import java.time.LocalDate

data class Simpanan(
    val idSimpanan: Int = 0,
    val idAnggota: Int,
    val namaAnggota: String = "",
    val jenisSimpanan: String,
    val jumlah: Double,
    val tanggalSimpan: LocalDate = LocalDate.now(),
    val keterangan: String
)