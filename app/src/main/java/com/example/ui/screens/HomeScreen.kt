package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import android.content.Context
import android.content.Intent
import android.widget.Toast
import java.text.SimpleDateFormat
import com.example.R
import com.example.data.dao.FarmerWithTransactions
import com.example.data.entity.FarmerEntity
import com.example.ui.theme.TealPrimary
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    farmers: List<FarmerWithTransactions>,
    hourlyRate: Double,
    onFarmerSelected: (Long) -> Unit,
    onAddFarmer: (String, String) -> Unit,
    onDeleteFarmer: (FarmerEntity) -> Unit,
    onUpdateHourlyRate: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    
    // Dialog for deleting a farmer
    var farmerToDelete by remember { mutableStateOf<FarmerEntity?>(null) }

    // Filter farmers by search query (name or phone number)
    val filteredFarmers = remember(farmers, searchQuery) {
        if (searchQuery.isBlank()) {
            farmers
        } else {
            farmers.filter {
                it.farmer.name.contains(searchQuery, ignoreCase = true) ||
                it.farmer.phoneNumber.contains(searchQuery)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            onClick = { showRateDialog = true },
                            modifier = Modifier.testTag("rate_settings_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.rate_settings_title),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "سعر الساعة: ${hourlyRate.toInt()} ر.ي",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(
                        onClick = {
                            if (farmers.isEmpty()) {
                                Toast.makeText(context, "لا توجد بيانات لتصديرها حالياً!", Toast.LENGTH_LONG).show()
                            } else {
                                exportDataToText(context, farmers)
                            }
                        },
                        modifier = Modifier.testTag("top_export_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "تصدير نسخة احتياطية",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    IconButton(
                        onClick = { showRateDialog = true },
                        modifier = Modifier.testTag("top_settings_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = stringResource(R.string.rate_settings_title),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("add_farmer_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_farmer_title)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.add_farmer_title),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("search_farmer_input"),
                placeholder = { Text("ابحث عن مزارع / رعوي...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "مسح"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Financial Summary Card (Only shown if we have farmers)
            if (farmers.isNotEmpty()) {
                val totalHoursSum = farmers.sumOf { it.totalHours }
                val totalDebtSum = farmers.sumOf { it.totalDebt }
                val paidAmountSum = farmers.sumOf { it.paidAmount }
                val remainingDebtSum = farmers.sumOf { it.remainingDebt }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("financial_summary_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = "الملخص المالي العام",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "الملخص المالي العام للماكينة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Total Debt
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "إجمالي الديون",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.getDefault(), "%,.0f ر.ي", totalDebtSum),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            // Total Paid
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "إجمالي الواصل",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.getDefault(), "%,.0f ر.ي", paidAmountSum),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            // Total Remaining
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "المتبقي الكلي",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.getDefault(), "%,.0f ر.ي", remainingDebtSum),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "إجمالي ساعات التشغيل: ${String.format(Locale.getDefault(), "%.1f", totalHoursSum)} ساعة",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (filteredFarmers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.size(96.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "لا توجد نتائج تطابق البحث" else stringResource(R.string.empty_state_text),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredFarmers, key = { it.farmer.id }) { item ->
                        val debtColor = if (item.remainingDebt > 0) {
                            MaterialTheme.colorScheme.error
                        } else if (item.remainingDebt < 0) {
                            MaterialTheme.colorScheme.secondary // negative debt means credit
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        ElevatedCard(
                            onClick = { onFarmerSelected(item.farmer.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .testTag("farmer_card_${item.farmer.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = { onFarmerSelected(item.farmer.id) },
                                            onLongClick = { farmerToDelete = item.farmer }
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Circular Avatar with first letter
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = item.farmer.name.take(1).uppercase(Locale.getDefault()),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.farmer.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = item.farmer.phoneNumber,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.remaining_debt,
                                                String.format(Locale.getDefault(), "%,.0f", item.remainingDebt)
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = debtColor
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "ساعات: ${String.format(Locale.getDefault(), "%.1f", item.totalHours)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "تفاصيل",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                
                                // Decorative tiny colored stripe on the side
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(5.dp)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                                        .background(
                                            if (item.remainingDebt > 0) MaterialTheme.colorScheme.error 
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Farmer Dialog
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var isNameError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.add_farmer_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) isNameError = false
                        },
                        label = { Text(stringResource(R.string.farmer_name_label)) },
                        isError = isNameError,
                        supportingText = {
                            if (isNameError) {
                                Text("الاسم مطلوب")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_farmer_name_input"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(stringResource(R.string.phone_label)) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_farmer_phone_input"),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            isNameError = true
                        } else {
                            onAddFarmer(name, phone)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("dialog_confirm_add_farmer")
                ) {
                    Text(stringResource(R.string.add))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    modifier = Modifier.testTag("dialog_cancel_add_farmer")
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Hourly Rate Configuration Dialog
    if (showRateDialog) {
        var rateText by remember { mutableStateOf(hourlyRate.toInt().toString()) }
        var isError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.rate_settings_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = {
                            rateText = it
                            isError = it.toDoubleOrNull() == null || it.toDouble() <= 0
                        },
                        label = { Text(stringResource(R.string.rate_label)) },
                        isError = isError,
                        supportingText = {
                            if (isError) {
                                Text("يرجى إدخال مبلغ صحيح أكبر من الصفر")
                            }
                        },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hourly_rate_input"),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = rateText.toDoubleOrNull()
                        if (parsed != null && parsed > 0) {
                            onUpdateHourlyRate(parsed)
                            showRateDialog = false
                        } else {
                            isError = true
                        }
                    },
                    modifier = Modifier.testTag("dialog_confirm_rate")
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRateDialog = false },
                    modifier = Modifier.testTag("dialog_cancel_rate")
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Delete Farmer Confirmation Dialog
    farmerToDelete?.let { farmer ->
        AlertDialog(
            onDismissRequest = { farmerToDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.confirm_delete),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Text(
                    text = "${stringResource(R.string.delete_farmer_confirm)}\n\nالاسم: ${farmer.name}",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFarmer(farmer)
                        farmerToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("dialog_confirm_delete_farmer")
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { farmerToDelete = null },
                    modifier = Modifier.testTag("dialog_cancel_delete_farmer")
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

fun exportDataToText(context: Context, farmers: List<FarmerWithTransactions>) {
    val builder = StringBuilder()
    builder.append("📊 **نسخة احتياطية - ماكينة عيسى المقداد 775225762** 📊\n")
    builder.append("تاريخ التصدير: ${SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.forLanguageTag("ar")).format(Date())}\n")
    builder.append("--------------------------------------------------\n\n")

    val totalHoursSum = farmers.sumOf { it.totalHours }
    val totalDebtSum = farmers.sumOf { it.totalDebt }
    val paidAmountSum = farmers.sumOf { it.paidAmount }
    val remainingDebtSum = farmers.sumOf { it.remainingDebt }

    builder.append("📈 **الملخص المالي العام للماكينة:**\n")
    builder.append("• إجمالي ساعات التشغيل: ${String.format(Locale.getDefault(), "%.1f", totalHoursSum)} ساعة\n")
    builder.append("• إجمالي ديون المزارعين: ${String.format(Locale.getDefault(), "%,.0f", totalDebtSum)} ر.ي\n")
    builder.append("• إجمالي الواصل المستلم: ${String.format(Locale.getDefault(), "%,.0f", paidAmountSum)} ر.ي\n")
    builder.append("• المتبقي الكلي المطلوب: ${String.format(Locale.getDefault(), "%,.0f", remainingDebtSum)} ر.ي\n")
    builder.append("--------------------------------------------------\n\n")

    builder.append("👥 **كشوفات حسابات المزارعين بالتفصيل:**\n\n")

    farmers.forEachIndexed { index, item ->
        builder.append("${index + 1}. **الاسم:** ${item.farmer.name}\n")
        builder.append("   • **الهاتف:** ${item.farmer.phoneNumber.ifBlank { "غير مسجل" }}\n")
        builder.append("   • **إجمالي الساعات:** ${String.format(Locale.getDefault(), "%.1f", item.totalHours)} ساعة\n")
        builder.append("   • **إجمالي الدين:** ${String.format(Locale.getDefault(), "%,.0f", item.totalDebt)} ر.ي\n")
        builder.append("   • **الواصل:** ${String.format(Locale.getDefault(), "%,.0f", item.paidAmount)} ر.ي\n")
        builder.append("   • **الباقي عنده:** ${String.format(Locale.getDefault(), "%,.0f", item.remainingDebt)} ر.ي\n")
        
        if (item.transactions.isNotEmpty()) {
            builder.append("   • **سجل العمليات الأخير:**\n")
            item.transactions.sortedBy { it.timestamp }.forEach { tx ->
                val dateStr = SimpleDateFormat("yyyy/MM/dd hh:mm a", Locale.forLanguageTag("ar")).format(Date(tx.timestamp))
                if (tx.type == "رية ماء") {
                    builder.append("     - [رية] $dateStr: ${tx.value} ساعة (تكلفة: ${String.format(Locale.getDefault(), "%,.0f", tx.totalCost)} ر.ي)\n")
                } else {
                    builder.append("     - [واصل] $dateStr: تم دفع ${String.format(Locale.getDefault(), "%,.0f", tx.value)} ر.ي\n")
                }
            }
        } else {
            builder.append("   • لا توجد عمليات مسجلة مسبقاً.\n")
        }
        builder.append("\n--------------------------------------------------\n\n")
    }

    builder.append("تطبيق ماكينة عيسى المقداد 775225762 يعمل دون إنترنت ويحفظ البيانات بأمان محلياً.")

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية - ماكينة عيسى المقداد")
        putExtra(Intent.EXTRA_TEXT, builder.toString())
    }
    context.startActivity(Intent.createChooser(shareIntent, "تصدير نسخة احتياطية"))
}
