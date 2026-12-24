package com.flappybird.recreation;

import java.nio.ShortBuffer;
import java.util.Random;
import java.util.HashSet;
import android.opengl.GLUtils;
import javax.microedition.khronos.opengles.GL10;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import java.nio.FloatBuffer;
import android.content.Context;
import android.util.Log;
import android.os.HandlerThread;
import android.os.Handler;
import android.opengl.GLSurfaceView;
import android.opengl.EGL14;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLExt;
import android.opengl.EGLSurface;
import android.graphics.SurfaceTexture;
import android.view.TextureView;
import android.opengl.GLES20;
import android.Manifest;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioFormat;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Display;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

public class ReplayActivity extends AppCompatActivity implements Choreographer.FrameCallback {

    static final int COLOR_HIGH = 0xFF253049;
    static final int COLOR_ON = 0xFFE8ECF6;
    static final int COLOR_ON_VARIANT = 0xFFA4AEC4;
    static final int COLOR_PRIMARY = 0xFFFFD23F;
    static final int COLOR_ON_PRIMARY = 0xFF2B2100;
    static final int COLOR_SCRIM = 0xCC0D1321;
    static final float[] SPEEDS = {0.25f, 0.5f, 1f, 2f};
    static final int NORMAL_SPEED = 2;
    static final long CONTROLS_HIDE_MS = 3000L;
    static final int AUDIO_RATE = 48000;
    static final int AUDIO_BITRATE = 256000;
    static final int AUDIO_FRAMES = 1024;
    static final float[] QUALITY_BITS = {0.12f, 0.2f, 0.32f};
    static final String MOVIES_FOLDER = SettingsActivity.APP_NAME;
    static final int REQUEST_STORAGE = 41;
    static final double LIVE_SEEK_STEPS = 6000;

