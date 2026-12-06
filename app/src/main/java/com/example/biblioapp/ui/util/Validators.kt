package com.example.biblioapp.ui.util

import android.util.Patterns

fun isValidEmail(email: String): Boolean =
    email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
