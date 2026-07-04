package com.example.data.repository

import com.example.data.dao.AccountDao
import com.example.data.dao.FarmerWithTransactions
import com.example.data.entity.FarmerEntity
import com.example.data.entity.TransactionRecordEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val accountDao: AccountDao) {

    val allFarmersWithTransactions: Flow<List<FarmerWithTransactions>> =
        accountDao.getAllFarmersWithTransactionsFlow()

    fun getFarmerWithTransactions(farmerId: Long): Flow<FarmerWithTransactions?> {
        return accountDao.getFarmerWithTransactionsFlow(farmerId)
    }

    suspend fun insertFarmer(farmer: FarmerEntity): Long {
        return accountDao.insertFarmer(farmer)
    }

    suspend fun updateFarmer(farmer: FarmerEntity) {
        accountDao.updateFarmer(farmer)
    }

    suspend fun deleteFarmer(farmer: FarmerEntity) {
        accountDao.deleteFarmer(farmer)
    }

    suspend fun insertTransaction(transaction: TransactionRecordEntity): Long {
        return accountDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionRecordEntity) {
        accountDao.deleteTransaction(transaction)
    }
}
