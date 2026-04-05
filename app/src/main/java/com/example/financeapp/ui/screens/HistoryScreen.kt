package com.example.financeapp.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.financeapp.data.model.Transaction
import com.example.financeapp.data.model.TransactionType
import com.example.financeapp.ui.screens.bars.AppHeader
import com.example.financeapp.ui.screens.bars.BottomNavBar
import com.example.financeapp.viewmodel.MainViewModel


@Composable
fun HistoryScreen(navController: NavController) {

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
                .padding(12.dp)
        ) {
            HistoryContent(
                navController = navController,
            )
        }

    }

}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HistoryContent(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val scrollState = rememberScrollState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val transactions by viewModel.transactions.collectAsState()

    val filteredList = transactions.filter {
        it.category.contains(searchQuery, true) ||
                it.note?.contains(searchQuery, true) == true
    }
    val finalList = filteredList.filter {
        selectedCategory == "All" || it.category == selectedCategory
    }

    val grouped = finalList.groupBy { it.date }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("ACCOUNT ACTIVITY", fontSize = 14.sp, color = Color.Gray)
        Spacer(Modifier.height(16.dp))

        Text(
            "History",
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = Color(0xFF15157D)
        )



        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search transactions...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE9EAF0), RoundedCornerShape(16.dp))
        )



        Spacer(Modifier.height(12.dp))

        val categories = listOf("All", "Shopping", "Dining", "Transport", "More")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->

                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2E3192),
                        containerColor = Color(0xFFE5E7EB),
                        selectedLabelColor = Color.White,
                        labelColor = Color.Black
                    )
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {

            grouped.forEach { (date, list) ->

                item {
                    Text(
                        text = date.toString(),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(list, key = { it.id }) { transaction ->

                    SwipeToDeleteItem(
                        transaction = transaction,
                        navController = navController,
                        viewModel = viewModel
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SwipeToDeleteItem(
    transaction: Transaction,
    navController: NavController,
    viewModel: MainViewModel,
) {

    val dismissState = rememberDismissState()

    if (dismissState.isDismissed(DismissDirection.EndToStart)) {
        LaunchedEffect(transaction.id) {
            viewModel.deleteTransaction(transaction)
        }
    }

    SwipeToDismiss(
        state = dismissState,
        directions = setOf(DismissDirection.EndToStart),

        background = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Red, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        },

        dismissContent = {
            Box(modifier = Modifier.animateContentSize()) {

                HistoryItem(
                    transaction = transaction,
                    onEdit = {
                        navController.navigate("add/${it.id}")
                    },
                    onDelete = {
                        viewModel.deleteTransaction(transaction)
                    }
                )
            }
        }
    )
}


@Composable
fun HistoryItem(
    transaction: Transaction,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
) {

    val isIncome = transaction.type == TransactionType.INCOME

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row {

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFF1F2F6), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(transaction.category.first().toString())
            }

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    transaction.category,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Text(
                    "${transaction.type} • ${transaction.date}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {

            Text(
                text = if (isIncome)
                    "+₹${transaction.amount}"
                else
                    "-₹${transaction.amount}",
                color = if (isIncome) Color(0xFF00897B) else Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(6.dp))

            Row {

                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onEdit(transaction) }
                )

                Spacer(Modifier.width(12.dp))

                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDelete(transaction) }
                )
            }
        }
    }
}