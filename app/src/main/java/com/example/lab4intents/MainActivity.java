package com.example.lab4intents;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;

    // Современный способ получения данных назад
    private final ActivityResultLauncher<Intent> mStartForResult = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        String reply = data.getStringExtra("reply_key");
                        tvResult.setText("Ответ от SecondActivity: " + reply);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etInput = findViewById(R.id.editTextToSecond);
        Button btnSend = findViewById(R.id.btnSend);
        Button btnWeb = findViewById(R.id.btnOpenWeb);
        tvResult = findViewById(R.id.textResultFromSecond);

        // 1. Явный Intent с ожиданием результата
        btnSend.setOnClickListener(v -> {
            String text = etInput.getText().toString();
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            intent.putExtra("send_key", text);
            mStartForResult.launch(intent);
        });

        // 2. Неявный Intent (Открыть сайт)
        btnWeb.setOnClickListener(v -> {
            Intent webIntent = new Intent(Intent.ACTION_VIEW);
            webIntent.setData(Uri.parse("https://www.google.com"));
            startActivity(webIntent);
        });
    }
}