package service // Atau package strategy kalo lo bikin folder baru

import model.Peminjaman
import java.time.LocalDate

/** Interface Strategy: Kontrak cara ngitung denda */
interface StrategiDenda {
    fun hitungDenda(peminjaman: Peminjaman, tanggalKembali: LocalDate): Int
}