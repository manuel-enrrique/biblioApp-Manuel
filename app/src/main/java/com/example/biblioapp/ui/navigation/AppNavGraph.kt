package com.example.biblioapp.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.biblioapp.data.model.ScanMode
import com.example.biblioapp.data.model.UserRole
import com.example.biblioapp.ui.components.BiblioBottomBar
import com.example.biblioapp.ui.screens.auth.ForgotPasswordScreen
import com.example.biblioapp.ui.screens.auth.LoginScreen
import com.example.biblioapp.ui.screens.auth.NewPasswordScreen
import com.example.biblioapp.ui.screens.auth.RegisterScreen
import com.example.biblioapp.ui.screens.auth.VerifyOtpScreen
import com.example.biblioapp.ui.screens.librarian.BookFormScreen
import com.example.biblioapp.ui.screens.librarian.DirectLoanScreen
import com.example.biblioapp.ui.screens.librarian.LibrarianBookDetailScreen
import com.example.biblioapp.ui.screens.librarian.LibrarianDashboardScreen
import com.example.biblioapp.ui.screens.librarian.LibrarianInventoryScreen
import com.example.biblioapp.ui.screens.librarian.LibrarianLoansScreen
import com.example.biblioapp.ui.screens.librarian.ScannerScreen
import com.example.biblioapp.ui.screens.reader.ReaderBookDetailScreen
import com.example.biblioapp.ui.screens.reader.ReaderCatalogScreen
import com.example.biblioapp.ui.screens.reader.ReaderLoansScreen
import com.example.biblioapp.ui.screens.shared.ChangePasswordScreen
import com.example.biblioapp.ui.screens.shared.ProfileScreen
import com.example.biblioapp.ui.viewmodel.BiblioViewModel

