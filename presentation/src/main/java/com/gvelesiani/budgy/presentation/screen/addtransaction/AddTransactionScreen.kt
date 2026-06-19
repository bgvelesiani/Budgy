package com.gvelesiani.budgy.presentation.screen.addtransaction

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gvelesiani.budgy.domain.model.TransactionType
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.gvelesiani.budgy.presentation.components.BudgyButton
import com.gvelesiani.budgy.presentation.components.NumPad
import com.gvelesiani.budgy.presentation.components.toDateString
import com.gvelesiani.budgy.presentation.screen.categories.PRESET_EMOJIS
import com.gvelesiani.budgy.presentation.theme.ExpenseColor
import com.gvelesiani.budgy.presentation.theme.ExpenseColorDim
import com.gvelesiani.budgy.presentation.theme.IncomeColor
import com.gvelesiani.budgy.presentation.theme.IncomeColorDim
import com.gvelesiani.budgy.presentation.theme.LocalCurrencySymbol
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onBack: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currency = LocalCurrencySymbol.current
    val context = LocalContext.current
    val isExpense = state.type == TransactionType.EXPENSE

    LaunchedEffect(state.isSaved) { if (state.isSaved) onBack() }

    val datePicker = remember {
        val cal = Calendar.getInstance()
        DatePickerDialog(context, { _, y, m, d ->
            Calendar.getInstance().also { it.set(y, m, d, 12, 0, 0) }
                .let { viewModel.onDateChange(it.timeInMillis) }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit Transaction" else "Add Transaction", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Type toggle ───────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TransactionType.values().forEach { type ->
                    val selected = state.type == type
                    val isIncome = type == TransactionType.INCOME
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    selected && isIncome -> IncomeColorDim
                                    selected && !isIncome -> ExpenseColorDim
                                    else -> Color.Transparent
                                }
                            )
                            .clickable { viewModel.onTypeChange(type) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                selected && isIncome -> IncomeColor
                                selected && !isIncome -> ExpenseColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // ── Amount display ────────────────────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (state.amount.isEmpty()) "${currency}0.00"
                    else "$currency${state.amount}",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.5).sp,
                    color = if (isExpense) ExpenseColor else IncomeColor,
                    textAlign = TextAlign.Center
                )
            }

            // ── Category pills ────────────────────────────────────────────
            if (state.categories.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.categories.forEach { cat ->
                        val selected = state.selectedCategoryId == cat.id
                        val catColor = Color(cat.color)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) catColor.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .then(
                                    if (selected) Modifier else Modifier
                                )
                                .clickable { viewModel.onCategoryChange(cat.id) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(catColor)
                            )
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) catColor
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // ── Emoji picker ──────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Emoji", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PRESET_EMOJIS) { emoji ->
                        val selected = state.emoji == emoji
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) (if (isExpense) ExpenseColor else IncomeColor).copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .then(
                                    if (selected) Modifier.border(
                                        2.dp,
                                        if (isExpense) ExpenseColor else IncomeColor,
                                        RoundedCornerShape(12.dp)
                                    ) else Modifier
                                )
                                .clickable { viewModel.onEmojiChange(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            // ── Title + date row ──────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                OutlinedTextField(
                    value = state.date.toDateString("MMM dd"),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    modifier = Modifier.width(120.dp),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { datePicker.show() }) {
                            Icon(Icons.Default.CalendarToday, null,
                                modifier = Modifier.size(16.dp))
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            // ── Numpad ────────────────────────────────────────────────────
            NumPad(
                onDigit = { digit ->
                    val current = state.amount
                    // Max 10 chars total; max 2 decimal places
                    val dotIndex = current.indexOf('.')
                    val tooManyDecimals = dotIndex != -1 && current.length - dotIndex > 2
                    // Prevent leading zeros like "007" (allow "0." though)
                    val wouldBeLeadingZero = current == "0" && digit == "0"
                    val wouldReplaceLeadingZero = current == "0" && digit != "0"
                    if (!tooManyDecimals && !wouldBeLeadingZero && current.length < 10) {
                        val next = if (wouldReplaceLeadingZero) digit else current + digit
                        viewModel.onAmountChange(next)
                    }
                },
                onBackspace = {
                    val current = state.amount
                    if (current.isNotEmpty()) viewModel.onAmountChange(current.dropLast(1))
                },
                onDecimal = {
                    val current = state.amount
                    if (!current.contains(".") && current.length < 9) {
                        viewModel.onAmountChange(if (current.isEmpty()) "0." else "$current.")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // ── Save ──────────────────────────────────────────────────────
            BudgyButton(
                text = if (state.isEditing) "Update Transaction" else "Save Transaction",
                onClick = viewModel::save,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }

    state.error?.let { msg ->
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("Error") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = viewModel::clearError) { Text("OK") } }
        )
    }
}
