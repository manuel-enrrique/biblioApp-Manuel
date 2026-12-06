package com.example.biblioapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioapp.data.AppContainer
import com.example.biblioapp.data.BiblioRepository
import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.Book
import com.example.biblioapp.data.model.ScanResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BiblioViewModel(private val repository: BiblioRepository) : ViewModel() {

    constructor() : this(AppContainer.repository)

    val books: StateFlow<List<Book>> = repository.books
    val loans = repository.loans
    val currentUser = repository.currentUser

    private val _scanResult = MutableStateFlow<ScanResult?>(null)
    val scanResult: StateFlow<ScanResult?> = _scanResult.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        repository.refreshOverdueStatuses()
    }

    fun login(email: String, password: String): ActionResult =
        handle(repository.login(email, password))

    fun register(fullName: String, email: String, password: String): ActionResult =
        handle(repository.register(fullName, email, password))

    fun logout() = repository.logout()

    fun reserve(bookId: String): ActionResult = handle(repository.reserve(bookId))

    fun cancelReservation(loanId: String): ActionResult =
        handle(repository.cancelReservation(loanId))

    fun renewLoan(loanId: String): ActionResult = handle(repository.renewLoan(loanId))

    fun handoverLoan(loanId: String): ActionResult = handle(repository.handoverLoan(loanId))

    fun returnLoan(loanId: String): ActionResult = handle(repository.returnLoan(loanId))

    fun directLoan(readerQuery: String, bookQuery: String): ActionResult =
        handle(repository.directLoan(readerQuery, bookQuery))

    fun addBook(book: Book): ActionResult = handle(repository.addBook(book))

    fun updateBook(book: Book): ActionResult = handle(repository.updateBook(book))

    fun deleteBook(bookId: String): ActionResult = handle(repository.deleteBook(bookId))

    fun changePassword(currentPassword: String, newPassword: String): ActionResult =
        handle(repository.changePassword(currentPassword, newPassword))

    fun requestPasswordReset(email: String): ActionResult =
        handle(repository.requestPasswordReset(email))

    fun verifyOtp(code: String): ActionResult = handle(repository.verifyOtp(code))

    fun setScanResult(mode: com.example.biblioapp.data.model.ScanMode, value: String) {
        _scanResult.value = ScanResult(mode, value)
    }

    fun consumeScanResult(mode: com.example.biblioapp.data.model.ScanMode? = null): ScanResult? {
        val result = _scanResult.value ?: return null
        if (mode != null && result.mode != mode) return null
        _scanResult.value = null
        return result
    }

    fun showMessage(message: String) {
        if (message.isNotBlank()) {
            viewModelScope.launch { _messages.emit(message) }
        }
    }

    private fun handle(result: ActionResult): ActionResult {
        when (result) {
            is ActionResult.Success -> showMessage(result.message)
            is ActionResult.Failure -> showMessage(result.message)
        }
        return result
    }
}
