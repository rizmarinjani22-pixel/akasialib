package model

// Enum untuk tier keanggotaan
enum class TierAnggota {
    REGULAR, PREMIUM, STAFF
}

data class Anggota(
    override val id: String, // 'override' wajib ditambahkan
    val nama: String,
    val tier: TierAnggota,
    var statusAktif: Boolean = true
) : Identifiable<String> { // Mewarisi Identifiable

    // Enkapsulasi: Menentukan batas pinjaman berdasarkan tier
    fun getBatasPinjam(): Int {
        return when (tier) {
            TierAnggota.REGULAR -> 2
            TierAnggota.PREMIUM -> 5
            TierAnggota.STAFF -> 10
        }
    }
}