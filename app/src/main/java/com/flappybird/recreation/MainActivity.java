package com.flappybird.recreation;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.widget.ImageView;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.Xfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.net.Uri;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Display;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.PointerIcon;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.WeakHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static com.flappybird.recreation.SettingsActivity.*;

public class MainActivity extends AppCompatActivity implements GameView.BoardHost {

    private static final long ROLL_WAIT_MS = 5000L;
    private static final long LIGHT_CHECK_MS = 5000L;
    static final String KEY_LIGHTS_TRYING = "lightsTrying";
    private static final String KEY_GRAPHICS_ASKED = "graphicsAsked";
    private static boolean crashLoggerInstalled;

    private GameView gameView;
    private LightView lightView;
    private final Runnable lightCheck = this::checkLight;
    private OnBackPressedCallback boardBack;
    private OnBackPressedCallback nameBack;
    private NamePanel namePanel;
    private PhysicsPanel physicsPanel;
    private OnBackPressedCallback physicsBack;
    private OnBackPressedCallback runBack;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        installCrashLogger();
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        hideSystemBars();

        setContentView(R.layout.main);
        FrameLayout gameContainer = findViewById(R.id.game_container);
        gameView = new GameView(this);
        gameContainer.addView(gameView);
        Typeface face = null;
        try {
            face = ResourcesCompat.getFont(this, R.font.flappy_font);
        } catch (RuntimeException ignored) {
        }
        namePanel = new NamePanel(this, face != null ? face : Typeface.DEFAULT_BOLD);
        gameContainer.addView(namePanel, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        physicsPanel = new PhysicsPanel(this, face != null ? face : Typeface.DEFAULT_BOLD);
        gameContainer.addView(physicsPanel, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        runBack = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (gameView != null && gameView.pauseForBack()) return;
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, runBack);
        boardBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (gameView != null) gameView.closeBoardIfOpen();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, boardBack);
        nameBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (namePanel != null && namePanel.cancellable()) closeNamePanel();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, nameBack);
        physicsBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (physicsPanel != null) physicsPanel.back();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, physicsBack);
        gameView.setBoardHost(this);
        gameView.post(() -> {
            if (gameView != null && !isFinishing()) gameView.askFirstName();
        });
    }

    @Override
    public void boardVisible(boolean open) {
        if (boardBack != null) boardBack.setEnabled(open);
    }

    @Override
    public void askName(String current, boolean firstTime, final GameView.NameCallback callback) {
        if (isFinishing() || namePanel == null) return;
        if (gameView != null) gameView.setNameOverlay(true);
        namePanel.open(firstTime, current, false, new NamePanel.Listener() {
            @Override
            public void submit(final String name) {
                SettingsActivity.Leaderboard.setName(MainActivity.this, name, MainActivity.this::runOnUiThread, (status, error) -> {
                    if (namePanel == null || !namePanel.isOpen()) return;
                    if (error != null) {
                        namePanel.showError(error);
                        return;
                    }
                    closeNamePanel();
                    if (SettingsActivity.Leaderboard.OFFLINE.equals(status)) {
                        Toast.makeText(MainActivity.this, "Name saved. It will be checked when you're online", Toast.LENGTH_SHORT).show();
                    }
                    callback.named(name);
                });
            }

            @Override
            public void cancel() {
                closeNamePanel();
            }

            @Override
            public void roll() {
                final boolean[] done = {false};
                final SettingsActivity.Leaderboard.Callback<String> give = (name, error) -> {
                    if (done[0] || namePanel == null) return;
                    done[0] = true;
                    namePanel.rolled(name, error == null);
                };
                SettingsActivity.Leaderboard.freeName(MainActivity.this::runOnUiThread, give);
                namePanel.postDelayed(() -> give.done(SettingsActivity.Leaderboard.madeUpName(4), "slow"), ROLL_WAIT_MS);
            }
        });
        if (nameBack != null) nameBack.setEnabled(true);
    }

    @Override
    public void askSetup() {
        if (isFinishing() || physicsPanel == null || physicsPanel.isOpen() || (namePanel != null && namePanel.isOpen())) return;
        switch (setup().getInt(KEY_SETUP_STEP, 0)) {
            case SETUP_STYLE:
                askStyle();
                break;
            case SETUP_PHYSICS:
                askFeel();
                break;
            case SETUP_BLUR:
                askBlur();
                break;
            default:
                askGraphics();
                break;
        }
    }

    private void askGraphics() {
        if (setup().getBoolean(KEY_GRAPHICS_ASKED, false)) return;
        if (!SettingsActivity.lightsFit(this) || SettingsActivity.lightsOn(this)) {
            setup().edit().putBoolean(KEY_GRAPHICS_ASKED, true).apply();
            return;
        }
        showPanel("PICK YOUR GRAPHICS", "New: Enhanced graphics! Try it if you like. You can switch anytime in Settings > Screen.",
                "REGULAR", "The classic flat look. Lightest on battery", "ENHANCED", "Sunlight, shadows, 3D skies and real storms", false, enhanced -> {
            setup().edit().putBoolean(KEY_GRAPHICS_ASKED, true).putBoolean(PREF_LIGHTS, enhanced).apply();
            SettingsActivity.ActivityLog.add(this, "SETTINGS", enhanced ? "Chose Enhanced graphics" : "Chose Regular graphics");
            syncLight();
        });
        if (gameView != null) physicsPanel.pictures(gameView.graphicsPreview(false), gameView.graphicsPreview(true));
    }

    private SharedPreferences setup() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private void nextSetup() {
        if (physicsPanel != null) physicsPanel.postDelayed(this::askSetup, 210L);
    }

    private void askStyle() {
        showPanel("PICK YOUR STYLE", "Want the shop, or just the game as it was? You can change it anytime in Settings > Leaderboard.",
                "FULL GAME", "Flight Coins, shop and daily challenges", "ORIGINAL", "No extras. Looks and feels like 2013", true, original -> {
            SharedPreferences.Editor editor = setup().edit();
            if (original) {
                SettingsActivity.writeClassicFeel(editor);
                editor.putBoolean(PREF_SHOW_COINS, false).putBoolean(PREF_BOARD_STYLES, false).putBoolean(KEY_PHYSICS_CHOSEN, true);
            }
            editor.putInt(KEY_SETUP_STEP, original ? SETUP_BLUR : SETUP_PHYSICS).apply();
            if (original && gameView != null) gameView.physicsChosen(true);
            nextSetup();
        });
    }

    private void askFeel() {
        showPanel("PICK YOUR PHYSICS", "How should the bird fly? You can change it anytime in Settings > Classic.",
                "CLASSIC", "Like the 2013 original", "DEFAULT", "Smooth and modern", true, modern -> {
            SharedPreferences.Editor editor = setup().edit();
            if (!modern) SettingsActivity.writeClassicFeel(editor);
            editor.putBoolean(KEY_PHYSICS_CHOSEN, true).putInt(KEY_SETUP_STEP, SETUP_BLUR).apply();
            if (gameView != null) gameView.physicsChosen(!modern);
            nextSetup();
        });
    }

    private void askBlur() {
        if (gameView != null) gameView.previewBlur(true);
        showPanel("PICK YOUR MENUS", "Want a soft blur behind menus, like the one you see now? You can change it anytime in Settings > Screen.",
                "BLUR ON", "Soft live blur behind every menu", "BLUR OFF", "A simple dark shade", true, plain -> {
            setup().edit().putBoolean(PREF_MENU_BLUR, !plain).putInt(KEY_SETUP_STEP, 0).apply();
            if (gameView != null) gameView.previewBlur(!plain);
            nextSetup();
        });
        physicsPanel.watch(plain -> {
            if (gameView != null) gameView.previewBlur(!plain);
        });
    }

    @Override
    public boolean askUpdate(String version) {
        if (isFinishing() || physicsPanel == null || physicsPanel.isOpen() || (namePanel != null && namePanel.isOpen())) return false;
        showPanel("UPDATE NEEDED", (version == null ? "A new version" : "Version " + version) + " is out. You need it for the leaderboard, challenges and shop.",
                "UPDATE", "Opens the download page", "LATER", "Keep playing offline", true, later -> {
            if (!later && gameView != null) gameView.openReleasesPage();
        });
        return true;
    }

    private void showPanel(String heading, String text, String first, String firstNote, String second, String secondNote, boolean recommend, PhysicsPanel.Listener done) {
        if (gameView != null) gameView.setNameOverlay(true);
        physicsPanel.open(heading, text, first, firstNote, second, secondNote, recommend, picked -> {
            if (physicsBack != null) physicsBack.setEnabled(false);
            if (gameView != null) gameView.setNameOverlay(false);
            done.chose(picked);
        });
        if (physicsBack != null) physicsBack.setEnabled(true);
    }

    private void closeNamePanel() {
        if (namePanel != null) namePanel.close(false);
        if (nameBack != null) nameBack.setEnabled(false);
        if (gameView != null) gameView.setNameOverlay(false);
    }

    @Override
    public int namePanelHeight(float unit) {
        return namePanel == null ? 0 : namePanel.panelHeight(unit);
    }

    @Override
    public void placeNamePanel(int left, int top, float unit) {
        if (namePanel != null) namePanel.place(left, top, unit);
    }

    @Override
    public boolean namePanelShowing() {
        return namePanel != null && namePanel.getVisibility() == View.VISIBLE;
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        requestHighestRefreshRate();
    }

    private void installCrashLogger() {
        if (crashLoggerInstalled) return;
        crashLoggerInstalled = true;
        final Context app = getApplicationContext();
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                SettingsActivity.ActivityLog.addNow(app, "CRASH", "The app crashed on thread \"" + thread.getName() + "\" ("
                        + SettingsActivity.deviceSummary(app) + "): " + Log.getStackTraceString(error));
            } catch (Throwable ignored) {
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        syncLight();
        if (lightView != null) lightView.onResume();
        if (gameView != null) gameView.resume();
    }

    private void syncLight() {
        boolean wanted = gameView != null && SettingsActivity.lightsOn(this);
        if (wanted == (lightView != null)) return;
        FrameLayout holder = findViewById(R.id.game_container);
        if (wanted) {
            if (setup().getBoolean(KEY_LIGHTS_TRYING, false)) {
                lightsFailed();
                return;
            }
            setup().edit().putBoolean(KEY_LIGHTS_TRYING, true).commit();
            try {
                lightView = new LightView(this);
                holder.addView(lightView, 0, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                gameView.setLight(lightView);
                gameView.removeCallbacks(lightCheck);
                gameView.postDelayed(lightCheck, LIGHT_CHECK_MS);
            } catch (RuntimeException e) {
                lightView = null;
                setup().edit().remove(KEY_LIGHTS_TRYING).apply();
                SettingsActivity.ActivityLog.add(this, "SETTINGS", "Enhanced graphics couldn't start: " + e);
            }
        } else {
            dropLight();
        }
    }

    private void checkLight() {
        if (lightView == null) return;
        setup().edit().remove(KEY_LIGHTS_TRYING).apply();
        if (!lightView.usable()) lightsFailed();
    }

    private void lightsFailed() {
        dropLight();
        setup().edit().remove(KEY_LIGHTS_TRYING).putBoolean(PREF_LIGHTS, false).apply();
        SettingsActivity.ActivityLog.add(this, "SETTINGS", "Enhanced graphics didn't work on this device and was turned off");
        Toast.makeText(this, "Enhanced graphics didn't work on this device, so it's off", Toast.LENGTH_LONG).show();
    }

    private void dropLight() {
        if (lightView == null) return;
        if (gameView != null) gameView.removeCallbacks(lightCheck);
        if (gameView != null) gameView.setLight(null);
        lightView.discard();
        FrameLayout holder = findViewById(R.id.game_container);
        if (holder != null) holder.removeView(lightView);
        lightView = null;
    }

    @Override
    protected void onDestroy() {
        dropLight();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.pause();
        if (lightView != null) {
            lightView.onPause();
            setup().edit().remove(KEY_LIGHTS_TRYING).apply();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
        else if (gameView != null) gameView.focusLost();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (physicsPanel != null && physicsPanel.isOpen() && physicsPanel.key(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    void feel(int kind) {
        if (gameView != null) gameView.feel(kind);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (gameView != null && gameView.onGameKey(keyCode, event, true)) return true;
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (gameView != null && gameView.onGameKey(keyCode, event, false)) return true;
        return super.onKeyUp(keyCode, event);
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }

    private void requestHighestRefreshRate() {
        SettingsActivity.preferSmoothDisplay(this);
    }
}

interface WorldLight {
    boolean lit();

    boolean usable();

    int frames();

    LightScene scene();

    void steady(boolean on);

    void prepare(Bitmap art);

    Canvas begin(int width, int height);

    void end(int width, int height);
}

final class LightLook {
    private static final float[][] GRADES = {{1.10f, 0.20f, 0f, 0.28f}, {1.32f, 0.34f, 0.1f, 0.24f}, {0.92f, 0.52f, 0.55f, 0.50f}, {1.12f, 0.12f, 1.3f, 0.26f}, {1.02f, 0.26f, -0.9f, 0.34f}, {0.10f, 0.42f, 0.15f, 0.46f}};
    static final int STYLES = GRADES.length;

    int quality, color;
    float power = 1f, sun = 1f, sunSize = 1f, rays = 1f, glow = 1f, shadows = 1f, depth = 1f, reflect = 1f, flash = 1f, clouds = 1f, dust = 1f, rain = 1f;
    float saturation = 1f, contrast = 1f, warmth, vignette = 1f, haze = 1f;
    boolean drops = true, menus = true;

    private static float read(Map<String, ?> stored, String key, float low, float high, float usual) {
        Object value = stored.get(key);
        if (!(value instanceof Number)) return usual;
        float number = ((Number) value).floatValue();
        return Float.isNaN(number) ? usual : Math.max(low, Math.min(high, number));
    }

    private static boolean read(Map<String, ?> stored, String key) {
        Object value = stored.get(key);
        return !(value instanceof Boolean) || (Boolean) value;
    }

    void read(Map<String, ?> stored) {
        quality = Math.round(read(stored, PREF_LIGHT_QUALITY, 0f, 3f, 0f));
        color = Math.round(read(stored, PREF_LIGHT_COLOR, 0f, STYLES - 1, 0f));
        power = read(stored, PREF_LIGHT_POWER, 0.2f, 1.8f, 1f);
        sun = read(stored, PREF_LIGHT_SUN, 0f, 2f, 1f);
        sunSize = read(stored, PREF_LIGHT_SUN_SIZE, 0.4f, 2.5f, 1f);
        rays = read(stored, PREF_LIGHT_RAYS, 0f, 2f, 1f);
        glow = read(stored, PREF_LIGHT_GLOW, 0f, 2f, 1f);
        shadows = read(stored, PREF_LIGHT_SHADOWS, 0f, 1.6f, 1f);
        depth = read(stored, PREF_LIGHT_DEPTH, 0f, 1.6f, 1f);
        reflect = read(stored, PREF_LIGHT_REFLECT, 0f, 2f, 1f);
        flash = read(stored, PREF_LIGHT_FLASH, 0f, 2f, 1f);
        clouds = read(stored, PREF_LIGHT_CLOUDS, 0f, 2f, 1f);
        dust = read(stored, PREF_LIGHT_DUST, 0f, 2f, 1f);
        rain = read(stored, PREF_LIGHT_RAIN, 0.2f, 2f, 1f);
        saturation = read(stored, PREF_LIGHT_SATURATION, 0f, 2f, 1f);
        contrast = read(stored, PREF_LIGHT_CONTRAST, 0f, 2f, 1f);
        warmth = read(stored, PREF_LIGHT_WARMTH, -100f, 100f, 0f) / 100f;
        vignette = read(stored, PREF_LIGHT_VIGNETTE, 0f, 2f, 1f);
        haze = read(stored, PREF_LIGHT_HAZE, 0f, 2f, 1f);
        drops = read(stored, PREF_LIGHT_DROPS);
        menus = read(stored, PREF_LIGHT_MENUS);
    }

    void dress(LightScene scene) {
        scene.quality = quality;
        scene.rays = rays * Math.min(1f, 0.25f + 0.75f * sun);
        scene.glow = glow * (0.4f + 0.6f * power);
        scene.power *= power * (0.55f + 0.45f * Math.min(1f, sun));
        scene.lamp = 0.9f + 0.1f * power;
        scene.boost = Math.max(0f, sun - 1f) * 1.25f;
        scene.sunny = Math.min(1f, sun);
        scene.sunSize = sunSize;
        scene.shadows = shadows;
        scene.depth = depth;
        scene.reflect = reflect;
        scene.flashSize = flash;
        scene.haze = haze;
        scene.rain = rain;
        scene.dust = dust;
        scene.puffs = clouds;
        float most = clouds <= 0.01f ? 0f : 1f;
        scene.clouds = scene.style == 2 || scene.style == 3 || scene.style == 17 || scene.style == 18 ? scene.storm : Math.max(scene.storm, scene.style == 14 ? most * 0.5f : most);
        scene.lens = drops && scene.wet > 0.3f;
        float[] grade = GRADES[color];
        scene.grade[0] = grade[0] * saturation;
        scene.grade[1] = Math.min(1.4f, grade[1] * contrast + Math.max(0f, contrast - 1f) * 0.25f);
        scene.grade[2] = grade[2] + warmth * 1.4f;
        scene.grade[3] = grade[3] * vignette;
    }
}

final class LightScene {
    private static final float[] DAY_FOG = {0.60f, 0.88f, 0.94f}, NIGHT_FOG = {0.10f, 0.34f, 0.46f};
    private static final float[] DAY_TOP = {0.10f, 0.47f, 0.78f}, NIGHT_TOP = {0.01f, 0.07f, 0.20f};
    private static final float[] PLAIN_TINT = {1f, 1f, 1f};
    static final int PIPES = 6;
    static final int LAYERS = 6;
    static final int BOLTS = 120;
    private static final float[] SUN_X = {96f, 108f, 118f, 34f, 112f, 34f, 112f, 110f, 34f, 34f, 112f, 112f, 72f, 72f, 110f, 32f, 38f, 34f, 108f, 34f};
    private static final float[] SUN_Y = {150f, 48f, 26f, 8f, 40f, 60f, 24f, 40f, 46f, 34f, 74f, 46f, 95f, 146f, 38f, 46f, 48f, 30f, 56f, 32f};
    private static final String OWN_SUN = "YYNNNYNNNNNYNYNNNNYN";
    private static final String SHOWN_DISK = "NNNNYNNYYNYNNNYYYNNN";

    private static final WeakHashMap<ColorFilter, float[]> TINTS = new WeakHashMap<>();
    private static final WeakHashMap<Xfermode, Integer> BLENDS = new WeakHashMap<>();

    static synchronized ColorFilter teach(ColorFilter filter, float[] matrix) {
        if (filter != null) TINTS.put(filter, matrix.clone());
        return filter;
    }

    static synchronized void teach(Xfermode mode, int kind) {
        BLENDS.put(mode, kind);
    }

    static synchronized float[] tint(ColorFilter filter) {
        return filter == null ? null : TINTS.get(filter);
    }

    static synchronized int blend(Xfermode mode) {
        Integer kind = mode == null ? null : BLENDS.get(mode);
        return kind == null ? 0 : kind;
    }

    final float[] pipes = new float[PIPES * 4];
    final float[] bolts = new float[BOLTS * 4];
    final float[] warm = {1f, 0.93f, 0.78f};
    final float[] fog = {0.8f, 0.95f, 0.95f};
    final float[] top = {0.2f, 0.6f, 0.8f};
    final float[] grade = {1.12f, 0.2f, 0f, 0.3f};
    int width, height, quality, boltCount, boltSerial, style = -1, phase;
    boolean lens, heavy, nightArt, bare;
    Bitmap plainArt;
    float headTall, bodyShare = 1f, birdX, birdY, birdSize, groundY, groundSide = 1f, groundScroll;
    float sunX = 0.8f, sunY = 0.16f, sunArtX = -9999f, sunArtY = -9999f, power = 1f, night, wet, snow, storm, wind, disk = 1f, lamp = 1f, dim, blur, time, unit = 1f;
    float tile = 1f, scroll, look, depth = 1f, plain = 1f, clouds = 1f, dust = 1f, rays = 1f, glow = 1f, shadows = 1f, reflect = 1f, flashSize = 1f;
    float boost, sunny = 1f, sunSize = 1f, haze = 1f, rain = 1f, puffs = 1f, hitX, hitY, hitAge = 99f, hitPower;

    void copy(LightScene from) {
        System.arraycopy(from.pipes, 0, pipes, 0, pipes.length);
        System.arraycopy(from.warm, 0, warm, 0, 3);
        System.arraycopy(from.fog, 0, fog, 0, 3);
        System.arraycopy(from.top, 0, top, 0, 3);
        System.arraycopy(from.grade, 0, grade, 0, 4);
        if (from.boltCount > 0) System.arraycopy(from.bolts, 0, bolts, 0, from.boltCount * 4);
        width = from.width;
        height = from.height;
        quality = from.quality;
        boltCount = from.boltCount;
        boltSerial = from.boltSerial;
        style = from.style;
        phase = from.phase;
        lens = from.lens;
        bare = from.bare;
        heavy = from.heavy;
        nightArt = from.nightArt;
        plainArt = from.plainArt;
        headTall = from.headTall;
        bodyShare = from.bodyShare;
        birdX = from.birdX;
        birdY = from.birdY;
        birdSize = from.birdSize;
        groundY = from.groundY;
        groundSide = from.groundSide;
        groundScroll = from.groundScroll;
        sunX = from.sunX;
        sunY = from.sunY;
        sunArtX = from.sunArtX;
        sunArtY = from.sunArtY;
        power = from.power;
        night = from.night;
        wet = from.wet;
        snow = from.snow;
        storm = from.storm;
        wind = from.wind;
        disk = from.disk;
        dim = from.dim;
        lamp = from.lamp;
        blur = from.blur;
        time = from.time;
        unit = from.unit;
        tile = from.tile;
        scroll = from.scroll;
        look = from.look;
        depth = from.depth;
        plain = from.plain;
        clouds = from.clouds;
        dust = from.dust;
        rays = from.rays;
        glow = from.glow;
        shadows = from.shadows;
        reflect = from.reflect;
        flashSize = from.flashSize;
        boost = from.boost;
        sunny = from.sunny;
        sunSize = from.sunSize;
        haze = from.haze;
        rain = from.rain;
        puffs = from.puffs;
        hitX = from.hitX;
        hitY = from.hitY;
        hitAge = from.hitAge;
        hitPower = from.hitPower;
    }

    float sunSideY() {
        return groundSide < 0f ? 1f - sunY : sunY;
    }

    int artKey() {
        return style < 0 ? (nightArt ? -2 : -1) : style * 8 + phase;
    }

    Bitmap makeArt() {
        return style < 0 ? split(plainArt, nightArt) : Skies.split(style, phase);
    }

    void placeSun(boolean moon) {
        if (style < 0) {
            sunX = moon ? 0.22f : 0.80f;
            sunY = moon ? 0.13f : 0.15f;
            sunArtX = sunArtY = -9999f;
            disk = 1f;
            return;
        }
        float x = SUN_X[style], y = SUN_Y[style];
        sunX = Math.abs(x - 72f) < 12f ? 0.5f : x > 72f ? 0.76f : 0.24f;
        sunY = y / 256f;
        boolean own = OWN_SUN.charAt(style) == 'Y' || style == 2 || style == 17;
        sunArtX = own ? style == 2 ? 104f : style == 17 ? 104f : x : -9999f;
        sunArtY = own ? style == 2 ? 70f : style == 17 ? 58f : y : -9999f;
        if (style == 2 || style == 17) {
            sunX = 0.76f;
            sunY = sunArtY / 256f;
        }
        disk = SHOWN_DISK.charAt(style) == 'Y' ? 1f : 0f;
    }

    void tone(LightLook look, boolean moon, float night, float strength, boolean snowing, boolean flipped, float[] tint, float[] low, float[] high) {
        this.night = night;
        placeSun(moon);
        if (flipped) sunY = 1f - sunY;
        float dry = 1f - Math.max(storm, 0.75f * wet);
        disk *= strength * (snowing ? 0.25f : 1f) * Math.max(0f, Math.min(1f, dry * 1.4f - 0.3f));
        power = strength * (moon ? 0.80f : 1f) * (0.12f + 0.88f * dry) * (snowing ? 0.6f : 1f);
        boolean near = style >= 0 && sunSideY() > 0.4f;
        float red = moon ? 0.70f : 1f, green = moon ? 0.83f : near ? 0.76f : 0.88f, blue = moon ? 1f : near ? 0.46f : 0.62f;
        if (style == 12) {
            red = 1f;
            green = 0.55f;
            blue = 0.22f;
        } else if (style == 13) {
            green = 0.62f;
            blue = 0.72f;
        }
        float[] shade = tint == null ? PLAIN_TINT : tint;
        warm[0] = red * (0.65f + 0.35f * shade[0]);
        warm[1] = green * (0.65f + 0.35f * shade[1]);
        warm[2] = blue * (0.65f + 0.35f * shade[2]);
        for (int i = 0; i < 3; i++) {
            fog[i] = style >= 0 && low != null ? low[i] : DAY_FOG[i] + (NIGHT_FOG[i] - DAY_FOG[i]) * night;
            top[i] = style >= 0 && high != null ? high[i] : DAY_TOP[i] + (NIGHT_TOP[i] - DAY_TOP[i]) * night;
        }
        look.dress(this);
    }

    static Bitmap split(Bitmap art, boolean night) {
        int wide = art.getWidth(), tall = art.getHeight();
        int[] from = new int[wide * tall];
        art.getPixels(from, 0, wide, 0, 0, wide, tall);
        int sheet = wide * LAYERS;
        int[] to = new int[sheet * tall];
        int sky = from[0];
        int cloud = night ? 0xFF00B3C2 : 0xFFE9FCD9;
        int skyline = tall * 330 / 512, trees = tall * 352 / 512;
        int[] hedge = new int[wide];
        for (int x = 0; x < wide; x++) {
            int bush = tall;
            for (int y = trees; y < tall; y++) {
                int color = from[y * wide + x];
                int red = Color.red(color), green = Color.green(color), blue = Color.blue(color);
                if (night ? green > 140 && blue < 60 && red < 60 : green > 185 && red < 130 && blue < 150 && green - blue > 70) {
                    bush = y;
                    break;
                }
            }
            hedge[x] = bush;
            boolean reached = false;
            int wall = 0;
            for (int y = 0; y < tall; y++) {
                int color = from[y * wide + x] | 0xFF000000;
                to[y * sheet + x] = y < tall * 58 / 100 ? color : sky;
                if (!reached && apart(color, sky) > (night ? 24 : 40) && y > tall * 58 / 100) reached = true;
                if (reached) to[y * sheet + wide * 2 + x] = y < skyline && apart(color, cloud) > 12 && !night ? color : cloud;
                if (y >= bush) {
                    to[y * sheet + wide * 4 + x] = color;
                    if (wall != 0) to[y * sheet + wide * 3 + x] = wall;
                } else if (y >= skyline && reached && (wall != 0 || apart(color, cloud) > (night ? 14 : 10))) {
                    to[y * sheet + wide * 3 + x] = color;
                    wall = color;
                }
            }
        }
        int leaf = night ? 0xFF008A12 : 0xFF46CE5E, dark = night ? 0xFF00700E : 0xFF36B650, middle = BirdArt.mix(leaf, dark, 0.5f);
        int dot = Math.max(1, tall / 256), low = 0;
        for (int x = 0; x < wide; x++) low += Math.min(hedge[x], tall);
        low = (low / wide + tall * 21 / 512) / dot * dot;
        for (int x = 0; x < wide; x++) {
            double turn = Math.PI * (x / dot * dot + dot * 0.5) / wide;
            double puff = Math.abs(Math.sin(turn * 5)) + 0.55 * Math.abs(Math.sin(turn * 8 + 1.1)) + 0.25 * Math.abs(Math.sin(turn * 21));
            double inner = Math.abs(Math.sin(turn * 7 + 0.6)) + 0.4 * Math.abs(Math.sin(turn * 12 + 2.0));
            int top = low - (int) Math.round(puff * tall * 0.0125 / dot) * dot, fold = top + (int) Math.round((0.026 - inner * 0.010) * tall / dot) * dot;
            for (int y = Math.max(0, top); y < tall; y++) to[y * sheet + wide * 5 + x] = y < top + dot ? leaf : y < fold ? middle : dark;
        }
        return Pixels.make(to, sheet, tall);
    }

    private static int apart(int a, int b) {
        return Math.abs(Color.red(a) - Color.red(b)) + Math.abs(Color.green(a) - Color.green(b)) + Math.abs(Color.blue(a) - Color.blue(b));
    }
}

class GameView extends View implements Choreographer.FrameCallback {

    interface NameCallback {
        void named(String name);
    }

    interface BoardHost {
        void boardVisible(boolean open);

        void askName(String current, boolean firstTime, NameCallback callback);

        int namePanelHeight(float unit);

        void placeNamePanel(int left, int top, float unit);

        boolean namePanelShowing();

        void askSetup();

        boolean askUpdate(String version);
    }

    private static final int BOARD_ROWS = 10;
    private static final float BOARD_ROW_HEIGHT = 24f;

    private static final int STATUS_PILL = 0xCC0D1321;
    private static final String BOARD_OFFLINE_NOTE = "No internet connection";
    private static final float BOARD_RETRY_SEC = 5f;

    private static final float STATUS_FADE_IN_SEC = 0.18f;
    private static final float STATUS_HOLD_SEC = 2f;
    private static final float STATUS_FADE_OUT_SEC = 0.4f;
    private static final float RETURN_HOME_HOLD_SEC = 0.3f;
    private static final float BOARD_OPEN_SEC = 0.32f;
    private static final float BOARD_SWITCH_SEC = 0.3f;
    private static final float BOARD_LEAVE_SEC = 0.13f;
    private static final float BOARD_SETTLE_SEC = 1.1f;
    private static final float BOARD_CARD_SEC = 0.24f;
    private static final int[] POD_PLACES = {2, 1, 0};
    private static final int[] POD_KEYS = {1, 0, 2};
    private static final int[] POD_FACE = {0xFFFAD04E, 0xFFDDE3EA, 0xFFE0A46C};
    private static final int[] POD_SHADE = {0xFFE39F1F, 0xFFAEB9C6, 0xFFB97842};
    private static final int[] POD_LIGHT = {0xFFFFF0A8, 0xFFFFFFFF, 0xFFF6CB9E};
    private static final float BOARD_PILL_SEC = 0.36f;
    private static final float BOARD_CLOSE_SEC = 0.18f;
    private static final int BOARD_TAB_IDLE = 0xFFC9C27E;
    private static final int BOARD_DIVIDER = 0x55543847;
    private static final int BOARD_PANEL = 0xFFDED895;
    private static final int BOARD_PANEL_EDGE = 0xFFF8F0B0;
    private static final int BOARD_DARK = 0xFF543847;
    private static final int BOARD_ORANGE = 0xFFFC7858;
    private static final int BOARD_TV = 0xFF4A6CF7;
    private static final int BOARD_TV_SCREEN = 0xFF1B2A6B;
    private static final int BOARD_OWN_ROW = 0x40FC7858;
    private static final int CHAMPION_TEXT = 0xFF8A5A00;
    private static final int CHAMPION_SHINE = 0xFFFFD45C;
    private static final int CHAMPION_GLOW = 0xFFFFC21A;
    private static final float CHAMPION_SHINE_SEC = 3f;
    private static final float CHAMPION_PULSE_SEC = 2f;
    private static final String BOARD_SHOW_ALL_KEY = "boardShowUnverified";
    private static final int BOARD_DIM = 0x99000000;
    private static final int BLUR_DIM = 0x40000000;
    static final int BOARD_MIN_SCORE = 5;
    private static final long BOARD_VERIFY_FRESH_MS = 8000L;
    private static final float BOARD_VERIFY_POLL_SEC = 8f;
    private static final long BOARD_VERIFY_WATCH_MS = 300000L;
    private static final String BOARD_MEMORY_FILE = "board_seen.bin";
    private static final Object BOARD_MEMORY_LOCK = new Object();
    private static final float BOARD_MOTION_DELAY = 0.12f;
    private static final float BOARD_MOTION_START = 0.85f;
    private static final float BOARD_SLIDE_SEC = 0.62f;
    private static final float BOARD_COUNT_DELAY = 0.06f;
    private static final float BOARD_COUNT_MIN_SEC = 0.42f;
    private static final float BOARD_COUNT_MAX_SEC = 1.15f;
    private static final float BOARD_POP_SEC = 0.3f;
    private static final float BOARD_GLOW_FADE_SEC = 0.7f;
    private static final float BOARD_GAIN_SEC = 1.3f;
    private static final float BOARD_ARROW_SEC = 2.2f;
    private static final float BOARD_ENTER_SEC = 0.3f;
    private static final float BOARD_ENTER_STAGGER = 0.035f;
    private static final long BOARD_TICK_MS = 38L;
    private static final int BOARD_GAIN = 0xFF34A853;
    private static final int BOARD_DROP = 0xFFD9534A;
    private static final int BOARD_LIFT_SHADOW = 0x40543847;
    private static final int HAPTIC_TICK = 0;
    private static final int HAPTIC_LAND = 1;
    private static final int HAPTIC_RISE = 2;
    private static BoardMemory boardMemory;

    private static final String TAG = "GameView";

    public static final String PREF_LIGHTNING_SCORES = "pref_lightning_scores";
    public static final String PREF_MEGA_STRIKE_SCORE = "pref_mega_strike_score";
    private static final String PREF_HIGH_SCORE = "highScore";
    private static final String DEFAULT_LIGHTNING_SCORES = "11,34,79,210";
    private static final int DEFAULT_MEGA_STRIKE_SCORE = 350;

    private static final float TARGET_FPS = 120.0f;
    private static final float MAX_FRAME_DELTA_SEC = 1.0f / 30.0f;

    private static final float GRAVITY_PER_FRAME = 0.10f;
    private static final float FLAP_VELOCITY_PER_FRAME = -3.2f;
    private static final float PIPE_SPEED_PER_FRAME = 1.1f;
    private static final float ROTATION_DELAY_VELOCITY_PER_FRAME = 2.7f;
    private static final float JETPACK_THRUST_FACTOR = 1.3f;
    private static final float ROTATION_UP_SPEED_PER_SEC = 6.0f * TARGET_FPS;
    private static final float ROTATION_DOWN_SPEED_PER_SEC = 2.5f * TARGET_FPS;
    private static final float DEATH_ROTATION_SPEED_PER_SEC = 2.8f * TARGET_FPS;
    private static final float BIRD_HITBOX_PADDING_X = 0.10f;
    private static final float BIRD_HITBOX_PADDING_Y = 0.10f;
    private static final float BIRD_BOB_AMPLITUDE = 6f;
    private static final double BIRD_BOB_SPEED = 5.0;
    private static final float CEILING_OVERSHOOT = 0.8f;

    private static final float PIPE_GAP_BIRD_HEIGHT_MULTIPLIER = 2.2f;
    private static final int UNSCALED_BIRD_HEIGHT_FOR_GAP = 48;
    private static final float PIPE_SPACING_FACTOR = 0.68f;
    private static final float PIPE_SPAWN_DELAY_SECONDS = 1.5f;
    private static final float FIRST_PIPE_REFERENCE_DISTANCE = 2f / 3f;
    private static final int MIN_PIPE_COUNT = 5;
    private static final int MAX_PIPE_COUNT = 64;
    private static final float PIPE_MOVE_RANGE_PERCENT = 0.08f;
    private static final float PIPE_MOVE_SPEED_TIER_1 = 0.03f;
    private static final float PIPE_MOVE_SPEED_TIER_2 = 0.06f;
    private static final float PIPE_MOVE_RAMP_PER_FRAME = 0.15f;
    private static final float PIPE_MOVE_DURATION_SEC = 30f;
    private static final float PIPE_STOP_DECAY_PER_FRAME = 0.9f;
    private static final float PIPE_WAVE_LENGTH = 500f;

    private static final float UI_MARGIN_HORIZONTAL_PERCENT = 0.025f;
    private static final float HOME_BUTTON_GAP_PERCENT = 0.05f;
    private static final float SETTINGS_BUTTON_SCALE_MULTIPLIER = 0.75f;
    private static final float SCORE_PANEL_NUMBER_SCALE_MULTIPLIER = 0.6f;
    private static final int SCORE_DIGIT_OVERLAP = 4;
    private static final int PANEL_DIGIT_GAP = 2;
    private static final int[][] ATLAS_PANEL_DIGITS = {
            {274, 612, 14, 20}, {278, 954, 10, 20}, {274, 978, 14, 20}, {262, 1002, 14, 20}, {1004, 0, 14, 20},
            {1004, 24, 14, 20}, {1010, 52, 14, 20}, {1010, 84, 14, 20}, {586, 484, 14, 20}, {622, 412, 14, 20}};
    private static final int[] ATLAS_TUTORIAL = {584, 182, 114, 98};
    private static final float TUTORIAL_ABOVE_BIRD = 22f;
    private static final float READY_FADE_SEC = 0.25f;
    private static final float READY_SPACE_ABOVE = 0.58f;
    private static final int SCORE_PANEL_CURRENT_SCORE_Y_OFFSET = 55;
    private static final int SCORE_PANEL_HIGH_SCORE_Y_OFFSET = 98;
    private static final int SCORE_PANEL_MEDAL_X_OFFSET = 32;
    private static final int SCORE_PANEL_MEDAL_Y_OFFSET = 43;
    private static final int SCORE_PANEL_NEW_X_OFFSET = 142;
    private static final int SCORE_PANEL_NEW_Y_OFFSET = 60;
    private static final int MENU_TITLE_Y = 150;
    private static final int MENU_BIRD_Y = 228;
    private static final int MENU_RATE_Y = 270;
    private static final int MENU_BUTTONS_Y = 340;
    private static final int ATLAS_RATE_X = 924, ATLAS_RATE_Y = 0, ATLAS_RATE_WIDTH = 74, ATLAS_RATE_HEIGHT = 48;
    private static final int ATLAS_RESUME_X = 668, ATLAS_RESUME_Y = 284, ATLAS_RESUME_WIDTH = 26, ATLAS_RESUME_HEIGHT = 28;
    private static final float RESUME_BUTTON_SHARE = 0.13f;
    private static final float PAUSE_FADE_SEC = 0.16f;
    private static final int PAUSE_DIM_ALPHA = 120;
    private static final int ATLAS_NEW_X = 224, ATLAS_NEW_Y = 1002, ATLAS_NEW_WIDTH = 32, ATLAS_NEW_HEIGHT = 14;
    private static final String RATE_URL = "https://github.com/FlappyRecreator/FlappyB64bitAndroid";
    private static final String RATE_MESSAGE = "No browser found to open the project page.";
    private static final int FPS_COLOR_GOOD = 0xFF5BE35B;
    private static final int FPS_COLOR_OK = 0xFFFFD23F;
    private static final int FPS_COLOR_BAD = 0xFFFF5A4F;
    private static final float FPS_GOOD_SHARE = 0.9f;
    private static final float FPS_OK_SHARE = 0.6f;
    private static final float FALLBACK_REFRESH_RATE = 60f;
    private static final float CURSOR_HIDE_DELAY_SEC = 1.2f;
    private static final float PLATINUM_OFFSET_X = -1.0f;
    private static final float PLATINUM_OFFSET_Y = 1.0f;
    private static final float GOLD_OFFSET_X = -1.0f;
    private static final float GOLD_OFFSET_Y = 1.0f;
    private static final int MIN_PLAYABLE_HEIGHT_PX = 48;

    private static final float BUTTON_PRESS_SPEED = 25f;
    private static final float SETTINGS_PRESSED_SCALE = 0.86f;
    private static final float SETTINGS_PRESS_TURN = 60f;
    private static final long SETTINGS_OPEN_DELAY_MS = 140L;
    private static final float TRANSITION_FADE_SPEED_PER_SEC = 800.0f;
    private static final float FLASH_DECAY_PER_SEC = 1500f;
    private static final int[] CRASH_FLASH_COLORS = {Color.WHITE, 0xFFFF3B30, 0xFFFFD23F, Color.BLACK};
    private static final long FRAME_LIMIT_RESET_NANOS = 250_000_000L;
    private static final int MAX_FIXED_STEPS = 8;
    private static final float STEP_SNAP = 0.03f;
    private static final float STEP_EPSILON = 0.00002f;
    private static final float PIXEL_STEP_EPSILON = 0.001f;
    private static final float CLASSIC_TILT_KICK_PER_SEC = -600f;
    private static final float CLASSIC_TILT_PULL_PER_SEC2 = 1440f;
    private static final float ORIGINAL_STEP_SEC = 1f / 60f;
    private static final float SQUARE_HITBOX_SIZE = 20f;
    private static final float FPS_REFRESH_SEC = 0.5f;
    private static final long LIGHT_WAIT_MS = 1500L;
    private static final float FPS_DIGIT_SCALE = 0.8f;
    private static final int MIN_DAY_NIGHT_SEC = 5;
    private static final float FLAP_ANIMATION_TIMEOUT_SEC = 0.480f;
    private static final float WING_FRAME_SEC_PLAYING = 0.075f;
    private static final float WING_FRAME_SEC_IDLE = 0.150f;
    private static final float PANEL_SLIDE_DELAY_SEC = 0.100f;
    private static final float GAME_OVER_MAX_FALL_SEC = 4.0f;
    private static final float PANEL_SLIDE_EASING_BASE = 0.95f;
    private static final float GAMEOVER_ICON_SLIDE_DELAY_SEC = 0.025f;
    private static final float SCORE_TICK_SEC_FAST = 0.008f;
    private static final float SCORE_TICK_SEC_SLOW = 0.045f;
    private static final float SPARKLE_DURATION = 0.6f;
    private static final float SPARKLE_INTERVAL = 2.0f;

    private static final int MEDAL_NONE = -1;
    private static final int MEDAL_PLATINUM = 0;
    private static final int MEDAL_GOLD = 1;
    private static final int MEDAL_SILVER = 2;
    private static final int MEDAL_BRONZE = 3;

    private static final int WEATHER_RAIN = 1;
    private static final int WEATHER_STORM = 2;
    private static final int WEATHER_SNOW = 3;
    private static final int APOCALYPSE_SCORE = 600;
    private static final float REFERENCE_SCALE = 4.5f;
    private static final float SMOKE_PER_SEC = 0.50f * TARGET_FPS;
    private static final float BURNT_SPARKS_PER_SEC = 0.40f * TARGET_FPS;
    private static final float APOCALYPSE_SPARKS_PER_SEC = 0.30f * TARGET_FPS;
    private static final float LIGHTNING_PER_SEC = TARGET_FPS / 300f;
    private static final float LIGHTNING_PER_SEC_APOCALYPSE = TARGET_FPS / 100f;
    private static final int MAX_TRAIL_PARTICLES = 15;
    private static final int MAX_SMOKE_PARTICLES = 160;
    private static final int MAX_SPARK_PARTICLES = 192;
    private static final int MAX_ELECTRICITY_SEGMENTS = 96;
    private static final int HUE_FILTER_STEPS = 120;
    private static final int MAX_EXTRA_LIVES = 9;
    private static final float INVULNERABLE_SEC = 2.0f;
    private static final float LIFE_ICON_SCALE = 0.6f;
    private static final float PAUSE_BUTTON_SIZE = 22f;
    private static final float PILOT_STEP_SEC = 1.0f / 60.0f;
    private static final int PILOT_STEPS = 96;
    private static final float PILOT_CRASH_COST = 1000f;
    private static final float PILOT_FLAP_COOLDOWN_SEC = 0.12f;
    private static final float PILOT_MARGIN = 0.1f;
    private static final float PILOT_MARGIN_FIXED_STEP = 0.04f;
    private static final int[] PILOT_WAITS = {0, 3, 6, 9, 12, 16, 20, 25, 30, 38, 45};
    private static final float MOTION_BLUR_SHUTTER_SEC = 1.0f / 48.0f;
    private static final float MOTION_BLUR_MAX_STRENGTH = 10.0f;
    private static final float MOTION_BLUR_MAX_LENGTH = 48.0f;
    private static final float MOTION_BLUR_MAX_ROTATION = 60.0f;
    private static final float MOTION_BLUR_SAMPLE_SPACING = 1.0f;
    private static final int MOTION_BLUR_MAX_SAMPLES = 12;

    private enum GameState { HOME, TRANSITION_TO_WAITING, WAITING, PLAYING, GAME_OVER, PANEL_SLIDING }

    private Choreographer choreographer;
    private GameState gameState = GameState.HOME;
    private boolean hostResumed = false;
    private boolean isRunning = false;
    private boolean isReady = false;
    private long lastFrameTimeNanos = 0;
    private double clock = 0;

    private int screenWidth, screenHeight;
    private int laidOutWidth, laidOutHeight;
    private int windowInsetTop, windowInsetBottom, windowInsetLeft, windowInsetRight;
    private int systemBarTop, systemBarBottom, safeInsetLeft, safeInsetRight;
    private float scale;
    private float fxScale = 1.0f;
    private static final float TV_PANEL_SCALE = 1.28f;
    private static final float TV_HOME_SCALE = 1.32f;
    private static final float CORNER_ICON_DP = 30f;
    private float uiScaleCorrection = 1.0f;
    private float uiMargin, cornerMargin, homeButtonGap, uiAvailableWidth;
    private float pressOffsetY = 0;
    private int groundHeight;
    private float bitmapScale = -1f;
    private int bitmapScreenHeight = -1;

    private Paint pixelPaint, birdPaint, smoothPaint, trailPaint, smokePaint, sparkPaint;
    private Paint nightBgPaint, goldenPipePaint, electricityPipePaint, electricityGlowPaint;
    private Paint transitionPaint, flashPaint, darkenPaint;
    private Paint hudPlatePaint, hudIconPaint, hitboxPaint;
    private final Path hudIconPath = new Path();
    private final RectF hudRect = new RectF();
    private Shader goldenPipeShader;
    private ColorFilter burntColorFilter;
    private final ColorFilter[] pipeColorFilters = new ColorFilter[PIPE_COLOR_COUNT];
    private final ColorFilter[] hueFilters = new ColorFilter[HUE_FILTER_STEPS];
    private final ColorMatrix colorMatrix = new ColorMatrix();
    private final Matrix birdMatrix = new Matrix();
    private final Matrix gradientMatrix = new Matrix();
    private final RectF groundDestRect = new RectF();
    private final RectF playButtonDestRect = new RectF();
    private final RectF scoreButtonDestRect = new RectF();
    private final RectF gameOverDestRect = new RectF();
    private final RectF panelDestRect = new RectF();
    private final RectF medalDestRect = new RectF();
    private final RectF restartBtnDestRect = new RectF();
    private final RectF scoreDigitDestRect = new RectF();
    private final RectF centeredBitmapDestRect = new RectF();
    private final RectF settingsButtonDestRect = new RectF();
    private final RectF pipeDestRect = new RectF();
    private final RectF sparkleDest = new RectF();
    private final RectF smokeDestRect = new RectF();
    private final Rect buttonSrcRect = new Rect();
    private final Rect pipeEdgeSrcRect = new Rect();
    private final float[] electricityPoints = new float[MAX_ELECTRICITY_SEGMENTS * 4];
    private final int[] digitBuffer = new int[10];

    private Bitmap unscaledBgDay, unscaledBgNight, unscaledLand;
    private Bitmap unscaledPipeGreen, unscaledPipeDown;
    private final Bitmap[][] unscaledAllBirdBitmaps = new Bitmap[3][3];
    private Bitmap unscaledTextReady, unscaledTextGameOver, unscaledScorePanel, unscaledButtonPlay;
    private Bitmap unscaledButtonScore, unscaledTitle, unscaledCopyright, unscaledButtonSettings;
    private Bitmap unscaledButtonRate, unscaledNewLabel, unscaledButtonResume;
    private final Bitmap[] unscaledMedalsBitmaps = new Bitmap[4];
    private final Bitmap[] unscaledNumberBitmaps = new Bitmap[10];

    private Bitmap bgDayBitmap, bgNightBitmap, groundBitmap;
    private Bitmap pipeUpBitmap, pipeDownBitmap;
    private final Bitmap[][] scaledAllBirdBitmaps = new Bitmap[3][3];
    private final Bitmap[] birdBitmaps = new Bitmap[3];
    private Bitmap getReadyBitmap, gameOverBitmap, scorePanelBitmap, playButtonBitmap;
    private Bitmap scoreButtonBitmap, titleBitmap, copyrightBitmap, settingsButtonBitmap;
    private Bitmap rateButtonBitmap, newLabelBitmap;
    private final Bitmap[] medalBitmaps = new Bitmap[4];
    private final Bitmap[] numberBitmaps = new Bitmap[10];
    private final Bitmap[] smallNumberBitmaps = new Bitmap[10];
    private final Bitmap[] panelNumberBitmaps = new Bitmap[10];
    private final Bitmap[] unscaledPanelNumbers = new Bitmap[10];
    private Bitmap unscaledTutorial, tutorialBitmap;
    private final Paint readyPaint = newPixelPaint();
    private final RectF readyDestRect = new RectF();
    private Bitmap sparkleBitmap, smokeBitmap;

    private int birdFrame = 0;
    private int currentBirdColor;
    private float birdX, birdY, birdVelocityY, birdRotation;
    private float baseBirdX;
    private float gameplayBirdX;
    private double lastFlapTime = -1000;
    private final Rect birdRect = new Rect();
    private boolean isScreenPressed = false;
    private float drunkModePhase = 0f;

    private final List<Pipe> pipes = new ArrayList<>();
    private int pipeSpacing, pipeGap;
    private float groundX = 0, backgroundX = 0;
    private boolean nightBackground = false;
    private float dayNightCycleProgress = 0f;
    private float speedVariation = 1.0f;

    private float baseGravityPerSec, baseFlapVelocityPerSec, basePipeSpeedPerSec;
    private float baseRotationDelayThresholdPerSec, jetpackThrustPerSec;
    private float gravityPerSec, flapVelocityPerSec, pipeSpeedPerSec, rotationDelayThresholdPerSec;

    private boolean hasTier1Triggered = false, hasTier2Triggered = false;
    private boolean pipesAreMoving = false;
    private boolean pipesAreStopping = false;
    private float pipeAnimationCounter = 0f;
    private float pipeAnimationSpeed = PIPE_MOVE_SPEED_TIER_1;
    private float maxPipeMoveRange = 0f;
    private float currentPipeMoveRange = 0f;
    private double pipeMoveStartTime = -1;

    private int score = 0, highScore = 0;
    private int displayedScore = 0;
    private double lastScoreTickTime = -1;
    private int currentMedal = MEDAL_NONE;
    private int lastStormCheckedScore = -1;

    private float gameOverElementsY;
    private int gameOverElementsTargetY;
    private double gameOverTime = 0;
    private double birdHitGroundTime = -1;
    private double panelFinishedSlidingTime = -1;
    private float gameOverSettingsAnimProgress = 0f;
    private boolean isGameOverIconAnimationDone = false;
    private float sparkleTimer = 0f;
    private float sparkleXOffset = 0f;
    private float sparkleYOffset = 0f;
    private float sparkleScaleCurrent = 0f;
    private boolean isSparkleAnimating = false;

    private final Rect playButtonRect = new Rect();
    private final Rect scoreButtonRect = new Rect();
    private final Rect settingsButtonRect = new Rect();
    private final Rect rateButtonRect = new Rect();
    private final Rect updateButtonRect = new Rect();
    private float updateBtnProgress, updateBtnTarget;
    private boolean appOutdated, configAsked, updateAsked;
    private String updateName;
    private final boolean bigDisplay;
    private final float density;
    private String updateLabel;
    private float updateAge;
    private boolean coinTabsRestored;
    private final Rect[] menuTargets = new Rect[8];
    private final RectF menuRing = new RectF();
    private Rect menuFocus, boardFocus;
    private boolean menuKeys;
    private float menuRingAlpha, menuNudge, menuPop;
    private int menuNudgeX, menuNudgeY;
    private final RectF rateButtonDestRect = new RectF();
    private final RectF newLabelDestRect = new RectF();
    private final RectF resumeDestRect = new RectF();
    private float pauseFade = 0f;
    private float rateBtnProgress = 0, rateBtnTarget = 0;
    private boolean isNewBest = false;
    private int previousBest = 0;
    private boolean settingClassicMenuEnabled;
    private final Rect pauseButtonRect = new Rect();
    private Rect pressedButtonRect = null;
    private float playBtnProgress = 0, playBtnTarget = 0;
    private float scoreBtnProgress = 0, scoreBtnTarget = 0;
    private float settingsBtnProgress = 0, settingsBtnTarget = 0;
    private float okBtnProgress = 0, okBtnTarget = 0;
    private float gameOverSettingsBtnProgress = 0, gameOverSettingsBtnTarget = 0;

    private float transitionAlpha = 0;
    private boolean isFadingOut = false;
    private boolean isRestarting = false;
    private float flashAlpha = 0;
    private int flashColor = Color.WHITE;
    private float flashPeak = 0f, flashElapsed = 0f, flashLengthSec = 1f;
    private boolean flashSharp = false;
    private float birdTiltVelocity = 0f;
    private Paint fpsPaint;
    private ColorFilter fpsGoodFilter, fpsOkFilter, fpsBadFilter;
    private int fpsColor = FPS_COLOR_GOOD;
    private boolean settingKeyboardEnabled, settingRightClickPauses, settingHideCursor;
    private int keyFlap, keyFlapAlt, keyPause, keyPlay, keySettings;
    private boolean touchHeld, flapKeyHeld, flapAltKeyHeld, padKeyHeld, secondaryClickHeld;
    private int keyButtonCode = KeyEvent.KEYCODE_UNKNOWN;
    private boolean hasMouse;
    private float hoverX = -1f, hoverY = -1f, cursorIdleSec = 0f;
    private int cursorType = Integer.MIN_VALUE;
    private int shownFps = 0;
    private float stepAccumulator = 0f;
    private float shakeTimer = 0f;
    private float currentShakeMagnitude = 0f;
    private float rainbowHue = 0f;
    private float goldenShineOffset = 0f;
    private float goldenShinePeriod = 200f;

    private final PorterDuffXfermode additiveXfermode = new PorterDuffXfermode(PorterDuff.Mode.ADD);
    private float backgroundBlurLength = 0f, groundBlurLength = 0f, pipeBlurLength = 0f;
    private float birdBlurX = 0f, birdBlurY = 0f, birdBlurRotation = 0f;

    private float timeDilation = 1.0f;
    private float cameraZoom = 1.0f;
    private float cinematicTimer = 0f;
    private int cinematicPhase = 0;
    private boolean isMegaStrike = false;
    private boolean hasTriggeredMegaStrike = false;
    private boolean isBirdBurnt = false;

    private int livesLeft = 0;
    private double roundStartClock;
    private int currentFairMode, roundFairMode;
    private String fairBlocker;
    private int scoreKey, scoreCheck;
    private boolean roundTampered;
    private final int sealKey = (int) (System.nanoTime() * 0x9E3779B1L) | 1;
    private int settingsSeal, tuningSeal, roundPipes, pipesCheck;
    static final int REPLAY_FORMAT = 1;
    static final int REPLAY_RULES = 3;
    static final int REPLAY_RULES_OLDEST = 3;
    static final int REPLAY_MARK = 0x80000000;
    static final int MARK_PLAY = 1;
    static final int MARK_PAUSE = 2;
    static final int MARK_RESUME = 3;
    static final int MARK_END = 4;
    static final float HEARTBEAT_SEC = 3f;
    static final int REPLAY_FLAP = 0xFFFFFFFF;
    static final int REPLAY_MAX_EVENTS = 4000000;
    static final int MARK_HOLD_ON = 5;
    static final int MARK_HOLD_OFF = 6;
    static final int MARK_START = 7;
    static final int FILM_FORMAT = 1;
    static final String FILM_DIR = "replays";
    static final String FILM_SUFFIX = ".fbr";
    static final String FILM_PREFIX = "film_";
    static final String BEST_PREFIX = "best_";
    static final String FILM_PREFS = "FlappyReplayPlayback";
    static final float FILM_LEAD_SEC = 0.6f;
    static final float FILM_TAIL_MAX_SEC = 8f;
    static final float FILM_TAIL_STEP_SEC = 1f / 120f;
    static final float FILM_AFTER_PANEL_SEC = 1.6f;
    private static ExecutorService filmSaver;
    private final Pipe.Kit pipeKit = new Pipe.Kit();
    private final Random seedSource = new Random();
    private long replaySeed;
    private boolean replayLive;
    private byte[] replayHeader;
    private int[] replayEvents;
    private int replayCount, replayLastBits;
    private Map<String, Object> replayPrefs;
    private MessageDigest replayDigest;
    private final byte[] replayChain = new byte[32];
    private int replayHashed, replayMarks;
    private float heartbeatTimer;
    private float boardShine;
    private final Path medalPath = new Path();
    private final Matrix championMatrix = new Matrix();
    private LinearGradient championShine;
    private double roundActiveSeconds;
    private long roundRealStart, roundUptimeStart, roundPausedMs, pausedSince = -1L;
    private boolean settingBoardAutoPost = true;
    private boolean settingDailyChallenges = true;
    private boolean settingShowCoins = true;
    private boolean settingBoardStyles = true;
    private int challengeTwist = -1;
    private long challengeTwistDay = -1L;
    private boolean roundChallenge;
    private Leaderboard.Wallet wallet;
    private boolean walletLoading, walletOffline, walletTried;
    private int pendingMask;
    private long pendingSince, pendingServerTime;
    private float walletPollSec;
    private final Map<String, Integer> orders = new LinkedHashMap<>();
    private String orderQueued;
    private boolean ordersRead, orderBusy, styleBusy, styleAgain, styleDirty;
    private int orderTries, serverBalance, walletMark, menuPointer = -1;
    private float orderWait;
    private long orderSince;
    private String toastTitle, toastText;
    private float toastAge = 99f;
    private boolean toastCoin;
    private final java.util.ArrayDeque<String[]> toastQueue = new java.util.ArrayDeque<>();
    private boolean coinOpen, coinClosing;
    private float coinAnim, coinTime, coinAlpha = 1f;
    private int coinTab, coinKind;
    private final RectF coinPanel = new RectF();
    private int coinShape;
    private boolean purseSpin;
    private float coinPurseX, coinPurseY;
    private int coinFocusAction, coinFocusArg = -1;
    private boolean coinKeyFocus, coinPressOutside;
    private final Stall stall = new Stall();
    private final List<float[]> coinHits = new ArrayList<>();
    private int coinHitCount;
    private int coinPressAction, coinPressArg = -1;
    private boolean coinGhost;
    private final RectF coinRect = new RectF();
    private float coinSwitchAge = 99f, coinOpenAge = 99f, coinPill;
    private int coinSwitchFrom;
    private final float[] coinBars = new float[Challenges.TIERS];
    private final float[] coinBarTargets = new float[Challenges.TIERS];
    private final float[] coinDonePop = {99f, 99f, 99f, 99f};
    private int coinDoneSeen;
    private float coinShown = -1f, coinBump = 99f;
    private boolean coinCacheLoaded;
    private long coinSeenDayCache = Long.MIN_VALUE, coinDoneDayCache = Long.MIN_VALUE;
    private int coinBalanceCache, coinDoneCache;
    private float twistCheckSec;
    private Leaderboard.Entry coinSample;
    private String coinNote = "";
    private float coinNoteAge = 99f;
    private final Rect coinButtonRect = new Rect();
    private float coinBtnProgress, coinBtnTarget;
    private final Rect twistChipRect = new Rect();
    private Paint lookPaint;
    private final Matrix lookMatrix = new Matrix();
    private final Shader[] lookShaders = new Shader[Shop.ITEMS.length];
    private final String[] coinBlocked = new String[Challenges.TIERS];
    private float coinBlockedAge = 99f;
    private long coinBlockedDay = -1L;
    private int coinLabelValue = Integer.MIN_VALUE;
    private String coinLabel = "";
    private boolean settingBoardShowStatus = true, settingBoardOpenOnBest;
    private int settingBoardTab;
    private int settingBoardSize = 10;
    private String boardStatusText;
    private String boardStatusSeen;
    private float boardStatusAge, boardStatusAlpha;
    private boolean returningHome;
    private boolean motionValid;
    private GameState motionState;
    private float pastBirdX, pastBirdY, pastGroundX, pastBackgroundX;
    private float keptBirdX, keptBirdY, keptGroundX, keptBackgroundX;
    private float pastBirdRotation, keptBirdRotation, keptPathClock, keptPathDistance;
    private float returnHoldSec;
    private final RectF boardStatusPill = new RectF();
    private Paint boardStatusPaint;
    private boolean nameOverlayOpen;
    private int imeInset;
    private float keyboardCut;
    private final float[] nameSpring = new float[2];
    private final float[] keyboardSpring = new float[2];
    private final float[] hideSpring = new float[2];
    private final float[] dimSpring = new float[2];
    private boolean boardWide, boardRefreshPending, boardOffline;
    private float boardRetrySec;
    private float boardUnit = 1f, boardRowUnit = 1f, boardViewAge = 99f, boardCardAge = 99f;
    private final RectF boardPod = new RectF();
    private final RectF boardList = new RectF();
    private final RectF boardYou = new RectF();
    private final RectF boardButtons = new RectF();
    private final RectF[] boardPodSpots = {new RectF(), new RectF(), new RectF()};
    private final RectF boardCursorBox = new RectF();
    private final Flick boardFlick = new Flick();
    private Leaderboard.Entry boardCard;
    private boolean boardCardClosing, boardPressOutside, boardCaught;
    private int boardCardPlace, boardCursor = -1, plainBird = -1;
    private final String[] boardCardLines = new String[4];
    private String boardGoalText = "";
    private float boardGoalShare = -1f, boardCursorAt;
    private Leaderboard.Entry boardGoalMine;
    private List<Leaderboard.Entry> boardGoalList;
    private int boardGoalRank = -1;
    private float settingsScale = 1f, settingsScaleVelocity, settingsSpin, settingsSpinTarget;
    private boolean settingsOpening;
    private Paint spinPaint;
    private boolean boardOpen, boardClosing, boardLoading;
    private int boardLoadingMask;
    private int boardStaleMask = 0xF;
    private int boardSizeLoaded = -1;
    private String boardUidLoaded = "";
    private int boardDataVersion;
    private float boardAnim, boardAlpha = 1f;
    private int boardTab;
    private float boardSwitchAge = 99f;
    private int boardSwitchFromTab;
    private boolean boardSwitchFromAll;
    private float boardSwitchScroll;
    private int boardSwitchDir;
    private boolean boardGreeted;
    private float boardPillFrom = -1f;
    private float boardPillTo;
    private String boardNote = "";
    private Leaderboard.Board boardData = new Leaderboard.Board();
    private final RectF boardPanel = new RectF();
    private final RectF boardShape = new RectF();
    private final Rect boardRowsRect = new Rect();
    private final Rect boardYouRect = new Rect();
    private float boardScroll, boardScrollMax, boardFling, boardRowStep = 1f;
    private float boardScrollTarget = Float.NaN;
    private boolean boardDragArmed, boardDragging;
    private float boardDragStartX, boardDragStartY, boardDragLastY;
    private List<Leaderboard.Entry> boardIndexed;
    private final BoardMotion[] boardMotions = new BoardMotion[4];
    private long boardVerifyUntil, boardVerifySince;
    private boolean boardVerifyArmed;
    private float boardVerifyPoll;
    private boolean boardMemoryDirty;
    private int boardHapticMode = -1;
    private boolean boardHapticRise;
    private VibrationEffect[] boardHapticEffects;
    private long boardTickAt;
    private int boardRowShown = -1;
    private int boardRowArrow;
    private int boardRowGain;
    private float boardRowGlow, boardRowPop, boardRowLift, boardRowArrowAlpha, boardRowHot;
    private float boardRowGainAge = -1f;
    private int boardMineIndex = -1;
    private final Rect boardCloseRect = new Rect();
    private final Rect boardJoinRect = new Rect();
    private final Rect boardTabAllRect = new Rect();
    private final Rect boardToggleRect = new Rect();
    private boolean boardShowAll;
    private final Rect boardTabWeekRect = new Rect();
    private Rect boardPressed;
    private Paint boardPaint, boardTextPaint;
    private BoardHost boardHost;
    private boolean settingGodFallEnabled;
    private float settingGodFallSeconds;
    private float offScreenSeconds;
    private String roundEndCause = "";
    private int roundFrames, roundSlowFrames;
    private float roundFrameSeconds, roundWorstFrame, roundSlowFrameLimit;
    private int roundFlaps, roundGoldenPoints, roundLivesUsed;
    private final Set<String> roundAssists = new LinkedHashSet<>();
    private int loggedWidth, loggedHeight;
    private float invulnerableTimer = 0f;
    private boolean isPaused = false;
    private int difficultyScore = -1;
    private float pilotFrameDelta = 1.0f / TARGET_FPS;
    private float burntTimer = 0f;
    private float pipeElectrificationTimer = 0f;

    private final TrailParticle[] birdTrail = new TrailParticle[MAX_TRAIL_PARTICLES];
    private int trailStart = 0, trailCount = 0;
    private final SmokeParticle[] smokeParticles = new SmokeParticle[MAX_SMOKE_PARTICLES];
    private int smokeCount = 0;
    private final SparkParticle[] sparkParticles = new SparkParticle[MAX_SPARK_PARTICLES];
    private int sparkCount = 0;
    private float smokeEmission = 0f, burntSparkEmission = 0f, apocalypseSparkEmission = 0f;
    private final WeatherSystem weatherSystem;

    private SoundPool soundPool;
    private float rainLevel, rainGoal, stormLevel, stormGoal;
    private int weatherPlace = -1;
    private int soundWing, soundPoint, soundHit, soundDie, soundSwooshing, soundThunder;
    private ExecutorService soundExecutor;
    private MediaPlayer rainSoundPlayer, stormSoundPlayer;
    private final Vibrator vibrator;
    private final Feel feel;
    private double scoreFeltAt = -1;
    private boolean panelFelt;
    private final Runnable playDieSound = () -> playSound(soundDie);

    private final SharedPreferences prefs;
    private final Random random = new Random();
    private final Random fxRandom = new Random();
    private final Random drawRandom = new Random();
    private WorldLight light;
    private boolean uiLit;
    private Gleam gleam;
    private ColorFilter uiTint, coinTone;
    private int uiTintKey;
    private float lightNight;
    private boolean lightFirst = true;
    private final HashMap<Integer, ColorFilter> uiTints = new HashMap<>();
    private boolean inkLit;
    private float litFade, lookSpeed, slipX, slipY, slipTurn, shownLeadX, shownLeadY, shownLeadTurn;
    private long lightSince, fpsSince;
    private int drawnFrames, fpsLightStart;
    private Shop.Item skyFor;
    private float skyBright = 0.6f;
    private final float[] skyTint = {1f, 1f, 1f};
    private final float[] skyLow = {1f, 1f, 1f}, skyHigh = {1f, 1f, 1f};
    private long lightAt;
    private float lightScroll, lightBackX, lightGround, lightGroundX, lightGaze, lightWet, lightStorm;
    private final LightLook lightLook = new LightLook();
    private long lightHitAt;
    private float lightHitPower;
    final boolean filmMode;
    private final boolean filmSounds;
    private long roundRandomSeed;
    private boolean replayForBoard;
    private boolean filmRecording;
    private boolean recordedHold;
    private byte[] filmExtras;
    private int filmBestBefore;
    private boolean settingReplayEnabled = DEFAULT_REPLAY_ENABLED;
    private int settingReplayKeep = DEFAULT_REPLAY_KEEP;
    private boolean settingReplayBest;
    private Film film;
    private int filmIndex;
    private int filmLastBits;
    private float filmLeadLeft;
    private float filmTail;
    private float filmDieIn = -1f;
    private double filmTime;
    private boolean filmAudible;
    private boolean filmFeel;
    private final FastBytes headerBytes = new FastBytes(4096);
    private final DataOutputStream headerOut = new DataOutputStream(headerBytes);
    private final FastBytes extrasBytes = new FastBytes(16384);
    private final DataOutputStream extrasOut = new DataOutputStream(extrasBytes);
    private Map<String, Object> packedPrefs;
    private byte[] packedPrefsBytes;
    private static final java.util.concurrent.ConcurrentLinkedQueue<int[]> SPARE_EVENTS = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final int SPARE_EVENT_BUFFERS = 2;
    private static final int SPARE_EVENT_MAX = 1 << 20;
    private FilmSink filmSink;

    interface FilmSink {
        void sound(int rawId, double atSec, float volume);

        void loop(int rawId, boolean playing, double atSec, float volume);
    }
    private int settingBirdColor, settingBackground, settingPipeColor, settingGameOverOpacity;
    private int settingPipeMoveTier1, settingPipeMoveTier2, settingScoreMultiplier;
    private int settingWeatherEffect, settingGoldenPipeChance, settingGoldenPipeBonus;
    private float settingGameSpeed, settingGravity, settingJumpStrength, settingPipeGap;
    private float settingBirdHangDelay, settingPipeSpacing, settingBirdHitbox, settingPipeVariation;
    private float settingPipeSpeedVariation, settingBirdSize, settingPipeWidth;
    private float settingBgScrollSpeed, settingGroundScrollSpeed, settingDrunkModeStrength;
    private float settingScreenShakeStrength, settingMotionBlurStrength;
    private boolean settingSoundEnabled, settingNoClipEnabled, settingWingAnimationEnabled;
    private boolean settingMovingPipesEnabled, settingHideSettingsIcon, settingRainbowBirdEnabled;
    private boolean settingShowTapGuide = true, settingShowGetReady = true, settingShowScore = true;
    private boolean settingUpsideDownEnabled, settingReversePipesEnabled, settingHapticFeedbackEnabled;
    private boolean settingBirdTrailEnabled, settingGhostModeEnabled, settingRandomPipeColorsEnabled;
    private boolean settingInfiniteFlapEnabled, settingJetpackModeEnabled, settingDrunkModeEnabled;
    private boolean settingDynamicDayNightEnabled, settingScreenShakeEnabled, settingGoldenPipeEnabled;
    private boolean settingMotionBlurEnabled;
    private boolean settingCrashFlashEnabled, settingFixedStepEnabled, settingCeilingEnabled, settingBirdTiltEnabled;
    private boolean settingStepOriginal;
    private boolean settingOriginalMotion;
    private int settingStepRate = DEFAULT_FIXED_STEP_RATE, settingFrameLimit;
    private float fixedStepSec = 1f / DEFAULT_FIXED_STEP_RATE;
    private long lastVsyncNanos, frameCreditNanos;
    private int settingCrashFlashColor, settingCrashFlashStrength, settingCrashFlashLengthMs;
    private int settingMaxTiltUp, settingMaxTiltDown, settingScorePoint;
    private float settingMaxFallSpeed, settingTiltSpeed;
    private boolean settingPixelStepsEnabled, settingFlapLimitEnabled, settingShowHitboxes, settingShowFps;
    private int settingTiltStyle, settingHitboxShape, settingGapPlacement, settingCrashFlashFade;
    private int settingBirdPosition, settingStartHeight, settingSoundVolume, settingWeatherVolume;
    private int settingDayNightSeconds, settingRampMinGap;
    private float settingCrashGravity, settingWingSpeed, settingRampTopSpeed;
    private boolean settingAutopilotEnabled, settingPauseButtonEnabled, settingAutoPauseEnabled;
    private int settingExtraLives, settingSpeedRampPercent, settingGapShrinkPercent, settingBirdHue;
    private int settingMedalBronze, settingMedalSilver, settingMedalGold, settingMedalPlatinum;
    private final Set<Integer> settingLightningScores = new HashSet<>();
    private int settingMegaStrikeScore = DEFAULT_MEGA_STRIKE_SCORE;

    public GameView(Context context) {
        this(context, null, true);
    }

    GameView(Context context, SharedPreferences playback, boolean withSounds) {
        super(context);
        filmMode = playback != null;
        filmSounds = withSounds;
        bigDisplay = SettingsActivity.bigScreen(context);
        density = Math.max(0.5f, context.getResources().getDisplayMetrics().density);
        prefs = filmMode ? playback : context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        highScore = intPref(prefs.getAll(), PREF_HIGH_SCORE, 0);
        if (!filmMode) adoptOldHighScore(prefs);
        vibrator = filmMode && !withSounds ? null : ContextCompat.getSystemService(context, Vibrator.class);
        feel = new Feel(vibrator, this);
        weatherSystem = new WeatherSystem(fxRandom);

        loadSettings();
        loadBirdLook();
        if (!filmMode) {
            SettingsActivity.ActivityLog.add(context, "GAME", "Game opened on " + SettingsActivity.deviceSummary(context)
                    + " (high score " + highScore + ", best earned by playing " + earnedHighScore(prefs) + ")");
            preloadBoardMemory();
        }
        createPaints();
        createParticlePools();
        extractBitmapsFromAtlas();
        sparkleBitmap = createSparkleBitmap();
        smokeBitmap = createSmokeBitmap();
        if (filmSounds) {
            loadSounds();
        } else if (filmMode) {
            soundWing = 1;
            soundPoint = 2;
            soundHit = 3;
            soundDie = 4;
            soundSwooshing = 5;
            soundThunder = 6;
        }
        if (!filmMode) listenForWindowInsets();
    }

    private Choreographer choreographer() {
        if (choreographer == null) choreographer = Choreographer.getInstance();
        return choreographer;
    }

    private static Paint newPixelPaint() {
        Paint paint = new Paint();
        paint.setFilterBitmap(false);
        paint.setAntiAlias(false);
        return paint;
    }

    private static Paint newOverlayPaint(int color) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setAlpha(0);
        return paint;
    }

    private static Paint newStrokePaint(int color) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setAntiAlias(true);
        return paint;
    }

    private void createPaints() {
        pixelPaint = newPixelPaint();
        birdPaint = newPixelPaint();
        nightBgPaint = newPixelPaint();
        trailPaint = new Paint();

        smoothPaint = new Paint();
        smoothPaint.setFilterBitmap(true);

        smokePaint = new Paint();
        smokePaint.setFilterBitmap(true);
        smokePaint.setAntiAlias(true);

        transitionPaint = newOverlayPaint(Color.BLACK);
        flashPaint = newOverlayPaint(Color.WHITE);
        darkenPaint = newOverlayPaint(Color.BLACK);

        hudPlatePaint = new Paint();
        hudPlatePaint.setColor(Color.BLACK);
        hudIconPaint = new Paint();
        hudIconPaint.setColor(Color.WHITE);
        hudIconPaint.setAntiAlias(true);
        hitboxPaint = newStrokePaint(0xFFFF3B30);
        fpsPaint = new Paint(pixelPaint);
        fpsGoodFilter = new LightingColorFilter(FPS_COLOR_GOOD, 0);
        fpsOkFilter = new LightingColorFilter(FPS_COLOR_OK, 0);
        fpsBadFilter = new LightingColorFilter(FPS_COLOR_BAD, 0);
        fpsPaint.setColorFilter(fpsGoodFilter);

        goldenPipePaint = newPixelPaint();
        goldenPipePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));

        sparkPaint = newStrokePaint(Color.WHITE);
        electricityPipePaint = newStrokePaint(Color.CYAN);
        electricityGlowPaint = newStrokePaint(Color.CYAN);
        electricityGlowPaint.setAlpha(70);

        burntColorFilter = new PorterDuffColorFilter(Color.rgb(40, 40, 40), PorterDuff.Mode.MULTIPLY);
        LightScene.teach(burntColorFilter, new float[] {0.157f, 0f, 0f, 0f, 0f, 0f, 0.157f, 0f, 0f, 0f, 0f, 0f, 0.157f, 0f, 0f, 0f, 0f, 0f, 1f, 0f});
        LightScene.teach(additiveXfermode, 1);
        LightScene.teach(goldenPipePaint.getXfermode(), 2);

        for (int i = 0; i < PIPE_COLOR_COUNT; i++) pipeColorFilters[i] = pipeColorFilter(i);
    }

    private void createParticlePools() {
        for (int i = 0; i < birdTrail.length; i++) birdTrail[i] = new TrailParticle();
        for (int i = 0; i < smokeParticles.length; i++) smokeParticles[i] = new SmokeParticle();
        for (int i = 0; i < sparkParticles.length; i++) sparkParticles[i] = new SparkParticle();
    }

    private Bitmap createSparkleBitmap() {
        int size = 64;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint();
        p.setColor(Color.WHITE);
        p.setAntiAlias(true);
        p.setMaskFilter(new BlurMaskFilter(size / 4f, BlurMaskFilter.Blur.NORMAL));
        c.drawCircle(size / 2f, size / 2f, size / 6f, p);
        p.setMaskFilter(null);
        float cx = size / 2f;
        float cy = size / 2f;
        float halfLen = size / 2.5f;
        float thickness = size / 12f;
        c.drawRect(cx - halfLen, cy - thickness / 2, cx + halfLen, cy + thickness / 2, p);
        c.drawRect(cx - thickness / 2, cy - halfLen, cx + thickness / 2, cy + halfLen, p);
        return bmp;
    }

    private Bitmap createSmokeBitmap() {
        int size = 128;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint();
        p.setShader(new RadialGradient(size / 2f, size / 2f, size / 2f,
                Color.rgb(60, 60, 60), Color.TRANSPARENT, Shader.TileMode.CLAMP));
        c.drawCircle(size / 2f, size / 2f, size / 2f, p);
        return bmp;
    }

    private void listenForWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(this, (v, windowInsets) -> {
            imeInset = Math.max(0, windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom);
            invalidate();
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets safe = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            boolean changed = windowInsetTop != bars.top || windowInsetBottom != bars.bottom
                    || windowInsetLeft != safe.left || windowInsetRight != safe.right || !isReady;
            windowInsetTop = bars.top;
            windowInsetBottom = bars.bottom;
            windowInsetLeft = safe.left;
            windowInsetRight = safe.right;
            if (changed) applyLayout();
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void loadSettings() {
        if (!filmMode) readTwist();
        Map<String, ?> stored = playPrefs();
        int storedBest = Math.max(0, intPref(stored, PREF_HIGH_SCORE, 0));
        if (storedBest != highScore) {
            highScore = storedBest;
            previousBest = storedBest;
            isNewBest = false;
        }
        settingBirdColor = intPref(stored, PREF_BIRD_COLOR, DEFAULT_BIRD_COLOR);
        settingBackground = intPref(stored, PREF_BACKGROUND, DEFAULT_BACKGROUND);
        settingSoundEnabled = flagPref(stored, PREF_SOUND_ENABLED, DEFAULT_SOUND_ENABLED);
        settingWingAnimationEnabled = flagPref(stored, PREF_WING_ANIMATION_ENABLED, DEFAULT_WING_ANIMATION_ENABLED);
        settingPipeColor = intPref(stored, PREF_PIPE_COLOR, DEFAULT_PIPE_COLOR);
        settingHideSettingsIcon = flagPref(stored, PREF_HIDE_SETTINGS_ICON, DEFAULT_HIDE_SETTINGS_ICON);
        settingShowTapGuide = flagPref(stored, PREF_SHOW_TAP_GUIDE, DEFAULT_SHOW_TAP_GUIDE);
        settingShowGetReady = flagPref(stored, PREF_SHOW_GET_READY, DEFAULT_SHOW_GET_READY);
        settingShowScore = flagPref(stored, PREF_SHOW_SCORE, DEFAULT_SHOW_SCORE);
        settingClassicMenuEnabled = flagPref(stored, PREF_CLASSIC_MENU_ENABLED, DEFAULT_CLASSIC_MENU_ENABLED);
        settingKeyboardEnabled = flagPref(stored, PREF_KEYBOARD_ENABLED, DEFAULT_KEYBOARD_ENABLED);
        settingRightClickPauses = flagPref(stored, PREF_RIGHT_CLICK_PAUSES, DEFAULT_RIGHT_CLICK_PAUSES);
        settingHideCursor = flagPref(stored, PREF_HIDE_CURSOR, DEFAULT_HIDE_CURSOR);
        keyFlap = keyPref(stored, PREF_KEY_FLAP, DEFAULT_KEY_FLAP);
        keyFlapAlt = keyPref(stored, PREF_KEY_FLAP_ALT, DEFAULT_KEY_FLAP_ALT);
        keyPause = keyPref(stored, PREF_KEY_PAUSE, DEFAULT_KEY_PAUSE);
        keyPlay = keyPref(stored, PREF_KEY_PLAY, DEFAULT_KEY_PLAY);
        keySettings = keyPref(stored, PREF_KEY_SETTINGS, DEFAULT_KEY_SETTINGS);
        settingGameOverOpacity = intPref(stored, PREF_GAMEOVER_OPACITY, DEFAULT_GAMEOVER_OPACITY);
        settingGameSpeed = floatPref(stored, PREF_GAME_SPEED, DEFAULT_GAME_SPEED);
        settingGravity = floatPref(stored, PREF_GRAVITY, DEFAULT_GRAVITY);
        settingJumpStrength = floatPref(stored, PREF_JUMP_STRENGTH, DEFAULT_JUMP_STRENGTH);
        settingPipeGap = floatPref(stored, PREF_PIPE_GAP, DEFAULT_PIPE_GAP);
        settingBirdHangDelay = floatPref(stored, PREF_BIRD_HANG_DELAY, DEFAULT_BIRD_HANG_DELAY);
        settingPipeSpacing = floatPref(stored, PREF_PIPE_SPACING, DEFAULT_PIPE_SPACING);
        settingBirdHitbox = floatPref(stored, PREF_BIRD_HITBOX, DEFAULT_BIRD_HITBOX);
        settingMovingPipesEnabled = flagPref(stored, PREF_MOVING_PIPES_ENABLED, DEFAULT_MOVING_PIPES_ENABLED);
        settingPipeMoveTier1 = intPref(stored, PREF_PIPE_MOVE_TIER_1_SCORE, DEFAULT_PIPE_MOVE_TIER_1_SCORE);
        settingPipeMoveTier2 = intPref(stored, PREF_PIPE_MOVE_TIER_2_SCORE, DEFAULT_PIPE_MOVE_TIER_2_SCORE);
        settingNoClipEnabled = flagPref(stored, PREF_NO_CLIP_ENABLED, DEFAULT_NO_CLIP_ENABLED);
        settingGodFallEnabled = flagPref(stored, PREF_GOD_FALL_ENABLED, DEFAULT_GOD_FALL_ENABLED);
        settingGodFallSeconds = Math.max(0.1f, Math.min(60f, floatPref(stored, PREF_GOD_FALL_SECONDS, DEFAULT_GOD_FALL_SECONDS)));
        SettingsActivity.ActivityLog.setEnabled(flagPref(stored, PREF_ACTIVITY_LOG_ENABLED, DEFAULT_ACTIVITY_LOG_ENABLED));
        settingRainbowBirdEnabled = flagPref(stored, PREF_RAINBOW_BIRD_ENABLED, DEFAULT_RAINBOW_BIRD_ENABLED);
        settingUpsideDownEnabled = flagPref(stored, PREF_UPSIDE_DOWN_ENABLED, DEFAULT_UPSIDE_DOWN_ENABLED);
        settingReversePipesEnabled = flagPref(stored, PREF_REVERSE_PIPES_ENABLED, DEFAULT_REVERSE_PIPES_ENABLED);
        settingPipeVariation = floatPref(stored, PREF_PIPE_VARIATION, DEFAULT_PIPE_VARIATION);
        settingScoreMultiplier = intPref(stored, PREF_SCORE_MULTIPLIER, DEFAULT_SCORE_MULTIPLIER);
        settingHapticFeedbackEnabled = flagPref(stored, PREF_HAPTIC_FEEDBACK_ENABLED, DEFAULT_HAPTIC_FEEDBACK_ENABLED);
        if (feel != null) feel.load(stored);
        settingBirdTrailEnabled = flagPref(stored, PREF_BIRD_TRAIL_ENABLED, DEFAULT_BIRD_TRAIL_ENABLED);
        settingGhostModeEnabled = flagPref(stored, PREF_GHOST_MODE_ENABLED, DEFAULT_GHOST_MODE_ENABLED);
        settingPipeSpeedVariation = floatPref(stored, PREF_PIPE_SPEED_VARIATION, DEFAULT_PIPE_SPEED_VARIATION);
        settingBirdSize = floatPref(stored, PREF_BIRD_SIZE, DEFAULT_BIRD_SIZE);
        settingPipeWidth = floatPref(stored, PREF_PIPE_WIDTH, DEFAULT_PIPE_WIDTH);
        settingBgScrollSpeed = floatPref(stored, PREF_BG_SCROLL_SPEED, DEFAULT_BG_SCROLL_SPEED);
        settingGroundScrollSpeed = floatPref(stored, PREF_GROUND_SCROLL_SPEED, DEFAULT_GROUND_SCROLL_SPEED);
        settingRandomPipeColorsEnabled = flagPref(stored, PREF_RANDOM_PIPE_COLORS_ENABLED, DEFAULT_RANDOM_PIPE_COLORS_ENABLED);
        settingInfiniteFlapEnabled = flagPref(stored, PREF_INFINITE_FLAP_ENABLED, DEFAULT_INFINITE_FLAP_ENABLED);
        settingJetpackModeEnabled = flagPref(stored, PREF_JETPACK_MODE_ENABLED, DEFAULT_JETPACK_MODE_ENABLED);
        settingDrunkModeEnabled = flagPref(stored, PREF_DRUNK_MODE_ENABLED, DEFAULT_DRUNK_MODE_ENABLED);
        settingDrunkModeStrength = floatPref(stored, PREF_DRUNK_MODE_STRENGTH, DEFAULT_DRUNK_MODE_STRENGTH);
        settingWeatherEffect = intPref(stored, PREF_WEATHER_EFFECT, DEFAULT_WEATHER_EFFECT);
        settingDynamicDayNightEnabled = flagPref(stored, PREF_DYNAMIC_DAY_NIGHT_ENABLED, DEFAULT_DYNAMIC_DAY_NIGHT_ENABLED);
        settingScreenShakeEnabled = flagPref(stored, PREF_SCREEN_SHAKE_ENABLED, DEFAULT_SCREEN_SHAKE_ENABLED);
        settingScreenShakeStrength = floatPref(stored, PREF_SCREEN_SHAKE_STRENGTH, DEFAULT_SCREEN_SHAKE_STRENGTH);
        settingGoldenPipeEnabled = flagPref(stored, PREF_GOLDEN_PIPE_ENABLED, DEFAULT_GOLDEN_PIPE_ENABLED);
        settingGoldenPipeChance = intPref(stored, PREF_GOLDEN_PIPE_CHANCE, DEFAULT_GOLDEN_PIPE_CHANCE);
        settingGoldenPipeBonus = intPref(stored, PREF_GOLDEN_PIPE_BONUS, DEFAULT_GOLDEN_PIPE_BONUS);
        settingMegaStrikeScore = intPref(stored, PREF_MEGA_STRIKE_SCORE, DEFAULT_MEGA_STRIKE_SCORE);
        settingExtraLives = intPref(stored, PREF_EXTRA_LIVES, DEFAULT_EXTRA_LIVES);
        settingAutopilotEnabled = flagPref(stored, PREF_AUTOPILOT_ENABLED, DEFAULT_AUTOPILOT_ENABLED);
        settingPauseButtonEnabled = flagPref(stored, PREF_PAUSE_BUTTON_ENABLED, DEFAULT_PAUSE_BUTTON_ENABLED);
        settingAutoPauseEnabled = flagPref(stored, PREF_AUTO_PAUSE_ENABLED, DEFAULT_AUTO_PAUSE_ENABLED);
        settingSpeedRampPercent = intPref(stored, PREF_SPEED_RAMP, DEFAULT_SPEED_RAMP);
        settingGapShrinkPercent = intPref(stored, PREF_GAP_SHRINK, DEFAULT_GAP_SHRINK);
        settingBirdHue = intPref(stored, PREF_BIRD_HUE, DEFAULT_BIRD_HUE);
        settingMedalBronze = intPref(stored, PREF_MEDAL_BRONZE_SCORE, DEFAULT_MEDAL_BRONZE_SCORE);
        settingMedalSilver = intPref(stored, PREF_MEDAL_SILVER_SCORE, DEFAULT_MEDAL_SILVER_SCORE);
        settingMedalGold = intPref(stored, PREF_MEDAL_GOLD_SCORE, DEFAULT_MEDAL_GOLD_SCORE);
        settingMedalPlatinum = intPref(stored, PREF_MEDAL_PLATINUM_SCORE, DEFAULT_MEDAL_PLATINUM_SCORE);
        settingMotionBlurEnabled = flagPref(stored, PREF_MOTION_BLUR_ENABLED, DEFAULT_MOTION_BLUR_ENABLED);
        settingMotionBlurStrength = floatPref(stored, PREF_MOTION_BLUR_STRENGTH, DEFAULT_MOTION_BLUR_STRENGTH);
        settingCrashFlashEnabled = flagPref(stored, PREF_CRASH_FLASH_ENABLED, DEFAULT_CRASH_FLASH_ENABLED);
        settingCrashFlashColor = intPref(stored, PREF_CRASH_FLASH_COLOR, DEFAULT_CRASH_FLASH_COLOR);
        settingCrashFlashStrength = intPref(stored, PREF_CRASH_FLASH_STRENGTH, DEFAULT_CRASH_FLASH_STRENGTH);
        settingCrashFlashLengthMs = intPref(stored, PREF_CRASH_FLASH_LENGTH, DEFAULT_CRASH_FLASH_LENGTH);
        settingFixedStepEnabled = flagPref(stored, PREF_FIXED_STEP_ENABLED, DEFAULT_FIXED_STEP_ENABLED);
        settingStepRate = SettingsActivity.stepRate(intPref(stored, PREF_FIXED_STEP_RATE, DEFAULT_FIXED_STEP_RATE));
        fixedStepSec = 1f / settingStepRate;
        settingStepOriginal = intPref(stored, PREF_FIXED_STEP_TIMING, DEFAULT_FIXED_STEP_TIMING) == STEP_TIMING_ORIGINAL;
        settingFrameLimit = SettingsActivity.frameLimit(intPref(stored, PREF_FRAME_RATE_LIMIT, DEFAULT_FRAME_RATE_LIMIT));
        settingMaxFallSpeed = floatPref(stored, PREF_MAX_FALL_SPEED, DEFAULT_MAX_FALL_SPEED);
        settingCeilingEnabled = flagPref(stored, PREF_CEILING_ENABLED, DEFAULT_CEILING_ENABLED);
        settingBirdTiltEnabled = flagPref(stored, PREF_BIRD_TILT_ENABLED, DEFAULT_BIRD_TILT_ENABLED);
        settingMaxTiltUp = intPref(stored, PREF_MAX_TILT_UP, DEFAULT_MAX_TILT_UP);
        settingMaxTiltDown = intPref(stored, PREF_MAX_TILT_DOWN, DEFAULT_MAX_TILT_DOWN);
        settingTiltSpeed = floatPref(stored, PREF_TILT_SPEED, DEFAULT_TILT_SPEED);
        settingScorePoint = intPref(stored, PREF_SCORE_POINT, DEFAULT_SCORE_POINT);
        settingPixelStepsEnabled = flagPref(stored, PREF_PIXEL_STEPS_ENABLED, DEFAULT_PIXEL_STEPS_ENABLED);
        settingOriginalMotion = flagPref(stored, PREF_ORIGINAL_MOTION_ENABLED, DEFAULT_ORIGINAL_MOTION_ENABLED);
        settingTiltStyle = intPref(stored, PREF_TILT_STYLE, DEFAULT_TILT_STYLE);
        settingFlapLimitEnabled = flagPref(stored, PREF_FLAP_LIMIT_ENABLED, DEFAULT_FLAP_LIMIT_ENABLED);
        settingHitboxShape = intPref(stored, PREF_HITBOX_SHAPE, DEFAULT_HITBOX_SHAPE);
        settingGapPlacement = intPref(stored, PREF_GAP_PLACEMENT, DEFAULT_GAP_PLACEMENT);
        settingCrashFlashFade = intPref(stored, PREF_CRASH_FLASH_FADE, DEFAULT_CRASH_FLASH_FADE);
        settingCrashGravity = floatPref(stored, PREF_CRASH_GRAVITY, DEFAULT_CRASH_GRAVITY);
        settingBirdPosition = intPref(stored, PREF_BIRD_POSITION, DEFAULT_BIRD_POSITION);
        settingStartHeight = intPref(stored, PREF_START_HEIGHT, DEFAULT_START_HEIGHT);
        settingWingSpeed = floatPref(stored, PREF_WING_SPEED, DEFAULT_WING_SPEED);
        settingSoundVolume = intPref(stored, PREF_SOUND_VOLUME, DEFAULT_SOUND_VOLUME);
        settingWeatherVolume = intPref(stored, PREF_WEATHER_VOLUME, DEFAULT_WEATHER_VOLUME);
        settingDayNightSeconds = intPref(stored, PREF_DAY_NIGHT_LENGTH, DEFAULT_DAY_NIGHT_LENGTH);
        settingShowHitboxes = flagPref(stored, PREF_SHOW_HITBOXES, DEFAULT_SHOW_HITBOXES);
        settingShowFps = flagPref(stored, PREF_SHOW_FPS, DEFAULT_SHOW_FPS);
        settingRampTopSpeed = floatPref(stored, PREF_RAMP_TOP_SPEED, DEFAULT_RAMP_TOP_SPEED);
        settingRampMinGap = intPref(stored, PREF_RAMP_MIN_GAP, DEFAULT_RAMP_MIN_GAP);

        parseLightningScores(textPref(stored, PREF_LIGHTNING_SCORES, DEFAULT_LIGHTNING_SCORES));
        fairBlocker = fairPlayBlocker(stored);
        currentFairMode = fairBlocker == null ? fairPlayMode(stored) : FAIR_NONE;
        settingBoardAutoPost = flagPref(stored, PREF_BOARD_AUTO_POST, DEFAULT_BOARD_AUTO_POST);
        settingDailyChallenges = flagPref(stored, PREF_DAILY_CHALLENGES, DEFAULT_DAILY_CHALLENGES);
        settingShowCoins = flagPref(filmMode ? getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getAll() : stored, PREF_SHOW_COINS, DEFAULT_SHOW_COINS);
        if (!settingShowCoins && toastQueue != null) {
            toastQueue.clear();
            toastTitle = null;
        }
        settingBoardStyles = flagPref(stored, PREF_BOARD_STYLES, DEFAULT_BOARD_STYLES);
        settingMenuBlur = flagPref(stored, PREF_MENU_BLUR, DEFAULT_MENU_BLUR);
        lightLook.read(stored);
        if (!settingMenuBlur) for (SoftBack back : softBack) back.release();
        settingBoardShowStatus = flagPref(stored, PREF_BOARD_SHOW_STATUS, DEFAULT_BOARD_SHOW_STATUS);
        settingBoardOpenOnBest = flagPref(stored, PREF_BOARD_OPEN_ON_BEST, DEFAULT_BOARD_OPEN_ON_BEST);
        settingBoardTab = intPref(stored, PREF_BOARD_TAB, DEFAULT_BOARD_TAB) == 1 ? 1 : 0;
        settingBoardSize = Leaderboard.boardSize(intPref(stored, PREF_BOARD_SIZE, DEFAULT_BOARD_SIZE));
        settingReplayEnabled = flagPref(stored, PREF_REPLAY_ENABLED, DEFAULT_REPLAY_ENABLED);
        settingReplayKeep = replayKeep(intPref(stored, PREF_REPLAY_KEEP, DEFAULT_REPLAY_KEEP));
        settingReplayBest = intPref(stored, PREF_REPLAY_MODE, DEFAULT_REPLAY_MODE) == REPLAY_MODE_BEST;
        sealSettings();
        if (gameState == GameState.PLAYING) {
            noteAssists();
            if (roundFairMode != currentFairMode) roundFairMode = FAIR_NONE;
        }
    }

    private void guardScore() {
        scoreKey = (int) (System.nanoTime() * 0x9E3779B1L) | 1;
        scoreCheck = score ^ scoreKey;
    }

    private void countPipe() {
        if ((pipesCheck ^ scoreKey) != roundPipes) roundTampered = true;
        roundPipes++;
        pipesCheck = roundPipes ^ scoreKey;
        checkSeals();
    }

    private void addScore(int points) {
        if ((scoreCheck ^ scoreKey) != score) roundTampered = true;
        score += points;
        scoreCheck = score ^ scoreKey;
    }

    private void noteAssists() {
        if (settingAutopilotEnabled) roundAssists.add("autopilot");
        if (settingNoClipEnabled) roundAssists.add("Invincible mode");
        if (settingScoreMultiplier > 1) roundAssists.add(settingScoreMultiplier + " points per pipe");
        if (settingPipeGap > 1.001f) roundAssists.add("wider gaps (" + Math.round(settingPipeGap * 100) + "%)");
        if (settingBirdHitbox < 0.999f) roundAssists.add("smaller hitbox (" + Math.round(settingBirdHitbox * 100) + "%)");
        if (settingGameSpeed < 0.999f && currentFairMode != FAIR_CLASSIC) roundAssists.add("slower game (" + Math.round(settingGameSpeed * 100) + "%)");
    }

    private String roundAssistText() {
        List<String> parts = new ArrayList<>(roundAssists);
        int livesUsed = roundLivesUsed;
        if (livesUsed > 0) parts.add(livesUsed == 1 ? "1 extra life used" : livesUsed + " extra lives used");
        if (roundGoldenPoints > 0) parts.add("golden pipes (+" + roundGoldenPoints + ")");
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) text.append(", ");
            text.append(parts.get(i));
        }
        return text.toString();
    }

    private void logProblem(String message) {
        if (filmMode) return;
        SettingsActivity.ActivityLog.add(getContext(), "WARNING", message);
    }

    private static int intPref(Map<String, ?> stored, String key, int fallback) {
        Object value = stored.get(key);
        if (!(value instanceof Number)) return fallback;
        float number = ((Number) value).floatValue();
        return Float.isNaN(number) || Float.isInfinite(number) ? fallback : ((Number) value).intValue();
    }

    private static float floatPref(Map<String, ?> stored, String key, float fallback) {
        Object value = stored.get(key);
        if (!(value instanceof Number)) return fallback;
        float number = ((Number) value).floatValue();
        return Float.isNaN(number) || Float.isInfinite(number) ? fallback : number;
    }

    private static int keyPref(Map<String, ?> stored, String key, int fallback) {
        int code = intPref(stored, key, fallback);
        return isUsableKey(code) ? code : fallback;
    }

    private static boolean flagPref(Map<String, ?> stored, String key, boolean fallback) {
        Object value = stored.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    private static String textPref(Map<String, ?> stored, String key, String fallback) {
        Object value = stored.get(key);
        return value instanceof String ? (String) value : fallback;
    }

    private void parseLightningScores(String list) {
        settingLightningScores.clear();
        if (list == null) return;
        for (String entry : list.split(",")) {
            try {
                settingLightningScores.add(Integer.parseInt(entry.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private Bitmap extract(Bitmap source, int x, int y, int w, int h) {
        return Bitmap.createBitmap(source, x, y, w, h);
    }

    private Bitmap extractOptional(Bitmap source, int x, int y, int w, int h) {
        if (x + w > source.getWidth() || y + h > source.getHeight()) return null;
        try {
            return Bitmap.createBitmap(source, x, y, w, h);
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Atlas sprite missing at " + x + "," + y);
            logProblem("Atlas sprite missing at " + x + "," + y);
            return null;
        }
    }

    private int loc(double coord, int dim) {
        return (int) (coord * dim);
    }

    private BitmapFactory.Options rawPixelOptions() {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        return options;
    }

    private void extractBitmapsFromAtlas() {
        BitmapFactory.Options options = rawPixelOptions();
        Bitmap atlas = BitmapFactory.decodeResource(getResources(), R.drawable.atlas, options);
        if (atlas == null) throw new IllegalStateException("res/drawable/atlas could not be decoded");
        final int ATLAS_WIDTH = 1024, ATLAS_HEIGHT = 1024;

        unscaledBgDay = extract(atlas, loc(0.0, ATLAS_WIDTH), loc(0.0, ATLAS_HEIGHT), 288, 512);
        unscaledBgNight = extract(atlas, loc(0.28515625, ATLAS_WIDTH), loc(0.0, ATLAS_HEIGHT), 288, 512);
        unscaledLand = extract(atlas, loc(0.5703125, ATLAS_WIDTH), loc(0.0, ATLAS_HEIGHT), 336, 112);
        unscaledTitle = extract(atlas, loc(0.6855469, ATLAS_WIDTH), loc(0.17773438, ATLAS_HEIGHT), 178, 48);
        unscaledCopyright = extract(atlas, loc(0.86328125, ATLAS_WIDTH), loc(0.17773438, ATLAS_HEIGHT), 126, 14);
        unscaledButtonScore = extract(atlas, loc(0.8027344, ATLAS_WIDTH), loc(0.22851562, ATLAS_HEIGHT), 116, 70);
        unscaledTextReady = extract(atlas, loc(0.5703125, ATLAS_WIDTH), loc(0.11328125, ATLAS_HEIGHT), 196, 62);
        unscaledTutorial = extractOptional(atlas, ATLAS_TUTORIAL[0], ATLAS_TUTORIAL[1], ATLAS_TUTORIAL[2], ATLAS_TUTORIAL[3]);
        boolean panelDigits = true;
        for (int i = 0; i < 10; i++) {
            int[] at = ATLAS_PANEL_DIGITS[i];
            unscaledPanelNumbers[i] = extractOptional(atlas, at[0], at[1], at[2], at[3]);
            if (unscaledPanelNumbers[i] == null) panelDigits = false;
        }
        if (!panelDigits) Arrays.fill(unscaledPanelNumbers, null);
        unscaledTextGameOver = extract(atlas, loc(0.765625, ATLAS_WIDTH), loc(0.11328125, ATLAS_HEIGHT), 204, 54);
        unscaledScorePanel = extract(atlas, loc(0.0, ATLAS_WIDTH), loc(0.50390625, ATLAS_HEIGHT), 238, 126);
        unscaledButtonPlay = extract(atlas, loc(0.6855469, ATLAS_WIDTH), loc(0.22851562, ATLAS_HEIGHT), 116, 70);
        unscaledMedalsBitmaps[MEDAL_PLATINUM] = extract(atlas, loc(0.23632812, ATLAS_WIDTH), loc(0.50390625, ATLAS_HEIGHT), 48, 48);
        unscaledMedalsBitmaps[MEDAL_GOLD] = extract(atlas, loc(0.23632812, ATLAS_WIDTH), loc(0.55078125, ATLAS_HEIGHT), 48, 48);
        unscaledMedalsBitmaps[MEDAL_SILVER] = extract(atlas, loc(0.21875, ATLAS_WIDTH), loc(0.8847656, ATLAS_HEIGHT), 44, 48);
        unscaledMedalsBitmaps[MEDAL_BRONZE] = extract(atlas, loc(0.21875, ATLAS_WIDTH), loc(0.9316406, ATLAS_HEIGHT), 44, 48);
        unscaledButtonRate = extractOptional(atlas, ATLAS_RATE_X, ATLAS_RATE_Y, ATLAS_RATE_WIDTH, ATLAS_RATE_HEIGHT);
        unscaledNewLabel = extractOptional(atlas, ATLAS_NEW_X, ATLAS_NEW_Y, ATLAS_NEW_WIDTH, ATLAS_NEW_HEIGHT);
        unscaledButtonResume = extractOptional(atlas, ATLAS_RESUME_X, ATLAS_RESUME_Y, ATLAS_RESUME_WIDTH, ATLAS_RESUME_HEIGHT);
        atlas.recycle();

        unscaledPipeGreen = BitmapFactory.decodeResource(getResources(), R.drawable.pipe_green, options);

        unscaledAllBirdBitmaps[0][0] = BitmapFactory.decodeResource(getResources(), R.drawable.yellowbird_upflap, options);
        unscaledAllBirdBitmaps[0][1] = BitmapFactory.decodeResource(getResources(), R.drawable.yellowbird_midflap, options);
        unscaledAllBirdBitmaps[0][2] = BitmapFactory.decodeResource(getResources(), R.drawable.yellowbird_downflap, options);
        unscaledAllBirdBitmaps[1][0] = BitmapFactory.decodeResource(getResources(), R.drawable.bluebird_upflap, options);
        unscaledAllBirdBitmaps[1][1] = BitmapFactory.decodeResource(getResources(), R.drawable.bluebird_midflap, options);
        unscaledAllBirdBitmaps[1][2] = BitmapFactory.decodeResource(getResources(), R.drawable.bluebird_downflap, options);
        unscaledAllBirdBitmaps[2][0] = BitmapFactory.decodeResource(getResources(), R.drawable.redbird_upflap, options);
        unscaledAllBirdBitmaps[2][1] = BitmapFactory.decodeResource(getResources(), R.drawable.redbird_midflap, options);
        unscaledAllBirdBitmaps[2][2] = BitmapFactory.decodeResource(getResources(), R.drawable.redbird_downflap, options);

        String packageName = getContext().getPackageName();
        int settingsResId = getResources().getIdentifier("settingsbutton", "drawable", packageName);
        if (settingsResId != 0) unscaledButtonSettings = BitmapFactory.decodeResource(getResources(), settingsResId, options);
        if (unscaledButtonSettings == null) {
            Log.w(TAG, "Could not load 'settingsbutton.png'.");
            logProblem("Could not load settingsbutton.png");
        }

        for (int i = 0; i < 10; i++) {
            int resId = getResources().getIdentifier("number_" + i, "drawable", packageName);
            if (resId != 0) unscaledNumberBitmaps[i] = BitmapFactory.decodeResource(getResources(), resId, options);
            if (unscaledNumberBitmaps[i] == null) {
                Log.e(TAG, "Missing number resource: number_" + i);
                logProblem("Missing number resource: number_" + i);
                unscaledNumberBitmaps[i] = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            }
        }
    }

    private Bitmap rescale(Bitmap previous, Bitmap source, float width, float height) {
        if (source == null) return null;
        Bitmap scaled = Bitmap.createScaledBitmap(source, Math.max(1, (int) width), Math.max(1, (int) height), false);
        if (previous != null && previous != source && previous != scaled) previous.recycle();
        return scaled;
    }

    private Bitmap rescale(Bitmap previous, Bitmap source, float factor) {
        if (source == null) return null;
        return rescale(previous, source, source.getWidth() * factor, source.getHeight() * factor);
    }

    private void scaleAllBitmaps() {
        float bgScale = (float) screenHeight / unscaledBgDay.getHeight();
        float bgWidth = unscaledBgDay.getWidth() * bgScale;
        bgDayBitmap = rescale(bgDayBitmap, unscaledBgDay, bgWidth, screenHeight);
        bgNightBitmap = rescale(bgNightBitmap, unscaledBgNight, bgWidth, screenHeight);
        bgDayBitmap.setHasAlpha(false);
        bgNightBitmap.setHasAlpha(false);
        groundBitmap = rescale(groundBitmap, unscaledLand, scale);

        pipeUpBitmap = rescale(pipeUpBitmap, unscaledPipeGreen, scale);
        Matrix flipMatrix = new Matrix();
        flipMatrix.setScale(1, -1);
        if (unscaledPipeDown == null) unscaledPipeDown = Bitmap.createBitmap(unscaledPipeGreen, 0, 0, unscaledPipeGreen.getWidth(), unscaledPipeGreen.getHeight(), flipMatrix, false);
        if (gleam != null) gleam.forget();
        Bitmap previousPipeDown = pipeDownBitmap;
        pipeDownBitmap = Bitmap.createBitmap(pipeUpBitmap, 0, 0, pipeUpBitmap.getWidth(), pipeUpBitmap.getHeight(), flipMatrix, true);
        if (previousPipeDown != null && previousPipeDown != pipeDownBitmap) previousPipeDown.recycle();

        for (int color = 0; color < 3; color++) {
            for (int frame = 0; frame < 3; frame++) {
                scaledAllBirdBitmaps[color][frame] = rescale(scaledAllBirdBitmaps[color][frame], unscaledAllBirdBitmaps[color][frame], scale);
            }
        }
        for (int i = 0; i < 4; i++) medalBitmaps[i] = rescale(medalBitmaps[i], unscaledMedalsBitmaps[i], scale);
        for (int i = 0; i < 10; i++) {
            numberBitmaps[i] = rescale(numberBitmaps[i], unscaledNumberBitmaps[i], scale);
            smallNumberBitmaps[i] = rescale(smallNumberBitmaps[i], unscaledNumberBitmaps[i], scale * SCORE_PANEL_NUMBER_SCALE_MULTIPLIER);
            panelNumberBitmaps[i] = rescale(panelNumberBitmaps[i], unscaledPanelNumbers[i], scale);
        }
        tutorialBitmap = rescale(tutorialBitmap, unscaledTutorial, scale);
        titleBitmap = rescale(titleBitmap, unscaledTitle, scale);
        copyrightBitmap = rescale(copyrightBitmap, unscaledCopyright, scale);
        scoreButtonBitmap = rescale(scoreButtonBitmap, unscaledButtonScore, scale);
        rateButtonBitmap = rescale(rateButtonBitmap, unscaledButtonRate, scale);
        newLabelBitmap = rescale(newLabelBitmap, unscaledNewLabel, scale);
        getReadyBitmap = rescale(getReadyBitmap, unscaledTextReady, scale);
        gameOverBitmap = rescale(gameOverBitmap, unscaledTextGameOver, scale);
        scorePanelBitmap = rescale(scorePanelBitmap, unscaledScorePanel, scale);
        playButtonBitmap = rescale(playButtonBitmap, unscaledButtonPlay, scale);
        settingsButtonBitmap = rescale(settingsButtonBitmap, unscaledButtonSettings, cornerScale());

        bgDayBitmap.prepareToDraw();
        bgNightBitmap.prepareToDraw();
        groundBitmap.prepareToDraw();

        bitmapScale = scale;
        bitmapScreenHeight = screenHeight;
    }

    private void assignBirdBitmaps() {
        for (int i = 0; i < 3; i++) birdBitmaps[i] = scaledAllBirdBitmaps[currentBirdColor][i];
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (soundPool == null && filmSounds) loadSounds();
        ViewCompat.requestApplyInsets(this);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (isReady && screenWidth > 0 && w == screenWidth && h > 0) {
            if (h < screenHeight && (nameOverlayOpen || keyboardCut > 0f)) {
                keyboardCut = screenHeight - h;
                invalidate();
                return;
            }
            if (h == screenHeight) {
                keyboardCut = 0f;
                invalidate();
                return;
            }
        }
        keyboardCut = 0f;
        screenWidth = w;
        screenHeight = h;
        applyLayout();
        if (!filmMode && w > 0 && h > 0 && (w != loggedWidth || h != loggedHeight)) {
            loggedWidth = w;
            loggedHeight = h;
            SettingsActivity.ActivityLog.add(getContext(), "SCREEN", "Game size " + w + " x " + h
                    + (w > h ? " (landscape)" : " (portrait)"));
        }
    }

    private int getPlayableHeight() {
        return screenHeight - systemBarTop - systemBarBottom;
    }

    private float groundTopY() {
        return screenHeight - systemBarBottom - groundHeight;
    }

    private float playAreaCenterY() {
        return systemBarTop + (getPlayableHeight() - groundHeight) / 2f;
    }

    private float referenceWidth() {
        return unscaledBgDay.getWidth() * scale;
    }

    private float cornerScale() {
        float usual = scale * SETTINGS_BUTTON_SCALE_MULTIPLIER;
        float shortSide = Math.min(screenWidth, screenHeight);
        float wanted = bigDisplay ? shortSide * 0.075f : Math.min(CORNER_ICON_DP * density, shortSide * 0.085f);
        return Math.max(usual, wanted / Math.max(1, unscaledButtonSettings.getHeight()));
    }

    private float homeBoost() {
        return bigDisplay && screenWidth > screenHeight ? TV_HOME_SCALE : 1f;
    }

    private float fitToWidth(float contentWidth) {
        return contentWidth > uiAvailableWidth ? uiAvailableWidth / contentWidth : 1.0f;
    }

    private void applyLayout() {
        int playableHeight = screenHeight - windowInsetTop - windowInsetBottom;
        if (screenWidth <= 0 || playableHeight < MIN_PLAYABLE_HEIGHT_PX) return;

        boolean unchanged = isReady
                && screenWidth == laidOutWidth && screenHeight == laidOutHeight
                && windowInsetTop == systemBarTop && windowInsetBottom == systemBarBottom
                && windowInsetLeft == safeInsetLeft && windowInsetRight == safeInsetRight;
        if (unchanged) return;

        final float previousScale = scale;
        final int previousTop = systemBarTop;
        final float previousBirdAnchorX = gameplayBirdX;
        final float previousBgWidth = bgDayBitmap != null ? bgDayBitmap.getWidth() : 0f;
        final int previousPanelTargetY = gameOverElementsTargetY;

        laidOutWidth = screenWidth;
        laidOutHeight = screenHeight;
        systemBarTop = windowInsetTop;
        systemBarBottom = windowInsetBottom;
        safeInsetLeft = windowInsetLeft;
        safeInsetRight = windowInsetRight;

        scale = (float) playableHeight / unscaledBgDay.getHeight();
        fxScale = scale / REFERENCE_SCALE;

        baseGravityPerSec = (GRAVITY_PER_FRAME * scale) * TARGET_FPS * TARGET_FPS;
        baseFlapVelocityPerSec = (FLAP_VELOCITY_PER_FRAME * scale) * TARGET_FPS;
        basePipeSpeedPerSec = (PIPE_SPEED_PER_FRAME * scale) * TARGET_FPS;
        baseRotationDelayThresholdPerSec = (ROTATION_DELAY_VELOCITY_PER_FRAME * scale) * TARGET_FPS;
        jetpackThrustPerSec = baseGravityPerSec * JETPACK_THRUST_FACTOR;
        pressOffsetY = 4 * scale;

        if (scale != bitmapScale || screenHeight != bitmapScreenHeight) scaleAllBitmaps();
        groundHeight = groundBitmap.getHeight();
        maxPipeMoveRange = playableHeight * PIPE_MOVE_RANGE_PERCENT;
        pipeKit.size(scale);

        float reference = referenceWidth();
        uiMargin = Math.min(screenWidth, reference) * UI_MARGIN_HORIZONTAL_PERCENT;
        homeButtonGap = Math.min(screenWidth, reference) * HOME_BUTTON_GAP_PERCENT;
        cornerMargin = Math.min(screenWidth, screenHeight) * UI_MARGIN_HORIZONTAL_PERCENT;
        uiAvailableWidth = Math.max(1f, screenWidth - 2 * Math.max(safeInsetLeft, safeInsetRight) - 2 * uiMargin);
        uiScaleCorrection = fitToWidth(scorePanelBitmap.getWidth());
        if (bigDisplay && screenWidth > screenHeight) uiScaleCorrection *= TV_PANEL_SCALE;

        updateEffectScale();
        weatherSystem.init(screenWidth, screenHeight, fxScale);

        if (!isReady) {
            resetGame();
            gameState = GameState.HOME;
            isReady = true;
            if (hostResumed) startLoop();
        } else {
            rescaleWorld(previousScale, previousTop, previousBirdAnchorX, previousBgWidth, previousPanelTargetY);
        }
        invalidate();
    }

    private void updateEffectScale() {
        sparkPaint.setStrokeWidth(Math.max(2f, 5f * fxScale));
        electricityPipePaint.setStrokeWidth(Math.max(1.5f, 3f * fxScale));
        electricityGlowPaint.setStrokeWidth(Math.max(4f, 10f * fxScale));

        float shineWidth = Math.max(1f, 100f * fxScale);
        int[] colors = {Color.argb(0, 255, 215, 0), Color.argb(150, 255, 255, 100), Color.argb(0, 255, 215, 0)};
        float[] positions = {0, 0.5f, 1};
        goldenPipeShader = new LinearGradient(0, 0, shineWidth, 0, colors, positions, Shader.TileMode.MIRROR);
        goldenPipePaint.setShader(goldenPipeShader);
        goldenShinePeriod = shineWidth * 2;
    }

    private void rescaleWorld(float previousScale, int previousTop, float previousBirdAnchorX,
                              float previousBgWidth, int previousPanelTargetY) {
        float ratio = scale / previousScale;
        if (gameState == GameState.PLAYING) replayLive = false;

        cancelButtonPress();
        applyTuning();
        assignBirdBitmaps();

        boolean birdAtHome = gameState == GameState.HOME
                || (gameState == GameState.TRANSITION_TO_WAITING && isFadingOut);
        baseBirdX = birdAtHome ? screenWidth / 2f : gameplayBirdX;
        birdX = baseBirdX;
        birdY = systemBarTop + (birdY - previousTop) * ratio;
        birdVelocityY *= ratio;

        groundX *= ratio;
        if (previousBgWidth > 0) backgroundX *= bgDayBitmap.getWidth() / previousBgWidth;
        currentPipeMoveRange = Math.min(currentPipeMoveRange * ratio, maxPipeMoveRange);
        currentShakeMagnitude *= ratio;

        trailCount = 0;
        smokeCount = 0;
        sparkCount = 0;

        boolean pipesOnTheMove = gameState == GameState.PLAYING
                || gameState == GameState.GAME_OVER || gameState == GameState.PANEL_SLIDING;
        if (pipesOnTheMove) {
            int pipeWidth = pipeUpBitmap.getWidth(), pipeHeight = pipeUpBitmap.getHeight();
            for (int i = 0; i < pipes.size(); i++) {
                pipes.get(i).rescale(ratio, previousTop, systemBarTop, previousBirdAnchorX, gameplayBirdX, pipeWidth, pipeHeight);
            }
            extendPipeChain();
        } else {
            spawnPipes();
        }

        if (gameState == GameState.PANEL_SLIDING) {
            gameOverElementsTargetY = computeGameOverPanelTargetY();
            boolean arrived = gameOverElementsY <= previousPanelTargetY;
            gameOverElementsY = arrived
                    ? gameOverElementsTargetY
                    : gameOverElementsTargetY + (gameOverElementsY - previousPanelTargetY) * ratio;
        }
        updateBirdRect();
    }

    private void resetGame() {
        loadSettings();
        loadBirdLook();
        clearBirdPath();

        updateWeatherSounds();
        weatherSystem.setWeatherType(settingWeatherEffect);
        weatherSystem.setHeavyRain(false);

        speedVariation = 1.0f + (random.nextFloat() - 0.5f) * 2 * settingPipeSpeedVariation;
        score = 0;
        guardScore();
        applyTuning();

        baseBirdX = gameplayBirdX;
        isRestarting = false;
        isPaused = false;
        livesLeft = Math.max(0, Math.min(MAX_EXTRA_LIVES, settingExtraLives));
        invulnerableTimer = 0f;
        hasTier1Triggered = false;
        hasTier2Triggered = false;
        pipeMoveStartTime = -1;
        pipesAreMoving = false;
        pipesAreStopping = false;
        pipeAnimationCounter = 0f;
        currentPipeMoveRange = 0f;
        birdHitGroundTime = -1;
        gameOverSettingsAnimProgress = 0f;
        isGameOverIconAnimationDone = false;
        panelFinishedSlidingTime = -1;
        rainbowHue = 0f;
        drunkModePhase = 0f;
        dayNightCycleProgress = 0f;
        shakeTimer = 0f;
        flashAlpha = 0f;

        isBirdBurnt = false;
        burntTimer = 0f;
        pipeElectrificationTimer = 0f;
        hasTriggeredMegaStrike = false;
        lastStormCheckedScore = -1;

        trailStart = 0;
        trailCount = 0;
        smokeCount = 0;
        sparkCount = 0;
        smokeEmission = 0f;
        burntSparkEmission = 0f;
        apocalypseSparkEmission = 0f;

        timeDilation = 1.0f;
        cameraZoom = 1.0f;
        cinematicPhase = 0;

        sparkleTimer = 0f;
        isSparkleAnimating = false;

        playBtnProgress = 0;
        scoreBtnProgress = 0;
        rateBtnProgress = 0;
        isNewBest = false;
        settingsBtnProgress = 0;
        okBtnProgress = 0;
        gameOverSettingsBtnProgress = 0;

        if (!settingDynamicDayNightEnabled) {
            if (settingBackground == 0) nightBackground = false;
            else if (settingBackground == 1) nightBackground = true;
            else nightBackground = random.nextBoolean();
        }

        currentBirdColor = (settingBirdColor >= 0 && settingBirdColor <= 2) ? settingBirdColor : random.nextInt(3);
        assignBirdBitmaps();

        birdX = baseBirdX;
        birdY = playAreaCenterY();
        if (settingUpsideDownEnabled) birdY = screenHeight - birdY;
        birdVelocityY = 0;
        birdRotation = 0;
        birdTiltVelocity = 0f;
        birdFrame = 0;

        spawnPipes();

        score = 0;
        guardScore();
        displayedScore = 0;
        lastScoreTickTime = -1;
        panelFelt = false;
        scoreFeltAt = -1;
        currentMedal = MEDAL_NONE;
        darkenPaint.setAlpha(0);
        panelRise = 0f;
    }

    private void applyTuning() {
        if (gameState == GameState.PLAYING && (settingsFingerprint() ^ sealKey) != settingsSeal) roundTampered = true;
        float gravityDirection = settingUpsideDownEnabled ? -1 : 1;
        float pipeDirection = settingReversePipesEnabled ? -1 : 1;
        gravityPerSec = baseGravityPerSec * settingGravity * gravityDirection;
        flapVelocityPerSec = baseFlapVelocityPerSec * settingJumpStrength * gravityDirection;
        float tensOfPoints = Math.max(0, score) / 10f;
        float topSpeed = Math.max(1f, settingRampTopSpeed);
        float smallestGap = Math.max(10, Math.min(100, settingRampMinGap)) / 100f;
        float speedRamp = Math.min(topSpeed, 1f + Math.max(0, settingSpeedRampPercent) / 100f * tensOfPoints);
        float gapSqueeze = Math.max(smallestGap, 1f - Math.max(0, settingGapShrinkPercent) / 100f * tensOfPoints);
        difficultyScore = score;

        pipeSpeedPerSec = basePipeSpeedPerSec * settingGameSpeed * speedVariation * pipeDirection * speedRamp;
        rotationDelayThresholdPerSec = baseRotationDelayThresholdPerSec * settingBirdHangDelay;

        pipeGap = (int) (UNSCALED_BIRD_HEIGHT_FOR_GAP * scale * PIPE_GAP_BIRD_HEIGHT_MULTIPLIER * settingPipeGap * gapSqueeze);
        pipeSpacing = Math.max(1, (int) (unscaledBgDay.getWidth() * PIPE_SPACING_FACTOR * scale * settingPipeSpacing));
        if (settingBirdPosition == DEFAULT_BIRD_POSITION) {
            gameplayBirdX = settingReversePipesEnabled ? screenWidth * 2 / 3f : screenWidth / 3f;
        } else {
            float share = Math.max(10, Math.min(90, settingBirdPosition)) / 100f;
            gameplayBirdX = screenWidth * (settingReversePipesEnabled ? 1f - share : share);
        }
        sealTuning();
    }

    private int requiredPipeCount() {
        int needed = (int) Math.ceil((float) screenWidth / pipeSpacing) + 2;
        return Math.min(MAX_PIPE_COUNT, Math.max(MIN_PIPE_COUNT, needed));
    }

    private float firstPipeX() {
        float pipeWidth = pipeUpBitmap.getWidth();
        float edgeDistance = settingReversePipesEnabled ? gameplayBirdX + pipeWidth : screenWidth - gameplayBirdX;
        float referenceEdgeDistance = referenceWidth() * FIRST_PIPE_REFERENCE_DISTANCE
                + (settingReversePipesEnabled ? pipeWidth : 0);
        float delayDistance = Math.abs(pipeSpeedPerSec) * PIPE_SPAWN_DELAY_SECONDS;
        float lead = Math.max(edgeDistance, Math.min(edgeDistance, referenceEdgeDistance) + delayDistance);
        return settingReversePipesEnabled ? gameplayBirdX - lead : gameplayBirdX + lead;
    }

    private void spawnPipes() {
        spawnPipes(seedSource.nextLong() ^ System.nanoTime());
    }

    private void spawnPipes(long seed) {
        replaySeed = seed;
        pipeKit.random.setSeed(seed);
        motionValid = false;
        pipes.clear();
        float direction = settingReversePipesEnabled ? -1 : 1;
        float firstX = firstPipeX();
        int count = requiredPipeCount();
        for (int i = 0; i < count; i++) {
            pipes.add(createPipe(firstX + i * pipeSpacing * direction));
        }
    }

    private void extendPipeChain() {
        if (pipes.isEmpty()) return;
        float direction = settingReversePipesEnabled ? -1 : 1;
        int count = requiredPipeCount();
        while (pipes.size() < count) {
            float lastX = pipes.get(0).x;
            for (int i = 1; i < pipes.size(); i++) {
                float x = pipes.get(i).x;
                if ((x - lastX) * direction > 0) lastX = x;
            }
            pipes.add(createPipe(lastX + pipeSpacing * direction));
        }
    }

    private Pipe createPipe(float x) {
        Pipe pipe = new Pipe(pipeKit, x, pipeUpBitmap.getWidth(), pipeUpBitmap.getHeight());
        randomizePipe(pipe);
        return pipe;
    }

    private void randomizePipe(Pipe pipe) {
        int playHeight = getPlayableHeight() - groundHeight;
        if (settingGapPlacement == GAP_PLACEMENT_CLASSIC) {
            pipe.resetHeightClassic(pipeGap, playHeight, systemBarTop, settingPipeVariation, scale);
        } else {
            pipe.resetHeight(pipeGap, playHeight, systemBarTop, settingPipeVariation);
        }
        pipe.isScored = false;

        int color = settingPipeColor;
        if (settingRandomPipeColorsEnabled) {
            random.nextInt(CLASSIC_PIPE_COLOR_COUNT);
            color = fxRandom.nextInt(PIPE_COLOR_COUNT);
        }
        paintPipe(pipe, color);

        pipe.isGolden = settingGoldenPipeEnabled && random.nextInt(100) < settingGoldenPipeChance;
    }

    private void paintPipe(Pipe pipe, int color) {
        pipe.colorIndex = color;
        pipe.setColorFilter(color >= 0 && color < PIPE_COLOR_COUNT ? pipeColorFilters[color] : null);
    }

    private void update(float realDeltaTime) {
        if (isPaused) {
            pauseFade = Math.min(1f, pauseFade + realDeltaTime / PAUSE_FADE_SEC);
            return;
        }
        clock += realDeltaTime;
        float gameDeltaTime = realDeltaTime * timeDilation;
        GameState stateBefore = gameState;
        float birdXBefore = birdX, birdYBefore = birdY, birdRotationBefore = birdRotation;

        if (flashAlpha > 0) {
            flashElapsed += realDeltaTime;
            float left = Math.max(0f, 1f - flashElapsed / flashLengthSec);
            flashAlpha = flashPeak * (flashSharp ? left * left * left * left * left : left);
        }
        updateButtonAnimations(realDeltaTime);
        updateCinematicSequence(realDeltaTime);
        updateScrolling(gameDeltaTime);
        updateWingAnimation();
        updateEffects(realDeltaTime, gameDeltaTime);

        switch (gameState) {
            case PLAYING:
                updatePlaying(realDeltaTime, gameDeltaTime);
                break;
            case HOME:
                baseBirdX = screenWidth / 2f;
                birdX = baseBirdX;
                birdY = homeBirdY();
                birdRotation = 0;
                if (transitionAlpha > 0f) transitionAlpha = Math.max(0f, transitionAlpha - TRANSITION_FADE_SPEED_PER_SEC * realDeltaTime);
                break;
            case TRANSITION_TO_WAITING:
                updateTransitionToWaiting(gameDeltaTime);
                break;
            case WAITING:
                birdX = baseBirdX;
                birdY = waitingBirdY();
                if (settingUpsideDownEnabled) birdY = screenHeight - birdY;
                birdRotation = 0;
                break;
            case GAME_OVER:
                updateGameOver(gameDeltaTime);
                break;
            case PANEL_SLIDING:
                updatePanel(realDeltaTime);
                break;
        }

        updateBirdRect();
        if (settingWeatherEffect > 0) {
            weatherSystem.update(gameDeltaTime, pipeSpeedPerSec * 0.1f, birdRect);
        }

        if (gameState == GameState.PLAYING) {
            updatePipes(gameDeltaTime);
            checkCollisions();
            if (settingNoClipEnabled) checkOffScreen(gameDeltaTime);
        }

        updateMotionBlur(realDeltaTime, stateBefore, birdXBefore, birdYBefore, birdRotationBefore);
    }

    private void updateMotionBlur(float realDeltaTime, GameState stateBefore,
                                  float birdXBefore, float birdYBefore, float birdRotationBefore) {
        if (!settingMotionBlurEnabled) {
            backgroundBlurLength = 0f;
            groundBlurLength = 0f;
            pipeBlurLength = 0f;
            birdBlurX = 0f;
            birdBlurY = 0f;
            birdBlurRotation = 0f;
            return;
        }

        float strength = Math.max(1.0f, Math.min(MOTION_BLUR_MAX_STRENGTH, settingMotionBlurStrength));
        float shutter = MOTION_BLUR_SHUTTER_SEC * strength;
        float maxLength = MOTION_BLUR_MAX_LENGTH * scale;

        boolean worldScrolling = gameState != GameState.GAME_OVER && gameState != GameState.PANEL_SLIDING;
        float worldTravel = worldScrolling ? Math.abs(pipeSpeedPerSec) * timeDilation * shutter : 0f;
        backgroundBlurLength = Math.min(maxLength, worldTravel * Math.abs(settingBgScrollSpeed));
        groundBlurLength = Math.min(maxLength, worldTravel * Math.abs(settingGroundScrollSpeed));
        pipeBlurLength = gameState == GameState.PLAYING ? Math.min(maxLength, worldTravel) : 0f;

        boolean birdInFlight = gameState == stateBefore
                && (gameState == GameState.PLAYING || gameState == GameState.GAME_OVER);
        if (!birdInFlight || realDeltaTime <= 0) {
            birdBlurX = 0f;
            birdBlurY = 0f;
            birdBlurRotation = 0f;
            return;
        }

        float exposure = shutter / realDeltaTime;
        birdBlurX = (birdX - birdXBefore) * exposure;
        birdBlurY = (birdY - birdYBefore) * exposure;
        birdBlurRotation = (birdRotation - birdRotationBefore) * exposure;

        float travel = (float) Math.hypot(birdBlurX, birdBlurY);
        if (travel > maxLength) {
            float shrink = maxLength / travel;
            birdBlurX *= shrink;
            birdBlurY *= shrink;
            birdBlurRotation *= shrink;
        }
        birdBlurRotation = Math.max(-MOTION_BLUR_MAX_ROTATION, Math.min(MOTION_BLUR_MAX_ROTATION, birdBlurRotation));
    }

    private int motionSamples(float blurLength) {
        if (blurLength < 1.0f) return 1;
        int samples = (int) Math.ceil(blurLength / (MOTION_BLUR_SAMPLE_SPACING * scale)) + 1;
        return Math.max(2, Math.min(MOTION_BLUR_MAX_SAMPLES, samples));
    }

    private static float samplePosition(int index, int samples) {
        return (index + 0.5f) / samples - 0.5f;
    }

    private static int sampleAlpha(int totalAlpha, int index, int samples) {
        return Math.round(totalAlpha * (index + 1) / (float) samples) - Math.round(totalAlpha * index / (float) samples);
    }

    private void updateButtonAnimations(float dt) {
        float pressSpeed = BUTTON_PRESS_SPEED * dt;
        playBtnProgress += (playBtnTarget - playBtnProgress) * pressSpeed;
        scoreBtnProgress += (scoreBtnTarget - scoreBtnProgress) * pressSpeed;
        rateBtnProgress += (rateBtnTarget - rateBtnProgress) * pressSpeed;
        okBtnProgress += (okBtnTarget - okBtnProgress) * pressSpeed;
        float press = 1f - (float) Math.exp(-Math.max(0f, dt) * 18f);
        settingsBtnProgress += (settingsBtnTarget - settingsBtnProgress) * press;
        gameOverSettingsBtnProgress += (gameOverSettingsBtnTarget - gameOverSettingsBtnProgress) * press;
        float scaleTarget = settingsBtnTarget > 0f || gameOverSettingsBtnTarget > 0f ? SETTINGS_PRESSED_SCALE : 1f;
        float remaining = Math.min(0.1f, Math.max(0f, dt));
        while (remaining > 0f) {
            float h = Math.min(remaining, 1f / 240f);
            settingsScaleVelocity += ((scaleTarget - settingsScale) * 700f - settingsScaleVelocity * 30f) * h;
            settingsScale += settingsScaleVelocity * h;
            remaining -= h;
        }
        if (Math.abs(scaleTarget - settingsScale) < 0.0005f && Math.abs(settingsScaleVelocity) < 0.01f) {
            settingsScale = scaleTarget;
            settingsScaleVelocity = 0f;
        }
        settingsSpin += (settingsSpinTarget - settingsSpin) * (1f - (float) Math.exp(-Math.max(0f, dt) * 9f));
        if (Math.abs(settingsSpinTarget - settingsSpin) < 0.05f) {
            settingsSpin = settingsSpinTarget % 360f;
            settingsSpinTarget = settingsSpin;
        }
    }

    private float spinBase() {
        return (float) Math.floor(settingsSpin / 360f) * 360f;
    }

    private void drawSettingsGear(Canvas canvas, int alpha, float extraScale) {
        float drawScale = settingsScale * extraScale;
        boolean turning = settingsSpin != 0f;
        Paint paint = pixelPaint;
        if (turning) {
            if (spinPaint == null) {
                spinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                spinPaint.setFilterBitmap(true);
            }
            paint = spinPaint;
        }
        paint.setAlpha(alpha);
        canvas.save();
        canvas.scale(drawScale, drawScale, settingsButtonDestRect.centerX(), settingsButtonDestRect.centerY());
        if (turning) canvas.rotate(settingsSpin, settingsButtonDestRect.centerX(), settingsButtonDestRect.centerY());
        if (uiLit) picture(canvas, settingsButtonBitmap, null, settingsButtonDestRect, paint, 1.1f);
        else canvas.drawBitmap(settingsButtonBitmap, settingsButtonDestRect.left, settingsButtonDestRect.top, paint);
        canvas.restore();
        paint.setAlpha(255);
    }

    private void updateScrolling(float dt) {
        if (gameState == GameState.GAME_OVER || gameState == GameState.PANEL_SLIDING) return;
        backgroundX = (backgroundX - pipeSpeedPerSec * settingBgScrollSpeed * dt) % bgDayBitmap.getWidth();
        groundX = (groundX - pipeSpeedPerSec * settingGroundScrollSpeed * dt) % groundBitmap.getWidth();
    }

    private void updateWingAnimation() {
        if (gameState == GameState.PLAYING) {
            boolean recentlyFlapped = clock - lastFlapTime < FLAP_ANIMATION_TIMEOUT_SEC;
            boolean flapping = (settingWingAnimationEnabled && (settingInfiniteFlapEnabled || recentlyFlapped))
                    || (settingJetpackModeEnabled && isScreenPressed);
            birdFrame = flapping ? (int) (clock / (WING_FRAME_SEC_PLAYING / wingSpeed())) % birdBitmaps.length : 1;
        } else if (gameState == GameState.HOME || gameState == GameState.TRANSITION_TO_WAITING
                || gameState == GameState.WAITING) {
            birdFrame = settingWingAnimationEnabled ? (int) (clock / (WING_FRAME_SEC_IDLE / wingSpeed())) % birdBitmaps.length : 1;
        }
    }

    private float wingSpeed() {
        return Math.max(0.1f, Math.min(10f, settingWingSpeed));
    }

    private boolean isApocalypse() {
        return score >= APOCALYPSE_SCORE && settingWeatherEffect == WEATHER_STORM;
    }

    private void updateEffects(float realDeltaTime, float gameDeltaTime) {
        if (settingRainbowBirdEnabled) {
            rainbowHue = (rainbowHue + 150 * gameDeltaTime) % 360;
        }
        goldenShineOffset = (goldenShineOffset + 200 * fxScale * gameDeltaTime) % goldenShinePeriod;

        if (settingBirdTrailEnabled && (gameState == GameState.PLAYING || gameState == GameState.GAME_OVER)) {
            recordTrail();
        }

        if (shakeTimer > 0) shakeTimer -= realDeltaTime;
        if (pipeElectrificationTimer > 0) {
            pipeElectrificationTimer = Math.max(0f, pipeElectrificationTimer - gameDeltaTime);
        }

        boolean apocalypse = isApocalypse();
        if (apocalypse) weatherSystem.setHeavyRain(true);

        if (isBirdBurnt) {
            burntTimer -= gameDeltaTime;
            if (burntTimer <= 0) {
                isBirdBurnt = false;
                sparkCount = 0;
            } else {
                smokeEmission += SMOKE_PER_SEC * realDeltaTime;
                while (smokeEmission >= 1f) {
                    smokeEmission -= 1f;
                    spawnSmoke(birdX, birdY);
                }
                burntSparkEmission += BURNT_SPARKS_PER_SEC * realDeltaTime;
                while (burntSparkEmission >= 1f) {
                    burntSparkEmission -= 1f;
                    spawnSpark(birdX, birdY, fxRandom.nextBoolean() ? SparkParticle.TYPE_CRACKLE : SparkParticle.TYPE_FALLING);
                }
            }
        }

        if (apocalypse) {
            apocalypseSparkEmission += APOCALYPSE_SPARKS_PER_SEC * realDeltaTime;
            while (apocalypseSparkEmission >= 1f) {
                apocalypseSparkEmission -= 1f;
                spawnSpark(fxRandom.nextFloat() * screenWidth, -50 * fxScale, SparkParticle.TYPE_FALLING);
            }
        }

        updateParticles(gameDeltaTime);
        stepBirdLook(gameDeltaTime);

        if (settingDynamicDayNightEnabled && (gameState == GameState.PLAYING || gameState == GameState.WAITING)) {
            float cycleSec = Math.max(MIN_DAY_NIGHT_SEC, settingDayNightSeconds);
            dayNightCycleProgress = (dayNightCycleProgress + gameDeltaTime / cycleSec) % 1.0f;
        }
    }

    private void recordTrail() {
        int index;
        if (trailCount < MAX_TRAIL_PARTICLES) {
            index = (trailStart + trailCount) % MAX_TRAIL_PARTICLES;
            trailCount++;
        } else {
            index = trailStart;
            trailStart = (trailStart + 1) % MAX_TRAIL_PARTICLES;
        }
        birdTrail[index].set(birdX, birdY, birdRotation, currentBirdColor, birdFrame,
                settingRainbowBirdEnabled ? rainbowHue : (settingBirdHue != 0 ? settingBirdHue : -1));
    }

    private void spawnSmoke(float x, float y) {
        if (smokeCount < MAX_SMOKE_PARTICLES) smokeParticles[smokeCount++].init(x, y, scale, fxRandom);
    }

    private void spawnSpark(float x, float y, int type) {
        if (sparkCount < MAX_SPARK_PARTICLES) sparkParticles[sparkCount++].init(x, y, scale, type, fxRandom);
    }

    private void updateParticles(float dt) {
        float smokeWind = pipeSpeedPerSec * 0.5f;
        for (int i = smokeCount - 1; i >= 0; i--) {
            SmokeParticle particle = smokeParticles[i];
            particle.update(dt, smokeWind);
            if (particle.isDead()) {
                smokeCount--;
                smokeParticles[i] = smokeParticles[smokeCount];
                smokeParticles[smokeCount] = particle;
            }
        }

        float sparkWind = pipeSpeedPerSec * 0.8f;
        float sparkGravity = 800f * fxScale;
        for (int i = sparkCount - 1; i >= 0; i--) {
            SparkParticle particle = sparkParticles[i];
            particle.update(dt, sparkWind, sparkGravity);
            if (particle.isDead()) {
                sparkCount--;
                sparkParticles[i] = sparkParticles[sparkCount];
                sparkParticles[sparkCount] = particle;
            }
        }
    }

    private float idleBirdY() {
        return playAreaCenterY() + (float) (Math.sin(clock * BIRD_BOB_SPEED) * BIRD_BOB_AMPLITUDE * scale);
    }

    private boolean classicMenu() {
        return settingClassicMenuEnabled && rateButtonBitmap != null;
    }

    private float homeBirdY() {
        float bob = (float) (Math.sin(clock * BIRD_BOB_SPEED) * BIRD_BOB_AMPLITUDE * scale);
        if (classicMenu()) {
            float onScreen = systemBarTop + MENU_BIRD_Y * scale + bob;
            return settingUpsideDownEnabled ? screenHeight - onScreen : onScreen;
        }
        float y = idleBirdY();
        if (settingUpsideDownEnabled) {
            y += getPlayableHeight() * 0.18f;
            y = screenHeight - y;
        }
        return y;
    }

    private float waitingBirdY() {
        if (settingStartHeight == DEFAULT_START_HEIGHT) return idleBirdY();
        float share = 1f - Math.max(10, Math.min(90, settingStartHeight)) / 100f;
        float anchor = systemBarTop + (getPlayableHeight() - groundHeight) * share;
        return anchor + (float) (Math.sin(clock * BIRD_BOB_SPEED) * BIRD_BOB_AMPLITUDE * scale);
    }

    private boolean pixelSteps() {
        return settingPixelStepsEnabled && settingFixedStepEnabled && timeDilation == 1.0f;
    }

    private float moveBird(float y, float travel) {
        if (!pixelSteps()) return y + travel;
        float source = (y - systemBarTop + travel) / scale;
        float snapped = settingUpsideDownEnabled
                ? (float) Math.ceil(source - PIXEL_STEP_EPSILON)
                : (float) Math.floor(source + PIXEL_STEP_EPSILON);
        return systemBarTop + snapped * scale;
    }

    private float hitboxHalfHeight() {
        float multiplier = Math.max(0.0f, settingBirdHitbox) * settingBirdSize / 2f;
        if (settingHitboxShape == HITBOX_SHAPE_SQUARE) return SQUARE_HITBOX_SIZE * scale * multiplier;
        return birdBitmaps[1].getHeight() * (1.0f - 2.0f * BIRD_HITBOX_PADDING_Y) * multiplier;
    }

    private float hitboxHalfWidth() {
        float multiplier = Math.max(0.0f, settingBirdHitbox) * settingBirdSize / 2f;
        if (settingHitboxShape == HITBOX_SHAPE_SQUARE) return SQUARE_HITBOX_SIZE * scale * multiplier;
        return birdBitmaps[1].getWidth() * (1.0f - 2.0f * BIRD_HITBOX_PADDING_X) * multiplier;
    }

    private boolean canFlapAt(float y) {
        if (!settingFlapLimitEnabled || settingUpsideDownEnabled) return true;
        return y - hitboxHalfHeight() >= systemBarTop;
    }

    private void kickTilt() {
        birdTiltVelocity = CLASSIC_TILT_KICK_PER_SEC * Math.max(0.05f, settingTiltSpeed);
    }

    private float birdHalfHeight(int frame) {
        return (birdBitmaps[frame].getHeight() * settingBirdSize) / 2f;
    }

    private void updatePlaying(float realDeltaTime, float gameDeltaTime) {
        if (invulnerableTimer > 0) invulnerableTimer -= gameDeltaTime;
        if (settingAutopilotEnabled) runAutopilot(gameDeltaTime);

        if (settingJetpackModeEnabled && isScreenPressed) {
            float thrust = jetpackThrustPerSec * settingJumpStrength * (settingUpsideDownEnabled ? -1 : 1);
            birdVelocityY -= thrust * gameDeltaTime;
            kickTilt();
        }

        if (originalMotion()) {
            birdY = moveBird(birdY, originalTravel(birdVelocityY, gravityPerSec, gameDeltaTime));
            birdVelocityY = capFall(birdVelocityY + gravityPerSec * gameDeltaTime);
        } else {
            birdVelocityY = capFall(birdVelocityY + gravityPerSec * gameDeltaTime);
            birdY = moveBird(birdY, birdVelocityY * gameDeltaTime);
        }

        if (!settingNoClipEnabled && !settingUpsideDownEnabled && settingCeilingEnabled) {
            float halfHeight = birdHalfHeight(birdFrame);
            float ceiling = systemBarTop - halfHeight - halfHeight * CEILING_OVERSHOOT;
            if (birdY < ceiling) {
                birdY = ceiling;
                if (birdVelocityY < 0) birdVelocityY = 0;
            }
        }

        if (settingDrunkModeEnabled) {
            drunkModePhase += gameDeltaTime * 2.0f;
            float maxDrift = Math.min(screenWidth, referenceWidth()) * 0.15f * settingDrunkModeStrength;
            birdX = baseBirdX + ((float) Math.sin(drunkModePhase) * maxDrift);
        } else {
            birdX = baseBirdX;
        }

        if (settingWeatherEffect == WEATHER_STORM) updateStorm(realDeltaTime);

        updateTilt(gameDeltaTime);
    }

    private boolean originalMotion() {
        return settingOriginalMotion && !settingUpsideDownEnabled && !settingJetpackModeEnabled && gravityPerSec > 0f;
    }

    private float originalTravel(float velocity, float gravity, float dt) {
        float lead = velocity + gravity * ORIGINAL_STEP_SEC * 0.5f;
        if (settingMaxFallSpeed <= 0f) return lead * dt + 0.5f * gravity * dt * dt;
        float cap = fallLimit();
        if (lead >= cap) return cap * dt;
        float reach = (cap - lead) / gravity;
        if (reach >= dt) return lead * dt + 0.5f * gravity * dt * dt;
        return lead * reach + 0.5f * gravity * reach * reach + cap * (dt - reach);
    }

    private float fallLimit() {
        return Math.abs(baseFlapVelocityPerSec) * settingMaxFallSpeed;
    }

    private float capFall(float velocity) {
        if (settingMaxFallSpeed <= 0f) return velocity;
        float limit = fallLimit();
        return settingUpsideDownEnabled ? Math.max(-limit, velocity) : Math.min(limit, velocity);
    }

    private float tiltUpLimit() {
        return settingBirdTiltEnabled ? Math.max(0, Math.min(90, settingMaxTiltUp)) : 0f;
    }

    private float tiltDownLimit() {
        return settingBirdTiltEnabled ? Math.max(0, Math.min(90, settingMaxTiltDown)) : 0f;
    }

    private void updateTilt(float dt) {
        if (!settingBirdTiltEnabled) {
            birdRotation = 0f;
            return;
        }
        float speed = Math.max(0.05f, settingTiltSpeed);
        float up = tiltUpLimit();
        float down = tiltDownLimit();
        if (settingTiltStyle == TILT_STYLE_CLASSIC) {
            float side = settingUpsideDownEnabled ? -1f : 1f;
            float pull = CLASSIC_TILT_PULL_PER_SEC2 * speed * speed;
            float angle = settingOriginalMotion
                    ? birdRotation * side + (birdTiltVelocity - pull * ORIGINAL_STEP_SEC * 0.5f) * dt + 0.5f * pull * dt * dt
                    : birdRotation * side + birdTiltVelocity * dt;
            birdTiltVelocity += pull * dt;
            birdRotation = Math.max(-up, Math.min(down, angle)) * side;
            return;
        }
        if (settingUpsideDownEnabled) {
            if (birdVelocityY > 0) {
                birdRotation = Math.min(up, birdRotation + ROTATION_UP_SPEED_PER_SEC * speed * dt);
            } else if (birdVelocityY < -rotationDelayThresholdPerSec) {
                birdRotation = Math.max(-down, birdRotation - ROTATION_DOWN_SPEED_PER_SEC * speed * dt);
            }
        } else {
            if (birdVelocityY < 0) {
                birdRotation = Math.max(-up, birdRotation - ROTATION_UP_SPEED_PER_SEC * speed * dt);
            } else if (birdVelocityY > rotationDelayThresholdPerSec) {
                birdRotation = Math.min(down, birdRotation + ROTATION_DOWN_SPEED_PER_SEC * speed * dt);
            }
        }
    }

    private void startFlash(int color, float alpha, float lengthSec, boolean sharp) {
        if (alpha <= 0f) return;
        if (flashAlpha > 0f && flashColor != color && flashAlpha > alpha) return;
        flashColor = color;
        flashPeak = Math.min(255f, alpha);
        flashAlpha = flashPeak;
        flashLengthSec = Math.max(0.01f, lengthSec);
        flashElapsed = 0f;
        flashSharp = sharp;
    }

    private void startCrashFlash(float share) {
        if (!settingCrashFlashEnabled) return;
        int index = settingCrashFlashColor >= 0 && settingCrashFlashColor < CRASH_FLASH_COLORS.length ? settingCrashFlashColor : 0;
        float strength = Math.max(0, Math.min(100, settingCrashFlashStrength)) / 100f;
        startFlash(CRASH_FLASH_COLORS[index], 255f * strength * share, Math.max(10, settingCrashFlashLengthMs) / 1000f,
                settingCrashFlashFade == FLASH_FADE_SHARP);
    }

    private void startLightningFlash() {
        if (light != null && !filmMode && light.lit()) {
            startFlash(0xFFE8F0FF, 120f * Math.min(1f, lightLook.flash), 0.22f, false);
            return;
        }
        startFlash(Color.WHITE, 255f, 255f / FLASH_DECAY_PER_SEC, false);
    }

    private void updateStorm(float realDeltaTime) {
        float strikesPerSec = score >= APOCALYPSE_SCORE ? LIGHTNING_PER_SEC_APOCALYPSE : LIGHTNING_PER_SEC;
        if (fxRandom.nextFloat() < strikesPerSec * realDeltaTime) triggerLightning();

        if (score == lastStormCheckedScore) return;
        lastStormCheckedScore = score;
        if (settingLightningScores.contains(score)) {
            startCinematicStrikeSequence(false);
        } else if (score == settingMegaStrikeScore && !hasTriggeredMegaStrike) {
            hasTriggeredMegaStrike = true;
            startCinematicStrikeSequence(true);
        }
    }

    private void updateTransitionToWaiting(float dt) {
        if (isFadingOut && classicMenu()) {
            birdY = homeBirdY();
        } else {
            birdY = isFadingOut ? idleBirdY() : waitingBirdY();
            if (settingUpsideDownEnabled) birdY = screenHeight - birdY;
        }
        birdRotation = 0;

        if (isFadingOut) {
            transitionAlpha += TRANSITION_FADE_SPEED_PER_SEC * dt;
            if (transitionAlpha >= 255) {
                transitionAlpha = 255;
                isFadingOut = false;
                baseBirdX = gameplayBirdX;
                birdX = baseBirdX;
            }
        } else {
            transitionAlpha -= TRANSITION_FADE_SPEED_PER_SEC * dt;
            if (transitionAlpha <= 0) {
                transitionAlpha = 0;
                gameState = GameState.WAITING;
            }
        }
    }

    private void updateGameOver(float dt) {
        float halfHeight = birdHalfHeight(1);
        float groundTop = groundTopY();
        boolean isOnGround = settingUpsideDownEnabled
                ? birdY - halfHeight <= systemBarTop
                : birdY + halfHeight >= groundTop;
        boolean gaveUpWaiting = !isOnGround && clock - gameOverTime > GAME_OVER_MAX_FALL_SEC;

        if (!isOnGround && !gaveUpWaiting) {
            float fallGravity = gravityPerSec * Math.max(0f, settingCrashGravity);
            if (originalMotion() && fallGravity > 0f) {
                birdY = moveBird(birdY, originalTravel(birdVelocityY, fallGravity, dt));
                birdVelocityY = capFall(birdVelocityY + fallGravity * dt);
            } else {
                birdVelocityY = capFall(birdVelocityY + fallGravity * dt);
                birdY = moveBird(birdY, birdVelocityY * dt);
            }
            float deathAngle = tiltDownLimit();
            if (settingTiltStyle == TILT_STYLE_CLASSIC) {
                updateTilt(dt);
            } else if (settingUpsideDownEnabled) {
                birdRotation = Math.max(-deathAngle, birdRotation - DEATH_ROTATION_SPEED_PER_SEC * dt);
            } else {
                birdRotation = Math.min(deathAngle, birdRotation + DEATH_ROTATION_SPEED_PER_SEC * dt);
            }
            birdHitGroundTime = -1;
            return;
        }

        if (isOnGround) {
            if (settingUpsideDownEnabled) {
                birdY = systemBarTop + halfHeight;
                birdRotation = -tiltDownLimit();
            } else {
                birdY = groundTop - halfHeight;
                birdRotation = tiltDownLimit();
            }
        }
        birdFrame = 1;
        if (birdHitGroundTime < 0) {
            birdHitGroundTime = clock;
            if (isOnGround) {
                triggerShake(5.0f, 0.4f);
                if (clock - gameOverTime > 0.15f) feel(Feel.LAND);
            }
        }

        if (clock - birdHitGroundTime > PANEL_SLIDE_DELAY_SEC) {
            gameOverElementsTargetY = computeGameOverPanelTargetY();
            gameOverElementsY = screenHeight;
            gameState = GameState.PANEL_SLIDING;
            birdHitGroundTime = -1;
        }
    }

    private int computeGameOverPanelTargetY() {
        float textHeight = gameOverBitmap.getHeight() * uiScaleCorrection;
        float gap = (20 * scale) * uiScaleCorrection;
        float panelHeight = scorePanelBitmap.getHeight() * uiScaleCorrection;
        float totalHeight = textHeight + gap + panelHeight;
        int playAreaCenter = systemBarTop + (getPlayableHeight() - groundHeight) / 2;
        return (int) (playAreaCenter - (totalHeight / 2));
    }

    private void updatePanel(float realDeltaTime) {
        if (gameOverElementsY > gameOverElementsTargetY) {
            float deltaMultiplier = TARGET_FPS * realDeltaTime;
            float portionToMove = 1.0f - (float) Math.pow(PANEL_SLIDE_EASING_BASE, deltaMultiplier);
            gameOverElementsY -= (gameOverElementsY - gameOverElementsTargetY) * portionToMove;
            if (gameOverElementsY - gameOverElementsTargetY < 1.0f) {
                gameOverElementsY = gameOverElementsTargetY;
            }
        } else {
            gameOverElementsY = gameOverElementsTargetY;
            if (currentMedal != MEDAL_NONE && displayedScore == score) updateMedalSparkle(realDeltaTime);
            updateScoreCountUp();

            if (panelFinishedSlidingTime < 0) panelFinishedSlidingTime = clock;
            if (!isGameOverIconAnimationDone && clock - panelFinishedSlidingTime > GAMEOVER_ICON_SLIDE_DELAY_SEC) {
                gameOverSettingsAnimProgress += 5f * realDeltaTime;
                if (gameOverSettingsAnimProgress >= 1.0f) {
                    gameOverSettingsAnimProgress = 1.0f;
                    isGameOverIconAnimationDone = true;
                }
            }
        }

        int maxAlphaFromSettings = (int) (settingGameOverOpacity / 100.0f * 255.0f);
        if (screenHeight > gameOverElementsTargetY) {
            float progress = 1.0f - ((gameOverElementsY - gameOverElementsTargetY) / (screenHeight - gameOverElementsTargetY));
            progress = Math.max(0.0f, Math.min(1.0f, progress));
            panelRise = progress;
            darkenPaint.setAlpha(Math.max(0, Math.min(255, (int) (maxAlphaFromSettings * progress))));
        }

        if (isRestarting && returningHome && returnHoldSec > 0f) {
            returnHoldSec -= realDeltaTime;
        } else if (isRestarting) {
            transitionAlpha += TRANSITION_FADE_SPEED_PER_SEC * realDeltaTime;
            if (transitionAlpha >= 255) {
                transitionAlpha = 255;
                if (returningHome) {
                    returningHome = false;
                    loadSettings();
                    resetGame();
                    gameState = GameState.HOME;
                } else {
                    resetGame();
                    gameState = GameState.TRANSITION_TO_WAITING;
                }
                isFadingOut = false;
            }
        }
    }

    private void updateMedalSparkle(float dt) {
        sparkleTimer += dt;
        if (!isSparkleAnimating) {
            if (sparkleTimer >= SPARKLE_INTERVAL) {
                isSparkleAnimating = true;
                sparkleTimer = 0;
                sparkleXOffset = 0.2f + fxRandom.nextFloat() * 0.6f;
                sparkleYOffset = 0.2f + fxRandom.nextFloat() * 0.6f;
            }
            return;
        }
        float progress = sparkleTimer / SPARKLE_DURATION;
        if (progress >= 1.0f) {
            isSparkleAnimating = false;
            sparkleTimer = 0;
            sparkleScaleCurrent = 0;
        } else {
            sparkleScaleCurrent = (float) Math.sin(progress * Math.PI);
        }
    }

    private void feelPanel() {
        if (panelFelt) return;
        panelFelt = true;
        if (isNewBest) feel(Feel.BEST);
        else if (currentMedal != MEDAL_NONE) feel(Feel.MEDAL);
    }

    private void updateScoreCountUp() {
        if (lastScoreTickTime < 0) lastScoreTickTime = clock;
        if (displayedScore >= score) {
            if (score > 0) feelPanel();
            return;
        }

        int remaining = score - displayedScore;
        float interval;
        int increment;
        if (remaining > 100) {
            interval = SCORE_TICK_SEC_FAST;
            increment = 11;
        } else if (remaining > 10) {
            interval = SCORE_TICK_SEC_FAST;
            increment = 3;
        } else {
            interval = SCORE_TICK_SEC_SLOW;
            increment = 1;
        }
        if (clock - lastScoreTickTime > interval) {
            displayedScore = Math.min(score, displayedScore + increment);
            lastScoreTickTime = clock;
            if (displayedScore >= score) {
                feelPanel();
            } else if (scoreFeltAt < 0 || clock - scoreFeltAt >= 0.05) {
                scoreFeltAt = clock;
                feel(Feel.TICK);
            }
        }
    }

    private void updatePipes(float dt) {
        if (settingMovingPipesEnabled) updatePipeMotion(dt);

        float stopDecay = (float) Math.pow(PIPE_STOP_DECAY_PER_FRAME, dt * TARGET_FPS);
        float waveLength = PIPE_WAVE_LENGTH * fxScale;
        float direction = settingReversePipesEnabled ? -1 : 1;

        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x -= pipeSpeedPerSec * dt;
            if (settingMovingPipesEnabled) {
                pipe.updateAnimation(pipesAreMoving, pipeAnimationCounter, currentPipeMoveRange,
                        pipesAreStopping, stopDecay, waveLength);
            }

            float scoreShare = settingScorePoint == SCORE_POINT_START ? 0f : settingScorePoint == SCORE_POINT_MIDDLE ? 0.5f : 1f;
            boolean passedBird;
            if (settingScorePoint == SCORE_POINT_CLASSIC) {
                passedBird = settingReversePipesEnabled ? pipe.x + pipe.width >= birdRect.right : pipe.x <= birdRect.left;
            } else {
                passedBird = settingReversePipesEnabled
                        ? pipe.x + pipe.width * (1f - scoreShare) > birdX
                        : pipe.x + pipe.width * scoreShare < birdX;
            }
            if (!pipe.isScored && passedBird) {
                pipe.isScored = true;
                countPipe();
                addScore(settingScoreMultiplier);
                if (pipe.isGolden) {
                    addScore(settingGoldenPipeBonus);
                    roundGoldenPoints += settingGoldenPipeBonus;
                }
                playSound(soundPoint);
                feel(pipe.isGolden ? Feel.GOLDEN : Feel.SCORE);
            }

            boolean leftTheScreen = settingReversePipesEnabled
                    ? pipe.x - (pipe.width * settingPipeWidth) > screenWidth
                    : pipe.x + (pipe.width * settingPipeWidth) < 0;
            if (leftTheScreen) {
                pipe.x += pipes.size() * pipeSpacing * direction;
                randomizePipe(pipe);
            }
        }

        boolean difficultyGrows = settingSpeedRampPercent > 0 || settingGapShrinkPercent > 0;
        if (difficultyGrows && score != difficultyScore) applyTuning();
    }

    private void updatePipeMotion(float dt) {
        if (score >= settingPipeMoveTier1 && !hasTier1Triggered) {
            hasTier1Triggered = true;
            startPipeMotion(PIPE_MOVE_SPEED_TIER_1);
        }
        if (score >= settingPipeMoveTier2 && !hasTier2Triggered) {
            hasTier2Triggered = true;
            startPipeMotion(PIPE_MOVE_SPEED_TIER_2);
        }
        if (pipeMoveStartTime >= 0 && !pipesAreStopping && clock - pipeMoveStartTime > PIPE_MOVE_DURATION_SEC) {
            pipesAreStopping = true;
            pipeMoveStartTime = -1;
        }
        if (pipesAreStopping) {
            boolean allPipesAtRest = true;
            for (int i = 0; i < pipes.size(); i++) {
                if (!pipes.get(i).isAtRest()) {
                    allPipesAtRest = false;
                    break;
                }
            }
            if (allPipesAtRest) {
                pipesAreMoving = false;
                pipesAreStopping = false;
            }
        }
        if (pipesAreMoving || pipesAreStopping) {
            pipeAnimationCounter += (pipeAnimationSpeed * TARGET_FPS) * dt;
            if (currentPipeMoveRange < maxPipeMoveRange && !pipesAreStopping) {
                float rampSpeed = PIPE_MOVE_RAMP_PER_FRAME * scale * TARGET_FPS;
                currentPipeMoveRange = Math.min(currentPipeMoveRange + rampSpeed * dt, maxPipeMoveRange);
            }
        }
    }

    private void startPipeMotion(float speed) {
        pipesAreMoving = true;
        pipesAreStopping = false;
        pipeAnimationSpeed = speed;
        pipeMoveStartTime = clock;
    }

    private void updateBirdRect() {
        Bitmap currentBirdBitmap = birdBitmaps[birdFrame];
        float baseHitboxWidth = currentBirdBitmap.getWidth() * (1.0f - 2.0f * BIRD_HITBOX_PADDING_X);
        float baseHitboxHeight = currentBirdBitmap.getHeight() * (1.0f - 2.0f * BIRD_HITBOX_PADDING_Y);
        float hitboxMultiplier = Math.max(0.0f, settingBirdHitbox);
        if (settingHitboxShape == HITBOX_SHAPE_SQUARE) {
            baseHitboxWidth = SQUARE_HITBOX_SIZE * scale;
            baseHitboxHeight = SQUARE_HITBOX_SIZE * scale;
        }
        float halfWidth = baseHitboxWidth * hitboxMultiplier * settingBirdSize / 2f;
        float halfHeight = baseHitboxHeight * hitboxMultiplier * settingBirdSize / 2f;
        birdRect.set((int) (birdX - halfWidth), (int) (birdY - halfHeight),
                (int) (birdX + halfWidth), (int) (birdY + halfHeight));
    }

    private void checkOffScreen(float deltaTime) {
        if (!settingGodFallEnabled) {
            offScreenSeconds = 0f;
            return;
        }
        float halfHeight = birdHalfHeight(birdFrame);
        boolean gone = birdY - halfHeight > screenHeight || birdY + halfHeight < 0f;
        offScreenSeconds = gone ? offScreenSeconds + deltaTime : 0f;
        if (offScreenSeconds >= settingGodFallSeconds) {
            roundEndCause = "off screen too long in Invincible mode";
            gameOver();
        }
    }

    private void checkCollisions() {
        if (settingNoClipEnabled) return;
        float halfHeight = birdHalfHeight(birdFrame);
        float groundTop = groundTopY();

        boolean hitFloor = settingUpsideDownEnabled ? birdRect.bottom >= groundTop : birdY + halfHeight >= groundTop;
        boolean hitRoof = settingUpsideDownEnabled && birdY - halfHeight <= systemBarTop;
        if (hitFloor || hitRoof) {
            if (!surviveHit()) {
                roundEndCause = hitFloor ? "hit the ground" : "hit the ceiling";
                gameOver();
                return;
            }
            float bounce = Math.max(Math.abs(flapVelocityPerSec), Math.abs(baseFlapVelocityPerSec) * 0.5f);
            if (hitFloor) {
                birdY = Math.min(birdY, groundTop - halfHeight - 1f);
                birdVelocityY = -bounce;
            } else {
                birdY = Math.max(birdY, systemBarTop + halfHeight + 1f);
                birdVelocityY = bounce;
            }
            kickTilt();
            return;
        }

        if (invulnerableTimer > 0) return;
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            if (Rect.intersects(birdRect, pipe.getTopHeadRect(settingPipeWidth))
                    || Rect.intersects(birdRect, pipe.getTopBodyRect(settingPipeWidth))
                    || Rect.intersects(birdRect, pipe.getBottomHeadRect(pipeGap, settingPipeWidth))
                    || Rect.intersects(birdRect, pipe.getBottomBodyRect(pipeGap, settingPipeWidth))) {
                if (!surviveHit()) {
                    roundEndCause = "hit a pipe";
                    gameOver();
                }
                return;
            }
        }
    }

    private boolean surviveHit() {
        if (invulnerableTimer > 0) return true;
        if (livesLeft <= 0) return false;
        livesLeft--;
        roundLivesUsed++;
        invulnerableTimer = INVULNERABLE_SEC;
        startCrashFlash(150f / 255f);
        playSound(soundHit);
        feel(Feel.LIFE);
        triggerShake(5.0f, 0.3f);
        return true;
    }

    private float gapTopOf(Pipe pipe) {
        return pipe.getTopPipeY() + pipe.height;
    }

    private float gapTopAt(Pipe pipe, float shift, float time) {
        if (!settingMovingPipesEnabled || !pipesAreMoving || pipesAreStopping) return gapTopOf(pipe);
        float counter = pipeAnimationCounter + pipeAnimationSpeed * TARGET_FPS * time;
        float phase = ((pipe.x - shift) / (PIPE_WAVE_LENGTH * fxScale)) * (float) Math.PI;
        return pipe.topPipeY + (float) Math.sin(counter + phase) * currentPipeMoveRange;
    }

    private Pipe nextPipeAhead(float shift, float halfWidth, float pilotX) {
        Pipe best = null;
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            float visualWidth = pipe.width * settingPipeWidth;
            float left = pipe.x - shift - (visualWidth - pipe.width) / 2f;
            float distance = settingReversePipesEnabled
                    ? (pilotX + halfWidth) - left
                    : (left + visualWidth) - (pilotX - halfWidth);
            if (distance >= 0f && distance < bestDistance) {
                bestDistance = distance;
                best = pipe;
            }
        }
        return best;
    }

    private boolean pilotWantsLift(float y, float velocity, float top, float halfHeight) {
        if (settingJetpackModeEnabled) {
            float side = settingUpsideDownEnabled ? -1f : 1f;
            float aim = (top + pipeGap / 2f) * side;
            float position = y * side;
            float speed = velocity * side;
            float pull = Math.abs(gravityPerSec);
            float push = Math.abs(jetpackThrustPerSec * settingJumpStrength) - pull;
            float rest;
            if (speed < 0f) rest = pull > 0f ? position - speed * speed / (2f * pull) : -Float.MAX_VALUE;
            else rest = push > 0f ? position + speed * speed / (2f * push) : Float.MAX_VALUE;
            return rest > aim;
        }
        float margin = pipeGap * 0.14f;
        return settingUpsideDownEnabled
                ? y < top + halfHeight + margin
                : y > top + pipeGap - halfHeight - margin;
    }

    private float flightCost(boolean liftNow, int waitSteps, float halfWidth, float halfHeight) {
        boolean flipped = settingUpsideDownEnabled;
        float groundTop = groundTopY();
        float thrust = jetpackThrustPerSec * settingJumpStrength * (flipped ? -1 : 1);
        float y = birdY;
        float velocity = birdVelocityY;
        float sinceFlap = (float) (clock - lastFlapTime);
        float drift = Math.min(screenWidth, referenceWidth()) * 0.15f * settingDrunkModeStrength;
        float bodyHalf = Math.max(halfHeight, birdHalfHeight(1));
        float cost = 0f;

        for (int step = 0; step < PILOT_STEPS; step++) {
            float time = PILOT_STEP_SEC * step;
            float shift = pipeSpeedPerSec * (settingFixedStepEnabled ? time + PILOT_STEP_SEC : time);
            float pilotX = settingDrunkModeEnabled
                    ? baseBirdX + (float) Math.sin(drunkModePhase + 2.0f * (time + PILOT_STEP_SEC)) * drift
                    : birdX;
            Pipe next = nextPipeAhead(shift, halfWidth, pilotX);
            float top = next != null ? gapTopAt(next, shift, time) : playAreaCenterY() - pipeGap / 2f;
            float bottom = top + pipeGap;

            boolean lift;
            if (step == 0) lift = liftNow;
            else if (step <= waitSteps) lift = settingJetpackModeEnabled && liftNow;
            else lift = pilotWantsLift(y, velocity, top, halfHeight);
            if (settingJetpackModeEnabled) {
                if (lift) velocity -= thrust * PILOT_STEP_SEC;
            } else if (lift && sinceFlap > PILOT_FLAP_COOLDOWN_SEC && canFlapAt(y)) {
                velocity = flapVelocityPerSec;
                sinceFlap = 0f;
            }
            float nextVelocity = velocity + gravityPerSec * PILOT_STEP_SEC;
            float cappedVelocity = capFall(nextVelocity);
            if (pixelSteps()) y = moveBird(y, cappedVelocity * PILOT_STEP_SEC);
            else if (cappedVelocity != nextVelocity) y += cappedVelocity * PILOT_STEP_SEC;
            else y += velocity * PILOT_STEP_SEC + gravityPerSec * PILOT_STEP_SEC * (PILOT_STEP_SEC + pilotFrameDelta) / 2f;
            velocity = cappedVelocity;
            sinceFlap += PILOT_STEP_SEC;

            boolean crashed = y + bodyHalf > groundTop || (flipped && y - bodyHalf < systemBarTop);
            float ceiling = systemBarTop - bodyHalf * (1f + CEILING_OVERSHOOT);
            if (!flipped && settingCeilingEnabled && y < ceiling) {
                y = ceiling;
                if (velocity < 0f) velocity = 0f;
            }
            if (next != null && !crashed) {
                float visualWidth = next.width * settingPipeWidth;
                float left = next.x - shift - (visualWidth - next.width) / 2f;
                boolean inside = pilotX + halfWidth > left && pilotX - halfWidth < left + visualWidth;
                crashed = inside && (y - halfHeight < top || y + halfHeight > bottom);
            }
            if (crashed) return cost + PILOT_CRASH_COST - step;
            cost += Math.abs(y - (top + bottom) / 2f) / Math.max(1, pipeGap) * 0.01f;
        }
        return cost;
    }

    private float bestFlightCost(boolean liftNow, float halfWidth, float halfHeight) {
        float best = Float.MAX_VALUE;
        for (int wait : PILOT_WAITS) {
            best = Math.min(best, flightCost(liftNow, wait, halfWidth, halfHeight));
            if (best < 1f) break;
        }
        return best;
    }

    private void runAutopilot(float frameDelta) {
        pilotFrameDelta = frameDelta;
        Bitmap sprite = birdBitmaps[1];
        float margin = settingFixedStepEnabled ? PILOT_MARGIN_FIXED_STEP : PILOT_MARGIN;
        float halfWidth = hitboxHalfWidth() + sprite.getWidth() * settingBirdSize * margin;
        float halfHeight = hitboxHalfHeight() + sprite.getHeight() * settingBirdSize * margin;
        boolean canAct = settingJetpackModeEnabled || clock - lastFlapTime > PILOT_FLAP_COOLDOWN_SEC;
        boolean lift = canAct
                && bestFlightCost(true, halfWidth, halfHeight) < bestFlightCost(false, halfWidth, halfHeight);
        if (settingJetpackModeEnabled) isScreenPressed = lift;
        else if (lift) flap();
    }

    private void gameOver() {
        if (gameState != GameState.PLAYING) return;
        commitMark(MARK_END);
        gameState = GameState.GAME_OVER;
        gameOverTime = clock;
        crashAge = 0f;
        crashX = birdX;
        crashY = birdY;
        throwHat();
        isPaused = false;
        invulnerableTimer = 0f;

        cinematicPhase = 0;
        cameraZoom = 1.0f;
        timeDilation = 1.0f;

        startCrashFlash(1f);
        stopWeatherSounds();
        playSound(soundHit);
        feel(Feel.CRASH);
        triggerShake(5.0f, 0.4f);
        if (filmMode) filmDieIn = 0.3f;
        else postDelayed(playDieSound, 300);

        previousBest = highScore;
        isNewBest = score > highScore;
        if (isNewBest) {
            highScore = score;
            if (!filmMode) prefs.edit().putInt(PREF_HIGH_SCORE, highScore).apply();
        }
        if (!filmMode) {
            saveFilm();
            recordRound();
        }

        if (score >= settingMedalPlatinum) currentMedal = MEDAL_PLATINUM;
        else if (score >= settingMedalGold) currentMedal = MEDAL_GOLD;
        else if (score >= settingMedalSilver) currentMedal = MEDAL_SILVER;
        else if (score >= settingMedalBronze) currentMedal = MEDAL_BRONZE;
        else currentMedal = MEDAL_NONE;

        displayedScore = 0;
        lastScoreTickTime = -1;
        panelFelt = false;
        scoreFeltAt = -1;
    }

    private void recordRound() {
        String assists = roundAssistText();
        int earned = submitRound(prefs, Math.max(score, 0), assists);
        boolean earnedBest = earned != Integer.MIN_VALUE;
        if (earned == -1) {
            SettingsActivity.ActivityLog.add(getContext(), "SCORE", "The saved earned record did not match its seal and was rebuilt from this round");
        }
        String seconds = String.format(Locale.US, "%.1f", Math.max(0.0, clock - roundStartClock));
        StringBuilder round = new StringBuilder("Score ").append(score).append(", best ").append(highScore).append(", ")
                .append(seconds).append("s, ").append(roundFlaps).append(" flaps");
        if (!roundEndCause.isEmpty()) round.append(", ").append(roundEndCause);
        if (!assists.isEmpty()) round.append(", with ").append(assists);
        if (roundFrames > 0 && roundFrameSeconds > 0f) {
            round.append(", ").append(Math.round(roundFrames / roundFrameSeconds)).append(" fps");
            if (roundSlowFrames > 0) {
                round.append(" (").append(roundSlowFrames).append(roundSlowFrames == 1 ? " slow frame" : " slow frames")
                        .append(", worst ").append(Math.round(roundWorstFrame * 1000f)).append(" ms)");
            }
        }
        roundEndCause = "";
        Leaderboard.Replay replay = takeReplay();
        int weekBest = Leaderboard.coinWeekBest(prefs);
        round.append("; ").append(judgeRound(assists, replay));
        claimRound(replay, weekBest);
        SettingsActivity.ActivityLog.add(getContext(), "ROUND", round.toString());
        if (isNewBest) {
            SettingsActivity.ActivityLog.add(getContext(), "BEST", "New high score " + score + " (was " + previousBest + ")"
                    + (assists.isEmpty() ? ", no assists" : ", with " + assists));
        }
        if (earnedBest && earned >= 0) {
            SettingsActivity.ActivityLog.add(getContext(), "BEST", "Best earned by playing is now " + score + " (was " + earned + ")");
        }
    }

    private int fingerprint(int hash, float value) {
        return (hash ^ Float.floatToIntBits(value)) * 0x01000193;
    }

    private int fingerprint(int hash, int value) {
        return (hash ^ value) * 0x01000193;
    }

    private int settingsFingerprint() {
        int h = 0x811C9DC5;
        h = fingerprint(h, settingGameSpeed);
        h = fingerprint(h, settingGravity);
        h = fingerprint(h, settingJumpStrength);
        h = fingerprint(h, settingPipeGap);
        h = fingerprint(h, settingBirdHangDelay);
        h = fingerprint(h, settingPipeSpacing);
        h = fingerprint(h, settingBirdHitbox);
        h = fingerprint(h, settingMovingPipesEnabled ? 1 : 0);
        h = fingerprint(h, settingNoClipEnabled ? 1 : 0);
        h = fingerprint(h, settingUpsideDownEnabled ? 1 : 0);
        h = fingerprint(h, settingReversePipesEnabled ? 1 : 0);
        h = fingerprint(h, settingPipeVariation);
        h = fingerprint(h, settingScoreMultiplier);
        h = fingerprint(h, settingPipeSpeedVariation);
        h = fingerprint(h, settingBirdSize);
        h = fingerprint(h, settingPipeWidth);
        h = fingerprint(h, settingJetpackModeEnabled ? 1 : 0);
        h = fingerprint(h, settingDrunkModeEnabled ? 1 : 0);
        h = fingerprint(h, settingGoldenPipeEnabled ? 1 : 0);
        h = fingerprint(h, settingExtraLives);
        h = fingerprint(h, settingAutopilotEnabled ? 1 : 0);
        h = fingerprint(h, settingFixedStepEnabled ? settingStepRate : 0);
        h = fingerprint(h, settingPixelStepsEnabled ? 1 : 0);
        h = fingerprint(h, settingSpeedRampPercent);
        h = fingerprint(h, settingGapShrinkPercent);
        h = fingerprint(h, settingFixedStepEnabled ? 1 : 0);
        h = fingerprint(h, settingOriginalMotion ? 1 : 0);
        h = fingerprint(h, settingMaxFallSpeed);
        h = fingerprint(h, settingCeilingEnabled ? 1 : 0);
        h = fingerprint(h, settingPixelStepsEnabled ? 1 : 0);
        h = fingerprint(h, settingFlapLimitEnabled ? 1 : 0);
        h = fingerprint(h, settingHitboxShape);
        h = fingerprint(h, settingGapPlacement);
        h = fingerprint(h, settingScorePoint);
        h = fingerprint(h, settingBirdPosition);
        h = fingerprint(h, settingStartHeight);
        h = fingerprint(h, settingShowHitboxes ? 1 : 0);
        h = fingerprint(h, settingWeatherEffect);
        return h;
    }

    private int tuningFingerprint() {
        int h = 0x01000193;
        h = fingerprint(h, gravityPerSec);
        h = fingerprint(h, flapVelocityPerSec);
        h = fingerprint(h, pipeSpeedPerSec);
        h = fingerprint(h, pipeGap);
        h = fingerprint(h, pipeSpacing);
        h = fingerprint(h, rotationDelayThresholdPerSec);
        h = fingerprint(h, gameplayBirdX);
        return h;
    }

    private void sealSettings() {
        settingsSeal = settingsFingerprint() ^ sealKey;
    }

    private void sealTuning() {
        tuningSeal = tuningFingerprint() ^ sealKey;
    }

    private void checkSeals() {
        if ((settingsFingerprint() ^ sealKey) != settingsSeal || (tuningFingerprint() ^ sealKey) != tuningSeal) roundTampered = true;
        if ((scoreCheck ^ scoreKey) != score || (pipesCheck ^ scoreKey) != roundPipes) roundTampered = true;
    }

    private static final String KEY_TWIST = "challengeTwist";
    private static final String KEY_TWIST_DAY = "challengeTwistDay";
    private static final String KEY_COIN_BALANCE = "coinBalance";
    private static final String KEY_COIN_SEEN_DAY = "coinSeenDay";
    private static final String KEY_COIN_EARNED = "coinEarned";
    private static final String KEY_COIN_DAY = "coinDay";
    private static final String KEY_COIN_DONE = "coinDone";
    private static final String KEY_COIN_NEWS_SEEN = "coinNewsSeen";
    private static final String KEY_COIN_TAB = "coinTab";
    private static final String KEY_COIN_KIND = "coinKind";
    private static final String KEY_COIN_ORDERS = "coinOrders";
    private static final int ORDER_RETRIES = 4;
    private static final float WALLET_POLL_SEC = 6f;
    private static final long PENDING_MAX_MS = 5L * 60000L;
    private static final long BUY_MAX_MS = 4L * 60000L;
    private static final float TOAST_SEC = 3.4f;
    private static final float COIN_OPEN_SEC = 0.42f;
    private static final float COIN_CLOSE_SEC = 0.2f;
    private static final float CONFIRM_SEC = 3f;
    private static final float COIN_SWITCH_SEC = 0.36f;
    private static final float COIN_NOTE_SEC = 4f;
    private static final int SHAPE_PHONE = 0;
    private static final int SHAPE_TABLET = 1;
    private static final int SHAPE_WIDE = 2;
    private static final String[] COIN_TABS = {"DAILY", "SHOP"};
    private static final String[] CHECKING_LABELS = {"CHECKING.", "CHECKING..", "CHECKING..."};
    private static final float DEMO_BEAT_SEC = 0.7f;
    private static final int[] DEMO_WINGS = {0, 1, 2, 1, 0, 1, 2, 1};
    private static final int[] CONFETTI = {0xFFF0503C, 0xFFFCE36A, 0xFF86D33A, 0xFF7CC8FF, 0xFFFF9CC0, 0xFFFFFFFF};
    private static final int COIN_GOLD = 0xFFFFC93C;
    private static final int[] TIER_COLORS = {0xFF5DBB4A, 0xFFF5A623, 0xFFE0533D, 0xFF8A4FE0};
    private static final int HIT_CLOSE = 1;
    private static final int HIT_TAB = 2;
    private static final int HIT_KIND = 3;
    private static final int HIT_PLAY = 4;
    private static final int HIT_STOP = 5;
    private static final int HIT_ITEM = 6;
    private static final int HIT_ACTION = 7;
    private static final int HIT_GROUP = 8;
    private static final int HIT_MINE = 9;
    private static final int HIT_SHUFFLE = 10;

    private long today() {
        return Challenges.day(Leaderboard.now());
    }

    private void readTwist() {
        Map<String, ?> all = prefs.getAll();
        Object twist = all.get(KEY_TWIST);
        Object day = all.get(KEY_TWIST_DAY);
        int value = twist instanceof Integer ? (Integer) twist : -1;
        long when = day instanceof Long ? (Long) day : day instanceof Integer ? (Integer) day : -1L;
        if (value <= Challenges.ANY || value >= Challenges.TWIST_NAMES.length || when != today()) {
            challengeTwist = -1;
            challengeTwistDay = -1L;
            if (twist != null) prefs.edit().remove(KEY_TWIST).remove(KEY_TWIST_DAY).apply();
            return;
        }
        challengeTwist = value;
        challengeTwistDay = when;
    }

    private Map<String, ?> playPrefs() {
        Map<String, ?> all = prefs.getAll();
        if (filmMode || challengeTwist <= Challenges.ANY) return all;
        Map<String, Object> merged = new HashMap<>(all);
        merged.putAll(Challenges.overlay(challengeTwist));
        return merged;
    }

    private Challenges.Goal[] todayGoals(long day) {
        Challenges.Goal[] picked = Challenges.forDay(day);
        if (wallet != null && wallet.day == day && wallet.goals != null) {
            for (int i = 0; i < Challenges.TIERS; i++) {
                if (wallet.goals[i] == null) continue;
                Challenges.Goal goal = Challenges.find(wallet.goals[i]);
                picked[i] = goal != null && goal.tier == i ? goal : null;
            }
        }
        return picked;
    }

    private void loadCoinCache() {
        if (coinCacheLoaded) return;
        coinCacheLoaded = true;
        Map<String, ?> all = prefs.getAll();
        Object seen = all.get(KEY_COIN_SEEN_DAY);
        Object balance = all.get(KEY_COIN_BALANCE);
        Object day = all.get(KEY_COIN_DAY);
        Object done = all.get(KEY_COIN_DONE);
        coinSeenDayCache = seen instanceof Long ? (Long) seen : Long.MIN_VALUE;
        coinBalanceCache = balance instanceof Integer ? (Integer) balance : 0;
        coinDoneDayCache = day instanceof Long ? (Long) day : Long.MIN_VALUE;
        coinDoneCache = done instanceof Integer ? (Integer) done : 0;
    }

    private boolean goalDone(long day, int slot) {
        if (wallet != null && wallet.day == day) return wallet.doneFor(day, slot);
        loadCoinCache();
        return coinDoneDayCache == day && (coinDoneCache & (1 << slot)) != 0;
    }

    private int goalProgress(long day, int slot) {
        return wallet != null ? wallet.progressFor(day, slot) : 0;
    }

    private boolean coinsOn() {
        return settingShowCoins && Leaderboard.coinsReady() && !filmMode && !appOutdated;
    }

    private boolean challengeRoundPossible() {
        if (!coinsOn() || !settingDailyChallenges) return false;
        long day = today();
        Challenges.Goal[] goals = todayGoals(day);
        Map<String, ?> current = null;
        for (int i = 0; i < Challenges.TIERS; i++) {
            if (goals[i] == null || goalDone(day, i)) continue;
            if (current == null) current = playPrefs();
            if (Challenges.fits(goals[i], current)) return true;
        }
        return false;
    }

    private void claimRound(Leaderboard.Replay replay, int weekBest) {
        boolean wanted = roundChallenge;
        roundChallenge = false;
        if (!wanted || filmMode) return;
        checkSeals();
        Map<String, ?> current = playPrefs();
        boolean fair = SettingsActivity.fairPlayMode(current) != FAIR_NONE;
        boolean clean = !roundTampered && score == roundPipes && roundLivesUsed == 0 && roundGoldenPoints == 0 && score >= 1;
        if (fair && clean) Leaderboard.noteCoinWeekBest(prefs, score);
        if (replay == null || !clean) return;
        long day = today();
        Challenges.Goal[] goals = todayGoals(day);
        int mask = 0;
        for (int i = 0; i < Challenges.TIERS; i++) {
            Challenges.Goal goal = goals[i];
            if (goal == null || goalDone(day, i) || !Challenges.fits(goal, current)) continue;
            int before = goalProgress(day, i);
            int after = Challenges.advance(goal, before, score, roundActiveSeconds + 0.5, roundFlaps, weekBest);
            if (after > before) mask |= 1 << i;
        }
        if (mask == 0) return;
        int twist = Challenges.twistOf(current);
        boolean classic = twist >= 0 && Challenges.modeOf(twist, current) == FAIR_CLASSIC;
        final int sent = mask;
        pendingMask |= mask;
        pendingSince = SystemClock.uptimeMillis();
        pendingServerTime = Leaderboard.now();
        walletPollSec = 0f;
        if (roundFairMode == FAIR_NONE) boardStatusText = "Challenge run sent to be checked";
        Leaderboard.claim(getContext(), score, classic, replay, this::post, (status, error) -> {
            if (Leaderboard.VERIFYING.equals(status)) {
                pendingSince = SystemClock.uptimeMillis();
                walletPollSec = WALLET_POLL_SEC * 0.5f;
            } else {
                pendingMask &= ~sent;
                if (roundFairMode == FAIR_NONE && error != null) boardStatusText = "Challenge run not sent: " + error.substring(0, 1).toLowerCase(Locale.US) + error.substring(1);
            }
        });
    }

    private void startTwist(int twist) {
        if (twist <= Challenges.ANY) {
            endTwist(false);
            return;
        }
        if (twist == challengeTwist) return;
        prefs.edit().putInt(KEY_TWIST, twist).putLong(KEY_TWIST_DAY, today()).apply();
        coinBlockedAge = 99f;
        if (gameState == GameState.HOME) resetGame();
        else refreshLook();
        SettingsActivity.ActivityLog.add(getContext(), "SETTINGS", "Challenge setup on: " + Challenges.TWIST_NAMES[twist]);
    }

    private void refreshLook() {
        int weather = settingWeatherEffect;
        loadSettings();
        if (gameState != GameState.PLAYING && weather != settingWeatherEffect) {
            updateWeatherSounds();
            weatherSystem.setWeatherType(settingWeatherEffect);
            weatherSystem.setHeavyRain(false);
        }
    }

    private void endTwist(boolean announce) {
        if (challengeTwist <= Challenges.ANY && !prefs.getAll().containsKey(KEY_TWIST)) return;
        int was = challengeTwist;
        prefs.edit().remove(KEY_TWIST).remove(KEY_TWIST_DAY).apply();
        challengeTwist = -1;
        coinBlockedAge = 99f;
        if (gameState == GameState.HOME) resetGame();
        else refreshLook();
        if (was > Challenges.ANY) {
            SettingsActivity.ActivityLog.add(getContext(), "SETTINGS", "Challenge setup off: " + Challenges.TWIST_NAMES[was]);
            if (announce) showToast(Challenges.TWIST_NAMES[was] + " is off", "Your own settings are back", false);
        }
    }

    private boolean twistStillWanted() {
        if (challengeTwist <= Challenges.ANY) return false;
        long day = today();
        if (challengeTwistDay != day) return false;
        Challenges.Goal[] goals = todayGoals(day);
        for (int i = 0; i < Challenges.TIERS; i++) {
            if (goals[i] != null && goals[i].twist == challengeTwist && !goalDone(day, i)) return true;
        }
        return wallet == null;
    }

    private void loadWallet() {
        if (!coinsOn() || walletLoading) return;
        walletLoading = true;
        walletTried = true;
        final int mark = walletMark;
        Leaderboard.fetchWallet(getContext(), this::post, (fresh, error) -> {
            walletLoading = false;
            if (fresh == null) {
                walletOffline = true;
                return;
            }
            walletOffline = false;
            if (wallet != null && mark != walletMark) {
                loadWallet();
                return;
            }
            takeWallet(fresh);
        });
    }

    private void takeWallet(Leaderboard.Wallet fresh) {
        Leaderboard.Wallet old = wallet;
        serverBalance = fresh.balance;
        boolean arrived = mergeOrders(fresh);
        if (old != null && styleDirty) fresh.style = old.style.clone();
        wallet = fresh;
        Leaderboard.keepBirdLook(getContext(), fresh.style);
        loadBirdLook();
        Map<String, ?> all = prefs.getAll();
        int knownEarned = all.get(KEY_COIN_EARNED) instanceof Integer ? (Integer) all.get(KEY_COIN_EARNED) : -1;
        SharedPreferences.Editor editor = prefs.edit().putInt(KEY_COIN_BALANCE, fresh.balance).putInt(KEY_COIN_EARNED, fresh.earned);
        if (fresh.day >= 0) editor.putLong(KEY_COIN_DAY, fresh.day).putInt(KEY_COIN_DONE, fresh.doneMask);
        editor.apply();
        loadCoinCache();
        coinBalanceCache = fresh.balance;
        if (fresh.day >= 0) {
            coinDoneDayCache = fresh.day;
            coinDoneCache = fresh.doneMask;
        }
        if (fresh.newsTime >= pendingServerTime - 60000L && pendingMask != 0 && fresh.newsTime > 0) pendingMask = 0;
        int gained = knownEarned >= 0 ? fresh.earned - knownEarned : 0;
        if (gained > 0) {
            boolean all3 = fresh.day == today() && (fresh.doneMask & Challenges.MAIN) == Challenges.MAIN
                    && (old == null || (old.doneMask & Challenges.MAIN) != Challenges.MAIN || old.day != fresh.day);
            showToast("+" + gained + " FLIGHT COINS", all3 ? "All three done! " + fresh.streakFor(Challenges.streakDay(today())) + " day streak" : "Challenge complete!", true);
            playSound(soundPoint);
            feel(Feel.BEST);
        } else if (!fresh.newsOk && fresh.newsTime >= pendingServerTime - 60000L && fresh.newsTime > 0 && (old == null || old.newsTime != fresh.newsTime)) {
            showToast("RUN NOT COUNTED", fresh.newsWhy.isEmpty() ? "The checker couldn't confirm it" : "The checker said " + fresh.newsWhy, false);
        }
        Object newsSeen = all.get(KEY_COIN_NEWS_SEEN);
        long seenNews = newsSeen instanceof Long ? (Long) newsSeen : 0L;
        if (fresh.newsTime > seenNews) {
            prefs.edit().putLong(KEY_COIN_NEWS_SEEN, fresh.newsTime).apply();
            if (!fresh.unlocked.isEmpty()) {
                for (String id : fresh.unlocked.split(",")) {
                    Shop.Item item = Shop.item(id);
                    if (item == null || !fresh.owned.contains(id)) continue;
                    showToast("UNLOCKED " + item.name.toUpperCase(Locale.US), "Earned for " + item.goal().toLowerCase(Locale.US), true);
                    playSound(soundPoint);
                    feel(Feel.BEST);
                }
            }
        }
        if (arrived) sendStyle();
        sendOrder();
        if (challengeTwist > Challenges.ANY && !twistStillWanted() && (gameState == GameState.HOME || gameState == GameState.PANEL_SLIDING)) {
            endTwist(true);
        }
    }

    private boolean mergeOrders(Leaderboard.Wallet fresh) {
        boolean restored = !ordersRead;
        if (restored) {
            ordersRead = true;
            Object saved = prefs.getAll().get(KEY_COIN_ORDERS);
            if (saved instanceof String) {
                for (String id : ((String) saved).split(",")) {
                    Shop.Item item = Shop.item(id);
                    if (item != null && !item.earned()) orders.put(id, item.price);
                }
            }
        }
        if (orders.isEmpty()) return false;
        boolean arrived = false;
        List<String> lost = new ArrayList<>();
        for (String id : new ArrayList<>(orders.keySet())) {
            Shop.Item item = Shop.item(id);
            int price = orders.get(id);
            boolean refused = id.equals(orderQueued) && fresh.boughtItem.equals(id) && !fresh.boughtOk && fresh.boughtTime >= orderSince - 5000L;
            if (fresh.owned.contains(id)) {
                orders.remove(id);
                arrived = true;
                if (id.equals(orderQueued)) orderQueued = null;
            } else if (item == null || refused || fresh.balance < price) {
                orders.remove(id);
                lost.add(id);
                if (id.equals(orderQueued)) orderQueued = null;
                continue;
            } else {
                fresh.balance -= price;
                fresh.owned.add(id);
            }
            if (restored) {
                fresh.style[item.kind] = id;
                styleDirty = true;
            }
        }
        saveOrders();
        for (String id : lost) {
            Shop.Item item = Shop.item(id);
            if (item == null) continue;
            if (wallet != null && styleDirty && id.equals(wallet.style[item.kind])) wallet.style[item.kind] = null;
            if (!restored) orderNews(item, "You need more Flight Coins");
        }
        return arrived || !lost.isEmpty();
    }

    private void saveOrders() {
        StringBuilder text = new StringBuilder();
        for (String id : orders.keySet()) text.append(text.length() > 0 ? "," : "").append(id);
        if (text.length() == 0) prefs.edit().remove(KEY_COIN_ORDERS).apply();
        else prefs.edit().putString(KEY_COIN_ORDERS, text.toString()).apply();
    }

    private void orderNews(Shop.Item item, String why) {
        feel(Feel.REJECT);
        if (coinOpen && !coinClosing && coinTab == 1) setCoinNote(item.name + " refunded. " + why);
        else showToast(item.name.toUpperCase(Locale.US) + " REFUNDED", why, false);
    }

    private void placeOrder(Shop.Item item) {
        orders.put(item.id, item.price);
        saveOrders();
        walletMark++;
        wallet.balance = Math.max(0, wallet.balance - item.price);
        wallet.owned.add(item.id);
        String[] style = wallet.style.clone();
        style[item.kind] = item.id;
        equipStyle(style);
        sendOrder();
    }

    private void sendOrder() {
        if (orderBusy || orderQueued != null || orderWait > 0f || orders.isEmpty() || wallet == null) return;
        final String id = orders.keySet().iterator().next();
        final Shop.Item item = Shop.item(id);
        if (item == null) {
            orders.remove(id);
            return;
        }
        orderBusy = true;
        Leaderboard.buy(getContext(), id, item.price, serverBalance, this::post, (fresh, error) -> {
            orderBusy = false;
            walletMark++;
            if (error != null) {
                if (Leaderboard.NO_CONNECTION.equals(error) && orderTries < ORDER_RETRIES) {
                    orderTries++;
                    orderWait = 2.5f * orderTries;
                    return;
                }
                orderTries = 0;
                refundOrder(item, error);
                return;
            }
            orderTries = 0;
            if (fresh != null) {
                takeWallet(fresh);
                return;
            }
            if (!orders.containsKey(id)) return;
            orderQueued = id;
            orderSince = Leaderboard.now();
            walletPollSec = WALLET_POLL_SEC * 0.4f;
            if (styleDirty) sendStyle();
        });
    }

    private void refundOrder(Shop.Item item, String why) {
        if (orders.remove(item.id) == null || wallet == null) return;
        saveOrders();
        wallet.owned.remove(item.id);
        wallet.balance += item.price;
        if (item.id.equals(wallet.style[item.kind])) {
            String[] style = wallet.style.clone();
            style[item.kind] = null;
            equipStyle(style);
        }
        orderNews(item, why);
        sendOrder();
    }

    private String balanceLabel() {
        int value = coinShown < 0f ? shownBalance() : Math.round(coinShown);
        if (value != coinLabelValue) {
            coinLabelValue = value;
            coinLabel = String.format(Locale.US, "%,d", value);
        }
        return coinLabel;
    }

    private int shownBalance() {
        if (wallet == null) {
            loadCoinCache();
            return coinBalanceCache;
        }
        return wallet.balance;
    }

    private void showToast(String title, String text, boolean coin) {
        if (!settingShowCoins) return;
        if (toastAge < TOAST_SEC && toastTitle != null) {
            if (toastQueue.size() < 4) toastQueue.add(new String[] {title, text, coin ? "1" : ""});
            return;
        }
        toastTitle = title;
        toastText = text;
        toastCoin = coin;
        toastAge = 0f;
    }

    private void equipStyle(String[] style) {
        if (wallet == null) return;
        wallet.style = style.clone();
        Leaderboard.keepBirdLook(getContext(), wallet.style);
        loadBirdLook();
        boardStaleMask = 0xF;
        styleDirty = true;
        walletMark++;
        sendStyle();
    }

    private void sendStyle() {
        if (wallet == null || !styleDirty) return;
        if (styleBusy) {
            styleAgain = true;
            return;
        }
        String[] style = wallet.style.clone();
        boolean waiting = false;
        for (int i = 0; i < style.length; i++) {
            if (style[i] == null || !orders.containsKey(style[i])) continue;
            style[i] = null;
            waiting = true;
        }
        if (waiting && orderQueued == null) return;
        final boolean partial = waiting;
        styleBusy = true;
        Leaderboard.equip(getContext(), style, this::post, (status, error) -> {
            styleBusy = false;
            walletMark++;
            if (styleAgain) {
                styleAgain = false;
                sendStyle();
                return;
            }
            if (!partial) styleDirty = false;
            if (error != null) setCoinNote("Couldn't save your style: " + error);
        });
    }

    private void setCoinNote(String note) {
        coinNote = note == null ? "" : note;
        coinNoteAge = 0f;
    }

    private void animateCoins(float deltaTime) {
        float step = Math.min(0.1f, Math.max(0f, deltaTime));
        coinTime = (coinTime + step) % 3600f;
        if (toastAge < TOAST_SEC) {
            if (!((gameState == GameState.PLAYING && !isPaused) || gameState == GameState.WAITING)) toastAge += step;
        } else if (!toastQueue.isEmpty()) {
            String[] next = toastQueue.poll();
            toastTitle = next[0];
            toastText = next[1];
            toastCoin = !next[2].isEmpty();
            toastAge = 0f;
        }
        coinBlockedAge += step;
        if (coinOpen) {
            coinOpenAge = Math.min(10f, coinOpenAge + step);
            coinSwitchAge = Math.min(10f, coinSwitchAge + step);
            stall.step(step);
            coinPill += (coinTab - coinPill) * Math.min(1f, step * 16f);
            if (Math.abs(coinTab - coinPill) < 0.002f) coinPill = coinTab;
            for (int i = 0; i < Challenges.TIERS; i++) {
                coinBars[i] += (coinBarTargets[i] - coinBars[i]) * Math.min(1f, step * 5f);
                if (Math.abs(coinBarTargets[i] - coinBars[i]) < 0.001f) coinBars[i] = coinBarTargets[i];
                if (coinDonePop[i] < 1f) coinDonePop[i] += step;
            }
        }
        int balanceNow = shownBalance();
        if (coinShown < 0f) {
            coinShown = balanceNow;
        } else if (coinShown != balanceNow) {
            if (balanceNow > coinShown + 0.5f && coinBump >= 0.5f) coinBump = 0f;
            coinShown += (balanceNow - coinShown) * Math.min(1f, step * 4f);
            if (Math.abs(balanceNow - coinShown) < 0.5f) coinShown = balanceNow;
        }
        if (coinBump < 1f) coinBump += step;
        twistCheckSec += step;
        if (twistCheckSec >= 0.5f) {
            twistCheckSec = 0f;
            if (challengeTwist > Challenges.ANY && wallet != null && (gameState == GameState.HOME || gameState == GameState.PANEL_SLIDING)
                    && !coinOpen && !twistStillWanted()) {
                endTwist(true);
            }
        }
        if (coinNoteAge < COIN_NOTE_SEC) coinNoteAge += step;
        float press = coinBtnTarget > coinBtnProgress ? 14f : 10f;
        coinBtnProgress += (coinBtnTarget - coinBtnProgress) * Math.min(1f, step * press);
        updateBtnProgress += (updateBtnTarget - updateBtnProgress) * Math.min(1f, step * (updateBtnTarget > updateBtnProgress ? 14f : 10f));
        updateAge = updateLabel == null || gameState != GameState.HOME ? 0f : Math.min(9f, updateAge + step);
        stepMenuFocus(step);
        if (!configAsked && !filmMode && gameState == GameState.HOME) {
            configAsked = true;
            refreshUpdateState();
            Leaderboard.fetchConfig(getContext(), this::post, this::refreshUpdateState);
        }
        if (appOutdated && !updateAsked && !filmMode && boardHost != null && gameState == GameState.HOME && !nameOverlayOpen && !boardOpen && !coinOpen
                && !physicsPending() && boardHost.askUpdate(updateName)) {
            updateAsked = true;
        }
        long now = SystemClock.uptimeMillis();
        if (pendingMask != 0 && now - pendingSince > PENDING_MAX_MS) pendingMask = 0;
        if (orderWait > 0f) {
            orderWait -= step;
            if (orderWait <= 0f) sendOrder();
        }
        boolean slowOrder = pendingMask == 0 && orderQueued != null && Leaderboard.now() - orderSince > BUY_MAX_MS;
        boolean watching = pendingMask != 0 || orderQueued != null;
        if (watching && coinsOn()) {
            walletPollSec += step;
            if (walletPollSec >= (slowOrder ? WALLET_POLL_SEC * 8f : WALLET_POLL_SEC) && !walletLoading) {
                walletPollSec = 0f;
                loadWallet();
            }
        }
        if (challengeTwist > Challenges.ANY && (gameState == GameState.HOME || gameState == GameState.PANEL_SLIDING)
                && (challengeTwistDay != today() || !settingShowCoins)) {
            endTwist(settingShowCoins);
        }
        if (coinOpen) {
            if (coinClosing) {
                coinAnim -= step / COIN_CLOSE_SEC;
                if (coinAnim <= 0f) {
                    Skies.trim(wornSky == null ? -1 : wornSky.effect);
                    warmed = 0;
                    coinOpen = false;
                    coinClosing = false;
                    coinAnim = 0f;
                    coinPressAction = 0;
                    if (boardHost != null && !boardOpen) boardHost.boardVisible(false);
                }
            } else if (coinAnim < 1f) {
                coinAnim = Math.min(1f, coinAnim + step / COIN_OPEN_SEC);
            }
        }
    }

    private void openCoins() {
        if (!coinsOn()) return;
        if (!coinTabsRestored) {
            coinTabsRestored = true;
            Map<String, ?> all = prefs.getAll();
            Object tab = all.get(KEY_COIN_TAB);
            Object kind = all.get(KEY_COIN_KIND);
            if (tab instanceof Integer) coinTab = Math.max(0, Math.min(1, (Integer) tab));
            if (kind instanceof Integer) coinKind = Math.max(0, Math.min(Shop.KINDS.length() - 1, (Integer) kind));
        }
        coinOpen = true;
        coinClosing = false;
        coinAnim = 0f;
        coinNote = "";
        coinNoteAge = 99f;
        coinBlockedAge = 99f;
        long day = today();
        loadCoinCache();
        if (coinSeenDayCache != day) prefs.edit().putLong(KEY_COIN_SEEN_DAY, day).apply();
        coinSeenDayCache = day;
        coinOpenAge = 0f;
        coinSwitchAge = 99f;
        coinPill = coinTab;
        for (int i = 0; i < Challenges.TIERS; i++) {
            coinBars[i] = 0f;
            coinBarTargets[i] = 0f;
            coinDonePop[i] = 99f;
        }
        coinDoneSeen = -1;
        coinPressAction = 0;
        coinPressArg = -1;
        coinFocusAction = 0;
        coinFocusArg = -1;
        coinKeyFocus = false;
        coinPressOutside = false;
        coinSample = sampleEntry();
        Skies.stock();
        stall.enter();
        loadWallet();
    }

    private Leaderboard.Entry sampleEntry() {
        Leaderboard.Entry entry = new Leaderboard.Entry();
        String name = Leaderboard.name(prefs);
        entry.name = name.isEmpty() ? "You" : name;
        entry.uid = Leaderboard.uid(prefs);
        entry.score = Math.max(1, Math.max(highScore, Leaderboard.best(prefs)));
        return entry;
    }

    private void closeCoins() {
        if (!coinOpen || coinClosing) return;
        coinClosing = true;
        coinPressAction = 0;
    }

    boolean closeCoinsIfOpen() {
        if (!coinOpen) return false;
        closeCoins();
        return true;
    }

    private boolean coinDot() {
        if (!coinsOn()) return false;
        loadCoinCache();
        return coinSeenDayCache != today();
    }

    private void ensureBoardPaints() {
        if (boardPaint == null) boardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (boardTextPaint == null) {
            boardTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            Typeface face = null;
            try {
                face = ResourcesCompat.getFont(getContext(), R.font.flappy_font);
            } catch (RuntimeException ignored) {
            }
            boardTextPaint.setTypeface(face != null ? face : Typeface.DEFAULT_BOLD);
        }
        if (lookPaint == null) lookPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    }

    private void coinHit(float left, float top, float right, float bottom, int action, int arg) {
        if (coinGhost) return;
        float[] hit;
        if (coinHitCount < coinHits.size()) {
            hit = coinHits.get(coinHitCount);
        } else {
            hit = new float[6];
            coinHits.add(hit);
        }
        hit[0] = left;
        hit[1] = top;
        hit[2] = right;
        hit[3] = bottom;
        hit[4] = action;
        hit[5] = arg;
        coinHitCount++;
    }

    private float[] coinHitAt(int x, int y) {
        for (int i = coinHitCount - 1; i >= 0; i--) {
            float[] hit = coinHits.get(i);
            if (x < hit[0] || x > hit[2] || y < hit[1] || y > hit[3]) continue;
            if (hit[4] == HIT_ITEM && !stall.shelves.contains(x, y)) continue;
            return hit;
        }
        return null;
    }

    private float[] coinHitOf(int action, int arg) {
        for (int i = 0; i < coinHitCount; i++) {
            float[] hit = coinHits.get(i);
            if ((int) hit[4] == action && (int) hit[5] == arg) return hit;
        }
        return null;
    }

    private float[] coinFocusHit() {
        return coinFocusAction == 0 ? null : coinHitOf(coinFocusAction, coinFocusArg);
    }

    private void drawCoinFocus(Canvas canvas, float unit) {
        if (!coinKeyFocus || coinFocusAction == HIT_ITEM) return;
        float[] focus = coinFocusHit();
        if (focus == null) return;
        float px = pixelOf(unit);
        float gap = px * (1.5f + (float) Math.sin(coinTime * 6f));
        pixelCorners(canvas, focus[0] - gap, focus[1] - gap, focus[2] + gap, focus[3] + gap, px, BOARD_ORANGE);
    }

    private boolean hoverHit(int action, int arg) {
        if (!hasMouse || hoverX < 0f || coinPressAction != 0 || stall.dragging) return false;
        float[] hit = coinHitAt((int) hoverX, (int) hoverY);
        return hit != null && (int) hit[4] == action && (int) hit[5] == arg;
    }

    private boolean pressedHit(int action, int arg) {
        return coinPressAction == action && coinPressArg == arg;
    }

    private static float pixelOf(float unit) {
        return Math.max(1f, Math.round(unit * 0.9f));
    }

    private static float backOut(float t, float back) {
        float x = Math.max(0f, Math.min(1f, t)) - 1f;
        return 1f + (back + 1f) * x * x * x + back * x * x;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private void pixelRound(Canvas canvas, RectF shape, float radius, Paint paint) {
        Pixels.round(canvas, shape, radius, pixelOf(baseBoardUnit()), paint);
    }

    private void lift(Canvas canvas, float left, float top, float right, float bottom, float reach, float strength) {
        if (uiLit) gleam.shadow(canvas, left, top, right, bottom, reach, strength * boardAlpha);
    }

    private void polish(Canvas canvas, float left, float top, float right, float bottom, float strength) {
        if (uiLit) gleam.gloss(canvas, left, top, right, bottom, strength * boardAlpha);
    }

    private void lookLit() {
        uiLit = light != null && !filmMode && light.lit() && lightLook.menus;
        if (!uiLit) return;
        if (gleam == null) gleam = new Gleam();
        if (gleam.idle()) {
            int cell = Math.max(1, Math.round(scale));
            for (Bitmap art : new Bitmap[] {titleBitmap, playButtonBitmap, scoreButtonBitmap, rateButtonBitmap, settingsButtonBitmap, getReadyBitmap, gameOverBitmap, scorePanelBitmap, newLabelBitmap, tutorialBitmap, copyrightBitmap}) gleam.warm(art, cell);
            for (Bitmap art : medalBitmaps) gleam.warm(art, cell);
            for (Bitmap art : numberBitmaps) gleam.warm(art, cell);
            for (Bitmap art : panelNumberBitmaps) gleam.warm(art, cell);
        }
        float flash = Math.min(1f, weatherSystem.lightningIntensity * Math.min(1f, lightLook.flash));
        float dull = 1f - 0.12f * lightStorm - 0.04f * lightWet;
        int red = Math.round((255f - 38f * lightNight) * dull / 6f) * 6, green = Math.round((253f - 28f * lightNight) * dull / 6f) * 6, blue = Math.round((246f + 4f * lightNight) * dull / 6f) * 6;
        int more = Math.round(flash * 8f) * 7;
        int key = Math.min(255, red) << 24 | Math.min(255, green) << 16 | Math.min(255, blue) << 8 | more;
        if (key == uiTintKey && uiTint != null) return;
        uiTintKey = key;
        uiTint = uiTints.get(key);
        if (uiTint != null) return;
        if (uiTints.size() > 96) uiTints.clear();
        uiTint = new LightingColorFilter(Color.rgb(Math.min(255, red), Math.min(255, green), Math.min(255, blue)), Color.rgb(more, more, Math.min(255, more + more / 5)));
        uiTints.put(key, uiTint);
    }

    private void picture(Canvas canvas, Bitmap art, Rect from, RectF to, Paint paint, float cast) {
        if (!uiLit) {
            canvas.drawBitmap(art, from, to, paint);
            return;
        }
        gleam.sprite(canvas, art, from, to, paint, uiTint, scale, cast, lightNight);
    }

    private void sweep(Canvas canvas, Bitmap art, RectF to, float every, float shift, float strength) {
        if (!uiLit) return;
        float at = ((lastFrameTimeNanos / 1000000L % 3600000L) / 1000f + shift) % every;
        if (at < 0.95f) gleam.sweep(canvas, art, to, at / 0.95f, strength);
    }

    private static final class Gleam {
        private static final int SOFT = 64, EDGE = 28;
        private final Bitmap soft, fade, glow, band, room;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint sharp = new Paint();
        private final Paint over = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Rect from = new Rect();
        private final RectF to = new RectF();
        private final Matrix turn = new Matrix();
        private final ConcurrentHashMap<Bitmap, Bitmap> relit = new ConcurrentHashMap<>(), shades = new ConcurrentHashMap<>();
        private final HashSet<Bitmap> asked = new HashSet<>();
        private final ExecutorService worker = Executors.newSingleThreadExecutor();

        Gleam() {
            over.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
            int[] dots = new int[SOFT * SOFT];
            for (int y = 0; y < SOFT; y++) {
                for (int x = 0; x < SOFT; x++) {
                    float dx = Math.max(0f, Math.abs(x + 0.5f - SOFT / 2f) - 4f) / EDGE, dy = Math.max(0f, Math.abs(y + 0.5f - SOFT / 2f) - 4f) / EDGE;
                    float out = Math.max(0f, 1f - (float) Math.sqrt(dx * dx + dy * dy));
                    dots[y * SOFT + x] = Math.round(255f * out * out * (3f - 2f * out)) << 24;
                }
            }
            soft = Bitmap.createBitmap(dots, SOFT, SOFT, Bitmap.Config.ARGB_8888);
            int[] column = new int[4 * 64];
            for (int y = 0; y < 64; y++) {
                float v = (y + 0.5f) / 64f;
                int color = v < 0.5f ? Math.round(120f * (float) Math.pow(1f - v * 2f, 1.6f)) << 24 | 0xFFFFFF : Math.round(74f * (float) Math.pow(v * 2f - 1f, 1.5f)) << 24 | 0x1A0E24;
                for (int x = 0; x < 4; x++) column[y * 4 + x] = color;
            }
            fade = Bitmap.createBitmap(column, 4, 64, Bitmap.Config.ARGB_8888);
            for (int y = 0; y < SOFT; y++) {
                for (int x = 0; x < SOFT; x++) {
                    float dx = (x + 0.5f) / SOFT * 2f - 1f, dy = (y + 0.5f) / SOFT * 2f - 1f;
                    float out = Math.max(0f, 1f - (float) Math.sqrt(dx * dx + dy * dy));
                    dots[y * SOFT + x] = Math.round(255f * out * out) << 24 | 0xFFFFFF;
                }
            }
            glow = Bitmap.createBitmap(dots, SOFT, SOFT, Bitmap.Config.ARGB_8888);
            int[] line = new int[64 * 4];
            for (int x = 0; x < 64; x++) {
                float u = Math.abs((x + 0.5f) / 32f - 1f);
                int color = Math.round(235f * (float) Math.pow(1f - u, 2.2f)) << 24 | 0xFFFBEA;
                for (int y = 0; y < 4; y++) line[y * 64 + x] = color;
            }
            band = Bitmap.createBitmap(line, 64, 4, Bitmap.Config.ARGB_8888);
            for (int y = 0; y < SOFT; y++) {
                for (int x = 0; x < SOFT; x++) {
                    float dx = (x + 0.5f) / SOFT * 2f - 1f, dy = (y + 0.5f) / SOFT;
                    float lamp = Math.max(0f, 1f - (float) Math.sqrt(dx * dx * 0.8f + dy * dy * 2.2f));
                    float dark = Math.min(1f, Math.max(0f, dx * dx * 0.55f + (dy - 0.35f) * (dy - 0.35f) * 1.25f - 0.12f));
                    int shine = Math.round(92f * lamp * lamp), deep = Math.round(108f * dark);
                    dots[y * SOFT + x] = shine > deep ? shine << 24 | 0xFFF2C8 : deep << 24 | 0x24122E;
                }
            }
            room = Bitmap.createBitmap(dots, SOFT, SOFT, Bitmap.Config.ARGB_8888);
        }

        boolean idle() {
            return asked.isEmpty();
        }

        void forget() {
            asked.clear();
            relit.clear();
            shades.clear();
        }

        void warm(final Bitmap art, final int cell) {
            if (art == null || !asked.add(art)) return;
            if (asked.size() > 160) forget();
            worker.execute(() -> {
                try {
                    if (art.isRecycled()) return;
                    Bitmap shade = makeShade(art), made = makeRelit(art, cell);
                    shades.put(art, shade);
                    relit.put(art, made);
                } catch (OutOfMemoryError | RuntimeException e) {
                    Log.w(TAG, "Relight: " + e);
                }
            });
        }

        void stop() {
            worker.shutdownNow();
        }

        void shadow(Canvas canvas, float left, float top, float right, float bottom, float reach, float strength) {
            if (strength <= 0.01f || right <= left || bottom <= top) return;
            paint.setColorFilter(null);
            paint.setAlpha(Math.round(150f * Math.min(1f, strength)));
            float in = Math.min(reach * 0.75f, Math.min(right - left, bottom - top) / 2f);
            float x0 = left - reach, x1 = left + in, x2 = right - in, x3 = right + reach, y0 = top - reach * 0.55f, y1 = top + in, y2 = bottom - in, y3 = bottom + reach * 1.35f;
            patch(canvas, 0, 0, x0, y0, x1, y1);
            patch(canvas, 1, 0, x1, y0, x2, y1);
            patch(canvas, 2, 0, x2, y0, x3, y1);
            patch(canvas, 0, 1, x0, y1, x1, y2);
            patch(canvas, 2, 1, x2, y1, x3, y2);
            patch(canvas, 0, 2, x0, y2, x1, y3);
            patch(canvas, 1, 2, x1, y2, x2, y3);
            patch(canvas, 2, 2, x2, y2, x3, y3);
        }

        private void patch(Canvas canvas, int column, int row, float left, float top, float right, float bottom) {
            if (right - left < 0.5f || bottom - top < 0.5f) return;
            from.set(column == 0 ? 0 : column == 1 ? EDGE + 3 : EDGE + 8, row == 0 ? 0 : row == 1 ? EDGE + 3 : EDGE + 8,
                    column == 0 ? EDGE : column == 1 ? EDGE + 5 : SOFT, row == 0 ? EDGE : row == 1 ? EDGE + 5 : SOFT);
            to.set(left, top, right, bottom);
            canvas.drawBitmap(soft, from, to, paint);
        }

        void gloss(Canvas canvas, float left, float top, float right, float bottom, float strength) {
            if (strength <= 0.01f || right <= left || bottom <= top) return;
            paint.setColorFilter(null);
            paint.setAlpha(Math.round(255f * Math.min(1f, strength)));
            to.set(left, top, right, bottom);
            canvas.drawBitmap(fade, null, to, paint);
        }

        void shine(Canvas canvas, float x, float y, float radius, ColorFilter tone, float strength) {
            if (strength <= 0.01f) return;
            paint.setColorFilter(tone);
            paint.setAlpha(Math.round(255f * Math.min(1f, strength)));
            to.set(x - radius, y - radius, x + radius, y + radius);
            canvas.drawBitmap(glow, null, to, paint);
            paint.setColorFilter(null);
        }

        void light(Canvas canvas, float left, float top, float right, float bottom, float strength) {
            paint.setColorFilter(null);
            paint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, strength))));
            to.set(left, top, right, bottom);
            canvas.drawBitmap(room, null, to, paint);
        }

        void under(Canvas canvas, float left, float top, float right, float bottom, float strength) {
            paint.setColorFilter(null);
            paint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, strength))));
            from.set(EDGE + 3, EDGE + 8, EDGE + 5, SOFT);
            to.set(left, top, right, bottom);
            canvas.drawBitmap(soft, from, to, paint);
        }

        void sprite(Canvas canvas, Bitmap art, Rect cut, RectF at, Paint like, ColorFilter tint, float cell, float cast, float night) {
            float show = like == null ? 1f : like.getAlpha() / 255f;
            Bitmap shade = shades.get(art), made = relit.get(art);
            if (made == null) warm(art, Math.max(1, Math.round(cell)));
            if (cast > 0f && shade != null) {
                float grow = at.width() / Math.max(1, cut == null ? art.getWidth() : cut.width()), pad = PAD * SHRINK * grow;
                float x = -cast * cell * 0.7f * grow, y = cast * cell * 1.5f * grow;
                paint.setColorFilter(null);
                paint.setAlpha(Math.round((112f + 26f * night) * show));
                to.set(at.left - pad + x, at.top - pad + y, at.right + pad + x, at.top + art.getHeight() * grow + pad + y);
                if (cut != null) to.bottom = at.bottom + pad + y;
                canvas.drawBitmap(shade, null, to, paint);
            }
            sharp.setAlpha(like == null ? 255 : like.getAlpha());
            sharp.setColorFilter(tint);
            canvas.drawBitmap(made == null ? art : made, cut, at, sharp);
        }

        void sweep(Canvas canvas, Bitmap art, RectF at, float t, float strength) {
            float wide = at.width() * 0.34f + at.height() * 0.5f, x = at.left - wide + (at.width() + wide * 2f) * t;
            canvas.saveLayerAlpha(at, Math.round(255f * strength));
            sharp.setAlpha(255);
            sharp.setColorFilter(null);
            Bitmap mask = relit.get(art);
            canvas.drawBitmap(mask == null ? art : mask, null, at, sharp);
            turn.reset();
            turn.postTranslate(-32f, -2f);
            turn.postScale(wide / 64f, at.height() * 1.6f / 4f);
            turn.postSkew(-0.45f, 0f);
            turn.postTranslate(x, at.centerY());
            canvas.drawBitmap(band, turn, over);
            canvas.restore();
        }

        private static final int SHRINK = 4, PAD = 7;

        private static Bitmap makeShade(Bitmap art) {
            int wide = art.getWidth(), tall = art.getHeight(), w = wide / SHRINK + PAD * 2, h = tall / SHRINK + PAD * 2;
            int[] from = new int[wide * tall], sum = new int[w * h], other = new int[w * h];
            art.getPixels(from, 0, wide, 0, 0, wide, tall);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int px = (x - PAD) * SHRINK + SHRINK / 2, py = (y - PAD) * SHRINK + SHRINK / 2;
                    sum[y * w + x] = px < 0 || py < 0 || px >= wide || py >= tall ? 0 : from[py * wide + px] >>> 24;
                }
            }
            for (int pass = 0; pass < 3; pass++) {
                spread(sum, other, w, h);
                spread(other, sum, h, w);
            }
            for (int i = 0; i < sum.length; i++) sum[i] = Math.min(255, sum[i]) << 24 | 0x120A1C;
            return Bitmap.createBitmap(sum, w, h, Bitmap.Config.ARGB_8888);
        }

        private static void spread(int[] from, int[] to, int w, int h) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int total = 0;
                    for (int k = -2; k <= 2; k++) if (x + k >= 0 && x + k < w) total += from[y * w + x + k];
                    to[x * h + y] = total / 5;
                }
            }
        }

        private static Bitmap makeRelit(Bitmap art, int cell) {
            int wide = art.getWidth(), tall = art.getHeight();
            int[] from = new int[wide * tall], out = new int[wide * tall];
            art.getPixels(from, 0, wide, 0, 0, wide, tall);
            for (int y = 0; y < tall; y++) {
                float fall = 1.05f - 0.17f * y / Math.max(1f, tall - 1f);
                for (int x = 0; x < wide; x++) {
                    int at = y * wide + x, color = from[at], alpha = color >>> 24;
                    if (alpha == 0) continue;
                    int bright = level(color), above = y < cell ? 0 : level(from[at - cell * wide]), below = y + cell >= tall ? 0 : level(from[at + cell * wide]);
                    int before = x < cell ? 0 : level(from[at - cell]), after = x + cell >= wide ? 0 : level(from[at + cell]);
                    float shade = fall;
                    int more = 0;
                    if (bright > 90) {
                        if (bright - above > 60) more += 20;
                        if (bright - after > 60) more += 9;
                        if (bright - below > 60) shade *= 0.86f;
                        if (bright - before > 60) shade *= 0.95f;
                    } else {
                        shade *= 1.02f;
                    }
                    out[at] = alpha << 24 | clip((color >> 16 & 0xFF) * shade + more) << 16 | clip((color >> 8 & 0xFF) * shade + more) << 8 | clip((color & 0xFF) * shade + more * 0.8f);
                }
            }
            Bitmap made = Bitmap.createBitmap(out, wide, tall, Bitmap.Config.ARGB_8888);
            made.setDensity(art.getDensity());
            return made;
        }

        private static int level(int color) {
            return (color >>> 24) < 128 ? 0 : ((color >> 16 & 0xFF) * 77 + (color >> 8 & 0xFF) * 150 + (color & 0xFF) * 29) >> 8;
        }

        private static int clip(float value) {
            return Math.max(0, Math.min(255, Math.round(value)));
        }
    }

    private void slab(Canvas canvas, float left, float top, float right, float bottom, float px, int color) {
        left = Math.round(left);
        top = Math.round(top);
        right = Math.round(right);
        bottom = Math.round(bottom);
        boardPaint.setColor(faded(color));
        canvas.drawRect(left + 2f * px, top, right - 2f * px, top + px, boardPaint);
        canvas.drawRect(left + px, top + px, right - px, top + 2f * px, boardPaint);
        canvas.drawRect(left, top + 2f * px, right, bottom - 2f * px, boardPaint);
        canvas.drawRect(left + px, bottom - 2f * px, right - px, bottom - px, boardPaint);
        canvas.drawRect(left + 2f * px, bottom - px, right - 2f * px, bottom, boardPaint);
    }

    private void pixelPanel(Canvas canvas, float left, float top, float right, float bottom, float unit) {
        float px = pixelOf(unit);
        slab(canvas, left, top, right, bottom, px, BOARD_DARK);
        slab(canvas, left + 2f * px, top + 2f * px, right - 2f * px, bottom - 2f * px, px, BOARD_PANEL_EDGE);
        slab(canvas, left + 4f * px, top + 4f * px, right - 4f * px, bottom - 4f * px, px, BOARD_PANEL);
    }

    private void pixelCorners(Canvas canvas, float left, float top, float right, float bottom, float px, int color) {
        left = Math.round(left);
        top = Math.round(top);
        right = Math.round(right);
        bottom = Math.round(bottom);
        float arm = Math.max(px * 3f, Math.min(px * 7f, Math.min(right - left, bottom - top) / 3f));
        boardPaint.setColor(faded(BOARD_DARK));
        menuCorners(canvas, left, top, right, bottom, arm, px * 2f, px);
        boardPaint.setColor(faded(color));
        menuCorners(canvas, left, top, right, bottom, arm, px * 2f, 0f);
    }

    private void pixelKey(Canvas canvas, float left, float top, float right, float bottom, String label, float unit, boolean pressed, boolean hover,
            int face, int text) {
        float px = pixelOf(unit);
        float drop = pressed ? px * 2f : 0f;
        lift(canvas, left, top + drop, right, bottom + px * 2f, (pressed ? 3f : 6f) * unit, 0.8f);
        slab(canvas, left, top + drop, right, bottom + px * 2f, px, BOARD_DARK);
        slab(canvas, left + px, top + px + drop, right - px, bottom - px + drop, px, mixColor(face, BOARD_DARK, 0.28f));
        slab(canvas, left + px, top + px + drop, right - px, bottom - px * 3f + drop, px, hover ? mixColor(face, Color.WHITE, face == Color.WHITE ? 0f : 0.22f) : face);
        if (hover && face == Color.WHITE) slab(canvas, left + px, top + px + drop, right - px, bottom - px * 3f + drop, px, 0xFFFFF3E0);
        polish(canvas, left + px, top + px * 2f + drop, right - px, bottom - px * 3f + drop, 0.55f);
        float size = Math.min(unit * 8.5f, (bottom - top) * 0.48f);
        boardText(canvas, label, (left + right) / 2f, (top + bottom) / 2f - px + drop + size * 0.36f, size, text, Paint.Align.CENTER, right - left - unit * 6f);
    }

    private void tabPill(Canvas canvas, float left, float top, float right, float bottom, float px) {
        slab(canvas, left, top, right, bottom, px, BOARD_DARK);
        slab(canvas, left + px, top + px, right - px, bottom - px, px, 0xFFD9573B);
        slab(canvas, left + px, top + px, right - px, bottom - px * 3f, px, BOARD_ORANGE);
        polish(canvas, left + px, top + px * 2f, right - px, bottom - px * 3f, 0.75f);
    }

    private void meter(Canvas canvas, float left, float top, float right, float bottom, float share, int color, float px) {
        slab(canvas, left, top, right, bottom, px, BOARD_DARK);
        boardPaint.setColor(faded(0xFF8D7A5E));
        canvas.drawRect(left + px, top + px, right - px, bottom - px, boardPaint);
        float fill = snap((right - left - 2f * px) * clamp01(share));
        if (share > 0f) fill = Math.max(px * 2f, fill);
        if (fill <= 0f) return;
        boardPaint.setColor(faded(color));
        canvas.drawRect(left + px, top + px, left + px + fill, bottom - px, boardPaint);
        boardPaint.setColor(faded(mixColor(color, Color.WHITE, 0.45f)));
        canvas.drawRect(left + px, top + px, left + px + fill, top + 2f * px, boardPaint);
    }

    private void outlinedText(Canvas canvas, String text, float x, float baseline, float size, int color, Paint.Align align, float room) {
        outlineText(canvas, text, x, baseline, size, align, room);
        boardText(canvas, text, x, baseline, size, color, align, room);
    }

    private void drawAwning(Canvas canvas, float left, float right, float top, float drop, float unit) {
        float px = pixelOf(unit);
        int count = Math.max(7, Math.round((right - left) / (15f * unit)) | 1);
        float stripe = (right - left) / count;
        float body = 14f * unit * drop;
        float lip = 6f * unit * drop;
        if (body < px * 2f) return;
        for (int pass = 0; pass < 2; pass++) {
            float grow = pass == 0 ? px : 0f;
            for (int i = 0; i < count; i++) {
                float l = Math.round(left + i * stripe) - grow;
                float r = Math.round(left + (i + 1) * stripe) + grow;
                float sway = snap((float) Math.sin(coinTime * 1.7f + i * 0.9f) * 0.6f * unit * drop);
                float edge = Math.round(top + body);
                int cloth = i % 2 == 0 ? 0xFFE8513F : 0xFFFFF6E0;
                int fold = i % 2 == 0 ? 0xFFC03A2E : 0xFFE8D9B4;
                boardPaint.setColor(faded(pass == 0 ? BOARD_DARK : cloth));
                canvas.drawRect(l, 0f, r, edge, boardPaint);
                if (pass == 1) {
                    boardPaint.setColor(faded(fold));
                    canvas.drawRect(l, edge - px, r, edge, boardPaint);
                    boardPaint.setColor(faded(cloth));
                }
                float hang = Math.max(px, Math.round(lip + sway));
                canvas.drawRect(l, edge, r, edge + hang - px + (pass == 0 ? px : 0f), boardPaint);
                canvas.drawRect(l + px * 2f, edge + hang - px, r - px * 2f, edge + hang + grow, boardPaint);
            }
        }
        boardPaint.setColor(faded(0x22FFFFFF));
        canvas.drawRect(left, 0f, right, px * 2f, boardPaint);
    }

    private void layoutCoins() {
        float width = screenWidth - safeInsetLeft - safeInsetRight;
        float height = getPlayableHeight();
        coinShape = width > height * 1.18f ? SHAPE_WIDE : width > height * 0.68f ? SHAPE_TABLET : SHAPE_PHONE;
        coinPanel.set(safeInsetLeft, systemBarTop, screenWidth - safeInsetRight, systemBarTop + height);
    }

    private boolean coinsCover() {
        return coinOpen && !coinClosing && coinAnim >= 1f && isReady;
    }

    private void drawCoins(Canvas canvas) {
        ensureBoardPaints();
        float t = clamp01(coinAnim);
        float eased = coinClosing ? 1f - (1f - t) * (1f - t) : backOut(t, 1.1f);
        float keep = boardAlpha;
        float shine = boardShine;
        boardAlpha = clamp01(coinClosing ? t : t * 2f);
        coinAlpha = boardAlpha;
        boardShine = coinTime;
        layoutCoins();
        if (t < 1f || coinClosing) drawBackdrop(canvas, boardAlpha);
        boardAlpha = 1f;
        float unit = coinUnit();
        coinHitCount = 0;
        canvas.save();
        if (t < 1f || coinClosing) canvas.translate(0f, Math.round((1f - eased) * screenHeight));
        drawCoinsContent(canvas, coinPanel.left, coinPanel.top, unit);
        if (t >= 1f) drawCoinFocus(canvas, unit);
        canvas.restore();
        if (t < 1f || coinClosing) coinHitCount = 0;
        if (coinTab == 1) stall.drawOver(canvas, unit);
        boardShine = shine;
        boardAlpha = keep;
    }

    private void drawCoinsContent(Canvas canvas, float left, float top, float unit) {
        float width = coinPanel.width();
        float height = coinPanel.height();
        float px = pixelOf(unit);
        boardPaint.setColor(faded(BOARD_PANEL));
        canvas.drawRect(0f, 0f, screenWidth, screenHeight + 40f * unit, boardPaint);
        boardPaint.setColor(faded(mixColor(BOARD_PANEL, BOARD_PANEL_EDGE, 0.5f)));
        float tile = 26f * unit;
        int row = 0;
        for (float y = top + 20f * unit; y < screenHeight; y += tile / 2f, row++) {
            for (float x = (row % 2) * tile / 2f; x < screenWidth; x += tile) canvas.drawRect(snap(x), snap(y), snap(x) + 2f * px, snap(y) + 2f * px, boardPaint);
        }

        float edge = 9f * unit;
        float rowTop = top + 24f * unit;
        float rowBottom = rowTop + 21f * unit;
        coinPurseX = left + edge + 8f * unit;
        coinPurseY = (rowTop + rowBottom) / 2f;
        purseSpin = true;
        drawCoin(canvas, coinPurseX, coinPurseY, 7.4f * unit * coinBumpScale());
        purseSpin = false;
        String balance = wallet == null && walletLoading ? "..." : balanceLabel();
        float bumpPixel = Math.max(1f, Math.round(7.4f * unit * coinBumpScale() * 2.3f / 14f));
        float balanceLeft = coinPurseX + 7f * bumpPixel + 3f * unit;
        float tabWidth = (coinShape == SHAPE_PHONE ? 56f : 68f) * unit;
        float tabGap = 4f * unit;
        float closeRight = left + width - edge;
        float closeLeft = closeRight - 21f * unit;
        float tabsLeft = Math.min(closeLeft - 6f * unit - tabWidth * 2f - tabGap, Math.max(left + 86f * unit, left + (width - tabWidth * 2f - tabGap) / 2f));
        boardText(canvas, balance, balanceLeft, coinPurseY + 4.2f * unit, 11.5f * unit, BOARD_DARK, Paint.Align.LEFT, tabsLeft - 4f * unit - balanceLeft);

        for (int i = 0; i < 2; i++) {
            float tabLeft = tabsLeft + i * (tabWidth + tabGap);
            slab(canvas, tabLeft, rowTop, tabLeft + tabWidth, rowBottom, px, hoverHit(HIT_TAB, i) && i != coinTab ? mixColor(BOARD_TAB_IDLE, Color.WHITE, 0.3f) : BOARD_TAB_IDLE);
        }
        float pill = clamp01(coinPill);
        float stretch = (float) Math.sin(Math.PI * Math.min(1f, Math.abs(coinTab - coinPill))) * 6f * unit;
        float pillLeft = tabsLeft + pill * (tabWidth + tabGap) - stretch;
        float pillRight = tabsLeft + pill * (tabWidth + tabGap) + tabWidth + stretch;
        tabPill(canvas, pillLeft, rowTop, pillRight, rowBottom, px);
        for (int i = 0; i < 2; i++) {
            float tabLeft = tabsLeft + i * (tabWidth + tabGap);
            float covered = clamp01((Math.min(pillRight, tabLeft + tabWidth) - Math.max(pillLeft, tabLeft)) / tabWidth);
            boardText(canvas, COIN_TABS[i], tabLeft + tabWidth / 2f, rowTop + 13.2f * unit, 9f * unit, mixColor(BOARD_DARK, Color.WHITE, covered),
                    Paint.Align.CENTER, tabWidth - 6f * unit);
            coinHit(tabLeft - 2f * unit, rowTop - 4f * unit, tabLeft + tabWidth + 2f * unit, rowBottom + 2f * unit, HIT_TAB, i);
        }
        boolean closing = pressedHit(HIT_CLOSE, 0);
        pixelKey(canvas, closeLeft, rowTop, closeRight, rowBottom - px, "", unit, closing, hoverHit(HIT_CLOSE, 0), Color.WHITE, BOARD_ORANGE);
        drawCross(canvas, (closeLeft + closeRight) / 2f, (rowTop + rowBottom) / 2f - 1.5f * px + (closing ? 2f * px : 0f), px);
        coinHit(closeLeft - 4f * unit, rowTop - 8f * unit, closeRight + 9f * unit, rowBottom + 3f * unit, HIT_CLOSE, 0);

        float contentTop = rowBottom + 5f * unit;
        if (wallet == null && walletOffline) {
            float middle = (contentTop + top + height) / 2f - 8f * unit;
            boardText(canvas, "NO INTERNET", left + width / 2f, middle, 13f * unit, BOARD_ORANGE, Paint.Align.CENTER, width - 30f * unit);
            boardText(canvas, "Flight Coins need a connection", left + width / 2f, middle + 14f * unit, 7.5f * unit, BOARD_DARK,
                    Paint.Align.CENTER, width - 30f * unit);
            if (!walletLoading && coinTime % 5f < 0.05f) loadWallet();
        } else if (coinSwitchAge < COIN_SWITCH_SEC && coinSwitchFrom != coinTab) {
            float x = 1f - coinSwitchAge / COIN_SWITCH_SEC;
            float eased = 1f - x * x * x;
            float way = (coinTab > coinSwitchFrom ? 1f : -1f) * screenWidth;
            coinGhost = true;
            canvas.save();
            canvas.translate(-way * eased, 0f);
            drawTab(canvas, coinSwitchFrom, left, top, width, height, contentTop, unit);
            canvas.restore();
            coinGhost = false;
            canvas.save();
            canvas.translate(way * (1f - eased), 0f);
            drawTab(canvas, coinTab, left, top, width, height, contentTop, unit);
            canvas.restore();
        } else {
            drawTab(canvas, coinTab, left, top, width, height, contentTop, unit);
        }
        float hung = backOut((coinOpenAge - 0.12f) / 0.45f, 2.2f);
        if (uiLit) {
            gleam.under(canvas, 0f, top + 14f * unit * hung, screenWidth, top + 34f * unit * hung, 0.5f);
            gleam.light(canvas, 0f, 0f, screenWidth, screenHeight, 0.5f);
        }
        drawAwning(canvas, 0f, screenWidth, top, hung, unit);
        if (uiLit) gleam.gloss(canvas, 0f, 0f, screenWidth, top + 14f * unit * hung, 0.9f);
    }

    private void drawCross(Canvas canvas, float x, float y, float px) {
        boardPaint.setColor(faded(BOARD_ORANGE));
        for (int i = -2; i <= 2; i++) {
            canvas.drawRect(snap(x + i * px - px), snap(y + i * px - px / 2f), snap(x + i * px + px), snap(y + i * px + px / 2f), boardPaint);
            canvas.drawRect(snap(x + i * px - px), snap(y - i * px - px / 2f), snap(x + i * px + px), snap(y - i * px + px / 2f), boardPaint);
        }
    }

    private void drawTab(Canvas canvas, int tab, float left, float top, float width, float height, float contentTop, float unit) {
        if (tab == 0) drawDaily(canvas, left, width, contentTop, top + height, unit);
        else stall.draw(canvas, left, top, width, height, contentTop, unit);
    }

    private float coinBumpScale() {
        if (coinBump >= 0.45f) return 1f;
        float t = coinBump / 0.45f;
        return 1f + 0.22f * (float) Math.sin(t * Math.PI) * (1f - t * 0.4f);
    }

    private float staggered(int index) {
        return backOut((Math.min(coinOpenAge - 0.12f, coinSwitchAge) - index * 0.06f) / 0.32f, 1.7f);
    }

    private String coinFooter(long day) {
        if (!settingDailyChallenges) return "Daily challenges are off in Settings";
        long left = Math.max(0L, Challenges.dayEnds(day) - Leaderboard.now());
        long hours = left / 3600000L;
        long minutes = (left / 60000L) % 60L;
        long key = hours * 60L + minutes;
        if (coinFooterText == null || key != coinFooterKey) {
            coinFooterKey = key;
            coinFooterText = "Next set in " + (hours > 0 ? hours + "h " : "") + minutes + "m";
        }
        return coinFooterText;
    }

    private void drawDaily(Canvas canvas, float left, float width, float contentTop, float bottom, float unit) {
        long day = today();
        Challenges.Goal[] goals = todayGoals(day);
        if (coinBlockedAge > 0.5f || coinBlockedDay != day) {
            Map<String, ?> current = playPrefs();
            for (int i = 0; i < Challenges.TIERS; i++) coinBlocked[i] = goals[i] == null ? null : Challenges.blocker(goals[i], withTwist(current, goals[i].twist));
            coinBlockedAge = 0f;
            coinBlockedDay = day;
        }
        float px = pixelOf(unit);
        boolean pairs = coinShape == SHAPE_WIDE;
        float across = Math.min(width, 470f * unit);
        left += (width - across) / 2f;
        width = across;
        float gap = (pairs ? 7f : 5f) * unit;
        float cardLeft = left + 9f * unit;
        float cardRight = left + width - 9f * unit;
        int lines = pairs ? 2 : Challenges.TIERS;
        float room = bottom - contentTop - 14f * unit - 26f * unit - gap * lines;
        float cardWide = pairs ? (cardRight - cardLeft - gap) / 2f : cardRight - cardLeft;
        float cardUnit = Math.max(unit * 0.7f, Math.min(unit * 1.45f, Math.min(cardWide / 214f, room / lines / 47f)));
        float cardHeight = Math.max(46f * cardUnit, Math.min(room / lines, 92f * cardUnit));
        int doneMask = 0;
        for (int i = 0; i < Challenges.TIERS; i++) if (goalDone(day, i)) doneMask |= 1 << i;
        if (!coinGhost) {
            if (coinDoneSeen >= 0) {
                for (int i = 0; i < Challenges.TIERS; i++) if ((doneMask & (1 << i)) != 0 && (coinDoneSeen & (1 << i)) == 0) coinDonePop[i] = 0f;
            }
            coinDoneSeen = doneMask;
        }
        String note = coinNoteAge < COIN_NOTE_SEC ? coinNote : "";
        boolean noted = !note.isEmpty();
        long streakDay = Challenges.streakDay(day);
        int streak = wallet != null ? wallet.streakFor(streakDay) : 0;
        if (!noted && streak > 0) {
            if (coinStreakText == null || coinStreakKey != streak) {
                coinStreakKey = streak;
                coinStreakText = streak + " day streak";
            }
            drawBadge(canvas, 4, cardLeft + 5f * unit, contentTop + 5f * unit, unit * 0.9f);
            boardText(canvas, coinStreakText, cardLeft + 13f * unit, contentTop + 8f * unit, 7.4f * unit, BOARD_ORANGE, Paint.Align.LEFT, 90f * unit);
            boardText(canvas, coinFooter(day), cardRight, contentTop + 8f * unit, 7.4f * unit, BOARD_DARK, Paint.Align.RIGHT, 110f * unit);
        } else {
            boardText(canvas, noted ? note : coinFooter(day), left + width / 2f, contentTop + 8f * unit, 7.4f * unit, noted ? BOARD_ORANGE : BOARD_DARK,
                    Paint.Align.CENTER, width - 22f * unit);
        }
        float spare = Math.max(0f, room - lines * cardHeight);
        float drop = gap + spare / (lines + 1f) * 0.6f;
        float cardsTop = contentTop + 14f * unit + spare / (lines + 1f) * 0.2f;
        for (int i = 0; i < Challenges.TIERS; i++) {
            float enter = coinGhost ? 1f : staggered(i);
            canvas.save();
            canvas.translate(0f, Math.round((1f - enter) * 26f * unit));
            boardAlpha = clamp01(enter * 2f);
            float cardX = pairs ? cardLeft + i % 2 * (cardWide + gap) : cardLeft;
            float cardY = cardsTop + (pairs ? i / 2 : i) * (cardHeight + drop);
            drawGoal(canvas, goals[i], day, i, (doneMask & (1 << i)) != 0, cardX, cardY, cardX + cardWide, cardHeight, cardUnit, pixelOf(cardUnit));
            boardAlpha = 1f;
            canvas.restore();
        }
        boolean allDone = (doneMask & Challenges.MAIN) == Challenges.MAIN;
        int nextStreak = allDone ? streak : wallet == null ? 1 : wallet.lastFull == streakDay ? Math.max(1, wallet.streak)
                : wallet.lastFull == streakDay - 1 ? wallet.streak + 1 : 1;
        int bonus = Challenges.bonus(Math.max(1, nextStreak));
        long lineKey = allDone ? -1L - streak : (long) bonus * 100000L + nextStreak;
        if (coinBonusText == null || lineKey != coinBonusKey) {
            coinBonusKey = lineKey;
            coinBonusText = allDone ? "BONUS EARNED, DAY " + Math.max(1, streak) : "DO THE FIRST 3: +" + bonus;
        }
        float bonusTop = cardsTop + lines * (cardHeight + drop);
        slab(canvas, cardLeft, bonusTop, cardRight, bonusTop + 17f * unit, px, allDone ? 0xFF4C9A3B : BOARD_DARK);
        boardTextPaint.setTextSize(7.8f * unit);
        float lineWidth = Math.min(width - 46f * unit, boardTextPaint.measureText(coinBonusText));
        float middle = left + width / 2f + 6f * unit;
        boardText(canvas, coinBonusText, middle, bonusTop + 11.4f * unit, 7.8f * unit, Color.WHITE, Paint.Align.CENTER, width - 46f * unit);
        if (allDone) drawBadge(canvas, 4, middle - lineWidth / 2f - 9f * unit, bonusTop + 8.5f * unit, unit * 0.85f);
        else drawCoin(canvas, middle - lineWidth / 2f - 8f * unit, bonusTop + 8.5f * unit, 4.4f * unit);
    }

    private void drawGoal(Canvas canvas, Challenges.Goal goal, long day, int slot, boolean done, float left, float top, float right, float height, float unit, float px) {
        int tier = TIER_COLORS[slot];
        lift(canvas, left, top, right, top + height + px, 5f * unit, 0.55f);
        slab(canvas, left, top, right, top + height + px, px, mixColor(BOARD_PANEL, BOARD_DARK, 0.45f));
        slab(canvas, left, top, right, top + height, px, done ? 0xFFE3F2C0 : BOARD_PANEL_EDGE);
        slab(canvas, left, top, left + 6f * unit, top + height, px, tier);
        polish(canvas, left, top + px * 2f, right, top + height - px * 2f, 0.38f);
        top += Math.round(Math.max(0f, height - 46f * unit) / 2f);
        float textLeft = left + 12f * unit;
        boardText(canvas, Challenges.TIER_NAMES[slot], textLeft, top + 11.5f * unit, 6.8f * unit, tier, Paint.Align.LEFT, 80f * unit);
        String reward = REWARD_LABELS[slot];
        boardTextPaint.setTextSize(8.5f * unit);
        float rewardWidth = boardTextPaint.measureText(reward);
        boardText(canvas, reward, right - 7f * unit, top + 12.4f * unit, 8.5f * unit, BOARD_DARK, Paint.Align.RIGHT, 0f);
        drawCoin(canvas, right - 9f * unit - rewardWidth - 6f * Math.max(1f, Math.round(4.2f * unit * 2.3f / 14f)), top + 9.4f * unit, 4.2f * unit);
        if (goal == null) {
            boolean unknown = wallet != null && wallet.goals != null && wallet.goals[slot] != null && !wallet.goals[slot].isEmpty();
            boardText(canvas, unknown ? "Update the game to see this one" : "Nothing here this round", textLeft, top + 27f * unit, 7.4f * unit, BOARD_DARK,
                    Paint.Align.LEFT, right - textLeft - 8f * unit);
            return;
        }
        float buttonWidth = 48f * unit;
        float textRoom = right - textLeft - 8f * unit - (done ? 22f * unit : buttonWidth + 6f * unit);
        boardText(canvas, goal.title(), textLeft, top + 24f * unit, 7.8f * unit, BOARD_DARK, Paint.Align.LEFT, right - textLeft - 8f * unit - (done ? 20f * unit : 0f));
        int progress = done ? goal.goal() : Math.min(goal.goal(), goalProgress(day, slot));
        float share = goal.goal() > 0 ? Math.min(1f, progress / (float) goal.goal()) : 0f;
        if (!coinGhost) coinBarTargets[slot] = share;
        meter(canvas, textLeft, top + 29f * unit, textLeft + textRoom, top + 36f * unit, coinGhost ? share : coinBars[slot], tier, px);
        String count;
        if (goal.goal() == 1) {
            count = done ? "Done" : "Not yet";
        } else {
            long countKey = ((long) progress << 32) | (goal.goal() & 0xFFFFFFFFL);
            if (coinCountText[slot] == null || coinCountKey[slot] != countKey) {
                coinCountKey[slot] = countKey;
                coinCountText[slot] = progress + " / " + goal.goal();
            }
            count = coinCountText[slot];
        }
        String blocked = done ? null : coinBlocked[slot];
        if (blocked != null) count = blocked.isEmpty() ? "Needs fair settings" : "Turn off " + blocked + " first";
        boardText(canvas, count, textLeft, top + 42.6f * unit, 6f * unit, blocked != null ? BOARD_DROP : BOARD_DARK, Paint.Align.LEFT, textRoom);
        if (done) {
            float age = coinDonePop[slot];
            float pop = age < 0.5f ? 1f + 0.6f * (float) Math.sin(age / 0.5f * Math.PI) : 1f;
            canvas.save();
            canvas.scale(pop, pop, right - 16f * unit, top + 31f * unit);
            drawSprite(canvas, SP_CHECK, right - 16f * unit, top + 31f * unit, 12f * unit, 1f);
            canvas.restore();
            return;
        }
        float buttonLeft = right - 7f * unit - buttonWidth;
        float buttonTop = top + 27f * unit;
        float buttonBottom = top + 42f * unit;
        if ((pendingMask & (1 << slot)) != 0) {
            boardText(canvas, CHECKING_LABELS[(int) (coinTime * 3f) % 3], buttonLeft + buttonWidth / 2f, top + 37f * unit, 6.3f * unit, BOARD_ORANGE,
                    Paint.Align.CENTER, buttonWidth);
            return;
        }
        boolean active = goal.twist > Challenges.ANY && goal.twist == challengeTwist;
        int action = active ? HIT_STOP : HIT_PLAY;
        pixelKey(canvas, buttonLeft, buttonTop, right - 7f * unit, buttonBottom, active ? "STOP" : "PLAY", unit, pressedHit(action, slot), hoverHit(action, slot),
                active ? BOARD_ORANGE : tier, Color.WHITE);
        coinHit(buttonLeft, buttonTop, right - 7f * unit, buttonBottom + 2f * unit, action, slot);
    }

    private Map<String, ?> withTwist(Map<String, ?> current, int twist) {
        if (twist <= Challenges.ANY || twist == challengeTwist) return current;
        Map<String, Object> merged = new HashMap<>(prefs.getAll());
        merged.putAll(Challenges.overlay(twist));
        return merged;
    }

    private boolean onMenuPointer(MotionEvent event, int action) {
        if (action == MotionEvent.ACTION_DOWN) menuPointer = event.getPointerId(0);
        else if (action == MotionEvent.ACTION_POINTER_DOWN || menuPointer < 0) return true;
        int index = action == MotionEvent.ACTION_POINTER_UP ? event.getActionIndex() : event.findPointerIndex(menuPointer);
        if (index < 0 || index >= event.getPointerCount()) return true;
        if (action == MotionEvent.ACTION_POINTER_UP) {
            if (event.getPointerId(index) != menuPointer) return true;
            action = MotionEvent.ACTION_UP;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) menuPointer = -1;
        int x = (int) event.getX(index), y = (int) event.getY(index);
        return coinOpen ? onCoinsTouch(action, x, y, event.getEventTime()) : onBoardTouch(action, x, y, event.getEventTime());
    }

    private boolean onCoinsTouch(int action, int x, int y, long time) {
        boolean ready = !coinClosing && coinAnim >= 1f;
        if (ready && coinTab == 1 && stall.onTouch(action, x, y, time)) return true;
        if (action == MotionEvent.ACTION_DOWN) {
            coinKeyFocus = false;
            float[] hit = ready ? coinHitAt(x, y) : null;
            coinPressAction = hit == null ? 0 : (int) hit[4];
            coinPressArg = hit == null ? -1 : (int) hit[5];
            coinPressOutside = ready && hit == null && !coinPanel.contains(x, y);
            if (coinPressAction != 0) feel(Feel.PRESS);
        } else if (action == MotionEvent.ACTION_UP) {
            int pressedAction = coinPressAction;
            int pressedArg = coinPressArg;
            boolean outside = coinPressOutside;
            coinPressAction = 0;
            coinPressArg = -1;
            coinPressOutside = false;
            if (!ready) return true;
            float[] released = coinHitAt(x, y);
            if (pressedAction != 0 && released != null && pressedAction == (int) released[4] && pressedArg == (int) released[5]) {
                coinFocusAction = pressedAction;
                coinFocusArg = pressedArg;
                coinAction(pressedAction, pressedArg);
            } else if (outside && released == null && !coinPanel.contains(x, y)) {
                coinAction(HIT_CLOSE, 0);
            }
        } else if (action == MotionEvent.ACTION_CANCEL) {
            coinPressAction = 0;
            coinPressArg = -1;
            coinPressOutside = false;
        }
        return true;
    }

    private void coinAction(int action, int arg) {
        switch (action) {
            case HIT_CLOSE:
                playSound(soundSwooshing);
                feel(Feel.BUTTON);
                closeCoins();
                break;
            case HIT_TAB:
                if (coinTab == arg) break;
                playSound(soundSwooshing);
                feel(Feel.TICK);
                coinSwitchFrom = coinTab;
                coinSwitchAge = 0f;
                coinTab = arg;
                prefs.edit().putInt(KEY_COIN_TAB, arg).apply();
                stall.enter();
                break;
            case HIT_GROUP:
                if (arg != Shop.group(coinKind)) feel(Feel.TICK);
                stall.showGroup(arg);
                break;
            case HIT_KIND:
                if (arg != coinKind) feel(Feel.TICK);
                stall.showKind(arg);
                break;
            case HIT_PLAY:
                playChallenge(arg);
                break;
            case HIT_STOP:
                feel(Feel.TOGGLE);
                endTwist(false);
                setCoinNote("Back to your own settings");
                break;
            case HIT_ITEM:
                if (arg != stall.selected) feel(Feel.TICK);
                stall.select(arg, false);
                break;
            case HIT_MINE:
                stall.toggleMine();
                break;
            case HIT_SHUFFLE:
                stall.shuffle();
                break;
            case HIT_ACTION:
                stall.act();
                break;
            default:
                break;
        }
    }

    private void playChallenge(int slot) {
        long day = today();
        Challenges.Goal goal = todayGoals(day)[slot];
        if (goal == null) return;
        String blocked = Challenges.blocker(goal, withTwist(playPrefs(), goal.twist));
        if (blocked != null) {
            feel(Feel.REJECT);
            setCoinNote(blocked.isEmpty() ? "Change your settings back to fair ones first" : "Turn off " + blocked + " in Settings first");
            return;
        }
        if (!settingDailyChallenges) {
            feel(Feel.REJECT);
            setCoinNote("Turn on Daily challenges in Settings first");
            return;
        }
        feel(Feel.BUTTON);
        playSound(soundSwooshing);
        if (goal.twist > Challenges.ANY) startTwist(goal.twist);
        else if (challengeTwist > Challenges.ANY) endTwist(false);
        Skies.trim(wornSky == null ? -1 : wornSky.effect);
        warmed = 0;
        coinOpen = false;
        coinClosing = false;
        coinAnim = 0f;
        if (boardHost != null && !boardOpen) boardHost.boardVisible(false);
        if (gameState == GameState.HOME) {
            gameState = GameState.TRANSITION_TO_WAITING;
            isFadingOut = true;
        }
    }

    private boolean onCoinsKey(int keyCode, KeyEvent event, boolean down) {
        if (!down) return keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN && keyCode != KeyEvent.KEYCODE_VOLUME_MUTE;
        boolean repeat = event.getRepeatCount() > 0;
        boolean ready = !coinClosing && coinAnim >= 1f;
        boolean toggle = (keyCode == KeyEvent.KEYCODE_C || keyCode == KeyEvent.KEYCODE_BUTTON_Y) && keyCode != keyFlap && keyCode != keyFlapAlt
                && keyCode != keyPlay && keyCode != keySettings;
        boolean back = keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_BUTTON_B || toggle;
        boolean moves = keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_TAB || keyCode == KeyEvent.KEYCODE_PAGE_UP
                || keyCode == KeyEvent.KEYCODE_PAGE_DOWN || keyCode == KeyEvent.KEYCODE_MOVE_HOME || keyCode == KeyEvent.KEYCODE_MOVE_END;
        boolean select = !moves && (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER || keyCode == KeyEvent.KEYCODE_SPACE
                || keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_BUTTON_A
                || keyCode == keyPlay || keyCode == keyFlap || keyCode == keyFlapAlt);
        if (back) {
            if (!repeat) closeCoins();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_L1 || keyCode == KeyEvent.KEYCODE_BUTTON_R1) {
            if (!repeat) coinAction(HIT_TAB, keyCode == KeyEvent.KEYCODE_BUTTON_L1 ? 0 : 1);
            return true;
        }
        if (!moves && !select) return false;
        if (!ready || coinHitCount == 0) return true;
        if (select) {
            if (repeat) return true;
            if (coinKeyFocus && coinTab == 1 && coinFocusAction == HIT_ITEM) {
                stall.act();
                return true;
            }
            float[] focus = coinKeyFocus ? coinFocusHit() : null;
            if (focus == null) {
                showCoinFocus();
                return true;
            }
            int action = (int) focus[4];
            coinAction(action, (int) focus[5]);
            if (action == HIT_PLAY || action == HIT_CLOSE) coinKeyFocus = false;
            return true;
        }
        switch (keyCode) {
            case KeyEvent.KEYCODE_TAB:
                moveCoinFocusInOrder(event.isShiftPressed() ? -1 : 1);
                return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                moveCoinFocus(0, -1);
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                moveCoinFocus(0, 1);
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                moveCoinFocus(-1, 0);
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                moveCoinFocus(1, 0);
                return true;
            default:
                if (coinTab == 1) stall.page(keyCode);
                return true;
        }
    }

    private void showCoinFocus() {
        coinKeyFocus = true;
        feel(Feel.TICK);
        if (coinTab == 1 && wallet != null) {
            coinFocusAction = HIT_ITEM;
            coinFocusArg = stall.selected;
            stall.reveal(stall.selected);
            return;
        }
        if (coinFocusHit() != null) return;
        for (int i = 0; i < coinHitCount; i++) {
            int action = (int) coinHits.get(i)[4];
            if (action != HIT_PLAY && action != HIT_STOP) continue;
            coinFocusAction = action;
            coinFocusArg = (int) coinHits.get(i)[5];
            return;
        }
        coinFocusAction = HIT_TAB;
        coinFocusArg = coinTab;
    }

    private void focusCoinHit(int action, int arg) {
        boolean changed = action != coinFocusAction || arg != coinFocusArg;
        coinFocusAction = action;
        coinFocusArg = arg;
        if (!changed) return;
        if (action == HIT_TAB && arg != coinTab) coinAction(HIT_TAB, arg);
        else if (action == HIT_KIND && arg != coinKind) coinAction(HIT_KIND, arg);
        else if (action == HIT_GROUP && arg != Shop.group(coinKind)) coinAction(HIT_GROUP, arg);
        else feel(Feel.TICK);
    }

    private void moveCoinFocus(int dx, int dy) {
        if (!coinKeyFocus) {
            showCoinFocus();
            return;
        }
        if (coinTab == 1 && coinFocusAction == HIT_ITEM) {
            stall.move(dx, dy);
            return;
        }
        float[] from = coinFocusHit();
        if (from == null) {
            showCoinFocus();
            return;
        }
        if (coinTab == 1 && ((coinFocusAction == HIT_KIND && dy > 0) || (coinFocusAction == HIT_ACTION && (stall.wide ? dx > 0 : coinShape == SHAPE_PHONE && dy < 0)))) {
            coinFocusAction = HIT_ITEM;
            coinFocusArg = stall.selected;
            stall.reveal(stall.selected);
            feel(Feel.TICK);
            return;
        }
        float fromX = (from[0] + from[2]) / 2f;
        float fromY = (from[1] + from[3]) / 2f;
        float[] best = null;
        float bestScore = Float.MAX_VALUE;
        for (int i = 0; i < coinHitCount; i++) {
            float[] hit = coinHits.get(i);
            if (hit == from || hit[4] == HIT_ITEM) continue;
            float toX = (hit[0] + hit[2]) / 2f;
            float toY = (hit[1] + hit[3]) / 2f;
            float along = dx != 0 ? (toX - fromX) * dx : (toY - fromY) * dy;
            float across = dx != 0 ? Math.abs(toY - fromY) : Math.abs(toX - fromX);
            if (along <= 1f || (dx != 0 && across > along)) continue;
            float score = along + across * 2f;
            if (dy != 0) score = along * 4f + across;
            if (score < bestScore) {
                bestScore = score;
                best = hit;
            }
        }
        if (best == null) return;
        int action = (int) best[4];
        int arg = (int) best[5];
        if (action == HIT_TAB && coinFocusAction != HIT_TAB && dy != 0) arg = coinTab;
        else if (action == HIT_KIND && coinFocusAction != HIT_KIND) arg = coinKind;
        else if (action == HIT_GROUP && coinFocusAction != HIT_GROUP) arg = Shop.group(coinKind);
        focusCoinHit(action, arg);
    }

    private void moveCoinFocusInOrder(int step) {
        float[] from = coinKeyFocus ? coinFocusHit() : null;
        if (from == null) {
            showCoinFocus();
            return;
        }
        int index = coinHits.indexOf(from);
        for (int tries = 0; tries < coinHitCount; tries++) {
            index = (index + step + coinHitCount) % coinHitCount;
            float[] hit = coinHits.get(index);
            int action = (int) hit[4];
            int arg = (int) hit[5];
            if (action == HIT_ITEM && (coinFocusAction == HIT_ITEM || arg != stall.selected)) continue;
            coinFocusAction = action;
            coinFocusArg = arg;
            feel(Feel.TICK);
            return;
        }
    }

    private boolean scrollCoins(float amount) {
        if (!coinOpen || coinClosing || coinTab != 1) return false;
        stall.wheel(amount);
        return true;
    }

    private final class Stall {
        private static final float CELL_WIDTH = 68f;
        private static final float CELL_HEIGHT = 51f;
        private static final float PLANK = 35f;
        private static final float DROP_SEC = 0.42f;
        private static final float DROP_STAGGER = 0.03f;
        private static final float PAY_SEC = 0.4f;
        private static final float PARTY_SEC = 1.1f;
        private static final float DOUBLE_TAP_SEC = 0.6f;
        private static final float JUMP_SEC = 0.72f;
        private final int[] scoreSamples = {42, 17, 23, 74, 25, 31, 47, 12, 54, 35};
        private static final float STAGE_LOOP_SEC = 2.8f;
        private static final float STAGE_HIT_SEC = 0.8f;
        private final int[] lastKind = {Shop.NAME, Shop.SKIN, Shop.SKY};
        private static final int WALL = 0xFFA97C50;
        private static final int WOOD_LIGHT = 0xFFF2BE84;
        private static final int WOOD = 0xFFE8A062;
        private static final int WOOD_FRONT = 0xFFC07030;
        private static final int WOOD_DEEP = 0xFF8A4A20;
        private static final int CREAM = 0xFFFFF1D0;
        private static final int GREEN = 0xFF5DBB4A;

        final RectF shelves = new RectF();
        private final RectF ring = new RectF();
        private final RectF spot = new RectF();
        private final RectF pill = new RectF();
        private final RectF pillSpot = new RectF();
        private final RectF groupPill = new RectF();
        private int fromGroup;
        private final String[] wanted = new String[Shop.KINDS.length()];
        private String[] shown = new String[Shop.KINDS.length()];
        boolean wide, dragging, mineOnly;
        int selected;
        private int cols = 3;
        private float cell = 1f, cellHeight = 1f;
        private float scroll, scrollMax, velocity, goal = -1f;
        private boolean armed, sideways, caught;
        private float startX, startY, lastY;
        private final Flick flick = new Flick();
        private float kindAge = 99f, pickAge = 99f, flipAge = 99f, wearAge = 99f, payAge = 99f, scrollAge = 99f;
        private boolean ringPlaced, pillPlaced;
        private float stageAge;
        private float payX, payY;
        private String confirming, owedText;
        private int owedKey = -1;
        private float confirmAge = 99f, frame;

        private List<Shop.Item> mine = new ArrayList<>();
        private int mineKind = -1, mineCount = -1;

        private List<Shop.Item> items() {
            List<Shop.Item> all = Shop.of(coinKind);
            if (!mineOnly || wallet == null) return all;
            if (mineKind != coinKind || mineCount != wallet.owned.size()) {
                mineKind = coinKind;
                mineCount = wallet.owned.size();
                mine = new ArrayList<>();
                for (Shop.Item item : all) if (owned(item)) mine.add(item);
            }
            return mine;
        }

        private Shop.Item item() {
            List<Shop.Item> items = items();
            if (items.isEmpty()) return Shop.of(coinKind).get(0);
            selected = Math.max(0, Math.min(items.size() - 1, selected));
            return items.get(selected);
        }

        void toggleMine() {
            mineOnly = !mineOnly;
            mineKind = -1;
            feel(Feel.TOGGLE);
            pickStart();
            kindAge = 0f;
        }

        void shuffle() {
            if (wallet == null) return;
            String[] style = wallet.style.clone();
            boolean any = false;
            for (int kind : Shop.GROUPS[Shop.group(coinKind)]) {
                List<Shop.Item> choices = new ArrayList<>();
                for (Shop.Item item : Shop.of(kind)) if (owned(item) && !item.id.equals(style[kind])) choices.add(item);
                if (choices.isEmpty()) continue;
                style[kind] = choices.get((int) (Math.random() * choices.size())).id;
                any = true;
            }
            if (!any) {
                feel(Feel.REJECT);
                setCoinNote("Get a few more things to mix");
                return;
            }
            feel(Feel.CONFIRM);
            playSound(soundSwooshing);
            equipStyle(style);
            pickStart();
            flipAge = 0f;
            wearAge = 0f;
        }

        private boolean owned(Shop.Item item) {
            return wallet != null && wallet.owned.contains(item.id);
        }

        private boolean worn(Shop.Item item) {
            return wallet != null && item.id.equals(wallet.style[item.kind]);
        }

        private int have(Shop.Item item) {
            if (wallet == null) return 0;
            return item.earn == Shop.EARN_STREAK ? wallet.streakFor(Challenges.streakDay(today()))
                    : item.earn == Shop.EARN_COINS ? wallet.earned : wallet.extremes;
        }

        void enter() {
            pickStart();
            kindAge = 0f;
            flipAge = 99f;
            pillPlaced = false;
            shown = previewStyle();
        }

        private void pickStart() {
            List<Shop.Item> items = items();
            selected = 0;
            for (int i = 0; i < items.size(); i++) if (worn(items.get(i))) selected = i;
            confirming = null;
            pickAge = 0f;
            stageAge = 0f;
            velocity = 0f;
            scroll = 0f;
            goal = -1f;
            ringPlaced = false;
            scrollMax = Math.max(0f, rowsOf(items.size()) * cellHeight - shelves.height());
            if (shelves.height() > 0f) scroll = Math.max(0f, Math.min(scrollMax, selected / cols * cellHeight - (shelves.height() - cellHeight) / 2f));
        }

        private int rowsOf(int count) {
            return (count + cols - 1) / cols;
        }

        void showGroup(int group) {
            if (group < 0 || group >= Shop.GROUPS.length || group == Shop.group(coinKind)) return;
            showKind(lastKind[group]);
        }

        void showKind(int kind) {
            kind = Math.max(0, Math.min(Shop.KINDS.length() - 1, kind));
            if (kind == coinKind) return;
            fromGroup = Shop.group(coinKind);
            coinKind = kind;
            lastKind[Shop.group(kind)] = kind;
            prefs.edit().putInt(KEY_COIN_KIND, kind).apply();
            pickStart();
            kindAge = 0f;
            flipAge = 0f;
        }

        void select(int index, boolean follow) {
            if (index < 0 || index >= items().size()) return;
            if (index != selected) {
                selected = index;
                pickAge = 0f;
                stageAge = 0f;
                flipAge = 0f;
                confirming = null;
                if (coinNoteAge > 0.2f) coinNoteAge = 99f;
            }
            if (coinFocusAction == HIT_ITEM) coinFocusArg = index;
            reveal(index);
            if (follow) feel(Feel.TICK);
        }

        void reveal(int index) {
            float top = index / cols * cellHeight;
            float at = goal >= 0f ? goal : scroll;
            if (top < at) at = top;
            else if (top + cellHeight > at + shelves.height()) at = top + cellHeight - shelves.height();
            at = Math.max(0f, Math.min(scrollMax, at));
            if (Math.abs(at - scroll) > 0.5f) {
                goal = at;
                velocity = 0f;
                scrollAge = 0f;
            }
        }

        void move(int dx, int dy) {
            int count = items().size();
            if (count == 0) {
                if (dy < 0) focusCoinHit(HIT_KIND, coinKind);
                return;
            }
            int column = selected % cols;
            if (dx != 0) {
                if (wide && dx < 0 && column == 0) {
                    focusCoinHit(HIT_ACTION, 0);
                    return;
                }
                if (column + dx >= 0 && column + dx < cols && selected + dx < count) select(selected + dx, true);
                return;
            }
            int next = selected + dy * cols;
            if (next < 0) {
                goal = 0f;
                focusCoinHit(HIT_KIND, coinKind);
            } else if (next < count) {
                select(next, true);
            } else if (selected / cols < rowsOf(count) - 1) {
                select(count - 1, true);
            } else if (coinShape == SHAPE_PHONE) {
                focusCoinHit(HIT_ACTION, 0);
            }
        }

        void page(int keyCode) {
            int count = items().size();
            if (count == 0) return;
            int step = Math.max(1, (int) (shelves.height() / Math.max(1f, cellHeight))) * cols;
            int next = keyCode == KeyEvent.KEYCODE_MOVE_HOME ? 0 : keyCode == KeyEvent.KEYCODE_MOVE_END ? count - 1
                    : keyCode == KeyEvent.KEYCODE_PAGE_UP ? selected - step : selected + step;
            coinKeyFocus = true;
            coinFocusAction = HIT_ITEM;
            select(Math.max(0, Math.min(count - 1, next)), true);
            coinFocusArg = selected;
        }

        void wheel(float amount) {
            float base = goal >= 0f ? goal : scroll;
            goal = Math.max(0f, Math.min(scrollMax, base + amount * 26f * coinUnit()));
            velocity = 0f;
            scrollAge = 0f;
        }

        void step(float dt) {
            frame = dt;
            kindAge = Math.min(99f, kindAge + dt);
            pickAge = Math.min(99f, pickAge + dt);
            stageAge = (stageAge + dt) % (STAGE_LOOP_SEC * 700f);
            flipAge = Math.min(99f, flipAge + dt);
            wearAge = Math.min(99f, wearAge + dt);
            payAge = Math.min(99f, payAge + dt);
            scrollAge = Math.min(99f, scrollAge + dt);
            confirmAge = Math.min(99f, confirmAge + dt);
            if (confirming != null && confirmAge > CONFIRM_SEC) confirming = null;
            if (goal >= 0f) {
                float to = Math.max(0f, Math.min(scrollMax, goal));
                scroll += (to - scroll) * (1f - (float) Math.exp(-dt * 14f));
                scrollAge = 0f;
                if (Math.abs(to - scroll) < 0.5f) {
                    scroll = to;
                    goal = -1f;
                }
                return;
            }
            if (dragging) return;
            float out = scroll < 0f ? -scroll : scroll > scrollMax ? scrollMax - scroll : 0f;
            if (out != 0f) {
                velocity *= (float) Math.exp(-dt * 24f);
                scroll += velocity * dt;
                out = scroll < 0f ? -scroll : scroll > scrollMax ? scrollMax - scroll : 0f;
                scroll += out * (1f - (float) Math.exp(-dt * 14f));
                scrollAge = 0f;
                if (Math.abs(out) < 0.6f) {
                    scroll = Math.max(0f, Math.min(scrollMax, scroll + out));
                    velocity = 0f;
                }
            } else if (velocity != 0f) {
                float fade = (float) Math.exp(-dt * Flick.DRAG);
                scroll += velocity * (1f - fade) / Flick.DRAG;
                velocity *= fade;
                scrollAge = 0f;
                if (Math.abs(velocity) < 6f * coinUnit()) velocity = 0f;
            }
        }

        boolean onTouch(int action, int x, int y, long time) {
            if (action == MotionEvent.ACTION_DOWN) {
                dragging = false;
                sideways = false;
                caught = false;
                armed = shelves.contains(x, y);
                if (!armed) return false;
                caught = Math.abs(velocity) > 40f * coinUnit() || scroll < -1f || scroll > scrollMax + 1f;
                velocity = 0f;
                goal = -1f;
                startX = x;
                startY = y;
                lastY = y;
                flick.clear();
                flick.add(y, time);
                if (!caught) return false;
                coinPressAction = 0;
                coinKeyFocus = false;
                return true;
            }
            if (!armed) return false;
            if (action == MotionEvent.ACTION_MOVE) {
                float unit = coinUnit();
                float acrossBy = Math.abs(x - startX), downBy = Math.abs(y - startY);
                if (!dragging && !sideways) {
                    float slop = Math.min(5f * unit, 10f * density);
                    if (downBy > slop && downBy >= acrossBy * 0.6f) dragging = true;
                    else if (acrossBy > slop * 2f && acrossBy > downBy * 2f) sideways = true;
                    if (!dragging && !sideways) return true;
                    coinPressAction = 0;
                    coinPressArg = -1;
                    lastY = dragging ? startY + Math.signum(y - startY) * slop : y;
                }
                if (dragging) {
                    float moved = lastY - y;
                    float past = scroll < 0f ? -scroll : scroll > scrollMax ? scroll - scrollMax : 0f;
                    boolean away = scroll < 0f && moved < 0f || scroll > scrollMax && moved > 0f;
                    scroll += away ? moved * 0.5f * Math.max(0f, 1f - past / (60f * unit)) : moved;
                    lastY = y;
                    flick.add(y, time);
                    scrollAge = 0f;
                }
                return true;
            }
            boolean moved = dragging || sideways || caught;
            if (action == MotionEvent.ACTION_UP) {
                if (dragging) {
                    velocity = flick.speed(time, 45f * coinUnit(), Math.min(1500f * coinUnit(), shelves.height() * 5f));
                } else if (sideways && Math.abs(x - startX) > Math.max(44f * coinUnit(), shelves.width() * 0.2f) && Math.abs(x - startX) > Math.abs(y - startY) * 2f) {
                    int next = Shop.beside(coinKind, x < startX ? 1 : -1);
                    if (next >= 0) coinAction(HIT_KIND, next);
                }
            }
            dragging = false;
            sideways = false;
            armed = false;
            caught = false;
            return moved;
        }

        void act() {
            if (items().isEmpty()) {
                toggleMine();
                return;
            }
            Shop.Item item = item();
            if (wallet == null) return;
            String[] style = wallet.style.clone();
            if (worn(item)) {
                if (payAge < DOUBLE_TAP_SEC) return;
                feel(Feel.TOGGLE);
                style[item.kind] = null;
                equipStyle(style);
                flipAge = 0f;
                return;
            }
            if (owned(item)) {
                feel(Feel.CONFIRM);
                playSound(soundSwooshing);
                style[item.kind] = item.id;
                equipStyle(style);
                wearAge = 0f;
                return;
            }
            if (item.earned()) {
                feel(Feel.REJECT);
                setCoinNote("This one can't be bought");
                return;
            }
            if (wallet.balance < item.price) {
                feel(Feel.REJECT);
                pickAge = 0f;
                return;
            }
            if (item.price >= Shop.VIP_PRICE && !item.id.equals(confirming)) {
                feel(Feel.TICK);
                confirming = item.id;
                confirmAge = 0f;
                return;
            }
            confirming = null;
            payAge = 0f;
            wearAge = 0f;
            flipAge = 0f;
            mineKind = -1;
            feel(Feel.BEST);
            playSound(soundPoint);
            placeOrder(item);
        }

        private String[] previewStyle() {
            String[] style = new String[Shop.KINDS.length()];
            for (int i = 0; i < style.length; i++) style[i] = wallet != null ? wallet.style[i] : null;
            Shop.Item item = item();
            style[item.kind] = item.id;
            return style;
        }

        private boolean previewChanged() {
            Shop.Item item = item();
            for (int i = 0; i < wanted.length; i++) {
                String id = i == item.kind ? item.id : wallet != null ? wallet.style[i] : null;
                wanted[i] = id;
            }
            return !Arrays.equals(wanted, shown);
        }

        private float kindsHeight(float unit) {
            return (coinShape == SHAPE_WIDE ? 34f : 41f) * unit;
        }

        void draw(Canvas canvas, float left, float top, float width, float height, float contentTop, float unit) {
            float edge = 9f * unit;
            float l = left + edge, r = left + width - edge, b = top + height;
            wide = coinShape == SHAPE_WIDE;
            Shop.Item item = item();
            if (previewChanged() && flipAge > 0.13f) shown = wanted.clone();
            if (coinShape == SHAPE_WIDE) {
                float side = l + Math.max(150f * unit, Math.min(232f * unit, width * 0.37f));
                float floor = b - 8f * unit;
                float windowBottom = contentTop + Math.min(128f * unit, (floor - contentTop) * 0.46f);
                drawWindow(canvas, item, l, contentTop, side, windowBottom, unit);
                drawCounter(canvas, item, l, windowBottom + 5f * unit, side, floor, unit);
                float shelfLeft = side + 7f * unit;
                drawKinds(canvas, shelfLeft, contentTop, r, unit);
                drawShelves(canvas, shelfLeft, contentTop + kindsHeight(unit), r, floor, unit);
            } else if (coinShape == SHAPE_TABLET) {
                float strip = contentTop + Math.max(86f * unit, Math.min(112f * unit, (b - contentTop) * 0.24f));
                float split = l + (r - l) * 0.6f;
                drawWindow(canvas, item, l, contentTop, split, strip, unit);
                drawCounter(canvas, item, split + 6f * unit, contentTop, r, strip, unit);
                drawKinds(canvas, l, strip + 5f * unit, r, unit);
                drawShelves(canvas, l, strip + 5f * unit + kindsHeight(unit), r, b - 8f * unit, unit);
            } else {
                float window = contentTop + (54f + Math.max(0f, Math.min(34f, (height / unit - 430f) * 0.24f))) * unit;
                drawWindow(canvas, item, l, contentTop, r, window, unit);
                drawKinds(canvas, l, window + 4f * unit, r, unit);
                drawShelves(canvas, l, window + 4f * unit + kindsHeight(unit), r, b - 56f * unit, unit);
                drawCounter(canvas, item, left + 5f * unit, b - 52f * unit, left + width - 5f * unit, b - 5f * unit, unit);
            }
        }

        private void drawWindow(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit) {
            float px = pixelOf(unit);
            lift(canvas, left, top, right, bottom, 8f * unit, 0.8f);
            slab(canvas, left, top, right, bottom, px, BOARD_DARK);
            float l = Math.round(left + px * 2f), t = Math.round(top + px * 2f), r = Math.round(right - px * 2f), b = Math.round(bottom - px * 2f);
            canvas.save();
            canvas.clipRect(l, t, r, b);
            if (coinSample == null) coinSample = sampleEntry();
            if (!Arrays.equals(shown, coinSample.look)) {
                coinSample.look = shown.clone();
                coinSample.lookCache = null;
            }
            Shop.Item[] look = lookOf(coinSample);
            float ground = b - (item.kind == Shop.LAND ? 15f : 9f) * unit;
            if (look[Shop.SKY] != null) {
                skyBox(canvas, look[Shop.SKY], l, t, r, ground, Math.max(1f, Math.round((ground - t) / 84f)), coinTime * 5f * unit);
            } else {
                boardPaint.setColor(faded(0xFF4EC0CA));
                canvas.drawRect(l, t, r, b, boardPaint);
                bandTiles(canvas, unscaledBgDay, 310, 400, l, ground - 36f * unit, r, ground, coinTime * 2.5f * unit);
            }
            boardPaint.setColor(faded(BOARD_PANEL));
            canvas.drawRect(l, ground, r, b, boardPaint);
            if (look[Shop.LAND] != null) {
                float p = Math.max(1f, Math.round(0.6f * unit));
                landStrip(canvas, look[Shop.LAND], l, ground, r, b, p, (coinTime + 6f) * (item.inGame() && !item.onBird() ? 46f * Math.max(1f, Math.round((ground - t) / 66f)) : 14f * unit));
            } else {
                bandTiles(canvas, unscaledLand, 1, 12, l, ground, r, ground + 5f * unit, coinTime * 14f * unit);
            }
            float flip = clamp01(flipAge / 0.26f);
            float squeeze = Math.max(0.04f, Math.abs((float) Math.cos(flip * Math.PI)));
            float bump = wearAge < 0.4f ? (float) Math.sin(wearAge / 0.4f * Math.PI) * 3f * unit : 0f;
            if (item.inGame() && !item.onBird()) {
                drawGameStage(canvas, look, l, t, r, ground, unit);
            } else if (item.onBird()) {
                drawStage(canvas, look, item, l, t, r, ground, unit, squeeze, bump);
            } else {
                float rowTop = b - 29.5f * unit;
                float pixel = Math.max(1f, Math.round(0.88f * unit));
                float wing = BirdArt.WIDE * pixel;
                float x = l - wing + (coinTime * 20f * unit) % (r - l + wing * 2f);
                float y = t + (rowTop - t) * 0.55f + demoSway(coinTime) * 2.4f * unit;
                styledHatLift = demoHatLift(coinTime);
                drawStyledBird(canvas, look[Shop.SKIN], look[Shop.HAT], x, y, pixel, demoWing(coinTime), demoTilt(coinTime), 1f, coinTime);
                styledHatLift = 0f;
                canvas.save();
                canvas.translate(0f, -snap(bump));
                canvas.scale(1f, squeeze, (l + r) / 2f, rowTop + 10f * unit);
                drawSampleRow(canvas, l + 3f * unit, rowTop, r - 3f * unit, unit);
                canvas.restore();
            }
            canvas.restore();
            float keyTop = top + 4f * unit, keyBottom = keyTop + 14f * unit, keyRight = right - 5f * unit;
            float mixLeft = keyRight - 19f * unit, mineLeft = mixLeft - 4f * unit - 32f * unit;
            pixelKey(canvas, mixLeft, keyTop, keyRight, keyBottom, "", unit, pressedHit(HIT_SHUFFLE, 0), hoverHit(HIT_SHUFFLE, 0), Color.WHITE, BOARD_ORANGE);
            drawShuffle(canvas, (mixLeft + keyRight) / 2f, (keyTop + keyBottom) / 2f - px + (pressedHit(HIT_SHUFFLE, 0) ? 2f * px : 0f), Math.max(1f, Math.round(unit * 0.8f)));
            pixelKey(canvas, mineLeft, keyTop, mixLeft - 4f * unit, keyBottom, "MINE", unit * 0.86f, pressedHit(HIT_MINE, 0), hoverHit(HIT_MINE, 0),
                    mineOnly ? GREEN : Color.WHITE, mineOnly ? Color.WHITE : BOARD_ORANGE);
            coinHit(mixLeft - 2f * unit, keyTop - 4f * unit, keyRight + 5f * unit, keyBottom + 5f * unit, HIT_SHUFFLE, 0);
            coinHit(mineLeft - 5f * unit, keyTop - 4f * unit, mixLeft - 2f * unit, keyBottom + 5f * unit, HIT_MINE, 0);
            boolean trying = !worn(item);
            String label = trying ? "TRYING ON" : item.onBird() ? "YOUR BIRD" : item.inGame() ? "YOUR GAME" : "YOUR ROW";
            boardTextPaint.setTextSize(6.2f * unit);
            float tag = boardTextPaint.measureText(label) + 8f * unit;
            slab(canvas, left + 5f * unit, top - px, left + 5f * unit + tag, top + 10f * unit, px, BOARD_DARK);
            slab(canvas, left + 5f * unit + px, top, left + 5f * unit + tag - px, top + 10f * unit - px, px, trying ? BOARD_ORANGE : GREEN);
            boardText(canvas, label, left + 5f * unit + tag / 2f, top + 7f * unit, 6.2f * unit, Color.WHITE, Paint.Align.CENTER, 0f);
        }

        private void skyBox(Canvas canvas, Shop.Item sky, float l, float t, float r, float b, float p, float offset) {
            int rows = Math.min(Skies.FLOOR, (int) Math.ceil((b - t) / p));
            spriteTint();
            canvas.save();
            canvas.clipRect(l, t, r, b);
            for (int layer = 0; layer < 2; layer++) {
                Bitmap art = layer == 0 ? Skies.shown(sky.effect, Skies.phase(sky.effect, coinTime)) : Skies.shownNear(sky.effect);
                if (art == null) {
                    if (layer > 0) continue;
                    boardPaint.setColor(faded(mixColor(sky.color, 0xFF4EC0CA, 0.4f)));
                    canvas.drawRect(l, t, r, b, boardPaint);
                    continue;
                }
                float tile = Skies.WIDE * p;
                float move = offset * (layer + 1);
                lookSrc.set(0, Skies.FLOOR - rows, Skies.WIDE, Skies.FLOOR);
                for (float x = Math.round(l - (move % tile + tile) % tile); x < r; x += tile) {
                    boardShape.set(x, b - rows * p, x + tile, b);
                    canvas.drawBitmap(art, lookSrc, boardShape, spritePaint);
                }
            }
            canvas.restore();
        }

        private void drawShuffle(Canvas canvas, float x, float y, float p) {
            boardPaint.setColor(faded(BOARD_ORANGE));
            x = Math.round(x - 5f * p);
            y = Math.round(y - 3.5f * p);
            for (int side = 0; side < 2; side++) {
                for (int i = 0; i < 9; i++) {
                    int step = i < 3 ? 0 : i < 6 ? i - 2 : 4;
                    int row = side == 0 ? 1 + step : 5 - step;
                    canvas.drawRect(x + i * p, y + row * p, x + (i + 1) * p, y + (row + 1) * p, boardPaint);
                }
                float tip = side == 0 ? 5f : 1f;
                canvas.drawRect(x + 8f * p, y + (tip - 1f) * p, x + 9f * p, y + (tip + 2f) * p, boardPaint);
                canvas.drawRect(x + 9f * p, y + tip * p, x + 10f * p, y + (tip + 1f) * p, boardPaint);
            }
        }

        private void landStrip(Canvas canvas, Shop.Item land, float l, float top, float r, float b, float p, float offset) {
            Bitmap art = Scenery.land(land.effect, Scenery.landPhase(land.effect, coinTime));
            if (art == null) return;
            spriteTint();
            float tile = Scenery.LAND_WIDE * p;
            float start = l - (offset % tile + tile) % tile;
            lookSrc.set(0, 0, Scenery.LAND_WIDE, Scenery.LAND_TALL);
            canvas.save();
            canvas.clipRect(l, top, r, b);
            for (float x = Math.round(start); x < r; x += tile) {
                boardShape.set(x, top, x + tile, top + Scenery.LAND_TALL * p);
                canvas.drawBitmap(art, lookSrc, boardShape, spritePaint);
            }
            canvas.restore();
        }

        private void pipeAt(Canvas canvas, Shop.Item pipe, float x, float mouth, float end, float p, boolean down) {
            float wide = Scenery.PIPE_WIDE * p;
            int rows = Math.max(1, Math.min(Scenery.PIPE_FULL, (int) Math.ceil(Math.abs(end - mouth) / p)));
            spriteTint();
            Bitmap art = pipe == null ? unscaledPipeGreen : Scenery.pipe(pipe.effect, false, Scenery.pipePhase(pipe.effect, coinTime));
            if (art == null) return;
            int grain = pipe == null ? 2 : 1;
            lookSrc.set(0, 0, art.getWidth(), Math.min(art.getHeight(), rows * grain));
            canvas.save();
            if (down) canvas.scale(1f, -1f, x, mouth);
            boardShape.set(x, mouth, x + wide, mouth + rows * p);
            canvas.drawBitmap(art, lookSrc, boardShape, spritePaint);
            canvas.restore();
        }

        private void scoreAt(Canvas canvas, Shop.Item style, int number, float x, float y, float p, float pop) {
            spriteTint();
            int digits = number > 99 ? 3 : number > 9 ? 2 : 1;
            float wide = 0f;
            for (int i = 0, n = number; i < digits; i++, n /= 10) wide += digitWide(n % 10) * p - (i > 0 ? p : 0f);
            float at = x + wide / 2f;
            canvas.save();
            canvas.scale(pop, pop, x, y);
            for (int i = 0, n = number; i < digits; i++, n /= 10) {
                Bitmap plain = unscaledNumberBitmaps[n % 10];
                if (plain == null) continue;
                Bitmap art = style == null ? plain : Scenery.digit(style.effect, n % 10, Scenery.digitPhase(style.effect, coinTime), plain);
                at -= digitWide(n % 10) * p - (i > 0 ? p : 0f);
                boardShape.set(Math.round(at), Math.round(y - 9f * p), Math.round(at + digitWide(n % 10) * p), Math.round(y + 9f * p));
                if (art != null) canvas.drawBitmap(art, null, boardShape, spritePaint);
            }
            canvas.restore();
        }

        private float digitWide(int digit) {
            Bitmap plain = unscaledNumberBitmaps[digit];
            return plain == null ? 12f : 18f * plain.getWidth() / Math.max(1f, plain.getHeight());
        }

        private float gateAt(int gate) {
            return 0.34f + 0.32f * lookHash(gate, 97);
        }

        private void drawGameStage(Canvas canvas, Shop.Item[] look, float l, float t, float r, float ground, float unit) {
            float sky = ground - t;
            float p = Math.max(1f, Math.round(sky / 66f));
            float every = 64f * p, gap = 17f * p;
            float travel = (coinTime + 6f) * 46f * p;
            float birdAt = l + (r - l) * 0.34f;
            int first = (int) Math.floor((travel - birdAt + l) / every);
            canvas.save();
            canvas.clipRect(l, t, r, ground);
            for (int k = Math.max(0, first); k < first + (int) ((r - l) / every) + 3; k++) {
                float x = Math.round(birdAt + k * every - travel);
                float middle = t + sky * gateAt(k);
                pipeAt(canvas, look[Shop.PIPE], x, Math.round(middle - gap), t, p, true);
                pipeAt(canvas, look[Shop.PIPE], x, Math.round(middle + gap), ground, p, false);
            }
            canvas.restore();
            float along = (travel - 13f * p) / every;
            int gate = (int) Math.floor(along);
            float part = along - gate;
            float ease = part * part * (3f - 2f * part);
            float route = gateAt(gate) + (gateAt(gate + 1) - gateAt(gate)) * ease;
            float y = t + sky * route + demoSway(coinTime + 6f) * 2.2f * p;
            if (look[Shop.TRAIL] != null) demoTrail(canvas, look[Shop.TRAIL], birdAt, t + sky * route, 2.2f * p, 46f * p, p, coinTime + 6f);
            drawStyledBird(canvas, look[Shop.SKIN], look[Shop.HAT], birdAt, y, p, demoWing(coinTime + 6f), demoTilt(coinTime + 6f), 1f, coinTime);
            float pop = part < 0.12f ? 1f + 0.25f * (float) Math.sin(part / 0.12f * Math.PI) : 1f;
            scoreAt(canvas, look[Shop.SCORE], Math.max(0, gate) % 100, (l + r) / 2f, t + 13f * p, p, pop);
        }

        private void drawStage(Canvas canvas, Shop.Item[] look, Shop.Item item, float l, float t, float r, float ground, float unit, float squeeze, float bump) {
            float sky = ground - t;
            Shop.Item skin = look[Shop.SKIN], hat = look[Shop.HAT];
            if (item.kind == Shop.CRASH) {
                Shop.Item crash = look[Shop.CRASH] == null ? item : look[Shop.CRASH];
                float p = Math.max(1f, Math.round(sky / 38f));
                drawCrashScene(canvas, crash, skin, hat, l, t, r, ground, p, stageAge % STAGE_LOOP_SEC, true);
                return;
            }
            float p = Math.max(1f, (float) Math.floor(sky / 25f));
            float x = l + (r - l) * 0.55f, y = t + sky * 0.6f;
            float sway = 2.6f * p;
            float time = coinTime + 2f;
            echoSkin = skin;
            if (look[Shop.TRAIL] != null) demoTrail(canvas, look[Shop.TRAIL], x, y, sway, 62f * p, p, time);
            if (look[Shop.FLAP] != null) demoFlaps(canvas, look[Shop.FLAP], x, y, sway, 62f * p, p, time);
            boolean jumping = wearAge < JUMP_SEC && item.kind != Shop.HAT;
            float joy = clamp01(wearAge / JUMP_SEC);
            float hop = !jumping ? 0f : joy < 0.64f ? (float) Math.sin(joy / 0.64f * Math.PI) * 6f * p : (float) Math.sin((joy - 0.64f) / 0.36f * Math.PI) * 2f * p;
            float calm = jumping ? 1f - (float) Math.sin(joy * Math.PI) : 1f;
            float drop = item.kind == Shop.HAT && wearAge < 0.34f ? (1f - (wearAge / 0.34f) * (wearAge / 0.34f)) * 16f : 0f;
            float duck = item.kind == Shop.HAT && wearAge > 0.34f && wearAge < 0.56f ? (float) Math.sin((wearAge - 0.34f) / 0.22f * Math.PI) * 2.4f * p : 0f;
            float lift = drop + demoHatLift(time);
            canvas.save();
            float swap = 1f - 0.2f * (1f - squeeze);
            canvas.scale(swap, swap, x, y);
            styledHatLift = lift;
            drawStyledBird(canvas, skin, hat, x, y + demoSway(time) * sway * calm - hop + duck, p, jumping ? DEMO_WINGS[(int) (wearAge * 18f) % DEMO_WINGS.length] : demoWing(time),
                    demoTilt(time) * calm, 1f, coinTime);
            styledHatLift = 0f;
            canvas.restore();
            float puff = flipAge - 0.11f;
            if (puff > 0f && puff < 0.32f) {
                puff /= 0.32f;
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4.0 + 0.3;
                    float reach = (9f + 6f * (1f - (1f - puff) * (1f - puff))) * p;
                    block(canvas, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach * 0.8f, (2.4f - 1.4f * puff) * p, k % 2 == 0 ? 0xFFFFFFFF : 0xFFE4F4F8, 0.8f * (1f - puff));
                }
            }
        }

        private void drawCrashScene(Canvas canvas, Shop.Item crash, Shop.Item skin, Shop.Item hat, float l, float t, float r, float ground, float p, float time, boolean pipe) {
            float hitX = pipe ? r - 36f * p : (l + r) / 2f, hitY = t + (ground - t) * 0.5f;
            if (pipe && unscaledPipeGreen != null) {
                spriteTint();
                float half = p / 2f;
                float at = hitX + 7f * p;
                boardShape.set(at, t + 5f * p, at + unscaledPipeGreen.getWidth() * half, t + 5f * p + unscaledPipeGreen.getHeight() * half);
                canvas.save();
                canvas.clipRect(l, t, r, ground);
                canvas.drawBitmap(unscaledPipeGreen, null, boardShape, spritePaint);
                canvas.restore();
            }
            float age = time - STAGE_HIT_SEC;
            float x, y, tilt;
            if (age < 0f) {
                x = hitX + age * (pipe ? 74f : 30f) * p;
                y = hitY + demoSway(time) * 2.6f * p;
                tilt = demoTilt(time);
            } else {
                x = hitX - Math.min(5f, age * 14f) * p;
                y = Math.min(ground - 5f * p, hitY - 14f * p * age + 70f * p * age * age);
                float hit = demoTilt(STAGE_HIT_SEC);
                tilt = hit + (90f - hit) * Math.min(1f, age * 3.4f);
            }
            float gone = clamp01((STAGE_LOOP_SEC - time) / 0.25f);
            boolean flung = age >= 0f && hat != null && !BirdArt.HAT_SNUG[hat.effect];
            drawStyledBird(canvas, skin, flung ? null : hat, x, y, p, age < 0f ? demoWing(time) : 1, tilt, gone, coinTime);
            if (age < 0f) return;
            Bitmap cap = flung ? BirdArt.hat(hat.effect, coinTime) : null;
            if (cap != null) {
                float rest = ground - cap.getHeight() * p / 2f;
                float capY = hitY - 10f * p - 34f * p * age + 95f * p * age * age;
                boolean landed = capY >= rest;
                canvas.save();
                if (!landed) canvas.rotate(-420f * age, hitX - (4f + 22f * age) * p, capY);
                drawArt(canvas, cap, hitX - (4f + 22f * Math.min(age, 0.75f)) * p, Math.min(rest, capY), Math.max(cap.getWidth(), cap.getHeight()) * p, gone);
                canvas.restore();
            }
            boolean circling = crash.effect == 5;
            drawCrash(canvas, crash, skin, circling ? x : hitX, circling ? y : hitY, p, age);
            if (pipe && age < 0.09f) {
                boardPaint.setColor(faded(0xB0FFFFFF));
                canvas.drawRect(l, t, r, ground, boardPaint);
            }
        }

        private void spriteTint() {
            if (spritePaint == null) {
                spritePaint = new Paint();
                spritePaint.setFilterBitmap(false);
            }
            spritePaint.setAlpha(Math.round(255f * clamp01(boardAlpha)));
        }

        private void drawSampleRow(Canvas canvas, float left, float top, float right, float unit) {
            float px = pixelOf(unit);
            slab(canvas, left, top - px, right, top + BOARD_ROW_HEIGHT * unit + px, px, BOARD_DARK);
            boardPaint.setColor(faded(BOARD_PANEL));
            canvas.drawRect(Math.round(left + px), Math.round(top), Math.round(right - px), Math.round(top + BOARD_ROW_HEIGHT * unit), boardPaint);
            plainBoardRow();
            boardRow(canvas, coinSample, "7", left - 5f * unit, right - left + 13f * unit, top, unit, false);
        }

        private void drawKinds(Canvas canvas, float left, float top, float right, float unit) {
            float px = pixelOf(unit);
            float gap = 2.5f * unit, tall = (coinShape == SHAPE_WIDE ? 14.5f : 18f) * unit, text = coinShape == SHAPE_WIDE ? 7.4f : 8.2f;
            int group = Shop.group(coinKind);
            int[] kinds = Shop.GROUPS[group];
            slab(canvas, left, top, right, top + tall, px, BOARD_TAB_IDLE);
            float each = (right - left) / Shop.GROUPS.length;
            for (int k = 0; k < Shop.GROUPS.length; k++) coinHit(left + k * each, top - unit, left + (k + 1) * each, top + tall + unit, HIT_GROUP, k);
            pillSpot.set(left + group * each, top, left + (group + 1) * each, top + tall);
            settle(groupPill, pillSpot);
            slab(canvas, groupPill.left, groupPill.top, groupPill.right, groupPill.bottom, px, BOARD_ORANGE);
            polish(canvas, groupPill.left, groupPill.top + px, groupPill.right, groupPill.bottom - px, 0.7f);
            for (int k = 0; k < Shop.GROUPS.length; k++) {
                float from = left + k * each;
                float covered = clamp01((Math.min(groupPill.right, from + each) - Math.max(groupPill.left, from)) / each);
                int ink = mixColor(hoverHit(HIT_GROUP, k) ? BOARD_ORANGE : BOARD_DARK, Color.WHITE, covered);
                boardText(canvas, Shop.GROUP_NAMES[k], from + each / 2f, top + tall / 2f + text * 0.36f * unit, text * unit, ink, Paint.Align.CENTER, each - 6f * unit);
            }
            float line = top + tall + gap;
            float slide = kindAge < 0.22f && group != fromGroup ? (1f - clamp01(kindAge / 0.22f)) * 10f * unit * (group > fromGroup ? 1f : -1f) : 0f;
            for (int k = 0; k < kinds.length; k++) {
                kindBox(k, kinds.length, left + slide, line, right + slide, gap, tall);
                boolean here = kinds[k] == coinKind;
                float l = boardShape.left, r = boardShape.right, t = boardShape.top, b = boardShape.bottom;
                coinHit(l - gap / 2f, t - unit, r + gap / 2f, b + unit, HIT_KIND, kinds[k]);
                slab(canvas, l, t, r, b, px, hoverHit(HIT_KIND, kinds[k]) && !here ? mixColor(BOARD_TAB_IDLE, Color.WHITE, 0.3f) : BOARD_TAB_IDLE);
                if (here) pillSpot.set(l, t, r, b);
            }
            settle(pill, pillSpot);
            pillPlaced = pillPlaced || !coinGhost;
            slab(canvas, pill.left, pill.top, pill.right, pill.bottom, px, BOARD_DARK);
            for (int k = 0; k < kinds.length; k++) {
                kindBox(k, kinds.length, left + slide, line, right + slide, gap, tall);
                float across = clamp01((Math.min(pill.right, boardShape.right) - Math.max(pill.left, boardShape.left)) / boardShape.width());
                float x = boardShape.centerX(), y = boardShape.top, room = boardShape.width() - 4f * unit;
                boardText(canvas, Shop.KIND_NAMES[kinds[k]], x, y + tall / 2f + (text - 0.8f) * 0.36f * unit, (text - 0.8f) * unit, mixColor(BOARD_DARK, Color.WHITE, across), Paint.Align.CENTER, room);
            }
        }

        private void settle(RectF box, RectF to) {
            if (coinGhost || !pillPlaced) box.set(to);
            else chase(box, to, 20f);
        }

        private void kindBox(int index, int count, float left, float top, float right, float gap, float tall) {
            float width = (right - left - gap * (count - 1)) / count;
            float x = left + index * (width + gap);
            boardShape.set(Math.round(x), Math.round(top), Math.round(x + width), Math.round(top + tall));
        }

        private void drawShelves(Canvas canvas, float left, float top, float right, float bottom, float unit) {
            float px = pixelOf(unit);
            slab(canvas, left, top, right, bottom, px, BOARD_DARK);
            left = Math.round(left + px);
            top = Math.round(top + px);
            right = Math.round(right - px);
            bottom = Math.round(bottom - px);
            List<Shop.Item> items = items();
            int across = Math.max(3, Math.round((right - left) / unit / CELL_WIDTH));
            float cellW = (right - left) / across;
            float cellH = Math.round(CELL_HEIGHT * unit);
            if (!coinGhost) {
                boolean fresh = shelves.height() <= 0f;
                shelves.set(left, top, right, bottom);
                cols = across;
                cell = cellW;
                cellHeight = cellH;
                scrollMax = Math.max(0f, rowsOf(items.size()) * cellH - (bottom - top));
                if (fresh) pickStart();
                if (!dragging && goal < 0f && velocity == 0f && scroll > scrollMax) scroll = scrollMax;
            }
            float at = Math.round(scroll);
            canvas.save();
            canvas.clipRect(left, top, right, bottom);
            boardPaint.setColor(faded(WALL));
            canvas.drawRect(left, top, right, bottom, boardPaint);
            boardPaint.setColor(faded(0x2A543847));
            for (float x = left + cellW / 2f; x < right; x += cellW / 2f) canvas.drawRect(snap(x), top, snap(x) + px, bottom, boardPaint);
            int first = Math.max(0, (int) Math.floor(at / cellH));
            int rows = Math.max(rowsOf(items.size()), (int) Math.ceil((bottom - top) / cellH));
            for (int row = first - 1; row <= rows; row++) {
                float plank = top + row * cellH - at + Math.round(PLANK * unit);
                if (plank > bottom || plank + 16f * unit < top) continue;
                drawPlank(canvas, left, right, plank, unit, px);
            }
            int column = selected % cols, line = selected / cols;
            float ringTop = top + line * cellH + 1.5f * unit;
            spot.set(left + column * cellW + 2f * unit, ringTop, left + (column + 1) * cellW - 2f * unit, ringTop + cellH - 2f * unit);
            if (!coinGhost) glide(spot);
            if (!items.isEmpty()) {
                drawBeam(canvas, left + (column + 0.5f) * cellW, top + line * cellH - at, unit, px);
            } else {
                float middle = (top + bottom) / 2f, wideBox = Math.min(right - left - 20f * unit, 176f * unit);
                float centre = (left + right) / 2f;
                slab(canvas, centre - wideBox / 2f, middle - 19f * unit, centre + wideBox / 2f, middle + 19f * unit, px, BOARD_DARK);
                slab(canvas, centre - wideBox / 2f + px, middle - 19f * unit + px, centre + wideBox / 2f - px, middle + 19f * unit - px, px, BOARD_PANEL_EDGE);
                boardText(canvas, "NOTHING HERE YET", centre, middle - 2f * unit, 10f * unit, BOARD_ORANGE, Paint.Align.CENTER, wideBox - 12f * unit);
                boardText(canvas, "Things you get will show up here", centre, middle + 10f * unit, 7f * unit, BOARD_DARK, Paint.Align.CENTER, wideBox - 12f * unit);
            }
            if (kindAge > 0.2f && !items.isEmpty()) {
                float pulse = coinKeyFocus && coinFocusAction == HIT_ITEM ? (float) Math.sin(coinTime * 6f) * px : 0f;
                drawPick(canvas, ring.left - pulse, ring.top - at - pulse, ring.right + pulse, ring.bottom - at + pulse, px,
                        coinKeyFocus && coinFocusAction == HIT_ITEM ? BOARD_ORANGE : COIN_GOLD);
            }
            for (int i = first * across; i < items.size(); i++) {
                float cellTop = top + i / across * cellH - at;
                if (cellTop > bottom) break;
                float cellLeft = left + i % across * cellW;
                drawCell(canvas, items.get(i), i, i - first * across, cellLeft, cellTop, cellW, unit, px);
                coinHit(cellLeft, cellTop, cellLeft + cellW, cellTop + cellH, HIT_ITEM, i);
            }
            boardPaint.setColor(faded(0x33301828));
            canvas.drawRect(left, top, right, top + 2f * px, boardPaint);
            if (scrollMax > 0f && scrollAge < 1.2f) {
                float show = clamp01((1.2f - scrollAge) / 0.4f);
                float track = bottom - top - 6f * unit;
                float thumb = Math.max(14f * unit, track * (bottom - top) / (rowsOf(items.size()) * cellH));
                float thumbTop = top + 3f * unit + (track - thumb) * clamp01(at / scrollMax);
                boardPaint.setColor(faded(scaleAlpha(0xFFFFF1D0, show)));
                canvas.drawRect(right - 3f * px, snap(thumbTop), right - px, snap(thumbTop + thumb), boardPaint);
            }
            canvas.restore();
        }

        private void drawPick(Canvas canvas, float left, float top, float right, float bottom, float px, int color) {
            left = Math.round(left);
            top = Math.round(top);
            right = Math.round(right);
            bottom = Math.round(bottom);
            boardPaint.setColor(faded(0x70FFD45A));
            canvas.drawRect(left + px, top + px, right - px, bottom - px, boardPaint);
            hoop(canvas, left - px, top - px, right + px, bottom + px, px * 4f, BOARD_DARK);
            hoop(canvas, left, top, right, bottom, px * 2f, color);
            boardPaint.setColor(faded(0xCCFFF6C8));
            canvas.drawRect(left + px, top, right - px, top + px * 0.75f, boardPaint);
        }

        private void hoop(Canvas canvas, float left, float top, float right, float bottom, float thick, int color) {
            boardPaint.setColor(faded(color));
            float cut = thick / 2f;
            canvas.drawRect(left + cut, top, right - cut, top + thick, boardPaint);
            canvas.drawRect(left + cut, bottom - thick, right - cut, bottom, boardPaint);
            canvas.drawRect(left, top + cut, left + thick, bottom - cut, boardPaint);
            canvas.drawRect(right - thick, top + cut, right, bottom - cut, boardPaint);
        }

        private void glide(RectF to) {
            if (!ringPlaced) {
                ring.set(to);
                ringPlaced = true;
                return;
            }
            chase(ring, to, 24f);
        }

        private void chase(RectF from, RectF to, float speed) {
            float pull = 1f - (float) Math.exp(-frame * speed);
            from.left += (to.left - from.left) * pull;
            from.top += (to.top - from.top) * pull;
            from.right += (to.right - from.right) * pull;
            from.bottom += (to.bottom - from.bottom) * pull;
        }

        private void drawPlank(Canvas canvas, float left, float right, float y, float unit, float px) {
            float face = Math.max(px * 2f, Math.round(3f * unit));
            float front = Math.max(px * 3f, Math.round(6f * unit));
            boardPaint.setColor(faded(WOOD));
            canvas.drawRect(left, y, right, y + face, boardPaint);
            boardPaint.setColor(faded(WOOD_LIGHT));
            canvas.drawRect(left, y, right, y + px, boardPaint);
            boardPaint.setColor(faded(WOOD_FRONT));
            canvas.drawRect(left, y + face, right, y + face + front, boardPaint);
            boardPaint.setColor(faded(WOOD_DEEP));
            canvas.drawRect(left, y + face + front - px, right, y + face + front, boardPaint);
            if (uiLit) {
                polish(canvas, left, y + face, right, y + face + front, 0.7f);
                gleam.under(canvas, left, y + face + front, right, y + face + front + 13f * unit, 0.62f * boardAlpha);
                return;
            }
            boardPaint.setColor(faded(0x40301828));
            canvas.drawRect(left, y + face + front, right, y + face + front + 3f * px, boardPaint);
        }

        private void drawBeam(Canvas canvas, float x, float top, float unit, float px) {
            float grow = clamp01(pickAge / 0.18f);
            float plank = top + Math.round(PLANK * unit);
            float tall = plank - top;
            int steps = 7;
            boardPaint.setColor(faded(scaleAlpha(0x66FFF1B8, grow)));
            for (int i = 0; i < steps; i++) {
                float half = snap((9f + i * 3f) * unit * (0.6f + 0.4f * grow));
                canvas.drawRect(snap(x) - half, Math.round(top + tall * i / steps), snap(x) + half, Math.round(top + tall * (i + 1) / steps), boardPaint);
            }
        }

        private float land(float t) {
            if (t <= 0f) return 0f;
            if (t >= 1f) return 1f;
            if (t < 0.55f) return (t / 0.55f) * (t / 0.55f);
            float x = (t - 0.55f) / 0.45f;
            return 1f - 0.16f * 4f * x * (1f - x) * (1f - x * 0.5f);
        }

        private void drawCell(Canvas canvas, Shop.Item item, int index, int order, float left, float top, float width, float unit, float px) {
            float x = left + width / 2f;
            float plank = top + Math.round(PLANK * unit);
            float fall = coinGhost ? 1f : clamp01((kindAge - order * DROP_STAGGER) / DROP_SEC);
            boolean mine = index == selected;
            if (mine) {
                payX = x;
                payY = plank - 12f * unit;
            }
            float keep = boardAlpha;
            boolean wearing = worn(item);
            if (wearing && !mine) {
                float inset = Math.round(2f * unit);
                float cellBottom = top + Math.round(CELL_HEIGHT * unit) - Math.round(0.5f * unit);
                boardPaint.setColor(faded(0x3869D050));
                canvas.drawRect(Math.round(left) + inset, Math.round(top) + inset, Math.round(left + width) - inset, plank, boardPaint);
                hoop(canvas, Math.round(left) + inset, Math.round(top) + inset, Math.round(left + width) - inset, Math.round(cellBottom), px * 1.5f, GREEN);
            }
            boardAlpha = keep * clamp01(fall * 4f);
            float lift = 0f;
            if (mine) lift = backOut(pickAge / 0.24f, 3f) * 3f * unit + (0.5f + 0.5f * (float) Math.sin(coinTime * 3.4f)) * 1.4f * unit;
            float y = plank - Math.round((1f - land(fall)) * 30f * unit) - Math.round(lift);
            if (lift > 0f) {
                boardPaint.setColor(faded(0x44301828));
                canvas.drawRect(snap(x - 14f * unit), plank, snap(x + 14f * unit), plank + 2f * px, boardPaint);
            }
            float shake = mine && pickAge < 0.35f && !owned(item) && !item.earned() && wallet != null && wallet.balance < item.price
                    ? (float) Math.sin(pickAge * 55f) * 1.6f * unit * (1f - pickAge / 0.35f) : 0f;
            drawProduct(canvas, item, x + snap(shake), y, width, unit, index);
            boardAlpha = keep * clamp01(fall * 3f - 1f);
            drawTag(canvas, item, x, plank + 4.5f * unit, unit, px, mine, kindAge - order * DROP_STAGGER - DROP_SEC * 0.5f);
            boardAlpha = keep;
        }

        private void drawProduct(Canvas canvas, Shop.Item item, float x, float floor, float room, float unit, int seed) {
            float px = pixelOf(unit);
            boolean locked = item.earned() && !owned(item);
            float half = Math.round((room - 9f * unit) / 2f);
            float l = snap(x) - half, r = snap(x) + half, b = Math.round(floor), t = Math.round(floor - 23f * unit);
            if (item.kind == Shop.BADGE) {
                float y = floor - 12f * unit;
                int sprite = item.effect >= 0 && item.effect < BADGE_SPRITES.length ? BADGE_SPRITES[item.effect] : -1;
                if (locked && sprite >= 0) {
                    drawArt(canvas, Pixels.shadow(sprite), x, y, 21f * unit, 1f);
                    drawArt(canvas, Pixels.shadow(sprite), x, y, 21f * unit, 1f);
                    drawSprite(canvas, SP_LOCK, x + 9f * unit, floor - 6f * unit, 11f * unit, 1f);
                } else {
                    drawBadge(canvas, item.effect, x, y, unit * 2f);
                }
                return;
            }
            if (item.kind == Shop.SKIN || item.kind == Shop.HAT) {
                boolean skin = item.kind == Shop.SKIN;
                Bitmap hat = skin ? null : BirdArt.hat(item.effect, coinTime);
                float fit = hat == null ? 1.7f * unit : Math.min(3f * unit, Math.min(25f * unit / hat.getHeight(), 44f * unit / hat.getWidth()));
                float p = Math.max(1f, skin ? Math.round(fit) : (float) Math.floor(fit));
                float keep = locked ? 0.4f : 1f;
                boolean picked = seed == selected || seed < 0;
                float rest = (coinTime + seed * 0.83f) % 3.6f;
                int frame = picked || rest < 0.5f ? (int) (coinTime * 9f + seed) % 3 : 1;
                if (skin) {
                    drawStyledBird(canvas, item, null, x, floor - BirdArt.TALL * p / 2f, p, frame, 0f, keep, coinTime);
                } else if (hat != null) {
                    canvas.save();
                    if (picked) canvas.rotate((float) (Math.sin(pickAge * 13f) * Math.exp(-pickAge * 2.6f)) * 11f, x, floor);
                    drawArt(canvas, hat, x, floor - hat.getHeight() * p / 2f, Math.max(hat.getWidth(), hat.getHeight()) * p, keep);
                    canvas.restore();
                }
                if (locked) drawSprite(canvas, SP_LOCK, x + 12f * unit, floor - 6f * unit, 11f * unit, 1f);
                return;
            }
            if (item.kind == Shop.PIPE) {
                float p = Math.max(1f, Math.round(1.05f * unit));
                pipeAt(canvas, item, snap(x - 13f * p), Math.round(floor - 25f * unit), Math.round(floor), p, false);
                if (locked) drawSprite(canvas, SP_LOCK, x, floor - 9f * unit, 14f * unit, 1f);
                return;
            }
            if (item.kind == Shop.SCORE) {
                scoreAt(canvas, item, scoreSamples[Math.abs(seed) % scoreSamples.length], x, floor - 12f * unit, Math.max(1f, Math.round(1.2f * unit)), 1f);
                if (locked) drawSprite(canvas, SP_LOCK, x + 14f * unit, floor - 6f * unit, 11f * unit, 1f);
                return;
            }
            slab(canvas, l, t, r, b, px, BOARD_DARK);
            switch (item.kind) {
                case Shop.SKY:
                    skyBox(canvas, item, l + px, t + px, r - px, b - px, Math.max(1f, Math.round((b - t) / 74f)), coinTime * 5f * unit);
                    break;
                case Shop.LAND:
                    slab(canvas, l + px, t + px, r - px, b - px, px, 0xFF4EC0CA);
                    landStrip(canvas, item, l + 2f * px, t + 7f * unit, r - 2f * px, b - 2f * px, Math.max(1f, Math.round(0.8f * unit)), coinTime * 12f * unit);
                    break;
                case Shop.TRAIL:
                case Shop.FLAP:
                case Shop.CRASH: {
                    slab(canvas, l + px, t + px, r - px, b - px, px, 0xFF4EC0CA);
                    canvas.save();
                    canvas.clipRect(l + 2f * px, t + 2f * px, r - 2f * px, b - 2f * px);
                    Shop.Item[] worn = coinSample == null ? null : lookOf(coinSample);
                    Shop.Item skin = worn == null ? null : worn[Shop.SKIN];
                    echoSkin = skin;
                    if (item.kind == Shop.FLAP) {
                        float p = Math.max(1f, Math.round(0.75f * unit));
                        float time = coinTime + 2f + seed * 0.31f;
                        float bx = (l + r) / 2f + 3f * p, by = t + (b - t) * 0.42f;
                        demoFlaps(canvas, item, bx, by, 2f * p, 40f * p, p, time);
                        drawStyledBird(canvas, skin, null, bx, by + demoSway(time) * 2f * p, p, demoWing(time), demoTilt(time), 1f, coinTime);
                    } else if (item.kind == Shop.TRAIL) {
                        float p = Math.max(1f, Math.round(0.8f * unit));
                        float time = coinTime + 2f + seed * 0.31f;
                        float bx = r - 11f * p, by = (t + b) / 2f;
                        demoTrail(canvas, item, bx, by, 2f * p, 62f * p, p, time);
                        drawStyledBird(canvas, skin, null, bx, by + demoSway(time) * 2f * p, p, demoWing(time), demoTilt(time), 1f, coinTime);
                    } else {
                        float p = Math.max(1f, Math.round(0.6f * unit));
                        drawCrashScene(canvas, item, skin, null, l, t, r, b, p, (coinTime + seed * 0.43f) % STAGE_LOOP_SEC, false);
                    }
                    canvas.restore();
                    break;
                }
                case Shop.NAME:
                    slab(canvas, l + px, t + px, r - px, b - px, px, BOARD_PANEL_EDGE);
                    lookText(canvas, item, item.name, x, t + 15f * unit, 10f * unit, Paint.Align.CENTER, r - l - 7f * unit, seed);
                    break;
                case Shop.ROW:
                    slab(canvas, l + px, t + px, r - px, b - px, px, BOARD_PANEL_EDGE);
                    lookBackground(canvas, item, l + 3f * px, t + 3f * px, r - 3f * px, b - 3f * px, unit, seed);
                    break;
                case Shop.GLOW:
                    slab(canvas, l + px, t + px, r - px, b - px, px, BOARD_PANEL);
                    lookGlow(canvas, item, l + 2f * px, t + 2f * px, r - 2f * px, b - 2f * px, unit * 1.2f);
                    break;
                default:
                    slab(canvas, l + px, t + px, r - px, b - px, px, mixColor(0xFF2A3050, item.color, 0.2f));
                    canvas.save();
                    canvas.clipRect(l + px, t + px, r - px, b - px);
                    lookMotion(canvas, item, l + px, t + px, r - px, b - px, unit, seed + 7);
                    canvas.restore();
                    int icon = MOTION_ICONS[Math.max(0, Math.min(MOTION_ICONS.length - 1, item.effect))];
                    if (icon >= 0 && !locked) drawSprite(canvas, icon, x, (t + b) / 2f, 13f * unit, 1f);
                    break;
            }
            if (locked) {
                slab(canvas, l + px, t + px, r - px, b - px, px, 0x80543847);
                drawSprite(canvas, SP_LOCK, x, (t + b) / 2f, 14f * unit, 1f);
            }
        }

        private void drawTag(Canvas canvas, Shop.Item item, float x, float top, float unit, float px, boolean mine, float age) {
            boolean owned = owned(item);
            boolean worn = worn(item);
            String label;
            int paper;
            int ink;
            boolean coin = false;
            if (worn) {
                label = "ON";
                paper = GREEN;
                ink = Color.WHITE;
            } else if (owned) {
                label = "YOURS";
                paper = 0xFFE3F2C0;
                ink = 0xFF3F7F30;
            } else if (item.earned()) {
                label = item.gotLabel(have(item));
                paper = 0xFF5B5470;
                ink = Color.WHITE;
            } else {
                label = item.priceLabel();
                paper = item.price >= Shop.VIP_PRICE ? COIN_GOLD : CREAM;
                ink = wallet == null || shownBalance() >= item.price ? BOARD_DARK : 0xFFB02A2E;
                coin = true;
            }
            float size = 6.8f * unit;
            boardTextPaint.setTextSize(size);
            float text = boardTextPaint.measureText(label);
            float half = Math.round((text + (coin ? 19f : 9f) * unit) / 2f);
            float swing = age > 0f && age < 1.4f ? (float) (Math.sin(age * 15f) * Math.exp(-age * 3.6f)) * 9f : 0f;
            if (mine && pickAge < 1.2f) swing += (float) (Math.sin(pickAge * 17f) * Math.exp(-pickAge * 4f)) * 6f;
            float pop = worn && mine && wearAge < 0.35f ? 1f + 0.35f * (float) Math.sin(wearAge / 0.35f * Math.PI) : 1f;
            canvas.save();
            canvas.translate(snap(x), Math.round(top));
            if (swing != 0f) canvas.rotate(swing);
            if (pop != 1f) canvas.scale(pop, pop, 0f, 5f * unit);
            slab(canvas, -half, 0f, half, 11f * unit, px, BOARD_DARK);
            slab(canvas, -half + px, px, half - px, 11f * unit - px, px, paper);
            polish(canvas, -half + px, px * 2f, half - px, 11f * unit - px * 2f, 0.4f);
            float textX = coin ? 5f * unit : 0f;
            boardText(canvas, label, textX, 8f * unit, size, ink, Paint.Align.CENTER, 0f);
            if (coin) drawSprite(canvas, SP_PCOIN, textX - text / 2f - 5.5f * unit, 5.5f * unit, 8.6f * unit, 1f);
            canvas.restore();
        }

        private void drawCounter(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit) {
            float px = pixelOf(unit);
            boolean tall = bottom - top > 70f * unit;
            lift(canvas, left, top, right, bottom, 9f * unit, 0.8f);
            slab(canvas, left, top, right, bottom, px, BOARD_DARK);
            slab(canvas, left + px, top + px, right - px, bottom - px, px, WOOD_FRONT);
            boardPaint.setColor(faded(0x558A4A20));
            float seam = (right - left) / Math.max(4, Math.round((right - left) / (34f * unit)));
            for (float x = left + seam; x < right - px * 3f; x += seam) canvas.drawRect(snap(x), top + 7f * unit, snap(x) + px, bottom - px * 2f, boardPaint);
            slab(canvas, left + px, top + px, right - px, top + 6f * unit, px, WOOD);
            boardPaint.setColor(faded(WOOD_LIGHT));
            canvas.drawRect(left + 3f * px, top + px, right - 3f * px, top + 2f * px, boardPaint);
            polish(canvas, left + px, top + 6f * unit, right - px, bottom - px, 0.6f);

            float buttonWidth = tall ? right - left - 16f * unit : 74f * unit;
            float buttonHeight = tall ? 28f * unit : 24f * unit;
            float buttonLeft = tall ? left + 8f * unit : right - 7f * unit - buttonWidth;
            float buttonTop = tall ? bottom - 9f * unit - buttonHeight : top + 13f * unit;
            float textLeft = left + 9f * unit;
            float room = tall ? right - left - 18f * unit : buttonLeft - textLeft - 6f * unit;
            float nameY = top + (tall ? 23f : 20.5f) * unit;
            boolean nothing = mineOnly && items().isEmpty();
            boolean vip = !nothing && item.price >= Shop.VIP_PRICE;
            float nameSize = (tall ? 13f : 11f) * unit;
            float nameRoom = room - (vip ? 21f * unit : 0f);
            outlinedText(canvas, nothing ? "My things" : item.name, textLeft, nameY, nameSize, Color.WHITE, Paint.Align.LEFT, nameRoom);
            if (vip) {
                boardTextPaint.setTextSize(nameSize);
                float tag = textLeft + Math.min(nameRoom, boardTextPaint.measureText(item.name)) + 4f * unit;
                slab(canvas, tag, nameY - 8f * unit, tag + 16f * unit, nameY + unit, px, BOARD_DARK);
                slab(canvas, tag + px, nameY - 8f * unit + px, tag + 16f * unit - px, nameY + unit - px, px, COIN_GOLD);
                boardText(canvas, "VIP", tag + 8f * unit, nameY - 1.4f * unit, 5.8f * unit, 0xFF6A3A00, Paint.Align.CENTER, 0f);
            }

            String line;
            String label;
            int face = Color.WHITE;
            int ink = BOARD_ORANGE;
            float share = -1f;
            int fill = GREEN;
            if (wallet == null) {
                line = "Opening the shop...";
                label = "...";
            } else if (nothing) {
                line = "Nothing on this shelf";
                label = "SHOW ALL";
            } else if (worn(item)) {
                line = item.place();
                label = "TAKE OFF";
            } else if (owned(item)) {
                line = "In your collection";
                label = "WEAR";
                face = GREEN;
                ink = Color.WHITE;
            } else if (item.earned()) {
                line = have(item) >= item.need ? "Unlocks after your next run" : item.goal();
                label = "LOCKED";
                face = BOARD_TAB_IDLE;
                ink = BOARD_DARK;
                share = have(item) / (float) Math.max(1, item.need);
                fill = 0xFF8A6FE8;
            } else if (item.id.equals(confirming)) {
                line = "Tap again to pay";
                label = "SURE?";
                face = BOARD_ORANGE;
                ink = Color.WHITE;
                share = 1f - confirmAge / CONFIRM_SEC;
                fill = BOARD_ORANGE;
            } else if (wallet.balance >= item.price) {
                line = null;
                label = "BUY";
                face = GREEN;
                ink = Color.WHITE;
            } else {
                int owed = item.price - wallet.balance;
                if (owed != owedKey || owedText == null) {
                    owedKey = owed;
                    owedText = String.format(Locale.US, "%,d to go", owed);
                }
                line = owedText;
                label = "BUY";
                face = BOARD_TAB_IDLE;
                ink = BOARD_DARK;
                share = wallet.balance / (float) item.price;
                fill = COIN_GOLD;
            }
            boolean noted = coinNoteAge < COIN_NOTE_SEC && !coinNote.isEmpty();
            if (noted) line = coinNote;
            float lineY = nameY + (tall ? 15f : 12f) * unit;
            if (line == null) {
                drawCoin(canvas, textLeft + 5f * unit, lineY - 2.6f * unit, 4.2f * unit);
                boardText(canvas, item.priceLabel(), textLeft + 12f * unit, lineY, 8f * unit, CREAM, Paint.Align.LEFT, room - 12f * unit);
            } else {
                boardText(canvas, line, textLeft, lineY, 7.4f * unit, noted ? 0xFFFFD45C : CREAM, Paint.Align.LEFT, room);
            }
            if (share >= 0f) meter(canvas, textLeft, lineY + 3.5f * unit, textLeft + Math.min(room, 130f * unit), lineY + 9.5f * unit, share, fill, px);
            if (tall && buttonTop - lineY > 62f * unit) {
                float show = Math.max(0.05f, backOut(pickAge / 0.3f, 2.4f));
                float middle = (left + right) / 2f;
                float stand = (lineY + buttonTop) / 2f + 27f * unit;
                boardPaint.setColor(faded(0x40301828));
                canvas.drawRect(snap(middle - 26f * unit), stand, snap(middle + 26f * unit), stand + 3f * px, boardPaint);
                canvas.save();
                canvas.scale(show, show, middle, stand);
                drawProduct(canvas, item, middle, stand - 2f * unit - (0.5f + 0.5f * (float) Math.sin(coinTime * 3.4f)) * 2f * unit, 118f * unit, unit * 1.8f, -1);
                canvas.restore();
            }
            float beat = item.id.equals(confirming) ? 1f + 0.03f * (float) Math.sin(coinTime * 10f) : 1f;
            canvas.save();
            canvas.scale(beat, beat, buttonLeft + buttonWidth / 2f, buttonTop + buttonHeight / 2f);
            pixelKey(canvas, buttonLeft, buttonTop, buttonLeft + buttonWidth, buttonTop + buttonHeight, label, unit * 1.12f,
                    pressedHit(HIT_ACTION, 0), hoverHit(HIT_ACTION, 0), face, ink);
            canvas.restore();
            coinHit(buttonLeft - 3f * unit, buttonTop - 3f * unit, buttonLeft + buttonWidth + 3f * unit, buttonTop + buttonHeight + 4f * unit, HIT_ACTION, 0);
        }

        void drawOver(Canvas canvas, float unit) {
            if (coinClosing || payAge > PAY_SEC + PARTY_SEC) return;
            if (payAge < PAY_SEC) {
                for (int k = 0; k < 8; k++) {
                    float t = (payAge - k * 0.016f) / 0.27f;
                    if (t <= 0f || t >= 1f) continue;
                    float ease = t * t * (3f - 2f * t);
                    float x = coinPurseX + (payX - coinPurseX) * ease + (lookHash(k, 3) - 0.5f) * 22f * unit * (float) Math.sin(t * Math.PI);
                    float y = coinPurseY + (payY - coinPurseY) * ease - (float) Math.sin(t * Math.PI) * (18f + 16f * lookHash(k, 5)) * unit;
                    drawArt(canvas, Pixels.spin((int) (payAge * 26f + k)), x, y, 14f * pixelOf(unit * 0.8f), 1f);
                }
            }
            float age = payAge - PAY_SEC * 0.55f;
            if (age <= 0f || age >= PARTY_SEC) return;
            float px = pixelOf(unit);
            for (int k = 0; k < 24; k++) {
                float angle = lookHash(k, 21) * 6.283f;
                float speed = (34f + 62f * lookHash(k, 22)) * unit;
                float cx = payX + (float) Math.cos(angle) * speed * age * (1f - age * 0.3f);
                float cy = payY + (float) Math.sin(angle) * speed * age - 26f * unit * age + 92f * unit * age * age;
                float bit = px * (lookHash(k, 23) > 0.5f ? 3f : 2f);
                float wide = Math.max(px, Math.abs((float) Math.cos(age * 9f + k)) * bit);
                boardPaint.setColor(faded(scaleAlpha(CONFETTI[k % CONFETTI.length], clamp01((PARTY_SEC - age) * 3f))));
                canvas.drawRect(snap(cx - wide / 2f), snap(cy - bit / 2f), snap(cx + wide / 2f), snap(cy + bit / 2f), boardPaint);
            }
        }
    }

    private static float coinButtonPixel(float height) {
        return Math.max(1f, (float) Math.floor(height * 0.54f / 12f));
    }

    private static float coinTextLeft(float height) {
        return height * 0.5f + 8f * coinButtonPixel(height) + height * 0.14f;
    }

    private void layoutCoinButton() {
        float height = settingsButtonBitmap != null ? settingsButtonBitmap.getHeight() : 28f * scale;
        float x = safeInsetLeft + cornerMargin;
        float y = systemBarTop + cornerMargin;
        ensureBoardPaints();
        boardTextPaint.setTextSize(height * 0.56f);
        String balance = balanceLabel();
        float width = coinTextLeft(height) + boardTextPaint.measureText(balance) + height * 0.42f;
        coinButtonRect.set((int) x, (int) y, (int) (x + width), (int) (y + height));
    }

    private void drawCoinButton(Canvas canvas) {
        if (!coinsOn()) {
            coinButtonRect.setEmpty();
            return;
        }
        layoutCoinButton();
        float keep = boardAlpha;
        boardAlpha = 1f;
        float unit = coinButtonRect.height() / 28f;
        float drop = coinBtnProgress * 2f * unit;
        RectF rect = coinRect;
        rect.set(coinButtonRect.left, coinButtonRect.top, coinButtonRect.right, coinButtonRect.bottom);
        drawPill(canvas, rect.left, rect.top, rect.right, rect.bottom, unit, drop);
        float bump = coinBumpScale();
        float pixel = coinButtonPixel(rect.height());
        float faceX = rect.left + rect.height() * 0.5f;
        float faceY = rect.centerY() + drop;
        canvas.save();
        canvas.scale(bump, bump, faceX, faceY);
        purseSpin = true;
        drawCoinSprite(canvas, Math.round(faceX), Math.round(faceY), pixel);
        purseSpin = false;
        canvas.restore();
        String balance = balanceLabel();
        boardText(canvas, balance, rect.left + coinTextLeft(rect.height()), rect.centerY() + drop + rect.height() * 0.19f, rect.height() * 0.56f,
                BOARD_ORANGE, Paint.Align.LEFT, 0f);
        if (coinDot()) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(coinTime * 4f);
            boardPaint.setColor(BOARD_DARK);
            canvas.drawCircle(rect.right - unit * 2f, rect.top + unit * 3f + drop, unit * (5.2f + pulse * 0.6f), boardPaint);
            boardPaint.setColor(BOARD_DROP);
            canvas.drawCircle(rect.right - unit * 2f, rect.top + unit * 2.6f + drop, unit * (4f + pulse * 0.6f), boardPaint);
        }
        boardAlpha = keep;
    }

    private void drawTwistChip(Canvas canvas, boolean interactive) {
        if (challengeTwist <= Challenges.ANY || !settingShowCoins) {
            twistChipRect.setEmpty();
            return;
        }
        ensureBoardPaints();
        float keep = boardAlpha;
        boardAlpha = 1f;
        float unit = scale;
        String label = Challenges.TWIST_NAMES[challengeTwist].toUpperCase(Locale.US) + " CHALLENGE";
        float size = 7.6f * unit;
        boardTextPaint.setTextSize(size);
        float textWidth = boardTextPaint.measureText(label);
        float height = 17f * unit;
        float width = textWidth + (interactive ? 26f : 14f) * unit;
        float x = safeInsetLeft + (screenWidth - safeInsetLeft - safeInsetRight - width) / 2f;
        float y = systemBarTop + cornerMargin;
        if (gameState == GameState.HOME && !coinButtonRect.isEmpty()) {
            x = coinButtonRect.left;
            y = coinButtonRect.bottom + 8f * unit;
        }
        boardShape.set(x, y, x + width, y + height);
        boardPaint.setColor(0xCC543847);
        pixelRound(canvas, boardShape, height / 2f, boardPaint);
        boardText(canvas, label, x + 7f * unit + textWidth / 2f, y + height / 2f + size * 0.36f, size, COIN_GOLD, Paint.Align.CENTER, 0f);
        if (interactive) {
            float cx = x + width - 10f * unit;
            float cy = y + height / 2f;
            boardPaint.setColor(Color.WHITE);
            boardPaint.setStyle(Paint.Style.STROKE);
            boardPaint.setStrokeWidth(1.6f * unit);
            boardPaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(cx - 2.6f * unit, cy - 2.6f * unit, cx + 2.6f * unit, cy + 2.6f * unit, boardPaint);
            canvas.drawLine(cx + 2.6f * unit, cy - 2.6f * unit, cx - 2.6f * unit, cy + 2.6f * unit, boardPaint);
            boardPaint.setStyle(Paint.Style.FILL);
            boardPaint.setStrokeCap(Paint.Cap.BUTT);
            twistChipRect.set((int) x, (int) (y - 4f * unit), (int) (x + width), (int) (y + height + 4f * unit));
        } else {
            twistChipRect.setEmpty();
        }
        boardAlpha = keep;
    }

    private void drawToast(Canvas canvas) {
        if (toastTitle == null || toastAge >= TOAST_SEC || !settingShowCoins) return;
        if ((gameState == GameState.PLAYING && !isPaused) || gameState == GameState.WAITING) return;
        ensureBoardPaints();
        float keep = boardAlpha;
        float rise = Math.min(1f, toastAge / 0.25f);
        float fall = Math.max(0f, Math.min(1f, (toastAge - TOAST_SEC + 0.4f) / 0.4f));
        rise = 1f - (1f - rise) * (1f - rise) * (1f - rise);
        boardAlpha = Math.max(0f, Math.min(1f, rise * (1f - fall)));
        float unit = baseBoardUnit();
        float titleSize = 10f * unit;
        float textSize = 7f * unit;
        boardTextPaint.setTextSize(titleSize);
        float titleWidth = boardTextPaint.measureText(toastTitle);
        boardTextPaint.setTextSize(textSize);
        float textWidth = toastText == null ? 0f : boardTextPaint.measureText(toastText);
        float usable = screenWidth - safeInsetLeft - safeInsetRight;
        float iconRoom = toastCoin ? 20f * unit : 0f;
        float width = Math.min(usable - 16f * unit, Math.max(titleWidth + iconRoom, textWidth) + 22f * unit);
        float height = 34f * unit;
        float x = safeInsetLeft + (usable - width) / 2f;
        float y = systemBarTop + 10f * unit - (1f - rise) * 16f * unit;
        if (gameState == GameState.HOME && !coinButtonRect.isEmpty()) {
            y += Math.max(coinButtonRect.bottom, twistChipRect.isEmpty() ? 0 : twistChipRect.bottom) - systemBarTop;
        } else if (!twistChipRect.isEmpty()) {
            y += twistChipRect.bottom - systemBarTop;
        }
        lift(canvas, x, y, x + width, y + height, 10f * unit, 0.9f);
        boardShape.set(x, y + 1.5f * unit, x + width, y + height + 1.5f * unit);
        boardPaint.setColor(faded(BOARD_DARK));
        pixelRound(canvas, boardShape, unit * 6f, boardPaint);
        boardShape.set(x, y, x + width, y + height);
        pixelRound(canvas, boardShape, unit * 6f, boardPaint);
        boardShape.inset(unit * 2f, unit * 2f);
        boardPaint.setColor(faded(BOARD_PANEL));
        pixelRound(canvas, boardShape, unit * 4.5f, boardPaint);
        polish(canvas, boardShape.left + unit * 2f, boardShape.top, boardShape.right - unit * 2f, boardShape.bottom, 0.45f);
        float center = x + width / 2f;
        if (toastCoin) {
            canvas.save();
            float coinX = center - Math.min(titleWidth, width - 30f * unit) / 2f - 4f * unit;
            float coinPixel = Math.max(1f, Math.round(6f * unit * 2.3f / 14f));
            drawArt(canvas, Pixels.spin(toastAge < 1.6f ? (int) (toastAge * 14f) : 0), coinX, y + 14f * unit, 14f * coinPixel, 1f);
            canvas.restore();
            if (toastAge < TOAST_BURST_SEC) {
                float t = toastAge / TOAST_BURST_SEC;
                float pixel = Math.max(1f, Math.round(unit));
                for (int k = 0; k < 8; k++) {
                    float angle = (k / 8f + 0.06f * lookHash(k, 7)) * 6.283f;
                    float speed = (18f + 10f * lookHash(k, 11)) * unit;
                    float px = coinX + (float) Math.cos(angle) * speed * t;
                    float py = y + 14f * unit + (float) Math.sin(angle) * speed * t + 22f * unit * t * t;
                    drawSprite(canvas, k % 2 == 0 ? SP_PCOIN : SP_SPARK, Math.round(px), Math.round(py), (k % 2 == 0 ? 9f : 5f) * pixel, (1f - t) * boardAlpha);
                }
            }
            center += 7f * unit;
        }
        boardText(canvas, toastTitle, center, y + 17.5f * unit, titleSize, BOARD_ORANGE, Paint.Align.CENTER, width - 16f * unit - iconRoom);
        if (toastText != null) {
            boardText(canvas, toastText, x + width / 2f, y + 28f * unit, textSize, BOARD_DARK, Paint.Align.CENTER, width - 16f * unit);
        }
        boardAlpha = keep;
    }

    private static float lookHash(int seed, int k) {
        int h = seed * 0x27D4EB2D + k * 0x165667B1;
        h ^= h >>> 15;
        h *= 0x85EBCA77;
        h ^= h >>> 13;
        h *= 0xC2B2AE3D;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    private Shop.Item[] lookOf(Leaderboard.Entry entry) {
        if (entry == null || entry.look == null) return null;
        if (!settingBoardStyles && entry != coinSample) return null;
        if (!(entry.lookCache instanceof Shop.Item[])) entry.lookCache = Shop.look(entry.look);
        return (Shop.Item[]) entry.lookCache;
    }

    private static int hueColor(float hue, float saturation, float value) {
        float h = ((hue % 1f) + 1f) % 1f * 6f;
        int sector = (int) Math.floor(h);
        float f = h - sector;
        float p = value * (1f - saturation);
        float q = value * (1f - saturation * f);
        float t = value * (1f - saturation * (1f - f));
        float r, g, b;
        switch (sector) {
            case 0: r = value; g = t; b = p; break;
            case 1: r = q; g = value; b = p; break;
            case 2: r = p; g = value; b = t; break;
            case 3: r = p; g = q; b = value; break;
            case 4: r = t; g = p; b = value; break;
            default: r = value; g = p; b = q; break;
        }
        return 0xFF000000 | (Math.round(r * 255f) << 16) | (Math.round(g * 255f) << 8) | Math.round(b * 255f);
    }

    private static final int SP_COIN = 0;
    private static final String[] REWARD_LABELS = {"+" + Challenges.REWARD[0], "+" + Challenges.REWARD[1], "+" + Challenges.REWARD[2], "+" + Challenges.REWARD[3]};
    private final String[] coinCountText = new String[Challenges.TIERS];
    private final long[] coinCountKey = new long[Challenges.TIERS];
    private String coinFooterText, coinBonusText, coinStreakText;
    private long coinFooterKey = Long.MIN_VALUE, coinBonusKey = Long.MIN_VALUE;
    private int coinStreakKey = -1;
    private static final float COIN_SHINE_SEC = 3.4f;
    private static final float COIN_SWEEP_SEC = 0.55f;
    private static final float COIN_SPIN_SEC = 0.5f;
    private static final int SP_CHECK = 17;
    private static final int SP_SPARK = 18;
    private static final float TOAST_BURST_SEC = 0.9f;
    private static final int SP_HEART = 19;
    private static final int SP_NOTE = 20;
    private static final int SP_PCOIN = 21;
    private static final int SP_SNOW = 22;
    private static final int SP_BUBBLE = 23;
    private static final int SP_FEATHER = 24;
    private static final int SP_MEDAL = 26;
    private static final int SP_PARCEL = 29;
    private static final int SP_LOCK = 30;
    private static final int SP_VERIFIED = 31;
    private static final float MEDAL_DROP_SEC = 0.45f;
    private static final float MEDAL_STAGGER_SEC = 0.12f;
    private static final float MEDAL_CYCLE_SEC = 5f;
    private static final float MEDAL_SPIN_SEC = 0.55f;
    private static final float MEDAL_SHINE_SEC = 0.5f;
    private float medalAge = 9f;
    private static final int[] BADGE_SPRITES = {1, 2, 0, 3, 4, -1, 5, 6, 9, 12, 13, 8, 10, 11, 14, 7, 15, 16,
            32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43,
            50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61};
    private static final int[] MOTION_ICONS = {-1, 18, 23, 22, 19, -1, 24, 20, -1, 21, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private static final int SP_PETAL = 44;
    private static final int SP_PSTAR = 45;
    private static final int SP_FLY = 46;
    private static final int SP_CORN = 48;
    private static final int SP_FISH = 49;
    private Paint spritePaint;
    private final Rect lookSrc = new Rect();

    private void drawSprite(Canvas canvas, int index, float cx, float cy, float height, float alpha) {
        drawArt(canvas, Pixels.get(index), cx, cy, height, alpha);
    }

    private void drawArt(Canvas canvas, Bitmap art, float cx, float cy, float height, float alpha) {
        if (art == null || alpha <= 0.003f) return;
        if (spritePaint == null) {
            spritePaint = new Paint();
            spritePaint.setFilterBitmap(false);
        }
        float pixel = Math.max(1f, Math.round(height / Math.max(art.getHeight(), art.getWidth())));
        float w = art.getWidth() * pixel;
        float h = art.getHeight() * pixel;
        float left = Math.round(cx - w / 2f);
        float top = Math.round(cy - h / 2f);
        spritePaint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, boardAlpha * alpha))));
        boardShape.set(left, top, left + w, top + h);
        canvas.drawBitmap(art, null, boardShape, spritePaint);
    }

    private void drawCoin(Canvas canvas, float x, float y, float radius) {
        drawCoinSprite(canvas, x, y, Math.max(1f, Math.round(radius * 2.3f / 14f)));
    }

    private ColorFilter coinTone() {
        if (coinTone == null) coinTone = new PorterDuffColorFilter(0xFFFFC83A, PorterDuff.Mode.SRC_IN);
        return coinTone;
    }

    private void drawCoinSprite(Canvas canvas, float x, float y, float pixel) {
        float size = 14f * pixel;
        float offset = (x * 0.6f + y) / Math.max(1f, screenHeight) * 0.9f;
        float t = ((coinTime - offset) % COIN_SHINE_SEC + COIN_SHINE_SEC) % COIN_SHINE_SEC;
        int frame = t < COIN_SWEEP_SEC ? (int) (t / COIN_SWEEP_SEC * Pixels.SHINE_FRAMES) : -1;
        if (uiLit) {
            float beat = t < 1.2f ? (float) Math.sin(t / 1.2f * Math.PI) : 0f;
            gleam.shine(canvas, x, y, size * (0.95f + 0.25f * beat), coinTone(), (0.42f + 0.4f * beat) * boardAlpha);
        }
        if (purseSpin && coinBump < COIN_SPIN_SEC) {
            drawArt(canvas, Pixels.spin((int) (coinBump / COIN_SPIN_SEC * Pixels.SPIN_FRAMES * 2f)), x, y, size, 1f);
            return;
        }
        drawArt(canvas, Pixels.shine(SP_COIN, frame), x, y, size, 1f);
        float glint = (t - COIN_SWEEP_SEC * 0.55f) / 0.5f;
        if (glint > 0f && glint < 1f && pixel >= 2f) {
            float pop = (float) Math.sin(glint * Math.PI);
            float spark = Math.max(3f, Math.round(5f * pop)) * Math.max(1f, Math.round(pixel * 0.75f));
            drawSprite(canvas, SP_SPARK, x + pixel * 3.5f, y - pixel * 4f, spark, pop);
        }
    }

    private void pixelBox(Canvas canvas, float left, float top, float right, float bottom, float notch, Paint paint) {
        canvas.drawRect(left + notch, top, right - notch, bottom, paint);
        canvas.drawRect(left, top + notch, left + notch, bottom - notch, paint);
        canvas.drawRect(right - notch, top + notch, right, bottom - notch, paint);
    }

    private void pixelFrame(Canvas canvas, float left, float top, float right, float bottom, float width, float notch, Paint paint) {
        canvas.drawRect(left + notch, top, right - notch, top + width, paint);
        canvas.drawRect(left + notch, bottom - width, right - notch, bottom, paint);
        canvas.drawRect(left, top + notch, left + width, bottom - notch, paint);
        canvas.drawRect(right - width, top + notch, right, bottom - notch, paint);
        if (notch > 0f) {
            canvas.drawRect(left + width, top + width, left + notch, top + notch, paint);
            canvas.drawRect(right - notch, top + width, right - width, top + notch, paint);
            canvas.drawRect(left + width, bottom - notch, left + notch, bottom - width, paint);
            canvas.drawRect(right - notch, bottom - notch, right - width, bottom - width, paint);
        }
    }

    private static Shader stepped(int[] colors, boolean vertical) {
        int[] hard = new int[colors.length * 2];
        float[] stops = new float[colors.length * 2];
        for (int i = 0; i < colors.length; i++) {
            hard[i * 2] = colors[i];
            hard[i * 2 + 1] = colors[i];
            stops[i * 2] = i / (float) colors.length;
            stops[i * 2 + 1] = (i + 1) / (float) colors.length;
        }
        return new LinearGradient(0f, 0f, vertical ? 0f : 1f, vertical ? 1f : 0f, hard, stops, Shader.TileMode.CLAMP);
    }

    private Shader lookShader(Shop.Item item) {
        int index = item.slot;
        if (index < 0 || index >= lookShaders.length) return null;
        if (lookShaders[index] != null) return lookShaders[index];
        Shader shader;
        int a = item.color;
        int b = item.second;
        if (item.kind == Shop.NAME) {
            if (item.effect == 1) {
                shader = new LinearGradient(0f, 0f, 1f, 0f, new int[] {a, a, b, a, a}, new float[] {0f, 0.4f, 0.5f, 0.6f, 1f}, Shader.TileMode.CLAMP);
            } else if (item.effect == 2) {
                shader = new LinearGradient(0f, 0f, 1f, 0f, new int[] {a, b, a}, null, Shader.TileMode.REPEAT);
            } else {
                int[] colors = new int[7];
                for (int i = 0; i < 7; i++) colors[i] = hueColor(i / 6f, 0.85f, 0.95f);
                shader = new LinearGradient(0f, 0f, 1f, 0f, colors, null, Shader.TileMode.REPEAT);
            }
        } else if (item.kind == Shop.ROW) {
            switch (item.effect) {
                case 1:
                    shader = stepped(new int[] {a, mixColor(a, b, 0.2f), mixColor(a, b, 0.4f), mixColor(a, b, 0.6f), mixColor(a, b, 0.8f), b}, false);
                    break;
                case 3:
                    shader = stepped(new int[] {b, mixColor(a, b, 0.5f), a, a, mixColor(a, 0xFF8A5A10, 0.35f)}, true);
                    break;
                case 5:
                    shader = stepped(new int[] {a, mixColor(a, b, 0.35f), mixColor(a, b, 0.7f), b}, true);
                    break;
                default:
                    shader = stepped(new int[] {b, mixColor(a, b, 0.66f), mixColor(a, b, 0.33f), a}, true);
                    break;
            }
        } else {
            return null;
        }
        lookShaders[index] = shader;
        return shader;
    }

    private void lookText(Canvas canvas, Shop.Item item, String text, float x, float baseline, float size, Paint.Align align, float room, int seed) {
        if (item == null || item.kind != Shop.NAME) {
            boardText(canvas, text, x, baseline, size, BOARD_DARK, align, room);
            return;
        }
        if (item.effect >= 4) {
            fancyText(canvas, item, text, x, baseline, size, align, room, seed);
            return;
        }
        outlineText(canvas, text, x, baseline, size, align, room);
        if (item.effect == 0) {
            boardText(canvas, text, x, baseline, size, item.color, align, room);
            return;
        }
        Shader shader = lookShader(item);
        boardTextPaint.setTextSize(size);
        float width = Math.max(size, boardTextPaint.measureText(text));
        if (room > 0f) width = Math.min(width, room);
        float start = align == Paint.Align.CENTER ? x - width / 2f : align == Paint.Align.RIGHT ? x - width : x;
        float time = boardShine + lookHash(seed, 1) * 7f;
        lookMatrix.reset();
        if (item.effect == 1) {
            float sweep = Math.max(width, 30f * size / 10f) * 1.6f;
            float travel = (time % 2.6f) / 2.6f;
            lookMatrix.setScale(sweep, 1f);
            lookMatrix.postTranslate(start - sweep + (width + sweep * 1.4f) * travel, 0f);
        } else if (item.effect == 2) {
            float span = Math.max(size * 3f, width * 0.8f);
            lookMatrix.setScale(span, 1f);
            lookMatrix.postTranslate(start - time * span * 0.35f, 0f);
        } else {
            float span = Math.max(size * 4f, width * 1.2f);
            lookMatrix.setScale(span, 1f);
            lookMatrix.postTranslate(start - time * span * 0.25f, 0f);
        }
        shader.setLocalMatrix(lookMatrix);
        boardTextPaint.setShader(shader);
        boardText(canvas, text, x, baseline, size, Color.WHITE, align, room);
        boardTextPaint.setShader(null);
    }

    private void outlineText(Canvas canvas, String text, float x, float baseline, float size, Paint.Align align, float room) {
        boardTextPaint.setShader(null);
        boardTextPaint.setStyle(Paint.Style.STROKE);
        boardTextPaint.setStrokeWidth(size * 0.13f);
        boardTextPaint.setStrokeJoin(Paint.Join.ROUND);
        boardText(canvas, text, x, baseline + size * 0.04f, size, 0xCC543847, align, room);
        boardTextPaint.setStyle(Paint.Style.FILL);
        boardTextPaint.setStrokeWidth(0f);
    }


    private void bandTiles(Canvas canvas, Bitmap source, int srcTop, int srcBottom, float left, float top, float right, float bottom, float offset) {
        if (source == null) return;
        if (spritePaint == null) {
            spritePaint = new Paint();
            spritePaint.setFilterBitmap(false);
        }
        spritePaint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, boardAlpha))));
        float scaleY = (bottom - top) / (srcBottom - srcTop);
        float tile = source.getWidth() * scaleY;
        if (tile < 1f) return;
        float start = left - (((offset % tile) + tile) % tile);
        lookSrc.set(0, srcTop, source.getWidth(), srcBottom);
        for (float x = start; x < right; x += tile) {
            boardShape.set(x, top, x + tile, bottom);
            canvas.drawBitmap(source, lookSrc, boardShape, spritePaint);
        }
    }

    private void lookBackground(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit, int seed) {
        if (item == null) return;
        ensureBoardPaints();
        float notch = Math.max(1f, Math.round(1.2f * unit));
        lookPaint.setStyle(Paint.Style.FILL);
        lookPaint.setShader(null);
        canvas.save();
        canvas.clipRect(left, top, right, bottom);
        switch (item.effect) {
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
                vipBackground(canvas, item, left, top, right, bottom, unit, seed, notch);
                break;
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
                sceneBackground(canvas, item, left, top, right, bottom, unit, seed, notch);
                break;
            case 2: {
                lookPaint.setColor(faded(item.second));
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                canvas.clipRect(left + notch, top, right - notch, bottom);
                lookPaint.setColor(faded(item.color));
                float band = 5f * unit;
                float step = Math.max(1f, Math.round(unit));
                float shift = (float) Math.floor((boardShine * 6f * unit) / step) * step % (band * 2f);
                float height = bottom - top;
                for (float x = left - height - band * 2f + shift; x < right; x += band * 2f) {
                    for (float y = top; y < bottom; y += step) {
                        float dx = x + (bottom - y);
                        canvas.drawRect(dx, y, dx + band, Math.min(bottom, y + step), lookPaint);
                    }
                }
                break;
            }
            case 4:
                lookPaint.setColor(faded(item.color));
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                bandTiles(canvas, unscaledBgNight, 318, 372, left, top + (bottom - top) * 0.18f, right, bottom, boardShine * 3f * unit);
                for (int k = 0; k < 7; k++) {
                    float sx = left + 4f * unit + (right - left - 8f * unit) * lookHash(seed, k + 11);
                    float sy = top + 1.5f * unit + (bottom - top) * 0.3f * lookHash(seed, k + 37);
                    float twinkle = 0.5f + 0.5f * (float) Math.sin(boardShine * (1.6f + lookHash(seed, k) * 2f) + k * 1.7f);
                    lookPaint.setColor(faded(scaleAlpha(0xFFFFFFFF, 0.3f + 0.7f * twinkle)));
                    float px = Math.max(1f, Math.round(0.7f * unit));
                    float bx = Math.round(sx);
                    float by = Math.round(sy);
                    canvas.drawRect(bx, by, bx + px, by + px, lookPaint);
                }
                break;
            case 6:
                lookPaint.setColor(faded(item.color));
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                bandTiles(canvas, unscaledBgDay, 310, 372, left, top, right, bottom, boardShine * 3f * unit);
                break;
            case 7:
                lookPaint.setColor(faded(item.second));
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                bandTiles(canvas, unscaledLand, 1, 12, left, top, right, top + (bottom - top) * 0.6f, boardShine * 22f * unit);
                break;
            case 8: {
                lookPaint.setColor(faded(item.color));
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                float brickH = (bottom - top - unit) / 3f;
                float brickW = brickH * 2.6f;
                for (int row = 0; row < 3; row++) {
                    float y = top + unit * 0.5f + row * brickH;
                    float start = left + (row % 2 == 0 ? 0f : -brickW / 2f);
                    for (float x = start; x < right; x += brickW) {
                        float shine = 0.5f + 0.5f * (float) Math.sin(boardShine * 2f + x * 0.03f + row);
                        lookPaint.setColor(faded(mixColor(item.second, 0xFFFFF1B8, shine * 0.35f)));
                        canvas.drawRect(x + unit * 0.5f, y + unit * 0.5f, x + brickW - unit * 0.5f, y + brickH - unit * 0.5f, lookPaint);
                        lookPaint.setColor(faded(0x66FFFFFF));
                        canvas.drawRect(x + unit * 0.5f, y + unit * 0.5f, x + brickW - unit * 0.5f, y + unit * 1.2f, lookPaint);
                    }
                }
                break;
            }
            default: {
                Shader shader = lookShader(item);
                lookMatrix.reset();
                lookMatrix.setScale(right - left, bottom - top);
                lookMatrix.postTranslate(left, top);
                if (shader != null) {
                    shader.setLocalMatrix(lookMatrix);
                    lookPaint.setShader(shader);
                    lookPaint.setColor(Color.WHITE);
                    lookPaint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, boardAlpha))));
                } else {
                    lookPaint.setColor(faded(item.color));
                }
                pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
                lookPaint.setShader(null);
                if (item.effect == 3) {
                    float cycle = (boardShine % 3.2f) / 3.2f;
                    float bandX = left - 20f * unit + (right - left + 40f * unit) * cycle;
                    float step = Math.max(1f, Math.round(unit));
                    lookPaint.setColor(faded(0x88FFFFFF));
                    for (float y = top; y < bottom; y += step) {
                        float dx = Math.round(bandX + (bottom - y));
                        canvas.drawRect(dx, y, dx + 5f * unit, Math.min(bottom, y + step), lookPaint);
                    }
                } else if (item.effect == 5) {
                    float px = Math.max(1f, Math.round(unit));
                    for (int k = 0; k < 6; k++) {
                        float phase = (boardShine * (0.12f + 0.05f * lookHash(seed, k)) + lookHash(seed, k + 5)) % 1f;
                        float bx = Math.round(left + (right - left) * phase);
                        float by = Math.round(top + (bottom - top) * (0.25f + 0.5f * lookHash(seed, k + 9)));
                        float size = px * (2f + (k % 3));
                        lookPaint.setColor(faded(scaleAlpha(0xFFFFB43B, 0.55f)));
                        canvas.drawRect(bx - size, by - px, bx + size, by + px, lookPaint);
                        canvas.drawRect(bx - size + px, by - px * 2f, bx + size - px, by + px * 2f, lookPaint);
                    }
                }
                break;
            }
        }
        canvas.restore();
    }

    private static final int[] AURORA_SKY = {0xFF050A24, 0xFF0A1434, 0xFF0F1C44, 0xFF14244E};
    private static final int[] GALAXY_SKY = {0xFF0A0420, 0xFF140A36, 0xFF1E0E4A, 0xFF140A36, 0xFF0A0420};
    private static final int[] WARP_SKY = {0xFF02030C, 0xFF060A22, 0xFF0A1032, 0xFF060A22, 0xFF02030C};
    private static final int[] STORM_SKY = {0xFF161B30, 0xFF1D2440, 0xFF252E50, 0xFF2C375C};
    private static final int[] SYNTH_SKY = {0xFF1B0B3A, 0xFF34104F, 0xFF561566, 0xFF861C76, 0xFFB82A7C};
    private static final int[] INFERNO_SKY = {0xFF160303, 0xFF2A0606, 0xFF420A05, 0xFF5E1206};
    private static final int[] ROYAL_SKY = {0xFF26053A, 0xFF34084E, 0xFF420C62, 0xFF34084E, 0xFF26053A};
    private static final int[] ROYAL_METAL = {0xFFFFF7D0, 0xFFFFE27A, 0xFFF5B42A, 0xFFD08A14, 0xFFA86A08, 0xFFF5C84A};
    private static final int[] BLAZE_FIRE = {0xFFE0281A, 0xFFFF5A1A, 0xFFFF9A2A, 0xFFFFD23C, 0xFFFFF2A0};
    private Shader royalMetal, blazeFire;
    private final HashMap<String, float[]> glyphEdges = new HashMap<>();
    private final HashMap<String, String[]> glyphChars = new HashMap<>();

    private int[] vipSky(int effect) {
        switch (effect) {
            case 9: return AURORA_SKY;
            case 10: return GALAXY_SKY;
            case 11: return WARP_SKY;
            case 12: return STORM_SKY;
            case 13: return SYNTH_SKY;
            case 14: return INFERNO_SKY;
            default: return ROYAL_SKY;
        }
    }

    private void stripes(Canvas canvas, float left, float top, float right, float bottom, int[] colors) {
        float band = (bottom - top) / colors.length;
        for (int i = 0; i < colors.length; i++) {
            lookPaint.setColor(faded(colors[i]));
            float y0 = Math.round(top + band * i);
            float y1 = i == colors.length - 1 ? bottom : Math.round(top + band * (i + 1));
            canvas.drawRect(left, y0, right, y1, lookPaint);
        }
    }

    private void stars(Canvas canvas, float left, float top, float width, float height, float px, int seed, int count, float t, float drift) {
        if (width <= 0f || height <= 0f) return;
        for (int k = 0; k < count; k++) {
            float sx = left + ((width * lookHash(seed, k + 101) - t * drift * (0.5f + lookHash(seed, k + 131))) % width + width) % width;
            float sy = top + height * lookHash(seed, k + 151);
            float twinkle = 0.5f + 0.5f * (float) Math.sin(t * (1.5f + 2f * lookHash(seed, k + 171)) + k * 2.1f);
            lookPaint.setColor(faded(scaleAlpha(0xFFFFFFFF, 0.25f + 0.75f * twinkle)));
            float size = k % 5 == 0 ? px * 2f : px;
            float bx = Math.round(sx);
            float by = Math.round(sy);
            canvas.drawRect(bx, by, bx + size, by + size, lookPaint);
        }
    }

    private float grid(float value, float px) {
        return Math.round(value / px) * px;
    }

    private void vipBackground(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit, int seed, float notch) {
        float px = Math.max(1f, Math.round(unit));
        float width = right - left;
        float height = bottom - top;
        float t = boardShine + lookHash(seed, 2) * 30f;
        int[] sky = vipSky(item.effect);
        lookPaint.setColor(faded(sky[sky.length / 2]));
        pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
        canvas.clipRect(left + notch, top, right - notch, bottom);
        if (item.effect != 13) stripes(canvas, left, top, right, bottom, sky);
        switch (item.effect) {
            case 9: {
                stars(canvas, left, top, width, height * 0.55f, px, seed, 10, t, 0f);
                float step = 3f * px;
                for (int c = 0; c < 2; c++) {
                    for (float x = left; x < right; x += step) {
                        float u = (x - left) / unit;
                        float center = top + height * (0.4f + 0.14f * (float) Math.sin(u * 0.05f + t * 0.8f + c * 2.3f));
                        float reach = height * (0.24f + 0.12f * (float) Math.sin(u * 0.09f - t * 1.4f + c * 1.1f));
                        float glow = 0.5f + 0.5f * (float) Math.sin(u * 0.035f + t * 0.7f + c * 3.1f);
                        int color = mixColor(item.color, item.second, 0.5f + 0.5f * (float) Math.sin(u * 0.02f + t * 0.35f + c * 1.7f));
                        float y0 = grid(center - reach, px);
                        float y1 = grid(center + reach * 0.5f, px);
                        lookPaint.setColor(faded(scaleAlpha(color, 0.22f + 0.4f * glow)));
                        canvas.drawRect(x, y0, x + step, y1, lookPaint);
                        lookPaint.setColor(faded(scaleAlpha(mixColor(color, 0xFFFFFFFF, 0.55f), 0.35f + 0.55f * glow)));
                        canvas.drawRect(x, y1, x + step, y1 + px, lookPaint);
                    }
                }
                lookPaint.setColor(faded(0xFF040714));
                for (float x = left; x < right; x += 3f * px) {
                    float u = (x - left) / unit;
                    float hill = height * (0.13f + 0.07f * (float) Math.sin(u * 0.13f + seed) + 0.05f * (float) Math.sin(u * 0.31f));
                    canvas.drawRect(x, grid(bottom - hill, px), x + 3f * px, bottom, lookPaint);
                }
                break;
            }
            case 10: {
                for (int k = 0; k < 3; k++) {
                    float span = width + 60f * unit;
                    float nx = left - 30f * unit + ((span * lookHash(seed, k + 201) - t * 3f * unit) % span + span) % span;
                    float ny = top + height * (0.3f + 0.4f * lookHash(seed, k + 211));
                    float radius = (7f + 5f * lookHash(seed, k + 221)) * unit;
                    int color = k % 2 == 0 ? item.color : item.second;
                    for (int ring = 0; ring < 3; ring++) {
                        float r = grid(radius * (1f - ring * 0.3f), px);
                        lookPaint.setColor(faded(scaleAlpha(color, 0.12f + ring * 0.08f)));
                        pixelBox(canvas, nx - r * 1.7f, ny - r * 0.6f, nx + r * 1.7f, ny + r * 0.6f, grid(r * 0.35f, px), lookPaint);
                    }
                }
                stars(canvas, left, top, width, height, px, seed, 12, t, 2f * unit);
                stars(canvas, left, top, width, height, px, seed + 7, 7, t, 7f * unit);
                for (int k = 0; k < 2; k++) {
                    float sx = left + ((width * lookHash(seed, k + 241) - t * 12f * unit) % width + width) % width;
                    float sy = top + height * (0.2f + 0.6f * lookHash(seed, k + 251));
                    float twinkle = 0.5f + 0.5f * (float) Math.sin(t * 3f + k * 2f);
                    drawSprite(canvas, SP_SPARK, Math.round(sx), Math.round(sy), 5f * px, 0.4f + 0.6f * twinkle);
                }
                float cycle = 2.4f + lookHash(seed, 5);
                float run = t / cycle;
                int n = (int) run;
                float life = (run - n) * cycle / 0.6f;
                if (life < 1f) {
                    float sx = left + width * (0.35f + 0.6f * lookHash(n, seed));
                    float sy = top + height * 0.1f;
                    float hx = sx - life * 42f * unit;
                    float hy = sy + life * height * 0.75f;
                    float slope = height * 0.75f / (42f * unit);
                    for (int i = 6; i >= 0; i--) {
                        float tx = grid(hx + i * 2f * px, px);
                        float ty = grid(hy - i * 2f * px * slope, px);
                        float fade = (1f - i / 7f) * (1f - life * 0.4f);
                        lookPaint.setColor(faded(scaleAlpha(i == 0 ? 0xFFFFFFFF : item.second, fade)));
                        float s = i == 0 ? 2f * px : px;
                        canvas.drawRect(tx, ty, tx + s, ty + s, lookPaint);
                    }
                }
                break;
            }
            case 11: {
                float cx = left + width / 2f;
                float cy = top + height / 2f;
                float pulse = 0.5f + 0.5f * (float) Math.sin(t * 6f);
                for (int ring = 0; ring < 3; ring++) {
                    float w = grid((14f - ring * 4f) * unit, px);
                    float h = grid((5f - ring * 1.3f) * unit, px);
                    lookPaint.setColor(faded(scaleAlpha(ring == 2 ? 0xFFFFFFFF : item.color, 0.1f + 0.1f * ring + 0.1f * pulse)));
                    pixelBox(canvas, cx - w, cy - h, cx + w, cy + h, px * 2f, lookPaint);
                }
                for (int k = 0; k < 24; k++) {
                    float speed = 0.6f + 0.8f * lookHash(seed, k + 301);
                    float life = (t * speed + lookHash(seed, k + 311)) % 1f;
                    float lane = (lookHash(seed, k + 321) - 0.5f) * 2f;
                    float side = k % 2 == 0 ? 1f : -1f;
                    float reach = life * life;
                    float x = cx + side * reach * width * 0.56f;
                    float y = grid(cy + lane * height * 0.5f * (0.25f + 0.75f * reach), px);
                    float length = (1.5f + 28f * reach) * unit;
                    int color = k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? item.color : item.second;
                    lookPaint.setColor(faded(scaleAlpha(color, Math.min(0.85f, life * 2.5f))));
                    float thick = reach > 0.45f ? px * 2f : px;
                    float x0 = side > 0f ? x - length : x;
                    float x1 = side > 0f ? x : x + length;
                    canvas.drawRect(Math.round(x0), y, Math.round(x1), y + thick, lookPaint);
                }
                break;
            }
            case 12: {
                for (int k = 0; k < 6; k++) {
                    float span = width + 30f * unit;
                    float cx = left - 15f * unit + ((span * lookHash(seed, k + 401) - t * 4f * unit) % span + span) % span;
                    float w = grid((7f + 5f * lookHash(seed, k + 411)) * unit, px);
                    float h = grid((3f + 3f * lookHash(seed, k + 421)) * unit, px);
                    lookPaint.setColor(faded(0xFF3D4668));
                    pixelBox(canvas, cx - w, top - px * 2f, cx + w, top + h, px * 2f, lookPaint);
                    lookPaint.setColor(faded(0xFF56628C));
                    pixelBox(canvas, cx - w * 0.6f, top - px * 2f, cx + w * 0.5f, top + h - px * 2f, px * 2f, lookPaint);
                }
                lookPaint.setColor(faded(0x99A8C8FF));
                for (int k = 0; k < 16; k++) {
                    float speed = 1.6f + 0.8f * lookHash(seed, k + 431);
                    float life = (t * speed + lookHash(seed, k + 441)) % 1f;
                    float rx = grid(left + width * lookHash(seed, k + 451) - life * 6f * unit, px);
                    float ry = grid(top - 4f * unit + (height + 8f * unit) * life, px);
                    canvas.drawRect(rx, ry, rx + px, ry + px * 2f, lookPaint);
                    canvas.drawRect(rx - px, ry + px * 2f, rx, ry + px * 4f, lookPaint);
                }
                float cycle = 2.3f + lookHash(seed, 6) * 1.2f;
                float run = t / cycle;
                int n = (int) run;
                float phase = (run - n) * cycle;
                if (phase < 0.5f) {
                    float flash = phase < 0.08f ? 1f - phase / 0.08f : phase > 0.14f && phase < 0.26f ? 0.7f * (1f - (phase - 0.14f) / 0.12f) : 0f;
                    if (flash > 0f) {
                        lookPaint.setColor(faded(scaleAlpha(item.color, flash * 0.45f)));
                        canvas.drawRect(left, top, right, bottom, lookPaint);
                    }
                    if (phase < 0.32f) {
                        float alpha = 1f - phase / 0.32f;
                        float x = grid(left + width * (0.12f + 0.76f * lookHash(n, seed + 3)), px);
                        float y = top;
                        float segment = height / 5f;
                        for (int i = 0; i < 5; i++) {
                            float next = grid(x + (lookHash(n * 11 + i, seed) - 0.5f) * 9f * unit, px);
                            float end = i == 4 ? bottom : grid(y + segment, px);
                            lookPaint.setColor(faded(scaleAlpha(item.color, alpha * 0.55f)));
                            canvas.drawRect(x - px, y, x + px * 2f, end, lookPaint);
                            canvas.drawRect(Math.min(x, next) - px, end - px * 2f, Math.max(x, next) + px * 2f, end + px, lookPaint);
                            lookPaint.setColor(faded(scaleAlpha(0xFFFFFFFF, alpha)));
                            canvas.drawRect(x, y, x + px, end, lookPaint);
                            canvas.drawRect(Math.min(x, next), end - px, Math.max(x, next) + px, end, lookPaint);
                            if (i == 1) {
                                float fork = x + (next > x ? -1f : 1f) * 4f * unit;
                                lookPaint.setColor(faded(scaleAlpha(item.color, alpha * 0.8f)));
                                canvas.drawRect(Math.min(x, fork), end, Math.max(x, fork) + px, end + px, lookPaint);
                                canvas.drawRect(fork, end, fork + px, end + segment * 0.7f, lookPaint);
                            }
                            x = next;
                            y = end;
                        }
                    }
                }
                break;
            }
            case 13: {
                float horizon = grid(top + height * 0.56f, px);
                stripes(canvas, left, top, right, horizon, SYNTH_SKY);
                stars(canvas, left, top, width, (horizon - top) * 0.55f, px, seed, 7, t, 0f);
                float sunX = Math.round(left + width * 0.76f);
                float radius = grid(height * 0.44f, px);
                float pulse = 0.5f + 0.5f * (float) Math.sin(t * 2f);
                lookPaint.setColor(faded(scaleAlpha(0xFFFF7AB0, 0.18f + 0.12f * pulse)));
                pixelBox(canvas, sunX - radius - 3f * px, horizon - radius - 3f * px, sunX + radius + 3f * px, horizon, px * 3f, lookPaint);
                for (float y = horizon - radius; y < horizon; y += px) {
                    float dy = horizon - y - px * 0.5f;
                    float half = grid((float) Math.sqrt(Math.max(0f, radius * radius - dy * dy)), px);
                    float k = (y - (horizon - radius)) / radius;
                    if (k > 0.45f && (((int) Math.floor((y - horizon) / px + t * 5f)) % 4 + 4) % 4 == 0) continue;
                    lookPaint.setColor(faded(k < 0.33f ? 0xFFFFE45C : k < 0.66f ? 0xFFFF9A3C : 0xFFFF4F8A));
                    canvas.drawRect(sunX - half, y, sunX + half, y + px, lookPaint);
                }
                lookPaint.setColor(faded(0xFF14062A));
                canvas.drawRect(left, horizon, right, bottom, lookPaint);
                for (int i = 0; i < 6; i++) {
                    float z = ((i + t * 1.4f) % 6f) / 6f;
                    float y = grid(horizon + (bottom - horizon) * z * z, px);
                    lookPaint.setColor(faded(scaleAlpha(item.color, 0.3f + 0.7f * z)));
                    canvas.drawRect(left, y, right, y + px, lookPaint);
                }
                float vx = left + width * 0.5f;
                lookPaint.setStyle(Paint.Style.STROKE);
                lookPaint.setStrokeWidth(px);
                lookPaint.setColor(faded(scaleAlpha(item.color, 0.75f)));
                for (int k = -16; k <= 16; k++) {
                    canvas.drawLine(vx + k * 2.4f * unit, horizon, vx + k * 11f * unit, bottom + px, lookPaint);
                }
                lookPaint.setStyle(Paint.Style.FILL);
                lookPaint.setStrokeWidth(0f);
                lookPaint.setColor(faded(item.second));
                canvas.drawRect(left, horizon, right, horizon + px, lookPaint);
                break;
            }
            case 14: {
                float step = 2f * px;
                for (float x = left; x < right; x += step) {
                    float u = (x - left) / unit;
                    float f = 0.45f + 0.22f * (float) Math.sin(u * 0.23f + t * 6.1f) * (float) Math.sin(u * 0.071f - t * 2.7f)
                            + 0.14f * (float) Math.sin(u * 0.53f - t * 9.3f);
                    float h = height * f;
                    lookPaint.setColor(faded(0xFFB81E0A));
                    canvas.drawRect(x, grid(bottom - h, px), x + step, bottom, lookPaint);
                    lookPaint.setColor(faded(item.color));
                    canvas.drawRect(x, grid(bottom - h * 0.64f, px), x + step, bottom, lookPaint);
                    lookPaint.setColor(faded(item.second));
                    canvas.drawRect(x, grid(bottom - h * 0.3f, px), x + step, bottom, lookPaint);
                }
                for (int k = 0; k < 9; k++) {
                    float speed = 0.5f + 0.4f * lookHash(seed, k + 501);
                    float life = (t * speed + lookHash(seed, k + 511)) % 1f;
                    float ex = grid(left + width * lookHash(seed, k + 521) + (float) Math.sin(t * 3f + k) * 1.5f * unit, px);
                    float ey = grid(bottom - height * 0.3f - height * 0.8f * life, px);
                    lookPaint.setColor(faded(scaleAlpha(life < 0.4f ? item.second : item.color, 1f - life)));
                    float size = life < 0.5f ? px * 2f : px;
                    canvas.drawRect(ex, ey, ex + size, ey + size, lookPaint);
                }
                break;
            }
            default: {
                float cell = 9f * unit;
                float shift = (t * 2f * unit) % cell;
                float sweep = left - 20f * unit + ((t % 3.5f) / 3.5f) * (width + 40f * unit);
                for (int row = 0; row < 3; row++) {
                    float cy = grid(top + height * (0.2f + 0.3f * row), px);
                    for (float x = left - cell + shift + (row % 2) * cell / 2f; x < right + cell; x += cell) {
                        float cx = grid(x, px);
                        float gloss = Math.max(0f, 1f - Math.abs(cx - sweep) / (14f * unit));
                        lookPaint.setColor(faded(mixColor(0xFF5A1884, 0xFFB878E8, gloss)));
                        canvas.drawRect(cx - px, cy - px * 2f, cx + px, cy + px * 2f, lookPaint);
                        canvas.drawRect(cx - px * 2f, cy - px, cx + px * 2f, cy + px, lookPaint);
                    }
                }
                float trim = Math.max(px, grid(1.4f * unit, px));
                lookPaint.setColor(faded(item.second));
                canvas.drawRect(left, top, right, top + trim, lookPaint);
                canvas.drawRect(left, bottom - trim, right, bottom, lookPaint);
                lookPaint.setColor(faded(0xFF9A6A10));
                canvas.drawRect(left, top + trim, right, top + trim + px, lookPaint);
                canvas.drawRect(left, bottom - trim - px, right, bottom - trim, lookPaint);
                float run = (t * 40f * unit) % (width + 40f * unit) - 20f * unit;
                lookPaint.setColor(faded(0xFFFFF6C8));
                canvas.drawRect(left + run, top, left + run + 10f * unit, top + trim, lookPaint);
                canvas.drawRect(right - run - 10f * unit, bottom - trim, right - run, bottom, lookPaint);
                for (int k = 0; k < 3; k++) {
                    float go = t * (0.6f + 0.15f * k) + k / 3f;
                    int cycle = (int) go;
                    float strength = (float) Math.sin((go - cycle) * Math.PI);
                    float sx = left + 6f * unit + (width - 12f * unit) * lookHash(cycle * 3 + k, seed);
                    float sy = top + height * (0.25f + 0.5f * lookHash(cycle * 5 + k, seed + 1));
                    drawSprite(canvas, SP_SPARK, grid(sx, px), grid(sy, px), 5f * px, strength);
                }
                break;
            }
        }
    }

    private static final int[] SEA_SKY = {0xFF1A86BE, 0xFF126CA6, 0xFF0C538A, 0xFF083C6C};
    private static final int[] SNOW_SKY = {0xFF101C40, 0xFF17284F, 0xFF203664, 0xFF2C4880};
    private static final int[] CODE_SKY = {0xFF03110A, 0xFF051A0F, 0xFF03110A};
    private static final int[] HAUNT_SKY = {0xFF1A0E34, 0xFF2E1648, 0xFF502054, 0xFF7E304E};
    private static final int[] DAY_SKY = {0xFF4EC0CA, 0xFF62CCD4, 0xFF7ED8DC};
    private static final int[] DESERT_SKY = {0xFFFFE6A6, 0xFFFFD68A, 0xFFFFC474, 0xFFFFB264};
    private static final int[] BLOSSOM_SKY = {0xFFFFE8F1, 0xFFFFDAE8, 0xFFFFCCDF, 0xFFFFBED5};
    private static final int[] MOON_SKY = {0xFF05071A, 0xFF080B22, 0xFF0C102C, 0xFF121738};
    private static final int[] JUNGLE_SKY = {0xFF123C34, 0xFF184A3A, 0xFF1E5840, 0xFF246646};
    private static final int[] DUSK_SKY = {0xFF4A2A6E, 0xFF8A3E78, 0xFFD0606A, 0xFFF59A5A};
    private static final int[] CANDY_SKY = {0xFFD8F0FF, 0xFFEAE4FF, 0xFFFFE0F0, 0xFFFFD4E8};
    private static final int[] CLOUD_SKY = {0xFF72C8F4, 0xFF92D6F8, 0xFFB2E2FA, 0xFFD0EEFC};

    private int[] sceneSky(int effect) {
        switch (effect) {
            case 16: return SEA_SKY;
            case 17: return SNOW_SKY;
            case 18: return CODE_SKY;
            case 19: return HAUNT_SKY;
            case 20: return DAY_SKY;
            case 21: return DESERT_SKY;
            case 22: return BLOSSOM_SKY;
            case 24: return MOON_SKY;
            case 25: return JUNGLE_SKY;
            case 26: return DUSK_SKY;
            case 27: return CANDY_SKY;
            default: return CLOUD_SKY;
        }
    }

    private void tint(int color, float alpha) {
        lookPaint.setColor(faded(alpha >= 1f ? color : scaleAlpha(color, alpha)));
    }

    private float lap(float start, float speed, float t, float span) {
        return ((start * span - t * speed) % span + span) % span;
    }

    private void ridge(Canvas canvas, float left, float right, float bottom, float step, float px, float base, float swell, float pace, float offset) {
        for (float x = left; x < right; x += step) {
            float u = (x - left + offset) * pace;
            float tall = base + swell * (0.6f * (float) Math.sin(u) + 0.4f * (float) Math.sin(u * 2.3f + 1.7f));
            canvas.drawRect(x, grid(bottom - tall, px), x + step, bottom, lookPaint);
        }
    }

    private void sceneBackground(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit, int seed, float notch) {
        float px = Math.max(1f, Math.round(unit));
        float width = right - left, height = bottom - top;
        float t = boardShine + lookHash(seed, 2) * 30f;
        int[] sky = sceneSky(item.effect);
        tint(sky[sky.length / 2], 1f);
        pixelBox(canvas, left, top, right, bottom, notch, lookPaint);
        canvas.clipRect(left + notch, top, right - notch, bottom);
        stripes(canvas, left, top, right, bottom, sky);
        float span = width + 40f * unit;
        switch (item.effect) {
            case 16: {
                for (int k = 0; k < 4; k++) {
                    float x = left + width * (0.1f + 0.26f * k) + (float) Math.sin(t * 0.5f + k) * 4f * unit;
                    tint(0xFFBFF4FF, 0.1f + 0.06f * (float) Math.sin(t + k * 2f));
                    for (float y = top; y < bottom; y += 2f * px) canvas.drawRect(snap(x - (y - top) * 0.5f), y, snap(x - (y - top) * 0.5f) + 7f * unit, y + 2f * px, lookPaint);
                }
                for (int k = 0; k < 14; k++) {
                    float x = grid(left + width * (k + lookHash(seed, k + 701)) / 14f, px);
                    int tall = 3 + (int) (lookHash(seed, k + 711) * 5f);
                    for (int i = 0; i < tall; i++) {
                        tint(i % 2 == 0 ? 0xFF2FA36B : 0xFF1F7F58, 1f);
                        float bend = Math.round(Math.sin(t * 2f + i * 0.7f + k) * i * 0.3f) * px;
                        canvas.drawRect(x + bend, bottom - (i + 1) * px, x + bend + px, bottom - i * px, lookPaint);
                    }
                }
                for (int k = 0; k < 4; k++) {
                    float speed = (6f + 6f * lookHash(seed, k + 721)) * unit;
                    float x = grid(left - 20f * unit + lap(lookHash(seed, k + 731), speed, t, span), px);
                    float y = grid(top + height * (0.2f + 0.5f * lookHash(seed, k + 741)) + (float) Math.sin(t * 2f + k) * unit, px);
                    tint(k % 3 == 0 ? item.color : k % 3 == 1 ? 0xFFFFD23C : 0xFFFF7AA8, 1f);
                    canvas.drawRect(x, y - px, x + 5f * px, y + 2f * px, lookPaint);
                    canvas.drawRect(x - px, y, x + 6f * px, y + px, lookPaint);
                    float flick = (int) (t * 6f + k) % 2 == 0 ? 0f : px;
                    canvas.drawRect(x + 6f * px, y - px + flick, x + 8f * px - flick, y + 2f * px - flick, lookPaint);
                    tint(0xFF20304A, 1f);
                    canvas.drawRect(x + px, y - px, x + 2f * px, y, lookPaint);
                }
                for (int k = 0; k < 6; k++) {
                    float life = (t * (0.2f + 0.2f * lookHash(seed, k + 751)) + lookHash(seed, k + 761)) % 1f;
                    drawSprite(canvas, SP_BUBBLE, left + width * lookHash(seed, k + 771) + (float) Math.sin(t * 2f + k) * unit, bottom - (height + 4f * unit) * life, 5f * px, 0.8f);
                }
                break;
            }
            case 17: {
                stars(canvas, left, top, width, height * 0.5f, px, seed, 9, t, 0f);
                tint(0xFF6E8FC4, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.34f, height * 0.12f, 0.05f / unit, seed % 100 * unit);
                for (int k = 0; k < 9; k++) {
                    float x = grid(left + width * (k + 0.2f + 0.6f * lookHash(seed, k + 701)) / 9f, px);
                    float foot = bottom - grid(height * 0.1f, px);
                    int rows = 4 + (int) (lookHash(seed, k + 711) * 4f);
                    for (int i = 0; i < rows; i++) {
                        float half = (i % 3 + 1 + i / 3) * px * 0.75f;
                        tint(i % 3 == 0 ? 0xFFEAF4FF : 0xFF1E5A50, 1f);
                        canvas.drawRect(snap(x - half), foot - (rows - i) * px, snap(x + half), foot - (rows - i - 1) * px, lookPaint);
                    }
                }
                tint(0xFFEAF4FF, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.13f, height * 0.05f, 0.09f / unit, 0f);
                for (int k = 0; k < 22; k++) {
                    float life = (t * (0.18f + 0.2f * lookHash(seed, k + 721)) + lookHash(seed, k + 731)) % 1f;
                    float x = grid(left + width * lookHash(seed, k + 741) + (float) Math.sin(t * 1.4f + k) * 2f * unit, px);
                    float y = grid(top + height * life, px);
                    tint(0xFFFFFFFF, 0.9f);
                    canvas.drawRect(x, y, x + px, y + px, lookPaint);
                }
                break;
            }
            case 18: {
                float step = 4f * px;
                int column = 0;
                for (float x = left; x < right; x += step, column++) {
                    float speed = 0.5f + 0.8f * lookHash(seed, column + 701);
                    int rows = Math.round(height / (3f * px)) + 1;
                    float head = (t * speed * 1.1f + lookHash(seed, column + 731)) % 1.6f * rows;
                    for (int row = 0; row < rows; row++) {
                        float behind = head - row;
                        if (behind < 0f || behind > 5f) continue;
                        int glyph = (int) (lookHash(row * 57 + column * 13 + (int) (t * 5f + column), seed) * 15f) + 1;
                        tint(behind < 1f ? item.second : item.color, 1f - behind / 5.5f);
                        float y = top + row * 3f * px;
                        if ((glyph & 1) != 0) canvas.drawRect(x, y, x + px, y + px, lookPaint);
                        if ((glyph & 2) != 0) canvas.drawRect(x + px, y, x + 2f * px, y + px, lookPaint);
                        if ((glyph & 4) != 0) canvas.drawRect(x, y + px, x + px, y + 2f * px, lookPaint);
                        if ((glyph & 8) != 0) canvas.drawRect(x + px, y + px, x + 2f * px, y + 2f * px, lookPaint);
                    }
                }
                break;
            }
            case 19: {
                stars(canvas, left, top, width, height * 0.6f, px, seed, 12, t, 0f);
                float moonX = grid(left + width * 0.84f, px), moonY = grid(top + height * 0.3f, px), radius = height * 0.17f;
                boardShape.set(moonX - radius, moonY - radius, moonX + radius, moonY + radius);
                tint(item.color, 1f);
                Pixels.round(canvas, boardShape, radius, px, lookPaint);
                tint(0xFF24143E, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.34f, height * 0.12f, 0.05f / unit, seed % 90 * unit);
                float foot = bottom - grid(height * 0.12f, px);
                for (int k = 0; k < 8; k++) {
                    float x = grid(left + width * (k + 0.2f + 0.5f * lookHash(seed, k + 701)) / 8f, px);
                    int rows = 6 + (int) (lookHash(seed, k + 711) * 4f);
                    tint(0xFF140C28, 1f);
                    for (int i = 0; i < rows; i++) {
                        float half = (i % 3 + 1 + i / 3) * px * 0.7f;
                        canvas.drawRect(snap(x - half), foot - (rows - i) * px, snap(x + half), foot - (rows - i - 1) * px, lookPaint);
                    }
                }
                tint(0xFF100A20, 1f);
                canvas.drawRect(left, foot, right, bottom, lookPaint);
                float fireX = grid(left + width * 0.55f, px);
                for (int k = 0; k < 3; k++) {
                    float glow = (5f - k * 1.4f + 0.6f * (float) Math.sin(t * 9f + k)) * unit;
                    tint(0xFFFF9A3C, 0.12f);
                    canvas.drawRect(snap(fireX - glow * 1.8f), snap(foot - glow), snap(fireX + glow * 1.8f), foot + px, lookPaint);
                }
                for (int k = -2; k <= 2; k++) {
                    float tall = grid((5f - Math.abs(k) * 1.6f + 1.5f * (float) Math.sin(t * 13f + k * 2f)) * px, px);
                    tint(Math.abs(k) == 2 ? 0xFFE8501E : Math.abs(k) == 1 ? 0xFFFF8A2B : 0xFFFFE27A, 1f);
                    canvas.drawRect(fireX + k * px, foot - Math.max(px, tall), fireX + (k + 1) * px, foot, lookPaint);
                }
                for (int k = 0; k < 5; k++) {
                    float life = (t * 0.6f + lookHash(seed, k + 721)) % 1f;
                    float sx = grid(fireX + (float) Math.sin(t * 3f + k * 2f) * 2.5f * unit, px), sy = grid(foot - life * height * 0.75f, px);
                    tint(0xFFFFB43B, 1f - life);
                    canvas.drawRect(sx, sy, sx + px, sy + px, lookPaint);
                }
                float tent = grid(left + width * 0.38f, px);
                for (int i = 0; i < 6; i++) {
                    tint(0xFFE07A3C, 1f);
                    canvas.drawRect(tent - (i + 1) * px, foot - (6 - i) * px, tent + (i + 1) * px, foot - (5 - i) * px, lookPaint);
                    tint(0xFF7A3420, 1f);
                    if (i > 1) canvas.drawRect(tent - (i - 1) * 0.5f * px, foot - (6 - i) * px, tent + (i - 1) * 0.5f * px, foot - (5 - i) * px, lookPaint);
                }
                break;
            }
            case 20: {
                bandTiles(canvas, unscaledBgDay, 330, 400, left, top + height * 0.1f, right, bottom, t * 2f * unit);
                float every = 34f * unit;
                int count = (int) (width / every) + 2;
                float shift = t * 10f * unit;
                int turn = (int) (shift / every);
                for (int k = 0; k <= count; k++) {
                    float x = grid(left + k * every - shift % every, px);
                    float middle = height * (0.32f + 0.36f * lookHash(turn + k, seed + 5));
                    float gap = height * 0.33f;
                    pipePiece(canvas, x, top - px, top + grid(middle - gap, px), true, px);
                    pipePiece(canvas, x, top + grid(middle + gap, px), bottom + px, false, px);
                }
                break;
            }
            case 21: {
                float sunX = grid(left + width * 0.72f, px), radius = height * 0.26f, sunY = top + height * 0.36f;
                boardShape.set(sunX - radius, sunY - radius, sunX + radius, sunY + radius);
                tint(0xFFFFF6D0, 1f);
                Pixels.round(canvas, boardShape, radius, px, lookPaint);
                tint(0xFFF0A05A, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.38f, height * 0.12f, 0.045f / unit, t * unit + seed % 80 * unit);
                float every = 46f * unit, shift = t * 4f * unit;
                int turn = (int) (shift / every);
                for (int k = 0; k <= (int) (width / every) + 1; k++) {
                    float x = grid(left + (k + 0.7f * lookHash(turn + k, seed)) * every - shift % every, px);
                    float foot = bottom - grid(height * 0.12f, px);
                    tint(0xFF4E9A4A, 1f);
                    canvas.drawRect(x, foot - 9f * px, x + 2f * px, foot, lookPaint);
                    canvas.drawRect(x - 3f * px, foot - 5f * px, x, foot - 4f * px, lookPaint);
                    canvas.drawRect(x - 3f * px, foot - 7f * px, x - 2f * px, foot - 4f * px, lookPaint);
                    canvas.drawRect(x + 2f * px, foot - 4f * px, x + 5f * px, foot - 3f * px, lookPaint);
                    canvas.drawRect(x + 4f * px, foot - 7f * px, x + 5f * px, foot - 3f * px, lookPaint);
                }
                tint(item.color, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.17f, height * 0.06f, 0.07f / unit, shift);
                break;
            }
            case 22: {
                float peak = grid(left + width * 0.7f, px);
                for (float y = top + height * 0.3f; y < bottom; y += px) {
                    float down = y - top - height * 0.3f;
                    tint(down < height * 0.18f ? 0xFFFFFFFF : 0xFFB79AD0, 1f);
                    canvas.drawRect(snap(peak - 4f * px - down * 1.7f), y, snap(peak + 4f * px + down * 1.7f), y + px, lookPaint);
                }
                tint(0xFF7A4A3A, 1f);
                for (int i = 0; i < 26; i++) {
                    float y = grid(top + height * (0.16f + 0.1f * (float) Math.sin(i * 0.3f)), px);
                    canvas.drawRect(left + i * 3f * px, y, left + (i + 1) * 3f * px, y + (i < 14 ? 2f : 1f) * px, lookPaint);
                }
                for (int k = 0; k < 16; k++) {
                    float x = grid(left + lookHash(seed, k + 701) * 80f * px, px);
                    float y = grid(top + height * (0.04f + 0.3f * lookHash(seed, k + 711)), px);
                    tint(k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? item.color : 0xFFF07AA8, 1f);
                    canvas.drawRect(x - px, y, x + 2f * px, y + px, lookPaint);
                    canvas.drawRect(x, y - px, x + px, y + 2f * px, lookPaint);
                }
                for (int k = 0; k < 12; k++) {
                    float life = (t * (0.16f + 0.14f * lookHash(seed, k + 721)) + lookHash(seed, k + 731)) % 1f;
                    float x = grid(left + lap(lookHash(seed, k + 741), 6f * unit, t, width) + (float) Math.sin(t * 2f + k) * 3f * unit, px);
                    float y = grid(top + height * life, px);
                    boolean flat = (int) (t * 4f + k) % 2 == 0;
                    tint(k % 2 == 0 ? 0xFFF07AA8 : 0xFFE8609A, 1f);
                    canvas.drawRect(x, y, x + (flat ? 2f : 1f) * px, y + (flat ? 1f : 2f) * px, lookPaint);
                }
                break;
            }
            case 24: {
                stars(canvas, left, top, width, height * 0.75f, px, seed, 16, t, 0f);
                float earthX = grid(left + width * 0.8f, px), earthY = top + height * 0.36f, radius = height * 0.24f;
                boardShape.set(earthX - radius, earthY - radius, earthX + radius, earthY + radius);
                tint(0xFF3A8CE0, 1f);
                Pixels.round(canvas, boardShape, radius, px, lookPaint);
                tint(0xFF6ACB6A, 1f);
                canvas.drawRect(earthX - 3f * px, earthY - 2f * px, earthX, earthY + px, lookPaint);
                canvas.drawRect(earthX + px, earthY, earthX + 3f * px, earthY + 3f * px, lookPaint);
                tint(0xFF8A90A8, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.24f, height * 0.07f, 0.06f / unit, seed % 70 * unit);
                tint(item.color, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.13f, height * 0.03f, 0.1f / unit, 0f);
                for (int k = 0; k < 3; k++) {
                    float x = grid(left + width * (0.18f + 0.24f * k), px), foot = bottom - grid(height * 0.12f, px);
                    tint(0xFFE4E8F4, 1f);
                    canvas.drawRect(x, foot - 3f * px, x + 7f * px, foot, lookPaint);
                    canvas.drawRect(x + px, foot - 4f * px, x + 6f * px, foot - 3f * px, lookPaint);
                    tint((int) (t * 2f + k) % 3 == 0 ? 0xFFFF6A5A : 0xFF7CE0FF, 1f);
                    canvas.drawRect(x + 3f * px, foot - 2f * px, x + 4f * px, foot - px, lookPaint);
                }
                float ship = grid(left - 20f * unit + (t * 16f * unit) % span, px);
                tint(0xFFFFFFFF, 1f);
                canvas.drawRect(ship, top + 4f * px, ship + 4f * px, top + 6f * px, lookPaint);
                tint((int) (t * 14f) % 2 == 0 ? 0xFFFFB43B : 0xFFFF6A1A, 1f);
                canvas.drawRect(ship - 3f * px, top + 4f * px, ship, top + 6f * px, lookPaint);
                break;
            }
            case 25: {
                for (int layer = 0; layer < 2; layer++) {
                    tint(layer == 0 ? 0xFF1E5A40 : 0xFF2A7A4A, 1f);
                    ridge(canvas, left, right, bottom, 2f * px, px, height * (layer == 0 ? 0.62f : 0.4f), height * 0.12f, (layer == 0 ? 0.09f : 0.14f) / unit, seed % 60 * unit + layer * 40f * unit);
                }
                for (int k = 0; k < 2; k++) {
                    float x = grid(left + width * (0.34f + 0.42f * k), px), fall = 7f * px;
                    tint(0xFF6AC8F0, 1f);
                    canvas.drawRect(x, top + height * 0.2f, x + fall, bottom, lookPaint);
                    for (int i = 0; i < 9; i++) {
                        float y = (lookHash(i, k + 91) + t * (0.7f + 0.3f * lookHash(i, k + 95))) % 1f;
                        tint(0xFFE8FAFF, 1f);
                        float lane = x + (int) (lookHash(i, k + 99) * 7f) * px;
                        canvas.drawRect(lane, grid(top + height * (0.2f + 0.8f * y), px), lane + px, grid(top + height * (0.2f + 0.8f * y), px) + 3f * px, lookPaint);
                    }
                    for (int i = 0; i < 5; i++) {
                        float puff = (float) Math.sin(t * 5f + i * 1.9f);
                        tint(0xFFF4FDFF, 0.9f);
                        canvas.drawRect(x + (i * 2 - 2) * px, bottom - (2f + Math.round(puff)) * px, x + (i * 2 + 1) * px, bottom, lookPaint);
                    }
                }
                for (int k = 0; k < 12; k++) {
                    float x = grid(left + width * k / 12f + lookHash(seed, k + 701) * 8f * unit, px);
                    int drop = 2 + (int) (lookHash(seed, k + 711) * 5f);
                    for (int i = 0; i < drop; i++) {
                        tint(i % 2 == 0 ? 0xFF4EB45A : 0xFF348A44, 1f);
                        float bend = Math.round(Math.sin(t * 1.5f + k) * i * 0.2f) * px;
                        canvas.drawRect(x + bend, top + i * px, x + bend + 2f * px, top + (i + 1) * px, lookPaint);
                    }
                }
                break;
            }
            case 26: {
                float sunX = grid(left + width * 0.62f, px), radius = height * 0.3f, base = bottom - height * 0.3f;
                boardShape.set(sunX - radius, base - radius, sunX + radius, base + radius);
                tint(0xFFFFE08A, 1f);
                Pixels.round(canvas, boardShape, radius, px, lookPaint);
                for (int layer = 0; layer < 2; layer++) {
                    float wide = (layer == 0 ? 7f : 9f) * unit;
                    float shift = t * (1f + layer * 1.6f) * unit;
                    int turn = (int) (shift / wide);
                    for (int k = 0; k <= (int) (width / wide) + 1; k++) {
                        float x = grid(left + k * wide - shift % wide, px);
                        float tall = grid(height * (layer == 0 ? 0.3f + 0.26f * lookHash(turn + k, 81) : 0.16f + 0.26f * lookHash(turn + k, 82)), px);
                        tint(layer == 0 ? 0xFF7A3A6A : 0xFF341C46, 1f);
                        canvas.drawRect(x, bottom - tall, x + wide - px, bottom, lookPaint);
                        if (layer == 0) continue;
                        for (int i = 0; i < 4; i++) {
                            float wy = bottom - tall + (2 + i * 3) * px;
                            if (wy > bottom - px || lookHash((turn + k) * 7 + i, 83) < 0.45f) continue;
                            tint(item.color, 1f);
                            float wx = x + (1 + (int) (lookHash((turn + k) * 5 + i, 84) * 5f)) * px;
                            canvas.drawRect(wx, wy, wx + px, wy + px, lookPaint);
                        }
                    }
                }
                break;
            }
            case 27: {
                tint(0xFFFFF6FB, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.4f, height * 0.12f, 0.05f / unit, t * unit);
                tint(item.color, 1f);
                ridge(canvas, left, right, bottom, 2f * px, px, height * 0.2f, height * 0.08f, 0.08f / unit, t * 3f * unit);
                float every = 26f * unit, shift = t * 3f * unit;
                int turn = (int) (shift / every);
                for (int k = 0; k <= (int) (width / every) + 1; k++) {
                    float x = grid(left + (k + 0.6f * lookHash(turn + k, seed)) * every - shift % every, px);
                    float foot = bottom - grid(height * 0.16f, px);
                    int shape = (int) (lookHash(turn + k, 85) * 3f);
                    tint(0xFFFFFFFF, 1f);
                    canvas.drawRect(x, foot - 7f * px, x + px, foot, lookPaint);
                    boardShape.set(x - 3f * px, foot - 13f * px, x + 4f * px, foot - 6f * px);
                    tint(shape == 0 ? 0xFFF0507A : shape == 1 ? 0xFF6AC8F0 : 0xFFFFC94A, 1f);
                    Pixels.round(canvas, boardShape, 3f * px, px, lookPaint);
                    tint(0xFFFFFFFF, 0.8f);
                    canvas.drawRect(x - px, foot - 11f * px, x + 2f * px, foot - 10f * px, lookPaint);
                    canvas.drawRect(x + px, foot - 10f * px, x + 2f * px, foot - 8f * px, lookPaint);
                }
                break;
            }
            case 28: {
                float cx = left + width * 0.55f, cy = bottom + height * 0.5f;
                for (int band = 0; band < RIBBON.length; band++) {
                    float outer = height * (1.3f - band * 0.1f);
                    tint(RIBBON[band], 0.9f);
                    for (float x = cx - outer * 1.5f; x < cx + outer * 1.5f; x += 2f * px) {
                        float u = (x - cx) / 1.5f;
                        float lift = outer * outer - u * u;
                        if (lift <= 0f) continue;
                        float y = grid(cy - (float) Math.sqrt(lift), px);
                        canvas.drawRect(x, y, x + 2f * px, y + Math.max(px, grid(height * 0.11f, px)), lookPaint);
                    }
                }
                for (int k = 0; k < 5; k++) {
                    float x = grid(left - 20f * unit + lap((k + lookHash(seed, k + 701)) / 5f, 4f * unit, t, span), px);
                    float y = grid(top + height * (0.55f + 0.35f * lookHash(seed, k + 711)), px);
                    float w = grid((10f + 7f * lookHash(seed, k + 721)) * unit, px);
                    tint(0xFFFFFFFF, 0.95f);
                    canvas.drawRect(x, y, x + w, y + 4f * px, lookPaint);
                    canvas.drawRect(x + 2f * px, y - 2f * px, x + w * 0.6f, y, lookPaint);
                }
                break;
            }
            default:
                for (int layer = 0; layer < 2; layer++) {
                    for (int k = 0; k < 4; k++) {
                        float x = grid(left - 20f * unit + lap((k + lookHash(seed, k + 701 + layer * 9)) / 4f, (2f + 4f * layer) * unit, t, span), px);
                        float y = grid(top + height * (layer == 0 ? 0.25f + 0.25f * lookHash(seed, k + 711) : 0.6f + 0.3f * lookHash(seed, k + 721)), px);
                        float w = grid((9f + 7f * lookHash(seed, k + 731 + layer)) * unit, px);
                        for (int pass = 0; pass < 2; pass++) {
                            float low = pass == 0 ? px : 0f;
                            tint(pass == 0 ? 0xFF9CCDE8 : 0xFFFFFFFF, layer == 0 ? 0.75f : 1f);
                            canvas.drawRect(x, y - 2f * px + low, x + w, y + 2f * px + low, lookPaint);
                            canvas.drawRect(x + 2f * px, y - 4f * px + low, x + w * 0.55f, y + low, lookPaint);
                            canvas.drawRect(x + w * 0.45f, y - 3f * px + low, x + w - 2f * px, y + low, lookPaint);
                        }
                    }
                }
                break;
        }
    }

    private void pipePiece(Canvas canvas, float x, float top, float bottom, boolean down, float px) {
        if (bottom <= top) return;
        float wide = 8f * px, lip = 3f * px;
        tint(0xFF543847, 1f);
        canvas.drawRect(x, top, x + wide, bottom, lookPaint);
        tint(0xFF73BF2E, 1f);
        canvas.drawRect(x + px, top, x + wide - px, bottom, lookPaint);
        tint(0xFFC4F070, 1f);
        canvas.drawRect(x + 2f * px, top, x + 3f * px, bottom, lookPaint);
        float lipTop = down ? bottom - lip : top;
        tint(0xFF543847, 1f);
        canvas.drawRect(x - px, lipTop, x + wide + px, lipTop + lip, lookPaint);
        tint(0xFF86D33A, 1f);
        canvas.drawRect(x, lipTop + px, x + wide, lipTop + lip - px, lookPaint);
    }

    private float[] glyphEdges(String text) {
        float[] edges = glyphEdges.get(text);
        if (edges != null) return edges;
        if (glyphEdges.size() > 96) {
            glyphEdges.clear();
            glyphChars.clear();
        }
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < text.length(); ) {
            int next = i + Character.charCount(text.codePointAt(i));
            parts.add(text.substring(i, next));
            i = next;
        }
        edges = new float[parts.size() + 1];
        float keep = boardTextPaint.getTextSize();
        boardTextPaint.setTextSize(100f);
        StringBuilder prefix = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            prefix.append(parts.get(i));
            edges[i + 1] = boardTextPaint.measureText(prefix.toString());
        }
        boardTextPaint.setTextSize(keep);
        glyphEdges.put(text, edges);
        glyphChars.put(text, parts.toArray(new String[0]));
        return edges;
    }

    private void fancyText(Canvas canvas, Shop.Item item, String text, float x, float baseline, float size, Paint.Align align, float room, int seed) {
        if (text == null || text.isEmpty()) return;
        float[] edges = glyphEdges(text);
        String[] chars = glyphChars.get(text);
        int count = chars.length;
        float fit = size;
        float full = edges[count] * size / 100f;
        if (room > 0f && full > room) {
            fit = size * room / full;
            full = room;
        }
        float start = align == Paint.Align.CENTER ? x - full / 2f : align == Paint.Align.RIGHT ? x - full : x;
        float scale = fit / 100f;
        float px = Math.max(1f, Math.round(size / 10f));
        float t = boardShine + lookHash(seed, 1) * 7f;
        int a = item.color;
        int b = item.second;
        switch (item.effect) {
            case 4:
            case 8:
                for (int i = 0; i < count; i++) {
                    float wave = (float) Math.sin(t * 5f - i * 0.7f);
                    float gx = start + edges[i] * scale;
                    float gy = baseline + Math.round(wave * 1.6f) * px;
                    int color = item.effect == 4 ? mixColor(a, b, 0.5f - 0.5f * wave) : hueColor(t * 0.4f - i * 0.09f, 0.72f, 1f);
                    outlineText(canvas, chars[i], gx, gy, fit, Paint.Align.LEFT, 0f);
                    boardText(canvas, chars[i], gx, gy, fit, color, Paint.Align.LEFT, 0f);
                }
                break;
            case 5: {
                float cycle = t % 2.2f;
                boolean burst = cycle < 0.25f || (cycle > 1.1f && cycle < 1.18f);
                int tick = (int) (t * 24f);
                float split = burst ? 3f * px : Math.max(px, Math.round(fit * 0.15f));
                for (int pass = 0; pass < 2; pass++) {
                    float shift = pass == 0 ? -split : split;
                    int color = scaleAlpha(pass == 0 ? a : b, 0.85f);
                    for (int i = 0; i < count; i++) {
                        float jitter = burst && lookHash(tick * 31 + i, seed + pass) > 0.6f ? (lookHash(tick + i, seed) > 0.5f ? px : -px) : 0f;
                        boardText(canvas, chars[i], start + edges[i] * scale + shift, baseline + jitter, fit, color, Paint.Align.LEFT, 0f);
                    }
                }
                outlineText(canvas, text, start, baseline, fit, Paint.Align.LEFT, 0f);
                for (int i = 0; i < count; i++) {
                    float jitter = burst && lookHash(tick * 17 + i, seed) > 0.7f ? px : 0f;
                    boardText(canvas, chars[i], start + edges[i] * scale, baseline - jitter, fit, Color.WHITE, Paint.Align.LEFT, 0f);
                }
                if (burst) {
                    float sliceTop = baseline - fit * (0.2f + 0.5f * lookHash(tick, seed));
                    canvas.save();
                    canvas.clipRect(start - 6f * px, sliceTop, start + full + 6f * px, sliceTop + fit * 0.2f);
                    canvas.translate((lookHash(tick, seed + 1) - 0.5f) * 8f * px, 0f);
                    boardText(canvas, text, start, baseline, fit, b, Paint.Align.LEFT, 0f);
                    canvas.restore();
                }
                break;
            }
            case 6: {
                float cycle = t % 3.7f;
                float flicker = (cycle > 1.2f && cycle < 1.27f) || (cycle > 1.34f && cycle < 1.38f) || (cycle > 2.9f && cycle < 2.95f) ? 0.25f : 1f;
                float hum = 0.85f + 0.15f * (float) Math.sin(t * 3f);
                boardTextPaint.setShader(null);
                boardTextPaint.setShadowLayer(Math.max(0.5f, fit * 0.5f * hum * flicker), 0f, 0f, faded(scaleAlpha(a, 0.95f * flicker)));
                boardTextPaint.setStyle(Paint.Style.STROKE);
                boardTextPaint.setStrokeWidth(fit * 0.17f);
                boardTextPaint.setStrokeJoin(Paint.Join.ROUND);
                boardText(canvas, text, start, baseline, fit, scaleAlpha(a, 0.45f + 0.55f * flicker), Paint.Align.LEFT, 0f);
                boardTextPaint.clearShadowLayer();
                boardTextPaint.setStyle(Paint.Style.FILL);
                boardTextPaint.setStrokeWidth(0f);
                boardText(canvas, text, start, baseline, fit, mixColor(b, mixColor(a, 0xFF202020, 0.4f), 1f - flicker), Paint.Align.LEFT, 0f);
                break;
            }
            case 7: {
                outlineText(canvas, text, start, baseline, fit, Paint.Align.LEFT, 0f);
                if (royalMetal == null) royalMetal = stepped(ROYAL_METAL, true);
                lookMatrix.reset();
                lookMatrix.setScale(1f, fit * 0.8f);
                lookMatrix.postTranslate(0f, baseline - fit * 0.74f);
                royalMetal.setLocalMatrix(lookMatrix);
                boardTextPaint.setShader(royalMetal);
                boardText(canvas, text, start, baseline, fit, Color.WHITE, Paint.Align.LEFT, 0f);
                boardTextPaint.setShader(null);
                float travel = (t % 2.8f) / 2.8f * 1.7f;
                if (travel < 1f) {
                    float bandX = start - fit + (full + fit * 2f) * travel;
                    canvas.save();
                    canvas.clipRect(bandX, baseline - fit, bandX + fit * 0.3f, baseline + fit * 0.3f);
                    boardText(canvas, text, start, baseline, fit, 0xDDFFFFFF, Paint.Align.LEFT, 0f);
                    canvas.restore();
                    canvas.save();
                    canvas.clipRect(bandX + fit * 0.45f, baseline - fit, bandX + fit * 0.55f, baseline + fit * 0.3f);
                    boardText(canvas, text, start, baseline, fit, 0x99FFFFFF, Paint.Align.LEFT, 0f);
                    canvas.restore();
                }
                float spark = Math.max(1f, Math.round(fit / 11f));
                for (int k = 0; k < 2; k++) {
                    float go = t * 0.7f + k * 0.5f;
                    int cycle = (int) go;
                    float strength = (float) Math.sin((go - cycle) * Math.PI);
                    int at = Math.min(count - 1, (int) (lookHash(cycle * 3 + k, seed) * count));
                    float sx = start + (edges[at] + edges[at + 1]) * 0.5f * scale;
                    float sy = baseline - fit * (0.55f + 0.25f * lookHash(cycle, seed + k));
                    drawSprite(canvas, SP_SPARK, Math.round(sx), Math.round(sy), 5f * spark, Math.min(1f, strength * 1.5f));
                }
                break;
            }
            case 9: {
                int tick = (int) (t * 10f);
                for (int i = 0; i < count; i++) {
                    float jump = Math.round((lookHash(tick * 7 + i, seed) - 0.5f) * 1.4f) * px;
                    outlineText(canvas, chars[i], start + edges[i] * scale, baseline + jump, fit, Paint.Align.LEFT, 0f);
                }
                if (blazeFire == null) blazeFire = stepped(BLAZE_FIRE, true);
                lookMatrix.reset();
                lookMatrix.setScale(1f, fit * 0.85f);
                lookMatrix.postTranslate(0f, baseline - fit * 0.78f + (float) Math.sin(t * 13f) * fit * 0.05f);
                blazeFire.setLocalMatrix(lookMatrix);
                boardTextPaint.setShader(blazeFire);
                boardTextPaint.setShadowLayer(fit * (0.3f + 0.1f * (float) Math.sin(t * 17f)), 0f, -fit * 0.08f, faded(0xCCFF4A10));
                for (int i = 0; i < count; i++) {
                    float jump = Math.round((lookHash(tick * 7 + i, seed) - 0.5f) * 1.4f) * px;
                    boardText(canvas, chars[i], start + edges[i] * scale, baseline + jump, fit, Color.WHITE, Paint.Align.LEFT, 0f);
                }
                boardTextPaint.clearShadowLayer();
                boardTextPaint.setShader(null);
                lookPaint.setShader(null);
                lookPaint.setStyle(Paint.Style.FILL);
                for (int k = 0; k < 6; k++) {
                    float life = (t * (0.9f + 0.4f * lookHash(seed, k + 601)) + lookHash(seed, k + 611)) % 1f;
                    float ex = grid(start + full * lookHash(seed, k + 621) + (float) Math.sin(t * 4f + k) * px, px);
                    float ey = grid(baseline - fit * 0.6f - life * fit * 0.6f, px);
                    lookPaint.setColor(faded(scaleAlpha(life < 0.4f ? 0xFFFFE27A : 0xFFFF6A1A, 1f - life)));
                    canvas.drawRect(ex, ey, ex + px, ey + px, lookPaint);
                }
                break;
            }
            case 11: {
                int jumper = (int) (t * 7f) % (count + 6);
                float hop = (t * 7f) % 1f;
                for (int i = 0; i < count; i++) {
                    float up = i == jumper ? (float) Math.sin(hop * Math.PI * 0.5) : i == jumper - 1 ? (float) Math.cos(hop * Math.PI * 0.5) : 0f;
                    float gy = baseline - Math.round(up * 3f) * px;
                    outlineText(canvas, chars[i], start + edges[i] * scale, gy, fit, Paint.Align.LEFT, 0f);
                    boardText(canvas, chars[i], start + edges[i] * scale, gy, fit, mixColor(a, b, up * 0.8f), Paint.Align.LEFT, 0f);
                }
                break;
            }
            case 12:
                outlineText(canvas, text, start, baseline, fit, Paint.Align.LEFT, 0f);
                boardText(canvas, text, start, baseline, fit, a, Paint.Align.LEFT, 0f);
                canvas.save();
                canvas.clipRect(start - fit, snap(baseline - fit * 0.36f), start + full + fit, baseline + fit);
                boardText(canvas, text, start, baseline, fit, b, Paint.Align.LEFT, 0f);
                canvas.restore();
                break;
            case 14:
                for (int i = 0; i < count; i++) {
                    float turn = (t * 2.2f - i * 0.22f) % 3.4f;
                    float squash = turn > 0f && turn < 1f ? (float) Math.cos(turn * Math.PI * 2.0) : 1f;
                    float middle = start + (edges[i] + edges[i + 1]) * 0.5f * scale;
                    canvas.save();
                    canvas.scale(Math.max(0.12f, Math.abs(squash)), 1f, middle, baseline);
                    outlineText(canvas, chars[i], start + edges[i] * scale, baseline, fit, Paint.Align.LEFT, 0f);
                    boardText(canvas, chars[i], start + edges[i] * scale, baseline, fit, squash < 0f ? b : a, Paint.Align.LEFT, 0f);
                    canvas.restore();
                }
                break;
            case 15:
                for (int i = 0; i < count; i++) {
                    boolean on = (i + (int) (t * 4f)) % 3 == 0;
                    outlineText(canvas, chars[i], start + edges[i] * scale, baseline, fit, Paint.Align.LEFT, 0f);
                    boardText(canvas, chars[i], start + edges[i] * scale, baseline, fit, on ? 0xFFFFFFFF : (i + (int) (t * 4f)) % 3 == 1 ? a : b, Paint.Align.LEFT, 0f);
                }
                break;
            case 13: {
                outlineText(canvas, text, start, baseline, fit, Paint.Align.LEFT, 0f);
                for (int i = 0; i < count; i++) {
                    float drift = 0.5f + 0.5f * (float) Math.sin(t * 1.1f - i * 0.55f);
                    boardText(canvas, chars[i], start + edges[i] * scale, baseline, fit, mixColor(a, 0xFFC05CF0, drift), Paint.Align.LEFT, 0f);
                }
                for (int k = 0; k < 7; k++) {
                    float go = t * (0.8f + 0.4f * lookHash(seed, k + 641)) + lookHash(seed, k + 651);
                    int cycle = (int) go;
                    float strength = (float) Math.sin((go - cycle) * Math.PI);
                    float sx = start + full * lookHash(cycle * 9 + k, seed);
                    float sy = baseline - fit * 0.72f * lookHash(cycle * 5 + k, seed + 3);
                    if (k < 2) drawSprite(canvas, SP_SPARK, snap(sx), snap(sy), 5f * px, strength);
                    else {
                        lookPaint.setShader(null);
                        lookPaint.setStyle(Paint.Style.FILL);
                        lookPaint.setColor(faded(scaleAlpha(k % 2 == 0 ? 0xFFFFFFFF : b, strength)));
                        canvas.drawRect(grid(sx, px), grid(sy, px), grid(sx, px) + px, grid(sy, px) + px, lookPaint);
                    }
                }
                break;
            }
            default: {
                float breathe = 0.5f + 0.5f * (float) Math.sin(t * 1.8f);
                float bob = Math.round((float) Math.sin(t * 2f)) * px;
                for (int k = 3; k >= 1; k--) {
                    float dx = Math.round((float) Math.sin(t * 1.3f - k * 0.6f) * k * 1.6f) * px;
                    float dy = -Math.round(k * 0.8f) * px;
                    boardText(canvas, text, start + dx, baseline + bob + dy, fit, scaleAlpha(b, 0.75f / k), Paint.Align.LEFT, 0f);
                }
                outlineText(canvas, text, start, baseline + bob, fit, Paint.Align.LEFT, 0f);
                boardText(canvas, text, start, baseline + bob, fit, scaleAlpha(a, 0.72f + 0.28f * breathe), Paint.Align.LEFT, 0f);
                break;
            }
        }
    }

    private static final float[] GLOW_FADE = {0.95f, 0.5f, 0.2f};

    private void lookGlow(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit) {
        if (item == null) return;
        ensureBoardPaints();
        float pulse = 0.5f + 0.5f * (float) Math.sin(boardShine * 3.1f);
        int color;
        if (item.effect == 1) color = hueColor(boardShine * 0.25f, 0.8f, 1f);
        else if (item.effect == 2) color = mixColor(item.color, item.second, 0.5f + 0.5f * (float) Math.sin(boardShine * 11f + Math.sin(boardShine * 4.3f) * 2f));
        else color = item.color;
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        float px = Math.max(1f, Math.round(0.9f * unit));
        float notch = Math.max(1f, Math.round(1.2f * unit));
        if (item.effect == 4) color = (int) (boardShine * 5f) % 2 == 0 ? item.color : item.second;
        if (item.effect == 6) {
            float reach = (5f + 3f * pulse) * unit;
            float in = Math.round((1f - pulse) * 1.5f * unit);
            for (int k = 0; k < 4; k++) {
                boolean far = k % 2 == 1, low = k > 1;
                float x0 = far ? right - in - reach : left + in, y0 = low ? bottom - in - 2f * px : top + in;
                lookPaint.setColor(faded(k == 0 || k == 3 ? item.color : item.second));
                canvas.drawRect(x0, y0, x0 + reach, y0 + 2f * px, lookPaint);
                float x1 = far ? right - in - 2f * px : left + in, y1 = low ? bottom - in - reach * 0.7f : top + in;
                canvas.drawRect(x1, y1, x1 + 2f * px, y1 + reach * 0.7f, lookPaint);
            }
            return;
        }
        if (item.effect == 3 || item.effect == 5) {
            float around = 2f * (right - left + bottom - top);
            float bit = 2f * px;
            for (float at = 0f; at < around; at += bit) {
                int tone;
                float strength;
                if (item.effect == 5) {
                    tone = ((int) ((at + boardShine * 14f * unit) / (6f * unit))) % 2 == 0 ? item.color : item.second;
                    strength = 1f;
                } else {
                    float behind = ((boardShine * 90f * unit - at) % (around / 2f) + around / 2f) % (around / 2f);
                    strength = Math.max(0.18f, 1f - behind / (45f * unit));
                    tone = behind < 5f * unit ? item.second : item.color;
                }
                lookPaint.setColor(faded(scaleAlpha(tone, strength)));
                frameBit(canvas, left, top, right, bottom, at, bit, 2f * px);
            }
            return;
        }
        for (int i = 0; i < 3; i++) {
            float inset = i * px;
            lookPaint.setColor(faded(scaleAlpha(color, GLOW_FADE[i] * (0.6f + 0.4f * pulse))));
            pixelFrame(canvas, left + inset, top + inset, right - inset, bottom - inset, px, i == 0 ? notch : 0f, lookPaint);
        }
    }

    private void frameBit(Canvas canvas, float left, float top, float right, float bottom, float at, float bit, float thick) {
        float width = right - left, height = bottom - top;
        if (at < width) canvas.drawRect(left + at, top, Math.min(right, left + at + bit), top + thick, lookPaint);
        else if ((at -= width) < height) canvas.drawRect(right - thick, top + at, right, Math.min(bottom, top + at + bit), lookPaint);
        else if ((at -= height) < width) canvas.drawRect(Math.max(left, right - at - bit), bottom - thick, right - at, bottom, lookPaint);
        else if ((at -= width) < height) canvas.drawRect(left, Math.max(top, bottom - at - bit), left + thick, bottom - at, lookPaint);
    }

    private float snap(float value) {
        return Math.round(value);
    }

    private void lookMotion(Canvas canvas, Shop.Item item, float left, float top, float right, float bottom, float unit, int seed) {
        if (item == null) return;
        ensureBoardPaints();
        float width = right - left;
        float height = bottom - top;
        float time = boardShine + lookHash(seed, 3) * 9f;
        float px = Math.max(1f, Math.round(0.75f * unit));
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        switch (item.effect) {
            case 0: {
                float cycle = (time % 2.8f) / 2.8f;
                float bandX = left - 16f * unit + (width + 32f * unit) * cycle;
                lookPaint.setColor(faded(0x55FFFFFF));
                for (float y = top; y < bottom; y += px) {
                    float dx = snap(bandX + (bottom - y) * 0.6f);
                    canvas.drawRect(dx, y, dx + 7f * unit, Math.min(bottom, y + px), lookPaint);
                    lookPaint.setColor(faded(0x33FFFFFF));
                    canvas.drawRect(dx + 9f * unit, y, dx + 10.5f * unit, Math.min(bottom, y + px), lookPaint);
                    lookPaint.setColor(faded(0x55FFFFFF));
                }
                break;
            }
            case 1:
                for (int k = 0; k < 6; k++) {
                    float speed = 0.7f + lookHash(seed, k + 20);
                    float run = time * speed + lookHash(seed, k + 40);
                    float life = run % 1f;
                    int cycle = (int) run;
                    float strength = (float) Math.sin(life * Math.PI);
                    float sx = left + 3f * unit + (width - 6f * unit) * lookHash(seed, k + 60 + cycle);
                    float sy = top + 3f * unit + (height - 6f * unit) * lookHash(seed, k + 80 + cycle);
                    drawSprite(canvas, SP_SPARK, sx, sy, 5f * px, Math.min(1f, strength * 1.6f));
                }
                break;
            case 2:
                for (int k = 0; k < 6; k++) {
                    float speed = 0.25f + 0.25f * lookHash(seed, k + 3);
                    float life = (time * speed + lookHash(seed, k + 13)) % 1f;
                    float bx = left + width * lookHash(seed, k + 23) + snap((float) Math.sin(time * 2f + k) * 1.2f * unit);
                    float by = bottom + 3f * unit - (height + 6f * unit) * life;
                    drawSprite(canvas, SP_BUBBLE, bx, by, (lookHash(seed, k + 33) > 0.5f ? 10f : 5f) * px, 0.95f - life * 0.5f);
                }
                break;
            case 3:
                for (int k = 0; k < 10; k++) {
                    float speed = 0.22f + 0.2f * lookHash(seed, k + 7);
                    float life = (time * speed + lookHash(seed, k + 17)) % 1f;
                    float fx = snap(left + width * lookHash(seed, k + 27) + (float) Math.sin(time * 1.5f + k * 2f) * 2f * unit);
                    float fy = snap(top - 2f * unit + (height + 4f * unit) * life);
                    if (k % 4 == 0) {
                        drawSprite(canvas, SP_SNOW, fx, fy, 5f * px, 0.9f);
                    } else {
                        lookPaint.setColor(faded(0xEEFFFFFF));
                        float size = k % 2 == 0 ? px * 2f : px;
                        canvas.drawRect(fx, fy, fx + size, fy + size, lookPaint);
                    }
                }
                break;
            case 4:
                for (int k = 0; k < 4; k++) {
                    float speed = 0.3f + 0.15f * lookHash(seed, k + 5);
                    float life = (time * speed + lookHash(seed, k + 15)) % 1f;
                    float hx = left + 8f * unit + (width - 16f * unit) * lookHash(seed, k + 25) + snap((float) Math.sin(time * 3f + k) * unit);
                    float hy = bottom + 2f * unit - (height + 4f * unit) * life;
                    drawSprite(canvas, SP_HEART, hx, hy, 5f * px, (float) Math.sin(life * Math.PI));
                }
                break;
            case 5:
                for (int k = 0; k < 10; k++) {
                    float speed = 0.45f + 0.35f * lookHash(seed, k + 2);
                    float life = (time * speed + lookHash(seed, k + 12)) % 1f;
                    float ex = snap(left + width * lookHash(seed, k + 22) + (float) Math.sin(time * 3f + k) * 1.4f * unit);
                    float ey = snap(bottom - height * life);
                    int color = life < 0.33f ? 0xFFFFE27A : life < 0.66f ? item.color : 0xFFC9381A;
                    float flicker = 0.6f + 0.4f * (float) Math.sin(time * 14f + k * 3f);
                    lookPaint.setColor(faded(scaleAlpha(color, (1f - life) * flicker)));
                    float size = life < 0.5f ? px * 2f : px;
                    canvas.drawRect(ex, ey, ex + size, ey + size, lookPaint);
                }
                break;
            case 6:
                for (int k = 0; k < 3; k++) {
                    float speed = 0.12f + 0.06f * lookHash(seed, k + 4);
                    float life = (time * speed + lookHash(seed, k + 14)) % 1f;
                    float fx = left - 6f * unit + (width + 12f * unit) * life;
                    float fy = top + height * (0.3f + 0.4f * lookHash(seed, k + 24)) + snap((float) Math.sin(time * 2.2f + k * 2f) * 2.5f * unit);
                    drawSprite(canvas, SP_FEATHER, fx, fy, 9f * px, 0.95f);
                }
                break;
            case 7:
                for (int k = 0; k < 4; k++) {
                    float speed = 0.28f + 0.12f * lookHash(seed, k + 6);
                    float life = (time * speed + lookHash(seed, k + 16)) % 1f;
                    float nx = left + 10f * unit + (width - 20f * unit) * lookHash(seed, k + 26) + snap((float) Math.sin(time * 4f + k) * 1.5f * unit);
                    float ny = bottom + 2f * unit - (height + 4f * unit) * life;
                    drawSprite(canvas, SP_NOTE, nx, ny, 5f * px, (float) Math.sin(life * Math.PI));
                }
                break;
            case 8: {
                int[] colors = {0xFFFF5A5A, 0xFFFFC93C, 0xFF5AB4FF, 0xFF73BF2E, 0xFFC89CFF, 0xFFFF9CC0};
                for (int k = 0; k < 14; k++) {
                    float speed = 0.3f + 0.25f * lookHash(seed, k + 8);
                    float life = (time * speed + lookHash(seed, k + 18)) % 1f;
                    float cx = snap(left + width * lookHash(seed, k + 28) + (float) Math.sin(time * 2.5f + k) * 2f * unit);
                    float cy = snap(top - 2f * unit + (height + 4f * unit) * life);
                    boolean flat = ((int) (time * 8f + k)) % 2 == 0;
                    lookPaint.setColor(faded(colors[k % colors.length]));
                    canvas.drawRect(cx, cy, cx + (flat ? px * 2f : px), cy + (flat ? px : px * 2f), lookPaint);
                }
                break;
            }
            case 9:
                for (int k = 0; k < 6; k++) {
                    float speed = 0.3f + 0.2f * lookHash(seed, k + 9);
                    float life = (time * speed + lookHash(seed, k + 19)) % 1f;
                    float cx = left + 4f * unit + (width - 8f * unit) * lookHash(seed, k + 29);
                    float cy = top - 4f * unit + (height + 8f * unit) * life;
                    float spin = Math.abs((float) Math.cos(time * 6f + k));
                    canvas.save();
                    canvas.scale(Math.max(0.25f, Math.round(spin * 4f) / 4f), 1f, cx, cy);
                    drawSprite(canvas, SP_PCOIN, cx, cy, 9f * px, 1f);
                    canvas.restore();
                }
                break;
            case 11:
                for (int k = 0; k < 16; k++) {
                    float speed = 1.3f + 0.6f * lookHash(seed, k + 2);
                    float life = (time * speed + lookHash(seed, k + 12)) % 1f;
                    float rx = snap(left + (width + 6f * unit) * lookHash(seed, k + 22) - life * 4f * unit);
                    float ry = snap(top - 4f * unit + (height + 8f * unit) * life);
                    lookPaint.setColor(faded(scaleAlpha(item.color, 0.85f)));
                    canvas.drawRect(rx, ry, rx + px, ry + 3f * px, lookPaint);
                    if (life > 0.86f) canvas.drawRect(rx - 2f * px, bottom - px, rx + 3f * px, bottom, lookPaint);
                }
                break;
            case 12:
                for (int k = 0; k < 8; k++) {
                    float fx = snap(left + width * (0.06f + 0.88f * lookHash(seed, k + 2)) + (float) Math.sin(time * 0.9f + k * 2.1f) * 7f * unit);
                    float fy = snap(top + height * (0.2f + 0.6f * lookHash(seed, k + 12)) + (float) Math.cos(time * 1.3f + k) * 3f * unit);
                    float light = Math.max(0f, (float) Math.sin(time * (1.2f + lookHash(seed, k + 22)) + k * 1.9f));
                    lookPaint.setColor(faded(scaleAlpha(item.color, 0.35f * light)));
                    canvas.drawRect(fx - 2f * px, fy - px, fx + 3f * px, fy + 2f * px, lookPaint);
                    canvas.drawRect(fx - px, fy - 2f * px, fx + 2f * px, fy + 3f * px, lookPaint);
                    lookPaint.setColor(faded(scaleAlpha(0xFFFFFFE0, 0.2f + 0.8f * light)));
                    canvas.drawRect(fx, fy, fx + px, fy + px, lookPaint);
                }
                break;
            case 13:
                for (int k = 0; k < 9; k++) {
                    float speed = 0.22f + 0.16f * lookHash(seed, k + 2);
                    float life = (time * speed + lookHash(seed, k + 12)) % 1f;
                    float fx = left + (width + 16f * unit) * lookHash(seed, k + 22) - life * 14f * unit + (float) Math.sin(time * 2.4f + k) * 2.5f * unit;
                    drawSprite(canvas, SP_PETAL, fx, top - 2f * unit + (height + 4f * unit) * life, 3f * px, 0.95f);
                }
                break;
            case 14:
                for (int k = 0; k < 3; k++) {
                    float go = time * (0.35f + 0.12f * k) + lookHash(seed, k + 2);
                    int turn = (int) go;
                    float life = (go - turn) / 0.55f;
                    if (life > 1f) continue;
                    float hx = left + width * (0.25f + 0.8f * lookHash(turn * 5 + k, seed)) - life * 34f * unit;
                    float hy = top - 2f * unit + life * (height + 6f * unit);
                    float slope = (height + 6f * unit) / (34f * unit);
                    for (int i = 9; i >= 0; i--) {
                        float size = i == 0 ? 2f * px : px;
                        lookPaint.setColor(faded(scaleAlpha(i < 2 ? 0xFFFFFFFF : item.color, 1f - i / 10f)));
                        float mx = snap(hx + i * 1.6f * px), my = snap(hy - i * 1.6f * px * slope);
                        canvas.drawRect(mx, my, mx + size, my + size, lookPaint);
                    }
                }
                break;
            case 15:
                for (int k = 0; k < 4; k++) {
                    float life = (time * (0.1f + 0.05f * lookHash(seed, k + 2)) + lookHash(seed, k + 12)) % 1f;
                    float fx = left - 5f * unit + (width + 10f * unit) * (k % 2 == 0 ? life : 1f - life);
                    float fy = top + height * (0.5f + 0.32f * (float) Math.sin(time * 1.7f + k * 2.2f)) + (float) Math.sin(time * 9f + k) * unit;
                    drawSprite(canvas, SP_FLY + (int) (time * 9f + k) % 2, fx, fy, 5f * px, 1f);
                }
                break;
            case 16:
                for (int k = 0; k < 8; k++) {
                    float life = (time * (0.2f + 0.14f * lookHash(seed, k + 2)) + lookHash(seed, k + 12)) % 1f;
                    float fx = snap(left + width * lookHash(seed, k + 22) + (float) Math.sin(time * 2.2f + k) * 5f * unit), fy = snap(top - 2f * unit + (height + 4f * unit) * life);
                    int tone = k % 3 == 0 ? item.color : k % 3 == 1 ? 0xFFC8481E : 0xFFF5C84A;
                    boolean flat = (int) (time * 4f + k) % 2 == 0;
                    lookPaint.setColor(faded(tone));
                    canvas.drawRect(fx - px, fy, fx + 2f * px, fy + px, lookPaint);
                    canvas.drawRect(fx, fy - (flat ? 0f : px), fx + px, fy + 2f * px, lookPaint);
                }
                break;
            case 17:
                for (int k = 0; k < 3; k++) {
                    float life = (time * (0.09f + 0.05f * lookHash(seed, k + 2)) + lookHash(seed, k + 12)) % 1f;
                    float fx = right + 8f * unit - (width + 16f * unit) * life;
                    float fy = top + height * (0.25f + 0.25f * k) + (float) Math.sin(time * 2.4f + k * 2f) * 1.5f * unit;
                    drawSprite(canvas, SP_FISH, fx, fy, 7f * px, 1f);
                    float rise = (time * 0.9f + k * 0.4f) % 1f;
                    drawSprite(canvas, SP_BUBBLE, fx - 5f * px, fy - rise * height * 0.5f, 5f * px, 1f - rise);
                }
                break;
            case 18: {
                float go = time / 1.7f;
                int turn = (int) go;
                float phase = (go - turn) * 1.7f;
                if (phase < 0.42f) {
                    int tick = (int) (phase * 14f);
                    float shine = clamp01(1.2f - phase * 2.6f);
                    float bx = snap(left + width * (0.1f + 0.8f * lookHash(turn, seed)));
                    float each = height / 6f;
                    for (int i = 0; i < 6; i++) {
                        float nx = snap(bx + (lookHash(turn * 31 + i + tick * 7, seed) - 0.5f) * 8f * unit), by = top + i * each;
                        lookPaint.setColor(faded(scaleAlpha(item.color, shine * 0.6f)));
                        canvas.drawRect(Math.min(bx, nx) - px, by, Math.max(bx, nx) + 2f * px, by + each, lookPaint);
                        lookPaint.setColor(faded(scaleAlpha(0xFFFFFFFF, shine)));
                        canvas.drawRect(bx, by, bx + px, by + each, lookPaint);
                        canvas.drawRect(Math.min(bx, nx), by + each - px, Math.max(bx, nx) + px, by + each, lookPaint);
                        bx = nx;
                    }
                }
                break;
            }
            case 19:
                for (int k = 0; k < 4; k++) {
                    float life = (time * (0.04f + 0.03f * lookHash(seed, k + 2)) + lookHash(seed, k + 12)) % 1f;
                    float fx = snap(left - 16f * unit + (width + 32f * unit) * life), fy = snap(top + height * (0.15f + 0.6f * lookHash(seed, k + 22)));
                    float w = snap((9f + 5f * lookHash(seed, k + 32)) * unit);
                    lookPaint.setColor(faded(0xA0FFFFFF));
                    canvas.drawRect(fx, fy, fx + w, fy + 3f * px, lookPaint);
                    canvas.drawRect(fx + 2f * px, fy - 2f * px, fx + w * 0.6f, fy, lookPaint);
                }
                break;
            default: {
                if (birdBitmaps[0] == null) break;
                if (spritePaint == null) {
                    spritePaint = new Paint();
                    spritePaint.setFilterBitmap(false);
                }
                spritePaint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, boardAlpha))));
                for (int k = 0; k < 3; k++) {
                    float speed = 0.16f + 0.06f * lookHash(seed, k + 10);
                    float life = (time * speed + k / 3f) % 1f;
                    Bitmap bird = birdBitmaps[(int) (time * 9f + k) % 3];
                    if (bird == null) continue;
                    float w = 7f * unit;
                    float h = w * bird.getHeight() / Math.max(1f, bird.getWidth());
                    float bx = snap(left - w + (width + w * 2f) * life);
                    float by = snap(top + height * (0.25f + 0.25f * k) + (float) Math.sin(time * 5f + k * 2f) * unit);
                    boardShape.set(bx, by - h / 2f, bx + w, by + h / 2f);
                    canvas.drawBitmap(bird, null, boardShape, spritePaint);
                }
                break;
            }
        }
    }

    private void drawBadge(Canvas canvas, int kind, float x, float y, float unit) {
        ensureBoardPaints();
        if (kind == 5) {
            Bitmap bird = birdBitmaps[(int) (boardShine * 8f) % birdBitmaps.length];
            if (bird == null) return;
            if (spritePaint == null) {
                spritePaint = new Paint();
                spritePaint.setFilterBitmap(false);
            }
            spritePaint.setAlpha(Math.round(255f * Math.max(0f, Math.min(1f, boardAlpha))));
            float w = 11f * unit;
            float h = w * bird.getHeight() / Math.max(1f, bird.getWidth());
            boardShape.set(snap(x - w / 2f), snap(y - h / 2f), snap(x + w / 2f), snap(y + h / 2f));
            canvas.drawBitmap(bird, null, boardShape, spritePaint);
            return;
        }
        int sprite = kind >= 0 && kind < BADGE_SPRITES.length ? BADGE_SPRITES[kind] : -1;
        if (sprite < 0) return;
        float bob = kind == 4 || kind == 16 ? snap((float) Math.sin(boardShine * 6f + x) * 0.5f * unit) : 0f;
        drawSprite(canvas, sprite, x, y + bob, 10.5f * unit, 1f);
        if (kind == 7 || kind == 17) {
            float glint = 0.5f + 0.5f * (float) Math.sin(boardShine * 2.4f + x);
            if (glint > 0.7f) drawSprite(canvas, SP_SPARK, x + 3.5f * unit, y - 3.5f * unit, 4f * unit, (glint - 0.7f) / 0.3f);
        }
    }

    private void startRoundChecks() {
        roundFairMode = currentFairMode;
        roundChallenge = false;
        if (filmMode) {
            startReplay();
            return;
        }
        roundChallenge = challengeRoundPossible();
        roundTampered = false;
        roundPipes = 0;
        pipesCheck = scoreKey;
        roundActiveSeconds = 0.0;
        roundRealStart = SystemClock.elapsedRealtime();
        roundUptimeStart = SystemClock.uptimeMillis();
        roundPausedMs = 0L;
        pausedSince = -1L;
        boardStatusText = null;
        trackPause();
        startReplay();
        if (roundChallenge) Leaderboard.startSession(getContext(), replaySeed, true);
        else if (roundFairMode != FAIR_NONE && settingBoardAutoPost) Leaderboard.startSession(getContext(), replaySeed);
    }

    static Map<String, Object> replayPrefs(Map<String, ?> all) {
        Map<String, Object> picked = new TreeMap<>();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            Object value = entry.getValue();
            if (entry.getKey() == null || !entry.getKey().startsWith("pref_")) continue;
            if (value instanceof Integer || value instanceof Float || value instanceof Boolean || value instanceof String || value instanceof Long) {
                picked.put(entry.getKey(), value);
            }
        }
        return picked;
    }

    static void writePrefs(DataOutputStream out, Map<String, Object> values) throws IOException {
        out.writeInt(values.size());
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            Object value = entry.getValue();
            out.writeUTF(entry.getKey());
            if (value instanceof Integer) {
                out.writeByte('I');
                out.writeInt((Integer) value);
            } else if (value instanceof Float) {
                out.writeByte('F');
                out.writeFloat((Float) value);
            } else if (value instanceof Boolean) {
                out.writeByte('Z');
                out.writeBoolean((Boolean) value);
            } else if (value instanceof Long) {
                out.writeByte('J');
                out.writeLong((Long) value);
            } else {
                out.writeByte('S');
                out.writeUTF(String.valueOf(value));
            }
        }
    }

    private void startReplay() {
        replayLive = false;
        replayMarks = 0;
        replayHashed = 0;
        heartbeatTimer = 0f;
        replayHeader = null;
        replayEvents = null;
        replayCount = 0;
        replayLastBits = 0;
        replayPrefs = null;
        replayForBoard = false;
        filmRecording = false;
        recordedHold = false;
        filmExtras = null;
        roundRandomSeed = filmMode && film != null ? film.randomSeed : seedSource.nextLong() ^ System.nanoTime();
        random.setSeed(roundRandomSeed);
        fxRandom.setSeed(roundRandomSeed ^ 0x2545F4914F6CDD1DL);
        if (filmMode) return;
        boolean forBoard = (roundFairMode != FAIR_NONE && settingBoardAutoPost && Leaderboard.configured()) || roundChallenge;
        if (!forBoard && !settingReplayEnabled) return;
        try {
            headerBytes.reset();
            DataOutputStream out = headerOut;
            out.writeInt(REPLAY_FORMAT);
            out.writeInt(REPLAY_RULES);
            out.writeInt(roundFairMode);
            out.writeLong(replaySeed);
            out.writeInt(screenWidth);
            out.writeInt(screenHeight);
            out.writeInt(systemBarTop);
            out.writeInt(systemBarBottom);
            out.writeInt(safeInsetLeft);
            out.writeInt(safeInsetRight);
            out.writeFloat(scale);
            out.writeInt(pipeGap);
            out.writeInt(pipeSpacing);
            out.writeFloat(pipeSpeedPerSec);
            out.writeFloat(gravityPerSec);
            out.writeFloat(flapVelocityPerSec);
            out.writeDouble(clock);
            out.writeDouble(lastFlapTime);
            out.writeFloat(birdX);
            out.writeFloat(baseBirdX);
            out.writeFloat(birdY);
            out.writeFloat(birdVelocityY);
            out.writeFloat(birdRotation);
            out.writeFloat(birdTiltVelocity);
            out.writeFloat(speedVariation);
            out.writeFloat(backgroundX);
            out.writeFloat(groundX);
            out.writeInt(birdFrame);
            out.writeInt(pipes.size());
            for (int i = 0; i < pipes.size(); i++) {
                Pipe pipe = pipes.get(i);
                out.writeFloat(pipe.x);
                out.writeInt(pipe.topPipeY);
                out.writeInt(pipe.width);
                out.writeInt(pipe.height);
                out.writeBoolean(pipe.isScored);
                out.writeBoolean(pipe.isGolden);
            }
            Map<String, Object> current = replayPrefs(playPrefs());
            if (packedPrefsBytes == null || !current.equals(packedPrefs)) {
                FastBytes packed = new FastBytes(2048);
                DataOutputStream packer = new DataOutputStream(packed);
                writePrefs(packer, current);
                packer.flush();
                packedPrefs = current;
                packedPrefsBytes = packed.toByteArray();
            }
            replayPrefs = packedPrefs;
            out.write(packedPrefsBytes);
            out.flush();
            replayHeader = headerBytes.toByteArray();
            if (forBoard) {
                if (replayDigest == null) replayDigest = MessageDigest.getInstance("SHA-256");
                chainStart(replayDigest, replayHeader, replayChain);
            }
            if (settingReplayEnabled) {
                filmExtras = filmExtras();
                filmBestBefore = highScore;
            }
            int[] spare = SPARE_EVENTS.poll();
            replayEvents = spare != null ? spare : new int[16384];
            replayForBoard = forBoard;
            filmRecording = settingReplayEnabled;
            replayLive = true;
        } catch (IOException | NoSuchAlgorithmException | RuntimeException e) {
            replayLive = false;
        }
    }

    static void chainStart(MessageDigest digest, byte[] header, byte[] chain) {
        digest.reset();
        digest.update(header);
        System.arraycopy(digest.digest(), 0, chain, 0, 32);
    }

    static String chainNext(MessageDigest digest, byte[] chain, int[] events, int from, int to) {
        digest.reset();
        digest.update(chain);
        byte[] words = new byte[Math.min(4096, Math.max(0, to - from)) * 4];
        for (int i = from; i < to; ) {
            int n = Math.min(words.length / 4, to - i);
            for (int k = 0; k < n; k++) {
                int value = events[i + k];
                int at = k * 4;
                words[at] = (byte) (value >>> 24);
                words[at + 1] = (byte) (value >>> 16);
                words[at + 2] = (byte) (value >>> 8);
                words[at + 3] = (byte) value;
            }
            digest.update(words, 0, n * 4);
            i += n;
        }
        byte[] next = digest.digest();
        System.arraycopy(next, 0, chain, 0, 32);
        StringBuilder code = new StringBuilder(16);
        for (int i = 0; i < 8; i++) {
            code.append(Character.forDigit((next[i] >> 4) & 15, 16)).append(Character.forDigit(next[i] & 15, 16));
        }
        return code.toString();
    }

    private void commitMark(int kind) {
        if (!replayLive || !replayForBoard || replayDigest == null) return;
        if (kind == MARK_PLAY && Leaderboard.heartbeatBusy()) return;
        heartbeatTimer = 0f;
        recordEvent(REPLAY_MARK | kind);
        if (!replayLive) return;
        String code = chainNext(replayDigest, replayChain, replayEvents, replayHashed, replayCount);
        replayHashed = replayCount;
        Leaderboard.heartbeat(getContext(), replaySeed, replayMarks++, kind, code);
    }

    private void recordEvent(int value) {
        if (replayCount == replayEvents.length) {
            if (replayCount >= REPLAY_MAX_EVENTS) {
                replayLive = false;
                replayEvents = null;
                return;
            }
            replayEvents = Arrays.copyOf(replayEvents, Math.min(REPLAY_MAX_EVENTS, replayCount * 2));
        }
        replayEvents[replayCount++] = value;
    }

    private void recordStep(float dt) {
        int bits = Float.floatToIntBits(dt);
        recordEvent(bits ^ replayLastBits);
        replayLastBits = bits;
    }

    private void step(float dt) {
        if (replayLive && gameState == GameState.PLAYING && !isPaused) {
            if (!replayForBoard && settingJetpackModeEnabled && isScreenPressed != recordedHold) {
                recordedHold = isScreenPressed;
                recordEvent(REPLAY_MARK | (recordedHold ? MARK_HOLD_ON : MARK_HOLD_OFF));
            }
            if (replayLive) recordStep(dt);
        }
        update(dt);
    }

    static float snapStep(float advance, float stepSec) {
        float ratio = advance / stepSec;
        if (ratio >= 1f) {
            int whole = Math.round(ratio);
            if (whole <= MAX_FIXED_STEPS && Math.abs(ratio - whole) < STEP_SNAP * whole) return whole * stepSec;
            return advance;
        }
        float framesPerStep = stepSec / advance;
        int whole = Math.round(framesPerStep);
        if (whole >= 1 && whole <= 4 && Math.abs(framesPerStep - whole) < STEP_SNAP * whole) return stepSec / whole;
        return advance;
    }

    private void holdMotion() {
        pastBirdX = birdX;
        pastBirdY = birdY;
        pastBirdRotation = birdRotation;
        pastGroundX = groundX;
        pastBackgroundX = backgroundX;
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.pastX = pipe.x;
        }
        motionState = gameState;
        motionValid = true;
    }

    private static float blendWrapped(float past, float now, float amount, float length) {
        float change = now - past;
        if (length > 0f && Math.abs(change) > length / 2f) change -= Math.signum(change) * length;
        float value = now + change * amount;
        return length > 0f ? value % length : value;
    }

    private boolean blendMotion() {
        if (!settingFixedStepEnabled || !motionValid || isPaused || settingShowHitboxes || gameState != motionState) return false;
        if (settingStepOriginal) return false;
        float amount = stepAccumulator / fixedStepSec;
        if (amount >= 1f || !(amount > 0f) && Math.abs(slipY) < 0.05f && Math.abs(slipTurn) < 0.05f) {
            shownLeadX = shownLeadY = shownLeadTurn = 0f;
            return false;
        }
        amount = Math.max(0f, amount);
        keptBirdX = birdX;
        keptBirdY = birdY;
        keptBirdRotation = birdRotation;
        keptGroundX = groundX;
        keptBackgroundX = backgroundX;
        keptPathClock = pathClock;
        keptPathDistance = pathDistance;
        if (gameState != GameState.GAME_OVER && gameState != GameState.PANEL_SLIDING) pathDistance += pipeSpeedPerSec * stepAccumulator;
        pathClock += stepAccumulator;
        shownLeadX = (birdX - pastBirdX) * amount + slipX;
        shownLeadY = (birdY - pastBirdY) * amount + slipY;
        shownLeadTurn = (birdRotation - pastBirdRotation) * amount + slipTurn;
        birdX += shownLeadX;
        birdY += shownLeadY;
        birdRotation = Math.max(-90f, Math.min(90f, birdRotation + shownLeadTurn));
        groundX = blendWrapped(pastGroundX, groundX, amount, groundBitmap.getWidth());
        backgroundX = blendWrapped(pastBackgroundX, backgroundX, amount, bgDayBitmap.getWidth());
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.keptX = pipe.x;
            float change = pipe.x - pipe.pastX;
            if (Math.abs(change) < pipe.width) pipe.x += change * amount;
        }
        return true;
    }

    private void restoreMotion() {
        birdX = keptBirdX;
        birdY = keptBirdY;
        birdRotation = keptBirdRotation;
        pathClock = keptPathClock;
        pathDistance = keptPathDistance;
        groundX = keptGroundX;
        backgroundX = keptBackgroundX;
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x = pipe.keptX;
        }
    }

    private byte[] filmExtras() throws IOException {
        extrasBytes.reset();
        DataOutputStream out = extrasOut;
        out.writeLong(roundRandomSeed);
        out.writeInt(currentBirdColor);
        out.writeBoolean(nightBackground);
        out.writeFloat(dayNightCycleProgress);
        out.writeFloat(rainbowHue);
        out.writeFloat(drunkModePhase);
        out.writeInt(livesLeft);
        out.writeFloat(pipeAnimationCounter);
        out.writeInt(pipes.size());
        for (int i = 0; i < pipes.size(); i++) out.writeInt(pipes.get(i).colorIndex);
        out.writeFloat(goldenShineOffset);
        out.writeInt(trailCount);
        for (int i = 0; i < trailCount; i++) birdTrail[(trailStart + i) % MAX_TRAIL_PARTICLES].save(out);
        weatherSystem.save(out);
        out.flush();
        return extrasBytes.toByteArray();
    }

    private void saveFilm() {
        if (!filmRecording || !replayLive || replayHeader == null || replayEvents == null || replayCount == 0 || filmExtras == null) return;
        if (replayPrefs == null || !replayPrefs.equals(replayPrefs(playPrefs()))) return;
        final byte[] header = replayHeader;
        final byte[] extras = filmExtras;
        final int count = replayCount;
        final boolean handOff = !replayForBoard;
        final int[] events = handOff ? replayEvents : Arrays.copyOf(replayEvents, replayCount);
        if (handOff) {
            replayEvents = null;
            replayLive = false;
        }
        final int keep = settingReplayKeep;
        final boolean best = settingReplayBest;
        final int finalScore = Math.max(0, score);
        final int bestBefore = filmBestBefore;
        final int flaps = roundFlaps;
        final float seconds = (float) Math.max(0.0, clock - roundStartClock);
        final int mode = roundFairMode;
        final Context app = getContext().getApplicationContext() != null ? getContext().getApplicationContext() : getContext();
        final long savedAt = System.currentTimeMillis();
        filmSaver().execute(() -> {
            try {
                File dir = new File(app.getFilesDir(), FILM_DIR);
                String version = Leaderboard.versionName(app);
                if (best) writeBestFilm(dir, savedAt, finalScore, bestBefore, flaps, seconds, mode, version, header, extras, events, count);
                else writeFilm(dir, FILM_PREFIX, savedAt, finalScore, bestBefore, flaps, seconds, mode, version, header, extras, events, count, keep);
            } catch (IOException | RuntimeException e) {
                Log.w(TAG, "Replay could not be saved", e);
            } finally {
                if (handOff) recycleEvents(events);
            }
        });
    }

    static void recycleEvents(int[] events) {
        if (events == null || events.length > SPARE_EVENT_MAX || SPARE_EVENTS.size() >= SPARE_EVENT_BUFFERS) return;
        SPARE_EVENTS.offer(events);
    }

    private static synchronized ExecutorService filmSaver() {
        if (filmSaver == null) {
            filmSaver = Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "ReplaySaver");
                thread.setDaemon(true);
                thread.setPriority(Thread.MIN_PRIORITY);
                return thread;
            });
        }
        return filmSaver;
    }

    static boolean writeBestFilm(File dir, long savedAt, int score, int bestBefore, int flaps, float seconds, int mode, String version,
            byte[] header, byte[] extras, int[] events) throws IOException {
        return writeBestFilm(dir, savedAt, score, bestBefore, flaps, seconds, mode, version, header, extras, events, events.length);
    }

    static boolean writeBestFilm(File dir, long savedAt, int score, int bestBefore, int flaps, float seconds, int mode, String version,
            byte[] header, byte[] extras, int[] events, int count) throws IOException {
        List<File> previous = films(dir, BEST_PREFIX);
        for (File file : previous) {
            try {
                if (Film.read(file).score >= score) return false;
            } catch (IOException e) {
                file.delete();
            }
        }
        File saved = writeFilm(dir, BEST_PREFIX, savedAt, score, bestBefore, flaps, seconds, mode, version, header, extras, events, count, Integer.MAX_VALUE);
        for (File file : previous) {
            if (!file.equals(saved)) file.delete();
        }
        pruneTemp(dir);
        return true;
    }

    static File writeFilm(File dir, String prefix, long savedAt, int score, int bestBefore, int flaps, float seconds, int mode, String version,
            byte[] header, byte[] extras, int[] events, int keep) throws IOException {
        return writeFilm(dir, prefix, savedAt, score, bestBefore, flaps, seconds, mode, version, header, extras, events, events.length, keep);
    }

    static File writeFilm(File dir, String prefix, long savedAt, int score, int bestBefore, int flaps, float seconds, int mode, String version,
            byte[] header, byte[] extras, int[] events, int count, int keep) throws IOException {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("No replay folder");
        while (new File(dir, FILM_PREFIX + savedAt + FILM_SUFFIX).exists() || new File(dir, BEST_PREFIX + savedAt + FILM_SUFFIX).exists()) savedAt++;
        File temp = new File(dir, prefix + savedAt + ".tmp");
        try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(new DeflaterOutputStream(new FileOutputStream(temp)), 16384))) {
            out.writeInt(FILM_FORMAT);
            out.writeLong(savedAt);
            out.writeInt(score);
            out.writeInt(bestBefore);
            out.writeInt(flaps);
            out.writeFloat(seconds);
            out.writeInt(mode);
            out.writeUTF(version == null ? "" : version);
            out.writeInt(header.length);
            out.write(header);
            out.writeInt(extras.length);
            out.write(extras);
            out.writeInt(count);
            java.nio.ByteBuffer packed = java.nio.ByteBuffer.allocate(4 * Math.min(count, 16384));
            for (int from = 0; from < count; from += 16384) {
                int to = Math.min(count, from + 16384);
                packed.clear();
                packed.asIntBuffer().put(events, from, to - from);
                out.write(packed.array(), 0, (to - from) * 4);
            }
        }
        File done = new File(dir, prefix + savedAt + FILM_SUFFIX);
        if (!temp.renameTo(done)) {
            temp.delete();
            throw new IOException("Replay could not be stored");
        }
        if (FILM_PREFIX.equals(prefix)) pruneFilms(dir, keep);
        return done;
    }

    static List<File> films(File dir) {
        return films(dir, FILM_PREFIX);
    }

    static List<File> films(File dir, String prefix) {
        List<File> found = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) return found;
        for (File file : files) {
            if (file.getName().startsWith(prefix) && file.getName().endsWith(FILM_SUFFIX)) found.add(file);
        }
        java.util.Collections.sort(found, (a, b) -> Long.compare(filmTime(b), filmTime(a)));
        return found;
    }

    static long filmTime(File file) {
        String name = file.getName();
        try {
            return Long.parseLong(name.substring(name.indexOf('_') + 1, name.length() - FILM_SUFFIX.length()));
        } catch (RuntimeException e) {
            return file.lastModified();
        }
    }

    static void pruneFilms(File dir, int keep) {
        List<File> all = films(dir);
        for (int i = Math.max(0, keep); i < all.size(); i++) all.get(i).delete();
        pruneTemp(dir);
    }

    static void pruneTemp(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.getName().endsWith(".tmp") && System.currentTimeMillis() - file.lastModified() > 60000L) file.delete();
        }
    }

    static final int SNAPSHOT_WIDTH = 320;
    static final String SNAPSHOT_DIR = "replay_thumbs";

    static double filmDeathTime(Film film) {
        double total = FILM_LEAD_SEC;
        int last = 0;
        for (int value : film.events) {
            if (value == REPLAY_FLAP || (value & REPLAY_MARK) != 0) continue;
            int bits = value ^ last;
            last = bits;
            float dt = Float.intBitsToFloat(bits);
            if (dt > 0f && dt <= 1f) total += dt;
        }
        return total;
    }

    static String snapshotKey(File film) {
        return film.getName() + "_" + film.length() + "_" + SNAPSHOT_WIDTH;
    }

    static File snapshotFolder(Context context) {
        return new File(context.getCacheDir(), SNAPSHOT_DIR);
    }

    static Bitmap loadSnapshot(Context context, File film) {
        File cached = new File(snapshotFolder(context), snapshotKey(film) + ".jpg");
        if (!cached.isFile()) return null;
        try {
            return BitmapFactory.decodeFile(cached.getPath());
        } catch (RuntimeException | OutOfMemoryError e) {
            return null;
        }
    }

    static double storedLength(Context context, File film) {
        File stored = new File(snapshotFolder(context), snapshotKey(film) + ".len");
        if (!stored.isFile()) return -1.0;
        try (DataInputStream in = new DataInputStream(new FileInputStream(stored))) {
            double value = in.readDouble();
            return value > 0.0 && value < 86400.0 ? value : -1.0;
        } catch (IOException | RuntimeException e) {
            return -1.0;
        }
    }

    static void storeLength(Context context, File film, double length) {
        File folder = snapshotFolder(context);
        if (!folder.isDirectory() && !folder.mkdirs()) return;
        File temp = new File(folder, snapshotKey(film) + ".len.tmp");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(temp))) {
            out.writeDouble(length);
        } catch (IOException | RuntimeException e) {
            temp.delete();
            return;
        }
        if (!temp.renameTo(new File(folder, snapshotKey(film) + ".len"))) temp.delete();
    }

    static Bitmap renderSnapshot(Context context, File file, Film film) {
        Bitmap big = null;
        try {
            if (!film.complete) film = Film.read(file);
            GameView view = new GameView(context, new MemoryPrefs(filmPlaybackPrefs(film, false, false)), false);
            view.measure(MeasureSpec.makeMeasureSpec(film.width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(film.height, MeasureSpec.EXACTLY));
            view.layout(0, 0, film.width, film.height);
            view.filmLoad(film);
            if (!view.filmReady()) return null;
            view.filmSeek(Math.max(FILM_LEAD_SEC + 0.05, filmDeathTime(film) - 0.4));
            int width = SNAPSHOT_WIDTH, height = Math.max(1, Math.round(SNAPSHOT_WIDTH * film.height / (float) film.width));
            big = Bitmap.createBitmap(width * 2, height * 2, Bitmap.Config.ARGB_8888);
            big.setDensity(Bitmap.DENSITY_NONE);
            Canvas canvas = new Canvas(big);
            canvas.setDensity(Bitmap.DENSITY_NONE);
            canvas.setDrawFilter(new PaintFlagsDrawFilter(0, Paint.FILTER_BITMAP_FLAG));
            canvas.drawColor(Color.BLACK);
            canvas.scale(width * 2f / film.width, height * 2f / film.height);
            view.filmDraw(canvas);
            Bitmap small = Bitmap.createScaledBitmap(big, width, height, true);
            if (small != big) big.recycle();
            big = null;
            File folder = snapshotFolder(context);
            if (folder.isDirectory() || folder.mkdirs()) {
                File temp = new File(folder, snapshotKey(file) + ".jpg.tmp");
                try (FileOutputStream out = new FileOutputStream(temp)) {
                    small.compress(Bitmap.CompressFormat.JPEG, 90, out);
                } catch (IOException | RuntimeException e) {
                    temp.delete();
                }
                if (temp.isFile() && !temp.renameTo(new File(folder, snapshotKey(file) + ".jpg"))) temp.delete();
            }
            if (storedLength(context, file) < 0.0) storeLength(context, file, view.filmLength());
            return small;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            if (big != null) big.recycle();
            return null;
        }
    }

    static Bitmap snapshot(Context context, File file) {
        Bitmap cached = loadSnapshot(context, file);
        if (cached != null) return cached;
        try {
            return renderSnapshot(context, file, Film.read(file));
        } catch (IOException e) {
            return null;
        }
    }

    static void forgetSnapshots(Context context, java.util.Collection<File> keep) {
        java.util.Set<String> wanted = new java.util.HashSet<>();
        for (File film : keep) wanted.add(snapshotKey(film));
        File[] all = snapshotFolder(context).listFiles();
        if (all == null) return;
        for (File file : all) {
            String name = file.getName();
            boolean keepIt = false;
            for (String key : wanted) {
                if (name.startsWith(key + ".")) {
                    keepIt = true;
                    break;
                }
            }
            if (!keepIt) file.delete();
        }
    }

    static List<File> newestFilms(File dir, int recentKeep) {
        List<File> all = new ArrayList<>();
        List<File> recent = films(dir, FILM_PREFIX);
        all.addAll(recent.size() > recentKeep ? recent.subList(0, recentKeep) : recent);
        List<File> best = films(dir, BEST_PREFIX);
        if (!best.isEmpty()) all.add(best.get(0));
        java.util.Collections.sort(all, (a, b) -> Long.compare(filmTime(b), filmTime(a)));
        return all;
    }

    static final class BoardMemory {
        static final int MAGIC = 0x46425346;
        static final int MAX_ROWS = 1000;
        final Object[] lists = new Object[4];
        final Leaderboard.Entry[] mine = new Leaderboard.Entry[4];
        final int[] rank = new int[4];
        String url = "";
        String uid = "";
        int week;

        @SuppressWarnings("unchecked")
        List<Leaderboard.Entry> list(int view) {
            return (List<Leaderboard.Entry>) lists[view];
        }

        void forget(int view) {
            lists[view] = null;
            mine[view] = null;
            rank[view] = 0;
        }

        byte[] bytes() throws IOException {
            ByteArrayOutputStream raw = new ByteArrayOutputStream(4096);
            DataOutputStream out = new DataOutputStream(raw);
            out.writeInt(MAGIC);
            out.writeUTF(clip(url));
            out.writeUTF(clip(uid));
            out.writeInt(week);
            for (int view = 0; view < 4; view++) {
                List<Leaderboard.Entry> list = list(view);
                int count = list == null ? -1 : Math.min(MAX_ROWS, list.size());
                out.writeInt(count);
                for (int i = 0; i < count; i++) writeEntry(out, list.get(i));
                out.writeBoolean(mine[view] != null);
                if (mine[view] != null) writeEntry(out, mine[view]);
                out.writeInt(rank[view]);
            }
            out.flush();
            return raw.toByteArray();
        }

        static BoardMemory parse(byte[] data) {
            BoardMemory memory = new BoardMemory();
            if (data == null || data.length < 8) return memory;
            try {
                DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
                if (in.readInt() != MAGIC) return memory;
                BoardMemory loaded = new BoardMemory();
                loaded.url = in.readUTF();
                loaded.uid = in.readUTF();
                loaded.week = in.readInt();
                for (int view = 0; view < 4; view++) {
                    int count = in.readInt();
                    if (count > MAX_ROWS) return memory;
                    if (count >= 0) {
                        List<Leaderboard.Entry> list = new ArrayList<>(count);
                        for (int i = 0; i < count; i++) list.add(readEntry(in));
                        loaded.lists[view] = list;
                    }
                    if (in.readBoolean()) loaded.mine[view] = readEntry(in);
                    loaded.rank[view] = in.readInt();
                }
                return loaded;
            } catch (IOException | RuntimeException e) {
                return memory;
            }
        }

        static BoardMemory read(File file) {
            if (file == null || !file.isFile() || file.length() > (1 << 20)) return new BoardMemory();
            try (FileInputStream in = new FileInputStream(file)) {
                ByteArrayOutputStream raw = new ByteArrayOutputStream((int) Math.max(64L, file.length()));
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) raw.write(buffer, 0, read);
                return parse(raw.toByteArray());
            } catch (IOException | RuntimeException e) {
                return new BoardMemory();
            }
        }

        static void write(File file, byte[] bytes) {
            File temp = new File(file.getPath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(bytes);
            } catch (IOException | RuntimeException e) {
                temp.delete();
                return;
            }
            if (!temp.renameTo(file)) {
                file.delete();
                if (!temp.renameTo(file)) temp.delete();
            }
        }

        private static String clip(String text) {
            if (text == null) return "";
            return text.length() > 200 ? text.substring(0, 200) : text;
        }

        private static void writeEntry(DataOutputStream out, Leaderboard.Entry entry) throws IOException {
            out.writeUTF(clip(entry.uid));
            out.writeUTF(clip(entry.name));
            out.writeInt(entry.score);
            out.writeByte((entry.classic ? 1 : 0) | (entry.verified ? 2 : 0) | (entry.tv ? 4 : 0));
            out.writeLong(entry.time);
            out.writeUTF(clip(entry.version));
            StringBuilder look = new StringBuilder();
            for (int i = 0; entry.look != null && i < entry.look.length && i < Shop.KINDS.length(); i++) {
                if (i > 0) look.append(',');
                if (entry.look[i] != null) look.append(entry.look[i]);
            }
            out.writeUTF(look.length() > 600 ? "" : look.toString());
        }

        private static Leaderboard.Entry readEntry(DataInputStream in) throws IOException {
            Leaderboard.Entry entry = new Leaderboard.Entry();
            entry.uid = in.readUTF();
            entry.name = in.readUTF();
            entry.score = in.readInt();
            int flags = in.readByte();
            entry.classic = (flags & 1) != 0;
            entry.verified = (flags & 2) != 0;
            entry.tv = (flags & 4) != 0;
            entry.time = in.readLong();
            entry.version = in.readUTF();
            String look = in.readUTF();
            if (!look.isEmpty()) {
                String[] ids = look.split(",", -1);
                String[] kept = new String[Shop.KINDS.length()];
                boolean any = false;
                for (int i = 0; i < kept.length && i < ids.length; i++) {
                    if (Shop.validId(ids[i]) && ids[i].charAt(0) == Shop.KINDS.charAt(i)) {
                        kept[i] = ids[i];
                        any = true;
                    }
                }
                if (any) entry.look = kept;
            }
            return entry;
        }
    }

    static final class Flick {
        static final float DRAG = 3.8f;
        private static final int POINTS = 24;
        private static final long WINDOW_MS = 90L;
        private final float[] at = new float[POINTS];
        private final long[] when = new long[POINTS];
        private int count;

        void clear() {
            count = 0;
        }

        void add(float value, long time) {
            if (count > 0 && time <= when[(count - 1) % POINTS]) {
                at[(count - 1) % POINTS] = value;
                return;
            }
            at[count % POINTS] = value;
            when[count % POINTS] = time;
            count++;
        }

        float speed(long time, float least, float most) {
            if (count < 2) return 0f;
            int last = count - 1;
            long end = when[last % POINTS];
            if (time - end > 60L) return 0f;
            int first = last;
            while (first > 0 && count - first < POINTS && end - when[(first - 1) % POINTS] <= WINDOW_MS) first--;
            long span = end - when[first % POINTS];
            if (span < 12L) return 0f;
            float speed = (at[first % POINTS] - at[last % POINTS]) * 1000f / span;
            return Math.abs(speed) < least ? 0f : Math.max(-most, Math.min(most, speed));
        }
    }

    static final class BoardMotion {
        final List<Leaderboard.Entry> list;
        final float[] from;
        final int[] fromScore;
        final float[] countSec;
        final float[] enterAt;
        final boolean[] newcomer;
        final boolean entrance;
        int mineFromScore = -1;
        int mineScore;
        int mineFromRank;
        int mineToRank;
        float mineCountSec;
        int ownRow = -1;
        boolean ownClimbed;
        float age = -BOARD_MOTION_DELAY;
        float length;
        long tickSum = Long.MIN_VALUE;
        boolean rose;
        boolean landed;
        boolean felt;

        BoardMotion(List<Leaderboard.Entry> list, boolean entrance) {
            this.list = list;
            this.entrance = entrance;
            int count = list.size();
            from = new float[count];
            fromScore = new int[count];
            countSec = new float[count];
            enterAt = new float[count];
            newcomer = new boolean[count];
            Arrays.fill(from, Float.NaN);
            Arrays.fill(fromScore, -1);
            Arrays.fill(enterAt, -1f);
        }

        static BoardMotion plan(List<Leaderboard.Entry> before, Leaderboard.Entry mineBefore, int rankBefore,
                List<Leaderboard.Entry> after, Leaderboard.Entry mineAfter, int rankAfter, boolean entrance, String own) {
            if (after == null) return null;
            int count = after.size();
            BoardMotion motion = new BoardMotion(after, entrance);
            if (entrance) {
                for (int i = 0; i < count; i++) motion.enterAt[i] = Math.min(i, BOARD_ROWS + 2) * BOARD_ENTER_STAGGER;
                motion.measure();
                return motion.length > 0f ? motion : null;
            }
            if (before == null) return null;
            HashMap<String, Integer> where = new HashMap<>(before.size() * 2 + 1);
            for (int i = 0; i < before.size(); i++) {
                String uid = before.get(i).uid;
                if (uid != null && !uid.isEmpty() && !where.containsKey(uid)) where.put(uid, i);
            }
            int reach = BOARD_ROWS + 1;
            for (int i = 0; i < count; i++) {
                Leaderboard.Entry entry = after.get(i);
                boolean ownEntry = own != null && !own.isEmpty() && own.equals(entry.uid);
                if (ownEntry) motion.ownRow = i;
                Integer was = entry.uid == null ? null : where.get(entry.uid);
                int oldScore = -1;
                float oldRow = Float.NaN;
                if (was != null) {
                    oldRow = was;
                    oldScore = before.get(was).score;
                } else if (ownEntry && mineBefore != null && own.equals(mineBefore.uid)) {
                    oldRow = i + reach;
                    oldScore = mineBefore.score;
                } else if (i < before.size()) {
                    motion.newcomer[i] = true;
                    motion.enterAt[i] = 0f;
                }
                if (!Float.isNaN(oldRow) && oldRow != i) {
                    motion.from[i] = Math.max(i - reach, Math.min(i + reach, oldRow));
                    if (ownEntry && oldRow > i) motion.ownClimbed = true;
                }
                if (oldScore >= 0 && entry.score > oldScore) {
                    motion.fromScore[i] = oldScore;
                    motion.countSec[i] = countSeconds(entry.score - oldScore);
                }
            }
            if (mineAfter != null && mineBefore != null && own != null && own.equals(mineAfter.uid) && own.equals(mineBefore.uid)) {
                motion.mineScore = mineAfter.score;
                if (mineAfter.score > mineBefore.score) {
                    motion.mineFromScore = mineBefore.score;
                    motion.mineCountSec = countSeconds(mineAfter.score - mineBefore.score);
                }
                if (rankBefore > 0 && rankAfter > 0 && rankBefore != rankAfter) {
                    motion.mineFromRank = rankBefore;
                    motion.mineToRank = rankAfter;
                    if (rankAfter < rankBefore) motion.ownClimbed = true;
                }
            }
            motion.measure();
            return motion.length > 0f ? motion : null;
        }

        static float countSeconds(int gain) {
            float sec = BOARD_COUNT_MIN_SEC + 0.11f * (float) Math.log(1.0 + Math.max(0, gain));
            return Math.min(BOARD_COUNT_MAX_SEC, sec);
        }

        void measure() {
            float end = 0f;
            for (int i = 0; i < from.length; i++) {
                if (!Float.isNaN(from[i])) end = Math.max(end, Math.max(BOARD_SLIDE_SEC, BOARD_ARROW_SEC));
                if (fromScore[i] >= 0) {
                    end = Math.max(end, BOARD_COUNT_DELAY + countSec[i] + Math.max(BOARD_POP_SEC, BOARD_GLOW_FADE_SEC));
                    end = Math.max(end, BOARD_COUNT_DELAY + BOARD_GAIN_SEC);
                }
                if (enterAt[i] >= 0f) end = Math.max(end, enterAt[i] + BOARD_ENTER_SEC + (newcomer[i] ? BOARD_GLOW_FADE_SEC + 0.3f : 0f));
            }
            if (mineFromScore >= 0) {
                end = Math.max(end, BOARD_COUNT_DELAY + mineCountSec + Math.max(BOARD_POP_SEC, BOARD_GLOW_FADE_SEC));
                end = Math.max(end, BOARD_COUNT_DELAY + BOARD_GAIN_SEC);
            }
            if (mineFromRank > 0) end = Math.max(end, Math.max(BOARD_SLIDE_SEC * 1.3f, BOARD_ARROW_SEC));
            length = end;
        }

        boolean exciting() {
            for (int i = 0; i < from.length; i++) if (!Float.isNaN(from[i]) || fromScore[i] >= 0 || newcomer[i]) return true;
            return mineFromScore >= 0 || mineFromRank > 0;
        }

        static float clamp(float value) {
            return Math.max(0f, Math.min(1f, value));
        }

        static float backOut(float t) {
            float s = 1.25f;
            float x = t - 1f;
            return 1f + (s + 1f) * x * x * x + s * x * x;
        }

        float slide(int row) {
            return Float.isNaN(from[row]) ? 1f : clamp(age / BOARD_SLIDE_SEC);
        }

        float rowAt(int row) {
            if (Float.isNaN(from[row])) return row;
            float p = slide(row);
            if (p >= 1f) return row;
            return from[row] + (row - from[row]) * backOut(p);
        }

        boolean moving(int row) {
            return !Float.isNaN(from[row]) && slide(row) < 1f;
        }

        int layer(int row) {
            if (moving(row)) return from[row] > row ? 2 : 1;
            return enterAt[row] >= 0f && age < enterAt[row] + BOARD_ENTER_SEC ? 1 : 0;
        }

        float lift(int row) {
            if (!moving(row)) return 0f;
            return (float) Math.sin(Math.PI * Math.min(1f, slide(row) * 1.15f));
        }

        static int counted(int start, int end, float age, float seconds) {
            if (start < 0 || end <= start) return end;
            float t = clamp((age - BOARD_COUNT_DELAY) / Math.max(0.01f, seconds));
            if (t >= 1f) return end;
            float eased = 1f - (1f - t) * (1f - t) * (1f - t) * (1f - t);
            return start + (int) Math.floor((end - start) * eased);
        }

        int scoreAt(int row) {
            return counted(fromScore[row], list.get(row).score, age, countSec[row]);
        }

        int mineScoreAt() {
            return counted(mineFromScore, mineScore, age, mineCountSec);
        }

        int mineRankAt() {
            if (mineFromRank <= 0) return 0;
            float t = clamp(age / (BOARD_SLIDE_SEC * 1.3f));
            float eased = 1f - (1f - t) * (1f - t) * (1f - t);
            return Math.round(mineFromRank + (mineToRank - mineFromRank) * eased);
        }

        boolean counting(int row) {
            return fromScore[row] >= 0 && age < BOARD_COUNT_DELAY + countSec[row];
        }

        static float popAt(float age, float end) {
            float q = (age - end) / BOARD_POP_SEC;
            return q <= 0f || q >= 1f ? 0f : (float) Math.sin(Math.PI * q);
        }

        static float glowAt(float age, float start, float hold) {
            if (age < start) return 0f;
            float rise = clamp((age - start) / 0.12f);
            float fall = clamp((age - hold) / BOARD_GLOW_FADE_SEC);
            return rise * (1f - fall * fall);
        }

        float pop(int row) {
            return fromScore[row] < 0 ? 0f : popAt(age, BOARD_COUNT_DELAY + countSec[row]);
        }

        float glow(int row) {
            if (fromScore[row] >= 0) return glowAt(age, 0f, BOARD_COUNT_DELAY + countSec[row]);
            if (newcomer[row]) return glowAt(age, enterAt[row], enterAt[row] + BOARD_ENTER_SEC + 0.3f);
            return 0f;
        }

        float hot(int row) {
            if (fromScore[row] < 0) return 0f;
            float end = BOARD_COUNT_DELAY + countSec[row];
            if (age < end) return age >= 0f ? 1f : 0f;
            return 1f - clamp((age - end) / 0.45f);
        }

        float gainAge(int row) {
            if (fromScore[row] < 0 || age < BOARD_COUNT_DELAY) return -1f;
            float t = (age - BOARD_COUNT_DELAY) / BOARD_GAIN_SEC;
            return t >= 1f ? -1f : t;
        }

        int arrow(int row) {
            if (Float.isNaN(from[row])) return 0;
            return from[row] > row ? 1 : -1;
        }

        float arrowAlpha(boolean present) {
            if (!present || age <= 0f) return 0f;
            float in = clamp(age / 0.15f);
            float out = clamp((BOARD_ARROW_SEC - age) / 0.5f);
            return in * out;
        }

        float enter(int row) {
            if (enterAt[row] < 0f) return 1f;
            float t = clamp((age - enterAt[row]) / BOARD_ENTER_SEC);
            return 1f - (1f - t) * (1f - t) * (1f - t);
        }

        long tickSum() {
            long sum = 0L;
            for (int i = 0; i < from.length; i++) {
                if (fromScore[i] >= 0) sum = sum * 31L + scoreAt(i);
                if (!Float.isNaN(from[i])) sum = sum * 31L + Math.round(rowAt(i));
            }
            if (mineFromScore >= 0) sum = sum * 31L + mineScoreAt();
            if (mineFromRank > 0) sum = sum * 31L + mineRankAt();
            return sum;
        }

        float progress() {
            float longest = 0f;
            for (int i = 0; i < countSec.length; i++) if (fromScore[i] >= 0) longest = Math.max(longest, countSec[i]);
            if (mineFromScore >= 0) longest = Math.max(longest, mineCountSec);
            if (longest <= 0f) return clamp(age / BOARD_SLIDE_SEC);
            return clamp((age - BOARD_COUNT_DELAY) / longest);
        }

        boolean settledAll() {
            for (int i = 0; i < from.length; i++) {
                if (counting(i) || moving(i)) return false;
            }
            return !(mineFromScore >= 0 && age < BOARD_COUNT_DELAY + mineCountSec) && !(mineFromRank > 0 && age < BOARD_SLIDE_SEC * 1.3f);
        }
    }

    static final class Film {
        long savedAt;
        int score, bestBefore, flaps, mode;
        float seconds;
        String version = "";
        int format, rules, fairMode, width, height, insetTop, insetBottom, insetLeft, insetRight, pipeGap, pipeSpacing, birdFrame;
        long seed, randomSeed;
        float scale, pipeSpeed, gravity, flapVelocity, birdX, baseBirdX, birdY, birdVelocityY, birdRotation, birdTiltVelocity;
        float speedVariation, backgroundX, groundX, dayNight, rainbowHue, drunkPhase, pipeAnimation;
        double clock, lastFlapTime;
        float[] pipeX = new float[0];
        int[] pipeTop = new int[0], pipeWidth = new int[0], pipeHeight = new int[0], pipeColor = new int[0];
        boolean[] pipeScored = new boolean[0], pipeGolden = new boolean[0];
        boolean night;
        int birdColor, lives;
        byte[] visuals = new byte[0];
        Map<String, Object> prefs = new TreeMap<>();
        int[] events = new int[0];

        boolean complete;

        static Film read(File file) throws IOException {
            return read(file, true);
        }

        static Film readInfo(File file) throws IOException {
            return read(file, false);
        }

        static Film read(File file, boolean withEvents) throws IOException {
            try (DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(new InflaterInputStream(new FileInputStream(file)), 16384))) {
                Film film = new Film();
                if (in.readInt() != FILM_FORMAT) throw new IOException("Unknown replay format");
                film.savedAt = in.readLong();
                film.score = in.readInt();
                film.bestBefore = in.readInt();
                film.flaps = in.readInt();
                film.seconds = in.readFloat();
                film.mode = in.readInt();
                film.version = in.readUTF();
                byte[] header = new byte[checkedLength(in.readInt(), 1 << 20)];
                in.readFully(header);
                byte[] extras = new byte[checkedLength(in.readInt(), 1 << 16)];
                in.readFully(extras);
                int count = checkedLength(in.readInt(), REPLAY_MAX_EVENTS);
                if (withEvents) {
                    film.events = new int[count];
                    byte[] block = new byte[4 * Math.min(count, 16384)];
                    for (int from = 0; from < count; from += 16384) {
                        int n = Math.min(16384, count - from);
                        in.readFully(block, 0, n * 4);
                        java.nio.ByteBuffer.wrap(block, 0, n * 4).asIntBuffer().get(film.events, from, n);
                    }
                    film.complete = true;
                }
                film.readHeader(header);
                film.readExtras(extras);
                return film;
            } catch (RuntimeException e) {
                throw new IOException("Replay is damaged", e);
            }
        }

        private static int checkedLength(int length, int max) throws IOException {
            if (length < 0 || length > max) throw new IOException("Replay is damaged");
            return length;
        }

        private void readHeader(byte[] header) throws IOException {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(header));
            format = in.readInt();
            rules = in.readInt();
            fairMode = in.readInt();
            seed = in.readLong();
            width = in.readInt();
            height = in.readInt();
            insetTop = in.readInt();
            insetBottom = in.readInt();
            insetLeft = in.readInt();
            insetRight = in.readInt();
            scale = in.readFloat();
            pipeGap = in.readInt();
            pipeSpacing = in.readInt();
            pipeSpeed = in.readFloat();
            gravity = in.readFloat();
            flapVelocity = in.readFloat();
            clock = in.readDouble();
            lastFlapTime = in.readDouble();
            birdX = in.readFloat();
            baseBirdX = in.readFloat();
            birdY = in.readFloat();
            birdVelocityY = in.readFloat();
            birdRotation = in.readFloat();
            birdTiltVelocity = in.readFloat();
            speedVariation = in.readFloat();
            backgroundX = in.readFloat();
            groundX = in.readFloat();
            birdFrame = in.readInt();
            int count = checkedLength(in.readInt(), 64);
            pipeX = new float[count];
            pipeTop = new int[count];
            pipeWidth = new int[count];
            pipeHeight = new int[count];
            pipeScored = new boolean[count];
            pipeGolden = new boolean[count];
            for (int i = 0; i < count; i++) {
                pipeX[i] = in.readFloat();
                pipeTop[i] = in.readInt();
                pipeWidth[i] = in.readInt();
                pipeHeight[i] = in.readInt();
                pipeScored[i] = in.readBoolean();
                pipeGolden[i] = in.readBoolean();
            }
            int prefCount = checkedLength(in.readInt(), 4096);
            for (int i = 0; i < prefCount; i++) {
                String key = in.readUTF();
                int type = in.readByte();
                if (type == 'I') prefs.put(key, in.readInt());
                else if (type == 'F') prefs.put(key, in.readFloat());
                else if (type == 'Z') prefs.put(key, in.readBoolean());
                else if (type == 'J') prefs.put(key, in.readLong());
                else prefs.put(key, in.readUTF());
            }
            if (width <= 0 || height <= 0 || width > 20000 || height > 20000) throw new IOException("Replay is damaged");
        }

        private void readExtras(byte[] extras) throws IOException {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(extras));
            randomSeed = in.readLong();
            birdColor = in.readInt();
            night = in.readBoolean();
            dayNight = in.readFloat();
            rainbowHue = in.readFloat();
            drunkPhase = in.readFloat();
            lives = in.readInt();
            pipeAnimation = in.readFloat();
            int count = checkedLength(in.readInt(), 64);
            pipeColor = new int[count];
            for (int i = 0; i < count; i++) pipeColor[i] = in.readInt();
            visuals = new byte[in.available()];
            in.readFully(visuals);
        }

        boolean classic() {
            return mode == FAIR_CLASSIC;
        }
    }

    static Map<String, Object> filmPlaybackPrefs(Film film, boolean sound, boolean feel) {
        Map<String, Object> values = new TreeMap<>(film.prefs);
        values.put(PREF_BOARD_AUTO_POST, false);
        values.put(PREF_ACTIVITY_LOG_ENABLED, false);
        values.put(PREF_SHOW_FPS, false);
        values.put(PREF_HAPTIC_FEEDBACK_ENABLED, feel);
        values.put(PREF_REPLAY_ENABLED, false);
        values.put(PREF_SOUND_ENABLED, sound);
        values.put(PREF_HIGH_SCORE, film.bestBefore);
        return values;
    }

    void filmLoad(Film loaded) {
        film = loaded;
        windowInsetTop = loaded.insetTop;
        windowInsetBottom = loaded.insetBottom;
        windowInsetLeft = loaded.insetLeft;
        windowInsetRight = loaded.insetRight;
        if (screenWidth == loaded.width && screenHeight == loaded.height) applyLayout();
        filmRestart();
    }

    boolean filmReady() {
        return film != null && isReady && screenWidth == film.width && screenHeight == film.height;
    }

    void filmRestart() {
        Film f = film;
        if (f == null || !isReady) return;
        resetGame();
        removeCallbacks(playDieSound);
        gameState = GameState.WAITING;
        isFadingOut = false;
        transitionAlpha = 0;
        isPaused = false;
        clock = f.clock;
        gameOverTime = 0;
        lastFlapTime = f.lastFlapTime;
        speedVariation = f.speedVariation;
        applyTuning();
        birdX = f.birdX;
        baseBirdX = f.baseBirdX;
        birdY = f.birdY;
        birdVelocityY = f.birdVelocityY;
        birdRotation = f.birdRotation;
        birdTiltVelocity = f.birdTiltVelocity;
        backgroundX = f.backgroundX;
        groundX = f.groundX;
        birdFrame = Math.max(0, Math.min(2, f.birdFrame));
        spawnPipes(f.seed);
        while (pipes.size() > f.pipeX.length && !pipes.isEmpty()) pipes.remove(pipes.size() - 1);
        while (pipes.size() < f.pipeX.length) pipes.add(createPipe(0f));
        for (int i = 0; i < f.pipeX.length; i++) {
            Pipe pipe = pipes.get(i);
            pipe.x = f.pipeX[i];
            pipe.topPipeY = f.pipeTop[i];
            pipe.width = f.pipeWidth[i];
            pipe.height = f.pipeHeight[i];
            pipe.isScored = f.pipeScored[i];
            pipe.isGolden = f.pipeGolden[i];
            paintPipe(pipe, i < f.pipeColor.length ? f.pipeColor[i] : settingPipeColor);
        }
        currentBirdColor = Math.max(0, Math.min(2, f.birdColor));
        assignBirdBitmaps();
        nightBackground = f.night;
        dayNightCycleProgress = f.dayNight;
        rainbowHue = f.rainbowHue;
        drunkModePhase = f.drunkPhase;
        livesLeft = f.lives;
        pipeAnimationCounter = f.pipeAnimation;
        highScore = f.bestBefore;
        restoreVisuals(f.visuals);
        isScreenPressed = false;
        touchHeld = false;
        flapKeyHeld = false;
        flapAltKeyHeld = false;
        padKeyHeld = false;
        stepAccumulator = 0f;
        motionValid = false;
        shakeTimer = 0f;
        flashAlpha = 0f;
        filmIndex = 0;
        filmLastBits = 0;
        filmLeadLeft = FILM_LEAD_SEC;
        filmTail = 0f;
        filmDieIn = -1f;
        filmTime = 0.0;
        updateWeatherSounds();
        invalidate();
    }

    private void restoreVisuals(byte[] visuals) {
        trailStart = 0;
        trailCount = 0;
        if (visuals == null || visuals.length == 0) return;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(visuals));
            goldenShineOffset = in.readFloat();
            int count = Math.max(0, Math.min(MAX_TRAIL_PARTICLES, in.readInt()));
            for (int i = 0; i < count; i++) birdTrail[i].load(in);
            trailCount = count;
            weatherSystem.load(in);
        } catch (IOException | RuntimeException ignored) {
        }
    }

    void filmRelease() {
        removeCallbacks(playDieSound);
        releaseSounds();
    }

    void filmSetFeel(boolean feel) {
        filmFeel = feel;
    }

    void filmSetAudible(boolean audible) {
        filmAudible = audible;
        if (!audible) {
            try {
                setLoopPlaying(rainSoundPlayer, false);
                setLoopPlaying(stormSoundPlayer, false);
            } catch (IllegalStateException ignored) {
            }
        }
        updateWeatherSounds();
    }

    void filmSetSink(FilmSink sink) {
        filmSink = sink;
    }

    double filmTime() {
        return filmTime;
    }

    int filmScore() {
        return score;
    }

    float filmStep() {
        Film f = film;
        if (f == null || !isReady) return 0f;
        if (filmLeadLeft > 0f) {
            float dt = Math.min(FILM_TAIL_STEP_SEC, filmLeadLeft);
            filmLeadLeft -= dt;
            filmTime += dt;
            return dt;
        }
        int[] events = f.events;
        while (filmIndex < events.length) {
            int value = events[filmIndex++];
            if (value == REPLAY_FLAP) {
                handleGameplayTap();
                continue;
            }
            if ((value & REPLAY_MARK) != 0) {
                int kind = value & ~REPLAY_MARK;
                if (kind == MARK_HOLD_ON) isScreenPressed = true;
                else if (kind == MARK_HOLD_OFF) isScreenPressed = false;
                else if (kind == MARK_START) handleGameplayTap();
                continue;
            }
            int bits = value ^ filmLastBits;
            filmLastBits = bits;
            float dt = Float.intBitsToFloat(bits);
            if (!(dt > 0f) || dt > 1f) continue;
            filmAdvance(dt);
            return dt;
        }
        if (filmFinished()) return 0f;
        filmTail += FILM_TAIL_STEP_SEC;
        filmAdvance(FILM_TAIL_STEP_SEC);
        return FILM_TAIL_STEP_SEC;
    }

    private void filmAdvance(float dt) {
        update(dt);
        filmTime += dt;
        if (filmDieIn >= 0f) {
            filmDieIn -= dt;
            if (filmDieIn < 0f) playSound(soundDie);
        }
    }

    private boolean filmFinished() {
        if (film == null || filmIndex < film.events.length) return false;
        if (filmTail >= FILM_TAIL_MAX_SEC) return true;
        return gameState == GameState.PANEL_SLIDING && panelFinishedSlidingTime >= 0 && clock - panelFinishedSlidingTime >= FILM_AFTER_PANEL_SEC;
    }

    boolean filmEnded() {
        return film != null && filmIndex >= film.events.length && filmFinished();
    }

    double filmSeek(double target) {
        FilmSink sink = filmSink;
        boolean audible = filmAudible;
        boolean feel = filmFeel;
        filmSink = null;
        filmAudible = false;
        filmFeel = false;
        try {
            if (target < filmTime) filmRestart();
            while (filmTime < target) {
                if (filmStep() <= 0f) break;
            }
        } finally {
            filmSink = sink;
            filmAudible = audible;
            filmFeel = feel;
        }
        updateWeatherSounds();
        invalidate();
        return filmTime;
    }

    double filmLength() {
        double length = filmSeek(Double.MAX_VALUE);
        FilmSink sink = filmSink;
        filmSink = null;
        try {
            filmRestart();
        } finally {
            filmSink = sink;
        }
        return length;
    }

    void filmDraw(Canvas canvas) {
        if (!isReady) return;
        drawFrame(canvas);
    }

    private Leaderboard.Replay takeReplay() {
        boolean usable = replayLive && replayForBoard && replayHeader != null && replayEvents != null && replayCount > 0
                && replayPrefs != null && replayPrefs.equals(replayPrefs(playPrefs()));
        Leaderboard.Replay replay = usable ? new Leaderboard.Replay(replayHeader, replayEvents, replayCount, replaySeed, REPLAY_RULES, replayMarks) : null;
        replayLive = false;
        replayHeader = null;
        replayEvents = null;
        replayPrefs = null;
        return replay;
    }

    private void trackPause() {
        boolean inactive = gameState == GameState.PLAYING && (isPaused || !isRunning);
        long now = SystemClock.elapsedRealtime();
        if (inactive && pausedSince < 0L) {
            pausedSince = now;
        } else if (!inactive && pausedSince >= 0L) {
            roundPausedMs += Math.max(0L, now - pausedSince);
            pausedSince = -1L;
        }
    }

    private double pausedSeconds() {
        long open = pausedSince >= 0L ? Math.max(0L, SystemClock.elapsedRealtime() - pausedSince) : 0L;
        return (roundPausedMs + open) / 1000.0;
    }

    private String clockProblem() {
        double real = (SystemClock.elapsedRealtime() - roundRealStart) / 1000.0;
        double activeReal = Math.max(0.0, real - pausedSeconds());
        double uptime = (SystemClock.uptimeMillis() - roundUptimeStart) / 1000.0;
        double game = Math.max(0.0, clock - roundStartClock);
        if (uptime > real + 1.0 + real * 0.03) return "the device clocks disagree";
        if (roundActiveSeconds > real + 1.0 + real * 0.03) return "the device clocks disagree";
        if (game > roundActiveSeconds * 1.05 + 1.0) return "game time ran faster than real time";
        if (roundActiveSeconds > 5.0 && game < roundActiveSeconds * 0.55) return "the game ran too slowly for a fair round";
        if (activeReal > 5.0 && activeReal > game * 1.6 + 3.0) return "the game ran slower than real time";
        return null;
    }

    private String judgeRound(String assists, Leaderboard.Replay replay) {
        if (!Leaderboard.configured()) return "leaderboard not set up";
        checkSeals();
        String reason = null;
        boolean classic = roundFairMode == FAIR_CLASSIC;
        float secondsPerPoint = classic ? Leaderboard.CLASSIC_SECONDS_PER_POINT : Leaderboard.STANDARD_SECONDS_PER_POINT;
        double seconds = Math.max(0.0, clock - roundStartClock);
        String clocks = clockProblem();
        if (roundFairMode == FAIR_NONE || roundFairMode != currentFairMode) {
            reason = fairBlocker != null ? fairKeyName(fairBlocker) + " changed" : "settings changed during the round";
        } else if (!assists.isEmpty() || roundLivesUsed > 0 || roundGoldenPoints > 0) {
            reason = "assists were used";
        } else if (roundTampered) {
            reason = "game values were changed while playing";
        } else if (score != roundPipes) {
            reason = "the score did not match the pipes passed";
        } else if (score > Leaderboard.MAX_SCORE) {
            reason = "the score is above the leaderboard limit";
        } else if (seconds < score * (double) secondsPerPoint) {
            reason = "the score was reached faster than the game allows";
        } else if (roundFlaps < score) {
            reason = "too few flaps for the score";
        } else if (clocks != null) {
            reason = clocks;
        }
        if (reason != null) {
            if (roundTampered || clocks != null || seconds < score * (double) secondsPerPoint || score != roundPipes) {
                SettingsActivity.ActivityLog.add(getContext(), "BOARD", "Round of " + score + " rejected for the leaderboard: " + reason);
            }
            boardStatusText = !settingBoardAutoPost ? "Posting is off" : "Not posted: " + reason;
            if (challengeTwist > Challenges.ANY && roundFairMode == FAIR_NONE) boardStatusText = Challenges.TWIST_NAMES[challengeTwist] + " challenge round";
            return "not eligible for the leaderboard (" + reason + ")";
        }
        int whole = (int) Math.ceil(seconds);
        int paused = (int) Math.ceil(pausedSeconds());
        if (Leaderboard.offer(prefs, score, classic, whole, roundFlaps)) {
            SettingsActivity.ActivityLog.add(getContext(), "BOARD", "New fair best " + score + (classic ? " (Classic)" : ""));
        }
        boardStatusText = null;
        if (!settingBoardAutoPost) {
            boardStatusText = "Posting is off";
        } else if (Leaderboard.name(prefs).isEmpty() || Leaderboard.nameTaken(prefs)) {
            boardStatusText = "Choose a leaderboard name to post scores";
        } else if (score < BOARD_MIN_SCORE) {
            boardStatusText = "Not posted: score below " + BOARD_MIN_SCORE;
            return "below the leaderboard minimum of " + BOARD_MIN_SCORE;
        } else if (score > 0 && (score > Leaderboard.posted(prefs) || score > Leaderboard.weekPosted(prefs)
                || (replay != null && Leaderboard.wantsReplay(prefs, score)))) {
            final boolean allTime = score > Leaderboard.posted(prefs);
            final boolean newBest = allTime || score > Leaderboard.weekPosted(prefs);
            boardStatusText = newBest ? "Posting..." : "Sending for verification...";
            Leaderboard.submit(getContext(), score, classic, whole, roundFlaps, paused, replay, this::post, (status, error) -> {
                if (Leaderboard.VERIFYING.equals(status)) {
                    watchVerdict();
                    boardStatusText = newBest ? "Posted! Verifying your run..." : "Verifying your run...";
                    boardStaleMask = 0xF;
                    if (boardOpen) refreshBoard();
                    else if (settingBoardOpenOnBest && newBest) postDelayed(this::openBoardAfterBest, 900);
                } else if (Leaderboard.POSTED.equals(status)) {
                    boardStatusText = allTime ? "Posted! New all-time best" : "Posted! New weekly best";
                    boardStaleMask = 0xF;
                    if (boardOpen) refreshBoard();
                    else if (settingBoardOpenOnBest) postDelayed(this::openBoardAfterBest, 900);
                } else if (error != null) {
                    boardStatusText = "Not posted: " + error.substring(0, 1).toLowerCase(Locale.US) + error.substring(1);
                } else {
                    boardStatusText = null;
                }
            });
        }
        return classic ? "eligible for the leaderboard (Classic)" : "eligible for the leaderboard";
    }

    void setBoardHost(BoardHost host) {
        boardHost = host;
    }

    private boolean physicsPending() {
        return highScore == 0 && !prefs.getBoolean(KEY_PHYSICS_CHOSEN, false);
    }

    void askFirstName() {
        if (boardHost == null || nameOverlayOpen) return;
        if (!Leaderboard.configured()) {
            if (!filmMode && highScore == 0 && !prefs.getBoolean(KEY_PHYSICS_CHOSEN, false) && prefs.getInt(KEY_SETUP_STEP, 0) == 0) {
                prefs.edit().putInt(KEY_SETUP_STEP, SETUP_STYLE).apply();
            }
            if (!filmMode) boardHost.askSetup();
            return;
        }
        boolean taken = Leaderboard.nameTaken(prefs);
        if (!taken && (Leaderboard.asked(prefs) || !Leaderboard.name(prefs).isEmpty())) {
            if (!filmMode) boardHost.askSetup();
            return;
        }
        final boolean fresh = !taken && Leaderboard.name(prefs).isEmpty() && !prefs.getBoolean(KEY_PHYSICS_CHOSEN, false);
        boardHost.askName(taken && !Leaderboard.nameRefused(prefs) ? Leaderboard.name(prefs) : "", true, name -> {
            boardRefreshPending = true;
            if (fresh) prefs.edit().putInt(KEY_SETUP_STEP, SETUP_STYLE).apply();
            postDelayed(() -> {
                if (boardHost != null && !filmMode) boardHost.askSetup();
            }, 220);
        });
    }

    void physicsChosen(boolean classic) {
        if (gameState == GameState.HOME) resetGame();
        else loadSettings();
        SettingsActivity.ActivityLog.add(getContext(), "SETTINGS", classic ? "Chose Classic physics" : "Chose Default physics");
        invalidate();
    }

    Bitmap graphicsPreview(boolean lit) {
        try {
            int side = 288, floor = 246;
            Bitmap made = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            Canvas pen = new Canvas(made);
            Paint plain = new Paint(), shade = new Paint(Paint.ANTI_ALIAS_FLAG);
            float zoom = side / 288f * 288f / unscaledBgDay.getWidth();
            float high = unscaledBgDay.getHeight() * zoom;
            pen.drawBitmap(unscaledBgDay, null, new RectF(0f, floor - high * 0.785f, side, floor + high * 0.215f), plain);
            if (lit) {
                shade.setShader(new LinearGradient(0f, 0f, 0f, floor * 0.72f, 0xE01F7FD0, 0x003FA6E8, Shader.TileMode.CLAMP));
                pen.drawRect(0f, 0f, side, floor * 0.72f, shade);
                for (int i = 0; i < 9; i++) {
                    double turn = 1.75 + i * 0.21;
                    Path beam = new Path();
                    beam.moveTo(226f, 46f);
                    beam.lineTo(226f + (float) Math.cos(turn) * 330f, 46f + (float) Math.sin(turn) * 330f);
                    beam.lineTo(226f + (float) Math.cos(turn + 0.1) * 330f, 46f + (float) Math.sin(turn + 0.1) * 330f);
                    beam.close();
                    shade.setShader(new RadialGradient(226f, 46f, 260f, 0x40FFF3CC, 0x00FFF3CC, Shader.TileMode.CLAMP));
                    pen.drawPath(beam, shade);
                }
                shade.setShader(new RadialGradient(226f, 46f, 92f, new int[] {0xFFFFFBEA, 0xFFFFF6D8, 0x70FFF0C0, 0x00FFF0C0}, new float[] {0f, 0.21f, 0.25f, 1f}, Shader.TileMode.CLAMP));
                pen.drawRect(0f, 0f, side, side, shade);
                shade.setShader(null);
            }
            float left = 150f, wide = 62f;
            Bitmap art = pipeUpBitmap;
            Bitmap down = pipeDownBitmap;
            float tall = wide * art.getHeight() / art.getWidth();
            pen.drawBitmap(art, null, new RectF(left, 168f, left + wide, 168f + tall), plain);
            pen.drawBitmap(down, null, new RectF(left, 74f - tall, left + wide, 74f), plain);
            if (lit) {
                shade.setShader(new LinearGradient(left, 0f, left + wide, 0f, new int[] {0x66103000, 0x10FFFFFF, 0x5AFFFFFF, 0x00FFFFFF, 0x80103000}, new float[] {0f, 0.2f, 0.36f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                pen.drawRect(left + 3f, 0f, left + wide - 3f, 74f, shade);
                pen.drawRect(left + 3f, 168f, left + wide - 3f, floor, shade);
                shade.setShader(null);
            }
            float groundWide = side * 1.17f, groundTall = groundWide * groundBitmap.getHeight() / groundBitmap.getWidth();
            pen.drawBitmap(groundBitmap, null, new RectF(0f, floor, groundWide, floor + groundTall), plain);
            if (lit) {
                Path shadow = new Path();
                shadow.moveTo(left, floor);
                shadow.lineTo(left + wide, floor);
                shadow.lineTo(left + wide - 26f, side);
                shadow.lineTo(left - 30f, side);
                shadow.close();
                shade.setColor(0x66202408);
                pen.drawPath(shadow, shade);
                shade.setShader(new LinearGradient(0f, floor, 0f, side, 0x00201800, 0x70201800, Shader.TileMode.CLAMP));
                pen.drawRect(0f, floor, side, side, shade);
                shade.setShader(null);
            }
            Bitmap bird = unscaledAllBirdBitmaps[0][1];
            float birdWide = 62f, birdTall = birdWide * bird.getHeight() / bird.getWidth();
            pen.save();
            pen.rotate(-14f, 84f, 120f);
            pen.drawBitmap(bird, null, new RectF(84f - birdWide / 2f, 120f - birdTall / 2f, 84f + birdWide / 2f, 120f + birdTall / 2f), plain);
            pen.restore();
            if (lit) {
                shade.setColor(0x55202408);
                pen.drawOval(new RectF(48f, floor + 5f, 112f, floor + 13f), shade);
            }
            return made;
        } catch (OutOfMemoryError | RuntimeException e) {
            return null;
        }
    }

    void previewBlur(boolean blur) {
        settingMenuBlur = blur;
        if (!blur) for (SoftBack back : softBack) back.release();
        invalidate();
    }

    private void openBoardAfterBest() {
        if (gameState == GameState.PANEL_SLIDING && !boardOpen && !nameOverlayOpen) openBoard();
    }

    void setNameOverlay(boolean open) {
        nameOverlayOpen = open;
        if (!open) postDelayed(this::syncSizeAfterKeyboard, 450);
        boardPressed = null;
        boardDragArmed = false;
        boardDragging = false;
        invalidate();
    }

    private void syncSizeAfterKeyboard() {
        if (nameOverlayOpen || !isReady || getWidth() <= 0 || getHeight() <= 0) return;
        if (getWidth() == screenWidth && getHeight() == screenHeight) return;
        keyboardCut = 0f;
        screenWidth = getWidth();
        screenHeight = getHeight();
        applyLayout();
    }

    private static void settle(float[] spring, float target, float dt, float omega, float snap) {
        float offset = spring[0] - target;
        float carry = spring[1] + omega * offset;
        float decay = (float) Math.exp(-omega * dt);
        spring[0] = target + (offset + carry * dt) * decay;
        spring[1] = (carry - omega * (offset + carry * dt)) * decay;
        if (Math.abs(spring[0] - target) < snap && Math.abs(spring[1]) < snap * omega) {
            spring[0] = target;
            spring[1] = 0f;
        }
    }

    private void layoutBoard() {
        float usableWidth = screenWidth - safeInsetLeft - safeInsetRight;
        float playable = getPlayableHeight();
        float unit = coinUnit();
        boardWide = usableWidth > playable * 1.18f;
        boolean broad = !boardWide && usableWidth > playable * 0.68f;
        float width = Math.min(usableWidth - 8f * unit, (boardWide ? 430f : broad ? 336f : 240f) * unit);
        float height = Math.min(playable - 8f * unit, (boardWide ? 310f : 540f) * unit);
        float left = Math.round(safeInsetLeft + (usableWidth - width) / 2f);
        float top = Math.round(systemBarTop + (playable - height) / 2f);
        boardUnit = unit;
        boardPanel.set(left, top, left + width, top + height);
        float right = boardPanel.right, bottom = boardPanel.bottom;
        float edge = 9f * unit;
        float cardHeight = 43f * unit;
        float buttonsTop = bottom - 33f * unit;
        if (boardWide) {
            float split = left + Math.min(176f * unit, width * 0.42f);
            float podBottom = buttonsTop - 5f * unit - cardHeight - 4f * unit;
            float podTop = top + 40f * unit;
            boardPod.set(left + edge, Math.max(podTop, podBottom - 132f * unit), split - 3f * unit, podBottom);
            boardYou.set(left + edge, buttonsTop - 5f * unit - cardHeight, split - 3f * unit, buttonsTop - 5f * unit);
            boardButtons.set(left + edge, buttonsTop, split - 3f * unit, buttonsTop + 22f * unit);
            boardList.set(split + 3f * unit, top + 38f * unit, right - 6f * unit, bottom - 10f * unit);
        } else {
            float podHeight = Math.max(97f * unit, Math.min(130f * unit, height * 0.24f));
            float podTop = top + 67f * unit;
            boardPod.set(left + edge, podTop, right - edge, podTop + podHeight);
            boardYou.set(left + edge, buttonsTop - 5f * unit - cardHeight, right - edge, buttonsTop - 5f * unit);
            boardButtons.set(left + edge, buttonsTop, right - edge, buttonsTop + 22f * unit);
            boardList.set(left + 4f * unit, boardPod.bottom + 3f * unit, right - 4f * unit, boardYou.top - 4f * unit);
        }
        boardRowUnit = unit * (boardWide ? 1.08f : 1.12f);
        if (boardHost == null || !(nameOverlayOpen || boardHost.namePanelShowing())) return;
        float floor = systemBarTop + playable;
        float bottomNow = Math.min(floor, screenHeight - keyboardSpring[0]);
        float bottomTarget = Math.min(floor, screenHeight - Math.max(imeInset, keyboardCut));
        float panelUnit = PhysicsPanel.unitFor(usableWidth, playable, density, bigDisplay);
        float panelHeight = boardHost.namePanelHeight(panelUnit);
        float room = bottomTarget - systemBarTop - 8f * panelUnit;
        if (panelHeight > room && room > 0f && panelHeight > 0f) {
            panelUnit *= room / panelHeight;
            panelHeight = boardHost.namePanelHeight(panelUnit);
        }
        float panelLeft = safeInsetLeft + (usableWidth - NamePanel.WIDTH_UNITS * panelUnit) / 2f;
        float panelTop = systemBarTop + (bottomNow - systemBarTop - panelHeight) / 2f;
        panelTop = Math.max(systemBarTop, Math.min(panelTop, bottomNow - panelHeight - 4f * panelUnit));
        boardHost.placeNamePanel(Math.round(panelLeft), Math.round(panelTop), panelUnit);
    }

    private float coinUnit() {
        float width = screenWidth - safeInsetLeft - safeInsetRight;
        float height = getPlayableHeight();
        if (width > height * 1.18f) {
            boolean near = !bigDisplay && Math.min(width, height) / density < 600f;
            return Math.max(0.01f, Math.min(width / 430f, height / (bigDisplay || near ? 258f : 318f)));
        }
        if (width > height * 0.68f) return Math.max(0.01f, Math.min(width / 350f, height / 430f));
        return Math.max(0.01f, Math.min(width / 246f, height / 392f));
    }

    private float baseBoardUnit() {
        float usableWidth = screenWidth - safeInsetLeft - safeInsetRight;
        return Math.max(0.01f, Math.min(bigDisplay ? scale * 1.6f : scale * 1.12f, Math.min(usableWidth / 252f, getPlayableHeight() / (bigDisplay ? 376f : 360f))));
    }

    private void drawBackdrop(Canvas canvas, float amount) {
        if (boardPaint == null) boardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int alpha = Math.round(Color.alpha(blurShown > 0f ? BLUR_DIM : BOARD_DIM) * clamp01(amount));
        if (alpha <= 0) return;
        boardPaint.setColor((BOARD_DIM & 0x00FFFFFF) | (alpha << 24));
        canvas.drawRect(0, 0, screenWidth, screenHeight, boardPaint);
    }

    private void drawNameBackdrop(Canvas canvas) {
        drawBackdrop(canvas, dimSpring[0]);
        layoutBoard();
    }

    private boolean boardStatusPlace() {
        return boardStatusText != null && settingBoardShowStatus && gameState == GameState.PANEL_SLIDING && !playButtonRect.isEmpty();
    }

    private void animateBoardStatus(float step) {
        if (boardStatusText != boardStatusSeen) {
            boardStatusSeen = boardStatusText;
            boardStatusAge = boardStatusAlpha > 0f ? STATUS_FADE_IN_SEC : 0f;
        }
        if (!boardStatusPlace()) {
            boardStatusAlpha = 0f;
            return;
        }
        boardStatusAge += step;
        float rise = Math.min(1f, boardStatusAge / STATUS_FADE_IN_SEC);
        float fall = Math.max(0f, Math.min(1f, (boardStatusAge - STATUS_FADE_IN_SEC - STATUS_HOLD_SEC) / STATUS_FADE_OUT_SEC));
        rise = rise * rise * (3f - 2f * rise);
        fall = fall * fall * (3f - 2f * fall);
        boardStatusAlpha = rise * (1f - fall);
    }

    private void drawBoardStatus(Canvas canvas) {
        if (boardStatusPaint == null) {
            boardStatusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            Typeface face = null;
            try {
                face = ResourcesCompat.getFont(getContext(), R.font.flappy_font);
            } catch (RuntimeException ignored) {
            }
            boardStatusPaint.setTypeface(face != null ? face : Typeface.DEFAULT_BOLD);
            boardStatusPaint.setTextAlign(Paint.Align.CENTER);
            boardStatusPaint.setStyle(Paint.Style.FILL);
        }
        float alpha = Math.max(0f, Math.min(1f, boardStatusAlpha));
        float size = 7f * scale;
        float padX = 7f * scale;
        float usable = screenWidth - safeInsetLeft - safeInsetRight;
        float maxWidth = usable - 12f * scale - padX * 2f;
        boardStatusPaint.setTextSize(size);
        float width = boardStatusPaint.measureText(boardStatusText);
        if (width > maxWidth && maxWidth > 0f) {
            size *= maxWidth / width;
            boardStatusPaint.setTextSize(size);
            width = maxWidth;
        }
        float height = size * 2.1f;
        float x = safeInsetLeft + usable / 2f;
        float y = playButtonRect.bottom + 13f * scale + (1f - alpha) * 3f * scale;
        boardStatusPill.set(x - width / 2f - padX, y - height / 2f, x + width / 2f + padX, y + height / 2f);
        boardStatusPaint.setColor(STATUS_PILL);
        boardStatusPaint.setAlpha(Math.round(Color.alpha(STATUS_PILL) * alpha));
        pixelRound(canvas, boardStatusPill, height / 2f, boardStatusPaint);
        boardStatusPaint.setColor(Color.WHITE);
        boardStatusPaint.setAlpha(Math.round(255f * alpha));
        canvas.drawText(boardStatusText, x, y + size * 0.37f, boardStatusPaint);
    }

    boolean closeBoardIfOpen() {
        if (coinOpen) {
            closeCoins();
            return true;
        }
        if (!boardOpen) return false;
        if (boardCard != null) closeBoardCard();
        else closeBoard();
        return true;
    }

    private void resetBoardScroll() {
        boardScroll = 0f;
        boardFling = 0f;
        boardScrollTarget = Float.NaN;
        boardDragArmed = false;
        boardDragging = false;
    }

    private void openBoard() {
        resetBoardScroll();
        boardOffline = false;
        boardRetrySec = 0f;
        boardVerifyPoll = 0f;
        boardTab = settingBoardTab;
        boardSwitchAge = BOARD_SWITCH_SEC;
        boardPillFrom = -1f;
        boardShowAll = Boolean.TRUE.equals(prefs.getAll().get(BOARD_SHOW_ALL_KEY));
        boardOpen = true;
        boardClosing = false;
        boardAnim = 0f;
        medalAge = 0f;
        boardPressed = null;
        boardFocus = null;
        boardViewAge = 0f;
        boardGreeted = false;
        boardSwitchDir = 0;
        boardCard = null;
        boardCursor = -1;
        if (boardHost != null) boardHost.boardVisible(true);
        showBoardView(false);
    }

    private int boardView() {
        return boardTab + (boardShowAll ? 0 : 2);
    }

    private void syncBoardLoading() {
        boardLoading = (boardLoadingMask & (1 << boardView())) != 0;
    }

    private void showBoardView(boolean force) {
        int view = boardView();
        String who = Leaderboard.uid(prefs);
        if (boardSizeLoaded != settingBoardSize || !who.equals(boardUidLoaded)) {
            boardSizeLoaded = settingBoardSize;
            boardUidLoaded = who;
            boardStaleMask = 0xF;
        }
        boolean stale = (boardStaleMask & (1 << view)) != 0;
        seedBoardView(view);
        syncBoardLoading();
        long now = SystemClock.uptimeMillis();
        boolean waited = awaitingVerdict() && now - boardData.loadedAt[view] >= BOARD_VERIFY_FRESH_MS;
        if (force || stale || waited || !boardData.fresh(view, now)) {
            loadBoardView(view);
        } else if (!boardLoading) {
            boardNote = boardHint();
        }
    }

    private void closeBoard() {
        if (!boardOpen || boardClosing) return;
        boardClosing = true;
        boardPressed = null;
        boardCard = null;
    }

    private void openBoardCard(Leaderboard.Entry entry, int place) {
        if (entry == null) return;
        boardCard = entry;
        boardCardPlace = place;
        boardCardAge = 0f;
        boardCardClosing = false;
        long gone = Math.max(0L, Leaderboard.now() - entry.time);
        long hours = gone / 3600000L, days = hours / 24L;
        boardCardLines[0] = entry.time <= 0L ? "Time unknown" : hours < 1L ? "Just now" : hours == 1L ? "1 hour ago" : hours < 24L ? hours + " hours ago"
                : days == 1L ? "Yesterday" : days < 60L ? days + " days ago" : days / 30L + " months ago";
        boardCardLines[1] = entry.classic ? "Classic physics" : "Default physics";
        boardCardLines[2] = entry.tv ? "On a TV, " + entry.versionLabel().toLowerCase(Locale.US) : "Game " + entry.versionLabel().toLowerCase(Locale.US);
        boardCardLines[3] = entry.verified ? "Verified" : "Not verified yet";
        feel(Feel.PRESS);
        playSound(soundSwooshing);
    }

    private void closeBoardCard() {
        if (boardCard == null || boardCardClosing) return;
        boardCardClosing = true;
        boardCardAge = 0f;
        feel(Feel.BUTTON);
    }

    private void finishClosingBoard() {
        int view = boardView();
        BoardMotion motion = boardMotions[view];
        if (motion != null && motion.age > 0f) settleBoardMotion(view);
        else if (motion == null) rememberBoardView(view);
        saveBoardMemory();
        boardOpen = false;
        boardClosing = false;
        boardAnim = 0f;
        if (boardHost != null) boardHost.boardVisible(false);
    }

    private void animateBoard(float deltaTime) {
        float step = Math.min(0.1f, Math.max(0f, deltaTime));
        if (boardOpen) {
            boardShine = (boardShine + step) % 600f;
            medalAge = Math.min(9f, medalAge + step);
        }
        float glide = Math.min(step, 1f / 30f);
        animateBoardStatus(glide);
        settle(keyboardSpring, Math.max(imeInset, keyboardCut), glide, 18f, 0.5f);
        settle(nameSpring, nameOverlayOpen && boardOpen ? 1f : 0f, glide, 17f, 0.002f);
        settle(hideSpring, nameOverlayOpen && boardOpen ? 1f : 0f, glide, 20f, 0.004f);
        settle(dimSpring, nameOverlayOpen ? 1f : 0f, glide, 20f, 0.004f);
        if (boardOpen && boardOffline && !boardLoading && !boardClosing && !nameOverlayOpen) {
            boardRetrySec += step;
            if (boardRetrySec >= BOARD_RETRY_SEC) refreshBoard();
        } else if (boardOpen && !boardLoading && !boardClosing && !nameOverlayOpen && awaitingVerdict()) {
            boardVerifyPoll += step;
            if (boardVerifyPoll >= BOARD_VERIFY_POLL_SEC) {
                boardVerifyPoll = 0f;
                refreshBoard();
            }
        }
        if (boardRefreshPending && !nameOverlayOpen && nameSpring[0] < 0.02f) {
            boardRefreshPending = false;
            boardStaleMask = 0xF;
            if (boardOpen) refreshBoard();
        }
        if (boardSwitchAge < BOARD_SWITCH_SEC) boardSwitchAge += step;
        if (boardOpen || nameOverlayOpen || dimSpring[0] > 0f) layoutBoard();
        if (!boardOpen) return;
        if (boardAnim > 0.4f && !boardClosing) boardViewAge = Math.min(99f, boardViewAge + step);
        if (boardCard != null) {
            boardCardAge += step;
            if (boardCardClosing && boardCardAge >= BOARD_CARD_SEC * 0.7f) boardCard = null;
        }
        if (boardCursor >= 0) {
            float pull = 1f - (float) Math.exp(-step * 24f);
            boardCursorAt += (boardCursor - boardCursorAt) * pull;
        }
        if (!boardDragging) {
            float out = boardScroll < 0f ? -boardScroll : boardScroll > boardScrollMax ? boardScrollMax - boardScroll : 0f;
            if (!Float.isNaN(boardScrollTarget)) {
                float to = Math.max(0f, Math.min(boardScrollMax, boardScrollTarget));
                boardScroll += (to - boardScroll) * (1f - (float) Math.exp(-step * 12f));
                if (Math.abs(to - boardScroll) < 0.5f) {
                    boardScroll = to;
                    boardScrollTarget = Float.NaN;
                }
            } else if (out != 0f) {
                boardFling *= (float) Math.exp(-step * 24f);
                boardScroll += boardFling * step;
                out = boardScroll < 0f ? -boardScroll : boardScroll > boardScrollMax ? boardScrollMax - boardScroll : 0f;
                boardScroll += out * (1f - (float) Math.exp(-step * 14f));
                if (Math.abs(out) < 0.6f) {
                    boardScroll = Math.max(0f, Math.min(boardScrollMax, boardScroll + out));
                    boardFling = 0f;
                }
            } else if (boardFling != 0f) {
                float fade = (float) Math.exp(-step * Flick.DRAG);
                boardScroll += boardFling * (1f - fade) / Flick.DRAG;
                boardFling *= fade;
                if (Math.abs(boardFling) < 6f * boardUnit) boardFling = 0f;
            }
        }
        animateBoardMotion(step);
        if (boardClosing) {
            boardAnim -= step / BOARD_CLOSE_SEC;
            if (boardAnim <= 0f) finishClosingBoard();
        } else if (boardAnim < 1f) {
            boardAnim = Math.min(1f, boardAnim + step / BOARD_OPEN_SEC);
        }
    }

    private static File boardMemoryFile(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        return new File(app.getFilesDir(), BOARD_MEMORY_FILE);
    }

    private void preloadBoardMemory() {
        synchronized (BOARD_MEMORY_LOCK) {
            if (boardMemory != null) return;
        }
        final File file;
        try {
            file = boardMemoryFile(getContext());
        } catch (RuntimeException e) {
            return;
        }
        filmSaver().execute(() -> {
            BoardMemory loaded = BoardMemory.read(file);
            synchronized (BOARD_MEMORY_LOCK) {
                if (boardMemory == null) boardMemory = loaded;
            }
        });
    }

    private BoardMemory boardMemory() {
        BoardMemory memory;
        synchronized (BOARD_MEMORY_LOCK) {
            if (boardMemory == null) {
                BoardMemory loaded;
                try {
                    loaded = BoardMemory.read(boardMemoryFile(getContext()));
                } catch (RuntimeException e) {
                    loaded = new BoardMemory();
                }
                boardMemory = loaded;
            }
            memory = boardMemory;
        }
        String url = String.valueOf(Leaderboard.DATABASE_URL);
        String uid = Leaderboard.uid(prefs);
        int week = Leaderboard.week(Leaderboard.now());
        if (!url.equals(memory.url)) {
            for (int view = 0; view < 4; view++) memory.forget(view);
            memory.url = url;
            memory.uid = uid;
            memory.week = week;
            boardMemoryDirty = true;
        }
        if (!uid.equals(memory.uid)) {
            for (int view = 0; view < 4; view++) {
                memory.mine[view] = null;
                memory.rank[view] = 0;
            }
            memory.uid = uid;
            boardMemoryDirty = true;
        }
        if (week != memory.week) {
            memory.forget(Leaderboard.VIEW_WEEKLY);
            memory.forget(Leaderboard.VIEW_VERIFIED_WEEKLY);
            memory.week = week;
            boardMemoryDirty = true;
        }
        return memory;
    }

    private void saveBoardMemory() {
        if (!boardMemoryDirty || filmMode) return;
        boardMemoryDirty = false;
        final byte[] bytes;
        final File file;
        try {
            bytes = boardMemory().bytes();
            file = boardMemoryFile(getContext());
        } catch (IOException | RuntimeException e) {
            return;
        }
        filmSaver().execute(() -> BoardMemory.write(file, bytes));
    }

    private static List<Leaderboard.Entry> boardList(Leaderboard.Board board, int view) {
        switch (view) {
            case Leaderboard.VIEW_ALL_TIME: return board.allTime;
            case Leaderboard.VIEW_WEEKLY: return board.weekly;
            case Leaderboard.VIEW_VERIFIED_ALL_TIME: return board.verifiedAllTime;
            default: return board.verifiedWeekly;
        }
    }

    private static Leaderboard.Entry boardMineOf(Leaderboard.Board board, int view) {
        switch (view) {
            case Leaderboard.VIEW_ALL_TIME: return board.mineAllTime;
            case Leaderboard.VIEW_WEEKLY: return board.mineWeekly;
            case Leaderboard.VIEW_VERIFIED_ALL_TIME: return board.mineVerifiedAllTime;
            default: return board.mineVerifiedWeekly;
        }
    }

    private static int boardRankOf(Leaderboard.Board board, int view) {
        switch (view) {
            case Leaderboard.VIEW_ALL_TIME: return board.rankAllTime;
            case Leaderboard.VIEW_WEEKLY: return board.rankWeekly;
            case Leaderboard.VIEW_VERIFIED_ALL_TIME: return board.rankVerifiedAllTime;
            default: return board.rankVerifiedWeekly;
        }
    }

    private void seedBoardView(int view) {
        if (boardData.loaded[view] || !boardList(boardData, view).isEmpty()) return;
        BoardMemory memory = boardMemory();
        List<Leaderboard.Entry> list = memory.list(view);
        if (list == null || list.isEmpty()) return;
        int limit = settingBoardSize;
        if (limit > 0 && list.size() > limit) {
            list = new ArrayList<>(list.subList(0, limit));
            memory.lists[view] = list;
        }
        Leaderboard.Entry mine = memory.mine[view];
        int rank = memory.rank[view];
        switch (view) {
            case Leaderboard.VIEW_ALL_TIME:
                boardData.allTime = list;
                boardData.mineAllTime = mine;
                boardData.rankAllTime = rank;
                break;
            case Leaderboard.VIEW_WEEKLY:
                boardData.weekly = list;
                boardData.mineWeekly = mine;
                boardData.rankWeekly = rank;
                break;
            case Leaderboard.VIEW_VERIFIED_ALL_TIME:
                boardData.verifiedAllTime = list;
                boardData.mineVerifiedAllTime = mine;
                boardData.rankVerifiedAllTime = rank;
                break;
            default:
                boardData.verifiedWeekly = list;
                boardData.mineVerifiedWeekly = mine;
                boardData.rankVerifiedWeekly = rank;
                break;
        }
        boardDataVersion++;
    }

    private void planBoardMotion(Leaderboard.Board board, int view) {
        List<Leaderboard.Entry> fresh = boardList(board, view);
        BoardMemory memory = boardMemory();
        BoardMotion old = boardMotions[view];
        if (old != null && old.age > 0f && old.list == boardList(boardData, view)) settleBoardMotion(view);
        boolean shownEmpty = boardList(boardData, view).isEmpty();
        boolean entrance = boardOpen && !boardClosing && view == boardView() && shownEmpty && !boardData.loaded[view];
        if (entrance) {
            boardViewAge = 0f;
            medalAge = 0f;
            boardSwitchDir = 0;
            boardMotions[view] = null;
            return;
        }
        BoardMotion motion = BoardMotion.plan(memory.list(view), memory.mine[view], memory.rank[view], fresh, boardMineOf(board, view),
                        boardRankOf(board, view), false, Leaderboard.uid(prefs));
        boardMotions[view] = motion;
    }

    private void settleBoardMotion(int view) {
        BoardMotion motion = boardMotions[view];
        boardMotions[view] = null;
        if (motion == null || motion.list != boardList(boardData, view)) return;
        rememberBoardView(view);
    }

    private void rememberBoardView(int view) {
        if (!boardData.loaded[view]) return;
        List<Leaderboard.Entry> list = boardList(boardData, view);
        Leaderboard.Entry mine = boardMineOf(boardData, view);
        int rank = boardRankOf(boardData, view);
        BoardMemory known = boardMemory;
        if (known != null && known.list(view) == list && known.mine[view] == mine && known.rank[view] == rank) return;
        BoardMemory memory = boardMemory();
        if (memory.list(view) == list && memory.mine[view] == mine && memory.rank[view] == rank) return;
        memory.lists[view] = list;
        memory.mine[view] = mine;
        memory.rank[view] = rank;
        boardMemoryDirty = true;
    }

    private BoardMotion currentBoardMotion() {
        int view = boardView();
        BoardMotion motion = boardMotions[view];
        if (motion != null && motion.list != boardList(boardData, view)) {
            boardMotions[view] = null;
            return null;
        }
        return motion;
    }

    private void animateBoardMotion(float step) {
        if (!boardOpen) return;
        int view = boardView();
        BoardMotion motion = currentBoardMotion();
        if (motion == null) {
            if (!boardClosing && boardData.loaded[view] && boardMemory != null) rememberBoardView(view);
            return;
        }
        if (boardClosing || boardAnim < BOARD_MOTION_START || boardViewAge < BOARD_SETTLE_SEC) return;
        float before = motion.age;
        motion.age += step;
        if (!motion.entrance) feelBoardMotion(motion, before);
        if (motion.age >= motion.length) settleBoardMotion(view);
    }

    private void feelBoardMotion(BoardMotion motion, float before) {
        if (motion.age <= 0f) return;
        if (!motion.rose && before <= 0f) {
            motion.rose = true;
            if (motion.ownClimbed) boardHaptic(HAPTIC_RISE, 1f);
        }
        long sum = motion.tickSum();
        if (motion.tickSum == Long.MIN_VALUE) motion.tickSum = sum;
        long now = SystemClock.uptimeMillis();
        if (sum != motion.tickSum && now - boardTickAt >= BOARD_TICK_MS) {
            motion.tickSum = sum;
            boardTickAt = now;
            boardHaptic(HAPTIC_TICK, motion.progress());
            motion.felt = true;
        }
        if (!motion.landed && motion.settledAll()) {
            motion.landed = true;
            if (motion.felt || motion.exciting()) {
                boardTickAt = now;
                boardHaptic(HAPTIC_LAND, 1f);
            }
        }
    }

    private void boardHaptic(int kind, float strength) {
        if (!settingHapticFeedbackEnabled || filmMode || (feel != null && !feel.allows(Feel.TICK))) return;
        if (boardHapticMode < 0) boardHapticMode = pickBoardHaptics();
        if (boardHapticMode == 2 || (boardHapticMode == 1 && kind != HAPTIC_TICK)) {
            try {
                int level = Math.max(0, Math.min(3, (int) (strength * 4f)));
                vibrator.vibrate(boardEffect(kind, level));
                return;
            } catch (RuntimeException e) {
                boardHapticMode = 0;
            }
        }
        int feedback;
        if (kind == HAPTIC_TICK) {
            feedback = HapticFeedbackConstants.CLOCK_TICK;
        } else if (kind == HAPTIC_LAND && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            feedback = HapticFeedbackConstants.CONFIRM;
        } else {
            feedback = HapticFeedbackConstants.VIRTUAL_KEY;
        }
        performHapticFeedback(feedback);
    }

    private int pickBoardHaptics() {
        if (vibrator == null) return 0;
        try {
            if (!vibrator.hasVibrator()) return 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK, VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    boardHapticRise = vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE);
                    return 2;
                }
            }
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ? 1 : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private VibrationEffect boardEffect(int kind, int level) {
        if (boardHapticEffects == null) boardHapticEffects = new VibrationEffect[6];
        int slot = kind == HAPTIC_TICK ? level : 3 + kind;
        VibrationEffect effect = boardHapticEffects[slot];
        if (effect == null) {
            effect = boardHapticMode == 2 ? composedBoardEffect(kind, level, boardHapticRise) : predefinedBoardEffect(kind);
            boardHapticEffects[slot] = effect;
        }
        return effect;
    }

    private static VibrationEffect composedBoardEffect(int kind, int level, boolean rise) {
        if (kind == HAPTIC_TICK) {
            return VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.38f + 0.16f * level)
                    .compose();
        }
        if (kind == HAPTIC_LAND) {
            return VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f)
                    .compose();
        }
        if (rise) {
            return VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.6f)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f, 25)
                    .compose();
        }
        return VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.6f)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f, 70)
                .compose();
    }

    private static VibrationEffect predefinedBoardEffect(int kind) {
        if (kind == HAPTIC_TICK) return VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK);
        if (kind == HAPTIC_LAND) return VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK);
        return VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK);
    }

    private void watchVerdict() {
        boardVerifyArmed = true;
        boardVerifySince = Leaderboard.now() - 5000L;
        boardVerifyUntil = SystemClock.uptimeMillis() + BOARD_VERIFY_WATCH_MS;
        boardVerifyPoll = 0f;
    }

    private boolean awaitingVerdict() {
        return boardVerifyUntil != 0L && SystemClock.uptimeMillis() < boardVerifyUntil;
    }

    private void followVerdict(Leaderboard.Board board) {
        if (!board.verdictKnown) return;
        boolean judged = !boardData.verifying && boardData.verdictTime >= boardVerifySince;
        if (boardVerifyUntil != 0L && judged) {
            boardVerifyUntil = 0L;
        } else if (boardData.verifying && boardVerifyUntil == 0L && !boardVerifyArmed) {
            watchVerdict();
        }
    }

    private String boardHint() {
        if (Leaderboard.nameRefused(prefs)) return "Your name isn't allowed. Tap NAME to choose another";
        if (Leaderboard.nameTaken(prefs)) return "Your name is taken. Tap NAME to choose another";
        if (Leaderboard.name(prefs).isEmpty()) return "Tap NAME to choose a name";
        if (!settingBoardAutoPost) return "Posting is off in Settings > Leaderboard";
        if (boardData.verifying && !boardShowAll) return "Verifying your latest run...";
        long sinceVerdict = Leaderboard.now() - boardData.verdictTime;
        if (!boardShowAll && boardData.verdictTime > 0 && sinceVerdict > -600000L && sinceVerdict < 86400000L && boardData.verdictScore > 0) {
            if (boardData.verdictOk) return "Your " + boardData.verdictScore + " was verified!";
            if (!boardData.verdictWhy.isEmpty()) return "Your " + boardData.verdictScore + " was not verified: " + boardData.verdictWhy;
        }
        if (currentFairMode == FAIR_NONE) return "Not posting: " + fairKeyName(fairBlocker) + " changed";
        List<Leaderboard.Entry> entries = boardEntries();
        if (entries.isEmpty()) return boardShowAll ? "No scores yet. Be the first!" : "No verified scores yet";
        if (boardTab == 1) {
            long left = Math.max(0L, boardData.weekEnds - Leaderboard.now());
            long hours = left / 3600000L;
            return hours >= 24 ? "Resets in " + hours / 24 + "d " + hours % 24 + "h" : "Resets in " + Math.max(1L, hours) + "h";
        }
        return currentFairMode == FAIR_CLASSIC ? "Your scores post as Classic" : "";
    }

    private List<Leaderboard.Entry> boardEntries() {
        if (boardTab == 0) return boardShowAll ? boardData.allTime : boardData.verifiedAllTime;
        return boardShowAll ? boardData.weekly : boardData.verifiedWeekly;
    }

    private Leaderboard.Entry boardMine() {
        if (boardTab == 0) return boardShowAll ? boardData.mineAllTime : boardData.mineVerifiedAllTime;
        return boardShowAll ? boardData.mineWeekly : boardData.mineVerifiedWeekly;
    }

    private int boardRank() {
        if (boardTab == 0) return boardShowAll ? boardData.rankAllTime : boardData.rankVerifiedAllTime;
        return boardShowAll ? boardData.rankWeekly : boardData.rankVerifiedWeekly;
    }

    private void refreshBoard() {
        loadBoardView(boardView());
    }

    private void loadBoardView(final int view) {
        if (!Leaderboard.configured()) {
            boardLoading = false;
            boardNote = "The leaderboard is not set up in this build";
            return;
        }
        final int bit = 1 << view;
        if ((boardLoadingMask & bit) != 0) return;
        boardLoadingMask |= bit;
        syncBoardLoading();
        if (view == boardView()) boardNote = boardOffline ? BOARD_OFFLINE_NOTE : boardEntries().isEmpty() ? "Loading..." : "Updating...";
        Leaderboard.fetch(getContext(), settingBoardSize, view, this::post, (board, error) -> {
            boardLoadingMask &= ~bit;
            boolean current = view == boardView();
            if (board != null) {
                boardOffline = false;
                board.loadedAt[view] = SystemClock.uptimeMillis();
                planBoardMotion(board, view);
                boardData.absorb(board, view);
                boardStaleMask &= ~bit;
                boardDataVersion++;
                followVerdict(board);
            } else if (current) {
                boardOffline = error == null || Leaderboard.NO_CONNECTION.equals(error);
            }
            syncBoardLoading();
            if (current) boardRetrySec = 0f;
            if (!boardLoading) {
                if (board == null && current) boardNote = boardOffline ? BOARD_OFFLINE_NOTE : error;
                else if (current || boardData.loaded[boardView()]) boardNote = boardHint();
            }
        });
    }

    private void askBoardName() {
        if (boardHost == null || !Leaderboard.configured()) return;
        boardHost.askName(Leaderboard.name(prefs), false, name -> boardRefreshPending = true);
    }

    private boolean onBoardTouch(int action, int x, int y, long time) {
        boolean ready = !boardClosing && boardAnim >= 1f && !nameOverlayOpen && nameSpring[0] < 0.02f;
        if (boardCard != null) {
            if (action == MotionEvent.ACTION_DOWN && ready) closeBoardCard();
            boardPressed = null;
            boardDragArmed = false;
            boardDragging = false;
            return true;
        }
        if (action == MotionEvent.ACTION_DOWN) {
            boardFocus = null;
            boardCursor = -1;
            menuKeys = false;
            boardPressed = !ready ? null : boardCloseRect.contains(x, y) ? boardCloseRect : boardJoinRect.contains(x, y) ? boardJoinRect
                    : boardTabAllRect.contains(x, y) ? boardTabAllRect : boardTabWeekRect.contains(x, y) ? boardTabWeekRect
                    : boardToggleRect.contains(x, y) ? boardToggleRect : boardYouRect.contains(x, y) ? boardYouRect : null;
            boardPressOutside = ready && !boardPanel.contains(x, y);
            boardDragArmed = ready && boardPressed == null && boardRowsRect.contains(x, y);
            boardDragging = false;
            boardCaught = boardDragArmed && Math.abs(boardFling) > 40f * boardUnit;
            boardDragStartX = x;
            boardDragStartY = y;
            boardDragLastY = y;
            boardFlick.clear();
            boardFlick.add(y, time);
            if (boardPressed != null) feel(Feel.PRESS);
            if (boardDragArmed) {
                boardFling = 0f;
                boardScrollTarget = Float.NaN;
            }
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (boardDragArmed) {
                float slop = Math.min(5f * boardUnit, 10f * density);
                if (!boardDragging && boardScrollMax > 0f && Math.abs(y - boardDragStartY) > slop && Math.abs(y - boardDragStartY) >= Math.abs(x - boardDragStartX) * 0.6f) {
                    boardDragging = true;
                    boardDragLastY = boardDragStartY + Math.signum(y - boardDragStartY) * slop;
                }
                if (boardDragging) {
                    float moved = boardDragLastY - y;
                    float past = boardScroll < 0f ? -boardScroll : boardScroll > boardScrollMax ? boardScroll - boardScrollMax : 0f;
                    boolean away = boardScroll < 0f && moved < 0f || boardScroll > boardScrollMax && moved > 0f;
                    boardScroll += away ? moved * 0.5f * Math.max(0f, 1f - past / (60f * boardUnit)) : moved;
                    boardDragLastY = y;
                    boardFlick.add(y, time);
                }
            }
        } else if (action == MotionEvent.ACTION_UP) {
            Rect pressed = boardPressed;
            boolean dragged = boardDragging, caught = boardCaught, armed = boardDragArmed;
            boardPressed = null;
            boardDragArmed = false;
            boardDragging = false;
            boardCaught = false;
            if (dragged) {
                boardFling = boardFlick.speed(time, 45f * boardUnit, Math.min(1500f * boardUnit, boardRowsRect.height() * 5f));
                return true;
            }
            if (!ready || caught) return true;
            float across = x - boardDragStartX;
            if (pressed == null && Math.abs(across) > 50f * boardUnit && Math.abs(across) > Math.abs(y - boardDragStartY) * 2f
                    && boardPanel.contains(boardDragStartX, boardDragStartY) && Leaderboard.configured()) {
                int tab = across < 0f ? 0 : 1;
                if (tab != boardTab) {
                    playSound(soundSwooshing);
                    switchBoard(tab, boardShowAll);
                }
                return true;
            }
            if (Math.abs(across) > 12f * boardUnit || Math.abs(y - boardDragStartY) > 12f * boardUnit) return true;
            if (pressed != null) {
                if (pressed.contains(x, y)) boardAction(pressed);
            } else if (boardPressOutside && !boardPanel.contains(x, y)) {
                boardAction(boardCloseRect);
            } else {
                int index = armed ? boardIndexAt(y) : -1;
                for (int i = 0; i < boardPodSpots.length && index < 0; i++) if (boardPodSpots[i].contains(x, y)) index = i;
                List<Leaderboard.Entry> entries = boardEntries();
                if (index >= 0 && index < entries.size()) openBoardCard(entries.get(index), index + 1);
            }
        } else if (action == MotionEvent.ACTION_CANCEL) {
            boardPressed = null;
            boardDragArmed = false;
            boardDragging = false;
            boardCaught = false;
            boardFling = 0f;
        }
        return true;
    }

    private int boardIndexAt(int y) {
        if (boardRowStep <= 0f) return -1;
        return (int) Math.floor((y - boardRowsRect.top + boardScroll) / boardRowStep) + boardPodSpots.length;
    }

    private void scrollBoardToMine() {
        if (boardMineIndex < boardPodSpots.length) return;
        showBoardRow(boardMineIndex, true);
    }

    private void showBoardRow(int index, boolean centre) {
        if (index < boardPodSpots.length) {
            boardScrollTarget = 0f;
            boardFling = 0f;
            return;
        }
        float view = boardRowsRect.height();
        float rowTop = (index - boardPodSpots.length) * boardRowStep;
        float from = Float.isNaN(boardScrollTarget) ? boardScroll : boardScrollTarget;
        float to = centre ? rowTop - (view - boardRowStep) / 2f : rowTop < from ? rowTop : rowTop + boardRowStep > from + view ? rowTop + boardRowStep - view : from;
        boardFling = 0f;
        boardScrollTarget = Math.max(0f, Math.min(boardScrollMax, to));
    }

    boolean scrollBoard(float rows) {
        if (!boardOpen || boardClosing || boardScrollMax <= 0f) return false;
        boardFling = 0f;
        float from = Float.isNaN(boardScrollTarget) ? boardScroll : boardScrollTarget;
        boardScrollTarget = Math.max(0f, Math.min(boardScrollMax, from + rows * boardRowStep));
        return true;
    }

    private int faded(int color) {
        int alpha = Math.round(Color.alpha(color) * boardAlpha);
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    private void boardText(Canvas canvas, String text, float x, float y, float size, int color, Paint.Align align, float maxWidth) {
        boardTextPaint.setTextSize(size);
        boardTextPaint.setTextAlign(align);
        boardTextPaint.setColor(faded(color));
        if (maxWidth > 0f) {
            float width = boardTextPaint.measureText(text);
            if (width > maxWidth) boardTextPaint.setTextSize(size * maxWidth / width);
        }
        if (uiLit && size > 10.5f * boardShadowUnit() && Color.alpha(color) > 200) {
            boardTextPaint.setColor(faded(0x48201028));
            float down = Math.max(1f, size * 0.075f);
            canvas.drawText(text, x - down * 0.4f, y + down, boardTextPaint);
            boardTextPaint.setColor(faded(color));
        }
        canvas.drawText(text, x, y, boardTextPaint);
    }

    private float boardShadowUnit() {
        return Math.max(1f, baseBoardUnit());
    }

    private void boardButton(Canvas canvas, Rect rect, String label, float unit) {
        pixelKey(canvas, rect.left, rect.top, rect.right, rect.bottom, label, unit * 1.15f, boardPressed == rect, false, Color.WHITE, BOARD_ORANGE);
    }

    private static final int ROW_TONE = 0xFFFAF3CB, ROW_OWN_TONE = 0xFFFFEFC6, ROW_EDGE = 0xFFB9AC74, ROW_RANK = 0xFF8A7752;
    private static final int TILE_SKY = 0xFF8BD3DC, TILE_GRASS = 0xFF7CC142, TILE_SAND = 0xFFDED895;
    private static final int[] PARTY = {0xFFFFD23F, 0xFFFC7858, 0xFFFFFFFF, 0xFF63D2E0, 0xFFFFE38A};
    private Bitmap rowScrim, ownScrim, plateScrim;
    private boolean boardRowFlat;
    private float boardRowPress;
    private Paint scrimPaint;

    private static Bitmap scrim(int tone, float... stops) {
        int[] line = new int[96];
        for (int i = 0; i < line.length; i++) {
            float at = i / (float) (line.length - 1), show = stops[stops.length - 1];
            for (int k = 0; k + 3 < stops.length; k += 2) {
                if (at >= stops[k] && at <= stops[k + 2]) {
                    float t = (at - stops[k]) / Math.max(0.001f, stops[k + 2] - stops[k]);
                    show = stops[k + 1] + (stops[k + 3] - stops[k + 1]) * t * t * (3f - 2f * t);
                    break;
                }
            }
            line[i] = Math.round(255f * show) << 24 | (tone & 0xFFFFFF);
        }
        return Bitmap.createBitmap(line, line.length, 1, Bitmap.Config.ARGB_8888);
    }

    private void calm(Canvas canvas, Bitmap veil, float left, float top, float right, float bottom) {
        if (scrimPaint == null) {
            scrimPaint = new Paint();
            scrimPaint.setFilterBitmap(true);
        }
        scrimPaint.setAlpha(Math.round(255f * clamp01(boardAlpha)));
        boardShape.set(left, top, right, bottom);
        canvas.drawBitmap(veil, null, boardShape, scrimPaint);
    }

    private void rowArt(Canvas canvas, Shop.Item[] look, float left, float top, float right, float bottom, float unit, int seed, Bitmap veil) {
        if (look == null) return;
        boolean art = look[Shop.ROW] != null, motion = look[Shop.MOTION] != null;
        if (art) lookBackground(canvas, look[Shop.ROW], left, top, right, bottom, unit, seed);
        if (motion) {
            canvas.save();
            canvas.clipRect(left, top, right, bottom);
            lookMotion(canvas, look[Shop.MOTION], left, top, right, bottom, unit, seed);
            canvas.restore();
        }
        if (art || motion) calm(canvas, veil, left, top, right, bottom);
        lookGlow(canvas, look[Shop.GLOW], left, top, right, bottom, unit);
    }

    private void portrait(Canvas canvas, Leaderboard.Entry entry, Shop.Item[] look, float left, float top, float size, float unit) {
        float fine = Math.max(1f, Math.round(pixelOf(unit) * 0.5f));
        float right = Math.round(left + size), bottom = Math.round(top + size);
        left = Math.round(left);
        top = Math.round(top);
        slab(canvas, left, top, right, bottom, fine, BOARD_DARK);
        slab(canvas, left + fine, top + fine, right - fine, bottom - fine, fine, TILE_SKY);
        float land = Math.round(bottom - size * 0.24f);
        boardPaint.setColor(faded(TILE_GRASS));
        canvas.drawRect(left + fine, land, right - fine, land + fine, boardPaint);
        boardPaint.setColor(faded(TILE_SAND));
        canvas.drawRect(left + fine, land + fine, right - fine, bottom - 2f * fine, boardPaint);
        canvas.drawRect(left + 2f * fine, bottom - 2f * fine, right - 2f * fine, bottom - fine, boardPaint);
        polish(canvas, left + fine, top + fine, right - fine, bottom - fine, 0.5f);
        Shop.Item hat = look == null ? null : look[Shop.HAT];
        float pixel = Math.max(1f, Math.round(size * 0.82f / BirdArt.WIDE));
        plainBird = entry.uid == null ? 0 : (entry.uid.hashCode() & 0x7FFFFFFF) % unscaledAllBirdBitmaps.length;
        float bob = snap((float) Math.sin(boardShine * 3.4f + plainBird * 2f + top * 0.01f) * 0.45f * unit);
        drawStyledBird(canvas, look == null ? null : look[Shop.SKIN], hat, (left + right) / 2f, (top + bottom) / 2f - size * (hat == null ? 0.05f : -0.06f) + bob, pixel,
                (int) (boardShine * 8f + plainBird) % 3, 0f, 1f, boardShine);
        plainBird = -1;
    }

    private void boardRow(Canvas canvas, Leaderboard.Entry entry, String rank, float left, float width, float rowTop, float unit, boolean mine) {
        float rowHeight = BOARD_ROW_HEIGHT * unit;
        float cl = Math.round(left + 6f * unit), cr = Math.round(left + width - 9f * unit);
        float ct = Math.round(rowTop + unit), cb = Math.round(rowTop + rowHeight - unit);
        float px = pixelOf(unit), fine = Math.max(1f, Math.round(px * 0.5f)), middle = (ct + cb) / 2f;
        Shop.Item[] look = lookOf(entry);
        int seed = entry.uid == null ? 0 : entry.uid.hashCode();
        if (rowScrim == null) {
            rowScrim = scrim(ROW_TONE, 0f, 0.98f, 0.40f, 0.92f, 0.66f, 0.30f, 0.76f, 0.26f, 0.90f, 0.93f, 1f, 0.97f);
            ownScrim = scrim(ROW_OWN_TONE, 0f, 0.98f, 0.40f, 0.92f, 0.66f, 0.30f, 0.76f, 0.26f, 0.90f, 0.93f, 1f, 0.97f);
        }
        boolean warm = mine || boardRowFlat;
        if (boardRowLift > 0f) {
            boardPaint.setColor(faded(scaleAlpha(BOARD_LIFT_SHADOW, boardRowLift)));
            boardShape.set(cl, ct + 2.4f * unit * boardRowLift, cr, cb + 2.4f * unit * boardRowLift);
            pixelRound(canvas, boardShape, unit * 3f, boardPaint);
        }
        if (!boardRowFlat) {
            float edge = mine ? px : fine;
            lift(canvas, cl, ct, cr, cb, 3f * unit, 0.45f + 0.5f * boardRowLift);
            slab(canvas, cl, ct, cr, cb, fine, mine ? BOARD_ORANGE : ROW_EDGE);
            slab(canvas, cl + edge, ct + edge, cr - edge, cb - edge, fine, mixColor(mine ? ROW_OWN_TONE : ROW_TONE, BOARD_ORANGE, 0.16f * boardRowPress));
            rowArt(canvas, look, cl + edge, ct + edge, cr - edge, cb - edge, unit, seed, mine ? ownScrim : rowScrim);
            polish(canvas, cl + edge, ct + edge, cr - edge, cb - edge, 0.34f);
        } else {
            rowArt(canvas, look, cl, ct, cr, cb, unit, seed, ownScrim);
        }
        if (boardRowGlow > 0f) {
            boardPaint.setColor(faded(scaleAlpha(0x66FFD45C, boardRowGlow)));
            boardShape.set(cl, ct, cr, cb);
            pixelRound(canvas, boardShape, unit * 3f, boardPaint);
        }
        if (boardRowArrow != 0 && boardRowArrowAlpha > 0f) boardArrow(canvas, cl + 4.4f * unit, middle, unit, boardRowArrow, boardRowArrowAlpha);
        int medal = medalFor(rank);
        if (medal > 0) medal(canvas, medal, cl + 14.5f * unit, middle, unit);
        else boardText(canvas, rank, cl + 14.5f * unit, middle + 3.4f * unit, 9.6f * unit, warm ? BOARD_ORANGE : ROW_RANK, Paint.Align.CENTER, 21f * unit);
        float tile = 17f * unit, tileLeft = cl + 26f * unit;
        portrait(canvas, entry, look, tileLeft, middle - tile / 2f, tile, unit);

        String score = String.valueOf(entry.score);
        String shown = boardRowShown >= 0 && boardRowShown != entry.score ? String.valueOf(boardRowShown) : score;
        float scoreRight = cr - 6f * unit, scoreBase = middle + 4f * unit;
        boardTextPaint.setTextSize(11.5f * unit);
        float scoreWidth = boardTextPaint.measureText(score);
        int scoreColor = boardRowHot > 0f ? mixColor(BOARD_DARK, BOARD_ORANGE, boardRowHot) : BOARD_DARK;
        if (boardRowPop > 0f) {
            float grow = 1f + 0.3f * boardRowPop;
            canvas.save();
            canvas.scale(grow, grow, scoreRight - scoreWidth / 2f, middle);
            boardText(canvas, shown, scoreRight, scoreBase, 11.5f * unit, scoreColor, Paint.Align.RIGHT, 0f);
            canvas.restore();
        } else {
            boardText(canvas, shown, scoreRight, scoreBase, 11.5f * unit, scoreColor, Paint.Align.RIGHT, 0f);
        }
        float badgeRoom = 0f;
        if (entry.verified) {
            badgeRoom = 11f * unit;
            verifiedBadge(canvas, scoreRight - scoreWidth - 6.4f * unit, middle, unit * 0.82f);
        }
        float nameLeft = tileLeft + tile + 5f * unit;
        boolean tags = entry.classic || entry.tv;
        float baseline = middle + (tags ? -0.6f : 3.4f) * unit;
        if (look != null && look[Shop.BADGE] != null && look[Shop.BADGE].effect != 5) {
            drawBadge(canvas, look[Shop.BADGE].effect, nameLeft + 4.5f * unit, baseline - 3.4f * unit, unit * 0.86f);
            nameLeft += 11.5f * unit;
        }
        float nameRoom = scoreRight - scoreWidth - badgeRoom - 5f * unit - nameLeft;
        if (look != null && look[Shop.NAME] != null) {
            lookText(canvas, look[Shop.NAME], entry.name, nameLeft, baseline, 9.8f * unit, Paint.Align.LEFT, nameRoom, seed);
        } else if (medal == 1) {
            championName(canvas, entry.name, nameLeft, baseline, unit, nameRoom);
        } else {
            boardText(canvas, entry.name, nameLeft, baseline, 9.8f * unit, BOARD_DARK, Paint.Align.LEFT, nameRoom);
        }
        if (tags) {
            float at = tileLeft + tile + 5f * unit, tagTop = Math.round(middle + 2f * unit);
            if (entry.classic) {
                slab(canvas, at, tagTop, at + 26f * unit, tagTop + 7f * unit, fine, BOARD_ORANGE);
                boardText(canvas, "CLASSIC", at + 13f * unit, tagTop + 5.3f * unit, 5f * unit, Color.WHITE, Paint.Align.CENTER, 23f * unit);
                at += 28f * unit;
            }
            if (entry.tv) tvTag(canvas, at, tagTop, unit * 0.7f, seed);
        }
        if (boardRowGainAge >= 0f && boardRowGain > 0) {
            float t = boardRowGainAge;
            float fade = Math.min(1f, t / 0.12f) * (1f - Math.max(0f, (t - 0.55f) / 0.45f));
            float rise = 1f - (1f - t) * (1f - t);
            fade = Math.max(0f, Math.min(1f, fade));
            String gain = "+" + boardRowGain;
            float gainRight = scoreRight - scoreWidth - 4f * unit - badgeRoom;
            float gainBase = scoreBase - 1.5f * unit - 5f * unit * rise;
            boardTextPaint.setTextSize(7.5f * unit);
            float gainWidth = boardTextPaint.measureText(gain);
            boardPaint.setColor(faded(scaleAlpha(BOARD_PANEL_EDGE, fade * 0.92f)));
            boardShape.set(gainRight - gainWidth - 2.5f * unit, gainBase - 6.8f * unit, gainRight + 2.5f * unit, gainBase + 2f * unit);
            pixelRound(canvas, boardShape, 4.4f * unit, boardPaint);
            boardText(canvas, gain, gainRight, gainBase, 7.5f * unit, scaleAlpha(BOARD_GAIN, fade), Paint.Align.RIGHT, 0f);
        }
    }

    private float rowDelay(int row) {
        float seen = row - (float) Math.floor(boardScroll / Math.max(1f, boardRowStep));
        return (boardSwitchDir != 0 ? 0.02f : 0.14f) + Math.max(0f, seen) * 0.05f;
    }

    private void rowSheen(Canvas canvas, float left, float width, float top, float unit, int row) {
        float t = (boardViewAge - rowDelay(row) - 0.26f) / 0.5f;
        if (t <= 0f || t >= 1f) return;
        float cl = left + 6f * unit, cr = left + width - 9f * unit, ct = top + 2f * unit, cb = top + (BOARD_ROW_HEIGHT - 2f) * unit;
        float at = cl - 40f * unit + (cr - cl + 60f * unit) * t;
        canvas.save();
        canvas.clipRect(cl + unit, ct, cr - unit, cb);
        canvas.skew(-0.5f, 0f);
        boardPaint.setColor(faded(scaleAlpha(0x70FFFFFF, (float) Math.sin(Math.PI * t))));
        float lean = (ct + cb) / 2f * 0.5f;
        canvas.drawRect(at + lean, ct, at + lean + 14f * unit, cb, boardPaint);
        canvas.drawRect(at + lean + 18f * unit, ct, at + lean + 22f * unit, cb, boardPaint);
        canvas.restore();
    }

    private int countedUp(int score, float since, float length) {
        float t = clamp01(since / length);
        return Math.round(score * (1f - (1f - t) * (1f - t) * (1f - t)));
    }

    private void party(Canvas canvas, float x, float y, float age, float unit) {
        if (age <= 0f || age >= 1.5f) return;
        float px = pixelOf(unit);
        for (int i = 0; i < 34; i++) {
            float a = lookHash(i, 3), b = lookHash(i, 7), c = lookHash(i, 11);
            float angle = (float) Math.PI * (1.12f + 0.76f * a), speed = (60f + 110f * b) * unit;
            float slow = (1f - (float) Math.exp(-age * 2.4f)) / 2.4f;
            float at = x + (float) Math.cos(angle) * speed * slow * 1.5f + (float) Math.sin(age * 7f + i) * 2f * unit;
            float high = y + (float) Math.sin(angle) * speed * slow * 1.5f + 60f * unit * age * age;
            float tall = Math.max(1f, px * (0.4f + 1.0f * Math.abs((float) Math.cos(age * (7f + 5f * c) + i))));
            boardPaint.setColor(faded(scaleAlpha(PARTY[i % PARTY.length], (1.5f - age) / 0.5f)));
            canvas.drawRect(at - px, high - tall, at + px, high + tall, boardPaint);
        }
    }

    private void tvTag(Canvas canvas, float left, float top, float unit, int seed) {
        boardPaint.setColor(faded(BOARD_TV));
        boardShape.set(left, top, left + 25f * unit, top + 10f * unit);
        pixelRound(canvas, boardShape, unit * 2f, boardPaint);
        float bodyLeft = left + 2.5f * unit;
        float bodyTop = top + 3f * unit;
        float wobble = (float) Math.sin(coinTime * 3f + (seed & 7)) * 0.4f * unit;
        boardPaint.setColor(faded(Color.WHITE));
        canvas.save();
        canvas.rotate(-30f + wobble * 4f / unit, bodyLeft + 3.5f * unit, bodyTop);
        canvas.drawRect(bodyLeft + 3.1f * unit, top + 1f * unit, bodyLeft + 3.9f * unit, bodyTop, boardPaint);
        canvas.restore();
        canvas.save();
        canvas.rotate(30f - wobble * 4f / unit, bodyLeft + 3.5f * unit, bodyTop);
        canvas.drawRect(bodyLeft + 3.1f * unit, top + 1f * unit, bodyLeft + 3.9f * unit, bodyTop, boardPaint);
        canvas.restore();
        boardShape.set(bodyLeft, bodyTop, bodyLeft + 7f * unit, bodyTop + 5.5f * unit);
        pixelRound(canvas, boardShape, unit, boardPaint);
        boardPaint.setColor(faded(BOARD_TV_SCREEN));
        boardShape.set(bodyLeft + 0.9f * unit, bodyTop + 0.9f * unit, bodyLeft + 6.1f * unit, bodyTop + 4.6f * unit);
        canvas.drawRect(boardShape, boardPaint);
        float sweep = ((coinTime * 0.9f + (seed & 15) / 16f) % 1f + 1f) % 1f;
        boardPaint.setColor(faded(0x8CFFFFFF));
        float line = bodyTop + 0.9f * unit + sweep * 3.1f * unit;
        canvas.drawRect(bodyLeft + 0.9f * unit, line, bodyLeft + 6.1f * unit, line + 0.6f * unit, boardPaint);
        boardText(canvas, "TV", left + 17f * unit, top + 7.5f * unit, 6.5f * unit, Color.WHITE, Paint.Align.CENTER, 12f * unit);
    }

    private void boardArrow(Canvas canvas, float x, float y, float unit, int direction, float alpha) {
        int color = scaleAlpha(direction > 0 ? BOARD_GAIN : BOARD_DROP, alpha);
        boardPaint.setColor(faded(color));
        medalPath.reset();
        float half = 2.6f * unit;
        float tall = 2.4f * unit;
        float bob = (1f - alpha) * 1.5f * unit * direction;
        if (direction > 0) {
            medalPath.moveTo(x, y - tall + bob);
            medalPath.lineTo(x + half, y + tall * 0.6f + bob);
            medalPath.lineTo(x - half, y + tall * 0.6f + bob);
        } else {
            medalPath.moveTo(x, y + tall + bob);
            medalPath.lineTo(x + half, y - tall * 0.6f + bob);
            medalPath.lineTo(x - half, y - tall * 0.6f + bob);
        }
        medalPath.close();
        canvas.drawPath(medalPath, boardPaint);
    }

    private static int scaleAlpha(int color, float amount) {
        int alpha = Math.round(Color.alpha(color) * Math.max(0f, Math.min(1f, amount)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int mixColor(int from, int to, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * k);
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * k);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * k);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * k);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void plainBoardRow() {
        boardRowShown = -1;
        boardRowArrow = 0;
        boardRowGain = 0;
        boardRowGlow = 0f;
        boardRowPop = 0f;
        boardRowLift = 0f;
        boardRowArrowAlpha = 0f;
        boardRowHot = 0f;
        boardRowGainAge = -1f;
    }

    private void styleBoardRow(BoardMotion motion, int row) {
        boardRowShown = motion.scoreAt(row);
        boardRowGlow = motion.glow(row);
        boardRowPop = motion.pop(row);
        boardRowHot = motion.hot(row);
        boardRowGainAge = motion.gainAge(row);
        boardRowGain = motion.fromScore[row] >= 0 ? motion.list.get(row).score - motion.fromScore[row] : 0;
        boardRowArrow = motion.arrow(row);
        boardRowArrowAlpha = motion.arrowAlpha(boardRowArrow != 0);
        boardRowLift = motion.lift(row);
    }

    private void drawMovingRows(Canvas canvas, BoardMotion motion, List<Leaderboard.Entry> entries, float left, float width, float rowsTop,
            float rowsHeight, float unit) {
        float rowHeight = BOARD_ROW_HEIGHT * unit;
        int skip = boardPodSpots.length;
        int count = Math.min(entries.size(), motion.from.length);
        float savedAlpha = boardAlpha;
        for (int layer = 0; layer < 3; layer++) {
            for (int row = skip; row < count; row++) {
                if (motion.layer(row) != layer) continue;
                float at = motion.rowAt(row);
                float top = rowsTop + (at - skip) * rowHeight - boardScroll;
                if (top >= rowsTop + rowsHeight || top + rowHeight <= rowsTop) continue;
                float enter = motion.enter(row);
                if (enter <= 0f) continue;
                styleBoardRow(motion, row);
                String rank = placeLabel(motion.moving(row) ? Math.max(1, Math.round(at) + 1) : row + 1);
                boolean shifted = enter < 1f || boardRowLift > 0f;
                canvas.save();
                boardAlpha = savedAlpha * enter * enterBoardRow(canvas, row - skip, unit);
                if (shifted) {
                    if (enter < 1f) canvas.translate((1f - enter) * (motion.newcomer[row] ? 18f : 10f) * unit, 0f);
                    if (boardRowLift > 0f) {
                        float grow = 1f + 0.035f * boardRowLift;
                        canvas.scale(grow, grow, left + width / 2f, top + rowHeight / 2f);
                    }
                }
                if (boardAlpha > 0.004f) boardRow(canvas, entries.get(row), rank, left, width, top, unit, row == boardMineIndex);
                canvas.restore();
                boardAlpha = savedAlpha;
                plainBoardRow();
            }
        }
    }

    private float enterBoardRow(Canvas canvas, int row, float unit) {
        float t = clamp01((boardViewAge - rowDelay(row)) / 0.42f);
        if (t >= 1f) return 1f;
        float eased = backOut(t, 1.1f);
        if (boardSwitchDir != 0) canvas.translate((1f - eased) * 70f * unit * boardSwitchDir, 0f);
        else canvas.translate(0f, (1f - eased) * 26f * unit);
        return clamp01(t * 2.4f);
    }

    private void drawBoardSkeleton(Canvas canvas, float left, float width, float rowsTop, float rowsHeight, float unit) {
        float rowHeight = BOARD_ROW_HEIGHT * unit, px = Math.max(1f, Math.round(pixelOf(unit) * 0.5f));
        int rows = (int) Math.ceil(rowsHeight / rowHeight);
        float cl = left + 6f * unit, cr = left + width - 9f * unit;
        for (int row = 0; row < rows; row++) {
            float wave = 0.5f + 0.5f * (float) Math.sin(boardShine * 5.5f - row * 0.55f);
            float fade = 1f - row / (float) (rows + 2);
            float top = rowsTop + row * rowHeight + unit, bottom = rowsTop + (row + 1) * rowHeight - unit, middle = (top + bottom) / 2f;
            slab(canvas, cl, top, cr, bottom, px, scaleAlpha(ROW_TONE, (0.35f + 0.3f * wave) * fade));
            int color = scaleAlpha(BOARD_DARK, (0.07f + 0.08f * wave) * fade);
            slab(canvas, cl + 9f * unit, middle - 4f * unit, cl + 20f * unit, middle + 4f * unit, px, color);
            slab(canvas, cl + 26f * unit, middle - 8.5f * unit, cl + 43f * unit, middle + 8.5f * unit, px, color);
            float nameWidth = (52f + ((row * 37) % 5) * 10f) * unit;
            slab(canvas, cl + 48f * unit, middle - 3.5f * unit, cl + 48f * unit + nameWidth, middle + 3.5f * unit, px, color);
            float scoreWidth = (16f + ((row * 3) % 3) * 5f) * unit;
            slab(canvas, cr - 6f * unit - scoreWidth, middle - 4f * unit, cr - 6f * unit, middle + 4f * unit, px, color);
        }
    }

    private void drawBoardProgress(Canvas canvas, float left, float width, float rowsTop, float unit) {
        float trackLeft = left;
        float track = width;
        float top = rowsTop - 3.4f * unit;
        float bottom = top + 1.6f * unit;
        boardPaint.setColor(faded(scaleAlpha(BOARD_DARK, 0.12f)));
        boardShape.set(trackLeft, top, trackLeft + track, bottom);
        pixelRound(canvas, boardShape, unit, boardPaint);
        float cycle = (boardShine % 1.1f) / 1.1f;
        float head = cycle < 1f ? 1f - (1f - cycle) * (1f - cycle) : 1f;
        float tail = cycle * cycle;
        float from = trackLeft + track * tail;
        float to = trackLeft + track * head;
        if (to - from < 2f * unit) return;
        boardPaint.setColor(faded(BOARD_ORANGE));
        boardShape.set(from, top, to, bottom);
        pixelRound(canvas, boardShape, unit, boardPaint);
    }

    static int medalFor(String rank) {
        if (rank == null) return 0;
        String plain = rank.startsWith("#") ? rank.substring(1) : rank;
        return plain.equals("1") ? 1 : plain.equals("2") ? 2 : plain.equals("3") ? 3 : 0;
    }

    private void medal(Canvas canvas, int place, float x, float y, float unit) {
        float pixel = Math.max(1f, Math.min(Math.round(unit), (float) Math.floor(unit * 1.03f)));
        float delay = (place - 1) * MEDAL_STAGGER_SEC;
        float enter = Math.max(0f, Math.min(1f, (medalAge - delay) / MEDAL_DROP_SEC));
        if (enter <= 0f) return;
        float back = enter - 1f;
        float eased = 1f + 2.7f * back * back * back + 1.7f * back * back;
        float drop = -9f * unit * (1f - eased);
        float bob = Math.round((float) Math.sin(boardShine * 2.2f + place * 1.9f) * 0.9f) * pixel;
        float cy = Math.round(y + 0.3f * unit + drop + bob);
        float cx = Math.round(x);
        float discY = cy + 2.5f * pixel;
        if (place == 1) {
            float pulse = 0.5f - 0.5f * (float) Math.cos(boardShine * 2.0 * Math.PI / CHAMPION_PULSE_SEC);
            float reach = (7.5f + 1.5f * pulse) * pixel;
            boardPaint.setColor(faded(scaleAlpha(CHAMPION_GLOW, (0.12f + 0.14f * pulse) * enter)));
            canvas.drawCircle(cx, discY, reach, boardPaint);
            boardPaint.setColor(faded(scaleAlpha(CHAMPION_GLOW, (0.16f + 0.16f * pulse) * enter)));
            canvas.drawCircle(cx, discY, reach - 1.6f * pixel, boardPaint);
        }
        float t = ((boardShine - (place - 1) * 0.3f) % MEDAL_CYCLE_SEC + MEDAL_CYCLE_SEC) % MEDAL_CYCLE_SEC;
        float spin = t < MEDAL_SPIN_SEC ? t / MEDAL_SPIN_SEC : -1f;
        int frame = -1;
        float after = t - MEDAL_SPIN_SEC;
        if (after >= 0f && after < MEDAL_SHINE_SEC) frame = (int) (after / MEDAL_SHINE_SEC * Pixels.SHINE_FRAMES);
        int index = SP_MEDAL + place - 1;
        float wide = spin >= 0f ? Math.max(1f, Math.round(13f * Math.abs((float) Math.cos(spin * Math.PI)))) / 13f : 1f;
        canvas.save();
        if (wide < 1f) canvas.scale(wide, 1f, cx, cy);
        drawArt(canvas, Pixels.shadow(index), cx, cy + pixel, 17f * pixel, 0.8f * enter);
        drawArt(canvas, spin >= 0f ? Pixels.get(index) : Pixels.shine(index, frame), cx, cy, 17f * pixel, enter);
        canvas.restore();
        int sparks = place == 1 ? 3 : place == 2 ? 1 : 0;
        for (int k = 0; k < sparks; k++) {
            float run = boardShine * (0.55f + 0.12f * k) + k / 3f + place * 0.4f;
            int cycle = (int) run;
            float strength = (float) Math.sin((run - cycle) * Math.PI);
            float angle = lookHash(cycle * 7 + k, place) * 6.283f;
            float distance = (6.5f + 2.5f * lookHash(cycle * 5 + k, place + 9)) * pixel;
            float sx = cx + (float) Math.cos(angle) * distance;
            float sy = discY + (float) Math.sin(angle) * distance;
            drawSprite(canvas, SP_SPARK, Math.round(sx), Math.round(sy), 5f * pixel, Math.min(1f, strength * 1.4f) * enter);
        }
    }

    private void championName(Canvas canvas, String name, float x, float baseline, float unit, float room) {
        float pulse = 0.5f - 0.5f * (float) Math.cos(boardShine * 2.0 * Math.PI / CHAMPION_PULSE_SEC);
        boardTextPaint.setTextSize(10f * unit);
        float width = Math.max(unit, Math.min(room, boardTextPaint.measureText(name)));
        if (championShine == null) {
            championShine = new LinearGradient(0f, 0f, 1f, 0f, new int[] {CHAMPION_TEXT, CHAMPION_TEXT, CHAMPION_SHINE, CHAMPION_TEXT, CHAMPION_TEXT},
                    new float[] {0f, 0.38f, 0.5f, 0.62f, 1f}, Shader.TileMode.CLAMP);
        }
        float sweep = Math.max(width, 30f * unit) * 1.6f;
        float travel = (boardShine % CHAMPION_SHINE_SEC) / CHAMPION_SHINE_SEC;
        championMatrix.setScale(sweep, 1f);
        championMatrix.postTranslate(x - sweep + (width + sweep * 1.4f) * travel, 0f);
        championShine.setLocalMatrix(championMatrix);
        boardTextPaint.setShader(championShine);
        boardTextPaint.setShadowLayer((2.2f + 1.6f * pulse) * unit, 0f, 0f, faded((Math.round(150f + 90f * pulse) << 24) | (CHAMPION_GLOW & 0x00FFFFFF)));
        boardText(canvas, name, x, baseline, 10f * unit, Color.WHITE, Paint.Align.LEFT, room);
        boardTextPaint.clearShadowLayer();
        boardTextPaint.setShader(null);
        float glint = (boardShine % CHAMPION_PULSE_SEC) / CHAMPION_PULSE_SEC;
        sparkle(canvas, x + width + 2.2f * unit, baseline - 8.6f * unit, 2.4f * unit, (float) Math.sin(glint * Math.PI));
        float later = (glint + 0.5f) % 1f;
        sparkle(canvas, x - 1.6f * unit, baseline - 0.4f * unit, 1.8f * unit, (float) Math.sin(later * Math.PI));
    }

    private void sparkle(Canvas canvas, float x, float y, float size, float strength) {
        if (strength <= 0.02f) return;
        if (size >= 2f) {
            float pixel = Math.max(1f, Math.round(size / 2.4f));
            drawSprite(canvas, SP_SPARK, Math.round(x), Math.round(y), 5f * pixel, Math.min(1f, strength * 1.3f));
            return;
        }
        float arm = size * strength;
        boardPaint.setColor(faded((Math.round(255f * strength) << 24) | (CHAMPION_SHINE & 0x00FFFFFF)));
        medalPath.reset();
        medalPath.moveTo(x, y - arm);
        medalPath.quadTo(x, y, x + arm, y);
        medalPath.quadTo(x, y, x, y + arm);
        medalPath.quadTo(x, y, x - arm, y);
        medalPath.quadTo(x, y, x, y - arm);
        medalPath.close();
        canvas.drawPath(medalPath, boardPaint);
    }

    private void verifiedBadge(Canvas canvas, float x, float y, float unit) {
        drawArt(canvas, Pixels.shadow(SP_VERIFIED), x, y + pixelOf(unit), 10f * unit, 1f);
        drawSprite(canvas, SP_VERIFIED, x, y, 10f * unit, 1f);
    }

    private void boardToggle(Canvas canvas, Rect rect, float unit) {
        float px = pixelOf(unit);
        boolean pressed = boardPressed == rect;
        pixelKey(canvas, rect.left, rect.top, rect.right, rect.bottom, "", unit, pressed, false, boardShowAll ? 0xFFE3F2C0 : Color.WHITE, BOARD_DARK);
        float drop = pressed ? 2f * px : 0f;
        float box = 10f * unit;
        float middle = rect.exactCenterY() - px + drop;
        boardTextPaint.setTextSize(7.2f * unit);
        float room = rect.width() - box - 16f * unit;
        float text = Math.min(room, boardTextPaint.measureText("UNVERIFIED"));
        float at = rect.exactCenterX() - (box + 5f * unit + text) / 2f;
        float fine = Math.max(1f, px * 0.5f);
        slab(canvas, at, middle - box / 2f, at + box, middle + box / 2f, fine, BOARD_DARK);
        slab(canvas, at + px, middle - box / 2f + px, at + box - px, middle + box / 2f - px, fine, boardShowAll ? 0xFFBFE49A : 0xFFF4EFD2);
        if (boardShowAll) drawSprite(canvas, SP_CHECK, at + box / 2f, middle - unit, 11f * unit, 1f);
        boardText(canvas, "UNVERIFIED", at + box + 5f * unit, middle + 2.7f * unit, 7.2f * unit, BOARD_DARK, Paint.Align.LEFT, room);
    }

    private void drawBoard(Canvas canvas) {
        if (boardPaint == null) boardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (boardTextPaint == null) {
            boardTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            Typeface face = null;
            try {
                face = ResourcesCompat.getFont(getContext(), R.font.flappy_font);
            } catch (RuntimeException ignored) {
            }
            boardTextPaint.setTypeface(face != null ? face : Typeface.DEFAULT_BOLD);
        }
        float t = Math.max(0f, Math.min(1f, boardAnim));
        float eased;
        if (boardClosing) {
            eased = t * t;
            boardAlpha = t;
        } else {
            float back = 1.70158f;
            float x = t - 1f;
            eased = 1f + (back + 1f) * x * x * x + back * x * x;
            boardAlpha = Math.min(1f, t * 1.8f);
        }
        float panelScale = 0.9f + 0.1f * eased;

        layoutBoard();
        drawBackdrop(canvas, boardAlpha);
        float fade = 1f - Math.max(0f, Math.min(1f, hideSpring[0]));
        if (fade <= 0f) return;
        boardAlpha *= fade;
        canvas.save();
        canvas.scale(panelScale, panelScale, boardPanel.centerX(), boardPanel.centerY());
        canvas.translate(0f, (1f - eased) * 46f * boardUnit + (1f - fade) * 14f * boardUnit);
        drawBoardContent(canvas);
        canvas.restore();
        if (boardCard != null) drawBoardCard(canvas, boardUnit);
    }

    private static final String[] PLACE_LABELS = new String[128];

    private static String placeLabel(int place) {
        if (place < 0 || place >= PLACE_LABELS.length) return String.valueOf(place);
        if (PLACE_LABELS[place] == null) PLACE_LABELS[place] = String.valueOf(place);
        return PLACE_LABELS[place];
    }

    private void drawBoardBody(Canvas canvas) {
        float unit = boardRowUnit;
        float left = boardList.left, width = boardList.width();
        float rowsTop = boardList.top, rowsHeight = boardList.height();
        float rowHeight = BOARD_ROW_HEIGHT * unit;
        int skip = boardPodSpots.length;
        String own = Leaderboard.uid(prefs);
        List<Leaderboard.Entry> entries = boardEntries();
        int count = entries.size();
        if (entries != boardIndexed) {
            boardIndexed = entries;
            boardMineIndex = -1;
            for (int i = 0; i < count && !own.isEmpty(); i++) {
                if (own.equals(entries.get(i).uid)) {
                    boardMineIndex = i;
                    break;
                }
            }
        }
        boardRowStep = rowHeight;
        boardScrollMax = Math.max(0f, (count - skip) * rowHeight - rowsHeight);
        float loose = boardDragging || boardScroll < 0f || boardFling != 0f ? 80f * unit : 0f;
        boardScroll = Math.max(-loose, Math.min(boardScrollMax + 80f * unit, boardScroll));
        boardRowsRect.set((int) left, (int) rowsTop, (int) (left + width), (int) (rowsTop + rowsHeight));
        BoardMotion motion = currentBoardMotion();
        boolean waiting = count == 0 && boardLoading && !boardOffline;
        if (count > 0 || waiting) drawPodium(canvas, entries, motion, waiting, boardUnit);
        else for (RectF spot : boardPodSpots) spot.set(0f, 0f, 0f, 0f);
        canvas.save();
        canvas.clipRect(left, rowsTop, left + width, rowsTop + rowsHeight);
        if (motion == null) {
            float keep = boardAlpha;
            int first = skip + Math.max(0, (int) (boardScroll / rowHeight));
            int last = Math.min(count, first + (int) Math.ceil(rowsHeight / rowHeight) + 1);
            int held = boardDragArmed && !boardDragging && !boardCaught && !boardSwitching() ? boardIndexAt((int) boardDragStartY) : -1;
            for (int row = first; row < last; row++) {
                float top = rowsTop + (row - skip) * rowHeight - boardScroll;
                canvas.save();
                boardAlpha = keep * enterBoardRow(canvas, row - skip, unit);
                if (boardAlpha > 0.004f) {
                    float counting = boardViewAge - rowDelay(row - skip) - 0.1f;
                    boardRowShown = counting < 0.6f ? countedUp(entries.get(row).score, counting, 0.6f) : -1;
                    boardRowPress = row == held ? 1f : 0f;
                    boardRow(canvas, entries.get(row), placeLabel(row + 1), left, width, top, unit, row == boardMineIndex);
                    boardRowPress = 0f;
                    boardRowShown = -1;
                    rowSheen(canvas, left, width, top, unit, row - skip);
                }
                canvas.restore();
                boardAlpha = keep;
            }
        } else {
            drawMovingRows(canvas, motion, entries, left, width, rowsTop, rowsHeight, unit);
        }
        if (waiting) drawBoardSkeleton(canvas, left, width, rowsTop, rowsHeight, unit);
        else if (count > 0 && count <= skip && !boardLoading) {
            float middle = rowsTop + Math.min(rowsHeight / 2f, 40f * unit);
            boardText(canvas, "PLENTY OF ROOM HERE", left + width / 2f, middle, 9f * unit, BOARD_ORANGE, Paint.Align.CENTER, width - 24f * unit);
            boardText(canvas, "Play a round to take the next spot", left + width / 2f, middle + 12f * unit, 7f * unit, BOARD_DARK, Paint.Align.CENTER, width - 24f * unit);
        }
        if (boardCursor >= skip && boardCursor < count && !boardClosing) {
            float top = rowsTop + (Math.max(skip, boardCursorAt) - skip) * rowHeight - boardScroll;
            float beat = (float) Math.sin(coinTime * 6f) * pixelOf(unit) * 0.5f;
            pixelCorners(canvas, left + 5f * unit - beat, top - beat, left + width - 8f * unit + beat, top + rowHeight + beat, pixelOf(unit), BOARD_ORANGE);
        }
        float shade = Math.min(1f, Math.max(0f, boardScroll) / (10f * unit));
        if (shade > 0f) {
            boardPaint.setColor(faded(scaleAlpha(0x38543847, shade)));
            canvas.drawRect(left + 6f * unit, rowsTop, left + width - 9f * unit, rowsTop + pixelOf(unit), boardPaint);
        }
        canvas.restore();
        if (boardScrollMax > 0f) {
            float trackTop = rowsTop + 2f * unit;
            float track = rowsHeight - 4f * unit;
            float thumb = Math.max(14f * unit, track * rowsHeight / (rowsHeight + boardScrollMax));
            float thumbTop = trackTop + (track - thumb) * clamp01(boardScroll / boardScrollMax);
            float barRight = left + width - 3f * unit;
            float px = Math.max(1f, pixelOf(unit) * 0.5f);
            slab(canvas, barRight - 3f * unit, trackTop, barRight, trackTop + track, px, BOARD_DIVIDER);
            slab(canvas, barRight - 3f * unit, thumbTop, barRight, thumbTop + thumb, px, boardDragging ? BOARD_ORANGE : BOARD_DARK);
        }
        drawBoardMine(canvas, entries, motion, boardUnit);
    }

    private static float landing(float t) {
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        if (t < 0.55f) return t / 0.55f * (t / 0.55f);
        float x = (t - 0.55f) / 0.45f;
        return 1f - 0.2f * (float) Math.sin(x * Math.PI) * (1f - x * 0.4f);
    }

    private void drawPodium(Canvas canvas, List<Leaderboard.Entry> entries, BoardMotion motion, boolean waiting, float unit) {
        float px = pixelOf(unit);
        float l = boardPod.left, r = boardPod.right, floor = boardPod.bottom - 10f * unit;
        float column = Math.min((r - l) / 3f, 84f * unit);
        float middle = (l + r) / 2f;
        float low = 34f * unit;
        float high = Math.max(low + 12f * unit, boardPod.height() - 60f * unit);
        float keep = boardAlpha;
        for (int place : POD_PLACES) {
            float x = Math.round(middle + (place == 0 ? 0f : place == 1 ? -column : column));
            float half = Math.round(column / 2f - 1.5f * unit);
            float delay = 0.04f + (2 - place) * 0.11f;
            float age = boardViewAge - delay;
            float rise = waiting ? 1f : backOut(clamp01(age / 0.4f), 1.3f);
            float tall = Math.max(px * 4f, (place == 0 ? high : place == 1 ? (low + high) / 2f : low) * rise);
            float blockTop = Math.round(floor - tall);
            boardAlpha = keep * clamp01(age * 8f);
            boardPodSpots[place].set(x - column / 2f, boardPod.top, x + column / 2f, boardPod.bottom);
            Leaderboard.Entry entry = place < entries.size() ? entries.get(place) : null;
            int face = waiting ? mixColor(BOARD_TAB_IDLE, POD_FACE[place], 0.25f + 0.2f * (float) Math.sin(boardShine * 5f - place)) : POD_FACE[place];
            if (uiLit && place == 0 && !waiting) gleam.shine(canvas, x, blockTop - 16f * unit, 50f * unit, coinTone(), 0.5f + 0.1f * (float) Math.sin(boardShine * 2f));
            lift(canvas, x - half, blockTop + 6f * unit, x + half, floor + px, 7f * unit, 0.7f);
            slab(canvas, x - half, blockTop, x + half, floor + px, px, BOARD_DARK);
            boardPaint.setColor(faded(POD_SHADE[place]));
            canvas.drawRect(x - half + px, blockTop + 2f * px, x + half - px, floor, boardPaint);
            boardPaint.setColor(faded(face));
            canvas.drawRect(x - half + px * 3f, blockTop + 4f * px, x + half - px * 3f, floor, boardPaint);
            boardPaint.setColor(faded(POD_LIGHT[place]));
            canvas.drawRect(x - half + px * 2f, blockTop + px, x + half - px * 2f, blockTop + px * 3f, boardPaint);
            polish(canvas, x - half + px, blockTop + px * 3f, x + half - px, floor, 0.8f);
            if (waiting) {
                boardAlpha = keep;
                continue;
            }
            medal(canvas, place + 1, x, blockTop + 11.5f * unit, unit);
            if (entry == null) {
                boardText(canvas, "OPEN SPOT", x, blockTop - 6f * unit, 7f * unit, BOARD_DARK, Paint.Align.CENTER, column - 6f * unit);
                boardAlpha = keep;
                continue;
            }
            float drop = landing(clamp01((age - 0.24f) / 0.38f));
            float seen = clamp01((age - 0.22f) / 0.1f);
            boolean moving = motion != null && place < motion.from.length;
            if (moving) {
                styleBoardRow(motion, place);
                if (!Float.isNaN(motion.from[place]) || motion.newcomer[place]) {
                    float again = clamp01(motion.age / 0.5f);
                    drop = Math.min(drop, landing(again));
                    seen = Math.min(seen, clamp01(motion.age / 0.12f));
                }
            }
            Shop.Item[] look = lookOf(entry);
            Shop.Item hat = look == null ? null : look[Shop.HAT];
            float pixel = Math.max(1f, Math.round((place == 0 ? 1.5f : 1.3f) * unit));
            float phase = (boardShine + place * 0.9f) % 2.7f;
            float hop = phase < 0.42f && drop >= 1f ? (float) Math.sin(phase / 0.42f * Math.PI) * 4f * unit : 0f;
            boolean flap = drop < 1f || phase < 0.42f;
            float birdY = blockTop - BirdArt.TALL * pixel / 2f + pixel - hop - (1f - drop) * 34f * unit;
            boardAlpha = keep * seen;
            boardPaint.setColor(faded(scaleAlpha(0x40301828, 0.4f + 0.6f * drop)));
            canvas.drawRect(x - 6f * pixel, blockTop, x + 6f * pixel, blockTop + px, boardPaint);
            plainBird = entry.uid == null ? 0 : (entry.uid.hashCode() & 0x7FFFFFFF) % unscaledAllBirdBitmaps.length;
            drawStyledBird(canvas, look == null ? null : look[Shop.SKIN], hat, x, birdY, pixel, flap ? (int) (boardShine * 14f) % 3 : 1, 0f, 1f, boardShine);
            plainBird = -1;

            boolean mine = place == boardMineIndex;
            float shown = clamp01((age - 0.34f) / 0.2f);
            float grow = Math.max(0.05f, backOut(shown, 1.8f));
            float plateBottom = blockTop - BirdArt.TALL * pixel - (hat == null ? 1.5f : 8f) * unit;
            float plateTop = plateBottom - 13.5f * unit;
            boardAlpha = keep * clamp01(shown * 3f);
            canvas.save();
            canvas.scale(grow, grow, x, plateBottom);
            float pl = x - column / 2f + unit, pr = x + column / 2f - unit;
            slab(canvas, pl, plateTop, pr, plateBottom, px, mine ? BOARD_ORANGE : BOARD_DARK);
            slab(canvas, pl + px, plateTop + px, pr - px, plateBottom - px, px, ROW_TONE);
            int seed = entry.uid == null ? 0 : entry.uid.hashCode();
            if (plateScrim == null) plateScrim = scrim(ROW_TONE, 0f, 0.25f, 0.24f, 0.90f, 0.76f, 0.90f, 1f, 0.25f);
            rowArt(canvas, look, pl + px, plateTop + px, pr - px, plateBottom - px, unit, seed, plateScrim);
            float nameX = x, room = pr - pl - 7f * unit, base = plateBottom - 4f * unit;
            if (look != null && look[Shop.BADGE] != null) {
                drawBadge(canvas, look[Shop.BADGE].effect, pl + 7f * unit, (plateTop + plateBottom) / 2f, unit * 0.8f);
                nameX += 4.5f * unit;
                room -= 10f * unit;
            }
            if (look != null && look[Shop.NAME] != null) {
                lookText(canvas, look[Shop.NAME], entry.name, nameX, base, 8.6f * unit, Paint.Align.CENTER, room, seed);
            } else {
                boardText(canvas, entry.name, nameX, base, 8.6f * unit, BOARD_DARK, Paint.Align.CENTER, room);
            }
            canvas.restore();

            boardAlpha = keep * clamp01((age - 0.2f) / 0.2f);
            int value = moving && boardRowShown >= 0 ? boardRowShown : moving ? entry.score : countedUp(entry.score, age - 0.2f, 0.75f);
            String score = placeLabel(value);
            float size = 11.5f * unit;
            boardTextPaint.setTextSize(size);
            float wide = boardTextPaint.measureText(score);
            float scoreX = x + (entry.verified ? 6f * unit : 0f);
            float scoreBase = blockTop + 29.5f * unit;
            float pop = 1f + 0.3f * boardRowPop;
            canvas.save();
            canvas.scale(pop, pop, scoreX, scoreBase - 4f * unit);
            boardText(canvas, score, scoreX, scoreBase, size, BOARD_DARK, Paint.Align.CENTER, 0f);
            canvas.restore();
            if (entry.verified) verifiedBadge(canvas, scoreX - wide / 2f - 7f * unit, scoreBase - 4f * unit, unit);
            float tags = (entry.classic ? 30f : 0f) + (entry.tv ? 14f : 0f) + (entry.classic && entry.tv ? 2f : 0f);
            float at = x - tags * unit / 2f;
            float tagTop = floor + 2.5f * unit;
            if (entry.classic) {
                slab(canvas, at, tagTop, at + 30f * unit, tagTop + 7.5f * unit, Math.max(1f, px * 0.5f), BOARD_ORANGE);
                boardText(canvas, "CLASSIC", at + 15f * unit, tagTop + 5.8f * unit, 5.6f * unit, Color.WHITE, Paint.Align.CENTER, 27f * unit);
                at += 32f * unit;
            }
            if (entry.tv) {
                slab(canvas, at, tagTop, at + 14f * unit, tagTop + 7.5f * unit, Math.max(1f, px * 0.5f), BOARD_TV);
                boardText(canvas, "TV", at + 7f * unit, tagTop + 5.8f * unit, 5.6f * unit, Color.WHITE, Paint.Align.CENTER, 12f * unit);
            }
            plainBoardRow();
            boardAlpha = keep;
            if (place == boardCursor && !boardClosing) {
                float beat = (float) Math.sin(coinTime * 6f) * px * 0.5f;
                pixelCorners(canvas, x - column / 2f - beat, Math.max(boardPod.top, plateTop - 2f * unit) - beat, x + column / 2f + beat, floor + unit + beat, px, BOARD_ORANGE);
            }
        }
        boardAlpha = keep;
        if (!waiting && !entries.isEmpty() && boardSwitchDir == 0) party(canvas, Math.round(middle), floor - high - 14f * unit, boardViewAge - 0.72f, unit);
        boardPaint.setColor(faded(BOARD_DARK));
        canvas.drawRect(middle - column * 1.5f - 3f * unit, floor, middle + column * 1.5f + 3f * unit, floor + px, boardPaint);
    }

    private void boardGoal(List<Leaderboard.Entry> entries, Leaderboard.Entry mine) {
        if (mine == boardGoalMine && entries == boardGoalList && boardMineIndex == boardGoalRank) return;
        boardGoalMine = mine;
        boardGoalList = entries;
        boardGoalRank = boardMineIndex;
        boardGoalShare = -1f;
        if (mine == null || mine.score <= 0) {
            boardGoalText = "Score " + BOARD_MIN_SCORE + " or more to get on the board";
            return;
        }
        if (boardMineIndex == 0) {
            boardGoalText = "You're in first place!";
            boardGoalShare = 1f;
            return;
        }
        Leaderboard.Entry next = boardMineIndex > 0 ? entries.get(boardMineIndex - 1) : entries.isEmpty() ? null : entries.get(entries.size() - 1);
        if (next == null) {
            boardGoalText = "";
            return;
        }
        int need = Math.max(1, next.score - mine.score + 1);
        boardGoalText = boardMineIndex > 0 ? need + " more to pass " + next.name : need + " more to reach the top " + entries.size();
        boardGoalShare = mine.score / (float) (next.score + 1);
    }

    private void drawBoardMine(Canvas canvas, List<Leaderboard.Entry> entries, BoardMotion motion, float unit) {
        boardYouRect.setEmpty();
        if (boardOffline && entries.isEmpty()) return;
        float px = pixelOf(unit);
        Leaderboard.Entry mine = boardMineIndex >= 0 ? entries.get(boardMineIndex) : boardMine();
        if (mine != null && mine.score <= 0) mine = null;
        boardGoal(entries, mine);
        boolean settled = boardGreeted;
        if (boardViewAge > 1.2f && boardViewAge < 90f) boardGreeted = true;
        float t = settled ? 1f : clamp01((boardViewAge - 0.18f) / 0.34f);
        float eased = 1f - (1f - t) * (1f - t) * (1f - t);
        float keep = boardAlpha;
        boardAlpha = keep * eased;
        boolean canJump = boardMineIndex >= 0;
        float drop = (1f - eased) * 16f * unit + (boardPressed == boardYouRect && canJump ? px : 0f);
        float l = boardYou.left, r = boardYou.right, top = Math.round(boardYou.top + drop), bottom = Math.round(boardYou.bottom + drop);
        slab(canvas, l, top, r, bottom, px, BOARD_DARK);
        slab(canvas, l + px, top + px, r - px, bottom - px, px, 0xFFFFD9A0);
        slab(canvas, l + px, top + px, r - px, bottom - px * 3f, px, 0xFFFFF0C4);
        polish(canvas, l + px, top + px * 2f, r - px, bottom - px * 3f, 0.45f);
        if (canJump) boardYouRect.set((int) l, (int) top, (int) r, (int) bottom);
        if (mine == null) {
            boolean named = !Leaderboard.name(prefs).isEmpty();
            boardText(canvas, named ? "YOU'RE NOT ON THIS BOARD YET" : "WANT TO JOIN IN?", (l + r) / 2f, top + 16.5f * unit, 8.5f * unit, BOARD_ORANGE, Paint.Align.CENTER, r - l - 14f * unit);
            boardText(canvas, named ? boardGoalText : "Pick a name to post your scores", (l + r) / 2f, top + 28f * unit, 7f * unit, BOARD_DARK, Paint.Align.CENTER, r - l - 14f * unit);
            boardAlpha = keep;
            return;
        }
        int rank = boardMineIndex >= 0 ? boardMineIndex + 1 : boardRank();
        String place = rank > 0 ? "#" + rank : "-";
        if (motion != null) {
            if (boardMineIndex >= 0 && boardMineIndex < motion.from.length) {
                styleBoardRow(motion, boardMineIndex);
                boardRowLift = 0f;
            } else {
                if (motion.mineFromScore >= 0) {
                    boardRowShown = motion.mineScoreAt();
                    boardRowHot = motion.mineCountSec > 0f && motion.age < BOARD_COUNT_DELAY + motion.mineCountSec ? (motion.age >= 0f ? 1f : 0f) : 0f;
                    boardRowGlow = BoardMotion.glowAt(motion.age, 0f, BOARD_COUNT_DELAY + motion.mineCountSec);
                    boardRowPop = BoardMotion.popAt(motion.age, BOARD_COUNT_DELAY + motion.mineCountSec);
                    float gain = motion.age < BOARD_COUNT_DELAY ? -1f : (motion.age - BOARD_COUNT_DELAY) / BOARD_GAIN_SEC;
                    boardRowGainAge = gain >= 1f ? -1f : gain;
                    boardRowGain = motion.mineScore - motion.mineFromScore;
                }
                if (motion.mineFromRank > 0) {
                    place = "#" + motion.mineRankAt();
                    boardRowArrow = motion.mineToRank < motion.mineFromRank ? 1 : -1;
                    boardRowArrowAlpha = motion.arrowAlpha(true);
                }
            }
        }
        float rowUnit = Math.min(boardRowUnit, unit);
        if (motion == null && !settled && boardViewAge < 1.2f) boardRowShown = countedUp(mine.score, boardViewAge - 0.3f, 0.7f);
        boardRowFlat = true;
        boardRow(canvas, mine, place, l - 3f * rowUnit, r - l + 9f * rowUnit, top + 2f * unit, rowUnit, false);
        boardRowFlat = false;
        plainBoardRow();
        float line = top + 36.5f * unit;
        if (boardGoalShare >= 0f) {
            float barLeft = l + 8f * unit, barRight = barLeft + (r - l) * 0.28f;
            float fill = boardGoalShare * (settled ? 1f : clamp01((boardViewAge - 0.45f) / 0.6f));
            meter(canvas, barLeft, line - 5.8f * unit, barRight, line + 0.4f * unit, fill, boardGoalShare >= 1f ? 0xFFFFC632 : BOARD_ORANGE, Math.max(1f, px * 0.75f));
            boardText(canvas, boardGoalText, barRight + 5f * unit, line - 0.2f * unit, 6.8f * unit, BOARD_DARK, Paint.Align.LEFT, r - barRight - 12f * unit);
        } else {
            boardText(canvas, boardGoalText, (l + r) / 2f, line, 6.8f * unit, BOARD_DARK, Paint.Align.CENTER, r - l - 16f * unit);
        }
        boardAlpha = keep;
    }

    private void drawBoardCard(Canvas canvas, float unit) {
        float t = clamp01(boardCardAge / (boardCardClosing ? BOARD_CARD_SEC * 0.7f : BOARD_CARD_SEC));
        float show = boardCardClosing ? 1f - t : t;
        float keep = boardAlpha;
        boardAlpha = keep * show;
        float px = pixelOf(unit);
        Leaderboard.Entry entry = boardCard;
        boardPaint.setColor(faded(0x9A101820));
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, boardPaint);
        float width = Math.min(214f * unit, boardPanel.width() - 12f * unit);
        float height = 170f * unit;
        float x = boardPanel.centerX(), l = Math.round(x - width / 2f), r = Math.round(x + width / 2f);
        float top = Math.round(boardPanel.centerY() - height / 2f), bottom = top + height;
        float grow = boardCardClosing ? 0.94f + 0.06f * show : 0.8f + 0.2f * backOut(show, 1.9f);
        canvas.save();
        canvas.scale(grow, grow, x, boardPanel.centerY());
        lift(canvas, l, top, r, bottom, 18f * unit, 1f);
        slab(canvas, l, top, r, bottom, px, BOARD_DARK);
        slab(canvas, l + px, top + px, r - px, bottom - px, px, BOARD_PANEL_EDGE);
        slab(canvas, l + 2f * px, top + 2f * px, r - 2f * px, bottom - 2f * px, px, BOARD_PANEL);
        if (uiLit) gleam.light(canvas, l + 2f * px, top + 3f * px, r - 2f * px, bottom - 3f * px, 0.62f * boardAlpha);
        Shop.Item[] look = lookOf(entry);
        int seed = entry.uid == null ? 0 : entry.uid.hashCode();
        float sl = l + 7f * unit, sr = r - 7f * unit, st = top + 7f * unit, sb = st + 72f * unit;
        slab(canvas, sl, st, sr, sb, px, BOARD_DARK);
        canvas.save();
        canvas.clipRect(sl + px, st + px, sr - px, sb - px);
        boardPaint.setColor(faded(0xFF4EC0CA));
        canvas.drawRect(sl + px, st + px, sr - px, sb - px, boardPaint);
        float ground = sb - 9f * unit;
        bandTiles(canvas, unscaledBgDay, 310, 400, sl + px, ground - 36f * unit, sr - px, ground, coinTime * 4f * unit);
        bandTiles(canvas, unscaledLand, 1, 12, sl + px, ground, sr - px, ground + 5f * unit, coinTime * 22f * unit);
        boardPaint.setColor(faded(BOARD_PANEL));
        canvas.drawRect(sl + px, ground + 5f * unit, sr - px, sb, boardPaint);
        float pixel = Math.max(1f, Math.round(2.3f * unit));
        plainBird = (seed & 0x7FFFFFFF) % unscaledAllBirdBitmaps.length;
        float birdY = st + 37f * unit + demoSway(coinTime) * 4f * unit;
        if (look != null && look[Shop.TRAIL] != null) demoTrail(canvas, look[Shop.TRAIL], x, st + 37f * unit, 4f * unit, 62f * pixel, pixel, coinTime + 6f);
        styledHatLift = demoHatLift(coinTime);
        drawStyledBird(canvas, look == null ? null : look[Shop.SKIN], look == null ? null : look[Shop.HAT], x, birdY, pixel, demoWing(coinTime), demoTilt(coinTime), 1f, coinTime);
        styledHatLift = 0f;
        plainBird = -1;
        canvas.restore();
        float nameTop = sb + 5f * unit, nameBottom = nameTop + 21f * unit;
        slab(canvas, sl, nameTop, sr, nameBottom, px, BOARD_DARK);
        slab(canvas, sl + px, nameTop + px, sr - px, nameBottom - px, px, ROW_TONE);
        if (plateScrim == null) plateScrim = scrim(ROW_TONE, 0f, 0.25f, 0.24f, 0.90f, 0.76f, 0.90f, 1f, 0.25f);
        rowArt(canvas, look, sl + px, nameTop + px, sr - px, nameBottom - px, unit, seed, plateScrim);
        float room = sr - sl - 16f * unit, nameX = x, base = nameBottom - 6.3f * unit;
        if (look != null && look[Shop.BADGE] != null) {
            drawBadge(canvas, look[Shop.BADGE].effect, sl + 12f * unit, (nameTop + nameBottom) / 2f, unit * 1.1f);
            room -= 24f * unit;
        }
        if (look != null && look[Shop.NAME] != null) lookText(canvas, look[Shop.NAME], entry.name, nameX, base, 12f * unit, Paint.Align.CENTER, room, seed);
        else boardText(canvas, entry.name, nameX, base, 12f * unit, BOARD_DARK, Paint.Align.CENTER, room);
        float rowTop = nameBottom + 5f * unit;
        float split = l + width * 0.4f;
        float scoreX = (sl + split) / 2f;
        int counted = Math.round(entry.score * (1f - (1f - clamp01((boardCardAge - 0.08f) / 0.45f)) * (1f - clamp01((boardCardAge - 0.08f) / 0.45f))));
        outlinedText(canvas, placeLabel(boardCardClosing ? entry.score : counted), scoreX, rowTop + 25f * unit, 22f * unit, Color.WHITE, Paint.Align.CENTER, split - sl - 6f * unit);
        if (boardCardPlace > 0 && boardCardPlace <= 3) medal(canvas, boardCardPlace, scoreX - 18f * unit, rowTop + 39f * unit, unit);
        if (boardCardPlace > 0) boardText(canvas, "PLACE " + boardCardPlace, scoreX + (boardCardPlace <= 3 ? 9f * unit : 0f), rowTop + 42f * unit, 7f * unit, BOARD_ORANGE, Paint.Align.CENTER, split - sl - (boardCardPlace <= 3 ? 26f : 6f) * unit);
        for (int i = 0; i < boardCardLines.length; i++) {
            float y = rowTop + (10f + i * 11.5f) * unit;
            boolean check = i == 3 && entry.verified;
            if (check) verifiedBadge(canvas, split + 9f * unit, y - 2.6f * unit, unit);
            else {
                boardPaint.setColor(faded(BOARD_ORANGE));
                canvas.drawRect(snap(split + 7.5f * unit), snap(y - 4f * unit), snap(split + 10.5f * unit), snap(y - unit), boardPaint);
            }
            boardText(canvas, boardCardLines[i], split + 17f * unit, y, 7.4f * unit, BOARD_DARK, Paint.Align.LEFT, sr - split - 18f * unit);
        }
        canvas.restore();
        boardAlpha = keep;
    }

    private boolean boardSwitching() {
        return boardSwitchAge < BOARD_LEAVE_SEC && (boardSwitchFromTab != boardTab || boardSwitchFromAll != boardShowAll);
    }

    private void drawBoardLeaving(Canvas canvas, float unit) {
        float t = clamp01(boardSwitchAge / BOARD_LEAVE_SEC);
        float baseAlpha = boardAlpha, scroll = boardScroll, age = boardViewAge;
        int tab = boardTab;
        boolean showAll = boardShowAll;
        canvas.save();
        canvas.clipRect(boardPanel.left + 4f * unit, boardPanel.top, boardPanel.right - 4f * unit, boardPanel.bottom);
        canvas.translate(-boardSwitchDir * 30f * unit * t * t, boardSwitchDir == 0 ? 8f * unit * t * t : 0f);
        boardTab = boardSwitchFromTab;
        boardShowAll = boardSwitchFromAll;
        boardScroll = boardSwitchScroll;
        boardViewAge = 99f;
        boardAlpha = baseAlpha * (1f - t);
        drawBoardBody(canvas);
        boardTab = tab;
        boardShowAll = showAll;
        boardScroll = scroll;
        boardViewAge = age;
        boardAlpha = baseAlpha;
        canvas.restore();
    }

    private void switchBoard(int tab, boolean showAll) {
        if (tab == boardTab && showAll == boardShowAll) return;
        boardPillFrom = boardPillPosition();
        boardPillTo = pillSpot(tab);
        boardSwitchFromTab = boardTab;
        boardSwitchFromAll = boardShowAll;
        boardSwitchScroll = boardScroll;
        boardSwitchDir = tab == boardTab ? 0 : pillSpot(tab) > pillSpot(boardTab) ? 1 : -1;
        boardSwitchAge = 0f;
        boardTab = tab;
        boardShowAll = showAll;
        resetBoardScroll();
        boardViewAge = -BOARD_LEAVE_SEC * 0.6f;
        medalAge = -0.2f;
        if (boardCursor >= 0) boardCursor = 0;
        feel(Feel.TICK);
        showBoardView(false);
    }

    private static float pillSpot(int tab) {
        return tab == 1 ? 0f : 1f;
    }

    private float boardPillPosition() {
        if (boardSwitchAge >= BOARD_SWITCH_SEC || boardPillFrom < 0f) return pillSpot(boardTab);
        float t = Math.max(0f, Math.min(1f, boardSwitchAge / BOARD_PILL_SEC));
        float back = 1.2f;
        float x = t - 1f;
        float eased = 1f + (back + 1f) * x * x * x + back * x * x;
        return boardPillFrom + (boardPillTo - boardPillFrom) * eased;
    }

    private void drawBoardTabs(Canvas canvas, float unit) {
        for (int i = 0; i < 2; i++) {
            Rect tab = i == 0 ? boardTabWeekRect : boardTabAllRect;
            slab(canvas, tab.left, tab.top, tab.right, tab.bottom, pixelOf(unit), BOARD_TAB_IDLE);
        }
        float pos = boardPillPosition();
        float moving = boardSwitchAge < BOARD_PILL_SEC ? (float) Math.sin(Math.PI * Math.max(0f, Math.min(1f, boardSwitchAge / BOARD_PILL_SEC))) : 0f;
        float pillLeft = boardTabWeekRect.left + (boardTabAllRect.left - boardTabWeekRect.left) * pos;
        float pillRight = boardTabWeekRect.right + (boardTabAllRect.right - boardTabWeekRect.right) * pos;
        float stretch = moving * 5f * unit;
        float squash = moving * 0.8f * unit;
        tabPill(canvas, pillLeft - stretch, boardTabWeekRect.top + squash, pillRight + stretch, boardTabWeekRect.bottom - squash, pixelOf(unit));
        drawTabLabel(canvas, boardTabWeekRect, "WEEKLY", pillLeft - stretch, pillRight + stretch, unit);
        drawTabLabel(canvas, boardTabAllRect, "ALL TIME", pillLeft - stretch, pillRight + stretch, unit);
    }

    private void drawTabLabel(Canvas canvas, Rect rect, String label, float pillLeft, float pillRight, float unit) {
        float covered = Math.max(0f, Math.min(pillRight, rect.right) - Math.max(pillLeft, rect.left)) / Math.max(1f, rect.width());
        boardText(canvas, label, rect.exactCenterX(), rect.exactCenterY() + unit * 3f, unit * 8.5f,
                mixColor(BOARD_DARK, Color.WHITE, Math.max(0f, Math.min(1f, covered))), Paint.Align.CENTER, rect.width() - unit * 6f);
    }

    private void drawBoardContent(Canvas canvas) {
        float unit = boardUnit, px = pixelOf(unit);
        float left = boardPanel.left, top = boardPanel.top, right = boardPanel.right, bottom = boardPanel.bottom;
        lift(canvas, left, top, right, bottom, 20f * unit, 1f);
        slab(canvas, left - px, top + 2f * px, right + px, bottom + 3f * px, px, 0x50101820);
        slab(canvas, left, top, right, bottom, px, BOARD_DARK);
        slab(canvas, left + px, top + px, right - px, bottom - px, px, BOARD_PANEL_EDGE);
        slab(canvas, left + 3f * px, top + 3f * px, right - 3f * px, bottom - 3f * px, px, BOARD_PANEL);
        if (uiLit) gleam.light(canvas, left + 3f * px, top + 4f * px, right - 3f * px, bottom - 4f * px, 0.62f * boardAlpha);

        float headLeft = boardWide ? boardPod.left : left + 32f * unit, headRight = boardWide ? boardPod.right : right - 32f * unit;
        boardText(canvas, "LEADERBOARD", (headLeft + headRight) / 2f, top + 24f * unit, 15f * unit, BOARD_ORANGE, Paint.Align.CENTER, headRight - headLeft);
        float closeSide = 21f * unit;
        float closeRight = right - 9f * unit, closeTop = top + 8f * unit;
        boardCloseRect.set((int) (closeRight - closeSide), (int) closeTop, (int) closeRight, (int) (closeTop + 19f * unit));
        pixelKey(canvas, boardCloseRect.left, boardCloseRect.top, boardCloseRect.right, boardCloseRect.bottom, "", unit, boardPressed == boardCloseRect, false, Color.WHITE, BOARD_ORANGE);
        drawCross(canvas, boardCloseRect.exactCenterX(), boardCloseRect.exactCenterY() - px + (boardPressed == boardCloseRect ? 2f * px : 0f), Math.max(1f, Math.round(unit)));

        boolean online = Leaderboard.configured();
        float tabTop = top + (boardWide ? 9f : 33f) * unit, tabBottom = tabTop + (boardWide ? 19f : 20f) * unit;
        float tabsLeft = boardWide ? boardList.left + 6f * unit : left + 9f * unit;
        float tabsRight = boardWide ? boardCloseRect.left - 7f * unit : right - 9f * unit;
        float tabWidth = (tabsRight - tabsLeft - 5f * unit) / 2f;
        boardTabWeekRect.set((int) tabsLeft, (int) tabTop, (int) (tabsLeft + tabWidth), (int) tabBottom);
        boardTabAllRect.set((int) (tabsRight - tabWidth), (int) tabTop, (int) tabsRight, (int) tabBottom);
        drawBoardTabs(canvas, unit);

        float noteX = boardWide ? boardPod.centerX() : (left + right) / 2f;
        float noteRoom = boardWide ? boardPod.width() : right - left - 24f * unit;
        if (boardLoading && online) drawBoardProgress(canvas, noteX - noteRoom / 2f, noteRoom, (boardWide ? top + 32f * unit : tabBottom + 6.8f * unit), unit);
        if (!boardNote.isEmpty()) {
            boardText(canvas, boardNote, noteX, boardWide ? top + 37f * unit : tabBottom + 11.5f * unit, 7.2f * unit, boardOffline ? BOARD_ORANGE : BOARD_DARK,
                    Paint.Align.CENTER, noteRoom);
        }

        if (boardSwitching()) drawBoardLeaving(canvas, unit);
        drawBoardBody(canvas);
        if (boardEntries().isEmpty() && (boardOffline || !boardLoading)) {
            float x = boardWide ? boardList.centerX() : (left + right) / 2f;
            float middle = boardWide ? boardList.centerY() : (boardPod.top + boardList.bottom) / 2f;
            float bob = demoSway(coinTime) * 2.5f * unit;
            styledHatLift = 0f;
            drawStyledBird(canvas, null, null, x, middle - 30f * unit + bob, Math.max(1f, Math.round(2f * unit)), demoWing(coinTime), demoTilt(coinTime), 1f, coinTime);
            boardText(canvas, boardOffline ? "NO INTERNET" : "NO SCORES YET", x, middle + 2f * unit, 13f * unit, BOARD_ORANGE, Paint.Align.CENTER, boardList.width() - 24f * unit);
            boardText(canvas, boardOffline ? "Connect to see the leaderboard" : "Play a round and be the first!", x, middle + 15f * unit, 7.5f * unit, BOARD_DARK,
                    Paint.Align.CENTER, boardList.width() - 24f * unit);
            if (boardOffline) boardText(canvas, "Trying again every few seconds", x, middle + 26f * unit, 6.5f * unit, BOARD_DARK, Paint.Align.CENTER, boardList.width() - 24f * unit);
        }

        if (!online) {
            boardJoinRect.setEmpty();
            boardTabAllRect.setEmpty();
            boardTabWeekRect.setEmpty();
            boardToggleRect.setEmpty();
            return;
        }
        float half = boardButtons.width() * (boardWide ? 0.38f : 0.42f);
        boardJoinRect.set((int) boardButtons.left, (int) boardButtons.top, (int) (boardButtons.left + half), (int) boardButtons.bottom);
        boardButton(canvas, boardJoinRect, "NAME", unit);
        boardToggleRect.set((int) (boardButtons.left + half + 6f * unit), (int) boardButtons.top, (int) boardButtons.right, (int) boardButtons.bottom);
        boardToggle(canvas, boardToggleRect, unit);
    }

    private void startCinematicStrikeSequence(boolean mega) {
        cinematicPhase = 1;
        cinematicTimer = 0f;
        timeDilation = 1.0f;
        cameraZoom = 1.0f;
        isMegaStrike = mega;
    }

    private void updateCinematicSequence(float realDeltaTime) {
        if (cinematicPhase == 0) return;

        cinematicTimer += realDeltaTime;
        float strikeZoom = isMegaStrike ? 1.8f : 1.5f;
        float strikeTimeScale = isMegaStrike ? 0.05f : 0.1f;

        if (cinematicPhase == 1) {
            float progress = Math.min(1.0f, cinematicTimer / 0.2f);
            cameraZoom = 1.0f + ((strikeZoom - 1.0f) * progress);
            timeDilation = 1.0f - ((1.0f - strikeTimeScale) * progress);

            if (progress >= 1.0f) {
                cinematicPhase = 2;
                cinematicTimer = 0f;
                if (isMegaStrike) {
                    triggerMegaStrike();
                } else {
                    triggerDirectLightningOnBird();
                }
            }
        } else if (cinematicPhase == 2) {
            timeDilation = strikeTimeScale;
            cameraZoom = strikeZoom;
            if (cinematicTimer >= (isMegaStrike ? 0.8f : 0.5f)) {
                cinematicPhase = 3;
                cinematicTimer = 0f;
            }
        } else if (cinematicPhase == 3) {
            float progress = Math.min(1.0f, cinematicTimer / 0.3f);
            cameraZoom = strikeZoom - ((strikeZoom - 1.0f) * progress);
            timeDilation = strikeTimeScale + ((1.0f - strikeTimeScale) * progress);

            if (progress >= 1.0f) {
                cinematicPhase = 0;
                timeDilation = 1.0f;
                cameraZoom = 1.0f;
                isMegaStrike = false;
            }
        }
    }

    private void triggerLightning() {
        weatherSystem.triggerLightning(screenWidth, getPlayableHeight() + systemBarTop);
        playThunder(0.55f + 0.45f * (float) Math.random(), 0.84f + 0.28f * (float) Math.random());
        triggerThunderHaptic();
        triggerShake(7.0f, 0.5f);
    }

    private void triggerDirectLightningOnBird() {
        weatherSystem.triggerTargetedLightning(birdX, birdY);
        playThunder(1f, 1.06f);
        lightHitAt = lastFrameTimeNanos;
        lightHitPower = 1f;
        triggerThunderHaptic();
        triggerShake(15.0f, 0.8f);
        isBirdBurnt = true;
        burntTimer = 10.0f;
        startLightningFlash();
    }

    private void triggerMegaStrike() {
        weatherSystem.triggerMultiDirectionalBolts(birdX, birdY, screenWidth, getPlayableHeight() + systemBarTop);
        playThunder(1f, 0.94f);
        lightHitAt = lastFrameTimeNanos;
        lightHitPower = 1.6f;
        triggerThunderHaptic();
        triggerShake(25.0f, 1.5f);
        isBirdBurnt = true;
        burntTimer = 20.0f;
        pipeElectrificationTimer = 20.0f;
        startLightningFlash();
    }

    private void triggerShake(float magnitude, float duration) {
        if (!settingScreenShakeEnabled) return;
        currentShakeMagnitude = magnitude * scale * settingScreenShakeStrength;
        shakeTimer = duration;
    }

    void feel(int kind) {
        if (feel == null || (filmMode && !filmFeel)) return;
        if (kind == Feel.FLAP && settingAutopilotEnabled) return;
        feel.play(kind);
    }

    private void triggerThunderHaptic() {
        if (!settingHapticFeedbackEnabled || vibrator == null || (filmMode && !filmFeel)) return;
        long[] pattern = {0, 30, 40, 30, 40, 80, 20, 100};
        try {
            if (!vibrator.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Vibration unavailable", e);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isReady) return;
        drawnFrames++;
        boolean blended = blendMotion();
        try {
            drawFrame(canvas);
        } finally {
            if (blended) restoreMotion();
        }
    }

    private void drawFrame(Canvas canvas) {
        drawRandom.setSeed(Double.doubleToLongBits(clock) * 0x9E3779B97F4A7C15L);
        boolean covered = coinsCover();
        lookLit();
        if (!covered) drawScene(canvas);
        if (coinOpen) drawCoins(canvas);
        if (!filmMode) drawToast(canvas);

        if (transitionAlpha > 0) {
            transitionPaint.setAlpha((int) transitionAlpha);
            canvas.drawRect(0, 0, screenWidth, screenHeight, transitionPaint);
        }
        if (flashAlpha > 0) {
            flashPaint.setColor(flashColor);
            flashPaint.setAlpha(Math.max(0, Math.min(255, (int) flashAlpha)));
            canvas.drawRect(0, 0, screenWidth, screenHeight, flashPaint);
        }
        if (settingShowFps && !filmMode) drawFps(canvas);
    }

    private void drawScene(Canvas canvas) {
        boolean shaking = shakeTimer > 0;
        float behind = 0f, all = 0f;
        if (settingMenuBlur) {
            if (gameState == GameState.PANEL_SLIDING) behind = panelRise;
            if (isPaused) all = pauseFade;
            if (boardOpen) all = Math.max(all, boardClosing ? boardAnim : boardAnim * 1.8f);
            all = clamp01(Math.max(all, dimSpring[0]));
            if (coinOpen) all = Math.max(all, clamp01(coinAnim * 2f));
        }
        blurShown = Math.max(behind, all);
        boolean lit = drawLit(canvas, shaking);
        if (!lit && light != null && !filmMode && light.usable() && SystemClock.uptimeMillis() - lightSince < LIGHT_WAIT_MS) {
            canvas.drawColor(Color.BLACK);
            litFade = 1f;
            return;
        }
        boolean soft = lit ? all > 0.01f : all > 0.01f && softBack[1].ready(this);
        if (lit) {
            if (all < 1f) {
                if (soft) canvas.saveLayerAlpha(null, Math.round(255f * (1f - all)));
                drawHud(canvas);
                if (soft) canvas.restore();
            }
        } else if (!soft || all < 1f) {
            boolean back = behind > 0.01f && softBack[0].ready(this);
            if (!back || behind < 1f) drawView(canvas, shaking);
            if (back) softBack[0].draw(canvas, this, false, shaking, behind);
            drawHud(canvas);
        }
        if (soft && !lit) softBack[1].draw(canvas, this, true, shaking, all);
        if (isPaused) drawPauseOverlay(canvas);
        if (boardStatusAlpha > 0f && boardStatusPlace() && !soft) drawBoardStatus(canvas);
        if (boardOpen) drawBoard(canvas);
        if (!boardOpen && (nameOverlayOpen || dimSpring[0] > 0f)) drawNameBackdrop(canvas);
        if (menuRingAlpha > 0.01f && !coinOpen && !nameOverlayOpen && (!boardOpen || boardFocus != null)) drawMenuFocus(canvas);
        if (litFade > 0f) {
            hudPlatePaint.setAlpha(Math.round(255f * litFade));
            canvas.drawRect(0f, 0f, screenWidth, screenHeight, hudPlatePaint);
        }
    }

    void setLight(WorldLight light) {
        this.light = light;
        lightSince = SystemClock.uptimeMillis();
        lightFirst = true;
        invalidate();
    }

    private int lightRest;

    private boolean drawLit(Canvas canvas, boolean shaking) {
        if (light == null || filmMode || !light.usable()) return false;
        long seed = Double.doubleToLongBits(clock) * 0x9E3779B97F4A7C15L;
        if (blurShown >= 0.995f && light.lit() && ++lightRest % (isPaused ? 4 : 2) != 0) {
            drawRandom.setSeed(seed);
            return true;
        }
        Canvas pen = light.begin(screenWidth, screenHeight);
        if (pen != null) {
            try {
                inkLit = true;
                drawRandom.setSeed(seed);
                pen.save();
                aimCamera(pen, shaking);
                drawActors(pen, shaking);
                pen.restore();
                inkLit = false;
                if (drawnFrames <= 1) prepareLight();
                drawRandom.setSeed(seed);
                describeLight(light.scene(), shaking);
            } finally {
                inkLit = false;
                light.end(screenWidth, screenHeight);
            }
        }
        drawRandom.setSeed(seed);
        return light.lit();
    }

    private void prepareLight() {
        if (gameState == GameState.PLAYING) return;
        light.prepare(unscaledPipeGreen);
        light.prepare(unscaledPipeDown);
        light.prepare(unscaledLand);
        for (Bitmap[] color : scaledAllBirdBitmaps) for (Bitmap frame : color) light.prepare(frame);
        light.prepare(smokeBitmap);
        if (wornPipe != null) {
            int phase = Scenery.pipePhase(wornPipe.effect, pathClock);
            light.prepare(Scenery.pipe(wornPipe.effect, true, phase));
            light.prepare(Scenery.pipe(wornPipe.effect, false, phase));
        }
    }

    private void describeLight(LightScene scene, boolean shaking) {
        float shiftX = 0f, shiftY = 0f;
        if (shaking) {
            float magnitude = currentShakeMagnitude * (shakeTimer / 0.5f);
            shiftX = (drawRandom.nextFloat() - 0.5f) * 2 * magnitude;
            shiftY = (drawRandom.nextFloat() - 0.5f) * 2 * magnitude;
        }
        float zoom = Math.max(1f, cameraZoom);
        float flip = settingUpsideDownEnabled ? -1f : 1f;
        float baseX = birdX - birdX * zoom + shiftX;
        float baseY = birdY - birdY * zoom + shiftY + (flip < 0f ? screenHeight * zoom : 0f);
        float alongY = flip * zoom;
        Arrays.fill(scene.pipes, 0f);
        boolean pipesHidden = gameState == GameState.HOME || (gameState == GameState.TRANSITION_TO_WAITING && isFadingOut);
        int count = 0;
        for (int i = 0; i < pipes.size() && !pipesHidden && count < LightScene.PIPES; i++) {
            Pipe pipe = pipes.get(i);
            float half = pipe.width * settingPipeWidth / 2f;
            float middle = pipe.x + pipe.width / 2f;
            if (middle + half * 4f < 0f || middle - half * 4f > screenWidth) continue;
            float gapTop = (pipe.getTopPipeY() + pipe.height) * alongY + baseY, gapBottom = pipe.getBottomPipeY(pipeGap) * alongY + baseY;
            scene.pipes[count * 4] = middle * zoom + baseX;
            scene.pipes[count * 4 + 1] = half * zoom;
            scene.pipes[count * 4 + 2] = Math.min(gapTop, gapBottom);
            scene.pipes[count * 4 + 3] = Math.max(gapTop, gapBottom);
            count++;
        }
        scene.headTall = pipeKit.headHeight * zoom;
        scene.bodyShare = pipeKit.bodyWidth / Math.max(1f, pipeKit.headWidth);
        scene.birdX = birdX * zoom + baseX;
        scene.birdY = birdY * alongY + baseY;
        scene.birdSize = birdBitmaps[1].getWidth() * Math.abs(settingBirdSize) * 0.5f * zoom;
        scene.groundY = groundTopY() * alongY + baseY;
        scene.groundSide = flip;
        scene.unit = Math.max(0.5f, scale);
        long now = lastFrameTimeNanos == 0L ? lightAt : lastFrameTimeNanos / 1000L;
        scene.time = (float) (now % 3600000000L / 1000L) / 1000f;
        float step = Math.min(0.1f, Math.max(0f, (now - lightAt) / 1000000f));
        lightAt = now;
        float tile = bgDayBitmap.getWidth();
        float moved = lightBackX - backgroundX;
        if (moved < -tile * 0.5f) moved += tile;
        else if (moved > tile * 0.5f) moved -= tile;
        lightScroll = (lightScroll + moved) % (tile * 400f);
        lightBackX = backgroundX;
        float strip = groundBitmap.getWidth(), slid = lightGroundX - groundX;
        if (slid < -strip * 0.5f) slid += strip;
        else if (slid > strip * 0.5f) slid -= strip;
        lightGround = (lightGround + slid) % (strip * 400f);
        lightGroundX = groundX;
        float gaze = Math.max(-1f, Math.min(1f, (birdY - screenHeight * 0.42f) / (screenHeight * 0.36f)));
        if (gameState == GameState.HOME) gaze = 0.35f * (float) Math.sin(scene.time * 0.5f);
        lookSpeed += ((gaze - lightGaze) * 2.6f - lookSpeed * 3.2f) * Math.min(0.05f, step);
        lightGaze += lookSpeed * Math.min(0.05f, step);
        scene.tile = tile;
        scene.scroll = lightScroll;
        scene.groundScroll = lightGround;
        scene.look = lightGaze;

        boolean rainy = settingWeatherEffect == WEATHER_RAIN || settingWeatherEffect == WEATHER_STORM;
        float ease = 1f - (float) Math.exp(-step * 1.8f);
        if (lightFirst) ease = 1f;
        lightFirst = false;
        lightWet += ((rainy ? 1f : 0f) - lightWet) * ease;
        lightStorm += ((settingWeatherEffect == WEATHER_STORM ? 1f : 0f) - lightStorm) * ease;
        scene.wet = lightWet < 0.02f ? 0f : lightWet;
        scene.storm = lightStorm < 0.02f ? 0f : lightStorm;
        scene.snow = settingWeatherEffect == WEATHER_SNOW ? 1f : 0f;
        scene.wind = -0.10f - 0.13f * scene.storm - 0.03f * (float) Math.sin(scene.time * 0.7f);
        scene.heavy = weatherSystem.heavyRain;
        weatherSystem.describeBolts(scene, zoom, baseX, alongY, baseY);

        float night = nightBackground ? 1f : 0f, strength = 1f;
        if (wornSky != null) {
            readSky();
            night = clamp01((0.52f - skyBright) / 0.2f);
            scene.style = wornSky.effect;
            scene.phase = Skies.phase(wornSky.effect, pathClock);
            scene.plain = 0f;
        } else {
            skyFor = null;
            skyTint[0] = skyTint[1] = skyTint[2] = 1f;
            if (settingDynamicDayNightEnabled) {
                float amount = (float) (1 - Math.cos(dayNightCycleProgress * 2 * Math.PI)) / 2f;
                strength = clamp01(Math.abs(amount - 0.5f) * 5f);
                night = amount;
            }
            scene.style = -1;
            scene.phase = 0;
            scene.plain = 1f;
        }
        boolean moon = night > 0.5f;
        scene.nightArt = moon;
        scene.plainArt = moon ? unscaledBgNight : unscaledBgDay;
        scene.night = night;
        lightNight = night;
        scene.dim = wornSky != null ? night * 0.25f : moon ? 0.35f + 0.65f * strength : 0.55f * (1f - strength);
        scene.blur = blurShown;
        lightNight = night;
        scene.tone(lightLook, moon, night, strength, settingWeatherEffect == WEATHER_SNOW, flip < 0f, wornSky == null ? null : skyTint, skyLow, skyHigh);
        scene.bare = smokeCount == 0 && sparkCount == 0 && wornTrail == null && wornFlap == null && (wornCrash == null || crashAge >= 98f)
                && (!settingBirdTrailEnabled || trailCount == 0) && pipeElectrificationTimer <= 0 && !hatLoose && !settingShowHitboxes;
        scene.hitX = scene.birdX;
        scene.hitY = scene.birdY;
        scene.hitAge = lightHitAt == 0L ? 99f : Math.max(0f, (lastFrameTimeNanos - lightHitAt) / 1e9f);
        scene.hitPower = scene.hitAge < 2.4f ? lightHitPower : 0f;
    }

    private void readSky() {
        if (skyFor == wornSky) return;
        Bitmap art = Skies.far(wornSky.effect, 0);
        if (art == null || art.isRecycled()) return;
        skyFor = wornSky;
        float red = 0f, green = 0f, blue = 0f;
        for (int i = 0; i < 64; i++) {
            int color = art.getPixel((i % 8 * 2 + 1) * art.getWidth() / 16, (i / 8 * 2 + 1) * art.getHeight() / 24);
            red += Color.red(color) / 255f;
            green += Color.green(color) / 255f;
            blue += Color.blue(color) / 255f;
        }
        float most = Math.max(0.01f, Math.max(red, Math.max(green, blue)));
        skyBright = (red * 0.3f + green * 0.59f + blue * 0.11f) / 64f;
        for (int band = 0; band < 2; band++) {
            float[] into = band == 0 ? skyHigh : skyLow;
            int y = art.getHeight() * (band == 0 ? 6 : 148) / 256;
            float r = 0f, g = 0f, b = 0f;
            for (int i = 0; i < 12; i++) {
                int color = art.getPixel((i * 2 + 1) * art.getWidth() / 24, y);
                r += Color.red(color) / 3060f;
                g += Color.green(color) / 3060f;
                b += Color.blue(color) / 3060f;
            }
            into[0] = r;
            into[1] = g;
            into[2] = b;
        }
        skyTint[0] = red / most;
        skyTint[1] = green / most;
        skyTint[2] = blue / most;
    }

    private void drawView(Canvas canvas, boolean shaking) {
        if (shaking) canvas.drawColor(Color.BLACK);
        canvas.save();
        aimCamera(canvas, shaking);
        drawWorld(canvas, shaking);
        canvas.restore();
    }

    private void aimCamera(Canvas canvas, boolean shaking) {
        if (shaking) {
            float magnitude = currentShakeMagnitude * (shakeTimer / 0.5f);
            float xOffset = (drawRandom.nextFloat() - 0.5f) * 2 * magnitude;
            float yOffset = (drawRandom.nextFloat() - 0.5f) * 2 * magnitude;
            canvas.translate(xOffset, yOffset);
        }
        if (cameraZoom > 1.0f) {
            canvas.scale(cameraZoom, cameraZoom, birdX, birdY);
        }
        if (settingUpsideDownEnabled) {
            canvas.scale(1, -1, screenWidth / 2f, screenHeight / 2f);
        }
    }

    private static final class SoftBack {
        private static final float SHORT_SIDE = 168f;
        private static final int RADIUS = 3;
        private static final int BOX = RADIUS * 2 + 1;
        private static int[] shares;
        private final Bitmap[] pages = new Bitmap[2];
        private final Canvas[] pens = new Canvas[2];
        private int[] pixels, turned;
        private int wide, tall, page;
        private long drawnAt;
        private boolean failed;
        private Paint paint;
        private final RectF target = new RectF();

        boolean ready(GameView view) {
            if (failed || view.screenWidth <= 0 || view.screenHeight <= 0) return false;
            float shrink = Math.max(2f, Math.min(view.screenWidth, view.screenHeight) / SHORT_SIDE);
            int w = Math.max(8, Math.round(view.screenWidth / shrink)), h = Math.max(8, Math.round(view.screenHeight / shrink));
            if (w == wide && h == tall && pages[0] != null) return true;
            release();
            try {
                for (int i = 0; i < 2; i++) {
                    pages[i] = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                    pens[i] = new Canvas(pages[i]);
                }
                pixels = new int[w * h];
                turned = new int[w * h];
            } catch (OutOfMemoryError | RuntimeException e) {
                release();
                failed = true;
                return false;
            }
            if (shares == null) {
                int[] table = new int[256 * BOX];
                for (int i = 0; i < table.length; i++) table[i] = (i + RADIUS) / BOX;
                shares = table;
            }
            if (paint == null) {
                paint = new Paint();
                paint.setFilterBitmap(true);
            }
            wide = w;
            tall = h;
            drawnAt = 0L;
            return true;
        }

        void draw(Canvas canvas, GameView view, boolean withHud, boolean shaking, float amount) {
            long now = SystemClock.uptimeMillis();
            if (view.filmMode || now - drawnAt >= (amount >= 1f ? 32L : 15L) || drawnAt == 0L) {
                page = 1 - page;
                Canvas pen = pens[page];
                pen.save();
                pen.scale(wide / (float) view.screenWidth, tall / (float) view.screenHeight);
                view.drawView(pen, shaking);
                if (withHud) view.drawHud(pen);
                pen.restore();
                Bitmap art = pages[page];
                art.getPixels(pixels, 0, wide, 0, 0, wide, tall);
                for (int pass = 0; pass < 3; pass++) {
                    smooth(pixels, turned, wide, tall);
                    smooth(turned, pixels, tall, wide);
                }
                art.setPixels(pixels, 0, wide, 0, 0, wide, tall);
                drawnAt = now;
            }
            paint.setAlpha(Math.round(255f * clamp01(amount)));
            target.set(0f, 0f, view.screenWidth, view.screenHeight);
            canvas.drawBitmap(pages[page], null, target, paint);
        }

        private static void smooth(int[] from, int[] to, int width, int height) {
            int[] share = shares;
            int last = width - 1;
            for (int y = 0; y < height; y++) {
                int row = y * width;
                int first = from[row], end = from[row + last];
                int r = (first >> 16 & 0xFF) * (RADIUS + 1), g = (first >> 8 & 0xFF) * (RADIUS + 1), b = (first & 0xFF) * (RADIUS + 1);
                for (int x = 1; x <= RADIUS; x++) {
                    int color = x > last ? end : from[row + x];
                    r += color >> 16 & 0xFF;
                    g += color >> 8 & 0xFF;
                    b += color & 0xFF;
                }
                int out = y;
                for (int x = 0; x < width; x++, out += height) {
                    to[out] = 0xFF000000 | share[r] << 16 | share[g] << 8 | share[b];
                    int enter = x + RADIUS + 1 > last ? end : from[row + x + RADIUS + 1];
                    int leave = x < RADIUS ? first : from[row + x - RADIUS];
                    r += (enter >> 16 & 0xFF) - (leave >> 16 & 0xFF);
                    g += (enter >> 8 & 0xFF) - (leave >> 8 & 0xFF);
                    b += (enter & 0xFF) - (leave & 0xFF);
                }
            }
        }

        void release() {
            for (int i = 0; i < 2; i++) {
                pages[i] = null;
                pens[i] = null;
            }
            pixels = null;
            turned = null;
            wide = 0;
            tall = 0;
        }
    }

    private void drawWorld(Canvas canvas, boolean shaking) {
        drawBackground(canvas);

        if (settingWeatherEffect > 0) weatherSystem.drawBack(canvas);
        drawActors(canvas, shaking);
        if (settingWeatherEffect > 0) drawWeatherFront(canvas);
    }

    private void drawWeatherFront(Canvas canvas) {
        weatherSystem.drawFront(canvas);
        weatherSystem.drawLightingOverlay(canvas);
    }

    private void drawActors(Canvas canvas, boolean shaking) {
        boolean pipesHidden = gameState == GameState.HOME
                || (gameState == GameState.TRANSITION_TO_WAITING && isFadingOut);
        if (!pipesHidden) drawPipes(canvas, shaking);

        if (inkLit) light.steady(true);
        drawGround(canvas);
        if (inkLit) light.steady(false);

        for (int i = 0; i < smokeCount; i++) {
            SmokeParticle particle = smokeParticles[i];
            smokePaint.setAlpha((int) (particle.alpha * 255));
            smokeDestRect.set(particle.x - particle.radius, particle.y - particle.radius,
                    particle.x + particle.radius, particle.y + particle.radius);
            canvas.drawBitmap(smokeBitmap, null, smokeDestRect, smokePaint);
        }

        drawWornTrail(canvas);
        drawBirdTrail(canvas);
        drawWornFlaps(canvas);
        drawBird(canvas);
        drawWornCrash(canvas);
        if (settingShowHitboxes) drawHitboxes(canvas, !pipesHidden);

        for (int i = 0; i < sparkCount; i++) {
            sparkParticles[i].draw(canvas, sparkPaint);
        }
    }

    private void drawHitboxes(Canvas canvas, boolean withPipes) {
        hitboxPaint.setStrokeWidth(Math.max(2f, scale * 0.5f));
        canvas.drawRect(birdRect.left, birdRect.top, birdRect.right, birdRect.bottom, hitboxPaint);
        if (!withPipes) return;
        float groundTop = groundTopY();
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            float reach = pipe.width * Math.max(1f, settingPipeWidth);
            if (pipe.x + reach < 0 || pipe.x - reach > screenWidth) continue;
            drawHitbox(canvas, pipe.getTopHeadRect(settingPipeWidth), groundTop);
            drawHitbox(canvas, pipe.getTopBodyRect(settingPipeWidth), groundTop);
            drawHitbox(canvas, pipe.getBottomHeadRect(pipeGap, settingPipeWidth), groundTop);
            drawHitbox(canvas, pipe.getBottomBodyRect(pipeGap, settingPipeWidth), groundTop);
        }
    }

    private void drawHitbox(Canvas canvas, Rect rect, float groundTop) {
        float top = Math.max(rect.top, -screenHeight);
        float bottom = Math.min(rect.bottom, groundTop);
        if (bottom > top) canvas.drawRect(rect.left, top, rect.right, bottom, hitboxPaint);
    }

    private void drawFps(Canvas canvas) {
        float digitHeight = smallNumberBitmaps[0].getHeight() * FPS_DIGIT_SCALE;
        float digitWidth = smallNumberBitmaps[0].getWidth() * FPS_DIGIT_SCALE;
        float right = safeInsetLeft + cornerMargin + digitWidth * 3f;
        float bottom = systemBarTop + cornerMargin + digitHeight;
        if (gameState == GameState.HOME && !coinOpen && !boardOpen && !coinButtonRect.isEmpty()) {
            bottom += Math.max(coinButtonRect.bottom, twistChipRect.isEmpty() ? 0 : twistChipRect.bottom) - systemBarTop;
        }
        drawDigitsRightAligned(canvas, shownFps, right, bottom, smallNumberBitmaps, FPS_DIGIT_SCALE, fpsPaint);
    }

    private void countFrames(long now) {
        long spent = now - fpsSince;
        if (fpsSince != 0L && spent >= 0L && spent < (long) (FPS_REFRESH_SEC * 1e9f)) return;
        int painted = light != null && light.lit() ? light.frames() : -1;
        if (fpsSince != 0L && spent > 0L) {
            int seen = drawnFrames;
            if (painted >= 0 && fpsLightStart >= 0 && blurShown < 0.99f && !coinsCover()) seen = Math.min(seen, painted - fpsLightStart);
            shownFps = Math.max(0, Math.min(999, Math.round(seen * 1e9f / spent)));
            if (settingShowFps) updateFpsColor();
        }
        fpsSince = now;
        fpsLightStart = painted;
        drawnFrames = 0;
    }

    private float displayRefreshRate() {
        Display display = getDisplay();
        float rate = display != null ? display.getRefreshRate() : FALLBACK_REFRESH_RATE;
        return rate >= 1f && rate <= 1000f ? rate : FALLBACK_REFRESH_RATE;
    }

    private float targetFrameRate() {
        float refresh = displayRefreshRate();
        return settingFrameLimit > 0 ? Math.min(refresh, settingFrameLimit) : refresh;
    }

    private void updateFpsColor() {
        float target = targetFrameRate();
        int color = shownFps >= target * FPS_GOOD_SHARE ? FPS_COLOR_GOOD
                : shownFps >= target * FPS_OK_SHARE ? FPS_COLOR_OK : FPS_COLOR_BAD;
        if (color == fpsColor) return;
        fpsColor = color;
        fpsPaint.setColorFilter(color == FPS_COLOR_GOOD ? fpsGoodFilter : color == FPS_COLOR_OK ? fpsOkFilter : fpsBadFilter);
    }

    private void drawBackground(Canvas canvas) {
        int samples = motionSamples(backgroundBlurLength);
        if (wornSky != null && drawWornSky(canvas, samples)) return;
        if (!settingDynamicDayNightEnabled) {
            drawExposedBackground(canvas, nightBackground ? bgNightBitmap : bgDayBitmap, samples);
            return;
        }

        float nightAmount = (float) (1 - Math.cos(dayNightCycleProgress * 2 * Math.PI)) / 2;
        int nightAlpha = Math.max(0, Math.min(255, (int) (nightAmount * 255)));
        if (nightAlpha < 255) drawExposedBackground(canvas, bgDayBitmap, samples);
        if (nightAlpha == 255) {
            drawExposedBackground(canvas, bgNightBitmap, samples);
        } else if (nightAlpha > 0 && samples > 1) {
            canvas.saveLayerAlpha(null, nightAlpha);
            drawExposedBackground(canvas, bgNightBitmap, samples);
            canvas.restore();
        } else if (nightAlpha > 0) {
            nightBgPaint.setAlpha(nightAlpha);
            drawBackgroundTiles(canvas, bgNightBitmap, nightBgPaint, 0f);
        }
    }

    private boolean drawWornSky(Canvas canvas, int samples) {
        Bitmap far = Skies.far(wornSky.effect, Skies.phase(wornSky.effect, pathClock));
        if (far == null) return false;
        float tile = bgDayBitmap.getWidth();
        for (int sample = 0; sample < samples; sample++) {
            pixelPaint.setAlpha(255 / (sample + 1));
            skyTiles(canvas, far, tile, backgroundX + samplePosition(sample, samples) * backgroundBlurLength);
        }
        pixelPaint.setAlpha(255);
        Bitmap near = Skies.near(wornSky.effect);
        if (near != null) skyTiles(canvas, near, tile, backgroundX * 2f);
        return true;
    }

    private void skyTiles(Canvas canvas, Bitmap art, float tile, float offset) {
        float start = offset % tile;
        if (start > 0) start -= tile;
        for (float x = start; x < screenWidth; x += tile) {
            pipeDestRect.set(x, 0f, x + tile, screenHeight);
            canvas.drawBitmap(art, null, pipeDestRect, pixelPaint);
        }
    }

    private void drawExposedBackground(Canvas canvas, Bitmap bitmap, int samples) {
        for (int sample = 0; sample < samples; sample++) {
            pixelPaint.setAlpha(255 / (sample + 1));
            drawBackgroundTiles(canvas, bitmap, pixelPaint, samplePosition(sample, samples) * backgroundBlurLength);
        }
        pixelPaint.setAlpha(255);
    }

    private void drawBackgroundTiles(Canvas canvas, Bitmap bitmap, Paint paint, float shift) {
        float tileWidth = bitmap.getWidth();
        float startX = (backgroundX + shift) % tileWidth;
        if (startX > 0) startX -= tileWidth;
        for (float x = startX; x < screenWidth; x += tileWidth) {
            canvas.drawBitmap(bitmap, x, 0, paint);
        }
    }

    private void goldStripes(Canvas canvas, float left, float right, float top, float bottom) {
        if (bottom <= top) return;
        float period = goldenShinePeriod / 2f, wide = period / 14f;
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        lookPaint.setXfermode(goldenPipePaint.getXfermode());
        for (float x = left; x < right; x += wide) {
            float end = Math.min(right, x + wide), at = ((x + end) / 2f - goldenShineOffset) % period / period;
            if (at < 0f) at += 1f;
            float shine = 1f - Math.abs(at * 2f - 1f);
            lookPaint.setColor(Color.argb((int) (150f * shine), 255, 215 + (int) (40f * shine), (int) (100f * shine)));
            canvas.drawRect(x, top, end, bottom, lookPaint);
        }
        lookPaint.setXfermode(null);
    }

    private void drawPipes(Canvas canvas, boolean shaking) {
        float margin = shaking ? Math.abs(currentShakeMagnitude) * 3f : 0f;
        float worldTop = -margin - 1f;
        float groundTop = groundTopY();
        int samples = motionSamples(pipeBlurLength);
        boolean blurred = samples > 1;
        float reach = blurred ? pipeBlurLength / 2f : 0f;
        boolean shineReady = false;

        if (blurred) canvas.saveLayer(-margin, worldTop, screenWidth + margin, groundTop, null);

        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            float visualWidth = pipe.width * settingPipeWidth;
            float left = pipe.x - (visualWidth - pipe.width) / 2f;
            float right = left + visualWidth;
            if (right + reach < -margin || left - reach > screenWidth + margin) continue;

            float topY = pipe.getTopPipeY();
            float bottomY = pipe.getBottomPipeY(pipeGap);
            Paint paint = pipe.pipePaint;
            Shop.Item style = pipe.isGolden ? null : wornPipe;
            if (style != null) {
                if (pipeStylePaint == null) pipeStylePaint = newPixelPaint();
                paint = pipeStylePaint;
            }

            if (blurred) paint.setXfermode(additiveXfermode);
            for (int sample = 0; sample < samples; sample++) {
                float shift = samplePosition(sample, samples) * pipeBlurLength;
                if (blurred) paint.setAlpha(sampleAlpha(255, sample, samples));
                if (style != null) drawStyledPipes(canvas, style, paint, left + shift, right + shift, topY + pipe.height, bottomY, pipe.height);
                else drawPipePair(canvas, paint, left + shift, right + shift, topY, bottomY, pipe.height, worldTop, groundTop);
            }
            if (blurred) {
                paint.setXfermode(null);
                paint.setAlpha(255);
            }

            if (pipe.isGolden) {
                if (!shineReady) {
                    gradientMatrix.setTranslate(goldenShineOffset, 0);
                    goldenPipeShader.setLocalMatrix(gradientMatrix);
                    shineReady = true;
                }
                if (inkLit) {
                    goldStripes(canvas, left - reach, right + reach, Math.max(worldTop, topY), topY + pipe.height);
                    goldStripes(canvas, left - reach, right + reach, bottomY, Math.min(groundTop, bottomY + pipe.height));
                } else {
                    pipeDestRect.set(left - reach, topY, right + reach, topY + pipe.height);
                    canvas.drawRect(pipeDestRect, goldenPipePaint);
                    pipeDestRect.set(left - reach, bottomY, right + reach, bottomY + pipe.height);
                    canvas.drawRect(pipeDestRect, goldenPipePaint);
                }
            }
        }

        if (blurred) canvas.restore();

        if (pipeElectrificationTimer <= 0) return;
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            float visualWidth = pipe.width * settingPipeWidth;
            float left = pipe.x - (visualWidth - pipe.width) / 2f;
            if (left + visualWidth < -margin || left > screenWidth + margin) continue;
            drawPipeElectricity(canvas, left, pipe.getTopPipeY(), visualWidth, pipe.height);
            drawPipeElectricity(canvas, left, pipe.getBottomPipeY(pipeGap), visualWidth, pipe.height);
        }
    }

    private void drawStyledPipes(Canvas canvas, Shop.Item style, Paint paint, float left, float right, float topMouth, float bottomMouth, float height) {
        int phase = Scenery.pipePhase(style.effect, pathClock);
        float reach = height * Scenery.PIPE_TALL / Scenery.PIPE_FULL;
        Bitmap art = Scenery.pipe(style.effect, true, phase);
        if (art != null) {
            pipeDestRect.set(left, topMouth - reach, right, topMouth);
            canvas.drawBitmap(art, null, pipeDestRect, paint);
        }
        art = Scenery.pipe(style.effect, false, phase);
        if (art != null) {
            pipeDestRect.set(left, bottomMouth, right, bottomMouth + reach);
            canvas.drawBitmap(art, null, pipeDestRect, paint);
        }
    }

    private void drawPipePair(Canvas canvas, Paint paint, float left, float right, float topY, float bottomY,
                              float height, float worldTop, float groundTop) {
        Bitmap up = inkLit ? unscaledPipeGreen : pipeUpBitmap, down = inkLit ? unscaledPipeDown : pipeDownBitmap;
        int bitmapWidth = up.getWidth();
        int bitmapHeight = up.getHeight();

        pipeDestRect.set(left, topY, right, topY + height);
        canvas.drawBitmap(down, null, pipeDestRect, paint);
        if (topY > worldTop) {
            pipeEdgeSrcRect.set(0, 0, bitmapWidth, 1);
            pipeDestRect.set(left, worldTop, right, topY);
            canvas.drawBitmap(down, pipeEdgeSrcRect, pipeDestRect, paint);
        }

        pipeDestRect.set(left, bottomY, right, bottomY + height);
        canvas.drawBitmap(up, null, pipeDestRect, paint);
        if (bottomY + height < groundTop) {
            pipeEdgeSrcRect.set(0, bitmapHeight - 1, bitmapWidth, bitmapHeight);
            pipeDestRect.set(left, bottomY + height, right, groundTop + 1f);
            canvas.drawBitmap(up, pipeEdgeSrcRect, pipeDestRect, paint);
        }
    }

    private void drawPipeElectricity(Canvas canvas, float x, float y, float w, float h) {
        float startY = Math.max(y, 0f);
        float endY = Math.min(y + h, screenHeight);
        if (endY <= startY || w <= 0) return;

        for (int strand = 0; strand < 3; strand++) {
            int count = 0;
            float cx = x + (drawRandom.nextFloat() * w);
            float cy = startY;
            while (cy < endY && count + 4 <= electricityPoints.length) {
                float nextY = cy + (drawRandom.nextInt(40) + 10) * fxScale;
                float nextX = Math.max(x, Math.min(x + w, cx + (drawRandom.nextInt(30) - 15) * fxScale));
                electricityPoints[count++] = cx;
                electricityPoints[count++] = cy;
                electricityPoints[count++] = nextX;
                electricityPoints[count++] = nextY;
                cx = nextX;
                cy = nextY;
            }
            canvas.drawLines(electricityPoints, 0, count, electricityGlowPaint);
            canvas.drawLines(electricityPoints, 0, count, electricityPipePaint);
        }
    }

    private void drawGround(Canvas canvas) {
        float groundDrawWidth = groundBitmap.getWidth();
        float groundTop = groundTopY();
        int samples = motionSamples(groundBlurLength);
        Bitmap land = wornLand == null ? null : Scenery.land(wornLand.effect, Scenery.landPhase(wornLand.effect, pathClock));
        if (land == null) land = inkLit ? unscaledLand : groundBitmap;

        for (int sample = 0; sample < samples; sample++) {
            float startGroundX = (groundX + samplePosition(sample, samples) * groundBlurLength) % groundDrawWidth;
            if (startGroundX > 0) startGroundX -= groundDrawWidth;

            pixelPaint.setAlpha(255 / (sample + 1));
            for (float x = startGroundX; x < screenWidth; x += groundDrawWidth) {
                groundDestRect.set(x, groundTop, x + groundDrawWidth, screenHeight);
                canvas.drawBitmap(land, null, groundDestRect, pixelPaint);
            }
        }
        pixelPaint.setAlpha(255);
    }

    private ColorFilter hueFilter(float hue) {
        int index = (int) (hue / 360f * HUE_FILTER_STEPS) % HUE_FILTER_STEPS;
        if (index < 0) index += HUE_FILTER_STEPS;
        ColorFilter filter = hueFilters[index];
        if (filter == null) {
            colorMatrix.setRotate(2, index * (360f / HUE_FILTER_STEPS));
            filter = LightScene.teach(new ColorMatrixColorFilter(colorMatrix), colorMatrix.getArray());
            hueFilters[index] = filter;
        }
        return filter;
    }

    private static final int TRAIL_SAMPLES = 40;
    private static final float TRAIL_STEP = 0.03f;
    private static final float CRASH_SHOW_SEC = 1.7f;
    private static final int[] RIBBON = {0xFFFF5A5A, 0xFFFF9A3C, 0xFFFFE45C, 0xFF6FD84A, 0xFF4AB4FF, 0xFFA86BFF};
    private static final int[] SUNSET_RIBBON = {0xFFFFE45C, 0xFFFFB04A, 0xFFFF7A5A, 0xFFE0508A, 0xFF8A4AC0};
    private static final int[] OCEAN_RIBBON = {0xFFFFFFFF, 0xFF9CE8FA, 0xFF4AC0F0, 0xFF2A80D8, 0xFF1E4CA8};
    private static final int[] SHERBET_RIBBON = {0xFFFFB0D8, 0xFFFFD0A8, 0xFFFFF0A0, 0xFFB8F0C0, 0xFFB0D8FF};
    private static final int[] GOLD_RIBBON = {0xFFFFF0A8, 0xFFFFD23C, 0xFFF5B42A, 0xFFC9781C};
    private Shop.Item wornSkin, wornHat, wornTrail, wornCrash, wornFlap, wornPipe, wornLand, wornScore, wornSky;
    private float lookFall = 1f;
    private boolean settingMenuBlur;
    private float blurShown, panelRise;
    private final SoftBack[] softBack = {new SoftBack(), new SoftBack()};
    private int warmed;
    private Paint pipeStylePaint;
    private Shop.Item echoSkin;
    private float styledHatLift;
    private final float[] pathX = new float[TRAIL_SAMPLES], pathY = new float[TRAIL_SAMPLES], pathTime = new float[TRAIL_SAMPLES], pathTravel = new float[TRAIL_SAMPLES];
    private int pathCount, pathNext, pathId;
    private float pathClock, pathDistance, pathSince;
    private final float[] trailX = new float[TRAIL_SAMPLES], trailY = new float[TRAIL_SAMPLES], trailAge = new float[TRAIL_SAMPLES];
    private final int[] trailId = new int[TRAIL_SAMPLES];
    private float crashAge = 99f, crashX, crashY;

    private void loadBirdLook() {
        String[] look = settingShowCoins ? Leaderboard.birdLook(getContext()) : new String[Shop.KINDS.length()];
        wornSkin = Shop.item(look[Shop.SKIN]);
        wornHat = Shop.item(look[Shop.HAT]);
        wornTrail = Shop.item(look[Shop.TRAIL]);
        wornCrash = Shop.item(look[Shop.CRASH]);
        wornFlap = Shop.item(look[Shop.FLAP]);
        Shop.Item pipe = Shop.item(look[Shop.PIPE]), land = Shop.item(look[Shop.LAND]), digits = Shop.item(look[Shop.SCORE]), sky = Shop.item(look[Shop.SKY]);
        if (pipe != wornPipe || land != wornLand || digits != wornScore || sky != wornSky) warmed = 0;
        wornSky = sky;
        wornPipe = pipe;
        wornLand = land;
        wornScore = digits;
    }

    private void drawStyledBird(Canvas canvas, Shop.Item skin, Shop.Item hat, float x, float y, float pixel, int frame, float rotation, float alpha, float time) {
        if (spritePaint == null) {
            spritePaint = new Paint();
            spritePaint.setFilterBitmap(false);
        }
        Bitmap art = skin == null ? unscaledAllBirdBitmaps[plainBird >= 0 ? plainBird : currentBirdColor][frame] : BirdArt.skin(skin.effect, frame, BirdArt.phase(skin.effect, time));
        if (art == null) return;
        spritePaint.setAlpha(Math.round(255f * clamp01(boardAlpha * alpha)));
        float left = snap(x - BirdArt.WIDE * pixel / 2f), top = snap(y - BirdArt.TALL * pixel / 2f);
        if (rotation != 0f) {
            canvas.save();
            canvas.rotate(rotation, x, y);
        }
        boardShape.set(left, top, left + BirdArt.WIDE * pixel, top + BirdArt.TALL * pixel);
        canvas.drawBitmap(art, null, boardShape, spritePaint);
        Bitmap cap = hat == null ? null : BirdArt.hat(hat.effect, time);
        if (cap != null) {
            int[] at = BirdArt.HAT_AT[hat.effect];
            float bob = (hat.effect == BirdArt.FLOATING ? snap((float) Math.sin(time * 4f) * pixel * 0.6f) : 0f) - (BirdArt.HAT_SNUG[hat.effect] ? 0f : snap(styledHatLift * pixel));
            boardShape.set(left + at[0] * pixel, top + at[1] * pixel + bob, left + (at[0] + cap.getWidth()) * pixel, top + (at[1] + cap.getHeight()) * pixel + bob);
            canvas.drawBitmap(cap, null, boardShape, spritePaint);
        }
        if (rotation != 0f) canvas.restore();
    }

    private void warmArt() {
        if (warmed >= Scenery.PHASES) return;
        float time = (warmed + 0.5f) / 8f;
        if (wornPipe != null) {
            int phase = Scenery.pipePhase(wornPipe.effect, time);
            Scenery.pipe(wornPipe.effect, true, phase);
            Scenery.pipe(wornPipe.effect, false, phase);
        }
        if (wornSky != null) {
            Skies.far(wornSky.effect, warmed % Skies.PHASES);
            Skies.near(wornSky.effect);
        }
        if (wornLand != null) Scenery.land(wornLand.effect, Scenery.landPhase(wornLand.effect, (warmed + 0.5f) / 6f));
        if (wornScore != null) {
            int phase = Scenery.digitPhase(wornScore.effect, (warmed + 0.5f) / 9f);
            for (int i = 0; i < 10; i++) Scenery.digit(wornScore.effect, i, phase, unscaledNumberBitmaps[i]);
        }
        warmed++;
    }

    private void clearBirdPath() {
        pathClock = 0f;
        pathCount = 0;
        pathNext = 0;
        pathSince = TRAIL_STEP;
        pathDistance = 0f;
        crashAge = 99f;
        Arrays.fill(flapTime, -99f);
        hatLift = 0f;
        hatSpeed = 0f;
        hatPress = 0f;
        hatLoose = false;
        scorePop = 9f;
        scorePopFor = 0;
    }

    private void stepBirdLook(float dt) {
        pathClock += dt;
        warmArt();
        if (crashAge < 99f) crashAge = Math.min(98f, crashAge + dt);
        stepHat(dt);
        scorePop = Math.min(9f, scorePop + dt);
        if (score != scorePopFor) {
            if (score > scorePopFor) scorePop = 0f;
            scorePopFor = score;
        }
        if (gameState == GameState.GAME_OVER || gameState == GameState.PANEL_SLIDING) return;
        pathDistance += pipeSpeedPerSec * dt;
        if (wornTrail == null) return;
        pathSince += dt;
        if (pathSince < TRAIL_STEP) return;
        pathSince = Math.min(TRAIL_STEP, pathSince - TRAIL_STEP);
        pathX[pathNext] = birdX;
        pathY[pathNext] = birdY;
        pathTime[pathNext] = pathClock;
        pathTravel[pathNext] = pathDistance;
        pathNext = (pathNext + 1) % TRAIL_SAMPLES;
        pathCount = Math.min(TRAIL_SAMPLES, pathCount + 1);
        pathId = (pathId + 1) & 0xFFFFFF;
    }

    private void drawWornTrail(Canvas canvas) {
        if (wornTrail == null || pathCount == 0) return;
        for (int k = 0; k < pathCount; k++) {
            int at = (pathNext - 1 - k + TRAIL_SAMPLES * 2) % TRAIL_SAMPLES;
            trailX[k] = pathX[at] - (pathDistance - pathTravel[at]);
            trailY[k] = pathY[at];
            trailAge[k] = Math.max(0f, pathClock - pathTime[at]);
            trailId[k] = pathId - k;
        }
        float keep = boardAlpha;
        ensureBoardPaints();
        boardAlpha = settingGhostModeEnabled ? 0.6f : 1f;
        float pixel = Math.max(1f, birdBitmaps[1].getWidth() * Math.abs(settingBirdSize) / BirdArt.WIDE);
        lookFall = settingUpsideDownEnabled ? -1f : 1f;
        echoSkin = wornSkin;
        drawTrail(canvas, wornTrail, pathCount, pixel, pathClock);
        lookFall = 1f;
        boardAlpha = keep;
    }

    private void demoTrail(Canvas canvas, Shop.Item item, float x, float y, float sway, float speed, float pixel, float time) {
        int newest = (int) (time / TRAIL_STEP);
        for (int k = 0; k < TRAIL_SAMPLES; k++) {
            float born = (newest - k) * TRAIL_STEP;
            float age = time - born;
            trailAge[k] = age;
            trailX[k] = x - speed * age;
            trailY[k] = y + demoSway(born) * sway;
            trailId[k] = newest - k;
        }
        drawTrail(canvas, item, TRAIL_SAMPLES, pixel, time);
    }

    private static float demoSway(float time) {
        float t = (time % 0.7f + 0.7f) % 0.7f / 0.7f;
        return 4f * (t - 0.5f) * (t - 0.5f) * 2f - 1f;
    }

    private static float demoBeat(float time) {
        return (time % DEMO_BEAT_SEC + DEMO_BEAT_SEC) % DEMO_BEAT_SEC / DEMO_BEAT_SEC;
    }

    private static float demoTilt(float time) {
        float beat = demoBeat(time);
        if (beat < 0.2f) {
            float t = beat / 0.2f;
            return 12f - 26f * t * t * (3f - 2f * t);
        }
        if (beat < 0.5f) return -14f;
        float t = (beat - 0.5f) / 0.5f;
        return -14f + 26f * t * t * (3f - 2f * t);
    }

    private static int demoWing(float time) {
        float beat = demoBeat(time);
        return beat < 0.6f ? DEMO_WINGS[(int) (beat / 0.6f * DEMO_WINGS.length) % DEMO_WINGS.length] : 1;
    }

    private static float demoHatLift(float time) {
        float beat = demoBeat(time);
        return beat < 0.15f ? 1.4f * (1f - beat / 0.15f) : 1.4f * clamp01((beat - 0.55f) / 0.45f);
    }

    private void block(Canvas canvas, float x, float y, float size, int color, float alpha) {
        if (alpha <= 0.01f || size <= 0f) return;
        lookPaint.setColor(faded(scaleAlpha(color, Math.min(1f, alpha))));
        float left = Math.round(x - size / 2f), top = Math.round(y - size / 2f), side = Math.max(1f, Math.round(size));
        canvas.drawRect(left, top, left + side, top + side, lookPaint);
    }

    private void drawTrail(Canvas canvas, Shop.Item item, int count, float p, float time) {
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        float tail = trailX[Math.min(count - 1, 4)] > trailX[0] ? -6f * p : 6f * p;
        int effect = item.effect;
        if (effect == 17) {
            for (int k = Math.min(count - 1, 21); k >= 3; k -= 3) {
                float life = 1f - trailAge[k] / 0.72f;
                if (life > 0f) drawStyledBird(canvas, echoSkin, null, trailX[k], trailY[k], p, trailId[k] / 3 % 3, 0f, life * 0.55f, time);
            }
            return;
        }
        if (effect == 10 || effect == 11 || effect == 13 || effect >= 20) {
            int[] bands = effect == 10 ? RIBBON : effect == 13 ? GOLD_RIBBON : effect == 20 ? SUNSET_RIBBON : effect == 21 ? OCEAN_RIBBON : effect == 22 ? SHERBET_RIBBON : null;
            for (int k = Math.min(count, 32) - 2; k >= 0; k--) {
                float right = Math.round(trailX[k] - tail), left = Math.round(trailX[k + 1] - tail);
                if (left > right) {
                    float swap = left;
                    left = right;
                    right = swap;
                }
                float life = clamp01(1f - trailAge[k] / 0.95f);
                if (life <= 0f) continue;
                float wave = ((trailId[k] / 4) % 2 == 0 ? 0.5f : -0.5f) * p;
                if (bands != null) {
                    float high = (effect == 10 ? 1.35f : effect == 13 ? 1.7f : 1.5f) * p;
                    float top = trailY[k] - high * bands.length / 2f + wave;
                    for (int i = 0; i < bands.length; i++) {
                        lookPaint.setColor(faded(scaleAlpha(bands[i], Math.min(1f, life * 2.2f))));
                        canvas.drawRect(left, Math.round(top + i * high), right, Math.round(top + (i + 1) * high), lookPaint);
                    }
                } else {
                    float half = (1f + 3.4f * life * life) * p;
                    lookPaint.setColor(faded(scaleAlpha(item.color, life * 0.55f)));
                    canvas.drawRect(left, Math.round(trailY[k] - half), right, Math.round(trailY[k] + half), lookPaint);
                    lookPaint.setColor(faded(scaleAlpha(item.second, life)));
                    canvas.drawRect(left, Math.round(trailY[k] - half * 0.4f), right, Math.round(trailY[k] + half * 0.4f), lookPaint);
                }
                if ((effect == 11 || effect == 13) && trailId[k] % 5 == 0) {
                    float spark = 0.5f + 0.5f * (float) Math.sin(time * 9f + trailId[k]);
                    drawSprite(canvas, SP_SPARK, left, trailY[k] + (lookHash(trailId[k], 3) - 0.5f) * 11f * p, 5f * p, spark * life);
                }
            }
            return;
        }
        if (effect == 12) {
            int tick = (int) (time * 16f);
            for (int layer = 0; layer < 2; layer++) {
                float thick = layer == 0 ? 3f * p : p;
                lookPaint.setColor(faded(layer == 0 ? item.color : Color.WHITE));
                for (int k = 0; k + 3 < count && trailAge[k] < 0.6f; k += 3) {
                    float x0 = trailX[k] - tail, x1 = trailX[k + 3] - tail;
                    float y0 = trailY[k] + (k == 0 ? 0f : (lookHash(tick * 13 + k, 5) - 0.5f) * 9f * p);
                    float y1 = trailY[k + 3] + (lookHash(tick * 13 + k + 3, 5) - 0.5f) * 9f * p;
                    lookPaint.setAlpha(Math.round(255f * boardAlpha * clamp01(1.2f - trailAge[k] * 2f) * (layer == 0 ? 0.6f : 1f)));
                    float middle = (x0 + x1) / 2f;
                    canvas.drawRect(Math.min(x0, middle), Math.round(y0 - thick / 2f), Math.max(x0, middle), Math.round(y0 + thick / 2f), lookPaint);
                    canvas.drawRect(Math.round(middle - thick / 2f), Math.min(y0, y1) - thick / 2f, Math.round(middle + thick / 2f), Math.max(y0, y1) + thick / 2f, lookPaint);
                    canvas.drawRect(Math.min(x1, middle), Math.round(y1 - thick / 2f), Math.max(x1, middle), Math.round(y1 + thick / 2f), lookPaint);
                }
            }
            return;
        }
        for (int k = count - 1; k >= 0; k--) {
            int id = trailId[k];
            float age = trailAge[k];
            float life = 1f - age / 1.05f;
            if (life <= 0f) continue;
            float jitter = lookHash(id, 9) - 0.5f;
            float x = trailX[k] - tail;
            float y = trailY[k] + jitter * 7f * p;
            float show = Math.min(1f, life * 2f);
            switch (effect) {
                case 0:
                    if (id % 4 == 0) block(canvas, x, y + 2f * p, (4.5f - 3f * age) * p, item.color, life * 0.9f);
                    break;
                case 1:
                    if (id % 5 == 0) drawSprite(canvas, SP_BUBBLE, x, y - age * 16f * p * lookFall, (id % 2 == 0 ? 10f : 5f) * p, show);
                    break;
                case 2:
                    if (id % 6 == 0) drawSprite(canvas, SP_HEART, x, y - age * 7f * p * lookFall, 5f * p, show);
                    break;
                case 3:
                    if (id % 2 == 0) drawSprite(canvas, SP_SPARK, x, y + jitter * 6f * p, 5f * p, show * (0.35f + 0.65f * Math.abs((float) Math.sin(time * 8f + id))));
                    break;
                case 4:
                    if (id % 7 == 0) drawSprite(canvas, SP_NOTE, x, y - age * 6f * p * lookFall + (float) Math.sin(age * 7f + id) * 2f * p, 5f * p, show);
                    break;
                case 5:
                    if (id % 6 == 0) drawSprite(canvas, SP_FEATHER, x + (float) Math.sin(age * 6f + id) * 2f * p, y + age * 12f * p * lookFall, 9f * p, show);
                    break;
                case 6:
                    if (id % 6 == 0) drawSprite(canvas, SP_SNOW, x, y + age * 9f * p * lookFall, 5f * p, show);
                    else if (id % 2 == 0) block(canvas, x + (float) Math.sin(age * 5f + id) * p, y + age * 14f * p * lookFall, 1.5f * p, Color.WHITE, show);
                    break;
                case 7:
                    if (id % 2 == 0) block(canvas, x, y + (age * age * 26f * p - age * 8f * p) * lookFall, 2f * p, CONFETTI[(id & 0xFFFF) % CONFETTI.length], show);
                    break;
                case 8:
                    if (id % 7 == 0) {
                        canvas.save();
                        canvas.scale(Math.max(0.25f, Math.round(Math.abs(Math.cos(age * 8f + id)) * 4f) / 4f), 1f, x, y);
                        drawSprite(canvas, SP_PCOIN, x, y + (age * age * 22f * p - age * 9f * p) * lookFall, 9f * p, show);
                        canvas.restore();
                    }
                    break;
                case 9: {
                    float heat = clamp01(1f - age / 0.6f);
                    if (heat <= 0f) break;
                    int color = heat > 0.7f ? 0xFFFFF0A0 : heat > 0.45f ? 0xFFFFB43B : heat > 0.2f ? 0xFFFF6A1A : 0xFF8A3A2A;
                    block(canvas, x, y - age * 9f * p * lookFall, (1.5f + 4f * heat) * p, color, 0.95f);
                    break;
                }
                case 15:
                    if (id % 5 == 0) {
                        canvas.save();
                        canvas.rotate((int) (age * 6f + id) % 4 * 18f - 27f, x, y);
                        drawSprite(canvas, SP_PSTAR, x, y + jitter * 5f * p, 5f * p, show);
                        canvas.restore();
                    }
                    break;
                case 16:
                    if (id % 2 == 0) {
                        block(canvas, x, trailY[k] + jitter * 2.5f * p + p, (3f + 5f * Math.min(1f, age * 2f)) * p, item.second, life * 0.6f);
                        block(canvas, x, trailY[k] + jitter * 2.5f * p, (2.5f + 4f * Math.min(1f, age * 2f)) * p, item.color, life * 0.9f);
                    }
                    break;
                case 18:
                    if (id % 9 == 0) {
                        float flutter = (float) Math.sin(age * 7f + id) * 4f * p;
                        drawSprite(canvas, SP_FLY + (int) (age * 11f + id) % 2, x, y + flutter - age * 7f * p * lookFall, 5f * p, show);
                    }
                    break;
                case 19:
                    if (id % 2 == 0) {
                        float drop = y + age * age * 40f * p * lookFall;
                        block(canvas, x, drop, 1.8f * p, id % 4 == 0 ? item.color : item.second, show);
                        block(canvas, x, drop - 1.4f * p * lookFall, p, item.second, show);
                    }
                    break;
                default: {
                    int leaf = (id & 0xFFFF) % 3;
                    if (id % 4 == 0) block(canvas, x + (float) Math.sin(age * 5f + id) * 2.5f * p, y + age * 11f * p * lookFall, 2f * p, leaf == 0 ? item.color : leaf == 1 ? item.second : 0xFFFFFFFF, show);
                    break;
                }
            }
        }
    }

    private void drawWornCrash(Canvas canvas) {
        if (wornCrash == null || crashAge >= 98f) return;
        float keep = boardAlpha;
        ensureBoardPaints();
        boardAlpha = 1f;
        float pixel = Math.max(1f, birdBitmaps[1].getWidth() / (float) BirdArt.WIDE);
        boolean circling = wornCrash.effect == 5;
        lookFall = settingUpsideDownEnabled ? -1f : 1f;
        drawCrash(canvas, wornCrash, wornSkin, circling ? birdX : crashX, circling ? birdY : crashY, pixel, crashAge);
        lookFall = 1f;
        boardAlpha = keep;
    }

    private void drawCrash(Canvas canvas, Shop.Item item, Shop.Item skin, float x, float y, float p, float age) {
        if (age < 0f || age > CRASH_SHOW_SEC && item.effect != 5) return;
        if (lookFall < 0f) {
            lookFall = 1f;
            canvas.save();
            canvas.scale(1f, -1f, x, y);
            drawCrash(canvas, item, skin, x, y, p, age);
            canvas.restore();
            lookFall = -1f;
            return;
        }
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        float left = clamp01((CRASH_SHOW_SEC - age) / 0.4f);
        float slow = 1f - (float) Math.exp(-age * 3.2f);
        switch (item.effect) {
            case 0:
                for (int k = 0; k < 12; k++) {
                    float a = lookHash(k, 41) * 6.283f;
                    float reach = (16f + 20f * lookHash(k, 42)) * p * slow;
                    drawSprite(canvas, SP_FEATHER, x + (float) Math.cos(a) * reach + (float) Math.sin(age * 5f + k) * 2f * p,
                            y + (float) Math.sin(a) * reach * 0.8f + age * age * 12f * p, 9f * p, left);
                }
                break;
            case 1:
            case 10:
                for (int k = 0; k < 34; k++) {
                    float a = -1.5708f + (lookHash(k, 43) - 0.5f) * 3.6f;
                    float speed = (28f + 40f * lookHash(k, 44)) * p;
                    int color = item.effect == 1 ? CONFETTI[k % CONFETTI.length] : k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? item.color : item.second;
                    block(canvas, x + (float) Math.cos(a) * speed * slow * 0.7f, y + (float) Math.sin(a) * speed * slow * 0.7f + age * age * 22f * p, (k % 2 == 0 ? 2f : 1.5f) * p, color, left);
                }
                break;
            case 2:
                for (int k = 0; k < 14; k++) {
                    float vx = (lookHash(k, 45) - 0.5f) * 70f * p, vy = -(26f + 34f * lookHash(k, 46)) * p;
                    float cx = x + vx * age, cy = y + vy * age + 62f * p * age * age;
                    canvas.save();
                    canvas.scale(Math.max(0.25f, Math.round(Math.abs(Math.cos(age * 9f + k)) * 4f) / 4f), 1f, cx, cy);
                    drawSprite(canvas, SP_PCOIN, cx, cy, 9f * p, left);
                    canvas.restore();
                }
                break;
            case 3:
                for (int k = 0; k < 10; k++) {
                    float a = k * 0.6283f;
                    float beat = 1f + 0.2f * (float) Math.sin(age * 14f);
                    drawSprite(canvas, SP_HEART, x + (float) Math.cos(a) * 26f * p * slow * beat, y + (float) Math.sin(a) * 26f * p * slow * beat - age * 6f * p,
                            (k % 2 == 0 ? 10f : 5f) * p, left);
                }
                break;
            case 4:
                for (int k = 0; k < 12; k++) {
                    float a = k * 0.5236f + lookHash(k, 47);
                    float reach = (8f + 16f * lookHash(k, 48)) * p * slow;
                    float size = (9f - 5f * age) * p * (0.6f + 0.5f * lookHash(k, 49));
                    block(canvas, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach - age * 8f * p, size, k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? item.color : item.second, left * 0.9f);
                }
                break;
            case 5:
                for (int k = 0; k < 4; k++) {
                    double a = age * 5.0 + k * Math.PI / 2.0;
                    drawSprite(canvas, SP_SPARK, x + (float) Math.cos(a) * 12f * p, y - 9f * p + (float) Math.sin(a) * 3.5f * p, 5f * p, 1f);
                    block(canvas, x + (float) Math.cos(a) * 12f * p, y - 9f * p + (float) Math.sin(a) * 3.5f * p, 3f * p, item.color, 1f);
                }
                break;
            case 6:
                for (int burst = 0; burst < 3; burst++) {
                    float t = age - burst * 0.32f;
                    if (t < 0f || t > 0.95f) continue;
                    float cx = x + (burst - 1) * 20f * p, cy = y - (14f + 9f * (burst % 2)) * p;
                    float reach = 21f * p * (1f - (float) Math.exp(-t * 5f));
                    for (int k = 0; k < 16; k++) {
                        double a = k * Math.PI / 8.0;
                        int color = CONFETTI[burst * 2 % CONFETTI.length];
                        block(canvas, cx + (float) Math.cos(a) * reach, cy + (float) Math.sin(a) * reach + t * t * 9f * p, 2f * p, k % 2 == 0 ? color : Color.WHITE, 1.4f - t * 1.5f);
                        block(canvas, cx + (float) Math.cos(a) * reach * 0.6f, cy + (float) Math.sin(a) * reach * 0.6f + t * t * 9f * p, p, color, 1.2f - t * 1.5f);
                    }
                }
                break;
            case 7:
                for (int k = 0; k < 26; k++) {
                    float a = lookHash(k, 51) * 6.283f;
                    float reach = (4f + 24f * lookHash(k, 52)) * p * (1f - (float) Math.exp(-age * 7f));
                    float heat = clamp01(1.1f - age * 1.4f - 0.3f * lookHash(k, 53));
                    int color = heat > 0.75f ? 0xFFFFFFFF : heat > 0.55f ? 0xFFFFE45C : heat > 0.3f ? 0xFFFF8A2B : heat > 0.1f ? 0xFFD63A1A : 0xFF5A4650;
                    block(canvas, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach - age * age * 5f * p, (9f - 4.5f * age) * p, color, left);
                }
                break;
            case 8:
                for (int k = 0; k < 18; k++) {
                    float a = lookHash(k, 61) * 6.283f;
                    float reach = (6f + 18f * lookHash(k, 62)) * p * slow;
                    float up = age * (10f + 16f * lookHash(k, 63)) * p;
                    float burst = 0.7f + 0.9f * lookHash(k, 64);
                    float bx = x + (float) Math.cos(a) * reach + (float) Math.sin(age * 4f + k) * 2f * p, by = y + (float) Math.sin(a) * reach * 0.7f - up;
                    if (age < burst) drawSprite(canvas, SP_BUBBLE, bx, by, (k % 3 == 0 ? 10f : 5f) * p, 1f);
                    else if (age < burst + 0.14f) ring(canvas, bx, by, (3f + 26f * (age - burst)) * p, 1f, p, item.color, 1f, 8);
                }
                break;
            case 11:
                ring(canvas, x, y + 2f * p, 22f * slow * p, 0.3f, 2f * p, item.second, left, 22);
                for (int k = 0; k < 26; k++) {
                    float vx = (lookHash(k, 45) - 0.5f) * 62f * p, vy = -(34f + 40f * lookHash(k, 46)) * p;
                    block(canvas, x + vx * age, y + vy * age + 78f * p * age * age, (k % 3 == 0 ? 3f : 2f) * p, k % 3 == 0 ? item.second : item.color, left);
                }
                break;
            case 12:
                for (int k = 0; k < 24; k++) {
                    float a = lookHash(k, 65) * 6.283f + age * (k % 2 == 0 ? 1.6f : -1.3f);
                    float reach = (6f + 24f * lookHash(k, 66)) * p * slow;
                    int tone = k % 3 == 0 ? item.color : k % 3 == 1 ? item.second : 0xFFF5C84A;
                    float lx = x + (float) Math.cos(a) * reach, ly = y + (float) Math.sin(a) * reach * 0.7f + age * age * 8f * p;
                    block(canvas, lx, ly, 2.4f * p, tone, left);
                    block(canvas, lx + ((int) (age * 8f + k) % 2 == 0 ? 1.6f : -1.6f) * p, ly - p, 1.6f * p, tone, left);
                }
                break;
            case 13:
                for (int k = 0; k < 18; k++) {
                    float vx = (lookHash(k, 45) - 0.5f) * 74f * p, vy = -(30f + 38f * lookHash(k, 46)) * p;
                    canvas.save();
                    float cx = x + vx * age, cy = y + vy * age + 66f * p * age * age;
                    canvas.rotate((int) (age * 9f + k) % 4 * 90f, cx, cy);
                    drawSprite(canvas, SP_CORN, cx, cy, (k % 3 == 0 ? 8f : 4f) * p, left);
                    canvas.restore();
                }
                break;
            case 14:
                for (int k = 0; k < 22; k++) {
                    float a = k * 0.2856f + lookHash(k, 67) * 0.4f;
                    float reach = (6f + 26f * lookHash(k, 68)) * p * (1f - (float) Math.exp(-age * 5f));
                    float gx = x + (float) Math.cos(a) * reach, gy = y + (float) Math.sin(a) * reach + 30f * p * age * age;
                    float size = (1.5f + 2.5f * lookHash(k, 69)) * p;
                    boolean glint = (int) (age * 12f + k) % 5 == 0;
                    block(canvas, gx, gy, size, glint ? item.second : item.color, left * (glint ? 1f : 0.75f));
                    block(canvas, gx + size * 0.7f, gy + size * 0.7f, size * 0.6f, item.second, left * 0.7f);
                }
                break;
            case 15:
                for (int k = 0; k < 3; k++) {
                    float t = (age - k * 0.16f) / 0.8f;
                    if (t <= 0f || t >= 1f) continue;
                    ring(canvas, x, y, 38f * (1f - (1f - t) * (1f - t)) * p, 1f, (3.2f - 2.4f * t) * p, k % 2 == 0 ? item.color : item.second, 1.3f - 1.3f * t, 36);
                }
                break;
            case 16:
                if (age < 0.5f) {
                    int tick = (int) (age * 16f);
                    float bx = x + (lookHash(tick, 70) - 0.5f) * 20f * p, by = y - 70f * p;
                    for (int k = 0; k < 14; k++) {
                        float nx = k == 13 ? x : bx + (x - bx) * 0.12f + (lookHash(tick * 19 + k, 71) - 0.5f) * 13f * p;
                        float shine = 1.2f - age * 2f;
                        lookPaint.setColor(faded(scaleAlpha(item.color, clamp01(shine * 0.6f))));
                        canvas.drawRect(Math.min(bx, nx) - 2f * p, by, Math.max(bx, nx) + 2f * p, by + 5f * p, lookPaint);
                        lookPaint.setColor(faded(scaleAlpha(item.second, clamp01(shine))));
                        canvas.drawRect(Math.min(bx, nx) - 0.8f * p, by + 1.5f * p, Math.max(bx, nx) + 0.8f * p, by + 3.5f * p, lookPaint);
                        canvas.drawRect(nx - 0.8f * p, by + 1.5f * p, nx + 0.8f * p, by + 6.5f * p, lookPaint);
                        bx = nx;
                        by += 5f * p;
                    }
                }
                for (int k = 0; k < 16; k++) {
                    float a = lookHash(k, 72) * 6.283f;
                    float reach = (8f + 24f * lookHash(k, 73)) * p * slow;
                    block(canvas, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach + age * age * 16f * p, 1.8f * p, k % 2 == 0 ? item.color : item.second, left);
                }
                break;
            default: {
                float grow = age < 0.35f ? age / 0.35f : age > 1.25f ? clamp01((CRASH_SHOW_SEC - age) / 0.45f) : 1f;
                for (int k = 0; k < 30; k++) {
                    float t = (age * 1.3f + lookHash(k, 55)) % 1f;
                    double a = lookHash(k, 56) * 6.283 + t * 5.0;
                    float reach = (30f * (1f - t) + 5f) * p * grow;
                    block(canvas, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach * 0.7f, 2f * p, k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? item.color : item.second, t * 1.6f);
                }
                boardPaint.setColor(faded(item.color));
                boardShape.set(x - 9f * p * grow, y - 7f * p * grow, x + 9f * p * grow, y + 7f * p * grow);
                Pixels.round(canvas, boardShape, 7f * p * grow, Math.max(1f, Math.round(p)), boardPaint);
                boardPaint.setColor(faded(0xFF0A0614));
                boardShape.inset(1.5f * p * grow, 1.5f * p * grow);
                Pixels.round(canvas, boardShape, 6f * p * grow, Math.max(1f, Math.round(p)), boardPaint);
                break;
            }
        }
    }

    private void drawBird(Canvas canvas) {
        Bitmap plain = birdBitmaps[birdFrame];
        Bitmap skin = wornSkin == null ? null : BirdArt.skin(wornSkin.effect, birdFrame, BirdArt.phase(wornSkin.effect, pathClock));
        ColorFilter filter = null;
        if (isBirdBurnt) filter = burntColorFilter;
        else if (skin == null && settingRainbowBirdEnabled) filter = hueFilter(rainbowHue);
        else if (skin == null && settingBirdHue != 0) filter = hueFilter(settingBirdHue);

        int alpha = settingGhostModeEnabled ? 128 : 255;
        if (invulnerableTimer > 0 && ((int) (clock * 10)) % 2 == 0) alpha = alpha * 2 / 5;
        float halfSpan = (plain.getWidth() + plain.getHeight()) * Math.abs(settingBirdSize) / 2f;
        float rotationTravel = (float) Math.toRadians(Math.abs(birdBlurRotation)) * halfSpan / 2f;
        int samples = motionSamples(Math.max((float) Math.hypot(birdBlurX, birdBlurY), rotationTravel));
        float left = -plain.getWidth() / 2f, top = -plain.getHeight() / 2f;
        float pixel = plain.getWidth() / (float) BirdArt.WIDE;

        birdPaint.setColorFilter(filter);
        if (skin == null) drawBirdPart(canvas, plain, 1f, left, top, alpha, samples, halfSpan);
        else drawBirdPart(canvas, skin, pixel, left, top, alpha, samples, halfSpan);
        Bitmap hat = wornHat == null ? null : BirdArt.hat(wornHat.effect, pathClock);
        if (hat == null) return;
        int[] at = BirdArt.HAT_AT[wornHat.effect];
        float bob = wornHat.effect == BirdArt.FLOATING ? (float) Math.sin(pathClock * 4f) * pixel * 0.6f : 0f;
        birdPaint.setColorFilter(isBirdBurnt ? burntColorFilter : null);
        if (hatLoose) {
            birdPaint.setAlpha(alpha);
            birdMatrix.reset();
            birdMatrix.postTranslate(-hat.getWidth() / 2f, -hat.getHeight() / 2f);
            birdMatrix.postScale(pixel * settingBirdSize, pixel * settingBirdSize);
            birdMatrix.postRotate(hatTurn);
            birdMatrix.postTranslate(hatX, hatY);
            canvas.drawBitmap(hat, birdMatrix, birdPaint);
            return;
        }
        drawBirdPart(canvas, hat, pixel, left + at[0] * pixel, top + (at[1] - hatLift) * pixel + bob, alpha, samples, halfSpan * 1.6f);
    }

    private void placeBirdPart(float zoom, float left, float top, float x, float y, float rotation) {
        birdMatrix.reset();
        birdMatrix.postScale(zoom, zoom);
        birdMatrix.postTranslate(left, top);
        birdMatrix.postRotate(rotation);
        birdMatrix.postScale(settingBirdSize, settingBirdSize, 0, 0);
        birdMatrix.postTranslate(x, y);
    }

    private static final int FLAP_MARKS = 6;
    private static final float FLAP_SHOW_SEC = 0.75f;
    private final float[] flapX = new float[FLAP_MARKS], flapY = new float[FLAP_MARKS], flapTime = new float[FLAP_MARKS], flapTravel = new float[FLAP_MARKS];
    private int flapNext, flapId;
    private float hatLift, hatSpeed, hatPress;
    private boolean hatLoose;
    private float hatX, hatY, hatMoveX, hatMoveY, hatTurn, hatSpin;
    private int hatBounces;
    private float scorePop = 9f;
    private int scorePopFor;

    private void markFlap() {
        hatPress = 1f;
        if (wornFlap == null) return;
        flapX[flapNext] = birdX;
        flapY[flapNext] = birdY;
        flapTime[flapNext] = pathClock;
        flapTravel[flapNext] = pathDistance;
        flapNext = (flapNext + 1) % FLAP_MARKS;
        flapId = (flapId + 1) & 0xFFFF;
    }

    private float wornPixel() {
        return Math.max(1f, birdBitmaps[1].getWidth() * Math.abs(settingBirdSize) / BirdArt.WIDE);
    }

    private void stepHat(float dt) {
        if (wornHat == null || BirdArt.HAT_SNUG[wornHat.effect]) return;
        float down = settingUpsideDownEnabled ? -1f : 1f;
        if (hatLoose) {
            float pixel = wornPixel();
            hatMoveY += 260f * pixel * down * dt;
            hatX += hatMoveX * dt;
            hatY += hatMoveY * dt;
            hatTurn += hatSpin * dt;
            Bitmap art = BirdArt.hat(wornHat.effect, pathClock);
            float rest = art == null ? 0f : art.getHeight() * pixel / 2f;
            float floor = settingUpsideDownEnabled ? systemBarTop + rest : groundTopY() - rest;
            if ((hatY - floor) * down >= 0f && hatMoveY * down > 0f) {
                hatY = floor;
                hatBounces++;
                hatMoveY = hatBounces > 2 ? 0f : -hatMoveY * 0.38f;
                hatMoveX *= 0.5f;
                hatSpin = 0f;
                hatTurn = 0f;
            }
            return;
        }
        float fall = gameState == GameState.PLAYING ? clamp01(birdVelocityY / Math.max(1f, 220f * wornPixel())) : 0f;
        float left = Math.min(0.1f, dt);
        while (left > 0f) {
            float h = Math.min(left, 1f / 240f);
            hatSpeed += ((fall * 3.2f - hatPress * 0.9f - hatLift) * 420f - hatSpeed * 17f) * h;
            hatLift += hatSpeed * h;
            hatPress = Math.max(0f, hatPress - h * 7f);
            left -= h;
        }
        hatLift = Math.max(-0.8f, Math.min(4f, hatLift));
    }

    private void throwHat() {
        if (wornHat == null || BirdArt.HAT_SNUG[wornHat.effect]) return;
        Bitmap art = BirdArt.hat(wornHat.effect, pathClock);
        if (art == null) return;
        float pixel = wornPixel();
        float down = settingUpsideDownEnabled ? -1f : 1f;
        int[] at = BirdArt.HAT_AT[wornHat.effect];
        double turn = Math.toRadians(birdRotation);
        float dx = (at[0] + art.getWidth() / 2f - BirdArt.WIDE / 2f) * pixel, dy = (at[1] + art.getHeight() / 2f - BirdArt.TALL / 2f - hatLift) * pixel;
        hatX = birdX + (float) (dx * Math.cos(turn) - dy * Math.sin(turn));
        hatY = birdY + (float) (dx * Math.sin(turn) + dy * Math.cos(turn));
        hatMoveX = (settingReversePipesEnabled ? 24f : -24f) * pixel;
        hatMoveY = -72f * pixel * down;
        hatTurn = birdRotation;
        hatSpin = settingReversePipesEnabled ? 420f : -420f;
        hatBounces = 0;
        hatLoose = true;
    }

    private void drawWornFlaps(Canvas canvas) {
        if (wornFlap == null) return;
        float keep = boardAlpha;
        ensureBoardPaints();
        boardAlpha = 1f;
        lookFall = settingUpsideDownEnabled ? -1f : 1f;
        float pixel = wornPixel();
        for (int k = 0; k < FLAP_MARKS; k++) {
            float age = pathClock - flapTime[k];
            if (age < 0f || age > FLAP_SHOW_SEC) continue;
            int id = flapId - (flapNext - 1 - k + FLAP_MARKS * 2) % FLAP_MARKS;
            float side = pipeSpeedPerSec < 0f ? 3f : -3f;
            drawFlap(canvas, wornFlap, flapX[k] - (pathDistance - flapTravel[k]) * 0.6f + side * pixel, flapY[k] + 5f * pixel * lookFall, pixel, age, id);
        }
        lookFall = 1f;
        boardAlpha = keep;
    }

    private void demoFlaps(Canvas canvas, Shop.Item item, float x, float y, float sway, float speed, float pixel, float time) {
        int beat = (int) (time / 0.7f);
        for (int k = 0; k < 2; k++) {
            float age = time - (beat - k) * 0.7f;
            if (age <= FLAP_SHOW_SEC) drawFlap(canvas, item, x - speed * age * 0.6f - 3f * pixel, y + sway + 5f * pixel, pixel, age, beat - k);
        }
    }

    private void ring(Canvas canvas, float x, float y, float radius, float flat, float size, int color, float alpha, int bits) {
        for (int k = 0; k < bits; k++) {
            double a = k * Math.PI * 2.0 / bits;
            block(canvas, x + (float) Math.cos(a) * radius, y + (float) Math.sin(a) * radius * flat, size, color, alpha);
        }
    }

    private void drawFlap(Canvas canvas, Shop.Item item, float x, float y, float p, float age, int id) {
        float t = clamp01(age / FLAP_SHOW_SEC);
        float left = clamp01((1f - t) * 1.8f);
        float grow = 1f - (1f - t) * (1f - t);
        lookPaint.setShader(null);
        lookPaint.setStyle(Paint.Style.FILL);
        switch (item.effect) {
            case 0:
                for (int k = 0; k < 5; k++) {
                    block(canvas, x + (k - 2) * (1.5f + 3f * grow) * p, y + (2f + Math.abs(k - 2) * -0.8f + 5f * grow) * p * lookFall, (4.5f - 3.5f * t) * p, k % 2 == 0 ? item.color : item.second, left);
                }
                break;
            case 1:
                ring(canvas, x, y + 3f * p * lookFall, (2f + 11f * grow) * p, 0.35f, (2f - t) * p, item.color, left, 18);
                break;
            case 2:
                ring(canvas, x, y + 3f * p * lookFall, (2f + 13f * grow) * p, 0.35f, 1.8f * p, item.color, left, 20);
                ring(canvas, x, y + 5f * p * lookFall, (1f + 7f * grow) * p, 0.35f, 1.4f * p, item.second, left, 12);
                break;
            case 3:
                for (int k = 0; k < 6; k++) {
                    double a = k * Math.PI / 3.0 + id;
                    drawSprite(canvas, SP_SPARK, x + (float) Math.cos(a) * 12f * grow * p, y + (float) Math.sin(a) * 9f * grow * p, 5f * p, left);
                }
                break;
            case 4:
            case 5:
            case 6:
            case 7: {
                int sprite = item.effect == 4 ? SP_HEART : item.effect == 5 ? SP_NOTE : item.effect == 6 ? SP_PSTAR : SP_PCOIN;
                for (int k = 0; k < 3; k++) {
                    float out = (lookHash(id * 3 + k, 71) - 0.5f) * 26f * p;
                    float dy = (-26f * t + 38f * t * t + k * 2f) * p * lookFall;
                    drawSprite(canvas, sprite, x + out * grow, y + dy, (sprite == SP_PCOIN ? 9f : 5f) * p, left);
                }
                break;
            }
            case 8:
                for (int k = 0; k < 5; k++) {
                    drawSprite(canvas, SP_BUBBLE, x + (lookHash(id * 5 + k, 72) - 0.5f) * 18f * p, y + (4f - (10f + 12f * lookHash(id + k, 73)) * grow) * p * lookFall, 5f * p, left);
                }
                break;
            case 9:
                for (int k = 0; k < 3; k++) {
                    float swing = (float) Math.sin(age * 9f + k * 2f) * 3f * p;
                    drawSprite(canvas, SP_FEATHER, x + (k - 1) * 6f * grow * p + swing, y + (2f + 15f * t) * p * lookFall, 9f * p, left);
                }
                break;
            case 10:
            case 11:
                for (int k = 0; k < 7; k++) {
                    float swing = (float) Math.sin(age * 8f + k * 1.7f) * 2f * p;
                    block(canvas, x + (lookHash(id * 7 + k, 74) - 0.5f) * 24f * grow * p + swing, y + (-3f + 18f * t * (0.6f + 0.6f * lookHash(id + k, 75))) * p * lookFall, 2f * p,
                            item.effect == 11 ? CONFETTI[k % CONFETTI.length] : k % 2 == 0 ? item.color : item.second, left);
                }
                break;
            case 12:
                for (int k = 0; k < 7; k++) {
                    float down = (2f + k * 2.4f * (0.4f + grow)) * p;
                    float heat = clamp01(1.1f - t * 1.3f - k * 0.1f);
                    int color = heat > 0.7f ? 0xFFFFF6C0 : heat > 0.45f ? 0xFFFFC23C : heat > 0.2f ? 0xFFFF6A1A : 0xFF8A3A2A;
                    block(canvas, x + (lookHash(id * 9 + k, 76) - 0.5f) * 5f * p, y + down * lookFall, (5f - 0.5f * k) * p * (1f - 0.5f * t), color, left);
                }
                break;
            case 13:
                if (t < 0.55f) {
                    int tick = (int) (age * 20f);
                    for (int arm = 0; arm < 3; arm++) {
                        float bx = x, by = y;
                        for (int k = 0; k < 4; k++) {
                            float nx = bx + ((arm - 1) * 3.4f + (lookHash(tick * 7 + k + arm * 5, 77) - 0.5f) * 5f) * p, ny = by + 3.2f * p * lookFall;
                            block(canvas, (bx + nx) / 2f, by, 3f * p, item.color, 0.55f);
                            block(canvas, (bx + nx) / 2f, by, 1.6f * p, Color.WHITE, 1f);
                            bx = nx;
                            by = ny;
                        }
                    }
                }
                break;
            default:
                for (int k = 0; k < RIBBON.length; k++) {
                    float radius = (4f + 12f * grow - k * 1.6f) * p;
                    if (radius <= 0f) continue;
                    for (int i = 0; i <= 12; i++) {
                        double a = Math.PI * i / 12.0;
                        block(canvas, x + (float) Math.cos(a) * radius, y + (4f * p - (float) Math.sin(a) * radius * 0.7f) * lookFall, 1.8f * p, RIBBON[k], left);
                    }
                }
                break;
        }
    }

    private void drawBirdPart(Canvas canvas, Bitmap art, float zoom, float left, float top, int alpha, int samples, float reach) {
        if (samples <= 1) {
            birdPaint.setAlpha(alpha);
            placeBirdPart(zoom, left, top, birdX, birdY, birdRotation);
            canvas.drawBitmap(art, birdMatrix, birdPaint);
            return;
        }
        float reachX = reach + Math.abs(birdBlurX) / 2f + 2f;
        float reachY = reach + Math.abs(birdBlurY) / 2f + 2f;
        canvas.saveLayer(birdX - reachX, birdY - reachY, birdX + reachX, birdY + reachY, null);
        birdPaint.setXfermode(additiveXfermode);
        for (int sample = 0; sample < samples; sample++) {
            float position = samplePosition(sample, samples);
            birdPaint.setAlpha(sampleAlpha(alpha, sample, samples));
            placeBirdPart(zoom, left, top, birdX + birdBlurX * position, birdY + birdBlurY * position, birdRotation + birdBlurRotation * position);
            canvas.drawBitmap(art, birdMatrix, birdPaint);
        }
        birdPaint.setXfermode(null);
        birdPaint.setAlpha(alpha);
        canvas.restore();
    }

    private void drawBirdTrail(Canvas canvas) {
        if (!settingBirdTrailEnabled || trailCount == 0) return;

        for (int i = 0; i < trailCount; i++) {
            TrailParticle particle = birdTrail[(trailStart + i) % MAX_TRAIL_PARTICLES];
            float progress = (float) i / trailCount;

            trailPaint.setColorFilter(particle.rainbowHue != -1 ? hueFilter(particle.rainbowHue) : null);
            trailPaint.setAlpha((int) (progress * 100));

            Bitmap plain = scaledAllBirdBitmaps[particle.colorIndex][particle.frameIndex];
            Bitmap skin = wornSkin == null ? null : BirdArt.skin(wornSkin.effect, particle.frameIndex, 0);
            Bitmap trailBitmap = skin == null ? plain : skin;
            placeBirdPart(skin == null ? 1f : plain.getWidth() / (float) BirdArt.WIDE, -plain.getWidth() / 2f, -plain.getHeight() / 2f, particle.x, particle.y, particle.rotation);
            canvas.drawBitmap(trailBitmap, birdMatrix, trailPaint);
        }
    }

    private void drawHud(Canvas canvas) {
        switch (gameState) {
            case HOME:
                drawHomeScreen(canvas);
                break;
            case TRANSITION_TO_WAITING:
                if (isFadingOut) drawHomeScreen(canvas);
                else drawGetReady(canvas, 255);
                break;
            case WAITING:
                drawGetReady(canvas, 255);
                if (!filmMode) drawTwistChip(canvas, false);
                break;
            case PLAYING:
                int scoreCenterY = systemBarTop + (int) (getPlayableHeight() * 0.15);
                float readyLeft = 1f - (float) ((clock - roundStartClock) / READY_FADE_SEC);
                if (readyLeft > 0f) drawGetReady(canvas, Math.round(255f * Math.min(1f, readyLeft)));
                if (settingShowScore) drawScoreWithImages(canvas, score, screenWidth / 2, scoreCenterY);
                drawLives(canvas, scoreCenterY + numberBitmaps[0].getHeight() / 2f + 6f * scale);
                if (settingPauseButtonEnabled && !isPaused) drawPauseButton(canvas);
                break;
            case GAME_OVER:
            case PANEL_SLIDING:
                if (darkenPaint.getAlpha() > 0) {
                    canvas.drawRect(0, 0, screenWidth, screenHeight, darkenPaint);
                }
                if (gameState == GameState.PANEL_SLIDING) {
                    drawGameOverScreen(canvas);
                    if (!filmMode && gameOverElementsY == gameOverElementsTargetY) drawTwistChip(canvas, true);
                    else twistChipRect.setEmpty();
                }
                break;
        }
    }

    private void drawLives(Canvas canvas, float top) {
        if (livesLeft <= 0) return;
        Bitmap icon = birdBitmaps[1];
        Bitmap skin = wornSkin == null ? null : BirdArt.skin(wornSkin.effect, 1, 0);
        float iconWidth = icon.getWidth() * LIFE_ICON_SCALE;
        float iconHeight = icon.getHeight() * LIFE_ICON_SCALE;
        float gap = iconWidth * 0.25f;
        float x = (screenWidth - (livesLeft * iconWidth + (livesLeft - 1) * gap)) / 2f;
        for (int i = 0; i < livesLeft; i++) {
            hudRect.set(x, top, x + iconWidth, top + iconHeight);
            canvas.drawBitmap(skin == null ? icon : skin, null, hudRect, pixelPaint);
            x += iconWidth + gap;
        }
    }

    private void drawPauseButton(Canvas canvas) {
        int size = Math.max(1, Math.round(PAUSE_BUTTON_SIZE * scale));
        int right = (int) (screenWidth - safeInsetRight - cornerMargin);
        int top = (int) (systemBarTop + cornerMargin);
        pauseButtonRect.set(right - size, top, right, top + size);

        hudPlatePaint.setAlpha(90);
        canvas.drawRect(pauseButtonRect.left, pauseButtonRect.top, pauseButtonRect.right, pauseButtonRect.bottom, hudPlatePaint);
        float bar = size * 0.18f;
        float inset = size * 0.26f;
        hudIconPaint.setAlpha(235);
        canvas.drawRect(pauseButtonRect.left + inset, top + inset, pauseButtonRect.left + inset + bar, top + size - inset, hudIconPaint);
        canvas.drawRect(pauseButtonRect.right - inset - bar, top + inset, pauseButtonRect.right - inset, top + size - inset, hudIconPaint);
    }

    private void drawPauseOverlay(Canvas canvas) {
        float fade = 1f - (1f - pauseFade) * (1f - pauseFade);
        hudPlatePaint.setAlpha(Math.round(PAUSE_DIM_ALPHA * (settingMenuBlur ? 0.4f : 1f) * fade));
        canvas.drawRect(0, 0, screenWidth, screenHeight, hudPlatePaint);

        float height = Math.min(screenWidth, screenHeight) * RESUME_BUTTON_SHARE * (0.85f + 0.15f * fade);
        float width = height * ATLAS_RESUME_WIDTH / ATLAS_RESUME_HEIGHT;
        float centerX = screenWidth / 2f;
        float centerY = playAreaCenterY();
        resumeDestRect.set(centerX - width / 2f, centerY - height / 2f, centerX + width / 2f, centerY + height / 2f);
        int alpha = Math.round(255 * fade);

        if (unscaledButtonResume != null) {
            pixelPaint.setAlpha(alpha);
            if (uiLit) gleam.shadow(canvas, resumeDestRect.left, resumeDestRect.top, resumeDestRect.right, resumeDestRect.bottom, 9f * scale, fade);
            canvas.drawBitmap(unscaledButtonResume, null, resumeDestRect, pixelPaint);
            pixelPaint.setAlpha(255);
            return;
        }

        float radius = width * 0.18f;
        hudPlatePaint.setAlpha(Math.round(170 * fade));
        pixelRound(canvas, resumeDestRect, radius, hudPlatePaint);
        float side = width * 0.42f;
        float triangleHeight = side * 0.866f;
        float left = centerX - triangleHeight / 3f;
        hudIconPath.reset();
        hudIconPath.moveTo(left, centerY - side / 2f);
        hudIconPath.lineTo(left + triangleHeight, centerY);
        hudIconPath.lineTo(left, centerY + side / 2f);
        hudIconPath.close();
        hudIconPaint.setAlpha(Math.round(240 * fade));
        canvas.drawPath(hudIconPath, hudIconPaint);
    }

    private void drawButton(Canvas canvas, Bitmap bitmap, RectF destRect, float offset, Paint paint) {
        if (offset > 0.5f) {
            float scaleCorr = destRect.height() / bitmap.getHeight();
            int clipBottom = (int) (offset / scaleCorr);
            if (clipBottom >= bitmap.getHeight()) clipBottom = bitmap.getHeight() - 1;
            if (clipBottom < 0) clipBottom = 0;

            buttonSrcRect.set(0, 0, bitmap.getWidth(), bitmap.getHeight() - clipBottom);

            float originalTop = destRect.top;
            destRect.top += offset;
            picture(canvas, bitmap, buttonSrcRect, destRect, paint, 0.6f);
            destRect.top = originalTop;
        } else {
            picture(canvas, bitmap, null, destRect, paint, 1.5f);
            if (bitmap == playButtonBitmap) sweep(canvas, bitmap, destRect, 6.5f, 2.2f, 0.7f);
        }
    }

    private void layoutSettingsButton() {
        float x = screenWidth - safeInsetRight - settingsButtonBitmap.getWidth() - cornerMargin;
        float y = systemBarTop + cornerMargin;
        settingsButtonRect.set((int) x, (int) y,
                (int) (x + settingsButtonBitmap.getWidth()), (int) (y + settingsButtonBitmap.getHeight()));
        settingsButtonDestRect.set(settingsButtonRect);
    }

    private void drawFitted(Canvas canvas, Bitmap bitmap, float top, float boost) {
        float fit = fitToWidth(bitmap.getWidth()) * boost;
        float width = bitmap.getWidth() * fit;
        float left = (screenWidth - width) / 2f;
        centeredBitmapDestRect.set(left, top, left + width, top + bitmap.getHeight() * fit);
        picture(canvas, bitmap, null, centeredBitmapDestRect, pixelPaint, bitmap == copyrightBitmap ? 0f : 1.6f);
        if (bitmap == titleBitmap) sweep(canvas, bitmap, centeredBitmapDestRect, 6.5f, 4.5f, 0.85f);
    }

    private void drawHomeScreen(Canvas canvas) {
        boolean classic = classicMenu();
        float titleY = classic ? systemBarTop + MENU_TITLE_Y * scale : getPlayableHeight() * 0.22f + systemBarTop;
        float boost = homeBoost();
        drawFitted(canvas, titleBitmap, titleY - titleBitmap.getHeight() * (boost - 1f) * 0.6f, boost);

        if (settingsButtonBitmap != null) {
            layoutSettingsButton();
            if (!settingHideSettingsIcon) drawSettingsGear(canvas, 255, 1f);
        }
        if (!filmMode && !boardOpen && !nameOverlayOpen) {
            drawCoinButton(canvas);
            drawTwistChip(canvas, true);
        } else {
            coinButtonRect.setEmpty();
            twistChipRect.setEmpty();
        }

        float originalPlayWidth = playButtonBitmap.getWidth();
        float originalScoreWidth = scoreButtonBitmap.getWidth();
        float scaleCorrection = fitToWidth(originalPlayWidth + originalScoreWidth + homeButtonGap) * boost;

        float newPlayWidth = originalPlayWidth * scaleCorrection;
        float newPlayHeight = playButtonBitmap.getHeight() * scaleCorrection;
        float newScoreWidth = originalScoreWidth * scaleCorrection;
        float newScoreHeight = scoreButtonBitmap.getHeight() * scaleCorrection;
        float newGap = homeButtonGap * scaleCorrection;
        float totalNewWidth = newPlayWidth + newScoreWidth + newGap;
        float playBtnX = (screenWidth - totalNewWidth) / 2f;
        float scoreBtnX = playBtnX + newPlayWidth + newGap;
        float buttonsY = classic
                ? systemBarTop + MENU_BUTTONS_Y * scale
                : titleY + titleBitmap.getHeight() + getPlayableHeight() * 0.18f;
        buttonsY -= newPlayHeight * (1f - 1f / boost);

        playButtonRect.set((int) playBtnX, (int) buttonsY, (int) (playBtnX + newPlayWidth), (int) (buttonsY + newPlayHeight));
        scoreButtonRect.set((int) scoreBtnX, (int) buttonsY, (int) (scoreBtnX + newScoreWidth), (int) (buttonsY + newScoreHeight));
        playButtonDestRect.set(playButtonRect);
        scoreButtonDestRect.set(scoreButtonRect);

        float scaledPressOffsetY = pressOffsetY * scaleCorrection;
        drawButton(canvas, playButtonBitmap, playButtonDestRect, playBtnProgress * scaledPressOffsetY, pixelPaint);
        drawButton(canvas, scoreButtonBitmap, scoreButtonDestRect, scoreBtnProgress * scaledPressOffsetY, pixelPaint);

        if (classic) {
            float rateWidth = rateButtonBitmap.getWidth() * scaleCorrection;
            float rateHeight = rateButtonBitmap.getHeight() * scaleCorrection;
            float rateX = (screenWidth - rateWidth) / 2f;
            float rateY = systemBarTop + MENU_RATE_Y * scale - rateHeight * (1f - 1f / boost) * 0.75f;
            rateButtonRect.set((int) rateX, (int) rateY, (int) (rateX + rateWidth), (int) (rateY + rateHeight));
            rateButtonDestRect.set(rateButtonRect);
            drawButton(canvas, rateButtonBitmap, rateButtonDestRect, rateBtnProgress * scaledPressOffsetY, pixelPaint);
        } else {
            rateButtonRect.setEmpty();
        }

        float copyrightHeight = copyrightBitmap.getHeight() * fitToWidth(copyrightBitmap.getWidth());
        float copyrightTop = groundTopY() + (groundHeight - copyrightHeight) / 2f;
        drawFitted(canvas, copyrightBitmap, copyrightTop, 1f);
        drawUpdateButton(canvas, copyrightTop + copyrightHeight);
    }

    private void drawPill(Canvas canvas, float left, float top, float right, float bottom, float unit, float drop) {
        float radius = (bottom - top) / 2f;
        lift(canvas, left + radius * 0.3f, top + drop, right - radius * 0.3f, bottom + 2f * unit, 6f * unit, 0.8f);
        boardPaint.setColor(BOARD_DARK);
        boardShape.set(left, top + 2f * unit, right, bottom + 2f * unit);
        pixelRound(canvas, boardShape, radius, boardPaint);
        boardShape.set(left, top + drop, right, bottom + drop);
        pixelRound(canvas, boardShape, radius, boardPaint);
        boardShape.inset(2f * unit, 2f * unit);
        boardPaint.setColor(Color.WHITE);
        pixelRound(canvas, boardShape, radius - 2f * unit, boardPaint);
        polish(canvas, left + radius * 0.6f, top + drop + 2f * unit, right - radius * 0.6f, bottom + drop - 2f * unit, 0.5f);
    }

    private void refreshUpdateState() {
        appOutdated = Leaderboard.outdated(getContext());
        String newer = Leaderboard.newerVersion(getContext());
        updateLabel = appOutdated ? "UPDATE REQUIRED" : newer != null ? "UPDATE TO " + newer.toUpperCase(Locale.US) : null;
        updateName = newer;
    }

    private void drawUpdateButton(Canvas canvas, float below) {
        if (updateLabel == null || filmMode || boardOpen || nameOverlayOpen || coinOpen) {
            updateButtonRect.setEmpty();
            return;
        }
        ensureBoardPaints();
        float height = (settingsButtonBitmap != null ? settingsButtonBitmap.getHeight() : 28f * scale) * 0.86f;
        float unit = height / 28f;
        boardTextPaint.setTextSize(height * 0.5f);
        float width = boardTextPaint.measureText(updateLabel) + height * 1.6f;
        float left = (screenWidth - width) / 2f;
        float top = below + height * 0.35f;
        float floor = screenHeight - systemBarBottom - cornerMargin * 0.5f;
        if (top + height > floor) {
            top = systemBarTop + cornerMargin;
            float coinRight = coinButtonRect.isEmpty() ? safeInsetLeft + cornerMargin : coinButtonRect.right + cornerMargin;
            float gearLeft = settingsButtonRect.isEmpty() ? screenWidth - safeInsetRight - cornerMargin : settingsButtonRect.left - cornerMargin;
            if (left < coinRight || left + width > gearLeft) {
                updateButtonRect.setEmpty();
                return;
            }
        }
        updateButtonRect.set((int) left, (int) top, (int) (left + width), (int) (top + height));
        float keep = boardAlpha;
        boardAlpha = 1f;
        float pop = Math.min(1f, updateAge / 0.45f);
        float back = pop - 1f;
        float grow = 1f + 2.4f * back * back * back + 1.4f * back * back;
        canvas.save();
        canvas.scale(Math.max(0.01f, grow), Math.max(0.01f, grow), left + width / 2f, top + height / 2f);
        float drop = updateBtnProgress * 2f * unit;
        int accent = appOutdated ? 0xFFE0533D : BOARD_ORANGE;
        drawPill(canvas, left, top, left + width, top + height, unit, drop);
        float arrowX = left + height * 0.62f;
        float arrowY = top + height * 0.5f + drop + (float) Math.sin(coinTime * 5f) * unit;
        boardPaint.setColor(accent);
        canvas.drawRect(arrowX - 1.5f * unit, arrowY - 6f * unit, arrowX + 1.5f * unit, arrowY + 1f * unit, boardPaint);
        canvas.drawRect(arrowX - 4.5f * unit, arrowY - 1f * unit, arrowX + 4.5f * unit, arrowY + 1.5f * unit, boardPaint);
        canvas.drawRect(arrowX - 3f * unit, arrowY + 1.5f * unit, arrowX + 3f * unit, arrowY + 3f * unit, boardPaint);
        canvas.drawRect(arrowX - 1.5f * unit, arrowY + 3f * unit, arrowX + 1.5f * unit, arrowY + 4.5f * unit, boardPaint);
        canvas.drawRect(arrowX - 6f * unit, arrowY + 6f * unit, arrowX + 6f * unit, arrowY + 8f * unit, boardPaint);
        boardText(canvas, updateLabel, left + height * 1.12f, top + height * 0.5f + drop + height * 0.18f, height * 0.5f, accent, Paint.Align.LEFT, 0f);
        canvas.restore();
        boardAlpha = keep;
    }

    void openReleasesPage() {
        try {
            Intent page = new Intent(Intent.ACTION_VIEW, Uri.parse(Leaderboard.RELEASES_URL));
            page.addCategory(Intent.CATEGORY_BROWSABLE);
            getContext().startActivity(page);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(getContext(), "No browser found. Get the latest version from github.com/FlappyRecreator/FlappyB64bitAndroid/releases",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void drawGameOverScreen(Canvas canvas) {
        float scaleCorrection = this.uiScaleCorrection;

        float gameOverTextWidth = gameOverBitmap.getWidth() * scaleCorrection;
        float gameOverTextHeight = gameOverBitmap.getHeight() * scaleCorrection;
        float gameOverTextX = (screenWidth - gameOverTextWidth) / 2f;
        float gameOverTextY = gameOverElementsY;
        gameOverDestRect.set(gameOverTextX, gameOverTextY, gameOverTextX + gameOverTextWidth, gameOverTextY + gameOverTextHeight);
        picture(canvas, gameOverBitmap, null, gameOverDestRect, pixelPaint, 1.6f);
        sweep(canvas, gameOverBitmap, gameOverDestRect, 7f, 1f, 0.7f);

        float panelWidth = scorePanelBitmap.getWidth() * scaleCorrection;
        float panelHeight = scorePanelBitmap.getHeight() * scaleCorrection;
        float gap = (20 * scale) * scaleCorrection;
        float panelX = (screenWidth - panelWidth) / 2f;
        float panelY = gameOverTextY + gameOverTextHeight + gap;
        panelDestRect.set(panelX, panelY, panelX + panelWidth, panelY + panelHeight);
        picture(canvas, scorePanelBitmap, null, panelDestRect, pixelPaint, 2.2f);

        float panelRightEdge = panelX + panelWidth - (22 * scale * scaleCorrection);
        float scoreY = panelY + (SCORE_PANEL_CURRENT_SCORE_Y_OFFSET * scale * scaleCorrection);
        float highScoreY = panelY + (SCORE_PANEL_HIGH_SCORE_Y_OFFSET * scale * scaleCorrection);
        drawPanelDigits(canvas, displayedScore, panelRightEdge, scoreY, scaleCorrection);
        boolean countUpFinished = displayedScore == score;
        int shownBest = isNewBest && !countUpFinished ? previousBest : highScore;
        drawPanelDigits(canvas, shownBest, panelRightEdge, highScoreY, scaleCorrection);

        if (isNewBest && countUpFinished && newLabelBitmap != null) {
            float labelX = panelX + SCORE_PANEL_NEW_X_OFFSET * scale * scaleCorrection;
            float labelY = panelY + SCORE_PANEL_NEW_Y_OFFSET * scale * scaleCorrection;
            newLabelDestRect.set(labelX, labelY, labelX + newLabelBitmap.getWidth() * scaleCorrection,
                    labelY + newLabelBitmap.getHeight() * scaleCorrection);
            picture(canvas, newLabelBitmap, null, newLabelDestRect, pixelPaint, 0f);
        }

        if (currentMedal != MEDAL_NONE && countUpFinished) {
            Bitmap medalBitmap = medalBitmaps[currentMedal];
            float medalWidth = medalBitmap.getWidth() * scaleCorrection;
            float medalHeight = medalBitmap.getHeight() * scaleCorrection;
            float medalX = panelX + (SCORE_PANEL_MEDAL_X_OFFSET * scale * scaleCorrection);
            float medalY = panelY + (SCORE_PANEL_MEDAL_Y_OFFSET * scale * scaleCorrection);

            if (currentMedal == MEDAL_PLATINUM) {
                medalX += PLATINUM_OFFSET_X * scale * scaleCorrection;
                medalY += PLATINUM_OFFSET_Y * scale * scaleCorrection;
            } else if (currentMedal == MEDAL_GOLD) {
                medalX += GOLD_OFFSET_X * scale * scaleCorrection;
                medalY += GOLD_OFFSET_Y * scale * scaleCorrection;
            }

            medalDestRect.set(medalX, medalY, medalX + medalWidth, medalY + medalHeight);
            picture(canvas, medalBitmap, null, medalDestRect, pixelPaint, 0.9f);
            sweep(canvas, medalBitmap, medalDestRect, 3.2f, 0.4f, 1f);

            if (isSparkleAnimating) {
                float shineSize = 30 * scale * scaleCorrection * sparkleScaleCurrent;
                float centerX = medalX + (medalWidth * sparkleXOffset);
                float centerY = medalY + (medalHeight * sparkleYOffset);
                float left = centerX - (shineSize / 2f);
                float top = centerY - (shineSize / 2f);
                sparkleDest.set(left, top, left + shineSize, top + shineSize);

                canvas.save();
                canvas.rotate(sparkleTimer * 100, centerX, centerY);
                canvas.drawBitmap(sparkleBitmap, null, sparkleDest, smoothPaint);
                canvas.restore();
            }
        }

        if (countUpFinished) {
            float playButtonWidth = playButtonBitmap.getWidth() * scaleCorrection;
            float playButtonHeight = playButtonBitmap.getHeight() * scaleCorrection;
            float btnX = (screenWidth - playButtonWidth) / 2f;
            float btnY = panelY + panelHeight + (15 * scale * scaleCorrection);
            if (settingClassicMenuEnabled) {
                float scoreButtonWidth = scoreButtonBitmap.getWidth() * scaleCorrection;
                float scoreButtonHeight = scoreButtonBitmap.getHeight() * scaleCorrection;
                float buttonGap = Math.min(homeButtonGap * scaleCorrection,
                        Math.max(0f, uiAvailableWidth - playButtonWidth - scoreButtonWidth));
                btnX = (screenWidth - playButtonWidth - scoreButtonWidth - buttonGap) / 2f;
                float scoreX = btnX + playButtonWidth + buttonGap;
                scoreButtonRect.set((int) scoreX, (int) btnY, (int) (scoreX + scoreButtonWidth), (int) (btnY + scoreButtonHeight));
                scoreButtonDestRect.set(scoreButtonRect);
                drawButton(canvas, scoreButtonBitmap, scoreButtonDestRect, scoreBtnProgress * (pressOffsetY * scaleCorrection), pixelPaint);
            } else {
                scoreButtonRect.setEmpty();
            }
            playButtonRect.set((int) btnX, (int) btnY, (int) (btnX + playButtonWidth), (int) (btnY + playButtonHeight));

            restartBtnDestRect.set(playButtonRect);
            drawButton(canvas, playButtonBitmap, restartBtnDestRect, okBtnProgress * (pressOffsetY * scaleCorrection), pixelPaint);
        }

        if (settingsButtonBitmap != null && gameOverSettingsAnimProgress > 0) {
            layoutSettingsButton();
            if (!settingHideSettingsIcon) {
                float popScale = (float) (Math.sin(gameOverSettingsAnimProgress * Math.PI / 2));
                drawSettingsGear(canvas, (int) (255 * gameOverSettingsAnimProgress), popScale);
            }
        }
    }

    private int splitDigits(int number) {
        int remaining = Math.max(0, number);
        int count = 0;
        do {
            digitBuffer[count++] = remaining % 10;
            remaining /= 10;
        } while (remaining > 0);
        return count;
    }

    private void drawScoreWithImages(Canvas canvas, int number, int x, int y) {
        drawScoreWithImages(canvas, number, x, y, pixelPaint);
    }

    private void drawScoreWithImages(Canvas canvas, int number, int x, int y, Paint paint) {
        int count = splitDigits(number);
        float overlap = Math.round(SCORE_DIGIT_OVERLAP * scale);
        float totalWidth = 0;
        for (int i = 0; i < count; i++) totalWidth += numberBitmaps[digitBuffer[i]].getWidth();
        totalWidth -= overlap * (count - 1);

        float currentX = Math.round(x - (totalWidth / 2f));
        for (int i = count - 1; i >= 0; i--) {
            Bitmap digitBitmap = numberBitmaps[digitBuffer[i]];
            Bitmap styled = wornScore == null ? null : Scenery.digit(wornScore.effect, digitBuffer[i], Scenery.digitPhase(wornScore.effect, pathClock), unscaledNumberBitmaps[digitBuffer[i]]);
            if (styled == null && uiLit) {
                hudRect.set(currentX, y - digitBitmap.getHeight() / 2f, currentX + digitBitmap.getWidth(), y + digitBitmap.getHeight() / 2f);
                picture(canvas, digitBitmap, null, hudRect, paint, 0.8f);
            } else if (styled == null) {
                canvas.drawBitmap(digitBitmap, currentX, y - (digitBitmap.getHeight() / 2f), paint);
            } else {
                float hop = scorePop < 0.24f ? (float) Math.sin(scorePop / 0.24f * Math.PI) * digitBitmap.getHeight() * 0.16f : 0f;
                hudRect.set(currentX, y - digitBitmap.getHeight() / 2f - hop, currentX + digitBitmap.getWidth(), y + digitBitmap.getHeight() / 2f - hop);
                canvas.drawBitmap(styled, null, hudRect, paint);
            }
            currentX += digitBitmap.getWidth() - overlap;
        }
    }

    private void drawPanelDigits(Canvas canvas, int number, float rightX, float bottomY, float scaleCorrection) {
        if (panelNumberBitmaps[0] == null) {
            drawScoreWithImagesRightAligned(canvas, number, rightX, bottomY, smallNumberBitmaps, scaleCorrection);
            return;
        }
        int count = splitDigits(number);
        float gap = PANEL_DIGIT_GAP * scale * scaleCorrection;
        float currentX = rightX;
        for (int i = 0; i < count; i++) {
            Bitmap digitBitmap = panelNumberBitmaps[digitBuffer[i]];
            float digitWidth = digitBitmap.getWidth() * scaleCorrection;
            float digitHeight = digitBitmap.getHeight() * scaleCorrection;
            currentX -= digitWidth;
            scoreDigitDestRect.set(currentX, bottomY - digitHeight, currentX + digitWidth, bottomY);
            picture(canvas, digitBitmap, null, scoreDigitDestRect, pixelPaint, 0f);
            currentX -= gap;
        }
    }

    private void drawScoreWithImagesRightAligned(Canvas canvas, int number, float rightX, float y, Bitmap[] numberSet, float scaleCorrection) {
        drawDigitsRightAligned(canvas, number, rightX, y, numberSet, scaleCorrection, pixelPaint);
    }

    private void drawDigitsRightAligned(Canvas canvas, int number, float rightX, float y, Bitmap[] numberSet, float scaleCorrection, Paint paint) {
        int count = splitDigits(number);
        float currentX = rightX;
        for (int i = 0; i < count; i++) {
            Bitmap digitBitmap = numberSet[digitBuffer[i]];
            float digitWidth = digitBitmap.getWidth() * scaleCorrection;
            float digitHeight = digitBitmap.getHeight() * scaleCorrection;
            currentX -= digitWidth;
            scoreDigitDestRect.set(currentX, y - digitHeight, currentX + digitWidth, y);
            canvas.drawBitmap(digitBitmap, null, scoreDigitDestRect, paint);
        }
    }

    private void drawGetReady(Canvas canvas, int alpha) {
        if (alpha <= 0) return;
        readyPaint.setAlpha(alpha);
        float scoreCenterY = systemBarTop + (int) (getPlayableHeight() * 0.15);
        float scoreBottom = scoreCenterY + numberBitmaps[0].getHeight() / 2f;
        float scaleCorrection = fitToWidth(getReadyBitmap.getWidth());
        float width = getReadyBitmap.getWidth() * scaleCorrection;
        float height = getReadyBitmap.getHeight() * scaleCorrection;
        float left = (screenWidth - width) / 2f;
        float top = (systemBarTop + (groundTopY() - systemBarTop) / 2f) - height / 2f - (int) (getPlayableHeight() * 0.15) * scaleCorrection;
        boolean guide = false;
        float tutorialLeft = 0f, tutorialTop = 0f, tutorialWidth = 0f, tutorialHeight = 0f;
        if (tutorialBitmap != null && !settingUpsideDownEnabled) {
            float fit = fitToWidth(tutorialBitmap.getWidth());
            tutorialWidth = tutorialBitmap.getWidth() * fit;
            tutorialHeight = tutorialBitmap.getHeight() * fit;
            tutorialLeft = Math.round((screenWidth - tutorialWidth) / 2f);
            tutorialTop = Math.round(waitingBirdAnchorY() - TUTORIAL_ABOVE_BIRD * scale * fit);
            guide = tutorialTop >= scoreBottom && tutorialTop + tutorialHeight <= groundTopY();
        }
        if (guide) {
            float room = tutorialTop - scoreBottom - height;
            top = room >= 0f ? scoreBottom + room * READY_SPACE_ABOVE : tutorialTop - height;
            top = Math.max(top, scoreBottom);
        } else {
            top = Math.max(top, scoreBottom);
        }
        top = Math.round(top);
        readyDestRect.set(left, top, left + width, top + height);
        if (settingShowGetReady) picture(canvas, getReadyBitmap, null, readyDestRect, readyPaint, 1.5f);
        if (guide && settingShowTapGuide) {
            readyDestRect.set(tutorialLeft, tutorialTop, tutorialLeft + tutorialWidth, tutorialTop + tutorialHeight);
            picture(canvas, tutorialBitmap, null, readyDestRect, readyPaint, 0f);
        }
        if (gameState != GameState.PLAYING && settingShowScore) {
            drawScoreWithImages(canvas, 0, screenWidth / 2, (int) scoreCenterY, readyPaint);
        }
    }

    private float waitingBirdAnchorY() {
        if (settingStartHeight == DEFAULT_START_HEIGHT) return playAreaCenterY();
        float share = 1f - Math.max(10, Math.min(90, settingStartHeight)) / 100f;
        return systemBarTop + (getPlayableHeight() - groundHeight) * share;
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (coinOpen && event.getActionMasked() == MotionEvent.ACTION_SCROLL) {
            float amount = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
            if (amount != 0f) scrollCoins(-amount * 1.5f);
            return true;
        }
        if (boardOpen && !nameOverlayOpen && event.getActionMasked() == MotionEvent.ACTION_SCROLL) {
            float amount = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
            if (amount != 0f && scrollBoard(-amount * 3f)) return true;
        }
        return super.onGenericMotionEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (filmMode) return false;
        if (!isReady) return true;
        int touchX = (int) event.getX();
        int touchY = (int) event.getY();

        int action = event.getActionMasked();
        if (event.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE) hasMouse = true;
        if (nameOverlayOpen) return true;
        if (coinOpen) {
            if (action == MotionEvent.ACTION_DOWN && isSecondaryClick(event)) {
                secondaryClickHeld = true;
                closeCoins();
                return true;
            }
            if (secondaryClickHeld) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) secondaryClickHeld = false;
                return true;
            }
            return onMenuPointer(event, action);
        }
        if (boardOpen) return onMenuPointer(event, action);
        if (action == MotionEvent.ACTION_DOWN && isSecondaryClick(event)) {
            secondaryClickHeld = true;
            if (settingRightClickPauses) togglePause();
            return true;
        }
        if (secondaryClickHeld) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) secondaryClickHeld = false;
            return true;
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                menuKeys = false;
                touchHeld = true;
                refreshHeld();
                onFingerDown(touchX, touchY);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                handleGameplayTap();
                break;
            case MotionEvent.ACTION_MOVE:
                if (pressedButtonRect != null && !pressedButtonRect.contains(touchX, touchY)) cancelButtonPress();
                break;
            case MotionEvent.ACTION_POINTER_UP:
                cancelButtonPress();
                break;
            case MotionEvent.ACTION_UP:
                touchHeld = false;
                refreshHeld();
                onFingerUp(touchX, touchY);
                break;
            case MotionEvent.ACTION_CANCEL:
                touchHeld = false;
                refreshHeld();
                cancelButtonPress();
                break;
        }
        return true;
    }

    private static boolean isSecondaryClick(MotionEvent event) {
        if (event.getToolType(0) != MotionEvent.TOOL_TYPE_MOUSE) return false;
        int buttons = event.getButtonState();
        return (buttons & MotionEvent.BUTTON_SECONDARY) != 0 && (buttons & MotionEvent.BUTTON_PRIMARY) == 0;
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        if (!filmMode && event.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE) {
            hasMouse = true;
            if (event.getActionMasked() == MotionEvent.ACTION_HOVER_EXIT) {
                hoverX = -1f;
                hoverY = -1f;
            } else {
                hoverX = event.getX();
                hoverY = event.getY();
                cursorIdleSec = 0f;
            }
            updateCursor();
        }
        return super.onHoverEvent(event);
    }

    private void updateCursor() {
        if (!hasMouse || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return;
        int type;
        boolean running = (gameState == GameState.PLAYING && !isPaused) || gameState == GameState.WAITING;
        if (running && settingHideCursor && cursorIdleSec >= CURSOR_HIDE_DELAY_SEC) type = PointerIcon.TYPE_NULL;
        else if (overButton((int) hoverX, (int) hoverY)) type = PointerIcon.TYPE_HAND;
        else type = PointerIcon.TYPE_ARROW;
        if (type == cursorType) return;
        cursorType = type;
        setPointerIcon(PointerIcon.getSystemIcon(getContext(), type));
    }

    private boolean overButton(int x, int y) {
        if (x < 0 || y < 0) return false;
        if (coinOpen) return coinHitAt(x, y) != null;
        if (boardOpen && (nameOverlayOpen || nameSpring[0] >= 0.02f)) return false;
        if (boardOpen) return boardCloseRect.contains(x, y) || boardJoinRect.contains(x, y)
                || boardTabAllRect.contains(x, y) || boardTabWeekRect.contains(x, y) || boardToggleRect.contains(x, y)
                || boardYouRect.contains(x, y);
        if (gameState == GameState.HOME) {
            return playButtonRect.contains(x, y) || scoreButtonRect.contains(x, y)
                    || rateButtonRect.contains(x, y) || settingsButtonRect.contains(x, y) || coinButtonRect.contains(x, y)
                    || twistChipRect.contains(x, y) || updateButtonRect.contains(x, y);
        }
        if (gameState == GameState.PANEL_SLIDING) {
            if (gameOverElementsY != gameOverElementsTargetY || isRestarting) return false;
            boolean counted = displayedScore == score;
            return (counted && playButtonRect.contains(x, y))
                    || (counted && settingClassicMenuEnabled && scoreButtonRect.contains(x, y))
                    || (isGameOverIconAnimationDone && settingsButtonRect.contains(x, y)) || twistChipRect.contains(x, y);
        }
        if (gameState == GameState.PLAYING) {
            if (isPaused) return resumeDestRect.contains(x, y);
            return settingPauseButtonEnabled && pauseButtonRect.contains(x, y);
        }
        return false;
    }

    private void refreshHeld() {
        isScreenPressed = touchHeld || flapKeyHeld || flapAltKeyHeld || padKeyHeld;
    }

    void releaseHeldInput() {
        touchHeld = false;
        flapKeyHeld = false;
        flapAltKeyHeld = false;
        padKeyHeld = false;
        secondaryClickHeld = false;
        refreshHeld();
        if (keyButtonCode != KeyEvent.KEYCODE_UNKNOWN) cancelButtonPress();
    }

    boolean onGameKey(int keyCode, KeyEvent event, boolean down) {
        if (!isReady || !settingKeyboardEnabled || keyCode == KeyEvent.KEYCODE_UNKNOWN || event == null || nameOverlayOpen) return false;
        boolean running = gameState == GameState.PLAYING;
        boolean flapKey = keyCode == keyFlap || keyCode == keyFlapAlt || keyCode == KeyEvent.KEYCODE_BUTTON_A
                || keyCode == KeyEvent.KEYCODE_DPAD_CENTER;
        boolean playKey = keyCode == keyPlay || (keyPlay == KeyEvent.KEYCODE_ENTER && keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)
                || (keyCode == KeyEvent.KEYCODE_BUTTON_START && !running);
        boolean settingsKey = keyCode == keySettings;
        boolean pauseKey = keyCode == keyPause || ((keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BUTTON_START
                || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) && running);
        if (coinOpen) return onCoinsKey(keyCode, event, down);
        if (boardOpen) return onBoardKey(keyCode, event, down, flapKey || playKey, settingsKey || pauseKey);
        if (onMenuKey(keyCode, event, down)) return true;
        boolean coinsKey = (keyCode == KeyEvent.KEYCODE_C || keyCode == KeyEvent.KEYCODE_BUTTON_Y) && !flapKey && !playKey && !settingsKey
                && keyCode != keyPause;
        if (coinsKey && gameState == GameState.HOME) {
            if (!down) return keyUp(keyCode, false);
            return event.getRepeatCount() > 0 || pressByKey(coinButtonRect, keyCode);
        }
        if (!flapKey && !playKey && !settingsKey && !(pauseKey && running)) return false;
        if (down && event.getRepeatCount() > 0) return true;
        if (pauseKey && running) {
            if (down) togglePause();
            return true;
        }
        return down ? keyDown(keyCode, flapKey, playKey, settingsKey) : keyUp(keyCode, flapKey);
    }

    private boolean onBoardKey(int keyCode, KeyEvent event, boolean down, boolean picks, boolean swallow) {
        int dx = keyCode == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
        int dy = keyCode == KeyEvent.KEYCODE_DPAD_UP ? -1 : keyCode == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
        boolean arrow = dx != 0 || dy != 0;
        boolean selects = !arrow && (picks || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
                || keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_BUTTON_A);
        boolean escape = keyCode == KeyEvent.KEYCODE_ESCAPE;
        boolean tabs = keyCode == KeyEvent.KEYCODE_TAB || keyCode == KeyEvent.KEYCODE_BUTTON_L1 || keyCode == KeyEvent.KEYCODE_BUTTON_R1;
        float rows = keyCode == KeyEvent.KEYCODE_PAGE_UP ? -BOARD_ROWS : keyCode == KeyEvent.KEYCODE_PAGE_DOWN ? BOARD_ROWS
                : keyCode == KeyEvent.KEYCODE_MOVE_HOME ? -100000f : keyCode == KeyEvent.KEYCODE_MOVE_END ? 100000f : 0f;
        boolean handled = arrow || selects || escape || tabs || rows != 0f || swallow;
        if (!down || !handled) return handled;
        boolean fresh = event.getRepeatCount() == 0;
        if (boardCard != null) {
            if (fresh && (escape || selects)) closeBoardCard();
            return true;
        }
        if (escape) {
            if (fresh) closeBoard();
            return true;
        }
        if (rows != 0f) {
            scrollBoard(rows);
            return true;
        }
        int count = collectBoardTargets();
        if (boardFocus != null && menuIndex(boardFocus, count) < 0) boardFocus = null;
        boolean ready = !boardClosing && boardAnim >= 1f;
        if (selects) {
            if (!fresh || !ready) return true;
            if (boardFocus == null) {
                List<Leaderboard.Entry> entries = boardEntries();
                if (boardCursor >= 0 && boardCursor < entries.size()) openBoardCard(entries.get(boardCursor), boardCursor + 1);
                else if (entries.isEmpty()) focusBoard(boardCloseRect);
                else moveBoardCursor(Math.max(0, boardMineIndex));
            } else {
                menuPop = 1f;
                boardAction(boardFocus);
            }
            return true;
        }
        if (tabs) {
            if (fresh && Leaderboard.configured()) {
                int tab = keyCode == KeyEvent.KEYCODE_BUTTON_L1 ? 1 : keyCode == KeyEvent.KEYCODE_BUTTON_R1 ? 0 : 1 - boardTab;
                if (tab != boardTab) {
                    playSound(soundSwooshing);
                    switchBoard(tab, boardShowAll);
                }
            }
            return true;
        }
        if (!ready || count == 0) return true;
        int people = boardEntries().size(), skip = boardPodSpots.length;
        if (boardFocus == null) {
            if (boardCursor >= people) boardCursor = people - 1;
            if (people == 0) {
                if (fresh) focusBoard(dy < 0 || boardJoinRect.isEmpty() ? boardCloseRect : boardJoinRect);
            } else if (boardCursor < 0) {
                moveBoardCursor(0);
            } else if (boardCursor < skip) {
                int at = boardCursor == 0 ? 1 : boardCursor == 1 ? 0 : 2;
                if (dx != 0) {
                    int next = at + dx;
                    if (next >= 0 && next < POD_KEYS.length && POD_KEYS[next] < people) moveBoardCursor(POD_KEYS[next]);
                    else if (boardWide && dx > 0 && people > skip) moveBoardCursor(firstBoardRow());
                } else if (dy < 0) {
                    leaveBoardRows(boardTab == 0 ? boardTabAllRect : boardTabWeekRect);
                } else if (boardWide || people <= skip) {
                    leaveBoardRows(boardJoinRect);
                } else {
                    moveBoardCursor(skip);
                }
            } else if (dx != 0) {
                if (boardWide && dx < 0) {
                    moveBoardCursor(0);
                } else if (!boardWide && fresh && Leaderboard.configured()) {
                    int tab = dx < 0 ? 1 : 0;
                    if (tab != boardTab) {
                        playSound(soundSwooshing);
                        switchBoard(tab, boardShowAll);
                    }
                }
            } else if (dy < 0) {
                if (boardCursor > skip) moveBoardCursor(boardCursor - 1);
                else if (boardWide) leaveBoardRows(boardTab == 0 ? boardTabAllRect : boardTabWeekRect);
                else moveBoardCursor(0);
            } else if (boardCursor + 1 < people) {
                moveBoardCursor(boardCursor + 1);
            } else if (fresh) {
                leaveBoardRows(boardJoinRect);
            }
            return true;
        }
        boolean onTabs = boardFocus == boardTabAllRect || boardFocus == boardTabWeekRect;
        boolean onButtons = boardFocus == boardToggleRect || boardFocus == boardJoinRect;
        if (people > 0 && ((onTabs && dy > 0) || (onButtons && dy < 0))) {
            boardFocus = null;
            moveBoardCursor(boardWide ? (onTabs && people > skip ? firstBoardRow() : 0) : onTabs || people <= skip ? 0
                    : Math.min(people - 1, skip + (int) ((boardScroll + boardRowsRect.height()) / Math.max(1f, boardRowStep)) - 1));
            return true;
        }
        Rect next = nearestMenuTarget(boardFocus, dx, dy, count);
        if (next == null) {
            menuNudgeX = dx;
            menuNudgeY = dy;
            menuNudge = 1f;
        } else {
            focusBoard(next);
        }
        invalidate();
        return true;
    }

    private int firstBoardRow() {
        return Math.min(boardEntries().size() - 1, boardPodSpots.length + Math.max(0, Math.round(boardScroll / Math.max(1f, boardRowStep))));
    }

    private void moveBoardCursor(int index) {
        if (boardCursor < boardPodSpots.length || Math.abs(index - boardCursor) > 3) boardCursorAt = index;
        boardCursor = index;
        showBoardRow(index, false);
        feel(Feel.TICK);
        invalidate();
    }

    private void leaveBoardRows(Rect to) {
        boardCursor = -1;
        focusBoard(to.isEmpty() ? boardCloseRect : to);
    }

    private void focusBoard(Rect rect) {
        boardFocus = rect;
        menuPop = 1f;
        feel(Feel.TICK);
        invalidate();
    }

    private int collectBoardTargets() {
        int count = 0;
        count = addMenuTarget(count, boardTabWeekRect);
        count = addMenuTarget(count, boardTabAllRect);
        count = addMenuTarget(count, boardJoinRect);
        count = addMenuTarget(count, boardCloseRect);
        count = addMenuTarget(count, boardToggleRect);
        return count;
    }

    private void boardAction(Rect pressed) {
        playSound(soundSwooshing);
        if (pressed == boardCloseRect) closeBoard();
        else if (pressed == boardJoinRect) askBoardName();
        else if (pressed == boardYouRect) {
            List<Leaderboard.Entry> entries = boardEntries();
            float rowTop = (boardMineIndex - boardPodSpots.length) * boardRowStep - boardScroll;
            boolean away = boardMineIndex >= boardPodSpots.length && (rowTop < 0f || rowTop + boardRowStep > boardRowsRect.height() + 1f);
            if (away) scrollBoardToMine();
            else if (boardMineIndex >= 0 && boardMineIndex < entries.size()) openBoardCard(entries.get(boardMineIndex), boardMineIndex + 1);
        }
        else if (pressed == boardToggleRect) {
            switchBoard(boardTab, !boardShowAll);
            prefs.edit().putBoolean(BOARD_SHOW_ALL_KEY, boardShowAll).apply();
        } else {
            int tab = pressed == boardTabAllRect ? 0 : 1;
            if (tab != boardTab) switchBoard(tab, boardShowAll);
            else showBoardView(false);
        }
    }

    private boolean onMenuKey(int keyCode, KeyEvent event, boolean down) {
        if (filmMode || (gameState != GameState.HOME && gameState != GameState.PANEL_SLIDING)) return false;
        int dx = keyCode == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
        int dy = keyCode == KeyEvent.KEYCODE_DPAD_UP ? -1 : keyCode == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
        boolean tab = keyCode == KeyEvent.KEYCODE_TAB;
        boolean moves = dx != 0 || dy != 0 || tab;
        boolean bound = keyCode == keyFlap || keyCode == keyFlapAlt || keyCode == keyPlay;
        boolean selects = bound || keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER
                || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER || keyCode == KeyEvent.KEYCODE_BUTTON_A;
        if (moves && !menuKeys && bound) return false;
        if (!down) return keyCode == keyButtonCode && pressedButtonRect != null ? keyUp(keyCode, false) : moves && !bound;
        if (!moves && !(selects && menuKeys)) return false;
        if (keyButtonCode != KeyEvent.KEYCODE_UNKNOWN || (!moves && event.getRepeatCount() > 0)) return true;
        int count = collectMenuTargets();
        if (count == 0) return true;
        Rect from = menuFocusTarget(count);
        if (!moves) {
            menuFocus = from;
            return pressByKey(from, keyCode);
        }
        if (!menuKeys) {
            menuKeys = true;
            menuFocus = from;
            menuPop = 1f;
            feel(Feel.TICK);
            invalidate();
            return true;
        }
        Rect next = tab ? menuTargets[(Math.max(0, menuIndex(from, count)) + (event.isShiftPressed() ? count - 1 : 1)) % count]
                : nearestMenuTarget(from, dx, dy, count);
        if (next == null) {
            menuNudgeX = dx;
            menuNudgeY = dy;
            menuNudge = 1f;
        } else {
            menuFocus = next;
            menuPop = 1f;
            feel(Feel.TICK);
        }
        invalidate();
        return true;
    }

    private int collectMenuTargets() {
        int count = 0;
        if (filmMode || boardOpen || coinOpen || nameOverlayOpen || isPaused) return 0;
        boolean gear = settingsButtonBitmap != null && !settingHideSettingsIcon;
        if (gameState == GameState.HOME) {
            count = addMenuTarget(count, playButtonRect);
            count = addMenuTarget(count, scoreButtonRect);
            count = addMenuTarget(count, rateButtonRect);
            if (gear) count = addMenuTarget(count, settingsButtonRect);
            count = addMenuTarget(count, coinButtonRect);
            count = addMenuTarget(count, twistChipRect);
            count = addMenuTarget(count, updateButtonRect);
        } else if (gameState == GameState.PANEL_SLIDING && gameOverElementsY == gameOverElementsTargetY && !isRestarting) {
            boolean counted = displayedScore == score;
            if (counted) count = addMenuTarget(count, playButtonRect);
            if (counted && settingClassicMenuEnabled) count = addMenuTarget(count, scoreButtonRect);
            if (gear && isGameOverIconAnimationDone) count = addMenuTarget(count, settingsButtonRect);
            count = addMenuTarget(count, twistChipRect);
        }
        return count;
    }

    private int addMenuTarget(int count, Rect rect) {
        if (!rect.isEmpty()) menuTargets[count++] = rect;
        return count;
    }

    private int menuIndex(Rect rect, int count) {
        for (int i = 0; i < count; i++) if (menuTargets[i] == rect) return i;
        return -1;
    }

    private Rect menuFocusTarget(int count) {
        if (count == 0) return null;
        return menuFocus != null && menuIndex(menuFocus, count) >= 0 ? menuFocus : menuTargets[0];
    }

    private Rect nearestMenuTarget(Rect from, int dx, int dy, int count) {
        float fromX = (from.left + from.right) / 2f;
        float fromY = (from.top + from.bottom) / 2f;
        Rect best = null;
        float bestScore = Float.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            Rect rect = menuTargets[i];
            if (rect == from) continue;
            float offsetX = (rect.left + rect.right) / 2f - fromX;
            float offsetY = (rect.top + rect.bottom) / 2f - fromY;
            float along = offsetX * dx + offsetY * dy;
            if (along <= 1f) continue;
            float across = Math.abs(dx != 0 ? offsetY : offsetX);
            float overlap = dx != 0 ? Math.min(rect.bottom, from.bottom) - Math.max(rect.top, from.top)
                    : Math.min(rect.right, from.right) - Math.max(rect.left, from.left);
            float score = along + (overlap > 0 ? 0f : across * 2f);
            if (score < bestScore) {
                bestScore = score;
                best = rect;
            }
        }
        return best;
    }

    private void stepMenuFocus(float step) {
        if (gameState == GameState.WAITING || gameState == GameState.PLAYING || filmMode) menuKeys = false;
        Rect target;
        if (boardOpen) {
            target = boardFocus != null && !boardClosing && boardAnim >= 1f && !nameOverlayOpen
                    && menuIndex(boardFocus, collectBoardTargets()) >= 0 ? boardFocus : null;
        } else {
            boardFocus = null;
            target = menuKeys ? menuFocusTarget(collectMenuTargets()) : null;
        }
        if (target != null) {
            if (menuRingAlpha < 0.02f) {
                float grow = target.height() * 0.4f;
                menuRing.set(target.left - grow, target.top - grow, target.right + grow, target.bottom + grow);
            }
            float pull = Math.min(1f, step * 18f);
            menuRing.left += (target.left - menuRing.left) * pull;
            menuRing.top += (target.top - menuRing.top) * pull;
            menuRing.right += (target.right - menuRing.right) * pull;
            menuRing.bottom += (target.bottom - menuRing.bottom) * pull;
            menuRingAlpha = Math.min(1f, menuRingAlpha + step * 7f);
        } else {
            menuRingAlpha = Math.max(0f, menuRingAlpha - step * 9f);
        }
        menuNudge = Math.max(0f, menuNudge - step * 6f);
        menuPop = Math.max(0f, menuPop - step * 4f);
    }

    private void drawMenuFocus(Canvas canvas) {
        ensureBoardPaints();
        float pixel = Math.max(3f, Math.round(scale * 1.5f));
        float pulse = 0.5f + 0.5f * (float) Math.sin(coinTime * 5f);
        float bump = (float) Math.sin(menuNudge * Math.PI) * pixel * 2f;
        float shiftX = menuNudgeX * bump;
        float shiftY = menuNudgeY * bump;
        float drop = pressedButtonRect != null && pressedButtonRect == menuFocus && keyButtonCode != KeyEvent.KEYCODE_UNKNOWN ? pixel : 0f;
        float gap = pixel * (1.5f + pulse + 2.5f * menuPop * menuPop);
        float left = Math.round(menuRing.left - gap + shiftX);
        float top = Math.round(menuRing.top - gap + shiftY + drop);
        float right = Math.round(menuRing.right + gap + shiftX);
        float bottom = Math.round(menuRing.bottom + gap + shiftY + drop);
        left = Math.max(pixel, left);
        top = Math.max(pixel, top);
        right = Math.min(screenWidth - pixel, right);
        bottom = Math.min(screenHeight - pixel, bottom);
        float arm = Math.max(pixel * 2f, Math.min(pixel * 7f, Math.min(right - left, bottom - top) / 3f));
        float thick = pixel * 1.5f;
        boardPaint.setColor(scaleAlpha(0xFFFFFFFF, 0.10f * menuRingAlpha));
        boardShape.set(left + thick, top + thick, right - thick, bottom - thick);
        float radius = Math.min(pixel * 3f, boardShape.height() / 2f);
        pixelRound(canvas, boardShape, radius, boardPaint);
        boardPaint.setColor(scaleAlpha(BOARD_DARK, menuRingAlpha));
        menuCorners(canvas, left, top, right, bottom, arm, thick, pixel);
        boardPaint.setColor(scaleAlpha(0xFFFFFFFF, menuRingAlpha));
        menuCorners(canvas, left, top, right, bottom, arm, thick, 0f);
    }

    private void menuCorners(Canvas canvas, float left, float top, float right, float bottom, float arm, float thick, float edge) {
        menuCorner(canvas, left, top, arm, thick, edge, 1f, 1f);
        menuCorner(canvas, right, top, arm, thick, edge, -1f, 1f);
        menuCorner(canvas, left, bottom, arm, thick, edge, 1f, -1f);
        menuCorner(canvas, right, bottom, arm, thick, edge, -1f, -1f);
    }

    private void menuCorner(Canvas canvas, float x, float y, float arm, float thick, float edge, float sx, float sy) {
        float x2 = x + sx * arm;
        float y2 = y + sy * thick;
        canvas.drawRect(Math.min(x, x2) - edge, Math.min(y, y2) - edge, Math.max(x, x2) + edge, Math.max(y, y2) + edge, boardPaint);
        x2 = x + sx * thick;
        y2 = y + sy * arm;
        canvas.drawRect(Math.min(x, x2) - edge, Math.min(y, y2) - edge, Math.max(x, x2) + edge, Math.max(y, y2) + edge, boardPaint);
    }

    private boolean keyDown(int keyCode, boolean flapKey, boolean playKey, boolean settingsKey) {
        if (gameState == GameState.HOME) {
            if (flapKey || playKey) return pressByKey(playButtonRect, keyCode);
            return settingsKey && pressByKey(settingsButtonRect, keyCode);
        }
        if (gameState == GameState.PANEL_SLIDING) {
            boolean ready = gameOverElementsY == gameOverElementsTargetY && !isRestarting;
            if ((flapKey || playKey) && ready && displayedScore == score) return pressByKey(playButtonRect, keyCode);
            if (settingsKey && ready && isGameOverIconAnimationDone) return pressByKey(settingsButtonRect, keyCode);
            return flapKey || playKey;
        }
        if (gameState == GameState.PLAYING && isPaused) {
            if (!flapKey && !playKey) return false;
            resumeFromPause();
            if (flapKey) {
                holdKey(keyCode, true);
                handleGameplayTap();
            }
            return true;
        }
        if (gameState == GameState.WAITING || gameState == GameState.PLAYING) {
            if (flapKey) {
                holdKey(keyCode, true);
                handleGameplayTap();
                return true;
            }
            if (playKey && gameState == GameState.WAITING) handleGameplayTap();
            return playKey;
        }
        return flapKey || playKey;
    }

    private boolean keyUp(int keyCode, boolean flapKey) {
        if (keyCode == keyButtonCode && pressedButtonRect != null) {
            Rect button = pressedButtonRect;
            keyButtonCode = KeyEvent.KEYCODE_UNKNOWN;
            onFingerUp(button.centerX(), button.centerY());
            return true;
        }
        if (flapKey) holdKey(keyCode, false);
        return true;
    }

    private boolean pressByKey(Rect button, int keyCode) {
        if (button.isEmpty()) return false;
        pressedButtonRect = button;
        keyButtonCode = keyCode;
        applyButtonTargets();
        invalidate();
        return true;
    }

    private void holdKey(int keyCode, boolean held) {
        if (keyCode == keyFlap) flapKeyHeld = held;
        else if (keyCode == keyFlapAlt) flapAltKeyHeld = held;
        else if (keyCode == KeyEvent.KEYCODE_BUTTON_A || keyCode == KeyEvent.KEYCODE_DPAD_CENTER) padKeyHeld = held;
        refreshHeld();
    }

    private void togglePause() {
        if (gameState != GameState.PLAYING) return;
        if (isPaused) resumeFromPause();
        else pauseGame();
        feel(Feel.PAUSE);
    }

    boolean pauseForBack() {
        if (filmMode || !isReady || gameState != GameState.PLAYING || isPaused) return false;
        pauseGame();
        feel(Feel.PAUSE);
        return true;
    }

    private void resumeFromPause() {
        if (!isPaused) return;
        if (gameState == GameState.PLAYING) commitMark(MARK_RESUME);
        isPaused = false;
        trackPause();
        updateWeatherSounds();
        invalidate();
    }

    private void onFingerDown(int x, int y) {
        pressedButtonRect = null;
        keyButtonCode = KeyEvent.KEYCODE_UNKNOWN;

        if (gameState == GameState.HOME) {
            if (playButtonRect.contains(x, y)) pressedButtonRect = playButtonRect;
            else if (scoreButtonRect.contains(x, y)) pressedButtonRect = scoreButtonRect;
            else if (rateButtonRect.contains(x, y)) pressedButtonRect = rateButtonRect;
            else if (settingsButtonRect.contains(x, y)) pressedButtonRect = settingsButtonRect;
            else if (coinButtonRect.contains(x, y)) pressedButtonRect = coinButtonRect;
            else if (twistChipRect.contains(x, y)) pressedButtonRect = twistChipRect;
            else if (updateButtonRect.contains(x, y)) pressedButtonRect = updateButtonRect;
        } else if (gameState == GameState.PANEL_SLIDING) {
            if (gameOverElementsY == gameOverElementsTargetY && !isRestarting && twistChipRect.contains(x, y)) {
                pressedButtonRect = twistChipRect;
            } else if (gameOverElementsY == gameOverElementsTargetY && !isRestarting) {
                if (displayedScore == score && playButtonRect.contains(x, y)) pressedButtonRect = playButtonRect;
                else if (displayedScore == score && settingClassicMenuEnabled && scoreButtonRect.contains(x, y)) pressedButtonRect = scoreButtonRect;
                if (isGameOverIconAnimationDone && settingsButtonRect.contains(x, y)) pressedButtonRect = settingsButtonRect;
            }
        } else if (isPaused) {
            resumeFromPause();
            handleGameplayTap();
        } else if (gameState == GameState.PLAYING && settingPauseButtonEnabled && pauseButtonRect.contains(x, y)) {
            pauseGame();
            feel(Feel.PAUSE);
        } else {
            handleGameplayTap();
        }

        applyButtonTargets();
        if (pressedButtonRect != null) {
            feel(Feel.PRESS);
            invalidate();
        }
    }

    private void applyButtonTargets() {
        boolean onHome = gameState == GameState.HOME;
        boolean onPanel = gameState == GameState.PANEL_SLIDING;
        playBtnTarget = (pressedButtonRect == playButtonRect && onHome) ? 1f : 0f;
        scoreBtnTarget = (pressedButtonRect == scoreButtonRect) ? 1f : 0f;
        rateBtnTarget = (pressedButtonRect == rateButtonRect) ? 1f : 0f;
        settingsBtnTarget = (pressedButtonRect == settingsButtonRect && onHome) ? 1f : 0f;
        coinBtnTarget = (pressedButtonRect == coinButtonRect && onHome) ? 1f : 0f;
        updateBtnTarget = (pressedButtonRect == updateButtonRect && onHome) ? 1f : 0f;
        okBtnTarget = (pressedButtonRect == playButtonRect && onPanel) ? 1f : 0f;
        gameOverSettingsBtnTarget = (pressedButtonRect == settingsButtonRect && onPanel) ? 1f : 0f;
        if (pressedButtonRect == settingsButtonRect && (onHome || onPanel) && !settingsOpening && settingsSpinTarget % 360f == 0f) {
            settingsSpinTarget = Math.max(settingsSpinTarget, settingsSpin) + SETTINGS_PRESS_TURN;
        }
    }

    private void handleGameplayTap() {
        if (isPaused) return;
        boolean playerFlaps = !settingJetpackModeEnabled && !settingAutopilotEnabled;
        if (gameState == GameState.WAITING) {
            gameState = GameState.PLAYING;
            roundStartClock = clock;
            roundFlaps = 0;
            roundGoldenPoints = 0;
            roundLivesUsed = 0;
            roundAssists.clear();
            guardScore();
            startRoundChecks();
            offScreenSeconds = 0f;
            roundEndCause = "";
            roundFrames = 0;
            roundSlowFrames = 0;
            roundFrameSeconds = 0f;
            roundWorstFrame = 0f;
            roundSlowFrameLimit = 1.5f / targetFrameRate();
            noteAssists();
            updateWeatherSounds();
            if (playerFlaps) {
                if (replayLive) recordEvent(REPLAY_FLAP);
                flap();
            } else if (replayLive && !replayForBoard) {
                recordEvent(REPLAY_MARK | MARK_START);
            }
        } else if (gameState == GameState.PLAYING) {
            if (playerFlaps) {
                if (replayLive) recordEvent(REPLAY_FLAP);
                flap();
            }
        }
    }

    private void pauseGame() {
        if (gameState != GameState.PLAYING) return;
        if (!isPaused) commitMark(MARK_PAUSE);
        isPaused = true;
        trackPause();
        pauseFade = 0f;
        touchHeld = false;
        flapKeyHeld = false;
        flapAltKeyHeld = false;
        padKeyHeld = false;
        refreshHeld();
        stopWeatherSounds();
        invalidate();
    }

    private void onFingerUp(int x, int y) {
        Rect button = pressedButtonRect;
        if (button != null && button.contains(x, y)) {
            if (gameState == GameState.HOME || gameState == GameState.PANEL_SLIDING) feel(Feel.BUTTON);
            if (gameState == GameState.HOME) {
                playSound(soundSwooshing);
                if (button == playButtonRect) {
                    gameState = GameState.TRANSITION_TO_WAITING;
                    isFadingOut = true;
                } else if (button == scoreButtonRect) {
                    openBoard();
                } else if (button == rateButtonRect) {
                    openRatePage();
                } else if (button == settingsButtonRect) {
                    openSettingsSoon();
                } else if (button == coinButtonRect) {
                    openCoins();
                    if (boardHost != null) boardHost.boardVisible(true);
                } else if (button == twistChipRect) {
                    endTwist(true);
                } else if (button == updateButtonRect) {
                    openReleasesPage();
                }
            } else if (gameState == GameState.PANEL_SLIDING) {
                playSound(soundSwooshing);
                if (button == twistChipRect) {
                    endTwist(true);
                } else if (button == playButtonRect) {
                    isRestarting = true;
                } else if (button == scoreButtonRect) {
                    openBoard();
                } else if (button == settingsButtonRect) {
                    openSettingsSoon();
                }
            }
        }
        cancelButtonPress();
    }

    private void openRatePage() {
        try {
            Intent page = new Intent(Intent.ACTION_VIEW, Uri.parse(RATE_URL));
            page.addCategory(Intent.CATEGORY_BROWSABLE);
            getContext().startActivity(page);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(getContext(), RATE_MESSAGE, Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelButtonPress() {
        keyButtonCode = KeyEvent.KEYCODE_UNKNOWN;
        playBtnTarget = 0f;
        scoreBtnTarget = 0f;
        rateBtnTarget = 0f;
        settingsBtnTarget = 0f;
        coinBtnTarget = 0f;
        updateBtnTarget = 0f;
        okBtnTarget = 0f;
        gameOverSettingsBtnTarget = 0f;
        if (!settingsOpening && settingsSpinTarget % 360f != 0f) settingsSpinTarget = spinBase();
        if (pressedButtonRect != null) {
            pressedButtonRect = null;
            invalidate();
        }
    }

    private void openSettingsSoon() {
        if (settingsOpening) return;
        settingsOpening = true;
        settingsSpinTarget = spinBase() + 360f;
        postDelayed(() -> {
            settingsOpening = false;
            openSettings();
        }, SETTINGS_OPEN_DELAY_MS);
    }

    private void openSettings() {
        getContext().startActivity(new Intent(getContext(), SettingsActivity.class));
    }

    private void flap() {
        if (!canFlapAt(birdY)) return;
        birdVelocityY = flapVelocityPerSec;
        markFlap();
        roundFlaps++;
        kickTilt();
        if (motionValid && !filmMode) {
            float most = birdBitmaps[1].getHeight() * 0.5f;
            slipX = Math.max(-most, Math.min(most, shownLeadX));
            slipY = Math.max(-most, Math.min(most, shownLeadY));
            slipTurn = Math.max(-30f, Math.min(30f, shownLeadTurn));
        }
        pastBirdX = birdX;
        pastBirdY = settingFixedStepEnabled && motionValid ? birdY - flapVelocityPerSec * fixedStepSec : birdY;
        pastBirdRotation = birdRotation;
        playSound(soundWing);
        feel(Feel.FLAP);
        lastFlapTime = clock;
    }

    private void loadSounds() {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(attributes).build();
        soundWing = soundPool.load(getContext(), R.raw.wing, 1);
        soundPoint = soundPool.load(getContext(), R.raw.point, 1);
        soundHit = soundPool.load(getContext(), R.raw.hit, 1);
        soundDie = soundPool.load(getContext(), R.raw.die, 1);
        soundSwooshing = soundPool.load(getContext(), R.raw.swooshing, 1);
        soundThunder = soundPool.load(getContext(), R.raw.thunder, 1);
        soundExecutor = Executors.newSingleThreadExecutor();

        rainSoundPlayer = MediaPlayer.create(getContext(), R.raw.rain);
        if (rainSoundPlayer != null) rainSoundPlayer.setLooping(true);

        stormSoundPlayer = MediaPlayer.create(getContext(), R.raw.storm_backtrack);
        if (stormSoundPlayer != null) stormSoundPlayer.setLooping(true);
    }

    private void releaseSounds() {
        if (soundExecutor != null) {
            soundExecutor.shutdownNow();
            soundExecutor = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        if (rainSoundPlayer != null) {
            rainSoundPlayer.release();
            rainSoundPlayer = null;
        }
        if (stormSoundPlayer != null) {
            stormSoundPlayer.release();
            stormSoundPlayer = null;
        }
    }

    private static void setLoopPlaying(MediaPlayer player, boolean shouldPlay) {
        if (player == null) return;
        if (shouldPlay && !player.isPlaying()) player.start();
        else if (!shouldPlay && player.isPlaying()) player.pause();
    }

    private void updateWeatherSounds() {
        boolean inRound = (gameState == GameState.PLAYING && !isPaused) || gameState == GameState.WAITING;
        boolean audible = settingSoundEnabled && (filmMode ? filmAudible || filmSink != null : hostResumed) && inRound;
        if (filmMode && filmSink != null) {
            float level = Math.max(0, Math.min(100, settingWeatherVolume)) / 100f;
            filmSink.loop(R.raw.rain, audible && (settingWeatherEffect == WEATHER_RAIN || settingWeatherEffect == WEATHER_STORM), filmTime, level);
            filmSink.loop(R.raw.storm_backtrack, audible && settingWeatherEffect == WEATHER_STORM, filmTime, level);
            return;
        }
        boolean heard = settingSoundEnabled && (filmMode ? audible : hostResumed) && !isPaused;
        float volume = Math.max(0, Math.min(100, settingWeatherVolume)) / 100f * (inRound ? 1f : 0.4f);
        rainGoal = heard && (settingWeatherEffect == WEATHER_RAIN || settingWeatherEffect == WEATHER_STORM) ? volume * (settingWeatherEffect == WEATHER_STORM ? 1f : 0.85f) : 0f;
        stormGoal = heard && settingWeatherEffect == WEATHER_STORM ? volume : 0f;
        if (filmMode) {
            rainLevel = rainGoal;
            stormLevel = stormGoal;
            applyWeatherLevels();
        }
    }

    private void easeWeatherSounds(float dt) {
        int place = gameState == GameState.PLAYING || gameState == GameState.WAITING ? 1 : 0;
        if (place != weatherPlace) {
            weatherPlace = place;
            updateWeatherSounds();
        }
        if (rainLevel == rainGoal && stormLevel == stormGoal) return;
        rainLevel = toward(rainLevel, rainGoal, dt * 1.6f);
        stormLevel = toward(stormLevel, stormGoal, dt * 1.6f);
        applyWeatherLevels();
    }

    private static float toward(float from, float to, float most) {
        return Math.abs(to - from) <= most ? to : from + Math.signum(to - from) * most;
    }

    private void applyWeatherLevels() {
        try {
            if (rainSoundPlayer != null) rainSoundPlayer.setVolume(rainLevel, rainLevel);
            if (stormSoundPlayer != null) stormSoundPlayer.setVolume(stormLevel, stormLevel);
            setLoopPlaying(rainSoundPlayer, rainLevel > 0f);
            setLoopPlaying(stormSoundPlayer, stormLevel > 0f);
        } catch (IllegalStateException e) {
            Log.e(TAG, "MediaPlayer state error in weather sounds", e);
            logProblem("Weather sound error: " + e);
        }
    }

    private void stopWeatherSounds() {
        if (filmMode && filmSink != null) {
            filmSink.loop(R.raw.rain, false, filmTime, 0f);
            filmSink.loop(R.raw.storm_backtrack, false, filmTime, 0f);
            return;
        }
        rainGoal = stormGoal = 0f;
        if (!filmMode && hostResumed && isRunning) return;
        rainLevel = stormLevel = 0f;
        applyWeatherLevels();
    }

    private int rawSound(int soundId) {
        if (soundId == 0) return 0;
        if (soundId == soundWing) return R.raw.wing;
        if (soundId == soundPoint) return R.raw.point;
        if (soundId == soundHit) return R.raw.hit;
        if (soundId == soundDie) return R.raw.die;
        if (soundId == soundSwooshing) return R.raw.swooshing;
        if (soundId == soundThunder) return R.raw.thunder;
        return 0;
    }

    private void playThunder(final float near, final float pitch) {
        if (filmMode) {
            playSound(soundThunder);
            return;
        }
        final SoundPool pool = soundPool;
        final ExecutorService executor = soundExecutor;
        if (!settingSoundEnabled || !hostResumed || soundThunder == 0 || pool == null || executor == null || executor.isShutdown()) return;
        final float volume = Math.max(0, Math.min(100, Math.max(settingWeatherVolume, settingSoundVolume))) / 100f * near;
        if (volume <= 0f) return;
        float side = Math.max(-1f, Math.min(1f, weatherSystem.strikeX() / Math.max(1f, screenWidth) * 2f - 1f));
        final float left = volume * (side > 0f ? 1f - 0.55f * side : 1f), right = volume * (side < 0f ? 1f + 0.55f * side : 1f);
        final int sound = soundThunder;
        executor.execute(() -> pool.play(sound, left, right, 1, 0, pitch));
    }

    private void playSound(final int soundId) {
        if (filmMode) {
            if (!settingSoundEnabled) return;
            float level = Math.max(0, Math.min(100, settingSoundVolume)) / 100f;
            if (filmSink != null) {
                int raw = rawSound(soundId);
                if (raw != 0 && level > 0f) filmSink.sound(raw, filmTime, level);
                return;
            }
            if (!filmAudible) return;
        }
        final SoundPool pool = soundPool;
        final ExecutorService executor = soundExecutor;
        if (!settingSoundEnabled || !(filmMode ? filmAudible : hostResumed) || soundId == 0) return;
        if (pool == null || executor == null || executor.isShutdown()) return;
        final float volume = Math.max(0, Math.min(100, settingSoundVolume)) / 100f;
        if (volume <= 0f) return;
        executor.execute(() -> pool.play(soundId, volume, volume, 0, 0, 1));
    }

    public void resume() {
        hostResumed = true;
        settingsOpening = false;
        if (isRunning || !isReady) return;

        if (gameState == GameState.PANEL_SLIDING) {
            if (!returningHome) returnHoldSec = transitionAlpha > 0f ? 0f : RETURN_HOME_HOLD_SEC;
            returningHome = true;
            isRestarting = true;
            cancelButtonPress();
        } else {
            loadSettings();
            if (gameState == GameState.HOME) {
                resetGame();
                transitionAlpha = 0;
                isFadingOut = false;
            } else {
                updateWeatherSounds();
            }
        }
        startLoop();
    }

    void focusLost() {
        releaseHeldInput();
        if (!filmMode && settingAutoPauseEnabled && gameState == GameState.PLAYING && !isPaused) pauseGame();
    }

    public void pause() {
        hostResumed = false;
        releaseHeldInput();
        if (settingAutoPauseEnabled) pauseGame();
        cancelButtonPress();
        stopLoop();
        removeCallbacks(playDieSound);
        stopWeatherSounds();
    }

    private void startLoop() {
        if (isRunning) return;
        isRunning = true;
        trackPause();
        lastFrameTimeNanos = 0;
        stepAccumulator = 0f;
        fpsSince = 0L;
        weatherPlace = -1;
        lightSince = SystemClock.uptimeMillis();
        choreographer().postFrameCallback(this);
    }

    private void stopLoop() {
        isRunning = false;
        trackPause();
        choreographer().removeFrameCallback(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (gleam != null) gleam.stop();
        gleam = null;
        stopLoop();
        removeCallbacks(playDieSound);
        releaseSounds();
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!isRunning) return;
        choreographer().postFrameCallback(this);
        long vsync = lastVsyncNanos == 0 ? 0 : frameTimeNanos - lastVsyncNanos;
        lastVsyncNanos = frameTimeNanos;
        if (lastFrameTimeNanos == 0) {
            lastFrameTimeNanos = frameTimeNanos;
            frameCreditNanos = 0;
            return;
        }
        if (settingFrameLimit > 0 && vsync > 0) {
            long target = 1_000_000_000L / settingFrameLimit;
            if (vsync > FRAME_LIMIT_RESET_NANOS) {
                frameCreditNanos = target;
            } else {
                frameCreditNanos += vsync;
            }
            if (frameCreditNanos + vsync / 2 < target) return;
            frameCreditNanos = Math.max(-target, Math.min(target, frameCreditNanos - target));
        } else {
            frameCreditNanos = 0;
        }
        float deltaTime = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000_000.0f;
        lastFrameTimeNanos = frameTimeNanos;
        if (deltaTime <= 0) return;
        litFade = light != null && light.lit() ? Math.max(0f, litFade - deltaTime * 4f) : litFade;
        if (light == null) litFade = 0f;
        float settle = (float) Math.exp(-deltaTime * 26f);
        slipX *= settle;
        slipY *= settle;
        slipTurn *= settle;
        animateBoard(deltaTime);
        if (!filmMode) animateCoins(deltaTime);
        if (gameState == GameState.PLAYING && !isPaused) {
            roundActiveSeconds += deltaTime;
            if (replayLive) {
                heartbeatTimer += deltaTime;
                if (heartbeatTimer >= HEARTBEAT_SEC) commitMark(MARK_PLAY);
            }
            checkSeals();
            roundFrames++;
            roundFrameSeconds += deltaTime;
            if (deltaTime > roundWorstFrame) roundWorstFrame = deltaTime;
            if (deltaTime > roundSlowFrameLimit) roundSlowFrames++;
        }
        countFrames(frameTimeNanos);
        if (!filmMode) easeWeatherSounds(deltaTime);
        if (hasMouse) {
            cursorIdleSec += deltaTime;
            updateCursor();
        }
        if (settingFixedStepEnabled && settingStepOriginal) {
            motionValid = false;
            stepAccumulator += Math.min(deltaTime, fixedStepSec * MAX_FIXED_STEPS);
            int steps = 0;
            while (stepAccumulator >= fixedStepSec && steps < MAX_FIXED_STEPS) {
                step(fixedStepSec);
                stepAccumulator -= fixedStepSec;
                steps++;
            }
            if (steps == 0 && !boardOpen && !coinOpen && !nameOverlayOpen && boardStatusAlpha <= 0f && toastAge >= TOAST_SEC) return;
        } else if (settingFixedStepEnabled) {
            float advance = Math.min(deltaTime, fixedStepSec * MAX_FIXED_STEPS);
            if (advance > 0f) advance = snapStep(advance, fixedStepSec);
            stepAccumulator += advance;
            int steps = 0;
            while (stepAccumulator >= fixedStepSec - STEP_EPSILON && steps < MAX_FIXED_STEPS) {
                holdMotion();
                step(fixedStepSec);
                if (gameState != motionState) motionValid = false;
                stepAccumulator = Math.max(0f, stepAccumulator - fixedStepSec);
                steps++;
            }
        } else {
            stepAccumulator = 0f;
            motionValid = false;
            step(Math.min(deltaTime, MAX_FRAME_DELTA_SEC));
        }
        invalidate();
    }

    private static final class TrailParticle {
        float x, y, rotation, rainbowHue;
        int colorIndex, frameIndex;

        void save(DataOutputStream out) throws IOException {
            out.writeFloat(x);
            out.writeFloat(y);
            out.writeFloat(rotation);
            out.writeFloat(rainbowHue);
            out.writeInt(colorIndex);
            out.writeInt(frameIndex);
        }

        void load(DataInputStream in) throws IOException {
            x = in.readFloat();
            y = in.readFloat();
            rotation = in.readFloat();
            rainbowHue = in.readFloat();
            colorIndex = in.readInt();
            frameIndex = in.readInt();
        }

        void set(float x, float y, float rotation, int colorIndex, int frameIndex, float rainbowHue) {
            this.x = x;
            this.y = y;
            this.rotation = rotation;
            this.colorIndex = colorIndex;
            this.frameIndex = frameIndex;
            this.rainbowHue = rainbowHue;
        }
    }

    private static final class SmokeParticle {
        float x, y, radius, alpha;
        float speedX, speedY;
        float expansionRate;
        float maxLife, life;

        void init(float startX, float startY, float scale, Random r) {
            x = startX + (r.nextFloat() - 0.5f) * 40 * scale;
            y = startY + (r.nextFloat() - 0.5f) * 40 * scale;
            radius = (10 + r.nextFloat() * 10) * scale;
            alpha = 0.8f;
            speedY = -(30 + r.nextFloat() * 40) * scale;
            speedX = -(50 + r.nextFloat() * 30) * scale;
            expansionRate = 25 * scale;
            maxLife = 1.0f + r.nextFloat() * 0.5f;
            life = maxLife;
        }

        void update(float dt, float windSpeed) {
            life -= dt;
            x -= windSpeed * dt;
            x += speedX * dt;
            y += speedY * dt;
            radius += expansionRate * dt;
            alpha = Math.max(0, Math.min(1f, life / maxLife));
        }

        boolean isDead() {
            return life <= 0;
        }
    }

    private static final class SparkParticle {
        static final int TYPE_CRACKLE = 0;
        static final int TYPE_FALLING = 1;

        float x, y;
        float vx, vy;
        float life, maxLife;
        int color;
        int type;

        void init(float startX, float startY, float scale, int type, Random r) {
            this.type = type;
            x = startX + (r.nextFloat() - 0.5f) * 60 * scale;
            y = startY + (r.nextFloat() - 0.5f) * 60 * scale;

            if (type == TYPE_CRACKLE) {
                vx = (r.nextFloat() - 0.5f) * 50 * scale;
                vy = (r.nextFloat() - 0.5f) * 50 * scale;
                maxLife = 0.1f + r.nextFloat() * 0.1f;
            } else {
                vx = (r.nextFloat() - 0.5f) * 200 * scale;
                vy = -(100 + r.nextFloat() * 100) * scale;
                maxLife = 0.5f + r.nextFloat() * 0.5f;
            }
            life = maxLife;
            color = r.nextBoolean() ? Color.WHITE : Color.CYAN;
        }

        void update(float dt, float wind, float gravity) {
            life -= dt;
            x += vx * dt;
            y += vy * dt;
            if (type == TYPE_FALLING) {
                x -= wind * dt;
                vy += gravity * dt;
            }
        }

        void draw(Canvas canvas, Paint paint) {
            int alpha = Math.max(0, Math.min(255, (int) ((life / maxLife) * 255)));
            paint.setColor(color);
            paint.setAlpha(alpha);
            canvas.drawPoint(x, y, paint);
        }

        boolean isDead() {
            return life <= 0;
        }
    }

    private static final class WeatherSystem {
        private static final int PARTICLES_PER_LAYER = 150;
        private static final int DEPTH_BANDS = 5;
        private static final int BAND_SIZE = PARTICLES_PER_LAYER / DEPTH_BANDS;
        private static final int STREAKS_PER_DROP_HEAVY = 3;
        private static final float BOUNCE_DECAY_PER_FRAME = 0.90f;
        private static final float LIGHTNING_DECAY_PER_SEC = 4.0f;

        private final Random random;
        private final WeatherParticle[] frontParticles = new WeatherParticle[PARTICLES_PER_LAYER];
        private final WeatherParticle[] backParticles = new WeatherParticle[PARTICLES_PER_LAYER];
        private final float[] rainLines = new float[BAND_SIZE * STREAKS_PER_DROP_HEAVY * 4];
        private final List<LightningBolt> bolts = new ArrayList<>();

        private final Paint rainPaint = new Paint();
        private final Paint snowPaint = new Paint();
        private final Paint lightningPaint = new Paint();
        private final Paint lightningGlowPaint;
        private final Paint lightningHaloPaint;
        private final Paint stormVignettePaint = new Paint();
        private final Paint snowVignettePaint = new Paint();
        private final Paint flashTintPaint = new Paint();

        private int weatherType = 0;
        private float lightningIntensity = 0f;
        private int boltSerial;
        private boolean heavyRain = false;
        private int width, height;
        private float fx = 1.0f;

        WeatherSystem(Random random) {
            this.random = random;
            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                int band = i / BAND_SIZE;
                float bandWidth = 0.5f / DEPTH_BANDS;
                frontParticles[i] = new WeatherParticle(1.0f + (band + random.nextFloat()) * bandWidth, 1.0f + (band + 0.5f) * bandWidth);
                backParticles[i] = new WeatherParticle(0.5f + (band + random.nextFloat()) * bandWidth, 0.5f + (band + 0.5f) * bandWidth);
            }

            rainPaint.setColor(Color.WHITE);
            rainPaint.setAntiAlias(true);
            snowPaint.setColor(Color.WHITE);
            snowPaint.setAntiAlias(true);

            lightningPaint.setColor(Color.WHITE);
            lightningPaint.setStyle(Paint.Style.STROKE);
            lightningPaint.setStrokeCap(Paint.Cap.ROUND);
            lightningPaint.setStrokeJoin(Paint.Join.ROUND);
            lightningPaint.setAntiAlias(true);
            lightningGlowPaint = new Paint(lightningPaint);
            lightningGlowPaint.setColor(Color.argb(255, 200, 230, 255));
            lightningHaloPaint = new Paint(lightningGlowPaint);

            flashTintPaint.setColor(Color.WHITE);
            flashTintPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        }

        void init(int width, int height, float fx) {
            this.width = width;
            this.height = height;
            this.fx = fx;

            float bolt = REFERENCE_SCALE * fx;
            lightningPaint.setStrokeWidth(4 * bolt);
            lightningGlowPaint.setStrokeWidth(14 * bolt);
            lightningHaloPaint.setStrokeWidth(26 * bolt);

            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                frontParticles[i].respawn(width, height, weatherType, fx, random);
                frontParticles[i].y = random.nextFloat() * height;
                backParticles[i].respawn(width, height, weatherType, fx, random);
                backParticles[i].y = random.nextFloat() * height;
            }
            bolts.clear();

            float radius = Math.max(1f, (float) Math.hypot(width, height) / 2f * 1.09f);
            snowVignettePaint.setShader(new RadialGradient(width / 2f, height / 2f, radius,
                    new int[]{Color.TRANSPARENT, Color.argb(200, 230, 230, 250)},
                    new float[]{0.3f, 1.0f}, Shader.TileMode.CLAMP));
            stormVignettePaint.setShader(new RadialGradient(width / 2f, height / 2f, radius,
                    new int[]{Color.TRANSPARENT, Color.argb(200, 0, 0, 20)},
                    new float[]{0.3f, 1.0f}, Shader.TileMode.CLAMP));
        }

        void setHeavyRain(boolean enable) {
            heavyRain = enable;
        }

        void save(DataOutputStream out) throws IOException {
            out.writeInt(weatherType);
            out.writeBoolean(heavyRain);
            out.writeFloat(lightningIntensity);
            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                frontParticles[i].save(out);
                backParticles[i].save(out);
            }
        }

        void load(DataInputStream in) throws IOException {
            int type = in.readInt();
            boolean heavy = in.readBoolean();
            float intensity = in.readFloat();
            bolts.clear();
            if (type != weatherType) return;
            heavyRain = heavy;
            lightningIntensity = intensity;
            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                frontParticles[i].load(in);
                backParticles[i].load(in);
            }
        }

        void setWeatherType(int type) {
            weatherType = type;
            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                frontParticles[i].respawn(width, height, type, fx, random);
                backParticles[i].respawn(width, height, type, fx, random);
            }
        }

        private void strike() {
            boltSerial++;
            for (int i = 0; i < bolts.size(); i++) if (bolts.get(i).serial == 0) bolts.get(i).serial = boltSerial;
            lightningIntensity = 1.0f;
        }

        float strikeX() {
            if (bolts.isEmpty()) return width / 2f;
            LightningBolt bolt = bolts.get(bolts.size() - 1);
            return bolt.pointCount == 0 ? width / 2f : bolt.points[0] + (bolt.aimed ? 0f : bolt.inward(width));
        }

        void triggerLightning(int width, int height) {
            bolts.add(LightningBolt.falling(random, fx, random.nextFloat() * width, -50 * fx, height * 0.8f));
            strike();
        }

        void triggerTargetedLightning(float targetX, float targetY) {
            bolts.add(LightningBolt.targeted(random, fx, targetX, -50 * fx, targetX, targetY));
            strike();
        }

        void triggerMultiDirectionalBolts(float targetX, float targetY, int width, int height) {
            float off = 50 * fx;
            bolts.add(LightningBolt.targeted(random, fx, targetX, -off, targetX, targetY));
            bolts.add(LightningBolt.targeted(random, fx, 0, -off, targetX, targetY));
            bolts.add(LightningBolt.targeted(random, fx, width, -off, targetX, targetY));
            bolts.add(LightningBolt.targeted(random, fx, -off, height * 0.2f, targetX, targetY));
            bolts.add(LightningBolt.targeted(random, fx, width + off, height * 0.2f, targetX, targetY));
            strike();
        }

        void update(float deltaTime, float windSpeed, Rect birdRect) {
            float bounceDecay = (float) Math.pow(BOUNCE_DECAY_PER_FRAME, deltaTime * TARGET_FPS);
            float backWind = windSpeed * 0.5f;
            for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                frontParticles[i].update(deltaTime, width, height, weatherType, windSpeed, birdRect, heavyRain, bounceDecay, fx, random);
                backParticles[i].update(deltaTime, width, height, weatherType, backWind, birdRect, heavyRain, bounceDecay, fx, random);
            }

            for (int i = bolts.size() - 1; i >= 0; i--) {
                LightningBolt bolt = bolts.get(i);
                bolt.update(deltaTime);
                if (bolt.isDead()) bolts.remove(i);
            }

            if (lightningIntensity > 0) {
                lightningIntensity = Math.max(0f, lightningIntensity - LIGHTNING_DECAY_PER_SEC * deltaTime);
            }
        }

        void describeBolts(LightScene scene, float zoom, float baseX, float alongY, float baseY) {
            scene.boltCount = 0;
            if (bolts.isEmpty()) return;
            scene.boltSerial = boltSerial;
            for (int i = 0; i < bolts.size(); i++) {
                LightningBolt bolt = bolts.get(i);
                if (bolt.serial != boltSerial) continue;
                float shift = bolt.aimed ? 0f : bolt.inward(width);
                for (int k = 0; k + 3 < bolt.pointCount && scene.boltCount < LightScene.BOLTS; k += 4) {
                    int at = scene.boltCount++ * 4;
                    scene.bolts[at] = (bolt.points[k] + shift) * zoom + baseX;
                    scene.bolts[at + 1] = bolt.points[k + 1] * alongY + baseY;
                    scene.bolts[at + 2] = (bolt.points[k + 2] + shift) * zoom + baseX;
                    scene.bolts[at + 3] = bolt.points[k + 3] * alongY + baseY;
                }
            }
        }

        void drawBack(Canvas canvas) {
            drawLayer(canvas, backParticles);
        }

        void drawFront(Canvas canvas) {
            drawLayer(canvas, frontParticles);
        }

        private void drawLayer(Canvas canvas, WeatherParticle[] particles) {
            if (weatherType == WEATHER_SNOW) {
                for (int i = 0; i < PARTICLES_PER_LAYER; i++) {
                    WeatherParticle p = particles[i];
                    snowPaint.setAlpha(Math.min(255, (int) (180 * p.z)));
                    canvas.drawCircle(p.x, p.y, p.size, snowPaint);
                }
                return;
            }

            float riseFactor = heavyRain ? 1.5f : 1.0f;
            for (int band = 0; band < DEPTH_BANDS; band++) {
                int first = band * BAND_SIZE;
                int count = 0;
                for (int i = first; i < first + BAND_SIZE; i++) {
                    WeatherParticle p = particles[i];
                    float run = -20f * p.z * fx;
                    float rise = p.length * riseFactor;
                    count = addStreak(count, p.x, p.y, run, rise);
                    if (heavyRain) {
                        count = addStreak(count, p.x + 50 * fx, p.y + 50 * fx, run, rise);
                        count = addStreak(count, p.x - 30 * fx, p.y - 70 * fx, run, rise);
                    }
                }
                float bandDepth = particles[first].bandDepth;
                rainPaint.setAlpha(Math.min(255, (int) (160 * bandDepth)));
                rainPaint.setStrokeWidth(2.5f * bandDepth * fx);
                canvas.drawLines(rainLines, 0, count, rainPaint);
            }
        }

        private int addStreak(int count, float x, float y, float run, float rise) {
            rainLines[count] = x;
            rainLines[count + 1] = y;
            rainLines[count + 2] = x + run;
            rainLines[count + 3] = y + rise;
            return count + 4;
        }

        void drawLightingOverlay(Canvas canvas) {
            float overscan = Math.max(width, height) * 0.25f;
            if (weatherType == WEATHER_STORM) {
                canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, stormVignettePaint);
            } else if (weatherType == WEATHER_SNOW) {
                canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, snowVignettePaint);
            }

            for (int i = 0; i < bolts.size(); i++) {
                bolts.get(i).draw(canvas, lightningPaint, lightningGlowPaint, lightningHaloPaint);
            }

            if (lightningIntensity > 0) {
                flashTintPaint.setAlpha((int) (lightningIntensity * 100));
                canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, flashTintPaint);
            }
        }
    }

    private static final class LightningBolt {
        private static final float LIFE_SEC = 0.25f;
        private static final int TARGETED_SEGMENTS = 8;

        private final Path path = new Path();
        private float life = LIFE_SEC;
        private int serial, pointCount;
        private boolean aimed;
        private float[] points = new float[96];

        private LightningBolt() {
        }

        private void keep(float x1, float y1, float x2, float y2) {
            if (pointCount + 4 > points.length) points = Arrays.copyOf(points, points.length * 2);
            points[pointCount++] = x1;
            points[pointCount++] = y1;
            points[pointCount++] = x2;
            points[pointCount++] = y2;
        }

        private float inward(int width) {
            if (pointCount == 0) return 0f;
            float sum = 0f;
            for (int i = 0; i < pointCount; i += 4) sum += points[i];
            float middle = sum / (pointCount / 4);
            return Math.max(width * 0.18f, Math.min(width * 0.82f, middle)) - middle;
        }

        static LightningBolt falling(Random r, float fx, float x, float y, float targetHeight) {
            LightningBolt bolt = new LightningBolt();
            bolt.path.moveTo(x, y);
            float currentX = x;
            float currentY = y;
            while (currentY < targetHeight) {
                float fromX = currentX, fromY = currentY;
                currentY += (30 + r.nextFloat() * 50) * fx;
                currentX += (r.nextFloat() - 0.5f) * 80 * fx;
                bolt.path.lineTo(currentX, currentY);
                bolt.keep(fromX, fromY, currentX, currentY);
                if (r.nextBoolean()) {
                    float branchX = currentX + (r.nextFloat() - 0.5f) * 100 * fx;
                    float branchY = currentY + (50 + r.nextFloat() * 50) * fx;
                    bolt.path.lineTo(branchX, branchY);
                    bolt.keep(currentX, currentY, branchX, branchY);
                    bolt.path.moveTo(currentX, currentY);
                }
            }
            return bolt;
        }

        static LightningBolt targeted(Random r, float fx, float startX, float startY, float endX, float endY) {
            LightningBolt bolt = new LightningBolt();
            bolt.aimed = true;
            bolt.path.moveTo(startX, startY);
            float stepX = (endX - startX) / TARGETED_SEGMENTS;
            float stepY = (endY - startY) / TARGETED_SEGMENTS;
            float currentX = startX;
            float currentY = startY;
            for (int i = 0; i < TARGETED_SEGMENTS; i++) {
                float fromX = currentX, fromY = currentY;
                currentX += stepX;
                currentY += stepY;
                if (i == TARGETED_SEGMENTS - 1) {
                    currentX = endX;
                    currentY = endY;
                } else {
                    currentX += (r.nextFloat() - 0.5f) * 100 * fx;
                    currentY += (r.nextFloat() - 0.5f) * 50 * fx;
                }
                bolt.path.lineTo(currentX, currentY);
                bolt.keep(fromX, fromY, currentX, currentY);
            }
            return bolt;
        }

        void update(float dt) {
            life -= dt;
        }

        boolean isDead() {
            return life <= 0;
        }

        void draw(Canvas canvas, Paint core, Paint glow, Paint halo) {
            int alpha = Math.max(0, Math.min(255, (int) (life / LIFE_SEC * 255)));
            halo.setAlpha((int) (alpha * 0.25f));
            glow.setAlpha((int) (alpha * 0.55f));
            core.setAlpha(alpha);
            canvas.drawPath(path, halo);
            canvas.drawPath(path, glow);
            canvas.drawPath(path, core);
        }
    }

    private static final class WeatherParticle {
        float z;
        final float bandDepth;
        float x, y;
        float ySpeed, size, length;
        float offset;
        float bounceX = 0, bounceY = 0;

        WeatherParticle(float z, float bandDepth) {
            this.z = z;
            this.bandDepth = bandDepth;
        }

        void save(DataOutputStream out) throws IOException {
            out.writeFloat(z);
            out.writeFloat(x);
            out.writeFloat(y);
            out.writeFloat(ySpeed);
            out.writeFloat(size);
            out.writeFloat(length);
            out.writeFloat(offset);
            out.writeFloat(bounceX);
            out.writeFloat(bounceY);
        }

        void load(DataInputStream in) throws IOException {
            z = in.readFloat();
            x = in.readFloat();
            y = in.readFloat();
            ySpeed = in.readFloat();
            size = in.readFloat();
            length = in.readFloat();
            offset = in.readFloat();
            bounceX = in.readFloat();
            bounceY = in.readFloat();
        }

        void respawn(int screenWidth, int screenHeight, int weatherType, float fx, Random random) {
            x = random.nextFloat() * screenWidth;
            y = (-50 - random.nextFloat() * 50) * fx;
            bounceX = 0;
            bounceY = 0;
            offset = random.nextFloat() * 100f;

            if (weatherType == WEATHER_SNOW) {
                size = (2f + random.nextFloat() * 4f) * z * fx;
                ySpeed = (30f + random.nextFloat() * 40f) * z * fx;
            } else {
                size = (2.0f + random.nextFloat()) * z * fx;
                length = (30f + random.nextFloat() * 40f) * z * fx;
                ySpeed = (700f + random.nextFloat() * 300f) * z * fx;
            }
        }

        void update(float deltaTime, int screenWidth, int screenHeight, int weatherType, float windSpeed,
                    Rect birdRect, boolean heavy, float bounceDecay, float fx, Random random) {
            float speedMult = heavy ? 2.5f : 1.0f;
            y += ySpeed * speedMult * deltaTime;
            x += bounceX * deltaTime;
            y += bounceY * deltaTime;
            bounceX *= bounceDecay;
            bounceY *= bounceDecay;

            if (weatherType == WEATHER_SNOW) {
                float drift = (float) Math.sin(y / fx * 0.01f + offset) * 50f * z * fx;
                x += (windSpeed * 0.1f * z + drift) * deltaTime;
                if (birdRect.contains((int) x, (int) y)) {
                    float dx = x - birdRect.centerX();
                    float dy = y - birdRect.centerY();
                    float dist = (float) Math.sqrt(dx * dx + dy * dy);
                    if (dist < 1) dist = 1;
                    bounceX = (dx / dist) * 200f * fx;
                    bounceY = -Math.abs(ySpeed) * 0.8f;
                    x += (dx / dist) * 5f * fx;
                    y += (dy / dist) * 5f * fx;
                }
            } else {
                x -= windSpeed * z * deltaTime;
            }

            float sideMargin = 100 * fx;
            if (y > screenHeight + length || x < -sideMargin || x > screenWidth + sideMargin) {
                respawn(screenWidth, screenHeight, weatherType, fx, random);
            }
        }
    }
}

class Pipe {
    private static final int UNSCALED_HEAD_WIDTH = 52;
    private static final int UNSCALED_HEAD_HEIGHT = 24;
    private static final int UNSCALED_BODY_WIDTH = 48;
    private static final float CLASSIC_GAP_BOTTOM_CENTER = 270f;
    private static final float CLASSIC_GAP_BOTTOM_SPREAD = 180f;
    private static final float BASE_MARGIN_PERCENT = 0.08f;
    private static final float FAR_OFF_SCREEN = 20000f;

    static final class Kit {
        final Random random = new Random();
        float headWidth, headHeight, bodyWidth, bodyOffsetX;

        void size(float scale) {
            headWidth = UNSCALED_HEAD_WIDTH * scale;
            headHeight = UNSCALED_HEAD_HEIGHT * scale;
            bodyWidth = UNSCALED_BODY_WIDTH * scale;
            bodyOffsetX = (headWidth - bodyWidth) / 2.0f;
        }
    }

    private final Kit kit;

    float x, pastX = Float.NaN, keptX;
    int colorIndex;
    int topPipeY;
    boolean isScored;
    int width, height;
    public final Paint pipePaint;
    public boolean isGolden;

    private final Rect topHeadRect = new Rect(), topBodyRect = new Rect();
    private final Rect bottomHeadRect = new Rect(), bottomBodyRect = new Rect();
    private float currentYOffset = 0;

    public Pipe(Kit kit, float x, int width, int height) {
        this.kit = kit;
        this.x = x;
        this.width = width;
        this.height = height;
        this.isScored = false;
        this.isGolden = false;
        this.pipePaint = new Paint();
        this.pipePaint.setFilterBitmap(false);
        this.pipePaint.setAntiAlias(false);
    }

    public void resetHeight(int pipeGap, int playAreaHeight, int topOffset, float variationMultiplier) {
        float effectiveVariation = Math.max(0.001f, variationMultiplier);
        float marginPercent = Math.max(0.0f, Math.min(0.49f, BASE_MARGIN_PERCENT / effectiveVariation));

        int margin = (int) (playAreaHeight * marginPercent);
        int availableRange = playAreaHeight - (2 * margin) - pipeGap;
        if (availableRange <= 0) {
            this.topPipeY = (playAreaHeight / 2) + topOffset - pipeGap / 2;
        } else {
            this.topPipeY = kit.random.nextInt(availableRange) + margin + topOffset;
        }
        this.currentYOffset = 0;
    }

    public void resetHeightClassic(int pipeGap, int playAreaHeight, int topOffset, float variationMultiplier, float scale) {
        float spread = CLASSIC_GAP_BOTTOM_SPREAD * Math.max(0f, variationMultiplier);
        float bottom = (CLASSIC_GAP_BOTTOM_CENTER + (kit.random.nextFloat() - 0.5f) * spread) * scale;
        int lowest = playAreaHeight - pipeGap;
        int top = Math.round(bottom) - pipeGap;
        this.topPipeY = (lowest <= 0 ? lowest / 2 : Math.max(0, Math.min(lowest, top))) + topOffset;
        this.currentYOffset = 0;
    }

    void rescale(float ratio, int previousTop, int newTop, float previousAnchorX, float newAnchorX,
                 int newWidth, int newHeight) {
        x = newAnchorX + (x - previousAnchorX) * ratio;
        topPipeY = newTop + Math.round((topPipeY - previousTop) * ratio);
        currentYOffset *= ratio;
        width = newWidth;
        height = newHeight;
    }

    public void updateAnimation(boolean isMoving, float animationCounter, float moveRange, boolean isStopping,
                                float stopDecay, float waveLength) {
        if (isStopping) {
            currentYOffset *= stopDecay;
            if (Math.abs(currentYOffset) < 0.1f) currentYOffset = 0;
        } else if (isMoving) {
            float phaseShift = (this.x / waveLength) * (float) Math.PI;
            this.currentYOffset = ((float) Math.sin(animationCounter + phaseShift) * moveRange);
        } else {
            currentYOffset = 0;
        }
    }

    public boolean isAtRest() {
        return currentYOffset == 0;
    }

    private float getCurrentTopPipeY() {
        return topPipeY + currentYOffset;
    }

    public float getTopPipeY() {
        return getCurrentTopPipeY() - this.height;
    }

    public float getBottomPipeY(int pipeGap) {
        return getCurrentTopPipeY() + pipeGap;
    }

    public void setColorFilter(ColorFilter filter) {
        this.pipePaint.setColorFilter(filter);
    }

    public Rect getTopHeadRect(float widthMultiplier) {
        float top = getCurrentTopPipeY() - kit.headHeight;
        float bottom = getCurrentTopPipeY();
        float visualWidth = this.width * widthMultiplier;
        float xPos = x + (this.width - visualWidth) / 2.0f;
        topHeadRect.set((int) xPos, (int) top, (int) (xPos + visualWidth), (int) bottom);
        return topHeadRect;
    }

    public Rect getTopBodyRect(float widthMultiplier) {
        float bottom = getCurrentTopPipeY() - kit.headHeight;
        float visualWidth = kit.bodyWidth * widthMultiplier;
        float xPos = x + kit.bodyOffsetX + (kit.bodyWidth - visualWidth) / 2.0f;
        topBodyRect.set((int) xPos, (int) -FAR_OFF_SCREEN, (int) (xPos + visualWidth), (int) bottom);
        return topBodyRect;
    }

    public Rect getBottomHeadRect(int pipeGap, float widthMultiplier) {
        float top = getBottomPipeY(pipeGap);
        float bottom = top + kit.headHeight;
        float visualWidth = this.width * widthMultiplier;
        float xPos = x + (this.width - visualWidth) / 2.0f;
        bottomHeadRect.set((int) xPos, (int) top, (int) (xPos + visualWidth), (int) bottom);
        return bottomHeadRect;
    }

    public Rect getBottomBodyRect(int pipeGap, float widthMultiplier) {
        float top = getBottomPipeY(pipeGap) + kit.headHeight;
        float visualWidth = kit.bodyWidth * widthMultiplier;
        float xPos = x + kit.bodyOffsetX + (kit.bodyWidth - visualWidth) / 2.0f;
        bottomBodyRect.set((int) xPos, (int) top, (int) (xPos + visualWidth), (int) (top + FAR_OFF_SCREEN));
        return bottomBodyRect;
    }
}

final class PhysicsPanel extends FrameLayout {

    interface Listener {
        void chose(boolean second);
    }

    static final float WIDEST_UNIT_DP = 2.3f;
    private static final long SETTLE_MS = 320L;

    static final float WIDTH_UNITS = 200f;

    private int marked = -1;
    private final NamePanel.Card card;
    private final TextView title;
    private final TextView message;
    private final NamePanel.PixelButton standard;
    private final NamePanel.PixelButton classic;
    private final TextView standardNote;
    private final TextView classicNote;
    private final LinearLayout choices;
    private final TextView badge;
    private final TextView blank;
    private final ImageView[] shots = new ImageView[2];
    private final boolean bigDisplay;
    private Listener listener;
    private Listener watcher;
    private boolean recommended;
    private long openedAt;
    private float unit = -1f;
    private boolean closing;

    static float unitFor(float width, float height, float density, boolean big) {
        float value = Math.min(width / 218f, height / (big ? 235f : 215f));
        if (!big) value = Math.min(value, WIDEST_UNIT_DP * Math.max(0.5f, density));
        return Math.max(0.5f, value);
    }

    PhysicsPanel(Context context, Typeface face) {
        super(context);
        bigDisplay = SettingsActivity.bigScreen(context);
        card = new NamePanel.Card(context);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        badge = text(context, face, 0xFF9A5B00);
        badge.setText("RECOMMENDED");
        badge.setSingleLine(true);
        blank = text(context, face, 0);
        blank.setText(" ");
        blank.setSingleLine(true);
        title = text(context, face, NamePanel.ORANGE);
        message = text(context, face, NamePanel.DARK);
        standard = new NamePanel.PixelButton(context, "DEFAULT", face);
        classic = new NamePanel.PixelButton(context, "CLASSIC", face);
        standardNote = text(context, face, 0xB3543847);
        classicNote = text(context, face, 0xB3543847);
        choices = new LinearLayout(context);
        choices.setOrientation(LinearLayout.HORIZONTAL);
        choices.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        choices.addView(option(context, badge, standard, standardNote), new LinearLayout.LayoutParams(1, LayoutParams.WRAP_CONTENT));
        choices.addView(option(context, blank, classic, classicNote), new LinearLayout.LayoutParams(1, LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < 2; i++) {
            final boolean second = i == 1;
            shots[i] = new ImageView(context);
            shots[i].setScaleType(ImageView.ScaleType.FIT_XY);
            shots[i].setBackgroundColor(NamePanel.DARK);
            shots[i].setVisibility(GONE);
            shots[i].setOnClickListener(v -> choose(second));
            shots[i].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            ((LinearLayout) choices.getChildAt(i)).addView(shots[i], 0, new LinearLayout.LayoutParams(1, 1));
        }
        card.addView(title, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        card.addView(message, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        card.addView(choices, new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        addView(card, new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setClickable(true);
        setVisibility(GONE);
        standard.setOnClickListener(v -> choose(false));
        classic.setOnClickListener(v -> choose(true));
    }

    private static TextView text(Context context, Typeface face, int color) {
        TextView view = new TextView(context);
        view.setTypeface(face);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        view.setIncludeFontPadding(false);
        return view;
    }

    private static LinearLayout option(Context context, TextView above, NamePanel.PixelButton button, TextView note) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(above, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        column.addView(button, new LinearLayout.LayoutParams(1, 1));
        column.addView(note, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        return column;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        if (width > 0 && height > 0) fit(width, height);
        super.onMeasure(widthSpec, heightSpec);
    }

    private void fit(int width, int height) {
        float roomWidth = width * 0.94f;
        float roomHeight = height * 0.92f;
        float value = unitFor(width, height, getResources().getDisplayMetrics().density, bigDisplay);
        value = Math.min(value, roomWidth / (WIDTH_UNITS + 4f));
        for (int pass = 0; pass < 3; pass++) {
            applyUnit(value);
            card.measure(MeasureSpec.makeMeasureSpec(Math.round(roomWidth), MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            float shrink = Math.min(roomWidth / Math.max(1, card.getMeasuredWidth()), roomHeight / Math.max(1, card.getMeasuredHeight()));
            if (shrink >= 0.995f) return;
            value *= shrink * 0.98f;
        }
        applyUnit(value);
    }

    private static LinearLayout.LayoutParams params(View view) {
        android.view.ViewGroup.LayoutParams current = view.getLayoutParams();
        if (current instanceof LinearLayout.LayoutParams) return (LinearLayout.LayoutParams) current;
        return new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    private void applyUnit(float value) {
        if (!(value > 0f) || Math.abs(value - unit) < 0.002f * value) return;
        unit = value;
        card.unit = unit;
        int side = Math.round(10f * unit);
        card.setPadding(side, Math.round(9f * unit), side, Math.round(10f * unit));
        card.setMinimumWidth(Math.round(WIDTH_UNITS * unit));
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, 13f * unit);
        message.setTextSize(TypedValue.COMPLEX_UNIT_PX, 7f * unit);
        message.setLineSpacing(1.5f * unit, 1f);
        LinearLayout.LayoutParams messageParams = params(message);
        messageParams.width = Math.round((WIDTH_UNITS - 20f) * unit);
        messageParams.topMargin = Math.round(5f * unit);
        message.setLayoutParams(messageParams);
        LinearLayout.LayoutParams rowParams = params(choices);
        rowParams.topMargin = Math.round(8f * unit);
        choices.setLayoutParams(rowParams);
        int column = Math.round(84f * unit);
        int gap = Math.round(3f * unit);
        for (int i = 0; i < choices.getChildCount(); i++) {
            View child = choices.getChildAt(i);
            LinearLayout.LayoutParams params = params(child);
            params.width = column;
            params.leftMargin = gap;
            params.rightMargin = gap;
            child.setLayoutParams(params);
        }
        for (NamePanel.PixelButton button : new NamePanel.PixelButton[] {standard, classic}) {
            button.unit = unit;
            LinearLayout.LayoutParams params = params(button);
            params.width = Math.round(80f * unit);
            params.height = Math.round(26f * unit);
            params.topMargin = Math.round(6f * unit);
            button.setLayoutParams(params);
            button.invalidate();
        }
        for (ImageView shot : shots) {
            LinearLayout.LayoutParams params = params(shot);
            params.width = Math.round(80f * unit);
            params.height = Math.round(80f * unit);
            shot.setLayoutParams(params);
            int edge = Math.max(1, Math.round(unit * 1.5f));
            shot.setPadding(edge, edge, edge, edge);
        }
        badge.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.5f * unit);
        blank.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.5f * unit);
        for (TextView note : new TextView[] {standardNote, classicNote}) {
            note.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.2f * unit);
            note.setLineSpacing(1f * unit, 1f);
            LinearLayout.LayoutParams params = params(note);
            params.topMargin = Math.round(7f * unit);
            note.setLayoutParams(params);
        }
        card.invalidate();
    }

    void open(String heading, String text, String first, String firstNote, String second, String secondNote, boolean recommend, Listener listener) {
        title.setText(heading);
        message.setText(text);
        standard.setLabel(first);
        standardNote.setText(firstNote);
        classic.setLabel(second);
        classicNote.setText(secondNote);
        unit = -1f;
        for (ImageView shot : shots) shot.setVisibility(GONE);
        this.listener = listener;
        watcher = null;
        recommended = recommend;
        openedAt = android.os.SystemClock.uptimeMillis();
        standard.setGold(recommend);
        card.glow = recommend ? standard : null;
        badge.setVisibility(recommend ? VISIBLE : GONE);
        blank.setVisibility(recommend ? VISIBLE : GONE);
        standard.setContentDescription(recommend ? first + ", recommended. " + firstNote : first + ". " + firstNote);
        classic.setContentDescription(second + ". " + secondNote);
        closing = false;
        View parent = (View) getParent();
        if (parent != null && parent.getWidth() > 0 && parent.getHeight() > 0) fit(parent.getWidth(), parent.getHeight());
        setVisibility(VISIBLE);
        requestLayout();
        setAlpha(0f);
        animate().cancel();
        animate().alpha(1f).setDuration(180).start();
        float travel = Math.max(1f, unit) * 16f;
        card.animate().cancel();
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.setTranslationY(travel);
        card.animate().scaleX(1f).scaleY(1f).translationY(0f).setStartDelay(40).setDuration(280)
                .setInterpolator(new DecelerateInterpolator(1.8f)).withLayer().start();
        mark(bigDisplay ? 0 : -1);
    }

    void pictures(Bitmap first, Bitmap second) {
        shots[0].setImageBitmap(first);
        shots[1].setImageBitmap(second);
        for (ImageView shot : shots) shot.setVisibility(first != null && second != null ? VISIBLE : GONE);
        unit = -1f;
        View parent = (View) getParent();
        if (parent != null && parent.getWidth() > 0 && parent.getHeight() > 0) fit(parent.getWidth(), parent.getHeight());
        requestLayout();
    }

    void watch(Listener watcher) {
        this.watcher = watcher;
    }

    boolean isOpen() {
        return getVisibility() == VISIBLE && !closing;
    }

    private void mark(int which) {
        marked = which;
        standard.setMarked(which == 0);
        classic.setMarked(which == 1);
        if (which >= 0 && watcher != null) watcher.chose(which == 1);
    }

    boolean key(KeyEvent event) {
        int code = event.getKeyCode();
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        boolean first = down && event.getRepeatCount() == 0 && android.os.SystemClock.uptimeMillis() - openedAt > SETTLE_MS;
        if (code >= KeyEvent.KEYCODE_A && code <= KeyEvent.KEYCODE_Z) {
            char letter = (char) ('A' + code - KeyEvent.KEYCODE_A);
            boolean left = standard.label().charAt(0) == letter, right = classic.label().charAt(0) == letter;
            if (first && left != right) press(right);
            return true;
        }
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_TAB:
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if (down) {
                    int next;
                    if (code == KeyEvent.KEYCODE_DPAD_LEFT) next = 0;
                    else if (code == KeyEvent.KEYCODE_DPAD_RIGHT) next = 1;
                    else next = marked < 0 ? (code == KeyEvent.KEYCODE_TAB && event.isShiftPressed() ? 1 : 0) : 1 - marked;
                    if (next != marked) {
                        mark(next);
                        hint();
                    }
                }
                return true;
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_SPACE:
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_BUTTON_A:
                if (first) {
                    if (marked < 0) {
                        mark(0);
                        hint();
                    } else {
                        press(marked == 1);
                    }
                }
                return true;
            case KeyEvent.KEYCODE_ESCAPE:
            case KeyEvent.KEYCODE_BUTTON_B:
                if (first) back();
                return true;
            default:
                return false;
        }
    }

    private void hint() {
        Context context = getContext();
        if (context instanceof MainActivity) ((MainActivity) context).feel(SettingsActivity.Feel.TICK);
    }

    private void press(boolean pickClassic) {
        NamePanel.PixelButton button = button(pickClassic);
        mark(pickClassic ? 1 : 0);
        button.performClick();
    }

    void back() {
        choose("LATER".equals(classic.label()));
    }

    void choose(boolean pickClassic) {
        if (!isOpen()) return;
        Listener chosen = listener;
        listener = null;
        watcher = null;
        closing = true;
        float travel = Math.max(1f, unit) * 12f;
        card.animate().cancel();
        card.animate().scaleX(0.97f).scaleY(0.97f).translationY(travel).setStartDelay(0).setDuration(160)
                .setInterpolator(new AccelerateInterpolator(1.4f)).withLayer().start();
        animate().cancel();
        animate().alpha(0f).setDuration(180).withEndAction(() -> {
            if (!closing) return;
            closing = false;
            card.glow = null;
            setVisibility(GONE);
        }).start();
        if (chosen != null) chosen.chose(pickClassic);
    }

    NamePanel.PixelButton button(boolean pickClassic) {
        return pickClassic ? classic : standard;
    }
}

final class NamePanel extends FrameLayout {

    interface Listener {
        void submit(String name);

        void cancel();

        void roll();
    }

    static final int PANEL = 0xFFDED895;
    static final int PANEL_EDGE = 0xFFF8F0B0;
    static final int DARK = 0xFF543847;
    static final int ORANGE = 0xFFFC7858;
    static final float WIDTH_UNITS = 200f;
    static final int GOLD = 0xFFFFC632;
    static final int GOLD_LIGHT = 0xFFFFE68A;
    static final int GOLD_DEEP = 0xFFF09A12;
    static final int GOLD_INK = 0xFF6A3A00;
    private static final int GLOW_RINGS = 5;
    private static final int SPARKS = 7;
    private static final int FREE = 0xFF3F7F30;
    private static final String HELP = "Letters, numbers, spaces and _";

    private final FrameLayout holder;
    private final Card card;
    private final TextView title;
    private final TextView message;
    private final EditText field;
    private final TextView status;
    private final TextView counter;
    private final PixelButton cancel;
    private final PixelButton random;
    private final PixelButton ok;
    private final boolean bigDisplay;
    private boolean rolling;
    private boolean filling;
    private Listener listener;
    private float unit = -1f;
    private float measuredUnit = -1f;
    private int measuredHeight;
    private boolean measureDirty = true;
    private boolean busy;
    private boolean firstTime;
    private boolean closing;

    static final class Card extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();
        private final Rect spot = new Rect();
        float unit = 1f;
        PixelButton glow;

        Card(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            shape.set(0, 0, getWidth(), getHeight());
            paint.setColor(DARK);
            Pixels.round(canvas, shape, unit * 5f, Math.max(1f, Math.round(unit * 0.9f)), paint);
            shape.inset(unit * 2f, unit * 2f);
            paint.setColor(PANEL_EDGE);
            Pixels.round(canvas, shape, unit * 4f, Math.max(1f, Math.round(unit * 0.9f)), paint);
            shape.inset(unit * 1.5f, unit * 1.5f);
            paint.setColor(PANEL);
            Pixels.round(canvas, shape, unit * 3f, Math.max(1f, Math.round(unit * 0.9f)), paint);
            if (glow != null && glow.getWidth() > 0) drawGlow(canvas);
            super.onDraw(canvas);
        }

        private void drawGlow(Canvas canvas) {
            int x = 0, y = 0;
            View step = glow;
            while (step != null && step != this) {
                x += step.getLeft();
                y += step.getTop();
                step = step.getParent() instanceof View ? (View) step.getParent() : null;
            }
            spot.set(x, y, x + glow.getWidth(), y + glow.getHeight());
            float time = (android.os.SystemClock.uptimeMillis() % 1800L) / 1800f;
            float pulse = 0.5f - 0.5f * (float) Math.cos(time * Math.PI * 2);
            float px = Math.max(1f, Math.round(unit * 0.9f));
            float reach = unit * (6f + 2.4f * pulse);
            for (int ring = GLOW_RINGS; ring > 0; ring--) {
                float out = reach * ring / GLOW_RINGS;
                shape.set(spot.left - out, spot.top - out, spot.right + out, spot.bottom + out);
                paint.setColor(ring > 2 ? 0xFFFFA000 : 0xFFFFD040);
                paint.setAlpha(Math.round(255f * (0.15f + 0.10f * pulse + (GLOW_RINGS - ring) * 0.07f)));
                Pixels.round(canvas, shape, unit * 3f + out, px, paint);
            }
            float dot = Math.max(1f, Math.round(unit * 0.8f));
            for (int i = 0; i < SPARKS; i++) {
                float phase = (time + i * 0.382f) % 1f;
                float light = (float) Math.sin(phase * Math.PI);
                if (light < 0.25f) continue;
                float along = (i * 0.618f + 0.09f) % 1f;
                boolean over = i % 2 == 0;
                float sx = Math.round(spot.left + along * spot.width());
                float sy = Math.round((over ? spot.top - unit * 3.4f : spot.bottom + unit * 3f) + (over ? -phase : phase) * unit * 2f);
                float arm = light > 0.7f ? dot * 2f : dot;
                paint.setColor(0xFFFFFBE0);
                paint.setAlpha(Math.round(255f * light));
                canvas.drawRect(sx - arm, sy - dot / 2f, sx + arm, sy + dot / 2f, paint);
                canvas.drawRect(sx - dot / 2f, sy - arm, sx + dot / 2f, sy + arm, paint);
            }
            paint.setAlpha(255);
            glow.shine = time;
            glow.invalidate();
            if (isShown()) postInvalidateOnAnimation();
        }
    }

    static final class PixelButton extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();
        private String label;
        private boolean down;
        private boolean marked;
        private boolean gold;
        float unit = 1f;
        float shine;

        PixelButton(Context context, String label, Typeface face) {
            super(context);
            this.label = label;
            text.setTypeface(face);
            text.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
            setFocusable(true);
            setContentDescription(label);
        }

        void setLabel(String label) {
            this.label = label;
            setContentDescription(label);
            invalidate();
        }

        String label() {
            return label;
        }

        void setGold(boolean gold) {
            this.gold = gold;
            invalidate();
        }

        void setMarked(boolean marked) {
            if (this.marked == marked) return;
            this.marked = marked;
            invalidate();
        }

        @Override
        public boolean performClick() {
            Context context = getContext();
            if (isEnabled() && context instanceof MainActivity) ((MainActivity) context).feel(SettingsActivity.Feel.BUTTON);
            return super.performClick();
        }

        @Override
        public void onHoverChanged(boolean hovered) {
            super.onHoverChanged(hovered);
            invalidate();
        }

        @Override
        protected void onFocusChanged(boolean gainFocus, int direction, Rect previous) {
            super.onFocusChanged(gainFocus, direction, previous);
            invalidate();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) return false;
            int action = event.getActionMasked();
            boolean inside = event.getX() >= 0 && event.getY() >= 0 && event.getX() <= getWidth() && event.getY() <= getHeight();
            if (action == MotionEvent.ACTION_DOWN) {
                down = true;
            } else if (action == MotionEvent.ACTION_UP) {
                boolean click = down && inside;
                down = false;
                if (click) performClick();
            } else if (action == MotionEvent.ACTION_CANCEL || (action == MotionEvent.ACTION_MOVE && !inside)) {
                down = false;
            }
            invalidate();
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float drop = down || isPressed() ? unit * 1.5f : 0f;
            int alpha = 255;
            boolean off = !isEnabled();
            boolean lit = isEnabled() && (marked || isFocused() || isHovered());
            paint.setColor(off ? 0xFFA79A7C : DARK);
            paint.setAlpha(alpha);
            shape.set(0, unit * 1.5f, getWidth(), getHeight());
            Pixels.round(canvas, shape, unit * 3f, Math.max(1f, Math.round(unit * 0.9f)), paint);
            shape.set(0, drop, getWidth(), getHeight() - unit * 1.5f + drop);
            Pixels.round(canvas, shape, unit * 3f, Math.max(1f, Math.round(unit * 0.9f)), paint);
            float px = Math.max(1f, Math.round(unit * 0.9f));
            paint.setColor(off ? 0xFFE9E3C2 : lit ? ORANGE : gold ? GOLD : Color.WHITE);
            paint.setAlpha(alpha);
            shape.inset(unit * 1.5f, unit * 1.5f);
            Pixels.round(canvas, shape, unit * 2f, px, paint);
            if (lit) {
                float ring = unit * (gold ? 1.8f : 1.5f);
                paint.setColor(gold ? GOLD : Color.WHITE);
                paint.setAlpha(alpha);
                shape.inset(ring, ring);
                Pixels.round(canvas, shape, unit * 1.5f, px, paint);
            }
            if (gold) {
                paint.setColor(GOLD_LIGHT);
                paint.setAlpha(alpha);
                canvas.drawRect(shape.left + px * 2f, shape.top + px, shape.right - px * 2f, shape.top + px * 2f, paint);
                paint.setColor(GOLD_DEEP);
                paint.setAlpha(alpha);
                canvas.drawRect(shape.left + px * 2f, shape.bottom - px * 2f, shape.right - px * 2f, shape.bottom - px, paint);
                float sweep = shape.left - unit * 16f + (shape.width() + unit * 32f) * Math.min(1f, shine * 1.7f);
                canvas.save();
                canvas.clipRect(shape.left + px, shape.top + px * 2f, shape.right - px, shape.bottom - px * 2f);
                paint.setColor(0x99FFF6C8);
                int steps = Math.max(1, (int) Math.ceil(shape.height() / (px * 2f)));
                for (int i = 0; i < steps; i++) {
                    float y = shape.top + i * px * 2f;
                    float x = Math.round(sweep - i * px);
                    canvas.drawRect(x, y, x + unit * 7f, y + px * 2f, paint);
                    canvas.drawRect(x + unit * 9f, y, x + unit * 11f, y + px * 2f, paint);
                }
                canvas.restore();
            }
            text.setColor(off ? 0xFFB9AC8A : gold ? GOLD_INK : ORANGE);
            text.setAlpha(alpha);
            text.setTextSize(unit * 9f);
            float room = getWidth() - unit * 9f;
            float wide = text.measureText(label);
            if (wide > room && room > 0f) text.setTextSize(unit * 9f * room / wide);
            canvas.drawText(label, getWidth() / 2f, (getHeight() - unit * 1.5f) / 2f + drop + unit * 3.2f, text);
        }
    }

    NamePanel(Context context, Typeface face) {
        super(context);
        bigDisplay = SettingsActivity.bigScreen(context);
        card = new Card(context);
        title = new TextView(context);
        title.setTypeface(face);
        title.setTextColor(ORANGE);
        title.setGravity(Gravity.CENTER);
        message = new TextView(context);
        message.setTypeface(face);
        message.setTextColor(DARK);
        message.setGravity(Gravity.CENTER);
        field = new EditText(context);
        field.setTypeface(face);
        field.setTextColor(DARK);
        field.setHintTextColor(0x99543847);
        field.setHint("TYPE A NAME");
        field.setSingleLine(true);
        field.setGravity(Gravity.CENTER);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setFilters(new InputFilter[] {new InputFilter.LengthFilter(SettingsActivity.Leaderboard.NAME_MAX)});
        field.setContentDescription("Leaderboard name");
        LinearLayout info = new LinearLayout(context);
        info.setOrientation(LinearLayout.HORIZONTAL);
        status = new TextView(context);
        status.setTypeface(face);
        status.setTextColor(0xB3543847);
        counter = new TextView(context);
        counter.setTypeface(face);
        counter.setTextColor(0xB3543847);
        counter.setGravity(Gravity.END);
        counter.setSingleLine(true);
        info.addView(status, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        info.addView(counter, new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        LinearLayout buttons = new LinearLayout(context);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        cancel = new PixelButton(context, "CANCEL", face);
        ok = new PixelButton(context, "OK", face);
        random = new PixelButton(context, "RANDOM", face);
        random.setContentDescription("Make a random name nobody has");
        buttons.addView(cancel);
        buttons.addView(random);
        buttons.addView(ok);
        card.addView(title);
        card.addView(message);
        card.addView(field);
        card.addView(info);
        card.addView(buttons);
        holder = new FrameLayout(context);
        holder.addView(card, new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        addView(holder, new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP));
        setVisibility(GONE);
        setClickable(false);

        ok.setOnClickListener(v -> submit());
        random.setOnClickListener(v -> {
            if (busy || rolling || listener == null) return;
            rolling = true;
            random.setEnabled(false);
            refreshState("Finding a free name...");
            listener.roll();
        });
        cancel.setOnClickListener(v -> {
            if (!busy && listener != null) listener.cancel();
        });
        if (bigDisplay) field.setOnFocusChangeListener((view, focused) -> {
            if (unit > 0f) styleField();
        });
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            submit();
            return true;
        });
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                if (busy || filling) return;
                if (rolling) stopRolling();
                refreshState(null);
            }
        });
    }

    private void stopRolling() {
        rolling = false;
        random.setEnabled(!busy);
    }

    void rolled(String name, boolean checked) {
        if (!rolling || busy || !isOpen()) return;
        stopRolling();
        filling = true;
        field.setText(name);
        field.setSelection(field.getText() == null ? 0 : field.getText().length());
        filling = false;
        refreshState(checked ? "Nobody has this name yet" : null);
    }

    void open(boolean firstTime, String current, boolean beside, Listener listener) {
        this.firstTime = firstTime;
        this.listener = listener;
        busy = false;
        rolling = false;
        random.setLabel(firstTime ? "RANDOM NAME" : "RANDOM");
        random.setEnabled(true);
        cancel.setEnabled(true);
        unit = -1f;
        title.setText(firstTime ? "CHOOSE A NAME" : "YOUR NAME");
        message.setText(firstTime ? "Shown on the online leaderboard. Type your own or get a random one. Fair rounds post automatically; you can turn that off in Settings > Leaderboard." : "");
        message.setVisibility(firstTime ? VISIBLE : GONE);
        cancel.setVisibility(firstTime ? GONE : VISIBLE);
        field.setEnabled(true);
        field.setText(current == null ? "" : current);
        field.setSelection(field.getText() == null ? 0 : field.getText().length());
        refreshState(null);
        closing = false;
        measureDirty = true;
        setVisibility(VISIBLE);
        float travel = Math.max(1f, unit) * 16f;
        card.animate().cancel();
        card.setAlpha(0f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.setTranslationX(beside ? travel : 0f);
        card.setTranslationY(beside ? 0f : travel);
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f).translationY(0f).setStartDelay(40).setDuration(280)
                .setInterpolator(new DecelerateInterpolator(1.8f)).withLayer().start();
        if (bigDisplay) {
            random.setFocusableInTouchMode(true);
            random.requestFocus();
            return;
        }
        field.requestFocus();
        post(() -> {
            InputMethodManager keyboard = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    void close(boolean beside) {
        if (getVisibility() != VISIBLE || closing) return;
        InputMethodManager keyboard = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
        field.clearFocus();
        busy = false;
        listener = null;
        closing = true;
        float travel = Math.max(1f, unit) * 12f;
        card.animate().cancel();
        card.animate().alpha(0f).scaleX(0.97f).scaleY(0.97f).translationX(beside ? travel : 0f).translationY(beside ? 0f : travel)
                .setStartDelay(0).setDuration(160).setInterpolator(new AccelerateInterpolator(1.4f)).withLayer().withEndAction(() -> {
                    if (!closing) return;
                    closing = false;
                    setVisibility(GONE);
                }).start();
    }

    boolean isOpen() {
        return getVisibility() == VISIBLE && !closing;
    }

    boolean cancellable() {
        return !firstTime && !busy;
    }

    void setBusy(boolean busy) {
        this.busy = busy;
        field.setEnabled(!busy);
        cancel.setEnabled(!busy);
        rolling = false;
        random.setEnabled(!busy);
        refreshState(busy ? "Checking..." : null);
    }

    void showError(String error) {
        setBusy(false);
        refreshState(error);
    }

    private String typedName() {
        return SettingsActivity.Leaderboard.cleanName(field.getText() == null ? "" : field.getText().toString());
    }

    private void refreshState(String note) {
        String raw = field.getText() == null ? "" : field.getText().toString();
        boolean valid = !typedName().isEmpty();
        boolean good = "Nobody has this name yet".equals(note);
        boolean error = note != null && !good && !note.endsWith("...");
        if (note == null && !raw.isEmpty() && !valid) {
            note = "Use at least one letter or number";
            error = true;
        }
        String shown = note != null ? note : HELP;
        if (!shown.contentEquals(status.getText())) measureDirty = true;
        status.setText(shown);
        status.setTextColor(error ? ORANGE : good ? FREE : 0xB3543847);
        counter.setText(raw.length() + "/" + SettingsActivity.Leaderboard.NAME_MAX);
        ok.setEnabled(valid && !busy);
    }

    private void submit() {
        if (busy || listener == null) return;
        String name = typedName();
        if (name.isEmpty()) {
            refreshState("Use at least one letter or number");
            return;
        }
        setBusy(true);
        listener.submit(name);
    }

    int panelHeight(float unit) {
        applyUnit(unit);
        if (measureDirty || measuredUnit != this.unit) {
            card.measure(MeasureSpec.makeMeasureSpec(Math.round(WIDTH_UNITS * this.unit), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            measuredHeight = card.getMeasuredHeight();
            measuredUnit = this.unit;
            measureDirty = false;
        }
        return measuredHeight;
    }

    void place(int left, int top, float unit) {
        applyUnit(unit);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card.getLayoutParams();
        int width = Math.round(WIDTH_UNITS * this.unit);
        if (params.width != width) {
            params.width = width;
            card.setLayoutParams(params);
        }
        if (holder.getTranslationX() != left) holder.setTranslationX(left);
        if (holder.getTranslationY() != top) holder.setTranslationY(top);
    }

    private void applyUnit(float unit) {
        if (Math.abs(unit - this.unit) < 0.01f * Math.max(0.01f, this.unit)) return;
        this.unit = unit;
        measureDirty = true;
        card.unit = unit;
        int side = Math.round(10f * unit);
        card.setPadding(side, Math.round(9f * unit), side, Math.round(9f * unit));
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, 13f * unit);
        message.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.5f * unit);
        field.setTextSize(TypedValue.COMPLEX_UNIT_PX, 10f * unit);
        status.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.5f * unit);
        counter.setTextSize(TypedValue.COMPLEX_UNIT_PX, 6.5f * unit);
        styleField();
        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        messageParams.topMargin = Math.round(4f * unit);
        message.setLayoutParams(messageParams);
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, Math.round(22f * unit));
        fieldParams.topMargin = Math.round(7f * unit);
        field.setLayoutParams(fieldParams);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        infoParams.topMargin = Math.round(3f * unit);
        ((View) status.getParent()).setLayoutParams(infoParams);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, Math.round(24f * unit));
        rowParams.topMargin = Math.round(7f * unit);
        ((View) ok.getParent()).setLayoutParams(rowParams);
        int gap = Math.round(4f * unit);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(Math.round(56f * unit), LayoutParams.MATCH_PARENT);
        cancel.setLayoutParams(cancelParams);
        LinearLayout.LayoutParams randomParams = new LinearLayout.LayoutParams(Math.round((firstTime ? 98f : 60f) * unit), LayoutParams.MATCH_PARENT);
        randomParams.leftMargin = firstTime ? 0 : gap;
        randomParams.rightMargin = gap;
        random.setLayoutParams(randomParams);
        ok.setLayoutParams(new LinearLayout.LayoutParams(Math.round((firstTime ? 74f : 54f) * unit), LayoutParams.MATCH_PARENT));
        for (PixelButton button : new PixelButton[] {cancel, random, ok}) {
            button.unit = unit;
            button.invalidate();
        }
    }

    private void styleField() {
        boolean lit = bigDisplay && field.isFocused();
        GradientDrawable box = new GradientDrawable();
        box.setColor(PANEL_EDGE);
        box.setCornerRadius(3f * unit);
        box.setStroke(Math.max(1, Math.round((lit ? 2.2f : 1.5f) * unit)), lit ? ORANGE : DARK);
        field.setBackground(box);
        int side = Math.round(6f * unit);
        field.setPadding(side, 0, side, 0);
    }

    EditText field() {
        return field;
    }

    PixelButton okButton() {
        return ok;
    }

    PixelButton randomButton() {
        return random;
    }

    PixelButton cancelButton() {
        return cancel;
    }

    String statusText() {
        return String.valueOf(status.getText());
    }
}

final class FastBytes extends java.io.OutputStream {
    private byte[] data;
    private int size;

    FastBytes(int capacity) {
        data = new byte[Math.max(64, capacity)];
    }

    void reset() {
        size = 0;
    }

    private void room(int extra) {
        if (size + extra <= data.length) return;
        data = java.util.Arrays.copyOf(data, Math.max(data.length * 2, size + extra));
    }

    @Override
    public void write(int value) {
        room(1);
        data[size++] = (byte) value;
    }

    @Override
    public void write(byte[] source, int offset, int length) {
        room(length);
        System.arraycopy(source, offset, data, size, length);
        size += length;
    }

    byte[] toByteArray() {
        return java.util.Arrays.copyOf(data, size);
    }
}

final class MemoryPrefs implements SharedPreferences {
    private final java.util.Map<String, Object> values = new java.util.concurrent.ConcurrentHashMap<>();

    MemoryPrefs(java.util.Map<String, Object> initial) {
        for (java.util.Map.Entry<String, Object> entry : initial.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) values.put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public java.util.Map<String, ?> getAll() {
        return new java.util.HashMap<>(values);
    }

    @Override
    public String getString(String key, String fallback) {
        Object value = values.get(key);
        return value instanceof String ? (String) value : fallback;
    }

    @SuppressWarnings("unchecked")
    public java.util.Set<String> getStringSet(String key, java.util.Set<String> fallback) {
        Object value = values.get(key);
        return value instanceof java.util.Set ? new java.util.HashSet<>((java.util.Set<String>) value) : fallback;
    }

    @Override
    public int getInt(String key, int fallback) {
        Object value = values.get(key);
        return value instanceof Integer ? (Integer) value : fallback;
    }

    @Override
    public long getLong(String key, long fallback) {
        Object value = values.get(key);
        return value instanceof Long ? (Long) value : fallback;
    }

    @Override
    public float getFloat(String key, float fallback) {
        Object value = values.get(key);
        return value instanceof Float ? (Float) value : fallback;
    }

    @Override
    public boolean getBoolean(String key, boolean fallback) {
        Object value = values.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    @Override
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new MemoryEditor();
    }

    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }

    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }

    final class MemoryEditor implements Editor {
        private final java.util.Map<String, Object> changes = new java.util.HashMap<>();
        private boolean clear;

        @Override
        public Editor putString(String key, String value) {
            changes.put(key, value);
            return this;
        }

        public Editor putStringSet(String key, java.util.Set<String> value) {
            changes.put(key, value == null ? null : new java.util.HashSet<>(value));
            return this;
        }

        @Override
        public Editor putInt(String key, int value) {
            changes.put(key, value);
            return this;
        }

        @Override
        public Editor putLong(String key, long value) {
            changes.put(key, value);
            return this;
        }

        @Override
        public Editor putFloat(String key, float value) {
            changes.put(key, value);
            return this;
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            changes.put(key, value);
            return this;
        }

        @Override
        public Editor remove(String key) {
            changes.put(key, null);
            return this;
        }

        @Override
        public Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            if (clear) values.clear();
            for (java.util.Map.Entry<String, Object> entry : changes.entrySet()) {
                if (entry.getValue() == null) values.remove(entry.getKey());
                else values.put(entry.getKey(), entry.getValue());
            }
            return true;
        }

        @Override
        public void apply() {
            commit();
        }
    }
}

final class Challenges {
    static final int FLAPS_PER_SECOND = 15;
    static final long DAY_MS = 86400000L;
    static final long ROUND_MS = 8L * 3600000L;
    static final long ROUNDS_PER_DAY = DAY_MS / ROUND_MS;
    static final int EASY = 0;
    static final int MEDIUM = 1;
    static final int HARD = 2;
    static final int EXTREME = 3;
    static final int TIERS = 4;
    static final int MAIN = 7;
    static final int[] REWARD = {50, 100, 200, 500};
    static final String[] TIER_NAMES = {"EASY", "MEDIUM", "HARD", "EXTREME"};
    static final int BONUS = 150;
    static final int STREAK_STEP = 25;
    static final int STREAK_CAP = 6;
    static final int MAX_BALANCE = 99999999;

    static final int SCORE = 1;
    static final int TOTAL = 2;
    static final int ROUNDS = 3;
    static final int SECONDS = 4;
    static final int EXACT = 5;
    static final int THRIFTY = 6;
    static final int BEAT_WEEK = 7;
    static final int FLAPS = 8;

    static final int ANY = 0;
    static final int CLASSIC = 1;
    static final int STORM = 2;
    static final int UPSIDE = 3;
    static final int DIZZY = 4;
    static final int REVERSE = 5;
    static final int RAMP = 6;
    static final int SHRINK = 7;
    static final int GIANT = 8;
    static final int WIDE = 9;
    static final String[] TWIST_NAMES = {"", "Classic physics", "Thunderstorm", "Upside down", "Dizzy bird", "Reverse pipes",
            "Speed ramp", "Shrinking gaps", "Giant bird", "Wide pipes"};

    private static final Object[][][] TWISTS = {
            {},
            {},
            {{SettingsActivity.PREF_WEATHER_EFFECT, 2, SettingsActivity.DEFAULT_WEATHER_EFFECT},
                    {SettingsActivity.PREF_LIGHTNING_SCORES, SettingsActivity.DEFAULT_LIGHTNING_SCORES, SettingsActivity.DEFAULT_LIGHTNING_SCORES},
                    {SettingsActivity.PREF_MEGA_STRIKE_SCORE, SettingsActivity.DEFAULT_MEGA_STRIKE_SCORE, SettingsActivity.DEFAULT_MEGA_STRIKE_SCORE}},
            {{SettingsActivity.PREF_UPSIDE_DOWN_ENABLED, true, SettingsActivity.DEFAULT_UPSIDE_DOWN_ENABLED}},
            {{SettingsActivity.PREF_DRUNK_MODE_ENABLED, true, SettingsActivity.DEFAULT_DRUNK_MODE_ENABLED},
                    {SettingsActivity.PREF_DRUNK_MODE_STRENGTH, 1.0f, SettingsActivity.DEFAULT_DRUNK_MODE_STRENGTH}},
            {{SettingsActivity.PREF_REVERSE_PIPES_ENABLED, true, SettingsActivity.DEFAULT_REVERSE_PIPES_ENABLED}},
            {{SettingsActivity.PREF_SPEED_RAMP, 10, SettingsActivity.DEFAULT_SPEED_RAMP},
                    {SettingsActivity.PREF_RAMP_TOP_SPEED, SettingsActivity.DEFAULT_RAMP_TOP_SPEED, SettingsActivity.DEFAULT_RAMP_TOP_SPEED}},
            {{SettingsActivity.PREF_GAP_SHRINK, 5, SettingsActivity.DEFAULT_GAP_SHRINK},
                    {SettingsActivity.PREF_RAMP_MIN_GAP, SettingsActivity.DEFAULT_RAMP_MIN_GAP, SettingsActivity.DEFAULT_RAMP_MIN_GAP}},
            {{SettingsActivity.PREF_BIRD_SIZE, 1.5f, SettingsActivity.DEFAULT_BIRD_SIZE}},
            {{SettingsActivity.PREF_PIPE_WIDTH, 1.6f, SettingsActivity.DEFAULT_PIPE_WIDTH}},
    };

    static final class Goal {
        final String id;
        final int tier;
        final int kind;
        final int target;
        final int extra;
        final int twist;

        Goal(String id, int tier, int kind, int target, int extra, int twist) {
            this.id = id;
            this.tier = tier;
            this.kind = kind;
            this.target = target;
            this.extra = extra;
            this.twist = twist;
        }

        boolean single() {
            return kind == SCORE || kind == SECONDS || kind == EXACT || kind == THRIFTY || kind == BEAT_WEEK;
        }

        int goal() {
            return single() && kind != SCORE && kind != SECONDS ? 1 : target;
        }

        private String titleText;

        String title() {
            if (titleText == null) titleText = makeTitle();
            return titleText;
        }

        private String makeTitle() {
            String where = twistPhrase(twist);
            switch (kind) {
                case SCORE: return "Score " + target + " in one round" + where;
                case TOTAL: return "Score " + target + " points in total" + where;
                case ROUNDS: return "Score " + extra + " or more in " + target + " rounds" + where;
                case SECONDS: return "Stay alive for " + target + " seconds" + where;
                case EXACT: return "Crash on exactly " + target + " points" + where;
                case THRIFTY: return "Score " + target + " using " + extra + " flaps or fewer" + where;
                case BEAT_WEEK: return target > 5 ? "Beat your best this week with " + target + "+" + where : "Beat your best score this week" + where;
                case FLAPS: return "Flap " + target + " times" + where;
                default: return "Challenge";
            }
        }
    }

    static String twistPhrase(int twist) {
        switch (twist) {
            case CLASSIC: return " with Classic physics";
            case STORM: return " in a thunderstorm";
            case UPSIDE: return " upside down";
            case DIZZY: return " as a dizzy bird";
            case REVERSE: return " with reversed pipes";
            case RAMP: return " as the speed ramps up";
            case SHRINK: return " as the gaps shrink";
            case GIANT: return " as a giant bird";
            case WIDE: return " with extra wide pipes";
            default: return "";
        }
    }

    static final Goal[] EASY_POOL = {
            new Goal("e1", EASY, SCORE, 10, 0, ANY),
            new Goal("e2", EASY, SCORE, 15, 0, ANY),
            new Goal("e3", EASY, TOTAL, 30, 0, ANY),
            new Goal("e4", EASY, ROUNDS, 3, 3, ANY),
            new Goal("e5", EASY, SECONDS, 20, 0, ANY),
            new Goal("e6", EASY, FLAPS, 100, 0, ANY),
            new Goal("e7", EASY, SCORE, 5, 0, UPSIDE),
            new Goal("e8", EASY, SCORE, 5, 0, STORM),
            new Goal("e9", EASY, SCORE, 5, 0, REVERSE),
            new Goal("e10", EASY, SCORE, 8, 0, CLASSIC),
            new Goal("e11", EASY, EXACT, 7, 0, ANY),
            new Goal("e12", EASY, SCORE, 5, 0, GIANT),
            new Goal("e13", EASY, SCORE, 5, 0, DIZZY),
            new Goal("e14", EASY, SCORE, 8, 0, WIDE),
            new Goal("e15", EASY, TOTAL, 20, 0, STORM),
    };

    static final Goal[] MEDIUM_POOL = {
            new Goal("m1", MEDIUM, SCORE, 25, 0, ANY),
            new Goal("m2", MEDIUM, SCORE, 40, 0, ANY),
            new Goal("m3", MEDIUM, TOTAL, 100, 0, ANY),
            new Goal("m4", MEDIUM, ROUNDS, 5, 10, ANY),
            new Goal("m5", MEDIUM, SECONDS, 45, 0, ANY),
            new Goal("m6", MEDIUM, SCORE, 15, 0, STORM),
            new Goal("m7", MEDIUM, SCORE, 12, 0, UPSIDE),
            new Goal("m8", MEDIUM, SCORE, 12, 0, REVERSE),
            new Goal("m9", MEDIUM, SCORE, 20, 0, CLASSIC),
            new Goal("m10", MEDIUM, EXACT, 13, 0, ANY),
            new Goal("m11", MEDIUM, THRIFTY, 15, 40, ANY),
            new Goal("m12", MEDIUM, SCORE, 15, 0, WIDE),
            new Goal("m13", MEDIUM, SCORE, 10, 0, DIZZY),
            new Goal("m14", MEDIUM, SCORE, 20, 0, RAMP),
            new Goal("m15", MEDIUM, FLAPS, 400, 0, ANY),
            new Goal("m16", MEDIUM, SCORE, 12, 0, GIANT),
            new Goal("m17", MEDIUM, SCORE, 20, 0, SHRINK),
            new Goal("m18", MEDIUM, TOTAL, 50, 0, STORM),
    };

    static final Goal[] HARD_POOL = {
            new Goal("h1", HARD, SCORE, 50, 0, ANY),
            new Goal("h2", HARD, SCORE, 75, 0, ANY),
            new Goal("h3", HARD, TOTAL, 300, 0, ANY),
            new Goal("h4", HARD, ROUNDS, 10, 15, ANY),
            new Goal("h5", HARD, SECONDS, 90, 0, ANY),
            new Goal("h6", HARD, TOTAL, 100, 0, STORM),
            new Goal("h7", HARD, SCORE, 30, 0, STORM),
            new Goal("h8", HARD, SCORE, 25, 0, UPSIDE),
            new Goal("h9", HARD, SCORE, 25, 0, REVERSE),
            new Goal("h10", HARD, SCORE, 40, 0, CLASSIC),
            new Goal("h11", HARD, EXACT, 42, 0, ANY),
            new Goal("h12", HARD, BEAT_WEEK, 25, 0, ANY),
            new Goal("h13", HARD, THRIFTY, 30, 75, ANY),
            new Goal("h14", HARD, SCORE, 30, 0, SHRINK),
            new Goal("h15", HARD, SCORE, 25, 0, GIANT),
            new Goal("h16", HARD, SCORE, 40, 0, RAMP),
            new Goal("h17", HARD, SCORE, 20, 0, DIZZY),
            new Goal("h18", HARD, SCORE, 30, 0, WIDE),
    };

    static final Goal[] EXTREME_POOL = {
            new Goal("x1", EXTREME, SCORE, 150, 0, ANY),
            new Goal("x2", EXTREME, SCORE, 250, 0, ANY),
            new Goal("x3", EXTREME, TOTAL, 1000, 0, ANY),
            new Goal("x4", EXTREME, SECONDS, 240, 0, ANY),
            new Goal("x5", EXTREME, SCORE, 75, 0, STORM),
            new Goal("x6", EXTREME, SCORE, 60, 0, UPSIDE),
            new Goal("x7", EXTREME, SCORE, 60, 0, REVERSE),
            new Goal("x8", EXTREME, SCORE, 100, 0, CLASSIC),
            new Goal("x9", EXTREME, EXACT, 100, 0, ANY),
            new Goal("x10", EXTREME, THRIFTY, 50, 125, ANY),
            new Goal("x11", EXTREME, SCORE, 60, 0, SHRINK),
            new Goal("x12", EXTREME, SCORE, 50, 0, GIANT),
            new Goal("x13", EXTREME, SCORE, 80, 0, RAMP),
            new Goal("x14", EXTREME, SCORE, 50, 0, DIZZY),
            new Goal("x15", EXTREME, SCORE, 75, 0, WIDE),
            new Goal("x16", EXTREME, ROUNDS, 10, 30, ANY),
            new Goal("x17", EXTREME, FLAPS, 3000, 0, ANY),
            new Goal("x18", EXTREME, TOTAL, 300, 0, STORM),
            new Goal("x19", EXTREME, BEAT_WEEK, 100, 0, ANY),
            new Goal("x20", EXTREME, ROUNDS, 5, 25, UPSIDE),
    };

    private Challenges() {
    }

    static long day(long time) {
        return time >= 0 ? time / ROUND_MS : (time - ROUND_MS + 1) / ROUND_MS;
    }

    static long dayEnds(long day) {
        return (day + 1L) * ROUND_MS;
    }

    static long streakDay(long round) {
        return round >= 0 ? round / ROUNDS_PER_DAY : (round - ROUNDS_PER_DAY + 1) / ROUNDS_PER_DAY;
    }

    static Goal find(String id) {
        if (id == null) return null;
        for (Goal[] pool : new Goal[][] {EASY_POOL, MEDIUM_POOL, HARD_POOL, EXTREME_POOL}) {
            for (Goal goal : pool) if (goal.id.equals(id)) return goal;
        }
        return null;
    }

    static Goal[] forDay(long day) {
        Random random = new Random(day * 0x9E3779B97F4A7C15L + 0x2545F4914F6CDD1DL);
        Goal[] picked = new Goal[TIERS];
        Goal[][] pools = {EASY_POOL, MEDIUM_POOL, HARD_POOL, EXTREME_POOL};
        for (int tier = 0; tier < TIERS; tier++) {
            Goal[] pool = pools[tier];
            Goal choice = pool[random.nextInt(pool.length)];
            for (int tries = 0; tries < 12 && clashes(choice, picked, tier); tries++) choice = pool[random.nextInt(pool.length)];
            picked[tier] = choice;
        }
        return picked;
    }

    private static boolean clashes(Goal choice, Goal[] picked, int count) {
        for (int i = 0; i < count; i++) {
            Goal other = picked[i];
            if (choice.twist != ANY && choice.twist == other.twist) return true;
            if (choice.twist == ANY && other.twist == ANY && choice.kind == other.kind) return true;
        }
        return false;
    }

    static Object[][] twistKeys(int twist) {
        return twist >= 0 && twist < TWISTS.length ? TWISTS[twist] : new Object[0][];
    }

    static Map<String, Object> overlay(int twist) {
        Map<String, Object> values = new TreeMap<>();
        if (twist == CLASSIC) {
            values.putAll(SettingsActivity.classicRuleValues());
            return values;
        }
        for (Object[] key : twistKeys(twist)) values.put((String) key[0], key[1]);
        if (twist == STORM) values.put(SettingsActivity.PREF_SCREEN_SHAKE_ENABLED, true);
        return values;
    }

    static int modeOf(int twist, Map<String, ?> prefs) {
        if (twist == ANY) return SettingsActivity.fairPlayMode(prefs);
        if (twist == CLASSIC) {
            return SettingsActivity.fairPlayMode(prefs) == SettingsActivity.FAIR_CLASSIC ? SettingsActivity.FAIR_CLASSIC : SettingsActivity.FAIR_NONE;
        }
        if (twist < 0 || twist >= TWISTS.length) return SettingsActivity.FAIR_NONE;
        Map<String, Object> rest = new TreeMap<>();
        for (Map.Entry<String, ?> entry : prefs.entrySet()) {
            if (entry.getKey() != null) rest.put(entry.getKey(), entry.getValue());
        }
        for (Object[] key : TWISTS[twist]) {
            String name = (String) key[0];
            Object value = prefs.containsKey(name) ? prefs.get(name) : key[2];
            if (!SettingsActivity.samePref(value, key[1])) return SettingsActivity.FAIR_NONE;
            rest.remove(name);
        }
        return SettingsActivity.fairPlayMode(rest);
    }

    static boolean fits(Goal goal, Map<String, ?> prefs) {
        return goal != null && modeOf(goal.twist, prefs) != SettingsActivity.FAIR_NONE;
    }

    static boolean fits(Goal goal, int twist, int restMode) {
        if (goal == null || restMode == SettingsActivity.FAIR_NONE) return false;
        if (goal.twist == ANY) return twist == ANY;
        if (goal.twist == CLASSIC) return twist == ANY && restMode == SettingsActivity.FAIR_CLASSIC;
        return twist == goal.twist;
    }

    static int twistOf(Map<String, ?> prefs) {
        if (SettingsActivity.fairPlayMode(prefs) != SettingsActivity.FAIR_NONE) return ANY;
        for (int twist = STORM; twist < TWISTS.length; twist++) {
            if (modeOf(twist, prefs) != SettingsActivity.FAIR_NONE) return twist;
        }
        return -1;
    }

    static String blocker(Goal goal, Map<String, ?> prefs) {
        if (goal == null || fits(goal, prefs)) return null;
        Map<String, Object> rest = new TreeMap<>();
        for (Map.Entry<String, ?> entry : prefs.entrySet()) {
            if (entry.getKey() != null) rest.put(entry.getKey(), entry.getValue());
        }
        if (goal.twist == CLASSIC) rest.putAll(SettingsActivity.classicRuleValues());
        else for (Object[] key : twistKeys(goal.twist)) rest.remove((String) key[0]);
        String key = SettingsActivity.fairPlayBlocker(rest);
        return key == null ? "" : SettingsActivity.fairKeyName(key);
    }

    static int advance(Goal goal, int progress, int score, double seconds, int flaps, int weekBest) {
        int before = Math.max(0, progress);
        if (score < 1) return before;
        switch (goal.kind) {
            case SCORE: return Math.max(before, Math.min(goal.target, score));
            case TOTAL: return Math.min(goal.target, before + score);
            case ROUNDS: return score >= goal.extra ? Math.min(goal.target, before + 1) : before;
            case SECONDS: return Math.max(before, Math.min(goal.target, (int) Math.floor(seconds)));
            case EXACT: return score == goal.target ? 1 : before;
            case THRIFTY: return score >= goal.target && flaps <= goal.extra ? 1 : before;
            case BEAT_WEEK: return score >= goal.target && score > weekBest ? 1 : before;
            case FLAPS: return Math.min(goal.target, before + Math.max(0, Math.min(flaps, (int) Math.floor(seconds * FLAPS_PER_SECOND))));
            default: return before;
        }
    }

    static boolean done(Goal goal, int progress) {
        return goal != null && progress >= goal.goal();
    }

    static int bonus(int streak) {
        return BONUS + STREAK_STEP * Math.max(0, Math.min(STREAK_CAP, streak - 1));
    }
}

final class Shop {
    static final int NAME = 0;
    static final int ROW = 1;
    static final int GLOW = 2;
    static final int MOTION = 3;
    static final int BADGE = 4;
    static final int SKIN = 5;
    static final int HAT = 6;
    static final int TRAIL = 7;
    static final int CRASH = 8;
    static final int FLAP = 9;
    static final int PIPE = 10;
    static final int LAND = 11;
    static final int SCORE = 12;
    static final int SKY = 13;
    static final String KINDS = "nbgaishtcfpldk";
    static final String BOARD_KINDS = "nbgaish";
    static final String[] GROUP_NAMES = {"MY ROW", "MY BIRD", "MY GAME"};
    static final int[][] GROUPS = {{NAME, ROW, GLOW, MOTION, BADGE}, {SKIN, HAT, TRAIL, FLAP, CRASH}, {SKY, PIPE, LAND, SCORE}};
    static final String[] KIND_NAMES = {"NAME", "BANNER", "GLOW", "MOTION", "BADGE", "SKIN", "HAT", "TRAIL", "CRASH", "FLAP", "PIPES", "GROUND", "SCORE", "SKY"};
    static final int EARN_STREAK = 1;
    static final int EARN_COINS = 2;
    static final int EARN_EXTREME = 3;
    static final int VIP_PRICE = 20000;

    static final class Item {
        final String id;
        final int kind;
        final String name;
        final int price;
        final int color;
        final int second;
        final int effect;
        final int earn;
        final int need;
        int slot = -1;
        private String priceText, goalText;
        private String gotText;
        private int gotHave = -1;

        String priceLabel() {
            if (priceText == null) priceText = String.format(java.util.Locale.US, "%,d", price);
            return priceText;
        }

        String goalLabel() {
            if (goalText == null) goalText = goal().toUpperCase(java.util.Locale.US);
            return goalText;
        }

        String gotLabel(int have) {
            int shown = Math.min(have, need);
            if (gotText == null || shown != gotHave) {
                gotHave = shown;
                gotText = String.format(java.util.Locale.US, "%,d / %,d", shown, need);
            }
            return gotText;
        }

        Item(String id, String name, int price, int color, int second, int effect) {
            this(id, name, price, color, second, effect, 0, 0);
        }

        Item(String id, String name, int price, int color, int second, int effect, int earn, int need) {
            this.id = id;
            this.kind = KINDS.indexOf(id.charAt(0));
            this.name = name;
            this.price = price;
            this.color = color;
            this.second = second;
            this.effect = effect;
            this.earn = earn;
            this.need = need;
        }

        boolean earned() {
            return earn != 0;
        }

        boolean dark() {
            return kind == ROW && (effect == 4 || effect == 5 || effect >= 8 && effect < 20 || effect >= 24 && effect < 27);
        }

        boolean onBird() {
            return kind >= SKIN && kind <= FLAP;
        }

        boolean inGame() {
            return kind >= SKIN;
        }

        String place() {
            return onBird() ? "On your bird now" : inGame() ? "In your game now" : "On your row now";
        }

        String cheer() {
            return onBird() ? "Your bird is wearing it" : inGame() ? "It's in your game now" : "It's on your row now";
        }

        String goal() {
            switch (earn) {
                case EARN_STREAK: return need + " day streak";
                case EARN_COINS: return "Earn " + String.format(java.util.Locale.US, "%,d", need) + " coins";
                case EARN_EXTREME: return "Beat " + need + " extreme";
                default: return "";
            }
        }

        boolean reached(int streak, int earnedTotal, int extremes) {
            switch (earn) {
                case EARN_STREAK: return streak >= need;
                case EARN_COINS: return earnedTotal >= need;
                case EARN_EXTREME: return extremes >= need;
                default: return false;
            }
        }
    }

    static final Item[] ITEMS = {
            new Item("n_gold", "Gold", 1500, 0xFFE8A317, 0xFFFFD45C, 0),
            new Item("n_ruby", "Ruby", 1500, 0xFFD62F4B, 0xFFFF6B81, 0),
            new Item("n_emerald", "Emerald", 1500, 0xFF15955A, 0xFF4FD08E, 0),
            new Item("n_sapphire", "Sapphire", 1500, 0xFF2A62D9, 0xFF6F9BFF, 0),
            new Item("n_violet", "Violet", 2000, 0xFF8A3FD6, 0xFFC08BFF, 0),
            new Item("n_bubblegum", "Bubblegum", 2000, 0xFFF0559D, 0xFFFF9CCB, 0),
            new Item("n_mint", "Mint", 2000, 0xFF1FB58E, 0xFF8FF0D0, 0),
            new Item("n_coral", "Coral", 2500, 0xFFFF6F4F, 0xFFFFB09A, 0),
            new Item("n_midnight", "Midnight", 2500, 0xFF2B2F7A, 0xFF6A70D8, 0),
            new Item("n_lime", "Lime", 2500, 0xFF8CD62A, 0xFFC8FF6A, 0),
            new Item("n_tangerine", "Tangerine", 2500, 0xFFFF8A1E, 0xFFFFC07A, 0),
            new Item("n_ice", "Frost", 6000, 0xFF3AA7D8, 0xFFDDF8FF, 1),
            new Item("n_silver", "Silver", 6500, 0xFF97A3B6, 0xFFFFFFFF, 1),
            new Item("n_rose", "Rose gold", 7000, 0xFFD9808C, 0xFFFFE9E0, 1),
            new Item("n_steel", "Dark steel", 7500, 0xFF4A5468, 0xFFC8E4FF, 1),
            new Item("n_fire", "Fire", 9000, 0xFFE0401F, 0xFFFFB43B, 2),
            new Item("n_ocean", "Ocean", 9000, 0xFF1F6FD0, 0xFF2BD3C0, 2),
            new Item("n_toxic", "Toxic", 9000, 0xFF4FAE16, 0xFFD4FF3A, 2),
            new Item("n_dusk", "Dusk", 12000, 0xFFFF7A3C, 0xFFB44CE0, 2),
            new Item("n_candy", "Candy swirl", 10000, 0xFFFF5FA8, 0xFFFFD6E8, 2),
            new Item("n_aurora", "Aurora", 12000, 0xFF2FE0A0, 0xFF9A5CFF, 2),
            new Item("n_bounce", "Bouncy", 10000, 0xFFFFB52E, 0xFFFFFFFF, 11),
            new Item("n_split", "Two tone", 9000, 0xFFFFE15A, 0xFFFF5A4A, 12),
            new Item("n_pop", "Ice pop", 9000, 0xFF8CEBFF, 0xFF4A7BFF, 12),
            new Item("n_wave", "Wavy", 8000, 0xFF2E9BFF, 0xFFBFF0FF, 4),
            new Item("n_ghost", "Mist", 12000, 0xFFF2F6FF, 0xFF8FA8FF, 10),
            new Item("n_neon", "Neon", 14000, 0xFFFF3CD2, 0xFFFFE6FA, 6),
            new Item("n_neongreen", "Neon green", 14000, 0xFF2EF07A, 0xFFE6FFE9, 6),
            new Item("n_neonblue", "Neon blue", 14000, 0xFF2EB8FF, 0xFFE4F8FF, 6),
            new Item("n_glitch", "Glitch", 18000, 0xFF3CF0FF, 0xFFFF2E88, 5),
            new Item("n_stardust", "Stardust", 20000, 0xFF5B3BC4, 0xFFFFB8F4, 13),
            new Item("n_blaze", "Blaze", 22000, 0xFFFF6A1A, 0xFFFFD23C, 9),
            new Item("n_rainbow", "Rainbow", 25000, 0xFFFF5A5A, 0xFF5AB4FF, 3),
            new Item("n_royal", "Royal gold", 28000, 0xFFFFC93C, 0xFFFFF7D0, 7),
            new Item("n_rainwave", "Rainbow wave", 35000, 0xFFFF5A5A, 0xFF5AB4FF, 8),
            new Item("n_legend", "Legend", 0, 0xFFE8A317, 0xFFFFFFFF, 1, EARN_STREAK, 30),
            new Item("b_sky", "Sky", 2500, 0xFF7FCDEB, 0xFFD6F4FF, 0),
            new Item("b_mint", "Mint", 2500, 0xFF8FDDB0, 0xFFE0FAEA, 0),
            new Item("b_peach", "Peach", 2500, 0xFFFFAF8A, 0xFFFFE5D2, 0),
            new Item("b_lilac", "Lilac", 2500, 0xFFC3A6F0, 0xFFEFE4FF, 0),
            new Item("b_lemon", "Lemon", 2500, 0xFFF5D85A, 0xFFFFF6C8, 0),
            new Item("b_sunset", "Sunset", 5000, 0xFFFF9A5C, 0xFFD85FB0, 1),
            new Item("b_candy", "Candy", 6000, 0xFFFFA8C8, 0xFFFFF0F6, 2),
            new Item("b_day", "Daytime", 8000, 0xFF4EC0CA, 0xFFE4F8D8, 6),
            new Item("b_grass", "Grass", 8000, 0xFF73BF2E, 0xFFDED895, 7),
            new Item("b_clouds", "Clouds", 9000, 0xFFBDE8FD, 0xFFFFFFFF, 23),
            new Item("b_desert", "Desert", 11000, 0xFFE8964E, 0xFFFFD68A, 21),
            new Item("b_pipes", "Pipe row", 13000, 0xFF73BF2E, 0xFFC4F070, 20),
            new Item("b_night", "Night city", 10000, 0xFF0A8292, 0xFF00B0C0, 4),
            new Item("b_lava", "Lava", 12000, 0xFF5C1210, 0xFFC93A16, 5),
            new Item("b_gold", "Gold bar", 15000, 0xFFE8B23A, 0xFFFFE79A, 3),
            new Item("b_blossom", "Cherry blossom", 16000, 0xFFFF9CC0, 0xFFFFFFFF, 22),
            new Item("b_snow", "Snowy night", 17000, 0xFFEAF4FF, 0xFF203664, 17),
            new Item("b_reef", "Coral reef", 18000, 0xFFFF8A3C, 0xFF126CA6, 16),
            new Item("b_campfire", "Campfire", 19000, 0xFFFFF0C8, 0xFF2E1648, 19),
            new Item("b_aurora", "Aurora", 20000, 0xFF2CF5A8, 0xFFB15CFF, 9),
            new Item("b_galaxy", "Galaxy", 25000, 0xFF7B3CFF, 0xFFFF5CC8, 10),
            new Item("b_code", "Code rain", 26000, 0xFF2EE86A, 0xFFD8FFE0, 18),
            new Item("b_thunder", "Thunderstorm", 28000, 0xFFDDEBFF, 0xFF5A6FA8, 12),
            new Item("b_synth", "Synthwave", 30000, 0xFFFF3CAC, 0xFF3CE6FF, 13),
            new Item("b_inferno", "Wildfire", 32000, 0xFFFF6A1A, 0xFFFFD23C, 14),
            new Item("b_warp", "Hyperspeed", 36000, 0xFF39E6FF, 0xFFFF4FD8, 11),
            new Item("b_royal", "Royal", 40000, 0xFF420C62, 0xFFFFC93C, 15),
            new Item("b_vault", "Vault", 0, 0xFF8A5A10, 0xFFE8B23A, 8, EARN_COINS, 50000),
            new Item("g_gold", "Gold glow", 4000, 0xFFFFC93C, 0, 0),
            new Item("g_pink", "Pink glow", 3500, 0xFFFF5FA8, 0, 0),
            new Item("g_cyan", "Cyan glow", 3500, 0xFF3FD8F0, 0, 0),
            new Item("g_lime", "Lime glow", 3500, 0xFF8CE04A, 0, 0),
            new Item("g_purple", "Purple glow", 4000, 0xFFA05CFF, 0, 0),
            new Item("g_red", "Red glow", 3500, 0xFFFF4A4A, 0, 0),
            new Item("g_orange", "Orange glow", 3500, 0xFFFF9A2E, 0, 0),
            new Item("g_shadow", "Shadow", 4500, 0xFF2A2038, 0, 0),
            new Item("g_halo", "White glow", 5000, 0xFFFFFFFF, 0, 0),
            new Item("g_fire", "Fire glow", 8000, 0xFFFF7A1F, 0xFFFFD45C, 2),
            new Item("g_stripe", "Bubblegum stripe", 9000, 0xFFFF6AB0, 0xFFFFF4FA, 5),
            new Item("g_runner", "Runner", 12000, 0xFF3FE0F5, 0xFFFFFFFF, 3),
            new Item("g_siren", "Siren", 12000, 0xFFFF3040, 0xFF3A6CFF, 4),
            new Item("g_rainbow", "Rainbow glow", 15000, 0xFFFF5A5A, 0, 1),
            new Item("g_streak", "Unstoppable", 0, 0xFF3FA9F5, 0xFFD8F8FF, 2, EARN_STREAK, 14),
            new Item("a_shimmer", "Shimmer", 5000, 0xFFFFFFFF, 0, 0),
            new Item("a_sparkle", "Sparkles", 8000, 0xFFFFE27A, 0, 1),
            new Item("a_bubbles", "Bubbles", 7000, 0xFF8FDBFF, 0, 2),
            new Item("a_snow", "Snowfall", 7000, 0xFFFFFFFF, 0, 3),
            new Item("a_hearts", "Hearts", 8000, 0xFFFF5F8A, 0, 4),
            new Item("a_notes", "Music", 8000, 0xFFC89CFF, 0, 7),
            new Item("a_embers", "Embers", 10000, 0xFFFF8A2B, 0, 5),
            new Item("a_feathers", "Feathers", 10000, 0xFFF8F0B0, 0, 6),
            new Item("a_rain", "Rain", 8000, 0xFF6AB8FF, 0, 11),
            new Item("a_petals", "Petals", 9000, 0xFFFF8CB8, 0, 13),
            new Item("a_fireflies", "Fireflies", 11000, 0xFFD8FF5A, 0, 12),
            new Item("a_confetti", "Confetti", 12000, 0xFFFF5A5A, 0, 8),
            new Item("a_meteors", "Meteors", 16000, 0xFF8FD4FF, 0, 14),
            new Item("a_coins", "Coin shower", 0, 0xFFFFC93C, 0, 9, EARN_COINS, 10000),
            new Item("a_flock", "Flock", 0, 0xFFFFC93C, 0, 10, EARN_EXTREME, 25),
            new Item("i_star", "Star", 1500, 0xFFFFC93C, 0, 0),
            new Item("i_heart", "Heart", 1500, 0xFFFF4F7B, 0, 1),
            new Item("i_coin", "Coin", 2000, 0xFFFFC93C, 0, 2),
            new Item("i_bolt", "Lightning", 2500, 0xFFFFE04A, 0, 3),
            new Item("i_clover", "Tulip", 2500, 0xFFFF9CC0, 0, 8),
            new Item("i_cherry", "Cherry", 2500, 0xFFF0503C, 0, 9),
            new Item("i_note", "Music note", 3000, 0xFFC89CFF, 0, 10),
            new Item("i_moon", "Moon", 3000, 0xFFFCE36A, 0, 11),
            new Item("i_ghost", "Cloud", 3500, 0xFFE4E4EC, 0, 12),
            new Item("i_pipe", "Pipe", 4000, 0xFF86D33A, 0, 13),
            new Item("i_leaf", "Leaf", 2500, 0xFF86D33A, 0, 26),
            new Item("i_sun", "Sun", 3000, 0xFFFCE36A, 0, 25),
            new Item("i_snowflake", "Snowflake", 3000, 0xFF7CC8FF, 0, 23),
            new Item("i_mushroom", "Mushroom", 3500, 0xFFF0503C, 0, 20),
            new Item("i_pizza", "Pizza", 4000, 0xFFFCE36A, 0, 18),
            new Item("i_duck", "Rubber duck", 4500, 0xFFFCE36A, 0, 29),
            new Item("i_flame", "Flame", 4000, 0xFFFF7A1F, 0, 4),
            new Item("i_shield", "Shield", 4500, 0xFF7CC8FF, 0, 14),
            new Item("i_donut", "Donut", 5000, 0xFFFF9CC0, 0, 24),
            new Item("i_cat", "Cat", 5500, 0xFFFF9A2A, 0, 22),
            new Item("i_gamepad", "Gamepad", 6000, 0xFFC89CFF, 0, 27),
            new Item("i_bird", "Little bird", 6000, 0xFFFFC93C, 0, 5),
            new Item("i_trophy", "Trophy", 7000, 0xFFFFC93C, 0, 15),
            new Item("i_guitar", "Guitar", 7500, 0xFFE8A062, 0, 28),
            new Item("i_acorn", "Acorn", 3500, 0xFFA0642C, 0, 19),
            new Item("i_rocket", "Rocket", 9000, 0xFFF0503C, 0, 21),
            new Item("i_crown", "Crown", 8000, 0xFFFFC93C, 0, 6),
            new Item("i_diamond", "Diamond", 12000, 0xFF7FE3FF, 0, 7),
            new Item("i_hot", "Hot streak", 0, 0xFF3FA9F5, 0, 16, EARN_STREAK, 7),
            new Item("i_gem", "Extreme gem", 0, 0xFFA05CFF, 0, 17, EARN_EXTREME, 10),
            new Item("s_mint", "Mint", 3000, 0xFF7FE8B8, 0, 0),
            new Item("s_bubblegum", "Bubblegum", 3000, 0xFFFF8CC2, 0, 1),
            new Item("s_grape", "Grape", 3000, 0xFFA56BEA, 0, 2),
            new Item("s_snowy", "Snowy", 3500, 0xFFEAF4FA, 0, 3),
            new Item("s_crow", "Crow", 4000, 0xFF3C3C52, 0, 4),
            new Item("s_robin", "Robin", 4500, 0xFFF0703A, 0, 5),
            new Item("s_bee", "Bumblebee", 6000, 0xFFFFD02E, 0, 6),
            new Item("s_mallard", "Mallard", 6500, 0xFF2E8F58, 0, 7),
            new Item("s_penguin", "Penguin", 7000, 0xFF343C5A, 0, 23),
            new Item("s_cow", "Cow", 7500, 0xFFF6F2EC, 0, 11),
            new Item("s_zebra", "Zebra", 8000, 0xFFF4F4F4, 0, 8),
            new Item("s_ladybug", "Ladybug", 8000, 0xFFE83A34, 0, 10),
            new Item("s_moss", "Mossy", 8500, 0xFF74844A, 0, 12),
            new Item("s_tiger", "Tiger", 9000, 0xFFFF9330, 0, 9),
            new Item("s_melon", "Watermelon", 10000, 0xFFFF5A62, 0, 13),
            new Item("s_frog", "Frog", 7500, 0xFF7ACC4A, 0, 14),
            new Item("s_robot", "Robot", 16000, 0xFFA8B6C6, 0, 15),
            new Item("s_glass", "Glass", 18000, 0xFFE4ECFF, 0, 16),
            new Item("s_lava", "Magma", 24000, 0xFFFF6A1E, 0, 17),
            new Item("s_glitch", "Glitch", 28000, 0xFF3AE0F0, 0, 19),
            new Item("s_gold", "Solid gold", 30000, 0xFFFFCB3A, 0, 18),
            new Item("s_galaxy", "Galaxy", 34000, 0xFF6A48C8, 0, 20),
            new Item("s_rainbow", "Rainbow", 38000, 0xFFFF5A5A, 0, 21),
            new Item("s_diamond", "Diamond", 45000, 0xFFA8ECFF, 0, 22),
            new Item("s_ember", "Ember", 0, 0xFFFF8A1E, 0xFFFFE86A, 24, EARN_EXTREME, 50),
            new Item("h_flower", "Flower", 2500, 0xFFFF9CC0, 0, 4),
            new Item("h_cap", "Red cap", 3000, 0xFFF0503C, 0, 1),
            new Item("h_beanie", "Beanie", 3000, 0xFF3474D8, 0, 2),
            new Item("h_bow", "Bow", 3000, 0xFFE84A80, 0, 3),
            new Item("h_shades", "Shades", 4500, 0xFF543847, 0, 5),
            new Item("h_chef", "Chef hat", 5000, 0xFFFFFFFF, 0, 8),
            new Item("h_phones", "Headphones", 6000, 0xFF8048D8, 0, 6),
            new Item("h_alien", "Antennae", 6500, 0xFF86D33A, 0, 13),
            new Item("h_grad", "Graduation cap", 7000, 0xFF6C6C84, 0, 9),
            new Item("h_cowboy", "Cowboy hat", 7500, 0xFFE8A062, 0, 10),
            new Item("h_tophat", "Top hat", 9000, 0xFF543847, 0, 11),
            new Item("h_captain", "Captain hat", 13000, 0xFF3474D8, 0, 16),
            new Item("h_propeller", "Propeller cap", 15000, 0xFF3474D8, 0, 19),
            new Item("h_astro", "Space helmet", 24000, 0xFFE4E4EC, 0, 22),
            new Item("h_crown", "Crown", 26000, 0xFFF5B42A, 0, 21),
            new Item("h_laurel", "Laurels", 0, 0xFFF5B42A, 0, 23, EARN_STREAK, 21),
            new Item("t_dust", "Dust", 2500, 0xFFFFFFFF, 0xFFE4E4EC, 0),
            new Item("t_bubbles", "Bubbles", 4000, 0xFF8FDBFF, 0, 1),
            new Item("t_petals", "Petals", 5000, 0xFFFF9CC0, 0xFFFF6AA0, 14),
            new Item("t_feathers", "Feathers", 5000, 0xFFE4E4EC, 0, 5),
            new Item("t_snow", "Snowfall", 5500, 0xFFFFFFFF, 0, 6),
            new Item("t_hearts", "Hearts", 6000, 0xFFFF5F8A, 0, 2),
            new Item("t_notes", "Music", 6000, 0xFFC89CFF, 0, 4),
            new Item("t_leaves", "Leaves", 6500, 0xFFE88A2E, 0xFFB8481E, 14),
            new Item("t_confetti", "Confetti", 8000, 0xFFF0503C, 0, 7),
            new Item("t_sparkle", "Sparkles", 9000, 0xFFFCE36A, 0, 3),
            new Item("t_coins", "Coins", 12000, 0xFFF5B42A, 0, 8),
            new Item("t_fire", "Fire", 15000, 0xFFFF6A1A, 0xFFFFE27A, 9),
            new Item("t_comet", "Comet", 17000, 0xFF4AB4FF, 0xFFE8FBFF, 11),
            new Item("t_bolt", "Lightning", 20000, 0xFF5CC8FF, 0xFFFFFFFF, 12),
            new Item("t_plasma", "Plasma", 22000, 0xFFFF3CD2, 0xFFFFE6FA, 11),
            new Item("t_rainbow", "Rainbow", 25000, 0xFFFF5A5A, 0xFF5AB4FF, 10),
            new Item("t_gold", "Gold ribbon", 0, 0xFFFFD23C, 0xFFFFF0A8, 13, EARN_COINS, 25000),
            new Item("c_poof", "Poof", 2500, 0xFFE4E4EC, 0xFFC4C4D4, 4),
            new Item("c_feathers", "Feathers", 3500, 0xFFE4E4EC, 0, 0),
            new Item("c_confetti", "Confetti", 5000, 0xFFF0503C, 0, 1),
            new Item("c_stars", "Seeing stars", 6000, 0xFFFCE36A, 0, 5),
            new Item("c_hearts", "Heartbreak", 6500, 0xFFFF5F8A, 0, 3),
            new Item("c_ink", "Ink splat", 7000, 0xFF3A3458, 0xFF6C5CA8, 4),
            new Item("c_coins", "Coin drop", 9000, 0xFFF5B42A, 0, 2),
            new Item("c_bubbles", "Bubble burst", 8000, 0xFF8FDBFF, 0, 8),
            new Item("c_boom", "Explosion", 16000, 0xFFFF8A2B, 0, 7),
            new Item("c_burst", "Starburst", 22000, 0xFFFFC93C, 0, 6),
            new Item("c_hole", "Black hole", 28000, 0xFFA86BFF, 0xFFFF8CE0, 9),
            new Item("c_gold", "Golden rain", 0, 0xFFFFC93C, 0xFFFFF0A8, 10, EARN_STREAK, 10),
            new Item("n_cherry", "Cherry", 2000, 0xFFC8143C, 0xFFFF6A8A, 0),
            new Item("n_plum", "Plum", 2000, 0xFF6E2C6E, 0xFFC07AC0, 0),
            new Item("n_sky", "Sky", 2000, 0xFF4AA8F0, 0xFFB8E4FF, 0),
            new Item("n_sunset", "Sunset", 11000, 0xFFFF5A6E, 0xFFFFC23C, 2),
            new Item("n_berry", "Berry", 9000, 0xFFB8A0FF, 0xFF6A3AD0, 12),
            new Item("n_melon", "Watermelon", 9000, 0xFFFF6A7A, 0xFF3FA84A, 12),
            new Item("n_flip", "Flip", 13000, 0xFF46D8C0, 0xFFFFFFFF, 14),
            new Item("n_lights", "Show lights", 16000, 0xFFFFD23C, 0xFFFF5A8A, 15),
            new Item("n_mintlights", "Cool lights", 16000, 0xFF6AF0C8, 0xFF5AA8FF, 15),
            new Item("b_sherbet", "Sherbet", 5500, 0xFFFFC46A, 0xFFFF8CC0, 1),
            new Item("b_seafoam", "Seafoam", 5500, 0xFF8AF0D0, 0xFF6AB0F0, 1),
            new Item("b_rainbow", "Rainbow sky", 16500, 0xFFBDE8FD, 0xFFFFFFFF, 28),
            new Item("b_candyland", "Candy land", 17500, 0xFFFFA8D0, 0xFFFFE4F2, 27),
            new Item("b_jungle", "Jungle falls", 21000, 0xFF3FA860, 0xFF0E3A2C, 25),
            new Item("b_dusk", "City sunset", 22000, 0xFFFFB04A, 0xFF6A2C6E, 26),
            new Item("b_moon", "Moon base", 27000, 0xFFC8CCD8, 0xFF0A0E24, 24),
            new Item("g_mint", "Mint glow", 3500, 0xFF7FE8C0, 0, 0),
            new Item("g_ocean", "Ocean glow", 7500, 0xFF2A8CF0, 0xFF5AF0E0, 2),
            new Item("g_corners", "Corners", 6500, 0xFFFFFFFF, 0xFFFFC93C, 6),
            new Item("g_hazard", "Hazard", 9500, 0xFFFFC93C, 0xFF2A2430, 5),
            new Item("g_comet", "Comet", 13000, 0xFFFFB42E, 0xFFFFF6C8, 3),
            new Item("a_leaves", "Falling leaves", 9000, 0xFFE88A2E, 0, 16),
            new Item("a_butterflies", "Butterflies", 11000, 0xFFFF8CC8, 0, 15),
            new Item("a_fish", "Fish", 12000, 0xFFFF9A2A, 0, 17),
            new Item("a_clouds", "Drifting clouds", 7500, 0xFFFFFFFF, 0, 19),
            new Item("a_storm", "Lightning", 15000, 0xFF9CD8FF, 0, 18),
            new Item("i_apple", "Apple", 2000, 0xFFF0503C, 0, 30),
            new Item("i_fish", "Fish", 2500, 0xFFFF9A2A, 0, 31),
            new Item("i_butterfly", "Butterfly", 3500, 0xFFFF9CC0, 0, 32),
            new Item("i_book", "Book", 3500, 0xFF3474D8, 0, 33),
            new Item("i_camera", "Camera", 4500, 0xFF6C6C84, 0, 34),
            new Item("i_ball", "Soccer ball", 4000, 0xFFFFFFFF, 0, 35),
            new Item("i_anchor", "Anchor", 4500, 0xFF3474D8, 0, 36),
            new Item("i_planet", "Planet", 6500, 0xFFC89CFF, 0, 37),
            new Item("i_key", "Key", 5000, 0xFFF5B42A, 0, 38),
            new Item("i_umbrella", "Umbrella", 4500, 0xFFF0503C, 0, 39),
            new Item("i_turtle", "Turtle", 5500, 0xFF86D33A, 0, 40),
            new Item("i_cactus", "Cactus", 3500, 0xFF4E8A1E, 0, 41),
            new Item("s_blueberry", "Blueberry", 3000, 0xFF5468D8, 0, 38),
            new Item("s_flamingo", "Flamingo", 5000, 0xFFFF7A96, 0, 25),
            new Item("s_choco", "Chocolate", 5500, 0xFF7A4A30, 0, 32),
            new Item("s_panda", "Panda", 7000, 0xFFF6F6FA, 0, 29),
            new Item("s_owl", "Owl", 6000, 0xFF94694A, 0, 40),
            new Item("s_fox", "Fox", 7500, 0xFFF07A2E, 0, 28),
            new Item("s_denim", "Denim", 7000, 0xFF4A70B8, 0, 34),
            new Item("s_cookie", "Cookie", 6500, 0xFFE0A868, 0, 33),
            new Item("s_strawberry", "Strawberry", 9000, 0xFFF0384E, 0, 30),
            new Item("s_pineapple", "Pineapple", 9500, 0xFFFFC83A, 0, 31),
            new Item("s_toucan", "Toucan", 10000, 0xFF2A2A3A, 0, 27),
            new Item("s_parrot", "Parrot", 11000, 0xFF3FC04A, 0, 26),
            new Item("s_leopard", "Leopard", 11500, 0xFFF0B050, 0, 37),
            new Item("s_koi", "Koi", 12500, 0xFFF0582E, 0, 39),
            new Item("s_sunset", "Sunset", 14000, 0xFFFF9A4A, 0, 36),
            new Item("s_ocean", "Ocean waves", 17000, 0xFF4AC0F0, 0, 35),
            new Item("s_peacock", "Peacock", 19000, 0xFF1E8CA8, 0, 41),
            new Item("s_neon", "Neon", 26000, 0xFF46F0FF, 0, 43),
            new Item("s_disco", "Disco ball", 32000, 0xFFC8D0E0, 0, 42),
            new Item("h_bucket", "Bucket hat", 2500, 0xFFFCE36A, 0, 0),
            new Item("h_band", "Sweatband", 2500, 0xFFF0503C, 0, 12),
            new Item("h_beret", "Beret", 3000, 0xFFF0503C, 0, 24),
            new Item("h_sprout", "Sprout", 3500, 0xFF86D33A, 0, 7),
            new Item("h_straw", "Straw hat", 4000, 0xFFFCE36A, 0, 25),
            new Item("h_hard", "Hard hat", 5000, 0xFFFCE36A, 0, 26),
            new Item("h_bike", "Bike helmet", 5500, 0xFFF0503C, 0, 27),
            new Item("h_flowers", "Flower crown", 6000, 0xFFFF9CC0, 0, 28),
            new Item("h_mushroom", "Mushroom cap", 7000, 0xFFF0503C, 0, 15),
            new Item("h_nest", "Nest", 7500, 0xFFE8A062, 0, 29),
            new Item("h_teacup", "Teacup", 8000, 0xFFFFFFFF, 0, 30),
            new Item("h_fire", "Fire helmet", 8500, 0xFFF0503C, 0, 31),
            new Item("h_cat", "Cat ears", 9000, 0xFFFF9A2A, 0, 14),
            new Item("h_detective", "Detective hat", 10000, 0xFFA0642C, 0, 17),
            new Item("h_goggles", "Goggles", 10500, 0xFF7CC8FF, 0, 32),
            new Item("h_pancakes", "Pancakes", 12000, 0xFFE8A062, 0, 18),
            new Item("h_sombrero", "Sombrero", 14000, 0xFFFCE36A, 0, 33),
            new Item("h_cloud", "Rain cloud", 18000, 0xFFE4E4EC, 0, 20),
            new Item("h_tiara", "Tiara", 22000, 0xFF7CC8FF, 0, 34),
            new Item("t_stars", "Stars", 7000, 0xFFFCE36A, 0, 15),
            new Item("t_drops", "Raindrops", 4500, 0xFF5AB8FF, 0xFFBFE8FF, 19),
            new Item("t_smoke", "Skywriter", 8500, 0xFFFFFFFF, 0xFFDCE8F4, 16),
            new Item("t_butterflies", "Butterflies", 13000, 0xFFFF8CC8, 0, 18),
            new Item("t_sunset", "Sunset ribbon", 18000, 0xFFFF9A4A, 0xFF8A4AC0, 20),
            new Item("t_ocean", "Ocean ribbon", 18000, 0xFF4AC0F0, 0xFF1E5CC0, 21),
            new Item("t_sherbet", "Sherbet ribbon", 19000, 0xFFFFB0D8, 0xFFFFF0A0, 22),
            new Item("t_echo", "Echo", 24000, 0xFFC8D8FF, 0, 17),
            new Item("c_splash", "Splash", 5500, 0xFF5AB8FF, 0xFFD8F4FF, 11),
            new Item("c_leaves", "Leaf pile", 5000, 0xFFE88A2E, 0xFFB8481E, 12),
            new Item("c_popcorn", "Popcorn", 10000, 0xFFFFF6D8, 0xFFF5C84A, 13),
            new Item("c_glass", "Shatter", 13000, 0xFFBFEFFF, 0xFFFFFFFF, 14),
            new Item("c_wave", "Shockwave", 14000, 0xFFFFFFFF, 0xFF7CC8FF, 15),
            new Item("c_zap", "Lightning strike", 19000, 0xFF9CD8FF, 0xFFFFFFFF, 16),
            new Item("f_puff", "Puff", 2500, 0xFFFFFFFF, 0xFFDCE8F0, 0),
            new Item("f_ring", "Ring", 3000, 0xFFFFFFFF, 0, 1),
            new Item("f_bubbles", "Bubbles", 4000, 0xFF8FDBFF, 0, 8),
            new Item("f_feathers", "Feathers", 4500, 0xFFE4E4EC, 0, 9),
            new Item("f_hearts", "Hearts", 5500, 0xFFFF5F8A, 0, 4),
            new Item("f_notes", "Music", 5500, 0xFFC89CFF, 0, 5),
            new Item("f_petals", "Petals", 5000, 0xFFFF9CC0, 0xFFF07AA8, 10),
            new Item("f_leaves", "Leaves", 5500, 0xFFE88A2E, 0xFFB8481E, 10),
            new Item("f_stars", "Stars", 6500, 0xFFFCE36A, 0, 6),
            new Item("f_sparkle", "Sparkles", 7500, 0xFFFFFFFF, 0, 3),
            new Item("f_confetti", "Confetti", 8500, 0xFFF0503C, 0, 11),
            new Item("f_wave", "Double ring", 9000, 0xFF46F0FF, 0xFFFF7AD8, 2),
            new Item("f_coins", "Coins", 12000, 0xFFF5B42A, 0, 7),
            new Item("f_jet", "Jet boost", 16000, 0xFFFF6A1A, 0xFFFFE27A, 12),
            new Item("f_zap", "Static", 18000, 0xFF5CC8FF, 0xFFFFFFFF, 13),
            new Item("f_rainbow", "Rainbow", 23000, 0xFFFF5A5A, 0xFF5AB4FF, 14),
            new Item("f_gold", "Golden puff", 0, 0xFFFFC93C, 0xFFFFF0A8, 0, EARN_STREAK, 5),
            new Item("p_blue", "Blue", 3500, 0xFF4A9CF0, 0, 0),
            new Item("p_red", "Red", 3500, 0xFFE8504A, 0, 1),
            new Item("p_purple", "Purple", 3500, 0xFFA068E0, 0, 2),
            new Item("p_pink", "Pink", 3500, 0xFFF584B4, 0, 3),
            new Item("p_orange", "Orange", 3500, 0xFFF59A3C, 0, 4),
            new Item("p_ink", "Ink", 4500, 0xFF4A5078, 0, 5),
            new Item("p_white", "White", 4500, 0xFFDCE4EE, 0, 6),
            new Item("p_steel", "Steel", 7000, 0xFF96A2B4, 0, 7),
            new Item("p_brick", "Brick", 7500, 0xFFC4603C, 0, 8),
            new Item("p_log", "Log", 8000, 0xFFB07848, 0, 9),
            new Item("p_bamboo", "Bamboo", 9000, 0xFFB4D45C, 0, 10),
            new Item("p_polka", "Polka dot", 8500, 0xFF38B8B0, 0, 11),
            new Item("p_checker", "Checkers", 9500, 0xFFF0F0F4, 0, 12),
            new Item("p_candy", "Bubblegum stripe", 10000, 0xFFFF8CC4, 0, 13),
            new Item("p_cactus", "Cactus", 10500, 0xFF58A84C, 0, 14),
            new Item("p_choco", "Chocolate", 12000, 0xFF8A5434, 0, 15),
            new Item("p_waffle", "Waffle cone", 13000, 0xFFF0B868, 0, 16),
            new Item("p_ice", "Icicle", 14000, 0xFF8CD4F8, 0, 17),
            new Item("p_marble", "Marble", 15000, 0xFFECE8EC, 0, 18),
            new Item("p_ruins", "Overgrown", 16000, 0xFF9A9A8E, 0, 19),
            new Item("p_circuit", "Circuit", 20000, 0xFF7CE8A0, 0, 20),
            new Item("p_neon", "Neon", 26000, 0xFFFF4AD8, 0, 21),
            new Item("p_lava", "Magma", 28000, 0xFFFF6A1E, 0, 22),
            new Item("p_gold", "Gold", 34000, 0xFFF5BC34, 0, 23),
            new Item("p_galaxy", "Galaxy", 38000, 0xFF3A2480, 0, 24),
            new Item("p_rainbow", "Rainbow", 42000, 0xFFFF5A5A, 0, 25),
            new Item("p_ruby", "Ruby", 0, 0xFFE0386C, 0, 26, EARN_EXTREME, 35),
            new Item("l_autumn", "Autumn", 3500, 0xFFE8923C, 0, 0),
            new Item("l_snow", "Snow", 4000, 0xFFDCEEFA, 0, 1),
            new Item("l_beach", "Beach", 4500, 0xFFF5DC94, 0, 2),
            new Item("l_candy", "Frosting", 9000, 0xFFFF9CC8, 0, 3),
            new Item("l_night", "Starry night", 11000, 0xFF3E4A94, 0, 4),
            new Item("l_desert", "Desert", 5000, 0xFFE09A54, 0, 5),
            new Item("l_jungle", "Jungle", 5500, 0xFF2E8C3C, 0, 6),
            new Item("l_meadow", "Flower meadow", 8000, 0xFF73BF2E, 0, 7),
            new Item("l_planks", "Boardwalk", 7000, 0xFFD89858, 0, 8),
            new Item("l_cobble", "Stone path", 7500, 0xFFA8A8B8, 0, 9),
            new Item("l_choco", "Brownie", 9500, 0xFF7E4C30, 0, 10),
            new Item("l_road", "Race track", 10000, 0xFF565664, 0, 11),
            new Item("l_moon", "Moon dust", 12000, 0xFFB4B4C0, 0, 12),
            new Item("l_ocean", "Ocean", 18000, 0xFF4AC4F0, 0, 13),
            new Item("l_lava", "Lava field", 25000, 0xFFFF7A1E, 0, 14),
            new Item("l_grid", "Neon grid", 24000, 0xFFFF3CC8, 0, 15),
            new Item("l_gold", "Gold floor", 32000, 0xFFF0B030, 0, 16),
            new Item("l_rainbow", "Rainbow road", 36000, 0xFFFF5A5A, 0, 17),
            new Item("l_carpet", "Red carpet", 0, 0xFFB82440, 0, 18, EARN_COINS, 35000),
            new Item("d_gold", "Gold", 3000, 0xFFFFD23C, 0, 0),
            new Item("d_red", "Red", 3000, 0xFFFF6A6A, 0, 1),
            new Item("d_blue", "Blue", 3000, 0xFF7CC8FF, 0, 2),
            new Item("d_green", "Green", 3000, 0xFF9CE659, 0, 3),
            new Item("d_pink", "Pink", 3000, 0xFFFF9CCB, 0, 4),
            new Item("d_ink", "Ink", 3500, 0xFF2A2C3C, 0, 5),
            new Item("d_sunset", "Sunset", 6000, 0xFFFF9A4A, 0, 6),
            new Item("d_ocean", "Ocean", 6000, 0xFF3A7CF0, 0, 7),
            new Item("d_mint", "Mint", 6000, 0xFF1FB58E, 0, 8),
            new Item("d_candy", "Bubblegum stripe", 8000, 0xFFFF7AB4, 0, 9),
            new Item("d_choco", "Chocolate dip", 9000, 0xFF8A5434, 0, 10),
            new Item("d_frost", "Frosted", 11000, 0xFF7CD0F8, 0, 11),
            new Item("d_neon", "Neon", 18000, 0xFF46F0FF, 0, 12),
            new Item("d_lava", "Magma", 20000, 0xFFFF6A1E, 0, 13),
            new Item("d_shine", "Solid gold", 24000, 0xFFF5BC34, 0, 14),
            new Item("d_galaxy", "Galaxy", 26000, 0xFF5A3CC0, 0, 15),
            new Item("d_rainbow", "Rainbow", 28000, 0xFFFF5A5A, 0, 16),
            new Item("d_emerald", "Emerald", 0, 0xFF38C070, 0, 17, EARN_STREAK, 12),
            new Item("k_meadow", "Countryside", 5000, 0xFF88CC58, 0, 16),
            new Item("k_clouds", "Above the clouds", 6000, 0xFFC0E4FC, 0, 14),
            new Item("k_beach", "Beach day", 8000, 0xFF4AB8F0, 0, 11),
            new Item("k_forest", "Autumn woods", 9000, 0xFFE88A34, 0, 10),
            new Item("k_desert", "Canyon", 9500, 0xFFD8784A, 0, 5),
            new Item("k_snow", "Snowy peaks", 11000, 0xFFE0F2FC, 0, 4),
            new Item("k_jungle", "Jungle", 12000, 0xFF5CAC7C, 0, 6),
            new Item("k_night", "Starry night", 13000, 0xFF1E3470, 0, 1),
            new Item("k_sunset", "Sunset city", 15000, 0xFFE8706A, 0, 0),
            new Item("k_paper", "Sketchbook", 16000, 0xFFFCF6E6, 0, 18),
            new Item("k_blossom", "Blossom valley", 18000, 0xFFFFC4DA, 0, 8),
            new Item("k_candy", "Candy land", 19000, 0xFFFFC4E0, 0, 7),
            new Item("k_sea", "Under the sea", 22000, 0xFF38A4D8, 0, 3),
            new Item("k_rainbow", "Rainbow sky", 24000, 0xFF94D6F8, 0, 15),
            new Item("k_volcano", "Volcano", 27000, 0xFFA83A20, 0, 12),
            new Item("k_moon", "Moon base", 30000, 0xFF888CA4, 0, 17),
            new Item("k_neon", "Neon city", 34000, 0xFF46F0FF, 0, 9),
            new Item("k_retro", "Retro sunset", 37000, 0xFFFF4A9A, 0, 13),
            new Item("k_space", "Deep space", 42000, 0xFF7A3CC8, 0, 2),
            new Item("k_aurora", "Northern lights", 0, 0xFF3CF0A8, 0, 19, EARN_STREAK, 18),
    };

    static {
        for (int i = 0; i < ITEMS.length; i++) ITEMS[i].slot = i;
    }

    private Shop() {
    }

    private static final HashMap<String, Item> BY_ID = new HashMap<>();

    static {
        for (Item item : ITEMS) BY_ID.put(item.id, item);
    }

    static Item item(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    static int group(int kind) {
        for (int i = 0; i < GROUPS.length; i++) for (int member : GROUPS[i]) if (member == kind) return i;
        return 0;
    }

    static int beside(int kind, int step) {
        int at = -1, count = 0;
        int[] order = new int[KINDS.length()];
        for (int[] group : GROUPS) {
            for (int member : group) {
                if (member == kind) at = count;
                order[count++] = member;
            }
        }
        at += step;
        return at < 0 || at >= count ? -1 : order[at];
    }

    static boolean validId(String id) {
        return id != null && id.matches("[" + KINDS + "]_[a-z0-9]{1,20}");
    }

    private static final Object[] LISTS = new Object[KINDS.length()];

    @SuppressWarnings("unchecked")
    static List<Item> of(int kind) {
        if (kind < 0 || kind >= LISTS.length) return new ArrayList<>();
        if (LISTS[kind] == null) {
            List<Item> list = new ArrayList<>();
            for (Item item : ITEMS) if (item.kind == kind) list.add(item);
            java.util.Collections.sort(list, (a, b) -> Integer.compare(a.earned() ? Integer.MAX_VALUE : a.price, b.earned() ? Integer.MAX_VALUE : b.price));
            LISTS[kind] = java.util.Collections.unmodifiableList(list);
        }
        return (List<Item>) LISTS[kind];
    }

    static Item[] look(String[] ids) {
        Item[] look = new Item[KINDS.length()];
        if (ids == null) return look;
        for (int i = 0; i < look.length && i < ids.length; i++) {
            Item item = item(ids[i]);
            if (item != null && item.kind == i) look[i] = item;
        }
        return look;
    }
}

final class BirdArt {
    static final int WIDE = 17;
    static final int TALL = 12;
    static final int PHASES = 8;
    private static final String[][] FRAMES = {
            {"......000000.....", "....001110220....", "...01133022220...", ".00003330422020..", "022220330422020..", "022222033042220..", "0122210333000000.",
                    ".0111033305555550", "..00066605000000.", "..06666660555550.", "...006666600000..", ".....00000......."},
            {"......000000.....", "....001110220....", "...01133022220...", "..0133330422020..", ".03333330422020..", ".00000333042220..", "0222220333000000.",
                    "01222103305555550", ".000006605000000.", "..06666660555550.", "...006666600000..", ".....00000......."},
            {"......000000.....", "....001110220....", "...01133022220...", "..0133330422020..", ".03333330422020..", ".03333333042220..", ".000003333000000.",
                    "01222103305555550", "0222206605000000.", "0221066660555550.", ".00006666600000..", ".....00000......."},
    };
    private static final int LINE = 0xFF533846;
    private static final int WHITE = 0xFFFAFAFA;
    private static final int SHADE = 0xFFD7E6CC;
    private static final int BEAK = 0xFFFC3800;
    private static final int PLAIN = 0, BANDS = 1, ZEBRA = 2, TIGER = 3, SPOTS = 4, BLOTCH = 5, CAMO = 6, RAINBOW = 7, GALAXY = 8, METAL = 9, GHOST = 10,
            LAVA = 11, GLITCH = 12, MELON = 13, ROBOT = 14, MALLARD = 15, EMBER = 16, DIAMOND = 17, PENGUIN = 18,
            SEEDS = 19, WAVES = 20, SUNSET = 21, DISCO = 22, NEON = 23, PLAID = 24, PARROT = 25;
    private static final int[][] SKINS = {
            {PLAIN, 0xFFC9FFE6, 0xFF7FE8B8, 0xFF46BE8C, WHITE, SHADE, 0xFFFC9A30, 0},
            {PLAIN, 0xFFFFD3E8, 0xFFFF8CC2, 0xFFE8609E, WHITE, 0xFFFFD9EA, 0xFFFFC23C, 0},
            {PLAIN, 0xFFD9BDFF, 0xFFA56BEA, 0xFF7A43C4, WHITE, 0xFFE6D8FA, 0xFFFFB02E, 0},
            {PLAIN, 0xFFFFFFFF, 0xFFEAF4FA, 0xFFBFD6E4, WHITE, 0xFFD3E4EE, 0xFFFFA32E, 0},
            {PLAIN, 0xFF6A6A86, 0xFF3C3C52, 0xFF26263A, 0xFF55556E, 0xFF3C3C52, 0xFFB9B9C8, 0},
            {PLAIN, 0xFFB98A5E, 0xFF8A5E3C, 0xFFF0703A, 0xFFA87850, 0xFF7A5030, 0xFFFFC23C, 0},
            {BANDS, 0xFFFFF08A, 0xFFFFD02E, 0xFFF0A81E, 0xFFE4F6FF, 0xFFB8DCF0, 0xFF6E4A3A, 0xFF3E2C34},
            {MALLARD, 0xFF58C07A, 0xFF2E8F58, 0xFFB08058, 0xFFD8C8B0, 0xFFB09878, 0xFFFFC22E, 0xFFFFFFFF},
            {ZEBRA, 0xFFFFFFFF, 0xFFF4F4F4, 0xFFD8D8DC, WHITE, 0xFFDCDCE2, 0xFFFF9A3C, 0xFF35303E},
            {TIGER, 0xFFFFC27A, 0xFFFF9330, 0xFFFFE2B8, 0xFFFFF0DC, 0xFFFFC890, 0xFFF06A6A, 0xFF3E2C34},
            {SPOTS, 0xFFFF7A6A, 0xFFE83A34, 0xFFB82028, 0xFFFFE8E8, 0xFFF0B8B8, 0xFF35303E, 0xFF35303E},
            {BLOTCH, 0xFFFFFFFF, 0xFFF6F2EC, 0xFFFFB8C4, WHITE, 0xFFE4DCD4, 0xFFFFA8B8, 0xFF46383E},
            {CAMO, 0xFF9AA866, 0xFF74844A, 0xFF4E5C34, 0xFFC8C49A, 0xFF9A9870, 0xFFE0A050, 0xFF5A4630},
            {MELON, 0xFF7ED05A, 0xFF3F9E3C, 0xFFFF5A62, 0xFFB8F090, 0xFF7ED05A, 0xFFFFC23C, 0xFF2A6E30},
            {SPOTS, 0xFFC0F08A, 0xFF7ACC4A, 0xFFF4FAD0, 0xFFA0E070, 0xFF6AB840, 0xFFF0B04A, 0xFF4E9A34},
            {ROBOT, 0xFFE2EAF2, 0xFFA8B6C6, 0xFF7888A0, 0xFFC4D0DE, 0xFF8C9CB0, 0xFFFFB02E, 0xFF5A6A80},
            {GHOST, 0xE6FFFFFF, 0xCCE4ECFF, 0xAAB8C8F4, 0xD8FFFFFF, 0xAAC8D4F8, 0xCCD0DCFF, 0},
            {LAVA, 0xFF5A2A24, 0xFF3A1A1C, 0xFFFF6A1E, 0xFFFFB03A, 0xFFFF6A1E, 0xFFFFD85A, 0xFFFFD85A},
            {METAL, 0xFFFFF4B0, 0xFFFFCB3A, 0xFFD8921A, 0xFFFFE88C, 0xFFE8B030, 0xFFFFF0B8, 0xFFFFFFFF},
            {GLITCH, 0xFF9AF8FF, 0xFF3AE0F0, 0xFFFF3A9A, 0xFFFFFFFF, 0xFFB8F8FF, 0xFFFFE83A, 0xFFFF3A9A},
            {GALAXY, 0xFF6A48C8, 0xFF2C1C66, 0xFF180E40, 0xFF8E6AE8, 0xFF4A2EA0, 0xFFFF8CE0, 0xFFFF5CC8},
            {RAINBOW, WHITE, WHITE, WHITE, WHITE, 0xFFE4E4F4, 0xFFFFC23C, 0},
            {DIAMOND, 0xFFF0FFFF, 0xFFA8ECFF, 0xFF5CC0EC, 0xFFFFFFFF, 0xFFC8F2FF, 0xFFE8F8FF, 0xFF7CD8F8},
            {PENGUIN, 0xFF5A6488, 0xFF343C5A, 0xFFFFFFFF, 0xFF4A5478, 0xFF343C5A, 0xFFFFA82E, 0xFFFFFFFF},
            {EMBER, 0xFFFFE86A, 0xFFFF8A1E, 0xFFE83218, 0xFFFFD23C, 0xFFFF7A1A, 0xFFFFF0A0, 0},
            {PLAIN, 0xFFFFC4D0, 0xFFFF7A96, 0xFFE85A7C, 0xFFFF9CB0, 0xFFF06A88, 0xFF35303E, 0},
            {PARROT, 0xFF8CF06A, 0xFF3FC04A, 0xFFFFD23C, 0xFF3A8CF0, 0xFF2E6CD0, 0xFF4A4450, 0xFFF0483C},
            {PENGUIN, 0xFF4A4A5C, 0xFF2A2A3A, 0xFF2A2A3A, 0xFF3A3A4C, 0xFF2A2A3A, 0xFFFF9A1E, 0xFFFFF0A0},
            {MALLARD, 0xFFFFB070, 0xFFF07A2E, 0xFFFFFFFF, 0xFFE06A22, 0xFFB84E18, 0xFF4A3438, 0xFFFFFFFF},
            {PLAIN, 0xFFFFFFFF, 0xFFF6F6FA, 0xFFEAEAF0, 0xFF3A3640, 0xFF2A2630, 0xFF5A5460, 0},
            {SEEDS, 0xFFFF8A94, 0xFFF0384E, 0xFFD0243C, 0xFF8CD64A, 0xFF5CA838, 0xFFFFC23C, 0xFFFFE89A},
            {PLAID, 0xFFFFE68A, 0xFFFFC83A, 0xFFF0A020, 0xFF6CC04A, 0xFF4A9A3A, 0xFFFF8A2E, 0xFFD88A1E},
            {MALLARD, 0xFFA8704A, 0xFF7A4A30, 0xFFFFE8D0, 0xFF94603E, 0xFF6A3E28, 0xFFFFC23C, 0xFFFF9CC0},
            {SPOTS, 0xFFF0C890, 0xFFE0A868, 0xFFC88A4C, 0xFFF4D4A4, 0xFFD8A870, 0xFFFF9A3C, 0xFF5A3424},
            {PLAID, 0xFF7AA0DC, 0xFF4A70B8, 0xFF34548E, 0xFF6088CC, 0xFF40609E, 0xFFFFB84A, 0xFF34548E},
            {WAVES, 0xFFB8F4FF, 0xFF4AC0F0, 0xFF2A80D0, 0xFFFFFFFF, 0xFFC8ECFA, 0xFFFFC23C, 0xFFA8F0FF},
            {SUNSET, 0xFFFFE06A, 0xFFFF9A4A, 0xFF8A4AC0, 0xFFFFF0C0, 0xFFFFC88A, 0xFFFFF0A0, 0xFFF0568A},
            {SPOTS, 0xFFFFDC9A, 0xFFF0B050, 0xFFFFF0D0, 0xFFF8D090, 0xFFD8A050, 0xFFFF8A5A, 0xFF5A3A28},
            {PLAIN, 0xFF9AA8F8, 0xFF5468D8, 0xFF3A48A8, 0xFFC0CCFF, 0xFF98A4F0, 0xFFFFB84A, 0},
            {BLOTCH, 0xFFFFFFFF, 0xFFFAFAFA, 0xFFFFE8E0, 0xFFFFFFFF, 0xFFE8E0E0, 0xFFFFC04A, 0xFFF0582E},
            {SEEDS, 0xFFC8A078, 0xFF94694A, 0xFFE8D0B0, 0xFFA87A58, 0xFF805840, 0xFFFFC03C, 0xFFE8D0B0},
            {SEEDS, 0xFF4AE0D0, 0xFF1E8CA8, 0xFF1E5C9C, 0xFF38C078, 0xFF2A9460, 0xFFFFD23C, 0xFFFFE05A},
            {DISCO, 0xFFF0F4FF, 0xFFB0B8CC, 0xFF7C84A0, 0xFFE4E8F4, 0xFFA8B0C8, 0xFFFFC83C, 0xFFFFFFFF},
            {NEON, 0xFF2A2050, 0xFF1C1438, 0xFF1C1438, 0xFF2A2050, 0xFF1C1438, 0xFFFF4AD8, 0xFF46F0FF},
    };
    private static final String[][] HATS = {
            {"...ooooo...", "..oyyyyyo..", "..oywyyYo..", ".oyyyyyYYo.", "oYYYYYYYYYo", ".ooooooooo."},
            {"..ooooo.....", ".orrrrro....", "orwrrrrro...", "orrrrrrroooo", "oooooooRRRRo", ".......oooo."},
            {"...www...", "..ooooo..", ".oBBBBBo.", "oBBBBBBBo", "obwbwbwbo", "ooooooooo"},
            {"ooo...ooo", "oPPo.oPPo", "oPpPoPpPo", "oPPoPoPPo", "ooo.o.ooo"},
            {"..p.p..", ".ppppp.", "..pyp..", ".ppppp.", "..pgp..", "...Q..."},
            {"oooooooo", "oowoooo.", "oooooooo", ".ooo.oo."},
            {"..oooooo.", ".oDDDDDDo", ".oDo...oo", "oVVo.....", "oVvVo....", "oVVVo....", ".ooo....."},
            {".oo..oo.", "oggoogqo", ".ogQQgo.", "..oQQo..", "...QQ..."},
            {".ooo.ooo.", "owwwowwwo", "owwwwwweo", "owwwwwweo", ".owwwweo.", ".oeeeeeo.", ".ooooooo."},
            {"....oooo....", "..ooDDDDoo..", "ooDDDDDDDDoo", "..ooDDDDooy.", "...ooooooY..", "...oooooo.y."},
            {".....ooooo....", "....okkKkko...", "....okkkkko...", "oo..oNNNNNo.oo", "okooKKKKKKKoko", ".okkkkkkkkkko.", "..ooooooooooo."},
            {"..oooooo..", "..oDoooo..", "..oDoooo..", "..oDoooo..", "..orrrro..", "oooDoooooo", "oooooooooo"},
            {"...rrrrrrrrr.", "rrrRRRRRRRRR."},
            {"gg...gg", "gq...gq", "o.....o", ".o...o.", "..o.o.."},
            {"oo.....oo", "oao...oao", "opao.oapo", "opaaoaapo"},
            {"...ooooo...", "..orrwwro..", ".owwrrrrRo.", "owwwrrwwrRo", "orrrrrwwrRo", "ooooooooooo"},
            {"..oooooooo..", ".owwwwwwweo.", "owwwwwwwwweo", ".oBBBYYBBBo.", ".oBBBYYBBBo.", "..oooooooooo"},
            {"....oooo....", "...oNkkNo...", "..okkNNkko..", ".oNkkNNkkNo.", "okkNkkkkNkko", "ooooooooooKo"},
            {"....oyyo...", "..oooyyooo.", ".okkkyyyyko", "oKKKKKyKKKo", ".ooooooooo.", ".okkkkkkkko", "oKKKKKKKKKo", ".ooooooooo."},
            {"oooo...oooo", "orro.o.obbo", "oooooyooooo", "....oyo....", "..ooooooo..", ".orrbbyygo.", "orrrbbyyggo", "ooooooooooo"},
            {"...oooo.....", ".oowwwwoo...", "owwwwwwwwoo.", "owwwwwwwwwwo", "oeewwwwweeeo", ".oooooooooo.", "...b..b..b..", "..b..b..b..."},
            {"o....o....o", "oyo.oyo.oyo", "oyyoyyyoyyo", "oyyyywyyyYo", "oyryyByyrYo", "oyyyyyyyyYo", "oGGGGGGGGGo", "ooooooooooo"},
            {"....oeeeeeo....", "..oe*******eo..", ".oe*ww******eo.", ".e*ww********e.", "oe*w*********eo", "oe***********eo", "oe***********eo", "oe***********eo", ".e***********e.", ".oe*********eo.", "..oeehhhhheeo.."},
            {".y.....y.", "yY.....Yy", ".yY...Yy.", "yYyY.YyYy", ".Y.Y.Y.Y."},
            {".....oo....", "..oooooo...", ".orrrrrro..", "orwrrrrrRo.", ".oRRRRRRooo", "..oooooo..."},
            {"....ooooo....", "...oyyyyYo...", "...orrrrro...", "ooooyyyyYoooo", "oyyYyyYyyYyYo", ".ooooooooooo."},
            {"...ooooo...", "..oyywyyo..", ".oyyywyyYo.", ".oyyywyyYo.", "oYYYYYYYYYo", "ooooooooooo"},
            {"...ooooo....", "..orwrwro...", ".orwrwrwRo..", "orrwrwrwrRo.", "oooooooooooo"},
            {".p...b...v.", "pyp.byb.vyv", ".pQQQbQQQv."},
            {"...oo.oo...", "..owwowwo..", ".owcwowcwo.", "nknkNknknkn", "oNnkNnNknNo", ".ooooooooo."},
            {"oooooooo..", "owwwwwwooo", "obwbwbwo.o", "owwwwwwooo", ".oeeeeo...", "..oooo...."},
            {"...ooooo...", "..orrrrRo..", ".orryyrrRo.", ".orryyrrRRo", "oRRRRRRRRRo", ".ooooooooo."},
            {".ooooooo", "oDbcoocb", "oDbboobB", ".oooooo."},
            {".....oooo.....", "....oyyyYo....", "...oyyyyyYo...", "o..orgrgrgo..o", "oyooyyyyyYooYo", ".oyyyyyyyyyYo.", "..oooooooooo.."},
            {"....y....", ".y.ycy.y.", "ybyyyyyby", "YYYYYYYYY"},
    };
    private static final String[] PROPELLER_TURN = {"...........", "....ooo....", "....oro....", "....oyo....", "..ooooooo..", ".orrbbyygo.", "orrrbbyyggo", "ooooooooooo"};
    static final int[][] HAT_AT = {{4, -5}, {5, -4}, {5, -4}, {4, -3}, {6, -4}, {7, 2}, {5, -1}, {5, -4}, {5, -5}, {3, -4}, {2, -5}, {4, -5}, {2, 1}, {6, -4}, {4, -3}, {3, -5}, {4, -5}, {3, -5}, {3, -7}, {4, -6}, {3, -10}, {4, -6}, {3, -2}, {5, -3}, {3, -5}, {2, -5}, {3, -5}, {3, -4}, {3, -1}, {3, -5}, {4, -5}, {3, -5}, {7, 1}, {2, -6}, {5, -3}};
    static final boolean[] HAT_SNUG = {false, false, false, false, false, true, true, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, true, false, false};
    static final int PROPELLER = 19;
    static final int FLOATING = 20;
    private static final Bitmap[][] SKIN_CACHE = new Bitmap[SKINS.length][];
    private static final Bitmap[] HAT_CACHE = new Bitmap[HATS.length + 1];

    private BirdArt() {
    }

    static int skins() {
        return SKINS.length;
    }

    static int hats() {
        return HATS.length;
    }

    static boolean moving(int skin) {
        int pattern = SKINS[skin][0];
        return pattern == RAINBOW || pattern == GALAXY || pattern == METAL || pattern == LAVA || pattern == GLITCH || pattern == DIAMOND || pattern == EMBER || pattern == ROBOT || pattern == WAVES || pattern == DISCO || pattern == NEON;
    }

    static int phase(int skin, float time) {
        return moving(skin) ? (int) (time * 9f) % PHASES : 0;
    }

    static Bitmap skin(int skin, int frame, int phase) {
        if (skin < 0 || skin >= SKINS.length) return null;
        if (SKIN_CACHE[skin] == null) SKIN_CACHE[skin] = new Bitmap[PHASES * 3];
        int slot = phase * 3 + frame;
        if (SKIN_CACHE[skin][slot] != null && !SKIN_CACHE[skin][slot].isRecycled()) return SKIN_CACHE[skin][slot];
        int[] colors = new int[WIDE * TALL];
        for (int y = 0; y < TALL; y++) {
            for (int x = 0; x < WIDE; x++) {
                char c = FRAMES[frame][y].charAt(x);
                if (c != '.') colors[y * WIDE + x] = shade(SKINS[skin], c, x, y, phase);
            }
        }
        if (SKINS[skin][0] == GLITCH) tear(colors, phase);
        SKIN_CACHE[skin][slot] = Pixels.make(colors, WIDE, TALL);
        return SKIN_CACHE[skin][slot];
    }

    private static void tear(int[] colors, int phase) {
        if (phase % 4 == 3) return;
        int row = 1 + phase * 5 % 9;
        int[] line = new int[WIDE];
        for (int y = row; y < Math.min(TALL, row + 2); y++) {
            System.arraycopy(colors, y * WIDE, line, 0, WIDE);
            for (int x = 0; x < WIDE; x++) colors[y * WIDE + x] = x == 0 ? 0 : line[x - 1];
        }
    }

    static int mix(int from, int to, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 0xFF, b = to >>> shift & 0xFF;
            out |= Math.round(a + (b - a) * t) << shift;
        }
        return out;
    }

    static int noise(int x, int y, int salt) {
        int h = x * 0x27D4EB2D + y * 0x165667B1 + salt * 0x9E3779B1;
        h ^= h >>> 15;
        h *= 0x85EBCA77;
        h ^= h >>> 13;
        return (h & 0x7FFFFFFF) % 100;
    }

    private static int shade(int[] skin, char c, int x, int y, int phase) {
        int pattern = skin[0];
        if (c == '0') {
            boolean pupil = x == 12 && (y == 3 || y == 4);
            if (pattern == ROBOT && pupil) return phase % 4 < 2 ? 0xFFFF3A3A : 0xFF9A1A1A;
            if (pattern == LAVA && !pupil) return 0xFF2A1014;
            if (pattern == GALAXY && !pupil) return 0xFF120A30;
            if (pattern == NEON) return pupil ? 0xFF1C1438 : (x + y + phase) % 12 < 2 ? 0xFFFFFFFF : skin[7];
            if (pattern == GHOST) return pupil ? 0xE6403A60 : 0xB8707CB8;
            return LINE;
        }
        boolean wing = x <= 6 && (c == '2' || c == '1' && y >= 6);
        if (wing) return c == '1' ? skin[5] : pattern == RAINBOW ? mix(WHITE, hue(x / 10f + phase / 8f), 0.25f) : skin[4];
        if (c == '2') return pattern == ROBOT ? 0xFFD8F4FF : WHITE;
        if (c == '4') return pattern == ROBOT ? 0xFF9CC4DC : SHADE;
        if (c == '5') return y == 7 || y == 9 ? skin[6] : mix(skin[6], LINE, 0.25f);
        int base = c == '1' ? skin[1] : c == '3' ? skin[2] : skin[3];
        switch (pattern) {
            case BANDS: return (x + 1) % 4 < 2 ? skin[7] : base;
            case ZEBRA: return (x + y / 2) % 3 == 0 ? skin[7] : base;
            case TIGER: return c != '6' && (x * 2 + y) % 5 == 0 ? skin[7] : base;
            case SPOTS: return noise(x / 2, y / 2, 3) < 26 ? skin[7] : base;
            case BLOTCH: return c != '6' && noise(x / 3, y / 3, 11) < 45 ? skin[7] : base;
            case CAMO: {
                int n = noise(x / 2, y / 2, 5);
                return n < 30 ? skin[1] : n < 55 ? skin[7] : n < 80 ? skin[2] : skin[3];
            }
            case RAINBOW: return mix(hue((x + y) / 18f - phase / 8f), 0xFFFFFFFF, c == '1' ? 0.45f : 0.1f);
            case GALAXY: {
                int n = noise(x, y, 7);
                if (n < 12) return (n + phase) % 4 == 0 ? 0xFFFFFFFF : 0xFFB8A8FF;
                float cloud = (float) (0.5 + 0.5 * Math.sin(x * 0.7 + y * 0.9 + phase * Math.PI / 4.0));
                return mix(base, skin[7], cloud * 0.45f);
            }
            case METAL:
            case DIAMOND: {
                int d = x + y - phase * 5 + 4;
                if (d == 0 || d == 1) return 0xFFFFFFFF;
                if (d == 3) return mix(base, 0xFFFFFFFF, 0.5f);
                return pattern == DIAMOND && (x + y * 2) % 4 < 2 ? mix(base, skin[7], 0.6f) : base;
            }
            case LAVA: {
                float glow = (float) (Math.sin(x * 1.3 + phase * Math.PI / 4.0) * Math.cos(y * 1.1 - x * 0.4));
                return glow > 0.45f ? skin[7] : glow > 0.1f ? 0xFFFF6A1E : base;
            }
            case GLITCH: return (y + phase) % 6 == 0 ? skin[7] : base;
            case MELON:
                if (c == '6') return noise(x, y, 4) < 16 ? 0xFF35202A : base;
                return y >= 6 ? 0xFFF4FFE0 : x % 3 == 0 ? skin[7] : base;
            case ROBOT: return y == 9 && x % 3 == 1 || y == 5 && x > 3 ? skin[7] : base;
            case MALLARD: return y >= 6 && c == '3' ? skin[7] : base;
            case SEEDS: return (x * 2 + y * 3) % 7 == 0 && c != '6' ? skin[7] : base;
            case WAVES: return (int) (y + 2 + Math.sin(x * 0.9 + phase * Math.PI / 4.0) * 1.4) % 4 < 2 ? skin[7] : base;
            case SUNSET: return y < 5 ? mix(skin[1], skin[2], y / 5f) : y < 8 ? mix(skin[2], skin[7], (y - 4) / 4f) : skin[3];
            case DISCO: return noise(x, y, phase / 2) < 16 ? 0xFFFFFFFF : mix(base, hue(noise(x, y, 9) / 100f), 0.35f);
            case PLAID: return x % 3 == 0 && y % 3 == 0 ? skin[3] : x % 3 == 0 || y % 3 == 0 ? mix(base, skin[7], 0.55f) : base;
            case PARROT: return y < 5 ? skin[7] : base;
            case PENGUIN: return x >= 7 && y >= 5 ? skin[7] : base;
            case EMBER: return mix(mix(0xFFE83218, 0xFFFFD83C, (x - 2) / 9f), base, noise(x, y, phase) < 30 ? 0.7f : 0.15f);
            default: return base;
        }
    }

    static int hue(float turn) {
        float h = (turn % 1f + 1f) % 1f * 6f;
        float r = Math.max(0f, Math.min(1f, Math.abs(h - 3f) - 1f));
        float g = Math.max(0f, Math.min(1f, 2f - Math.abs(h - 2f)));
        float b = Math.max(0f, Math.min(1f, 2f - Math.abs(h - 4f)));
        return 0xFF000000 | Math.round(70 + 185 * r) << 16 | Math.round(70 + 185 * g) << 8 | Math.round(70 + 185 * b);
    }

    static Bitmap hat(int hat, float time) {
        if (hat < 0 || hat >= HATS.length) return null;
        boolean turned = hat == PROPELLER && (int) (time * 14f) % 2 == 1;
        int slot = turned ? HATS.length : hat;
        if (HAT_CACHE[slot] == null || HAT_CACHE[slot].isRecycled()) HAT_CACHE[slot] = Pixels.paint(turned ? PROPELLER_TURN : HATS[hat]);
        return HAT_CACHE[slot];
    }
}

final class Scenery {
    static final int PIPE_WIDE = 26;
    static final int PIPE_TALL = 352;
    static final int PIPE_FULL = 250;
    static final int LAND_WIDE = 168;
    static final int LAND_TALL = 56;
    static final int PHASES = 8;
    private static final int LINE = 0xFF543847;
    private static final float[] LIP_LIGHT = {0.84f, 0.91f, 0.97f, 1f, 0.96f, 0.91f, 0.84f, 0.79f, 0.71f, 0.64f, 0.57f, 0.5f, 0.43f, 0.36f, 0.3f, 0.24f, 0.18f, 0.12f, 0.07f, 0.03f, 0f, 0f, 0f, 0f};
    private static final float[] BODY_LIGHT = {0.3f, 0.42f, 0.54f, 0.65f, 0.77f, 0.87f, 0.95f, 1f, 0.95f, 0.87f, 0.77f, 0.65f, 0.54f, 0.42f, 0.3f, 0.2f, 0.11f, 0.04f, 0f, 0f, 0f, 0f};
    private static final int PLAIN = 0, CANDY = 1, BRICK = 2, BAMBOO = 3, LOG = 4, DOTS = 5, CHECK = 6, ICE = 7, DRIP = 8, CACTUS = 9, CIRCUIT = 10, NEON = 11,
            LAVA = 12, SHINE = 13, GALAXY = 14, RAINBOW = 15, MARBLE = 16, STEEL = 17, WAFFLE = 18, RUINS = 19;
    private static final int[][] PIPES = {
            {PLAIN, 0xFF4A9CF0, 0, 0}, {PLAIN, 0xFFE8504A, 0, 0}, {PLAIN, 0xFFA068E0, 0, 0}, {PLAIN, 0xFFF584B4, 0, 0}, {PLAIN, 0xFFF59A3C, 0, 0}, {PLAIN, 0xFF4A5078, 0, 0},
            {PLAIN, 0xFFDCE4EE, 0, 0}, {STEEL, 0xFF96A2B4, 0xFFE4ECF6, 0xFF5C6678}, {BRICK, 0xFFC4603C, 0xFFE8C8A8, 0}, {LOG, 0xFFB07848, 0xFF7A4E2C, 0}, {BAMBOO, 0xFFB4D45C, 0xFF6E9434, 0xFFE8F4A0},
            {DOTS, 0xFF38B8B0, 0xFFFFFFFF, 0}, {CHECK, 0xFFF0F0F4, 0xFF3C3A48, 0}, {CANDY, 0xFFFF8CC4, 0xFFFFF4FA, 0}, {CACTUS, 0xFF58A84C, 0xFFF8F4C8, 0xFFFF7AA8},
            {DRIP, 0xFF8A5434, 0xFFFFA8CC, 0xFFFFF0A0}, {WAFFLE, 0xFFF0B868, 0xFFC4843C, 0xFFFFF4E0}, {ICE, 0xFF8CD4F8, 0xFFE4F8FF, 0xFFFFFFFF}, {MARBLE, 0xFFECE8EC, 0xFFA8A0B0, 0},
            {RUINS, 0xFF9A9A8E, 0xFF6A6A62, 0xFF5CA848}, {CIRCUIT, 0xFF1E5C44, 0xFF7CE8A0, 0xFFFFF27A}, {NEON, 0xFF1A1430, 0xFFFF4AD8, 0xFF46F0FF}, {LAVA, 0xFF46282A, 0xFFFF6A1E, 0xFFFFE05A},
            {SHINE, 0xFFF5BC34, 0xFFFFF4C0, 0}, {GALAXY, 0xFF3A2480, 0xFFFF6AD0, 0xFFFFFFFF}, {RAINBOW, 0xFFFFFFFF, 0, 0}, {SHINE, 0xFFE0386C, 0xFFFFD0E0, 0},
    };
    private static final int SPECKLE = 1, PLANKS = 2, BRICKS = 3, WATER = 4, MAGMA = 5, FLOWERS = 6, STARRY = 7, ROAD = 8, RIPPLE = 9, GRID = 10, SPECTRUM = 11, GILDED = 12, ICING = 13, CARPET = 14;
    private static final int[][] LANDS = {
            {SPECKLE, 0xFFFFD87A, 0xFFE8923C, 0xFFF5B04A, 0xFF9A4E22, 0xFFA86A3C, 0xFFD8A878, 0xFFC08A5C},
            {SPECKLE, 0xFFFFFFFF, 0xFFDCEEFA, 0xFFF4FBFF, 0xFF8CB4D4, 0xFFA8C8E0, 0xFFD4E6F2, 0xFFFFFFFF},
            {RIPPLE, 0xFFFFF6D0, 0xFFF5DC94, 0xFFFCE8B0, 0xFFC09A54, 0xFFD8B46C, 0xFFF4E0A8, 0xFFE4C888},
            {ICING, 0xFFFFF0F8, 0xFFFF9CC8, 0xFFFFC4DE, 0xFFC85A90, 0xFFD88858, 0xFFF4C890, 0xFFFF7AB4},
            {STARRY, 0xFF8C9CF0, 0xFF3E4A94, 0xFF4E5CAC, 0xFF1E2454, 0xFF2A2C60, 0xFF343A74, 0xFFB8C4FF},
            {RIPPLE, 0xFFFFE0A0, 0xFFE09A54, 0xFFECB068, 0xFF9A5A2C, 0xFFB8703C, 0xFFE8B070, 0xFFD0905A},
            {SPECKLE, 0xFF9CF07A, 0xFF2E8C3C, 0xFF42A84A, 0xFF1A5428, 0xFF4A3420, 0xFF7A5634, 0xFF9A7044},
            {FLOWERS, 0xFFE4FD8B, 0xFF73BF2E, 0xFF9CE659, 0xFF558022, 0xFFD7A84C, 0xFFDED895, 0xFFFF7AA8},
            {PLANKS, 0xFFFFD8A0, 0xFFD89858, 0xFFE8B070, 0xFF7A4A26, 0xFF8A5830, 0xFFC08850, 0xFF8A5830},
            {BRICKS, 0xFFE4E4EC, 0xFFA8A8B8, 0xFFC0C0D0, 0xFF5C5C70, 0xFF6C6C80, 0xFF9898AA, 0xFF747488},
            {ICING, 0xFFFFF4E0, 0xFFF8E8D0, 0xFFFFFFFF, 0xFFC0A890, 0xFF5A3420, 0xFF7E4C30, 0xFFF0DCC0},
            {ROAD, 0xFFFFFFFF, 0xFFE8E8E8, 0xFFE04848, 0xFF6C6C78, 0xFF3C3C48, 0xFF565664, 0xFFFFE05A},
            {SPECKLE, 0xFFF0F0F4, 0xFFB4B4C0, 0xFFC8C8D4, 0xFF6C6C7C, 0xFF808090, 0xFFA8A8B4, 0xFF8C8C9A},
            {WATER, 0xFFFFFFFF, 0xFF4AC4F0, 0xFF7CDCFA, 0xFF2278B8, 0xFF2C8CD0, 0xFF3AA0E0, 0xFF8CE0FF},
            {MAGMA, 0xFFFFE05A, 0xFF5A2C2C, 0xFF723834, 0xFF2A1416, 0xFF301618, 0xFF46201E, 0xFFFF7A1E},
            {GRID, 0xFFFF6AE0, 0xFF2A1450, 0xFF3A1C68, 0xFFFF3CC8, 0xFF1C0C38, 0xFF1C0C38, 0xFF9A3CF0},
            {GILDED, 0xFFFFFFE0, 0xFFF0B030, 0xFFFFD25A, 0xFFA86A10, 0xFFC88A1C, 0xFFF0C04A, 0xFFFFF0A8},
            {SPECTRUM, 0xFFFFFFFF, 0, 0, 0xFF543847, 0xFFD8D0F0, 0xFFF4F0FF, 0xFFFFFFFF},
            {CARPET, 0xFFFFE89A, 0xFFF0B838, 0xFFFFD866, 0xFF8A5A10, 0xFF7A1428, 0xFFB82440, 0xFFF0B838},
    };
    private static final int FLAT = 0, FADE = 1, STRIPE = 2, WHEEL = 3, GLEAM = 4, TUBE = 5, SPOTTY = 6, MOLTEN = 7, COSMOS = 8, FROSTED = 9;
    private static final int[][] DIGITS = {
            {FLAT, 0xFFFFD23C, 0, 0xFF5A3A10}, {FLAT, 0xFFFF6A6A, 0, 0xFF5A1420}, {FLAT, 0xFF7CC8FF, 0, 0xFF143A6A}, {FLAT, 0xFF9CE659, 0, 0xFF24501A}, {FLAT, 0xFFFF9CCB, 0, 0xFF6A1C48}, {FLAT, 0xFF2A2C3C, 0, 0xFFFFFFFF},
            {FADE, 0xFFFFE45C, 0xFFFF5A5A, 0xFF5A1C3A}, {FADE, 0xFFB8F8FF, 0xFF3A7CF0, 0xFF142A6A}, {FADE, 0xFFC8FF8A, 0xFF1FB58E, 0xFF104A40}, {STRIPE, 0xFFFFFFFF, 0xFFFF7AB4, 0xFF7A1C50}, {SPOTTY, 0xFFFFF4E0, 0xFF8A5434, 0xFF4A2818},
            {FROSTED, 0xFFFFFFFF, 0xFF7CD0F8, 0xFF1C4A8A}, {TUBE, 0xFF241440, 0xFF46F0FF, 0xFF46F0FF}, {MOLTEN, 0xFFFF6A1E, 0xFFFFE05A, 0xFF2A1014}, {GLEAM, 0xFFF5BC34, 0xFFFFFFFF, 0xFF6A4408}, {COSMOS, 0xFF5A3CC0, 0xFFFF7AD8, 0xFF140A34},
            {WHEEL, 0, 0, 0xFF2A2038}, {GLEAM, 0xFF38C070, 0xFFF0FFF4, 0xFF0E4A2C},
    };
    private static final Bitmap[][] PIPE_CACHE = new Bitmap[PIPES.length][];
    private static final Bitmap[][] LAND_CACHE = new Bitmap[LANDS.length][];
    private static final Bitmap[][] DIGIT_CACHE = new Bitmap[DIGITS.length][];

    private Scenery() {
    }

    static int pipes() {
        return PIPES.length;
    }

    static int lands() {
        return LANDS.length;
    }

    static int digits() {
        return DIGITS.length;
    }

    static int pipePhase(int style, float time) {
        int pattern = PIPES[style][0];
        return pattern >= CIRCUIT && pattern <= RAINBOW ? (int) (time * 8f) % PHASES : 0;
    }

    static int landPhase(int style, float time) {
        int pattern = LANDS[style][0];
        return pattern == WATER || pattern == MAGMA || pattern == SPECTRUM || pattern == GILDED || pattern == STARRY ? (int) (time * 6f) % PHASES : 0;
    }

    static int digitPhase(int style, float time) {
        int pattern = DIGITS[style][0];
        return pattern == WHEEL || pattern == GLEAM || pattern == TUBE || pattern == MOLTEN || pattern == COSMOS ? (int) (time * 9f) % PHASES : 0;
    }

    private static int lit(int color, float light) {
        return light > 0.55f ? BirdArt.mix(color, 0xFFFFFFFF, (light - 0.55f) * 0.8f) : BirdArt.mix(color, 0xFF2A1C34, (0.55f - light) * 0.85f);
    }

    static Bitmap pipe(int style, boolean down, int phase) {
        if (style < 0 || style >= PIPES.length) return null;
        if (PIPE_CACHE[style] == null) PIPE_CACHE[style] = new Bitmap[PHASES * 2];
        int slot = phase * 2 + (down ? 1 : 0);
        Bitmap ready = PIPE_CACHE[style][slot];
        if (ready != null && !ready.isRecycled()) return ready;
        int[] colors = new int[PIPE_WIDE * PIPE_TALL];
        for (int y = 0; y < PIPE_TALL; y++) {
            int line = (down ? PIPE_TALL - 1 - y : y) * PIPE_WIDE;
            for (int x = 0; x < PIPE_WIDE; x++) colors[line + x] = pipePixel(PIPES[style], x, y, phase);
        }
        PIPE_CACHE[style][slot] = Pixels.make(colors, PIPE_WIDE, PIPE_TALL);
        return PIPE_CACHE[style][slot];
    }

    private static int pipePixel(int[] style, int x, int y, int phase) {
        boolean lip = y < 12;
        int edge = lip ? 0 : 1;
        if (x < edge || x > 25 - edge) return 0;
        int pattern = style[0];
        boolean border = x == edge || x == 25 - edge || y == 0 || y == 11;
        if (border) return pattern == NEON ? 0xFF0C0818 : LINE;
        float light = lip ? LIP_LIGHT[x - 1] : BODY_LIGHT[x - 2];
        if (y == 1) light = Math.min(1f, light + 0.2f);
        if (y == 10 || y == 12) light = 0.02f;
        int a = style[1], b = style[2], c = style[3];
        int color = a;
        switch (pattern) {
            case CANDY:
                color = (x + y) % 12 < 6 ? a : b;
                break;
            case BRICK:
            case RUINS: {
                int row = y / 6;
                boolean gap = y % 6 == 0 || (x + row % 2 * 4) % 8 == 0;
                color = gap ? b : BirdArt.mix(a, 0xFF2A1C34, BirdArt.noise((x + row % 2 * 4) / 8, row, 3) / 500f);
                if (pattern == RUINS && BirdArt.noise(x / 3, y / 4, 8) < (lip ? 50 : 20) && BirdArt.noise(x, y, 2) < 80) color = c;
                break;
            }
            case BAMBOO:
                if (!lip && (y - 12) % 28 == 26) color = b;
                else if (!lip && (y - 12) % 28 == 27) color = c;
                else if (BirdArt.noise(x, y / 12, 4) < 12) color = BirdArt.mix(a, b, 0.35f);
                break;
            case LOG:
                if (BirdArt.noise(x, y / 11, 4) < 24) color = b;
                if ((x - 11) * (x - 11) + (y % 60 - 40) * (y % 60 - 40) / 2 < 9) color = BirdArt.mix(a, b, 0.7f);
                break;
            case DOTS: {
                int u = (x + 1 + y / 8 % 2 * 4) % 8, v = y % 8;
                if (u >= 2 && u <= 5 && v >= 2 && v <= 5 && !((u == 2 || u == 5) && (v == 2 || v == 5))) color = b;
                break;
            }
            case CHECK:
                color = ((x + 2) / 4 + y / 4) % 2 == 0 ? a : b;
                break;
            case ICE:
                if (Math.abs((x * 3 + y * 2) % 37 - 6) < 2 || BirdArt.noise(x, y, 6) < 3) color = b;
                if (!lip && y < 15 + BirdArt.noise(x / 2, 1, 9) / 9 || lip && y < 5) color = c;
                break;
            case DRIP:
                if (lip || y < 14 + BirdArt.noise(x / 3, 2, 5) / 8) color = BirdArt.noise(x, y / 2, 7) < 7 ? c : b;
                break;
            case WAFFLE:
                if ((x + y) % 7 == 0 || (x - y + 700) % 7 == 0) color = b;
                if (lip || y < 14 + BirdArt.noise(x / 3, 4, 5) / 9) color = c;
                break;
            case CACTUS:
                if (x % 5 == 1) color = BirdArt.mix(a, 0xFF1E4028, 0.45f);
                if (x % 5 == 3 && y % 8 == x / 5 * 3 % 8) color = b;
                if (lip && y > 1 && y < 6 && x % 8 > 2 && x % 8 < 6) color = c;
                break;
            case CIRCUIT: {
                boolean wire = x % 6 == 3 && BirdArt.noise(x / 6, y / 16, 5) < 75 || y % 16 == 8 && BirdArt.noise(y / 16, x / 6, 6) < 60;
                if (wire) {
                    color = b;
                    if (((y - phase * 4) % 32 + 32) % 32 < 4) return c;
                }
                break;
            }
            case NEON: {
                boolean tube = x == edge + 2 || x == 23 - edge || lip && (y == 2 || y == 9);
                if (tube) return b;
                if (!lip && ((y + phase * 4) % 32 + 32) % 32 < 2) return c;
                return BirdArt.mix(a, b, x < edge + 5 || x > 20 - edge ? 0.22f : 0.05f);
            }
            case LAVA: {
                double vein = Math.abs(Math.sin(x * 0.42 + Math.sin(y * 0.19) * 2.1) + Math.sin(y * 0.27 - x * 0.23));
                double heat = 0.05 * Math.sin(phase * Math.PI / 4.0 + y * 0.12);
                if (vein < 0.12 + heat) return c;
                if (vein < 0.3 + heat) return b;
                break;
            }
            case SHINE: {
                int d = ((x + y - phase * 8) % 64 + 64) % 64;
                if (d < 3) return b;
                if (d == 5) return BirdArt.mix(lit(a, light), b, 0.6f);
                if ((x + y * 2) % 9 == 0) color = BirdArt.mix(a, 0xFFFFFFFF, 0.18f);
                break;
            }
            case GALAXY: {
                int n = BirdArt.noise(x, y, 7);
                if (n < 5) return (n + phase) % 4 == 0 ? c : 0xFFA898E8;
                color = BirdArt.mix(a, b, (float) (0.25 + 0.25 * Math.sin(x * 0.4 + y * 0.13 + phase * Math.PI / 4.0)));
                break;
            }
            case RAINBOW:
                color = BirdArt.hue(y / 48f - phase / 8f);
                break;
            case MARBLE:
                if (Math.abs(Math.sin(x * 0.3 + y * 0.11 + Math.sin(y * 0.17) * 2.0)) < 0.13) color = b;
                break;
            case STEEL:
                if (!lip && (y - 12) % 24 == 22) color = c;
                else if (!lip && (y - 12) % 24 == 5 && (x == 5 || x == 20)) color = b;
                break;
            default:
                break;
        }
        return lit(color, light);
    }

    static Bitmap land(int style, int phase) {
        if (style < 0 || style >= LANDS.length) return null;
        if (LAND_CACHE[style] == null) LAND_CACHE[style] = new Bitmap[PHASES];
        Bitmap ready = LAND_CACHE[style][phase];
        if (ready != null && !ready.isRecycled()) return ready;
        int[] colors = new int[LAND_WIDE * LAND_TALL];
        for (int y = 0; y < LAND_TALL; y++) for (int x = 0; x < LAND_WIDE; x++) colors[y * LAND_WIDE + x] = landPixel(LANDS[style], x, y, phase);
        LAND_CACHE[style][phase] = Pixels.make(colors, LAND_WIDE, LAND_TALL);
        return LAND_CACHE[style][phase];
    }

    private static int landPixel(int[] style, int x, int y, int phase) {
        int pattern = style[0];
        if (y == 0) return pattern == GRID ? 0xFF120824 : LINE;
        if (y == 1) return style[1];
        if (y < 9) {
            boolean first = (x + y - 2) % 12 < 6;
            if (pattern == SPECTRUM) return BirdArt.mix(BirdArt.hue((x + y) / 42f - phase / 8f), 0xFFFFFFFF, first ? 0f : 0.3f);
            if (pattern == GILDED && ((x + y - phase * 21) % 168 + 168) % 168 < 6) return 0xFFFFFFFF;
            if (pattern == FLOWERS && y > 2 && y < 6) {
                int u = x % 28 - 6, v = y - 4;
                if (u == 0 && v == 0) return 0xFFFFE45C;
                if (Math.abs(u) + Math.abs(v) == 1) return x / 28 % 2 == 0 ? style[7] : 0xFFFFFFFF;
            }
            if (pattern == WATER) return (int) (y + Math.sin((x + phase * 3) * Math.PI / 12.0) * 1.6) % 4 < 2 ? style[2] : style[3];
            if (pattern == GRID) return x % 12 == 0 ? style[4] : style[2];
            return first ? style[2] : style[3];
        }
        if (y == 9) return style[4];
        if (y == 10) return style[5];
        int dirt = style[6], accent = style[7];
        int deep = y - 11;
        switch (pattern) {
            case SPECKLE:
                return BirdArt.noise(x / 2, deep / 2, 5) < 7 ? accent : dirt;
            case PLANKS:
                return deep % 11 == 0 || (x + deep / 11 * 37) % 56 == 0 ? accent : BirdArt.noise(x / 9, deep, 3) < 14 ? BirdArt.mix(dirt, accent, 0.4f) : dirt;
            case BRICKS:
                return deep % 9 == 0 || (x + deep / 9 % 2 * 7) % 14 == 0 ? accent : BirdArt.mix(dirt, 0xFFFFFFFF, BirdArt.noise((x + deep / 9 % 2 * 7) / 14, deep / 9, 2) / 600f);
            case WATER:
                return deep % 7 == 2 && (x + deep * 5 + phase * 3) % 24 < 7 ? accent : BirdArt.mix(dirt, 0xFF1A5CA0, deep / 70f);
            case MAGMA: {
                double vein = Math.abs(Math.sin(x * Math.PI / 12.0 + Math.sin(deep * 0.33) * 2.2) + Math.sin(deep * 0.42 - x * Math.PI / 28.0));
                double heat = 0.05 * Math.sin(phase * Math.PI / 4.0 + x * Math.PI / 42.0);
                return vein < 0.11 + heat ? 0xFFFFE05A : vein < 0.28 + heat ? accent : dirt;
            }
            case STARRY: {
                int n = BirdArt.noise(x, deep, 4);
                return n < 3 ? (n + phase) % 4 == 0 ? 0xFFFFFFFF : accent : dirt;
            }
            case ROAD:
                return deep >= 16 && deep < 19 && x % 28 < 16 ? accent : BirdArt.noise(x, deep, 3) < 5 ? 0xFF626272 : dirt;
            case RIPPLE:
                return (int) (deep + Math.sin(x * Math.PI / 21.0) * 2.2 + 3) % 8 == 0 ? accent : dirt;
            case GRID: {
                int[] lines = {1, 4, 9, 16, 26, 39};
                for (int line : lines) if (deep == line) return accent;
                return (x + 84) % 12 == 0 ? BirdArt.mix(accent, dirt, 0.35f) : dirt;
            }
            case SPECTRUM:
                return BirdArt.noise(x, deep, 9) < 3 ? BirdArt.hue(x / 42f) : dirt;
            case GILDED: {
                int shine = ((x + deep - phase * 21) % 168 + 168) % 168;
                if (shine < 5) return accent;
                return (x + deep) % 14 == 0 || (x - deep + 168) % 14 == 0 ? BirdArt.mix(dirt, 0xFFA86A10, 0.35f) : dirt;
            }
            case ICING: {
                int drip = 3 + (int) (3.5 + 3.4 * Math.sin(x * Math.PI / 12.0) * Math.cos(x * Math.PI / 42.0));
                if (deep < drip) return style[2];
                if (deep == drip) return BirdArt.mix(dirt, 0xFF2A1420, 0.25f);
                return BirdArt.noise(x / 2, deep, 6) < 5 ? accent : dirt;
            }
            case CARPET: {
                if (deep == 3 || deep == 4) return accent;
                int u = Math.abs(x % 28 - 14), v = Math.abs(deep - 22);
                return u + v == 9 || u + v < 3 ? accent : dirt;
            }
            default:
                return dirt;
        }
    }

    static Bitmap digit(int style, int digit, int phase, Bitmap source) {
        if (style < 0 || style >= DIGITS.length || source == null) return null;
        if (DIGIT_CACHE[style] == null) DIGIT_CACHE[style] = new Bitmap[PHASES * 10];
        int slot = phase * 10 + digit;
        Bitmap ready = DIGIT_CACHE[style][slot];
        if (ready != null && !ready.isRecycled()) return ready;
        int width = source.getWidth(), height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = pixels[y * width + x];
                if (color >>> 24 < 128) pixels[y * width + x] = 0;
                else pixels[y * width + x] = (color >> 8 & 0xFF) > 128 ? digitPixel(DIGITS[style], digit, x * 36 / height / 2, y * 36 / height / 2, phase) : digitEdge(DIGITS[style], phase);
            }
        }
        DIGIT_CACHE[style][slot] = Pixels.make(pixels, width, height);
        return DIGIT_CACHE[style][slot];
    }

    private static int digitEdge(int[] style, int phase) {
        return style[0] == TUBE && phase == 3 ? BirdArt.mix(style[3], 0xFF102030, 0.45f) : style[3];
    }

    private static int digitPixel(int[] style, int digit, int x, int y, int phase) {
        int a = style[1], b = style[2];
        switch (style[0]) {
            case FADE: return BirdArt.mix(a, b, (y - 1) / 15f);
            case STRIPE: return (x + y) % 6 < 3 ? a : b;
            case WHEEL: return BirdArt.hue(y / 18f + digit * 0.1f - phase / 8f);
            case GLEAM: {
                int d = x + y - phase * 5;
                return d == 0 || d == 1 ? b : d == 3 ? BirdArt.mix(a, b, 0.5f) : BirdArt.mix(a, 0xFFFFFFFF, Math.max(0f, 0.45f - y * 0.05f));
            }
            case TUBE: return a;
            case SPOTTY: return y < 5 + BirdArt.noise(x / 2, digit, 3) / 25 ? b : a;
            case MOLTEN: {
                double glow = Math.sin(x * 0.9 + digit + phase * Math.PI / 4.0) * Math.cos(y * 0.6);
                return glow > 0.3 ? b : glow < -0.55 ? 0xFFC83A14 : a;
            }
            case COSMOS: {
                int n = BirdArt.noise(x, y, digit + 5);
                return n < 12 ? (n + phase) % 4 == 0 ? 0xFFFFFFFF : 0xFFC8B8FF : BirdArt.mix(a, b, (float) (0.4 + 0.4 * Math.sin(x * 0.6 + y * 0.4 + phase * Math.PI / 4.0)));
            }
            case FROSTED: return y < 4 + BirdArt.noise(x / 2, digit, 6) / 30 ? a : BirdArt.mix(b, 0xFF4A9CE0, y / 24f);
            default: return y < 3 ? BirdArt.mix(a, 0xFFFFFFFF, 0.35f) : y > 13 ? BirdArt.mix(a, style[3], 0.2f) : a;
        }
    }
}

final class Skies {
    static final int WIDE = 144;
    static final int TALL = 256;
    static final int FLOOR = 200;
    static final int PHASES = 4;
    static final int COUNT = 20;
    private static final Bitmap[][] FAR = new Bitmap[COUNT][];
    private static final Bitmap[] NEAR = new Bitmap[COUNT];
    private static final boolean[] NEAR_DONE = new boolean[COUNT];
    private static int[] page;
    private static int[][] cuts;
    private static int level;
    private static volatile boolean stocking;

    private Skies() {
    }

    static int phase(int style, float time) {
        return style == 1 || style == 2 || style == 9 || style == 12 || style == 13 || style == 17 || style == 19 ? (int) (time * (style == 19 ? 3f : 2f)) % PHASES : 0;
    }

    static Bitmap shown(int style, int phase) {
        Bitmap[] pages = style < 0 || style >= COUNT ? null : FAR[style];
        if (pages == null) return null;
        return pages[phase] != null ? pages[phase] : pages[0];
    }

    static Bitmap shownNear(int style) {
        return style < 0 || style >= COUNT ? null : NEAR[style];
    }

    static void stock() {
        if (stocking) return;
        stocking = true;
        Thread worker = new Thread(() -> {
            try {
                for (int phase = 0; phase < PHASES && stocking; phase++) {
                    for (int style = 0; style < COUNT && stocking; style++) {
                        if (phase > 0 && phase(style, 1f) == 0 && phase(style, 1.5f) == 0) continue;
                        far(style, phase);
                        if (phase == 0) near(style);
                    }
                }
            } catch (OutOfMemoryError | RuntimeException ignored) {
            }
        }, "Skies");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    static void trim(int keep) {
        stocking = false;
        for (int i = 0; i < COUNT; i++) {
            if (i == keep) continue;
            FAR[i] = null;
            NEAR[i] = null;
            NEAR_DONE[i] = false;
        }
    }

    static synchronized Bitmap far(int style, int phase) {
        if (style < 0 || style >= COUNT) return null;
        Bitmap[] pages = FAR[style];
        if (pages == null) {
            pages = new Bitmap[PHASES];
            FAR[style] = pages;
        }
        Bitmap ready = pages[phase];
        if (ready != null && !ready.isRecycled()) return ready;
        page = new int[WIDE * TALL];
        paintFar(style, phase);
        ready = Pixels.make(page, WIDE, TALL);
        if (ready != null) ready.setHasAlpha(false);
        page = null;
        pages[phase] = ready;
        return ready;
    }

    static synchronized Bitmap near(int style) {
        if (style < 0 || style >= COUNT) return null;
        if (NEAR_DONE[style] && (NEAR[style] == null || !NEAR[style].isRecycled())) return NEAR[style];
        page = new int[WIDE * TALL];
        boolean any = paintNear(style);
        NEAR[style] = any ? Pixels.make(page, WIDE, TALL) : null;
        NEAR_DONE[style] = true;
        page = null;
        return NEAR[style];
    }

    static synchronized Bitmap split(int style, int phase) {
        if (style < 0 || style >= COUNT) return null;
        int sheet = WIDE * LightScene.LAYERS;
        int[] whole = new int[sheet * TALL];
        try {
            cuts = new int[LightScene.LAYERS][WIDE * TALL];
            page = cuts[0];
            level = 0;
            paintFar(style, phase);
            level = 5;
            paintNear(style);
            for (int k = 0; k < cuts.length; k++) {
                for (int y = 0; y < TALL; y++) System.arraycopy(cuts[k], y * WIDE, whole, y * sheet + k * WIDE, WIDE);
            }
        } finally {
            cuts = null;
            level = 0;
            page = null;
        }
        return Pixels.make(whole, sheet, TALL);
    }

    private static void depth(int next) {
        level = cuts == null ? 0 : next;
    }

    private static int wrap(int value, int span) {
        return (value % span + span) % span;
    }

    private static void dot(int x, int y, int color) {
        if (y < 0 || y >= TALL) return;
        (level > 0 ? cuts[level] : page)[y * WIDE + ((x % WIDE) + WIDE) % WIDE] = color;
    }

    private static void box(int x, int y, int w, int h, int color) {
        for (int j = Math.max(0, y); j < Math.min(TALL, y + h); j++) for (int i = 0; i < w; i++) dot(x + i, j, color);
    }

    private static void sky(int... colors) {
        int bands = (colors.length - 1) * 5;
        for (int y = 0; y < TALL; y++) {
            float at = Math.min(0.999f, y / (float) FLOOR) * bands;
            int step = (int) at;
            float part = at - step;
            for (int x = 0; x < WIDE; x++) {
                int use = Math.min(bands, step + (part > 0.8f && (x + y) % 2 == 0 ? 1 : 0));
                int from = Math.min(colors.length - 2, use / 5);
                page[y * WIDE + x] = BirdArt.mix(colors[from], colors[from + 1], (use - from * 5) / 5f);
            }
        }
    }

    private static void disc(int cx, int cy, int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int half = (int) Math.round(Math.sqrt(radius * radius + radius * 0.6 - y * y));
            for (int x = -half; x <= half; x++) dot(cx + x, cy + y, color);
        }
    }

    private static int crest(int x, int base, float swell, int seed) {
        double u = x * Math.PI * 2.0 / WIDE;
        return base - (int) Math.round(swell * (0.55 * Math.sin(u * (1 + seed % 2) + seed) + 0.3 * Math.sin(u * 3 + seed * 1.7) + 0.15 * Math.sin(u * 7 + seed * 2.3)));
    }

    private static void hills(int base, float swell, int seed, int top, int body) {
        for (int x = 0; x < WIDE; x++) {
            int from = crest(x, base, swell, seed);
            for (int y = from; y < TALL; y++) dot(x, y, y < from + 2 ? top : body);
        }
    }

    private static void stars(int bottom, int amount, int phase, int color) {
        for (int k = 0; k < amount; k++) {
            int x = BirdArt.noise(k, 3, 71) * WIDE / 100 + BirdArt.noise(k, 8, 72) % 3, y = BirdArt.noise(k, 5, 73) * bottom / 100;
            int glow = (BirdArt.noise(k, 6, 74) + phase) % 4;
            dot(x, y, glow == 0 ? 0xFFFFFFFF : BirdArt.mix(page[y * WIDE + x % WIDE], color, glow == 1 ? 0.85f : 0.55f));
            if (k % 9 == 0 && glow < 2) {
                int soft = BirdArt.mix(page[y * WIDE + x % WIDE], color, 0.6f);
                dot(x - 1, y, soft);
                dot(x + 1, y, soft);
                dot(x, y - 1, soft);
                dot(x, y + 1, soft);
            }
        }
    }

    private static void cloud(int x, int y, int size, int light, int shade) {
        int[] lumps = {-size, size / 2, -size / 3, size * 3 / 4, size / 2, size * 2 / 3, size, size / 2};
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < lumps.length; i += 2) {
                int radius = Math.max(1, lumps[i + 1]);
                for (int j = -radius; j <= 1; j++) {
                    int half = (int) Math.round(Math.sqrt(Math.max(0, radius * radius - j * j)));
                    for (int k = -half; k <= half; k++) dot(x + lumps[i] + k, y + j + (pass == 0 ? 2 : 0), pass == 0 ? shade : light);
                }
            }
        }
    }

    private static void pine(int x, int foot, int tall, int leaf, int lit, int snow) {
        for (int i = 0; i < tall; i++) {
            int half = (i % 5) * 3 / 5 + i / 4;
            int y = foot - tall + i;
            for (int k = -half; k <= half; k++) dot(x + k, y, snow != 0 && (i % 5 < 2) ? snow : k < 0 ? lit : leaf);
        }
        box(x, foot, 1, 3, 0xFF5A4030);
    }

    private static void towers(int base, int low, int high, int seed, int wall, int edge, int lamp, int chance) {
        int x = 0, k = 0;
        while (x < WIDE) {
            int wide = Math.min(WIDE - x, 9 + BirdArt.noise(k, seed, 5) * 12 / 100);
            if (WIDE - x - wide < 8) wide = WIDE - x;
            int tall = low + BirdArt.noise(k, seed, 6) * (high - low) / 100;
            box(x, base - tall, wide - 1, TALL - base + tall, wall);
            box(x, base - tall, wide - 1, 1, edge);
            if (BirdArt.noise(k, seed, 9) < 35) box(x + wide / 2, base - tall - 5, 1, 5, edge);
            for (int wy = base - tall + 3; wy < base + 8; wy += 4) {
                for (int wx = x + 2; wx < x + wide - 3; wx += 3) if (BirdArt.noise(wx, wy, seed) < chance) box(wx, wy, 1, 2, lamp);
            }
            x += wide;
            k++;
        }
    }

    private static void paintFar(int style, int phase) {
        switch (style) {
            case 0:
                sky(0xFF4A2A6E, 0xFF9A4080, 0xFFE8706A, 0xFFFFB45C, 0xFFFFD88A);
                depth(1);
                disc(96, 150, 20, 0xFFFFE9A0);
                disc(96, 150, 16, 0xFFFFF6CC);
                depth(2);
                cloud(30, 60, 12, 0xFFC86A8A, 0xFFA8507E);
                cloud(84, 92, 9, 0xFFF08A7A, 0xFFD06878);
                depth(3);
                towers(192, 14, 44, 3, 0xFF8A4070, 0xFFA85078, 0xFFFFC46A, 22);
                break;
            case 1:
                sky(0xFF0A1030, 0xFF13204E, 0xFF1E3470, 0xFF2E4E92, 0xFF4668A8);
                stars(150, 70, phase, 0xFFDCE8FF);
                depth(1);
                disc(108, 48, 12, 0xFFFFF4C8);
                disc(113, 44, 10, cuts != null ? 0 : BirdArt.mix(0xFF13204E, 0xFF0A1030, 0.4f));
                depth(3);
                hills(172, 12, 3, 0xFF2A4884, 0xFF223C72);
                break;
            case 2: {
                sky(0xFF05030F, 0xFF0C0620, 0xFF160A36, 0xFF0E0624, 0xFF080416);
                for (int y = 0; y < TALL; y++) {
                    for (int x = 0; x < WIDE; x++) {
                        double u = x * Math.PI * 2.0 / WIDE;
                        double fog = Math.sin(u * 2 + y * 0.03 + Math.sin(u + y * 0.05) * 1.6) * Math.cos(y * 0.034 - Math.sin(u * 3) * 0.7);
                        if (fog > 0.35) page[y * WIDE + x] = BirdArt.mix(page[y * WIDE + x], fog > 0.62 ? 0xFF7A3CC8 : 0xFFC0409A, (float) Math.floor((fog - 0.35) * 8) / 14f);
                    }
                }
                stars(TALL, 110, phase, 0xFFE8E0FF);
                depth(1);
                disc(104, 70, 17, 0xFFE08A5A);
                for (int y = -17; y <= 17; y++) for (int x = -17; x <= 17; x++) {
                    if (x * x + y * y > 300) continue;
                    int band = wrap(y + (int) Math.round(Math.sin(x * 0.2) * 1.5), 7);
                    int tone = band < 2 ? 0xFFF4B07A : band < 4 ? 0xFFD8784E : 0xFFE8965E;
                    dot(104 + x, 70 + y, x + y > 12 ? BirdArt.mix(tone, 0xFF1A0A2A, 0.55f) : tone);
                }
                for (int x = -30; x <= 30; x++) {
                    int y = Math.round(x * -0.28f);
                    if (Math.abs(x) > 16 || y > 0 == (x < 0) && Math.abs(x) > 40) box(104 + x, 70 + y, 1, 2, Math.abs(x) > 26 ? 0xFFA08068 : 0xFFF0D8B0);
                }
                for (int x = -17; x <= 17; x++) box(104 + x, 72 + Math.round(x * -0.28f), 1, 2, 0xFFF0D8B0);
                break;
            }
            case 3:
                sky(0xFF5AC8E8, 0xFF38A4D8, 0xFF2280BE, 0xFF145C98, 0xFF0C4076);
                for (int k = 0; k < 5; k++) {
                    for (int y = 0; y < 170; y++) {
                        int x = k * 29 + 10 - y / 4;
                        for (int i = 0; i < 9 - k % 3 * 2; i++) {
                            int spot = y * WIDE + wrap(x + i, WIDE);
                            page[spot] = BirdArt.mix(page[spot], 0xFFFFFFFF, 0.16f * (1f - y / 170f));
                        }
                    }
                }
                depth(3);
                hills(186, 9, 5, 0xFF1C6C9C, 0xFF165684);
                depth(4);
                for (int k = 0; k < 7; k++) {
                    int x = BirdArt.noise(k, 1, 31) * WIDE / 100, y = 50 + BirdArt.noise(k, 2, 32);
                    int tone = k % 3 == 0 ? 0xFFFFB04A : k % 3 == 1 ? 0xFFFF7A8A : 0xFFFFE27A;
                    box(x, y, 6, 3, tone);
                    box(x + 1, y - 1, 4, 5, tone);
                    box(x + 6, y - 1, 2, 5, tone);
                    dot(x + 1, y, 0xFF1A2A44);
                }
                break;
            case 4:
                sky(0xFF8CC4F0, 0xFFA8D4F6, 0xFFC4E4FA, 0xFFE0F2FC);
                depth(2);
                for (int x = 0; x < WIDE; x++) {
                    double u = x * Math.PI * 2.0 / WIDE;
                    int peak = (int) (112 + 34 * Math.abs(Math.sin(u * 1.5)) + 7 * Math.sin(u * 9) + 4 * Math.sin(u * 17));
                    int cap = peak + 16 + (int) (5 * Math.sin(u * 13));
                    boolean lit = Math.sin(u * 3) > 0;
                    for (int y = peak; y < TALL; y++) dot(x, y, y < cap ? lit ? 0xFFFFFFFF : 0xFFDCEAF8 : lit ? 0xFF8CA4C8 : 0xFF748CB4);
                }
                depth(3);
                hills(180, 6, 2, 0xFFFFFFFF, 0xFFDCECF8);
                break;
            case 5:
                sky(0xFF7CC8E8, 0xFFB8DCE0, 0xFFFFE8B8, 0xFFFFD08A);
                depth(1);
                disc(34, 60, 11, 0xFFFFF6D0);
                depth(3);
                for (int k = 0; k < 4; k++) {
                    int x = k * 37 + BirdArt.noise(k, 4, 41) % 12, wide = 18 + BirdArt.noise(k, 5, 42) * 12 / 100, top = 120 + BirdArt.noise(k, 6, 43) * 30 / 100;
                    for (int y = top; y < TALL; y++) {
                        int grow = (y - top) / 7;
                        int layer = (y - top) / 6 % 3;
                        box(x - grow, y, wide + grow * 2, 1, layer == 0 ? 0xFFD8784A : layer == 1 ? 0xFFC8683E : 0xFFE08C5A);
                        box(x + wide + grow - 4, y, 4, 1, 0xFFA85030);
                    }
                }
                depth(4);
                hills(188, 6, 4, 0xFFF4B870, 0xFFE8A45C);
                break;
            case 6:
                sky(0xFF9CE0C0, 0xFFB8ECC8, 0xFFD4F4D0, 0xFFC0E8B8);
                depth(2);
                hills(128, 14, 3, 0xFF8CCCA0, 0xFF7CBC92);
                depth(3);
                hills(152, 12, 6, 0xFF5CAC7C, 0xFF4C9A6C);
                depth(4);
                hills(178, 9, 9, 0xFF348654, 0xFF2C7448);
                break;
            case 7:
                sky(0xFFB8E4FF, 0xFFD8E0FF, 0xFFFFDCF0, 0xFFFFECF6);
                depth(2);
                cloud(28, 52, 12, 0xFFFFFFFF, 0xFFFFD0E8);
                cloud(104, 84, 10, 0xFFFFFFFF, 0xFFFFD0E8);
                depth(3);
                hills(158, 13, 4, 0xFFFFF4FA, 0xFFFFC4E0);
                depth(4);
                hills(182, 8, 7, 0xFFC8F4DC, 0xFF9CE4C4);
                break;
            case 8:
                sky(0xFFFFC4DA, 0xFFFFD6E4, 0xFFFFE8EE, 0xFFFFF4F0);
                depth(2);
                for (int y = 108; y < TALL; y++) {
                    int half = 9 + (y - 108) * 8 / 10;
                    for (int x = -half; x <= half; x++) dot(76 + x, y, y < 124 + Math.abs(x % 7) ? 0xFFFFFFFF : x > half / 3 ? 0xFF9C8CC0 : 0xFFB0A0D0);
                }
                depth(4);
                hills(184, 6, 3, 0xFFC8E0A0, 0xFFA8CC84);
                break;
            case 9:
                sky(0xFF0C0820, 0xFF1C0E3C, 0xFF341458, 0xFF5A1C70, 0xFF8A2A80);
                stars(100, 26, phase, 0xFFFFD8F8);
                depth(3);
                towers(190, 40, 92, 5, 0xFF1C1040, 0xFF46F0FF, 0xFF46D8FF, 14);
                for (int k = 0; k < 5; k++) {
                    int x = k * 29 + 6, y = 118 + BirdArt.noise(k, 3, 55) * 50 / 100;
                    int tone = k % 3 == 0 ? 0xFFFF4AB8 : k % 3 == 1 ? 0xFFFFE04A : 0xFF4AFFB0;
                    if ((k + phase) % 5 != 0) {
                        box(x, y, 8, 1, tone);
                        box(x, y + 11, 8, 1, tone);
                        box(x, y, 1, 12, tone);
                        box(x + 7, y, 1, 12, tone);
                        box(x + 3, y + 3, 2, 6, tone);
                    }
                }
                break;
            case 10:
                sky(0xFFFFC890, 0xFFFFD8A8, 0xFFFFE8C4, 0xFFFFF0D8);
                depth(3);
                hills(142, 12, 4, 0xFFE8A070, 0xFFDC9264);
                depth(4);
                for (int k = 0; k < 15; k++) {
                    int x = k * 10 + BirdArt.noise(k, 3, 61) % 5, y = 164 + BirdArt.noise(k, 4, 62) * 14 / 100;
                    int tone = k % 3 == 0 ? 0xFFD8602E : k % 3 == 1 ? 0xFFE88A34 : 0xFFC84828;
                    box(x, y, 2, 40, 0xFF7A4A30);
                    disc(x + 1, y - 3, 7, tone);
                    disc(x - 1, y - 5, 3, BirdArt.mix(tone, 0xFFFFFFFF, 0.25f));
                }
                break;
            case 11:
                sky(0xFF4AB8F0, 0xFF7CD0F8, 0xFFB0E6FC, 0xFFE0F8FF);
                depth(1);
                disc(112, 46, 12, 0xFFFFF4B0);
                depth(2);
                cloud(36, 70, 12, 0xFFFFFFFF, 0xFFC8E8F8);
                cloud(92, 102, 8, 0xFFFFFFFF, 0xFFC8E8F8);
                depth(3);
                box(0, 158, WIDE, TALL - 158, 0xFF2AA0D8);
                for (int k = 0; k < 40; k++) box(BirdArt.noise(k, 1, 65) * WIDE / 100, 160 + BirdArt.noise(k, 2, 66) * 34 / 100, 5, 1, k % 2 == 0 ? 0xFF7CD8F4 : 0xFF1C88C0);
                for (int x = -16; x <= 16; x++) for (int y = 0; y < 9 - x * x / 30; y++) dot(40 + x, 158 - y, y > 6 - x * x / 30 ? 0xFF6CC060 : 0xFF4A9C54);
                break;
            case 12:
                sky(0xFF1C0A14, 0xFF3A101A, 0xFF681C1C, 0xFFA83A20, 0xFFE06A2A);
                depth(3);
                for (int y = 96; y < TALL; y++) {
                    int half = 8 + (y - 96) * 7 / 10;
                    for (int x = -half; x <= half; x++) {
                        boolean flow = y > 98 && Math.abs(x - (int) (Math.sin(y * 0.16) * 4)) < 2 || y > 122 && Math.abs(x + (y - 122) * 4 / 10 + (int) (Math.sin(y * 0.2) * 3)) < 2;
                        dot(72 + x, y, flow ? (y / 3 + phase) % 4 == 0 ? 0xFFFFE27A : 0xFFFF7A2A : x > half / 3 ? 0xFF2C1018 : 0xFF40181E);
                    }
                }
                box(65, 95, 15, 2, 0xFFFFB04A);
                for (int k = 0; k < 14; k++) {
                    int rise = (BirdArt.noise(k, 2, 67) + phase * 12) % 90;
                    dot(72 + (BirdArt.noise(k, 1, 68) - 50) * rise / 90, 94 - rise, k % 2 == 0 ? 0xFFFFC04A : 0xFFFF7A2A);
                }
                depth(2);
                cloud(54, 60, 13, 0xFF4A2028, 0xFF361820);
                cloud(94, 48, 11, 0xFF4A2028, 0xFF361820);
                break;
            case 13:
                sky(0xFF120630, 0xFF2C0C52, 0xFF5A1470, 0xFF9C2480, 0xFFE8487A);
                stars(110, 40, phase, 0xFFFFC8F0);
                depth(1);
                for (int y = -30; y <= 30; y++) {
                    if (y > 2 && (y - 2) % 7 < 1 + (y - 2) / 9) continue;
                    int half = (int) Math.round(Math.sqrt(900 - y * y));
                    for (int x = -half; x <= half; x++) dot(72 + x, 146 + y, BirdArt.mix(0xFFFFE45C, 0xFFFF4A9A, (y + 30) / 60f));
                }
                depth(3);
                for (int x = 0; x < WIDE; x++) {
                    int peak = 164 + Math.abs(wrap(x, 36) - 18) * 14 / 18 - (x / 36 % 2) * 6;
                    for (int y = peak; y < TALL; y++) dot(x, y, y == peak ? 0xFF46F0FF : 0xFF1C0A40);
                }
                break;
            case 14:
                sky(0xFF3A8CE0, 0xFF5CA8F0, 0xFF8CC8F8, 0xFFC0E4FC);
                depth(2);
                for (int k = 0; k < 6; k++) cloud(k * 26 + BirdArt.noise(k, 1, 81) % 9, 60 + BirdArt.noise(k, 2, 82) * 70 / 100, 7 + k % 3 * 3, 0xFFF4FAFF, 0xFFC4DCF4);
                depth(3);
                for (int k = 0; k < 9; k++) cloud(k * 17, 176 + k % 3 * 5, 13, 0xFFE4F0FC, 0xFFBCD6F0);
                box(0, 184, WIDE, TALL - 184, 0xFFE4F0FC);
                break;
            case 15:
                sky(0xFF6CC4F4, 0xFF94D6F8, 0xFFBCE8FC, 0xFFE4F8FF);
                depth(2);
                for (int x = 0; x < WIDE; x++) {
                    double lift = Math.sin(x * Math.PI / WIDE);
                    int top = (int) Math.round(170 - 104 * lift);
                    int[] tones = {0xFFFF6A6A, 0xFFFFA84A, 0xFFFFE45C, 0xFF7CDC5C, 0xFF5AB4FF, 0xFFB07CFF};
                    for (int i = 0; i < 6; i++) box(x, top + i * 4, 1, 4, BirdArt.mix(tones[i], 0xFFFFFFFF, 0.18f));
                }
                depth(3);
                cloud(4, 172, 16, 0xFFFFFFFF, 0xFFD0EAF8);
                depth(4);
                hills(184, 7, 5, 0xFFA8E08C, 0xFF84CC70);
                break;
            case 16:
                sky(0xFF7CD0F4, 0xFFA4E0F8, 0xFFD0F2FC, 0xFFF0FCF4);
                depth(2);
                cloud(100, 58, 12, 0xFFFFFFFF, 0xFFD0ECF8);
                depth(3);
                hills(148, 12, 4, 0xFFB4E08C, 0xFF9CD078);
                box(98, 128, 18, 16, 0xFFD8483A);
                for (int i = 0; i < 8; i++) box(97 + i, 127 - i, 20 - i * 2, 1, 0xFFF4F0E8);
                box(104, 134, 6, 10, 0xFFF4F0E8);
                box(106, 134, 2, 10, 0xFFA83028);
                depth(4);
                hills(176, 9, 7, 0xFF88CC58, 0xFF70B848);
                for (int k = 0; k < 24; k++) dot(BirdArt.noise(k, 1, 83) * WIDE / 100, 180 + BirdArt.noise(k, 2, 84) * 18 / 100, k % 3 == 0 ? 0xFFFFFFFF : k % 3 == 1 ? 0xFFFFE45C : 0xFFFF8CB8);
                break;
            case 17:
                sky(0xFF04050F, 0xFF080A1C, 0xFF0E1228, 0xFF161A34);
                stars(150, 80, phase, 0xFFE8F0FF);
                depth(1);
                disc(104, 58, 15, 0xFF3A8CE0);
                box(94, 52, 9, 5, 0xFF6ACB6A);
                box(98, 57, 6, 6, 0xFF6ACB6A);
                box(107, 62, 7, 4, 0xFF6ACB6A);
                box(103, 46, 8, 2, 0xFFFFFFFF);
                depth(3);
                hills(168, 9, 3, 0xFFA0A4B8, 0xFF888CA4);
                for (int k = 0; k < 8; k++) {
                    int x = BirdArt.noise(k, 1, 85) * WIDE / 100, y = 178 + BirdArt.noise(k, 2, 86) * 16 / 100;
                    box(x, y, 9, 2, 0xFF74788E);
                    box(x + 1, y + 2, 7, 1, 0xFFB8BCCC);
                }
                break;
            case 18:
                for (int y = 0; y < TALL; y++) for (int x = 0; x < WIDE; x++) {
                    page[y * WIDE + x] = y % 12 == 5 ? 0xFFB8D4EC : BirdArt.noise(x, y, 87) < 4 ? 0xFFF4ECD8 : 0xFFFCF6E6;
                }
                depth(3);
                for (int x = 0; x < WIDE; x++) {
                    for (int layer = 0; layer < 2; layer++) {
                        int y = crest(x, 150 + layer * 26, 13 - layer * 4, 3 + layer * 4);
                        int next = crest(x + 1, 150 + layer * 26, 13 - layer * 4, 3 + layer * 4);
                        for (int j = Math.min(y, next); j <= Math.max(y, next); j++) dot(x, j, 0xFF5A6A8C);
                    }
                }
                depth(1);
                for (int k = 0; k < 40; k++) {
                    double a = k * Math.PI / 20.0;
                    dot(108 + (int) Math.round(Math.cos(a) * 11), 56 + (int) Math.round(Math.sin(a) * 11), 0xFFE8883A);
                    if (k % 5 == 0) for (int i = 14; i < 19; i++) dot(108 + (int) Math.round(Math.cos(a) * i), 56 + (int) Math.round(Math.sin(a) * i), 0xFFE8883A);
                }
                break;
            default:
                sky(0xFF050A20, 0xFF0A1434, 0xFF12244A, 0xFF1A3458, 0xFF20405E);
                stars(150, 60, phase, 0xFFDCF0FF);
                for (int band = 0; band < 3; band++) {
                    for (int x = 0; x < WIDE; x++) {
                        double u = x * Math.PI * 2.0 / WIDE;
                        int low = (int) (92 + band * 22 + 13 * Math.sin(u * (band + 1) + phase * Math.PI / 2.0 + band * 2) + 5 * Math.sin(u * 5 + band));
                        int high = 34 + (int) (12 * Math.sin(u * 3 + band * 1.7 + phase * Math.PI / 2.0));
                        for (int y = low - high; y < low; y++) {
                            float glow = (y - low + high) / (float) high;
                            int spot = y * WIDE + x;
                            if (y >= 0) page[spot] = BirdArt.mix(page[spot], band == 1 ? 0xFFA06CFF : 0xFF3CF0A8, glow * glow * 0.5f);
                        }
                    }
                }
                depth(3);
                hills(176, 10, 5, 0xFF16304C, 0xFF10263E);
                break;
        }
    }

    private static boolean paintNear(int style) {
        switch (style) {
            case 0:
                towers(204, 8, 30, 8, 0xFF3E1E4C, 0xFF54285C, 0xFFFFD070, 34);
                return true;
            case 1:
                hills(188, 7, 8, 0xFF1C3460, 0xFF152850);
                for (int k = 0; k < 11; k++) pine(k * 13 + BirdArt.noise(k, 1, 33) % 6, crest(k * 13, 190, 6, 8) + 1, 12 + BirdArt.noise(k, 2, 34) * 8 / 100, 0xFF10203E, 0xFF182C52, 0);
                return true;
            case 2:
                for (int k = 0; k < 6; k++) {
                    int x = k * 25 + BirdArt.noise(k, 1, 35) % 10, y = 30 + BirdArt.noise(k, 2, 36) * 160 / 100, size = 2 + k % 3;
                    disc(x, y, size, 0xFF6A5A78);
                    disc(x - 1, y - 1, size - 1, 0xFF8C7C98);
                }
                return true;
            case 3:
                for (int k = 0; k < 20; k++) {
                    int x = k * 7 + BirdArt.noise(k, 1, 37) % 5, tall = 12 + BirdArt.noise(k, 2, 38) * 26 / 100;
                    for (int i = 0; i < tall; i++) box(x + (int) Math.round(Math.sin(i * 0.4 + k) * 1.4), 202 - i, 2, 1, i % 4 < 2 ? 0xFF1E8C6C : 0xFF166E58);
                }
                for (int k = 0; k < 5; k++) {
                    int x = k * 31 + 9, tone = k % 2 == 0 ? 0xFFE8607A : 0xFFF09A5A;
                    box(x, 188, 2, 14, tone);
                    box(x - 4, 190, 2, 7, tone);
                    box(x - 4, 196, 5, 2, tone);
                    box(x + 4, 186, 2, 8, tone);
                    box(x + 1, 193, 5, 2, tone);
                }
                return true;
            case 4:
                for (int k = 0; k < 13; k++) pine(k * 11 + BirdArt.noise(k, 1, 39) % 5, 199, 15 + BirdArt.noise(k, 2, 40) * 12 / 100, 0xFF2C5C58, 0xFF3C746C, 0xFFF4FAFF);
                hills(198, 2, 5, 0xFFFFFFFF, 0xFFE8F4FC);
                return true;
            case 5:
                for (int k = 0; k < 5; k++) {
                    int x = k * 29 + BirdArt.noise(k, 1, 44) % 12, tall = 16 + BirdArt.noise(k, 2, 45) * 10 / 100;
                    box(x, 200 - tall, 4, tall + 4, 0xFF4E9A5A);
                    box(x, 200 - tall, 1, tall + 4, 0xFF6CB870);
                    box(x - 5, 200 - tall * 2 / 3, 2, 5, 0xFF4E9A5A);
                    box(x - 5, 204 - tall * 2 / 3, 5, 2, 0xFF4E9A5A);
                    box(x + 7, 200 - tall * 4 / 5, 2, 6, 0xFF4E9A5A);
                    box(x + 4, 204 - tall * 4 / 5, 5, 2, 0xFF4E9A5A);
                }
                hills(198, 3, 7, 0xFFF8CC8C, 0xFFE8B070);
                return true;
            case 6:
                for (int k = 0; k < 13; k++) {
                    int x = k * 11 + BirdArt.noise(k, 1, 46) % 6, drop = 10 + BirdArt.noise(k, 2, 47) * 34 / 100;
                    for (int y = 0; y < drop; y++) box(x + (int) Math.round(Math.sin(y * 0.2 + k) * 1.2), y, y % 6 < 3 ? 3 : 1, 1, y % 6 < 3 ? 0xFF3C9A58 : 0xFF2A7844);
                }
                for (int k = 0; k < 10; k++) {
                    int x = k * 15 + 4;
                    for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 11; i++) box(x + side * i, 192 - 7 + i * i / 9, 1, 3, 0xFF1C5C38);
                    box(x, 186, 2, 18, 0xFF17492C);
                }
                return true;
            case 7:
                for (int k = 0; k < 7; k++) {
                    int x = k * 21 + BirdArt.noise(k, 1, 48) % 7, y = 168 + BirdArt.noise(k, 2, 49) * 12 / 100, tone = k % 3 == 0 ? 0xFFF0608C : k % 3 == 1 ? 0xFF6CC4F0 : 0xFFFFC44A;
                    box(x, y, 2, 40, 0xFFFFFFFF);
                    disc(x + 1, y - 4, 7, tone);
                    disc(x + 1, y - 4, 4, BirdArt.mix(tone, 0xFFFFFFFF, 0.55f));
                    disc(x + 1, y - 4, 2, tone);
                }
                return true;
            case 8:
                for (int k = 0; k < 5; k++) {
                    int x = k * 29 + BirdArt.noise(k, 1, 50) % 9, y = 170 + BirdArt.noise(k, 2, 51) * 10 / 100;
                    box(x, y, 3, 40, 0xFF7A5048);
                    box(x - 4, y + 2, 5, 2, 0xFF7A5048);
                    disc(x - 6, y - 1, 7, 0xFFF090B8);
                    disc(x + 7, y - 2, 8, 0xFFF090B8);
                    disc(x, y - 8, 9, 0xFFFFACC8);
                    disc(x - 3, y - 11, 4, 0xFFFFD0E0);
                }
                return true;
            case 9:
                towers(204, 12, 40, 11, 0xFF0E0828, 0xFFFF4AB8, 0xFFFFE04A, 16);
                return true;
            case 10:
                for (int k = 0; k < 9; k++) {
                    int x = k * 16 + BirdArt.noise(k, 1, 52) % 6, y = 178 + BirdArt.noise(k, 2, 53) * 9 / 100;
                    int tone = k % 3 == 0 ? 0xFFB83C24 : k % 3 == 1 ? 0xFFD87028 : 0xFFE8A038;
                    box(x, y, 3, 30, 0xFF5A3424);
                    disc(x + 1, y - 5, 10, tone);
                    disc(x - 2, y - 8, 5, BirdArt.mix(tone, 0xFFFFFFFF, 0.22f));
                }
                return true;
            case 11:
                for (int k = 0; k < 3; k++) {
                    int x = k * 48 + 12 + BirdArt.noise(k, 1, 54) % 9, tall = 34 + k * 5;
                    for (int i = 0; i < tall; i++) box(x + i * i / 160, 204 - i, 3, 1, i % 5 < 3 ? 0xFFA0703C : 0xFF80562C);
                    int cx = x + tall * tall / 160 + 1, cy = 204 - tall;
                    for (int leaf = -2; leaf <= 2; leaf++) for (int i = 0; i < 13; i++) {
                        int lx = leaf == 0 ? 0 : (leaf < 0 ? -i : i), ly = Math.abs(leaf) == 2 ? i * i / 10 : leaf == 0 ? -i / 2 : i * i / 22 - 2;
                        box(cx + lx, cy + ly, 2, 2, (i + leaf) % 2 == 0 ? 0xFF3CA05A : 0xFF2C8448);
                    }
                }
                hills(199, 2, 3, 0xFFFFF0C0, 0xFFF4DC9C);
                return true;
            case 12:
                hills(190, 9, 6, 0xFF5C2420, 0xFF260C12);
                return true;
            case 14:
                for (int k = 0; k < 8; k++) cloud(k * 18 + 5, 194 + k % 2 * 4, 12, 0xFFFFFFFF, 0xFFD4E6F8);
                box(0, 200, WIDE, 56, 0xFFFFFFFF);
                return true;
            case 16:
                for (int x = 0; x < WIDE; x++) {
                    if (x % 12 < 3) box(x, 186, 1, 16, 0xFFF4F0E8);
                    box(x, 190, 1, 2, 0xFFE4DED0);
                    box(x, 196, 1, 2, 0xFFE4DED0);
                }
                return true;
            case 17:
                for (int k = 0; k < 3; k++) {
                    int x = k * 48 + 14;
                    disc(x, 200, 13, 0xFFD8DCE8);
                    disc(x - 2, 198, 10, 0xFFF0F4FC);
                    box(x - 4, 190, 3, 3, 0xFF7CE0FF);
                    box(x + 2, 190, 3, 3, 0xFF7CE0FF);
                    box(x + 17, 180, 1, 24, 0xFFA0A4B8);
                    box(x + 15, 178, 5, 2, 0xFFFF6A5A);
                }
                hills(200, 2, 4, 0xFFC8CCDC, 0xFFB0B4C8);
                return true;
            case 18:
                for (int k = 0; k < 4; k++) {
                    int x = k * 36 + 10, y = 184;
                    for (int i = 0; i < 16; i++) dot(x, y + i, 0xFF5A6A8C);
                    for (int i = 0; i < 28; i++) {
                        double a = i * Math.PI / 14.0;
                        dot(x + (int) Math.round(Math.cos(a) * 7), y - 6 + (int) Math.round(Math.sin(a) * 7), 0xFF4A9C5C);
                    }
                }
                return true;
            case 19:
                for (int k = 0; k < 14; k++) pine(k * 10 + BirdArt.noise(k, 1, 56) % 5, 201, 14 + BirdArt.noise(k, 2, 57) * 14 / 100, 0xFF081628, 0xFF0C2036, 0);
                return true;
            default:
                return false;
        }
    }
}

final class Pixels {
    static final String PALETTE = "ABEGPQRSVYabcegnopqrsvwyDhkKN123456";
    static final int[] COLORS = {0xFFE05A14, 0xFF3474D8, 0xFF9A9AAE, 0xFFC9781C, 0xFFE84A80, 0xFF4E8A1E, 0xFFB02A2E, 0xFF2A90B8, 0xFF8048D8, 0xFFF5B42A, 0xFFFF9A2A, 0xFF7CC8FF, 0xFFD8F8FF, 0xFFE4E4EC, 0xFF86D33A, 0xFFA0642C, 0xFF543847, 0xFFFF9CC0, 0xFFC4F070, 0xFFF0503C, 0xFF5ED0E8, 0xFFC89CFF, 0xFFFFFFFF, 0xFFFCE36A,
            0xFF6C6C84, 0xFFC4C4D4, 0xFFE8A062, 0xFFC07030, 0xFF6E3C14,
            0xFF7A4412, 0xFFB86A12, 0xFFE89A1C, 0xFFF8BE34, 0xFFFFDC5E, 0xFFFFF2A8};
    static final String[] NAMES = {"coin", "star", "heart", "bolt", "flame", "crown", "diamond", "trophy", "moon", "tulip", "cloud", "pipe", "cherry", "note", "shield", "hotflame", "gem", "check", "p_spark", "p_heart", "p_note", "p_coin", "p_snow", "p_bubble", "p_feather", "p_ember", "medal1", "medal2", "medal3", "parcel", "lock", "verified",
            "pizza", "acorn", "mushroom", "rocket", "cat", "flake", "donut", "sun", "leaf", "gamepad", "guitar", "duck", "p_petal",
            "p_star", "p_fly1", "p_fly2", "p_corn", "p_fish", "apple", "fish", "fly", "book", "camera", "ball", "anchor", "planet", "key", "umbrella", "turtle", "cactus"};
    private static final String[] MEDAL = {"oooo.....oooo", "orrRo...oRrro", ".orrRo.oRrro.", "..orrRoRrro..", "...orrRrro...", "....orrro....",
            "....ooooo....", "..oo44222oo..", "..o4411113o..", ".o411DDD113o.", ".o411DDD113o.", ".o211DDD113o.", ".o211DDD123o.", ".o221DDD223o.",
            "..o2222233o..", "..oo23333oo..", "....ooooo...."};
    private static final String[][] DIGITS = {{".X.", "XX.", ".X.", ".X.", "XXX"}, {"XX.", "..X", ".X.", "X..", "XXX"}, {"XX.", "..X", "XX.", "..X", "XX."}};
    private static final String[] MEDAL_TONES = {"yYGwnrR", "ehEwDbB", "kKnyNgQ"};
    static final String[][] ART = {
            {"....111111....", "..1156665511..", ".156555555441.", ".165542244451.", "155442ww244431", "16266wwww66231", "15526wwww62431", "15542666624431", "15526666662431", "15426622662431", ".154224422431.", ".144444443321.", "..1143333211..", "....111111...."},
            {".....o.....", "....oyo....", "....oyo....", "oooowyyoooo", "oyywyyyyyYo", ".oyyyyyyYo.", "..oyyyyyYo.", "..oyyoyyYo.", ".oyYo.oYYo.", ".oYo...oYo.", ".oo.....oo."},
            {".ooo...ooo.", "owwro.orrro", "owrrrorrrRo", "orrrrrrrrRo", "orrrrrrrrRo", ".orrrrrrRo.", "..orrrrRo..", "...orrRo...", "....oRo....", ".....o....."},
            {"....oooooo", "...oyyyyo.", "...oyyyo..", "..oyyyo...", "..oyyyoooo", ".oyyyyyyyo", ".ooooyyyo.", "....oyyo..", "...oyyo...", "...oyo....", "..oyo.....", "..oo......"},
            {"....o......", "...oao.....", "...oaao.o..", "..oaaaoaao.", "..oaayaaao.", ".oaayyyaaAo", ".oayyyyyaAo", ".oayywyyaAo", ".oaayyyyaAo", "..oAaaaaAo.", "...ooooooo."},
            {"o....o....o", "oyo.oyo.oyo", "oyyoyyyoyyo", "oyyyywyyyYo", "oyryyByyrYo", "oyyyyyyyyYo", "oGGGGGGGGGo", "ooooooooooo"},
            {"..ooooooo..", ".ocwcbbbBo.", "ocwccbbbbBo", "ooooooooooo", ".obbcbbbBo.", "..obbbbBo..", "...obbBo...", "....obo....", ".....o....."},
            {"oo.ooooooo.oo", "oyoywyyyyYoYo", "oyoyyyyyyYoYo", ".ooyyyyyyYoo.", "...oyyyyYo...", "....oyyYo....", ".....oYo.....", ".....oYo.....", "...ooYYYoo...", "...oGGGGGo...", "...ooooooo..."},
            {"...oooo...", "..oyyyo...", ".oyyyo....", "oyyyo.....", "oyyyo.....", "oyyyo...o.", "oyyyyo.oo.", ".oyyyyyyo.", "..oyyyyo..", "...oooo..."},
            {"..o...o..", ".oPoooPo.", "oPpPPPpPo", "oPpPPPpPo", "oPPPPPRPo", ".oPPPRPo.", "..ooooo..", "oo..o..oo", "oQo.o.oQo", ".oQooooQo", "..oQgQo..", "...ooo..."},
            {"....oooo...", "...owwwwo..", ".ooowwwwoo.", "owwwwwwwwwo", "owwwwwwwwwe", "oewwwwwweeo", ".oeeeeeeeo.", "..ooooooo.."},
            {"ooooooooooo", "oqqggggggQo", "oqqggggggQo", "ooooooooooo", ".oqgggggQo.", ".oqgggggQo.", ".oqgggggQo.", ".oqgggggQo.", ".oqgggggQo.", ".ooooooooo."},
            {".......oo..", "......oQo..", ".....oQoo..", "....oQo.o..", "..ooQo..oo.", ".orroo.orro", "owrrRo.owRo", "orrrRo.orRo", ".oRRo...oo.", "..oo......."},
            {"...oooooo", "...ovvvvo", "...ooooVo", "...o..o.o", "...o..o.o", "...o..o.o", ".oooo.ooo", "ovvvo.vvo", "oVVo.oVVo", ".oo...oo."},
            {"ooooooooooo", "obbcbbbbbBo", "obcbbbbbbBo", "obbbbwbbbBo", "obbbwwwbbBo", ".obbbwbbBo.", ".obbbbbbBo.", "..obbbbBo..", "...obbBo...", "....oBo....", ".....o....."},
            {"....o......", "...obo.....", "...obbo.o..", "..obbboBbo.", "..obbcbbbo.", ".obbcccbbBo", ".obcccccbBo", ".obccwccbBo", ".obbcccbbBo", "..oBbbbbBo.", "...ooooooo."},
            {"..ooooooo..", ".ovwvVVVVo.", "ovwvvVVVVVo", "ooooooooooo", ".oVVvVVVVo.", "..oVVVVVo..", "...oVVVo...", "....oVo....", ".....o....."},
            {"........ooo", ".......oggo", "oo....oggo.", "ogo..oggo..", "oggoogQo...", ".oggggQo...", "..oggQo....", "...ooo....."},
            {"..w..", "..w..", "wwyww", "..w..", "..w.."},
            {".p.p.", "ppppp", "ppppp", ".ppp.", "..p.."},
            {"..vvv", "..v.v", "..v.v", "vvv.v", "vv.vv"},
            {"..11111..", ".1665541.", "166525431", "165262431", "152666231", "155262431", "154444431", ".1443321.", "..11111.."},
            {"w.w.w", ".www.", "wwwww", ".www.", "w.w.w"},
            {".ccc.", "cw..c", "c...c", "c...c", ".ccc."},
            {"......ee.", "...eeeeEe", ".eeeeeEE.", "eeEEEE...", "E........"},
            {"ya", "aA"},
            medal(0), medal(1), medal(2),
            {".............", ".............", ".ooooooooooo.", "okkkkeeekkkKo", "okkkkeeekkkKo", "oKKKKEEEKKKKo", "ooooooooooooo", ".okkkeeekkKo.", ".okkkeeekkKo.", ".okwwkkkkkKo.", ".okwwkkkkkKo.", ".oKKKKKKKKKo.", ".ooooooooooo."},
            {"..ooooo..", ".oeeeeEo.", ".oeoooEo.", ".oeo.oEo.", "ooooooooo", "oyyyyyyYo", "oyyoooYYo", "oyyoooYYo", "oyyyoYYYo", "oYYYYYYGo", "ooooooooo"},
            {"..VVVVV..", ".VVVVVVV.", "VVVVVVVwV", "VVVVVVwwV", "VwVVVwwVV", "VwwVwwVVV", "VVwwwVVVV", ".VVwVVVV.", "..VVVVV.."},
            {"ooooooooooo", "okkkkkkkkKo", "oKKKKKKKKKo", ".oyyryyyYo.", ".oyrrryyYo.", "..oyryyYo..", "..oyyyrYo..", "...oyrro...", "...oyyYo...", "....oYo....", ".....o....."},
            {"....oo.....", "....oNo....", "..ooNNNoo..", ".oNnNnNnNo.", "oNnNnNnNnNo", "ooooooooooo", ".okknnnnKo.", ".oknnnnKKo.", "..onnnnKo..", "...onnKo...", "....ooo...."},
            {"...ooooo...", "..orrrrRo..", ".owwrrrrRo.", "owwwrrwwrRo", "orwrrrwwrRo", "orrrrrrrrRo", "ooooooooooo", "..owwwwwo..", "..owowowo..", "..owwwweo..", "...ooooo..."},
            {".....o.....", "....oro....", "...orrRo...", "...owweo...", "..owbbweo..", "..owBbweo..", "..owwwweo..", ".orowweoRo.", "orrowweoRRo", "ooo.ooo.ooo", "....aya....", ".....a....."},
            {"oo.......oo", "oao.....oao", "oaaoooooaao", "oaaaaaaaaAo", "oaaoaaaoaAo", "oaaoaaaoaAo", "owaawpwaawo", "oaaawowaaAo", ".oaaaaaaAo.", "..ooooooo.."},
            {"....bSb....", ".S...b...S.", "..b..b..b..", "b..b.b.b..b", "S...bbb...S", "bbbbbwbbbbb", "S...bbb...S", "b..b.b.b..b", "..b..b..b..", ".S...b...S.", "....bSb...."},
            {"...ooooo...", "..oppppPo..", ".oppyppbpo.", "opbppppppPo", "oppoooopgPo", "opgo..oppPo", "oppooooypPo", "okppbppppKo", ".okkppkkKo.", "..oKKKKKo..", "...ooooo..."},
            {".....a.....", ".a...a...a.", "..a.ooo.a..", "...oyyyo...", "..oywyyYo..", "aaoyyyyYoaa", "..oyyyyYo..", "...oYYYo...", "..a.ooo.a..", ".a...a...a.", ".....a....."},
            {"........ooo", ".....oooqgo", "...ooqgqggo", "..oqggqgggo", ".oqggqgggQo", ".oggqggggQo", ".ogqggggQo.", ".oqggggQo..", ".onoQQoo...", "ono.oo.....", "oo........."},
            {"..ooooooooo..", ".oVvvvvvvvVo.", "oVvovvvvvrvVo", "ovooovvvyvgvo", "oVvovvvvvbvVo", "oVVvooooovVVo", "oVVo.....oVVo", ".oo.......oo."},
            {"........ooo", ".......oNNo", ".......oNo.", "......okoo.", ".....oko...", "..oooko....", ".okkkko....", "okkookko...", "okkookKo...", ".okkkKo....", "..oooo....."},
            {"....oooo...", "...oyyyyo..", "...oyoyyaao", "o..oyyyyooo", "oyoooyyYo..", "oyyyyyyyYo.", "oyyyoYYyYo.", ".oyyyooyYo.", "..oYYYYYo..", "...ooooo..."},
            {".pP", "ppp", "Pp."},
            {"..y..", ".yyy.", "yyyyy", ".yyy.", ".y.y."},
            {"pp.pp", "ppopp", ".pop.", "PP.PP"},
            {".p.p.", ".pop.", "..o..", ".P.P."},
            {".ww.", "wwyw", "wyww", ".ww."},
            {".aaa..a", "awaaaaa", "aaaaaAA", ".AAA..A"},
            {"......oo...", ".....oNo...", "..oooNoo...", ".orrrorrro.", "orwrrrrrrRo", "orwrrrrrrRo", "orrrrrrrrRo", "orrrrrrrRRo", ".orrrrrRRo.", "..orroRRo..", "...oo.oo..."},
            {"....oooo.....", "..ooaaaaoo.oo", ".oaaaaaaaooao", "oawoaaaaaaaAo", "oaaaaaaaaaAAo", ".oaaaaaAAooAo", "..ooAAAAoo.oo", "....oooo....."},
            {".oo.....oo.", "oppo...oppo", "opppoooPppo", "opppPoPpppo", ".opppopppo.", "..oooNooo..", ".oaPooPaao.", ".oaaPoPaao.", "..oao.oao..", "...o...o..."},
            {"..ooooooooo", ".oBBBBBBBBo", "oBbBBBBBBBo", "oBbByyyyBBo", "oBbBBBBBBBo", "oBbByyyBBBo", "oBbBBBBBBBo", "oBbBBBBBBBo", "oBooooooooo", "oBwwwwwwweo", "ooooooooooo"},
            {"....oooo...", ".oooeeEoooo", "oDDDooooDrD", "oDDobbBoDDo", "oeobcbbBoeo", "oeobbbbBoeo", "oeobbbBSoeo", "oDDoBBSoDDo", "oDDDooooDDo", "ooooooooooo"},
            {"...ooooo...", "..owwwwwo..", ".owwoowwwo.", "owwoooowwwo", "owwwoowwooo", "ooowwwwwooo", "ooowwwwwweo", "owwwwoowweo", ".owwoooowo.", "..owwooeo..", "...ooooo..."},
            {"....ooo....", "...oBbBo...", "...oBoBo...", "....oBo....", "..oooBooo..", "..oBBBBBo..", "ooooobBoooo", "oBo.oBo.oBo", "oBBooBooBBo", ".oBBBBBBBo.", "..ooBBBoo..", "....ooo...."},
            {"....ooooo....", "...ovvvvVo...", "..ovvVVvvVo.o", ".oovvvvvvVooy", "oyovVVvvvVyyo", "oyyyvvvyyyyoo", ".ooyyyyyVVo..", "...ovvvVVo...", "....ooooo...."},
            {"..ooo......", ".oyyyo.....", "oyyoyyoooo.", "oyo.oyyyyyo", "oyyoyyoYoYo", ".oYYYoooooo", "..ooo......"},
            {".....o.....", "...ooroo...", ".oorrwrroo.", "orrwwrwwrRo", "orrwwrwwrRo", "ooooooooooo", ".....N.....", ".....N.....", ".....N.N...", ".....NNN..."},
            {"....oooo.....", "...oQgQgo....", "..ogQgQgQo.oo", ".oQgQgQgQoggo", "ogQgQgQgQogoo", "ooooooooooggg", ".oggoooogggo.", ".ogo...ogo...", ".oo.....oo..."},
            {"....ooo....", "...ogqgo...", "...ogqgooo.", ".ooogqgogo.", "ogoogqgogo.", "ogoogqgggo.", "ogggqqgoo..", ".ooogqgo...", "..oooooooo.", "..oKkkkkKo.", "...oKkkKo..", "...oooooo.."},
    };

    static void round(Canvas canvas, RectF shape, float radius, float px, Paint paint) {
        float left = Math.round(shape.left), top = Math.round(shape.top), right = Math.round(shape.right), bottom = Math.round(shape.bottom);
        int steps = Math.round(Math.min(radius, Math.min(right - left, bottom - top) / 2f) / px);
        if (steps < 1) {
            canvas.drawRect(left, top, right, bottom, paint);
            return;
        }
        int from = 0;
        int inset = cornerInset(steps, 0);
        for (int i = 1; i <= steps; i++) {
            int next = i == steps ? -1 : cornerInset(steps, i);
            if (next == inset) continue;
            canvas.drawRect(left + inset * px, top + from * px, right - inset * px, top + i * px, paint);
            canvas.drawRect(left + inset * px, bottom - i * px, right - inset * px, bottom - from * px, paint);
            from = i;
            inset = next;
        }
        canvas.drawRect(left, top + steps * px, right, bottom - steps * px, paint);
    }

    private static int cornerInset(int steps, int row) {
        float y = steps - row - 0.5f;
        return Math.round(steps - (float) Math.sqrt(Math.max(0f, steps * steps - y * y)));
    }

    static final int SHINE_FRAMES = 9;
    private static final Bitmap[] CACHE = new Bitmap[NAMES.length];
    private static final Bitmap[][] SHINE = new Bitmap[NAMES.length][];
    private static final Bitmap[] SHADOW = new Bitmap[NAMES.length];

    private Pixels() {
    }

    private static String[] medal(int place) {
        String[] art = new String[MEDAL.length];
        String tones = MEDAL_TONES[place];
        int digitRow = 0;
        for (int y = 0; y < MEDAL.length; y++) {
            StringBuilder row = new StringBuilder();
            int digitCol = 0;
            boolean digits = false;
            for (int x = 0; x < MEDAL[y].length(); x++) {
                char c = MEDAL[y].charAt(x);
                if (c == 'D') {
                    digits = true;
                    c = DIGITS[place][digitRow].charAt(digitCol++) == 'X' ? '5' : '1';
                }
                int at = "12345rR".indexOf(c);
                row.append(at < 0 ? c : tones.charAt(at));
            }
            if (digits) digitRow++;
            art[y] = row.toString();
        }
        return art;
    }

    static int index(String name) {
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i;
        return -1;
    }

    static Bitmap get(int index) {
        if (index < 0 || index >= ART.length) return null;
        if (CACHE[index] != null && !CACHE[index].isRecycled()) return CACHE[index];
        CACHE[index] = paint(ART[index]);
        return CACHE[index];
    }

    static Bitmap paint(String[] art) {
        int height = art.length;
        int width = art[0].length();
        int[] colors = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                char c = art[y].charAt(x);
                int at = PALETTE.indexOf(c);
                colors[y * width + x] = at >= 0 ? COLORS[at] : c == '*' ? 0x38A8E8FF : 0;
            }
        }
        return make(colors, width, height);
    }

    static Bitmap make(int[] colors, int width, int height) {
        try {
            return Bitmap.createBitmap(colors, width, height, Bitmap.Config.ARGB_8888);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int lighten(int color, float amount) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        r += Math.round((255 - r) * amount);
        g += Math.round((255 - g) * amount);
        b += Math.round((255 - b) * amount);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    static Bitmap shine(int index, int frame) {
        if (index < 0 || index >= ART.length) return null;
        if (frame < 0 || frame >= SHINE_FRAMES) return get(index);
        if (SHINE[index] == null) SHINE[index] = new Bitmap[SHINE_FRAMES];
        Bitmap cached = SHINE[index][frame];
        if (cached != null && !cached.isRecycled()) return cached;
        String[] art = ART[index];
        int height = art.length;
        int width = art[0].length();
        float center = -2f + (width + height + 2f) * frame / (SHINE_FRAMES - 1f);
        int outline = PALETTE.indexOf('o');
        int rim = PALETTE.indexOf('1');
        int[] colors = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int at = PALETTE.indexOf(art[y].charAt(x));
                if (at < 0) continue;
                int color = COLORS[at];
                if (at != outline && at != rim) {
                    float d = x + y - center;
                    if (d >= -1f && d <= 1f) color = lighten(color, 0.75f);
                    else if (d >= -3.5f && d <= -2.5f) color = lighten(color, 0.45f);
                    else if (d > 1f && d <= 2f) color = lighten(color, 0.25f);
                }
                colors[y * width + x] = color;
            }
        }
        SHINE[index][frame] = make(colors, width, height);
        return SHINE[index][frame];
    }

    static final int SPIN_FRAMES = 8;
    private static final int[] SPIN_WIDE = {14, 12, 8, 4, 2, 4, 8, 12};
    private static final Bitmap[] SPIN = new Bitmap[SPIN_FRAMES];

    static Bitmap spin(int frame) {
        frame = (frame % SPIN_FRAMES + SPIN_FRAMES) % SPIN_FRAMES;
        if (frame == 0) return get(0);
        if (SPIN[frame] != null && !SPIN[frame].isRecycled()) return SPIN[frame];
        String[] art = ART[0];
        int size = art.length;
        int wide = SPIN_WIDE[frame];
        int[] colors = new int[size * size];
        int left = (size - wide) / 2;
        int edge = wide >= 12 ? 1 : 2;
        boolean back = frame > 4;
        for (int y = 0; y < size; y++) {
            int first = -1, last = -1;
            for (int x = 0; x < wide; x++) {
                int from = Math.min(size - 1, (int) ((x + 0.5f) * size / wide));
                int at = PALETTE.indexOf(art[y].charAt(from));
                if (at < 0) continue;
                if (first < 0) first = x;
                last = x;
                colors[y * size + left + x] = COLORS[at];
            }
            if (first < 0) continue;
            int rim = COLORS[PALETTE.indexOf('1')];
            boolean cap = y == 0 || y == size - 1;
            for (int k = 0; k <= edge; k++) {
                int x = back ? left + first - k : left + last + k;
                if (x >= 0 && x < size) colors[y * size + x] = k == edge || cap ? rim : COLORS[PALETTE.indexOf('2')];
            }
            colors[y * size + (back ? left + last : left + first)] = rim;
        }
        SPIN[frame] = make(colors, size, size);
        return SPIN[frame];
    }

    static Bitmap shadow(int index) {
        if (index < 0 || index >= ART.length) return null;
        if (SHADOW[index] != null && !SHADOW[index].isRecycled()) return SHADOW[index];
        String[] art = ART[index];
        int height = art.length;
        int width = art[0].length();
        int[] colors = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (PALETTE.indexOf(art[y].charAt(x)) >= 0) colors[y * width + x] = 0x66301828;
            }
        }
        SHADOW[index] = make(colors, width, height);
        return SHADOW[index];
    }
}
