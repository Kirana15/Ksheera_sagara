// ui/report/ReportScreen.kt
package com.example.ksheera_sagara.ui.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ksheera_sagara.R
import com.example.ksheera_sagara.data.local.database.DatabaseProvider
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.utils.ReportPdfGenerator
import kotlin.math.max

@Composable
fun ReportScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    val milkRepository = remember {
        MilkRepository(database.milkDao())
    }

    val expenseRepository = remember {
        ExpenseRepository(database.expenseDao())
    }

    val viewModel: ReportViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {

                return ReportViewModel(
                    milkRepository,
                    expenseRepository
                ) as T
            }
        }
    )

    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
    ) {

        item {

            Text(
                text = stringResource(R.string.performance_reports),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2A3D)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                SummaryCard(
                    title = stringResource(R.string.total_income),
                    value = state.totalIncome,
                    icon = Icons.Default.TrendingUp,
                    iconTint = Color(0xFF16A34A),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = stringResource(R.string.total_exp),
                    value = state.totalExpense,
                    icon = Icons.Default.TrendingDown,
                    iconTint = Color(0xFFFF3B30),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ReportPieChartSection(
                title = stringResource(R.string.income_by_cow),
                selectedPeriod =
                    state.selectedIncomePeriod,

                items = state.incomeByCow,

                onPeriodSelected = {
                    viewModel.updateIncomePeriod(it)
                },

                activeColor = Color(0xFF2E7D5A)
            )

            Spacer(modifier = Modifier.height(24.dp))

            MonthlyTrendChart(
                items = state.monthlyTrends
            )

            Spacer(modifier = Modifier.height(24.dp))

            ReportPieChartSection(
                title = stringResource(R.string.expense_share),
                selectedPeriod =
                    state.selectedExpensePeriod,

                items = state.expenseShare,

                onPeriodSelected = {
                    viewModel.updateExpensePeriod(it)
                },

                activeColor = Color(0xFFFF3B30)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {


                ActionButton(

                    title = stringResource(R.string.export_pdf),
                    icon = Icons.Default.Download,
                    background = Color(0xFFEAF4EF),
                    tint = Color(0xFF2E7D5A),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        ReportPdfGenerator.exportReport(
                            context = context,
                            state = state
                        )
                    }
                )


                ActionButton(
                    title = stringResource(R.string.share),
                    icon = Icons.Default.Share,
                    background = Color(0xFFEFF3F8),
                    tint = Color(0xFF5C6F91),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        ReportPdfGenerator.shareReportPdf(
                            context = context,
                            state = state
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
@Composable
private fun SummaryCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        iconTint.copy(alpha = 0.12f),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8AA0C1)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2A3D)
            )
        }
    }
}

@Composable
private fun ReportPieChartSection(
    title: String,
    selectedPeriod: ReportPeriod,
    items: List<PieChartItem>,
    onPeriodSelected: (ReportPeriod) -> Unit,
    activeColor: Color
) {
    var selectedIndex by remember(items) {
        mutableIntStateOf(0)
    }

    val safeItems = if (items.isEmpty()) emptyList() else items
    val selectedItem = safeItems.getOrNull(selectedIndex) ?: safeItems.firstOrNull()
    val total = safeItems.sumOf { it.value.toDouble() }.toFloat()

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2A3D)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeriodChip(
                    text = "1M",
                    selected = selectedPeriod == ReportPeriod.ONE_MONTH,
                    onClick = { onPeriodSelected(ReportPeriod.ONE_MONTH) }
                )
                PeriodChip(
                    text = "3M",
                    selected = selectedPeriod == ReportPeriod.THREE_MONTHS,
                    onClick = { onPeriodSelected(ReportPeriod.THREE_MONTHS) }
                )
                PeriodChip(
                    text = "6M",
                    selected = selectedPeriod == ReportPeriod.SIX_MONTHS,
                    onClick = { onPeriodSelected(ReportPeriod.SIX_MONTHS) }
                )
                PeriodChip(
                    text = "1Y",
                    selected = selectedPeriod == ReportPeriod.ONE_YEAR,
                    onClick = { onPeriodSelected(ReportPeriod.ONE_YEAR) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (safeItems.isEmpty() || total <= 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_data),
                        color = Color(0xFF8AA0C1),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChart(
                        items = safeItems,
                        activeColor = activeColor
                    )

                    Card(
                        modifier = Modifier
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Text(
                            text = "${selectedItem?.label ?: ""} : ${formatValue(selectedItem?.value ?: 0f)}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            color = Color(0xFF1F2A3D),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                safeItems.forEachIndexed { index, item ->
                    val percentage = if (total > 0f) (item.value / total) * 100f else 0f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedIndex = index },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(activeColor, CircleShape)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = item.label.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2A3D)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "%.1f%%".format(percentage),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF8AA0C1)
                                )
                            }
                        }

                        Text(
                            text = "₹${formatValue(item.value)}",
                            fontWeight = FontWeight.Bold,
                            color = activeColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                if (selected) Color(0xFF2E7D5A) else Color(0xFFF3F6FA),
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Color(0xFF8AA0C1)
        )
    }
}

