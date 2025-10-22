package model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

class Peminjaman(
    override val id: String,
    val anggota: Anggota,
    val buku: Buku,
    val tanggalPinjam: LocalDate,
    var status: StatusPeminjaman,
    val tanggalJatuhTempo: LocalDate
) : Identifiable<String> {

    fun hitungDenda(): Int {
        val hariTerlambat = ChronoUnit.DAYS.between(tanggalJatuhTempo, LocalDate.now())
        return if (hariTerlambat > 3) {
            (hariTerlambat - 3).toInt() * 2000
        } else {
            0
        }
    }
}
