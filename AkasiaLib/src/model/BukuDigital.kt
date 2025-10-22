package model

// Enum untuk format file digital
enum class FormatDigital {
    PDF, EPUB, MOBI
}

// Data class untuk Buku Digital
data class BukuDigital(
    override val id: String,
    override val judul: String,
    override val penulis: String,
    override val tahunTerbit: Int,
    override val kategori: KategoriBuku,
    val ukuranFileMb: Double,
    val formatDigital: FormatDigital
) : Buku(id, judul, penulis, tahunTerbit, kategori) {

    override fun info(): String {
        return "Buku Digital: $judul oleh $penulis ($tahunTerbit). Format: $formatDigital (${ukuranFileMb} MB)"
    }
}