package com.example.kyrsovayawork;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.kyrsovayawork.databinding.ActivityTaskBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class Task extends BaseActivity {

    private ActivityTaskBinding taskBinding;
    private NoteAdapter noteAdapter;
    private List<Note> notesList;
    private ActivityResultLauncher<Intent> addTaskLauncher;

    private AppDatabase db;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        taskBinding = ActivityTaskBinding.inflate(getLayoutInflater());
        setContentView(taskBinding.getRoot());

        db = AppDatabase.getInstance(this);

        SharedPreferences sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("current_user_id", -1);

        ViewCompat.setOnApplyWindowInsetsListener(taskBinding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initRecyclerView();
        loadNotesFromDatabase();
        initResultLauncher();
        setupListeners();
    }

    private void initRecyclerView() {
        notesList = new ArrayList<>();
        noteAdapter = new NoteAdapter();

        noteAdapter.setOnNoteClickListener(clickedNote -> {
            Intent intent = new Intent(Task.this, Zametka.class);

            // Передаем все данные существующей заметки
            intent.putExtra("IS_EDIT_MODE", true);
            intent.putExtra("NOTE_ID", clickedNote.getId());
            intent.putExtra("NOTE_USER_ID", clickedNote.getUserId());
            intent.putExtra("note_title", clickedNote.getTitle());
            intent.putExtra("note_text", clickedNote.getText());
            intent.putExtra("note_topic", clickedNote.getTopic());
            intent.putExtra("note_priority", clickedNote.getPriority());

            addTaskLauncher.launch(intent);
        });

        taskBinding.rvNotes.setLayoutManager(new LinearLayoutManager(this));
        taskBinding.rvNotes.setAdapter(noteAdapter);
    }


    private void loadNotesFromDatabase() {
        Executors.newSingleThreadExecutor().execute(() -> {
            SharedPreferences sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            int sortTypePosition = sharedPreferences.getInt("sort_type_position", 0);

            if (sortTypePosition == 0) {
                notesList = db.appDao().getNotesForUser(currentUserId);
            } else if (sortTypePosition == 1) {
                notesList = db.appDao().getNotesForUserOldest(currentUserId);
            } else {
                notesList = db.appDao().getNotesForUserByAlphabet(currentUserId);
            }

            runOnUiThread(() -> {
                noteAdapter.setNotes(notesList);
            });
        });
    }

    private void initResultLauncher() {
        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadNotesFromDatabase();
                    }
                }
        );
    }

    private void setupListeners() {
        taskBinding.fabAddNote.setOnClickListener(view -> {
            Intent intent = new Intent(Task.this, Zametka.class);
            intent.putExtra("NOTE_USER_ID", currentUserId);
            intent.putExtra("IS_EDIT_MODE", false);
            addTaskLauncher.launch(intent);
        });

        taskBinding.btnProfile.setOnClickListener(view -> {
            Intent intent = new Intent(Task.this, Profile.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
            Toast.makeText(Task.this, "Открытие профиля", Toast.LENGTH_SHORT).show();
        });

        taskBinding.btnSettings.setOnClickListener(view -> {
            Intent intent = new Intent(Task.this, SettingsActivity.class);
            startActivity(intent);
            Toast.makeText(Task.this, "Открытие настроек", Toast.LENGTH_SHORT).show();
        });

        taskBinding.btnRefresh.setOnClickListener(view -> {
            loadNotesFromDatabase();
            Toast.makeText(this, "Список заметок обновлен!", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        taskBinding = null;
    }
}
