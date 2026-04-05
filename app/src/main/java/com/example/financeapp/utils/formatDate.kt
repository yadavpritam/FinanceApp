package com.example.financeapp.utils

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

fun formatDate (timeStamp: Long): String{
    val sdf= SimpleDateFormat("dd MM yyyy", Locale.getDefault())
    return sdf.format(Date(timeStamp))

}