    private final Choreographer choreographer = Choreographer.getInstance();
    private SharedPreferences prefs;
    private Typeface pixelFont;
    private Typeface pixelBold;
    private float density;
    private FrameLayout root;
    private LinearLayout listContent;
    private View listScreen;
    private FrameLayout playerScreen;
    private FrameLayout stage, playerBox;
    private LinearLayout controls;
    private LinearLayout topBar;
    private TextView timeText;
    private ImageView playButton;
    private TextView speedButton;
    private ImageView soundButton;
    private Flap.Key saveButton;
    private Track timeline;
    private GameView player;
    private GameView.Film film;
    private File filmFile;
    private double filmLength;
    private boolean lengthKnown;
    private boolean filmLoaded;
    private boolean playing;
    private boolean soundOn = true;
    private int speedIndex = NORMAL_SPEED;
    private long lastFrameNanos;
    private double playClock;
    private float lastStep;
    private long controlsShownAt;
    private boolean controlsVisible = true;
    private boolean draggingTimeline;
    private boolean resumeAfterDrag;
    private double pendingSeek = -1.0;
    private boolean seekPosted;
    private boolean looping;
    private Insets bars = Insets.NONE;
    private Exporter exporter;
    private Popup exportDialog;
    private TextView exportText;
    private View exportBar;
    private int playerToken;
    private ScrollView listScroll;
    private Thumbs thumbs;
    private ImageView flash;
    private TextView bubble;
    private boolean leaving;
    private boolean animateRows;
    private int rowIndex;
    private long lastTapAt;
    private int lastTapZone;
    private int consumedKey = -1;
    private MorphView morph;
    private boolean morphGrown, barFull, revealing, playOnReveal;
    private float barTarget;
    private ValueAnimator barAnimator;
    private GameView pendingPlayer;
    private GameView.Film pendingFilm;
    private Map<String, Object> pendingValues;
    private int pendingToken;
    private Runnable pendingMeasure;
    private View playerBackdrop;
    private java.util.concurrent.ExecutorService loader;
    private long shownSecond = -1L;
    private long shownLength = -1L;
    static final long DOUBLE_TAP_MS = 300L;
    static final int THUMB_WIDTH_DP = 66, THUMB_HEIGHT_DP = 88;
    static final TimeInterpolator EMPHASIZED_DECELERATE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    static final TimeInterpolator EMPHASIZED_ACCELERATE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);
    static final TimeInterpolator STANDARD = new PathInterpolator(0.2f, 0f, 0f, 1f);

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(SettingsActivity.roomier(base));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        setTheme(R.style.Theme_Material3Expressive_Dark_NoActionBar);
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, MODE_PRIVATE);
        density = getResources().getDisplayMetrics().density;
        loadFonts();
        soundOn = flag(SettingsActivity.PREF_SOUND_ENABLED, true);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        root = new FrameLayout(this);
        root.setBackgroundColor(Flap.SAND);
        setContentView(root);
        hideSystemBars();
        root.post(this::requestHighestRefreshRate);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Popup.keyboard(root, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom, bars.bottom);
            applyInsets();
            return insets;
        });
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Popup popup = Popup.top(root);
                if (popup != null) popup.back();
                else if (playerScreen != null) closePlayer();
                else finish();
            }
        });
        showList();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }

    private void requestHighestRefreshRate() {
        SettingsActivity.preferSmoothDisplay(this);
    }

    private void loadFonts() {
        try {
            pixelFont = ResourcesCompat.getFont(this, R.font.flappy_font);
        } catch (RuntimeException e) {
            pixelFont = null;
        }
        try {
            pixelBold = ResourcesCompat.getFont(this, R.font.flappy_bold);
        } catch (RuntimeException e) {
            pixelBold = null;
        }
        if (pixelBold == null) pixelBold = pixelFont;
    }

    private boolean flag(String key, boolean fallback) {
        Object stored = prefs.getAll().get(key);
        return stored instanceof Boolean ? (Boolean) stored : fallback;
    }

    private boolean hapticsOn() {
        return flag(SettingsActivity.PREF_HAPTIC_FEEDBACK_ENABLED, SettingsActivity.DEFAULT_HAPTIC_FEEDBACK_ENABLED);
    }

    private void haptic(View view, int kind) {
        if (view != null && hapticsOn() && flag(SettingsActivity.PREF_HAPTIC_MENUS, SettingsActivity.DEFAULT_HAPTIC_MENUS)) view.performHapticFeedback(kind);
    }

    private int confirmHaptic() {
        return Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY;
    }

    private int rejectHaptic() {
        return Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.REJECT : HapticFeedbackConstants.LONG_PRESS;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private TextView text(String value, float size, int color, Typeface face) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        if (face != null) view.setTypeface(face);
        return view;
    }

    private static GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private ImageView roundButton(int icon, int fill, int iconColor, int size, String description) {
        ImageView button = new ImageView(this);
        button.setBackground(new Flap.Face(this, fill == COLOR_PRIMARY ? Flap.MAIN : Flap.PLAIN, 0));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setPadding(0, 0, 0, dp(3));
        button.setImageDrawable(new Icon(icon, dp(size * 0.5f), dp(2.5f), iconColor));
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private void setIcon(ImageView button, int icon, int color, int size, String description) {
        button.setImageDrawable(new Icon(icon, dp(size * 0.5f), dp(2.5f), color));
        button.setContentDescription(description);
    }

    private void announce(String message, String actionLabel, View.OnClickListener action) {
        ToastCard.show(root, message, actionLabel, action, bars.bottom);
    }

    private int side() {
        return Math.max(dp(14), (getResources().getDisplayMetrics().widthPixels - dp(700)) / 2);
    }

    private void applyInsets() {
        if (listScreen != null) listScreen.setPadding(bars.left, 0, bars.right, 0);
        if (listHead != null && listHead.getLayoutParams() != null) {
            banner.inset = bars.top;
            listHead.getLayoutParams().height = dp(62) + bars.top;
            listHead.requestLayout();
        }
        if (listContent != null) listContent.setPadding(side(), dp(8), side(), dp(28) + bars.bottom);
        if (topBar != null) topBar.setPadding(dp(14) + bars.left, dp(8) + bars.top, dp(16) + bars.right, dp(24));
        if (controls != null) controls.setPadding(dp(16) + bars.left, dp(24), dp(16) + bars.right, dp(12) + bars.bottom);
        if (stage != null) fitStage();
    }

    private FrameLayout header(String title, View.OnClickListener back) {
        FrameLayout header = new FrameLayout(this);
        banner = new Flap.Banner(this, title);
        header.addView(banner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        Flap.Key backButton = new Flap.Key(this, null, "back", Flap.PLAIN);
        backButton.setContentDescription("Back");
        backButton.setOnClickListener(back);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.LEFT | Gravity.BOTTOM);
        params.leftMargin = dp(12);
        params.bottomMargin = dp(10);
        header.addView(backButton, params);
        return header;
    }

    private Flap.Banner banner;
    private FrameLayout listHead;

    private void pressable(final View view) {
        view.setOnTouchListener((v, event) -> {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(110).setInterpolator(STANDARD).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new OvershootInterpolator(2f)).start();
            }
            return false;
        });
    }

    private void pop(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.setScaleX(0.84f);
        view.setScaleY(0.84f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(new OvershootInterpolator(2.4f)).start();
    }

    private void showList() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        FrameLayout head = header("REPLAYS", v -> finish());
        screen.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(62)));
        listHead = head;
        listScroll = new ScrollView(this);
        listScroll.setClipToPadding(false);
        listContent = new LinearLayout(this);
        listContent.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(listContent);
        screen.addView(listScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        listScreen = screen;
        root.removeAllViews();
        root.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        applyInsets();
        fillList(true);
        screen.setAlpha(0f);
        screen.setTranslationY(dp(18));
        screen.animate().alpha(1f).translationY(0f).setDuration(340).setInterpolator(EMPHASIZED_DECELERATE).start();
    }

    @Override
    public void finish() {
        if (leaving || listScreen == null || playerScreen != null || root == null) {
            super.finish();
            return;
        }
        leaving = true;
        listScreen.animate().cancel();
        listScreen.animate().alpha(0f).translationY(dp(14)).setDuration(170).setInterpolator(EMPHASIZED_ACCELERATE).withEndAction(() -> {
            ReplayActivity.super.finish();
            overridePendingTransition(0, 0);
        }).start();
    }

    static List<File> recentFilms(File dir, int keep) {
        List<File> all = GameView.films(dir);
        return all.size() > keep ? new ArrayList<>(all.subList(0, keep)) : all;
    }

    static List<File> bestFilms(File dir) {
        List<File> all = GameView.films(dir, GameView.BEST_PREFIX);
        return all.size() > 1 ? new ArrayList<>(all.subList(0, 1)) : all;
    }

    private int keep() {
        Object stored = prefs.getAll().get(SettingsActivity.PREF_REPLAY_KEEP);
        return SettingsActivity.replayKeep(stored instanceof Integer ? (Integer) stored : SettingsActivity.DEFAULT_REPLAY_KEEP);
    }

    private boolean recording() {
        return flag(SettingsActivity.PREF_REPLAY_ENABLED, SettingsActivity.DEFAULT_REPLAY_ENABLED);
    }

    private boolean bestOnly() {
        Object stored = prefs.getAll().get(SettingsActivity.PREF_REPLAY_MODE);
        return (stored instanceof Integer ? (Integer) stored : SettingsActivity.DEFAULT_REPLAY_MODE) == SettingsActivity.REPLAY_MODE_BEST;
    }

    private File filmFolder() {
        return new File(getFilesDir(), GameView.FILM_DIR);
    }

    private void fillList(boolean animate) {
        listContent.removeAllViews();
        rowIndex = 0;
        animateRows = animate;
        File dir = filmFolder();
        List<File> recent = recentFilms(dir, keep());
        List<File> best = bestFilms(dir);
        boolean bestFirst = bestOnly();
        int shown = 0;
        if (bestFirst) {
            shown += addSection(recording() ? "Your best round" : "Best round", best);
            shown += addSection(recent.size() == 1 ? "Earlier round" : "Earlier rounds", recent);
        } else {
            shown += addSection(recent.size() == 1 ? "Latest round" : "Latest " + recent.size() + " rounds", recent);
            shown += addSection("Best round", best);
        }
        List<File> all = new ArrayList<>(recent);
        all.addAll(best);
        thumbs().forget(all);
        if (shown == 0) {
            String message;
            if (!recording()) message = "Replays are off\nTurn on Record rounds in Settings > Replays";
            else if (bestFirst) message = "No best round yet\nPlay a round and it shows up here";
            else message = "No replays yet\nPlay a round and it shows up here";
            TextView empty = text(message, 16, Flap.INK, pixelFont);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(dp(6), 1f);
            empty.setPadding(dp(16), dp(56), dp(16), dp(40));
            listContent.addView(empty, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            enter(empty);
            return;
        }
        String note;
        if (!recording()) note = "Recording is off, so new rounds won't be saved.";
        else if (bestFirst) note = "Only your best round is kept. Beat it and the new one takes its place.";
        else note = "Your newest rounds are kept automatically.";
        TextView hint = text(note + " Hold a replay to delete it.", 14, Flap.INK, pixelFont);
        hint.setPadding(dp(8), dp(16), dp(8), 0);
        listContent.addView(hint);
        enter(hint);
    }

    private void enter(View view) {
        int index = rowIndex++;
        if (!animateRows) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(14));
        view.animate().alpha(1f).translationY(0f).setStartDelay(60L + Math.min(8, index) * 35L).setDuration(320)
                .setInterpolator(EMPHASIZED_DECELERATE).start();
    }

    private int addSection(String title, List<File> files) {
        List<GameView.Film> loaded = new ArrayList<>();
        List<File> kept = new ArrayList<>();
        for (File file : files) {
            try {
                loaded.add(GameView.Film.readInfo(file));
                kept.add(file);
            } catch (IOException e) {
                file.delete();
            }
        }
        if (loaded.isEmpty()) return 0;
        TextView label = text(title.toUpperCase(Locale.US), 15, Flap.INK, pixelBold);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(dp(8));
        labelParams.topMargin = dp(listContent.getChildCount() == 0 ? 6 : 24);
        labelParams.bottomMargin = dp(10);
        listContent.addView(label, labelParams);
        enter(label);
        for (int i = 0; i < loaded.size(); i++) {
            View row = row(kept.get(i), loaded.get(i));
            row.setBackground(new Flap.Face(this, Flap.PLAIN, Flap.CARD));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = i == 0 ? 0 : dp(9);
            listContent.addView(row, params);
            enter(row);
        }
        return loaded.size();
    }

    static String modeName(GameView.Film film) {
        return film.classic() ? "Classic" : film.mode == SettingsActivity.FAIR_STANDARD ? "Standard" : "Custom settings";
    }

    static String describe(GameView.Film film) {
        return modeName(film) + "  ·  " + film.flaps + (film.flaps == 1 ? " flap" : " flaps");
    }

    private String when(long time) {
        Date date = new Date(time);
        String clock = DateFormat.getTimeFormat(this).format(date);
        if (DateUtils.isToday(time)) return "Today " + clock;
        if (DateUtils.isToday(time + DateUtils.DAY_IN_MILLIS)) return "Yesterday " + clock;
        return DateFormat.getMediumDateFormat(this).format(date) + ", " + clock;
    }

    static String clockText(double seconds) {
        long whole = Math.max(0L, (long) Math.floor(seconds));
        return String.format(Locale.US, "%d:%02d", whole / 60, whole % 60);
    }

    static int intPref(Map<String, Object> values, String key, int fallback) {
        Object value = values.get(key);
        return value instanceof Integer ? (Integer) value : fallback;
    }

    private View row(final File file, final GameView.Film loaded) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(100));
        row.setPadding(dp(12), dp(12), dp(14), dp(17));
        ThumbView thumb = new ThumbView(this, dp(3), clockText(loaded.seconds), pixelFont, density);
        thumb.setContentDescription("Snapshot of the round");
        row.addView(thumb, new LinearLayout.LayoutParams(dp(THUMB_WIDTH_DP), dp(THUMB_HEIGHT_DP)));
        thumbs().request(file, thumb);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(14), 0, dp(8), 0);
        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView score = text("SCORE " + loaded.score, 17, Flap.INK, pixelBold);
        score.setLetterSpacing(0.04f);
        score.setMaxLines(1);
        titleLine.addView(score);
        if (loaded.score > loaded.bestBefore) {
            TextView best = text("BEST", 11, Flap.GOLD_INK, pixelBold);
            best.setMaxLines(1);
            best.setBackground(new Flap.Sheet(this, 2, Flap.INK, Flap.GOLD));
            best.setPadding(dp(7), dp(4), dp(7), dp(4));
            LinearLayout.LayoutParams bestParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bestParams.setMarginStart(dp(8));
            titleLine.addView(best, bestParams);
        }
        info.addView(titleLine);
        TextView date = text(when(loaded.savedAt), 15, Flap.INK, pixelFont);
        date.setMaxLines(1);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dateParams.topMargin = dp(4);
        info.addView(date, dateParams);
        TextView summary = text(describe(loaded), 13, Flap.SOFT, pixelFont);
        summary.setMaxLines(1);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryParams.topMargin = dp(2);
        info.addView(summary, summaryParams);
        row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView watch = roundButton(Icon.PLAY, COLOR_PRIMARY, COLOR_ON_PRIMARY, 44, "Watch");
        watch.setFocusable(false);
        watch.setOnClickListener(v -> openPlayer(file, loaded));
        pressable(watch);
        row.addView(watch, new LinearLayout.LayoutParams(dp(44), dp(44)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setTag(file);
        row.setContentDescription("Score " + loaded.score + ", " + when(loaded.savedAt) + ", " + describe(loaded) + ", " + clockText(loaded.seconds) + " long");
        row.setOnClickListener(v -> openPlayer(file, loaded));
        row.setOnLongClickListener(v -> {
            askDelete(v, file, loaded);
            return true;
        });
        pressable(row);
        return row;
    }

    private void askDelete(final View row, final File file, final GameView.Film loaded) {
        new Popup(root, "Delete this replay?").text("Score " + loaded.score + ", " + when(loaded.savedAt) + ". This can't be undone.")
                .key("Cancel", Flap.PLAIN, null).key("Delete", Flap.BAD, () -> {
                    boolean gone = file.delete() || !file.exists();
                    thumbs().drop(file);
                    haptic(root, gone ? confirmHaptic() : rejectHaptic());
                    announce(gone ? "Replay deleted" : "The replay couldn't be deleted", null, null);
                    collapse(row, () -> {
                        if (listContent != null) fillList(false);
                    });
                }).show();
    }

    private void collapse(final View row, final Runnable after) {
        if (row == null || row.getParent() == null || row.getHeight() <= 0) {
            after.run();
            return;
        }
        final int height = row.getHeight();
        row.animate().alpha(0f).translationX(-dp(24)).setDuration(160).setInterpolator(EMPHASIZED_ACCELERATE).start();
        ValueAnimator shrink = ValueAnimator.ofFloat(1f, 0f);
        shrink.setDuration(240);
        shrink.setStartDelay(90);
        shrink.setInterpolator(STANDARD);
        shrink.addUpdateListener(animation -> {
            ViewGroup.LayoutParams params = row.getLayoutParams();
            params.height = Math.max(1, Math.round(height * (Float) animation.getAnimatedValue()));
            row.setLayoutParams(params);
        });
        shrink.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                after.run();
            }
        });
        shrink.start();
    }

    static void writePlaybackPrefs(SharedPreferences store, Map<String, Object> values) {
        SharedPreferences.Editor editor = store.edit().clear();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
            else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
            else if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
            else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
            else if (value != null) editor.putString(entry.getKey(), String.valueOf(value));
        }
        editor.commit();
    }

    static double deathTime(GameView.Film film) {
        return GameView.filmDeathTime(film);
    }

    static double estimateLength(GameView.Film film) {
        return deathTime(film) + 3.0;
    }

    private Thumbs thumbs() {
        if (thumbs == null) thumbs = new Thumbs(this);
        return thumbs;
    }

    static final class Thumbs {
        final ReplayActivity owner;
        final ExecutorService worker = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "ReplayThumbs");
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        });
        final Map<String, Bitmap> memory = new HashMap<>();

        Thumbs(ReplayActivity owner) {
            this.owner = owner;
        }

        Bitmap get(File file) {
            return memory.get(GameView.snapshotKey(file));
        }

        void request(final File file, final ThumbView view) {
            final String key = GameView.snapshotKey(file);
            Bitmap ready = memory.get(key);
            view.setTag(key);
            if (ready != null && !ready.isRecycled()) {
                view.show(ready, false);
                return;
            }
            worker.execute(() -> {
                final Bitmap made = GameView.snapshot(owner, file);
                owner.runOnUiThread(() -> {
                    if (made == null || owner.isDestroyed()) return;
                    memory.put(key, made);
                    if (key.equals(view.getTag())) view.show(made, true);
                });
            });
        }

        void forget(final List<File> films) {
            final android.content.Context context = owner;
            java.util.Set<String> keep = new java.util.HashSet<>();
            for (File film : films) keep.add(GameView.snapshotKey(film));
            memory.keySet().retainAll(keep);
            worker.execute(() -> GameView.forgetSnapshots(context, films));
        }

        void drop(File film) {
            memory.remove(GameView.snapshotKey(film));
        }

        void shutdown() {
            worker.shutdownNow();
        }
    }

    static final class ThumbView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final RectF pillBounds = new RectF();
        private final Matrix matrix = new Matrix();
        private final float radius;
        private final String duration;
        private final float density;
        private Bitmap bitmap;
        private float reveal = 1f;
        private ValueAnimator fade;

        ThumbView(android.content.Context context, float radius, String duration, Typeface face, float density) {
            super(context);
            this.radius = radius;
            this.duration = duration;
            this.density = density;
            fill.setColor(COLOR_HIGH);
            pill.setColor(0xB3000000);
            label.setColor(Color.WHITE);
            label.setTextSize(11f * density);
            if (face != null) label.setTypeface(face);
            label.setTextAlign(Paint.Align.CENTER);
        }

        void show(Bitmap shown, boolean animate) {
            bitmap = shown;
            image.setShader(new BitmapShader(shown, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            if (fade != null) fade.cancel();
            if (animate) {
                reveal = 0f;
                fade = ValueAnimator.ofFloat(0f, 1f);
                fade.setDuration(280);
                fade.setInterpolator(STANDARD);
                fade.addUpdateListener(animation -> {
                    reveal = (Float) animation.getAnimatedValue();
                    invalidate();
                });
                fade.start();
            } else {
                reveal = 1f;
            }
            invalidate();
        }

        boolean hasImage() {
            return bitmap != null;
        }

        Bitmap image() {
            return bitmap;
        }

        float radius() {
            return radius;
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (fade != null) fade.cancel();
            reveal = 1f;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            bounds.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(bounds, radius, radius, fill);
            if (bitmap != null && !bitmap.isRecycled() && bitmap.getWidth() > 0 && getWidth() > 0) {
                float scale = Math.max(getWidth() / (float) bitmap.getWidth(), getHeight() / (float) bitmap.getHeight());
                matrix.setScale(scale, scale);
                matrix.postTranslate((getWidth() - bitmap.getWidth() * scale) / 2f, (getHeight() - bitmap.getHeight() * scale) / 2f);
                image.getShader().setLocalMatrix(matrix);
                image.setAlpha(Math.round(255 * reveal));
                canvas.drawRoundRect(bounds, radius, radius, image);
            }
            float textWidth = label.measureText(duration);
            float padX = 6f * density, padY = 3f * density, inset = 5f * density;
            float pillHeight = label.getTextSize() + padY * 2f;
            pillBounds.set(getWidth() - inset - textWidth - padX * 2f, getHeight() - inset - pillHeight, getWidth() - inset, getHeight() - inset);
            canvas.drawRoundRect(pillBounds, pillHeight / 2f, pillHeight / 2f, pill);
            canvas.drawText(duration, pillBounds.centerX(), pillBounds.centerY() + label.getTextSize() * 0.36f, label);
        }
    }

    static final class MorphView extends View {
        private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint softImage = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();
        private final Matrix softMatrix = new Matrix();
        private final RectF from = new RectF(), to = new RectF(), now = new RectF(), bar = new RectF();
        private final float fromRadius, toRadius;
        private final Bitmap bitmap;
        private final Bitmap soft;
        private final float barHeight, barWidth;
        private float progress, blur, loaded, barAlpha;

        MorphView(android.content.Context context, Bitmap bitmap, RectF from, float fromRadius, RectF to, float toRadius) {
            this(context, bitmap, null, from, fromRadius, to, toRadius, 1f);
        }

        MorphView(android.content.Context context, Bitmap bitmap, Bitmap soft, RectF from, float fromRadius, RectF to, float toRadius, float density) {
            super(context);
            this.bitmap = bitmap;
            this.soft = soft;
            this.from.set(from);
            this.to.set(to);
            this.fromRadius = fromRadius;
            this.toRadius = toRadius;
            barHeight = 4f * density;
            barWidth = 168f * density;
            image.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            if (soft != null) softImage.setShader(new BitmapShader(soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            shade.setColor(Color.BLACK);
            track.setColor(Color.WHITE);
            fill.setColor(Color.WHITE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        static Bitmap soften(Bitmap source) {
            if (source == null || source.isRecycled() || source.getWidth() < 4 || source.getHeight() < 4) return null;
            try {
                int width = Math.max(12, Math.min(48, source.getWidth() / 7));
                int height = Math.max(12, Math.round(width * source.getHeight() / (float) source.getWidth()));
                Bitmap middle = Bitmap.createScaledBitmap(source, width * 3, height * 3, true);
                Bitmap small = Bitmap.createScaledBitmap(middle, width, height, true);
                if (middle != source && middle != small) middle.recycle();
                int[] pixels = new int[width * height];
                small.getPixels(pixels, 0, width, 0, 0, width, height);
                if (small != source) small.recycle();
                int[] spare = new int[pixels.length];
                for (int pass = 0; pass < 2; pass++) {
                    boxBlur(pixels, spare, width, height, 2, true);
                    boxBlur(spare, pixels, width, height, 2, false);
                }
                return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
            } catch (RuntimeException | OutOfMemoryError e) {
                return null;
            }
        }

        private static void boxBlur(int[] in, int[] out, int width, int height, int radius, boolean across) {
            int lines = across ? height : width;
            int length = across ? width : height;
            for (int line = 0; line < lines; line++) {
                for (int i = 0; i < length; i++) {
                    int r = 0, g = 0, b = 0, count = 0;
                    for (int k = -radius; k <= radius; k++) {
                        int at = Math.max(0, Math.min(length - 1, i + k));
                        int color = in[across ? line * width + at : at * width + line];
                        r += (color >> 16) & 0xFF;
                        g += (color >> 8) & 0xFF;
                        b += color & 0xFF;
                        count++;
                    }
                    out[across ? line * width + i : i * width + line] = 0xFF000000 | ((r / count) << 16) | ((g / count) << 8) | (b / count);
                }
            }
        }

        void setProgress(float value) {
            progress = value;
            invalidate();
        }

        void setBlur(float value) {
            blur = soft == null ? 0f : Math.max(0f, Math.min(1f, value));
            invalidate();
        }

        void setBar(float value) {
            loaded = Math.max(0f, Math.min(1f, value));
            invalidate();
        }

        void setBarAlpha(float value) {
            barAlpha = Math.max(0f, Math.min(1f, value));
            invalidate();
        }

        float bar() {
            return loaded;
        }

        float barAlpha() {
            return barAlpha;
        }

        float blur() {
            return blur;
        }

        float progress() {
            return progress;
        }

        RectF current() {
            return now;
        }

        private static float lerp(float a, float b, float t) {
            return a + (b - a) * t;
        }

        @Override
        public boolean hasOverlappingRendering() {
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float t = progress;
            now.set(lerp(from.left, to.left, t), lerp(from.top, to.top, t), lerp(from.right, to.right, t), lerp(from.bottom, to.bottom, t));
            if (now.width() <= 0f || now.height() <= 0f || bitmap.isRecycled()) return;
            float bw = bitmap.getWidth(), bh = bitmap.getHeight();
            float fromScale = Math.max(from.width() / bw, from.height() / bh);
            float toScale = Math.max(to.width() / bw, to.height() / bh);
            float scale = lerp(fromScale, toScale, t);
            float radius = lerp(fromRadius, toRadius, t);
            boolean softened = soft != null && !soft.isRecycled() && blur > 0f;
            if (!softened || blur < 1f) {
                matrix.setScale(scale, scale);
                matrix.postTranslate(now.centerX() - bw * scale / 2f, now.centerY() - bh * scale / 2f);
                image.getShader().setLocalMatrix(matrix);
                image.setAlpha(255);
                canvas.drawRoundRect(now, radius, radius, image);
            }
            if (softened) {
                float sw = soft.getWidth(), sh = soft.getHeight();
                float softScale = scale * bw / sw;
                softMatrix.setScale(softScale, scale * bh / sh);
                softMatrix.postTranslate(now.centerX() - bw * scale / 2f, now.centerY() - bh * scale / 2f);
                softImage.getShader().setLocalMatrix(softMatrix);
                softImage.setAlpha(Math.round(255f * blur));
                canvas.drawRoundRect(now, radius, radius, softImage);
                shade.setAlpha(Math.round(70f * blur));
                canvas.drawRoundRect(now, radius, radius, shade);
            }
            if (barAlpha > 0f) {
                float width = Math.min(barWidth, now.width() * 0.5f);
                float left = now.centerX() - width / 2f;
                float top = now.centerY() - barHeight / 2f;
                bar.set(left, top, left + width, top + barHeight);
                track.setAlpha(Math.round(70f * barAlpha));
                canvas.drawRoundRect(bar, barHeight / 2f, barHeight / 2f, track);
                bar.right = left + Math.max(barHeight, width * loaded);
                fill.setAlpha(Math.round(255f * barAlpha));
                canvas.drawRoundRect(bar, barHeight / 2f, barHeight / 2f, fill);
            }
        }
    }

    private RectF boundsIn(View view, View container) {
        int[] at = new int[2], base = new int[2];
        view.getLocationInWindow(at);
        container.getLocationInWindow(base);
        float left = at[0] - base[0], top = at[1] - base[1];
        return new RectF(left, top, left + view.getWidth() * view.getScaleX(), top + view.getHeight() * view.getScaleY());
    }

    private RectF stageRect(GameView.Film shown) {
        float width = root.getWidth(), height = root.getHeight();
        if (width <= 0f || height <= 0f || shown.width <= 0 || shown.height <= 0) return new RectF(0, 0, width, height);
        float scale = Math.min(width / shown.width, height / shown.height);
        float w = shown.width * scale, h = shown.height * scale;
        return new RectF((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f);
    }

    private ThumbView thumbFor(File file) {
        if (listContent == null || file == null) return null;
        for (int i = 0; i < listContent.getChildCount(); i++) {
            View child = listContent.getChildAt(i);
            if (file.equals(child.getTag()) && child instanceof ViewGroup && ((ViewGroup) child).getChildCount() > 0
                    && ((ViewGroup) child).getChildAt(0) instanceof ThumbView) {
                return (ThumbView) ((ViewGroup) child).getChildAt(0);
            }
        }
        return null;
    }

    private void openPlayer(File file, GameView.Film info) {
        if (playerScreen != null || leaving) return;
        film = info;
        filmFile = file;
        filmLoaded = false;
        lengthKnown = false;
        filmLength = Math.max(1.0, info.seconds + GameView.FILM_LEAD_SEC + 3.0);
        playing = false;
        speedIndex = NORMAL_SPEED;
        pendingSeek = -1.0;
        final int token = ++playerToken;
        final Map<String, Object> values = GameView.filmPlaybackPrefs(info, true, hapticsOn());
        playerScreen = new FrameLayout(this);
        playerScreen.setClickable(true);
        playerBackdrop = new View(this);
        playerBackdrop.setBackgroundColor(Color.BLACK);
        playerScreen.addView(playerBackdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stage = new FrameLayout(this);
        stage.setClipChildren(true);
        playerScreen.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        stage.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            fitStage();
            if (!filmLoaded) startFilm();
        });
        stage.setOnTouchListener(this::stageTouch);
        flash = new ImageView(this);
        flash.setBackground(rounded(0x99000000, dp(40)));
        flash.setScaleType(ImageView.ScaleType.CENTER);
        flash.setAlpha(0f);
        flash.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        playerScreen.addView(flash, new FrameLayout.LayoutParams(dp(80), dp(80), Gravity.CENTER));
        bubble = text("", 15, COLOR_ON, pixelFont);
        bubble.setBackground(rounded(0x99000000, dp(20)));
        bubble.setPadding(dp(16), dp(8), dp(16), dp(8));
        bubble.setAlpha(0f);
        playerScreen.addView(bubble, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        morphGrown = false;
        barFull = false;
        revealing = false;
        playOnReveal = false;
        barTarget = 0f;
        dropPending();
        ThumbView source = thumbFor(file);
        Bitmap still = source != null && source.hasImage() ? source.image() : thumbs().get(file);
        if (still != null && root.getWidth() > 0 && source != null && source.getWidth() > 0) {
            morph = new MorphView(this, still, MorphView.soften(still), boundsIn(source, root), source.radius(), stageRect(info), 0f,
                    getResources().getDisplayMetrics().density);
            playerScreen.addView(morph, 2, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            morph = null;
        }
        buildControls();
        root.addView(playerScreen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        applyInsets();
        if (morph != null) {
            final MorphView growing = morph;
            playerBackdrop.setAlpha(0f);
            playerBackdrop.animate().alpha(1f).setDuration(300).setInterpolator(STANDARD).start();
            ValueAnimator grow = ValueAnimator.ofFloat(0f, 1f);
            grow.setDuration(420);
            grow.setInterpolator(EMPHASIZED_DECELERATE);
            grow.addUpdateListener(animation -> {
                float value = (Float) animation.getAnimatedValue();
                growing.setProgress(value);
                growing.setBlur(smooth((value - 0.08f) / 0.6f));
                if (!revealing) growing.setBarAlpha(smooth((value - 0.4f) / 0.35f));
            });
            grow.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    if (token != playerToken || morph != growing) return;
                    growing.setProgress(1f);
                    growing.setBlur(1f);
                    if (!revealing) growing.setBarAlpha(1f);
                    morphGrown = true;
                    attachPending();
                    revealPlayer();
                }
            });
            grow.start();
            loadingTo(0.12f);
            if (source != null) source.setVisibility(View.INVISIBLE);
        } else {
            playerScreen.setAlpha(0f);
            playerScreen.setScaleX(0.9f);
            playerScreen.setScaleY(0.9f);
            playerScreen.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(340).setInterpolator(EMPHASIZED_DECELERATE).start();
        }
        if (listScreen != null) {
            final View list = listScreen;
            final ThumbView hidden = source;
            list.animate().cancel();
            list.animate().alpha(0f).scaleX(0.96f).scaleY(0.96f).setDuration(260).setInterpolator(EMPHASIZED_ACCELERATE).withLayer()
                    .withEndAction(() -> {
                        if (playerScreen != null) list.setVisibility(View.INVISIBLE);
                        if (hidden != null) hidden.setVisibility(View.VISIBLE);
                    }).start();
        }
        final File source2 = file;
        loader().execute(() -> {
            GameView.Film full;
            GameView view;
            try {
                final double stored = GameView.storedLength(ReplayActivity.this, source2);
                full = info.complete ? info : GameView.Film.read(source2);
                runOnUiThread(() -> {
                    if (token != playerToken) return;
                    if (stored > 0.0 && !lengthKnown) setLength(stored);
                    loadingTo(0.45f);
                });
                view = new GameView(ReplayActivity.this, new MemoryPrefs(values), true);
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                runOnUiThread(() -> {
                    if (token != playerToken) return;
                    announce("This replay couldn't be opened", null, null);
                    closePlayer();
                });
                return;
            }
            final GameView.Film loaded = full;
            final GameView built = view;
            runOnUiThread(() -> attachPlayer(token, loaded, built, values));
        });
    }

    private java.util.concurrent.ExecutorService loader() {
        if (loader == null) {
            loader = Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "ReplayLoader");
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                return thread;
            });
        }
        return loader;
    }

    private void attachPlayer(int token, GameView.Film loaded, GameView built, Map<String, Object> values) {
        if (token != playerToken || stage == null || isDestroyed()) {
            built.filmRelease();
            return;
        }
        if (morph != null && !morphGrown) {
            dropPending();
            pendingPlayer = built;
            pendingFilm = loaded;
            pendingValues = values;
            pendingToken = token;
            loadingTo(0.7f);
            return;
        }
        loadingTo(0.8f);
        film = loaded;
        player = built;
        player.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        player.setFocusable(false);
        playerBox = new FrameLayout(this);
        playerBox.setAlpha(morph != null ? 0f : 1f);
        if (Build.VERSION.SDK_INT >= 23 && GameView.filmLit(this, values)) {
            final GameView shown = player;
            final FrameLayout box = playerBox;
            LightStage light = new LightStage(this, () -> {
                shown.setLight(null);
                box.removeAllViews();
                box.addView(shown);
            });
            playerBox.addView(light, new FrameLayout.LayoutParams(loaded.width, loaded.height));
            player.setLight(light.light());
        }
        playerBox.addView(player, new FrameLayout.LayoutParams(loaded.width, loaded.height));
        stage.addView(playerBox, new FrameLayout.LayoutParams(loaded.width, loaded.height));
        player.post(this::startFilm);
        if (!lengthKnown) {
            if (morph != null) pendingMeasure = () -> {
                if (!lengthKnown && film == loaded) measureLength(loaded, values);
            };
            else measureLength(loaded, values);
        }
    }

    private void attachPending() {
        GameView built = pendingPlayer;
        if (built == null) return;
        GameView.Film loaded = pendingFilm;
        Map<String, Object> values = pendingValues;
        int token = pendingToken;
        pendingPlayer = null;
        pendingFilm = null;
        pendingValues = null;
        attachPlayer(token, loaded, built, values);
    }

    private void dropPending() {
        if (pendingPlayer != null) pendingPlayer.filmRelease();
        pendingPlayer = null;
        pendingFilm = null;
        pendingValues = null;
    }

    private static float smooth(float value) {
        float t = Math.max(0f, Math.min(1f, value));
        return t * t * (3f - 2f * t);
    }

    private void loadingTo(float target) {
        final MorphView shown = morph;
        if (shown == null || revealing || target <= barTarget) return;
        barTarget = Math.min(1f, target);
        if (barAnimator != null) barAnimator.cancel();
        final boolean complete = barTarget >= 1f;
        ValueAnimator fill = ValueAnimator.ofFloat(shown.bar(), barTarget);
        fill.setDuration(complete ? 180 : 240);
        fill.setInterpolator(STANDARD);
        fill.addUpdateListener(animation -> shown.setBar((Float) animation.getAnimatedValue()));
        fill.addListener(new android.animation.AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(android.animation.Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (cancelled || morph != shown) return;
                if (complete) {
                    barFull = true;
                    revealPlayer();
                } else {
                    creepBar(shown);
                }
            }
        });
        barAnimator = fill;
        fill.start();
    }

    private void creepBar(MorphView shown) {
        float from = shown.bar();
        float to = Math.min(0.94f, from + (1f - from) * 0.45f);
        if (to <= from) return;
        ValueAnimator creep = ValueAnimator.ofFloat(from, to);
        creep.setDuration(1600);
        creep.setInterpolator(new DecelerateInterpolator());
        creep.addUpdateListener(animation -> {
            if (morph == shown && !barFull) shown.setBar((Float) animation.getAnimatedValue());
        });
        barAnimator = creep;
        creep.start();
    }

    private void revealPlayer() {
        if (player == null || !filmLoaded) return;
        final MorphView done = morph;
        if (done == null) {
            if (player.getAlpha() >= 1f) return;
            playerBox.animate().cancel();
            playerBox.animate().alpha(1f).setDuration(200).setInterpolator(STANDARD).start();
            return;
        }
        if (!morphGrown || !barFull || revealing) return;
        revealing = true;
        if (barAnimator != null) barAnimator.cancel();
        barAnimator = null;
        done.setBar(1f);
        if (playOnReveal) {
            playOnReveal = false;
            play();
        }
        playerBox.animate().cancel();
        playerBox.animate().alpha(1f).setDuration(160).setInterpolator(STANDARD).start();
        ValueAnimator clear = ValueAnimator.ofFloat(1f, 0f);
        clear.setDuration(320);
        clear.setInterpolator(STANDARD);
        clear.addUpdateListener(animation -> {
            float value = (Float) animation.getAnimatedValue();
            done.setBarAlpha(Math.max(0f, value * 2f - 1f));
            done.setAlpha(value);
        });
        clear.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (morph == done) {
                    if (done.getParent() instanceof ViewGroup) ((ViewGroup) done.getParent()).removeView(done);
                    morph = null;
                }
                Runnable measure = pendingMeasure;
                pendingMeasure = null;
                if (measure != null) measure.run();
            }
        });
        clear.start();
    }

    private void measureLength(final GameView.Film loaded, final Map<String, Object> values) {
        final int token = playerToken;
        final File file = filmFile;
        Thread thread = new Thread(() -> {
            double length;
            try {
                GameView probe = new GameView(ReplayActivity.this, new MemoryPrefs(values), false);
                probe.measure(View.MeasureSpec.makeMeasureSpec(loaded.width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(loaded.height, View.MeasureSpec.EXACTLY));
                probe.layout(0, 0, loaded.width, loaded.height);
                probe.filmLoad(loaded);
                length = probe.filmReady() ? probe.filmLength() : -1.0;
            } catch (RuntimeException | OutOfMemoryError e) {
                length = -1.0;
            }
            final double measured = length;
            if (measured > 0.0 && file != null) GameView.storeLength(ReplayActivity.this, file, measured);
            runOnUiThread(() -> {
                if (token != playerToken || measured <= 0.0) return;
                setLength(measured);
            });
        }, "ReplayLength");
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private void setLength(double length) {
        lengthKnown = true;
        filmLength = Math.max(0.1, length);
        if (timeline != null) {
            float value = Math.min(timeline.getValue(), (float) filmLength);
            timeline.setValue(value);
            timeline.setValueTo((float) filmLength);
        }
        updateTime();
    }

    private void startFilm() {
        if (filmLoaded || player == null || film == null) return;
        if (player.getWidth() != film.width || player.getHeight() != film.height) return;
        player.filmLoad(film);
        if (!player.filmReady()) return;
        filmLoaded = true;
        timeline.setValueTo((float) filmLength);
        timeline.setValue(0f);
        updateTime();
        if (morph == null) {
            play();
            revealPlayer();
        } else {
            playOnReveal = true;
            loadingTo(1f);
        }
    }

    private void fitStage() {
        if (stage == null || player == null || film == null) return;
        float width = stage.getWidth(), height = stage.getHeight();
        if (width <= 0 || height <= 0) return;
        float scale = Math.min(width / film.width, height / film.height);
        playerBox.setPivotX(0f);
        playerBox.setPivotY(0f);
        playerBox.setScaleX(scale);
        playerBox.setScaleY(scale);
        playerBox.setTranslationX((width - film.width * scale) / 2f);
        playerBox.setTranslationY((height - film.height * scale) / 2f);
    }

    private boolean stageTouch(View v, MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) return true;
        long now = SystemClock.uptimeMillis();
        float x = event.getX();
        float width = Math.max(1f, v.getWidth());
        int zone = x < width / 3f ? -1 : x > width * 2f / 3f ? 1 : 0;
        boolean doubleTap = now - lastTapAt < DOUBLE_TAP_MS && zone == lastTapZone;
        lastTapAt = doubleTap ? 0L : now;
        lastTapZone = zone;
        if (doubleTap) {
            if (zone == 0) togglePlay(true);
            else skip(zone * 5.0);
            return true;
        }
        if (controlsVisible && playing) hideControls();
        else showControls();
        return true;
    }

    private void buildControls() {
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {COLOR_SCRIM, 0x000D1321}));
        ImageView back = roundButton(Icon.BACK, COLOR_HIGH, Flap.INK, 44, "Back");
        back.setOnClickListener(v -> closePlayer());
        pressable(back);
        topBar.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView score = text("SCORE " + film.score, 20, COLOR_PRIMARY, pixelBold);
        score.setLetterSpacing(0.06f);
        titles.addView(score);
        TextView detail = text(when(film.savedAt) + "  ·  " + modeName(film), 13, COLOR_ON_VARIANT, pixelFont);
        detail.setMaxLines(1);
        titles.addView(detail);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMarginStart(dp(14));
        topBar.addView(titles, titleParams);
        playerScreen.addView(topBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {COLOR_SCRIM, 0x000D1321}));
        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        timeText = text("0:00 / 0:00", 14, COLOR_ON, pixelFont);
        timeText.setPadding(dp(4), 0, 0, 0);
        timeRow.addView(timeText);
        controls.addView(timeRow);
        timeline = new Track(this);
        timeline.setValueTo(1f);
        timeline.setValue(0f);
        timeline.setContentDescription("Replay position");
        timeline.watcher = new Track.Watcher() {
            @Override
            public void held(boolean down) {
                draggingTimeline = down;
                if (down) {
                    haptic(timeline, HapticFeedbackConstants.CLOCK_TICK);
                    resumeAfterDrag = playing;
                    if (playing) pause();
                } else {
                    requestSeek(timeline.getValue());
                    runSeek(true);
                    updateTime();
                    if (resumeAfterDrag && player != null && !player.filmEnded()) play();
                    resumeAfterDrag = false;
                }
                showControls();
            }

            @Override
            public void moved(float value) {
                if (!filmLoaded) return;
                requestSeek(value);
                showControls();
            }
        };
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        controls.addView(timeline, sliderParams);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        playButton = roundButton(Icon.PAUSE, COLOR_PRIMARY, COLOR_ON_PRIMARY, 52, "Pause");
        playButton.setOnClickListener(v -> {
            haptic(v, HapticFeedbackConstants.VIRTUAL_KEY);
            togglePlay(false);
        });
        pressable(playButton);
        row.addView(playButton, new LinearLayout.LayoutParams(dp(52), dp(52)));
        speedButton = text(speedLabel(), 15, Flap.INK, pixelFont);
        speedButton.setGravity(Gravity.CENTER);
        speedButton.setMinWidth(dp(64));
        speedButton.setPadding(dp(12), 0, dp(12), dp(3));
        speedButton.setBackground(new Flap.Face(this, Flap.PLAIN, 0));
        speedButton.setClickable(true);
        speedButton.setFocusable(true);
        speedButton.setContentDescription("Playback speed " + speedLabel());
        speedButton.setOnClickListener(v -> {
            haptic(v, HapticFeedbackConstants.CLOCK_TICK);
            changeSpeed(1, true);
        });
        LinearLayout.LayoutParams speedParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        speedParams.setMarginStart(dp(12));
        row.addView(speedButton, speedParams);
        soundButton = roundButton(soundOn ? Icon.SOUND_ON : Icon.SOUND_OFF, COLOR_HIGH, Flap.INK, 44, soundOn ? "Mute" : "Unmute");
        soundButton.setOnClickListener(v -> {
            haptic(v, HapticFeedbackConstants.CLOCK_TICK);
            toggleSound();
        });
        pressable(soundButton);
        LinearLayout.LayoutParams soundParams = new LinearLayout.LayoutParams(dp(44), dp(44));
        soundParams.setMarginStart(dp(8));
        row.addView(soundButton, soundParams);
        row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        saveButton = new Flap.Key(this, "Save video", null, Flap.MAIN);
        saveButton.setOnClickListener(v -> {
            haptic(v, HapticFeedbackConstants.VIRTUAL_KEY);
            askExport();
        });
        row.addView(saveButton, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(2);
        controls.addView(row, rowParams);
        playerScreen.addView(controls, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        controlsVisible = true;
        controlsShownAt = SystemClock.uptimeMillis();
        topBar.setTranslationY(-dp(16));
        controls.setTranslationY(dp(20));
        topBar.animate().translationY(0f).setStartDelay(80).setDuration(360).setInterpolator(EMPHASIZED_DECELERATE).start();
        controls.animate().translationY(0f).setStartDelay(80).setDuration(360).setInterpolator(EMPHASIZED_DECELERATE).start();
    }

    private String speedLabel() {
        float speed = SPEEDS[speedIndex];
        return (speed == (int) speed ? String.valueOf((int) speed) : String.valueOf(speed)) + "x";
    }

    private void changeSpeed(int direction, boolean wrap) {
        int next = speedIndex + direction;
        if (wrap) next = (next + SPEEDS.length) % SPEEDS.length;
        else next = Math.max(0, Math.min(SPEEDS.length - 1, next));
        if (next == speedIndex) return;
        speedIndex = next;
        speedButton.setText(speedLabel());
        speedButton.setContentDescription("Playback speed " + speedLabel());
        pop(speedButton);
        refreshFeel();
        if (!controlsVisible) showBubble(speedLabel(), 0);
        showControls();
    }

    private void toggleSound() {
        soundOn = !soundOn;
        setIcon(soundButton, soundOn ? Icon.SOUND_ON : Icon.SOUND_OFF, Flap.INK, 44, soundOn ? "Mute" : "Unmute");
        pop(soundButton);
        if (player != null) player.filmSetAudible(soundOn && playing);
        if (!controlsVisible) showFlash(soundOn ? Icon.SOUND_ON : Icon.SOUND_OFF);
        showControls();
    }

    private void togglePlay(boolean flashIt) {
        if (!filmLoaded) return;
        if (playing) pause();
        else play();
        pop(playButton);
        if (flashIt) showFlash(playing ? Icon.PLAY : Icon.PAUSE);
        showControls();
    }

    private void showFlash(int icon) {
        if (flash == null) return;
        flash.setImageDrawable(new Icon(icon, dp(36), dp(2.5f), COLOR_ON));
        flash.animate().cancel();
        flash.setAlpha(0f);
        flash.setScaleX(0.7f);
        flash.setScaleY(0.7f);
        flash.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(140).setInterpolator(EMPHASIZED_DECELERATE).withEndAction(() -> {
            if (flash != null) flash.animate().alpha(0f).scaleX(1.18f).scaleY(1.18f).setStartDelay(220).setDuration(260).setInterpolator(STANDARD).start();
        }).start();
    }

    private void showBubble(String message, int side) {
        if (bubble == null || playerScreen == null) return;
        bubble.setText(message);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) bubble.getLayoutParams();
        params.gravity = Gravity.CENTER_VERTICAL | (side < 0 ? Gravity.START : side > 0 ? Gravity.END : Gravity.CENTER_HORIZONTAL);
        params.setMarginStart(dp(32));
        params.setMarginEnd(dp(32));
        bubble.setLayoutParams(params);
        bubble.animate().cancel();
        bubble.setAlpha(0f);
        bubble.setTranslationX(side * dp(12));
        bubble.animate().alpha(1f).translationX(0f).setDuration(150).setInterpolator(EMPHASIZED_DECELERATE).withEndAction(() -> {
            if (bubble != null) bubble.animate().alpha(0f).setStartDelay(450).setDuration(220).setInterpolator(STANDARD).start();
        }).start();
    }

    private void skip(double seconds) {
        if (!filmLoaded || player == null) return;
        double target = Math.max(0.0, Math.min(filmLength, player.filmTime() + seconds));
        pendingSeek = target;
        runSeek(true);
        if (playing) {
            playClock = player.filmTime();
            lastStep = 0f;
        }
        showBubble((seconds < 0 ? "−" : "+") + (int) Math.abs(seconds) + " s", seconds < 0 ? -1 : 1);
    }

    private void stepFrame(int direction) {
        if (!filmLoaded || player == null) return;
        if (playing) pause();
        if (direction > 0) player.filmStep();
        else player.filmSeek(Math.max(0.0, player.filmTime() - 1.0 / 60.0));
        player.invalidate();
        updateTime();
        showControls();
    }

    private void jumpTo(double fraction) {
        if (!filmLoaded || player == null) return;
        pendingSeek = Math.max(0.0, Math.min(filmLength, filmLength * fraction));
        runSeek(true);
        if (playing) {
            playClock = player.filmTime();
            lastStep = 0f;
        }
        showControls();
    }

    private void showControls() {
        controlsShownAt = SystemClock.uptimeMillis();
        if (controlsVisible || controls == null) return;
        controlsVisible = true;
        controls.animate().cancel();
        topBar.animate().cancel();
        controls.setVisibility(View.VISIBLE);
        topBar.setVisibility(View.VISIBLE);
        controls.animate().alpha(1f).translationY(0f).setStartDelay(0).setDuration(240).setInterpolator(EMPHASIZED_DECELERATE).start();
        topBar.animate().alpha(1f).translationY(0f).setStartDelay(0).setDuration(240).setInterpolator(EMPHASIZED_DECELERATE).start();
    }

    private void hideControls() {
        if (!controlsVisible || controls == null || draggingTimeline) return;
        View focused = getCurrentFocus();
        if (focused != null && (isInside(focused, controls) || isInside(focused, topBar))) return;
        controlsVisible = false;
        controls.animate().alpha(0f).translationY(dp(16)).setStartDelay(0).setDuration(200).setInterpolator(EMPHASIZED_ACCELERATE).withEndAction(() -> {
            if (!controlsVisible && controls != null) controls.setVisibility(View.INVISIBLE);
        }).start();
        topBar.animate().alpha(0f).translationY(-dp(12)).setStartDelay(0).setDuration(200).setInterpolator(EMPHASIZED_ACCELERATE).withEndAction(() -> {
            if (!controlsVisible && topBar != null) topBar.setVisibility(View.INVISIBLE);
        }).start();
    }

    private static boolean isInside(View view, View parent) {
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
            if (at == parent) return true;
        }
        return false;
    }

    private void refreshFeel() {
        if (player != null) player.filmSetFeel(playing && speedIndex == NORMAL_SPEED && hapticsOn());
    }

    private void play() {
        if (!filmLoaded || player == null) return;
        if (player.filmEnded() || player.filmTime() >= filmLength - 0.001) player.filmSeek(0.0);
        playClock = player.filmTime();
        lastStep = 0f;
        playing = true;
        setIcon(playButton, Icon.PAUSE, COLOR_ON_PRIMARY, 52, "Pause");
        player.filmSetAudible(soundOn);
        refreshFeel();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        lastFrameNanos = 0L;
        loop(true);
    }

    private void pause() {
        playing = false;
        if (playButton != null) setIcon(playButton, Icon.PLAY, COLOR_ON_PRIMARY, 52, "Play");
        if (player != null) {
            player.filmSetAudible(false);
            player.filmSetFeel(false);
        }
        if (exporter == null) getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        loop(false);
    }

    private void loop(boolean on) {
        if (on == looping) return;
        looping = on;
        if (on) choreographer.postFrameCallback(this);
        else choreographer.removeFrameCallback(this);
    }

    private void requestSeek(double target) {
        pendingSeek = Math.max(0.0, Math.min(filmLength, target));
        if (seekPosted || player == null) return;
        seekPosted = true;
        player.post(() -> {
            seekPosted = false;
            runSeek(false);
        });
    }

    private void runSeek(boolean force) {
        if (player == null || pendingSeek < 0.0) return;
        double target = pendingSeek;
        double now = player.filmTime();
        if (!force && target < now) {
            double perSecond = film.events.length / Math.max(0.1, filmLength);
            if (target * perSecond > LIVE_SEEK_STEPS) {
                updateTime(target);
                return;
            }
        }
        pendingSeek = -1.0;
        player.filmSeek(target);
        player.invalidate();
        updateTime();
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!looping) return;
        choreographer.postFrameCallback(this);
        if (player == null || !filmLoaded) return;
        double elapsed = lastFrameNanos == 0L ? 0.0 : Math.min(0.1, (frameTimeNanos - lastFrameNanos) / 1e9);
        lastFrameNanos = frameTimeNanos;
        if (playing) {
            playClock += elapsed * SPEEDS[speedIndex];
            boolean ended = false;
            while (player.filmTime() + lastStep * 0.5 < playClock) {
                float step = player.filmStep();
                if (step <= 0f) {
                    ended = true;
                    break;
                }
                lastStep = step;
            }
            if (playClock - player.filmTime() > 0.25) playClock = player.filmTime();
            player.invalidate();
            if (ended) {
                if (!lengthKnown) setLength(player.filmTime());
                pause();
                showControls();
            }
        }
        updateTime();
        if (playing && controlsVisible && SystemClock.uptimeMillis() - controlsShownAt > CONTROLS_HIDE_MS) hideControls();
    }

    private void updateTime() {
        if (player == null) return;
        updateTime(player.filmTime());
    }

    private void updateTime(double at) {
        if (timeText == null) return;
        double now = Math.max(0.0, Math.min(filmLength, at));
        long second = (long) Math.floor(now), total = (long) Math.floor(filmLength);
        if (second != shownSecond || total != shownLength) {
            shownSecond = second;
            shownLength = total;
            timeText.setText(clockText(now) + " / " + clockText(filmLength));
        }
        if (!draggingTimeline && filmLoaded) {
            float value = (float) Math.min(timeline.getValueTo(), now);
            if (Math.abs(timeline.getValue() - value) > 0.0005f) timeline.setValue(value);
        }
    }

    private Bitmap captureFrame() {
        if (player == null || film == null || !filmLoaded) return null;
        try {
            int width = GameView.SNAPSHOT_WIDTH, height = Math.max(1, Math.round(width * film.height / (float) film.width));
            Bitmap frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            frame.setDensity(Bitmap.DENSITY_NONE);
            Canvas canvas = new Canvas(frame);
            canvas.setDensity(Bitmap.DENSITY_NONE);
            canvas.setDrawFilter(new PaintFlagsDrawFilter(0, Paint.FILTER_BITMAP_FLAG));
            canvas.drawColor(Color.BLACK);
            canvas.scale(width / (float) film.width, height / (float) film.height);
            View under = playerBox == null || playerBox.getChildCount() < 2 ? null : playerBox.getChildAt(0);
            Bitmap world = under instanceof TextureView ? ((TextureView) under).getBitmap(film.width, film.height) : null;
            if (world != null) canvas.drawBitmap(world, 0f, 0f, null);
            player.filmDraw(canvas);
            return frame;
        } catch (RuntimeException | OutOfMemoryError e) {
            return null;
        }
    }

    private void closePlayer() {
        if (playerScreen == null) return;
        pause();
        if (exporter != null) exporter.cancel();
        if (player != null) player.filmSetAudible(false);
        playerToken++;
        dropPending();
        pendingMeasure = null;
        playOnReveal = false;
        if (barAnimator != null) barAnimator.cancel();
        barAnimator = null;
        final View closing = playerScreen;
        final GameView.Film shown = film;
        final File shownFile = filmFile;
        Bitmap still = captureFrame();
        if (still == null && shownFile != null) still = thumbs().get(shownFile);
        final ThumbView target = thumbFor(shownFile);
        MorphView shrink = null;
        if (still != null && target != null && listScreen != null && shown != null && root.getWidth() > 0) {
            RectF from = morph != null ? new RectF(morph.current()) : stageRect(shown);
            if (from.width() <= 0f) from = stageRect(shown);
            if (morph != null && morph.getParent() instanceof ViewGroup) ((ViewGroup) morph.getParent()).removeView(morph);
            listScreen.setVisibility(View.VISIBLE);
            listScreen.setScaleX(1f);
            listScreen.setScaleY(1f);
            RectF to = boundsIn(target, root);
            shrink = new MorphView(this, still, from, 0f, to, target.radius());
        }
        player = null;
        film = null;
        filmLoaded = false;
        stage = null;
        controls = null;
        topBar = null;
        timeline = null;
        timeText = null;
        flash = null;
        bubble = null;
        morph = null;
        playerBackdrop = null;
        playerScreen = null;
        shownSecond = -1L;
        closing.setEnabled(false);
        if (listScreen == null) {
            if (closing.getParent() instanceof ViewGroup) ((ViewGroup) closing.getParent()).removeView(closing);
            showList();
            return;
        }
        listScreen.setVisibility(View.VISIBLE);
        listScreen.animate().cancel();
        if (shrink != null) {
            final MorphView flying = shrink;
            root.addView(flying, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            target.setVisibility(View.INVISIBLE);
            closing.animate().cancel();
            closing.animate().alpha(0f).setDuration(200).setInterpolator(STANDARD).withEndAction(() -> {
                if (closing.getParent() instanceof ViewGroup) ((ViewGroup) closing.getParent()).removeView(closing);
            }).start();
            listScreen.setAlpha(0f);
            listScreen.animate().alpha(1f).setStartDelay(60).setDuration(300).setInterpolator(STANDARD).withLayer().start();
            ValueAnimator back = ValueAnimator.ofFloat(0f, 1f);
            back.setDuration(380);
            back.setInterpolator(EMPHASIZED_DECELERATE);
            back.addUpdateListener(animation -> flying.setProgress((Float) animation.getAnimatedValue()));
            back.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    target.setVisibility(View.VISIBLE);
                    if (flying.getParent() instanceof ViewGroup) ((ViewGroup) flying.getParent()).removeView(flying);
                }
            });
            back.start();
        } else {
            closing.animate().cancel();
            closing.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).setDuration(220).setInterpolator(EMPHASIZED_ACCELERATE).withEndAction(() -> {
                if (closing.getParent() instanceof ViewGroup) ((ViewGroup) closing.getParent()).removeView(closing);
            }).start();
            listScreen.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320).setStartDelay(40).setInterpolator(EMPHASIZED_DECELERATE).withLayer().start();
        }
        applyInsets();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Popup popup = root == null ? null : Popup.top(root);
        boolean shut = popup != null && (event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE || event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_B);
        if (shut && event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            consumedKey = event.getKeyCode();
            popup.back();
            return true;
        }
        if (popup == null && event.getAction() == KeyEvent.ACTION_DOWN && handleKey(event)) return true;
        if (event.getAction() == KeyEvent.ACTION_UP && consumedKey == event.getKeyCode()) {
            consumedKey = -1;
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private boolean handleKey(KeyEvent event) {
        int code = event.getKeyCode();
        boolean repeat = event.getRepeatCount() > 0;
        boolean handled = playerScreen != null ? playerKey(code, event, repeat) : listKey(code, event, repeat);
        if (handled) consumedKey = code;
        return handled;
    }

    private boolean playerKey(int code, KeyEvent event, boolean repeat) {
        switch (code) {
            case KeyEvent.KEYCODE_SPACE:
            case KeyEvent.KEYCODE_K:
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
            case KeyEvent.KEYCODE_BUTTON_A:
                if (!repeat) togglePlay(true);
                return true;
            case KeyEvent.KEYCODE_MEDIA_PLAY:
                if (!playing && !repeat) togglePlay(true);
                return true;
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                if (playing && !repeat) togglePlay(true);
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                if (event.isShiftPressed()) stepFrame(-1);
                else skip(-5.0);
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                if (event.isShiftPressed()) stepFrame(1);
                else skip(5.0);
                return true;
            case KeyEvent.KEYCODE_J:
                skip(-10.0);
                return true;
            case KeyEvent.KEYCODE_L:
                skip(10.0);
                return true;
            case KeyEvent.KEYCODE_COMMA:
                if (event.isShiftPressed()) changeSpeed(-1, false);
                else stepFrame(-1);
                return true;
            case KeyEvent.KEYCODE_PERIOD:
                if (event.isShiftPressed()) changeSpeed(1, false);
                else stepFrame(1);
                return true;
            case KeyEvent.KEYCODE_LEFT_BRACKET:
            case KeyEvent.KEYCODE_MINUS:
                changeSpeed(-1, false);
                return true;
            case KeyEvent.KEYCODE_RIGHT_BRACKET:
            case KeyEvent.KEYCODE_EQUALS:
                changeSpeed(1, false);
                return true;
            case KeyEvent.KEYCODE_M:
            case KeyEvent.KEYCODE_VOLUME_MUTE:
                if (!repeat) {
                    haptic(soundButton, HapticFeedbackConstants.CLOCK_TICK);
                    toggleSound();
                }
                return true;
            case KeyEvent.KEYCODE_MOVE_HOME:
            case KeyEvent.KEYCODE_0:
            case KeyEvent.KEYCODE_NUMPAD_0:
                jumpTo(0.0);
                return true;
            case KeyEvent.KEYCODE_MOVE_END:
                jumpTo(1.0);
                return true;
            case KeyEvent.KEYCODE_S:
                if (!repeat && (event.isCtrlPressed() || !event.isShiftPressed())) askExport();
                return true;
            case KeyEvent.KEYCODE_ESCAPE:
            case KeyEvent.KEYCODE_BUTTON_B:
                if (!repeat) closePlayer();
                return true;
            case KeyEvent.KEYCODE_TAB:
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
                showControls();
                return false;
            default:
                if (code >= KeyEvent.KEYCODE_1 && code <= KeyEvent.KEYCODE_9) {
                    jumpTo((code - KeyEvent.KEYCODE_0) / 10.0);
                    return true;
                }
                if (code >= KeyEvent.KEYCODE_NUMPAD_0 + 1 && code <= KeyEvent.KEYCODE_NUMPAD_0 + 9) {
                    jumpTo((code - KeyEvent.KEYCODE_NUMPAD_0) / 10.0);
                    return true;
                }
                return false;
        }
    }

    private boolean listKey(int code, KeyEvent event, boolean repeat) {
        if (code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_BUTTON_B) {
            if (!repeat) finish();
            return true;
        }
        View focused = getCurrentFocus();
        if ((code == KeyEvent.KEYCODE_DEL || code == KeyEvent.KEYCODE_FORWARD_DEL) && focused != null && focused.getTag() instanceof File) {
            if (!repeat) focused.performLongClick();
            return true;
        }
        if ((code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_TAB) && (focused == null || !isInside(focused, listContent))) {
            View first = firstRow();
            if (first != null) {
                first.requestFocus();
                return true;
            }
        }
        if ((code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A)
                && focused != null && focused.getTag() instanceof File) {
            if (!repeat) focused.performClick();
            return true;
        }
        return false;
    }

    private View firstRow() {
        if (listContent == null) return null;
        for (int i = 0; i < listContent.getChildCount(); i++) {
            View child = listContent.getChildAt(i);
            if (child.getTag() instanceof File) return child;
        }
        return null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        SettingsActivity.Leaderboard.shown(this, true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        SettingsActivity.Leaderboard.shown(this, false);
        if (playing) pause();
        showControls();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        loop(false);
        playerToken++;
        if (exporter != null) exporter.cancel();
        if (thumbs != null) thumbs.shutdown();
        if (loader != null) loader.shutdownNow();
        dropPending();
    }

    static final class Track extends View {
        interface Watcher {
            void held(boolean down);

            void moved(float value);
        }

        private final Paint paint = new Paint();
        private final int px;
        private final float dense;
        private float value, most = 1f, grown;
        private boolean held;
        private long lastDraw;
        Watcher watcher;

        Track(android.content.Context context) {
            super(context);
            px = Flap.px(context);
            dense = Flap.dense(context);
        }

        float getValue() {
            return value;
        }

        float getValueTo() {
            return most;
        }

        void setValue(float next) {
            value = Math.max(0f, Math.min(most, next));
            invalidate();
        }

        void setValueTo(float next) {
            most = Math.max(0.001f, next);
            setValue(value);
        }

        private float half() {
            return 9f * dense;
        }

        private void follow(float x) {
            float room = getWidth() - 2f * half();
            if (room <= 0f) return;
            setValue(most * Math.max(0f, Math.min(1f, (x - half()) / room)));
            if (watcher != null) watcher.moved(value);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                held = true;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                if (watcher != null) watcher.held(true);
                follow(event.getX());
            } else if (action == MotionEvent.ACTION_MOVE && held) {
                follow(event.getX());
            } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && held) {
                held = false;
                if (watcher != null) watcher.held(false);
                invalidate();
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float step = Math.min(0.05f, (now - lastDraw) / 1000f), want = held ? 1f : 0f;
            lastDraw = now;
            grown += (want - grown) * Math.min(1f, step * 18f);
            if (Math.abs(want - grown) < 0.01f) grown = want;
            else postInvalidateOnAnimation();
            float wide = getWidth(), middle = getHeight() / 2f, half = half(), at = half + (wide - 2f * half) * value / most, thick = 5f * dense;
            Flap.plate(canvas, 0f, middle - thick, wide, middle + thick, 1, px, Flap.INK, paint);
            Flap.bar(canvas, px, middle - thick + px, wide - px, middle + thick - px, 0xFFCFC28F, paint);
            Flap.bar(canvas, px, middle - thick + px, at, middle + thick - px, 0xFF73BF2E, paint);
            Flap.bar(canvas, px, middle - thick + px, at, middle - thick + 2f * px, 0xFF9CE659, paint);
            float tall = (12f + 2.5f * grown) * dense, side = (8f + grown) * dense;
            Flap.slab(canvas, at - side, middle - tall, at + side, middle + tall, 0f, Flap.MAIN, true, px, paint);
        }
    }

    static final class Icon extends Drawable {
        static final int BACK = 0, PLAY = 1, PAUSE = 2, SOUND_ON = 3, SOUND_OFF = 4;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int kind;
        private final int size;

        Icon(int kind, int size, float strokeWidth, int color) {
            this.kind = kind;
            this.size = size;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(strokeWidth);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(color);
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = size / 24f;
            canvas.save();
            canvas.translate(bounds.left + (bounds.width() - size) / 2f, bounds.top + (bounds.height() - size) / 2f);
            canvas.scale(unit, unit);
            path.reset();
            if (kind == PLAY) {
                path.moveTo(8.5f, 5.8f);
                path.lineTo(18.6f, 12f);
                path.lineTo(8.5f, 18.2f);
                path.close();
                canvas.drawPath(path, fill);
                stroke.setStrokeWidth(1.6f);
                canvas.drawPath(path, stroke);
            } else if (kind == PAUSE) {
                canvas.drawRoundRect(new RectF(6.2f, 5f, 9.8f, 19f), 1.3f, 1.3f, fill);
                canvas.drawRoundRect(new RectF(14.2f, 5f, 17.8f, 19f), 1.3f, 1.3f, fill);
            } else if (kind == SOUND_ON || kind == SOUND_OFF) {
                canvas.translate(kind == SOUND_ON ? 0.8f : 0f, 0f);
                path.moveTo(3.6f, 9.6f);
                path.lineTo(7f, 9.6f);
                path.lineTo(11.4f, 5.4f);
                path.lineTo(11.4f, 18.6f);
                path.lineTo(7f, 14.4f);
                path.lineTo(3.6f, 14.4f);
                path.close();
                canvas.drawPath(path, fill);
                stroke.setStrokeWidth(1.7f);
                canvas.drawPath(path, stroke);
                stroke.setStrokeWidth(2f);
                if (kind == SOUND_ON) {
                    canvas.drawArc(new RectF(7.2f, 8f, 15.2f, 16f), -44f, 88f, false, stroke);
                    canvas.drawArc(new RectF(6.4f, 4f, 22.4f, 20f), -46f, 92f, false, stroke);
                } else {
                    path.reset();
                    path.moveTo(15.4f, 9.4f);
                    path.lineTo(20.6f, 14.6f);
                    path.moveTo(20.6f, 9.4f);
                    path.lineTo(15.4f, 14.6f);
                    canvas.drawPath(path, stroke);
                }
            } else {
                stroke.setStrokeWidth(2.2f);
                path.moveTo(19f, 12f);
                path.lineTo(5.6f, 12f);
                path.moveTo(11.4f, 6.2f);
                path.lineTo(5.6f, 12f);
                path.lineTo(11.4f, 17.8f);
                canvas.drawPath(path, stroke);
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            stroke.setAlpha(alpha);
            fill.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            stroke.setColorFilter(filter);
            fill.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }
    }

    static final class VideoPlan {
        int width, height, fps, bitrate;
        boolean sound;
        boolean credit;
        String codec;
    }

    static int even(float value) {
        return Math.max(2, ((int) Math.floor(value)) & ~1);
    }

    static int[] targetSize(int width, int height, int choice) {
        int shortSide = Math.min(width, height);
        float limit = choice == SettingsActivity.REPLAY_RESOLUTION_1080 ? 1080f : choice == SettingsActivity.REPLAY_RESOLUTION_720 ? 720f : shortSide;
        float scale = Math.min(1f, limit / shortSide);
        return new int[] {even(width * scale), even(height * scale)};
    }

    static int bitrate(int width, int height, int fps, int quality) {
        float bits = QUALITY_BITS[Math.max(0, Math.min(QUALITY_BITS.length - 1, quality))];
        long rate = (long) (width * (long) height * fps * bits);
        return (int) Math.max(2_000_000L, Math.min(150_000_000L, rate));
    }

    VideoPlan plan(GameView.Film loaded) {
        Map<String, ?> all = prefs.getAll();
        int resolution = intOf(all.get(SettingsActivity.PREF_REPLAY_RESOLUTION), SettingsActivity.DEFAULT_REPLAY_RESOLUTION);
        int fps = SettingsActivity.replayFps(intOf(all.get(SettingsActivity.PREF_REPLAY_FPS), SettingsActivity.DEFAULT_REPLAY_FPS));
        int quality = intOf(all.get(SettingsActivity.PREF_REPLAY_QUALITY), SettingsActivity.DEFAULT_REPLAY_QUALITY);
        Object sound = all.get(SettingsActivity.PREF_REPLAY_SOUND);
        VideoPlan plan = new VideoPlan();
        int[] size = targetSize(loaded.width, loaded.height, resolution);
        plan.width = size[0];
        plan.height = size[1];
        plan.fps = fps;
        plan.sound = sound instanceof Boolean ? (Boolean) sound : SettingsActivity.DEFAULT_REPLAY_SOUND;
        Object credit = all.get(SettingsActivity.PREF_REPLAY_CREDIT);
        plan.credit = credit instanceof Boolean ? (Boolean) credit : SettingsActivity.DEFAULT_REPLAY_CREDIT;
        fitEncoder(plan);
        plan.bitrate = bitrate(plan.width, plan.height, plan.fps, quality);
        clampBitrate(plan);
        return plan;
    }

    static int intOf(Object value, int fallback) {
        return value instanceof Integer ? (Integer) value : fallback;
    }

    static MediaCodecInfo encoderInfo(String mime) {
        MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
        MediaCodecInfo fallback = null;
        for (MediaCodecInfo info : list.getCodecInfos()) {
            if (!info.isEncoder()) continue;
            for (String type : info.getSupportedTypes()) {
                if (!type.equalsIgnoreCase(mime)) continue;
                String name = info.getName().toLowerCase(Locale.US);
                boolean software = name.startsWith("omx.google.") || name.startsWith("c2.android.");
                if (!software) return info;
                if (fallback == null) fallback = info;
            }
        }
        return fallback;
    }

    static void fitEncoder(VideoPlan plan) {
        MediaCodecInfo info = encoderInfo(MediaFormat.MIMETYPE_VIDEO_AVC);
        if (info == null) return;
        plan.codec = info.getName();
        MediaCodecInfo.VideoCapabilities caps;
        try {
            caps = info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC).getVideoCapabilities();
        } catch (RuntimeException e) {
            return;
        }
        if (caps == null) return;
        int align = Math.max(2, Math.max(caps.getWidthAlignment(), caps.getHeightAlignment()));
        int[] best = largestFit(caps, plan.width, plan.height, plan.fps, align);
        if (plan.fps > 30 && (best == null || best[0] < plan.width * 0.75f)) {
            int[] slower = largestFit(caps, plan.width, plan.height, 30, align);
            if (slower != null && (best == null || slower[0] > best[0] * 1.2f)) {
                best = slower;
                plan.fps = 30;
            }
        }
        if (best != null) {
            plan.width = best[0];
            plan.height = best[1];
        }
    }

    static int[] largestFit(MediaCodecInfo.VideoCapabilities caps, int width, int height, int fps, int align) {
        for (int step = 0; step <= 90; step++) {
            float scale = 1f - step * 0.01f;
            int w = Math.max(align, (int) (width * scale / align) * align);
            int h = Math.max(align, (int) (height * scale / align) * align);
            try {
                if (caps.isSizeSupported(w, h) && caps.areSizeAndRateSupported(w, h, fps)) return new int[] {w, h};
            } catch (RuntimeException ignored) {
            }
        }
        return null;
    }

    static void clampBitrate(VideoPlan plan) {
        MediaCodecInfo info = encoderInfo(MediaFormat.MIMETYPE_VIDEO_AVC);
        if (info == null) return;
        try {
            android.util.Range<Integer> range = info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC).getVideoCapabilities().getBitrateRange();
            plan.bitrate = Math.max(range.getLower(), Math.min(range.getUpper(), plan.bitrate));
        } catch (RuntimeException ignored) {
        }
    }

    private void askExport() {
        if (!filmLoaded || exporter != null || film == null) return;
        pause();
        final VideoPlan plan = plan(film);
        String summary = plan.width + " x " + plan.height + ", " + plan.fps + " fps, "
                + String.format(Locale.US, "%.0f", plan.bitrate / 1_000_000.0) + " Mbps, " + (plan.sound ? "with sound" : "no sound")
                + "\n\nAbout " + clockText(filmLength) + " long. It's drawn again from the replay, so it looks better than a screen recording."
                + "\n\nChange the size, frame rate, quality and credit in Settings > Replays.";
        final Flap.Key creditKey = new Flap.Key(this, plan.credit ? "Credit in the corner: on" : "Credit in the corner: off", plan.credit ? "tick" : "minus", plan.credit ? Flap.GOOD : Flap.PLAIN);
        creditKey.setOnClickListener(v -> {
            plan.credit = !plan.credit;
            creditKey.put(plan.credit ? "Credit in the corner: on" : "Credit in the corner: off", plan.credit ? "tick" : "minus", plan.credit ? Flap.GOOD : Flap.PLAIN);
            creditKey.bounce();
            prefs.edit().putBoolean(SettingsActivity.PREF_REPLAY_CREDIT, plan.credit).apply();
        });
        new Popup(root, "Save as a video?").text(summary).body(creditKey).key("Cancel", Flap.PLAIN, null).key("Save video", Flap.MAIN, () -> startExport(plan)).show();
    }

    private void startExport(VideoPlan plan) {
        if (film == null || exporter != null) return;
        if (Build.VERSION.SDK_INT < 29 && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            pendingPlan = plan;
            requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_STORAGE);
            return;
        }
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        exportText = text("Getting ready", 15, Flap.INK, pixelFont);
        body.addView(exportText);
        FrameLayout track = new FrameLayout(this);
        track.setBackground(new Flap.Sheet(this, 2, Flap.INK, Flap.GROOVE));
        track.setPadding(dp(2), dp(2), dp(2), dp(2));
        exportBar = new View(this);
        exportBar.setBackgroundColor(Flap.LEAF);
        exportBar.setPivotX(0f);
        exportBar.setScaleX(0.001f);
        track.addView(exportBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(18));
        trackParams.topMargin = dp(14);
        body.addView(track, trackParams);
        TextView note = text("You can leave this screen on while it works.", 13, Flap.SOFT, pixelFont);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(12);
        body.addView(note, noteParams);
        exportDialog = new Popup(root, "Saving video").body(body).stuck().key("Cancel", Flap.PLAIN, () -> {
            if (exporter != null) exporter.cancel();
        }).show();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        File cache = new File(getCacheDir(), "video");
        exporter = new Exporter(this, GameView.filmPlaybackPrefs(film, plan.sound, false), film, plan, cache, new Exporter.Listener() {
            @Override
            public void progress(float share, String stage) {
                runOnUiThread(() -> showProgress(share, stage));
            }

            @Override
            public void done(File video, String error) {
                runOnUiThread(() -> exportFinished(video, error));
            }
        });
        exporter.knownLength = lengthKnown ? filmLength : 0.0;
        exporter.start();
    }

    private VideoPlan pendingPlan;

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode != REQUEST_STORAGE || pendingPlan == null) return;
        VideoPlan plan = pendingPlan;
        pendingPlan = null;
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            startExport(plan);
        } else {
            haptic(root, rejectHaptic());
            new Popup(root, "Can't save videos").text("Saving to your Movies folder needs storage access on this version of Android.").key("OK", Flap.MAIN, null).show();
        }
    }

    private int lastPercent = -1;
    private String lastStage;

    private void showProgress(float share, String stage) {
        if (exportText == null || exportBar == null) return;
        float clamped = Math.max(0f, Math.min(1f, share));
        int percent = Math.round(clamped * 100f);
        if (percent == lastPercent && stage.equals(lastStage)) return;
        lastPercent = percent;
        lastStage = stage;
        exportText.setText(stage + " " + percent + "%");
        exportBar.setPivotX(0f);
        exportBar.animate().cancel();
        exportBar.animate().scaleX(Math.max(0.001f, clamped)).setDuration(180).setInterpolator(STANDARD).start();
    }

    private void exportFinished(File video, String error) {
        exporter = null;
        lastPercent = -1;
        lastStage = null;
        if (isFinishing() || isDestroyed()) {
            if (video != null) video.delete();
            return;
        }
        if (!playing) getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try {
            if (exportDialog != null) exportDialog.close();
        } catch (RuntimeException ignored) {
        }
        exportDialog = null;
        exportText = null;
        exportBar = null;
        if (video == null) {
            if (error != null) {
                haptic(root, rejectHaptic());
                new Popup(root, "The video wasn't saved").text(error).key("OK", Flap.MAIN, null).show();
            }
            return;
        }
        String name = SettingsActivity.APP_NAME + " " + (film != null ? film.score : 0) + " " + new java.text.SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.US).format(new Date()) + ".mp4";
        Uri saved;
        String where;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                saved = saveToMediaStore(video, name);
                where = "Movies/" + MOVIES_FOLDER;
            } else {
                File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), MOVIES_FOLDER);
                if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Movies folder unavailable");
                File out = new File(folder, name);
                copy(new FileInputStream(video), new java.io.FileOutputStream(out));
                final String folderName = "Movies/" + MOVIES_FOLDER;
                MediaScannerConnection.scanFile(this, new String[] {out.getPath()}, new String[] {"video/mp4"},
                        (path, uri) -> runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) announceSaved(folderName, uri);
                        }));
                saved = null;
                where = null;
                haptic(root, confirmHaptic());
                return;
            }
        } catch (IOException | RuntimeException e) {
            saved = null;
            where = null;
        } finally {
            video.delete();
        }
        if (where == null) {
            haptic(root, rejectHaptic());
            new Popup(root, "The video wasn't saved").text("There wasn't room to save it, or storage isn't available right now.").key("OK", Flap.MAIN, null).show();
            return;
        }
        haptic(root, confirmHaptic());
        announceSaved(where, saved);
    }

    private void announceSaved(String where, final Uri share) {
        if (share != null) {
            announce("Video saved to " + where, "Share", v -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("video/mp4");
                send.putExtra(Intent.EXTRA_STREAM, share);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    startActivity(Intent.createChooser(send, "Share video"));
                } catch (RuntimeException ignored) {
                }
            });
        } else {
            announce("Video saved to " + where, null, null);
        }
    }

    private Uri saveToMediaStore(File video, String name) throws IOException {
        ContentResolver resolver = getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/" + MOVIES_FOLDER);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
        if (uri == null) throw new IOException("Movies folder unavailable");
        try {
            OutputStream out = resolver.openOutputStream(uri);
            if (out == null) throw new IOException("Movies folder unavailable");
            copy(new FileInputStream(video), out);
            ContentValues ready = new ContentValues();
            ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, ready, null, null);
            return uri;
        } catch (IOException | RuntimeException e) {
            resolver.delete(uri, null, null);
            throw e;
        }
    }

    static void copy(InputStream in, OutputStream out) throws IOException {
        try (InputStream source = in; OutputStream target = out) {
            byte[] buffer = new byte[1 << 16];
            int read;
            while ((read = source.read(buffer)) > 0) target.write(buffer, 0, read);
        }
    }

    static final class SoundEvent {
        final int raw;
        final double at;
        final float volume;

        SoundEvent(int raw, double at, float volume) {
            this.raw = raw;
            this.at = at;
            this.volume = volume;
        }
    }

    static final class LoopSpan {
        final int raw;
        final double from;
        double to = Double.MAX_VALUE;
        final float volume;

        LoopSpan(int raw, double from, float volume) {
            this.raw = raw;
            this.from = from;
            this.volume = volume;
        }
    }

    static final class SoundLog implements GameView.FilmSink {
        final List<SoundEvent> shots = new ArrayList<>();
        final List<LoopSpan> loops = new ArrayList<>();
        final Map<Integer, LoopSpan> open = new HashMap<>();

        @Override
        public void sound(int rawId, double atSec, float volume) {
            shots.add(new SoundEvent(rawId, atSec, volume));
        }

        @Override
        public void loop(int rawId, boolean playing, double atSec, float volume) {
            LoopSpan current = open.get(rawId);
            if (playing && current == null) {
                LoopSpan span = new LoopSpan(rawId, atSec, volume);
                open.put(rawId, span);
                loops.add(span);
            } else if (!playing && current != null) {
                current.to = atSec;
                open.remove(rawId);
            }
        }
    }

    static final class Pcm {
        final float[] left, right;

        Pcm(float[] left, float[] right) {
            this.left = left;
            this.right = right;
        }

        int length() {
            return left.length;
        }
    }

    static final class Mixer {
        final SoundLog log;
        final Map<Integer, Future<Pcm>> sounds;
        long total = Long.MAX_VALUE;
        private final Map<Integer, Pcm> loaded = new HashMap<>();
        private final List<SoundEvent> playing = new ArrayList<>();
        private int nextShot;
        private float[] left = new float[0], right = new float[0];

        Mixer(SoundLog log, Map<Integer, Future<Pcm>> sounds) {
            this.log = log;
            this.sounds = sounds;
        }

        static Map<Integer, Future<Pcm>> ready(Map<Integer, Pcm> sounds) {
            Map<Integer, Future<Pcm>> out = new HashMap<>();
            for (Map.Entry<Integer, Pcm> entry : sounds.entrySet()) {
                final Pcm value = entry.getValue();
                java.util.concurrent.FutureTask<Pcm> done = new java.util.concurrent.FutureTask<>(() -> value);
                done.run();
                out.put(entry.getKey(), done);
            }
            return out;
        }

        void end(long frames) {
            total = frames;
        }

        private Pcm pcm(int raw) {
            if (loaded.containsKey(raw)) return loaded.get(raw);
            Pcm value = null;
            Future<Pcm> future = sounds.get(raw);
            if (future != null) {
                try {
                    value = future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException | RuntimeException ignored) {
                }
            }
            loaded.put(raw, value);
            return value;
        }

        void mix(long start, int frames, short[] out) {
            if (left.length < frames) {
                left = new float[frames];
                right = new float[frames];
            }
            java.util.Arrays.fill(left, 0, frames, 0f);
            java.util.Arrays.fill(right, 0, frames, 0f);
            long end = start + frames;
            while (nextShot < log.shots.size()) {
                SoundEvent shot = log.shots.get(nextShot);
                if (Math.round(shot.at * AUDIO_RATE) >= end) break;
                playing.add(shot);
                nextShot++;
            }
            for (int s = playing.size() - 1; s >= 0; s--) {
                SoundEvent shot = playing.get(s);
                Pcm pcm = pcm(shot.raw);
                long begin = Math.round(shot.at * AUDIO_RATE);
                if (pcm == null || begin + pcm.length() <= start) {
                    playing.remove(s);
                    continue;
                }
                int from = (int) Math.max(0L, begin - start);
                int to = (int) Math.min(frames, begin + pcm.length() - start);
                for (int i = from; i < to; i++) {
                    int index = (int) (start + i - begin);
                    left[i] += pcm.left[index] * shot.volume;
                    right[i] += pcm.right[index] * shot.volume;
                }
            }
            for (int l = 0; l < log.loops.size(); l++) {
                LoopSpan span = log.loops.get(l);
                long begin = Math.round(span.from * AUDIO_RATE);
                long stop = span.to == Double.MAX_VALUE ? Long.MAX_VALUE : Math.round(span.to * AUDIO_RATE);
                if (begin >= end || stop <= start) continue;
                Pcm pcm = pcm(span.raw);
                if (pcm == null || pcm.length() == 0) continue;
                int from = (int) Math.max(0L, begin - start);
                int to = (int) Math.min(frames, stop - start);
                int bed = span.raw == R.raw.rain ? WeatherSound.RAIN : span.raw == R.raw.storm_backtrack ? WeatherSound.STORM : -1;
                int lap = bed < 0 ? 0 : Math.round(WeatherSound.NEXT[bed] * AUDIO_RATE);
                if (lap > 0 && pcm.length() > lap + Math.round((WeatherSound.LEAD[bed] + WeatherSound.FADE) * AUDIO_RATE)) {
                    float lead = WeatherSound.LEAD[bed] * AUDIO_RATE, fade = WeatherSound.FADE * AUDIO_RATE;
                    for (int i = from; i < to; i++) {
                        long at = start + i - begin;
                        int index = (int) (at % lap);
                        float mixed = at < lap ? 1f : (index - lead) / fade;
                        if (mixed >= 1f) {
                            left[i] += pcm.left[index] * span.volume;
                            right[i] += pcm.right[index] * span.volume;
                            continue;
                        }
                        mixed = Math.max(0f, mixed);
                        float rise = (float) Math.sin(mixed * Math.PI / 2.0) * span.volume, sink = (float) Math.cos(mixed * Math.PI / 2.0) * span.volume;
                        left[i] += pcm.left[index] * rise + pcm.left[index + lap] * sink;
                        right[i] += pcm.right[index] * rise + pcm.right[index + lap] * sink;
                    }
                    continue;
                }
                int index = (int) ((start + from - begin) % pcm.length());
                for (int i = from; i < to; i++) {
                    left[i] += pcm.left[index] * span.volume;
                    right[i] += pcm.right[index] * span.volume;
                    if (++index == pcm.length()) index = 0;
                }
            }
            for (int i = 0; i < frames; i++) {
                out[i * 2] = clip(left[i]);
                out[i * 2 + 1] = clip(right[i]);
            }
        }

        static short clip(float value) {
            float magnitude = Math.abs(value);
            float shaped = magnitude <= 0.9f ? magnitude : 0.9f + 0.1f * (float) Math.tanh((magnitude - 0.9f) / 0.1f);
            return (short) Math.round(Math.copySign(Math.min(1f, shaped), value) * 32767f);
        }
    }

    static Pcm resample(short[] samples, int channels, int rate) {
        float[] values = new float[samples.length];
        for (int i = 0; i < samples.length; i++) values[i] = samples[i] / 32768f;
        return resample(values, channels, rate);
    }

    static Pcm resample(float[] samples, int channels, int rate) {
        int frames = channels <= 0 ? 0 : samples.length / channels;
        if (frames == 0 || rate <= 0) return new Pcm(new float[0], new float[0]);
        float[] inLeft = new float[frames], inRight = new float[frames];
        for (int i = 0; i < frames; i++) {
            inLeft[i] = samples[i * channels];
            inRight[i] = channels > 1 ? samples[i * channels + 1] : inLeft[i];
        }
        if (rate == AUDIO_RATE) return new Pcm(inLeft, inRight);
        int outFrames = (int) Math.ceil(frames * (double) AUDIO_RATE / rate);
        float[] left = new float[outFrames], right = new float[outFrames];
        double step = rate / (double) AUDIO_RATE;
        for (int i = 0; i < outFrames; i++) {
            double source = i * step;
            int a = (int) source;
            float t = (float) (source - a);
            left[i] = cubic(inLeft, a, t);
            right[i] = cubic(inRight, a, t);
        }
        return new Pcm(left, right);
    }

    static float cubic(float[] data, int index, float t) {
        int last = data.length - 1;
        float p0 = data[Math.max(0, Math.min(last, index - 1))];
        float p1 = data[Math.max(0, Math.min(last, index))];
        float p2 = data[Math.max(0, Math.min(last, index + 1))];
        float p3 = data[Math.max(0, Math.min(last, index + 2))];
        return 0.5f * (2f * p1 + (p2 - p0) * t + (2f * p0 - 5f * p1 + 4f * p2 - p3) * t * t + (3f * (p1 - p2) + p3 - p0) * t * t * t);
    }

    private static final Map<Integer, java.lang.ref.SoftReference<Pcm>> PCM_CACHE = new HashMap<>();

    static Pcm cachedDecode(android.content.Context context, int raw) throws IOException {
        synchronized (PCM_CACHE) {
            java.lang.ref.SoftReference<Pcm> kept = PCM_CACHE.get(raw);
            Pcm pcm = kept != null ? kept.get() : null;
            if (pcm != null) return pcm;
        }
        Pcm pcm = decode(context, raw);
        synchronized (PCM_CACHE) {
            PCM_CACHE.put(raw, new java.lang.ref.SoftReference<>(pcm));
        }
        return pcm;
    }

    static Pcm decode(android.content.Context context, int raw) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        AssetFileDescriptor file = null;
        File copy = null;
        MediaCodec decoder = null;
        try {
            try {
                file = context.getResources().openRawResourceFd(raw);
            } catch (RuntimeException e) {
                file = null;
            }
            if (file != null) {
                extractor.setDataSource(file.getFileDescriptor(), file.getStartOffset(), file.getLength());
            } else {
                copy = new File(context.getCacheDir(), "sound_" + raw);
                copy(context.getResources().openRawResource(raw), new java.io.FileOutputStream(copy));
                extractor.setDataSource(copy.getPath());
            }
            int track = -1;
            MediaFormat format = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat candidate = extractor.getTrackFormat(i);
                String mime = candidate.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    track = i;
                    format = candidate;
                    break;
                }
            }
            if (track < 0) throw new IOException("No audio in sound " + raw);
            extractor.selectTrack(track);
            decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));
            decoder.configure(format, null, null, 0);
            decoder.start();
            int rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
            int channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            boolean floats = false;
            java.io.ByteArrayOutputStream pcm = new java.io.ByteArrayOutputStream();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean inputDone = false;
            for (int guard = 0; guard < 200000; guard++) {
                if (!inputDone) {
                    int index = decoder.dequeueInputBuffer(10000);
                    if (index >= 0) {
                        ByteBuffer input = decoder.getInputBuffer(index);
                        int size = input == null ? -1 : extractor.readSampleData(input, 0);
                        if (size < 0) {
                            decoder.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            decoder.queueInputBuffer(index, 0, size, extractor.getSampleTime(), 0);
                            extractor.advance();
                        }
                    }
                }
                int out = decoder.dequeueOutputBuffer(info, 10000);
                if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat changed = decoder.getOutputFormat();
                    rate = changed.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    channels = changed.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    floats = Build.VERSION.SDK_INT >= 24 && changed.containsKey(MediaFormat.KEY_PCM_ENCODING)
                            && changed.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT;
                } else if (out >= 0) {
                    ByteBuffer output = decoder.getOutputBuffer(out);
                    if (output != null && info.size > 0) {
                        byte[] chunk = new byte[info.size];
                        output.position(info.offset);
                        output.get(chunk, 0, info.size);
                        pcm.write(chunk, 0, chunk.length);
                    }
                    decoder.releaseOutputBuffer(out, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
                }
            }
            byte[] bytes = pcm.toByteArray();
            if (floats) {
                float[] values = new float[bytes.length / 4];
                ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder()).asFloatBuffer().get(values);
                return resample(values, Math.max(1, channels), Math.max(1, rate));
            }
            short[] samples = new short[bytes.length / 2];
            ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder()).asShortBuffer().get(samples);
            return resample(samples, Math.max(1, channels), Math.max(1, rate));
        } finally {
            if (decoder != null) {
                try {
                    decoder.stop();
                } catch (RuntimeException ignored) {
                }
                decoder.release();
            }
            extractor.release();
            if (file != null) file.close();
            if (copy != null) copy.delete();
        }
    }

    static int lumaOf(int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return ((66 * r + 129 * g + 25 * b + 128) >> 8) + 16;
    }

    static int blueOf(int r, int g, int b) {
        return ((-38 * r - 74 * g + 112 * b + 128) >> 8) + 128;
    }

    static int redOf(int r, int g, int b) {
        return ((112 * r - 94 * g - 18 * b + 128) >> 8) + 128;
    }

    static void fillPlanes(int[] argb, int width, int height, ByteBuffer y, int yRow, int yPixel, ByteBuffer u, int uRow, int uPixel,
            ByteBuffer v, int vRow, int vPixel, int fromRow, int toRow) {
        byte[] line = yPixel == 1 ? new byte[width] : null;
        for (int row = fromRow; row < toRow; row++) {
            int base = row * width;
            if (line != null) {
                for (int col = 0; col < width; col++) line[col] = (byte) lumaOf(argb[base + col]);
                ByteBuffer target = y.duplicate();
                target.position(row * yRow);
                target.put(line, 0, width);
            } else {
                for (int col = 0; col < width; col++) y.put(row * yRow + col * yPixel, (byte) lumaOf(argb[base + col]));
            }
            if ((row & 1) != 0) continue;
            int half = row >> 1;
            int below = Math.min(height - 1, row + 1) * width;
            for (int col = 0; col < width; col += 2) {
                int right = Math.min(width - 1, col + 1);
                int p0 = argb[base + col], p1 = argb[base + right], p2 = argb[below + col], p3 = argb[below + right];
                int r = (((p0 >> 16) & 255) + ((p1 >> 16) & 255) + ((p2 >> 16) & 255) + ((p3 >> 16) & 255) + 2) >> 2;
                int g = (((p0 >> 8) & 255) + ((p1 >> 8) & 255) + ((p2 >> 8) & 255) + ((p3 >> 8) & 255) + 2) >> 2;
                int b = ((p0 & 255) + (p1 & 255) + (p2 & 255) + (p3 & 255) + 2) >> 2;
                int c = col >> 1;
                u.put(half * uRow + c * uPixel, (byte) blueOf(r, g, b));
                v.put(half * vRow + c * vPixel, (byte) redOf(r, g, b));
            }
        }
    }

    static final int[] GAME_SOUNDS = {R.raw.wing, R.raw.point, R.raw.hit, R.raw.die, R.raw.swooshing, R.raw.thunder, R.raw.rain, R.raw.storm_backtrack};
    private static final int EXTRA_SOUNDS = Sounds.TOTAL;

    static final class Sample {
        final byte[] data;
        final long pts;
        final int flags;

        Sample(ByteBuffer source, MediaCodec.BufferInfo info, long pts) {
            data = new byte[info.size];
            source.position(info.offset);
            source.limit(info.offset + info.size);
            source.get(data);
            this.pts = pts;
            this.flags = info.flags & ~MediaCodec.BUFFER_FLAG_END_OF_STREAM;
        }

        MediaCodec.BufferInfo info() {
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            info.set(0, data.length, pts, flags);
            return info;
        }
    }

    static final class AudioStream {
        final SoundLog log = new SoundLog();
        final java.util.concurrent.ConcurrentLinkedQueue<Sample> ready = new java.util.concurrent.ConcurrentLinkedQueue<>();
        volatile MediaFormat format;
        volatile boolean failed;
        volatile boolean finished;
        private final Mixer mixer;
        private final AtomicBoolean cancelled;
        private MediaCodec encoder;
        private final MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        private final short[] chunk = new short[AUDIO_FRAMES * 2];
        private long position;
        private boolean inputDone;

        AudioStream(Map<Integer, Future<Pcm>> sounds, AtomicBoolean cancelled) {
            this.mixer = new Mixer(log, sounds);
            this.cancelled = cancelled;
        }

        void start() {
            try {
                MediaFormat wanted = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, AUDIO_RATE, 2);
                wanted.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
                wanted.setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE);
                wanted.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, AUDIO_FRAMES * 4 * 2);
                encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
                encoder.configure(wanted, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                encoder.start();
            } catch (Exception e) {
                fail();
            }
        }

        void pump(double seconds) {
            if (failed || inputDone) return;
            long target = (long) Math.floor(Math.max(0.0, seconds) * AUDIO_RATE);
            feed(target, false);
        }

        void finish(double seconds) {
            if (failed) return;
            mixer.end((long) Math.ceil(Math.max(0.0, seconds) * AUDIO_RATE));
            feed(mixer.total, true);
            for (int guard = 0; guard < 4000 && !failed && !finished && !cancelled.get(); guard++) drain(10000);
        }

        private void feed(long target, boolean last) {
            try {
                for (int guard = 0; guard < 100000 && !cancelled.get(); guard++) {
                    if (position >= target && !(last && !inputDone)) break;
                    int index = encoder.dequeueInputBuffer(position >= target ? 10000 : 2000);
                    if (index < 0) {
                        drain(0);
                        continue;
                    }
                    ByteBuffer input = encoder.getInputBuffer(index);
                    long pts = position * 1_000_000L / AUDIO_RATE;
                    if (position >= target) {
                        encoder.queueInputBuffer(index, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                        inputDone = true;
                        break;
                    }
                    if (input == null) throw new IllegalStateException("No audio input buffer");
                    int frames = (int) Math.min(AUDIO_FRAMES, Math.min(target - position, input.capacity() / 4));
                    mixer.mix(position, frames, chunk);
                    input.clear();
                    input.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(chunk, 0, frames * 2);
                    encoder.queueInputBuffer(index, 0, frames * 4, pts, 0);
                    position += frames;
                }
                drain(0);
            } catch (RuntimeException e) {
                fail();
            }
        }

        private void drain(long timeout) {
            if (failed || finished) return;
            try {
                for (int guard = 0; guard < 1000; guard++) {
                    int out = encoder.dequeueOutputBuffer(info, guard == 0 ? timeout : 0);
                    if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        format = encoder.getOutputFormat();
                    } else if (out >= 0) {
                        ByteBuffer output = encoder.getOutputBuffer(out);
                        if (output != null && info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            ready.add(new Sample(output, info, info.presentationTimeUs));
                        }
                        encoder.releaseOutputBuffer(out, false);
                        if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            finished = true;
                            return;
                        }
                    } else if (out == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        return;
                    }
                }
            } catch (RuntimeException e) {
                fail();
            }
        }

        private void fail() {
            failed = true;
            release();
        }

        void release() {
            MediaCodec codec = encoder;
            encoder = null;
            if (codec == null) return;
            try {
                codec.stop();
            } catch (RuntimeException ignored) {
            }
            codec.release();
        }
    }

    static final class Drain extends Thread {
        final MediaCodec encoder;
        final MediaMuxer muxer;
        final int fps;
        final boolean retime;
        final AudioStream audio;
        final java.util.concurrent.atomic.AtomicLong posted = new java.util.concurrent.atomic.AtomicLong();
        volatile IOException failure;
        volatile boolean muxing;
        volatile boolean reordered;
        volatile long written;
        volatile boolean withAudio;
        private volatile boolean stop;
        private MediaFormat videoFormat;
        private int videoTrack = -1, audioTrack = -1;
        private long lastRaw = Long.MIN_VALUE;
        private final List<Sample> early = new ArrayList<>();

        Drain(MediaCodec encoder, MediaMuxer muxer, int fps, boolean retime, AudioStream audio) {
            super("ReplayExportDrain");
            this.encoder = encoder;
            this.muxer = muxer;
            this.fps = fps;
            this.retime = retime;
            this.audio = audio;
        }

        @Override
        public void run() {
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            try {
                while (!stop) {
                    int index = encoder.dequeueOutputBuffer(info, 10000);
                    if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (videoFormat != null) throw new IOException("The video format changed while saving");
                        videoFormat = encoder.getOutputFormat();
                        startIfReady(false);
                    } else if (index >= 0) {
                        ByteBuffer output = encoder.getOutputBuffer(index);
                        boolean data = output != null && info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0;
                        if (data) {
                            if (info.presentationTimeUs < lastRaw) reordered = true;
                            lastRaw = info.presentationTimeUs;
                            long pts = retime ? written * 1_000_000L / fps : info.presentationTimeUs;
                            startIfReady(false);
                            if (muxing) {
                                flushEarly();
                                writeAudioUpTo(pts);
                                info.presentationTimeUs = pts;
                                output.position(info.offset);
                                output.limit(info.offset + info.size);
                                muxer.writeSampleData(videoTrack, output, info);
                            } else {
                                early.add(new Sample(output, info, pts));
                                if (early.size() > fps * 3) startIfReady(true);
                            }
                            written++;
                        }
                        encoder.releaseOutputBuffer(index, false);
                        if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
                    } else if (!muxing) {
                        startIfReady(false);
                    }
                }
                startIfReady(true);
                if (muxing) {
                    flushEarly();
                    writeAudioUpTo(Long.MAX_VALUE);
                }
            } catch (IOException e) {
                failure = e;
            } catch (RuntimeException e) {
                failure = new IOException("The video encoder stopped (" + e.getClass().getSimpleName() + ")", e);
            }
        }

        private void startIfReady(boolean force) {
            if (muxing || videoFormat == null) return;
            boolean audioSettled = audio == null || audio.format != null || audio.failed;
            if (!audioSettled && !force) return;
            videoTrack = muxer.addTrack(videoFormat);
            if (audio != null && audio.format != null && !audio.failed) {
                audioTrack = muxer.addTrack(audio.format);
                withAudio = true;
            }
            muxer.start();
            muxing = true;
        }

        private void flushEarly() {
            for (Sample sample : early) {
                writeAudioUpTo(sample.pts);
                muxer.writeSampleData(videoTrack, ByteBuffer.wrap(sample.data), sample.info());
            }
            early.clear();
        }

        private void writeAudioUpTo(long pts) {
            if (audio == null) return;
            Sample next;
            while ((next = audio.ready.peek()) != null && next.pts <= pts) {
                audio.ready.poll();
                if (audioTrack >= 0) muxer.writeSampleData(audioTrack, ByteBuffer.wrap(next.data), next.info());
            }
        }

        void finish() {
            try {
                join(20000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (isAlive()) {
                stop = true;
                try {
                    join(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static final class Exporter {
        interface Listener {
            void progress(float share, String stage);

            void done(File video, String error);
        }

        final android.content.Context context;
        final android.content.Context owner;
        final Map<String, Object> values;
        GameView renderer;
        final GameView.Film film;
        final VideoPlan plan;
        final File folder;
        final Listener listener;
        final AtomicBoolean cancelled = new AtomicBoolean();
        double knownLength;
        boolean forceSoftware;
        boolean usedSoftware;
        boolean hadAudio;
        int richness;
        Thread thread;
        ExecutorService pool;
        private float lastStep;
        private int reportedPercent = -1;
        private String reportedStage = "";
        private long renderStarted;
        private String[] credit;
        private Paint creditFill, creditEdge;

        Exporter(android.content.Context context, Map<String, Object> values, GameView.Film film, VideoPlan plan, File folder, Listener listener) {
            this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            this.owner = context;
            this.values = values;
            this.film = film;
            this.plan = plan;
            this.folder = folder;
            this.listener = listener;
            this.credit = plan.credit ? SettingsActivity.videoCredit(this.context) : null;
        }

        void start() {
            thread = new Thread(this::run, "ReplayExport");
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.start();
        }

        void cancel() {
            cancelled.set(true);
        }

        private void run() {
            File video = null;
            String error = null;
            try {
                video = render();
                if (cancelled.get()) {
                    if (video != null) video.delete();
                    video = null;
                }
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                if (video != null) video.delete();
                video = null;
                error = cancelled.get() ? null : "Something went wrong while making the video (" + e.getClass().getSimpleName()
                        + (e.getMessage() != null ? ": " + e.getMessage() : "") + ").";
            } finally {
                if (renderer != null) renderer.filmSetSink(null);
                if (pool != null) pool.shutdownNow();
            }
            listener.done(cancelled.get() ? null : video, error);
        }

        private void report(float share, String stage) {
            int percent = Math.round(Math.max(0f, Math.min(1f, share)) * 100f);
            String label = stage;
            if (stage.equals("Rendering") && share > 0.04f && renderStarted > 0L) {
                double elapsed = (System.nanoTime() - renderStarted) / 1e9;
                long left = Math.round(elapsed / share * (1f - share));
                label = left <= 1 ? "Almost done" : "Rendering, about " + (left < 60 ? left + " s" : (left / 60) + " min " + (left % 60) + " s") + " left";
            }
            if (percent == reportedPercent && label.equals(reportedStage)) return;
            reportedPercent = percent;
            reportedStage = label;
            listener.progress(share, label);
        }

        File render() throws IOException {
            int threads = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() - 1));
            pool = Executors.newFixedThreadPool(threads);
            Map<Integer, Future<Pcm>> sounds = new HashMap<>();
            if (plan.sound) {
                for (final int raw : GAME_SOUNDS) sounds.put(raw, pool.submit(() -> cachedDecode(context, raw)));
                for (int kind = 0; kind < EXTRA_SOUNDS; kind++) {
                    final int extra = kind;
                    sounds.put(-kind - 1, pool.submit(() -> resample(Sounds.make(extra), 1, Sounds.RATE)));
                }
            }
            report(0f, "Getting ready");
            renderer = new GameView(owner, new MemoryPrefs(values), false);
            renderer.measure(View.MeasureSpec.makeMeasureSpec(film.width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(film.height, View.MeasureSpec.EXACTLY));
            renderer.layout(0, 0, film.width, film.height);
            renderer.filmLoad(film);
            if (!renderer.filmReady()) throw new IOException("The replay couldn't be set up");
            double length = knownLength > 0.0 ? knownLength : renderer.filmLength();
            if (cancelled.get()) return null;
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("No room for the video");
            File out = new File(folder, "replay_" + System.currentTimeMillis() + ".mp4");
            try {
                if (Build.VERSION.SDK_INT >= 23 && !forceSoftware) {
                    boolean done;
                    boolean wasPlain = plainLook;
                    try {
                        done = attempt(true, length, out, sounds);
                    } catch (IOException | RuntimeException e) {
                        if (cancelled.get()) throw e;
                        done = false;
                    }
                    if (!done && !wasPlain && !cancelled.get() && GameView.filmLit(owner, values)) {
                        plainLook = true;
                        out.delete();
                        try {
                            done = attempt(true, length, out, sounds);
                        } catch (IOException | RuntimeException e) {
                            if (cancelled.get()) throw e;
                            done = false;
                        }
                    }
                    if (done || cancelled.get()) return out;
                    out.delete();
                }
                usedSoftware = true;
                attempt(false, length, out, sounds);
                return out;
            } catch (IOException | RuntimeException e) {
                out.delete();
                throw e;
            }
        }

        private List<MediaFormat> formats(boolean surface) {
            List<MediaFormat> list = new ArrayList<>();
            for (int level = 2; level >= 0; level--) {
                MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, plan.width, plan.height);
                format.setInteger(MediaFormat.KEY_COLOR_FORMAT, surface ? MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
                        : MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);
                format.setInteger(MediaFormat.KEY_BIT_RATE, plan.bitrate);
                format.setInteger(MediaFormat.KEY_FRAME_RATE, plan.fps);
                format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);
                if (level >= 1) {
                    format.setInteger("max-bframes", 0);
                    if (Build.VERSION.SDK_INT >= 23) format.setInteger(MediaFormat.KEY_PRIORITY, 1);
                    if (Build.VERSION.SDK_INT >= 24) {
                        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, surface ? MediaFormat.COLOR_STANDARD_BT709 : MediaFormat.COLOR_STANDARD_BT601_NTSC);
                        format.setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED);
                        format.setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO);
                    }
                }
                if (level >= 2) {
                    if (Build.VERSION.SDK_INT >= 23) format.setInteger(MediaFormat.KEY_OPERATING_RATE, Short.MAX_VALUE);
                    int[] high = highProfile();
                    if (high != null && Build.VERSION.SDK_INT >= 23) {
                        format.setInteger(MediaFormat.KEY_PROFILE, high[0]);
                        format.setInteger(MediaFormat.KEY_LEVEL, high[1]);
                    }
                }
                list.add(format);
            }
            return list;
        }

        private int[] highProfile() {
            try {
                MediaCodecInfo info = encoderInfo(MediaFormat.MIMETYPE_VIDEO_AVC);
                if (info == null) return null;
                int best = -1;
                for (MediaCodecInfo.CodecProfileLevel level : info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC).profileLevels) {
                    if (level.profile == MediaCodecInfo.CodecProfileLevel.AVCProfileHigh && level.level > best) best = level.level;
                }
                return best > 0 ? new int[] {MediaCodecInfo.CodecProfileLevel.AVCProfileHigh, best} : null;
            } catch (RuntimeException e) {
                return null;
            }
        }

        private MediaCodec configured(boolean surface) throws IOException {
            RuntimeException last = null;
            List<MediaFormat> options = formats(surface);
            for (int i = 0; i < options.size(); i++) {
                MediaCodec codec = plan.codec != null ? MediaCodec.createByCodecName(plan.codec) : MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
                try {
                    codec.configure(options.get(i), null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                    richness = options.size() - 1 - i;
                    return codec;
                } catch (RuntimeException e) {
                    last = e;
                    codec.release();
                }
            }
            if (last != null) throw last;
            throw new IOException("No video encoder");
        }

        private void advanceTo(double at) {
            while (renderer.filmTime() + lastStep * 0.5 < at) {
                float step = renderer.filmStep();
                if (step <= 0f) break;
                lastStep = step;
            }
        }

        private boolean plainLook;

        private void drawFrame(Canvas canvas, boolean clear) {
            float sx = plan.width / (float) film.width, sy = plan.height / (float) film.height;
            canvas.save();
            if (!clear) canvas.drawColor(Color.BLACK);
            canvas.setDrawFilter(sx < 0.999f || sy < 0.999f ? new PaintFlagsDrawFilter(0, Paint.FILTER_BITMAP_FLAG) : null);
            canvas.scale(sx, sy);
            renderer.filmDraw(canvas);
            canvas.setDrawFilter(null);
            canvas.restore();
            drawCredit(canvas);
        }

        private void drawCredit(Canvas canvas) {
            if (credit == null) return;
            float shortSide = Math.min(plan.width, plan.height);
            if (creditFill == null) {
                Typeface face = Typeface.create("sans-serif-medium", Typeface.NORMAL);
                float size = Math.max(9f, shortSide * 0.022f);
                creditFill = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
                creditFill.setTypeface(face);
                creditFill.setTextSize(size);
                creditFill.setTextAlign(Paint.Align.RIGHT);
                creditFill.setColor(0xE6FFFFFF);
                creditEdge = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
                creditEdge.setTypeface(face);
                creditEdge.setTextSize(size);
                creditEdge.setTextAlign(Paint.Align.RIGHT);
                creditEdge.setStyle(Paint.Style.STROKE);
                creditEdge.setStrokeJoin(Paint.Join.ROUND);
                creditEdge.setStrokeWidth(Math.max(1.5f, size * 0.18f));
                creditEdge.setColor(0x8C000000);
            }
            float size = creditFill.getTextSize();
            float margin = Math.round(shortSide * 0.03f);
            float x = plan.width - margin;
            float y = plan.height - margin - creditFill.descent();
            for (int i = credit.length - 1; i >= 0; i--) {
                canvas.drawText(credit[i], x, y, creditEdge);
                canvas.drawText(credit[i], x, y, creditFill);
                y -= size * 1.25f;
            }
        }

        private boolean attempt(boolean gpu, double length, File out, Map<Integer, Future<Pcm>> sounds) throws IOException {
            final int fps = plan.fps;
            final long frames = Math.max(1L, (long) Math.ceil(length * fps) + 1L);
            MediaCodec encoder = configured(gpu);
            Surface input = null;
            MediaMuxer muxer = null;
            Drain drain = null;
            AudioStream audio = plan.sound ? new AudioStream(sounds, cancelled) : null;
            Bitmap frame = null;
            int[] pixels = null;
            Canvas canvas = null;
            boolean posted = false;
            LightView light = null;
            LightFilm film = null;
            try {
                if (gpu) input = encoder.createInputSurface();
                if (gpu && !plainLook && GameView.filmLit(owner, values)) {
                    try {
                        light = new LightView(owner, LightFilm::idle, true);
                        film = new LightFilm(light, input, plan.width, plan.height, true);
                        frame = Bitmap.createBitmap(plan.width, plan.height, Bitmap.Config.ARGB_8888);
                        frame.setDensity(Bitmap.DENSITY_NONE);
                        canvas = new Canvas(frame);
                        canvas.setDensity(Bitmap.DENSITY_NONE);
                    } catch (IOException | RuntimeException | OutOfMemoryError e) {
                        plainLook = true;
                        return false;
                    }
                }
                encoder.start();
                muxer = new MediaMuxer(out.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                if (audio != null) audio.start();
                renderer.filmRestart();
                renderer.filmSetSink(audio != null ? audio.log : null);
                lastStep = 0f;
                renderer.setLight(light);
                if (film != null) {
                    for (int i = 0; i < 6 && !light.lit(); i++) {
                        frame.eraseColor(0);
                        drawFrame(canvas, true);
                        if (!film.draw(null)) break;
                    }
                    if (!light.lit()) {
                        plainLook = true;
                        return false;
                    }
                }
                if (!gpu) {
                    frame = Bitmap.createBitmap(plan.width, plan.height, Bitmap.Config.ARGB_8888);
                    frame.setDensity(Bitmap.DENSITY_NONE);
                    canvas = new Canvas(frame);
                    canvas.setDensity(Bitmap.DENSITY_NONE);
                    pixels = new int[plan.width * plan.height];
                }
                drain = new Drain(encoder, muxer, fps, gpu, audio);
                drain.start();
                renderStarted = System.nanoTime();
                MediaCodec.BufferInfo unused = new MediaCodec.BufferInfo();
                for (long next = 0; next < frames; next++) {
                    if (cancelled.get() || drain.failure != null) break;
                    advanceTo(next / (double) fps);
                    if (film != null) {
                        frame.eraseColor(0);
                        drawFrame(canvas, true);
                        if (!film.draw(frame) || !film.show(next * 1_000_000_000L / fps)) {
                            plainLook = true;
                            return false;
                        }
                        posted = true;
                    } else if (gpu) {
                        Canvas surfaceCanvas = input.lockHardwareCanvas();
                        try {
                            drawFrame(surfaceCanvas, false);
                        } finally {
                            input.unlockCanvasAndPost(surfaceCanvas);
                        }
                        posted = true;
                    } else {
                        int index = -1;
                        for (int wait = 0; wait < 3000 && index < 0 && !cancelled.get() && drain.failure == null; wait++) {
                            index = encoder.dequeueInputBuffer(10000);
                        }
                        if (index < 0) break;
                        drawFrame(canvas, false);
                        frame.getPixels(pixels, 0, plan.width, 0, 0, plan.width, plan.height);
                        Image image = encoder.getInputImage(index);
                        if (image == null) throw new IOException("This phone's video encoder isn't supported");
                        fillImage(image, pixels, plan.width, plan.height);
                        encoder.queueInputBuffer(index, 0, plan.width * plan.height * 3 / 2, next * 1_000_000L / fps, 0);
                    }
                    drain.posted.incrementAndGet();
                    if (audio != null) audio.pump(Math.min(renderer.filmTime(), length));
                    report((next + 1) / (float) frames, "Rendering");
                }
                if (audio != null && !cancelled.get()) audio.finish(length);
                if (gpu) {
                    encoder.signalEndOfInputStream();
                } else {
                    int index = -1;
                    for (int wait = 0; wait < 3000 && index < 0 && drain.failure == null; wait++) index = encoder.dequeueInputBuffer(10000);
                    if (index >= 0) encoder.queueInputBuffer(index, 0, 0, frames * 1_000_000L / fps, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                }
                report(1f, "Finishing");
                drain.finish();
                if (drain.failure != null) throw drain.failure;
                if (cancelled.get()) return true;
                if (!drain.muxing) throw new IOException("The video encoder didn't start");
                hadAudio = drain.withAudio;
                if (gpu && (drain.reordered || drain.written != drain.posted.get())) return false;
                return true;
            } catch (IllegalStateException | UnsupportedOperationException e) {
                if (gpu && !posted && !cancelled.get()) return false;
                throw e;
            } finally {
                renderer.filmSetSink(null);
                renderer.setLight(null);
                if (film != null) film.release();
                if (light != null) light.discard();
                if (drain != null) drain.finish();
                try {
                    encoder.stop();
                } catch (RuntimeException ignored) {
                }
                encoder.release();
                if (input != null) input.release();
                if (audio != null) audio.release();
                if (muxer != null) {
                    try {
                        if (drain != null && drain.muxing) muxer.stop();
                    } catch (RuntimeException ignored) {
                    }
                    muxer.release();
                }
                if (frame != null) frame.recycle();
            }
        }

        private void fillImage(Image image, int[] pixels, int width, int height) throws IOException {
            Image.Plane[] planes = image.getPlanes();
            if (planes.length < 3) throw new IOException("This phone's video encoder isn't supported");
            final ByteBuffer y = planes[0].getBuffer(), u = planes[1].getBuffer(), v = planes[2].getBuffer();
            final int yRow = planes[0].getRowStride(), yPixel = planes[0].getPixelStride();
            final int uRow = planes[1].getRowStride(), uPixel = planes[1].getPixelStride();
            final int vRow = planes[2].getRowStride(), vPixel = planes[2].getPixelStride();
            int parts = pool == null ? 1 : Math.max(1, Math.min(4, height / 64));
            if (parts == 1) {
                fillPlanes(pixels, width, height, y, yRow, yPixel, u, uRow, uPixel, v, vRow, vPixel, 0, height);
                return;
            }
            List<Future<?>> jobs = new ArrayList<>();
            int band = ((height / parts) + 1) & ~1;
            for (int start = 0; start < height; start += band) {
                final int from = start, to = Math.min(height, start + band);
                jobs.add(pool.submit(() -> fillPlanes(pixels, width, height, y.duplicate(), yRow, yPixel, u.duplicate(), uRow, uPixel,
                        v.duplicate(), vRow, vPixel, from, to)));
            }
            for (Future<?> job : jobs) {
                try {
                    job.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Cancelled");
                } catch (java.util.concurrent.ExecutionException e) {
                    throw new IOException("Converting a frame failed", e.getCause());
                }
            }
        }
    }
}

final class LightView extends GLSurfaceView implements GLSurfaceView.Renderer, WorldLight {

    private static final int[] RAY_STEPS = {42, 22, 14, 9};
    private static final int HIGH = 1, LOW = 3;
    private static final float[] SHARE = {1f, 1f, 1f, 0.75f};
    private static final float SHARP_SIDE = 1260f;
    private static final int CHECK_FRAMES = 150;
    private static final int IDLE_FRAMES = 3600;
    private static final int DROPS = 900;
    private static final int SEEN = 8;
    private static final int BOLT_POINTS = 6000, ARC_POINTS = 1400;
    private static final String[] SPRITE_PARTS = {"aUv", "aStep", "aBox", "aRim", "aTint"};
    private static final int[] SPRITE_SIZES = {2, 2, 4, 4, 4};
    private static int rememberedTier = -1, savedTier;
    private static final String KEY_TIER = "lightLevel", KEY_TIER_RUNS = "lightLevelRuns", KEY_TIER_REST = "lightLevelRest";
    private static final int CALM_CHECKS = 6;

    private static final int BACK = 0, GLOW = 1, GLOW_SWAP = 2, HAZE = 3, HAZE_SWAP = 4, WIDE = 5, WIDE_SWAP = 6, RAYS = 7, RAYS_SWAP = 8, VEIL = 9, VEIL_SWAP = 10, FRONT_PAGE = 11, SKY = 12, LAYER = 13, BODY = 14;
    private static final int PAGES = 15;
    private static final int[] SHRINK = {1, 4, 4, 8, 8, 16, 16, 8, 8, 4, 4, 1, 4, 1, 1}, FINE = {1, 4, 4, 8, 8, 16, 16, 4, 4, 4, 4, 1, 3, 1, 1};

    private static final String PRECISE = "#ifdef GL_FRAGMENT_PRECISION_HIGH\n"
            + "precision highp float;\n"
            + "#else\n"
            + "precision mediump float;\n"
            + "#endif\n"
            + "float fall(float high, float low, float x) { return 1.0 - smoothstep(low, high, x); }\n";

    private static final String VERTEX = "attribute vec2 aAt;\n"
            + "varying vec2 v;\n"
            + "void main() {\n"
            + "  v = vec2(aAt.x * 0.5 + 0.5, 0.5 - aAt.y * 0.5);\n"
            + "  gl_Position = vec4(aAt, 0.0, 1.0);\n"
            + "}\n";

    private static final String FRONT = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uFront;\n"
            + "vec4 front(vec2 p) { return texture2D(uFront, vec2(p.x, 1.0 - p.y)); }\n";

    private static final String SPRITE_V = "attribute vec2 aAt;\n"
            + "attribute vec2 aUv;\n"
            + "attribute vec2 aStep;\n"
            + "attribute vec4 aBox;\n"
            + "attribute vec4 aRim;\n"
            + "attribute vec4 aTint;\n"
            + "uniform vec2 uSize;\n"
            + "varying vec2 vUv;\n"
            + "varying vec2 vStep;\n"
            + "varying vec4 vBox;\n"
            + "varying vec4 vRim;\n"
            + "varying vec4 vTint;\n"
            + "void main() {\n"
            + "  vUv = aUv;\n"
            + "  vStep = aStep;\n"
            + "  vBox = aBox;\n"
            + "  vRim = aRim;\n"
            + "  vTint = aTint;\n"
            + "  gl_Position = vec4(aAt.x / uSize.x * 2.0 - 1.0, 1.0 - aAt.y / uSize.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String SPRITE_F = PRECISE
            + "varying vec2 vUv;\n"
            + "varying vec2 vStep;\n"
            + "varying vec4 vBox;\n"
            + "varying vec4 vRim;\n"
            + "varying vec4 vTint;\n"
            + "uniform sampler2D uArt;\n"
            + "uniform vec2 uArtSize;\n"
            + "uniform float uTinted;\n"
            + "uniform mat4 uTurn;\n"
            + "uniform vec4 uLift;\n"
            + "void main() {\n"
            + "  vec2 s = floor(vUv + 0.5);\n"
            + "  vec2 t = clamp(s + clamp((vUv - s) / vStep, -0.5, 0.5), vBox.xy, vBox.zw);\n"
            + "  vec4 c = texture2D(uArt, t / uArtSize);\n"
            + "  if (uTinted > 0.5) {\n"
            + "    vec4 plain = vec4(c.rgb / max(c.a, 0.004), c.a);\n"
            + "    plain = clamp(uTurn * plain + uLift, 0.0, 1.0);\n"
            + "    c = vec4(plain.rgb * plain.a, plain.a);\n"
            + "  }\n"
            + "  vec2 inside = clamp(vRim.zw - abs(vRim.xy) + 0.5, 0.0, 1.0);\n"
            + "  gl_FragColor = c * vTint * inside.x * inside.y;\n"
            + "}\n";

    private static final String PLAIN = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uArt;\n"
            + "vec4 art(vec2 p) { return texture2D(uArt, vec2(p.x, 1.0 - p.y)); }\n";

    private static final String BACKDROP = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uArt;\n"
            + "uniform sampler2D uSky;\n"
            + "uniform vec2 uSize;\n"
            + "uniform vec2 uGrid;\n"
            + "uniform vec2 uFine;\n"
            + "uniform float uCrest;\n"
            + "uniform float uTile;\n"
            + "uniform float uScroll;\n"
            + "uniform float uDepth;\n"
            + "uniform float uLook;\n"
            + "uniform vec2 uSun;\n"
            + "uniform vec2 uSunArt;\n"
            + "uniform float uDisk;\n"
            + "uniform vec3 uWarm;\n"
            + "uniform vec3 uFog;\n"
            + "uniform vec3 uTop;\n"
            + "uniform float uFlat;\n"
            + "uniform float uPower;\n"
            + "uniform float uNight;\n"
            + "uniform float uDim;\n"
            + "uniform float uStorm;\n"
            + "uniform float uWet;\n"
            + "uniform float uFlash;\n"
            + "uniform vec2 uStrike;\n"
            + "uniform float uTime;\n"
            + "uniform float uGain;\n"
            + "uniform float uSunny;\n"
            + "uniform float uSunSize;\n"
            + "uniform float uPile;\n"
            + "uniform float uHazy;\n"
            + "uniform float uClouds;\n"
            + "uniform vec2 uGround;\n"
            + "const vec3 SPARK = vec3(0.74, 0.84, 1.0);\n"
            + "uniform float uAiry;\n"
            + "uniform float uLow;\n"
            + "uniform vec4 uBand;\n"
            + "uniform float uStars;\n"
            + "uniform float uBandX;\n"
            + "#ifdef TWIN\n"
            + "uniform sampler2D uArt2;\n"
            + "uniform float uTwin;\n"
            + "#endif\n"
            + "float speck(vec2 p) {\n"
            + "  vec3 h = fract(vec3(p.xyx) * 0.1031);\n"
            + "  h += dot(h, h.yzx + 33.33);\n"
            + "  return fract((h.x + h.y) * h.z);\n"
            + "}\n"
            + "vec4 layer(float k, vec2 a) {\n"
            + "  vec2 t = vec2(mod(a.x, uGrid.x), clamp(a.y, 0.5, uGrid.y - 0.5));\n"
            + "  vec2 s = floor(t + 0.5);\n"
            + "  t = s + clamp((t - s) / uFine, -0.5, 0.5);\n"
            + "  float wide = uGrid.x + 2.0;\n"
            + "  vec2 spot = vec2((k * wide + 1.0 + t.x) / (wide * 6.0), t.y / uGrid.y);\n"
            + "#ifdef TWIN\n"
            + "  return mix(texture2D(uArt, spot), texture2D(uArt2, spot), uTwin);\n"
            + "#else\n"
            + "  return texture2D(uArt, spot);\n"
            + "#endif\n"
            + "}\n"
            + "float light(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\n"
            + "vec2 place(vec2 q, float k) {\n"
            + "  float speed = k < 2.5 ? 0.42 : k < 3.5 ? 0.85 : k < 4.5 ? 1.35 : 2.1;\n"
            + "  float rise = k < 2.5 ? 1.2 : k < 3.5 ? 2.6 : k < 4.5 ? 4.4 : 7.2;\n"
            + "  float drift = k < 2.5 ? uTime * uTile * 0.006 : 0.0;\n"
            + "  float x = (q.x + uScroll * mix(k > 4.5 ? 2.0 : 1.0, speed, uDepth) + drift) / uTile * uGrid.x;\n"
            + "  float y = q.y / uSize.y * uGrid.y + (uLook * rise + (k - 3.0) * 0.6) * uDepth * uGrid.y / 256.0;\n"
            + "  return vec2(x, y);\n"
            + "}\n"
            + "void main() {\n"
            + "  vec2 p = v * uSize;\n"
            + "  if (uGround.y < 0.0) p.y = uSize.y - p.y;\n"
            + "  vec2 sun = uSun * uSize;\n"
            + "  float cell = uSize.y / uGrid.y;\n"
            + "  vec2 sunward = sun - p;\n"
            + "  float fromSun = length(sunward) / uSize.y;\n"
            + "  vec2 toSun = sunward / max(length(sunward), 1.0);\n"
            + "  float high = clamp(p.y / (uSize.y * 0.78), 0.0, 1.0);\n"
            + "  float aura = exp(-fromSun * 3.2) * uPower;\n"
            + "  vec3 base = layer(0.0, vec2(p.x / uTile * uGrid.x + uScroll * 0.05 / uTile * uGrid.x, p.y / cell)).rgb;\n"
            + "  vec3 open = mix(uTop, uFog, high * sqrt(high));\n"
            + "  vec3 sky = mix(base, open, uFlat);\n"
            + "  if (uNight * (1.0 - uStorm) > 0.01) {\n"
            + "    float spark = (light(base) - light(uFog) * 0.8) * (1.0 - uFlat) * uNight * (1.0 - uStorm);\n"
            + "    sky *= 1.0 + max(spark, 0.0) * (0.5 + 0.5 * sin(uTime * 2.3 + p.x * 0.31 + p.y * 0.17));\n"
            + "#ifndef TWIN\n"
            + "    sky += base.r * uFlat * uNight * (1.0 - uStorm) * vec3(0.85, 0.95, 1.0) * (0.55 + 0.45 * sin(uTime * 1.7 + p.x * 0.23 + p.y * 0.41));\n"
            + "#endif\n"
            + "  }\n"
            + "  if (uFlat > 0.5 && uBand.a > 0.002) {\n"
            + "    float along_ = (v.x - uBandX) * uSize.x / uSize.y;\n"
            + "    float up_ = (0.66 - p.y / uSize.y);\n"
            + "    float rim_ = exp(-up_ * up_ * 26.0) * (0.34 + 0.66 * exp(-along_ * along_ * 3.2));\n"
            + "    float veil_ = exp(-pow(up_ - 0.24, 2.0) * 30.0) * (0.30 + 0.70 * exp(-along_ * along_ * 1.6));\n"
            + "    sky = mix(sky, uBand.rgb, clamp(rim_ * uBand.a * 0.92, 0.0, 0.92));\n"
            + "    sky = mix(sky, mix(uBand.rgb, vec3(0.72, 0.34, 0.62), 0.62), veil_ * uBand.a * 0.42);\n"
            + "  }\n"
            + "  sky *= mix(vec3(1.0), vec3(0.50, 0.56, 0.74), uDim);\n"
            + "  if (uFlat > 0.5 && uStars > 0.01) {\n"
            + "    float rise_ = smoothstep(0.62, 0.30, p.y / uSize.y) * uStars;\n"
            + "    vec2 g = vec2(p.x + uScroll * 0.03 * uDepth, p.y) / (uSize.y / 512.0);\n"
            + "    for (int i = 0; i < 2; i++) {\n"
            + "      float cell_ = i == 0 ? 17.0 : 41.0;\n"
            + "      vec2 id = floor(g / cell_);\n"
            + "      float roll = speck(id + float(i) * 7.3);\n"
            + "      if (roll > (i == 0 ? 0.62 : 0.58)) {\n"
            + "        vec2 at_ = (vec2(speck(id + 3.1), speck(id + 9.7)) * 0.7 + 0.15) * cell_;\n"
            + "        vec2 off_ = abs(g - id * cell_ - at_);\n"
            + "        float twinkle = 0.55 + 0.45 * sin(uTime * (1.1 + 2.6 * speck(id + 5.5)) + roll * 60.0);\n"
            + "        float dot_ = i == 0 ? fall(0.95, 0.45, max(off_.x, off_.y)) * 0.55\n"
            + "            : max(fall(1.15, 0.6, max(off_.x, off_.y)), fall(3.4, 0.5, off_.x + off_.y) * 0.32 * twinkle) * 0.95;\n"
            + "        vec3 hue_ = mix(vec3(0.70, 0.84, 1.0), vec3(1.0, 0.90, 0.72), speck(id + 1.9));\n"
            + "        sky += hue_ * dot_ * rise_ * (0.35 + 0.65 * twinkle);\n"
            + "      }\n"
            + "    }\n"
            + "    float slot_ = floor(uTime / 11.0), part_ = fract(uTime / 11.0) * 11.0;\n"
            + "    if (part_ < 0.9) {\n"
            + "      vec2 from_ = vec2(0.25 + 0.75 * speck(vec2(slot_, 2.0)), 0.04 + 0.22 * speck(vec2(slot_, 5.0)));\n"
            + "      vec2 go_ = normalize(vec2(-1.0, 0.30 + 0.30 * speck(vec2(slot_, 8.0))));\n"
            + "      vec2 here_ = vec2(v.x * uSize.x / uSize.y - from_.x * uSize.x / uSize.y, p.y / uSize.y - from_.y) - go_ * part_ * 0.42;\n"
            + "      float back__ = -dot(here_, go_), side_ = abs(dot(here_, vec2(-go_.y, go_.x)));\n"
            + "      float tail_ = step(0.0, back__) * exp(-back__ * 17.0) * fall(0.0021, 0.0004, side_) * sin(part_ / 0.9 * 3.1416);\n"
            + "      sky += vec3(0.86, 0.94, 1.0) * tail_ * rise_ * 0.9;\n"
            + "    }\n"
            + "  }\n"
            + "  sky = mix(sky, vec3(light(sky)) * vec3(0.27, 0.33, 0.42) + sky * 0.07, uStorm);\n"
            + "  sky = mix(sky, vec3(light(sky)) * vec3(0.86, 0.95, 1.02), uWet * 0.78 * (1.0 - uStorm));\n"
            + "  float calm = 1.0 - uWet * 0.8;\n"
            + "  float clear = 1.0;\n"
            + "  vec4 orb = vec4(0.0);\n"
            + "  vec2 near_ = vec2((p.x - sun.x) / uTile * uGrid.x, (p.y - sun.y) / cell) / uSunSize + uSunArt;\n"
            + "  if (near_.x > 0.0 && near_.x < uGrid.x && near_.y > 0.0) orb = layer(1.0, near_);\n"
            + "  sky = mix(sky, orb.rgb * (0.94 + mix(0.12, 0.45, uGain) * uPower) * mix(vec3(1.0), vec3(0.4), uStorm), orb.a);\n"
            + "  float disk = fall(0.0372 * uSunSize, 0.0348 * uSunSize, fromSun) * uDisk * (1.0 - uWet * 0.92);\n"
            + "  sky = mix(sky, mix(uWarm, vec3(1.0), 0.45) * mix(1.02, 1.35, uGain) * (0.70 + 0.30 * uSunny) * (1.0 - 0.07 * smoothstep(0.012, 0.037, fromSun / uSunSize) * (1.0 - uNight)), disk);\n"
            + "  if (disk > 0.01 && uNight > 0.3 && uFlat > 0.5) {\n"
            + "    vec2 m = -sunward / uSize.y / (0.036 * uSunSize);\n"
            + "    float seas = fall(0.42, 0.20, length(m - vec2(-0.30, -0.26))) + fall(0.34, 0.16, length(m - vec2(0.22, -0.38))) * 0.8 + fall(0.30, 0.12, length(m - vec2(0.34, 0.16)))\n"
            + "        + fall(0.26, 0.10, length(m - vec2(-0.22, 0.34))) * 0.9 + fall(0.16, 0.06, length(m - vec2(0.02, 0.02))) * 0.6 + fall(0.12, 0.05, length(m - vec2(-0.58, 0.12))) * 0.7;\n"
            + "    float round_ = sqrt(max(0.0, 1.0 - dot(m, m)));\n"
            + "    sky = mix(sky, vec3(0.84, 0.88, 0.94) * (1.0 - 0.26 * min(seas, 1.0)) * (0.80 + 0.20 * round_), disk * uNight);\n"
            + "  }\n"
            + "  vec4 puff = texture2D(uSky, vec2(v.x, 1.0 - v.y));\n"
            + "  float hide = 1.0 - orb.a * (1.0 - max(uStorm, uWet * 0.8)) * 0.6;\n"
            + "  sky = sky * (1.0 - puff.a * hide) + puff.rgb * hide;\n"
            + "  clear = 1.0 - puff.a * 0.75;\n"
            + "  sky += SPARK * uFlash * 0.20;\n"
            + "  vec4 hit = vec4(0.0);\n"
            + "  float depth = 0.0;\n"
            + "  vec2 at = vec2(0.0);\n"
            + "  if (p.y > uCrest) {\n"
            + "    for (int i = 0; i < 4; i++) {\n"
            + "      if (hit.a < 0.98) {\n"
            + "        float k = 5.0 - float(i);\n"
            + "        vec2 a = place(p, k);\n"
            + "        vec4 c = layer(k, a);\n"
            + "        if (depth < 0.5 && c.a > 0.02) { depth = k; at = a; }\n"
            + "        hit += c * (1.0 - hit.a);\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
            + "  vec3 c = sky;\n"
            + "  if (hit.a > 0.02) {\n"
            + "    float cover = hit.a;\n"
            + "    hit.rgb /= cover;\n"
            + "    vec2 dir = toSun * uGrid.y / 256.0;\n"
            + "    float a = 0.0, b = 0.0, d = 0.0;\n"
            + "    float shone = smoothstep(0.02, 0.06, uPower * calm);\n"
            + "    if (shone > 0.0) {\n"
            + "      a = layer(depth, at + dir * 1.5).a * shone;\n"
            + "      b = layer(depth, at + dir * 4.5).a * shone;\n"
            + "      d = layer(depth, at + dir * 10.0).a * shone;\n"
            + "    }\n"
            + "    float up = layer(depth, at + vec2(0.0, -3.0) * uGrid.y / 256.0).a;\n"
            + "    float thick = a * 0.30 + b * 0.35 + d * 0.35;\n"
            + "    float lit = 1.0 - thick;\n"
            + "    vec3 ambient = mix(vec3(0.60, 0.67, 0.78), vec3(0.42, 0.50, 0.70), uDim);\n"
            + "    ambient = mix(ambient, vec3(0.95, 0.93, 0.98), uAiry * (1.0 - uDim));\n"
            + "    ambient *= mix(1.0, 0.40, uStorm) * mix(1.0, 0.80, uWet);\n"
            + "    ambient *= mix(vec3(1.0), vec3(1.12, 0.84, 0.86), uLow * 0.75);\n"
            + "    vec3 key = uWarm * uPower * calm * mix(0.55, 0.45, uNight);\n"
            + "    c = hit.rgb * (ambient + key * (0.18 + mix(0.72, 0.95, uGain) * lit));\n"
            + "    c += (hit.rgb * 0.5 + 0.2) * uWarm * (1.0 - a) * uPower * calm * mix(0.18, 0.34, uGain);\n"
            + "    c *= 0.90 + 0.14 * (1.0 - up);\n"
            + "    if (uPile > 0.01) {\n"
            + "      float under_ = layer(depth, at + vec2(0.0, -7.0) * uGrid.y / 256.0).a;\n"
            + "      float lump = 0.5 + 0.5 * sin(at.x * 0.9 + depth * 2.0) * sin(at.x * 0.37);\n"
            + "      float cap = clamp((1.0 - up) + (1.0 - under_) * smoothstep(0.25, 0.75, uPile * (0.55 + 0.6 * lump)), 0.0, 1.0) * smoothstep(0.02, 0.30, uPile);\n"
            + "      vec3 white = mix(vec3(0.95, 0.97, 1.0), vec3(0.50, 0.60, 0.82), uDim) * (0.74 + 0.30 * lit * uPower);\n"
            + "      c = mix(c, white, max(cap * 0.94, uPile * 0.30));\n"
            + "    }\n"
            + "    float lamp = smoothstep(0.16, 0.42, hit.r - hit.b) * smoothstep(0.55, 0.85, hit.r) * max(uNight, uStorm * 0.8);\n"
            + "    c = mix(c, hit.rgb * 1.25, lamp * 0.85);\n"
            + "    float far = (5.0 - depth) / 3.0;\n"
            + "    float sink = smoothstep(0.52, 0.86, p.y / uSize.y);\n"
            + "    float mist = clamp((far * (0.05 + 0.27 * sink) + uWet * (0.10 + 0.24 * far)) * uHazy + max(uHazy - 1.0, 0.0) * 0.28 * (0.35 + far), 0.0, 0.88);\n"
            + "    vec3 air = mix(uFog, uWarm, clamp(aura * 0.9, 0.0, 0.7)) * mix(vec3(1.0), vec3(0.48, 0.54, 0.72), uDim);\n"
            + "    air = mix(air, vec3(0.13, 0.155, 0.205), uStorm);\n"
            + "    air = mix(air, vec3(light(air)) * vec3(0.86, 0.93, 1.0), uWet * 0.6 * (1.0 - uStorm));\n"
            + "    c = mix(c, air + SPARK * uFlash * 0.35, mist * (1.0 - lamp * 0.7));\n"
            + "    if (uFlash > 0.002) {\n"
            + "    vec2 bolt = (uStrike * uSize - p) / uSize.y;\n"
            + "    float edge = 1.0 - layer(depth, at + normalize(bolt + vec2(0.0, -0.6)) * 1.6 * uGrid.y / 256.0).a;\n"
            + "    c += (hit.rgb * 0.95 + 0.10) * SPARK * uFlash * (0.62 + 1.6 * edge) * exp(-length(bolt) * 0.55);\n"
            + "    }\n"
            + "    c = mix(sky, c, cover);\n"
            + "    clear *= 1.0 - cover;\n"
            + "  }\n"
            + "  gl_FragColor = vec4(clamp(c, 0.0, 1.0), clear * 0.9 + 0.05);\n"
            + "}\n";

    private static final String CLOUDS = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uNoise;\n"
            + "uniform vec2 uSize;\n"
            + "uniform float uScroll;\n"
            + "uniform float uDepth;\n"
            + "uniform float uLook;\n"
            + "uniform vec2 uSun;\n"
            + "uniform vec3 uWarm;\n"
            + "uniform vec3 uFog;\n"
            + "uniform vec3 uTop;\n"
            + "uniform float uPower;\n"
            + "uniform float uNight;\n"
            + "uniform float uDim;\n"
            + "uniform float uStorm;\n"
            + "uniform float uWet;\n"
            + "uniform float uFlash;\n"
            + "uniform vec2 uStrike;\n"
            + "uniform float uTime;\n"
            + "uniform float uClouds;\n"
            + "uniform float uGain;\n"
            + "uniform float uSunny;\n"
            + "uniform float uPuffs;\n"
            + "uniform float uLow;\n"
            + "uniform vec4 uBand;\n"
            + "uniform vec2 uGround;\n"
            + "const vec3 SPARK = vec3(0.74, 0.84, 1.0);\n"
            + "float light(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\n"
            + "float cover(vec2 q, float t) {\n"
            + "  float big = texture2D(uNoise, q * 0.42 + vec2(t * 0.010, 0.0)).r;\n"
            + "  float fine = texture2D(uNoise, q * 1.35 + vec2(t * 0.021, t * 0.004)).g;\n"
            + "  return big * 0.68 + fine * 0.32;\n"
            + "}\n"
            + "float heap(vec2 w, vec2 bend, float t) {\n"
            + "  float big = texture2D(uNoise, w * 0.36 + bend * 0.30 + vec2(t * 0.0075, 0.0)).r;\n"
            + "  float mid = texture2D(uNoise, w * 0.92 - bend * 0.42 + vec2(t * 0.0120, t * 0.0020)).g;\n"
            + "  float fine = texture2D(uNoise, w * 2.30 + bend * 0.60 + vec2(t * 0.0190, 0.0)).g;\n"
            + "  return big * 0.60 + (1.0 - abs(mid * 2.0 - 1.0)) * 0.30 + (1.0 - abs(fine * 2.0 - 1.0)) * 0.13;\n"
            + "}\n"
            + "void main() {\n"
            + "  vec2 p = v * uSize;\n"
            + "  if (uGround.y < 0.0) p.y = uSize.y - p.y;\n"
            + "  vec2 sunward = uSun * uSize - p;\n"
            + "  float fromSun = length(sunward) / uSize.y;\n"
            + "  vec2 toSun = sunward / max(length(sunward), 1.0);\n"
            + "  float high = clamp(p.y / (uSize.y * 0.78), 0.0, 1.0);\n"
            + "  float calm = 1.0 - uWet * 0.8;\n"
            + "  vec3 sky = mix(uTop, uFog, high * sqrt(high)) * mix(vec3(1.0), vec3(0.50, 0.56, 0.74), uDim);\n"
            + "  vec2 q = vec2(p.x + uScroll * 0.16 * uDepth, p.y + uLook * uDepth * uSize.y * 0.003) / uSize.y;\n"
            + "  vec2 c = vec2(q.x, q.y * (1.0 + 1.6 * high) * 1.5);\n"
            + "  float t = uTime;\n"
            + "  float edge = mix(mix(0.53, 0.44, uWet), 0.24, uStorm) + 0.10 * abs(high - 0.38) * (1.0 - uStorm) - (uPuffs - 1.0) * 0.17 * (1.0 - uStorm);\n"
            + "  float d = cover(c, t);\n"
            + "  float mass = smoothstep(edge, edge + mix(0.16, 0.42, uStorm), d) * uClouds;\n"
            + "  float heavy = max(uStorm, uWet * 0.86) * uClouds;\n"
            + "  float ahead = smoothstep(edge, edge + 0.34, cover(c + toSun * vec2(0.055, 0.075), t));\n"
            + "  float over = smoothstep(edge, edge + 0.34, cover(c + vec2(0.0, -0.10), t));\n"
            + "  float glow = 1.0 - 0.62 * ahead - 0.18 * over;\n"
            + "  float fold = clamp((cover(c * 1.9 + 0.37, t * 1.4) - 0.34) * 2.6, 0.0, 1.0);\n"
            + "  glow = mix(glow, clamp(glow * 0.45 + fold * 0.72 - d * 0.10, 0.0, 1.0), heavy);\n"
            + "  mass = mix(mass, 1.0, heavy);\n"
            + "  vec3 lit = mix(vec3(1.0), uWarm, 0.30) * (0.86 + 0.12 * uPower);\n"
            + "  vec3 dark = mix(sky, uFog, 0.45) * 0.78;\n"
            + "  lit = mix(lit, uTop * 0.8 + uWarm * 0.32, uNight);\n"
            + "  dark = mix(dark, uTop * 0.45, uNight);\n"
            + "  if (uLow > 0.01) {\n"
            + "    float warm_ = uLow * (0.45 + 0.55 * exp(-fromSun * 1.5));\n"
            + "    lit = mix(lit, mix(uBand.rgb, vec3(1.0, 0.86, 0.66), 0.35) * 1.05, warm_);\n"
            + "    dark = mix(dark, mix(uTop, vec3(0.50, 0.27, 0.42), 0.62) * 0.86, uLow * 0.80);\n"
            + "  }\n"
            + "  vec3 puff = mix(dark, lit, clamp(glow, 0.0, 1.0));\n"
            + "  puff += uWarm * exp(-fromSun * 6.0) * (1.0 - mass) * 0.35 * uPower * calm;\n"
            + "  float fluff = d * glow;\n"
            + "  if (uStorm > 0.01) {\n"
            + "    vec2 w = vec2(q.x, q.y * (0.95 + 1.5 * high * high) * 1.25);\n"
            + "    vec2 bend = texture2D(uNoise, w * 0.34 + vec2(t * 0.0040, -t * 0.0016)).rg - 0.5;\n"
            + "    vec2 beam = normalize(toSun + vec2(0.0, -0.9)) * 0.045;\n"
            + "    float h0 = heap(w, bend, t), h1 = heap(w + beam, bend, t), h2 = heap(w + beam * 2.6, bend, t);\n"
            + "    float relief = clamp(0.46 + (h0 - h1) * 3.1 + (h0 - h2) * 1.9, 0.0, 1.0);\n"
            + "    float body = smoothstep(0.20, 0.86, h0);\n"
            + "    float shade = clamp(relief * (0.34 + 0.80 * body) + 0.05, 0.0, 1.0);\n"
            + "    vec3 night_ = mix(vec3(0.020, 0.026, 0.044), vec3(0.235, 0.270, 0.365), shade * shade * (1.35 - 0.35 * shade));\n"
            + "    vec3 day_ = mix(vec3(0.075, 0.090, 0.120), vec3(0.420, 0.470, 0.560), shade * (0.45 + 0.55 * shade));\n"
            + "    vec3 gloom = mix(day_, night_, uNight);\n"
            + "    gloom *= mix(0.74, 1.14, smoothstep(0.0, 0.55, high));\n"
            + "    gloom += uWarm * exp(-fromSun * 4.4) * (1.0 - body) * 0.16 * mix(0.6, 1.0, uNight);\n"
            + "    float shaft = texture2D(uNoise, vec2(w.x * 1.7 + high * 0.10, high * 0.055 - t * 0.010)).g;\n"
            + "    float under = smoothstep(0.42, 0.98, high);\n"
            + "    gloom = mix(gloom, mix(vec3(0.185, 0.215, 0.250), vec3(0.062, 0.076, 0.105), uNight), under * (0.30 + 0.62 * smoothstep(0.36, 0.72, shaft)));\n"
            + "    gloom += vec3(0.100, 0.066, 0.034) * uNight * under * under * (0.35 + 0.65 * body) * 0.55;\n"
            + "    puff = mix(puff, gloom, uStorm);\n"
            + "    fluff = mix(fluff, 0.10 + 0.95 * relief * (0.35 + 0.65 * body), uStorm);\n"
            + "  }\n"
            + "  vec3 dull = mix(vec3(0.36, 0.43, 0.50), vec3(0.80, 0.86, 0.90), clamp(glow * 1.1 + 0.16 * high, 0.0, 1.0)) * mix(vec3(1.0), vec3(0.25, 0.30, 0.42), max(uNight, uDim));\n"
            + "  puff = mix(puff, dull, uWet * 0.86 * (1.0 - uStorm));\n"
            + "  float strike = length((p - uStrike * uSize) / uSize.y * vec2(1.0, 0.8));\n"
            + "  vec3 burst = SPARK * vec3(0.86, 0.94, 1.0) * uFlash * (0.34 + 1.45 * exp(-strike * 3.2)) * (0.26 + 1.05 * fluff);\n"
            + "  puff += burst * clamp(1.10 - light(puff), 0.32, 1.0);\n"
            + "  float low = 1.0 - smoothstep(0.62, 0.95, high) * (1.0 - max(uStorm * 0.75, uWet * 0.55));\n"
            + "  mass *= low * mix(0.88, 0.97, uStorm);\n"
            + "  vec3 halo = uWarm * (exp(-fromSun * 3.2) * mix(0.085, 0.17, uGain) + exp(-fromSun * 13.0) * mix(0.22, 0.42, uGain) + exp(-fromSun * 21.0) * 0.55 * (1.0 - uGain)) * uPower * calm;\n"
            + "  halo *= uSunny * clamp(1.35 - light(sky) * 1.10 + exp(-fromSun * 9.0) * 0.4, 0.2, 1.0) * (1.0 - mass * 0.8);\n"
            + "  float grain = (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5) / 200.0;\n"
            + "  gl_FragColor = vec4(clamp(puff, 0.0, 1.0) * mass + halo + grain, mass);\n"
            + "}\n";

    private static final String DROP_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "varying vec2 v;\n"
            + "varying vec4 vDrop;\n"
            + "void main() {\n"
            + "  v = aAt / uSize;\n"
            + "  vDrop = aSeed;\n"
            + "  gl_Position = vec4(v.x * 2.0 - 1.0, 1.0 - v.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String BRIGHT = FRONT
            + "uniform sampler2D uBack;\n"
            + "uniform float uKnee;\n"
            + "void main() {\n"
            + "  vec4 f = front(v);\n"
            + "  vec3 b = texture2D(uBack, vec2(v.x, 1.0 - v.y)).rgb;\n"
            + "  float top = max(f.r, max(f.g, f.b));\n"
            + "  vec3 own = f.rgb * smoothstep(uKnee + 0.06, 1.0, top * 0.72 + max(f.r - f.b, 0.0) * 0.20);\n"
            + "  top = max(b.r, max(b.g, b.b));\n"
            + "  vec3 far = b * smoothstep(uKnee, 1.0, top * 0.80 + max(b.r - b.b, 0.0) * 0.28);\n"
            + "  gl_FragColor = vec4(own + far * (1.0 - f.a), 1.0 - f.a);\n"
            + "}\n";

    private static final String SMOOTH = PLAIN
            + "uniform vec2 uStep;\n"
            + "void main() {\n"
            + "  vec4 c = art(v) * 0.2270270;\n"
            + "  c += (art(v + uStep * 1.3846154) + art(v - uStep * 1.3846154)) * 0.3162162;\n"
            + "  c += (art(v + uStep * 3.2307692) + art(v - uStep * 3.2307692)) * 0.0702703;\n"
            + "  gl_FragColor = c;\n"
            + "}\n";

    private static final String BEAMS = PLAIN
            + "uniform sampler2D uBack;\n"
            + "uniform vec2 uSun;\n"
            + "uniform vec2 uShape;\n"
            + "uniform float uShift;\n"
            + "void main() {\n"
            + "  vec2 to = (uSun - v) * 0.92 / float(STEPS);\n"
            + "  vec3 h = fract(vec3(floor(v * uShape).xyx) * 0.1031);\n"
            + "  h += dot(h, h.yzx + 33.33);\n"
            + "  float grain = fract((h.x + h.y) * h.z);\n"
            + "  vec2 at = v + to * grain;\n"
            + "  float sum = 0.0;\n"
            + "  float weight = 1.0;\n"
            + "  float total = 0.0;\n"
            + "  for (int i = 0; i < STEPS; i++) {\n"
            + "    vec2 q = clamp(at, 0.002, 0.998);\n"
            + "    vec4 b = texture2D(uBack, vec2(q.x, 1.0 - q.y));\n"
            + "    sum += art(q).a * b.a * weight;\n"
            + "    total += weight;\n"
            + "    weight *= 0.95;\n"
            + "    at += to;\n"
            + "  }\n"
            + "  vec2 away = (v - uSun) * uShape / uShape.y;\n"
            + "  float angle = atan(away.y, away.x);\n"
            + "  float fans = 0.74 + 0.15 * sin(angle * 11.0 + uShift) + 0.11 * sin(angle * 23.0 - uShift * 1.7);\n"
            + "  float open = sum / total;\n"
            + "  gl_FragColor = vec4(vec3(open * open * fans * exp(-dot(away, away) * 1.25)), 1.0);\n"
            + "}\n";

    private static final String FINISH = FRONT
            + "uniform sampler2D uBack;\n"
            + "uniform sampler2D uGlow;\n"
            + "uniform vec2 uSize;\n"
            + "uniform float uUnit;\n"
            + "uniform vec2 uSun;\n"
            + "uniform mediump vec3 uWarm;\n"
            + "uniform mediump float uPower;\n"
            + "uniform mediump float uNight;\n"
            + "uniform mediump float uStorm;\n"
            + "uniform mediump float uWet;\n"
            + "uniform mediump float uFlash;\n"
            + "uniform vec2 uStrike;\n"
            + "uniform float uTime;\n"
            + "uniform float uScroll;\n"
            + "uniform vec4 uPipe[PIPES];\n"
            + "uniform float uMany;\n"
            + "uniform vec2 uHeadSize;\n"
            + "uniform vec3 uBird;\n"
            + "uniform vec2 uGround;\n"
            + "uniform mediump vec4 uMix;\n"
            + "uniform mediump vec4 uGrade;\n"
            + "uniform mediump float uLamp;\n"
            + "uniform mediump float uGain;\n"
            + "uniform vec4 uBlast;\n"
            + "uniform float uPile;\n"
            + "uniform sampler2D uDrift;\n"
            + "uniform float uRow[PIPES];\n"
            + "uniform float uGrain[PIPES];\n"
            + "uniform vec3 uField;\n"
            + "uniform mediump float uLow;\n"
            + "uniform sampler2D uBody;\n"
            + "const mediump vec3 SPARK = vec3(0.74, 0.84, 1.0);\n"
            + "mediump vec4 back(vec2 p) { return texture2D(uBack, vec2(p.x, 1.0 - p.y)); }\n"
            + "uniform vec4 uBox;\n"
            + "float bodyAt(vec2 p) {\n"
            + "  vec2 b = (vec2(p.x, 1.0 - p.y) - uBox.xy) * uBox.zw;\n"
            + "  if (b.x < 0.0 || b.y < 0.0 || b.x > 1.0 || b.y > 1.0) return 0.0;\n"
            + "  return texture2D(uBody, b).a;\n"
            + "}\n"
            + "mediump float light(mediump vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\n"
            + "uniform sampler2D uNoise;\n"
            + "float noise(vec2 p) {\n"
            + "  vec3 h = fract(vec3(p.xyx) * 0.1031);\n"
            + "  h += dot(h, h.yzx + 33.33);\n"
            + "  return fract((h.x + h.y) * h.z);\n"
            + "}\n"
            + "float cloth(vec2 p) { return texture2D(uNoise, p * 0.015625).b; }\n"
            + "#ifdef DROP\n"
            + "varying vec4 vDrop;\n"
            + "#endif\n"
            + "#ifdef SOAK\n"
            + "vec4 lots(vec2 p) {\n"
            + "  vec4 h = fract(vec4(p.xyxy) * vec4(0.1031, 0.1030, 0.0973, 0.1099));\n"
            + "  h += dot(h, h.wzxy + 33.33);\n"
            + "  return fract((h.xxyz + h.yzzw) * h.zywx);\n"
            + "}\n"
            + "vec4 rivulet(vec2 q, float wide, float seed, float t, float rare) {\n"
            + "  float lane = floor(q.x / wide);\n"
            + "  vec4 luck = lots(vec2(lane, seed));\n"
            + "  if (luck.w < rare) return vec4(0.0);\n"
            + "  float a = luck.x, b = luck.y, c = luck.z;\n"
            + "  float sway = sin(q.y * (0.040 + 0.030 * b) + a * 40.0) + 0.5 * sin(q.y * 0.125 + b * 30.0);\n"
            + "  float x = q.x / wide - lane - 0.5 - (a - 0.5) * 0.30 - sway * 0.10;\n"
            + "  float span = mix(52.0, 128.0, c);\n"
            + "  float z = fract(q.y / span - t * (0.62 + 0.62 * a) + b * 9.0 + 0.07 * sin(t * 2.3 + a * 20.0));\n"
            + "  float tail = smoothstep(0.04, 0.88, z);\n"
            + "  float down = (z - 0.915) * span / 3.0;\n"
            + "  float knob = exp(-down * down);\n"
            + "  float thick = mix(0.07, 0.155, tail) + 0.15 * knob;\n"
            + "  float shape = fall(thick, thick * 0.35, abs(x));\n"
            + "  shape *= (0.16 + 0.84 * tail * tail) * fall(0.972, 0.94, z);\n"
            + "  return vec4(clamp(x / thick, -1.0, 1.0), clamp(down, -1.0, 1.0) * knob, shape, knob);\n"
            + "}\n"
            + "#endif\n"
            + "void main() {\n"
            + "  vec2 s = v;\n"
            + "  vec2 p = v * uSize;\n"
            + "  vec2 one = 1.0 / uSize;\n"
            + "  float bead_ = 0.0;\n"
            + "  float gleam = 0.0;\n"
            + "  float onPipe = 0.0;\n"
            + "  float ring = 0.0;\n"
            + "  float burst = 0.0;\n"
            + "  if (uBlast.w > 0.0) {\n"
            + "    vec2 off = (p - uBlast.xy) / uSize.y;\n"
            + "    float r = length(off);\n"
            + "    float life = max(0.0, 1.0 - uBlast.z / 0.85);\n"
            + "    float front_ = (r - 0.05 - 1.35 * (1.0 - exp(-uBlast.z * 2.2))) / 0.055;\n"
            + "    ring = exp(-front_ * front_) * life * life * min(1.0, uBlast.w);\n"
            + "    burst = (exp(-uBlast.z * 5.0) + 0.75 * step(0.16, uBlast.z) * exp(-(uBlast.z - 0.16) * 6.5)) * uBlast.w;\n"
            + "    burst = burst * (0.20 + 1.35 * exp(-r * 4.2)) + 0.30 * uBlast.w * exp(-r * 11.0) * max(0.0, 1.0 - uBlast.z / 2.2);\n"
            + "    s -= off / max(r, 0.01) * ring * 0.028 * vec2(uSize.y / uSize.x, 1.0);\n"
            + "    p = s * uSize;\n"
            + "  }\n"
            + "#ifdef DROP\n"
            + "  vec2 drop = vDrop.xy;\n"
            + "  drop.x += sin(drop.y * 9.0 + vDrop.w * 6.0) * 0.012;\n"
            + "  bead_ = fall(vDrop.z, vDrop.z * 0.55, length(drop * vec2(1.0, 0.86))) * smoothstep(uBird.z * 1.5, uBird.z * 3.0, length(p - uBird.xy));\n"
            + "  if (bead_ < 0.003) discard;\n"
            + "  drop /= vDrop.z;\n"
            + "  s -= drop * bead_ * vec2(0.030 * uSize.y / uSize.x, 0.030);\n"
            + "  gleam = bead_ * fall(0.55, 0.1, length(drop - vec2(-0.35, -0.42)));\n"
            + "  p = s * uSize;\n"
            + "#endif\n"
            + "#ifdef BARE\n"
            + "  mediump vec4 f = vec4(0.0);\n"
            + "#else\n"
            + "  mediump vec4 f = front(s);\n"
            + "#endif\n"
            + "  mediump vec3 far = vec3(0.0);\n"
            + "  if (f.a < 0.996) far = back(s).rgb;\n"
            + "  mediump vec3 c = far;\n"
            + "  mediump float day = 1.0 - uWet * 0.75;\n"
            + "#ifndef BARE\n"
            + "  if (f.a > 0.004) {\n"
            + "  mediump vec3 near = f.rgb / max(f.a, 0.004);\n"
            + "  mediump float mine = bodyAt(s);\n"
            + "  vec2 sun = uSun * uSize;\n"
            + "  vec2 toSun = normalize(sun - p + 0.001);\n"
            + "  float unit = uUnit;\n"
            + "  float side = (p.y - uGround.x) * uGround.y;\n"
            + "#ifdef PIPED\n"
            + "  const float inGround = 0.0;\n"
            + "#else\n"
            + "  float inGround = step(0.0, side) * step(0.5, f.a) * (1.0 - step(0.5, mine));\n"
            + "#endif\n"
            + "  float deep = max(1.0, uGround.y > 0.0 ? uSize.y - uGround.x : uGround.x);\n"
            + "  float depth = clamp(side / deep, 0.0, 1.0);\n"
            + "  float tall = max(1.0, uGround.y > 0.0 ? uGround.x : uSize.y - uGround.x);\n"
            + "  vec3 lamp = normalize(vec3((sun - p) / uSize.y * 0.85 + vec2(0.0, -0.35 * uGround.y), 0.72));\n"
            + "  vec3 halfway = normalize(lamp + vec3(0.0, 0.0, 1.0));\n"
            + "  vec3 bolt = normalize(vec3((uStrike * uSize - p) / uSize.y, 0.45));\n"
            + "  mediump vec3 fill_ = mix(mix(vec3(0.62, 0.66, 0.72), vec3(0.34, 0.41, 0.60), uNight), vec3(0.35, 0.40, 0.49), uStorm);\n"
            + "  fill_ *= mix(vec3(1.0), vec3(1.10, 0.86, 0.88), uLow * 0.8);\n"
            + "  mediump vec3 key = uWarm * uPower * mix(1.0, 0.62, uNight) * day;\n"
            + "  mediump vec3 body = near * (fill_ + key * mix(0.36, 0.52, uGain) + SPARK * uFlash * 0.7);\n"
            + "  mediump vec3 shine = vec3(0.0);\n"
            + "  mediump float ground = 0.0;\n"
            + "  mediump float snowy = 0.0;\n"
            + "#ifndef CALM\n"
            + "  for (int i = 0; i < PIPES; i++) {\n"
            + "    if (float(i) >= uMany) break;\n"
            + "    vec4 pipe = uPipe[i];\n"
            + "    if (pipe.y > 0.0) {\n"
            + "      if (inGround > 0.5) {\n"
            + "        float slope = (pipe.x - sun.x) / uSize.y * (1.05 + 1.15 * uLow);\n"
            + "        float thrown = pipe.x + slope * side;\n"
            + "        float soft = unit * (1.5 + 13.0 * depth);\n"
            + "        float spread = pipe.y * (0.95 + 0.25 * depth);\n"
            + "        float full = fall(spread + soft, spread - soft, abs(p.x - thrown)) * (1.0 - 0.62 * depth);\n"
            + "        float touch = exp(-side / (unit * 5.0)) * fall(pipe.y + unit * 5.0, pipe.y - unit, abs(p.x - pipe.x));\n"
            + "        ground = max(ground, max(full * min(uPower, 1.1) * day, touch * 0.75));\n"
            + "      }\n"
            + "#ifndef FLOOR\n"
            + "      if (inGround < 0.5) {\n"
            + "        float past = max(pipe.z - p.y, p.y - pipe.w);\n"
            + "        float head = step(past, uHeadSize.x);\n"
            + "        float half_ = mix(pipe.y * uHeadSize.y, pipe.y, head);\n"
            + "        float across = (p.x - pipe.x) / half_;\n"
            + "        if (past > -1.5 && abs(across) <= 1.0 + 1.5 / half_) {\n"
            + "          onPipe = 1.0;\n"
            + "          past = max(past, 0.0);\n"
            + "          float bend = clamp(across, -0.985, 0.985);\n"
            + "          vec3 normal = vec3(bend, 0.0, sqrt(1.0 - bend * bend));\n"
            + "          float lit = max(dot(normal, lamp), 0.0);\n"
            + "          mediump float wrap = max(dot(normal, lamp) * 0.7 + 0.3, 0.0);\n"
            + "          float lip = past - uHeadSize.x;\n"
            + "          float under = lip > 0.0 ? 1.0 - 0.55 * exp(-lip / (unit * 6.0)) * uMix.z : 1.0;\n"
            + "          mediump float foot = 1.0 - 0.42 * exp(-max(-side, 0.0) / (unit * 16.0)) * uMix.z;\n"
            + "          mediump float mouth = 1.0 - 0.30 * smoothstep(0.0, uSize.y * 0.55, past) * uMix.z;\n"
            + "          mediump float flash = max(dot(normal, bolt), 0.0);\n"
            + "          body = near * (fill_ * (0.62 + 0.38 * normal.z) + key * wrap * mix(0.50, 0.92, uGain) + SPARK * uFlash * (0.20 + 0.85 * flash)) * under * foot * mouth;\n"
            + "          mediump float fresnel = pow(1.0 - normal.z, 2.5);\n"
            + "          vec2 mirror = vec2((pipe.x + sign(bend) * half_ * (1.0 + 5.0 * (1.0 - normal.z))) * one.x, s.y);\n"
            + "          body = mix(body, back(mirror).rgb * 1.08, fresnel * (0.42 + 0.30 * uWet) * uMix.w);\n"
            + "#ifdef ULTRA\n"
            + "          vec2 thrownTo = (sun - uBird.xy) / uSize.y * uBird.z * (1.1 + 0.6 * bend) * one;\n"
            + "          vec2 wide_ = one * uBird.z * 0.16;\n"
            + "          float hid = bodyAt(s + thrownTo) * 0.28 + (bodyAt(s + thrownTo + wide_) + bodyAt(s + thrownTo - wide_) + bodyAt(s + thrownTo + vec2(wide_.x, -wide_.y)) + bodyAt(s + thrownTo + vec2(-wide_.x, wide_.y))) * 0.18;\n"
            + "          body *= 1.0 - 0.52 * hid * uMix.z * min(uPower, 1.0) * day;\n"
            + "          vec2 room_ = vec2((pipe.x + sign(bend) * half_ * (1.0 + 7.0 * (1.0 - normal.z))) * one.x, s.y);\n"
            + "          mediump vec4 beside = front(room_);\n"
            + "          mediump vec3 seen_ = mix(back(room_).rgb * 1.10, beside.rgb / max(beside.a, 0.01) * (fill_ + key * 0.55), beside.a * 0.85);\n"
            + "          body = mix(body, seen_, pow(1.0 - normal.z, 1.7) * (0.40 + 0.30 * uWet) * uMix.w);\n"
            + "          float strip = exp(-pow((bend + 0.52 * sign(p.x - sun.x + 0.001)) * 7.5, 2.0));\n"
            + "          shine += mix(uWarm, back(vec2(0.5, 0.18)).rgb * 1.3, 0.45) * strip * 0.17 * under * uMix.w * mix(1.0, 0.55, uNight);\n"
            + "          float low_ = exp(-max(-side, 0.0) / (unit * 34.0));\n"
            + "          vec4 floor_ = front(vec2(s.x, (uGround.x + unit * 5.0 * uGround.y) * one.y));\n"
            + "          body += near * floor_.rgb * key * low_ * 0.34;\n"
            + "#else\n"
            + "          vec2 gap = p - uBird.xy - (uBird.xy - sun) / uSize.y * uBird.z * 1.6;\n"
            + "          gap /= uBird.z * vec2(1.25, 1.05);\n"
            + "          float hid = max(exp(-dot(gap, gap) * 1.5), 0.85 * bodyAt(s + (sun - uBird.xy) / uSize.y * uBird.z * 0.8 * one));\n"
            + "          body *= 1.0 - 0.34 * hid * uMix.z * uPower * day;\n"
            + "#endif\n"
            + "          mediump float gloss = pow(max(dot(normal, halfway), 0.0), 60.0);\n"
            + "          shine += uWarm * gloss * (mix(0.26, 0.50, uGain) + 0.35 * uWet) * under * uPower * mix(day, 1.0, 0.3);\n"
            + "          shine += SPARK * pow(max(dot(normal, normalize(bolt + vec3(0.0, 0.0, 1.0))), 0.0), 26.0) * uFlash * 0.55;\n"
            + "          float bevel = head * (fall(unit * 2.0, 0.0, past) + 0.6 * fall(unit * 2.0, 0.0, uHeadSize.x - past));\n"
            + "          shine += uWarm * bevel * 0.16 * (0.3 + lit) * uPower;\n"
            + "#ifdef SOAK\n"
            + "          vec2 q_ = vec2(asin(bend) * pipe.y / unit, (p.y - (pipe.z + pipe.w) * 0.5) * uGround.y / unit);\n"
            + "          float hang = step(q_.y, 0.0);\n"
            + "          float seed_ = uGrain[i];\n"
            + "          vec4 run = rivulet(q_, 7.2, seed_, uTime, 0.30);\n"
            + "          vec4 thin = rivulet(q_ + 2.3, 3.9, seed_ + 31.0, uTime * 1.15, 0.46);\n"
            + "          thin.z *= 0.62;\n"
            + "          if (thin.z > run.z) run = thin;\n"
            + "          float sheet = cloth(vec2(q_.x * 0.42 + seed_ * 3.0, q_.y * 0.045 - uTime * 2.1)) * 0.62 + cloth(vec2(q_.x * 1.15 - seed_, q_.y * 0.085 - uTime * 3.4)) * 0.38;\n"
            + "          float brim = head * (1.0 - hang) * fall(unit * 9.0, 0.0, past) + hang * fall(unit * 3.4, unit * 0.6, past);\n"
            + "          float face = smoothstep(0.0, 0.5, normal.z);\n"
            + "          mediump float film = smoothstep(0.50, 0.86, sheet + brim * 0.30) * face;\n"
            + "          mediump vec3 cool = mix(vec3(0.62, 0.72, 0.80), vec3(0.34, 0.44, 0.60), uNight) * mix(1.0, 0.78, uStorm);\n"
            + "          body *= 1.0 - 0.10 * uWet;\n"
            + "          body = mix(body, body * 1.10 + cool * 0.10, film * uWet * 0.75);\n"
            + "          mediump float wet_ = run.z * face * uWet;\n"
            + "          if (wet_ > 0.01) {\n"
            + "            mediump vec4 bent = front(s + vec2(run.x * 1.9, run.y * 1.4 * uGround.y) * unit * one);\n"
            + "            body += (bent.rgb / max(bent.a, 0.01) - near) * step(0.5, bent.a) * wet_ * 0.55;\n"
            + "            float rim = 4.0 * run.z * (1.0 - run.z);\n"
            + "            body *= 1.0 - (0.20 * rim + 0.10 * max(0.0, -run.x)) * face * uWet;\n"
            + "            body += cool * wet_ * (0.07 + 0.17 * max(0.0, run.x) + 0.12 * run.w);\n"
            + "            mediump float spark_ = fall(0.42, 0.04, abs(run.x + 0.30)) * wet_ * (0.35 + 0.65 * run.w);\n"
            + "            shine += (cool * 0.42 + uWarm * uPower * 0.10 + SPARK * uFlash * 0.75) * spark_;\n"
            + "          }\n"
            + "          float drops_ = hang * fall(unit * 2.6, 0.0, past) * (0.5 + 0.5 * sin(q_.x * 0.9 + seed_ * 6.0 + sin(uTime * 1.3 + q_.x * 0.35)));\n"
            + "          shine += cool * drops_ * 0.26 * face * uWet;\n"
            + "          shine += SPARK * uFlash * film * 0.16;\n"
            + "#endif\n"
            + "        }\n"
            + "      }\n"
            + "#endif\n"
            + "    }\n"
            + "  }\n"
            + "  vec2 fromBird = (p - uBird.xy) / max(uBird.z, 1.0);\n"
            + "  float reach = length(fromBird);\n"
            + "  float over = max(mine, (1.0 - onPipe) * fall(1.7, 1.2, reach));\n"
            + "  if (over > 0.003 && inGround < 0.5) {\n"
            + "    vec2 flat_ = fromBird * min(0.72, 0.80 / max(reach, 0.01)) * fall(4.2, 2.6, reach);\n"
            + "    vec3 normal = normalize(vec3(flat_, sqrt(max(0.10, 1.0 - dot(flat_, flat_)))));\n"
            + "    mediump float wrap = max(dot(normal, lamp) * 0.72 + 0.28, 0.0);\n"
            + "    mediump vec3 plump = near * (fill_ * (0.94 + 0.42 * uStorm + 0.18 * uNight) + key * wrap * mix(0.40, 0.82, uGain) + SPARK * uFlash * (0.3 + 1.2 * max(dot(normal, bolt), 0.0)));\n"
            + "#ifdef ULTRA\n"
            + "    vec4 nearL = front(s - vec2(unit * 11.0, 0.0) * one), nearR = front(s + vec2(unit * 11.0, 0.0) * one);\n"
            + "    float openL = nearL.a * (1.0 - bodyAt(s - vec2(unit * 11.0, 0.0) * one)), openR = nearR.a * (1.0 - bodyAt(s + vec2(unit * 11.0, 0.0) * one));\n"
            + "    plump += near * (nearL.rgb * openL * max(0.0, 0.5 - normal.x) + nearR.rgb * openR * max(0.0, 0.5 + normal.x)) * (fill_ + key) * 0.55;\n"
            + "    plump += near * vec3(0.55, 0.50, 0.30) * key * max(0.0, normal.y * uGround.y) * 0.45 * exp(-max(-side, 0.0) / (unit * 60.0));\n"
            + "    mediump vec3 sky_ = back(vec2(clamp(s.x + normal.x * 0.22, 0.01, 0.99), clamp(s.y + normal.y * 0.22, 0.01, 0.99))).rgb;\n"
            + "    plump = mix(plump, sky_, pow(1.0 - normal.z, 3.0) * 0.30 * uMix.w);\n"
            + "#endif\n"
            + "    body = mix(body, plump, over);\n"
            + "    shine *= 1.0 - mine;\n"
            + "    shine += uWarm * pow(max(dot(normal, halfway), 0.0), 24.0) * mix(0.10, 0.26, uGain) * uPower * over;\n"
            + "  }\n"
            + "  if (inGround > 0.5) {\n"
            + "    float skim = 1.0 - smoothstep(0.0, 0.85, depth);\n"
            + "    if (uPile > 0.01) {\n"
            + "      vec2 w = vec2(p.x + uScroll, side) / unit;\n"
            + "      float patchy = 0.60 * cloth(w * vec2(0.060, 0.085)) + 0.27 * cloth(w * 0.17 + 7.0) + 0.13 * cloth(w * 0.43 + 3.0);\n"
            + "      snowy = smoothstep(-0.05, 0.20, uPile * 1.50 - patchy * (0.72 + 0.45 * depth));\n"
            + "      float wavy = 0.5 + 0.22 * sin(w.x * 0.037 + w.y * 0.16 + 2.2 * sin(w.x * 0.013 + w.y * 0.03)) + 0.16 * sin(w.x * 0.071 - w.y * 0.11 + 1.4 * sin(w.x * 0.031)) + 0.12 * sin(w.x * 0.019 + w.y * 0.37);\n"
            + "      float glint = step(0.9965, noise(floor(w * 0.9))) * (0.5 + 0.5 * sin(uTime * 3.0 + w.x));\n"
            + "      near = mix(near, vec3(0.90, 0.94, 1.0) * (0.86 + 0.14 * wavy) + glint * 0.5, snowy);\n"
            + "    }\n"
            + "    body = near * (fill_ * (0.80 + 0.20 * skim) + key * (mix(0.16, 0.24, uGain) + mix(0.26, 0.36, uGain) * skim) + SPARK * uFlash * 0.75 * skim);\n"
            + "    float high = clamp(-(uBird.y - uGround.x) * uGround.y / tall, 0.0, 1.0);\n"
            + "    vec2 spot = vec2(p.x - uBird.x - (uBird.x - sun.x) / uSize.y * (high * tall * 0.30 + side), side - unit * 13.0);\n"
            + "    spot /= vec2(uBird.z * (1.05 + 1.2 * high), uBird.z * (0.30 + 0.30 * high));\n"
            + "#ifdef ULTRA\n"
            + "    vec2 from_ = uBird.xy + vec2(spot.x, (spot.y * 1.15 + 0.12) * -uGround.y) * uBird.z * 1.35;\n"
            + "    vec2 blur_ = vec2(0.10 + 0.34 * high) * uBird.z * one;\n"
            + "    from_ *= one;\n"
            + "    float shape_ = bodyAt(from_) * 0.24 + (bodyAt(from_ + blur_) + bodyAt(from_ - blur_) + bodyAt(from_ + vec2(blur_.x, -blur_.y)) + bodyAt(from_ + vec2(-blur_.x, blur_.y))) * 0.19;\n"
            + "    ground = max(ground, max(shape_, exp(-dot(spot, spot) * 1.6) * 0.55) * (1.0 - 0.70 * high) * mix(uPower * day, 1.0, 0.35));\n"
            + "#else\n"
            + "    ground = max(ground, exp(-dot(spot, spot) * 1.2) * (0.95 - 0.72 * high) * mix(uPower * day, 1.0, 0.35));\n"
            + "#endif\n"
            + "    body = mix(body, mix(body, vec3(light(body)) * vec3(0.965, 0.99, 1.045), 0.70) * 1.24, snowy);\n"
            + "    body *= 1.0 - mix(0.58, 0.44, snowy) * ground * uMix.z;\n"
            + "    body = mix(body, body * vec3(0.86, 0.92, 1.08), ground * 0.5 * uMix.z);\n"
            + "    body *= mix(1.0, 0.66, uWet * (1.0 - 0.3 * depth));\n"
            + "    float slow = p.y / unit;\n"
            + "    float wave = (sin(slow * 0.55 + uTime * 2.2) + 0.6 * sin(slow * 1.3 - uTime * 3.1 + p.x / unit * 0.05)) * unit * (0.3 + 1.6 * depth) * (0.12 + 0.88 * uWet);\n"
            + "    vec2 flip = vec2(s.x + wave * one.x, (uGround.x - side * 1.1 * uGround.y) * one.y);\n"
            + "#ifdef ULTRA\n"
            + "    float rough = 0.25 + 3.2 * depth;\n"
            + "    float jit = noise(floor(p)) - 0.5;\n"
            + "    mediump vec4 other = vec4(0.0);\n"
            + "    mediump vec3 beyond = vec3(0.0);\n"
            + "    for (int k = 0; k < 5; k++) {\n"
            + "      float kk = float(k) - 2.0 + jit;\n"
            + "      vec2 at_ = flip + vec2(kk * 0.55, kk) * rough * unit * one;\n"
            + "      other += front(at_) * 0.2;\n"
            + "      beyond += back(at_).rgb * 0.2;\n"
            + "    }\n"
            + "    mediump vec3 seen = beyond * (1.0 - other.a) + other.rgb * (fill_ + key * 0.75 + SPARK * uFlash * 0.6);\n"
            + "#else\n"
            + "    mediump vec4 other = front(flip);\n"
            + "    mediump vec3 seen = back(flip).rgb * (1.0 - other.a) + other.rgb * (fill_ + key * 0.5 + SPARK * uFlash * 0.6);\n"
            + "#endif\n"
            + "    float puddle = smoothstep(0.35, 0.75, 0.5 + 0.5 * sin((p.x + uScroll) / uSize.y * 9.0) * sin((p.x + uScroll) / uSize.y * 23.0 + depth * 5.0));\n"
            + "    mediump float gloss = (1.0 - snowy) * (0.055 + uWet * (0.335 + 0.34 * puddle)) * (1.0 - smoothstep(0.05, 0.95, depth)) * uMix.w;\n"
            + "#ifdef ULTRA\n"
            + "    gloss += (1.0 - snowy) * 0.29 * (1.0 - uWet) * (0.35 + 0.65 * other.a) * (1.0 - smoothstep(0.10, 1.0, depth)) * uMix.w;\n"
            + "#endif\n"
            + "    body = mix(body, seen * 1.05, clamp(gloss, 0.0, 0.85));\n"
            + "    shine += uWarm * fall(unit * 2.0, 0.0, side) * 0.20 * uPower * day;\n"
            + "    float glare = exp(-pow((p.x - sun.x) / (uSize.x * 0.20), 2.0)) * (1.0 - depth);\n"
            + "    shine += uWarm * uPower * glare * (0.10 + 0.10 * uWet);\n"
            + "  }\n"
            + "  if (f.a > 0.02 && inGround < 0.5) {\n"
            + "    float own_ = step(0.5, mine);\n"
            + "    vec2 edge_ = s + toSun * one * unit * 1.7, bolt_ = s + normalize(bolt.xy + 0.001) * one * unit * 1.9;\n"
            + "    mediump float open = 1.0 - (own_ > 0.5 ? bodyAt(edge_) : front(edge_).a);\n"
            + "    mediump float back_ = 1.0 - (own_ > 0.5 ? bodyAt(bolt_) : front(bolt_).a);\n"
            + "    mediump float keep = smoothstep(0.24, 0.62, light(near)) * smoothstep(0.5, 0.95, f.a);\n"
            + "    shine += uWarm * open * mix(0.16, 0.40, uGain) * keep * uPower * day;\n"
            + "    shine += SPARK * back_ * uFlash * 0.95 * smoothstep(0.75, 1.0, f.a);\n"
            + "  }\n"
            + "#endif\n"
            + "  c = far * (1.0 - f.a) + (body + shine) * f.a;\n"
            + "  }\n"
            + "#endif\n"
            + "#ifndef CALM\n"
            + "  if (uPile > 0.01) {\n"
            + "    float unit_ = uUnit;\n"
            + "    float over = 0.0, top_ = 0.0, tilt = 0.0;\n"
            + "    float rise_ = (uGround.x - p.y) * uGround.y;\n"
            + "    if (rise_ > -unit_ && rise_ < uField.z) {\n"
            + "      float at_ = (p.x + uField.x) / uField.y;\n"
            + "      float high_ = texture2D(uDrift, vec2(at_, 0.984375)).r * 16.0 * unit_;\n"
            + "      if (rise_ < high_) {\n"
            + "        float step_ = 1.0 / 256.0;\n"
            + "        over = fall(high_, high_ - unit_ * 1.2, rise_) * smoothstep(0.0, unit_ * 0.7, high_);\n"
            + "        top_ = rise_ / max(high_, 0.01);\n"
            + "        tilt = (texture2D(uDrift, vec2(at_ - step_, 0.984375)).r - texture2D(uDrift, vec2(at_ + step_, 0.984375)).r) * 16.0 * unit_ / (uField.y / 128.0);\n"
            + "      }\n"
            + "    }\n"
            + "    for (int i = 0; i < PIPES; i++) {\n"
            + "      if (float(i) >= uMany) break;\n"
            + "      vec4 pipe = uPipe[i];\n"
            + "      if (pipe.y > 0.0) {\n"
            + "        float lie = (p.x - pipe.x) / pipe.y;\n"
            + "        float seat = uGround.y > 0.0 ? pipe.w : pipe.z;\n"
            + "        float up_ = (seat - p.y) * uGround.y;\n"
            + "        if (abs(lie) < 1.07 && abs(up_) < unit_ * 16.0) {\n"
            + "          float row_ = (uRow[i] + 0.5) / 32.0;\n"
            + "          float at_ = (0.5 + (lie / 2.14 + 0.5) * 31.0) / 256.0;\n"
            + "          vec4 heap_ = texture2D(uDrift, vec2(at_, row_));\n"
            + "          float cap = heap_.r * 16.0 * unit_, drip = heap_.g * 16.0 * unit_;\n"
            + "          if (up_ > -drip && up_ < cap) {\n"
            + "            float edge_ = fall(cap, cap - unit_ * 1.1, up_) * smoothstep(-drip, -drip + unit_, up_);\n"
            + "            if (edge_ > over) {\n"
            + "              over = edge_;\n"
            + "              top_ = (up_ + drip) / max(cap + drip, 0.01);\n"
            + "              float left_ = texture2D(uDrift, vec2(at_ - 0.00390625 * step(0.0039, at_), row_)).r, right_ = texture2D(uDrift, vec2(min(at_ + 0.00390625, 0.123), row_)).r;\n"
            + "              tilt = clamp((left_ - right_) * 16.0 * unit_ / (pipe.y * 0.138), -1.6, 1.6);\n"
            + "            }\n"
            + "          }\n"
            + "        }\n"
            + "        float ledge = uGround.y > 0.0 ? pipe.z - uHeadSize.x : pipe.w + uHeadSize.x;\n"
            + "        float on_ = (ledge - p.y) * uGround.y;\n"
            + "        float rim = smoothstep(uHeadSize.y, uHeadSize.y + 0.02, abs(lie)) * fall(1.02, 0.99, abs(lie));\n"
            + "        if (on_ > 0.0 && on_ < unit_ * 3.2 * uPile && rim > 0.0) over = max(over, rim * 0.95 * texture2D(uDrift, vec2(0.001953, (uRow[i] + 0.5) / 32.0)).b);\n"
            + "      }\n"
            + "    }\n"
            + "    if (over > 0.0) {\n"
            + "      vec2 ray = normalize(uSun * uSize - p + 0.001);\n"
            + "      float lit_ = clamp(0.62 + 0.42 * dot(normalize(vec2(tilt, -1.0 * uGround.y)), ray), 0.0, 1.2);\n"
            + "      mediump vec3 snow_ = mix(vec3(0.62, 0.72, 0.90), vec3(1.0, 0.995, 0.98), clamp(top_ * 0.75 + 0.30, 0.0, 1.0)) * mix(vec3(1.0), vec3(0.72, 0.75, 0.83), uNight);\n"
            + "      snow_ *= 0.66 + 0.40 * lit_ * min(uPower * 1.6, 1.15);\n"
            + "      snow_ += SPARK * uFlash * 0.5;\n"
            + "      c = mix(c, snow_, clamp(over, 0.0, 1.0));\n"
            + "    }\n"
            + "  }\n"
            + "#endif\n"
            + "  mediump vec4 air = texture2D(uGlow, vec2(s.x, 1.0 - s.y));\n"
            + "  mediump float beams = air.a;\n"
            + "  mediump vec3 room = clamp(1.22 - c, 0.0, 1.0);\n"
            + "  c += uWarm * room * beams * uPower * day * (1.0 - 0.45 * f.a) * mix(0.24, 0.39, uGain) * uMix.x;\n"
            + "  c += air.rgb * room * (0.42 + 1.38 * uNight + 1.28 * uStorm * (1.0 - uNight) + 0.62 * uGain * (1.0 - uNight)) * uMix.y * (1.0 - 0.62 * min(1.0, uFlash + burst * 0.7));\n"
            + "#ifdef DROP\n"
            + "  c = mix(c, c * (0.82 + 0.35 * smoothstep(-0.6, 0.8, drop.y)), bead_ * 0.7);\n"
            + "  c += (vec3(0.30) + SPARK * uFlash * 0.4) * gleam;\n"
            + "#endif\n"
            + "  if (uFlash > 0.002 || uBlast.w > 0.0) {\n"
            + "    float column = abs(p.x - uStrike.x * uSize.x) / uSize.y;\n"
            + "    c *= 1.0 + uFlash * (0.30 + 0.42 * exp(-column * 2.6)) + burst * 0.85;\n"
            + "    c += SPARK * (uFlash * (0.035 + 0.09 * exp(-column * 4.0)) + burst * 0.62 + ring * 0.55);\n"
            + "  }\n"
            + "  c = max(c, 0.0) * uLamp;\n"
            + "  c = mix(vec3(light(c)), c, uGrade.x);\n"
            + "  c *= mix(vec3(1.0), vec3(1.07, 1.0, 0.90), uGrade.z);\n"
            + "  mediump vec3 steep = c * c * (3.0 - 2.0 * min(c, 1.0));\n"
            + "  c = mix(c, steep, uGrade.y);\n"
            + "  mediump vec3 hot = max(c - 0.86, 0.0);\n"
            + "  c = min(c, 0.86) + hot / (1.0 + hot * 2.2);\n"
            + "  vec2 corner = (v - 0.5) * vec2(1.0, 1.05);\n"
            + "  c *= 1.0 - smoothstep(0.16, 0.62, dot(corner, corner)) * uGrade.w;\n"
            + "  c += (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5) / 170.0;\n"
            + "  gl_FragColor = vec4(c, 1.0);\n"
            + "}\n";

    private static final String BLEND = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uGlow;\n"
            + "uniform sampler2D uHaze;\n"
            + "uniform sampler2D uWide;\n"
            + "uniform sampler2D uRays;\n"
            + "void main() {\n"
            + "  vec2 g = vec2(v.x, 1.0 - v.y);\n"
            + "  gl_FragColor = vec4(texture2D(uGlow, g).rgb * 0.18 + texture2D(uHaze, g).rgb * 0.20 + texture2D(uWide, g).rgb * 0.24, texture2D(uRays, g).r);\n"
            + "}\n";

    private static final String DUST_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "uniform float uTime;\n"
            + "uniform float uScroll;\n"
            + "uniform vec2 uGround;\n"
            + "varying vec2 q;\n"
            + "varying vec2 at;\n"
            + "varying float vShow;\n"
            + "void main() {\n"
            + "  float z = aSeed.z * aSeed.z;\n"
            + "  float size = uSize.y * mix(0.0045, 0.012, z);\n"
            + "  float reach = uSize.x + size * 4.0;\n"
            + "  float x = fract(aSeed.x - uScroll * mix(0.25, 0.65, z) / reach - uTime * 0.008 * (0.5 + aSeed.w)) * reach - size * 2.0;\n"
            + "  float tall = uGround.y > 0.0 ? uGround.x : uSize.y - uGround.x;\n"
            + "  float y = fract(aSeed.y + uTime * 0.006 * (0.4 + aSeed.w)) * tall;\n"
            + "  x += sin(uTime * (0.4 + aSeed.w) + aSeed.y * 40.0) * uSize.y * 0.012;\n"
            + "  y += cos(uTime * (0.3 + aSeed.x) + aSeed.w * 40.0) * uSize.y * 0.012;\n"
            + "  if (uGround.y < 0.0) y = uSize.y - y;\n"
            + "  vec2 p = vec2(x, y) + aAt * size;\n"
            + "  q = aAt;\n"
            + "  at = vec2(p.x / uSize.x, 1.0 - p.y / uSize.y);\n"
            + "  vShow = 0.5 + 0.5 * sin(uTime * (0.8 + 1.8 * aSeed.w) + aSeed.x * 60.0);\n"
            + "  gl_Position = vec4(at * 2.0 - 1.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String DUST_F = PRECISE
            + "varying vec2 q;\n"
            + "varying vec2 at;\n"
            + "varying float vShow;\n"
            + "uniform sampler2D uGlow;\n"
            + "uniform vec3 uTint;\n"
            + "uniform vec2 uLift;\n"
            + "void main() {\n"
            + "  float beams = texture2D(uGlow, at).a;\n"
            + "  float r = dot(q, q);\n"
            + "  float spot = exp(-r * 7.0) * 0.55 * fall(1.0, 0.6, r) + fall(0.10, 0.02, r) * 0.65;\n"
            + "  gl_FragColor = vec4(uTint * spot * vShow * (uLift.x + uLift.y * beams), 1.0);\n"
            + "}\n";

    private static final String RAIN_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "uniform float uUnit;\n"
            + "uniform float uTime;\n"
            + "uniform float uSlant;\n"
            + "uniform float uNear;\n"
            + "uniform float uSide;\n"
            + "#ifdef SNOWY\n"
            + "const float uSnow = 1.0;\n"
            + "#else\n"
            + "const float uSnow = 0.0;\n"
            + "#endif\n"
            + "uniform float uRoll;\n"
            + "uniform vec3 uBird;\n"
            + "varying vec2 q;\n"
            + "varying float vShow;\n"
            + "varying vec4 vKind;\n"
            + "void main() {\n"
            + "  float z = mix(aSeed.z * 0.45, 0.45 + aSeed.z * 0.55, uNear);\n"
            + "  float blur = smoothstep(0.93, 1.0, z);\n"
            + "  float pace = mix(mix(1.25, 2.7, z), mix(0.075, 0.215, z), uSnow) * (0.86 + 0.28 * aSeed.w);\n"
            + "  float turn = aSeed.y + uTime * pace;\n"
            + "  float lap = floor(turn);\n"
            + "  float fall = turn - lap;\n"
            + "  float len = uSize.y * mix(mix(0.030, 0.125, z * z), 0.0, uSnow);\n"
            + "  float wide = uUnit * mix(mix(0.42, 1.05, z) * (1.0 + 5.0 * blur), mix(0.55, 3.9, z * z * z) * (0.7 + 0.6 * aSeed.w) * (1.0 + 2.6 * blur), uSnow);\n"
            + "  float reach = uSize.x + uSize.y * mix(abs(uSlant) * 1.2, 0.13, uSnow);\n"
            + "  float y = fall * (uSize.y + len * 2.0 + 60.0) - len - 30.0;\n"
            + "  float x = fract(aSeed.x + lap * 0.618034 - uSnow * uRoll * mix(0.14, 0.80, z) / reach) * reach - (uSlant > 0.0 ? uSize.y * uSlant * 1.1 : 0.0) + y * uSlant;\n"
            + "  float gust = sin(uTime * 0.37 + y / uSize.y * 2.4) + 0.5 * sin(uTime * 0.91 + aSeed.x * 6.0);\n"
            + "  x += uSnow * (sin(uTime * (0.7 + 1.3 * aSeed.w) + aSeed.x * 40.0) * 0.016 + gust * 0.020) * uSize.y * (0.35 + 0.9 * z);\n"
            + "  if (uSnow > 0.5 && uBird.z > 0.0) {\n"
            + "    vec2 off = vec2(x, y) - uBird.xy;\n"
            + "    float away = length(off), room = uBird.z * 2.6;\n"
            + "    float push_ = clamp(1.0 - away / room, 0.0, 1.0);\n"
            + "    vec2 out__ = off / max(away, 1.0);\n"
            + "    x += out__.x * push_ * push_ * uBird.z * 1.5 * smoothstep(0.15, 0.40, z);\n"
            + "    y += out__.y * push_ * push_ * uBird.z * 1.5 * smoothstep(0.15, 0.40, z);\n"
            + "  }\n"
            + "  float spin = uTime * (aSeed.w - 0.5) * 2.4 + aSeed.x * 20.0;\n"
            + "  vKind = vec4(cos(spin), sin(spin), uSnow * smoothstep(0.66, 0.82, z) * (1.0 - blur) * step(0.90, fract(aSeed.x * 17.3)) * 0.80, 0.55 + 0.45 * abs(cos(uTime * (0.5 + aSeed.w) + aSeed.y * 30.0)));\n"
            + "  vec2 along = normalize(vec2(uSlant, 1.0));\n"
            + "  vec2 out_ = vec2(along.y, -along.x);\n"
            + "  vec2 at = vec2(x, y) + out_ * aAt.x * wide + along * aAt.y * max(len * 0.5, wide * uSnow);\n"
            + "  q = aAt;\n"
            + "  vShow = mix(mix(0.20, 0.46, z) * (1.0 - 0.72 * blur), mix(0.42, 0.96, z) * (1.0 - 0.66 * blur), uSnow);\n"
            + "  float ty = uSide > 0.0 ? at.y : uSize.y - at.y;\n"
            + "  gl_Position = vec4(at.x / uSize.x * 2.0 - 1.0, 1.0 - ty / uSize.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String RAIN_F = PRECISE
            + "varying vec2 q;\n"
            + "varying float vShow;\n"
            + "uniform vec3 uTint;\n"
            + "#ifdef SNOWY\n"
            + "const float uSnow = 1.0;\n"
            + "#else\n"
            + "const float uSnow = 0.0;\n"
            + "#endif\n"
            + "uniform float uShow;\n"
            + "varying vec4 vKind;\n"
            + "void main() {\n"
            + "#ifdef SNOWY\n"
            + "  vec2 k = vec2(q.x * vKind.x - q.y * vKind.y, (q.x * vKind.y + q.y * vKind.x) / vKind.w);\n"
            + "  float r = length(k);\n"
            + "  float lumpy = r * (1.0 + 0.07 * sin(atan(k.y, k.x) * 3.0 + vKind.x * 4.0) + 0.06 * sin(atan(k.y, k.x) * 5.0 + vKind.y * 6.0));\n"
            + "  float flake = fall(1.0, 0.05, lumpy);\n"
            + "  if (vKind.z > 0.01) {\n"
            + "    float turn = atan(k.y, k.x);\n"
            + "    float arm = abs(fract(turn * 0.9549297) - 0.5) * 2.0;\n"
            + "    float across = (1.0 - arm) * r * 1.05;\n"
            + "    float spine = fall(0.17, 0.03, across) * fall(1.0, 0.86, r);\n"
            + "    float twig = fall(0.10, 0.02, abs(across - max(0.0, (r - 0.42)) * 0.62)) * step(0.42, r) * fall(0.92, 0.74, r);\n"
            + "    float twig2 = fall(0.09, 0.02, abs(across - max(0.0, (r - 0.18)) * 0.62)) * step(0.18, r) * fall(0.56, 0.44, r);\n"
            + "    float star = clamp(spine + twig * 0.85 + twig2 * 0.75 + fall(0.24, 0.10, r), 0.0, 1.0);\n"
            + "    flake = mix(flake, star + 0.22 * fall(1.0, 0.0, r), vKind.z);\n"
            + "  }\n"
            + "  gl_FragColor = vec4(uTint, flake * vShow * uShow);\n"
            + "#else\n"
            + "  float streak = exp(-q.x * q.x * 5.0) * smoothstep(-1.0, 0.55, q.y) * fall(1.0, 0.82, q.y);\n"
            + "  float core = 0.75 + 0.7 * fall(0.30, 0.0, abs(q.x + 0.12)) * smoothstep(0.0, 0.8, q.y);\n"
            + "  gl_FragColor = vec4(uTint * core, streak * vShow * uShow);\n"
            + "#endif\n"
            + "}\n";

    private static final String SPLASH_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "uniform float uUnit;\n"
            + "uniform float uTime;\n"
            + "uniform float uScroll;\n"
            + "uniform vec2 uGround;\n"
            + "uniform vec4 uPipe[PIPES];\n"
            + "uniform float uMany;\n"
            + "varying vec2 q;\n"
            + "varying vec3 vLife;\n"
            + "void main() {\n"
            + "  float rate = 1.35 + 0.9 * aSeed.w;\n"
            + "  float turn = uTime * rate + aSeed.y * 7.0;\n"
            + "  float lap = floor(turn);\n"
            + "  float age = turn - lap;\n"
            + "  float pick = fract(aSeed.x * 7.31 + lap * 0.618034);\n"
            + "  float d = aSeed.z * aSeed.z;\n"
            + "  float deep = uGround.y > 0.0 ? uSize.y - uGround.x : uGround.x;\n"
            + "  float size = uUnit * mix(3.2, 11.5, d) * (0.75 + 0.5 * fract(aSeed.x * 31.0));\n"
            + "  float x = mod(pick * uSize.x * 1.2 - uScroll, uSize.x * 1.2) - uSize.x * 0.1;\n"
            + "  float y = uGround.x + uGround.y * deep * (0.02 + 0.62 * d);\n"
            + "  float onPipe = 0.0;\n"
            + "  if (aSeed.w > 0.72) {\n"
            + "    int which = int(floor(fract(aSeed.x * 13.7) * max(uMany - 0.01, 0.0)));\n"
            + "    vec4 pipe = vec4(0.0);\n"
            + "    for (int i = 0; i < PIPES; i++) if (i == which) pipe = uPipe[i];\n"
            + "    onPipe = 1.0;\n"
            + "    x = pipe.x + (pick * 2.0 - 1.0) * pipe.y * 0.92;\n"
            + "    y = uGround.y > 0.0 ? pipe.w : pipe.z;\n"
            + "    size = pipe.y > 0.0 ? uUnit * (4.0 + 3.0 * aSeed.z) : 0.0;\n"
            + "  }\n"
            + "  float tall = 1.0;\n"
            + "  if (aSeed.w > 0.915) {\n"
            + "    float room = uPipe[0].y > 0.0 ? uUnit : 0.0;\n"
            + "    float mouth = uGround.y > 0.0 ? 0.0 : 1.0;\n"
            + "    int which = int(floor(fract(aSeed.x * 13.7) * max(uMany - 0.01, 0.0)));\n"
            + "    for (int i = 0; i < PIPES; i++) if (i == which) { mouth = uGround.y > 0.0 ? uPipe[i].z : uPipe[i].w; room = uPipe[i].w - uPipe[i].z; }\n"
            + "    float cling = 0.34, drop = max(0.0, age - cling) / rate;\n"
            + "    float gone = uUnit * 620.0 * drop * drop;\n"
            + "    float swell = smoothstep(0.0, cling, age);\n"
            + "    size = size > 0.0 && gone < room ? uUnit * (1.3 + 1.1 * aSeed.z) * swell : 0.0;\n"
            + "    tall = 1.25 + min(2.4, drop * 7.0);\n"
            + "    y = mouth + uGround.y * (gone + size * 0.9 * tall);\n"
            + "    onPipe = 2.0;\n"
            + "  }\n"
            + "  q = aAt;\n"
            + "  vLife = vec3(age, onPipe, aSeed.y);\n"
            + "  vec2 at = onPipe > 1.5 ? vec2(x, y) + vec2(aAt.x, aAt.y * uGround.y * tall) * size : vec2(x, y - size * 0.45 * uGround.y) + vec2(aAt.x, aAt.y * uGround.y) * size;\n"

            + "  gl_Position = vec4(at.x / uSize.x * 2.0 - 1.0, 1.0 - at.y / uSize.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String SPLASH_F = PRECISE
            + "varying vec2 q;\n"
            + "varying vec3 vLife;\n"
            + "uniform vec3 uTint;\n"
            + "float streak(vec2 a, vec2 b, float size) {\n"
            + "  vec2 ab = b - a, aq = q - a;\n"
            + "  float k = clamp(dot(aq, ab) / max(dot(ab, ab), 0.0001), 0.0, 1.0);\n"
            + "  return fall(size, size * 0.25, length(aq - ab * k));\n"
            + "}\n"
            + "vec2 fly(vec2 go, float s) { return vec2(go.x * s, 0.45 - go.y * s + 1.55 * s * s); }\n"
            + "void main() {\n"
            + "  float t = vLife.x;\n"
            + "  if (vLife.y > 1.5) {\n"
            + "    float slim = mix(0.42, 1.0, smoothstep(-1.0, 0.45, q.y));\n"
            + "    float r_ = length(vec2(q.x / slim, q.y));\n"
            + "    float m_ = fall(1.0, 0.72, r_);\n"
            + "    float lit_ = 0.64 + 0.30 * smoothstep(0.0, 0.9, q.y) + 0.65 * fall(0.42, 0.10, length(q - vec2(-0.30, -0.05)));\n"
            + "    gl_FragColor = vec4(uTint * lit_, m_ * 0.85);\n"
            + "    return;\n"
            + "  }\n"
            + "  float open = 1.0 - vLife.y;\n"
            + "  vec2 flat_ = vec2(q.x, (q.y - 0.45) * 3.1);\n"
            + "  float r = length(flat_);\n"
            + "  float ease = 1.0 - (1.0 - t) * (1.0 - t);\n"
            + "  float first = 0.06 + 0.86 * ease, second = first - 0.24 * smoothstep(0.08, 0.5, t);\n"
            + "  float thin = 0.045 + 0.030 * t;\n"
            + "  float side = 0.62 + 0.38 * clamp(flat_.y / max(r, 0.01), -1.0, 1.0);\n"
            + "  float fade = (1.0 - t) * (1.0 - t) * open;\n"
            + "  float crest = fall(thin, 0.0, abs(r - first)) * side + 0.55 * fall(thin, 0.0, abs(r - second)) * step(0.05, second) * side;\n"
            + "  float dip = fall(thin * 1.3, 0.0, abs(r - first + thin * 1.7)) * (1.2 - side);\n"
            + "  float s = t / 0.42;\n"
            + "  float jets = 0.0, veil = 0.0;\n"
            + "  if (s < 1.0) {\n"
            + "    float back = max(s - 0.13, 0.0), size = 0.036 * (1.0 - 0.45 * s);\n"
            + "    float a = vLife.z - 0.5, b = fract(vLife.z * 7.7) - 0.5, e = fract(vLife.z * 13.3), lean = (fract(vLife.z * 5.1) - 0.7) * 0.7;\n"
            + "    vec2 g1 = vec2(-0.72 + 0.4 * a + lean, 1.05 + 0.8 * e), g2 = vec2(0.66 + 0.4 * b + lean, 1.75 - 0.8 * e);\n"
            + "    vec2 g3 = vec2(-0.34 + 0.5 * b + lean, 1.45 + 1.4 * a), g4 = vec2(0.30 + 0.5 * a + lean, 1.55 + 1.4 * b), g5 = vec2(0.30 * a + lean, 2.05 + 0.7 * b);\n"
            + "    jets = max(max(streak(fly(g1, back), fly(g1, s), size), streak(fly(g2, back), fly(g2, s), size)),\n"
            + "               max(streak(fly(g3, back), fly(g3, s), size * 0.85), max(streak(fly(g4, back), fly(g4, s), size * 0.85), streak(fly(g5, back), fly(g5, s), size * 0.7))));\n"
            + "    float up = (0.45 - q.y) / max(0.50 * sin(3.1416 * min(s * 1.25, 1.0)), 0.02);\n"
            + "    float wall = 0.10 + 0.26 * s + 0.13 * max(up, 0.0);\n"
            + "    veil = step(0.0, up) * fall(1.0, 0.55, up) * (0.30 * fall(wall, wall * 0.6, abs(q.x)) + 0.80 * fall(0.045, 0.0, abs(abs(q.x) - wall))) * (1.0 - s);\n"
            + "    jets *= fall(1.0, 0.72, s);\n"
            + "  }\n"
            + "  float light_ = clamp(crest * 0.62 * fade + jets * 0.55 + veil * 0.16, 0.0, 1.0);\n"
            + "  float dark = dip * 0.22 * fade;\n"
            + "  float all = clamp(light_ + dark, 0.0, 1.0);\n"
            + "  gl_FragColor = vec4(uTint * (light_ / max(all, 0.001)), all);\n"
            + "}\n";

    private static final String PUFF_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "varying vec4 q;\n"
            + "void main() {\n"
            + "  q = aSeed;\n"
            + "  gl_Position = vec4(aAt.x / uSize.x * 2.0 - 1.0, 1.0 - aAt.y / uSize.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String PUFF_F = PRECISE
            + "varying vec4 q;\n"
            + "uniform vec3 uTint;\n"
            + "uniform float uFlash;\n"
            + "void main() {\n"
            + "  float r = length(q.xy);\n"
            + "  float turn = atan(q.y, q.x);\n"
            + "  float lumpy = r * (1.0 + 0.10 * sin(turn * 3.0 + q.w * 6.0) + 0.07 * sin(turn * 5.0 + q.w * 11.0));\n"
            + "  float soft = fall(1.0, 0.0, lumpy);\n"
            + "  float hard = fall(1.0, 0.55, lumpy);\n"
            + "  float grain = step(1.0, q.w);\n"
            + "  float lit = 0.84 + 0.16 * clamp(0.3 - q.y, -1.0, 1.0);\n"
            + "  gl_FragColor = vec4(uTint * lit + vec3(0.74, 0.84, 1.0) * uFlash * 0.4, mix(soft * soft, hard, grain) * q.z);\n"
            + "}\n";

    private static final String COVER = PRECISE
            + "varying vec2 v;\n"
            + "uniform sampler2D uHud;\n"
            + "void main() { gl_FragColor = texture2D(uHud, v); }\n";

    private static final String BOLT_V = "attribute vec2 aAt;\n"
            + "attribute vec4 aSeed;\n"
            + "uniform vec2 uSize;\n"
            + "varying vec3 q;\n"
            + "void main() {\n"
            + "  q = vec3(aSeed.x, aSeed.y, aSeed.z);\n"
            + "  gl_Position = vec4(aAt.x / uSize.x * 2.0 - 1.0, 1.0 - aAt.y / uSize.y * 2.0, 0.0, 1.0);\n"
            + "}\n";

    private static final String BOLT_F = PRECISE
            + "varying vec3 q;\n"
            + "uniform float uShow;\n"
            + "void main() {\n"
            + "  float x = abs(q.x);\n"
            + "  float core = fall(0.115, 0.045, x);\n"
            + "  float glow = exp(-x * x * 26.0) * 0.85 + exp(-x * 4.2) * 0.42 * (1.0 - x) * (1.0 - x);\n"
            + "  float show = uShow * q.z;\n"
            + "  if (q.y > 0.5) {\n"
            + "    core = 0.0;\n"
            + "    glow = (exp(-x * x * 14.0) * 0.75 + 0.30 * (1.0 - x)) * (1.0 - x) * (1.0 - x);\n"
            + "  }\n"
            + "  gl_FragColor = vec4((vec3(1.0) * core * 1.8 + vec3(0.50, 0.63, 1.0) * glow) * show, 1.0);\n"
            + "}\n";

    private static final class Kit {
        final int id;
        private final HashMap<String, Integer> spots = new HashMap<>();

        Kit(int id) {
            this.id = id;
        }

        int spot(String name) {
            Integer known = spots.get(name);
            if (known == null) {
                known = GLES20.glGetUniformLocation(id, name);
                spots.put(name, known);
            }
            return known;
        }

        void set(String name, float a) {
            GLES20.glUniform1f(spot(name), a);
        }

        void set(String name, float a, float b) {
            GLES20.glUniform2f(spot(name), a, b);
        }

        void set(String name, float a, float b, float c) {
            GLES20.glUniform3f(spot(name), a, b, c);
        }

        void set(String name, float a, float b, float c, float d) {
            GLES20.glUniform4f(spot(name), a, b, c, d);
        }

        void bind(String name, int slot, int texture) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + slot);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
            GLES20.glUniform1i(spot(name), slot);
        }
    }

    private final HandlerThread courier = new HandlerThread("Light");
    private final Handler errands;
    private final FloatBuffer corners;
    private final FloatBuffer boltMesh = direct(BOLT_POINTS * 6);
    private final float[] turn = new float[16], lift = new float[4];
    private final int[] textures = new int[PAGES];
    private final int[] frames = new int[PAGES];
    private final int[] wide = new int[PAGES], tall = new int[PAGES];
    private final int[] buffers = new int[2];
    private Kit backdrop, twin, bright, smooth, beams, rain, splash, bolt, dust, blend, clouds, sprite;
    private final Kit[] ends = new Kit[12];
    private Kit flakes;
    private int noiseTexture, plainTexture, spriteBuffer, spriteOrder;
    private final int[] artTextures = new int[2];
    private final int[] artShown = {Integer.MIN_VALUE, Integer.MIN_VALUE};
    private int otherShown = Integer.MIN_VALUE;
    private boolean noTwin;
    private int outWide, outTall;
    private int builtTier = -1;
    private int beat, shownFrames, builtPages = -1, turnNumber, crestRow;
    private final float[] path = new float[160];
    private int boltPoints, boltSerial = -1, arcPoints, arcTurn = -1, poured;
    private final FloatBuffer arcMesh = direct(ARC_POINTS * 6);
    private FloatBuffer pour;
    private float boltTime = -99f, strikeX = 0.5f, strikeY = 0.1f;
    private boolean noRain, noDust, noBolt, noPuff, noLens;
    private Kit puff;
    private int driftTexture, boltBuffer;
    private final FloatBuffer puffMesh = direct(SnowField.PUFFS * 36);
    private final ByteBuffer driftBytes = ByteBuffer.allocateDirect(SnowField.WIDE * SnowField.TALL * 4);
    private final float[] rows = new float[SEEN];
    private final float[] span = new float[LightScene.PIPES * 2 + 2];
    private volatile boolean shown, broken;
    private volatile int tier, paintedFrames, heldTier = -1;
    private volatile boolean heldSoft;
    private int heldFrames;
    private final HashMap<Bitmap, Skin> skins = new HashMap<>();
    private final Object swap = new Object();
    private final java.util.concurrent.ConcurrentLinkedQueue<Bitmap> coming = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private LightSheet filling = new LightSheet(), ready = new LightSheet(), painting = new LightSheet();
    private boolean fresh;
    private final LightPen pen = new LightPen();
    private final HashMap<Integer, Bitmap> art = new HashMap<>();
    private final HashMap<Integer, Integer> crests = new HashMap<>();
    private final HashSet<Integer> asking = new HashSet<>();
    private int sizedTier = -1, sizedFor = -1;
    private int asked, missed, settle, calm;
    private volatile int compiled;
    private int compiledSeen;

    private static final class Skin {
        int id, stamp, used, wide, tall;
    }

    LightView(Context context) {
        super(context);
        corners = direct(8);
        corners.put(new float[] {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f}).position(0);
        courier.start();
        errands = new Handler(courier.getLooper());
        setEGLContextClientVersion(2);
        setEGLConfigChooser(LightView::pickConfig);
        tier = firstTier(context);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
        setRenderMode(RENDERMODE_WHEN_DIRTY);
        setFocusable(false);
        setClickable(false);
    }

    private int firstTier(Context context) {
        SharedPreferences store = context.getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        Map<String, ?> all = store.getAll();
        Object kept = all.get(KEY_TIER), runs = all.get(KEY_TIER_RUNS), waits = all.get(KEY_TIER_REST);
        int rest = waits instanceof Integer ? (Integer) waits : 0;
        long memory = 0L;
        boolean small = false;
        try {
            android.app.ActivityManager manager = (android.app.ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager != null) {
                android.app.ActivityManager.MemoryInfo info = new android.app.ActivityManager.MemoryInfo();
                manager.getMemoryInfo(info);
                memory = info.totalMem;
                small = manager.isLowRamDevice() || memory > 0L && memory < 2300000000L;
            }
        } catch (RuntimeException ignored) {
        }
        mighty = rest <= 0 && memory >= 5300000000L && Runtime.getRuntime().availableProcessors() >= 8 && Build.VERSION.SDK_INT >= 28;
        if (rememberedTier >= 0) return rememberedTier;
        Object gentle = all.get(KEY_SOFTER);
        if (!softerRead && gentle instanceof Integer && (Integer) gentle > 0) {
            softer = true;
            store.edit().putInt(KEY_SOFTER, (Integer) gentle - 1).apply();
        }
        softerRead = true;
        savedTier = kept instanceof Integer ? Math.max(0, Math.min(LOW, (Integer) kept)) : small ? HIGH + 1 : HIGH;
        rememberedTier = savedTier;
        SharedPreferences.Editor editor = store.edit();
        if (rest > 0) editor.putInt(KEY_TIER_REST, rest - 1);
        if (savedTier > HIGH) {
            int turn = runs instanceof Integer ? ((Integer) runs + 1) % 5 : 1;
            editor.putInt(KEY_TIER_RUNS, turn);
            if (turn == 0) rememberedTier = savedTier - 1;
        }
        editor.apply();
        return rememberedTier;
    }

    private void keepTier() {
        if (savedTier == tier) return;
        savedTier = tier;
        getContext().getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE).edit().putInt(KEY_TIER, tier).apply();
    }

    private static EGLConfig pickConfig(EGL10 egl, javax.microedition.khronos.egl.EGLDisplay display) {
        int[][] wanted = {{8, 8, 8, 0}, {8, 8, 8, 8}, {5, 6, 5, 0}, {4, 4, 4, 0}};
        int[] count = new int[1], value = new int[1];
        EGLConfig spare = null;
        for (int[] want : wanted) {
            int[] ask = {EGL10.EGL_RED_SIZE, want[0], EGL10.EGL_GREEN_SIZE, want[1], EGL10.EGL_BLUE_SIZE, want[2], EGL10.EGL_ALPHA_SIZE, want[3],
                    EGL10.EGL_RENDERABLE_TYPE, 4, EGL10.EGL_NONE};
            if (!egl.eglChooseConfig(display, ask, null, 0, count) || count[0] <= 0) continue;
            EGLConfig[] found = new EGLConfig[count[0]];
            if (!egl.eglChooseConfig(display, ask, found, found.length, count)) continue;
            for (int i = 0; i < Math.min(count[0], found.length); i++) {
                EGLConfig config = found[i];
                if (config == null) continue;
                if (spare == null) spare = config;
                boolean same = true;
                for (int k = 0; k < 4 && same; k++) same = egl.eglGetConfigAttrib(display, config, ask[k * 2], value) && value[0] == want[k];
                if (same) return config;
            }
        }
        if (spare == null) throw new IllegalArgumentException("No graphics setup fits");
        return spare;
    }

    private static final Runnable NOTHING = () -> { };
    private Runnable hook;
    private boolean patient;
    private Kit cover;
    private int coverTexture, coverWide, coverTall;

    LightView(Context context, Runnable hook, boolean patient) {
        super(context);
        this.hook = hook;
        this.patient = patient;
        corners = direct(8);
        corners.put(new float[] {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f}).position(0);
        courier.start();
        errands = new Handler(courier.getLooper());
        tier = HIGH;
    }

    @Override
    public void requestRender() {
        if (hook == null) super.requestRender();
        else hook.run();
    }

    void coverWith(Bitmap hud) {
        if (cover == null) cover = kit(VERTEX, COVER);
        if (cover == null) return;
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
        if (coverTexture == 0) {
            int[] value = new int[1];
            GLES20.glGenTextures(1, value, 0);
            coverTexture = value[0];
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, coverTexture);
            shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_CLAMP_TO_EDGE);
        }
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, coverTexture);
        if (coverWide == hud.getWidth() && coverTall == hud.getHeight()) {
            GLUtils.texSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, hud);
        } else {
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, hud, 0);
            coverWide = hud.getWidth();
            coverTall = hud.getHeight();
        }
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glViewport(0, 0, outWide, outTall);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glEnableVertexAttribArray(0);
        flat();
        GLES20.glUseProgram(cover.id);
        cover.bind("uHud", 1, coverTexture);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        fill();
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisableVertexAttribArray(0);
    }

    static FloatBuffer direct(int floats) {
        return ByteBuffer.allocateDirect(floats * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }

    @Override
    public boolean lit() {
        return shown && !broken;
    }

    @Override
    public boolean usable() {
        return !broken;
    }

    @Override
    public int frames() {
        return paintedFrames;
    }

    @Override
    public LightScene scene() {
        return filling.scene;
    }

    @Override
    public void steady(boolean on) {
        pen.steady = on;
    }

    @Override
    public void mark(boolean on) {
        pen.mark(on);
    }

    @Override
    public void prepare(Bitmap art) {
        if (art != null && !broken && coming.size() < 64) coming.add(art);
    }

    @Override
    public Canvas begin(int width, int height) {
        if (broken || width <= 0 || height <= 0) return null;
        if (heldTier != tier || heldSoft != softer) {
            boolean quiet = heldTier < 0 || filling.scene.quality > 0 || filling.scene.pipes[1] <= 0f, needed = tier > heldTier || softer && !heldSoft;
            if (quiet || needed && ++heldFrames > 200) {
                heldTier = tier;
                heldSoft = softer;
                heldFrames = 0;
            }
        }
        int now = quality();
        float share = SHARE[now];
        if (heldSoft && filling.scene.quality <= 0) share *= SOFTER;
        if (now > 0 && filling.scene.quality != 1) share *= Math.min(1f, SHARP_SIDE / Math.min(width, height));
        int wanted = share >= 1f ? -1 : Math.max(8, Math.round(width * share)) * 16384 + Math.max(8, Math.round(height * share));
        sizedTier = now;
        if (sizedFor != wanted && hook == null) {
            sizedFor = wanted;
            if (wanted < 0) getHolder().setSizeFromLayout();
            else getHolder().setFixedSize(wanted / 16384, wanted % 16384);
        }
        pen.open(filling);
        return pen;
    }

    @Override
    public void end(int width, int height) {
        filling.scene.width = width;
        filling.scene.height = height;
        pen.close();
        synchronized (swap) {
            if (fresh && shown) {
                missed++;
                lost++;
            }
            LightSheet sheet = ready;
            ready = filling;
            filling = sheet;
            fresh = true;
        }
        if (shown && hook == null) judge(ready.scene.quality);
        filling.scene.quality = ready.scene.quality;
        requestRender();
    }

    private int quality() {
        return level(filling.scene.quality);
    }

    private int level(int chosen) {
        return chosen <= 0 ? heldTier < 0 ? tier : heldTier : chosen >= 4 ? 0 : Math.min(LOW, chosen);
    }

    private void judge(int chosen) {
        if (heldTier >= 0 && (heldTier != tier || heldSoft != softer)) {
            asked = missed = lost = rough = 0;
            return;
        }
        asked++;
        int made = compiled;
        if (made != compiledSeen) {
            compiledSeen = made;
            settle = Math.max(settle, CHECK_FRAMES / 2);
        }
        if (settle > 0) {
            settle--;
            asked = missed = lost = rough = 0;
            return;
        }
        boolean auto = chosen <= 0;
        if (asked % BLOCK == 0) {
            if (lost >= 2) rough++;
            lost = 0;
            if (rough >= 3) {
                struggle(auto);
                return;
            }
        }
        if (asked < CHECK_FRAMES) return;
        int late = missed;
        asked = missed = rough = 0;
        if (LightLook.stride > 0L) {
            if (roomy) {
                roomy = false;
                patience = Math.min(64, patience * 2);
                LightLook.stride = 0L;
                change(tier);
            } else if (late <= CHECK_FRAMES / 20 && ++calm >= patience) {
                calm = 0;
                probing = PROBES;
            }
            return;
        }
        if (!auto) return;
        int strain = strain();
        if (strain > 1 && tier < LOW && !eased) {
            eased = true;
            change(tier + 1);
            return;
        }
        if (strain > 0 && tier == 0) {
            change(HIGH);
            return;
        }
        if (late > CHECK_FRAMES / 20) {
            calm = 0;
            return;
        }
        if (++calm == CALM_CHECKS) keepTier();
        if (strain > 0) return;
        if (tier > HIGH && calm == CALM_CHECKS * 3 && climbs == 0) {
            climbs++;
            change(tier - 1);
        } else if (tier == HIGH && calm == 2 && mighty && !probed) {
            probed = true;
            probing = PROBES;
        } else if (tier == HIGH && roomy) {
            roomy = false;
            change(0);
        }
    }

    private void struggle(boolean auto) {
        float rate = rate();
        boolean quick = rate >= 100f && paced;
        if (LightLook.stride > 0L && !paced) {
            change(tier);
        } else if (auto && tier == 0) {
            rest(8);
            change(HIGH);
        } else if (auto && tier == HIGH && !softer) {
            softer = true;
            store().edit().putInt(KEY_SOFTER, 6).apply();
            change(tier);
        } else if (quick && LightLook.stride == 0L) {
            LightLook.stride = (long) (1.5e9 / rate);
            change(tier);
        } else if (auto && tier < LOW) {
            change(tier + 1);
            if (tier > savedTier && strain() <= 1) keepTier();
        } else {
            change(tier);
            return;
        }
        SettingsActivity.ActivityLog.add(getContext(), "GRAPHICS", "Too much to draw for " + Math.round(rate) + " Hz. Level " + tier + (softer ? ", softer" : "") + (LightLook.stride > 0L ? ", every second frame" : ""));
    }

    private float rate() {
        android.view.Display display = getDisplay();
        return display == null ? 60f : Math.max(30f, Math.min(240f, display.getRefreshRate()));
    }

    private static final int BLOCK = 30;
    private static final float SOFTER = 0.8f;
    private static final String KEY_SOFTER = "light_softer";
    private static boolean softer, softerRead;
    private static int patience = 4;
    private final boolean paced = getContext() instanceof MainActivity;
    private int lost, rough;
    private static final int PROBES = 15;
    private static boolean probed;
    private boolean mighty, eased;
    private int climbs;
    private volatile int probing;
    private volatile boolean roomy;
    private final long[] probes = new long[PROBES];

    private void change(int next) {
        tier = next;
        rememberedTier = next;
        settle = CHECK_FRAMES / 2;
        calm = 0;
        asked = missed = lost = rough = 0;
    }

    private SharedPreferences store() {
        return getContext().getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
    }

    private void rest(int runs) {
        roomy = false;
        savedTier = HIGH;
        store().edit().putInt(KEY_TIER_REST, runs).putInt(KEY_TIER, HIGH).apply();
    }

    private int strain() {
        try {
            android.os.PowerManager power = (android.os.PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
            if (power == null) return 0;
            if (Build.VERSION.SDK_INT >= 29) {
                int heat = power.getCurrentThermalStatus();
                if (heat >= 3) return 2;
                if (heat == 2) return 1;
            }
            return power.isPowerSaveMode() ? 1 : 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private void probe(long began) {
        if (probing <= 0) return;
        GLES20.glFinish();
        int left = probing - 1;
        probes[left] = System.nanoTime() - began;
        if (left == 0) {
            Arrays.sort(probes);
            float rate = rate();
            roomy = probes[PROBES * 2 / 3] < 1e9 / rate * (LightLook.stride > 0L ? 0.72 : 0.6);
        }
        probing = left;
    }

    @Override
    public void onPause() {
        shown = false;
        shownFrames = 0;
        settle = CHECK_FRAMES / 2;
        super.onPause();
    }

    void discard() {
        if (hook != null) {
            broken = true;
            shown = false;
            hook = NOTHING;
            courier.quitSafely();
            return;
        }
        onPause();
        broken = true;
        courier.quitSafely();
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        if (broken) return;
        try {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_DISPLAY);
        } catch (RuntimeException ignored) {
        }
        try {
            prepareSurface();
        } catch (RuntimeException | OutOfMemoryError e) {
            fail("start", e);
        }
    }

    private void fail(String when, Throwable e) {
        Log.w("LightView", "Enhanced graphics stopped at " + when, e);
        broken = true;
        shown = false;
        coming.clear();
    }

    private static boolean precise() {
        int[] range = new int[2], bits = new int[1];
        GLES20.glGetShaderPrecisionFormat(GLES20.GL_FRAGMENT_SHADER, GLES20.GL_HIGH_FLOAT, range, 0, bits, 0);
        return range[0] != 0 || range[1] != 0 || bits[0] != 0;
    }

    private void prepareSurface() {
        if (!precise()) {
            broken = true;
            return;
        }
        shown = false;
        shownFrames = 0;
        builtTier = -1;
        boltSerial = -1;
        boltPoints = 0;
        artShown[0] = artShown[1] = otherShown = Integer.MIN_VALUE;
        twin = null;
        builtPages = -1;
        skins.clear();
        Arrays.fill(ends, null);
        warming = 0;
        boltBuffer = 0;
        beams = rain = flakes = splash = bolt = dust = puff = null;
        int[] value = new int[1];
        backdrop = kit(VERTEX, BACKDROP);
        bright = kit(VERTEX, BRIGHT);
        smooth = kit(VERTEX, SMOOTH);
        blend = kit(VERTEX, BLEND);
        clouds = kit(VERTEX, CLOUDS);
        sprite = kit(SPRITE_V, SPRITE_F);
        if (backdrop == null || bright == null || smooth == null || blend == null || clouds == null || sprite == null || !build(Math.max(0, sizedTier), false)) {
            broken = true;
            return;
        }
        GLES20.glGenTextures(textures.length, textures, 0);
        GLES20.glGenFramebuffers(frames.length, frames, 0);
        GLES20.glGenTextures(2, artTextures, 0);
        GLES20.glGenTextures(1, value, 0);
        noiseTexture = value[0];
        GLES20.glGenTextures(1, value, 0);
        driftTexture = value[0];
        makeNoise();
        makeDrops();
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glGenTextures(1, value, 0);
        plainTexture = value[0];
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, plainTexture);
        shape(GLES20.GL_TEXTURE_2D, GLES20.GL_NEAREST, GLES20.GL_CLAMP_TO_EDGE);
        ByteBuffer white = ByteBuffer.allocateDirect(4);
        white.putInt(-1).position(0);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, 1, 1, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, white);
        GLES20.glGenBuffers(1, value, 0);
        spriteBuffer = value[0];
        GLES20.glGenBuffers(1, value, 0);
        spriteOrder = value[0];
        ShortBuffer order = ByteBuffer.allocateDirect(LightSheet.QUADS * 12).order(ByteOrder.nativeOrder()).asShortBuffer();
        for (int i = 0; i < LightSheet.QUADS; i++) {
            int at = i * 4;
            order.put((short) at).put((short) (at + 1)).put((short) (at + 2)).put((short) (at + 2)).put((short) (at + 1)).put((short) (at + 3));
        }
        order.position(0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, spriteOrder);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, LightSheet.QUADS * 12, order, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
    }

    private boolean build(int now, boolean lens) {
        if (builtTier != now) {
            compiled++;
            if (beams != null) GLES20.glDeleteProgram(beams.id);
            beams = kit(VERTEX, "#define STEPS " + RAY_STEPS[now] + "\n" + BEAMS);
            builtTier = now;
            if (beams == null) return false;
        }
        for (int i = 0; i < 6; i++) if ((i != 3 && i != 4 || lens) && !piece(now, i)) return false;
        return true;
    }

    private boolean piece(int now, int i) {
        int base = now == 0 ? 6 : 0, at = base + i;
        if (ends[at] != null || i == 4 && noLens) return true;
        compiled++;
        String extra = (now == 0 ? "#define ULTRA\n" : "") + (i == 3 || i == 4 ? "#define SOAK\n" : "") + (i == 0 || i == 3 ? "#define PIPED\n" : i == 5 ? "#define FLOOR\n" : "")
                + (i == 4 ? "#define DROP\n" : "") + (i == 1 || i == 2 ? "#define CALM\n" : "") + (i == 2 ? "#define BARE\n" : "");
        String shape = i == 4 ? DROP_V : VERTEX, text = extra + FINISH.replace("PIPES", String.valueOf(SEEN));
        ends[at] = kit(shape, text);
        if (ends[at] == null) ends[at] = kit(shape, text.replace("if (float(i) >= uMany) break;", ""));
        if (ends[at] == null && now == 0) ends[at] = kit(shape, text.replace("#define ULTRA\n", ""));
        if (ends[at] == null && i == 3) ends[at] = ends[base];
        noLens |= ends[at] == null && i == 4;
        return ends[at] != null || i == 4;
    }

    private int warming;

    private void warm(LightScene s, int now) {
        if (patient || s.pipes[1] > 0f || ++warming % 10 != 0 || warming > 4000) return;
        int base = now == 0 ? 6 : 0;
        if (ends[base + 3] == null) piece(now, 3);
        else if (ends[base + 4] == null && !noLens) piece(now, 4);
        else if (rain == null && !noRain) buildWeather();
        else if (flakes == null && !noRain) buildFlakes();
        else if (splash == null && !noSplash) buildSplash();
        else if (bolt == null && !noBolt) buildBolt();
        else warming = 5000;
    }

    private void buildBolt() {
        bolt = kit(BOLT_V, BOLT_F);
        noBolt = bolt == null;
    }

    private void buildSplash() {
        splash = kit(SPLASH_V.replace("PIPES", String.valueOf(SEEN)), SPLASH_F);
        noSplash = splash == null;
    }

    private void buildFlakes() {
        compiled++;
        flakes = kit("#define SNOWY\n" + RAIN_V, "#define SNOWY\n" + RAIN_F);
    }

    private boolean noSplash;

    private boolean buildWeather() {
        if (rain == null && !noRain) {
            compiled++;
            rain = kit(RAIN_V, RAIN_F);
            noRain = rain == null;
        }
        return rain != null;
    }

    private static float[] stir(float[] sheet, float[] first, float[] second, int side, float reach) {
        float[] out = new float[sheet.length];
        int wrap = side - 1;
        for (int y = 0; y < side; y++) {
            for (int x = 0; x < side; x++) {
                int here = y * side + x;
                float gx = x + (first[here] - 0.5f) * reach + side, gy = y + (second[here] - 0.5f) * reach + side;
                int x0 = (int) gx, y0 = (int) gy;
                float fx = gx - x0, fy = gy - y0;
                int left = x0 & wrap, right = (x0 + 1) & wrap, up = (y0 & wrap) * side, down = ((y0 + 1) & wrap) * side;
                float a = sheet[up + left] + (sheet[up + right] - sheet[up + left]) * fx, b = sheet[down + left] + (sheet[down + right] - sheet[down + left]) * fx;
                out[here] = a + (b - a) * fy;
            }
        }
        return out;
    }

    private static float[] turned(float[] sheet, int side) {
        float[] out = new float[sheet.length];
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) out[y * side + x] = sheet[x * side + (side - 1 - y)];
        return out;
    }

    private void makeNoise() {
        int side = 256;
        float[][] sheets = new float[2][];
        for (int sheet = 0; sheet < 2; sheet++) {
            float[] sum = new float[side * side];
            Random dice = new Random(41L + sheet * 17L);
            float weight = 0.5f;
            for (int cells = sheet == 0 ? 4 : 8; cells <= 64; cells *= 2) {
                float[] grid = new float[cells * cells];
                for (int i = 0; i < grid.length; i++) grid[i] = dice.nextFloat();
                for (int y = 0; y < side; y++) {
                    float gy = y * cells / (float) side;
                    int y0 = (int) gy, y1 = (y0 + 1) % cells;
                    float fy = gy - y0;
                    fy = fy * fy * (3f - 2f * fy);
                    for (int x = 0; x < side; x++) {
                        float gx = x * cells / (float) side;
                        int x0 = (int) gx, x1 = (x0 + 1) % cells;
                        float fx = gx - x0;
                        fx = fx * fx * (3f - 2f * fx);
                        float a = grid[y0 * cells + x0] + (grid[y0 * cells + x1] - grid[y0 * cells + x0]) * fx;
                        float b = grid[y1 * cells + x0] + (grid[y1 * cells + x1] - grid[y1 * cells + x0]) * fx;
                        sum[y * side + x] += (a + (b - a) * fy) * weight;
                    }
                }
                weight *= 0.5f;
            }
            float low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
            for (float value : sum) {
                low = Math.min(low, value);
                high = Math.max(high, value);
            }
            for (int i = 0; i < sum.length; i++) sum[i] = (sum[i] - low) / Math.max(0.0001f, high - low);
            sheets[sheet] = sum;
        }
        float[] big = sheets[0], small = sheets[1];
        sheets[0] = stir(big, turned(big, side), small, side, side * 0.30f);
        sheets[1] = stir(small, turned(small, side), big, side, side * 0.13f);
        float[] weave = new float[64 * 64];
        Random dice = new Random(77L);
        for (int i = 0; i < weave.length; i++) weave[i] = dice.nextFloat();
        ByteBuffer bytes = ByteBuffer.allocateDirect(side * side * 4);
        for (int i = 0; i < side * side; i++) {
            float gx = (i % side + 0.5f) / 4f, gy = (i / side + 0.5f) / 4f;
            int x0 = (int) gx, y0 = (int) gy, x1 = (x0 + 1) & 63, y1 = (y0 + 1) & 63;
            float fx = gx - x0, fy = gy - y0;
            fx = fx * fx * (3f - 2f * fx);
            fy = fy * fy * (3f - 2f * fy);
            float a = weave[y0 * 64 + x0] + (weave[y0 * 64 + x1] - weave[y0 * 64 + x0]) * fx, b = weave[y1 * 64 + x0] + (weave[y1 * 64 + x1] - weave[y1 * 64 + x0]) * fx;
            int cloth = Math.round((a + (b - a) * fy) * 255f);
            bytes.put((byte) Math.round(sheets[0][i] * 255f)).put((byte) Math.round(sheets[1][i] * 255f)).put((byte) cloth).put((byte) 255);
        }
        bytes.position(0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, noiseTexture);
        shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_REPEAT);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, side, side, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, bytes);
    }

    private void makeDrops() {
        GLES20.glGenBuffers(2, buffers, 0);
        FloatBuffer points = direct(DROPS * 24);
        ShortBuffer order = ByteBuffer.allocateDirect(DROPS * 12).order(ByteOrder.nativeOrder()).asShortBuffer();
        Random dice = new Random(7L);
        for (int i = 0; i < DROPS; i++) {
            float a = dice.nextFloat(), b = dice.nextFloat(), c = dice.nextFloat(), d = dice.nextFloat();
            for (int k = 0; k < 4; k++) points.put(k % 2 == 0 ? -1f : 1f).put(k < 2 ? -1f : 1f).put(a).put(b).put(c).put(d);
            int at = i * 4;
            order.put((short) at).put((short) (at + 1)).put((short) (at + 2)).put((short) (at + 2)).put((short) (at + 1)).put((short) (at + 3));
        }
        points.position(0);
        order.position(0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers[0]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, DROPS * 96, points, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, buffers[1]);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, DROPS * 12, order, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
    }

    private static void shape(int kind, int filter, int edge) {
        GLES20.glTexParameteri(kind, GLES20.GL_TEXTURE_MIN_FILTER, filter);
        GLES20.glTexParameteri(kind, GLES20.GL_TEXTURE_MAG_FILTER, filter);
        GLES20.glTexParameteri(kind, GLES20.GL_TEXTURE_WRAP_S, edge);
        GLES20.glTexParameteri(kind, GLES20.GL_TEXTURE_WRAP_T, edge);
    }

    private static Kit kit(String vertex, String fragment) {
        int first = shader(GLES20.GL_VERTEX_SHADER, vertex), second = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
        if (first == 0 || second == 0) return null;
        int made = GLES20.glCreateProgram();
        GLES20.glAttachShader(made, first);
        GLES20.glAttachShader(made, second);
        GLES20.glBindAttribLocation(made, 0, "aAt");
        GLES20.glBindAttribLocation(made, 1, "aSeed");
        for (int i = 0; i < SPRITE_PARTS.length; i++) GLES20.glBindAttribLocation(made, i + 2, SPRITE_PARTS[i]);
        GLES20.glLinkProgram(made);
        GLES20.glDeleteShader(first);
        GLES20.glDeleteShader(second);
        int[] status = new int[1];
        GLES20.glGetProgramiv(made, GLES20.GL_LINK_STATUS, status, 0);
        if (status[0] != 0) return new Kit(made);
        Log.w("LightView", "Link: " + GLES20.glGetProgramInfoLog(made));
        GLES20.glDeleteProgram(made);
        return null;
    }

    private static int shader(int kind, String source) {
        int made = GLES20.glCreateShader(kind);
        GLES20.glShaderSource(made, source);
        GLES20.glCompileShader(made);
        int[] status = new int[1];
        GLES20.glGetShaderiv(made, GLES20.GL_COMPILE_STATUS, status, 0);
        if (status[0] != 0) return made;
        Log.w("LightView", "Shader: " + GLES20.glGetShaderInfoLog(made));
        GLES20.glDeleteShader(made);
        return 0;
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        outWide = Math.max(1, width);
        outTall = Math.max(1, height);
        builtPages = -1;
    }

    private void makePages(int now) {
        if (builtPages == now) return;
        builtPages = now;
        beat = 0;
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
        for (int i = 0; i < PAGES; i++) {
            int shrink = now == 0 ? FINE[i] : i == BACK && now > HIGH ? 2 : SHRINK[i];
            wide[i] = Math.max(4, outWide / shrink);
            tall[i] = Math.max(4, outTall / shrink);
            if (i == LAYER || i == BODY) continue;
            makePage(i);
        }
        wide[LAYER] = wide[BODY] = tall[BODY] = 0;
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
    }

    private void makePage(int i) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[i]);
        shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, wide[i], tall[i], 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frames[i]);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, textures[i], 0);
        if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) broken = true;
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        try {
            long began = System.nanoTime();
            drawNow();
            probe(began);
        } catch (RuntimeException | OutOfMemoryError e) {
            fail("draw", e);
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
            GLES20.glClearColor(0f, 0f, 0f, 1f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        }
    }

    private void drawNow() {
        synchronized (swap) {
            if (fresh) {
                LightSheet sheet = painting;
                painting = ready;
                ready = sheet;
                fresh = false;
            }
        }
        LightScene s = painting.scene;
        if (broken || s.width <= 0 || outWide <= 1) {
            GLES20.glClearColor(0f, 0f, 0f, 1f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            return;
        }
        int now = level(s.quality);
        boolean lens = s.wet > 0.01f && s.lens && now < LOW;
        if (!build(now, lens)) {
            broken = true;
            return;
        }
        makePages(now);
        if (shown) warm(s, now);
        GLES20.glClearColor(0f, 0f, 0f, 0f);
        if (s.plainOther != null) {
            readyArt(s, true);
            if (twin == null && !noTwin) {
                twin = kit(VERTEX, "#define TWIN\n" + BACKDROP);
                noTwin = twin == null;
            }
        }
        if (!readyArt(s, false)) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            return;
        }
        if (shown && !patient && s.style < 0 && s.plainOther == null && s.plainNext != null && paintedFrames % 32 == 8) readyNext(s.plainNext, !s.nightArt);
        for (int i = 0; i < (shown ? 2 : 24); i++) {
            Bitmap next = coming.poll();
            if (next == null) break;
            skin(next);
        }
        drawSheet(painting);
        paint(s, lens);
        paintedFrames++;
        if (!shown && ++shownFrames >= 2) shown = true;
    }

    private void drawSheet(LightSheet sheet) {
        turnNumber++;
        if (sheet.quads == 0) {
            cutBody(sheet);
            use(sprite, FRONT_PAGE);
            return;
        }
        use(sprite, FRONT_PAGE);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, spriteBuffer);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, spriteOrder);
        sheet.points.position(0);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, sheet.quads * LightSheet.STRIDE * 16, sheet.points, GLES20.GL_STREAM_DRAW);
        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, LightSheet.STRIDE * 4, 0);
        for (int i = 0, at = 2; i < SPRITE_SIZES.length; at += SPRITE_SIZES[i++]) {
            GLES20.glEnableVertexAttribArray(i + 2);
            GLES20.glVertexAttribPointer(i + 2, SPRITE_SIZES[i], GLES20.GL_FLOAT, false, LightSheet.STRIDE * 4, at * 4);
        }
        GLES20.glEnable(GLES20.GL_BLEND);
        sprite.set("uSize", sheet.scene.width, sheet.scene.height);
        drawCalls(sheet, 0, sheet.calls);
        cutBody(sheet);
        if (sheet.bodyTo > sheet.bodyFrom) {
            solo = true;
            drawCalls(sheet, sheet.bodyFrom, sheet.bodyTo);
            solo = false;
        }
        for (int i = 0; i < SPRITE_SIZES.length; i++) GLES20.glDisableVertexAttribArray(i + 2);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
        if (turnNumber % 240 == 0) forgetSkins();
    }

    private final float[] box = new float[4];
    private boolean solo;

    private void cutBody(LightSheet sheet) {
        float left = Float.MAX_VALUE, top = Float.MAX_VALUE, right = -Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        if (sheet.quads > 0 && sheet.bodyTo > sheet.bodyFrom) {
            int from = sheet.from[sheet.bodyFrom], to = sheet.bodyTo < sheet.calls ? sheet.from[sheet.bodyTo] : sheet.quads;
            for (int i = from * 4; i < to * 4; i++) {
                float x = sheet.points.get(i * LightSheet.STRIDE), y = sheet.points.get(i * LightSheet.STRIDE + 1);
                left = Math.min(left, x);
                right = Math.max(right, x);
                top = Math.min(top, y);
                bottom = Math.max(bottom, y);
            }
        }
        float sx = outWide / Math.max(1f, sheet.scene.width), sy = outTall / Math.max(1f, sheet.scene.height);
        int x1 = 0, y1 = 0, x2 = 8, y2 = 8;
        if (right > left && bottom > top) {
            x1 = (int) Math.floor(Math.max(-8f, Math.min(outWide, left * sx))) - 3;
            x2 = (int) Math.ceil(Math.max(0f, Math.min(outWide + 8f, right * sx))) + 3;
            y1 = outTall - (int) Math.ceil(Math.max(0f, Math.min(outTall + 8f, bottom * sy))) - 3;
            y2 = outTall - (int) Math.floor(Math.max(-8f, Math.min(outTall, top * sy))) + 3;
        }
        int needWide = Math.max(64, x2 - x1), needTall = Math.max(64, y2 - y1);
        if (needWide > wide[BODY] || needTall > tall[BODY]) {
            wide[BODY] = Math.max(wide[BODY], needWide + 63 & ~63);
            tall[BODY] = Math.max(tall[BODY], needTall + 63 & ~63);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            makePage(BODY);
        }
        box[0] = x1 / (float) outWide;
        box[1] = y1 / (float) outTall;
        box[2] = outWide / (float) wide[BODY];
        box[3] = outTall / (float) tall[BODY];
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frames[BODY]);
        GLES20.glViewport(-x1, -y1, outWide, outTall);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
    }

    private void readyLayer() {
        if (wide[LAYER] != 0) return;
        wide[LAYER] = outWide;
        tall[LAYER] = outTall;
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
        makePage(LAYER);
    }

    private void drawCalls(LightSheet sheet, int begin, int stop) {
        float[] last = null;
        boolean first = true;
        int mode = -1;
        for (int i = begin; i < stop; i++) {
            if (solo && sheet.kind[i] != LightSheet.DRAW) continue;
            if (sheet.kind[i] == LightSheet.OPEN) {
                readyLayer();
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frames[LAYER]);
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
                continue;
            }
            boolean close = sheet.kind[i] == LightSheet.CLOSE;
            if (close) GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frames[FRONT_PAGE]);
            Bitmap picture = sheet.art[i];
            if (close) {
                sprite.bind("uArt", 1, textures[LAYER]);
                sprite.set("uArtSize", outWide, outTall);
            } else if (picture == null) {
                sprite.bind("uArt", 1, plainTexture);
                sprite.set("uArtSize", 1f, 1f);
            } else {
                Skin skin = skin(picture);
                if (skin == null) continue;
                sprite.bind("uArt", 1, skin.id);
                sprite.set("uArtSize", skin.wide, skin.tall);
            }
            float[] filter = sheet.filter[i];
            if (first || filter != last) {
                sprite.set("uTinted", filter == null ? 0f : 1f);
                if (filter != null) {
                    for (int row = 0; row < 4; row++) {
                        for (int k = 0; k < 4; k++) turn[k * 4 + row] = filter[row * 5 + k];
                        lift[row] = filter[row * 5 + 4] / 255f;
                    }
                    GLES20.glUniformMatrix4fv(sprite.spot("uTurn"), 1, false, turn, 0);
                    sprite.set("uLift", lift[0], lift[1], lift[2], lift[3]);
                }
                last = filter;
                first = false;
            }
            int wanted = close ? 0 : sheet.mode[i];
            if (wanted != mode) {
                mode = wanted;
                GLES20.glBlendFunc(mode == 2 ? GLES20.GL_DST_ALPHA : GLES20.GL_ONE, mode == 1 ? GLES20.GL_ONE : GLES20.GL_ONE_MINUS_SRC_ALPHA);
            }
            int end = i + 1 < sheet.calls ? sheet.from[i + 1] : sheet.quads;
            if (end > sheet.from[i]) GLES20.glDrawElements(GLES20.GL_TRIANGLES, (end - sheet.from[i]) * 6, GLES20.GL_UNSIGNED_SHORT, sheet.from[i] * 12);
        }
    }

    private Skin skin(Bitmap picture) {
        Skin skin = skins.get(picture);
        if (picture.isRecycled()) return null;
        int stamp = picture.getGenerationId();
        if (skin == null) {
            int[] value = new int[1];
            GLES20.glGenTextures(1, value, 0);
            skin = new Skin();
            skin.id = value[0];
            skin.stamp = stamp - 1;
            skins.put(picture, skin);
        }
        if (skin.stamp != stamp) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, skin.id);
            shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_CLAMP_TO_EDGE);
            try {
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, picture, 0);
            } catch (RuntimeException e) {
                return null;
            }
            skin.stamp = stamp;
            skin.wide = picture.getWidth();
            skin.tall = picture.getHeight();
        }
        skin.used = turnNumber;
        return skin;
    }

    private void forgetSkins() {
        java.util.Iterator<Skin> each = skins.values().iterator();
        while (each.hasNext()) {
            Skin skin = each.next();
            if (turnNumber - skin.used < IDLE_FRAMES) continue;
            GLES20.glDeleteTextures(1, new int[] {skin.id}, 0);
            each.remove();
        }
    }

    private void readyNext(final Bitmap plain, final boolean night) {
        final int key = night ? -2 : -1;
        synchronized (art) {
            if (art.get(key) != null || !asking.add(key)) return;
        }
        errands.post(() -> {
            Bitmap made = null;
            try {
                made = gutters(LightScene.split(plain, night), key);
            } catch (OutOfMemoryError | RuntimeException e) {
                Log.w("LightView", "Next art: " + e);
            }
            synchronized (art) {
                asking.remove(key);
                if (made != null) {
                    if (art.size() > 9) art.clear();
                    art.put(key, made);
                }
            }
        });
    }

    private boolean readyArt(LightScene s, boolean other) {
        final int key = other ? s.nightArt ? -1 : -2 : s.artKey();
        Bitmap sheet;
        boolean ask = false;
        synchronized (art) {
            sheet = art.get(key);
            if (sheet == null && !asking.contains(key)) {
                asking.add(key);
                ask = true;
            }
        }
        if (ask && patient) {
            Bitmap made = null;
            try {
                made = gutters(s.makeArt(other), key);
            } catch (OutOfMemoryError | RuntimeException e) {
                broken = true;
            }
            synchronized (art) {
                asking.remove(key);
                if (made != null) {
                    if (art.size() > 9) art.clear();
                    art.put(key, made);
                }
            }
            sheet = made;
        } else if (ask) {
            final LightScene copy = new LightScene();
            copy.copy(s);
            errands.post(() -> {
                Bitmap made = null;
                try {
                    made = gutters(copy.makeArt(other), key);
                } catch (OutOfMemoryError | RuntimeException e) {
                    Log.w("LightView", "Art: " + e);
                }
                synchronized (art) {
                    asking.remove(key);
                    if (made == null) {
                        broken = true;
                    } else {
                        if (art.size() > 9) art.clear();
                        art.put(key, made);
                    }
                }
                requestRender();
            });
        }
        if (other) {
            if (sheet != null && otherShown != key) {
                GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, artTextures[1]);
                shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_CLAMP_TO_EDGE);
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, sheet, 0);
                otherShown = key;
            }
            return sheet != null;
        }
        if (sheet == null) return artShown[0] != Integer.MIN_VALUE;
        if (artShown[0] != key) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, artTextures[0]);
            shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, sheet, 0);
            artShown[0] = key;
            artShown[1] = sheet.getWidth() / LightScene.LAYERS - 2 << 16 | sheet.getHeight();
            Integer row;
            synchronized (art) {
                row = crests.get(key);
            }
            crestRow = row == null ? 0 : row;
        }
        return true;
    }

    private Bitmap gutters(Bitmap made, int key) {
        if (made == null) return null;
        int sheet = made.getWidth(), tall = made.getHeight(), cell = sheet / LightScene.LAYERS, room = cell + 2;
        int[] from = new int[sheet * tall], to = new int[room * LightScene.LAYERS * tall];
        made.getPixels(from, 0, sheet, 0, 0, sheet, tall);
        int top = tall;
        for (int y = 0; y < tall; y++) {
            for (int k = 0; k < LightScene.LAYERS; k++) {
                int read = y * sheet + k * cell, write = y * room * LightScene.LAYERS + k * room;
                System.arraycopy(from, read, to, write + 1, cell);
                to[write] = from[read + cell - 1];
                to[write + cell + 1] = from[read];
                if (k < 2 || y >= top) continue;
                for (int x = 0; x < cell; x++) {
                    if (from[read + x] >>> 24 > 8) {
                        top = y;
                        break;
                    }
                }
            }
        }
        synchronized (art) {
            crests.put(key, top);
        }
        return Pixels.make(to, room * LightScene.LAYERS, tall);
    }

    private void readBolts(LightScene s) {
        if (s.boltCount <= 0 || s.boltSerial == boltSerial) return;
        boltSerial = s.boltSerial;
        boltTime = s.time;
        Random dice = new Random(boltSerial * 31L + 5L);
        boltMesh.clear();
        pour = boltMesh;
        poured = 0;
        boolean hit = s.hitPower > 0f && s.hitAge < 0.4f;
        float broad = hit ? 1.9f : 1.45f;
        int stops = 0;
        for (int i = 0; i < s.boltCount && stops < path.length / 2 - 1; i++) {
            float x1 = s.bolts[i * 4], y1 = s.bolts[i * 4 + 1];
            if (i > 0 && (Math.abs(x1 - path[stops * 2 - 2]) > 0.5f || Math.abs(y1 - path[stops * 2 - 1]) > 0.5f)) continue;
            if (i == 0) {
                path[0] = x1;
                path[1] = y1;
                stops = 1;
            }
            path[stops * 2] = s.bolts[i * 4 + 2];
            path[stops * 2 + 1] = s.bolts[i * 4 + 3];
            stops++;
        }
        ribbon(stops, s.unit * (hit ? 64f : 42f), 1f, 1f);
        for (int i = 0; i < s.boltCount; i++) {
            float x1 = s.bolts[i * 4], y1 = s.bolts[i * 4 + 1], x2 = s.bolts[i * 4 + 2], y2 = s.bolts[i * 4 + 3];
            if (i == 0) strikeX = (x1 + x2) / 2f / s.width;
            boolean branch = i + 1 < s.boltCount && s.bolts[i * 4 + 4] == x1 && s.bolts[i * 4 + 5] == y1;
            branch |= i > 0 && s.bolts[i * 4 - 2] != x1;
            crackle(dice, x1, y1, x2, y2, s.unit * broad * (branch ? 7f : 15f), branch ? 0.55f : 1f, 5);
            if (dice.nextFloat() < 0.55f) {
                float length = (0.5f + dice.nextFloat()) * (float) Math.hypot(x2 - x1, y2 - y1);
                double angle = Math.atan2(y2 - y1, x2 - x1) + (dice.nextFloat() - 0.5f) * 2.0;
                float x = x2, y = y2;
                for (int k = 0; k < 3; k++) {
                    float nx = x + (float) Math.cos(angle) * length * 0.5f, ny = y + (float) Math.sin(angle) * length * 0.5f;
                    crackle(dice, x, y, nx, ny, s.unit * broad * (5.5f - k * 1.4f), 0.5f - k * 0.13f, 4);
                    angle += (dice.nextFloat() - 0.5f) * 1.2;
                    x = nx;
                    y = ny;
                }
            }
        }
        strikeY = 0.24f;
        boltPoints = poured;
        boltMesh.position(0);
        if (boltBuffer == 0) {
            int[] value = new int[1];
            GLES20.glGenBuffers(1, value, 0);
            boltBuffer = value[0];
        }
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, boltBuffer);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, Math.max(1, boltPoints) * 24, boltMesh, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }

    private void crackle(Random dice, float x1, float y1, float x2, float y2, float width, float show, int cuts) {
        float length = Math.max(0.01f, (float) Math.hypot(x2 - x1, y2 - y1));
        float acrossX = -(y2 - y1) / length, acrossY = (x2 - x1) / length;
        path[0] = x1;
        path[1] = y1;
        for (int i = 1; i <= cuts; i++) {
            float t = i / (float) cuts;
            float jolt = i == cuts ? 0f : (dice.nextFloat() - 0.5f) * length * 0.22f;
            path[i * 2] = x1 + (x2 - x1) * t + acrossX * jolt;
            path[i * 2 + 1] = y1 + (y2 - y1) * t + acrossY * jolt;
        }
        ribbon(cuts + 1, width, show, 0f);
    }

    private void ribbon(int count, float width, float show, float soft) {
        if (count < 2 || (poured + (count - 1) * 6) * 6 > pour.capacity()) return;
        float lastX = 0f, lastY = 0f, lastOx = 0f, lastOy = 0f;
        for (int i = 0; i < count; i++) {
            float x = path[i * 2], y = path[i * 2 + 1];
            int before = Math.max(0, i - 1), after = Math.min(count - 1, i + 1);
            float inX = x - path[before * 2], inY = y - path[before * 2 + 1], outX = path[after * 2] - x, outY = path[after * 2 + 1] - y;
            float inLong = Math.max(0.01f, (float) Math.hypot(inX, inY)), outLong = Math.max(0.01f, (float) Math.hypot(outX, outY));
            float ux = inX / inLong + outX / outLong, uy = inY / inLong + outY / outLong;
            float size = (float) Math.hypot(ux, uy);
            if (i == 0 || i == count - 1) {
                size = 2f;
                ux = i == 0 ? outX / outLong : inX / inLong;
                uy = i == 0 ? outY / outLong : inY / inLong;
            } else if (size < 0.2f) {
                ux = inX / inLong;
                uy = inY / inLong;
            } else {
                ux /= size;
                uy /= size;
            }
            float tuck = width * Math.max(0.3f, Math.min(1f, size * size / 4f + 0.1f));
            float ox = -uy * tuck, oy = ux * tuck;
            if (i > 0) {
                corner(lastX - lastOx, lastY - lastOy, -1f, soft, show);
                corner(lastX + lastOx, lastY + lastOy, 1f, soft, show);
                corner(x - ox, y - oy, -1f, soft, show);
                corner(x - ox, y - oy, -1f, soft, show);
                corner(lastX + lastOx, lastY + lastOy, 1f, soft, show);
                corner(x + ox, y + oy, 1f, soft, show);
            }
            lastX = x;
            lastY = y;
            lastOx = ox;
            lastOy = oy;
        }
    }

    private void corner(float x, float y, float side, float soft, float show) {
        pour.put(x).put(y).put(side).put(soft).put(show).put(0f);
        poured++;
    }

    private static float pulse(float age, float at, float size, float fade) {
        return age < at ? 0f : size * (float) Math.exp(-(age - at) * fade);
    }

    private float boltShow(LightScene s) {
        float age = s.time - boltTime;
        if (age < 0f || age > 1f || boltPoints == 0) return 0f;
        float hold = s.hitPower > 0f && s.hitAge < 1.2f ? 0.55f : 1f;
        return Math.min(1.5f, pulse(age, 0f, 1.3f, 7.5f * hold) + pulse(age, 0.19f, 0.85f, 6.5f * hold));
    }

    private float flash(LightScene s, float struck) {
        float glow = struck;
        if (s.storm > 0.35f) {
            float slot = s.time / 2.3f;
            int turn = (int) Math.floor(slot);
            float part = (slot - turn) * 2.3f;
            Random dice = new Random(turn * 7919L + 3L);
            if (dice.nextFloat() < 0.62f) {
                float at = dice.nextFloat() * 1.4f;
                float sheet = pulse(part, at, 0.46f, 4.2f) * Math.min(1f, (s.storm - 0.35f) * 3f);
                if (sheet > glow) {
                    strikeX = dice.nextFloat();
                    strikeY = 0.08f + 0.22f * dice.nextFloat();
                    glow = sheet;
                }
            }
        }
        glow *= s.flashSize;
        return glow * 1.12f / (1f + 0.5f * glow);
    }

    private void paint(LightScene s, boolean lens) {
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glEnableVertexAttribArray(0);
        flat();
        readBolts(s);
        if (s.pile > 0.01f) {
            driftBytes.clear();
            driftBytes.put(s.drifts);
            driftBytes.position(0);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, driftTexture);
            shape(GLES20.GL_TEXTURE_2D, GLES20.GL_LINEAR, GLES20.GL_REPEAT);
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, SnowField.WIDE, SnowField.TALL, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, driftBytes);
        }
        float struck = boltShow(s);
        if (struck > 0.02f && boltPoints > 0) {
            strikeX = Math.max(0f, Math.min(1f, boltMesh.get(0) / s.width));
            strikeY = 0.22f;
        }
        float flash = flash(s, struck);

        float floor = s.groundSide > 0f ? Math.min(1f, s.groundY / s.height + 0.012f) : Math.max(0f, s.groundY / s.height - 0.012f);
        beat++;
        boolean fresh = beat < 6 || s.blur > 0.01f, all = fresh || flash > 0.02f;
        if (all || beat % 2 == 1) {
        use(clouds, SKY);
        trim(SKY, floor, s.groundSide > 0f);
        clouds.bind("uNoise", 1, noiseTexture);
        clouds.set("uSize", s.width, s.height);
        clouds.set("uScroll", s.scroll);
        clouds.set("uDepth", s.depth);
        clouds.set("uLook", s.look);
        clouds.set("uSun", s.sunX, s.sunSideY());
        clouds.set("uWarm", s.warm[0], s.warm[1], s.warm[2]);
        clouds.set("uFog", s.fog[0], s.fog[1], s.fog[2]);
        clouds.set("uTop", s.top[0], s.top[1], s.top[2]);
        clouds.set("uPower", s.power);
        clouds.set("uNight", s.night);
        clouds.set("uDim", s.dim);
        clouds.set("uStorm", s.storm);
        clouds.set("uWet", s.wet);
        clouds.set("uFlash", flash);
        clouds.set("uStrike", strikeX, strikeY);
        clouds.set("uTime", s.drift);
        clouds.set("uClouds", s.clouds);
        clouds.set("uGain", Math.max(s.night, s.boost));
        clouds.set("uSunny", s.sunny);
        clouds.set("uPuffs", s.puffs);
        clouds.set("uLow", s.low);
        clouds.set("uBand", s.band[0], s.band[1], s.band[2], s.band[3]);
        clouds.set("uGround", s.groundY, s.groundSide);
        fill();
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
        }

        boolean both = s.plainOther != null && otherShown != Integer.MIN_VALUE && twin != null, half = both && s.artMix > 0.002f && s.artMix < 0.998f;
        Kit backdrop = half ? twin : this.backdrop;
        float murk = (1f - 0.80f * s.storm) * (1f - 0.35f * s.dim);
        GLES20.glClearColor(s.fog[0] * murk, s.fog[1] * murk, s.fog[2] * murk, 0.05f);
        use(backdrop, BACK);
        GLES20.glClearColor(0f, 0f, 0f, 0f);
        trim(BACK, floor, s.groundSide > 0f);
        backdrop.bind("uArt", 1, artTextures[both && s.artMix >= 0.998f ? 1 : 0]);
        if (half) {
            backdrop.bind("uArt2", 3, artTextures[1]);
            backdrop.set("uTwin", s.artMix);
        }
        backdrop.set("uLow", s.low);
        backdrop.set("uAiry", s.airy);
        backdrop.set("uBand", s.band[0], s.band[1], s.band[2], s.band[3] * (1f - s.storm));
        backdrop.set("uStars", s.stars * (1f - s.storm) * (1f - 0.9f * s.wet));
        backdrop.bind("uSky", 2, textures[SKY]);
        float gridWide = artShown[1] >> 16, gridTall = artShown[1] & 0xFFFF;
        backdrop.set("uFine", Math.min(1f, gridWide / s.tile * s.width / wide[BACK]), Math.min(1f, gridTall / tall[BACK]));
        backdrop.set("uCrest", (crestRow - 14f * Math.max(0.2f, s.depth)  * gridTall / 256f) * s.height / gridTall);
        backdrop.set("uSize", s.width, s.height);
        backdrop.set("uGrid", artShown[1] >> 16, artShown[1] & 0xFFFF);
        backdrop.set("uTile", s.tile);
        backdrop.set("uScroll", s.scroll);
        backdrop.set("uDepth", s.depth);
        backdrop.set("uLook", s.look);
        backdrop.set("uSun", s.sunX, s.sunSideY());
        backdrop.set("uSunArt", s.sunArtX, s.sunArtY);
        backdrop.set("uBandX", s.bandX);
        backdrop.set("uDisk", s.disk);
        backdrop.set("uWarm", s.warm[0], s.warm[1], s.warm[2]);
        backdrop.set("uFog", s.fog[0], s.fog[1], s.fog[2]);
        backdrop.set("uTop", s.top[0], s.top[1], s.top[2]);
        backdrop.set("uFlat", s.plain);
        backdrop.set("uPower", s.power);
        backdrop.set("uNight", s.night);
        backdrop.set("uDim", s.dim);
        backdrop.set("uStorm", s.storm);
        backdrop.set("uWet", s.wet);
        backdrop.set("uFlash", flash);
        backdrop.set("uStrike", strikeX, strikeY);
        backdrop.set("uTime", s.time);
        backdrop.set("uGain", Math.max(s.night, s.boost));
        backdrop.set("uSunny", s.sunny);
        backdrop.set("uSunSize", s.sunSize);
        backdrop.set("uPile", s.pile);
        backdrop.set("uHazy", s.haze);
        backdrop.set("uGround", s.groundY, s.groundSide);
        fillOpen(s);
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
        if (struck > 0.02f) drawBolts(s, struck);
        boolean falling = (s.wet > 0.01f || s.snow > 0.01f) && buildWeather();
        if (falling) {
            keepFalling(s);
            drawRain(s, false, flash);
            flat();
        }

        use(bright, GLOW);
        bindFront(bright);
        bright.bind("uBack", 1, textures[BACK]);
        bright.set("uKnee", 0.80f - 0.14f * s.night - 0.10f * s.storm);
        fill();

        if (fresh || beat % 2 == 0) {
            use(beams, RAYS);
            beams.bind("uArt", 1, textures[GLOW]);
            beams.bind("uBack", 2, textures[BACK]);
            beams.set("uSun", s.sunX, s.sunY);
            beams.set("uShape", wide[RAYS], tall[RAYS]);
            beams.set("uShift", s.time * 0.22f);
            fill();
            blur(RAYS, RAYS_SWAP, 1f);
        }

        blur(GLOW, GLOW_SWAP, 1f);
        if (fresh || beat % 2 == 1) {
            shrink(GLOW, HAZE);
            blur(HAZE, HAZE_SWAP, 1.3f);
            shrink(HAZE, WIDE);
            blur(WIDE, WIDE_SWAP, 1.5f);
        }

        use(blend, GLOW_SWAP);
        blend.bind("uGlow", 1, textures[GLOW]);
        blend.bind("uHaze", 2, textures[HAZE]);
        blend.bind("uWide", 3, textures[WIDE]);
        blend.bind("uRays", 4, textures[RAYS]);
        fill();

        if (s.blur > 0.01f) {
            finish(s, lens, flash, frames[VEIL], wide[VEIL], tall[VEIL]);
            for (int i = 0; i < 4; i++) blur(VEIL, VEIL_SWAP, 1f + i * 0.45f);
        }
        if (s.blur < 0.99f) {
            finish(s, lens, flash, 0, outWide, outTall);
            if (s.hitPower > 0f && s.flashSize > 0.01f) {
                if (struck > 0.02f && s.hitAge < 1.2f) drawBolts(s, struck);
                drawArcs(s);
            }
            if (!falling && s.flurryCount > 0) drawPuffs(s, flash);
            if (!falling && s.dust > 0.01f && builtTier < LOW) {
                drawDust(s);
                flat();
            }
            if (falling) {
                if (s.wet > 0.01f && splash == null && !noSplash) buildSplash();
                if (s.wet > 0.01f && splash != null) drawSplashes(s, flash);
                if (s.flurryCount > 0) drawPuffs(s, flash);
                drawRain(s, true, flash);
                flat();
            }
        }
        if (s.blur > 0.01f) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glViewport(0, 0, outWide, outTall);
            if (s.blur >= 0.99f) GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            GLES20.glUseProgram(smooth.id);
            smooth.bind("uArt", 1, textures[VEIL]);
            smooth.set("uStep", 1f / wide[VEIL], 0f);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendColor(0f, 0f, 0f, Math.min(1f, s.blur));
            GLES20.glBlendFunc(GLES20.GL_CONSTANT_ALPHA, GLES20.GL_ONE_MINUS_CONSTANT_ALPHA);
            fill();
            GLES20.glDisable(GLES20.GL_BLEND);
        }
        GLES20.glDisableVertexAttribArray(0);
    }

    private void drawArcs(LightScene s) {
        float left = 1f - s.hitAge / 2.1f;
        if (s.hitPower <= 0f || left <= 0f || s.birdSize <= 0f) return;
        int turn = (int) (s.time * 22f);
        if (turn != arcTurn) {
            arcTurn = turn;
            Random dice = new Random(turn * 91L + 7L);
            arcMesh.clear();
            pour = arcMesh;
            poured = 0;
            int count = Math.round((3f + 4f * left) * Math.min(1.5f, s.hitPower));
            for (int i = 0; i < count; i++) {
                double angle = dice.nextFloat() * Math.PI * 2.0;
                float x = s.birdX + (float) Math.cos(angle) * s.birdSize * 0.7f, y = s.birdY + (float) Math.sin(angle) * s.birdSize * 0.6f;
                float step = s.birdSize * (0.55f + 1.1f * dice.nextFloat()) * (0.6f + 0.6f * left);
                for (int k = 0; k < 3; k++) {
                    angle += (dice.nextFloat() - 0.5f) * 1.5;
                    float nx = x + (float) Math.cos(angle) * step, ny = y + (float) Math.sin(angle) * step;
                    crackle(dice, x, y, nx, ny, s.unit * (9f - k * 2.4f), 0.95f - k * 0.25f, 4);
                    x = nx;
                    y = ny;
                }
            }
            arcPoints = poured;
            arcMesh.position(0);
        }
        drawMesh(s, arcMesh, arcPoints, Math.min(1f, left * 1.6f) * Math.min(1.3f, 0.3f + s.flashSize));
    }

    private void drawBolts(LightScene s, float show) {
        drawMesh(s, boltMesh, boltPoints, show * Math.min(1.35f, 0.35f + s.flashSize * 0.8f));
    }

    private void drawMesh(LightScene s, FloatBuffer mesh, int points, float show) {
        if (points <= 0 || show <= 0.01f) return;
        if (bolt == null && !noBolt) buildBolt();
        if (noBolt) return;
        GLES20.glUseProgram(bolt.id);
        bolt.set("uSize", s.width, s.height);
        bolt.set("uShow", show);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
        GLES20.glColorMask(true, true, true, false);
        if (mesh == boltMesh && boltBuffer != 0) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, boltBuffer);
            GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 24, 0);
            GLES20.glEnableVertexAttribArray(1);
            GLES20.glVertexAttribPointer(1, 4, GLES20.GL_FLOAT, false, 24, 8);
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        } else {
            seeds(mesh);
        }
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, points);
        GLES20.glDisableVertexAttribArray(1);
        GLES20.glColorMask(true, true, true, true);
        GLES20.glDisable(GLES20.GL_BLEND);
        flat();
    }

    private void startDrops(Kit kit) {
        GLES20.glUseProgram(kit.id);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glColorMask(true, true, true, false);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers[0]);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, buffers[1]);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 24, 0);
        GLES20.glEnableVertexAttribArray(1);
        GLES20.glVertexAttribPointer(1, 4, GLES20.GL_FLOAT, false, 24, 8);
    }

    private void endDrops() {
        GLES20.glDisableVertexAttribArray(1);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);
        GLES20.glColorMask(true, true, true, true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    private void tint(Kit kit, LightScene s, float flash, float lift) {
        float base = (0.56f + 0.24f * (1f - s.night) - 0.16f * s.storm) * lift;
        kit.set("uTint", Math.min(1.4f, base * 0.92f + flash * 0.70f), Math.min(1.4f, base * 0.98f + flash * 0.82f), Math.min(1.4f, base * 1.06f + flash));
    }

    private float fallTime, fallSeen;

    private void keepFalling(LightScene s) {
        float gone = s.time - fallSeen;
        fallSeen = s.time;
        if (gone < 0f || gone > 1f) gone = 0.016f;
        fallTime = (fallTime + gone) % 2400f;
    }

    private void drawRain(LightScene s, boolean near, float flash) {
        if (s.snow > 0f && flakes == null) buildFlakes();
        Kit rain = s.snow > 0f ? flakes : this.rain;
        if (rain == null) return;
        startDrops(rain);
        rain.set("uSize", s.width, s.height);
        rain.set("uUnit", s.unit);
        rain.set("uTime", fallTime);
        rain.set("uSlant", s.snow > 0f ? s.wind * 0.4f : s.wind);
        rain.set("uNear", near ? 1f : 0f);
        rain.set("uSide", s.groundSide);
        rain.set("uRoll", s.groundScroll);
        rain.set("uBird", s.birdX, s.groundSide > 0f ? s.birdY : s.height - s.birdY, s.birdSize);
        rain.set("uShow", s.snow > 0f ? s.falling : Math.min(1f, s.wet * 1.4f));
        if (s.snow > 0f) rain.set("uTint", 0.96f - 0.22f * s.night, 0.98f - 0.16f * s.night, 1f);
        else tint(rain, s, flash, 1.12f);
        float broad = Math.max(1f, s.width / (float) s.height * 1.3f);
        float share = (s.snow > 0f ? 0.32f + 0.30f * s.falling : 0.44f + 0.28f * s.storm) * Math.min(1.35f, broad) * (near ? 0.62f : 0.85f) * s.rain * (1f + 0.3f * s.pour) * (builtTier == LOW ? 0.65f : 1f);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, Math.min(DROPS, Math.round(DROPS * share)) * 6, GLES20.GL_UNSIGNED_SHORT, 0);
        endDrops();
    }

    private void drawPuffs(LightScene s, float flash) {
        if (puff == null && !noPuff) puff = kit(PUFF_V, PUFF_F);
        noPuff = puff == null;
        if (noPuff) return;
        puffMesh.clear();
        for (int i = 0; i < s.flurryCount; i++) {
            float x = s.flurry[i * 5], y = s.flurry[i * 5 + 1], size = s.flurry[i * 5 + 2], show = s.flurry[i * 5 + 3], kind = s.flurry[i * 5 + 4];
            for (int k = 0; k < 6; k++) {
                float u = k == 0 || k == 2 || k == 3 ? -1f : 1f, v = k == 0 || k == 1 || k == 4 ? -1f : 1f;
                puffMesh.put(x + u * size).put(y + v * size * s.groundSide).put(u).put(v).put(show).put(kind);
            }
        }
        GLES20.glUseProgram(puff.id);
        puff.set("uSize", s.width, s.height);
        puff.set("uFlash", flash);
        float bright = 0.80f + 0.24f * Math.min(1f, s.power * 1.4f);
        puff.set("uTint", bright * 0.95f * (1f - 0.30f * s.night), bright * 0.98f * (1f - 0.26f * s.night), bright * 1.03f * (1f - 0.17f * s.night));
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glColorMask(true, true, true, false);
        puffMesh.position(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 24, puffMesh);
        GLES20.glEnableVertexAttribArray(1);
        FloatBuffer sides = puffMesh.duplicate();
        sides.position(2);
        GLES20.glVertexAttribPointer(1, 4, GLES20.GL_FLOAT, false, 24, sides.slice());
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, s.flurryCount * 6);
        GLES20.glDisableVertexAttribArray(1);
        GLES20.glColorMask(true, true, true, true);
        GLES20.glDisable(GLES20.GL_BLEND);
        flat();
    }

    private void drawDust(LightScene s) {
        if (dust == null && !noDust) dust = kit(DUST_V, DUST_F);
        noDust = dust == null;
        if (noDust) return;
        startDrops(dust);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
        dust.bind("uGlow", 1, textures[GLOW_SWAP]);
        dust.set("uSize", s.width, s.height);
        dust.set("uTime", s.time);
        dust.set("uScroll", s.groundScroll);
        dust.set("uGround", s.groundY, s.groundSide);
        boolean embers = s.warm[0] > s.warm[2] * 1.25f;
        float n = s.night;
        float red = embers ? s.warm[0] * 1.2f : 0.66f, green = embers ? s.warm[1] * 1.2f : 0.85f, blue = embers ? s.warm[2] * 1.2f : 0.36f;
        dust.set("uTint", s.warm[0] * (1f - n) + red * n, s.warm[1] * (1f - n) + green * n, s.warm[2] * (1f - n) + blue * n);
        dust.set("uLift", 0.16f + 0.84f * n, 1.1f * (1f - n));
        int count = Math.min(200, Math.round(46f * s.dust * Math.max(1f, s.width / (float) s.height * 1.6f)));
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, count * 6, GLES20.GL_UNSIGNED_SHORT, 0);
        endDrops();
    }

    private void drawSplashes(LightScene s, float flash) {
        startDrops(splash);
        splash.set("uSize", s.width, s.height);
        splash.set("uUnit", s.unit);
        splash.set("uTime", fallTime);
        splash.set("uScroll", s.groundScroll);
        splash.set("uGround", s.groundY, s.groundSide);
        int many = 0;
        while (many < SEEN && s.pipes[many * 4 + 1] > 0f) many++;
        GLES20.glUniform4fv(splash.spot("uPipe"), SEEN, s.pipes, 0);
        splash.set("uMany", many);
        tint(splash, s, flash, 1.05f);
        float share = (0.13f + 0.14f * s.storm) * Math.min(1f, s.wet * 1.5f) * s.rain * Math.max(1f, s.width / (float) s.height * 1.4f);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, Math.min(DROPS, Math.round(DROPS * share)) * 6, GLES20.GL_UNSIGNED_SHORT, 0);
        endDrops();
    }

    private void finish(LightScene s, boolean lens, float flash, int frame, int width, int height) {
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frame);
        GLES20.glViewport(0, 0, width, height);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
        float edge = Math.max(0f, Math.min(s.height, s.groundY - s.groundSide * s.snowTop));
        float top = s.groundSide > 0f ? 0f : edge, bottom = s.groundSide > 0f ? edge : s.height;
        int spans = 0;
        for (int i = 0; i < LightScene.PIPES; i++) {
            float half = s.pipes[i * 4 + 1];
            if (half <= 0f) continue;
            float from = Math.max(0f, s.pipes[i * 4] - half - s.unit * 4f), to = Math.min(s.width, s.pipes[i * 4] + half + s.unit * 4f);
            if (to <= from) continue;
            int at = spans++;
            while (at > 0 && span[at * 2 - 2] > from) {
                span[at * 2] = span[at * 2 - 2];
                span[at * 2 + 1] = span[at * 2 - 1];
                at--;
            }
            span[at * 2] = from;
            span[at * 2 + 1] = to;
        }
        int base = builtTier == 0 ? 6 : 0, set = base + (lens ? 3 : 0);
        dress(s, ends[base + (s.bare ? 2 : 1)], flash);
        float done = 0f;
        for (int i = 0; i <= spans; i++) {
            part(s, done, i < spans ? span[i * 2] : s.width, top, bottom, width, height);
            if (i < spans) done = Math.max(done, span[i * 2 + 1]);
        }
        dress(s, ends[set], flash);
        done = 0f;
        for (int i = 0; i < spans; i++) {
            part(s, Math.max(done, span[i * 2]), span[i * 2 + 1], top, bottom, width, height);
            done = Math.max(done, span[i * 2 + 1]);
        }
        float reach = s.birdSize * 2.3f;
        part(s, s.birdX - reach, s.birdX + reach, Math.max(top, s.birdY - reach), Math.min(bottom, s.birdY + reach), width, height);
        dress(s, ends[base + 5], flash);
        ground = true;
        int strips = Math.max(1, (spans + 2) / 3);
        for (int i = 0; i < strips; i++) {
            part(s, s.width * i / (float) strips, s.width * (i + 1) / (float) strips, s.groundSide > 0f ? edge : 0f, s.groundSide > 0f ? s.height : edge, width, height);
        }
        ground = false;
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
        if (lens && !noLens && ends[base + 4] != null) drawBeads(s, ends[base + 4], flash);
    }

    private final FloatBuffer beadMesh = direct(BEADS * 36);
    private static final int BEADS = 240;

    private static float luck(int x, int y, int turn) {
        int h = x * 374761393 + y * 668265263 + turn * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777216f;
    }

    private int beads(LightScene s, float cells, float shift, float time, int seed, int made) {
        float cell = s.height / cells, room = s.birdSize * 1.5f;
        int right = (int) Math.floor(s.width / cell + shift), down = (int) Math.floor(cells + shift);
        for (int y = (int) Math.floor(shift); y <= down; y++) {
            for (int x = (int) Math.floor(shift); x <= right && made < BEADS; x++) {
                float b = luck(x, y, seed + 1);
                if (b < 0.52f) continue;
                float a = luck(x, y, seed), c = luck(x, y, seed + 2), life = time * (0.05f + 0.07f * a) + b;
                life -= (float) Math.floor(life);
                float size = (0.05f + 0.10f * c) * smooth(0f, 0.06f, life) * (1f - smooth(0.72f, 1f, life)) * smooth(0f, 0.35f, s.wet * 1.4f - a * 0.65f);
                if (size < 0.004f) continue;
                float midX = (x + 0.28f + 0.44f * a - shift) * cell, midY = (y + 0.25f + 0.30f * c + 0.22f * life * life * life - shift) * cell;
                float reach = size * 1.18f + 0.014f;
                if (Math.hypot(midX - s.birdX, midY - s.birdY) + reach * cell < room) continue;
                for (int k = 0; k < 6; k++) {
                    float u = k == 0 || k == 2 || k == 3 ? -reach : reach, v = k == 0 || k == 1 || k == 4 ? -reach : reach;
                    beadMesh.put(midX + u * cell).put(midY + v * cell).put(u).put(v).put(size).put(a);
                }
                made++;
            }
        }
        return made;
    }

    private static float smooth(float low, float high, float x) {
        float t = Math.max(0f, Math.min(1f, (x - low) / (high - low)));
        return t * t * (3f - 2f * t);
    }

    private void drawBeads(LightScene s, Kit kit, float flash) {
        beadMesh.clear();
        int made = beads(s, 11f, 3.7f, s.time * 1.3f, 11, 0);
        made = beads(s, 5f, 0f, s.time, 5, made);
        if (made == 0) return;
        dress(s, kit, flash);
        pack(s, 0f, s.width);
        seeds(beadMesh);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, made * 6);
        GLES20.glDisableVertexAttribArray(1);
        flat();
    }

    private void seeds(FloatBuffer mesh) {
        mesh.position(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 24, mesh);
        GLES20.glEnableVertexAttribArray(1);
        FloatBuffer sides = mesh.duplicate();
        sides.position(2);
        GLES20.glVertexAttribPointer(1, 4, GLES20.GL_FLOAT, false, 24, sides.slice());
    }

    private void flat() {
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, corners);
    }

    private Kit worn;
    private boolean ground;
    private final float[] near = new float[SEEN * 4];
    private final float[] grains = new float[SEEN];

    private void pack(LightScene s, float left, float right) {
        int many = 0;
        float deep = s.groundSide > 0f ? s.height - s.groundY : s.groundY, slope = (1.05f + 1.15f * s.low) * deep / s.height;
        for (int i = 0; i < LightScene.PIPES && many < SEEN; i++) {
            float half = s.pipes[i * 4 + 1], x = s.pipes[i * 4];
            if (half <= 0f) continue;
            float reach = half + s.unit * 4f, from = x - reach, to = x + reach;
            if (ground) {
                float thrown = x + (x - s.sunX * s.width) * slope, wide = half * 1.2f + s.unit * 15f;
                from = Math.min(from - s.unit * 3f, thrown - wide);
                to = Math.max(to + s.unit * 3f, thrown + wide);
            }
            if (to < left || from > right) continue;
            System.arraycopy(s.pipes, i * 4, near, many * 4, 4);
            rows[many] = i;
            grains[many] = s.grain[i];
            many++;
        }
        for (int i = many; i < SEEN; i++) near[i * 4 + 1] = 0f;
        GLES20.glUniform4fv(worn.spot("uPipe"), SEEN, near, 0);
        GLES20.glUniform1fv(worn.spot("uRow"), SEEN, rows, 0);
        GLES20.glUniform1fv(worn.spot("uGrain"), SEEN, grains, 0);
        worn.set("uMany", many);
    }

    private void part(LightScene s, float left, float right, float top, float bottom, int width, int height) {
        int x1 = Math.max(0, Math.round(left * width / s.width)), x2 = Math.min(width, Math.round(right * width / s.width));
        int y1 = Math.max(0, Math.round(top * height / s.height)), y2 = Math.min(height, Math.round(bottom * height / s.height));
        if (x2 <= x1 || y2 <= y1) return;
        if (worn == ends[0] || worn == ends[3] || worn == ends[5] || worn == ends[6] || worn == ends[9] || worn == ends[11]) pack(s, left, right);
        GLES20.glScissor(x1, height - y2, x2 - x1, y2 - y1);
        fill();
    }

    private void dress(LightScene s, Kit kit, float flash) {
        GLES20.glUseProgram(kit.id);
        bindFront(kit);
        kit.bind("uBack", 1, textures[BACK]);
        kit.bind("uGlow", 2, textures[GLOW_SWAP]);
        kit.bind("uBody", 4, textures[BODY]);
        kit.set("uBox", box[0], box[1], box[2], box[3]);
        kit.bind("uNoise", 5, noiseTexture);
        kit.set("uSize", s.width, s.height);
        kit.set("uUnit", s.unit);
        kit.set("uSun", s.sunX, s.sunY);
        kit.set("uWarm", s.warm[0], s.warm[1], s.warm[2]);
        kit.set("uPower", s.power);
        kit.set("uNight", s.night);
        kit.set("uStorm", s.storm);
        kit.set("uWet", s.wet);
        kit.set("uFlash", flash);
        kit.set("uStrike", strikeX, s.groundSide > 0f ? strikeY : 1f - strikeY);
        kit.set("uTime", s.time);
        kit.set("uScroll", s.groundScroll);
        worn = kit;
        kit.set("uHeadSize", s.headTall, s.bodyShare);
        kit.set("uBird", s.birdX, s.birdY, s.birdSize);
        kit.set("uGround", s.groundY, s.groundSide);
        kit.set("uMix", s.rays, s.glow, s.shadows, s.reflect);
        kit.set("uLamp", s.lamp);
        kit.set("uLow", s.low);
        kit.set("uPile", s.pile);
        if (s.pile > 0.01f) kit.bind("uDrift", 3, driftTexture);
        kit.set("uField", s.driftX, s.driftWide, s.snowTop);
        kit.set("uGain", Math.max(s.night, s.boost));
        kit.set("uBlast", s.hitX, s.hitY, s.hitAge, s.hitAge < 2.3f ? s.hitPower * Math.min(1.5f, s.flashSize) : 0f);
        kit.set("uGrade", s.grade[0], s.grade[1], s.grade[2], s.grade[3]);
    }

    private void bindFront(Kit kit) {
        kit.bind("uFront", 0, textures[FRONT_PAGE]);
    }

    private void use(Kit kit, int page) {
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frames[page]);
        GLES20.glViewport(0, 0, wide[page], tall[page]);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        GLES20.glUseProgram(kit.id);
    }

    private void trim(int page, float floor, boolean above) {
        int edge = Math.round(tall[page] * (1f - floor));
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
        if (above) GLES20.glScissor(0, edge, wide[page], tall[page] - edge);
        else GLES20.glScissor(0, 0, wide[page], edge);
    }

    private final FloatBuffer openMesh = direct((LightScene.PIPES * 4 + 1) * 12);
    private final float[] shut = new float[LightScene.PIPES * 4];

    private int slab(LightScene s, float left, float top, float right, float bottom, int made) {
        if (right <= left || bottom <= top) return made;
        float x1 = left / s.width * 2f - 1f, x2 = right / s.width * 2f - 1f, y1 = 1f - top / s.height * 2f, y2 = 1f - bottom / s.height * 2f;
        openMesh.put(x1).put(y1).put(x2).put(y1).put(x1).put(y2).put(x1).put(y2).put(x2).put(y1).put(x2).put(y2);
        return made + 6;
    }

    private void fillOpen(LightScene s) {
        int many = 0;
        float trim = Math.max(2f, s.unit * 1.5f);
        for (int i = 0; i < LightScene.PIPES && s.solid > 0f; i++) {
            float half = s.pipes[i * 4 + 1] * s.bodyShare - trim, x = s.pipes[i * 4];
            if (s.pipes[i * 4 + 1] <= 0f || half < trim * 2f || x + half <= 0f || x - half >= s.width) continue;
            int at = many++;
            while (at > 0 && shut[at * 4 - 4] > x - half) {
                System.arraycopy(shut, at * 4 - 4, shut, at * 4, 4);
                at--;
            }
            shut[at * 4] = x - half;
            shut[at * 4 + 1] = x + half;
            shut[at * 4 + 2] = Math.min(s.pipes[i * 4 + 2], s.pipes[i * 4 + 3]) - trim;
            shut[at * 4 + 3] = Math.max(s.pipes[i * 4 + 2], s.pipes[i * 4 + 3]) + trim;
        }
        if (many == 0) {
            fill();
            return;
        }
        openMesh.clear();
        int made = 0;
        float done = 0f;
        for (int i = 0; i < many; i++) {
            float left = Math.max(done, shut[i * 4]), right = Math.min(s.width, shut[i * 4 + 1]), top = shut[i * 4 + 2], bottom = shut[i * 4 + 3];
            made = slab(s, done, 0f, left, s.height, made);
            if (right <= left) continue;
            made = slab(s, left, 0f, right, top - s.solid, made);
            made = slab(s, left, Math.max(0f, top), right, Math.min(s.height, bottom), made);
            made = slab(s, left, bottom + s.solid, right, s.height, made);
            done = right;
        }
        made = slab(s, done, 0f, s.width, s.height, made);
        openMesh.position(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, openMesh);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, made);
        flat();
    }

    private static void fill() {
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    private void shrink(int from, int to) {
        use(smooth, to);
        smooth.bind("uArt", 1, textures[from]);
        smooth.set("uStep", 0.7f / wide[from], 0.7f / tall[from]);
        fill();
    }

    private void blur(int page, int swap, float reach) {
        use(smooth, swap);
        smooth.bind("uArt", 1, textures[page]);
        smooth.set("uStep", reach / wide[page], 0f);
        fill();
        use(smooth, page);
        smooth.bind("uArt", 1, textures[swap]);
        smooth.set("uStep", 0f, reach / tall[page]);
        fill();
    }
}

