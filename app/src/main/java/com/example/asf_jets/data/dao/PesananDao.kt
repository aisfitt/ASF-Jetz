package com.example.asf_jets.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.asf_jets.data.model.PesananModel

@Dao
interface PesananDao {
    @Query("SELECT * FROM pesanan WHERE username = :username ORDER BY waktu DESC")
    suspend fun getByUsername(username: String): List<PesananModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(data: List<PesananModel>)

    @Query("UPDATE pesanan SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: Int)

    @Query("DELETE FROM pesanan WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pesanan WHERE username = :username")
    suspend fun deleteByUsername(username: String)
}