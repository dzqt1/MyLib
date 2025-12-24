package com.example.mylib.data.repository

import android.content.Context
import android.net.Uri
import com.example.mylib.data.model.FirebaseBook
import com.example.mylib.data.remote.RetrofitClient
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream


class BookRepository(private val context: Context) {

    private val dbRef by lazy {
        FirebaseDatabase.getInstance().getReference("books")
    }

    // 1. Lấy danh sách sách (Realtime)
    fun getBooksFromFirebase(): Flow<List<FirebaseBook>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val books = mutableListOf<FirebaseBook>()
                for (child in snapshot.children) {
                    val book = child.getValue(FirebaseBook::class.java)
                    // Gán lại ID từ key của node (nếu trong model chưa có)
                    if (book != null) {
                        books.add(book.copy(id = child.key ?: ""))
                    }
                }
                trySend(books) // Gửi list sách về ViewModel
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        dbRef.addValueEventListener(listener)
        awaitClose { dbRef.removeEventListener(listener) }
    }

    // 2. Tải file từ Firebase Storage về máy
    suspend fun downloadBookFile(book: FirebaseBook): File? {
        // 1. Kiểm tra link hợp lệ
        if (book.fileUrl.isBlank()) return null

        return withContext(Dispatchers.IO) {
            try {
                // 2. Xác định nơi lưu file
                // Tạo thư mục "books" trong bộ nhớ riêng của app
                val booksDir = File(context.filesDir, "books")
                if (!booksDir.exists()) booksDir.mkdirs()

                // Đặt tên file theo ID sách để tránh trùng lặp và dễ quản lý cache
                // Ví dụ: book_12345.epub
                val fileName = "${book.id}.epub"
                val destinationFile = File(booksDir, fileName)

                // [Optional] Cache đơn giản: Nếu file đã có rồi thì trả về luôn, không tải lại
                if (destinationFile.exists() && destinationFile.length() > 0) {
                    return@withContext destinationFile
                }

                // 3. Gọi Retrofit để tải file
                // Retrofit đủ thông minh để bỏ qua BaseURL nếu fileUrl là đường dẫn tuyệt đối (có http...)
                val responseBody = RetrofitClient.api.downloadFile(book.fileUrl)

                // 4. Lưu dữ liệu (Stream) vào file
                saveToDisk(responseBody, destinationFile)

                // Trả về file hoàn chỉnh
                destinationFile
            } catch (e: Exception) {
                e.printStackTrace()
                null // Trả về null nếu lỗi
            }
        }
    }

    // Hàm tiện ích để ghi stream ra file
    private fun saveToDisk(body: ResponseBody, file: File) {
        body.byteStream().use { inputStream ->
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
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


/*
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

 */