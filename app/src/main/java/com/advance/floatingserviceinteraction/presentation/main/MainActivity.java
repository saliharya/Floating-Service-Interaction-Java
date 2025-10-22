package com.advance.floatingserviceinteraction.presentation.main;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.advance.floatingserviceinteraction.R;
import com.advance.floatingserviceinteraction.databinding.ActivityMainBinding;
import com.advance.floatingserviceinteraction.presentation.service.FloatingService;
import com.advance.floatingserviceinteraction.presentation.service.ServiceCallback;

public class MainActivity extends AppCompatActivity implements ServiceCallback {

    private ActivityMainBinding binding;

    private FloatingService floatingService;
    private boolean bound = false;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            FloatingService.LocalBinder binder = (FloatingService.LocalBinder) service;
            floatingService = binder.getService();
            floatingService.setServiceCallback(MainActivity.this);
            bound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            bound = false;
            floatingService = null;
        }
    };

    private static final int REQ_OVERLAY = 1234;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.tvMessage.setText(R.string.no_message);
        binding.btnAction.setOnClickListener(v -> {
            if (canDrawOverlays()) {
                startAndBindFloatingService();
            } else {
                requestOverlayPermission();
            }
        });
    }

    private void requestOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, REQ_OVERLAY);
    }

    private boolean canDrawOverlays() {
        return Settings.canDrawOverlays(this);
    }

    private void startAndBindFloatingService() {
        Intent intent = new Intent(this, FloatingService.class);
        startService(intent);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bound) {
            try {
                unbindService(connection);
            } catch (Exception ignored) {

            }
            bound = false;
        }
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    @Override
    public void onMessageFromService(String message) {
        runOnUiThread(() -> binding.tvMessage.setText(message));
    }

    @Override
    public void onRequestCloseActivity() {
        runOnUiThread(this::finish);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_OVERLAY) {
            if (canDrawOverlays()) {
                startAndBindFloatingService();
            } else {
                Toast.makeText(this,
                        "Overlay Permission Is Required To Show Floating Service",
                        Toast.LENGTH_LONG).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}