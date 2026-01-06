package model

import java.time.LocalDate

data class Anggota(
    val idAnggota: Int = 0,
    val noAnggota: String,
    val nama: String,
    val alamat: String,
    val telepon: String,
    val tanggalDaftar: LocalDate = LocalDate.now()
)