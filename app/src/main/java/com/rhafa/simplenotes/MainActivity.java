package com.rhafa.simplenotes;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class MainActivity extends AppCompatActivity {

    private EditText etNoteTitle, etNoteContent;
    private ListView listViewNotes;
    private TextView tvAuthorName, tvFontSize;
    private LinearLayout layoutUserInfo;
    private Button btnSaveNote, btnRefresh;
    private ImageButton btnSettings;

    private PreferencesManager preferencesManager;
    private ArrayAdapter<String> adapter;
    private String[] noteFiles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi PreferencesManager
        preferencesManager = new PreferencesManager(this);

        // Inisialisasi views
        initViews();

        // Setup listeners
        setupListeners();

        // Load preferences dan tampilkan
        loadPreferences();

        // Tampilkan daftar catatan
        refreshNoteList();
    }

    private void initViews() {
        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        listViewNotes = findViewById(R.id.listViewNotes);
        tvAuthorName = findViewById(R.id.tvAuthorName);
        tvFontSize = findViewById(R.id.tvFontSize);
        layoutUserInfo = findViewById(R.id.layoutUserInfo);
        btnSaveNote = findViewById(R.id.btnSaveNote);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnSettings = findViewById(R.id.btnSettings);
    }

    private void setupListeners() {
        btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshNoteList();
                Toast.makeText(MainActivity.this, "Daftar diperbarui",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPreferencesDialog();
            }
        });

        listViewNotes.setOnItemClickListener(new AdapterView.OnItemClickListener()
        {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long
                    id) {
                String filename = noteFiles[position];
                openNoteDetail(filename);
            }
        });
    }

    private void loadPreferences() {
        // Update UI berdasarkan preferences
        if (preferencesManager.isShowUserInfo()) {
            layoutUserInfo.setVisibility(View.VISIBLE);
            tvAuthorName.setText("Author: " + preferencesManager.getAuthorName());

            String fontSizeText = "Font Size: ";
            switch (preferencesManager.getFontSize()) {
                case 1:
                    fontSizeText += "Kecil";
                    break;
                case 2:
                    fontSizeText += "Sedang";
                    break;
                case 3:
                    fontSizeText += "Besar";
                    break;
            }
            tvFontSize.setText(fontSizeText);
        } else {
            layoutUserInfo.setVisibility(View.GONE);
        }

        // Apply font size ke EditText
        etNoteTitle.setTextSize(preferencesManager.getFontSizeSp());
        etNoteContent.setTextSize(preferencesManager.getFontSizeSp());
    }

    private void showPreferencesDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_preferences, null);
        builder.setView(dialogView);

        EditText etAuthorName = dialogView.findViewById(R.id.etAuthorName);
        RadioGroup radioGroupFontSize =
                dialogView.findViewById(R.id.radioGroupFontSize);
        RadioButton radioSmall = dialogView.findViewById(R.id.radioSmall);
        RadioButton radioMedium = dialogView.findViewById(R.id.radioMedium);
        RadioButton radioLarge = dialogView.findViewById(R.id.radioLarge);
        CheckBox cbShowUserInfo = dialogView.findViewById(R.id.cbShowUserInfo);
        Button btnSavePreferences =
                dialogView.findViewById(R.id.btnSavePreferences);

        // Set current values
        etAuthorName.setText(preferencesManager.getAuthorName());
        int fontSize = preferencesManager.getFontSize();
        switch (fontSize) {
            case 1:
                radioSmall.setChecked(true);
                break;
            case 2:
                radioMedium.setChecked(true);
                break;
            case 3:
                radioLarge.setChecked(true);
                break;
        }
        cbShowUserInfo.setChecked(preferencesManager.isShowUserInfo());

        AlertDialog dialog = builder.create();

        btnSavePreferences.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Save author name
                String authorName = etAuthorName.getText().toString().trim();
                if (!authorName.isEmpty()) {
                    preferencesManager.setAuthorName(authorName);
                }

                // Save font size
                int selectedFontSize = 2; // default medium
                if (radioSmall.isChecked()) {
                    selectedFontSize = 1;
                } else if (radioMedium.isChecked()) {
                    selectedFontSize = 2;
                } else if (radioLarge.isChecked()) {
                    selectedFontSize = 3;
                }
                preferencesManager.setFontSize(selectedFontSize);

                // Save show user info preference
                preferencesManager.setShowUserInfo(cbShowUserInfo.isChecked());

                // Reload UI
                loadPreferences();

                dialog.dismiss();
                Toast.makeText(MainActivity.this, "Pengaturan disimpan",
                        Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void saveNote() {
        String title = etNoteTitle.getText().toString().trim();
        String content = etNoteContent.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Judul catatan tidak boleh kosong",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (content.isEmpty()) {
            Toast.makeText(this, "Isi catatan tidak boleh kosong",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Format filename: YYYYMMDD_HHMMSS_title.txt
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss",
                Locale.getDefault());
        String timestamp = sdf.format(new Date());

        // Sanitize title for filename (remove invalid characters)
        String safeTitle = title.replaceAll("[^a-zA-Z0-9]", "_");
        String filename = timestamp + "_" + safeTitle + ".txt";

        // Format konten dengan metadata
        String fullContent = "Judul: " + title + "\n" +
                "Dibuat: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                Locale.getDefault()).format(new Date()) + "\n" +
                "Author: " + preferencesManager.getAuthorName() + "\n\n" +
                content;

        // Simpan ke file
        try (FileOutputStream fos = openFileOutput(filename, MODE_PRIVATE)) {
            fos.write(fullContent.getBytes());

            // Clear input
            etNoteTitle.setText("");
            etNoteContent.setText("");

            Toast.makeText(this, "Catatan berhasil disimpan",
                    Toast.LENGTH_SHORT).show();

            // Refresh daftar
            refreshNoteList();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal menyimpan catatan",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshNoteList() {
        // Dapatkan daftar file .txt
        noteFiles = fileList();

        // Filter hanya file .txt
        java.util.ArrayList<String> txtFiles = new java.util.ArrayList<>();
        for (String file : noteFiles) {
            if (file.endsWith(".txt")) {
                txtFiles.add(file);
            }
        }

        // Convert back to array
        noteFiles = txtFiles.toArray(new String[0]);

        // Tampilkan dalam ListView
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                noteFiles);
        listViewNotes.setAdapter(adapter);
    }

    private void openNoteDetail(String filename) {
        Intent intent = new Intent(this, NoteDetailActivity.class);
        intent.putExtra("filename", filename);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
// Refresh daftar saat kembali ke activity
        refreshNoteList();
    }
}

