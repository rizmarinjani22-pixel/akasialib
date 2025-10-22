package service

import model.*
import repository.Repository
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Scanner
import java.io.File

// Asumsi: Di file Main.main, Repository dideklarasikan sebagai Repository<T, String>
class CirculationService(
    private val peminjamanRepo: Repository<Peminjaman, String>,
    private val bukuRepo: Repository<Buku, String>,
    private val anggotaRepo: Repository<Anggota, String>,
    private val reservationService: ReservationService,
    private val strategiDenda: StrategiDenda = DendaPerHariBiasa()
) {

    fun eksporPinjamanAktifKeCsv(namaFile: String = "laporan_pinjaman_aktif.csv") {
        val pinjamanAktif = peminjamanRepo.findAll().filter { it.status == StatusPeminjaman.DIPINJAM }
        if (pinjamanAktif.isEmpty()) {
            println("Tidak ada pinjaman aktif untuk diekspor.")
            return
        }

        try {
            val file = File(namaFile)
            val header = "ID_Peminjaman,ID_Anggota,Nama_Anggota,ID_Buku,Judul_Buku,Tgl_Pinjam,Tgl_Jatuh_Tempo,Status_Telat,Denda_Saat_Ini\n"
            file.writeText(header) // Overwrite file dengan header

            val hariIni = LocalDate.now()
            pinjamanAktif.forEach { p ->
                val terlambat = java.time.temporal.ChronoUnit.DAYS.between(p.tanggalJatuhTempo, hariIni)
                val statusTelat = if (terlambat > 0) "TELAT ${terlambat} HARI" else "Aman"
                val dendaSaatIni = if (terlambat > 0) (terlambat * 1000).toInt() else 0

                // Escape koma dengan semicolon atau kutip
                val judulClean = p.buku.judul.replace(",", ";")
                val namaClean = p.anggota.nama.replace(",", ";")

                val dataRow = "${p.id},${p.anggota.id},\"$namaClean\",${p.buku.id},\"$judulClean\",${p.tanggalPinjam},${p.tanggalJatuhTempo},$statusTelat,$dendaSaatIni\n"
                file.appendText(dataRow) // Tambah baris data
            }
            println("Laporan pinjaman aktif berhasil diekspor ke file: ${file.absolutePath}")
        } catch (e: Exception) {
            println("Gagal mengekspor laporan: ${e.message}")
            e.printStackTrace() // Bantu debug
        }
    }

    // Helper function (tetap sama)
    private fun getLamaPinjam(tier: TierAnggota): Long {
        return when (tier) {
            TierAnggota.REGULAR -> 7
            TierAnggota.PREMIUM -> 14
            TierAnggota.STAFF -> 30
        }
    }

    // --- FUNGSI pinjamBuku (SEDERHANA, MINOR FIX) ---
    fun pinjamBuku(scanner: Scanner) {
        println("\n--- PEMINJAMAN BUKU ---")
        print("Masukkan ID Anggota: "); val idAnggota = scanner.nextLine()
        val anggota = anggotaRepo.findById(idAnggota)
        if (anggota == null) {
            println("Anggota tidak ditemukan.")
            return
        }

        val pinjamanAktif = peminjamanRepo.findAll().count {
            it.anggota.id == anggota.id && it.status == StatusPeminjaman.DIPINJAM
        }
        val batasPinjam = anggota.getBatasPinjam()
        if (pinjamanAktif >= batasPinjam) {
            println("Gagal! Anggota ${anggota.nama} [${anggota.tier}] sudah mencapai batas pinjam ($batasPinjam buku).")
            return
        }
        println("Batas pinjam: OK! ($pinjamanAktif/$batasPinjam buku sedang dipinjam).")

        print("Masukkan ID Buku (Cetak/Digital): "); val idBuku = scanner.nextLine()
        val buku = bukuRepo.findById(idBuku)
        if (buku == null) {
            println("Buku dengan ID $idBuku tidak ditemukan.")
            return
        }

        // --- Langkah 3: Logika Spesifik Berdasarkan Tipe Buku ---
        when (buku) {
            is BukuCetak -> {
                if (buku.stok <= 0) {
                    println("Stok buku cetak '${buku.judul}' habis.")
                    // **[PERBAIKAN]** Pastikan fungsi di ReservationService cocok dengan signature ini
                    reservationService.buatReservasi(scanner, buku, anggota)
                    return
                }
                // Jika stok ada, kurangi stok dan SIMPAN PERUBAHAN
                buku.stok -= 1
                bukuRepo.save(buku)
                println("Info: Stok buku cetak '${buku.judul}' dikurangi menjadi ${buku.stok}.")
            }
            is BukuDigital -> {
                println("Info: Memproses peminjaman buku digital '${buku.judul}'.")
                // Tidak ada pengurangan stok, anggap Anggota PREMIUM/STAFF bisa akses digital
            }
            else -> {
                println("Tipe buku tidak valid.")
                return
            }
        }

        // --- Langkah 4: Buat Catatan Peminjaman ---
        val lamaPinjamHari = getLamaPinjam(anggota.tier)
        val tanggalPinjam = LocalDate.now()
        val tanggalJatuhTempo = tanggalPinjam.plusDays(lamaPinjamHari)

        val pinjaman = Peminjaman(
            id = peminjamanRepo.generateId("PM"),
            anggota = anggota,
            buku = buku,
            tanggalPinjam = tanggalPinjam,
            tanggalJatuhTempo = tanggalJatuhTempo,
            status = StatusPeminjaman.DIPINJAM
        )

        peminjamanRepo.save(pinjaman)
        println("Berhasil! Buku '${buku.judul}' dipinjam oleh ${anggota.nama}.")
        println("Harap kembalikan/berakhir pada: $tanggalJatuhTempo")
    }



    // --- FUNGSI kembalikanBuku (PERBAIKAN KRITIS) ---
    fun kembalikanBuku(scanner: Scanner) {
        println("\n--- PENGEMBALIAN BUKU ---")
        lihatPinjamanAktif() // Tampilkan dulu biar gampang
        print("Masukkan ID Peminjaman: "); val idPinjam = scanner.nextLine()

        val pinjaman = peminjamanRepo.findById(idPinjam)
        if (pinjaman == null) {
            println("ID Peminjaman tidak ditemukan.")
            return
        }
        // GUNAKAN ENUM YANG KONSISTEN (Asumsi DIKEMBALIKAN)
        if (pinjaman.status == StatusPeminjaman.DIKEMBALIKAN) {
            println("Buku ini sudah dikembalikan sebelumnya.")
            return
        }

        val bukuYangDikembalikan = pinjaman.buku

        // --- Penanganan Buku Digital (Tidak kena denda/stok/reservasi) ---
        if (bukuYangDikembalikan !is BukuCetak) {
            pinjaman.status = StatusPeminjaman.DIKEMBALIKAN // Update status
            peminjamanRepo.save(pinjaman) // Simpan perubahan
            println("Buku digital '${bukuYangDikembalikan.judul}' dianggap selesai dipinjam.")
            return
        }

        // --- Proses Pengembalian Buku Cetak ---
        val bukuCetak = bukuYangDikembalikan // Rename biar jelas
        val tanggalKembali = LocalDate.now()

        // 1. Hitung Denda (Pakai Strategy kalo ada, atau hardcode)
        // val denda = strategiDenda.hitungDenda(pinjaman, tanggalKembali) // Jika pakai strategy
        // Atau pakai logika hardcode:
        val terlambat = ChronoUnit.DAYS.between(pinjaman.tanggalJatuhTempo, tanggalKembali)
        var denda = 0 // Tipe Int sesuai model Peminjaman.kt sebelumnya
        if (terlambat > 0) {
            denda = (terlambat * 1000).toInt() // Denda 1000/hari
            println("Terlambat $terlambat hari. Denda: Rp$denda")
        } else {
            println("Dikembalikan tepat waktu, tidak ada denda.")
        }

        // 2. Update Status dan Denda Peminjaman Lama
        pinjaman.status = StatusPeminjaman.DIKEMBALIKAN
        pinjaman.denda = denda // <-- SIMPAN DENDANYA KE OBJEK PINJAMAN

        println("Buku '${bukuCetak.judul}' telah dikembalikan oleh ${pinjaman.anggota.nama}.")

        // 3. Cek & Proses Antrian Reservasi
        val idAnggotaBerikutnya = reservationService.prosesAntrianBerikutnya(bukuCetak)

        if (idAnggotaBerikutnya != null) {
            // Ada pengantri! Langsung pinjamkan ke dia.
            println("(!) INFO: Buku ini ada di antrian reservasi!")
            val anggotaPengantri = anggotaRepo.findById(idAnggotaBerikutnya)

            if (anggotaPengantri != null) {
                // Buat Peminjaman BARU untuk si pengantri
                val lamaPinjamHari = getLamaPinjam(anggotaPengantri.tier)
                val tanggalPinjamBaru = LocalDate.now()
                val tanggalJatuhTempoBaru = tanggalPinjamBaru.plusDays(lamaPinjamHari)

                val peminjamanBaru = Peminjaman(
                    id = peminjamanRepo.generateId("PM"),
                    anggota = anggotaPengantri,
                    buku = bukuCetak, // Buku yang baru dibalikin
                    tanggalPinjam = tanggalPinjamBaru,
                    tanggalJatuhTempo = tanggalJatuhTempoBaru,
                    status = StatusPeminjaman.DIPINJAM
                    // denda = 0 // Denda pinjaman baru pasti 0
                )
                peminjamanRepo.save(peminjamanBaru) // Simpan pinjaman baru

                // Stok TIDAK BERTAMBAH karena langsung dipinjam lagi
                println("    Buku langsung dialokasikan ke pengantri pertama: ${anggotaPengantri.nama} (${anggotaPengantri.id}).")
                println("    Harap kembalikan sebelum: $tanggalJatuhTempoBaru")

            } else {
                // Jika anggota pengantri tidak ditemukan (handle error)
                println("    Gagal menemukan data anggota pengantri ($idAnggotaBerikutnya). Stok buku ditambah.")
                bukuCetak.stok += 1 // Stok tetap ditambah jika error
                bukuRepo.save(bukuCetak)
            }
        } else {
            // Tidak ada antrian, stok normal bertambah.
            println("Info: Tidak ada antrian reservasi untuk buku ini. Stok buku ditambah.")
            bukuCetak.stok += 1
            bukuRepo.save(bukuCetak)
        }

        // 4. Simpan perubahan status & denda pinjaman yang lama
        peminjamanRepo.save(pinjaman)
        // Pesan sukses dipindah ke sini
        println("SUCCESS: Pengembalian berhasil diproses.")
    }

    // --- FUNGSI lihatPinjamanAktif (TIDAK ADA PERUBAHAN KRITIS) ---
    fun lihatPinjamanAktif() {
        println("\n--- DAFTAR PEMINJAMAN AKTIF ---")
        val aktif = peminjamanRepo.findAll().filter { it.status == StatusPeminjaman.DIPINJAM }
        if (aktif.isEmpty()) {
            println("Tidak ada pinjaman aktif.")
        } else {
            val hariIni = LocalDate.now()
            aktif.forEach { pinjaman ->
                val terlambat = ChronoUnit.DAYS.between(pinjaman.tanggalJatuhTempo, hariIni)
                var statusStr = ""
                var dendaStr = ""
                if (terlambat > 0) {
                    val denda = terlambat * 1000L
                    statusStr = "[TELAT $terlambat HARI]"
                    dendaStr = "| Denda Saat Ini: Rp$denda"
                } else {
                    val sisaHari = ChronoUnit.DAYS.between(hariIni, pinjaman.tanggalJatuhTempo)
                    statusStr = "[Aman, sisa $sisaHari hari]"
                    dendaStr = "| Denda: Rp0"
                }
                println("ID Peminjaman: ${pinjaman.id}")
                println("  Anggota: ${pinjaman.anggota.nama} (${pinjaman.anggota.id})")
                println("  Buku   : ${pinjaman.buku.judul} (${if(pinjaman.buku is BukuCetak) "Cetak" else "Digital"})")
                println("  Jatuh Tempo: ${pinjaman.tanggalJatuhTempo}  |  Status: $statusStr $dendaStr")
                println("-------------------------------------------------")
            }
        }
    }

    // --- FUNGSI LAPORAN BARU ---

    /** Menghitung total denda dari semua pinjaman yang sudah selesai */
    fun getTotalDendaTerkumpul(): Int {
        // Ambil semua pinjaman, lalu jumlahkan kolom 'denda' nya
        return peminjamanRepo.findAll().sumOf { it.hitungDenda() } // Pake fungsi hitungDenda() dari Peminjaman.kt
    }

    /** Mendapatkan ID buku dan jumlah peminjamannya, diurutkan dari paling populer */
    fun getTop3BukuPopuler(): List<Pair<String, Int>> {
        return peminjamanRepo.findAll() // Ambil semua data pinjaman
            .groupBy { it.buku.id } // Kelompokkan berdasarkan ID buku
            // Hasilnya: Map<String(ID Buku), List<Peminjaman>>
            .mapValues { (_, daftarPinjaman) -> daftarPinjaman.size } // Ubah list jadi jumlahnya
            // Hasilnya: Map<String(ID Buku), Int(Jumlah Pinjam)>
            .toList() // Ubah Map jadi List<Pair<ID Buku, Jumlah Pinjam>>
            .sortedByDescending { it.second } // Urutkan dari jumlah pinjam terbanyak
            .take(3) // Ambil 3 teratas
    }

    /** Fungsi untuk menampilkan laporan ringkas di console */
    fun tampilkanLaporanRingkas() {
        println("\n--- LAPORAN PERPUSTAKAAN ---")

        // 1. Total Denda
        val totalDenda = getTotalDendaTerkumpul()
        println("Total Denda Terkumpul: Rp $totalDenda")

        // 2. Top 3 Buku Populer
        println("\nTop 3 Buku Paling Sering Dipinjam:")
        val topBuku = getTop3BukuPopuler()
        if (topBuku.isEmpty()) {
            println("  (Belum ada data peminjaman)")
        } else {
            topBuku.forEachIndexed { index, (idBuku, jumlah) ->
                val buku = bukuRepo.findById(idBuku) // Cari detail buku berdasarkan ID
                val judulBuku = buku?.judul ?: "Buku Tidak Dikenal"
                println("  ${index + 1}. \"$judulBuku\" (ID: $idBuku) - Dipinjam $jumlah kali")
            }
        }
        println("-----------------------------")
    }

}