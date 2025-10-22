package Main.main // Sesuai nama folder

// Import disesuaikan dengan struktur folder
import model.*
import Repository.* // 'R' besar sesuai nama folder
import repository.InMemoryRepo
import service.*
import java.time.LocalDate
import java.util.Scanner

val users = mapOf(
    "admin" to Pair("admin123", "ADMIN"),
    "rani" to Pair("pustaka", "PUSTAKAWAN")
)
var userAktif: String? = null
var userAktifRole: String? = null


// ===================================================
// EXTENSION (Tetap di sini, package jadi Main.main)
// ===================================================

fun Scanner.safeNextInt(prompt: String): Int {
    print(prompt)
    while (true) {
        try {
            val input = this.nextLine()
            return input.toInt()
        } catch (e: NumberFormatException) {
            println("Input tidak valid. Masukkan angka bulat.")
            print(prompt)
        } catch (e: Exception) {
            println("Terjadi error: ${e.message}")
            return 0
        }
    }
}

fun Scanner.safeNextDouble(prompt: String): Double {
    print(prompt)
    while (true) {
        try {
            val input = this.nextLine()
            return input.toDouble()
        } catch (e: NumberFormatException) {
            println("Input tidak valid. Masukkan angka desimal (gunakan titik '.')")
            print(prompt)
        } catch (e: Exception) {
            println("Terjadi error: ${e.message}")
            return 0.0
        }
    }
}

// ===================================================
// MAIN PROGRAM
// ===================================================

fun main() {
    val scanner = Scanner(System.`in`)

    if (!login(scanner)) {
        println("Gagal login. Program berhenti.")
        return
    }

    // Setup Dependency (Inisialisasi Repo & Service)
    val bukuRepo = InMemoryRepo<Buku, String>("Buku")
    val anggotaRepo = InMemoryRepo<Anggota, String>("Anggota")
    val peminjamanRepo = InMemoryRepo<Peminjaman, String>("Peminjaman")
    val reservasiRepo = InMemoryRepo<Reservasi, String>("Reservasi")

    val catalogService = CatalogService(bukuRepo)
    val memberService = MemberService(anggotaRepo)
    val reservationService = ReservationService(reservasiRepo, anggotaRepo, bukuRepo)
    val circulationService = CirculationService(peminjamanRepo, bukuRepo, anggotaRepo, reservationService)

    // Isi data awal
    tambahDataAwal(bukuRepo, anggotaRepo, peminjamanRepo)

    var pilihan: Int
    do {
        // --- TAMPILKAN MENU UTAMA (Sudah Dirapikan) ---
        println("\n=== SISTEM PERPUSTAKAAN AKASIALIB ===")
        println("1. Kelola Buku") //
        println("2. Kelola Anggota") // Contoh
        println("3. Pinjam Buku")
        println("4. Pengembalian Buku")
        println("5. Lihat Pinjaman Aktif")
        println("6. Lihat Antrian Reservasi")
        println("7. Buat Reservasi Manual")
        println("8. Tampilkan Laporan Ringkas")
        println("9. Ekspor Pinjaman Aktif ke CSV")
        println("0. Keluar")
        pilihan = scanner.safeNextInt("Pilih menu: ")

        // --- Proses Pilihan User ---
        when (pilihan) {
            1 -> menuKelolaBuku(scanner, catalogService) // <-- PANGGIL SUB-MENU BUKU
            2 -> { // Contoh sub-menu Anggota (belum dibuat fungsinya)
                println("\n--- SUB-MENU KELOLA ANGGOTA ---")
                println("1. Lihat Semua Anggota")
                println("2. Tambah Anggota Baru")
                println("0. Kembali")
                print("Pilih: "); val sub = scanner.nextLine()
                when(sub) {
                    "1" -> memberService.lihatSemuaAnggota()
                    "2" -> memberService.tambahAnggota(scanner)
                }
            }
            3 -> circulationService.pinjamBuku(scanner)
            4 -> circulationService.kembalikanBuku(scanner)
            // 5, 6, 7, 8 digeser nomornya
            5 -> circulationService.lihatPinjamanAktif()
            6 -> reservationService.lihatAntrianReservasi()
            7 -> reservationService.menuBuatReservasiManual(scanner) // Pastikan fungsi ini ada di ReservationService
            8 -> circulationService.tampilkanLaporanRingkas()
            9 -> circulationService.eksporPinjamanAktifKeCsv()
            0 -> println("Terima kasih sudah menggunakan sistem AkasiaLib.")
            else -> if (pilihan != 0) println("Pilihan tidak valid.")
        }
    } while (pilihan != 0) // Keluar pakai 0

    scanner.close()
}

