fun main() {
    val user = setUser("Rizma", 19)
    println(user)
    printUser(name = "Rizma")
}

fun setUser(name: String, age: Int) = "Your name is $name and age is $age year old"

fun printUser(name: String) {
    println("Your name is $name")
}