final class LightSheet {
    static final int QUADS = 4000, STRIDE = 18, CALLS = 1500;
    static final int DRAW = 0, OPEN = 1, CLOSE = 2;

    final LightScene scene = new LightScene();
    final FloatBuffer points = LightView.direct(QUADS * STRIDE * 4);
    final Bitmap[] art = new Bitmap[CALLS];
    final float[][] filter = new float[CALLS][];
    final int[] from = new int[CALLS], kind = new int[CALLS], mode = new int[CALLS];
    int quads, calls, bodyFrom, bodyTo;
}

final class LightPen extends Canvas {
    private static final int DEPTH = 64;

    boolean steady;
    private LightSheet sheet;
    private float a = 1f, b, c, d = 1f, e, f;
    private final float[] kept = new float[DEPTH * 6];
    private final int[] layers = new int[DEPTH];
    private int depth;
    private boolean layered, apart;
    private final float[] spot = new float[LightSheet.STRIDE * 4];
    private final float[] values = new float[9];

    void open(LightSheet sheet) {
        this.sheet = sheet;
        sheet.points.clear();
        sheet.quads = 0;
        sheet.calls = 0;
        sheet.bodyFrom = sheet.bodyTo = 0;
        apart = false;
        depth = 0;
        layered = false;
        steady = false;
        a = d = 1f;
        b = c = e = f = 0f;
    }

