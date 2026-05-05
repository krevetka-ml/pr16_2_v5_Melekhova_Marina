package com.example.pr16_2_v5_melekhova_marina

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class CalculatorActivity : AppCompatActivity() {

    private lateinit var spinnerShape: Spinner
    private lateinit var etInput1: EditText
    private lateinit var etInput2: EditText
    private lateinit var etInput3: EditText
    private lateinit var tvResult: TextView
    private lateinit var btnCalculate: Button
    private lateinit var btnHistory: Button
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        spinnerShape = findViewById(R.id.spinnerShape)
        etInput1 = findViewById(R.id.etInput1)
        etInput2 = findViewById(R.id.etInput2)
        etInput3 = findViewById(R.id.etInput3)
        tvResult = findViewById(R.id.tvResult)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnHistory = findViewById(R.id.btnHistory)

        prefs = getSharedPreferences("ShapePrefs", Context.MODE_PRIVATE)

        val shapes = arrayOf("Треугольник", "Прямоугольник", "Круг")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, shapes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerShape.adapter = adapter

        spinnerShape.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateFields(position)
                prefs.edit { putInt("last_shape", position) }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnCalculate.setOnClickListener { calculatePerimeter() }

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        val savedShape = prefs.getInt("last_shape", 0)
        spinnerShape.setSelection(savedShape)
    }

    private fun updateFields(position: Int) {
        etInput1.visibility = View.VISIBLE
        etInput2.visibility = View.VISIBLE
        etInput3.visibility = View.VISIBLE

        when (position) {
            0 -> {
                etInput1.hint = "Сторона A"
                etInput2.hint = "Сторона B"
                etInput3.hint = "Сторона C"
            }
            1 -> {
                etInput1.hint = "Длина"
                etInput2.hint = "Ширина"
                etInput3.visibility = View.GONE
            }
            2 -> {
                etInput1.hint = "Радиус"
                etInput2.visibility = View.GONE
                etInput3.visibility = View.GONE
            }
        }
        etInput1.text.clear()
        etInput2.text.clear()
        etInput3.text.clear()
        tvResult.text = "Результат: "
    }

    private fun calculatePerimeter() {
        val shape = spinnerShape.selectedItemPosition

        if (etInput1.text.isEmpty()) {
            Toast.makeText(this, "Заполните поле", Toast.LENGTH_SHORT).show()
            return
        }

        if (shape == 0 || shape == 1) {
            if (etInput2.text.isEmpty()) {
                Toast.makeText(this, "Заполните поле", Toast.LENGTH_SHORT).show()
                return
            }
        }

        if (shape == 0) {
            if (etInput3.text.isEmpty()) {
                Toast.makeText(this, "Заполните поле", Toast.LENGTH_SHORT).show()
                return
            }
        }

        try {
            val a = etInput1.text.toString().toDouble()

            if (a <= 0) {
                Toast.makeText(this, "Число должно быть больше 0", Toast.LENGTH_SHORT).show()
                return
            }

            if (shape == 0) {
                val b = etInput2.text.toString().toDouble()
                val c = etInput3.text.toString().toDouble()

                if (b <= 0 || c <= 0) {
                    Toast.makeText(this, "Число должно быть больше 0", Toast.LENGTH_SHORT).show()
                    return
                }

                if (a + b <= c || a + c <= b || b + c <= a) {
                    Toast.makeText(this, "Такого треугольника не существует", Toast.LENGTH_SHORT).show()
                    return
                }

                val result = a + b + c
                val resultText = String.format("%.2f", result)
                tvResult.text = "Результат: $resultText"

                val login = prefs.getString("current_user", "Неизвестный")
                val record = "Треугольник | A=$a, B=$b, C=$c | Периметр = $resultText\n"
                val oldHistory = prefs.getString("history_$login", "")
                prefs.edit { putString("history_$login", record + oldHistory) }
                return
            }

            if (shape == 1) {
                val b = etInput2.text.toString().toDouble()

                if (b <= 0) {
                    Toast.makeText(this, "Число должно быть больше 0", Toast.LENGTH_SHORT).show()
                    return
                }

                val result = 2 * (a + b)
                val resultText = String.format("%.2f", result)
                tvResult.text = "Результат: $resultText"

                val login = prefs.getString("current_user", "Неизвестный")
                val record = "Прямоугольник | Длина=$a, Ширина=$b | Периметр = $resultText\n"
                val oldHistory = prefs.getString("history_$login", "")
                prefs.edit { putString("history_$login", record + oldHistory) }
                return
            }

            if (shape == 2) {
                val result = 2 * Math.PI * a
                val resultText = String.format("%.2f", result)
                tvResult.text = "Результат: $resultText"

                val login = prefs.getString("current_user", "Неизвестный")
                val record = "Круг | Радиус=$a | Периметр = $resultText\n"
                val oldHistory = prefs.getString("history_$login", "")
                prefs.edit { putString("history_$login", record + oldHistory) }
                return
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Введите корректное число", Toast.LENGTH_SHORT).show()
        }
    }
}