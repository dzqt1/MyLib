package com.example.mylib

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mylib.ui.auth.LoginScreen
import com.example.mylib.ui.reader.ReaderScreen
import com.example.mylib.ui.search.SearchBookScreen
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

    NavHost(navController = navController, startDestination = "login_screen") {

        // Màn hình Login
        composable("login_screen") {
            LoginScreen(
                onLoginSuccess = {
                    // Điều hướng sang Search Screen
                    navController.navigate("search_screen") {
                        // Xóa toàn bộ lịch sử back stack cho đến khi gặp search_screen
                        popUpTo("login_screen") { inclusive = true }
                    }
                }
            )
        }

        composable("search_screen") {
            SearchBookScreen(
                onNavigateToReader = { file ->
                    val encodedPath = URLEncoder.encode(file.absolutePath, StandardCharsets.UTF_8.toString())
                    navController.navigate("reader_screen/$encodedPath")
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