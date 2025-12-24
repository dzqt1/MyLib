package com.example.mylib.data.utils

import android.util.Log
import com.example.mylib.data.model.BookContent
import com.example.mylib.data.model.Chapter
import org.jsoup.Jsoup
import java.io.File
import nl.siegmann.epublib.domain.Book
import nl.siegmann.epublib.epub.EpubReader
import java.io.FileInputStream

class EpubParser {

    fun parseEpub(file: File): BookContent? {
        return try {
            // Đọc file epub
            val fileInputStream = FileInputStream(file)
            val book: Book = EpubReader().readEpub(fileInputStream)

            // Duyệt qua danh sách các chương (Spine)
            // Spine là xương sống của sách, quy định thứ tự đọc
            val chapters = book.spine.spineReferences.mapIndexed { index, spineReference ->

                // Lấy resource (file html) tương ứng
                val resource = spineReference.resource
                val rawHtml = String(resource.data, charset("UTF-8"))

                // Lấy tiêu đề chương (Nếu không có thì đặt mặc định)
                val chapterTitle = resource.title ?: "Chương ${index + 1}"

                Chapter(
                    id = "chap_$index", // ID đơn giản để demo
                    title = chapterTitle,
                    content = rawHtml
                )
            }

            BookContent(
                title = book.title,
                chapters = chapters
            )

        } catch (e: Exception) {
            Log.e("EpubParser", "Lỗi parse sách: ${e.message}")
            e.printStackTrace() // In ra stacktrace để debug dễ hơn
            null
        }
    }
}
