package com.example.mylib.data.model

import com.google.firebase.database.IgnoreExtraProperties
import com.google.gson.annotations.SerializedName

data class OpenLibraryResponse(
    val docs: List<FirebaseBook>
)

/*
data class FirebaseBook(
    val key: String,               // ID sách (VD: /works/OL123W)
    val title: String,
    val author_name: List<String>?, // Có thể null hoặc nhiều tác giả
    val cover_i: Int?,

    @SerializedName("ia")
    val iaCollection: List<String>?
) {
    // Helper function để lấy link ảnh bìa chất lượng trung bình (M)
    fun getCoverUrl(): String {
        return if (cover_i != null) {
            "https://covers.openlibrary.org/b/id/$cover_i-M.jpg"
        } else {
            "https://via.placeholder.com/150" // Ảnh mặc định nếu không có bìa
        }
    }

    fun getEpubDownloadUrl(): String? {
        val iaId = iaCollection?.firstOrNull() // Lấy ID đầu tiên
        return if (iaId != null) {
            "https://archive.org/download/$iaId/$iaId.epub"
        } else {
            null
        }
    }
}

 */


@IgnoreExtraProperties
data class FirebaseBook(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val coverUrl: String = "", // Link ảnh bìa
    val fileUrl: String = ""   // Link file epub
)
