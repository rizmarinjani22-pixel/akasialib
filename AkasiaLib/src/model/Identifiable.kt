package model

// Interface yang memaksa semua model yang disimpan memiliki ID
interface Identifiable<ID> {
    val id: ID
}