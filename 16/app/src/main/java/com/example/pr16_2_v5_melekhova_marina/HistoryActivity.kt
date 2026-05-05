package com.example.pr16_2_v5_melekhova_marina

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var tvUserName: TextView
    private lateinit var tvHistoryList: TextView
    private lateinit var btnBackToCalculator: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        tvUserName = findViewById(R.id.tvUserName)
        tvHistoryList = findViewById(R.id.tvHistoryList)
        btnBackToCalculator = findViewById(R.id.btnBackToCalculator)

        val prefs = getSharedPreferences("ShapePrefs", Context.MODE_PRIVATE)
        val login = prefs.getString("current_user", "Неизвестный")

        tvUserName.text = "Пользователь: $login"

        val history = prefs.getString("history_$login", "")
        if (history.isNullOrEmpty()) {
            tvHistoryList.text = "История пуста"
        } else {
            tvHistoryList.text = history
        }

        btnBackToCalculator.setOnClickListener {
            val intent = Intent(this, CalculatorActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}