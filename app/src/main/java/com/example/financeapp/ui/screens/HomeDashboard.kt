package com.example.financeapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.navigation.Screen
import com.example.financeapp.ui.screens.bars.AppHeader
import com.example.financeapp.ui.screens.bars.BottomNavBar
import com.example.financeapp.viewmodel.MainViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val balance by viewModel.balance.collectAsState()
    val income by viewModel.totalIncome.collectAsState(initial = 0.0)
    val expense by viewModel.totalExpense.collectAsState(initial = 0.0)
    val transactions by viewModel.transactions.collectAsState()
    val progress by viewModel.savingsProgress.collectAsState(initial = 0f)

    val weeklyData by viewModel.weeklyData.collectAsState(emptyList())

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        topBar = {
            AppHeader()
        },
        bottomBar = {
            BottomNavBar(navController)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {


            Spacer(Modifier.height(16.dp))

            BalanceCard(balance, income, expense)

            Spacer(Modifier.height(16.dp))

            WeeklyChart(weeklyData)

            Spacer(Modifier.height(16.dp))

            SavingsCard(progress)

            Spacer(Modifier.height(16.dp))

            RecentActivity(transactions, navController)
        }
    }
}


@Composable
fun BalanceCard(balance: Double, income: Double, expense: Double) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF15157D), Color(0xFF2E3192))
                )
            )
            .padding(20.dp)
    ) {

        Column {

            Text("CURRENT BALANCE", color = Color.White.copy(0.7f))

            Text(
                "₹$balance",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                SmallCard(
                    "Monthly Income",
                    "₹$income",
                    Modifier.weight(1f)
                )

                SmallCard(
                    "Monthly Expenses",
                    "₹$expense",
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SmallCard(title: String, amount: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = Color.White.copy(0.6f), fontSize = 10.sp)
            Text(amount, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}


@Composable
fun WeeklyChart(data: List<Float>) {

    val max = data.maxOrNull() ?: 1f

    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Weekly Trend", fontWeight = FontWeight.Bold)
                    Text("Last 7 days spending", fontSize = 12.sp)
                }
                Icon(Icons.Default.ShowChart, null)
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {

                data.forEachIndexed { index, value ->

                    val height = (value / max * 150).dp

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(height)
                                .background(
                                    if (index == 2) Color(0xFF006A6A)
                                    else Color(0xFF90EFEF),
                                    RoundedCornerShape(8.dp)
                                )
                        )

                        Text(
                            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")[index],
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavingsCard(progress: Float) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Savings Goal", fontWeight = FontWeight.Bold)
            Text("New European Trip", fontSize = 12.sp)

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${(progress * 100).toInt()}%")
                Text("$3,500 / $5,000")
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.AddCircle, null)
                Text("Boost Savings")
            }
        }
    }
}

@Composable
fun RecentActivity(transactions: List<Transaction>, navController: NavController) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Recent Activity", fontWeight = FontWeight.Bold)
            Text(
                "See All",
                modifier = Modifier.clickable {
                    navController.navigate(Screen.History.route)
                })
        }

        Spacer(Modifier.height(8.dp))

        transactions.take(3).forEach {
            TransactionItem(
                title = it.category,
                amount = "-₹${it.amount}"
            )
        }
    }
}

@Composable
fun TransactionItem(title: String, amount: String) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.LightGray, shape = RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.width(8.dp))

                Column {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text("Oct 24 • Sample", fontSize = 12.sp)
                }
            }

            Text(amount, fontWeight = FontWeight.Bold)
        }
    }
}

