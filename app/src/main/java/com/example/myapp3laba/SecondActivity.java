package com.example.myapp3laba;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    // Тег для фильтрации логов в Logcat
    private static final String TAG = "Lifecycle_Second";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);
        Log.d(TAG, "onCreate");

        // 1. Инициализация элементов интерфейса
        TextView resultView = findViewById(R.id.textViewResult);
        Button btnBack = findViewById(R.id.buttonBack);

        // 2. Получение данных из первой активности
        String data = getIntent().getStringExtra("my_key");
        if (data != null) {
            resultView.setText(data);
        }

        // 3. Обработчик нажатия на кнопку "Назад"
        btnBack.setOnClickListener(v -> {
            Log.d(TAG, "Кнопка Back нажата, закрываем активность");
            finish(); // Уничтожает текущую активность и возвращает к предыдущей
        });
    }

    // Методы жизненного цикла для логирования (требование лабораторной)
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}