@Composable
fun BiblioApp(viewModel: BiblioViewModel = viewModel()) {
    val navController = rememberNavController()
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val showBottomBar = user != null && isTopLevelRoute(currentRoute)

    val navigateToTab: (String) -> Unit = { route ->
        val rootRoute = if (user?.role == UserRole.LIBRARIAN) {
            Routes.LIBRARIAN_DASHBOARD
        } else {
            Routes.READER_CATALOG
        }
        navController.navigate(route) {
            popUpTo(rootRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val currentUser = user
            if (showBottomBar && currentUser != null) {
                BiblioBottomBar(
                    role = currentUser.role,
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoggedIn = { role ->
                        val destination = if (role == UserRole.LIBRARIAN) {
                            Routes.LIBRARIAN_DASHBOARD
                        } else {
                            Routes.READER_CATALOG
                        }
                        navController.navigate(destination) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onForgotPassword = {
                        navController.navigate(Routes.FORGOT_PASSWORD)
                    },
                    onRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onRegistered = {
                        navController.popBackStack(Routes.LOGIN, false)
                    }
                )
            }

            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onCodeSent = { email ->
                        navController.navigate(Routes.verifyOtp(email))
                    }
                )
            }

            composable(
                route = Routes.VERIFY_OTP,
                arguments = listOf(
                    navArgument("email") { type = NavType.StringType }
                )
            ) { entry ->
                val email = entry.arguments?.getString("email").orEmpty()
                VerifyOtpScreen(
                    viewModel = viewModel,
                    email = email,
                    onBack = { navController.popBackStack() },
                    onVerified = {
                        navController.navigate(Routes.NEW_PASSWORD)
                    }
                )
            }

            composable(Routes.NEW_PASSWORD) {
                NewPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack(Routes.LOGIN, false)
                    }
                )
            }

            composable(Routes.READER_CATALOG) {
                ReaderCatalogScreen(
                    viewModel = viewModel,
                    onBookClick = { bookId ->
                        navController.navigate(Routes.readerBook(bookId))
                    }
                )
            }

            composable(
                route = Routes.READER_BOOK,
                arguments = listOf(
                    navArgument("bookId") { type = NavType.StringType }
                )
            ) { entry ->
                ReaderBookDetailScreen(
                    viewModel = viewModel,
                    bookId = entry.arguments?.getString("bookId").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onReserved = {
                        navController.navigate(Routes.readerLoans("EN_CURSO")) {
                            popUpTo(Routes.READER_CATALOG) { inclusive = false }
                        }
                    }
                )
            }

            composable(
                route = Routes.READER_LOANS,
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.StringType
                        defaultValue = "EN_CURSO"
                    }
                )
            ) { entry ->
                ReaderLoansScreen(
                    viewModel = viewModel,
                    initialTab = entry.arguments?.getString("tab") ?: "EN_CURSO",
                    onGoToCatalog = {
                        navController.navigate(Routes.READER_CATALOG) {
                            popUpTo(Routes.READER_CATALOG) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.LIBRARIAN_DASHBOARD) {
                LibrarianDashboardScreen(
                    viewModel = viewModel,
                    onScanQr = {
                        navController.navigate(Routes.scanner(ScanMode.LOAN_QR))
                    },
                    onNewBook = {
                        navController.navigate(Routes.bookForm())
                    },
                    onDirectLoan = {
                        navController.navigate(Routes.DIRECT_LOAN)
                    },
                    onOpenLoans = { tab ->
                        navController.navigate(Routes.librarianLoans(tab)) {
                            popUpTo(Routes.LIBRARIAN_DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.LIBRARIAN_INVENTORY) {
                LibrarianInventoryScreen(
                    viewModel = viewModel,
                    onBookClick = { bookId ->
                        navController.navigate(Routes.librarianBook(bookId))
                    },
                    onAddBook = {
                        navController.navigate(Routes.bookForm())
                    },
                    onScan = {
                        navController.navigate(Routes.scanner(ScanMode.SEARCH_BOOK))
                    }
                )
            }

            composable(
                route = Routes.LIBRARIAN_BOOK,
                arguments = listOf(
                    navArgument("bookId") { type = NavType.StringType }
                )
            ) { entry ->
                LibrarianBookDetailScreen(
                    viewModel = viewModel,
                    bookId = entry.arguments?.getString("bookId").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onEdit = { bookId ->
                        navController.navigate(Routes.bookForm(bookId))
                    },
                    onDeleted = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.BOOK_FORM,
                arguments = listOf(
                    navArgument("bookId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                BookFormScreen(
                    viewModel = viewModel,
                    bookId = entry.arguments?.getString("bookId"),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onScanIsbn = {
                        navController.navigate(Routes.scanner(ScanMode.FILL_ISBN))
                    }
                )
            }

            composable(
                route = Routes.LIBRARIAN_LOANS,
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.StringType
                        defaultValue = "POR_ENTREGAR"
                    }
                )
            ) { entry ->
                LibrarianLoansScreen(
                    viewModel = viewModel,
                    initialTab = entry.arguments?.getString("tab") ?: "POR_ENTREGAR",
                    onScanQr = {
                        navController.navigate(Routes.scanner(ScanMode.LOAN_QR))
                    },
                    onDirectLoan = {
                        navController.navigate(Routes.DIRECT_LOAN)
                    }
                )
            }

            composable(Routes.DIRECT_LOAN) {
                DirectLoanScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onRegistered = {
                        navController.navigate(Routes.librarianLoans("ACTIVOS")) {
                            popUpTo(Routes.LIBRARIAN_DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onScanBook = {
                        navController.navigate(Routes.scanner(ScanMode.FILL_ISBN))
                    }
                )
            }

            composable(
                route = Routes.SCANNER,
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType }
                )
            ) { entry ->
                val mode = runCatching {
                    ScanMode.valueOf(entry.arguments?.getString("mode").orEmpty())
                }.getOrDefault(ScanMode.FILL_ISBN)
                ScannerScreen(
                    viewModel = viewModel,
                    mode = mode,
                    onClose = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    viewModel = viewModel,
                    onChangePassword = {
                        navController.navigate(Routes.CHANGE_PASSWORD)
                    },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.CHANGE_PASSWORD) {
                ChangePasswordScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun isTopLevelRoute(route: String?): Boolean {
    if (route == null) return false
    return route == Routes.READER_CATALOG ||
        route.startsWith("reader/loans") ||
        route == Routes.LIBRARIAN_DASHBOARD ||
        route == Routes.LIBRARIAN_INVENTORY ||
        route.startsWith("librarian/loans") ||
        route == Routes.PROFILE
}
