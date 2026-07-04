package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.dao.FarmerWithTransactions
import com.example.data.entity.FarmerEntity
import com.example.data.entity.TransactionRecordEntity
import com.example.data.repository.AccountRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("isa_almiqdad_prefs", Context.MODE_PRIVATE)
    private val repository: AccountRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AccountRepository(database.accountDao())
    }

    // Hourly rate state (Yemeni Rial)
    private val _hourlyRate = MutableStateFlow(sharedPrefs.getFloat("hourly_rate", 5000f).toDouble())
    val hourlyRate: StateFlow<Double> = _hourlyRate.asStateFlow()

    // All farmers with their transactions from database
    val farmers: StateFlow<List<FarmerWithTransactions>> = repository.allFarmersWithTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected farmer ID for detail screen
    private val _selectedFarmerId = MutableStateFlow<Long?>(null)
    val selectedFarmerId: StateFlow<Long?> = _selectedFarmerId.asStateFlow()

    // Selected farmer's detail
    val selectedFarmerDetail: StateFlow<FarmerWithTransactions?> = _selectedFarmerId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getFarmerWithTransactions(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun selectFarmer(farmerId: Long?) {
        _selectedFarmerId.value = farmerId
    }

    fun updateHourlyRate(newRate: Double) {
        _hourlyRate.value = newRate
        sharedPrefs.edit().putFloat("hourly_rate", newRate.toFloat()).apply()
    }

    fun addFarmer(name: String, phoneNumber: String) {
        viewModelScope.launch {
            val phone = if (phoneNumber.isBlank()) "000000" else phoneNumber
            val farmer = FarmerEntity(name = name, phoneNumber = phone)
            repository.insertFarmer(farmer)
        }
    }

    fun deleteFarmer(farmer: FarmerEntity) {
        viewModelScope.launch {
            repository.deleteFarmer(farmer)
            if (_selectedFarmerId.value == farmer.id) {
                _selectedFarmerId.value = null
            }
        }
    }

    fun addTransaction(farmerId: Long, type: String, value: Double) {
        viewModelScope.launch {
            val rate = _hourlyRate.value
            val totalCost = if (type == "رية ماء") {
                value * rate
            } else {
                value
            }
            val transaction = TransactionRecordEntity(
                farmerId = farmerId,
                type = type,
                value = value,
                totalCost = totalCost
            )
            repository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionRecordEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}
