package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChartOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Category
import com.example.data.model.CategorySummary
import com.example.data.model.PaymentSummary
import com.example.ui.components.MonthSelectorBar
import com.example.ui.theme.LocalFinancialColors
import com.example.ui.viewmodel.KharchaUiState
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun ReportScreen(
    uiState: KharchaUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrent: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember(uiState.selectedMonth) { mutableStateOf<Category?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "report_header") {
            Column {
                Text(
                    text = stringResource(R.string.nav_report),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Aapke kharche ka poora vishleshan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "report_month") {
            MonthSelectorBar(
                selectedMonth = uiState.selectedMonth,
                isCurrentMonth = uiState.isCurrentMonth,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onJumpToCurrent = onJumpToCurrent
            )
        }

        // Income vs Expense Comparison Card
        item(key = "comparison_card") {
            IncomeVsExpenseCard(
                income = uiState.totalIncome,
                expense = uiState.totalExpense
            )
        }

        if (uiState.expenseByCategory.isEmpty()) {
            item(key = "empty_report") {
                EmptyReportCard()
            }
        } else {
            // Donut Chart Card
            item(key = "donut_card") {
                ExpenseDonutCard(
                    summaries = uiState.expenseByCategory,
                    totalExpense = uiState.totalExpense,
                    selectedCategory = selectedCategory,
                    onCategoryTap = { cat ->
                        selectedCategory = if (selectedCategory == cat) null else cat
                    }
                )
            }

            // Category Breakdown Header
            item(key = "cat_title") {
                Text(
                    text = stringResource(R.string.report_breakdown_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            items(
                items = uiState.expenseByCategory,
                key = { "cat_${it.category.name}" }
            ) { summary ->
                CategoryBreakdownRow(
                    summary = summary,
                    isSelected = selectedCategory == summary.category,
                    onClick = {
                        selectedCategory = if (selectedCategory == summary.category) null else summary.category
                    }
                )
            }

            // Payment Mode Split
            if (uiState.expenseByPayment.isNotEmpty()) {
                item(key = "payment_split") {
                    PaymentSplitCard(summaries = uiState.expenseByPayment)
                }
            }
        }
    }
}

@Composable
private fun IncomeVsExpenseCard(
    income: Double,
    expense: Double
) {
    val financialColors = LocalFinancialColors.current
    val maxValue = maxOf(income, expense, 1.0)
    val incomeFraction by animateFloatAsState(
        targetValue = (income / maxValue).toFloat(),
        animationSpec = spring(stiffness = 180f),
        label = "income_bar"
    )
    val expenseFraction by animateFloatAsState(
        targetValue = (expense / maxValue).toFloat(),
        animationSpec = spring(stiffness = 180f),
        label = "expense_bar"
    )
    val savingsRate = if (income > 0.0) {
        (((income - expense) / income) * 100.0).roundToInt()
    } else null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.report_comparison_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (savingsRate != null) {
                    val isPositive = savingsRate >= 0
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPositive) {
                            financialColors.incomeContainer
                        } else {
                            financialColors.expenseContainer
                        }
                    ) {
                        Text(
                            text = "${stringResource(R.string.report_savings_rate)}: $savingsRate%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPositive) {
                                financialColors.income
                            } else {
                                financialColors.expense
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Income Bar
            ComparisonBarRow(
                label = stringResource(R.string.label_income),
                amount = CurrencyFormatter.formatRupee(income),
                progress = incomeFraction,
                barColor = financialColors.income
            )

            // Expense Bar
            ComparisonBarRow(
                label = stringResource(R.string.label_expense),
                amount = CurrencyFormatter.formatRupee(expense),
                progress = expenseFraction,
                barColor = financialColors.expense
            )
        }
    }
}

@Composable
private fun ComparisonBarRow(
    label: String,
    amount: String,
    progress: Float,
    barColor: androidx.compose.ui.graphics.Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun ExpenseDonutCard(
    summaries: List<CategorySummary>,
    totalExpense: Double,
    selectedCategory: Category?,
    onCategoryTap: (Category) -> Unit
) {
    val activeSummary = summaries.firstOrNull { it.category == selectedCategory }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeNormal = 26.dp.toPx()
                    val strokeSelected = 34.dp.toPx()
                    val maxStroke = strokeSelected
                    val diameter = minOf(size.width, size.height) - maxStroke
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f
                    )
                    val arcSize = Size(diameter, diameter)
                    var startAngle = -90f
                    val gapDegrees = if (summaries.size > 1) 2.5f else 0f

                    summaries.forEach { item ->
                        val rawSweep = item.percentage * 360f
                        val sweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                        val isSelected = selectedCategory == item.category
                        val isDimmed = selectedCategory != null && !isSelected

                        drawArc(
                            color = if (isDimmed) {
                                item.category.color.copy(alpha = 0.25f)
                            } else {
                                item.category.color
                            },
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = if (isSelected) strokeSelected else strokeNormal,
                                cap = StrokeCap.Butt
                            )
                        )
                        startAngle += rawSweep
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activeSummary?.category?.label
                            ?: stringResource(R.string.report_total_expense),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.formatCompact(
                            activeSummary?.totalAmount ?: totalExpense
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = activeSummary?.category?.color ?: MaterialTheme.colorScheme.onSurface
                    )
                    if (activeSummary != null) {
                        Text(
                            text = "${(activeSummary.percentage * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Compact dot legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                summaries.take(4).forEach { summary ->
                    val isSelected = selectedCategory == summary.category
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCategoryTap(summary.category) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 11.dp else 9.dp)
                                .clip(CircleShape)
                                .background(summary.category.color)
                        )
                        Text(
                            text = summary.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    summary: CategorySummary,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            summary.category.color.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) summary.category.color else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(summary.category.color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = summary.category.icon,
                    contentDescription = summary.category.label,
                    tint = summary.category.color,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summary.category.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = CurrencyFormatter.formatRupee(summary.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                LinearProgressIndicator(
                    progress = { summary.percentage.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = summary.category.color,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = "${summary.count} ${stringResource(R.string.label_entries)} • ${(summary.percentage * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PaymentSplitCard(summaries: List<PaymentSummary>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.report_payment_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            summaries.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.mode.icon,
                            contentDescription = item.mode.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.mode.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.count} ${stringResource(R.string.label_entries)} • ${(item.percentage * 100).roundToInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatRupee(item.totalAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyReportCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PieChartOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = stringResource(R.string.empty_report_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_report_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
