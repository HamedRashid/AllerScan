package com.allerscan.app.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.allerscan.app.database.DatabaseHelper
import com.allerscan.app.models.User
import java.security.MessageDigest

class UserRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun registerUser(name: String, email: String, password: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
            put("password", hashPassword(password))
        }
        return db.insert(DatabaseHelper.TABLE_USER, null, values)
    }

    fun loginUser(email: String, password: String): User? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_USER,
            arrayOf("id", "name", "email", "created_at"),
            "email = ? AND password = ?",
            arrayOf(email, hashPassword(password)),
            null, null, null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
        }
        cursor.close()
        return user
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}