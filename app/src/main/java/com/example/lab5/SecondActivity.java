package com.example.lab5;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DefaultItemAnimator;

import java.util.ArrayList;
import java.util.List;

import com.airbnb.lottie.LottieAnimationView;

public class SecondActivity extends AppCompatActivity {

    private boolean isCompleted = false;
    private HomeSpaceService mService;
    private boolean mBound = false;

    // Подключаемся к сервису, чтобы обновлять уведомления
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
        setContentView(R.layout.activity_second);

        TextView tvTitle = findViewById(R.id.tv_task_title);
        TextView tvStatus = findViewById(R.id.tv_task_status);
        Button btnChangeStatus = findViewById(R.id.btn_change_status);

        String taskName = getIntent().getStringExtra("task_key");
        tvTitle.setText(taskName != null ? taskName : "Задача");

        RecyclerView recyclerView = findViewById(R.id.recycler_tasks);

        List<String> taskList = new ArrayList<>();
        taskList.add("Задача 1");
        taskList.add("Задача 2");
        taskList.add("Задача 3");

        TaskAdapter adapter = new TaskAdapter(taskList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        recyclerView.setItemAnimator(new DefaultItemAnimator());

        // Привязываемся к сервису
        Intent intent = new Intent(this, HomeSpaceService.class);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);

        LottieAnimationView anim = findViewById(R.id.lottie_status);

        btnChangeStatus.setOnClickListener(v -> {
            isCompleted = !isCompleted;
            String statusText = isCompleted ? "Выполнено" : "В процессе";

            if (isCompleted) {
                anim.playAnimation();
            }

            tvStatus.animate()
                    .alpha(0f)
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(150)
                    .withEndAction(() -> {
                        tvStatus.setText("Статус: " + statusText);
                        tvStatus.setTextColor(isCompleted ? 0xFF4CAF50 : 0xFFFF9800);

                        tvStatus.animate()
                                .alpha(1f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(150);
                    });

            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(
                            R.anim.slide_in_right,
                            R.anim.slide_out_left,
                            R.anim.slide_in_right,
                            R.anim.slide_out_left
                    )
                    .replace(R.id.container, new SimpleFragment())
                    .commit();

            tvStatus.setText("Статус: " + statusText);

            // ОБНОВЛЯЕМ УВЕДОМЛЕНИЕ (Твоя идея!)
            if (mBound) {
                mService.updateNotification("Задача [" + tvTitle.getText() + "] — " + statusText);
            }
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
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