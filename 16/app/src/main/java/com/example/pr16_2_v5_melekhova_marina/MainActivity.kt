package com.example.pr16_2_v5_melekhova_marina

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {

    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSave: Button
    private lateinit var btnLogin: Button
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etLogin = findViewById(R.id.etLogin)
        etPassword = findViewById(R.id.etPassword)
        btnSave = findViewById(R.id.btnSave)
        btnLogin = findViewById(R.id.btnLogin)

        prefs = getSharedPreferences("ShapePrefs", Context.MODE_PRIVATE)

        btnSave.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните оба поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val existingPassword = prefs.getString("user_$login", null)
            if (existingPassword != null) {
                Toast.makeText(this, "Пользователь «$login» уже существует", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit { putString("user_$login", password) }
            Toast.makeText(this, "Пользователь «$login» сохранён", Toast.LENGTH_SHORT).show()

            etLogin.text.clear()
            etPassword.text.clear()
        }

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedPassword = prefs.getString("user_$login", null)

            if (savedPassword == null) {
                Toast.makeText(this, "Пользователь «$login» не найден", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (password == savedPassword) {
                prefs.edit { putString("current_user", login) }

                AlertDialog.Builder(this)
                    .setTitle("Переход")
                    .setMessage("Перейти к калькулятору периметра?")
                    .setPositiveButton("Да") { _, _ ->
                        val intent = Intent(this, CalculatorActivity::class.java)
                        startActivity(intent)
                    }
                    .setNegativeButton("Нет") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else {
                Toast.makeText(this, "Неверный пароль", Toast.LENGTH_LONG).show()
            }
        }
    }
}