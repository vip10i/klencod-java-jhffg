package com.panel.c2;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ActivationActivity extends AppCompatActivity {
    private static final String SERVER = "https://seh-1.onrender.com";
    private static final String DEV_TELEGRAM = "https://t.me/SSY8P";
    private final Handler ui = new Handler(Looper.getMainLooper());

    private EditText keyInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        SharedPreferences prefs = getSharedPreferences("panel", Context.MODE_PRIVATE);
        String savedKey = prefs.getString("license_key", "");
        String savedDevice = prefs.getString("device_id", "");

        if (!savedKey.isEmpty()) {
            checkSavedActivation(savedKey, savedDevice);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#07070A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(60, 100, 60, 80);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("Panel");
        title.setTextColor(Color.WHITE);
        title.setTextSize(34);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("تفعيل مطلوب");
        sub.setTextColor(Color.parseColor("#FF3B30"));
        sub.setTextSize(14);
        sub.setPadding(0, 12, 0, 40);
        root.addView(sub);

        TextView info = new TextView(this);
        info.setText("أدخل مفتاح التفعيل للمتابعة");
        info.setTextColor(Color.parseColor("#8E8E93"));
        info.setTextSize(14);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 0, 0, 30);
        root.addView(info);

        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(Color.parseColor("#111116"));
        inputBg.setCornerRadius(20);
        inputBg.setStroke(2, Color.parseColor("#1E1E28"));

        keyInput = new EditText(this);
        keyInput.setHint("XXXX-XXXX-XXXX-XXXX");
        keyInput.setHintTextColor(Color.parseColor("#444450"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setTextSize(18);
        keyInput.setGravity(Gravity.CENTER);
        keyInput.setBackground(inputBg);
        keyInput.setPadding(30, 30, 30, 30);
        keyInput.setTypeface(null, Typeface.BOLD);
        keyInput.setSingleLine(true);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        keyInput.setLayoutParams(ilp);
        root.addView(keyInput);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.parseColor("#0A84FF"));
        btnBg.setCornerRadius(24);

        Button activateBtn = new Button(this);
        activateBtn.setText("تفعيل التطبيق");
        activateBtn.setTextColor(Color.WHITE);
        activateBtn.setTextSize(16);
        activateBtn.setTypeface(null, Typeface.BOLD);
        activateBtn.setBackground(btnBg);
        activateBtn.setPadding(0, 36, 0, 36);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(0, 30, 0, 0);
        activateBtn.setLayoutParams(blp);
        activateBtn.setOnClickListener(v -> activate());
        root.addView(activateBtn);

        // زر مراسلة المطور
        GradientDrawable contactBg = new GradientDrawable();
        contactBg.setColors(new int[]{
                Color.parseColor("#0088cc"),
                Color.parseColor("#00aced")});
        contactBg.setOrientation(GradientDrawable.Orientation.TL_BR);
        contactBg.setCornerRadius(24);

        Button contactBtn = new Button(this);
        contactBtn.setText("مراسلة المطور لتفعيل");
        contactBtn.setTextColor(Color.WHITE);
        contactBtn.setTextSize(16);
        contactBtn.setTypeface(null, Typeface.BOLD);
        contactBtn.setBackground(contactBg);
        contactBtn.setPadding(0, 36, 0, 36);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, 20, 0, 0);
        contactBtn.setLayoutParams(clp);
        contactBtn.setOnClickListener(v -> openTelegram());
        root.addView(contactBtn);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#8E8E93"));
        statusText.setTextSize(13);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);
        root.addView(statusText);

        TextView footer = new TextView(this);
        footer.setText("🔒 Powered by Control Panel");
        footer.setTextColor(Color.parseColor("#444450"));
        footer.setTextSize(11);
        footer.setPadding(0, 80, 0, 0);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void openTelegram() {
        try {
            // جرّب تطبيق Telegram أولاً
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DEV_TELEGRAM));
            startActivity(intent);
        } catch (Exception e) {
            // إذا ما فيه تطبيق — افتح في المتصفح
            try {
                Intent web = new Intent(Intent.ACTION_VIEW,
                        Uri.parse(DEV_TELEGRAM));
                web.setPackage("com.android.chrome");
                startActivity(web);
            } catch (Exception e2) {
                statusText.setText("افتح الرابط يدوياً: " + DEV_TELEGRAM);
                statusText.setTextColor(Color.parseColor("#FF3B30"));
            }
        }
    }

    private String getDeviceId() {
        try {
            return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception e) {
            return "unknown_device";
        }
    }

    private void activate() {
        String key = keyInput.getText().toString().trim().toUpperCase();
        if (key.isEmpty()) {
            statusText.setText("أدخل المفتاح");
            statusText.setTextColor(Color.parseColor("#FF3B30"));
            return;
        }
        statusText.setText("جاري التحقق...");
        statusText.setTextColor(Color.parseColor("#8E8E93"));

        new Thread(() -> {
            try {
                String deviceId = getDeviceId();
                JSONObject body = new JSONObject();
                body.put("deviceId", deviceId);
                body.put("licenseKey", key);

                String resp = httpPost(SERVER + "/api/license/activate", body.toString());
                JSONObject r = new JSONObject(resp);

                if (r.optBoolean("ok")) {
                    SharedPreferences prefs = getSharedPreferences("panel", Context.MODE_PRIVATE);
                    prefs.edit()
                        .putString("license_key", key)
                        .putString("device_id", deviceId)
                        .apply();

                    ui.post(() -> {
                        statusText.setText("تم التفعيل ✓");
                        statusText.setTextColor(Color.parseColor("#34C759"));
                        ui.postDelayed(this::goToMain, 800);
                    });
                } else {
                    String err = r.optString("error", "unknown");
                    String msg = mapError(err);
                    ui.post(() -> {
                        statusText.setText(msg);
                        statusText.setTextColor(Color.parseColor("#FF3B30"));
                    });
                }
            } catch (Exception e) {
                ui.post(() -> {
                    statusText.setText("خطأ في الاتصال");
                    statusText.setTextColor(Color.parseColor("#FF3B30"));
                });
            }
        }).start();
    }

    private void checkSavedActivation(String key, String deviceId) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("deviceId", deviceId.isEmpty() ? getDeviceId() : deviceId);
                body.put("licenseKey", key);

                String resp = httpPost(SERVER + "/api/license/check", body.toString());
                JSONObject r = new JSONObject(resp);

                if (r.optBoolean("valid")) {
                    ui.post(this::goToMain);
                }
            } catch (Exception e) {}
        }).start();
    }

    private void goToMain() {
        startActivity(new Intent(ActivationActivity.this, MainActivity.class));
        finish();
    }

    private String mapError(String err) {
        switch (err) {
            case "invalid_key": return "المفتاح غير صحيح";
            case "revoked": return "المفتاح ملغي";
            case "expired": return "المفتاح منتهي الصلاحية";
            case "already_used_on_other_device": return "المفتاح مستخدم على جهاز آخر";
            case "missing": return "المعلومات ناقصة";
            case "not_activated": return "غير مفعّل";
            default: return "خطأ: " + err;
        }
    }

    private String httpPost(String urlStr, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);

        OutputStream os = c.getOutputStream();
        os.write(body.getBytes(StandardCharsets.UTF_8));
        os.close();

        BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        return sb.toString();
    }
}