package com.example.mylib.data.model

data class BookContent(
    val title: String,
    val chapters: List<Chapter>
)

data class Chapter(
    val id: String,       // ID tham chiếu (để dùng cho bookmark sau này)
    val title: String,    // Tên chương (VD: Chapter 1)
    val content: String   // Nội dung văn bản thuần
)