    void mark(boolean on) {
        if (on) sheet.bodyFrom = sheet.calls;
        sheet.bodyTo = sheet.calls;
        apart = true;
    }

    void close() {
        while (depth > 0) restore();
        Arrays.fill(sheet.art, sheet.calls, LightSheet.CALLS, null);
    }

    @Override
    public int save() {
        if (depth < DEPTH) {
            int at = depth * 6;
            kept[at] = a;
            kept[at + 1] = b;
            kept[at + 2] = c;
            kept[at + 3] = d;
            kept[at + 4] = e;
            kept[at + 5] = f;
            layers[depth] = 0;
        }
        return ++depth;
    }

    @Override
    public void restore() {
        if (depth == 0) return;
        depth--;
        if (depth >= DEPTH) return;
        int at = depth * 6;
        a = kept[at];
        b = kept[at + 1];
        c = kept[at + 2];
        d = kept[at + 3];
        e = kept[at + 4];
        f = kept[at + 5];
        if (layers[depth] == 0) return;
        layered = false;
        float show = (layers[depth] - 1) / 255f;
        if (!call(null, null, 0, LightSheet.CLOSE)) return;
        float wide = sheet.scene.width, tall = sheet.scene.height;
        float ka = a, kb = b, kc = c, kd = d, ke = e, kf = f;
        a = d = 1f;
        b = c = e = f = 0f;
        place(0f, tall, wide, 0f, 0f, 0f, wide, tall, 1f, show, show, show, show, false, false);
        a = ka;
        b = kb;
        c = kc;
        d = kd;
        e = ke;
        f = kf;
    }

