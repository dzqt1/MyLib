package com.example.mylib

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mylib.ui.auth.AuthViewModel
import com.example.mylib.ui.auth.LoginScreen
import com.example.mylib.ui.auth.RegisterScreen
import com.example.mylib.ui.reader.ReaderScreen
import com.example.mylib.ui.search.SearchBookScreen
import com.google.firebase.FirebaseApp
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Áp dụng Theme
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Lấy Application Context từ LocalContext
    val context = LocalContext.current
    val application = context.applicationContext as Application

    // Khởi tạo ViewModel với factory và truyền application vào
    val authViewModel: AuthViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(application) as T
        }
    })

    NavHost(navController = navController, startDestination = "login_screen") {

        // Màn hình Login
        composable("login_screen") {
            LoginScreen(
                viewModel = authViewModel, // Truyền chung 1 ViewModel
                onLoginSuccess = {
                    navController.navigate("search_screen") {
                        popUpTo("login_screen") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register_screen")
                }
            )
        }

        composable("register_screen") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    // Đăng ký thành công -> Vào thẳng app
                    navController.navigate("search_screen") {
                        popUpTo("login_screen") { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("search_screen") {
            SearchBookScreen(
                onNavigateToReader = { file ->
                    val encodedPath = URLEncoder.encode(file.absolutePath, StandardCharsets.UTF_8.toString())
                    navController.navigate("reader_screen/$encodedPath")
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login_screen") {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(
            route = "reader_screen/{filePath}",
            arguments = listOf(navArgument("filePath") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString("filePath") ?: ""
            val decodedPath = URLDecoder.decode(encodedPath, StandardCharsets.UTF_8.toString())
            ReaderScreen(
                filePath = decodedPath,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
