package com.example.lab5;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class HomeSpaceService extends Service {
    private static final String CHANNEL_ID = "HomeSpaceSyncChannel";
    private final IBinder binder = new LocalBinder();
    private boolean isRunning = false;

    public class LocalBinder extends Binder {
        public HomeSpaceService getService() {
            return HomeSpaceService.this;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        isRunning = true;
        createNotificationChannel();

        String initialTask = (intent != null) ? intent.getStringExtra("initial_task") : null;

        String statusMessage = (initialTask != null)
                ? "Мониторинг задачи: " + initialTask
                : "Синхронизация данных...";

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("HomeSpace Tracker")
                .setContentText(statusMessage)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setOngoing(true)
                .build();

        startForeground(1, notification);

        new Thread(() -> {
            Log.d("HomeSpaceService", "Поток мониторинга запущен");
            while (isRunning) {
                try {
                    Log.d("HomeSpaceService", "Фоновая работа: проверка статуса задач...");
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            Log.d("HomeSpaceService", "Поток мониторинга остановлен");
        }).start();

        return START_STICKY;
    }

    public String getStatus() {
        return "Сервис работает: данные актуальны";
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        super.onDestroy();
        Log.d("HomeSpaceService", "Сервис остановлен");
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Sync Channel", NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public void updateNotification(String taskStatus) {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("HomeSpace Tracker")
                .setContentText(taskStatus)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setOngoing(true)
                .build();

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(1, notification);
        }
    }
}