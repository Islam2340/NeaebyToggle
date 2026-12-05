package com.custom.nearbytoggle;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private TextView statusText;
    private Button toggleBtn;
    private EditText pkgInput;

    private final Shizuku.OnRequestPermissionResultListener permListener =
            (requestCode, grantResult) -> {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    refreshUI();
                    ToggleWidgetProvider.updateAllWidgets(this);
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Shizuku.addRequestPermissionResultListener(permListener);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);
        root.setBackgroundColor(Color.parseColor("#121212"));

        statusText = new TextView(this);
        statusText.setTextSize(18);
        statusText.setTextColor(Color.WHITE);
        statusText.setGravity(Gravity.CENTER);
        root.addView(statusText);

        pkgInput = new EditText(this);
        pkgInput.setText(ShizukuShell.getTargetPackage(this));
        pkgInput.setTextColor(Color.WHITE);
        pkgInput.setHint("Имя пакета (например, com.geely.galaxy)");
        pkgInput.setHintTextColor(Color.GRAY);
        root.addView(pkgInput);

        Button saveBtn = new Button(this);
        saveBtn.setText("Сохранить пакет");
        saveBtn.setOnClickListener(v -> {
            ShizukuShell.setTargetPackage(this, pkgInput.getText().toString());
            refreshUI();
            ToggleWidgetProvider.updateAllWidgets(this);
            Toast.makeText(this, "Пакет сохранён", Toast.LENGTH_SHORT).show();
        });
        root.addView(saveBtn);

        toggleBtn = new Button(this);
        toggleBtn.setTextSize(16);
        toggleBtn.setOnClickListener(v -> {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "Сначала запустите Shizuku!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(100);
                return;
            }
            ShizukuShell.toggle(this);
            refreshUI();
            ToggleWidgetProvider.updateAllWidgets(this);
        });
        root.addView(toggleBtn);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUI();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Shizuku.removeRequestPermissionResultListener(permListener);
    }

    private void refreshUI() {
        if (!Shizuku.pingBinder()) {
            statusText.setText("Shizuku не запущен");
            toggleBtn.setText("Проверить Shizuku");
            return;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            statusText.setText("Нет разрешения Shizuku");
            toggleBtn.setText("Выдать разрешение Shizuku");
            return;
        }
        boolean allowed = ShizukuShell.isAllowed(this);
        statusText.setText("Устройства поблизости:\n" + (allowed ? "РАЗРЕШЕНО" : "ЗАПРЕЩЕНО"));
        statusText.setTextColor(Color.parseColor(allowed ? "#4CAF50" : "#FF5252"));
        toggleBtn.setText(allowed ? "ЗАПРЕТИТЬ СЕЙЧАС" : "РАЗРЕШИТЬ СЕЙЧАС");
    }
}