    @Override
    public int getSaveCount() {
        return depth + 1;
    }

    @Override
    public void restoreToCount(int count) {
        while (depth + 1 > count && depth > 0) restore();
    }

    private int layer(int alpha) {
        int count = save();
        if (layered || depth > DEPTH || !call(null, null, 0, LightSheet.OPEN)) return count;
        layered = true;
        layers[depth - 1] = alpha + 1;
        return count;
    }

    @Override
    public int saveLayer(RectF bounds, Paint paint) {
        return layer(paint == null ? 255 : paint.getAlpha());
    }

    @Override
    public int saveLayer(float left, float top, float right, float bottom, Paint paint) {
        return layer(paint == null ? 255 : paint.getAlpha());
    }

    @Override
    public int saveLayerAlpha(RectF bounds, int alpha) {
        return layer(alpha);
    }

    @Override
    public int saveLayerAlpha(float left, float top, float right, float bottom, int alpha) {
        return layer(alpha);
    }

    @Override
    public void translate(float dx, float dy) {
        e += a * dx + c * dy;
        f += b * dx + d * dy;
    }

    @Override
    public void scale(float sx, float sy) {
        a *= sx;
        b *= sx;
        c *= sy;
        d *= sy;
    }

    @Override
    public void rotate(float degrees) {
        double turn = Math.toRadians(degrees);
        join((float) Math.cos(turn), (float) Math.sin(turn), (float) -Math.sin(turn), (float) Math.cos(turn), 0f, 0f);
    }

