package com.example.biblioapp.data

import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.Book
import com.example.biblioapp.data.model.Loan
import com.example.biblioapp.data.model.User
import kotlinx.coroutines.flow.StateFlow

interface BiblioRepository {
    val books: StateFlow<List<Book>>
    val loans: StateFlow<List<Loan>>
    val currentUser: StateFlow<User?>

    fun login(email: String, password: String): ActionResult
    fun register(fullName: String, email: String, password: String): ActionResult
    fun logout()

    fun reserve(bookId: String): ActionResult
    fun cancelReservation(loanId: String): ActionResult
    fun renewLoan(loanId: String): ActionResult
    fun handoverLoan(loanId: String): ActionResult
    fun returnLoan(loanId: String): ActionResult
    fun directLoan(readerQuery: String, bookQuery: String): ActionResult

    fun addBook(book: Book): ActionResult
    fun updateBook(book: Book): ActionResult
    fun deleteBook(bookId: String): ActionResult

    fun changePassword(currentPassword: String, newPassword: String): ActionResult
    fun requestPasswordReset(email: String): ActionResult
    fun verifyOtp(code: String): ActionResult

    fun refreshOverdueStatuses()
}
