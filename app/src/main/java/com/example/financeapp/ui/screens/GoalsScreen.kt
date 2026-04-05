package com.example.financeapp.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.financeapp.ui.screens.bars.AppHeader
import com.example.financeapp.ui.screens.bars.BottomNavBar
import com.example.financeapp.viewmodel.MainViewModel

@Composable
fun GoalsScreen(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel(),
) {

    val income by viewModel.totalIncome.collectAsState(0.0)
    val expense by viewModel.totalExpense.collectAsState(0.0)

    val saved = income - expense

    val goalTitle = remember(saved) {
        when {
            saved < 2000 -> "Emergency Fund"
            saved < 5000 -> "Bike Upgrade"
            else -> "Long Term Savings"
        }
    }

    val goalAmount = when {
        saved < 2000 -> 5000.0
        saved < 5000 -> 15000.0
        else -> 50000.0
    }

    val progress = (saved / goalAmount).coerceIn(0.0, 1.0).toFloat()
    val remaining = (goalAmount - saved).coerceAtLeast(0.0)

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        topBar = { AppHeader(title = "Goals") },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            StreakCard()

            Spacer(Modifier.height(20.dp))

            GoalCardReal(
                title = goalTitle,
                saved = saved,
                goal = goalAmount,
                progress = progress,
                remaining = remaining
            )

            Spacer(Modifier.height(20.dp))

            ChallengeCardReal()

            Spacer(Modifier.height(20.dp))

            MilestoneSectionReal(saved)
        }
    }
}

@Composable
fun GoalCardReal(
    title: String,
    saved: Double,
    goal: Double,
    progress: Float,
    remaining: Double,
) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text("PRIMARY TARGET", fontSize = 10.sp, color = Color.Gray)

                Text(
                    title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "₹${saved.toInt()} / ₹${goal.toInt()}",
                color = Color(0xFF006A6A),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(modifier = Modifier.padding(20.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        "${(progress * 100).toInt()}% Completed",
                        color = Color(0xFF15157D),
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        "₹${remaining.toInt()} remaining",
                        color = Color.Gray
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    color = Color(0xFF006A6A),
                    trackColor = Color.LightGray
                )

                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                    Button(
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Add to Savings")
                    }

                    Button(
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF90EFEF)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Adjust Goal")
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengeCardReal() {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Active Challenges", fontWeight = FontWeight.Bold)
            Text("View All", color = Color(0xFF15157D))
        }

        Spacer(Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    "No-Spend Weekend",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Avoid unnecessary spending for next 48 hours",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun MilestoneSectionReal(saved: Double) {

    Column {

        Text("Recent Milestones", fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(10.dp))

        if (saved > 500) {
            MilestoneItem("Halfway There", "You saved ₹${saved.toInt()}")
        }

        if (saved > 2000) {
            MilestoneItem("Budget Master", "Consistent savings achieved")
        }
    }
}

@Composable
fun MilestoneItem(title: String, desc: String) {

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(desc, fontSize = 12.sp, color = Color.Gray)
            }

            Text("Recent", fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun StreakCard() {

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Color(0xFF2E3192)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text("CURRENT MOMENTUM", fontSize = 10.sp, color = Color.Gray)

                Text(
                    "3-Day Saving Streak",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF15157D)
                )

                Text(
                    "You're in top savers ",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Color(0xFFE0F7FA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🔥", fontSize = 28.sp)
            }
        }
    }
}