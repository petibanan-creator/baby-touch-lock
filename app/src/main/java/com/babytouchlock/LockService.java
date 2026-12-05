package com.babytouchlock;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.view.*;
import android.widget.*;
import android.text.InputType;

public class LockService extends Service {

    WindowManager wm;
    View overlay;

    boolean locked = false;
    boolean pinOpen = false;

    int taps = 0;
    long last = 0;

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)
            getSystemService(WINDOW_SERVICE);

        NotificationManager nm =
            getSystemService(NotificationManager.class);

        nm.createNotificationChannel(
            new NotificationChannel(
                "lock",
                "Baby Touch Lock",
                NotificationManager.IMPORTANCE_LOW
            )
        );

        Intent stopIntent =
            new Intent(this, LockService.class);

        stopIntent.setAction("STOP_LOCK");

        PendingIntent stopPending =
            PendingIntent.getService(
                this,
                1,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

        startForeground(1,
            new Notification.Builder(this, "lock")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("Baby Touch Lock V2")
                .setContentText("Tekan mangga 3 kali untuk buka")
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Hentikan kunci",
                    stopPending
                )
                .setOngoing(true)
                .build()
        );

        show(false);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if(intent != null &&
           "STOP_LOCK".equals(intent.getAction())) {

            stopSelf();
        }

        return START_NOT_STICKY;
    }

    WindowManager.LayoutParams params(
        int w, int h, int flags
    ) {

        WindowManager.LayoutParams p =
            new WindowManager.LayoutParams(
                w,
                h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                flags |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            );

        p.gravity = Gravity.TOP | Gravity.RIGHT;

        if(Build.VERSION.SDK_INT >= 28) {
            p.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams
                .LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        return p;
    }

    void remove() {

        if(overlay != null) {

            try {
                wm.removeView(overlay);
            } catch(Exception ignored) {}

            overlay = null;
        }
    }

    int dp(int n) {

        return (int)(
            n * getResources()
                .getDisplayMetrics().density + 0.5f
        );
    }

    void show(boolean state) {

        remove();

        locked = state;
        pinOpen = false;
        taps = 0;
        last = 0;

        FrameLayout root = new FrameLayout(this);

        root.setBackgroundColor(0x00000000);

        root.setClickable(true);

        root.setOnTouchListener((v, e) -> true);

        Button b = new Button(this);

        b.setText(state ? "🔒" : "🔓");

        b.setTextSize(20);

        b.setContentDescription(
            state ? "Buka kunci" : "Kunci skrin"
        );

        FrameLayout.LayoutParams bp =
            new FrameLayout.LayoutParams(
                dp(56),
                dp(56),
                Gravity.TOP | Gravity.RIGHT
            );

        root.addView(b, bp);

        b.setOnClickListener(v -> {

            if(!locked) {

                show(true);
                return;
            }

            long now = SystemClock.elapsedRealtime();

            taps = now - last > 1000 ? 1 : taps + 1;

            last = now;

            if(taps >= 3 && !pinOpen) {

                askPin(root);
            }
        });

        overlay = root;

        WindowManager.LayoutParams p =
            params(
                state ? -1 : dp(56),
                state ? -1 : dp(56),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            );

        if(state) {

            p.flags |=
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;

            if(Build.VERSION.SDK_INT >= 30) {
                p.setFitInsetsTypes(0);
            }
        }

        wm.addView(root, p);
    }

    void askPin(FrameLayout root) {

        pinOpen = true;
        taps = 0;

        LinearLayout panel = new LinearLayout(this);

        panel.setOrientation(1);

        panel.setPadding(
            dp(20),
            dp(20),
            dp(20),
            dp(20)
        );

        panel.setBackgroundColor(0xffeeeeee);

        TextView label = new TextView(this);

        label.setText("Masukkan PIN 4 digit");

        label.setTextColor(0xff000000);

        label.setTextSize(18);

        panel.addView(label);

        EditText e = new EditText(this);

        e.setSingleLine(true);

        e.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );

        e.setFilters(
            new android.text.InputFilter[] {
                new android.text.InputFilter.LengthFilter(4)
            }
        );

        panel.addView(e);

        Button ok = new Button(this);

        ok.setText("Buka kunci");

        panel.addView(ok);

        Button cancel = new Button(this);

        cancel.setText("Batal");

        panel.addView(cancel);

        root.addView(
            panel,
            new FrameLayout.LayoutParams(
                dp(280),
                -2,
                Gravity.CENTER
            )
        );

        WindowManager.LayoutParams p =
            params(-1, -1, 0);

        p.softInputMode =
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;

        wm.updateViewLayout(root, p);

        e.requestFocus();

        ok.setOnClickListener(v -> {

            String savedPin =
                getSharedPreferences("lock", 0)
                    .getString("pin", "1234");

            if(e.getText().toString().equals(savedPin)) {

                stopSelf();

            } else {

                label.setText("PIN salah. Cuba lagi.");

                e.setText("");
            }
        });

        cancel.setOnClickListener(v -> show(true));
    }

    @Override
    public void onDestroy() {

        remove();

        stopForeground(STOP_FOREGROUND_REMOVE);

        super.onDestroy();
    }
}
