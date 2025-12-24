package com.example.mylib.data.repository

import com.example.mylib.data.model.User
import kotlinx.coroutines.delay

class AuthRepository {

    // Hàm giả
    suspend fun login(username: String, password: String): Result<User> {
        // Đợi 1.5 giây như đang gọi server
        delay(1500)

        // Mock Logic: Tài khoản là "admin" / "123456"
        return if (username == "admin" && password == "123456") {
            val fakeUser = User("u001", "admin", "Admin User")
            Result.success(fakeUser)
        } else {
            Result.failure(Exception("Sai tên đăng nhập hoặc mật khẩu"))
        }
    }
}