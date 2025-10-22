package service // Sesuai nama folder

import model.* // Import dari folder model
import repository.Repository //
import Main.main.safeNextDouble // Import extension dari package Main.main
import Main.main.safeNextInt // Import extension dari package Main.main
import repository.InMemoryRepo
import java.util.Scanner

class CatalogService(
    private val bukuRepo: repository.InMemoryRepo<Buku, String>
) {
    fun lihatSemuaBuku() {
        println("\n--- DAFTAR SEMUA BUKU ---")
        val semuaBuku = bukuRepo.findAll()
        if (semuaBuku.isEmpty()) {
            println("Belum ada buku di perpustakaan.")
        } else {
            semuaBuku.forEach { buku ->
                println(buku.info())
                println("-----------------------------")
            }
        }
    }

// Di dalam class CatalogService

    fun menuTambahBuku(scanner: Scanner) {
        println("\n--- Pilih Tipe Buku ---")
        println("1. Buku Cetak")
        println("2. Buku Digital")
        println("3. Buku Audio") // <-- TAMBAH OPSI
        val tipe = scanner.safeNextInt("Pilihan: ")
        when (tipe) {
            1 -> tambahBukuCetak(scanner)
            2 -> tambahBukuDigital(scanner)
            3 -> tambahBukuAudio(scanner) // <-- PANGGIL FUNGSI BARU
            else -> println("Pilihan tidak valid.")
        }
    }

    internal fun tambahBukuAudio(scanner: Scanner) {
        println("\n--- Tambah Buku Audio ---")
        print("Judul: "); val judul = scanner.nextLine()
        print("Penulis/Pembaca: "); val penulis = scanner.nextLine()
        print("Kategori: "); val kategori = scanner.nextLine().toKategoriBuku()
        val tahun = scanner.safeNextInt("Tahun Terbit: ")
        val durasi = scanner.safeNextInt("Durasi (menit): ")
        print("Narrator: "); val narrator = scanner.nextLine()

        val buku = BukuAudio(
            id = bukuRepo.generateId("BK"), // Tetap pakai BK
            judul = judul,
            penulis = penulis,
            tahunTerbit = tahun,
            kategori = kategori,
            durasiMenit = durasi,
            narrator = narrator
        )
        bukuRepo.save(buku)
        println("Buku Audio '${buku.judul}' berhasil ditambahkan.")
    }

    fun cariBuku(query: String): List<Buku> {
        // Ambil semua buku, lalu filter
        return bukuRepo.findAll().filter { buku ->
            // Cek apakah query ada di judul, penulis, atau kategori (ignore case)
            buku.judul.contains(query, ignoreCase = true) ||
                    buku.penulis.contains(query, ignoreCase = true) ||
                    buku.kategori.toString().contains(query, ignoreCase = true) // Enum diubah jadi String
        }
    }


    internal fun tambahBukuCetak(scanner: Scanner) {
        println("\n--- Tambah Buku Cetak ---")
        print("Judul: "); val judul = scanner.nextLine()
        print("Penulis: "); val penulis = scanner.nextLine()
        print("Kategori (FIKSI, TEKNOLOGI, SAINS, dll): "); val kategori = scanner.nextLine().toKategoriBuku()
        val tahun = scanner.safeNextInt("Tahun Terbit: ")
        val halaman = scanner.safeNextInt("Jumlah Halaman: ")
        val stok = scanner.safeNextInt("Stok: ")

        val buku = BukuCetak(bukuRepo.generateId("BK"), judul, penulis, tahun, kategori, halaman, stok)
        bukuRepo.save(buku)

        println("Buku Cetak '${buku.judul}' berhasil ditambahkan.")
    }

    internal fun tambahBukuDigital(scanner: Scanner) {
        println("\n--- Tambah Buku Digital ---")
        print("Judul: "); val judul = scanner.nextLine()
        print("Penulis: "); val penulis = scanner.nextLine()
        print("Kategori (FIKSI, TEKNOLOGI, SAINS, dll): "); val kategori = scanner.nextLine().toKategoriBuku()
        val tahun = scanner.safeNextInt("Tahun Terbit: ")
        val ukuran = scanner.safeNextDouble("Ukuran File (MB): ")
        print("Format (PDF, EPUB, MOBI): "); val formatInput = scanner.nextLine()
        val format = FormatDigital.valueOf(formatInput.uppercase())

        val buku = BukuDigital(bukuRepo.generateId("BK"), judul, penulis, tahun, kategori, ukuran, format)
        bukuRepo.save(buku)

        println("Buku Digital '${buku.judul}' berhasil ditambahkan.")
    }
}