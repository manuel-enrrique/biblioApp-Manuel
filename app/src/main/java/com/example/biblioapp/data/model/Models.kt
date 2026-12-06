package com.example.biblioapp.data.model

import java.time.LocalDate

enum class UserRole { READER, LIBRARIAN }

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val role: UserRole
)

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val isbn: String,
    val category: String,
    val synopsis: String,
    val totalCopies: Int,
    val availableCopies: Int,
    val coverColor: Long
) {
    val loanedCopies: Int get() = (totalCopies - availableCopies).coerceAtLeast(0)
}

enum class LoanStatus { RESERVED, ACTIVE, OVERDUE, RETURNED }

data class Loan(
    val id: String,
    val code: String,
    val bookId: String,
    val bookTitle: String,
    val bookAuthor: String,
    val readerId: String,
    val readerName: String,
    val readerEmail: String,
    val status: LoanStatus,
    val createdAt: LocalDate,
    val dueDate: LocalDate,
    val returnDate: LocalDate? = null,
    val renewalCount: Int = 0
)

enum class ScanMode { SEARCH_BOOK, FILL_ISBN, LOAN_QR }

data class ScanResult(
    val mode: ScanMode,
    val value: String
)

sealed interface ActionResult {
    data class Success(val message: String = "") : ActionResult
    data class Failure(val message: String) : ActionResult
}
