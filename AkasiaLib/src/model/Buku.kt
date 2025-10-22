package model

// Enum untuk kategori buku
enum class KategoriBuku {
    FIKSI, NON_FIKSI, TEKNOLOGI, SAINS, SEJARAH,SELF_HALF, LAINNYA
}

// FUNGSI BARU UNTUK KONVERSI DARI STRING (untuk input CLI)
fun String.toKategoriBuku(): KategoriBuku {
    return try {
        // Mencoba konversi ke KategoriBuku, mengabaikan spasi dan kapitalisasi
        // Penting: Enum names di Kotlin harus sesuai (contoh: NON_FIKSI)
        KategoriBuku.valueOf(this.uppercase().replace(" ", "_"))
    } catch (e: IllegalArgumentException) {
        // Jika input tidak valid, kembalikan default
        KategoriBuku.FIKSI
    }
}


// Kelas abstrak dasar untuk semua jenis buku.
abstract class Buku(
    override val id: String, // Mengimplementasikan Identifiable
    open val judul: String,
    open val penulis: String,
    open val tahunTerbit: Int,
    open val kategori: KategoriBuku // Tipe data KategoriBuku (Enum)
) : Identifiable<String> {
    abstract fun info(): String
    open fun isFisik(): Boolean = false
}