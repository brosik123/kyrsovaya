package com.example.kyrsovayawork;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.kyrsovayawork.databinding.ActivityAddTaskBinding;

public class AddTask extends BaseActivity {

    private ActivityAddTaskBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupSpinners();
        setupListeners();
    }

    private void setupSpinners() {
        String[] topics = {"Учёба", "Работа", "Личное", "Развлечения", "Другое"};
        ArrayAdapter<String> topicAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, topics);
        topicAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTopic.setAdapter(topicAdapter);

        String[] priorities = {"Низкий приоритет", "Средний приоритет", "Высокий приоритет"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPriority.setAdapter(priorityAdapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSaveNote.setOnClickListener(v -> {
            String title = binding.etNoteTitle.getText().toString().trim();
            String text = binding.etNoteText.getText().toString().trim();
            String topic = binding.spinnerTopic.getSelectedItem().toString();
            String priority = binding.spinnerPriority.getSelectedItem().toString();

            if (title.isEmpty() || text.isEmpty()) {
                Toast.makeText(this, "Пожалуйста, заполните все поля!", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("note_title", title);
            resultIntent.putExtra("note_text", text);
            resultIntent.putExtra("note_topic", topic);
            resultIntent.putExtra("note_priority", priority);

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
