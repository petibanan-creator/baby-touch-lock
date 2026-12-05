package com.babytouchlock;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        l.setPadding(32, 48, 32, 32);
        setContentView(l);

        TextView title = new TextView(this);
        title.setText("Baby Touch Lock V3");
        title.setTextSize(28);
        l.addView(title);

        TextView info = new TextView(this);
        info.setText(
            "\nSokongan semua aplikasi Android.\n\n" +
            "1. Tekan Aktifkan.\n" +
            "2. Buka aplikasi pilihan.\n" +
            "3. Tekan mangga untuk kunci.\n" +
            "4. Tekan mangga 3 kali dan masukkan PIN untuk buka.\n"
        );
        info.setTextSize(17);
        l.addView(info);

        Button permission = new Button(this);
        permission.setText("Benarkan paparan atas aplikasi");
        l.addView(permission);

        permission.setOnClickListener(v -> {
            startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            ));
        });

        Button start = new Button(this);
        start.setText("AKTIFKAN");
        l.addView(start);

        start.setOnClickListener(v -> {

            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(
                    this,
                    "Benarkan paparan dahulu",
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }

            startForegroundService(
                new Intent(this, LockService.class)
            );

            Toast.makeText(
                this,
                "Buka mana-mana aplikasi pilihan",
                Toast.LENGTH_SHORT
            ).show();

            moveTaskToBack(true);
        });

        Button stop = new Button(this);
        stop.setText("HENTIKAN");
        l.addView(stop);

        stop.setOnClickListener(v -> {
            stopService(
                new Intent(this, LockService.class)
            );

            Toast.makeText(
                this,
                "Touch Lock dihentikan",
                Toast.LENGTH_SHORT
            ).show();
        });

        Button change = new Button(this);
        change.setText("TUKAR PIN");
        l.addView(change);

        change.setOnClickListener(v -> {

            LinearLayout f = new LinearLayout(this);
            f.setOrientation(1);
            f.setPadding(24, 16, 24, 16);

            EditText oldPin = new EditText(this);
            EditText newPin = new EditText(this);

            oldPin.setHint("PIN lama");
            newPin.setHint("PIN baru 4 digit");

            for (EditText e : new EditText[]{
                oldPin, newPin
            }) {
                e.setInputType(
                    InputType.TYPE_CLASS_NUMBER |
                    InputType.TYPE_NUMBER_VARIATION_PASSWORD
                );

                e.setFilters(
                    new android.text.InputFilter[]{
                        new android.text.InputFilter.LengthFilter(4)
                    }
                );

                f.addView(e);
            }

            new AlertDialog.Builder(this)
                .setTitle("Tukar PIN")
                .setView(f)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (d, w) -> {

                    String saved = getSharedPreferences(
                        "lock", 0
                    ).getString("pin", "1234");

                    String oldValue =
                        oldPin.getText().toString();

                    String newValue =
                        newPin.getText().toString();

                    if (oldValue.equals(saved) &&
                        newValue.matches("[0-9]{4}")) {

                        getSharedPreferences("lock", 0)
                            .edit()
                            .putString("pin", newValue)
                            .apply();

                        Toast.makeText(
                            this,
                            "PIN berjaya ditukar",
                            Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                            this,
                            "PIN tidak sah",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
        });
    }
}
