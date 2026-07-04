package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.dao.FarmerWithTransactions
import com.example.data.entity.TransactionRecordEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDetailScreen(
    farmerDetail: FarmerWithTransactions?,
    onBack: () -> Unit,
    onAddTransaction: (String, Double) -> Unit,
    onDeleteTransaction: (TransactionRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // Enforce RTL layout for Arabic
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val context = LocalContext.current

        if (farmerDetail == null) {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@CompositionLocalProvider
        }

        val farmer = farmerDetail.farmer
        val transactions = farmerDetail.transactions.sortedByDescending { it.timestamp }
        val totalHours = farmerDetail.totalHours
        val totalDebt = farmerDetail.totalDebt
        val paidAmount = farmerDetail.paidAmount
        val remainingDebt = farmerDetail.remainingDebt

        var hoursInput by remember { mutableStateOf("") }
        var paymentInput by remember { mutableStateOf("") }

        // WhatsApp Share function
        val shareToWhatsApp: () -> Unit = {
            val message = """
                مرحباً يا ${farmer.name}،
                كشف حسابك الحالي من ماكينة عيسى المقداد 💧:
                -------------------------------
                🔹 إجمالي الساعات: ${String.format(Locale.getDefault(), "%.1f", totalHours)} ساعة
                🔹 الدين الكامل: ${String.format(Locale.getDefault(), "%,.0f", totalDebt)} ريال
                🟢 الواصل المالي: ${String.format(Locale.getDefault(), "%,.0f", paidAmount)} ريال
                🔴 المتبقي عليك (الباقي عنده): ${String.format(Locale.getDefault(), "%,.0f", remainingDebt)} ريال
                -------------------------------
                يرجى مراجعة الحساب والسداد في أقرب وقت متاح. شكراً لكم.
            """.trimIndent()

            val cleanPhone = farmer.phoneNumber.replace("+", "").replace(" ", "")
            val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(message)}"
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(url)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, context.getString(R.string.share_error_msg), Toast.LENGTH_LONG).show()
            }
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = farmer.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = shareToWhatsApp,
                            modifier = Modifier.testTag("detail_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "مشاركة واتساب",
                                tint = Color(0xFF25D366) // Classic WhatsApp Green
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
            ) {
                // Overview Stats Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // First Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatWidget(
                                label = stringResource(R.string.total_hours_label),
                                value = stringResource(R.string.hours_suffix, String.format(Locale.getDefault(), "%.1f", totalHours)),
                                modifier = Modifier.weight(1f)
                            )
                            StatWidget(
                                label = stringResource(R.string.total_debt_label),
                                value = stringResource(R.string.currency_suffix, String.format(Locale.getDefault(), "%,.0f", totalDebt)),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f))
                        // Second Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatWidget(
                                label = stringResource(R.string.paid_amount_label),
                                value = stringResource(R.string.currency_suffix, String.format(Locale.getDefault(), "%,.0f", paidAmount)),
                                valueColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            StatWidget(
                                label = stringResource(R.string.remaining_debt_label),
                                value = stringResource(R.string.currency_suffix, String.format(Locale.getDefault(), "%,.0f", remainingDebt)),
                                valueColor = if (remainingDebt > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Add Irrigation Hours Action Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = hoursInput,
                        onValueChange = { hoursInput = it },
                        label = { Text(stringResource(R.string.add_hours_placeholder)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hours_input_field"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val hrs = hoursInput.toDoubleOrNull()
                            if (hrs != null && hrs > 0) {
                                onAddTransaction("رية ماء", hrs)
                                hoursInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("add_hours_button")
                    ) {
                        Text(stringResource(R.string.add_irrigation), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary)
                    }
                }

                // Add Payment Action Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = paymentInput,
                        onValueChange = { paymentInput = it },
                        label = { Text(stringResource(R.string.add_payment_placeholder)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("payment_input_field"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val pay = paymentInput.toDoubleOrNull()
                            if (pay != null && pay > 0) {
                                onAddTransaction("واصل مالي", pay)
                                paymentInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("add_payment_button")
                    ) {
                        Text(stringResource(R.string.get_money), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chronology Title
                Text(
                    text = stringResource(R.string.detailed_history_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // List of Transactions
                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_operations),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(transactions, key = { it.id }) { rec ->
                            val isWater = rec.type == "رية ماء"
                            val cardBg = if (isWater) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            }
                            val iconColor = if (isWater) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                            val titleText = if (isWater) {
                                "رية ماء: ${String.format(Locale.getDefault(), "%.1f", rec.value)} ساعة"
                            } else {
                                "واصل مالي: ${String.format(Locale.getDefault(), "%,.0f", rec.value)} ريال"
                            }

                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transaction_item_${rec.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isWater) Icons.Default.WaterDrop else Icons.Default.MonetizationOn,
                                        contentDescription = rec.type,
                                        tint = iconColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = titleText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = formatDateTime(rec.timestamp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.currency_suffix, String.format(Locale.getDefault(), "%,.0f", rec.totalCost)),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isWater) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Delete/Trash button to delete erroneous record
                                    IconButton(
                                        onClick = { onDeleteTransaction(rec) },
                                        modifier = Modifier.testTag("delete_transaction_${rec.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف العملية",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatWidget(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.forLanguageTag("ar"))
    return sdf.format(Date(timestamp))
}
