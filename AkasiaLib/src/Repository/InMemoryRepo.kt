package repository

import model.Identifiable

interface Repository<T, ID> {
    fun save(entity: T): T
    fun findById(id: ID): T?
    fun findAll(): List<T>
    fun deleteById(id: ID): Boolean
    fun generateId(prefix: String): ID
}

class InMemoryRepo<T, ID>(
    private val entityName: String
) : Repository<T, ID> where T : Identifiable<ID> {

    private val data = mutableMapOf<ID, T>()
    private var counter = 0

    @Suppress("UNCHECKED_CAST")
    override fun generateId(prefix: String): ID {
        counter++
        val idStr = "%s%03d".format(prefix, counter) // BK001, BK002, dst
        return idStr as ID
    }

    override fun save(entity: T): T {
        data[entity.id] = entity
        println("[$entityName] Saved: ${entity.id}")
        return entity
    }

    override fun findById(id: ID): T? = data[id]

    override fun findAll(): List<T> = data.values.toList()

    override fun deleteById(id: ID): Boolean = data.remove(id) != null

    fun clearAndReset() {
        data.clear()
        counter = 0
    }
}