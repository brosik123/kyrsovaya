package com.example.kyrsovayawork;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kyrsovayawork.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppDatabase db;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        int savedUserId = sharedPreferences.getInt("current_user_id", -1);

        if (savedUserId != -1) {
            Intent intent = new Intent(MainActivity.this, Task.class);
            intent.putExtra("USER_ID", savedUserId);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.tabLogin.setOnClickListener(v -> {
            if (!isLoginMode) {
                isLoginMode = true;
                switchMode();
            }
        });

        binding.tabRegister.setOnClickListener(v -> {
            if (isLoginMode) {
                isLoginMode = false;
                switchMode();
            }
        });

        binding.btnSubmit.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Пожалуйста, заполните все поля!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.contains("@")){
                Toast.makeText(this, "Некорректный формат Email (должна быть '@')!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(this, "Пароль должен быть не менее 4 символов!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.matches(".*[a-zA-Zа-яА-Я].*") || !password.matches(".*\\d.*")){
                Toast.makeText(this, "Пароль должен содержать и буквы, и цифры!", Toast.LENGTH_LONG).show();
                return;
            }

            if (isLoginMode) {
                // ЛОГИКА ВХОДА
                User authenticatedUser = db.appDao().loginUser(email, password);
                if (authenticatedUser != null) {
                    Toast.makeText(this, "Вход успешно выполнен!", Toast.LENGTH_SHORT).show();

                    sharedPreferences.edit().putInt("current_user_id", authenticatedUser.getId()).apply();

                    // Переход на экран заметок (Task)
                    Intent intent = new Intent(MainActivity.this, Task.class);
                    intent.putExtra("USER_ID", authenticatedUser.getId()); // Передаем ID
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Неверный Email или пароль!", Toast.LENGTH_SHORT).show();
                }

            } else {
                User existingUser = db.appDao().getUserByEmail(email);
                if (existingUser != null) {
                    Toast.makeText(this, "Этот Email уже зарегистрирован!", Toast.LENGTH_SHORT).show();
                } else {
                    User newUser = new User(email, password);
                    db.appDao().registerUser(newUser);
                    Toast.makeText(this, "Registration успешна! Теперь войдите.", Toast.LENGTH_LONG).show();

                    isLoginMode = true;
                    switchMode();
                }
            }
        });
    }

    private void switchMode() {
        binding.etEmail.setText("");
        binding.etPassword.setText("");

        if (isLoginMode) {
            binding.tvTitle.setText("Авторизация");
            binding.tabLogin.setBackgroundResource(R.drawable.tab_selected_bg);
            binding.tabLogin.setTextColor(Color.parseColor("#1E293B"));
            binding.tabRegister.setBackground(null);
            binding.tabRegister.setTextColor(Color.parseColor("#64748B"));

            binding.btnSubmit.setText("Войти");
            binding.btnSubmit.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark));
        } else {
            binding.tvTitle.setText("Регистрация");
            binding.tabRegister.setBackgroundResource(R.drawable.tab_selected_bg);
            binding.tabRegister.setTextColor(Color.parseColor("#1E293B"));
            binding.tabLogin.setBackground(null);
            binding.tabLogin.setTextColor(Color.parseColor("#64748B"));

            binding.btnSubmit.setText("Зарегистрироваться");
            binding.btnSubmit.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_blue_dark));
        }
    }
}