@Composable
private fun DonutChart(
    items: List<PieChartItem>,
    activeColor: Color
) {
    val total = items.sumOf { it.value.toDouble() }.toFloat()
    val colors = listOf(
        activeColor,
        activeColor.copy(alpha = 0.85f),
        activeColor.copy(alpha = 0.70f),
        activeColor.copy(alpha = 0.55f),
        activeColor.copy(alpha = 0.40f),
        activeColor.copy(alpha = 0.30f)
    )

    Canvas(modifier = Modifier.size(230.dp)) {
        var startAngle = -90f

        items.forEachIndexed { index, item ->
            val sweep = if (total > 0f) (item.value / total) * 360f else 0f

            drawArc(
                color = colors[index % colors.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 42f)
            )

            startAngle += sweep
        }
    }
}

private fun formatValue(value: Float): String {
    return if (value == value.toInt().toFloat()) {
        value.toInt().toString()
    } else {
        "%.1f".format(value)
    }
}

@Composable
private fun MonthlyTrendChart(
    items: List<MonthlyTrendItem>
) {

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(22.dp)
        ) {

            Text(
                text = stringResource(R.string.monthly_trends),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2A3D)
            )

            Spacer(modifier = Modifier.height(24.dp))

            val maxValue =
                max(
                    items.maxOfOrNull {
                        it.income
                    } ?: 0f,

                    items.maxOfOrNull {
                        it.expense
                    } ?: 0f
                )
            val safeMax =
                if (maxValue <= 0f) 1f else maxValue


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),

                horizontalArrangement =
                    Arrangement.SpaceEvenly,

                verticalAlignment =
                    Alignment.Bottom
            ) {

                items.forEach { item ->

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Bottom
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.Bottom,

                            horizontalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(
                                        ((item.income / safeMax)
                                                * 180f).dp
                                    )
                                    .background(
                                        Color(0xFF2E7D5A),
                                        RoundedCornerShape(
                                            topStart = 8.dp,
                                            topEnd = 8.dp
                                        )
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(
                                        ((item.expense / safeMax)
                                                * 180f).dp
                                    )
                                    .background(
                                        Color(0xFFFF3B30),
                                        RoundedCornerShape(
                                            topStart = 8.dp,
                                            topEnd = 8.dp
                                        )
                                    )
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = item.month,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8AA0C1)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(20.dp)
            ) {

                LegendItem(
                    color = Color(0xFF2E7D5A),
                    text = stringResource(R.string.income)
                )

                LegendItem(
                    color = Color(0xFFFF3B30),
                    text = stringResource(R.string.expense)
                )
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    text: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2A3D)
        )
    }
}

@Composable
private fun ActionButton(
    title: String,
    icon: ImageVector,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        )
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 22.dp,
                vertical = 20.dp
            ),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        }
    }
}