package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.screens.FarmerDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val selectedFarmerId by viewModel.selectedFarmerId.collectAsState()
                    val selectedFarmerDetail by viewModel.selectedFarmerDetail.collectAsState()
                    val farmers by viewModel.farmers.collectAsState()
                    val hourlyRate by viewModel.hourlyRate.collectAsState()

                    // Native physical back handler
                    BackHandler(enabled = selectedFarmerId != null) {
                        viewModel.selectFarmer(null)
                    }

                    AnimatedContent(
                        targetState = selectedFarmerId,
                        transitionSpec = {
                            fadeIn().togetherWith(fadeOut())
                        },
                        label = "screen_transition",
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) { currentFarmerId ->
                        if (currentFarmerId == null) {
                            HomeScreen(
                                farmers = farmers,
                                hourlyRate = hourlyRate,
                                onFarmerSelected = { viewModel.selectFarmer(it) },
                                onAddFarmer = { name, phone -> viewModel.addFarmer(name, phone) },
                                onDeleteFarmer = { viewModel.deleteFarmer(it) },
                                onUpdateHourlyRate = { viewModel.updateHourlyRate(it) }
                            )
                        } else {
                            FarmerDetailScreen(
                                farmerDetail = selectedFarmerDetail,
                                onBack = { viewModel.selectFarmer(null) },
                                onAddTransaction = { type, value -> viewModel.addTransaction(currentFarmerId, type, value) },
                                onDeleteTransaction = { viewModel.deleteTransaction(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
