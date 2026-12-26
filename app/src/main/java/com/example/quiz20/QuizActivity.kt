package com.example.quiz20

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {

    private val questionList = mutableListOf<Question>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        loadQuestionsFromAssets()

        // Проверка в Logcat, что все 5 вопросов действительно считались
        Log.d("QuizActivity", "Загружено вопросов: ${questionList.size}")
        questionList.forEachIndexed { index, q ->
            Log.d("QuizActivity", "[$index] ${q.questionText} (правильный: ${q.options[q.correctIndex]})")
        }
    }

    private fun loadQuestionsFromAssets() {
        try {
            BufferedReader(InputStreamReader(assets.open("questions.txt"), Charsets.UTF_8)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    if (line.isNotBlank()) {
                        val parts = line.split("|")
                        if (parts.size == 6) {
                            val questionText = parts[0].trim()
                            val options = listOf(
                                parts[1].trim(),
                                parts[2].trim(),
                                parts[3].trim(),
                                parts[4].trim()
                            )
                            val correctIndex = parts[5].trim().toIntOrNull()

                            if (correctIndex != null && correctIndex in 0..3) {
                                questionList.add(
                                    Question(
                                        questionText = questionText,
                                        options = options,
                                        correctIndex = correctIndex
                                    )
                                )
                            } else {
                                Log.w("QuizActivity", "Некорректный индекс ответа: $line")
                            }
                        } else {
                            Log.w("QuizActivity", "Некорректная строка: $line")
                        }
                    }
                    line = reader.readLine()
                }
            }
        } catch (e: Exception) {
            Log.e("QuizActivity", "Ошибка при чтении questions.txt", e)
        }
    }
}