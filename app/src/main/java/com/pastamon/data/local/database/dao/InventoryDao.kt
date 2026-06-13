package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pastamon.data.local.database.entities.InventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class InventoryDao {

    @Transaction
    open suspend fun setItemQuantity(itemId: String, quantity: Int) {
        val existing = getByItemId(itemId)
        if (existing != null) {
            updateQuantityByItemId(itemId, quantity)
        } else {
            insertNew(itemId, quantity)
        }
    }

    /**
     * Adds [amount] of an item, creating the row if the item isn't in the inventory yet.
     */
    @Transaction
    open suspend fun addItem(itemId: String, amount: Int) {
        val existing = getByItemId(itemId)
        if (existing != null) {
            addQuantity(itemId, amount)
        } else {
            insertNew(itemId, amount)
        }
    }

    @Query("SELECT * FROM inventory")
    abstract fun getAll(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory")
    abstract suspend fun getAllSync(): List<InventoryEntity>

    @Query("SELECT * FROM inventory WHERE id = :id")
    abstract suspend fun getById(id: Long): InventoryEntity?

    @Query("SELECT * FROM inventory WHERE itemId = :itemId")
    abstract suspend fun getByItemId(itemId: String): InventoryEntity?

    @Query("SELECT * FROM inventory WHERE itemId = :itemId")
    abstract fun getByItemIdFlow(itemId: String): Flow<InventoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(item: InventoryEntity): Long

    /**
     * Inserts a new row letting SQLite assign the id. Unlike [insert] with id = 0,
     * this never replaces an existing row (the entity's id is not auto-generated).
     */
    @Query("INSERT INTO inventory (itemId, quantity) VALUES (:itemId, :quantity)")
    abstract suspend fun insertNew(itemId: String, quantity: Int)

    @Update
    abstract suspend fun update(item: InventoryEntity)

    @Delete
    abstract suspend fun delete(item: InventoryEntity)

    @Query("UPDATE inventory SET quantity = :quantity WHERE id = :id")
    abstract suspend fun updateQuantity(id: Long, quantity: Int)

    @Query("UPDATE inventory SET quantity = :quantity WHERE itemId = :itemId")
    abstract suspend fun updateQuantityByItemId(itemId: String, quantity: Int)

    @Query("UPDATE inventory SET quantity = quantity + :amount WHERE itemId = :itemId")
    abstract suspend fun addQuantity(itemId: String, amount: Int)

    @Query("UPDATE inventory SET quantity = quantity - :amount WHERE itemId = :itemId AND quantity >= :amount")
    abstract suspend fun removeQuantity(itemId: String, amount: Int): Int

    @Query("DELETE FROM inventory WHERE itemId = :itemId")
    abstract suspend fun deleteByItemId(itemId: String)

    @Query("DELETE FROM inventory WHERE quantity <= 0")
    abstract suspend fun deleteEmptyItems()

    @Query("DELETE FROM inventory")
    abstract suspend fun deleteAll()
}
