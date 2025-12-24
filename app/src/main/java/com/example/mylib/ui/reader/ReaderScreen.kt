package com.example.mylib.ui.reader

import android.graphics.Typeface
import android.text.Html
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    filePath: String,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    // Load sách ngay khi mở màn hình
    LaunchedEffect(filePath) {
        viewModel.loadBook(filePath)
    }

    val bookContent by viewModel.bookContent.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()
    val fontName by viewModel.fontName.collectAsState() // Lấy trạng thái font

    // Giao diện
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bookContent?.title ?: "Đang tải...") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                }
            )
        },
        bottomBar = {
            // Thanh công cụ giờ có thêm chức năng đổi font
            ReaderBottomBar(
                onIncreaseFont = { viewModel.increaseFontSize() },
                onDecreaseFont = { viewModel.decreaseFontSize() },
                onFontChange = { newFont -> viewModel.changeFont(newFont) } // Truyền sự kiện đổi font
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5DC))
        ) {
            if (bookContent == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(bookContent!!.chapters) { chapter ->
                        Column(modifier = Modifier.padding(bottom = 32.dp)) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Truyền cả cỡ chữ và tên font
                            HtmlTextView(
                                html = chapter.content,
                                fontSize = fontSize,
                                fontName = fontName
                            )
                        }
                        Divider(color = Color.Gray.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun HtmlTextView(html: String, fontSize: Float, fontName: String) {
    val textColor = Color.Black.toArgb()

    // Chọn Typeface (font) dựa vào tên
    val typeface = when (fontName) {
        "SANS_SERIF" -> Typeface.SANS_SERIF
        else -> Typeface.SERIF // Mặc định là Serif
    }

    AndroidView(factory = { context ->
        TextView(context).apply {
            setTextColor(textColor)
        }
    }, update = { textView ->
        textView.textSize = fontSize
        textView.typeface = typeface // Áp dụng font chữ
        textView.text = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
    })
}


@Composable
fun ReaderBottomBar(
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onFontChange: (String) -> Unit // Callback để đổi font
) {
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nhóm điều khiển cỡ chữ
            IconButton(onClick = onDecreaseFont) {
                Icon(Icons.Default.Remove, contentDescription = "Giảm cỡ chữ")
            }
            Text("Cỡ chữ", style = MaterialTheme.typography.labelLarge)
            IconButton(onClick = onIncreaseFont) {
                Icon(Icons.Default.Add, contentDescription = "Tăng cỡ chữ")
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Nhóm điều khiển font chữ
            Button(onClick = { onFontChange("SERIF") }, elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)) {
                Text("Serif")
            }
            Button(onClick = { onFontChange("SANS_SERIF") }, elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)) {
                Text("Sans")
            }
        }
    }
}
