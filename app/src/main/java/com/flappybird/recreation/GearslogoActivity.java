package com.flappybird.recreation;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.flappybird.recreation.R;

public class GearslogoActivity extends AppCompatActivity {

    private static final long SPLASH_MS = 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openGame = this::openGame;
    private boolean due;
    private boolean resumed;
    private boolean opened;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SettingsActivity.bigScreen(this)) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        setContentView(R.layout.gearslogo);

        WindowInsetsControllerCompat insetsController =
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.hide(WindowInsetsCompat.Type.systemBars());
        insetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        handler.postDelayed(openGame, SPLASH_MS);
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (due) openGame();
    }

    @Override
    protected void onPause() {
        resumed = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openGame);
        super.onDestroy();
    }

    private void openGame() {
        due = true;
        if (opened || !resumed || isFinishing() || isDestroyed()) return;
        opened = true;
        handler.removeCallbacks(openGame);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
