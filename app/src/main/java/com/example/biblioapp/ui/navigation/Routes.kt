package com.example.biblioapp.ui.navigation

import android.net.Uri
import com.example.biblioapp.data.model.ScanMode

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val VERIFY_OTP = "verify_otp/{email}"
    const val NEW_PASSWORD = "new_password"

    const val READER_CATALOG = "reader/catalog"
    const val READER_BOOK = "reader/book/{bookId}"
    const val READER_LOANS = "reader/loans?tab={tab}"

    const val LIBRARIAN_DASHBOARD = "librarian/dashboard"
    const val LIBRARIAN_INVENTORY = "librarian/inventory"
    const val LIBRARIAN_BOOK = "librarian/book/{bookId}"
    const val BOOK_FORM = "librarian/book_form?bookId={bookId}"
    const val LIBRARIAN_LOANS = "librarian/loans?tab={tab}"
    const val DIRECT_LOAN = "librarian/direct_loan"

    const val SCANNER = "scanner/{mode}"
    const val PROFILE = "profile"
    const val CHANGE_PASSWORD = "change_password"

    fun verifyOtp(email: String): String = "verify_otp/${Uri.encode(email)}"

    fun readerBook(bookId: String): String = "reader/book/$bookId"

    fun readerLoans(tab: String = "EN_CURSO"): String = "reader/loans?tab=$tab"

    fun librarianBook(bookId: String): String = "librarian/book/$bookId"

    fun bookForm(bookId: String? = null): String =
        if (bookId.isNullOrBlank()) "librarian/book_form" else "librarian/book_form?bookId=$bookId"

    fun librarianLoans(tab: String = "POR_ENTREGAR"): String = "librarian/loans?tab=$tab"

    fun scanner(mode: ScanMode): String = "scanner/${mode.name}"
}
