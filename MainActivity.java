package com.samsunspor.kostebekavcisi;

import android.app.*;
import android.content.*;
import android.media.projection.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int CAPTURE_REQUEST = 42;
    private MediaProjectionManager projectionManager;
    private TextView status;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        projectionManager = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 40, 28, 24);
        layout.setBackgroundColor(0xFFFFF8EE);

        TextView title = new TextView(this);
        title.setText("SAMSUNSPOR FC\nKöstebek Avcısı");
        title.setTextSize(26); title.setTextColor(0xFF990018); title.setGravity(Gravity.CENTER);
        layout.addView(title, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("Önce erişilebilirlik iznini aç, sonra oyunu başlat.");
        status.setTextSize(15); status.setPadding(0, 28, 0, 20);
        layout.addView(status);

        Button accessibility = new Button(this);
        accessibility.setText("1 • ERİŞİLEBİLİRLİK AYARLARI");
        accessibility.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(accessibility);

        Button start = new Button(this);
        start.setText("2 • EKRAN İZNİ VER VE BAŞLAT");
        start.setOnClickListener(v -> {
            if (TapAccessibilityService.instance == null) {
                status.setText("Önce ayarlardan Köstebek Avcısı erişilebilirlik hizmetini etkinleştir.");
                return;
            }
            startActivityForResult(projectionManager.createScreenCaptureIntent(), CAPTURE_REQUEST);
        });
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("DURDUR");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, CaptureService.class));
            status.setText("Durduruldu.");
        });
        layout.addView(stop);

        TextView warning = new TextView(this);
        warning.setText("\nNot: Bu ilk teknik prototiptir. Delik konumları ve renk eşikleri oyunun ekranına göre ayarlanmalıdır. Yanlış algılamayı önlemek için yalnızca belirgin hedef renklerinde dokunma dener; yine de gerçek oyunda test edilmeden güvenilir kabul edilmemelidir.");
        warning.setTextSize(13); warning.setTextColor(0xFF655B60); warning.setPadding(0,20,0,0);
        layout.addView(warning);
        setContentView(layout);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAPTURE_REQUEST && resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, CaptureService.class);
            service.putExtra("resultCode", resultCode);
            service.putExtra("data", data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service); else startService(service);
            status.setText("Ekran izni verildi. Algılama prototipi çalışıyor.");
        }
    }
}
