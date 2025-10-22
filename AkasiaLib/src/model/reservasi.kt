package model

import java.time.LocalDateTime

// Data class untuk mencatat Reservasi/Antrian Buku
// Tambahkan implementasi Identifiable<String>
data class Reservasi(
    override val id: String, // 'override' wajib ditambahkan
    val idBuku: String,
    val idAnggota: String,
    val waktuReservasi: LocalDateTime
) : Identifiable<String> // Mewarisi Identifiable