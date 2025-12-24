package com.example.mylib.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylib.data.model.BookContent
import com.example.mylib.data.utils.EpubParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class ReaderViewModel : ViewModel() {

    private val epubParser = EpubParser()

    private val _bookContent = MutableStateFlow<BookContent?>(null)
    val bookContent: StateFlow<BookContent?> = _bookContent

    // Font Size State
    private val _fontSize = MutableStateFlow(16f)
    val fontSize: StateFlow<Float> = _fontSize

    // Font Family State
    private val _fontName = MutableStateFlow("SERIF") // Font mặc định là Serif
    val fontName: StateFlow<String> = _fontName

    fun loadBook(filePath: String) {
        viewModelScope.launch {
            val file = File(filePath)
            if (file.exists()) {
                val content = epubParser.parseEpub(file)
                _bookContent.value = content
            }
        }
    }

    fun increaseFontSize() {
        if (_fontSize.value < 30f) { // Giới hạn max
            _fontSize.value += 2f
        }
    }

    fun decreaseFontSize() {
        if (_fontSize.value > 10f) { // Giới hạn min
            _fontSize.value -= 2f
        }
    }

    fun changeFont(newFontName: String) {
        _fontName.value = newFontName
    }
}
