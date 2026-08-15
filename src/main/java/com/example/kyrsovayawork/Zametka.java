package com.example.kyrsovayawork;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.kyrsovayawork.databinding.ActivityAddTaskBinding;
import java.util.concurrent.Executors;

public class Zametka extends AppCompatActivity {

    private ActivityAddTaskBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        db = AppDatabase.getInstance(this);
        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupSpinners();
        checkEditModeAndFillData();
        setupListeners();
    }

    private void setupSpinners() {
        String[] topics = {"Учеба (Курсовая)", "Работа", "Личное", "Другое"};
        String[] priorities = {"Низкий приоритет", "Средний приоритет", "Высокий приоритет"};

        ArrayAdapter<String> topicAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, topics);
        topicAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTopic.setAdapter(topicAdapter);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPriority.setAdapter(priorityAdapter);
    }

    private void checkEditModeAndFillData() {
        Intent intent = getIntent();
        if (intent != null) {
            boolean isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false);

            if (isEditMode) {
                binding.btnDeleteNote.setVisibility(View.VISIBLE);
                binding.toolbar.setTitle("Изменить заметку");
                binding.btnSaveNote.setText("Изменить заметку");

                String title = intent.getStringExtra("note_title");
                String text = intent.getStringExtra("note_text");
                if (title != null) binding.etNoteTitle.setText(title);
                if (text != null) binding.etNoteText.setText(text);

                String topic = intent.getStringExtra("note_topic");
                if (topic != null) {
                    ArrayAdapter<String> adapter = (ArrayAdapter<String>) binding.spinnerTopic.getAdapter();
                    int position = adapter.getPosition(topic);
                    binding.spinnerTopic.setSelection(position);
                }

                String priority = intent.getStringExtra("note_priority");
                if (priority != null) {
                    ArrayAdapter<String> adapter = (ArrayAdapter<String>) binding.spinnerPriority.getAdapter();
                    int position = adapter.getPosition(priority);
                    binding.spinnerPriority.setSelection(position);
                }
            } else {
                binding.btnDeleteNote.setVisibility(View.GONE);
                binding.btnSaveNote.setText("Создать заметку");
            }
        }
    }

    private void setupListeners() {
        int noteId = getIntent().getIntExtra("NOTE_ID", -1);
        int userId = getIntent().getIntExtra("NOTE_USER_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // Кнопка удаления
        binding.btnDeleteNote.setOnClickListener(view -> {
            if (noteId != -1) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    db.appDao().deleteNoteById(noteId);
                    runOnUiThread(this::finish);
                });
            } else {
                finish();
            }
        });

        binding.btnSaveNote.setOnClickListener(v -> {
            String title = binding.etNoteTitle.getText().toString().trim();
            String text = binding.etNoteText.getText().toString().trim();
            String selectedTopic = binding.spinnerTopic.getSelectedItem().toString();
            String selectedPriority = binding.spinnerPriority.getSelectedItem().toString();

            if (!title.isEmpty() && !text.isEmpty()) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    if (noteId != -1) {
                        Note updatedNote = new Note(userId, title, text, selectedTopic, selectedPriority);
                        updatedNote.setId(noteId);

                        db.appDao().update(updatedNote);
                    } else {
                        Note newNote = new Note(userId, title, text, selectedTopic, selectedPriority);
                        db.appDao().insertNote(newNote);
                    }

                    runOnUiThread(() -> {
                        setResult(RESULT_OK);
                        finish();
                    });
                });
            } else {
                if (title.isEmpty()) binding.etNoteTitle.setError("Заполните заголовок");
                if (text.isEmpty()) binding.etNoteText.setError("Заполните описание");
            }
        });
    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
