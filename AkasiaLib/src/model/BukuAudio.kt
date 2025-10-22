package model

// (Pastikan package model sudah benar)

data class BukuAudio(
    override val id: String,
    override val judul: String,
    override val penulis: String, // Atau bisa juga 'pembaca'
    override val tahunTerbit: Int,
    override val kategori: KategoriBuku,
    val durasiMenit: Int, // Properti baru
    val narrator: String // Properti baru
) : Buku(id, judul, penulis, tahunTerbit, kategori) {

    override fun info(): String {
        return "[AUDIO] $id: $judul oleh $narrator ($tahunTerbit). Durasi: $durasiMenit menit"
    }
    // Tidak override isFisik() -> jadi false (non-fisik)
}