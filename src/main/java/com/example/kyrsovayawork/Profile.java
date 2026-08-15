package com.example.kyrsovayawork;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class Profile extends AppCompatActivity {

    private AppDatabase db;
    private User currentUser;
    private int currentUserId = -1;

    // Элементы разметки
    private TextView tvUserName, tvUserEmail, tvTotalTasksCount;
    private TextInputEditText etEditUsername, etEditPassword;
    private TextInputLayout tilEditUsername, tilEditPassword;
    private MaterialButton btnSaveChanges, btnLogout;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null) {
            currentUserId = getIntent().getIntExtra("USER_ID", -1);
        }

        db = AppDatabase.getInstance(this);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvTotalTasksCount = findViewById(R.id.tvTotalTasksCount);
        etEditUsername = findViewById(R.id.etEditUsername);
        etEditPassword = findViewById(R.id.etEditPassword);
        tilEditUsername = findViewById(R.id.tilEditUsername);
        tilEditPassword = findViewById(R.id.tilEditPassword);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        btnBack = findViewById(R.id.btnBack);
        btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(view -> {
            finish();
        });

        btnLogout.setOnClickListener(view -> {
            SharedPreferences sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            sharedPreferences.edit().putInt("current_user_id", -1).apply();

            Intent intent = new Intent(Profile.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Очищаем стек экранов
            startActivity(intent);
            finish();
            Toast.makeText(Profile.this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
        });

        loadUserData();

        btnSaveChanges.setOnClickListener(v -> saveUserData());
    }

    private void loadUserData() {
        if (currentUserId == -1) {
            Toast.makeText(this, "Ошибка: Пользователь не авторизован", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUser = db.appDao().getUserById(currentUserId);

        int totalNotes = db.appDao().getTotalNotesCountForUser(currentUserId);
        tvTotalTasksCount.setText(String.valueOf(totalNotes));

        if (currentUser != null) {
            String name = currentUser.getUsername() != null ? currentUser.getUsername() : "Пользователь";
            tvUserName.setText(name);
            tvUserEmail.setText(currentUser.getEmail());
            etEditUsername.setText(name);
            etEditPassword.setText(currentUser.getPassword());
        } else {
            Toast.makeText(this, "Пользователь не найден в базе данных", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveUserData() {
        String newUsername = etEditUsername.getText() != null ? etEditUsername.getText().toString().trim() : "";
        String newPassword = etEditPassword.getText() != null ? etEditPassword.getText().toString().trim() : "";

        if (newUsername.isEmpty()) {
            tilEditUsername.setError("Никнейм не может быть пустым");
            return;
        } else {
            tilEditUsername.setError(null);
        }

        if (newPassword.isEmpty() || newPassword.length() < 4) {
            tilEditPassword.setError("Пароль должен быть не менее 4 символов");
            return;
        } else {
            tilEditPassword.setError(null);
        }

        if (currentUser != null) {
            currentUser.setUsername(newUsername);
            currentUser.setPassword(newPassword);
            db.appDao().updateUserProfile(currentUser);

            tvUserName.setText(newUsername);
            etEditUsername.clearFocus();
            etEditPassword.clearFocus();

            Toast.makeText(this, "Изменения успешно сохранены!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка сохранения: Профиль не загружен", Toast.LENGTH_SHORT).show();
        }
    }
}
