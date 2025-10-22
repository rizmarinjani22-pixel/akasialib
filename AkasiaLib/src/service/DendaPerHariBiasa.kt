package service // Atau package strategy

import model.Peminjaman
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Concrete Strategy: Cara ngitung denda 1000/hari */
class DendaPerHariBiasa(private val dendaPerHari: Int = 1000) : StrategiDenda {
    override fun hitungDenda(peminjaman: Peminjaman, tanggalKembali: LocalDate): Int {
        val terlambat = ChronoUnit.DAYS.between(peminjaman.tanggalJatuhTempo, tanggalKembali)
        return if (terlambat > 0) {
            (terlambat * dendaPerHari).toInt()
        } else {
            0
        }
    }
}