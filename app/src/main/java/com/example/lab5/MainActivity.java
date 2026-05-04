package com.example.lab5;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

public class MainActivity extends AppCompatActivity {

    private HomeSpaceService mService;
    private boolean mBound = false;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            HomeSpaceService.LocalBinder binder = (HomeSpaceService.LocalBinder) service;
            mService = binder.getService();
            mBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            mBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView textView = findViewById(R.id.first_activity_text_view);
        EditText etTaskName = findViewById(R.id.et_task_name);
        Button btnAddTask = findViewById(R.id.btn_add_task);
        Button btnGoToTasks = findViewById(R.id.btn_go_to_tasks);

        textView.setOnClickListener(moveToNextScreen());

        Animation scale = AnimationUtils.loadAnimation(this, R.anim.scale_click);

        btnAddTask.setOnClickListener(v -> {
            v.startAnimation(scale);
            String task = etTaskName.getText().toString();
            if (!task.isEmpty()) {
                Intent serviceIntent = new Intent(this, HomeSpaceService.class);
                serviceIntent.putExtra("initial_task", task);
                ContextCompat.startForegroundService(this, serviceIntent);

                bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);

                Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                intent.putExtra("task_key", task);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            } else {
                Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show();
            }
        });

        btnGoToTasks.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            intent.putExtra("task_key", "Просмотр текущих задач");
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        findViewById(R.id.btn_start_service).setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeSpaceService.class);
            ContextCompat.startForegroundService(this, intent);
            bindService(intent, connection, Context.BIND_AUTO_CREATE);
            Toast.makeText(this, "Мониторинг запущен", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_stop_service).setOnClickListener(v -> stopMyService());

        findViewById(R.id.btn_get_status).setOnClickListener(v -> {
            if (mBound) {
                Toast.makeText(this, mService.getStatus(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Сервис не активен", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void stopMyService() {
        if (mBound) {
            unbindService(connection);
            mBound = false;
        }
        stopService(new Intent(this, HomeSpaceService.class));
        Toast.makeText(this, "Мониторинг остановлен", Toast.LENGTH_SHORT).show();
    }

    private View.OnClickListener moveToNextScreen() {
        return view -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            intent.putExtra("transmittedString", "HomeSpace Activity");
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        };
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBound) {
            unbindService(connection);
            mBound = false;
        }
    }
}