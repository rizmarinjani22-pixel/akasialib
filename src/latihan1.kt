import kotlin.times

class Mobil { // class
    var warna :String = "merah"
    var kecepatan : Int = 0


    // methode atau fungsi, ga boleh pake spasi
    fun jalan(){
        // void = tanpa feedback
        println("mobil anda memiliki kecepatan $kecepatan Km/jam, warna mobil $warna")
    }
    fun berhenti (){
        println("mobil berhenti")
    }
}

// menggunakan konstraktor
class Mahasiswa (
    val nama : String,
    val nim : String,
    val jurusan : String,
    val nilaiTugas : Double,
    val nilaiUjian : Double,
) {
    init {
        if (nim.length < 6) {
            println("NIM tidak valid, jumlah karakter kurang dari 6.")
        } else {
            println("Perkenalkan saya Mahasiswa dengan Nama $nama, NIM $nim, Jurusan $jurusan")
        }
    }
    fun hitungaNilaiAkhir(): Double {
        val nilaiAkhir = (nilaiUjian*0.4) + (nilaiTugas*0.4)
        return nilaiAkhir
    }
    fun tampilkanData(){
        println("Nilai anda $nama adalah ${hitungaNilaiAkhir()}")
    }
    fun tentukanGrade(): Char {
        var nilaiAkhir = hitungaNilaiAkhir()
        return when {
            nilaiAkhir >= 85-> 'A'
            nilaiAkhir >= 70 -> 'B'
            nilaiAkhir >= 55 -> 'C'
            nilaiAkhir >= 40 -> 'D'
            else -> 'E'
        }
    }
    fun infoMahasiswa(){
        println("Nama : $nama|Nim : $nim|Jurusan $jurusan")
        println("Nilai Akhir: ${hitungaNilaiAkhir()} |Grade: ${tentukanGrade()}")
        println("---------------------------------")
    }
    fun evaluasiKelulusan(){
        if (hitungaNilaiAkhir() < 60) {
            println("Tidak Lulus")
        }else{
            println("Lulus")
        }
    }

}


//kalo object huruf kecil kalo class huruf besar

fun main() { // objek
//    var mobil1 = Mobil() // perintah untuk membuat objek
//    mobil1.kecepatan = 100
//    mobil1.warna= "Hijau"
//    mobil1.jalan()
//    mobil1.berhenti()
//
//    var mobil2 = Mobil()
//    mobil2.kecepatan = 90
//    mobil2.warna= "kuning"
//    mobil2.jalan()
//    mobil2.berhenti()
//
//    var mobil3 = Mobil()
//    mobil3.kecepatan = 85
//    mobil3.warna= "abu abu"
//    mobil3.jalan()
//    mobil3.berhenti()

    val mhs1 = Mahasiswa(nama = "rizma", nim = "2244443043", jurusan = "Teknik Infromatika", nilaiTugas = 98.3, nilaiUjian = 95.5)
    mhs1.infoMahasiswa()
    mhs1.evaluasiKelulusan()
    mhs1.tentukanGrade()
    mhs1.tampilkanData()
    val mhs2 = Mahasiswa(nama = "shreya", nim = "32256789653", jurusan = "teknik informatika", nilaiTugas = 55.5, nilaiUjian = 45.7)
    mhs2.infoMahasiswa()
    mhs2.evaluasiKelulusan()
    mhs2.tentukanGrade()
    mhs2.tampilkanData()
}