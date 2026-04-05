package com.example.financeapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.data.model.TransactionType
import com.example.financeapp.utils.formatDate
import com.example.financeapp.viewmodel.MainViewModel
import java.time.LocalDate


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddTransactionScreen(
    navController: NavController,
    transactionId: Long? = null,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val transactions by viewModel.transactions.collectAsState()
    val existing = transactions.find { it.id == transactionId }

    var amount by remember(existing) {
        mutableStateOf(existing?.amount?.toString() ?: "")
    }

    var selectedCategory by remember(existing) {
        mutableStateOf(existing?.category ?: "Shopping")
    }

    var note by remember(existing) {
        mutableStateOf(existing?.note ?: "")
    }

    var selectedType by remember(existing) {
        mutableStateOf(existing?.type ?: TransactionType.EXPENSE)
    }
    val currentDate = formatDate(System.currentTimeMillis())

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        bottomBar = {
            Button(
                onClick = {
                    if (amount.isNotEmpty()) {
                        if (transactionId == null) {
                            viewModel.addTransaction(
                                Transaction(
                                    amount = amount.toDouble(),
                                    type = selectedType,
                                    category = selectedCategory,
                                    note = note,
                                    date = LocalDate.now()
                                )
                            )
                        } else {
                            viewModel.updateTransaction(
                                existing!!.copy(
                                    amount = amount.toDouble(),
                                    type = selectedType,
                                    category = selectedCategory,
                                    note = note,
                                )
                            )
                        }
                        navController.navigateUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(if (transactionId == null) "Save Transaction" else "Update Transaction")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.Default.Close,
                    null,
                    modifier = Modifier.clickable { navController.navigateUp() })
                Text("New Transaction", fontWeight = FontWeight.Bold)
                Text("Draft saved")
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {

            Text("AMOUNT", fontSize = 12.sp)

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("₹", fontSize = 32.sp, fontWeight = FontWeight.Bold)

                BasicTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 40.sp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray, RoundedCornerShape(20.dp))
                    .padding(4.dp)
            ) {

                ToggleButton(
                    "Expense",
                    selectedType == TransactionType.EXPENSE
                ) { selectedType = TransactionType.EXPENSE }

                ToggleButton(
                    "Income",
                    selectedType == TransactionType.INCOME
                ) { selectedType = TransactionType.INCOME }
            }

            Spacer(Modifier.height(20.dp))

            Text("CATEGORY", fontSize = 12.sp)

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                CategoryItem("Shopping", selectedCategory) {
                    selectedCategory = it
                }
                CategoryItem("Dining", selectedCategory) {
                    selectedCategory = it
                }
                CategoryItem("Transport", selectedCategory) {
                    selectedCategory = it
                }
                CategoryItem("More", selectedCategory) {
                    selectedCategory = it
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("DATE", fontSize = 12.sp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row {
                    Icon(Icons.Default.DateRange, null)
                    Text(text = "Today, $currentDate", fontWeight = FontWeight.Bold)
                }

            }

            Spacer(Modifier.height(20.dp))

            Text("NOTE", fontSize = 12.sp)

            BasicTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.LightGray, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.Transparent)
                    .border(
                        2.dp,
                        Color.Gray,
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Attach receipt")
            }
        }
        }
    }
}

@Composable
fun RowScope.ToggleButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CategoryItem(name: String, selected: String, onClick: (String) -> Unit) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick(name) }
    ) {

        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    if (name == selected) Color(0xFFEEF1FF)
                    else Color.LightGray,
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(name.first().toString())
        }

        Text(name, fontSize = 12.sp)
    }
}