package com.rhafa.simplenotes;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class NoteDetailActivity extends AppCompatActivity {

    private TextView tvNoteTitle, tvNoteDate, tvNoteContent;
    private Button btnDelete, btnBack;
    private String filename;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        // Inisialisasi views
        tvNoteTitle = findViewById(R.id.tvNoteTitle);
        tvNoteDate = findViewById(R.id.tvNoteDate);
        tvNoteContent = findViewById(R.id.tvNoteContent);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        // Dapatkan filename dari intent
        filename = getIntent().getStringExtra("filename");
        if (filename != null) {
            loadNoteContent(filename);
        }

        // Setup listeners
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadNoteContent(String filename) {
        StringBuilder content = new StringBuilder();

        try (FileInputStream fis = openFileInput(filename);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader br = new BufferedReader(isr)) {

            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine && line.startsWith("Judul: ")) {
                    String title = line.substring(7);
                    tvNoteTitle.setText(title);
                    isFirstLine = false;

                } else if (line.startsWith("Dibuat: ")) {
                    tvNoteDate.setText(line);

                } else {
                    content.append(line).append("\n");
                }
            }

            tvNoteContent.setText(content.toString().trim());

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal membaca catatan",
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDeleteConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Hapus Catatan");
        builder.setMessage("Apakah Anda yakin ingin menghapus catatan ini?");

        builder.setPositiveButton("Hapus", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteNote();
            }
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void deleteNote() {
        if (filename != null) {
            boolean deleted = deleteFile(filename);

            if (deleted) {
                Toast.makeText(this, "Catatan berhasil dihapus",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal menghapus catatan",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}