package com.gvelesiani.budgy.presentation.screen.salary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gvelesiani.budgy.domain.model.Salary
import com.gvelesiani.budgy.presentation.components.*
import com.gvelesiani.budgy.presentation.theme.IncomeColor
import com.gvelesiani.budgy.presentation.theme.IncomeColorDim
import com.gvelesiani.budgy.presentation.theme.LocalCurrencySymbol

private fun ordinal(day: Int): String {
    val suffix = when {
        day in 11..13 -> "th"
        day % 10 == 1 -> "st"
        day % 10 == 2 -> "nd"
        day % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$day$suffix"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryScreen(viewModel: SalaryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val currency = LocalCurrencySymbol.current
    var showAddSheet by remember { mutableStateOf(false) }

    LaunchedEffect(form.isSaved) {
        if (form.isSaved) { showAddSheet = false; viewModel.resetForm() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Income", style = MaterialTheme.typography.headlineSmall) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) { Icon(Icons.Default.Add, null) }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStatCard(
                        label = "Monthly",
                        value = "$currency${"%.2f".format(state.totalMonthly)}",
                        valueColor = IncomeColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "One-time",
                        value = "$currency${"%.2f".format(state.totalOneTime)}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.salaries.isEmpty() && !state.isLoading) {
                item { EmptyState("No income sources. Tap + to add one.") }
            } else {
                items(state.salaries, key = { it.id }) { salary ->
                    SalaryRow(
                        salary = salary,
                        currency = currency,
                        onDelete = { viewModel.delete(salary.id) }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false; viewModel.resetForm() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AddSalaryForm(form = form, currency = currency, viewModel = viewModel)
        }
    }

    form.error?.let { msg ->
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("Error") }, text = { Text(msg) },
            confirmButton = { TextButton(onClick = viewModel::clearError) { Text("OK") } }
        )
    }
}

@Composable
private fun SalaryRow(salary: Salary, currency: String, onDelete: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete") }, text = { Text("Delete \"${salary.source}\"?") },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } }
        )
    }

    BudgyCard(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
        color = IncomeColorDim.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (salary.isRecurring) Icons.Default.Refresh else Icons.Default.Add,
                    contentDescription = null,
                    tint = IncomeColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(salary.source, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium)
                val salaryPayDay = salary.payDay
                val subtitle = when {
                    salary.isRecurring && salaryPayDay != null ->
                        "Every ${ordinal(salaryPayDay)} of the month"
                    salary.isRecurring -> "Monthly recurring"
                    else -> salary.date.toDateString()
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("$currency${"%.2f".format(salary.amount)}",
                fontWeight = FontWeight.Bold, color = IncomeColor)
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = { showDelete = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                    modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun AddSalaryForm(form: AddSalaryForm, currency: String, viewModel: SalaryViewModel) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Add Income Source", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        BudgyTextField(value = form.source, onValueChange = viewModel::onSourceChange,
            label = "Source (e.g. Salary, Freelance)")
        BudgyTextField(value = form.amount, onValueChange = viewModel::onAmountChange,
            label = "Amount",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = { Text(currency) })
        BudgyTextField(value = form.note, onValueChange = viewModel::onNoteChange,
            label = "Note (optional)", singleLine = false, maxLines = 2)
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(checked = form.isRecurring, onCheckedChange = viewModel::onRecurringChange)
            Text("Recurring monthly income", style = MaterialTheme.typography.bodyMedium)
        }

        if (form.isRecurring) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pay day (day of month)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(31) { i ->
                        val day = i + 1
                        val selected = form.payDay == day
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) IncomeColor
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = {
                                    viewModel.onPayDayChange(if (selected) null else day)
                                },
                                color = Color.Transparent,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "$day",
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) Color.White
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                val payDay = form.payDay
                if (payDay != null) {
                    Text(
                        "Salary arrives every ${ordinal(payDay)} of the month",
                        style = MaterialTheme.typography.bodySmall,
                        color = IncomeColor
                    )
                }
            }
        }

        BudgyButton(text = "Add Income Source", onClick = viewModel::save)
    }
}
