package com.example.kyrsovayawork;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.kyrsovayawork.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_SORT_TYPE = "sort_type_position";

    private ActivitySettingsBinding binding;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        setupSortSpinner();
        loadSettings();
        setupListeners();
    }

    private void setupSortSpinner() {
        String[] sortOptions = {"Сначала новые", "Сначала старые", "По алфавиту (А-Я)"};

        ArrayAdapter<String> sortAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                sortOptions
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView tv = (TextView) view;
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView tv = (TextView) view;
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                }
                return view;
            }
        };

        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSortSettings.setAdapter(sortAdapter);
    }

    private void loadSettings() {
        int savedSortPosition = sharedPreferences.getInt(KEY_SORT_TYPE, 0);
        binding.spinnerSortSettings.setSelection(savedSortPosition);
    }

    private void setupListeners() {
        binding.toolbarSettings.setNavigationOnClickListener(v -> finish());

        binding.spinnerSortSettings.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                saveSettings();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        binding.btnClearAllNotes.setOnClickListener(v -> {
            AppDatabase db = AppDatabase.getInstance(this);

            android.content.SharedPreferences sharedPreferences = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            int currentUserId = sharedPreferences.getInt("current_user_id", -1);

            java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                db.appDao().deleteNotesForUser(currentUserId);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Заметки удалены", Toast.LENGTH_SHORT).show();
                });
            });
        });

    }


    private void saveSettings() {
        int selectedSortPosition = binding.spinnerSortSettings.getSelectedItemPosition();

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_SORT_TYPE, selectedSortPosition);
        editor.apply();

        Toast.makeText(this, "Настройки сохранены!", Toast.LENGTH_SHORT).show();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
