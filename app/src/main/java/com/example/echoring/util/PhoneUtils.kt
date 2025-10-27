package com.example.echoring.util

fun normalizePhoneNumber(number: String?): String {
    if (number == null) return ""
    return number
        .replace("\\D".toRegex(), "")  // remove everything that isn’t a digit
        .takeLast(10)                  // keep last 10 digits only
}
