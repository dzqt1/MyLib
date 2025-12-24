package com.example.mylib.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.mylib.data.model.BookDoc
import com.example.mylib.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class BookRepository(private val context: Context) {

    // Hàm lưu file từ network xuống bộ nhớ máy
    suspend fun downloadAndSaveBook(book: BookDoc): File? {
        val downloadUrl = book.getEpubDownloadUrl() ?: return null

        return withContext(Dispatchers.IO) {
            try {
                Log.d("BookRepository", "Downloading book: $downloadUrl")

                // Gọi API lấy luồng dữ liệu (stream)
                val responseBody = RetrofitClient.api.downloadFile(downloadUrl)

                // Tạo file đích trong thư mục "books" của app
                val booksDir = File(context.filesDir, "books")
                if (!booksDir.exists()) booksDir.mkdirs()

                // Tên file theo ID sách để tránh trùng
                // replace ký tự đặc biệt
                val fileName = "${book.key.replace("/", "_")}.epub"
                val destinationFile = File(booksDir, fileName)

                // Ghi stream vào file
                saveToDisk(responseBody, destinationFile)

                // Trả về file đã lưu thành công
                destinationFile
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    private fun saveToDisk(body: ResponseBody, file: File) {
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null

        try {
            inputStream = body.byteStream()
            outputStream = FileOutputStream(file)
            val buffer = ByteArray(4096)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }
            outputStream.flush()
        } finally {
            inputStream?.close()
            outputStream?.close()
        }
    }

    suspend fun importBookFromUri(uri: Uri): File? {
        return withContext(Dispatchers.IO) {
            try {
                // Lấy ContentResolver để đọc dữ liệu từ Uri
                val contentResolver = context.contentResolver

                // Tạo file đích trong thư mục "imported_books"
                val importedDir = File(context.filesDir, "imported_books")
                if (!importedDir.exists()) importedDir.mkdirs()

                // Đặt tên file tạm (hoặc lấy tên thật nếu query metadata)
                val fileName = "imported_${System.currentTimeMillis()}.epub"
                val destinationFile = File(importedDir, fileName)

                // Copy luồng dữ liệu (Stream)
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(destinationFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }

                // Trả về file đã copy xong
                destinationFile
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}