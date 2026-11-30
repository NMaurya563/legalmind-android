package com.example.legalmind
import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper

fun extractTextFromPdf(context: Context, uri: Uri): String {
    val inputStream = context.contentResolver.openInputStream(uri)
    val document = PDDocument.load(inputStream)
    val text = PDFTextStripper().getText(document)
    document.close()
    return text
}