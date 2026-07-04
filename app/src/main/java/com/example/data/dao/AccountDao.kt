package com.example.data.dao

import androidx.room.*
import com.example.data.entity.FarmerEntity
import com.example.data.entity.TransactionRecordEntity
import kotlinx.coroutines.flow.Flow

data class FarmerWithTransactions(
    @Embedded val farmer: FarmerEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "farmerId"
    )
    val transactions: List<TransactionRecordEntity>
) {
    // Calculates summary statistics based on transaction history
    val totalHours: Double get() = transactions.filter { it.type == "رية ماء" }.sumOf { it.value }
    val totalDebt: Double get() = transactions.filter { it.type == "رية ماء" }.sumOf { it.totalCost }
    val paidAmount: Double get() = transactions.filter { it.type == "واصل مالي" }.sumOf { it.value }
    val remainingDebt: Double get() = totalDebt - paidAmount
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM farmers ORDER BY name ASC")
    fun getAllFarmersFlow(): Flow<List<FarmerEntity>>

    @Transaction
    @Query("SELECT * FROM farmers ORDER BY name ASC")
    fun getAllFarmersWithTransactionsFlow(): Flow<List<FarmerWithTransactions>>

    @Transaction
    @Query("SELECT * FROM farmers WHERE id = :farmerId LIMIT 1")
    fun getFarmerWithTransactionsFlow(farmerId: Long): Flow<FarmerWithTransactions?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: FarmerEntity): Long

    @Delete
    suspend fun deleteFarmer(farmer: FarmerEntity)

    @Update
    suspend fun updateFarmer(farmer: FarmerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionRecordEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: TransactionRecordEntity)
}
