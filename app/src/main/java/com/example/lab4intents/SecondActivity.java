package com.example.lab4intents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        TextView tvReceived = findViewById(R.id.textReceived);
        EditText etBack = findViewById(R.id.editTextBack);
        Button btnReturn = findViewById(R.id.btnReturn);

        // Получаем данные
        String receivedData = getIntent().getStringExtra("send_key");
        tvReceived.setText("Получено: " + receivedData);

        // Возвращаем результат
        btnReturn.setOnClickListener(v -> {
            String reply = etBack.getText().toString();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("reply_key", reply);

            setResult(RESULT_OK, resultIntent); // Устанавливаем статус OK и данные
            finish(); // Закрываем активность
        });
    }
}