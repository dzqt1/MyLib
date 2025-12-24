package com.example.mylib.ui.search

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylib.data.model.FirebaseBook
import com.example.mylib.data.remote.RetrofitClient
import com.example.mylib.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

// Các trạng thái của màn hình
sealed interface BookUiState {
    data object Loading : BookUiState
    data class Success(val books: List<FirebaseBook>) : BookUiState
    data class Error(val message: String) : BookUiState
    data object Idle : BookUiState // Trạng thái ban đầu
}

sealed interface DownloadState {
    data object Idle : DownloadState                                    // Chưa làm gì
    data class Downloading(val bookTitle: String) : DownloadState       // Đang tải
    data class Success(val file: File, val bookTitle: String) : DownloadState // Tải xong
    data class Error(val message: String) : DownloadState               // Lỗi
}

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BookRepository(application.applicationContext)

    // Danh sách gốc từ Firebase (Full list)
    private val _allBooks = MutableStateFlow<List<FirebaseBook>>(emptyList())

    // Danh sách hiển thị trên UI (Đã qua lọc tìm kiếm)
    private val _uiBooks = MutableStateFlow<List<FirebaseBook>>(emptyList())
    val uiBooks = _uiBooks.asStateFlow()

    // State download (Giữ nguyên logic cũ)
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()

    init {
        loadBooksFromFirebase()
    }

    private fun loadBooksFromFirebase() {
        viewModelScope.launch {
            // Lắng nghe realtime từ Repository
            repository.getBooksFromFirebase().collect { list ->
                _allBooks.value = list
                _uiBooks.value = list // Mặc định hiển thị hết
            }
        }
    }

    // Hàm search bây giờ chỉ là lọc local
    fun onSearchQueryChanged(query: String) {
        val filtered = if (query.isBlank()) {
            _allBooks.value
        } else {
            _allBooks.value.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                        book.author.contains(query, ignoreCase = true)
            }
        }
        _uiBooks.value = filtered
    }

    /*
    private val repository = BookRepository(application.applicationContext)
    private val _uiState = MutableStateFlow<BookUiState>(BookUiState.Idle)
    val uiState = _uiState.asStateFlow()
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()
    fun searchBooks(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.value = BookUiState.Loading
            try {
                // Gọi API
                val response = RetrofitClient.api.searchBooks(query)
                // Update state thành công
                _uiState.value = BookUiState.Success(response.docs)
            } catch (e: Exception) {
                // Update state lỗi
                _uiState.value = BookUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

     */

    fun downloadBook(book: FirebaseBook) {
        viewModelScope.launch {
            _downloadState.value = DownloadState.Downloading(book.title)

            val file = repository.downloadBookFile(book)

            if (file != null) {
                _downloadState.value = DownloadState.Success(file, book.title)
            } else {
                _downloadState.value = DownloadState.Error("Link tải lỗi hoặc không truy cập được.")
            }
        }
        /*
        viewModelScope.launch {
            // Kiểm tra xem sách có link tải (Internet Archive ID) không
            if (book.getEpubDownloadUrl() == null) {
                _downloadState.value = DownloadState.Error("Sách này không có bản số hóa (Epub) để tải.")
                return@launch
            }

            // Cập nhật trạng thái đang tải
            _downloadState.value = DownloadState.Downloading(book.title)

            // Gọi Repository để tải file thật
            // (Repository sẽ chạy trong Dispatchers.IO để không chặn UI)
            val file = repository.downloadAndSaveBook(book)

            // Kiểm tra kết quả
            if (file != null && file.exists() && file.length() > 0) {
                _downloadState.value = DownloadState.Success(file, book.title)
            } else {
                _downloadState.value = DownloadState.Error("Tải thất bại. Vui lòng kiểm tra kết nối mạng.")
            }
        }

         */
    }

    fun importLocalBook(uri: Uri) {
        viewModelScope.launch {
            _downloadState.value = DownloadState.Downloading("Đang nhập sách...")

            val file = repository.importBookFromUri(uri)

            if (file != null && file.exists()) {
                // Import thành công -> Coi như download thành công
                _downloadState.value = DownloadState.Success(file, "Sách đã nhập")
            } else {
                _downloadState.value = DownloadState.Error("Không thể mở file này.")
            }
        }
    }

    fun resetDownloadState() {
        _downloadState.value = DownloadState.Idle
    }
}