    private void join(float na, float nb, float nc, float nd, float ne, float nf) {
        float oa = a, ob = b, oc = c, od = d;
        a = oa * na + oc * nb;
        b = ob * na + od * nb;
        c = oa * nc + oc * nd;
        d = ob * nc + od * nd;
        e += oa * ne + oc * nf;
        f += ob * ne + od * nf;
    }

    @Override
    public void concat(Matrix matrix) {
        if (matrix == null) return;
        matrix.getValues(values);
        join(values[0], values[3], values[1], values[4], values[2], values[5]);
    }

    private boolean call(Bitmap art, float[] filter, int mode, int kind) {
        int last = sheet.calls - 1;
        if (kind == LightSheet.DRAW && !apart && last >= 0 && sheet.kind[last] == kind && sheet.art[last] == art && sheet.filter[last] == filter && sheet.mode[last] == mode) return true;
        if (sheet.calls >= LightSheet.CALLS) return false;
        int at = sheet.calls++;
        apart = false;
        sheet.art[at] = art;
        sheet.filter[at] = filter;
        sheet.mode[at] = mode;
        sheet.kind[at] = kind;
        sheet.from[at] = sheet.quads;
        return true;
    }

    private void place(float sl, float st, float sr, float sb, float dl, float dt, float dr, float db, float finest, float red, float green, float blue, float alpha, boolean softX, boolean softY) {
        if (sheet.quads >= LightSheet.QUADS) return;
        float wide = Math.abs(dr - dl) * (float) Math.sqrt(a * a + b * b), tall = Math.abs(db - dt) * (float) Math.sqrt(c * c + d * d);
        if (!(wide > 0.01f) || !(tall > 0.01f)) return;
        float moreX = softX ? 0.5f / wide : 0f, moreY = softY ? 0.5f / tall : 0f;
        float stepX = finest > 0f ? finest : Math.min(1f, Math.abs(sr - sl) / wide), stepY = finest > 0f ? finest : Math.min(1f, Math.abs(sb - st) / tall);
        float lowX = Math.min(sl, sr) + 0.5f, highX = Math.max(sl, sr) - 0.5f, lowY = Math.min(st, sb) + 0.5f, highY = Math.max(st, sb) - 0.5f;
        if (lowX > highX) lowX = highX = (lowX + highX) / 2f;
        if (lowY > highY) lowY = highY = (lowY + highY) / 2f;
        float[] out = spot;
        for (int i = 0, at = 0; i < 4; i++) {
            float u = (i & 1) == 0 ? -moreX : 1f + moreX, v = i < 2 ? -moreY : 1f + moreY;
            float x = dl + (dr - dl) * u, y = dt + (db - dt) * v;
            out[at++] = a * x + c * y + e;
            out[at++] = b * x + d * y + f;
            out[at++] = sl + (sr - sl) * u;
            out[at++] = st + (sb - st) * v;
            out[at++] = Math.max(0.0001f, stepX);
            out[at++] = Math.max(0.0001f, stepY);
            out[at++] = lowX;
            out[at++] = lowY;
            out[at++] = highX;
            out[at++] = highY;
            out[at++] = (u - 0.5f) * wide;
            out[at++] = (v - 0.5f) * tall;
            out[at++] = softX ? wide / 2f : 60000f;
            out[at++] = softY ? tall / 2f : 60000f;
            out[at++] = red;
            out[at++] = green;
            out[at++] = blue;
            out[at++] = alpha;
        }
        sheet.points.put(out);
        sheet.quads++;
    }

