package com.advance.floatingserviceinteraction.presentation.service;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.advance.floatingserviceinteraction.R;

public class FloatingService extends Service {

    private final IBinder binder = new LocalBinder();
    private WindowManager windowManager;
    private View floatingView;
    private ServiceCallback callback;

    private int initialX, initialY;
    private float initialTouchX, initialTouchY;

    public class LocalBinder extends Binder {
        public FloatingService getService() {
            return FloatingService.this;
        }
    }

    public void setServiceCallback(ServiceCallback callback) {
        this.callback = callback;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        inflateFloatingView();
    }

    @SuppressLint("InflateParams")
    private void inflateFloatingView() {
        LayoutInflater inflater = LayoutInflater.from(this);
        floatingView = inflater.inflate(R.layout.layout_floating_service, null);

        final WindowManager.LayoutParams params;
        int layoutFlag;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutFlag = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
        } else {
            layoutFlag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 300;

        View btnA = floatingView.findViewById(R.id.btnA);
        View btnB = floatingView.findViewById(R.id.btnB);
        View btnC = floatingView.findViewById(R.id.btnC);
        View btnD = floatingView.findViewById(R.id.btnD);

        btnA.setOnClickListener(v -> {
                    if (callback != null)
                        callback.onMessageFromService(getString(R.string.send_string_from_service));
                }
        );

        btnA.setOnClickListener(v -> {
                    if (callback != null) callback.onRequestCloseActivity();
                }
        );

        btnC.setOnClickListener(v -> stopSelf());

        btnD.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    initialX = params.x;
                    initialY = params.y;
                    initialTouchX = event.getRawX();
                    initialTouchY = event.getRawY();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    params.x = initialX + (int) (event.getRawX() - initialTouchX);
                    params.y = initialY + (int) (event.getRawY() - initialTouchY);
                    windowManager.updateViewLayout(floatingView, params);
                    return true;

                case MotionEvent.ACTION_UP:
                    v.performClick();
                    return true;
            }
            return false;
        });
        windowManager.addView(floatingView, params);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null && windowManager != null) {
            windowManager.removeView(floatingView);
        }
    }
}