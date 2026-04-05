package com.example.financeapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.financeapp.data.model.TransactionType
import com.example.financeapp.ui.screens.bars.AppHeader
import com.example.financeapp.ui.screens.bars.BottomNavBar
import com.example.financeapp.viewmodel.MainViewModel

@Composable
fun TrendsScreen(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel(),
) {

    val transactions by viewModel.transactions.collectAsState()

    val total = transactions.sumOf { it.amount }

    val categoryData = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { it.value.sumOf { t -> t.amount } }

    val maxCategory = categoryData.maxByOrNull { it.value }

    val income by viewModel.totalIncome.collectAsState(0.0)
    val expense by viewModel.totalExpense.collectAsState(0.0)

    val growth = if (income == 0.0) 0 else ((income - expense) / income * 100).toInt()

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        topBar = { AppHeader(title = "Insights") },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            HeroSection()

            Spacer(Modifier.height(20.dp))

            DonutCard(categoryData, total)

            Spacer(Modifier.height(20.dp))

            HighestSpendingCard(maxCategory)

            Spacer(Modifier.height(20.dp))

            GrowthCard(growth)

            Spacer(Modifier.height(20.dp))

            SavingsCard(income, expense)
        }
    }
}

@Composable
fun HeroSection() {

    Column {

        Text(
            "PORTFOLIO ANALYTICS",
            fontSize = 10.sp,
            color = Color(0xFF006A6A)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Your capital is expanding with",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF15157D)
        )

        Text(
            "intent.",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF006A6A)
        )
    }
}

@Composable
fun DonutCard(data: Map<String, Double>, total: Double) {

    Card(shape = RoundedCornerShape(28.dp)) {

        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "Spending by Category",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF15157D)
            )

            Spacer(Modifier.height(20.dp))

            RealDonutChart(data)

            Spacer(Modifier.height(10.dp))

            Text(
                "This visualization highlights how your expenses are distributed across categories.",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(16.dp))

            data.forEach {
                val percent = if (total == 0.0) 0 else ((it.value / total) * 100).toInt()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(it.key)
                    Text("$percent%")
                }
            }
        }
    }
}

@Composable
fun RealDonutChart(data: Map<String, Double>) {

    val total = data.values.sum()

    val colors = listOf(
        Color(0xFF15157D),
        Color(0xFF006A6A),
        Color(0xFF81B3A0),
        Color.LightGray,
        Color.Magenta,
        Color.Cyan
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(220.dp)
    ) {

        Canvas(modifier = Modifier.size(220.dp)) {

            var startAngle = -90f

            data.entries.forEachIndexed { index, entry ->

                val sweep = if (total == 0.0) 0f else (entry.value / total * 360).toFloat()

                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 40f, cap = StrokeCap.Round)
                )

                startAngle += sweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TOTAL", fontSize = 10.sp, color = Color.Gray)
            Text("₹${total.toInt()}", fontWeight = FontWeight.Bold)
        }
    }
}


@Composable
fun HighestSpendingCard(max: Map.Entry<String, Double>?) {

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF15157D))
    ) {

        Column(modifier = Modifier.padding(20.dp)) {

            Text("FOCUS POINT", color = Color.White.copy(0.6f), fontSize = 10.sp)

            Text(
                "Highest Spending",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Text(
                max?.key ?: "No Data",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "₹${max?.value?.toInt() ?: 0} this month",
                color = Color.White.copy(0.7f)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "This category is consuming a larger portion of your budget. Consider optimizing spending here for better savings.",
                fontSize = 12.sp,
                color = Color.White.copy(0.7f)
            )
        }
    }
}

@Composable
fun GrowthCard(growth: Int) {

    Card(shape = RoundedCornerShape(28.dp)) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text("GROWTH METRIC", fontSize = 10.sp, color = Color.Gray)

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {

                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(60.dp)
                        .background(Color.LightGray, RoundedCornerShape(8.dp))
                )

                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(100.dp)
                        .background(Color(0xFF006A6A), RoundedCornerShape(8.dp))
                )
            }

            Spacer(Modifier.height(10.dp))

            Text("Growth: $growth%", color = Color(0xFF006A6A))
        }
    }
}

@Composable
fun SavingsCard(income: Double, expense: Double) {

    val savings = income - expense

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF002F23))
    ) {

        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                "Projected Savings",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Based on your financial activity, you are on track to save ₹${savings.toInt()} more compared to your previous period.",
                color = Color.White.copy(0.7f)
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A6A)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("View Detailed Forecast")
            }
        }
    }
}