package com.samsunspor.kostebekavcisi;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import java.nio.*;

public class CaptureService extends Service {
    private MediaProjection projection;
    private ImageReader reader;
    private HandlerThread thread;
    private Handler handler;
    private long lastTapAt;
    private static final String CHANNEL = "mole_capture";

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Köstebek algılama", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        startForeground(7, nb.setContentTitle("Köstebek Avcısı çalışıyor").setContentText("Ekran algılama etkin").setSmallIcon(android.R.drawable.ic_media_play).build());
        int resultCode = intent.getIntExtra("resultCode", Activity.RESULT_CANCELED);
        Intent data = intent.getParcelableExtra("data");
        if (data == null) { stopSelf(); return START_NOT_STICKY; }
        MediaProjectionManager mgr = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        projection = mgr.getMediaProjection(resultCode, data);
        thread = new HandlerThread("frame-reader"); thread.start(); handler = new Handler(thread.getLooper());
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels, h = dm.heightPixels, density = dm.densityDpi;
        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2);
        reader.setOnImageAvailableListener(r -> {
            Image image = null;
            try {
                image = r.acquireLatestImage();
                if (image != null) inspect(image, w, h);
            } catch (Exception ignored) {
            } finally { if (image != null) image.close(); }
        }, handler);
        projection.createVirtualDisplay("MoleCapture", w, h, density, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader.getSurface(), null, handler);
        return START_NOT_STICKY;
    }

    private void inspect(Image image, int width, int height) {
        TapAccessibilityService svc = TapAccessibilityService.instance;
        if (svc == null || System.currentTimeMillis() - lastTapAt < 115) return;
        Image.Plane plane = image.getPlanes()[0];
        ByteBuffer buf = plane.getBuffer();
        int pixelStride = plane.getPixelStride(), rowStride = plane.getRowStride();
        // Approximate 3x3 hole centers from the supplied game screenshots.
        float[] xs = {0.28f, 0.50f, 0.72f};
        float[] ys = {0.55f, 0.62f, 0.70f};
        for (float ny : ys) for (float nx : xs) {
            int cx = (int)(nx * width), cy = (int)(ny * height);
            int yellow = 0, brown = 0, bombLike = 0;
            for (int dy=-17; dy<=17; dy+=4) for (int dx=-17; dx<=17; dx+=4) {
                int x = Math.max(0, Math.min(width-1, cx+dx));
                int y = Math.max(0, Math.min(height-1, cy+dy));
                int idx = y * rowStride + x * pixelStride;
                int rr = buf.get(idx) & 255, gg = buf.get(idx+1) & 255, bb = buf.get(idx+2) & 255;
                if (rr > 185 && gg > 145 && bb < 125) yellow++;
                if (rr > 105 && rr < 205 && gg > 65 && gg < 145 && bb < 95) brown++;
                if (rr < 100 && bb > 55 && bb > gg * 0.85) bombLike++;
            }
            // Conservative: require a clear colored subject and reject dark/purple bomb-like regions.
            if (bombLike < 5 && (yellow >= 7 || brown >= 10)) {
                svc.tap(cx, cy);
                lastTapAt = System.currentTimeMillis();
                return;
            }
        }
    }

    @Override public void onDestroy() {
        if (projection != null) projection.stop();
        if (reader != null) reader.close();
        if (thread != null) thread.quitSafely();
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
