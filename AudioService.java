package com.adhkar.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

public class AudioService extends Service {
    private MediaPlayer mp;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public int onStartCommand(Intent in, int flags, int startId) {
        String action = in != null ? in.getAction() : null;
        if ("STOP".equals(action)) { stopSelf(); return START_NOT_STICKY; }
        String track = in != null ? in.getStringExtra("track") : null;
        if (track == null) track = "dhikr";
        String ch = "adhkar";
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(ch, "Adhkar", NotificationManager.IMPORTANCE_LOW));
        }
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Intent s = new Intent(this, AudioService.class);
        s.setAction("STOP");
        PendingIntent stop = PendingIntent.getService(this, 1, s, PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, ch) : new Notification.Builder(this);
        Notification n = b.setContentTitle("أذكاري")
                .setContentText("quran".equals(track) ? "القرآن الكريم" : "ذكر الله")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(open)
                .addAction(android.R.drawable.ic_media_pause, "إيقاف", stop)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(1, n);
        if (mp != null) { mp.release(); mp = null; }
        mp = MediaPlayer.create(this, "quran".equals(track) ? R.raw.quran : R.raw.dhikr);
        mp.setLooping(true);
        mp.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
        mp.start();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mp != null) { mp.release(); mp = null; }
        stopForeground(true);
        super.onDestroy();
    }
}
