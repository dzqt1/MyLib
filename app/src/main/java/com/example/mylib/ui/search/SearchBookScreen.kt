package com.example.mylib.ui.search

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.FolderOpen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBookScreen(
    viewModel: BookViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateToReader: (File) -> Unit,
    onLogout: () -> Unit // THÊM: Callback để xử lý đăng xuất
) {

    // State của danh sách sách và download
    val books by viewModel.uiBooks.collectAsState()
    val downloadState by viewModel.downloadState.collectAsState()

    // State của thanh tìm kiếm
    var query by remember { mutableStateOf("") }

    // Xử lý sự kiện Download thành công (Giữ nguyên code cũ)
    LaunchedEffect(downloadState) {
        if (downloadState is DownloadState.Success) {
            val file = (downloadState as DownloadState.Success).file
            onNavigateToReader(file)
            viewModel.resetDownloadState()
        }
    }

    /*
    var query by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val downloadState by viewModel.downloadState.collectAsState()

     */

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        // Callback khi người dùng chọn file xong
        if (uri != null) {
            viewModel.importLocalBook(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tìm kiếm sách") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Đăng xuất"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Mở bộ chọn file, chỉ lọc file epub
                    filePickerLauncher.launch("application/epub+zip")
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = "Mở file từ máy")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues) // Quan trọng!
        ) {


            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // --- THANH TÌM KIẾM ---
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        viewModel.onSearchQueryChanged(it) // Gọi lọc ngay khi gõ
                    },
                    label = { Text("Tìm trong thư viện...") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- DANH SÁCH SÁCH ---
                if (books.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (query.isNotEmpty()) {
                            Text("Không tìm thấy sách nào khớp với từ khóa.")
                        } else {
                            // Trường hợp chưa có dữ liệu từ Firebase hoặc kho sách trống
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(books) { book ->
                            BookItem(
                                book = book,
                                onClick = { selectedBook ->
                                    // Kiểm tra nếu đã có file rồi thì mở luôn, chưa có thì tải
                                    viewModel.downloadBook(selectedBook)
                                }
                            )
                        }
                    }
                }
            }

            // --- DIALOG LOADING KHI TẢI SÁCH ---
            if (downloadState is DownloadState.Downloading) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Đang tải sách...") },
                    text = { LinearProgressIndicator() }, // Thanh loading chạy ngang cho đẹp
                    confirmButton = {}
                )
            }

                /*
                // Search Bar
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Nhập tên sách (VD: Android, Harry Potter)") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { viewModel.searchBooks(query) }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Content Area
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = uiState) {
                        is BookUiState.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                        is BookUiState.Success -> {
                            if (state.books.isEmpty()) {
                                Text("Không tìm thấy sách nào.", modifier = Modifier.align(Alignment.Center))
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2), // Chia 2 cột
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    items(state.books) { book ->
                                        BookItem(book = book, onClick = { selectedBook ->
                                            // GỌI VIEWMODEL ĐỂ BẮT ĐẦU TẢI SÁCH
                                            viewModel.downloadBook(selectedBook)
                                        })
                                    }
                                }
                            }
                        }
                        is BookUiState.Error -> {
                            Text("Lỗi: ${state.message}", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                        }
                        is BookUiState.Idle -> {
                            Text("Hãy nhập từ khóa để tìm kiếm.", modifier = Modifier.align(Alignment.Center))
                        }
                    }

                    // Hiển thị vòng xoay loading KHI ĐANG TẢI SÁCH
                    if (downloadState is DownloadState.Downloading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Đang tải sách...")
                            }
                        }
                    }
                }


            }
            */
            LaunchedEffect(downloadState) {
                if (downloadState is DownloadState.Success) {
                    val file = (downloadState as DownloadState.Success).file
                    onNavigateToReader(file) // <--- hàm chuyển màn hình
                    viewModel.resetDownloadState()
                }
            }
        }
    }
}
