package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM order_drafts ORDER BY id DESC")
    fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM order_drafts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<OrderEntity>)

    @Update
    suspend fun update(entity: OrderEntity)

    @Query("SELECT * FROM order_drafts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): OrderEntity?

    @Query("DELETE FROM order_drafts")
    suspend fun deleteAll()
}