/** Fungsi untuk menampilkan sub-menu Kelola Buku */
fun menuKelolaBuku(scanner: Scanner, catalogService: CatalogService) {
    var pilihanSub: Int
    do {
        println("\n--- SUB-MENU KELOLA BUKU ---")
        println("1. Lihat Semua Buku")
        println("2. Tambah Buku Baru (Cetak/Digital/Audio)")
        println("3. Cari Buku")
        println("4. Hapus Buku") // Contoh
        println("0. Kembali ke Menu Utama")
        pilihanSub = scanner.safeNextInt("Pilih sub-menu: ")

        when (pilihanSub) {
            1 -> catalogService.lihatSemuaBuku()
            2 -> catalogService.menuTambahBuku(scanner) // Fungsi ini udah ada
            3 -> println("Fitur Cari Buku belum diimplementasikan.")
            4 -> println("Fitur Hapus Buku belum diimplementasikan.")
            0 -> println("Kembali ke menu utama...")
            else -> if (pilihanSub != 0) println("Pilihan sub-menu tidak valid.")
        }
    } while (pilihanSub != 0) // Loop sampai pilih 0
}

// ===================================================
// DATA MANUAL (Tetap di Main.kt)
// ===================================================
fun tambahDataAwal(
    bukuRepo: InMemoryRepo<Buku, String>,
    anggotaRepo: InMemoryRepo<Anggota, String>,
    peminjamanRepo: InMemoryRepo<Peminjaman, String>
) {
    println("=== Mengisi data awal... ===")

    val buku1 = BukuCetak(bukuRepo.generateId("BK"), "Laskar Pelangi", "Andrea Hirata", 2005, KategoriBuku.FIKSI, 529, 5)
    val buku2 = BukuCetak(bukuRepo.generateId("BK"), "Bumi Manusia", "Pramoedya A. Toer", 1980, KategoriBuku.FIKSI, 535, 2)
    val buku3 = BukuDigital(bukuRepo.generateId("BK"), "Belajar Kotlin", "Google", 2024, KategoriBuku.TEKNOLOGI, 2.5, FormatDigital.PDF)
    val buku4 = BukuCetak(bukuRepo.generateId("BK"), "Cantik Itu Luka", "Eka Kurniawan", 2002, KategoriBuku.FIKSI, 480, 0)
    val buku5 = BukuDigital(bukuRepo.generateId("BK"), "Belajar Phyton", "Google", 2017, KategoriBuku.TEKNOLOGI, 12.3, FormatDigital.PDF)

    bukuRepo.save(buku1)
    bukuRepo.save(buku2)
    bukuRepo.save(buku3)
    bukuRepo.save(buku4)
    bukuRepo.save(buku5)

    val a1 = Anggota(anggotaRepo.generateId("AG"), "Rizma (Regular)", TierAnggota.REGULAR)
    val a2 = Anggota(anggotaRepo.generateId("AG"), "Dina (Premium)", TierAnggota.PREMIUM)
    val a3 = Anggota(anggotaRepo.generateId("AG"), "Admin (Staff)", TierAnggota.STAFF)
    val a4 = Anggota(anggotaRepo.generateId("AG"), "Doni (Regular)", TierAnggota.REGULAR)

    anggotaRepo.save(a1)
    anggotaRepo.save(a2)
    anggotaRepo.save(a3)
    anggotaRepo.save(a4)

    val tanggalHariIni = LocalDate.now()
    val pinjamanTelat = Peminjaman(
        id = peminjamanRepo.generateId("PM"),
        anggota = a1,
        buku = buku1,
        tanggalPinjam = tanggalHariIni.minusDays(10),
        tanggalJatuhTempo = tanggalHariIni.minusDays(3),
        status = StatusPeminjaman.DIPINJAM
    )

    peminjamanRepo.save(pinjamanTelat)
    buku1.stok -= 1
    bukuRepo.save(buku1)

    println("Data awal berhasil dimuat!")
    /*println("(!) SKENARIO UJI: 1 pinjaman telat 3 hari dibuat untuk ${a1.nama} (ID: ${pinjamanTelat.id}).")*/
}

fun login(scanner: Scanner): Boolean {
    println("\n--- LOGIN AKASIALIB ---")
    print("Username: "); val username = scanner.nextLine()
    print("Password: "); val password = scanner.nextLine()

    val userData = users[username]
    if (userData != null && userData.first == password) {
        userAktif = username       // Simpan username
        userAktifRole = userData.second // Simpan role
        println("Login berhasil! Selamat datang, ${userAktif} (Role: ${userAktifRole}).")
        return true
    } else {
        println("Login gagal. Username atau password salah.")
        userAktif = null // Reset jika gagal
        userAktifRole = null // Reset jika gagal
        return false
    }
}