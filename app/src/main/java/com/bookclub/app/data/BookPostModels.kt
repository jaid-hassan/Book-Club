package com.bookclub.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String,
    val username: String,
    val usernameLowercase: String,
    val email: String
)

data class BookPost(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val bookTitle: String = "",
    val bookTitleLowercase: String = "",
    val genre: String = "",
    val genreLowercase: String = "",
    val rating: Long = 0L,
    val description: String = "",
    val coverImageBase64: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): BookPost? {
            val uid = document.getString("uid") ?: return null
            return BookPost(
                id = document.id,
                uid = uid,
                username = document.getString("username") ?: "reader",
                bookTitle = document.getString("bookTitle") ?: "",
                bookTitleLowercase = document.getString("bookTitleLowercase") ?: "",
                genre = document.getString("genre") ?: "",
                genreLowercase = document.getString("genreLowercase") ?: "",
                rating = document.getLong("rating") ?: 0L,
                description = document.getString("description") ?: "",
                coverImageBase64 = document.getString("coverImageBase64") ?: "",
                createdAt = document.getTimestamp("createdAt")
            )
        }
    }
}