    private void picture(Bitmap art, float sl, float st, float sr, float sb, float dl, float dt, float dr, float db, Paint paint) {
        if (art == null || art.isRecycled()) return;
        float show = paint == null ? 1f : paint.getAlpha() / 255f;
        if (show <= 0f || !call(art, paint == null ? null : LightScene.tint(paint.getColorFilter()), paint == null ? 0 : LightScene.blend(paint.getXfermode()), LightSheet.DRAW)) return;
        boolean turned = Math.abs(b) + Math.abs(c) > 0.0001f;
        place(sl, st, sr, sb, dl, dt, dr, db, paint != null && paint.isFilterBitmap() ? 1f : 0f, show, show, show, show, turned || !steady, turned);
    }

    @Override
    public void drawBitmap(Bitmap art, Rect from, RectF to, Paint paint) {
        if (art == null) return;
        if (from == null) picture(art, 0f, 0f, art.getWidth(), art.getHeight(), to.left, to.top, to.right, to.bottom, paint);
        else picture(art, from.left, from.top, from.right, from.bottom, to.left, to.top, to.right, to.bottom, paint);
    }

    @Override
    public void drawBitmap(Bitmap art, Rect from, Rect to, Paint paint) {
        if (art == null) return;
        if (from == null) picture(art, 0f, 0f, art.getWidth(), art.getHeight(), to.left, to.top, to.right, to.bottom, paint);
        else picture(art, from.left, from.top, from.right, from.bottom, to.left, to.top, to.right, to.bottom, paint);
    }

