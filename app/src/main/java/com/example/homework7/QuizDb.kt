package com.example.homework7

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Question(val text: String, val options: List<String>, val correctIndex: Int)

class QuizDbHelper(context: Context) : SQLiteOpenHelper(context, "quiz.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                text TEXT NOT NULL,
                option1 TEXT NOT NULL, option2 TEXT NOT NULL,
                option3 TEXT NOT NULL, option4 TEXT NOT NULL,
                correct INTEGER NOT NULL)"""
        )
        seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS questions")
        onCreate(db)
    }

    private fun seed(db: SQLiteDatabase) {
        val data = listOf(
            Question("Which keyword declares a read-only variable?",
                listOf("var", "val", "let", "const"), 1),
            Question("How do you declare a function in Kotlin?",
                listOf("fun", "func", "def", "function"), 0),
            Question("What does the ? in String? mean?",
                listOf("The value is a constant", "The value is private",
                    "The value can be null", "The value is a list"), 2),
            Question("Which collection stores key-value pairs?",
                listOf("List", "Map", "Set", "Array"), 1),
            Question("Which loop counts from 10 down to 1?",
                listOf("for (i in 10..1)", "for (i in 1 downTo 10)",
                    "for (i in 10 until 1)", "for (i in 10 downTo 1)"), 3),
            Question("Which Kotlin construct replaces switch from other languages?",
                listOf("try", "goto", "when", "while"), 2)
        )
        for (q in data) {
            val values = ContentValues().apply {
                put("text", q.text)
                put("option1", q.options[0])
                put("option2", q.options[1])
                put("option3", q.options[2])
                put("option4", q.options[3])
                put("correct", q.correctIndex)
            }
            db.insert("questions", null, values)
        }
    }

    fun getAllQuestions(): List<Question> {
        val list = mutableListOf<Question>()
        readableDatabase.rawQuery(
            "SELECT text, option1, option2, option3, option4, correct FROM questions ORDER BY id",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Question(
                        c.getString(0),
                        listOf(c.getString(1), c.getString(2), c.getString(3), c.getString(4)),
                        c.getInt(5)
                    )
                )
            }
        }
        return list
    }
}