package com.example.mylib.data.repository

import com.example.mylib.data.model.User
import kotlinx.coroutines.delay

class AuthRepository {
    // Danh sách user giả lập (Mặc định có admin)
    private val mockUsers = mutableListOf(
        User("u001", "admin", "Admin User")
    )

    // Map lưu mật khẩu (Chỉ demo, thực tế không lưu password plaintext thế này!)
    private val mockPasswords = mutableMapOf(
        "admin" to "123456"
    )

    suspend fun login(username: String, pass: String): Result<User> {
        delay(1000) // Giả lập mạng lag

        // Kiểm tra trong danh sách đã đăng ký
        if (mockPasswords.containsKey(username) && mockPasswords[username] == pass) {
            val user = mockUsers.find { it.username == username }!!
            return Result.success(user)
        }
        return Result.failure(Exception("Sai tài khoản hoặc mật khẩu"))
    }

    suspend fun register(username: String, pass: String, fullName: String): Result<User> {
        delay(1000)

        if (mockPasswords.containsKey(username)) {
            return Result.failure(Exception("Tài khoản đã tồn tại"))
        }

        // Tạo user mới và lưu lại
        val newUser = User("u${System.currentTimeMillis()}", username, fullName)
        mockUsers.add(newUser)
        mockPasswords[username] = pass

        return Result.success(newUser)
    }
}