package com.example.quiz20

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {

    private lateinit var tvQuestionCount: TextView
    private lateinit var tvQuestionText: TextView
    private lateinit var btnOptions: List<Button>

    private val questionList = mutableListOf<Question>()
    private var currentQuestionIndex = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvQuestionCount = findViewById(R.id.tvQuestionCounter)
        tvQuestionText = findViewById(R.id.tvQuestionText)
        btnOptions = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )

        loadQuestionsFromAssets()

        if (questionList.isNotEmpty()) {
            showNextQuestion()

            btnOptions.forEachIndexed { index, button ->
                button.setOnClickListener {
                    checkAnswer(index)
                }
            }
        } else {
            tvQuestionText.text = "Не удалось загрузить вопросы"
            btnOptions.forEach { it.isEnabled = false }
        }
    }

    private fun showNextQuestion() {
        if (currentQuestionIndex < questionList.size) {
            val currentQuestion = questionList[currentQuestionIndex]
            tvQuestionCount.text = "Вопрос ${currentQuestionIndex + 1} из ${questionList.size}"
            tvQuestionText.text = currentQuestion.questionText

            btnOptions.forEachIndexed { index, button ->
                button.text = currentQuestion.options[index]
            }
        } else {
            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra(ResultActivity.EXTRA_SCORE, score)
                putExtra(ResultActivity.EXTRA_TOTAL_QUESTIONS, questionList.size)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        if (currentQuestionIndex >= questionList.size) return

        val correctIndex = questionList[currentQuestionIndex].correctIndex
        if (selectedIndex == correctIndex) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Неверно!", Toast.LENGTH_SHORT).show()
        }

        currentQuestionIndex++
        showNextQuestion()
    }

    private fun loadQuestionsFromAssets() {
        questionList.clear()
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
                                questionList.add(Question(questionText, options, correctIndex))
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
            Log.d("QuizActivity", "Загружено вопросов: ${questionList.size}")
        } catch (e: Exception) {
            Log.e("QuizActivity", "Ошибка при чтении questions.txt", e)
        }
    }
}