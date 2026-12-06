package com.example.biblioapp.data

import com.example.biblioapp.data.model.ActionResult
import com.example.biblioapp.data.model.Book
import com.example.biblioapp.data.model.Loan
import com.example.biblioapp.data.model.LoanStatus
import com.example.biblioapp.data.model.User
import com.example.biblioapp.data.model.UserRole
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeBiblioRepository : BiblioRepository {

    private val today: LocalDate
        get() = LocalDate.now()

    private val _books = MutableStateFlow(seedBooks())
    override val books: StateFlow<List<Book>> = _books.asStateFlow()

    private val _loans = MutableStateFlow(seedLoans())
    override val loans: StateFlow<List<Loan>> = _loans.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val users = mutableListOf(DEMO_READER, DEMO_LIBRARIAN)
    private var codeCounter = 4821

    init {
        refreshOverdueStatuses()
    }

    @Suppress("UNUSED_PARAMETER")
    override fun login(email: String, password: String): ActionResult {
        val normalized = email.trim().lowercase()
        if (!normalized.contains("@") || normalized.length < 5) {
            return ActionResult.Failure("Ingresa un correo electrónico válido")
        }
        val wantsLibrarian = normalized.contains("biblio") || normalized.contains("admin")
        val user = if (wantsLibrarian) {
            users.firstOrNull { it.email == normalized && it.role == UserRole.LIBRARIAN }
                ?: User(
                    id = "user-${UUID.randomUUID()}",
                    fullName = "Bibliotecario",
                    email = normalized,
                    role = UserRole.LIBRARIAN
                ).also { users.add(it) }
        } else {
            users.firstOrNull { it.email == normalized && it.role == UserRole.READER }
                ?: run {
                    val demoIndex = users.indexOfFirst { it.id == DEMO_READER_ID }
                    val demoReader = User(
                        id = DEMO_READER_ID,
                        fullName = displayName(normalized),
                        email = normalized,
                        role = UserRole.READER
                    )
                    if (demoIndex >= 0) users[demoIndex] = demoReader else users.add(demoReader)
                    demoReader
                }
        }
        _currentUser.value = user
        refreshOverdueStatuses()
        return ActionResult.Success()
    }

    @Suppress("UNUSED_PARAMETER")
    override fun register(fullName: String, email: String, password: String): ActionResult {
        val normalized = email.trim().lowercase()
        if (fullName.isBlank()) return ActionResult.Failure("Ingresa tu nombre completo")
        if (!normalized.contains("@") || normalized.length < 5) {
            return ActionResult.Failure("Ingresa un correo electrónico válido")
        }
        if (users.any { it.email == normalized }) {
            return ActionResult.Failure("Ya existe una cuenta con ese correo")
        }
        users.add(
            User(
                id = "user-${UUID.randomUUID()}",
                fullName = fullName.trim(),
                email = normalized,
                role = UserRole.READER
            )
        )
        return ActionResult.Success("Tu cuenta se creó correctamente")
    }

    override fun logout() {
        _currentUser.value = null
    }

    override fun reserve(bookId: String): ActionResult {
        val reader = _currentUser.value
            ?: return ActionResult.Failure("Debes iniciar sesión para reservar")
        if (reader.role != UserRole.READER) {
            return ActionResult.Failure("Solo los lectores pueden reservar ejemplares")
        }
        val book = _books.value.firstOrNull { it.id == bookId }
            ?: return ActionResult.Failure("El libro ya no está disponible")
        if (book.availableCopies <= 0) {
            return ActionResult.Failure("No hay ejemplares disponibles de este libro")
        }
        val alreadyReserved = _loans.value.any {
            it.bookId == bookId && it.readerId == reader.id && it.status != LoanStatus.RETURNED
        }
        if (alreadyReserved) {
            return ActionResult.Failure("Ya tienes una reserva o préstamo de este libro")
        }

        val loan = Loan(
            id = "loan-${UUID.randomUUID()}",
            code = nextCode(),
            bookId = book.id,
            bookTitle = book.title,
            bookAuthor = book.author,
            readerId = reader.id,
            readerName = reader.fullName,
            readerEmail = reader.email,
            status = LoanStatus.RESERVED,
            createdAt = today,
            dueDate = today.plusDays(1)
        )
        _loans.update { listOf(loan) + it }
        updateAvailableCopies(book.id, -1)
        return ActionResult.Success("Reserva creada. Tienes 24 horas para recoger el libro.")
    }

    override fun cancelReservation(loanId: String): ActionResult {
        val loan = _loans.value.firstOrNull { it.id == loanId }
            ?: return ActionResult.Failure("La reserva ya no existe")
        if (loan.status != LoanStatus.RESERVED) {
            return ActionResult.Failure("Solo se pueden cancelar las reservas pendientes")
        }
        _loans.update { list -> list.filterNot { it.id == loanId } }
        updateAvailableCopies(loan.bookId, 1)
        return ActionResult.Success("Reserva cancelada correctamente")
    }

    override fun renewLoan(loanId: String): ActionResult {
        val loan = _loans.value.firstOrNull { it.id == loanId }
            ?: return ActionResult.Failure("El préstamo ya no existe")
        if (loan.status == LoanStatus.OVERDUE) {
            return ActionResult.Failure("Los préstamos vencidos no se pueden renovar")
        }
        if (loan.status != LoanStatus.ACTIVE) {
            return ActionResult.Failure("Solo se pueden renovar los préstamos activos")
        }
        if (loan.renewalCount >= 1) {
            return ActionResult.Failure("Este préstamo ya fue renovado una vez")
        }
        _loans.update { list ->
            list.map {
                if (it.id == loanId) {
                    it.copy(
                        dueDate = it.dueDate.plusDays(7),
                        renewalCount = it.renewalCount + 1
                    )
                } else {
                    it
                }
            }
        }
        return ActionResult.Success("Préstamo renovado por 7 días más")
    }

    override fun handoverLoan(loanId: String): ActionResult {
        val loan = _loans.value.firstOrNull { it.id == loanId }
            ?: return ActionResult.Failure("La reserva ya no existe")
        if (loan.status != LoanStatus.RESERVED) {
            return ActionResult.Failure("Esta reserva ya fue procesada")
        }
        _loans.update { list ->
            list.map {
                if (it.id == loanId) {
                    it.copy(
                        status = LoanStatus.ACTIVE,
                        dueDate = today.plusDays(7)
                    )
                } else {
                    it
                }
            }
        }
        return ActionResult.Success("Libro entregado. Devolución en 7 días.")
    }

    override fun returnLoan(loanId: String): ActionResult {
        val loan = _loans.value.firstOrNull { it.id == loanId }
            ?: return ActionResult.Failure("El préstamo ya no existe")
        if (loan.status != LoanStatus.ACTIVE && loan.status != LoanStatus.OVERDUE) {
            return ActionResult.Failure("Este préstamo no está pendiente de devolución")
        }
        _loans.update { list ->
            list.map {
                if (it.id == loanId) {
                    it.copy(status = LoanStatus.RETURNED, returnDate = today)
                } else {
                    it
                }
            }
        }
        updateAvailableCopies(loan.bookId, 1)
        return ActionResult.Success("Devolución registrada correctamente")
    }

    override fun directLoan(readerQuery: String, bookQuery: String): ActionResult {
        val readerText = readerQuery.trim()
        val bookText = bookQuery.trim()
        if (readerText.isBlank()) return ActionResult.Failure("Ingresa el correo o ID del lector")
        if (bookText.isBlank()) return ActionResult.Failure("Ingresa el ISBN o título del libro")

        var reader = users.firstOrNull {
            it.role == UserRole.READER &&
                (it.email.equals(readerText, ignoreCase = true) || it.id == readerText)
        }
        if (reader == null && readerText.contains("@")) {
            reader = User(
                id = "user-${UUID.randomUUID()}",
                fullName = displayName(readerText),
                email = readerText.lowercase(),
                role = UserRole.READER
            )
            users.add(reader)
        }
        if (reader == null) return ActionResult.Failure("No se encontró ningún lector con ese dato")

        val book = _books.value.firstOrNull {
            it.isbn.equals(bookText, ignoreCase = true) || it.title.contains(bookText, ignoreCase = true)
        } ?: return ActionResult.Failure("No se encontró ningún libro con ese dato")

        if (book.availableCopies <= 0) {
            return ActionResult.Failure("No hay ejemplares disponibles de este libro")
        }
        val duplicate = _loans.value.any {
            it.bookId == book.id && it.readerId == reader.id && it.status != LoanStatus.RETURNED
        }
        if (duplicate) {
            return ActionResult.Failure("El lector ya tiene este libro reservado o prestado")
        }

        val loan = Loan(
            id = "loan-${UUID.randomUUID()}",
            code = nextCode(),
            bookId = book.id,
            bookTitle = book.title,
            bookAuthor = book.author,
            readerId = reader.id,
            readerName = reader.fullName,
            readerEmail = reader.email,
            status = LoanStatus.ACTIVE,
            createdAt = today,
            dueDate = today.plusDays(7)
        )
        _loans.update { listOf(loan) + it }
        updateAvailableCopies(book.id, -1)
        return ActionResult.Success("Préstamo registrado para ${reader.fullName}")
    }

    override fun addBook(book: Book): ActionResult {
        if (book.title.isBlank()) return ActionResult.Failure("Ingresa el título del libro")
        if (book.author.isBlank()) return ActionResult.Failure("Ingresa el autor del libro")
        if (book.isbn.isBlank()) return ActionResult.Failure("Ingresa el ISBN del libro")
        if (book.isbn.length < 5) return ActionResult.Failure("El ISBN no es válido")
        if (_books.value.any { it.isbn.equals(book.isbn, ignoreCase = true) }) {
            return ActionResult.Failure("Ya existe un libro con ese ISBN")
        }
        if (book.totalCopies < 1) return ActionResult.Failure("Debe haber al menos una copia")
        val newBook = book.copy(
            id = "book-${UUID.randomUUID()}",
            isbn = book.isbn.trim(),
            totalCopies = book.totalCopies,
            availableCopies = book.totalCopies
        )
        _books.update { it + newBook }
        return ActionResult.Success("Libro agregado al inventario")
    }

    override fun updateBook(book: Book): ActionResult {
        val current = _books.value.firstOrNull { it.id == book.id }
            ?: return ActionResult.Failure("El libro ya no existe")
        if (book.title.isBlank()) return ActionResult.Failure("Ingresa el título del libro")
        if (book.author.isBlank()) return ActionResult.Failure("Ingresa el autor del libro")
        if (book.isbn.isBlank()) return ActionResult.Failure("Ingresa el ISBN del libro")
        if (_books.value.any { it.id != book.id && it.isbn.equals(book.isbn, ignoreCase = true) }) {
            return ActionResult.Failure("Ya existe un libro con ese ISBN")
        }
        val allocated = _loans.value.count {
            it.bookId == book.id &&
                (it.status == LoanStatus.RESERVED || it.status == LoanStatus.ACTIVE || it.status == LoanStatus.OVERDUE)
        }
        if (book.totalCopies < allocated) {
            return ActionResult.Failure("No puedes tener menos copias que las que están en uso ($allocated)")
        }
        val updated = current.copy(
            title = book.title.trim(),
            author = book.author.trim(),
            isbn = book.isbn.trim(),
            category = book.category.trim(),
            synopsis = book.synopsis.trim(),
            totalCopies = book.totalCopies,
            availableCopies = book.totalCopies - allocated,
            coverColor = book.coverColor
        )
        _books.update { list -> list.map { if (it.id == updated.id) updated else it } }
        return ActionResult.Success("Cambios guardados correctamente")
    }

    override fun deleteBook(bookId: String): ActionResult {
        val hasCommittedCopies = _loans.value.any {
            it.bookId == bookId && it.status != LoanStatus.RETURNED
        }
        if (hasCommittedCopies) {
            return ActionResult.Failure("No puedes eliminar un libro con copias reservadas o prestadas")
        }
        if (_books.value.none { it.id == bookId }) {
            return ActionResult.Failure("El libro ya no existe")
        }
        _books.update { list -> list.filterNot { it.id == bookId } }
        return ActionResult.Success("Libro eliminado del inventario")
    }

    override fun changePassword(currentPassword: String, newPassword: String): ActionResult {
        if (currentPassword.isBlank()) return ActionResult.Failure("Ingresa tu contraseña actual")
        if (newPassword.length < 6) {
            return ActionResult.Failure("La nueva contraseña debe tener al menos 6 caracteres")
        }
        if (currentPassword == newPassword) {
            return ActionResult.Failure("La nueva contraseña debe ser diferente a la actual")
        }
        return ActionResult.Success("Contraseña actualizada correctamente")
    }

    override fun requestPasswordReset(email: String): ActionResult {
        val normalized = email.trim()
        if (!normalized.contains("@") || normalized.length < 5) {
            return ActionResult.Failure("Ingresa un correo electrónico válido")
        }
        return ActionResult.Success("Enviamos un código de verificación a $normalized")
    }

    override fun verifyOtp(code: String): ActionResult {
        if (code.length != 6 || code.any { !it.isDigit() }) {
            return ActionResult.Failure("Ingresa el código de 6 dígitos")
        }
        return ActionResult.Success()
    }

    override fun refreshOverdueStatuses() {
        val now = today
        _loans.update { list ->
            list.map {
                if (it.status == LoanStatus.ACTIVE && it.dueDate.isBefore(now)) {
                    it.copy(status = LoanStatus.OVERDUE)
                } else {
                    it
                }
            }
        }
    }

    private fun updateAvailableCopies(bookId: String, delta: Int) {
        _books.update { list ->
            list.map { book ->
                if (book.id == bookId) {
                    book.copy(
                        availableCopies = (book.availableCopies + delta)
                            .coerceIn(0, book.totalCopies)
                    )
                } else {
                    book
                }
            }
        }
    }

    private fun nextCode(): String = "#RES-${codeCounter++}"

    private fun displayName(email: String): String {
        val local = email.substringBefore('@')
            .replace('.', ' ')
            .replace('_', ' ')
            .replace('-', ' ')
        val name = local.split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { char -> char.uppercase() }
            }
        return name.ifBlank { "Lector" }
    }

    companion object {
        private const val DEMO_READER_ID = "reader-demo"
        private const val DEMO_READER_EMAIL = "lector@biblioapp.com"

        private val DEMO_READER = User(
            id = DEMO_READER_ID,
            fullName = "Ana Torres",
            email = DEMO_READER_EMAIL,
            role = UserRole.READER
        )

        private val DEMO_LIBRARIAN = User(
            id = "librarian-demo",
            fullName = "Carlos Mendoza",
            email = "admin@biblioapp.com",
            role = UserRole.LIBRARIAN
        )

        private fun seedBooks(): List<Book> = listOf(
            Book(
                id = "book-1",
                title = "Cien años de soledad",
                author = "Gabriel García Márquez",
                isbn = "9780307474728",
                category = "Novela",
                synopsis = "La historia de la familia Buendía a lo largo de siete generaciones en el pueblo imaginario de Macondo, una obra fundamental del realismo mágico.",
                totalCopies = 5,
                availableCopies = 4,
                coverColor = 0xFF1B365D
            ),
            Book(
                id = "book-2",
                title = "Don Quijote de la Mancha",
                author = "Miguel de Cervantes",
                isbn = "9788420412146",
                category = "Clásico",
                synopsis = "Las aventuras de Alonso Quijano, un hidalgo que decide convertirse en caballero andante para defender la justicia y el honor.",
                totalCopies = 3,
                availableCopies = 3,
                coverColor = 0xFF7C2D12
            ),
            Book(
                id = "book-3",
                title = "El principito",
                author = "Antoine de Saint-Exupéry",
                isbn = "9780156012195",
                category = "Infantil",
                synopsis = "Un piloto perdido en el desierto conoce a un pequeño príncipe que llega de otro planeta y le comparte su mirada sobre la vida y la amistad.",
                totalCopies = 4,
                availableCopies = 3,
                coverColor = 0xFF0F766E
            ),
            Book(
                id = "book-4",
                title = "La sombra del viento",
                author = "Carlos Ruiz Zafón",
                isbn = "9780143034902",
                category = "Misterio",
                synopsis = "En la Barcelona de posguerra, un joven descubre un libro maldito y se sumerge en una investigación llena de secretos y memorias.",
                totalCopies = 3,
                availableCopies = 3,
                coverColor = 0xFF581C87
            ),
            Book(
                id = "book-5",
                title = "Sapiens: De animales a dioses",
                author = "Yuval Noah Harari",
                isbn = "9780062316097",
                category = "Historia",
                synopsis = "Un recorrido por la historia de la humanidad, desde las primeras especies hasta las revoluciones agrícola, científica y digital.",
                totalCopies = 4,
                availableCopies = 3,
                coverColor = 0xFF9F1239
            ),
            Book(
                id = "book-6",
                title = "Código limpio",
                author = "Robert C. Martin",
                isbn = "9780132350884",
                category = "Tecnología",
                synopsis = "Principios, patrones y prácticas para escribir código legible, mantenible y profesional en cualquier lenguaje de programación.",
                totalCopies = 2,
                availableCopies = 2,
                coverColor = 0xFF334155
            )
        )

        private fun seedLoans(): List<Loan> {
            val today = LocalDate.now()
            return listOf(
                Loan(
                    id = "loan-1",
                    code = "#RES-4821",
                    bookId = "book-3",
                    bookTitle = "El principito",
                    bookAuthor = "Antoine de Saint-Exupéry",
                    readerId = DEMO_READER_ID,
                    readerName = DEMO_READER.fullName,
                    readerEmail = DEMO_READER.email,
                    status = LoanStatus.RESERVED,
                    createdAt = today,
                    dueDate = today.plusDays(1)
                ),
                Loan(
                    id = "loan-2",
                    code = "#RES-4822",
                    bookId = "book-1",
                    bookTitle = "Cien años de soledad",
                    bookAuthor = "Gabriel García Márquez",
                    readerId = DEMO_READER_ID,
                    readerName = DEMO_READER.fullName,
                    readerEmail = DEMO_READER.email,
                    status = LoanStatus.ACTIVE,
                    createdAt = today.minusDays(2),
                    dueDate = today.plusDays(3)
                ),
                Loan(
                    id = "loan-3",
                    code = "#RES-4823",
                    bookId = "book-5",
                    bookTitle = "Sapiens: De animales a dioses",
                    bookAuthor = "Yuval Noah Harari",
                    readerId = DEMO_READER_ID,
                    readerName = DEMO_READER.fullName,
                    readerEmail = DEMO_READER.email,
                    status = LoanStatus.OVERDUE,
                    createdAt = today.minusDays(20),
                    dueDate = today.minusDays(4)
                ),
                Loan(
                    id = "loan-4",
                    code = "#RES-4824",
                    bookId = "book-4",
                    bookTitle = "La sombra del viento",
                    bookAuthor = "Carlos Ruiz Zafón",
                    readerId = DEMO_READER_ID,
                    readerName = DEMO_READER.fullName,
                    readerEmail = DEMO_READER.email,
                    status = LoanStatus.RETURNED,
                    createdAt = today.minusDays(24),
                    dueDate = today.minusDays(10),
                    returnDate = today.minusDays(11)
                )
            )
        }
    }
}
