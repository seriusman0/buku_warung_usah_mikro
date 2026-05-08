package com.bukuwarung.app.util

import java.security.MessageDigest
import java.text.NumberFormat
import java.util.Locale

private val rupiahFormat = NumberFormat.getNumberInstance(Locale("id", "ID"))

fun formatRupiah(amount: Long): String = "Rp ${rupiahFormat.format(amount)}"

fun formatRupiahInput(digits: String): String {
    if (digits.isEmpty()) return ""
    val number = digits.toLongOrNull() ?: return digits
    return rupiahFormat.format(number)
}

fun hashPassword(password: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
}
