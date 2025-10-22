package service // Sesuai nama folder

import model.*
import repository.Repository
import Main.main.safeNextInt
import java.util.Scanner

class MemberService(
    private val anggotaRepo: Repository<Anggota, String>
) {
    fun tambahAnggota(scanner: Scanner) {
        println("\n--- Tambah Anggota ---")
        print("Nama: "); val nama = scanner.nextLine()
        println("Pilih Tier Anggota:")
        println("1. REGULAR")
        println("2. PREMIUM")
        println("3. STAFF")
        print("Masukkan pilihan (misal: '1', '2', atau 'STAFF'): ")
        val tierInput = scanner.nextLine()
        val tier: TierAnggota = when (tierInput.uppercase()) {
            "1", "REGULAR" -> TierAnggota.REGULAR
            "2", "PREMIUM" -> TierAnggota.PREMIUM
            "3" -> TierAnggota.STAFF
            else -> {
                println("Pilihan tidak valid. Menggunakan default: REGULAR.")
                TierAnggota.REGULAR
            }
        }
        val anggota = Anggota(anggotaRepo.generateId("AG"), nama, tier)
        anggotaRepo.save(anggota)
        println("Anggota '${anggota.nama}' dengan tier [${anggota.tier}] berhasil ditambahkan.")
    }

    fun lihatSemuaAnggota() {
        println("\n--- DAFTAR ANGGOTA ---")
        val semuaAnggota = anggotaRepo.findAll()
        if (semuaAnggota.isEmpty()) {
            println("Belum ada anggota.")
        } else {
            semuaAnggota.forEach {
                println("ID: ${it.id} | Nama: ${it.nama} | Tier: [${it.tier}] | Batas Pinjam: ${it.getBatasPinjam()} buku")
            }
        }
    }
}