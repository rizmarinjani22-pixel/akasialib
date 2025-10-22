package model

// Data class untuk Buku Cetak
data class BukuCetak(
    override val id: String,
    override val judul: String,
    override val penulis: String,
    override val tahunTerbit: Int,
    override val kategori: KategoriBuku,
    val jumlahHalaman: Int,
    var stok: Int
) : Buku(id, judul, penulis, tahunTerbit, kategori) {

    override fun info(): String {
        return "Buku Cetak: $judul oleh $penulis ($tahunTerbit). Stok: $stok"
    }

    override fun isFisik(): Boolean = true
}