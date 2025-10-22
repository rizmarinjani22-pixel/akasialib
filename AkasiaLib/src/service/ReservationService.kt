package service // Sesuai nama folder

import model.*
import repository.Repository
import java.util.Scanner

class ReservationService(
    private val reservasiRepo: Repository<Reservasi, String>,
    private val anggotaRepo: Repository<Anggota, String>,
    private val bukuRepo: Repository<Buku, String>
) {
    fun buatReservasi(scanner: Scanner, buku: BukuCetak, anggota: Anggota) {
        print("Apakah Anda ingin membuat reservasi (antrian) untuk buku ini? (Y/N): ")
        val pilihan = scanner.nextLine()
        if (pilihan.equals("Y", ignoreCase = true)) {
            val reservasi = Reservasi(reservasiRepo.generateId("RES"), buku.id, anggota.id, java.time.LocalDateTime.now())
            reservasiRepo.save(reservasi)
            println("Berhasil! Anda telah masuk antrian untuk buku '${buku.judul}'.")
        } else {
            println("Baiklah, reservasi dibatalkan.")
        }
    }

    fun prosesAntrianBerikutnya(buku: BukuCetak): String? {
        val antrianReservasi = reservasiRepo.findAll().filter { it.idBuku == buku.id }.sortedBy { it.waktuReservasi }
        if (antrianReservasi.isNotEmpty()) {
            val reservasiPertama = antrianReservasi.first()
            val anggotaPengantri = anggotaRepo.findById(reservasiPertama.idAnggota)
            reservasiRepo.deleteById(reservasiPertama.id)
            return "\n(!) INFO: Buku ini ada di antrian reservasi!" +
                    "\n    Harap tawarkan buku ke pengantri pertama: ${anggotaPengantri?.nama} (${anggotaPengantri?.id})"
        }
        return null
    }

    fun lihatAntrianReservasi() {
        println("\n--- DAFTAR ANTRIAN RESERVASI ---")
        val semuaReservasi = reservasiRepo.findAll().sortedBy { it.waktuReservasi }
        if (semuaReservasi.isEmpty()) {
            println("Tidak ada antrian reservasi saat ini.")
        } else {
            semuaReservasi.forEachIndexed { index, reservasi ->
                val anggota = anggotaRepo.findById(reservasi.idAnggota)
                val buku = bukuRepo.findById(reservasi.idBuku)
                println("Antrian Ke-${index + 1} (ID: ${reservasi.id})")
                println("  Anggota: ${anggota?.nama ?: "???"} (${reservasi.idAnggota})")
                println("  Buku   : ${buku?.judul ?: "???"} (${reservasi.idBuku})")
                println("---------------------------------")
            }
        }
    }

    fun menuBuatReservasiManual(scanner: Scanner) {
        println("\n--- BUAT RESERVASI MANUAL ---")
        print("Masukkan ID Anggota: "); val idAnggota = scanner.nextLine()
        val anggota = anggotaRepo.findById(idAnggota)
        if (anggota == null) {
            println("Anggota tidak ditemukan.")
            return
        }

        print("Masukkan ID Buku Cetak yang ingin direservasi: "); val idBuku = scanner.nextLine()
        val buku = bukuRepo.findById(idBuku)
        if (buku == null) {
            println("Buku tidak ditemukan.")
            return
        }
        if (buku !is BukuCetak) {
            println("Reservasi hanya bisa untuk Buku Cetak.")
            return
        }

        // PENTING: Cek apakah stoknya benar-benar habis
        if (buku.stok > 0) {
            println("Gagal: Stok buku '${buku.judul}' masih ada (${buku.stok}). Reservasi tidak diperlukan.")
            return
        }

        // Panggil logika buat reservasi yang sudah ada
        // Kita modifikasi sedikit `buatReservasi` agar bisa dipanggil dari sini
        // ATAU kita duplikasi logikanya (lebih gampang untuk sekarang)
        val reservasi = Reservasi(
            id = reservasiRepo.generateId("RES"),
            idBuku = buku.id,
            idAnggota = anggota.id,
            waktuReservasi = java.time.LocalDateTime.now()
        )
        reservasiRepo.save(reservasi)
        println("Berhasil! ${anggota.nama} telah masuk antrian untuk buku '${buku.judul}'.")
    }

}