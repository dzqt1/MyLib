package com.example.mylib.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mylib.data.model.BookDoc

@Composable
fun BookItem(book: BookDoc, onClick: (BookDoc) -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(260.dp) // Chiều cao cố định cho đẹp đội hình
            .clickable { onClick(book) },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            // Hiển thị ảnh bìa từ URL
            AsyncImage(
                model = book.getCoverUrl(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.7f), // Chiếm 70% chiều cao card
                contentScale = ContentScale.Crop
            )

            // Thông tin sách
            Column(modifier = Modifier.padding(8.dp).weight(0.3f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.author_name?.joinToString(", ") ?: "Unknown Author",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1
                )
            }
        }
    }
}