    @Override
    public void drawBitmap(Bitmap art, float left, float top, Paint paint) {
        if (art != null) picture(art, 0f, 0f, art.getWidth(), art.getHeight(), left, top, left + art.getWidth(), top + art.getHeight(), paint);
    }

    @Override
    public void drawBitmap(Bitmap art, Matrix matrix, Paint paint) {
        if (art == null) return;
        float ka = a, kb = b, kc = c, kd = d, ke = e, kf = f;
        concat(matrix);
        drawBitmap(art, 0f, 0f, paint);
        a = ka;
        b = kb;
        c = kc;
        d = kd;
        e = ke;
        f = kf;
    }

    private void area(float left, float top, float right, float bottom, Paint paint) {
        int color = paint.getColor();
        float show = Color.alpha(color) / 255f;
        if (show <= 0f || !call(null, LightScene.tint(paint.getColorFilter()), LightScene.blend(paint.getXfermode()), LightSheet.DRAW)) return;
        place(0f, 0f, 1f, 1f, left, top, right, bottom, 1f, Color.red(color) / 255f * show, Color.green(color) / 255f * show, Color.blue(color) / 255f * show, show, true, true);
    }

    @Override
    public void drawRect(float left, float top, float right, float bottom, Paint paint) {
        if (paint.getStyle() != Paint.Style.STROKE) {
            area(left, top, right, bottom, paint);
            return;
        }
        float half = Math.max(1f, paint.getStrokeWidth()) / 2f;
        area(left - half, top - half, right + half, top + half, paint);
        area(left - half, bottom - half, right + half, bottom + half, paint);
        area(left - half, top + half, left + half, bottom - half, paint);
        area(right - half, top + half, right + half, bottom - half, paint);
    }

    @Override
    public void drawRect(RectF rect, Paint paint) {
        drawRect(rect.left, rect.top, rect.right, rect.bottom, paint);
    }

    @Override
    public void drawRect(Rect rect, Paint paint) {
        drawRect(rect.left, rect.top, rect.right, rect.bottom, paint);
    }

    @Override
    public void drawPoint(float x, float y, Paint paint) {
        float half = Math.max(1f, paint.getStrokeWidth()) / 2f;
        area(x - half, y - half, x + half, y + half, paint);
    }

    @Override
    public void drawLine(float x1, float y1, float x2, float y2, Paint paint) {
        float length = (float) Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
        if (!(length > 0.01f)) return;
        float half = Math.max(1f, paint.getStrokeWidth()) / 2f, reach = paint.getStrokeCap() == Paint.Cap.BUTT ? 0f : half * 0.7f;
        float ka = a, kb = b, kc = c, kd = d, ke = e, kf = f;
        float ux = (x2 - x1) / length, uy = (y2 - y1) / length;
        join(ux, uy, -uy, ux, x1, y1);
        area(-reach, -half, length + reach, half, paint);
        a = ka;
        b = kb;
        c = kc;
        d = kd;
        e = ke;
        f = kf;
    }

    @Override
    public void drawLines(float[] points, int offset, int count, Paint paint) {
        for (int i = offset; i + 3 < offset + count; i += 4) drawLine(points[i], points[i + 1], points[i + 2], points[i + 3], paint);
    }

    @Override
    public void drawLines(float[] points, Paint paint) {
        drawLines(points, 0, points.length, paint);
    }
}

final class LightFilm {
    private static final int RECORDABLE = 0x3142;
    private final EGLDisplay display;
    private EGLContext context = EGL14.EGL_NO_CONTEXT;
    private EGLSurface surface = EGL14.EGL_NO_SURFACE;
    private final LightView light;
    private final int wide, tall;

    LightFilm(LightView light, Surface target, int wide, int tall, boolean recording) throws IOException {
        this.light = light;
        this.wide = wide;
        this.tall = tall;
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
        int[] version = new int[2];
        if (display == EGL14.EGL_NO_DISPLAY || !EGL14.eglInitialize(display, version, 0, version, 1)) throw new IOException("No display");
        try {
            android.opengl.EGLConfig config = pick(target == null, recording);
            if (config == null) config = pick(target == null, false);
            if (config == null) throw new IOException("No config");
            context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, new int[] {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
            if (context == null || context == EGL14.EGL_NO_CONTEXT) throw new IOException("No context");
            surface = target == null
                    ? EGL14.eglCreatePbufferSurface(display, config, new int[] {EGL14.EGL_WIDTH, wide, EGL14.EGL_HEIGHT, tall, EGL14.EGL_NONE}, 0)
                    : EGL14.eglCreateWindowSurface(display, config, target, new int[] {EGL14.EGL_NONE}, 0);
            if (surface == null || surface == EGL14.EGL_NO_SURFACE) throw new IOException("No surface");
            if (!EGL14.eglMakeCurrent(display, surface, surface, context)) throw new IOException("Not current");
            light.onSurfaceCreated(null, null);
            light.onSurfaceChanged(null, wide, tall);
            if (!light.usable()) throw new IOException("Shaders didn't build");
        } catch (IOException | RuntimeException e) {
            release();
            throw e instanceof IOException ? (IOException) e : new IOException(String.valueOf(e));
        }
    }

    private android.opengl.EGLConfig pick(boolean offscreen, boolean recording) {
        int[] wanted = {EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_SURFACE_TYPE, offscreen ? EGL14.EGL_PBUFFER_BIT : EGL14.EGL_WINDOW_BIT,
                recording ? RECORDABLE : EGL14.EGL_NONE, recording ? 1 : EGL14.EGL_NONE, EGL14.EGL_NONE};
        android.opengl.EGLConfig[] found = new android.opengl.EGLConfig[1];
        int[] count = new int[1];
        return EGL14.eglChooseConfig(display, wanted, 0, found, 0, 1, count, 0) && count[0] > 0 ? found[0] : null;
    }

    boolean draw(Bitmap hud) {
        if (surface == EGL14.EGL_NO_SURFACE || !EGL14.eglMakeCurrent(display, surface, surface, context)) return false;
        light.onDrawFrame(null);
        if (!light.usable()) return false;
        if (hud != null) light.coverWith(hud);
        return true;
    }

    boolean show(long at) {
        if (at >= 0L) EGLExt.eglPresentationTimeANDROID(display, surface, at);
        return EGL14.eglSwapBuffers(display, surface);
    }

    Bitmap grab() {
        ByteBuffer raw = ByteBuffer.allocateDirect(wide * tall * 4).order(ByteOrder.nativeOrder());
        GLES20.glReadPixels(0, 0, wide, tall, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, raw);
        int[] pixels = new int[wide * tall];
        for (int y = 0; y < tall; y++) {
            int from = (tall - 1 - y) * wide * 4;
            for (int x = 0; x < wide; x++) {
                int at = from + x * 4;
                pixels[y * wide + x] = 0xFF000000 | (raw.get(at) & 0xFF) << 16 | (raw.get(at + 1) & 0xFF) << 8 | raw.get(at + 2) & 0xFF;
            }
        }
        return Bitmap.createBitmap(pixels, wide, tall, Bitmap.Config.ARGB_8888);
    }

    void release() {
        if (display == null || display == EGL14.EGL_NO_DISPLAY) return;
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
        if (surface != null && surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface);
        if (context != null && context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context);
        surface = EGL14.EGL_NO_SURFACE;
        context = EGL14.EGL_NO_CONTEXT;
        EGL14.eglReleaseThread();
    }

    static Bitmap still(Context context, GameView view, int filmWide, int filmTall, int wide, int tall) {
        LightView light = null;
        LightFilm film = null;
        Bitmap hud = null;
        try {
            light = new LightView(context, LightFilm::idle, true);
            film = new LightFilm(light, null, wide, tall, false);
            hud = Bitmap.createBitmap(wide, tall, Bitmap.Config.ARGB_8888);
            hud.setDensity(Bitmap.DENSITY_NONE);
            Canvas pen = new Canvas(hud);
            pen.setDensity(Bitmap.DENSITY_NONE);
            pen.scale(wide / (float) filmWide, tall / (float) filmTall);
            view.setLight(light);
            view.calmLight();
            for (int i = 0; i < 8; i++) {
                boolean ready = light.lit();
                hud.eraseColor(0);
                view.filmDraw(pen);
                if (!film.draw(ready ? hud : null)) return null;
                if (ready) return film.grab();
            }
            return null;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return null;
        } finally {
            view.setLight(null);
            if (film != null) film.release();
            if (light != null) light.discard();
            if (hud != null) hud.recycle();
        }
    }

    static void idle() {
    }
}

final class LightStage extends TextureView implements TextureView.SurfaceTextureListener {
    private final HandlerThread thread = new HandlerThread("ReplayLight");
    private final Handler hand;
    private final Runnable paint = this::paint;
    private final LightView light;
    private final Runnable failed;
    private volatile LightFilm film;
    private volatile boolean dead;

    LightStage(Context context, Runnable failed) {
        super(context);
        this.failed = failed;
        thread.start();
        hand = new Handler(thread.getLooper());
        light = new LightView(context, this::ask, false);
        setOpaque(true);
        setSurfaceTextureListener(this);
    }

    WorldLight light() {
        return light;
    }

    private void ask() {
        if (dead) return;
        hand.removeCallbacks(paint);
        hand.post(paint);
    }

    private void paint() {
        LightFilm now = film;
        if (dead || now == null) return;
        try {
            if (now.draw(null)) {
                now.show(-1L);
                return;
            }
        } catch (RuntimeException e) {
            Log.w("LightStage", "Drawing stopped: " + e);
        }
        end();
        post(failed);
    }

    private void end() {
        LightFilm now = film;
        film = null;
        if (now != null) now.release();
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
        hand.post(() -> {
            if (dead) return;
            Surface surface = new Surface(texture);
            try {
                film = new LightFilm(light, surface, width, height, false);
                paint();
            } catch (IOException e) {
                Log.w("LightStage", "Couldn't start: " + e);
                post(failed);
            } finally {
                surface.release();
            }
        });
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
        close();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture texture) {
    }

    void close() {
        if (dead) return;
        dead = true;
        light.discard();
        hand.removeCallbacksAndMessages(null);
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        hand.post(() -> {
            end();
            done.countDown();
        });
        try {
            done.await(600L, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        thread.quitSafely();
    }
}
