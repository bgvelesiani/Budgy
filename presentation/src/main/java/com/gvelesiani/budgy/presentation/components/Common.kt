package com.gvelesiani.budgy.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gvelesiani.budgy.presentation.theme.ExpenseColor
import com.gvelesiani.budgy.presentation.theme.ExpenseColorDim
import com.gvelesiani.budgy.presentation.theme.IncomeColor
import com.gvelesiani.budgy.presentation.theme.IncomeColorDim
import com.gvelesiani.budgy.presentation.theme.LocalCurrencySymbol
import java.text.SimpleDateFormat
import java.util.*

// ── Date utils ──────────────────────────────────────────────────────────────

fun Long.toDateString(pattern: String = "MMM dd, yyyy"): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))

fun Long.toMonthYearString(): String =
    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(this))

// ── Amount text ─────────────────────────────────────────────────────────────

@Composable
fun AmountText(
    amount: Double,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
    fontSize: Int = 16
) {
    val currency = LocalCurrencySymbol.current
    val color = if (isIncome) IncomeColor else ExpenseColor
    val prefix = if (isIncome) "+" else "-"
    Text(
        text = "$prefix$currency${"%.2f".format(amount)}",
        color = color,
        fontWeight = FontWeight.SemiBold,
        fontSize = fontSize.sp,
        modifier = modifier
    )
}

// ── Category indicator ──────────────────────────────────────────────────────

@Composable
fun CategoryDot(color: Long, size: Int = 10) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(Color(color), CircleShape)
    )
}

@Composable
fun CategoryIcon(
    name: String,
    color: Long,
    size: Dp = 44.dp,
    iconName: String = "",
    modifier: Modifier = Modifier
) {
    val bg = Color(color).copy(alpha = 0.15f)
    val isEmoji = iconName.isNotEmpty() && !iconName.first().isLetter() && !iconName.first().isDigit()
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isEmoji) iconName else name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
            color = if (isEmoji) Color.Unspecified else Color(color),
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * if (isEmoji) 0.48f else 0.38f).sp
        )
    }
}

// ── Section header ──────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (action != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = action,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Empty state ─────────────────────────────────────────────────────────────

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("○", fontSize = 32.sp, color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Income / Expense pill ───────────────────────────────────────────────────

@Composable
fun StatPill(
    label: String,
    amount: Double,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {
    val currency = LocalCurrencySymbol.current
    val bg = if (isIncome) IncomeColorDim else ExpenseColorDim
    val fg = if (isIncome) IncomeColor else ExpenseColor
    val sign = if (isIncome) "+" else "-"

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.7f))
        Spacer(Modifier.height(2.dp))
        Text(
            "$sign$currency${"%.2f".format(amount)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

// ── Sparkline chart ─────────────────────────────────────────────────────────

@Composable
fun SparklineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.onBackground,
    fillColor: Color = lineColor.copy(alpha = 0.06f)
) {
    if (points.size < 2) return

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val maxVal = points.max().coerceAtLeast(0.01f)
        val minVal = points.min()
        val range = (maxVal - minVal).coerceAtLeast(0.01f)
        val step = size.width / (points.size - 1).coerceAtLeast(1)

        val coords = points.mapIndexed { i, v ->
            val normalized = (v - minVal) / range
            Offset(i * step, size.height * (1f - normalized) * 0.85f + size.height * 0.05f)
        }

        // Fill area under line
        val fillPath = Path().apply {
            moveTo(coords[0].x, size.height)
            lineTo(coords[0].x, coords[0].y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val cpx = (prev.x + curr.x) / 2f
                cubicTo(cpx, prev.y, cpx, curr.y, curr.x, curr.y)
            }
            lineTo(coords.last().x, size.height)
            close()
        }
        drawPath(
            fillPath,
            Brush.verticalGradient(listOf(fillColor, Color.Transparent))
        )

        // Draw line
        val linePath = Path().apply {
            moveTo(coords[0].x, coords[0].y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val cpx = (prev.x + curr.x) / 2f
                cubicTo(cpx, prev.y, cpx, curr.y, curr.x, curr.y)
            }
        }
        drawPath(linePath, lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

        // Dot at last point
        val last = coords.last()
        drawCircle(lineColor, radius = 5.dp.toPx(), center = last)
        drawCircle(Color.White, radius = 3.dp.toPx(), center = last)
    }
}

// ── Reusable card ───────────────────────────────────────────────────────────

@Composable
fun BudgyCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(0.dp),
        content = content
    )
}

// ── Summary stat card ───────────────────────────────────────────────────────

@Composable
fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, color = valueColor)
    }
}

// ── Primary button ──────────────────────────────────────────────────────────

@Composable
fun BudgyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(54.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

// ── Text field ──────────────────────────────────────────────────────────────

@Composable
fun BudgyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        singleLine = singleLine,
        maxLines = maxLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

// ── Numpad ──────────────────────────────────────────────────────────────────

@Composable
fun NumPad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onDecimal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "⌫")
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    NumKey(
                        label = key,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (key) {
                                "⌫" -> onBackspace()
                                "." -> onDecimal()
                                else -> onDigit(key)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NumKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBackspace = label == "⌫"
    Surface(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (isBackspace)
            MaterialTheme.colorScheme.surfaceVariant
        else
            MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isBackspace) FontWeight.Normal else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ── Icon action button ──────────────────────────────────────────────────────

@Composable
fun IconPillButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint,
            modifier = Modifier.size(18.dp))
    }
}
