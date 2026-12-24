package com.flappybird.recreation;

import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.app.Activity;
import android.app.UiModeManager;
import android.app.ActivityManager;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.PowerManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.NestedScrollView;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.concurrent.RejectedExecutionException;
import java.security.SecureRandom;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "FlappyBirdPrefs";
    public static final String PREF_BIRD_COLOR = "pref_bird_color";
    public static final String PREF_BACKGROUND = "pref_background";
    public static final String PREF_SOUND_ENABLED = "pref_sound_enabled";
    public static final String PREF_WING_ANIMATION_ENABLED = "pref_wing_animation_enabled";
    public static final String PREF_PIPE_COLOR = "pref_pipe_color";
    public static final String PREF_HIDE_SETTINGS_ICON = "pref_hide_settings_icon";
    public static final String PREF_SHOW_TAP_GUIDE = "pref_show_tap_guide";
    public static final String PREF_SHOW_GET_READY = "pref_show_get_ready";
    public static final String PREF_SHOW_SCORE = "pref_show_score";
    public static final String PREF_RAINBOW_BIRD_ENABLED = "pref_rainbow_bird_enabled";
    public static final String PREF_GAMEOVER_OPACITY = "pref_gameover_opacity_percent";
    public static final String PREF_GAME_SPEED = "pref_game_speed";
    public static final String PREF_GRAVITY = "pref_gravity";
    public static final String PREF_JUMP_STRENGTH = "pref_jump_strength";
    public static final String PREF_BIRD_HANG_DELAY = "pref_bird_hang_delay";
    public static final String PREF_PIPE_GAP = "pref_pipe_gap";
    public static final String PREF_PIPE_SPACING = "pref_pipe_spacing";
    public static final String PREF_BIRD_HITBOX = "pref_bird_hitbox";
    public static final String PREF_PIPE_VARIATION = "pref_pipe_variation";
    public static final String PREF_SCORE_MULTIPLIER = "pref_score_multiplier";
    public static final String PREF_MOVING_PIPES_ENABLED = "pref_moving_pipes_enabled";
    public static final String PREF_PIPE_MOVE_TIER_1_SCORE = "pref_pipe_move_tier_1";
    public static final String PREF_PIPE_MOVE_TIER_2_SCORE = "pref_pipe_move_tier_2";
    public static final String PREF_NO_CLIP_ENABLED = "pref_no_clip_enabled";
    public static final String PREF_GOD_FALL_ENABLED = "pref_god_fall_enabled";
    public static final String PREF_GOD_FALL_SECONDS = "pref_god_fall_seconds";
    public static final String PREF_ACTIVITY_LOG_ENABLED = "pref_activity_log_enabled";
    public static final String PREF_UPSIDE_DOWN_ENABLED = "pref_upside_down_enabled";
    public static final String PREF_REVERSE_PIPES_ENABLED = "pref_reverse_pipes_enabled";
    public static final String PREF_SETTINGS_DISCLAIMER_SHOWN = "pref_settings_disclaimer_shown";
    public static final String PREF_HAPTIC_FEEDBACK_ENABLED = "pref_haptic_feedback_enabled";
    public static final String PREF_HAPTIC_STRENGTH = "pref_haptic_strength";
    public static final String PREF_HAPTIC_FLAP = "pref_haptic_flap";
    public static final String PREF_HAPTIC_SCORE = "pref_haptic_score";
    public static final String PREF_HAPTIC_CRASH = "pref_haptic_crash";
    public static final String PREF_HAPTIC_BEST = "pref_haptic_best";
    public static final String PREF_HAPTIC_MENUS = "pref_haptic_menus";
    public static final String PREF_BIRD_TRAIL_ENABLED = "pref_bird_trail_enabled";
    public static final String PREF_GHOST_MODE_ENABLED = "pref_ghost_mode_enabled";
    public static final String PREF_PIPE_SPEED_VARIATION = "pref_pipe_speed_variation";
    public static final String PREF_BIRD_SIZE = "pref_bird_size";
    public static final String PREF_PIPE_WIDTH = "pref_pipe_width";
    public static final String PREF_BG_SCROLL_SPEED = "pref_bg_scroll_speed";
    public static final String PREF_GROUND_SCROLL_SPEED = "pref_ground_scroll_speed";
    public static final String PREF_RANDOM_PIPE_COLORS_ENABLED = "pref_random_pipe_colors_enabled";
    public static final String PREF_INFINITE_FLAP_ENABLED = "pref_infinite_flap_enabled";
    public static final String PREF_JETPACK_MODE_ENABLED = "pref_jetpack_mode_enabled";
    public static final String PREF_DRUNK_MODE_ENABLED = "pref_drunk_mode_enabled";
    public static final String PREF_DRUNK_MODE_STRENGTH = "pref_drunk_mode_strength";
    public static final String PREF_WEATHER_EFFECT = "pref_weather_effect";
    public static final String PREF_DYNAMIC_DAY_NIGHT_ENABLED = "pref_dynamic_day_night_enabled";
    public static final String PREF_SCREEN_SHAKE_ENABLED = "pref_screen_shake_enabled";
    public static final String PREF_SCREEN_SHAKE_STRENGTH = "pref_screen_shake_strength";
    public static final String PREF_GOLDEN_PIPE_ENABLED = "pref_golden_pipe_enabled";
    public static final String PREF_GOLDEN_PIPE_CHANCE = "pref_golden_pipe_chance";
    public static final String PREF_GOLDEN_PIPE_BONUS = "pref_golden_pipe_bonus";
    public static final String PREF_MOTION_BLUR_ENABLED = "pref_motion_blur_enabled";
    public static final String PREF_MOTION_BLUR_STRENGTH = "pref_motion_blur_strength";
    public static final String PREF_ORIGINAL_MODE_ENABLED = "pref_original_mode_enabled";
    public static final String PREF_LIGHTNING_SCORES = "pref_lightning_scores";
    public static final String PREF_MEGA_STRIKE_SCORE = "pref_mega_strike_score";
    public static final String PREF_EXTRA_LIVES = "pref_extra_lives";
    public static final String PREF_AUTOPILOT_ENABLED = "pref_autopilot_enabled";
    public static final String PREF_PAUSE_BUTTON_ENABLED = "pref_pause_button_enabled";
    public static final String PREF_AUTO_PAUSE_ENABLED = "pref_auto_pause_enabled";
    public static final String PREF_SPEED_RAMP = "pref_speed_ramp_percent";
    public static final String PREF_GAP_SHRINK = "pref_gap_shrink_percent";
    public static final String PREF_BIRD_HUE = "pref_bird_hue";
    public static final String PREF_MEDAL_BRONZE_SCORE = "pref_medal_bronze_score";
    public static final String PREF_MEDAL_SILVER_SCORE = "pref_medal_silver_score";
    public static final String PREF_MEDAL_GOLD_SCORE = "pref_medal_gold_score";
    public static final String PREF_MEDAL_PLATINUM_SCORE = "pref_medal_platinum_score";
    public static final String PREF_CRASH_FLASH_ENABLED = "pref_crash_flash_enabled";
    public static final String PREF_CRASH_FLASH_COLOR = "pref_crash_flash_color";
    public static final String PREF_CRASH_FLASH_STRENGTH = "pref_crash_flash_strength";
    public static final String PREF_CRASH_FLASH_LENGTH = "pref_crash_flash_length_ms";
    public static final String PREF_FIXED_STEP_ENABLED = "pref_fixed_step_enabled";
    public static final String PREF_MAX_FALL_SPEED = "pref_max_fall_speed";
    public static final String PREF_CEILING_ENABLED = "pref_ceiling_enabled";
    public static final String PREF_BIRD_TILT_ENABLED = "pref_bird_tilt_enabled";
    public static final String PREF_MAX_TILT_UP = "pref_max_tilt_up";
    public static final String PREF_MAX_TILT_DOWN = "pref_max_tilt_down";
    public static final String PREF_TILT_SPEED = "pref_tilt_speed";
    public static final String PREF_SCORE_POINT = "pref_score_point";
    public static final String PREF_PIXEL_STEPS_ENABLED = "pref_pixel_steps_enabled";
    public static final String PREF_ORIGINAL_MOTION_ENABLED = "pref_original_motion_enabled";
    public static final String KEY_PHYSICS_CHOSEN = "physicsChosen";
    public static final String KEY_SETUP_STEP = "setupStep";
    public static final int SETUP_STYLE = 1;
    public static final int SETUP_PHYSICS = 2;
    public static final int SETUP_BLUR = 3;
    public static final int SETUP_ICON = 4;
    static final String FIRST_KEPT = "firstKept", FIRST_ORIGINAL = "firstOriginal", FIRST_CLASSIC = "firstClassic", FIRST_BLUR = "firstBlur", FIRST_LIGHTS = "firstLights", FIRST_NO_ICON = "firstNoIcon";
    public static final String PREF_RESET_TO = "pref_reset_to";
    public static final String PREF_RESET_KEEP_GRAPHICS = "pref_reset_keep_graphics";
    public static final String PREF_RESET_KEEP_CONTROLS = "pref_reset_keep_controls";
    public static final String PREF_FIXED_STEP_RATE = "pref_fixed_step_rate";
    public static final String PREF_FIXED_STEP_TIMING = "pref_fixed_step_timing";
    public static final String PREF_FRAME_RATE_LIMIT = "pref_frame_rate_limit";
    public static final String PREF_REPLAY_ENABLED = "pref_replay_enabled";
    public static final String PREF_REPLAY_KEEP = "pref_replay_keep";
    public static final String PREF_REPLAY_RESOLUTION = "pref_replay_resolution";
    public static final String PREF_REPLAY_FPS = "pref_replay_fps";
    public static final String PREF_REPLAY_QUALITY = "pref_replay_quality";
    public static final String PREF_REPLAY_SOUND = "pref_replay_sound";
    public static final String PREF_REPLAY_CREDIT = "pref_replay_credit";
    public static final String PREF_REPLAY_MODE = "pref_replay_mode";
    public static final String PREF_TILT_STYLE = "pref_tilt_style";
    public static final String PREF_FLAP_LIMIT_ENABLED = "pref_flap_limit_enabled";
    public static final String PREF_HITBOX_SHAPE = "pref_hitbox_shape";
    public static final String PREF_GAP_PLACEMENT = "pref_gap_placement";
    public static final String PREF_CRASH_FLASH_FADE = "pref_crash_flash_fade";
    public static final String PREF_CRASH_GRAVITY = "pref_crash_gravity";
    public static final String PREF_BIRD_POSITION = "pref_bird_position_percent";
    public static final String PREF_START_HEIGHT = "pref_start_height_percent";
    public static final String PREF_WING_SPEED = "pref_wing_speed";
    public static final String PREF_SOUND_VOLUME = "pref_sound_volume";
    public static final String PREF_WEATHER_VOLUME = "pref_weather_volume";
    public static final String PREF_DAY_NIGHT_LENGTH = "pref_day_night_seconds";
    public static final String PREF_SHOW_HITBOXES = "pref_show_hitboxes";
    public static final String PREF_SHOW_FPS = "pref_show_fps";
    public static final String PREF_RAMP_TOP_SPEED = "pref_ramp_top_speed";
    public static final String PREF_RAMP_MIN_GAP = "pref_ramp_min_gap_percent";
    public static final String PREF_CLASSIC_MENU_ENABLED = "pref_classic_menu_enabled";
    public static final String PREF_KEYBOARD_ENABLED = "pref_keyboard_enabled";
    public static final String PREF_KEY_FLAP = "pref_key_flap";
    public static final String PREF_KEY_FLAP_ALT = "pref_key_flap_alt";
    public static final String PREF_KEY_PAUSE = "pref_key_pause";
    public static final String PREF_KEY_PLAY = "pref_key_play";
    public static final String PREF_KEY_SETTINGS = "pref_key_settings";
    public static final String PREF_RIGHT_CLICK_PAUSES = "pref_right_click_pauses";
    public static final String PREF_HIDE_CURSOR = "pref_hide_cursor";
    public static final String PREF_BOARD_AUTO_POST = "pref_board_auto_post";
    public static final String PREF_SHOW_COINS = "pref_show_coins";
    public static final String PREF_SHOW_UNLOCKS = "pref_show_unlocks";
    public static final String PREF_DAILY_CHALLENGES = "pref_daily_challenges";
    public static final String PREF_BOARD_STYLES = "pref_board_styles";
    public static final String PREF_PROFILE_DEVICE = "pref_profile_device";
    public static final String PREF_PROFILE_ANDROID = "pref_profile_android";
    public static final String PREF_PROFILE_SEEN = "pref_profile_seen";
    public static final String PREF_PROFILE_REQUESTS = "pref_profile_requests", PREF_PROFILE_INVITES = "pref_profile_invites", PREF_PROFILE_ONLINE = "pref_profile_online",
            PREF_PROFILE_SCORE = "pref_profile_score", PREF_PROFILE_LOOK = "pref_profile_look", PREF_PROFILE_HANDLE = "pref_profile_handle", PREF_PROFILE_STATS = "pref_profile_stats",
            PREF_PROFILE_ABOUT = "pref_profile_about", PREF_TELL_REQUESTS = "pref_profile_tell_requests", PREF_TELL_INVITES = "pref_profile_tell_invites", PREF_SEE_ABOUT = "pref_profile_see_about";
    static final String[][] PRIVACY_ROWS = {{PREF_PROFILE_DEVICE, "row_profile_device"}, {PREF_PROFILE_ANDROID, "row_profile_android"}, {PREF_PROFILE_SEEN, "row_profile_seen"},
            {PREF_PROFILE_REQUESTS, "row_profile_requests"}, {PREF_PROFILE_INVITES, "row_profile_invites"}, {PREF_PROFILE_ONLINE, "row_profile_online"}, {PREF_PROFILE_SCORE, "row_profile_score"},
            {PREF_PROFILE_LOOK, "row_profile_look"}, {PREF_PROFILE_HANDLE, "row_profile_handle"}, {PREF_PROFILE_STATS, "row_profile_stats"}, {PREF_PROFILE_ABOUT, "row_profile_about"},
            {PREF_TELL_REQUESTS, "row_tell_requests"}, {PREF_TELL_INVITES, "row_tell_invites"}, {PREF_SEE_ABOUT, "row_see_about"}};
    public static final String PREF_MENU_BLUR = "pref_menu_blur";
    public static final String PREF_LIGHTS = "pref_enhanced_graphics";
    public static final String PREF_LIGHT_QUALITY = "pref_light_quality";
    public static final String PREF_LIGHT_COLOR = "pref_light_color";
    public static final String PREF_LIGHT_POWER = "pref_light_power";
    public static final String PREF_LIGHT_RAYS = "pref_light_rays";
    public static final String PREF_LIGHT_SUN = "pref_light_sun";
    public static final String PREF_LIGHT_SUN_SIZE = "pref_light_sun_size";
    public static final String PREF_LIGHT_RAIN = "pref_light_rain";
    public static final String PREF_LIGHT_SATURATION = "pref_light_saturation";
    public static final String PREF_LIGHT_CONTRAST = "pref_light_contrast";
    public static final String PREF_LIGHT_WARMTH = "pref_light_warmth";
    public static final String PREF_LIGHT_VIGNETTE = "pref_light_vignette";
    public static final String PREF_LIGHT_HAZE = "pref_light_haze";
    public static final String PREF_LIGHT_MENUS = "pref_light_menus";
    public static final String PREF_LIGHT_GLOW = "pref_light_glow";
    public static final String PREF_LIGHT_SHADOWS = "pref_light_shadows";
    public static final String PREF_LIGHT_DEPTH = "pref_light_depth";
    public static final String PREF_LIGHT_REFLECT = "pref_light_reflect";
    public static final String PREF_LIGHT_FLASH = "pref_light_flash";
    public static final String PREF_LIGHT_CLOUDS = "pref_light_cloud_amount";
    public static final String PREF_LIGHT_DUST = "pref_light_dust_amount";
    public static final String PREF_LIGHT_DROPS = "pref_light_drops";
    public static final String PREF_BOARD_SHOW_STATUS = "pref_board_show_status";
    public static final String PREF_BOARD_OPEN_ON_BEST = "pref_board_open_on_best";
    public static final String PREF_BOARD_TAB = "pref_board_tab";
    public static final String PREF_BOARD_SIZE = "pref_board_size";

    public static final int DEFAULT_BIRD_COLOR = -1;
    public static final int DEFAULT_BACKGROUND = -1;
    public static final boolean DEFAULT_SOUND_ENABLED = true;
    public static final boolean DEFAULT_WING_ANIMATION_ENABLED = true;
    public static final int DEFAULT_PIPE_COLOR = 0;
    public static final boolean DEFAULT_HIDE_SETTINGS_ICON = false;
    public static final boolean DEFAULT_SHOW_TAP_GUIDE = true;
    public static final boolean DEFAULT_SHOW_GET_READY = true;
    public static final boolean DEFAULT_SHOW_SCORE = true;
    public static final boolean DEFAULT_RAINBOW_BIRD_ENABLED = false;
    public static final int DEFAULT_GAMEOVER_OPACITY = 5;
    public static final float DEFAULT_GAME_SPEED = 1.0f;
    public static final float DEFAULT_GRAVITY = 1.0f;
    public static final float DEFAULT_JUMP_STRENGTH = 1.0f;
    public static final float DEFAULT_BIRD_HANG_DELAY = 1.0f;
    public static final float DEFAULT_PIPE_GAP = 1.0f;
    public static final float DEFAULT_PIPE_SPACING = 1.0f;
    public static final float DEFAULT_BIRD_HITBOX = 1.0f;
    public static final float DEFAULT_PIPE_VARIATION = 1.0f;
    public static final int DEFAULT_SCORE_MULTIPLIER = 1;
    public static final boolean DEFAULT_MOVING_PIPES_ENABLED = true;
    public static final int DEFAULT_PIPE_MOVE_TIER_1_SCORE = 2000;
    public static final int DEFAULT_PIPE_MOVE_TIER_2_SCORE = 3000;
    public static final boolean DEFAULT_NO_CLIP_ENABLED = false;
    public static final boolean DEFAULT_GOD_FALL_ENABLED = true;
    public static final float DEFAULT_GOD_FALL_SECONDS = 2f;
    public static final boolean DEFAULT_ACTIVITY_LOG_ENABLED = true;
    public static final boolean DEFAULT_UPSIDE_DOWN_ENABLED = false;
    public static final boolean DEFAULT_REVERSE_PIPES_ENABLED = false;
    public static final boolean DEFAULT_HAPTIC_FEEDBACK_ENABLED = true;
    public static final int DEFAULT_HAPTIC_STRENGTH = 1;
    public static final boolean DEFAULT_HAPTIC_FLAP = true;
    public static final boolean DEFAULT_HAPTIC_SCORE = false;
    public static final boolean DEFAULT_HAPTIC_CRASH = true;
    public static final boolean DEFAULT_HAPTIC_BEST = true;
    public static final boolean DEFAULT_HAPTIC_MENUS = true;
    public static final boolean DEFAULT_BIRD_TRAIL_ENABLED = false;
    public static final boolean DEFAULT_GHOST_MODE_ENABLED = false;
    public static final float DEFAULT_PIPE_SPEED_VARIATION = 0.0f;
    public static final float DEFAULT_BIRD_SIZE = 1.0f;
    public static final float DEFAULT_PIPE_WIDTH = 1.0f;
    public static final float DEFAULT_BG_SCROLL_SPEED = 0.5f;
    public static final float DEFAULT_GROUND_SCROLL_SPEED = 1.0f;
    public static final boolean DEFAULT_RANDOM_PIPE_COLORS_ENABLED = false;
    public static final boolean DEFAULT_INFINITE_FLAP_ENABLED = false;
    public static final boolean DEFAULT_JETPACK_MODE_ENABLED = false;
    public static final boolean DEFAULT_DRUNK_MODE_ENABLED = false;
    public static final float DEFAULT_DRUNK_MODE_STRENGTH = 0.0f;
    public static final int DEFAULT_WEATHER_EFFECT = 0;
    public static final boolean DEFAULT_DYNAMIC_DAY_NIGHT_ENABLED = false;
    public static final boolean DEFAULT_SCREEN_SHAKE_ENABLED = false;
    public static final float DEFAULT_SCREEN_SHAKE_STRENGTH = 1.0f;
    public static final boolean DEFAULT_GOLDEN_PIPE_ENABLED = false;
    public static final int DEFAULT_GOLDEN_PIPE_CHANCE = 5;
    public static final int DEFAULT_GOLDEN_PIPE_BONUS = 10;
    public static final boolean DEFAULT_MOTION_BLUR_ENABLED = false;
    public static final float DEFAULT_MOTION_BLUR_STRENGTH = 1.0f;
    public static final boolean DEFAULT_ORIGINAL_MODE_ENABLED = false;
    public static final String DEFAULT_LIGHTNING_SCORES = "11,34,79,210";
    public static final int DEFAULT_MEGA_STRIKE_SCORE = 350;
    public static final int DEFAULT_EXTRA_LIVES = 0;
    public static final boolean DEFAULT_AUTOPILOT_ENABLED = false;
    public static final boolean DEFAULT_PAUSE_BUTTON_ENABLED = false;
    public static final boolean DEFAULT_AUTO_PAUSE_ENABLED = true;
    public static final int DEFAULT_SPEED_RAMP = 0;
    public static final int DEFAULT_GAP_SHRINK = 0;
    public static final int DEFAULT_BIRD_HUE = 0;
    public static final int DEFAULT_MEDAL_BRONZE_SCORE = 10;
    public static final int DEFAULT_MEDAL_SILVER_SCORE = 20;
    public static final int DEFAULT_MEDAL_GOLD_SCORE = 30;
    public static final int DEFAULT_MEDAL_PLATINUM_SCORE = 40;
    public static final boolean DEFAULT_CRASH_FLASH_ENABLED = true;
    public static final int DEFAULT_CRASH_FLASH_COLOR = 0;
    public static final int DEFAULT_CRASH_FLASH_STRENGTH = 100;
    public static final int DEFAULT_CRASH_FLASH_LENGTH = 170;
    public static final boolean DEFAULT_FIXED_STEP_ENABLED = false;
    public static final float DEFAULT_MAX_FALL_SPEED = 0f;
    public static final boolean DEFAULT_CEILING_ENABLED = true;
    public static final boolean DEFAULT_BIRD_TILT_ENABLED = true;
    public static final int DEFAULT_MAX_TILT_UP = 25;
    public static final int DEFAULT_MAX_TILT_DOWN = 90;
    public static final float DEFAULT_TILT_SPEED = 1.0f;
    public static final int DEFAULT_SCORE_POINT = 0;
    public static final boolean DEFAULT_PIXEL_STEPS_ENABLED = false;
    public static final boolean DEFAULT_ORIGINAL_MOTION_ENABLED = false;
    public static final int DEFAULT_FIXED_STEP_RATE = 60;
    public static final int DEFAULT_FIXED_STEP_TIMING = 0;
    public static final int DEFAULT_FRAME_RATE_LIMIT = 0;
    public static final int STEP_TIMING_SMOOTH = 0;
    public static final int STEP_TIMING_ORIGINAL = 1;
    static final int[] STEP_RATES = {30, 60, 120};
    static final int[] FRAME_LIMITS = {0, 30, 60, 90, 120};

    static int stepRate(int stored) {
        for (int rate : STEP_RATES) if (rate == stored) return rate;
        return DEFAULT_FIXED_STEP_RATE;
    }

    static int frameLimit(int stored) {
        for (int limit : FRAME_LIMITS) if (limit == stored) return limit;
        return DEFAULT_FRAME_RATE_LIMIT;
    }
    public static final int DEFAULT_TILT_STYLE = 0;
    public static final boolean DEFAULT_FLAP_LIMIT_ENABLED = false;
    public static final int DEFAULT_HITBOX_SHAPE = 0;
    public static final int DEFAULT_GAP_PLACEMENT = 0;
    public static final int DEFAULT_CRASH_FLASH_FADE = 0;
    public static final float DEFAULT_CRASH_GRAVITY = 1.5f;
    public static final int DEFAULT_BIRD_POSITION = 33;
    public static final int DEFAULT_START_HEIGHT = 50;
    public static final float DEFAULT_WING_SPEED = 1.0f;
    public static final int DEFAULT_SOUND_VOLUME = 100;
    public static final int DEFAULT_WEATHER_VOLUME = 100;
    public static final int DEFAULT_DAY_NIGHT_LENGTH = 120;
    public static final boolean DEFAULT_SHOW_HITBOXES = false;
    public static final boolean DEFAULT_SHOW_FPS = false;
    public static final float DEFAULT_RAMP_TOP_SPEED = 3.0f;
    public static final int DEFAULT_RAMP_MIN_GAP = 55;
    public static final boolean DEFAULT_CLASSIC_MENU_ENABLED = true;
    public static final boolean DEFAULT_KEYBOARD_ENABLED = true;
    public static final int DEFAULT_KEY_FLAP = KeyEvent.KEYCODE_SPACE;
    public static final int DEFAULT_KEY_FLAP_ALT = KeyEvent.KEYCODE_DPAD_UP;
    public static final int DEFAULT_KEY_PAUSE = KeyEvent.KEYCODE_P;
    public static final int DEFAULT_KEY_PLAY = KeyEvent.KEYCODE_ENTER;
    public static final int DEFAULT_KEY_SETTINGS = KeyEvent.KEYCODE_S;
    public static final boolean DEFAULT_RIGHT_CLICK_PAUSES = true;
    public static final boolean DEFAULT_HIDE_CURSOR = true;
    public static final boolean DEFAULT_BOARD_AUTO_POST = true;
    public static final boolean DEFAULT_SHOW_COINS = true;
    public static final String PREF_SHOW_VERSUS = "pref_show_versus";
    public static final String PREF_SCENERY = "pref_changing_scenery", PREF_SCENERY_MAPS = "pref_changing_maps";
    static final String FIRST_SCENE = "firstScene";
    public static final String PREF_CUSTOM_SKINS = "pref_custom_skins";
    public static final String PREF_EXTRA_SOUNDS = "pref_extra_sounds";
    public static final String PREF_HOME_BUTTON = "pref_over_home";
    public static final String PREF_SCORE_SIZE = "pref_score_size", PREF_SCORE_HEIGHT = "pref_score_height", PREF_SCORE_OPACITY = "pref_score_opacity", PREF_SHOW_BEST = "pref_show_best",
            PREF_SHOW_CLOCK = "pref_show_clock", PREF_PAUSE_SIDE = "pref_pause_side", PREF_PAUSE_SIZE = "pref_pause_size", PREF_RESUME_COUNT = "pref_resume_count",
            PREF_RIVAL_NAMES = "pref_rival_names", PREF_RIVAL_FADE = "pref_rival_fade", PREF_RIVAL_CHAT = "pref_rival_chat", PREF_FLAP_VOLUME = "pref_flap_volume",
            PREF_POINT_VOLUME = "pref_point_volume", PREF_CRASH_VOLUME = "pref_crash_volume", PREF_EXTRA_VOLUME = "pref_extra_volume", PREF_CALM = "pref_calm", PREF_TEXT_SIZE = "pref_text_size";
    public static final boolean DEFAULT_MENU_BLUR = false;
    public static final boolean DEFAULT_LIGHTS = false;
    public static final boolean DEFAULT_DAILY_CHALLENGES = true;
    public static final boolean DEFAULT_BOARD_STYLES = true;
    public static final boolean DEFAULT_BOARD_SHOW_STATUS = true;
    public static final boolean DEFAULT_BOARD_OPEN_ON_BEST = false;
    public static final int DEFAULT_BOARD_TAB = 1;
    public static final int DEFAULT_BOARD_SIZE = 1;
    static final int[] BOARD_SIZES = {10, 25, 50, 100};
    public static final boolean DEFAULT_REPLAY_ENABLED = true;
    public static final int DEFAULT_REPLAY_KEEP = 3;
    public static final int DEFAULT_REPLAY_RESOLUTION = 0;
    public static final int DEFAULT_REPLAY_FPS = 60;
    public static final int DEFAULT_REPLAY_QUALITY = 1;
    public static final boolean DEFAULT_REPLAY_SOUND = true;
    public static final boolean DEFAULT_REPLAY_CREDIT = true;
    public static final int DEFAULT_REPLAY_MODE = 0;
    static final int REPLAY_MODE_RECENT = 0;
    static final int REPLAY_MODE_BEST = 1;
    static final int[] REPLAY_KEEPS = {1, 3, 5, 10};
    static final int[] REPLAY_FPS_CHOICES = {30, 60};
    static final int REPLAY_RESOLUTION_ORIGINAL = 0;
    static final int REPLAY_RESOLUTION_1080 = 1;
    static final int REPLAY_RESOLUTION_720 = 2;

    static int replayKeep(int stored) {
        for (int keep : REPLAY_KEEPS) if (keep == stored) return keep;
        return DEFAULT_REPLAY_KEEP;
    }

    static int replayFps(int stored) {
        for (int fps : REPLAY_FPS_CHOICES) if (fps == stored) return fps;
        return DEFAULT_REPLAY_FPS;
    }
    static final int MAX_BOARD_SIZE = 100;

    public static final int FAIR_NONE = 0;
    public static final int FAIR_STANDARD = 1;
    public static final int FAIR_CLASSIC = 2;
    public static final String FAIR_MIXED = "mixed";
    private static final int WEATHER_SLOW_MOTION = 2;

    private static Object[][] fairRuleCache;

    private static Object[][] fairRules() {
        Object[][] rules = fairRuleCache;
        if (rules == null) fairRuleCache = rules = buildFairRules();
        return rules;
    }

    private static Object[][] buildFairRules() {
        return new Object[][] {
                {PREF_GAME_SPEED, DEFAULT_GAME_SPEED, CLASSIC_SPEED},
                {PREF_GRAVITY, DEFAULT_GRAVITY, CLASSIC_GRAVITY},
                {PREF_JUMP_STRENGTH, DEFAULT_JUMP_STRENGTH, CLASSIC_FLAP},
                {PREF_BIRD_HANG_DELAY, DEFAULT_BIRD_HANG_DELAY, null},
                {PREF_PIPE_GAP, DEFAULT_PIPE_GAP, CLASSIC_GAP},
                {PREF_PIPE_SPACING, DEFAULT_PIPE_SPACING, CLASSIC_SPACING},
                {PREF_BIRD_HITBOX, DEFAULT_BIRD_HITBOX, null},
                {PREF_PIPE_VARIATION, DEFAULT_PIPE_VARIATION, null},
                {PREF_SCORE_MULTIPLIER, DEFAULT_SCORE_MULTIPLIER, null},
                {PREF_MOVING_PIPES_ENABLED, DEFAULT_MOVING_PIPES_ENABLED, false},
                {PREF_PIPE_MOVE_TIER_1_SCORE, DEFAULT_PIPE_MOVE_TIER_1_SCORE, null},
                {PREF_PIPE_MOVE_TIER_2_SCORE, DEFAULT_PIPE_MOVE_TIER_2_SCORE, null},
                {PREF_NO_CLIP_ENABLED, DEFAULT_NO_CLIP_ENABLED, null},
                {PREF_UPSIDE_DOWN_ENABLED, DEFAULT_UPSIDE_DOWN_ENABLED, null},
                {PREF_REVERSE_PIPES_ENABLED, DEFAULT_REVERSE_PIPES_ENABLED, null},
                {PREF_PIPE_SPEED_VARIATION, DEFAULT_PIPE_SPEED_VARIATION, null},
                {PREF_BIRD_SIZE, DEFAULT_BIRD_SIZE, null},
                {PREF_PIPE_WIDTH, DEFAULT_PIPE_WIDTH, null},
                {PREF_JETPACK_MODE_ENABLED, DEFAULT_JETPACK_MODE_ENABLED, null},
                {PREF_DRUNK_MODE_ENABLED, DEFAULT_DRUNK_MODE_ENABLED, null},
                {PREF_GOLDEN_PIPE_ENABLED, DEFAULT_GOLDEN_PIPE_ENABLED, null},
                {PREF_EXTRA_LIVES, DEFAULT_EXTRA_LIVES, null},
                {PREF_AUTOPILOT_ENABLED, DEFAULT_AUTOPILOT_ENABLED, null},
                {PREF_SPEED_RAMP, DEFAULT_SPEED_RAMP, null},
                {PREF_GAP_SHRINK, DEFAULT_GAP_SHRINK, null},
                {PREF_MAX_FALL_SPEED, DEFAULT_MAX_FALL_SPEED, CLASSIC_MAX_FALL_SPEED},
                {PREF_CEILING_ENABLED, DEFAULT_CEILING_ENABLED, false},
                {PREF_FLAP_LIMIT_ENABLED, DEFAULT_FLAP_LIMIT_ENABLED, true},
                {PREF_HITBOX_SHAPE, DEFAULT_HITBOX_SHAPE, HITBOX_SHAPE_SQUARE},
                {PREF_GAP_PLACEMENT, DEFAULT_GAP_PLACEMENT, GAP_PLACEMENT_CLASSIC},
                {PREF_SCORE_POINT, DEFAULT_SCORE_POINT, SCORE_POINT_CLASSIC},
                {PREF_BIRD_POSITION, DEFAULT_BIRD_POSITION, CLASSIC_BIRD_POSITION},
        };
    }

    private static boolean sameValue(Object stored, Object wanted) {
        if (stored == null) return false;
        if (wanted instanceof Boolean) return wanted.equals(stored);
        if (wanted instanceof Number) {
            return stored instanceof Number && Math.abs(((Number) stored).doubleValue() - ((Number) wanted).doubleValue()) < 0.0005;
        }
        return wanted.equals(stored);
    }

    public static String fairPlayBlocker(Map<String, ?> stored) {
        boolean standard = true;
        boolean classic = true;
        for (Object[] rule : fairRules()) {
            String key = (String) rule[0];
            Object value = stored.containsKey(key) ? stored.get(key) : rule[1];
            boolean asDefault = sameValue(value, rule[1]);
            boolean asClassic = sameValue(value, rule[2] != null ? rule[2] : rule[1]);
            if (!asDefault && !asClassic) return key;
            standard &= asDefault;
            classic &= asClassic;
        }
        Object weather = stored.get(PREF_WEATHER_EFFECT);
        if (weather != null && !(weather instanceof Integer && (Integer) weather != WEATHER_SLOW_MOTION)) return PREF_WEATHER_EFFECT;
        if (!standard && !classic) return FAIR_MIXED;
        boolean stepped = Boolean.TRUE.equals(stored.containsKey(PREF_FIXED_STEP_ENABLED) ? stored.get(PREF_FIXED_STEP_ENABLED) : DEFAULT_FIXED_STEP_ENABLED)
                && Boolean.TRUE.equals(stored.containsKey(PREF_PIXEL_STEPS_ENABLED) ? stored.get(PREF_PIXEL_STEPS_ENABLED) : DEFAULT_PIXEL_STEPS_ENABLED);
        if (stepped && standard) return PREF_PIXEL_STEPS_ENABLED;
        Object rate = stored.get(PREF_FIXED_STEP_RATE);
        int stepRate = stepRate(rate instanceof Integer ? (Integer) rate : DEFAULT_FIXED_STEP_RATE);
        if (rate != null && !(rate instanceof Integer && (Integer) rate == stepRate)) return PREF_FIXED_STEP_RATE;
        if (stepped && stepRate != DEFAULT_FIXED_STEP_RATE) return PREF_FIXED_STEP_RATE;
        return null;
    }

    static Map<String, Object> classicRuleValues() {
        Map<String, Object> values = new java.util.TreeMap<>();
        for (Object[] rule : fairRules()) {
            if (rule[2] != null) values.put((String) rule[0], rule[2]);
        }
        return values;
    }

    static void useStandardRules(Map<String, Object> values) {
        for (Object[] rule : fairRules()) values.put((String) rule[0], rule[1]);
        values.put(PREF_PIXEL_STEPS_ENABLED, false);
        Object weather = values.get(PREF_WEATHER_EFFECT);
        if (weather != null && !(weather instanceof Integer && (Integer) weather != WEATHER_SLOW_MOTION)) values.put(PREF_WEATHER_EFFECT, 0);
        Object rate = values.get(PREF_FIXED_STEP_RATE);
        if (rate != null && !(rate instanceof Integer && (Integer) rate == stepRate((Integer) rate))) values.put(PREF_FIXED_STEP_RATE, DEFAULT_FIXED_STEP_RATE);
    }

    static boolean samePref(Object stored, Object wanted) {
        return sameValue(stored, wanted);
    }

    public static int fairPlayMode(Map<String, ?> stored) {
        if (fairPlayBlocker(stored) != null) return FAIR_NONE;
        for (Object[] rule : fairRules()) {
            String key = (String) rule[0];
            if (stored.containsKey(key) && !sameValue(stored.get(key), rule[1])) return FAIR_CLASSIC;
        }
        return FAIR_STANDARD;
    }

    public static String fairKeyName(String key) {
        if (key == null) return "";
        if (FAIR_MIXED.equals(key)) return "a mix of Classic and normal settings";
        if (PREF_NO_CLIP_ENABLED.equals(key)) return "Invincible mode";
        if (PREF_WEATHER_EFFECT.equals(key)) return "thunderstorm";
        if (PREF_GHOST_MODE_ENABLED.equals(key)) return "see-through bird";
        if (key.startsWith("pref_drunk_mode")) return "wobble mode";
        if (PREF_PIXEL_STEPS_ENABLED.equals(key)) return "whole-pixel movement";
        if (PREF_FIXED_STEP_RATE.equals(key)) return "step rate with whole-pixel movement";
        String name = key.startsWith("pref_") ? key.substring(5) : key;
        if (name.endsWith("_enabled")) name = name.substring(0, name.length() - 8);
        if (name.endsWith("_percent")) name = name.substring(0, name.length() - 8);
        return name.replace('_', ' ');
    }

    public static long installSalt(SharedPreferences store) {
        return installSalt(store, store.getAll());
    }

    private static long installSalt(SharedPreferences store, Map<String, ?> all) {
        Object stored = all.get(KEY_INSTALL_SALT);
        if (stored instanceof Long) return (Long) stored;
        long salt = new SecureRandom().nextLong() | 1L;
        store.edit().putLong(KEY_INSTALL_SALT, salt).apply();
        return salt;
    }

    public static String scoreSeal(int score, String assists, long salt) {
        long hash = salt ^ 0x5DEECE66DL;
        hash = hash * 0x100000001B3L + score;
        String text = assists == null ? "" : assists;
        for (int i = 0; i < text.length(); i++) hash = (hash ^ text.charAt(i)) * 0x100000001B3L;
        hash ^= hash >>> 29;
        hash *= 0xBF58476D1CE4E5B9L;
        hash ^= hash >>> 32;
        return Long.toHexString(hash);
    }

    private static int earnedIn(Map<String, ?> all) {
        Object stored = all.get(KEY_EARNED_HIGH_SCORE);
        return stored instanceof Integer ? Math.max(0, (Integer) stored) : 0;
    }

    private static String assistsIn(Map<String, ?> all) {
        Object stored = all.get(KEY_HIGH_SCORE_ASSISTS);
        return stored instanceof String ? (String) stored : "";
    }

    private static boolean sealIntact(SharedPreferences store, Map<String, ?> all) {
        if (!all.containsKey(KEY_EARNED_HIGH_SCORE)) return true;
        Object seal = all.get(KEY_HIGH_SCORE_SEAL);
        return seal instanceof String && seal.equals(scoreSeal(earnedIn(all), assistsIn(all), installSalt(store, all)));
    }

    public static int earnedHighScore(SharedPreferences store) {
        return earnedIn(store.getAll());
    }

    public static String highScoreAssists(SharedPreferences store) {
        return assistsIn(store.getAll());
    }

    public static boolean highScoreSealIntact(SharedPreferences store) {
        return sealIntact(store, store.getAll());
    }

    public static void recordEarnedScore(SharedPreferences store, int score, String assists) {
        String clean = assists == null ? "" : assists;
        int safe = Math.max(0, score);
        store.edit()
                .putInt(KEY_EARNED_HIGH_SCORE, safe)
                .putString(KEY_HIGH_SCORE_ASSISTS, clean)
                .putString(KEY_HIGH_SCORE_SEAL, scoreSeal(safe, clean, installSalt(store)))
                .apply();
    }

    public static void adoptOldHighScore(SharedPreferences store) {
        Map<String, ?> all = store.getAll();
        Object size = all.get(PREF_BOARD_SIZE);
        if (size instanceof Integer && ((Integer) size < 0 || (Integer) size >= BOARD_SIZES.length)) {
            store.edit().putInt(PREF_BOARD_SIZE, BOARD_SIZES.length - 1).apply();
        }
        if (all.containsKey(KEY_EARNED_HIGH_SCORE)) return;
        Object old = all.get(KEY_HIGH_SCORE);
        recordEarnedScore(store, old instanceof Integer ? (Integer) old : 0, "");
    }

    public static int submitRound(SharedPreferences store, int score, String assists) {
        Map<String, ?> all = store.getAll();
        int earned = earnedIn(all);
        boolean intact = sealIntact(store, all);
        boolean cleanTie = score == earned && score > 0 && (assists == null || assists.isEmpty()) && !assistsIn(all).isEmpty();
        if (!intact || score > earned || cleanTie) recordEarnedScore(store, score, assists);
        if (!intact) return -1;
        return score > earned || cleanTie ? earned : Integer.MIN_VALUE;
    }

    public static String appVersion(Context context) {
        try {
            android.content.pm.PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            return info.versionName + " (" + code + ")";
        } catch (Exception e) {
            return "unknown";
        }
    }

    public static final class Feel {
        public static final int FLAP = 0, SCORE = 1, GOLDEN = 2, CRASH = 3, LIFE = 4, LAND = 5, BEST = 6, MEDAL = 7,
                BUTTON = 8, TICK = 9, PAUSE = 10, TOGGLE = 11, CONFIRM = 12, REJECT = 13, PRESS = 14;
        private static final int KINDS = 15;
        private static final float[] STRENGTHS = {0.55f, 0.8f, 1f};
        private static final int VIEW_ONLY = 0, PREDEFINED = 1, COMPOSED = 2, AMPLITUDE = 3, SIMPLE = 4;

        private final Vibrator vibrator;
        private final View view;
        private final Object[] effects = new Object[KINDS * STRENGTHS.length];
        private int mode = -1;
        private boolean thud, lowTick, rise;
        private boolean on = DEFAULT_HAPTIC_FEEDBACK_ENABLED, flap = DEFAULT_HAPTIC_FLAP, score = DEFAULT_HAPTIC_SCORE,
                crash = DEFAULT_HAPTIC_CRASH, best = DEFAULT_HAPTIC_BEST, menus = DEFAULT_HAPTIC_MENUS;
        private int strength = DEFAULT_HAPTIC_STRENGTH;

        public Feel(Vibrator vibrator, View view) {
            this.vibrator = vibrator;
            this.view = view;
        }

        public Feel(Context context, View view) {
            Vibrator found = null;
            try {
                if (context != null) found = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            } catch (RuntimeException ignored) {
            }
            this.vibrator = found;
            this.view = view;
        }

        public void load(Map<String, ?> prefs) {
            set(flagOf(prefs, PREF_HAPTIC_FEEDBACK_ENABLED, DEFAULT_HAPTIC_FEEDBACK_ENABLED), intOf(prefs, PREF_HAPTIC_STRENGTH, DEFAULT_HAPTIC_STRENGTH),
                    flagOf(prefs, PREF_HAPTIC_FLAP, DEFAULT_HAPTIC_FLAP), flagOf(prefs, PREF_HAPTIC_SCORE, DEFAULT_HAPTIC_SCORE),
                    flagOf(prefs, PREF_HAPTIC_CRASH, DEFAULT_HAPTIC_CRASH), flagOf(prefs, PREF_HAPTIC_BEST, DEFAULT_HAPTIC_BEST),
                    flagOf(prefs, PREF_HAPTIC_MENUS, DEFAULT_HAPTIC_MENUS));
        }

        public void set(boolean on, int strength, boolean flap, boolean score, boolean crash, boolean best, boolean menus) {
            this.on = on;
            this.strength = Math.max(0, Math.min(STRENGTHS.length - 1, strength));
            this.flap = flap;
            this.score = score;
            this.crash = crash;
            this.best = best;
            this.menus = menus;
        }

        private static boolean flagOf(Map<String, ?> prefs, String key, boolean fallback) {
            Object value = prefs == null ? null : prefs.get(key);
            return value instanceof Boolean ? (Boolean) value : fallback;
        }

        private static int intOf(Map<String, ?> prefs, String key, int fallback) {
            Object value = prefs == null ? null : prefs.get(key);
            return value instanceof Number ? ((Number) value).intValue() : fallback;
        }

        public boolean enabled() {
            return on;
        }

        public boolean allows(int kind) {
            if (!on) return false;
            switch (kind) {
                case FLAP: return flap;
                case SCORE: case GOLDEN: return score;
                case CRASH: case LIFE: case LAND: return crash;
                case BEST: case MEDAL: return best;
                default: return menus;
            }
        }

        public void play(int kind) {
            if (kind < 0 || kind >= KINDS || !allows(kind)) return;
            if (mode < 0) mode = pickMode();
            if (mode != VIEW_ONLY) {
                VibrationEffect effect = mode == SIMPLE ? null : effect(kind);
                try {
                    if (effect != null) {
                        vibrator.vibrate(effect);
                        return;
                    }
                    if (mode == SIMPLE && simple(kind)) return;
                } catch (RuntimeException e) {
                    mode = VIEW_ONLY;
                }
            }
            if (view != null) view.performHapticFeedback(viewFeedback(kind));
        }

        private int pickMode() {
            if (vibrator == null) return VIEW_ONLY;
            try {
                if (!vibrator.hasVibrator()) return VIEW_ONLY;
                if (Build.VERSION.SDK_INT >= 30 && vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    rise = vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE);
                    if (Build.VERSION.SDK_INT >= 31) {
                        thud = vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD);
                        lowTick = vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK);
                    }
                    return COMPOSED;
                }
                if (Build.VERSION.SDK_INT >= 29) return PREDEFINED;
                if (Build.VERSION.SDK_INT >= 26 && vibrator.hasAmplitudeControl()) return AMPLITUDE;
                return SIMPLE;
            } catch (RuntimeException e) {
                return VIEW_ONLY;
            }
        }

        private VibrationEffect effect(int kind) {
            int slot = kind * STRENGTHS.length + strength;
            VibrationEffect effect = (VibrationEffect) effects[slot];
            if (effect == null) {
                float level = STRENGTHS[strength];
                if (mode == COMPOSED) effect = composed(kind, level);
                else if (mode == PREDEFINED) effect = predefined(kind, strength);
                else if (mode == AMPLITUDE) effect = waveform(kind, level);
                effects[slot] = effect;
            }
            return effect;
        }

        private static float clamp(float value) {
            return Math.max(0.05f, Math.min(1f, value));
        }

        private VibrationEffect composed(int kind, float s) {
            VibrationEffect.Composition c = VibrationEffect.startComposition();
            int click = VibrationEffect.Composition.PRIMITIVE_CLICK;
            int tick = VibrationEffect.Composition.PRIMITIVE_TICK;
            switch (kind) {
                case FLAP: c.addPrimitive(click, clamp(0.85f * s)); break;
                case SCORE: c.addPrimitive(tick, clamp(0.45f * s)); break;
                case GOLDEN: c.addPrimitive(tick, clamp(0.5f * s)).addPrimitive(tick, clamp(0.85f * s), 40); break;
                case CRASH:
                    if (thud) c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, clamp(1f * s)).addPrimitive(click, clamp(0.5f * s), 20);
                    else c.addPrimitive(click, clamp(1f * s)).addPrimitive(tick, clamp(0.6f * s), 30);
                    break;
                case LIFE: c.addPrimitive(click, clamp(0.9f * s)).addPrimitive(tick, clamp(0.5f * s), 70); break;
                case LAND:
                    if (lowTick) c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, clamp(0.9f * s));
                    else c.addPrimitive(tick, clamp(0.6f * s));
                    break;
                case BEST:
                    if (rise) c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, clamp(0.7f * s)).addPrimitive(click, clamp(1f * s), 20);
                    else c.addPrimitive(click, clamp(0.6f * s)).addPrimitive(click, clamp(1f * s), 70);
                    break;
                case MEDAL: c.addPrimitive(click, clamp(0.8f * s)).addPrimitive(tick, clamp(0.5f * s), 60).addPrimitive(tick, clamp(0.35f * s), 60); break;
                case BUTTON: c.addPrimitive(click, clamp(0.55f * s)); break;
                case PRESS: c.addPrimitive(tick, clamp(0.4f * s)); break;
                case PAUSE: c.addPrimitive(tick, clamp(0.6f * s)).addPrimitive(tick, clamp(0.4f * s), 50); break;
                case TOGGLE: c.addPrimitive(click, clamp(0.5f * s)); break;
                case CONFIRM: c.addPrimitive(click, clamp(0.5f * s)).addPrimitive(click, clamp(0.85f * s), 60); break;
                case REJECT: c.addPrimitive(tick, clamp(0.7f * s)).addPrimitive(tick, clamp(0.7f * s), 60).addPrimitive(tick, clamp(0.7f * s), 60); break;
                default: c.addPrimitive(tick, clamp(0.35f * s)); break;
            }
            return c.compose();
        }

        private static VibrationEffect predefined(int kind, int strength) {
            boolean light = strength == 0;
            int id;
            switch (kind) {
                case CRASH: id = light ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_HEAVY_CLICK; break;
                case LIFE: case BEST: case REJECT: id = light ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_DOUBLE_CLICK; break;
                case FLAP: case BUTTON: case TOGGLE: case CONFIRM: case MEDAL: case LAND:
                    id = light ? VibrationEffect.EFFECT_TICK : VibrationEffect.EFFECT_CLICK; break;
                default: id = VibrationEffect.EFFECT_TICK; break;
            }
            return VibrationEffect.createPredefined(id);
        }

        private static int amplitude(float value) {
            return Math.max(1, Math.min(255, Math.round(value * 255f)));
        }

        private static VibrationEffect waveform(int kind, float s) {
            switch (kind) {
                case FLAP: return VibrationEffect.createOneShot(14, amplitude(0.55f * s));
                case SCORE: return VibrationEffect.createOneShot(8, amplitude(0.35f * s));
                case GOLDEN: return VibrationEffect.createWaveform(new long[] {0, 8, 40, 10}, new int[] {0, amplitude(0.4f * s), 0, amplitude(0.65f * s)}, -1);
                case CRASH: return VibrationEffect.createWaveform(new long[] {0, 30, 20, 30}, new int[] {0, amplitude(s), 0, amplitude(0.5f * s)}, -1);
                case LIFE: return VibrationEffect.createWaveform(new long[] {0, 20, 60, 12}, new int[] {0, amplitude(0.85f * s), 0, amplitude(0.5f * s)}, -1);
                case LAND: return VibrationEffect.createOneShot(18, amplitude(0.6f * s));
                case BEST: return VibrationEffect.createWaveform(new long[] {0, 12, 40, 25}, new int[] {0, amplitude(0.5f * s), 0, amplitude(s)}, -1);
                case MEDAL: return VibrationEffect.createWaveform(new long[] {0, 18, 60, 10, 60, 8},
                        new int[] {0, amplitude(0.8f * s), 0, amplitude(0.5f * s), 0, amplitude(0.35f * s)}, -1);
                case PAUSE: return VibrationEffect.createWaveform(new long[] {0, 8, 50, 8}, new int[] {0, amplitude(0.5f * s), 0, amplitude(0.35f * s)}, -1);
                case REJECT: return VibrationEffect.createWaveform(new long[] {0, 10, 60, 10, 60, 10},
                        new int[] {0, amplitude(0.6f * s), 0, amplitude(0.6f * s), 0, amplitude(0.6f * s)}, -1);
                case BUTTON: case TOGGLE: case CONFIRM: return VibrationEffect.createOneShot(12, amplitude(0.5f * s));
                default: return VibrationEffect.createOneShot(6, amplitude(0.3f * s));
            }
        }

        @SuppressWarnings("deprecation")
        private boolean simple(int kind) {
            switch (kind) {
                case CRASH: vibrator.vibrate(strength == 0 ? 20 : 35); return true;
                case LIFE: vibrator.vibrate(new long[] {0, 20, 60, 12}, -1); return true;
                case BEST: vibrator.vibrate(new long[] {0, 12, 40, 25}, -1); return true;
                case MEDAL: vibrator.vibrate(18); return true;
                default: return false;
            }
        }

        private static int viewFeedback(int kind) {
            switch (kind) {
                case CRASH: return HapticFeedbackConstants.LONG_PRESS;
                case CONFIRM: return Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY;
                case REJECT: return Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.REJECT : HapticFeedbackConstants.LONG_PRESS;
                case SCORE: case TICK: case GOLDEN: case PAUSE: case LAND: case PRESS: return HapticFeedbackConstants.CLOCK_TICK;
                case TOGGLE: return HapticFeedbackConstants.KEYBOARD_TAP;
                default: return HapticFeedbackConstants.VIRTUAL_KEY;
            }
        }
    }

    public static String[] videoCredit(Context context) {
        String version = null;
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
        }
        version = version == null ? "" : version.trim();
        while (version.startsWith("v") || version.startsWith("V")) version = version.substring(1).trim();
        String line = (version.isEmpty() ? "" : "V" + version + " ") + "by " + MADE_BY + " \u00B7 Unofficial";
        return new String[] {APP_NAME, line};
    }

    public static void preferSmoothDisplay(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        try {
            if (bigScreen(activity)) return;
            Window window = activity.getWindow();
            if (window == null) return;
            Display display = window.getDecorView().getDisplay();
            if (display == null) return;
            Display.Mode current = display.getMode();
            Display.Mode best = current;
            for (Display.Mode mode : display.getSupportedModes()) {
                boolean sameResolution = mode.getPhysicalWidth() == current.getPhysicalWidth()
                        && mode.getPhysicalHeight() == current.getPhysicalHeight();
                if (sameResolution && mode.getRefreshRate() > best.getRefreshRate()) best = mode;
            }
            WindowManager.LayoutParams params = window.getAttributes();
            if (params.preferredDisplayModeId == best.getModeId()) return;
            params.preferredDisplayModeId = best.getModeId();
            window.setAttributes(params);
        } catch (RuntimeException ignored) {
        }
    }

    public static Context roomier(Context context) {
        try {
            if (!Leaderboard.onTv(context)) return context;
            Configuration bigger = new Configuration(context.getResources().getConfiguration());
            if (bigger.densityDpi <= 0) return context;
            bigger.densityDpi = Math.round(bigger.densityDpi * 1.25f);
            Context grown = context.createConfigurationContext(bigger);
            return grown == null ? context : grown;
        } catch (RuntimeException e) {
            return context;
        }
    }

    public static boolean bigScreen(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            if (manager.hasSystemFeature("android.software.leanback") || manager.hasSystemFeature("android.hardware.type.television")
                    || manager.hasSystemFeature("android.hardware.type.pc")) return true;
            UiModeManager ui = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
            int type = ui == null ? 0 : ui.getCurrentModeType();
            return type == Configuration.UI_MODE_TYPE_TELEVISION || type == Configuration.UI_MODE_TYPE_DESK;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static String deviceSummary(Context context) {
        return "v" + appVersion(context) + ", Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + "), "
                + Build.MANUFACTURER + " " + Build.MODEL;
    }

    public static final class ActivityLog {
        private static final String FILE_NAME = "activity_log.txt";
        private static final long MAX_BYTES = 512 * 1024;
        private static final int KEEP_BYTES = 384 * 1024;
        private static final int MAX_PENDING_CHARS = 256 * 1024;
        private static final String INDENT = "\n                                ";
        private static final SimpleDateFormat STAMP = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        private static final Object PENDING_LOCK = new Object();
        private static final Object FILE_LOCK = new Object();
        private static final StringBuilder pending = new StringBuilder();
        private static File pendingFile;
        private static boolean drainScheduled;
        private static int droppedChars;
        private static ExecutorService writer;
        private static volatile Boolean enabled;

        private ActivityLog() {
        }

        public static void setEnabled(boolean on) {
            enabled = on;
        }

        public static boolean isEnabled(Context context) {
            Boolean on = enabled;
            if (on == null) {
                on = true;
                try {
                    Object stored = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getAll().get(PREF_ACTIVITY_LOG_ENABLED);
                    if (stored instanceof Boolean) on = (Boolean) stored;
                } catch (RuntimeException ignored) {
                }
                enabled = on;
            }
            return on;
        }

        private static File file(Context context) {
            return new File(context.getFilesDir(), FILE_NAME);
        }

        public static void add(Context context, String kind, String message) {
            if (message == null) return;
            add(context, kind, Collections.singletonList(message));
        }

        public static void add(Context context, String kind, List<String> messages) {
            if (context == null || messages == null || messages.isEmpty() || !isEnabled(context)) return;
            try {
                String text = format(kind, messages);
                if (text.isEmpty()) return;
                queue(file(context), text);
                scheduleDrain();
            } catch (RuntimeException e) {
                Log.w("ActivityLog", "Could not queue a log entry", e);
            }
        }

        public static void addNow(Context context, String kind, String message) {
            if (context == null || message == null || !isEnabled(context)) return;
            try {
                queue(file(context), format(kind, Collections.singletonList(message)));
                drain();
            } catch (RuntimeException e) {
                Log.w("ActivityLog", "Could not write a log entry", e);
            }
        }

        public static String read(Context context) {
            if (context == null) return "";
            drain();
            File log;
            try {
                log = file(context);
            } catch (RuntimeException e) {
                return "";
            }
            synchronized (FILE_LOCK) {
                if (!log.exists()) return "";
                try {
                    return new String(readAll(log), "UTF-8");
                } catch (IOException | RuntimeException e) {
                    return "";
                }
            }
        }

        public static long size(Context context) {
            drain();
            try {
                return file(context).length();
            } catch (RuntimeException e) {
                return 0;
            }
        }

        private static String format(String kind, List<String> messages) {
            String tag = kind.length() >= 8 ? kind : (kind + "        ").substring(0, 8);
            String stamp;
            synchronized (STAMP) {
                stamp = STAMP.format(new Date());
            }
            StringBuilder lines = new StringBuilder();
            for (String message : messages) {
                if (message == null) continue;
                String body = message.replace("\r", "").trim().replace("\n", INDENT);
                lines.append(stamp).append("  ").append(tag).append("  ").append(body).append('\n');
            }
            return lines.toString();
        }

        private static void queue(File log, String text) {
            boolean otherFile;
            synchronized (PENDING_LOCK) {
                otherFile = pendingFile != null && !pendingFile.equals(log) && (pending.length() > 0 || droppedChars > 0);
            }
            if (otherFile) drain();
            synchronized (PENDING_LOCK) {
                pendingFile = log;
                if (pending.length() + text.length() > MAX_PENDING_CHARS) droppedChars += text.length();
                else pending.append(text);
            }
        }

        private static void scheduleDrain() {
            synchronized (PENDING_LOCK) {
                if (drainScheduled) return;
                drainScheduled = true;
            }
            try {
                writer().execute(ActivityLog::drain);
            } catch (RejectedExecutionException e) {
                drain();
            }
        }

        private static synchronized ExecutorService writer() {
            if (writer == null) {
                writer = Executors.newSingleThreadExecutor(task -> {
                    Thread thread = new Thread(task, "ActivityLog");
                    thread.setDaemon(true);
                    thread.setPriority(Thread.MIN_PRIORITY);
                    return thread;
                });
            }
            return writer;
        }

        private static void drain() {
            synchronized (FILE_LOCK) {
                String text;
                File log;
                synchronized (PENDING_LOCK) {
                    drainScheduled = false;
                    if (pendingFile == null || (pending.length() == 0 && droppedChars == 0)) return;
                    text = pending.toString();
                    pending.setLength(0);
                    if (droppedChars > 0) {
                        text = text + format("LOG", Collections.singletonList(droppedChars
                                + " characters of log entries were skipped because too many came in at once"));
                        droppedChars = 0;
                    }
                    log = pendingFile;
                }
                try {
                    try (FileOutputStream out = new FileOutputStream(log, true)) {
                        out.write(text.getBytes("UTF-8"));
                    }
                    if (log.length() > MAX_BYTES) trim(log);
                } catch (IOException | RuntimeException e) {
                    Log.w("ActivityLog", "Could not write the activity log", e);
                }
            }
        }

        private static byte[] readAll(File log) throws IOException {
            try (FileInputStream in = new FileInputStream(log)) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream((int) Math.min(log.length() + 16, MAX_BYTES * 2));
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) bytes.write(buffer, 0, count);
                return bytes.toByteArray();
            }
        }

        private static void trim(File log) throws IOException {
            byte[] all = readAll(log);
            int start = Math.max(0, all.length - KEEP_BYTES);
            while (start < all.length && all[start] != '\n') start++;
            start = Math.min(all.length, start + 1);
            String note = format("LOG", Collections.singletonList("Older entries were removed to keep the log small"));
            try (FileOutputStream out = new FileOutputStream(log, false)) {
                out.write(note.getBytes("UTF-8"));
                out.write(all, start, all.length - start);
            }
        }
    }

    public static final class Leaderboard {
        static final String OFFICIAL_URL = "https://flappybird-recreation09876-default-rtdb.firebaseio.com", OFFICIAL_KEY = "AIzaSyBALKV08ofRI-1ES4tz_EG8DyX6BgoEtMc",
                OFFICIAL_PAGES = "https://raw.githubusercontent.com/FlappyRecreator/FlappyB64bitAndroid/boards", GUIDE_URL = "https://github.com/FlappyRecreator/FlappyB64bitAndroid/blob/main/OWN_SERVER.md";
        private static final String KEY_SERVER = "ownServer", SERVER_FILE = "FlappyServer_", SERVER_TAG = "FLAPSERVER1:";
        private static final String[] SERVER_KEYS = {"board", "coin", "drop", "friend", "firstGiven", "firstAsked", "profileBio", "profileSent", "profileAt", "matchWins", "birdLook", "outfitKept", "ownMaps", "versionSent", "skinDirty", "nameLater"};
        private static final String[] KEPT_KEYS = {"boardBest", "boardClassic", "boardSeconds", "boardFlaps", "boardSeal", "boardCategory", "boardShowUnverified"};
        static final String DEVICE_URL = "https://this.device";
        private static volatile boolean awake;
        private static volatile Server own;

        static boolean onDevice() {
            Server server = own;
            return server != null && server.url.equals(DEVICE_URL);
        }

        private static final String KEY_WALLET_KEPT = "coinWalletKept", KEY_DEVICE_ASKED = "deviceAskedAt", KEY_DEVICE_AUTO = "deviceAuto", KEY_ONLINE_BACK = "onlineBack";
        private static final String KEY_DOWN_SINCE = "onlineDownSince", KEY_DOWN_DAY = "onlineDownDay", KEY_DOWN_DAYS = "onlineDownDays";
        private static final String KEY_WORD = "projectWord", KEY_WORD_AT = "projectWordAt", KEY_WORD_SEEN = "projectWordSeen";
        static String[] WORD_URLS = {"https://raw.githubusercontent.com/FlappyRecreator/FlappyB64bitAndroid/main/service.json", "https://cdn.jsdelivr.net/gh/FlappyRecreator/FlappyB64bitAndroid@main/service.json"};
        static final int WORD_NEWS = 0, WORD_CLOSED = 1, WORD_BACK = 2;
        private static final int DOWN_DAYS_NEEDED = 7, DOWN_SPAN = 14;

        static final class Word {
            int kind, id;
            String title = "", text = "", note = "", button = "", foot = "", link = "";
            Server server;
        }

        private static JSONObject word(SharedPreferences store) {
            try {
                return parse(text(store, KEY_WORD));
            } catch (JSONException | RuntimeException e) {
                return null;
            }
        }

        private static String short_(Object raw, int most) {
            String text = string(raw).replaceAll("[\\p{Cntrl}]+", " ").trim();
            return text.length() > most ? text.substring(0, most).trim() : text;
        }

        static Word pending(SharedPreferences store) {
            JSONObject said = word(store);
            long day = System.currentTimeMillis() / DAY;
            boolean closed = said != null && Boolean.FALSE.equals(said.opt("online"));
            Word word = new Word();
            if (own == null) {
                boolean silent = number(store, KEY_DOWN_DAYS) >= DOWN_DAYS_NEEDED && day - numberPref(store, KEY_DOWN_SINCE) >= DOWN_SPAN;
                if ((closed || silent) && day - numberPref(store, KEY_DEVICE_ASKED) >= 10L) {
                    word.kind = WORD_CLOSED;
                    word.title = "KEEP PLAYING";
                    word.text = closed ? "The online servers have closed" : "The online servers stopped answering";
                    word.note = "Nothing is lost. Your coins, items, challenges and records can move to this device, and the whole game works without a server.";
                    word.button = "MOVE THEM";
                    word.foot = "You can always switch back in Settings";
                    return word;
                }
            } else if (onDevice()) {
                if (!closed && yes(store, KEY_DEVICE_AUTO) && yes(store, KEY_ONLINE_BACK) && day - numberPref(store, KEY_DEVICE_ASKED) >= 1L) {
                    word.kind = WORD_BACK;
                    word.title = "ONLINE IS BACK";
                    word.text = "The online servers are answering again";
                    word.note = "Go back to the leaderboard, friends and matches? What you earned on this device stays here for next time.";
                    word.button = "GO ONLINE";
                    word.foot = "You can also switch in Settings";
                    return word;
                }
            } else {
                return null;
            }
            if (said == null) return null;
            word.id = (int) Math.max(0L, Math.min(1000000L, number(said.opt("notice"))));
            if (word.id == 0 || word.id <= number(store, KEY_WORD_SEEN)) return null;
            word.kind = WORD_NEWS;
            word.title = short_(said.opt("title"), 22).toUpperCase(Locale.US);
            word.text = short_(said.opt("text"), 60);
            word.note = short_(said.opt("more"), 220);
            word.button = short_(said.opt("button"), 12).toUpperCase(Locale.US);
            word.link = string(said.opt("link")).trim();
            word.server = Server.read(string(said.opt("server")));
            if (!word.link.startsWith("https://") || word.link.length() > 300) word.link = "";
            if (word.title.isEmpty() || word.text.isEmpty()) return null;
            if (word.button.isEmpty()) word.button = word.server != null ? "SWITCH" : word.link.isEmpty() ? "OK" : "OPEN";
            return word;
        }

        static void wordShown(SharedPreferences store, Word word) {
            if (word.kind == WORD_NEWS) store.edit().putInt(KEY_WORD_SEEN, word.id).apply();
            else store.edit().putLong(KEY_DEVICE_ASKED, System.currentTimeMillis() / DAY).apply();
        }

        private static void readWord(SharedPreferences store, boolean soon) {
            long wall = System.currentTimeMillis(), gone = wall - numberPref(store, KEY_WORD_AT);
            if (gone >= 0L && gone < (soon ? 3600000L : 12L * 3600000L)) return;
            for (String place : WORD_URLS) {
                try {
                    String raw = requestOnce("GET", place, null, null).trim();
                    JSONObject fresh = parse(raw);
                    SharedPreferences.Editor editor = store.edit().putLong(KEY_WORD_AT, wall);
                    if (fresh == null || raw.length() > 6000) editor.remove(KEY_WORD);
                    else editor.putString(KEY_WORD, fresh.toString());
                    editor.apply();
                    return;
                } catch (HttpError e) {
                    if (e.code == 404) {
                        store.edit().putLong(KEY_WORD_AT, wall).remove(KEY_WORD).apply();
                        return;
                    }
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
            }
        }

        private static void answered(SharedPreferences store) {
            if (store.contains(KEY_DOWN_DAYS)) store.edit().remove(KEY_DOWN_DAYS).remove(KEY_DOWN_DAY).remove(KEY_DOWN_SINCE).apply();
        }

        private static void silent(Context app, SharedPreferences store) {
            if (own != null || !online(app)) return;
            long day = System.currentTimeMillis() / DAY;
            if (store.contains(KEY_DOWN_DAY) && numberPref(store, KEY_DOWN_DAY) == day) return;
            SharedPreferences.Editor editor = store.edit().putLong(KEY_DOWN_DAY, day).putInt(KEY_DOWN_DAYS, number(store, KEY_DOWN_DAYS) + 1);
            if (!store.contains(KEY_DOWN_SINCE)) editor.putLong(KEY_DOWN_SINCE, day);
            editor.apply();
        }

        private static final String KEY_WALLET_COPIED = "coinWalletCopied";

        private static void copyWallet(SharedPreferences store) throws IOException, JSONException {
            if (onDevice() || uid(store).isEmpty()) return;
            String raw = request("GET", path("wallet", uid(store), token(store, false)), null, null).trim();
            keepWallet(store, raw);
            store.edit().putLong(KEY_WALLET_COPIED, System.currentTimeMillis()).apply();
        }

        private static void keepWallet(SharedPreferences store, String raw) {
            if (onDevice() || raw.length() < 3 || raw.length() > 60000 || !raw.startsWith("{") || raw.equals(text(store, KEY_WALLET_KEPT))) return;
            store.edit().putString(KEY_WALLET_KEPT, raw).apply();
        }

        static void moveHere(final Context context, final boolean asked, final Poster poster, final Callback<Boolean> callback) {
            fetchPool().execute(() -> {
                SharedPreferences store = store(context);
                if (asked || text(store, KEY_WALLET_KEPT).isEmpty()) {
                    try {
                        copyWallet(store);
                    } catch (IOException | JSONException | RuntimeException ignored) {
                    }
                }
                moveNow(context, asked);
                finish(poster, callback, true, null);
            });
        }

        private static synchronized void moveNow(Context context, boolean asked) {
            Context app = app(context);
            SharedPreferences store = store(app);
            if (onDevice()) return;
            Server device = Server.device();
            if (!Attic.exists(app)) {
                String user = uid(store).isEmpty() ? Attic.newUser() : uid(store), called = name(store), handle = handle(store);
                JSONObject start = new JSONObject();
                try {
                    String kept = text(store, KEY_WALLET_KEPT);
                    JSONObject wallet = kept.isEmpty() ? null : parse(kept);
                    if (wallet == null) {
                        wallet = new JSONObject().put("b", Math.max(0, number(store, "coinBalance"))).put("e", Math.max(0, number(store, "coinEarned")));
                        JSONObject owned = new JSONObject(), worn = new JSONObject();
                        for (String id : birdLook(app)) {
                            if (id == null) continue;
                            owned.put(id, true);
                            worn.put(id.substring(0, 1), id);
                        }
                        if (owned.length() > 0) wallet.put("o", owned).put("y", worn);
                    }
                    if (wallet != null) {
                        wallet.remove("n");
                        wallet.remove("r");
                        start.put("wallet", new JSONObject().put(user, wallet));
                    }
                    if (!called.isEmpty()) {
                        start.put("names", new JSONObject().put(nameKey(called), user));
                        int posted = posted(store);
                        if (posted > 0) start.put("scores", new JSONObject().put(user, new JSONObject().put("n", called).put("s", posted).put("c", false).put("t", now())));
                    }
                    if (!handle.isEmpty()) start.put("handles", new JSONObject().put(handle, user)).put("at", new JSONObject().put(user, new JSONObject().put("h", handle).put("t", now())));
                    String modes = text(store, KEY_MODES);
                    if (!modes.isEmpty()) start.put("modes", new JSONObject().put(user, new JSONObject(modes)));
                } catch (JSONException | RuntimeException ignored) {
                }
                Attic.begin(app, start);
                SharedPreferences.Editor to = shelf(app, device).edit().clear();
                for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
                    String key = entry.getKey();
                    if (serverKey(key) && !key.startsWith("boardConfig") && !key.equals(KEY_REFRESH) && !key.equals(KEY_WALLET_KEPT)) copyKey(to, key, entry.getValue());
                }
                for (Shop.Drop drop : Shop.DROPS) to.putBoolean(KEY_DROP_ASKED + drop.claim, true);
                to.putString(KEY_UID, user).commit();
            } else {
                try {
                    String kept = text(store, KEY_WALLET_KEPT), user = text(shelf(app, device), KEY_UID);
                    if (!kept.isEmpty() && !user.isEmpty()) Attic.blend(app, user, parse(kept));
                } catch (JSONException | RuntimeException ignored) {
                }
            }
            useServer(app, device);
            store.edit().putBoolean(KEY_DEVICE_AUTO, !asked).remove(KEY_ONLINE_BACK).apply();
        }

        private static final class Attic {
            private static final String FILE = "device_server.json";
            private static final String PASSING = ",ping,touch,seen,sessions,replays,inbox,verdicts,reports,codes,";
            private static JSONObject tree;

            static String newUser() {
                return "me" + Long.toHexString(System.nanoTime() ^ System.currentTimeMillis() << 20);
            }

            static boolean exists(Context app) {
                return new File(app.getFilesDir(), FILE).length() > 2L;
            }

            static synchronized void begin(Context app, JSONObject start) {
                tree = start;
                keep(app);
            }

            static synchronized void blend(Context app, String user, JSONObject from) throws JSONException {
                if (from == null) return;
                load(app);
                JSONObject all = tree.optJSONObject("wallet");
                if (all == null) tree.put("wallet", all = new JSONObject());
                JSONObject mine = all.optJSONObject(user);
                if (mine == null) all.put(user, mine = new JSONObject());
                for (String key : new String[] {"b", "e", "x"}) if (number(from.opt(key)) > number(mine.opt(key))) mine.put(key, number(from.opt(key)));
                if (number(from.opt("l")) > number(mine.opt("l"))) mine.put("l", number(from.opt("l"))).put("s", number(from.opt("s")));
                JSONObject owned = mine.optJSONObject("o"), more = from.optJSONObject("o");
                if (owned == null) mine.put("o", owned = new JSONObject());
                java.util.Iterator<String> keys = more == null ? null : more.keys();
                while (keys != null && keys.hasNext()) owned.put(keys.next(), true);
                keep(app);
            }

            private static void load(Context app) {
                if (tree != null) return;
                tree = new JSONObject();
                for (String name : new String[] {FILE, FILE + ".old"}) {
                    File file = new File(app.getFilesDir(), name);
                    if (file.length() < 2L) continue;
                    try (InputStream in = new java.io.FileInputStream(file)) {
                        tree = new JSONObject(readText(in));
                        return;
                    } catch (IOException | JSONException | RuntimeException ignored) {
                    }
                }
            }

            private static void keep(Context app) {
                File file = new File(app.getFilesDir(), FILE), old = new File(app.getFilesDir(), FILE + ".old"), fresh = new File(app.getFilesDir(), FILE + ".tmp");
                try (FileOutputStream out = new FileOutputStream(fresh)) {
                    out.write(tree.toString().getBytes("UTF-8"));
                    out.getFD().sync();
                } catch (IOException | RuntimeException e) {
                    fresh.delete();
                    return;
                }
                if (file.exists()) {
                    old.delete();
                    file.renameTo(old);
                }
                fresh.renameTo(file);
            }

            static synchronized String answer(Context app, String method, String address, String body) throws IOException {
                int ask = address.indexOf('?');
                String query = ask < 0 ? "" : address.substring(ask + 1), place = address.substring(DEVICE_URL.length(), ask < 0 ? address.length() : ask);
                if (place.endsWith(".json")) place = place.substring(0, place.length() - 5);
                List<String> steps = new ArrayList<>();
                for (String step : place.split("/")) if (!step.isEmpty()) steps.add(java.net.URLDecoder.decode(step, "UTF-8"));
                try {
                    load(app);
                    if ("GET".equals(method)) return read(at(steps), query);
                    if (!steps.isEmpty() && PASSING.contains("," + steps.get(0) + ",")) return "";
                    if ("DELETE".equals(method)) {
                        put(steps, null);
                    } else {
                        Object value = new JSONObject("{\"v\":" + body + "}").opt("v");
                        if ("PATCH".equals(method)) {
                            JSONObject parts = value instanceof JSONObject ? (JSONObject) value : new JSONObject();
                            java.util.Iterator<String> keys = parts.keys();
                            while (keys.hasNext()) {
                                String key = keys.next();
                                List<String> whole = new ArrayList<>(steps);
                                for (String step : key.split("/")) if (!step.isEmpty()) whole.add(step);
                                if (whole.isEmpty() || PASSING.contains("," + whole.get(0) + ",")) continue;
                                put(whole, settle(parts.opt(key), at(whole)));
                            }
                        } else {
                            put(steps, settle(value, at(steps)));
                        }
                    }
                    keep(app);
                    return query.contains("print=silent") ? "" : read(at(steps), "");
                } catch (JSONException | RuntimeException e) {
                    throw new IOException("This device couldn't save that");
                }
            }

            private static Object at(List<String> steps) {
                Object here = tree;
                for (String step : steps) {
                    if (!(here instanceof JSONObject)) return null;
                    here = ((JSONObject) here).opt(step);
                }
                return here == JSONObject.NULL ? null : here;
            }

            private static String read(Object value, String query) throws JSONException {
                if (value == null) return "null";
                if (value instanceof String) return JSONObject.quote((String) value);
                if (!(value instanceof JSONObject)) return String.valueOf(value);
                JSONObject all = (JSONObject) value;
                if (all.length() == 0) return "null";
                long from = 0L;
                int start = query.indexOf("startAt=");
                boolean week = query.contains("orderBy=%22k%22") && start >= 0, shallow = query.contains("shallow=true");
                if (week) from = Long.parseLong(query.substring(start + 8).split("&")[0]);
                if (!week && !shallow) return all.toString();
                JSONObject some = new JSONObject();
                java.util.Iterator<String> keys = all.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject one = all.optJSONObject(key);
                    if (shallow) some.put(key, true);
                    else if (one != null && number(one.opt("k")) >= from) some.put(key, one);
                }
                return some.length() == 0 ? "null" : some.toString();
            }

            private static Object settle(Object value, Object before) throws JSONException {
                if (value == null || value == JSONObject.NULL) return null;
                if (!(value instanceof JSONObject)) return value;
                JSONObject from = (JSONObject) value;
                if (from.has(".sv")) {
                    JSONObject sum = from.optJSONObject(".sv");
                    return sum == null ? now() : number(before) + number(sum.opt("increment"));
                }
                JSONObject to = new JSONObject();
                java.util.Iterator<String> keys = from.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    Object part = settle(from.opt(key), before instanceof JSONObject ? ((JSONObject) before).opt(key) : null);
                    if (part != null) to.put(key, part);
                }
                return to.length() == 0 ? null : to;
            }

            private static void put(List<String> steps, Object value) throws JSONException {
                if (steps.isEmpty()) return;
                List<JSONObject> trail = new ArrayList<>();
                JSONObject here = tree;
                for (int i = 0; i < steps.size() - 1; i++) {
                    trail.add(here);
                    JSONObject next = here.optJSONObject(steps.get(i));
                    if (next == null) {
                        if (value == null) return;
                        next = new JSONObject();
                        here.put(steps.get(i), next);
                    }
                    here = next;
                }
                String last = steps.get(steps.size() - 1);
                if (value != null) {
                    here.put(last, value);
                    return;
                }
                here.remove(last);
                for (int i = trail.size() - 1; i >= 0 && here.length() == 0; i--) {
                    here = trail.get(i);
                    here.remove(steps.get(i));
                }
            }
        }

        static final class Server {
            String url = "", key = "", repo = "";
            boolean open;

            static Server device() {
                Server server = new Server();
                server.url = DEVICE_URL;
                server.key = "ThisDeviceOnly-0000000000";
                server.open = true;
                return server;
            }

            String host() {
                if (url.equals(DEVICE_URL)) return "this device";
                String text = url.replaceFirst("^https?://", "");
                int cut = text.indexOf('.');
                return cut > 0 ? text.substring(0, cut).replace("-default-rtdb", "") : text;
            }

            private JSONObject json() throws JSONException {
                return new JSONObject().put("u", url).put("k", key).put("r", repo).put("o", open);
            }

            String share() {
                try {
                    return SERVER_TAG + Base64.encodeToString(json().toString().getBytes("UTF-8"), Base64.NO_WRAP | Base64.URL_SAFE);
                } catch (IOException | JSONException e) {
                    return "";
                }
            }

            static Server read(String text) {
                if (text == null) return null;
                try {
                    String raw = text.trim();
                    int at = raw.indexOf(SERVER_TAG);
                    if (at >= 0) {
                        raw = raw.substring(at + SERVER_TAG.length()).split("\\s")[0];
                        raw = new String(Base64.decode(raw, Base64.NO_WRAP | Base64.URL_SAFE), "UTF-8");
                    }
                    if (!raw.startsWith("{")) return null;
                    JSONObject from = new JSONObject(raw);
                    Server server = new Server();
                    server.url = cleanAddress(string(from.opt("u")));
                    server.key = string(from.opt("k")).trim();
                    server.repo = cleanRepo(string(from.opt("r")));
                    server.open = Boolean.TRUE.equals(from.opt("o"));
                    return server.url.isEmpty() || !server.key.matches("[A-Za-z0-9_-]{20,80}") ? null : server;
                } catch (IOException | JSONException | RuntimeException e) {
                    return null;
                }
            }
        }

        static String cleanAddress(String raw) {
            String text = raw == null ? "" : raw.trim();
            while (text.endsWith("/")) text = text.substring(0, text.length() - 1);
            if (text.equals(DEVICE_URL)) return text;
            if (!text.isEmpty() && !text.contains("://")) text = "https://" + text;
            boolean firebase = text.matches("https://[a-z0-9-]+(\\.[a-z0-9-]+)*\\.(firebaseio\\.com|firebasedatabase\\.app)");
            return firebase || allowInsecure && text.startsWith("http://127.0.0.1") ? text : "";
        }

        static String cleanRepo(String raw) {
            String text = raw == null ? "" : raw.trim().replaceFirst("^https?://(www\\.)?github\\.com/", "").replaceFirst("\\.git$", "");
            while (text.endsWith("/")) text = text.substring(0, text.length() - 1);
            String[] parts = text.split("/");
            text = parts.length >= 2 ? parts[0] + "/" + parts[1] : "";
            return text.matches("[A-Za-z0-9._-]{1,64}/[A-Za-z0-9._-]{1,100}") ? text : "";
        }

        static void wake(Context context) {
            if (awake) return;
            synchronized (Leaderboard.class) {
                if (awake) return;
                Object saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getAll().get(KEY_SERVER);
                Server server = saved instanceof String ? Server.read((String) saved) : null;
                if (server != null) point(server);
                awake = true;
            }
        }

        private static void point(Server server) {
            own = server;
            DATABASE_URL = server == null ? OFFICIAL_URL : server.url;
            API_KEY = server == null ? OFFICIAL_KEY : server.key;
            BOARDS_URL = server == null ? OFFICIAL_PAGES : server.repo.isEmpty() ? "" : "https://raw.githubusercontent.com/" + server.repo + "/boards";
        }

        static Server own() {
            return own;
        }

        static boolean ownServer() {
            return own != null;
        }

        static boolean open() {
            Server server = own;
            return server != null && server.open;
        }

        private static boolean serverKey(String key) {
            for (String kept : KEPT_KEYS) if (key.equals(kept)) return false;
            for (String start : SERVER_KEYS) if (key.startsWith(start)) return true;
            return false;
        }

        private static void copyKey(SharedPreferences.Editor editor, String key, Object value) {
            if (value instanceof String) editor.putString(key, (String) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (value instanceof Long) editor.putLong(key, (Long) value);
            else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof Float) editor.putFloat(key, (Float) value);
        }

        private static SharedPreferences shelf(Context context, Server server) {
            String name = server == null ? "official" : server.url.replaceAll("[^A-Za-z0-9]", "_");
            return context.getSharedPreferences(SERVER_FILE + name, Context.MODE_PRIVATE);
        }

        static void useServer(Context context, Server next) {
            Context app = app(context);
            wake(app);
            synchronized (Leaderboard.class) {
                SharedPreferences store = store(app);
                boolean same = next == null ? own == null : own != null && own.url.equals(next.url);
                SharedPreferences.Editor to = store.edit();
                if (!same) {
                    SharedPreferences.Editor away = shelf(app, own).edit().clear();
                    for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
                        if (!serverKey(entry.getKey())) continue;
                        copyKey(away, entry.getKey(), entry.getValue());
                        to.remove(entry.getKey());
                    }
                    away.commit();
                    for (Map.Entry<String, ?> entry : shelf(app, next).getAll().entrySet()) if (serverKey(entry.getKey())) copyKey(to, entry.getKey(), entry.getValue());
                    if (next != null) to.putBoolean("firstAsked", true);
                }
                try {
                    if (next == null) to.remove(KEY_SERVER);
                    else to.putString(KEY_SERVER, next.json().toString());
                } catch (JSONException e) {
                    return;
                }
                to.commit();
                point(next);
                idToken = null;
                idTokenUntil = 0L;
                mine = null;
                matchClock = Long.MIN_VALUE;
                skinsAt = 0L;
                synchronized (pages) {
                    pages.clear();
                }
            }
            try {
                new File(app.getFilesDir(), GameView.BOARD_MEMORY_FILE).delete();
            } catch (RuntimeException ignored) {
            }
            log(app, next == null ? "Using the official server" : "Using an own server (" + (next.open ? "no score checking" : "with a checker") + ")");
        }

        static void testServer(final String address, final String key, final Poster poster, final Callback<Boolean> callback) {
            fetchPool().execute(() -> {
                String place = cleanAddress(address), code = key == null ? "" : key.trim();
                if (place.isEmpty()) {
                    finish(poster, callback, null, "That isn't a Realtime Database address. It looks like https://your-project-default-rtdb.firebaseio.com");
                    return;
                }
                if (!code.matches("[A-Za-z0-9_-]{20,80}")) {
                    finish(poster, callback, null, "That isn't a Web API key. It's the long code that starts with AIza");
                    return;
                }
                String token = "";
                try {
                    JSONObject reply = parse(requestOnce("POST", SIGN_UP_URL + "?key=" + URLEncoder.encode(code, "UTF-8"), "{\"returnSecureToken\":true}", JSON_TYPE));
                    token = reply == null ? "" : string(reply.opt("idToken"));
                } catch (HttpError e) {
                    finish(poster, callback, null, e.body.contains("API_KEY_INVALID") || e.body.contains("API key not valid") ? "Firebase doesn't know that API key. Copy it again from Project settings"
                            : e.body.contains("ADMIN_ONLY") || e.body.contains("OPERATION_NOT_ALLOWED") || e.body.contains("CONFIGURATION_NOT_FOUND") ? "Turn on Anonymous sign-in in Firebase, under Authentication" : describe(e));
                    return;
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                    return;
                }
                boolean free = false;
                try {
                    requestOnce("GET", place + "/config.json", null, null);
                    try {
                        requestOnce("GET", place + "/free.json", null, null);
                        free = true;
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                    }
                    if (free) {
                        try {
                            requestOnce("GET", place + "/meta.json", null, null);
                            finish(poster, callback, null, "This database is open to everyone. Publish the rules file from the guide first");
                            return;
                        } catch (HttpError e) {
                            if (e.code != 401 && e.code != 403) throw e;
                        }
                    }
                    requestOnce("GET", place + "/names.json?shallow=true&auth=" + URLEncoder.encode(token, "UTF-8"), null, null);
                } catch (HttpError e) {
                    boolean shut = e.code == 401 || e.code == 403;
                    if (!shut || !e.body.contains("denied")) {
                        finish(poster, callback, null, e.code == 404 ? "No database at that address. Copy it again from Realtime Database" : shut ? "The API key and the database are from different projects" : describe(e));
                        return;
                    }
                } catch (IOException | RuntimeException e) {
                    finish(poster, callback, null, "That address didn't answer. Check it and your internet");
                    return;
                }
                try {
                    requestOnce("GET", place + "/config.json", null, null);
                } catch (HttpError e) {
                    finish(poster, callback, null, "The rules aren't published yet. Paste the rules file from the guide into Firebase");
                    return;
                } catch (IOException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                    return;
                }
                finish(poster, callback, free, null);
            });
        }

        static void checkerSeen(final Context context, final Poster poster, final Callback<Long> callback) {
            fetchPool().execute(() -> {
                try {
                    String reply = request("GET", base() + "/config/checked.json", null, null).trim();
                    finish(poster, callback, reply.matches("[0-9]{10,16}") ? Long.parseLong(reply) : 0L, null);
                } catch (IOException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static JSONObject award(JSONObject wallet, String place, long day, int score, double seconds, int flaps, boolean[] fits, int weekBest, boolean plain) throws JSONException {
            JSONObject update = new JSONObject(), daily = wallet.optJSONObject("d");
            long saved = daily == null ? Long.MIN_VALUE : number(daily.opt("d"));
            if (saved > day) return update;
            Challenges.Goal[] goals = Challenges.forDay(day);
            int mask = 0, gain = 0, newly = 0;
            int[] progress = new int[Challenges.TIERS];
            if (daily != null && saved == day) {
                String[] parts = string(daily.opt("g")).split(",");
                if (parts.length == Challenges.TIERS || parts.length == 3) {
                    for (int i = 0; i < parts.length; i++) {
                        Challenges.Goal goal = Challenges.find(parts[i]);
                        goals[i] = goal != null && goal.tier == i ? goal : null;
                    }
                }
                mask = (int) (number(daily.opt("m")) & 15L);
                for (int i = 0; i < Challenges.TIERS; i++) progress[i] = (int) Math.max(0L, number(daily.opt("p" + i)));
            }
            StringBuilder ids = new StringBuilder();
            JSONObject next = new JSONObject().put("d", day);
            for (int i = 0; i < Challenges.TIERS; i++) {
                if (i > 0) ids.append(',');
                Challenges.Goal goal = goals[i];
                ids.append(goal == null ? "" : goal.id);
                if (goal != null && (mask & 1 << i) == 0 && fits[i]) {
                    progress[i] = Challenges.advance(goal, progress[i], score, seconds, flaps, weekBest);
                    if (Challenges.done(goal, progress[i])) {
                        mask |= 1 << i;
                        newly |= 1 << i;
                        gain += Challenges.REWARD[i];
                    }
                }
                next.put("p" + i, progress[i]);
            }
            update.put(place + "d", next.put("g", ids.toString()).put("m", mask));
            long today = Challenges.streakDay(day), last = wallet.has("l") ? number(wallet.opt("l")) : Long.MIN_VALUE, streak = Math.max(0L, number(wallet.opt("s")));
            if (last != today && last != today - 1) streak = 0L;
            if ((mask & Challenges.MAIN) == Challenges.MAIN && (newly & Challenges.MAIN) != 0) {
                streak = last == today - 1 ? streak + 1 : last == today ? Math.max(1L, streak) : 1L;
                update.put(place + "s", streak).put(place + "l", today);
                gain += Challenges.bonus((int) Math.min(100000L, streak));
            }
            long extremes = Math.max(0L, number(wallet.opt("x")));
            if ((newly & 1 << Challenges.EXTREME) != 0) update.put(place + "x", ++extremes);
            JSONObject paid = wallet.optJSONObject("u");
            long spent = paid != null && number(paid.opt("d")) == today ? Math.max(0L, number(paid.opt("c"))) : 0L;
            int pay = (int) Math.max(0L, Math.min(score, Challenges.PIPE_PAY - spent));
            if (pay > 0) {
                update.put(place + "u", new JSONObject().put("d", today).put("c", spent + pay));
                gain += pay;
            }
            if (plain) {
                int week = week(now());
                JSONObject kept = wallet.optJSONObject("k");
                if (score > (kept != null && number(kept.opt("w")) == week ? number(kept.opt("s")) : 0L)) update.put(place + "k", new JSONObject().put("w", week).put("s", score));
            }
            long earned = Math.max(0L, number(wallet.opt("e")));
            if (gain > 0) pay(update, wallet, place, gain);
            earned = Math.min(Integer.MAX_VALUE, earned + gain);
            JSONObject owned = wallet.optJSONObject("o");
            StringBuilder unlocked = new StringBuilder();
            for (Shop.Item item : Shop.ITEMS) {
                if (!item.earned() || owned != null && owned.has(item.id) || !item.reached((int) Math.min(100000L, streak), (int) earned, (int) Math.min(1000000L, extremes))) continue;
                update.put(place + "o/" + item.id, true);
                if (unlocked.length() > 0) unlocked.append(',');
                unlocked.append(item.id);
            }
            JSONObject news = new JSONObject().put("t", serverTime()).put("g", gain).put("m", newly).put("ok", true);
            if (unlocked.length() > 0) news.put("u", unlocked.toString());
            return update.put(place + "n", news);
        }

        private static void pay(JSONObject update, JSONObject wallet, String place, int gain) throws JSONException {
            long balance = Math.max(0L, number(wallet.opt("b")));
            update.put(place + "b", Math.min(Challenges.MAX_BALANCE, balance + gain)).put(place + "e", Math.min(Integer.MAX_VALUE, Math.max(0L, number(wallet.opt("e"))) + gain));
        }

        private static void mark(JSONObject update, JSONObject modes, String user, int category, int score, int seconds) throws JSONException {
            JSONObject had = modes.optJSONObject("c" + category), next = had == null ? new JSONObject() : new JSONObject(had.toString());
            int week = week(now());
            boolean better = false;
            if (number(next.opt("s")) < score) {
                next.put("s", score).put("t", serverTime()).put("d", seconds).put("vn", appVersionName);
                if (tvDevice == 1) next.put("tv", true);
                better = true;
            }
            if (number(next.opt("w")) != week || number(next.opt("ws")) < score) {
                next.put("w", week).put("ws", score).put("wt", serverTime()).put("wvn", appVersionName);
                better = true;
            }
            if (better) update.put("modes/" + user + "/c" + category, next);
        }

        static void openRound(final Context context, final int score, final double seconds, final int flaps, final int category, final boolean[] fits, final int weekBest, final boolean plain, final boolean coins,
                final Poster poster, final Callback<String> callback) {
            work(context, poster, callback, "This round couldn't be saved", (token, user) -> {
                ready(app(context), store(context), token);
                JSONObject wallet = parse(request("GET", path("wallet", user, token), null, null)), modes = parse(request("GET", path("modes", user, token), null, null));
                if (wallet == null) wallet = new JSONObject();
                if (modes == null) modes = new JSONObject();
                JSONObject update = coins ? award(wallet, "wallet/" + user + "/", Challenges.day(now()), score, seconds, flaps, fits, weekBest, plain) : new JSONObject();
                int whole = (int) Math.ceil(seconds);
                mark(update, modes, user, category, score, whole);
                JSONObject all = modes.optJSONObject("all");
                if (all == null) all = new JSONObject();
                update.put("modes/" + user + "/all", new JSONObject().put("r", number(all.opt("r")) + 1).put("p", number(all.opt("p")) + score).put("f", number(all.opt("f")) + flaps).put("d", number(all.opt("d")) + whole));
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                mine = null;
                return POSTED;
            });
        }

        static void openWin(final Context context, final int birds, final Poster poster, final Callback<String> callback) {
            work(context, poster, callback, "Your win couldn't be saved", (token, user) -> {
                JSONObject wallet = parse(request("GET", path("wallet", user, token), null, null)), modes = parse(request("GET", path("modes", user, token), null, null)), update = new JSONObject();
                if (wallet == null) wallet = new JSONObject();
                JSONObject wins = modes == null ? null : modes.optJSONObject("c" + WINS);
                int week = week(now());
                long day = now() / DAY, total = wins == null ? 1L : number(wins.opt("s")) + 1L, lately = wins != null && number(wins.opt("w")) == week ? number(wins.opt("ws")) + 1L : 1L;
                update.put("modes/" + user + "/c" + WINS, new JSONObject().put("s", total).put("t", serverTime()).put("w", week).put("ws", lately).put("wt", serverTime()).put("vn", appVersionName).put("wvn", appVersionName));
                JSONObject paid = wallet.optJSONObject("mw");
                long count = paid != null && number(paid.opt("d")) == day ? Math.max(0L, number(paid.opt("c"))) : 0L;
                if (count < 10L) {
                    update.put("wallet/" + user + "/mw", new JSONObject().put("d", day).put("c", count + 1L));
                    pay(update, wallet, "wallet/" + user + "/", 20 + Math.min(30, Math.max(0, birds - 2) * 3));
                }
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                mine = null;
                return POSTED;
            });
        }

        private static List<Entry> openRows(SharedPreferences store, int category, boolean weekly, int size, int week) throws IOException, JSONException {
            String token = token(store, false), auth = "auth=" + URLEncoder.encode(token, "UTF-8");
            List<Entry> rows = new ArrayList<>();
            if (category < WINS) {
                String range = weekly ? "?orderBy=%22k%22&startAt=" + (week * WEEK_KEY + 1) + "&endAt=" + (week * WEEK_KEY + MAX_SCORE) + "&limitToLast=100" : "?orderBy=%22s%22&startAt=1&limitToLast=100";
                for (Entry entry : list(parse(request("GET", base() + "/" + (weekly ? "weekly" : "scores") + ".json" + range, null, null)), false)) {
                    if (category == NORMAL_ONLY && entry.classic || category == CLASSIC_ONLY && !entry.classic || category == TV_ONLY && !entry.tv || rows.size() >= size) continue;
                    rows.add(entry);
                }
                return rows;
            }
            JSONObject modes = parse(request("GET", base() + "/modes.json?" + auth, null, null)), people = parse(request("GET", base() + "/scores.json?orderBy=%22s%22&limitToLast=100", null, null));
            java.util.Iterator<String> users = modes == null ? null : modes.keys();
            while (users != null && users.hasNext()) {
                String user = users.next();
                JSONObject all = modes.optJSONObject(user), one = all == null ? null : all.optJSONObject("c" + category), person = people == null ? null : people.optJSONObject(user);
                if (one == null || person == null || weekly && number(one.opt("w")) != week) continue;
                Entry entry = entry(user, person, false);
                entry.score = (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt(weekly ? "ws" : "s"))));
                entry.time = number(one.opt(weekly ? "wt" : "t"));
                entry.classic = false;
                if (entry.score > 0) rows.add(entry);
            }
            Collections.sort(rows, (a, b) -> a.score != b.score ? Integer.compare(b.score, a.score) : Long.compare(a.time, b.time));
            return rows.size() > size ? new ArrayList<>(rows.subList(0, size)) : rows;
        }

        static String DATABASE_URL = OFFICIAL_URL;
        static String API_KEY = OFFICIAL_KEY;
        static String SIGN_UP_URL = "https://identitytoolkit.googleapis.com/v1/accounts:signUp";
        static String DELETE_ACCOUNT_URL = "https://identitytoolkit.googleapis.com/v1/accounts:delete";
        static String TOKEN_URL = "https://securetoken.googleapis.com/v1/token";
        static boolean allowInsecure;
        static Executor worker;
        static long retryDelayMs = 1500;

        static final int MAX_SCORE = 9999;
        static final int NAME_MAX = 16;
        static final String NAME_REFUSED = "That name isn't allowed. Pick another one";
        private static final String[] BLOCKED_ANYWHERE = {
                "fuck", "fukk", "fvck", "phuk", "phuck", "shit", "cunt", "bitch", "biatch", "nigg", "niga", "nigr", "faggot", "fagot",
                "whore", "slut", "asshole", "arsehole", "dumbass", "jackass", "dickhead", "bigdick", "cocksuck", "motherf", "penis",
                "vagina", "porn", "retard", "hitler", "nazi", "dildo", "jizz", "twat", "wanker", "bastard", "pussy", "boner",
                "blowjob", "handjob", "rimjob", "orgasm", "erection", "molest", "pedophil", "kike", "tranny", "negro", "beaner",
                "wetback", "skank", "horny", "titties", "boobies", "testicle", "scrotum", "clitoris", "killyourself", "goddam",
                "damn", "piss", "douche", "bollock", "bugger", "tosser", "kkk", "suicide", "terrorist", "stripper"};
        private static final String[] BLOCKED_WORDS = {
                "ass", "arse", "cum", "cock", "dick", "dik", "fuk", "fag", "tit", "hoe", "thot", "sex", "sexy", "rape", "raped",
                "rapist", "raping", "coon", "spic", "pedo", "cuck", "hell", "butt", "balls", "homo", "lesbo", "milf", "dilf", "pimp",
                "cracker", "nig", "wtf", "stfu", "gtfo", "lmfao", "kms", "kys", "crap", "prick", "shag", "wank", "anal", "anus",
                "semen", "nude", "nudes", "naked", "boob", "heil", "isis", "chink", "gook", "spick", "slag", "hooker", "sht", "fck", "btch"};

        static boolean nameAllowed(String name) {
            String clean = cleanName(name);
            if (clean.isEmpty()) return false;
            StringBuilder spaced = new StringBuilder();
            for (int i = 0; i < clean.length(); i++) {
                char c = clean.charAt(i);
                char before = i > 0 ? clean.charAt(i - 1) : ' ';
                boolean split = c == '_' || c == ' ' || (Character.isUpperCase(c) && Character.isLowerCase(before));
                if (split && spaced.length() > 0 && spaced.charAt(spaced.length() - 1) != ' ') spaced.append(' ');
                if (c != '_' && c != ' ') spaced.append(c);
            }
            String[] words = spaced.toString().trim().split(" ");
            StringBuilder joined = new StringBuilder();
            StringBuilder plain = new StringBuilder();
            for (String word : words) {
                String flat = flatten(word, true);
                String loose = flatten(word, false);
                if (blockedWord(flat) || blockedWord(loose)) return false;
                joined.append(flat);
                plain.append(loose);
            }
            String squashed = squash(joined.toString());
            if (blockedWord(joined.toString()) || blockedWord(squashed)) return false;
            for (String bad : BLOCKED_ANYWHERE) {
                if (joined.indexOf(bad) >= 0 || squashed.contains(bad) || plain.indexOf(bad) >= 0 || squash(plain.toString()).contains(bad)) return false;
            }
            return true;
        }

        static final int BIO_MAX = 80;
        static final String BIO_REFUSED = "That can't go on a profile. Keep it friendly, with no links or phone numbers";

        static String cleanBio(String raw) {
            if (raw == null) return "";
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < raw.length() && out.length() < BIO_MAX; i++) {
                char c = raw.charAt(i);
                if (c == '\u2019' || c == '\u2018') c = '\'';
                boolean fine = c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || " .,!?'&+:;()-".indexOf(c) >= 0;
                if (c == '\n' || c == '\t') c = ' ';
                else if (!fine) continue;
                if (c == ' ' && (out.length() == 0 || out.charAt(out.length() - 1) == ' ')) continue;
                out.append(c);
            }
            return out.toString().trim();
        }

        static boolean bioAllowed(String text) {
            String clean = cleanBio(text);
            if (!clean.equals(text)) return false;
            if (clean.isEmpty()) return true;
            String low = clean.toLowerCase(Locale.US);
            if (low.contains("www") || low.contains("http") || low.matches(".*[a-z0-9-]\\.[a-z]{2,}.*") || low.matches(".*\\bdot\\s*com\\b.*")) return false;
            int digits = 0;
            for (int i = 0; i < low.length(); i++) {
                char c = low.charAt(i);
                if (c >= '0' && c <= '9') digits++;
                else if (" -.()+".indexOf(c) < 0) digits = 0;
                if (digits >= 6) return false;
            }
            StringBuilder letters = new StringBuilder();
            for (String word : low.split("[^a-z0-9]+")) {
                if (word.isEmpty()) continue;
                String flat = flatten(word, true), loose = flatten(word, false);
                if (blockedWord(flat) || blockedWord(loose)) return false;
                String thin = squash(flat);
                for (String bad : BLOCKED_ANYWHERE) if (flat.contains(bad) || thin.contains(bad) || loose.contains(bad)) return false;
                if (word.length() == 1) {
                    letters.append(flat);
                } else {
                    if (letters.length() > 2 && spelledOut(letters.toString())) return false;
                    letters.setLength(0);
                }
            }
            return letters.length() <= 2 || !spelledOut(letters.toString());
        }

        private static boolean spelledOut(String letters) {
            if (blockedWord(letters)) return true;
            for (String bad : BLOCKED_ANYWHERE) if (letters.contains(bad) || squash(letters).contains(bad)) return true;
            for (String bad : BLOCKED_WORDS) if (bad.length() > 2 && letters.contains(bad)) return true;
            return false;
        }

        private static boolean blockedWord(String word) {
            if (word.isEmpty()) return false;
            String squashed = squash(word);
            for (String bad : BLOCKED_WORDS) {
                if (word.equals(bad) || squashed.equals(bad) || word.equals(bad + "s") || word.equals(bad + "es")) return true;
            }
            return false;
        }

        private static String flatten(String word, boolean digitsAsLetters) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < word.length(); i++) {
                char c = Character.toLowerCase(word.charAt(i));
                if (digitsAsLetters) {
                    switch (c) {
                        case '0': c = 'o'; break;
                        case '1': c = 'i'; break;
                        case '3': c = 'e'; break;
                        case '4': c = 'a'; break;
                        case '5': c = 's'; break;
                        case '7': c = 't'; break;
                        case '8': c = 'b'; break;
                        case '9': c = 'g'; break;
                        default: break;
                    }
                }
                if (c >= 'a' && c <= 'z') out.append(c);
            }
            return out.toString();
        }

        private static String squash(String text) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (out.length() == 0 || out.charAt(out.length() - 1) != c) out.append(c);
            }
            return out.toString();
        }
        static final int VIEW_ALL_TIME = 0;
        static final int VIEW_WEEKLY = 1;
        static final int VIEW_VERIFIED_ALL_TIME = 2;
        static final int VIEW_VERIFIED_WEEKLY = 3;
        static final String[] VIEW_BRANCHES = {"scores", "weekly", "vscores", "vweekly"};
        static final long BOARD_FRESH_MS = 60000L;
        static final String OLD_VERSION = "V1.5.3 or older";
        static final String COUNTS_DONE = "zt";
        static final float STANDARD_SECONDS_PER_POINT = 1.43f;
        static final float CLASSIC_SECONDS_PER_POINT = 1.25f;
        static final long WEEK_MS = 604800000L;
        static final long WEEK_START_MS = 345600000L;
        static final long WEEK_KEY = 100000L;
        static final String POSTED = "posted";
        static final String REFUSED = "refused";
        static final String CURRENT = "current";
        static final String NO_CONNECTION = "No connection. Try again later";
        static final String YOU_OFFLINE = "You're offline. Connect to the internet and try again";
        static final String SERVERS_DOWN = "Our servers aren't answering. Try again in a few minutes";
        private static Context home;

        static boolean online(Context context) {
            try {
                Context from = context == null ? home : context;
                ConnectivityManager manager = from == null ? null : (ConnectivityManager) from.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (manager == null) return true;
                NetworkInfo info = manager.getActiveNetworkInfo();
                if (info == null || !info.isConnected()) return false;
                if (Build.VERSION.SDK_INT < 23) return true;
                NetworkCapabilities able = manager.getNetworkCapabilities(manager.getActiveNetwork());
                return able == null || able.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            } catch (RuntimeException e) {
                return true;
            }
        }

        static String trouble() {
            return online(home) ? SERVERS_DOWN : YOU_OFFLINE;
        }

        static boolean troubled(String error) {
            return NO_CONNECTION.equals(error) || YOU_OFFLINE.equals(error) || SERVERS_DOWN.equals(error);
        }
        static final String NAME_TAKEN = "That name is taken";
        static final String OUTDATED = "This version is too old for the leaderboard. Update from GitHub";
        static final int MIN_VERSION = 156;
        static final int FORCE_VERSION = 160;
        static final String LATEST_URL = "https://api.github.com/repos/FlappyRecreator/FlappyB64bitAndroid/releases/latest";
        static final String RELEASES_URL = "https://github.com/FlappyRecreator/FlappyB64bitAndroid/releases/latest";
        private static final String KEY_CONFIG_MIN = "boardConfigMin";
        private static final String KEY_CONFIG_LATEST = "boardConfigLatest";
        private static final String KEY_CONFIG_NAME = "boardConfigName";
        private static final String KEY_CONFIG_AT = "boardConfigAt";
        private static final long CONFIG_EVERY_MS = 20L * 60000L;
        static final String OFFLINE = "offline";
        static final String VERIFYING = "verifying";
        static final int REPLAY_TEXT_MAX = 2500000;

        private static final String KEY_BEST = "boardBest";
        private static final String KEY_CLASSIC = "boardClassic";
        private static final String KEY_SECONDS = "boardSeconds";
        private static final String KEY_FLAPS = "boardFlaps";
        private static final String KEY_SEAL = "boardSeal";
        private static final String KEY_POSTED = "boardPosted";
        private static final String KEY_WEEK_POSTED = "boardWeekPosted";
        private static final String KEY_WEEK = "boardWeek";
        private static final String KEY_NAME = "boardName";
        private static final String KEY_NAME_SENT = "boardNameSent";
        private static final String KEY_NAME_CLAIMED = "boardNameClaimed";
        private static final String KEY_NAME_TAKEN = "boardNameTaken";
        private static final String KEY_ASKED = "boardAsked";
        private static final String KEY_UID = "boardUid";
        private static final String KEY_REFRESH = "boardRefresh";
        private static final String KEY_REPLAY_BEST = "boardReplayBest";
        private static final String KEY_REPLAY_WEEK_BEST = "boardReplayWeekBest";
        private static final String KEY_REPLAY_WEEK = "boardReplayWeek";
        private static final String JSON_TYPE = "application/json; charset=utf-8";
        private static final String FORM_TYPE = "application/x-www-form-urlencoded";
        private static final int TIMEOUT_MS = 8000;
        private static final int MAX_REPLY_BYTES = 512 * 1024;

        private static volatile String appVersionName = "";
        private static String idToken;
        private static long idTokenUntil;
        private static ExecutorService fetchPool;
        private static volatile long serverOffset;

        interface Poster {
            void post(Runnable task);
        }

        interface Callback<T> {
            void done(T value, String error);
        }

        static final class Entry {
            String uid = "";
            String name = "";
            int score;
            boolean classic;
            boolean tv;
            boolean verified;
            long time;
            String version = "";
            String[] look;
            Object lookCache;
            String handle = "";

            String now = "";
            int seconds;

            String newest() {
                return codeOf(now) > codeOf(version) ? now : version;
            }
        }

        static final class Board {
            List<Entry> allTime = new ArrayList<>();
            List<Entry> weekly = new ArrayList<>();
            List<Entry> verifiedAllTime = new ArrayList<>();
            List<Entry> verifiedWeekly = new ArrayList<>();
            Entry mineAllTime;
            Entry mineWeekly;
            Entry mineVerifiedAllTime;
            Entry mineVerifiedWeekly;
            int rankAllTime;
            int rankWeekly;
            int rankVerifiedAllTime;
            int rankVerifiedWeekly;
            boolean verifying;
            int verdictScore;
            boolean verdictOk;
            String verdictWhy = "";
            long verdictTime;
            long weekEnds;
            final boolean[] loaded = new boolean[4];
            final long[] loadedAt = new long[4];
            boolean verdictKnown;
            boolean mineMissing;

            boolean fresh(int view, long now) {
                return view >= 0 && view < 4 && loaded[view] && now - loadedAt[view] >= 0 && now - loadedAt[view] < BOARD_FRESH_MS;
            }

            void absorb(Board other, int view) {
                switch (view) {
                    case VIEW_ALL_TIME:
                        allTime = other.allTime;
                        mineAllTime = other.mineAllTime;
                        rankAllTime = other.rankAllTime;
                        break;
                    case VIEW_WEEKLY:
                        weekly = other.weekly;
                        mineWeekly = other.mineWeekly;
                        rankWeekly = other.rankWeekly;
                        break;
                    case VIEW_VERIFIED_ALL_TIME:
                        verifiedAllTime = other.verifiedAllTime;
                        mineVerifiedAllTime = other.mineVerifiedAllTime;
                        rankVerifiedAllTime = other.rankVerifiedAllTime;
                        break;
                    default:
                        verifiedWeekly = other.verifiedWeekly;
                        mineVerifiedWeekly = other.mineVerifiedWeekly;
                        rankVerifiedWeekly = other.rankVerifiedWeekly;
                        break;
                }
                if (other.verdictKnown) {
                    verdictKnown = true;
                    verifying = other.verifying;
                    verdictScore = other.verdictScore;
                    verdictOk = other.verdictOk;
                    verdictWhy = other.verdictWhy;
                    verdictTime = other.verdictTime;
                }
                if (other.weekEnds > 0) weekEnds = other.weekEnds;
                if (view >= 0 && view < 4) {
                    loaded[view] = true;
                    loadedAt[view] = other.loadedAt[view];
                }
            }
        }

        static final class Replay {
            final byte[] header;
            final int[] events;
            final int count;
            final long seed;
            final int rules;
            final int marks;

            Replay(byte[] header, int[] events, int count, long seed, int rules, int marks) {
                this.header = header;
                this.events = events;
                this.count = count;
                this.seed = seed;
                this.rules = rules;
                this.marks = marks;
            }

            String encode() throws IOException {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream(Math.max(1024, count));
                Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
                try {
                    DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(new DeflaterOutputStream(bytes, deflater, 8192), 16384));
                    out.writeInt(header.length);
                    out.write(header);
                    out.writeInt(count);
                    java.nio.ByteBuffer packed = java.nio.ByteBuffer.allocate(4 * Math.max(1, Math.min(count, 16384)));
                    for (int from = 0; from < count; from += 16384) {
                        int to = Math.min(count, from + 16384);
                        packed.clear();
                        packed.asIntBuffer().put(events, from, to - from);
                        out.write(packed.array(), 0, (to - from) * 4);
                    }
                    out.close();
                } finally {
                    deflater.end();
                }
                return Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP);
            }
        }

        static final class NameTaken extends Exception {
            private static final long serialVersionUID = 1L;

            NameTaken(String name) {
                super("The name \"" + name + "\" belongs to another player");
            }
        }

        static class HttpError extends IOException {
            private static final long serialVersionUID = 1L;
            final int code;
            final String body;

            HttpError(int code, String body) {
                super("HTTP " + code + " " + (body.length() > 160 ? body.substring(0, 160) : body));
                this.code = code;
                this.body = body;
            }
        }

        private Leaderboard() {
        }

        static boolean configured() {
            if (API_KEY == null || API_KEY.trim().isEmpty() || DATABASE_URL == null) return false;
            String address = DATABASE_URL.trim();
            return address.startsWith("https://") || (allowInsecure && address.startsWith("http://"));
        }

        static long now() {
            return System.currentTimeMillis() + serverOffset;
        }

        static int week(long time) {
            return (int) Math.floor((time - WEEK_START_MS) / (double) WEEK_MS);
        }

        static long weekEnds(int week) {
            return (week + 1L) * WEEK_MS + WEEK_START_MS;
        }

        private static String base() {
            String address = DATABASE_URL.trim();
            while (address.endsWith("/")) address = address.substring(0, address.length() - 1);
            return address;
        }

        private static SharedPreferences store(Context context) {
            if (home == null) home = context.getApplicationContext();
            if (!awake) wake(context);
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }

        private static Context app(Context context) {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            if (tvDevice < 0) {
                appVersionName = versionName(app);
                tvDevice = onTv(app) ? 1 : 0;
            }
            return app;
        }

        private static volatile int tvDevice = -1;

        static boolean onTv(Context context) {
            try {
                PackageManager manager = context.getPackageManager();
                if (manager.hasSystemFeature("android.software.leanback") || manager.hasSystemFeature("android.hardware.type.television")) return true;
                UiModeManager ui = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
                return ui != null && ui.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION;
            } catch (RuntimeException e) {
                return false;
            }
        }

        private static String text(SharedPreferences store, String key) {
            try {
                String value = store.getString(key, "");
                return value == null ? "" : value;
            } catch (ClassCastException e) {
                return "";
            }
        }

        private static int number(SharedPreferences store, String key) {
            try {
                return store.getInt(key, 0);
            } catch (ClassCastException e) {
                return 0;
            }
        }

        private static boolean yes(SharedPreferences store, String key) {
            try {
                return store.getBoolean(key, false);
            } catch (ClassCastException e) {
                return false;
            }
        }

        private static int whole(Map<String, ?> all, String key) {
            Object value = all.get(key);
            return value instanceof Integer ? (Integer) value : 0;
        }

        private static String recordSeal(SharedPreferences store, int score, boolean classic, int seconds, int flaps) {
            return scoreSeal(score, "board|" + classic + "|" + seconds + "|" + flaps, installSalt(store));
        }

        static boolean recordIntact(SharedPreferences store) {
            Map<String, ?> all = store.getAll();
            if (!all.containsKey(KEY_BEST)) return true;
            Object seal = all.get(KEY_SEAL);
            return seal instanceof String && seal.equals(recordSeal(store, whole(all, KEY_BEST),
                    Boolean.TRUE.equals(all.get(KEY_CLASSIC)), whole(all, KEY_SECONDS), whole(all, KEY_FLAPS)));
        }

        static int best(SharedPreferences store) {
            int best = number(store, KEY_BEST);
            return best > 0 && best <= MAX_SCORE && recordIntact(store) ? best : 0;
        }

        static boolean bestIsClassic(SharedPreferences store) {
            return yes(store, KEY_CLASSIC);
        }

        static int posted(SharedPreferences store) {
            return number(store, KEY_POSTED);
        }

        static int weekPosted(SharedPreferences store) {
            Map<String, ?> all = store.getAll();
            return whole(all, KEY_WEEK) == week(now()) ? whole(all, KEY_WEEK_POSTED) : 0;
        }

        static int replayBest(SharedPreferences store) {
            return number(store, KEY_REPLAY_BEST);
        }

        static int replayWeekBest(SharedPreferences store) {
            Map<String, ?> all = store.getAll();
            return whole(all, KEY_REPLAY_WEEK) == week(now()) ? whole(all, KEY_REPLAY_WEEK_BEST) : 0;
        }

        static boolean wantsReplay(SharedPreferences store, int score) {
            if (open()) return false;
            return score > 0 && score <= MAX_SCORE && (score > replayBest(store) || score > replayWeekBest(store));
        }

        static String name(SharedPreferences store) {
            return text(store, KEY_NAME);
        }

        static String uid(SharedPreferences store) {
            return text(store, KEY_UID);
        }

        static boolean nameRefused(SharedPreferences store) {
            String name = name(store);
            return !name.isEmpty() && !nameAllowed(name);
        }

        static boolean nameTaken(SharedPreferences store) {
            String name = name(store);
            return yes(store, KEY_NAME_TAKEN) || (!name.isEmpty() && !nameAllowed(name));
        }

        static String nameKey(String name) {
            return cleanName(name).toLowerCase(Locale.US).replace(' ', '_');
        }

        static boolean asked(SharedPreferences store) {
            return yes(store, KEY_ASKED);
        }

        static boolean offer(SharedPreferences store, int score, boolean classic, int seconds, int flaps) {
            if (score <= 0 || score > MAX_SCORE || score <= best(store)) return false;
            store.edit()
                    .putInt(KEY_BEST, score)
                    .putBoolean(KEY_CLASSIC, classic)
                    .putInt(KEY_SECONDS, seconds)
                    .putInt(KEY_FLAPS, flaps)
                    .putString(KEY_SEAL, recordSeal(store, score, classic, seconds, flaps))
                    .apply();
            return true;
        }

        static String cleanName(String raw) {
            if (raw == null) return "";
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < raw.length() && out.length() < NAME_MAX; i++) {
                char c = raw.charAt(i);
                boolean letter = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_';
                if (letter) out.append(c);
                else if (c == ' ' && out.length() > 0 && out.charAt(out.length() - 1) != ' ') out.append(c);
            }
            return out.toString().trim();
        }

        private static synchronized Executor worker() {
            if (worker == null) {
                worker = Executors.newSingleThreadExecutor(task -> {
                    Thread thread = new Thread(task, "Leaderboard");
                    thread.setDaemon(true);
                    thread.setPriority(Thread.MIN_PRIORITY);
                    return thread;
                });
            }
            return worker;
        }

        private static String readText(InputStream stream) throws IOException {
            try (InputStream in = stream) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    if (bytes.size() + count > MAX_REPLY_BYTES) throw new IOException("Reply too large");
                    bytes.write(buffer, 0, count);
                }
                return bytes.toString("UTF-8");
            }
        }

        private static String request(String method, String address, String body, String type) throws IOException {
            long began = SystemClock.elapsedRealtime();
            try {
                return requestOnce(method, address, body, type);
            } catch (HttpError | java.net.UnknownHostException | java.net.ConnectException | java.net.SocketTimeoutException e) {
                throw e;
            } catch (IOException e) {
                if (SystemClock.elapsedRealtime() - began > 2500L) throw e;
                return requestOnce(method, address, body, type);
            }
        }

        private static String requestOnce(String method, String address, String body, String type) throws IOException {
            if (address.startsWith(DEVICE_URL) && home != null) return Attic.answer(home, method, address, body);
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            try {
                boolean patch = "PATCH".equals(method);
                connection.setRequestMethod(patch ? "POST" : method);
                if (patch) connection.setRequestProperty("X-HTTP-Method-Override", "PATCH");
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setUseCaches(false);
                connection.setRequestProperty("Accept", "application/json");
                if (body != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", type);
                    try (OutputStream out = connection.getOutputStream()) {
                        out.write(body.getBytes("UTF-8"));
                    }
                }
                int code = connection.getResponseCode();
                long date = connection.getDate();
                if (date > 0 && address.startsWith(base())) serverOffset = date - System.currentTimeMillis();
                InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
                String reply = stream == null ? "" : readText(stream);
                if (code >= 400) throw new HttpError(code, reply);
                return reply;
            } catch (HttpError e) {
                throw e;
            } catch (IOException e) {
                connection.disconnect();
                throw e;
            }
        }

        static String BOARDS_URL = OFFICIAL_PAGES;
        static final int EVERYONE = 0;
        static final int NORMAL_ONLY = 1;
        static final int CLASSIC_ONLY = 2;
        static final int TV_ONLY = 3;
        static final int MODES = 10;
        private static final long PAGE_FRESH_MS = 60000L;
        private static final long PAGE_OLD_MS = 30L * 3600000L;
        private static final long MINE_FRESH_MS = 30L * 60000L;
        private static final int DIRECT_ROWS = 25;
        private static final String KEY_MODES = "boardModes";
        private static final String KEY_MODES_WEEK = "boardModesWeek";
        private static final Map<Integer, Page> pages = new HashMap<>();
        private static volatile Mine mine;

        private static final class Page {
            JSONObject data;
            String tag = "";
            long at = Long.MIN_VALUE / 2;
        }

        private static final class Mine {
            String user = "";
            JSONObject all, week, checkedAll, checkedWeek, modes, verdict;
            boolean waiting;
            long at;
        }

        static void forgetMine() {
            mine = null;
        }

        private static final String KEY_SENT_AT = "boardSentAt";

        private static long numberPref(SharedPreferences store, String key) {
            try {
                return store.getLong(key, 0L);
            } catch (ClassCastException e) {
                return 0L;
            }
        }

        private static Page page(int category) throws IOException, JSONException {
            Page page;
            synchronized (pages) {
                page = pages.get(category);
                if (page == null) {
                    page = new Page();
                    pages.put(category, page);
                }
            }
            synchronized (page) {
                long now = SystemClock.elapsedRealtime();
                if (now - page.at < PAGE_FRESH_MS) return page;
                if (BOARDS_URL.isEmpty()) {
                    page.at = now;
                    return page;
                }
                HttpURLConnection connection = (HttpURLConnection) new URL(BOARDS_URL + "/b" + category + ".json").openConnection();
                try {
                    connection.setConnectTimeout(TIMEOUT_MS);
                    connection.setReadTimeout(TIMEOUT_MS);
                    connection.setUseCaches(false);
                    connection.setRequestProperty("Accept", "application/json");
                    if (page.data != null && !page.tag.isEmpty()) connection.setRequestProperty("If-None-Match", page.tag);
                    int code = connection.getResponseCode();
                    InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
                    String reply = stream == null ? "" : readText(stream);
                    if (code == 200) {
                        page.data = parse(reply);
                        String tag = connection.getHeaderField("ETag");
                        page.tag = tag == null ? "" : tag;
                    } else if (code == 404) {
                        page.data = null;
                    } else if (code != 304) {
                        throw new HttpError(code, reply);
                    }
                    page.at = now;
                } catch (IOException e) {
                    connection.disconnect();
                    if (page.data == null) throw e;
                }
                return page;
            }
        }

        private static Mine mine(SharedPreferences store) throws IOException, JSONException {
            String user = uid(store);
            if (user.isEmpty()) return null;
            Mine known = mine;
            if (known != null && known.user.equals(user) && SystemClock.elapsedRealtime() - known.at < (known.waiting ? 15000L : MINE_FRESH_MS)) return known;
            String token = token(store, false);
            user = uid(store);
            Mine fresh = new Mine();
            fresh.user = user;
            Future<String> all = later(path("scores", user, token)), week = later(path("weekly", user, token));
            Future<String> checkedAll = later(path("vscores", user, token)), checkedWeek = later(path("vweekly", user, token));
            long sentAt = numberPref(store, KEY_SENT_AT);
            boolean asking = sentAt == 0L || now() - sentAt < 2L * DAY;
            Future<String> modes = later(path("modes", user, token)), verdict = asking ? later(path("verdicts", user, token)) : null;
            Future<String> waiting = asking ? later(path("replays", user, token) + "&shallow=true") : null;
            fresh.all = result(all);
            fresh.week = result(week);
            fresh.checkedAll = result(checkedAll);
            fresh.checkedWeek = result(checkedWeek);
            fresh.modes = quiet(modes);
            fresh.verdict = verdict == null ? null : quiet(verdict);
            JSONObject left = waiting == null ? null : result(waiting);
            if (left != null) left.remove("m");
            fresh.waiting = left != null && left.length() > 0;
            if (asking && !fresh.waiting && sentAt == 0L) store.edit().putLong(KEY_SENT_AT, 1L).apply();
            fresh.at = SystemClock.elapsedRealtime();
            if (open()) {
                fresh.checkedAll = fresh.all;
                fresh.checkedWeek = fresh.week;
                fresh.waiting = false;
            }
            if (!fresh.waiting) {
                int thisWeek = week(now());
                boolean current = fresh.checkedWeek != null && number(fresh.checkedWeek.opt("w")) == thisWeek;
                store.edit().putInt(KEY_REPLAY_BEST, fresh.checkedAll == null ? 0 : (int) number(fresh.checkedAll.opt("s")))
                        .putInt(KEY_REPLAY_WEEK_BEST, current ? (int) number(fresh.checkedWeek.opt("s")) : 0).putInt(KEY_REPLAY_WEEK, thisWeek)
                        .putString(KEY_MODES, fresh.modes == null ? "" : fresh.modes.toString()).apply();
            }
            mine = fresh;
            return fresh;
        }

        static int modeBest(SharedPreferences store, int category, boolean weekly) {
            try {
                String saved = text(store, KEY_MODES);
                if (saved.isEmpty()) return 0;
                JSONObject one = new JSONObject(saved).optJSONObject("c" + category);
                if (one == null || weekly && number(one.opt("w")) != week(now())) return 0;
                return (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt(weekly ? "ws" : "s"))));
            } catch (JSONException e) {
                return 0;
            }
        }

        static boolean wantsMode(SharedPreferences store, int category, int score) {
            return ready(store) && category >= MODES && score > 0 && score <= MAX_SCORE && score > modeBest(store, category, true);
        }

        static void noteMode(SharedPreferences store, int category, int score) {
            try {
                String saved = text(store, KEY_MODES);
                JSONObject modes = saved.isEmpty() ? new JSONObject() : new JSONObject(saved);
                JSONObject one = modes.optJSONObject("c" + category);
                if (one == null) one = new JSONObject();
                one.put("s", Math.max(score, number(one.opt("s"))));
                one.put("ws", Math.max(score, modeBest(store, category, true)));
                one.put("w", week(now()));
                modes.put("c" + category, one);
                store.edit().putString(KEY_MODES, modes.toString()).apply();
            } catch (JSONException ignored) {
            }
        }

        private static String versionText(Object raw) {
            String version = string(raw);
            return version.matches("[0-9][0-9A-Za-z._-]{0,15}") ? version : "";
        }

        private static String shownHandle(String raw) {
            String handle = cleanHandle(raw);
            return handle.isEmpty() || handleProblem(handle) != null ? "" : handle;
        }

        private static Entry rowEntry(JSONArray row) {
            if (row == null || row.length() < 8) return null;
            Entry entry = new Entry();
            entry.uid = string(row.opt(0));
            entry.name = cleanName(string(row.opt(1)));
            if (!entry.name.isEmpty() && !nameAllowed(entry.name)) entry.name = "Player";
            entry.score = (int) Math.max(0L, Math.min(MAX_SCORE, number(row.opt(2))));
            entry.time = number(row.opt(3));
            int flags = (int) number(row.opt(4));
            entry.classic = (flags & 1) != 0;
            entry.tv = (flags & 2) != 0;
            entry.verified = (flags & 4) != 0;
            entry.now = versionText(row.opt(6));
            entry.version = row.length() > 8 ? versionText(row.opt(8)) : entry.now;
            entry.seconds = (int) Math.max(0L, Math.min(86400L, number(row.opt(5))));
            if (row.length() > 9) entry.handle = shownHandle(string(row.opt(9)));
            String style = string(row.opt(7));
            if (!style.isEmpty()) {
                JSONObject look = new JSONObject();
                try {
                    for (String id : style.split(",")) if (!id.isEmpty()) look.put(id.substring(0, 1), id);
                } catch (JSONException ignored) {
                }
                entry.look = look(look);
            }
            return entry.uid.isEmpty() || entry.name.isEmpty() || entry.score <= 0 ? null : entry;
        }

        private static boolean thisWeeks(JSONObject raw, int week) {
            return raw != null && number(raw.opt("w")) == week;
        }

        private static Entry ownEntry(SharedPreferences store, Mine mine, int category, boolean weekly, boolean verified, int week) {
            if (mine == null || mine.all == null && mine.checkedAll == null) return null;
            Entry best = null;
            boolean free = open();
            JSONObject checked = free ? weekly ? thisWeeks(mine.week, week) ? mine.week : null : mine.all : weekly ? thisWeeks(mine.checkedWeek, week) ? mine.checkedWeek : null : mine.checkedAll;
            if (category == EVERYONE && !verified) {
                JSONObject raw = weekly ? thisWeeks(mine.week, week) ? mine.week : null : mine.all;
                if (raw != null) best = entry(mine.user, raw, false);
                if (best != null && !free && checked != null && number(checked.opt("s")) >= best.score) best.verified = true;
            } else if (checked != null) {
                Entry one = entry(mine.user, checked, !free);
                if (category == EVERYONE || category == TV_ONLY && one.tv || category == NORMAL_ONLY && !one.classic || category == CLASSIC_ONLY && one.classic) best = one;
            }
            JSONObject mode = category == EVERYONE || category == TV_ONLY || mine.modes == null ? null : mine.modes.optJSONObject("c" + category);
            if (mode != null && (!weekly || thisWeeks(mode, week))) {
                int score = (int) Math.max(0L, Math.min(MAX_SCORE, number(mode.opt(weekly ? "ws" : "s"))));
                if (best == null || score > best.score) {
                    best = new Entry();
                    best.uid = mine.user;
                    best.score = score;
                    best.time = number(mode.opt(weekly ? "wt" : "t"));
                    best.verified = !free;
                    best.classic = category == CLASSIC_ONLY;
                    best.tv = Boolean.TRUE.equals(mode.opt("tv"));
                    best.version = versionText(mode.opt(weekly ? "wvn" : "vn"));
                    if (!weekly || number(mode.opt("s")) == score) best.seconds = (int) Math.max(0L, Math.min(86400L, number(mode.opt("d"))));
                }
            }
            if (best == null || best.score <= 0) return null;
            JSONObject face = mine.all != null ? mine.all : mine.checkedAll;
            String called = cleanName(string(face.opt("n")));
            best.name = called.isEmpty() ? name(store) : called;
            if (best.name.isEmpty() || !nameAllowed(best.name)) best.name = "Player";
            String[] worn = look(face.opt("y"));
            if (worn != null || best.look == null) best.look = worn;
            return best;
        }

        static void placeOwn(List<Entry> entries, Entry own, int size) {
            if (own == null) return;
            for (int i = 0; i < entries.size(); i++) {
                Entry row = entries.get(i);
                if (!row.uid.equals(own.uid)) continue;
                if (own.score >= row.score) {
                    if (own.score == row.score) own.verified |= row.verified;
                    entries.set(i, own);
                } else {
                    row.name = own.name;
                    row.look = own.look;
                }
                java.util.Collections.sort(entries, BOARD_ORDER);
                return;
            }
            if (entries.size() >= size && own.score <= entries.get(entries.size() - 1).score) return;
            entries.add(own);
            java.util.Collections.sort(entries, BOARD_ORDER);
            while (entries.size() > size) entries.remove(entries.size() - 1);
        }

        private static final java.util.Comparator<Entry> BOARD_ORDER = (a, b) -> a.score != b.score ? Integer.compare(b.score, a.score) : Long.compare(a.time, b.time);

        static void checkVerdict(final Context context, final long since, final Poster poster, final Callback<Boolean> callback) {
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    JSONObject verdict = parse(request("GET", path("verdicts", uid(store), token(store, false)), null, null));
                    boolean judged = verdict != null && number(verdict.opt("t")) >= since;
                    if (judged) forgetMine();
                    finish(poster, callback, judged, null);
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, false, NO_CONNECTION);
                }
            });
        }

        private static String string(Object value) {
            return value instanceof String ? (String) value : "";
        }

        private static long number(Object value) {
            if (value instanceof Number) return ((Number) value).longValue();
            if (value instanceof String) {
                try {
                    return Long.parseLong((String) value);
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
            return 0;
        }

        private static JSONObject parse(String reply) throws JSONException {
            String trimmed = reply == null ? "" : reply.trim();
            return trimmed.isEmpty() || trimmed.equals("null") ? null : new JSONObject(trimmed);
        }

        private static synchronized String token(SharedPreferences store, boolean fresh) throws IOException, JSONException {
            long now = SystemClock.elapsedRealtime();
            if (!fresh && idToken != null && now < idTokenUntil && !uid(store).isEmpty()) return idToken;
            if (onDevice()) {
                if (uid(store).isEmpty()) store.edit().putString(KEY_UID, Attic.newUser()).commit();
                idToken = "device";
                idTokenUntil = Long.MAX_VALUE;
                return idToken;
            }
            String key = URLEncoder.encode(API_KEY.trim(), "UTF-8");
            String refresh = text(store, KEY_REFRESH);
            String token = "";
            String newRefresh = "";
            String user = "";
            long seconds = 0;
            if (!refresh.isEmpty()) {
                try {
                    JSONObject reply = parse(request("POST", TOKEN_URL + "?key=" + key,
                            "grant_type=refresh_token&refresh_token=" + URLEncoder.encode(refresh, "UTF-8"), FORM_TYPE));
                    if (reply != null) {
                        token = string(reply.opt("id_token"));
                        newRefresh = string(reply.opt("refresh_token"));
                        user = string(reply.opt("user_id"));
                        seconds = number(reply.opt("expires_in"));
                    }
                } catch (HttpError e) {
                    boolean gone = false;
                    for (String why : new String[] {"TOKEN_EXPIRED", "USER_NOT_FOUND", "USER_DISABLED", "INVALID_REFRESH_TOKEN"}) gone |= e.body.contains(why);
                    if (!gone) throw e;
                }
            }
            if (token.isEmpty() || user.isEmpty()) {
                JSONObject reply = parse(request("POST", SIGN_UP_URL + "?key=" + key, "{\"returnSecureToken\":true}", JSON_TYPE));
                if (reply == null) throw new IOException("Empty sign-in reply");
                token = string(reply.opt("idToken"));
                newRefresh = string(reply.opt("refreshToken"));
                user = string(reply.opt("localId"));
                seconds = number(reply.opt("expiresIn"));
                if (token.isEmpty() || user.isEmpty()) throw new IOException("Sign-in reply had no token");
            }
            SharedPreferences.Editor editor = store.edit().putString(KEY_UID, user);
            if (!newRefresh.isEmpty()) editor.putString(KEY_REFRESH, newRefresh);
            if (!user.equals(uid(store))) editor.putInt(KEY_POSTED, 0).putInt(KEY_WEEK_POSTED, 0).putInt(KEY_REPLAY_BEST, 0)
                    .putInt(KEY_REPLAY_WEEK_BEST, 0).remove(KEY_NAME_SENT).remove(KEY_NAME_CLAIMED).remove(KEY_HANDLE).remove(KEY_CHECKED_IN);
            editor.apply();
            idToken = token;
            idTokenUntil = now + Math.max(60L, seconds - 120L) * 1000L;
            return token;
        }

        private static String path(String branch, String user, String token) throws IOException {
            return base() + "/" + branch + "/" + URLEncoder.encode(user, "UTF-8") + ".json?auth=" + URLEncoder.encode(token, "UTF-8");
        }

        private static JSONObject serverTime() throws JSONException {
            return new JSONObject().put(".sv", "timestamp");
        }

        private static JSONObject scoreEntry(String name, int score, boolean classic, int seconds, int flaps, int paused, int version, long time)
                throws JSONException {
            JSONObject entry = new JSONObject();
            entry.put("n", name);
            entry.put("s", score);
            entry.put("c", classic);
            entry.put("d", seconds);
            entry.put("f", flaps);
            entry.put("p", paused);
            entry.put("v", version);
            if (!appVersionName.isEmpty()) entry.put("vn", appVersionName);
            if (tvDevice == 1) entry.put("tv", true);
            if (time > 0) entry.put("t", time);
            else entry.put("t", serverTime());
            return entry;
        }

        private static JSONObject copyWithName(JSONObject existing, String name) throws JSONException {
            JSONObject entry = new JSONObject();
            java.util.Iterator<String> keys = existing.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                entry.put(key, existing.opt(key));
            }
            entry.put("n", name);
            return entry;
        }

        static String versionName(Context context) {
            try {
                String name = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
                String clean = name == null ? "" : name.trim();
                if (clean.startsWith("v") || clean.startsWith("V")) clean = clean.substring(1);
                return clean.matches("[0-9][0-9A-Za-z._-]{0,15}") ? clean : "";
            } catch (Exception e) {
                return "";
            }
        }

        private static volatile int appVersionCode = -1;

        private static int versionCode(Context context) {
            int known = appVersionCode;
            if (known >= 0) return known;
            try {
                android.content.pm.PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
                known = Math.max(info.versionCode, codeOf(info.versionName));
            } catch (Exception e) {
                known = 0;
            }
            appVersionCode = known;
            return known;
        }

        static int codeOf(String name) {
            if (name == null) return 0;
            String clean = name.trim();
            if (clean.startsWith("v") || clean.startsWith("V")) clean = clean.substring(1);
            if (!clean.matches("[0-9]{1,3}\\.[0-9]\\.[0-9]([^0-9].*)?")) return 0;
            String[] parts = clean.split("\\.");
            return Integer.parseInt(parts[0]) * 100 + Integer.parseInt(parts[1]) * 10 + (parts[2].charAt(0) - '0');
        }

        static int requiredVersion(SharedPreferences store) {
            return Math.max(MIN_VERSION, store.getInt(KEY_CONFIG_MIN, 0));
        }

        static boolean outdated(Context context) {
            int code = versionCode(app(context));
            return code > 0 && code < requiredVersion(store(context));
        }

        static String newerVersion(Context context) {
            SharedPreferences store = store(context);
            int latest = store.getInt(KEY_CONFIG_LATEST, 0);
            String name = store.getString(KEY_CONFIG_NAME, "");
            return latest > versionCode(app(context)) && name != null && !name.isEmpty() ? name : null;
        }

        static void fetchConfig(final Context context, final Poster poster, final Runnable done) {
            if (!configured()) return;
            final SharedPreferences store = store(context);
            final long wall = System.currentTimeMillis();
            long last = store.getLong(KEY_CONFIG_AT, 0L);
            boolean soon = store.getInt(KEY_CONFIG_LATEST, 0) < Math.max(FORCE_VERSION, versionCode(app(context))) || dropAwaited(store, versionCode(app(context)));
            if (onDevice()) {
                if (last > 0L && wall - last >= 0L && wall - last < 12L * 3600000L) return;
                store.edit().putLong(KEY_CONFIG_AT, wall).apply();
                fetchPool().execute(() -> {
                    readWord(store, false);
                    try {
                        requestOnce("GET", OFFICIAL_URL + "/config.json", null, null);
                        if (!yes(store, KEY_ONLINE_BACK)) store.edit().putBoolean(KEY_ONLINE_BACK, true).apply();
                    } catch (IOException | RuntimeException e) {
                        if (yes(store, KEY_ONLINE_BACK)) store.edit().remove(KEY_ONLINE_BACK).apply();
                    }
                    if (done != null) poster.post(done);
                });
                return;
            }
            if (last > 0L && wall - last >= 0L && wall - last < (soon ? 90000L : CONFIG_EVERY_MS)) return;
            fetchPool().execute(() -> {
                try {
                    JSONObject config = parse(request("GET", base() + "/config.json", null, null));
                    SharedPreferences.Editor editor = store.edit().putLong(KEY_CONFIG_AT, wall);
                    if (config == null) {
                        editor.remove(KEY_CONFIG_MIN).remove(KEY_CONFIG_LATEST).remove(KEY_CONFIG_NAME);
                    } else {
                        editor.putInt(KEY_CONFIG_MIN, (int) Math.max(0L, Math.min(100000L, number(config.opt("min")))));
                        editor.putInt(KEY_CONFIG_LATEST, (int) Math.max(0L, Math.min(100000L, number(config.opt("latest")))));
                        String name = string(config.opt("name"));
                        editor.putString(KEY_CONFIG_NAME, name.length() > 12 ? name.substring(0, 12) : name);
                        editor.putInt(KEY_FIRST_GIVEN, (int) Math.max(0L, Math.min(100000L, number(config.opt("first")))));
                        JSONObject drops = config.optJSONObject("drops");
                        for (Shop.Drop drop : Shop.DROPS) {
                            if (drops != null && drops.has(drop.claim)) editor.putInt(KEY_DROP_GIVEN + drop.claim, (int) Math.max(0L, Math.min(100000L, number(drops.opt(drop.claim)))));
                            else editor.remove(KEY_DROP_GIVEN + drop.claim);
                        }
                    }
                    editor.apply();
                    if (own == null) {
                        answered(store);
                        readWord(store, false);
                        long copied = System.currentTimeMillis() - numberPref(store, KEY_WALLET_COPIED);
                        if (copied < 0L || copied > 20L * 3600000L) {
                            try {
                                copyWallet(store);
                            } catch (IOException | JSONException | RuntimeException ignored) {
                            }
                        }
                    }
                    if (done != null) poster.post(done);
                } catch (IOException | JSONException | RuntimeException e) {
                    if (own != null) return;
                    int code = e instanceof HttpError ? ((HttpError) e).code : 0;
                    if (code != 401 && code != 403 && code != 429) silent(app(context), store);
                    readWord(store, true);
                    if (done != null) poster.post(done);
                }
            });
        }

        private static String nameOwner(String key) throws IOException {
            String reply = request("GET", base() + "/names/" + URLEncoder.encode(key, "UTF-8") + ".json", null, null).trim();
            if (reply.isEmpty() || reply.equals("null")) return null;
            return reply.startsWith("\"") && reply.endsWith("\"") && reply.length() >= 2 ? reply.substring(1, reply.length() - 1) : reply;
        }

        private static final String[] NAME_STARTS = {"Swift", "Sunny", "Happy", "Brave", "Jolly", "Quick", "Calm", "Bright",
                "Cozy", "Rapid", "Zippy", "Mellow", "Golden", "Silver", "Rusty", "Misty", "Breezy", "Snowy", "Stormy", "Minty", "Peachy",
                "Clever", "Gentle", "Bouncy", "Speedy", "Turbo", "Pixel", "Retro", "Cosmic", "Fluffy", "Chirpy", "Bold", "Royal", "Kind",
                "Cloudy", "Fuzzy", "Peppy", "Sleepy", "Cheery", "Mighty"};
        private static final String[] NAME_ENDS = {"Wing", "Robin", "Finch", "Heron", "Falcon", "Eagle", "Hawk", "Sparrow", "Puffin", "Penguin",
                "Toucan", "Parrot", "Pigeon", "Wren", "Crane", "Stork", "Otter", "Panda", "Fox", "Tiger", "Koala", "Bunny", "Turtle",
                "Flyer", "Glider", "Pilot", "Feather", "Breeze", "Comet", "River", "Maple", "Pebble", "Mango", "Waffle", "Pickle",
                "Biscuit", "Noodle", "Flapper", "Beak", "Kite"};
        private static final Random nameDice = new Random();

        static String madeUpName(int digits) {
            for (int tries = 0; tries < 60; tries++) {
                String name;
                synchronized (nameDice) {
                    StringBuilder text = new StringBuilder(NAME_STARTS[nameDice.nextInt(NAME_STARTS.length)]);
                    text.append(NAME_ENDS[nameDice.nextInt(NAME_ENDS.length)]);
                    for (int i = 0; i < digits; i++) text.append((char) ('0' + (i == 0 ? 1 + nameDice.nextInt(9) : nameDice.nextInt(10))));
                    name = text.toString();
                }
                if (name.length() <= NAME_MAX && nameAllowed(name)) return name;
            }
            return "Bird" + (100000 + nameDice.nextInt(900000));
        }

        static void freeName(final Poster poster, final Callback<String> callback) {
            if (!configured()) {
                finish(poster, callback, madeUpName(3), null);
                return;
            }
            worker().execute(() -> {
                try {
                    for (int tries = 0; tries < 6; tries++) {
                        String name = madeUpName(tries < 3 ? 2 : 4);
                        if (nameOwner(nameKey(name)) != null) continue;
                        finish(poster, callback, name, null);
                        return;
                    }
                } catch (IOException | RuntimeException ignored) {
                }
                finish(poster, callback, madeUpName(4), OFFLINE);
            });
        }

        private static void claimName(SharedPreferences store, String token, String name) throws IOException, JSONException, NameTaken {
            String key = nameKey(name), user = uid(store), owner = nameOwner(key);
            if (owner != null && !owner.equals(user)) throw new NameTaken(name);
            String before = string(new JSONArray("[" + request("GET", spot("scores/" + user + "/n", token), null, null) + "]").opt(0));
            boolean change = !before.isEmpty() && !before.equals(name);
            if (owner != null && !change) return;
            JSONObject update = new JSONObject();
            if (owner == null) update.put("names/" + key, user);
            if (change && nameAllowed(before)) {
                JSONObject past = null;
                try {
                    past = parse(request("GET", spot("renames/" + user, token), null, null));
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403) throw e;
                }
                long latest = past == null ? 0L : number(past.opt("a")), older = past == null ? 0L : number(past.opt("b")), left = older + 7L * DAY - now();
                if (older > 0L && left > 0L) throw new NameWait(left);
                JSONObject note = new JSONObject().put("a", serverTime());
                if (latest > 0L) note.put("b", latest);
                update.put("renames/" + user, note);
            }
            if (update.length() == 0) return;
            for (int tries = 0; ; tries++) {
                try {
                    request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                    return;
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403) throw e;
                    String now = nameOwner(key);
                    if (now != null && !now.equals(user)) throw new NameTaken(name);
                    if (tries > 0 || !update.has("renames/" + user) || owner != null) {
                        if (owner != null) return;
                        throw e;
                    }
                    update.remove("renames/" + user);
                }
            }
        }

        private static JSONObject ensureEntry(Context context, SharedPreferences store, String token) throws IOException, JSONException, NameTaken {
            return ensureEntry(context, store, token, name(store));
        }

        private static JSONObject ensureEntry(Context context, SharedPreferences store, String token, String name)
                throws IOException, JSONException, NameTaken {
            String user = uid(store);
            String key = nameKey(name);
            String claimed = text(store, KEY_NAME_CLAIMED);
            try {
                claimName(store, token, name);
            } catch (NameTaken taken) {
                if (name.equals(name(store))) store.edit().putBoolean(KEY_NAME_TAKEN, true).apply();
                throw taken;
            } catch (NameWait wait) {
                String kept = text(store, KEY_NAME_SENT);
                if (name.equals(name(store)) && !kept.isEmpty() && !kept.equals(name)) store.edit().putString(KEY_NAME, kept).apply();
                throw wait;
            }
            JSONObject existing = parse(request("GET", path("scores", user, token), null, null));
            if (existing == null) {
                JSONObject fresh = scoreEntry(name, 0, false, 0, 0, 0, versionCode(context), 0);
                request("PUT", path("scores", user, token), fresh.toString(), JSON_TYPE);
                existing = parse(request("GET", path("scores", user, token), null, null));
                if (existing == null) throw new IOException("Entry was not saved");
            } else if (!name.equals(string(existing.opt("n")))) {
                existing = copyWithName(existing, name);
                request("PUT", path("scores", user, token).replace(".json?", "/n.json?"), JSONObject.quote(name), JSON_TYPE);
                JSONObject weekly = parse(request("GET", path("weekly", user, token), null, null));
                for (String branch : new String[] {"weekly", "vscores", "vweekly"}) {
                    if (branch.equals("weekly") && weekly == null) continue;
                    try {
                        request("PUT", base() + "/" + branch + "/" + URLEncoder.encode(user, "UTF-8") + "/n.json?auth="
                                + URLEncoder.encode(token, "UTF-8"), JSONObject.quote(name), JSON_TYPE);
                    } catch (HttpError ignored) {
                    }
                }
                touch(user, token);
                forgetMine();
            }
            if (!claimed.isEmpty() && !claimed.equals(key)) {
                try {
                    request("DELETE", path("names", claimed, token), null, null);
                } catch (IOException ignored) {
                }
            }
            store.edit().putString(KEY_NAME_SENT, name).putString(KEY_NAME_CLAIMED, key).putString(KEY_NAME, name)
                    .putBoolean(KEY_NAME_TAKEN, false).putInt(KEY_POSTED, (int) number(existing.opt("s"))).apply();
            return existing;
        }

        static final class NameWait extends HttpError {
            private static final long serialVersionUID = 1L;

            NameWait(long left) {
                super(409, left <= 0L ? "You can change your name twice a week" : "You can change your name twice a week. Next time: " + (left > 2L * DAY ? "in " + (left + DAY - 1L) / DAY + " days" : left > 2L * 3600000L ? "in " + (left + 3599999L) / 3600000L + " hours" : "in an hour or two"));
            }
        }

        private static String describe(Exception error) {
            if (error instanceof NameWait) return ((NameWait) error).body;
            if (error instanceof HttpError) {
                HttpError http = (HttpError) error;
                if (http.code == 401 || http.code == 403) return "The leaderboard refused the request";
                if (http.code == 402 || http.code == 404 || http.code == 423 || http.code == 429 || http.code >= 500) return SERVERS_DOWN;
                if (http.code == 400) return "The leaderboard is not set up correctly";
                return "Leaderboard error " + http.code;
            }
            if (error instanceof IOException) return NO_CONNECTION;
            return "The leaderboard sent something unexpected";
        }

        private static void log(Context context, String message) {
            ActivityLog.add(context, "BOARD", message);
        }

        private static <T> void finish(Poster poster, final Callback<T> callback, final T value, final String error) {
            if (callback == null) return;
            final String said = NO_CONNECTION.equals(error) ? trouble() : error;
            Runnable task = () -> callback.done(value, said);
            if (poster != null) poster.post(task);
            else task.run();
        }

        private static boolean ready(SharedPreferences store) {
            return configured() && !name(store).isEmpty();
        }

        static void setName(final Context context, String rawName, final Poster poster, final Callback<String> callback) {
            final String name = cleanName(rawName);
            if (name.isEmpty()) {
                finish(poster, callback, null, "Use at least one letter or number");
                return;
            }
            if (!nameAllowed(name)) {
                finish(poster, callback, null, NAME_REFUSED);
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            if (!configured()) {
                store.edit().putString(KEY_NAME, name).putBoolean(KEY_ASKED, true).putBoolean(KEY_NAME_TAKEN, false).apply();
                log(app, "Leaderboard name set to \"" + name + "\"");
                finish(poster, callback, CURRENT, null);
                return;
            }
            worker().execute(() -> {
                try {
                    try {
                        ensureEntry(app, store, token(store, false), name);
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        ensureEntry(app, store, token(store, true), name);
                    }
                    store.edit().putBoolean(KEY_ASKED, true).apply();
                    log(app, "Leaderboard name set to \"" + name + "\"");
                    finish(poster, callback, CURRENT, null);
                } catch (NameTaken e) {
                    log(app, "Leaderboard name \"" + name + "\" is taken");
                    finish(poster, callback, null, NAME_TAKEN);
                } catch (HttpError e) {
                    log(app, "Saving the leaderboard name failed: " + e);
                    finish(poster, callback, null, describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    store.edit().putString(KEY_NAME, name).putBoolean(KEY_ASKED, true).putBoolean(KEY_NAME_TAKEN, false).apply();
                    log(app, "Leaderboard name \"" + name + "\" saved on this device; it will be checked when you're online (" + e + ")");
                    finish(poster, callback, OFFLINE, null);
                }
            });
        }

        static String keepName(Context context, String rawName) {
            String name = cleanName(rawName);
            if (name.isEmpty()) return "Use at least one letter or number";
            if (!nameAllowed(name)) return NAME_REFUSED;
            store(context).edit().putString(KEY_NAME, name).putBoolean(KEY_ASKED, true).putBoolean(KEY_NAME_TAKEN, false).apply();
            log(app(context), "Leaderboard name \"" + name + "\" saved on this device; it will be checked when you're online");
            return null;
        }

        static void reach(final Poster poster, final Callback<Boolean> callback) {
            if (!configured() || onDevice()) {
                finish(poster, callback, true, null);
                return;
            }
            new Thread(() -> {
                boolean there = false;
                HttpURLConnection connection = null;
                try {
                    connection = (HttpURLConnection) new URL(base() + "/config/min.json").openConnection();
                    connection.setConnectTimeout(REACH_MS);
                    connection.setReadTimeout(REACH_MS);
                    connection.setUseCaches(false);
                    String said = connection.getResponseCode() == 200 ? readText(connection.getInputStream()).trim() : "";
                    there = said.equals("null") || said.matches("[0-9]{1,9}([.][0-9]+)?");
                } catch (IOException | RuntimeException ignored) {
                } finally {
                    if (connection != null) connection.disconnect();
                }
                finish(poster, callback, there, null);
            }, "reach").start();
        }

        private static final int REACH_MS = 4000;

        static void join(Context context, String rawName, Poster poster, Callback<String> callback) {
            setName(context, rawName, poster, callback);
        }

        static void markAsked(Context context) {
            store(context).edit().putBoolean(KEY_ASKED, true).apply();
        }

        static final long SESSION_LATE_NS = 2500000000L;
        private static final Set<Long> brokenSeeds = new LinkedHashSet<>();
        private static final java.util.concurrent.atomic.AtomicInteger heartbeatsWaiting = new java.util.concurrent.atomic.AtomicInteger();

        static boolean heartbeatBusy() {
            return heartbeatsWaiting.get() > 0;
        }

        private static void breakRound(long seed) {
            synchronized (brokenSeeds) {
                brokenSeeds.add(seed);
                if (brokenSeeds.size() > 16) {
                    Iterator<Long> oldest = brokenSeeds.iterator();
                    oldest.next();
                    oldest.remove();
                }
            }
        }

        static boolean roundBroken(long seed) {
            synchronized (brokenSeeds) {
                return brokenSeeds.contains(seed);
            }
        }

        static void heartbeat(final Context context, final long seed, final int index, final int kind, final String code) {
            final SharedPreferences store = store(context);
            if (!configured() || roundBroken(seed)) {
                breakRound(seed);
                return;
            }
            heartbeatsWaiting.incrementAndGet();
            worker().execute(() -> {
                try {
                    if (roundBroken(seed)) return;
                    JSONObject mark = new JSONObject().put("c", code).put("m", kind).put("t", serverTime());
                    String body = new JSONObject().put("h/" + index, mark).toString();
                    String token = token(store, false);
                    String place = base() + "/sessions/" + URLEncoder.encode(uid(store), "UTF-8") + ".json?print=silent&auth=";
                    try {
                        request("PATCH", place + URLEncoder.encode(token, "UTF-8"), body, JSON_TYPE);
                    } catch (HttpError e) {
                        if (e.code != 401) throw e;
                        token = token(store, true);
                        request("PATCH", place + URLEncoder.encode(token, "UTF-8"), body, JSON_TYPE);
                    }
                } catch (IOException | JSONException | RuntimeException e) {
                    breakRound(seed);
                } finally {
                    heartbeatsWaiting.decrementAndGet();
                }
            });
        }

        static void startSession(final Context context, final long seed) {
            startSession(context, seed, false);
        }

        static void startSession(final Context context, final long seed, final boolean anyone) {
            final SharedPreferences store = store(context);
            if (!(anyone ? configured() : ready(store)) || outdated(context)) {
                breakRound(seed);
                return;
            }
            final Context app = app(context);
            final long asked = System.nanoTime();
            worker().execute(() -> {
                if (System.nanoTime() - asked > SESSION_LATE_NS) {
                    breakRound(seed);
                    log(app, "A round started while the last run was still uploading, so it can't be checked");
                    return;
                }
                try {
                    String token = token(store, false);
                    if (!name(store).isEmpty() && !name(store).equals(text(store, KEY_NAME_SENT))) {
                        try {
                            ensureEntry(app, store, token);
                        } catch (NameTaken e) {
                            if (!anyone) throw e;
                        }
                    }
                    String session = new JSONObject().put("t", serverTime()).put("r", Long.toString(seed)).toString();
                    try {
                        request("PUT", path("sessions", uid(store), token) + "&print=silent", session, JSON_TYPE);
                    } catch (HttpError e) {
                        if (e.code != 401) throw e;
                        token = token(store, true);
                        request("PUT", path("sessions", uid(store), token) + "&print=silent", session, JSON_TYPE);
                    }
                } catch (NameTaken e) {
                    breakRound(seed);
                    log(app, "Leaderboard round not started: " + e.getMessage());
                } catch (IOException | JSONException | RuntimeException e) {
                    breakRound(seed);
                    if (e instanceof HttpError) log(app, "Starting a leaderboard round failed: " + e);
                }
            });
        }

        static void submit(final Context context, final int score, final boolean classic, final int seconds, final int flaps,
                final int paused, final Replay replay, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            boolean wanted = replay != null && wantsReplay(store, score);
            if (ready(store) && score > 0 && outdated(context)) {
                finish(poster, callback, REFUSED, OUTDATED);
                return;
            }
            if (!ready(store) || score <= 0 || score > MAX_SCORE || (score <= posted(store) && score <= weekPosted(store) && !wanted)) {
                finish(poster, callback, CURRENT, null);
                return;
            }
            final Context app = app(context);
            worker().execute(() -> {
                IOException lastError = null;
                for (int attempt = 0; attempt < 3; attempt++) {
                    if (attempt > 0) {
                        try {
                            Thread.sleep(retryDelayMs * attempt);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    try {
                        String status = post(app, store, score, classic, seconds, flaps, paused, replay);
                        if (!CURRENT.equals(status)) forgetMine();
                        finish(poster, callback, status, null);
                        return;
                    } catch (NameTaken e) {
                        log(app, "Score " + score + " was not posted: " + e.getMessage());
                        finish(poster, callback, REFUSED, NAME_TAKEN);
                        return;
                    } catch (HttpError e) {
                        String why = e.code == 401 || e.code == 403 ? "the server refused it" : "error " + e.code;
                        if (e.code == 401 || e.code == 403) store.edit().remove(KEY_NAME_SENT).remove(KEY_NAME_CLAIMED).apply();
                        log(app, "Score " + score + " was not posted: " + why + " (" + e.getMessage() + ")");
                        finish(poster, callback, REFUSED, describe(e));
                        return;
                    } catch (IOException e) {
                        lastError = e;
                    } catch (JSONException | RuntimeException e) {
                        log(app, "Posting score " + score + " failed: " + e);
                        finish(poster, callback, null, describe(e));
                        return;
                    }
                }
                log(app, "Score " + score + " could not be posted, no connection" + (lastError != null ? " (" + lastError.getMessage() + ")" : ""));
                finish(poster, callback, null, NO_CONNECTION);
            });
        }

        private static String post(Context app, SharedPreferences store, int score, boolean classic, int seconds, int flaps, int paused,
                Replay replay) throws IOException, JSONException, NameTaken {
            String token = token(store, false);
            String user = uid(store);
            JSONObject current = ensureEntry(app, store, token);
            JSONObject weekly = parse(request("GET", path("weekly", user, token), null, null));
            int thisWeek = week(now());
            int allTime = (int) number(current.opt("s"));
            int weekScore = weekly != null && number(weekly.opt("w")) == thisWeek ? (int) number(weekly.opt("s")) : 0;
            store.edit().putInt(KEY_WEEK, thisWeek).putInt(KEY_WEEK_POSTED, weekScore).apply();
            JSONObject update = new JSONObject();
            int version = versionCode(app);
            String name = name(store);
            if (score > allTime) {
                update.put("scores/" + user, scoreEntry(name, score, classic, seconds, flaps, paused, version, 0));
            }
            if (score > weekScore) {
                JSONObject entry = scoreEntry(name, score, classic, seconds, flaps, paused, version, 0);
                entry.put("w", thisWeek);
                entry.put("k", thisWeek * WEEK_KEY + score);
                update.put("weekly/" + user, entry);
            }
            String status = CURRENT;
            if (update.length() > 0) {
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                SharedPreferences.Editor editor = store.edit().putInt(KEY_WEEK, thisWeek).putInt(KEY_WEEK_POSTED, Math.max(score, weekScore));
                if (score > allTime) editor.putInt(KEY_POSTED, score);
                editor.apply();
                log(app, "Score " + score + " posted to the " + (score > allTime ? "all-time and weekly" : "weekly") + " leaderboard"
                        + (classic ? " (Classic)" : ""));
                status = POSTED;
                final String styleToken = token;
                fetchPool().execute(() -> styleEntries(store, styleToken));
            }
            if (replay != null && wantsReplay(store, score) && sendReplay(app, store, token, score, classic, replay, version)) {
                status = VERIFYING;
            }
            return status;
        }

        private static JSONObject runEntry(Context app, SharedPreferences store, String token, int score, boolean classic, Replay replay,
                int version, String what) throws IOException, JSONException {
            String user = uid(store);
            JSONObject session = parse(request("GET", path("sessions", user, token), null, null));
            String seed = Long.toString(replay.seed);
            String label = what.substring(0, 1).toUpperCase(Locale.US) + what.substring(1);
            if (session == null || !seed.equals(string(session.opt("r"))) || number(session.opt("t")) <= 0) {
                log(app, label + " was not sent for verification: its round was not registered with the leaderboard");
                return null;
            }
            JSONObject stamps = new JSONObject();
            Object marks = session.opt("h");
            for (int i = 0; i < replay.marks; i++) {
                Object one = marks instanceof JSONArray ? ((JSONArray) marks).opt(i)
                        : marks instanceof JSONObject ? ((JSONObject) marks).opt(String.valueOf(i)) : null;
                if (!(one instanceof JSONObject) || roundBroken(replay.seed)) {
                    log(app, label + " was not sent for verification: the connection dropped during the round, so its timing can't be confirmed");
                    return null;
                }
                JSONObject copy = new JSONObject();
                copy.put("c", ((JSONObject) one).opt("c"));
                copy.put("m", ((JSONObject) one).opt("m"));
                copy.put("t", ((JSONObject) one).opt("t"));
                stamps.put(String.valueOf(i), copy);
            }
            if (replay.marks == 0) {
                log(app, label + " was not sent for verification: it has no timing marks");
                return null;
            }
            String data = replay.encode();
            if (data.length() > REPLAY_TEXT_MAX) {
                log(app, label + " was too long to send for verification");
                return null;
            }
            JSONObject entry = new JSONObject();
            entry.put("s", score);
            entry.put("c", classic);
            entry.put("r", seed);
            entry.put("st", number(session.opt("t")));
            entry.put("t", serverTime());
            entry.put("w", week(now()));
            entry.put("v", version);
            if (!appVersionName.isEmpty()) entry.put("vn", appVersionName);
            if (tvDevice == 1) entry.put("tv", true);
            entry.put("rv", replay.rules);
            entry.put("h", stamps);
            entry.put("d", data);
            return entry;
        }

        private static boolean sendReplay(Context app, SharedPreferences store, String token, int score, boolean classic, Replay replay,
                int version) throws IOException, JSONException {
            String user = uid(store);
            JSONObject entry = runEntry(app, store, token, score, classic, replay, version, "run of " + score);
            if (entry == null) return false;
            String data = string(entry.opt("d"));
            int thisWeek = (int) number(entry.opt("w"));
            boolean allTime = score > replayBest(store);
            String slot = allTime ? "a" : "w";
            String place = base() + "/replays/" + URLEncoder.encode(user, "UTF-8") + "/" + slot;
            String auth = "auth=" + URLEncoder.encode(token, "UTF-8");
            long started = number(entry.opt("st"));
            try {
                request("PUT", place + ".json?print=silent&" + auth, entry.toString(), JSON_TYPE);
            } catch (HttpError e) {
                if (e.code != 401 && e.code != 403) throw e;
                if (!String.valueOf(started).equals(request("GET", place + "/st.json?" + auth, null, null).trim())) {
                    log(app, "Run of " + score + " was not accepted for verification (" + e.getMessage() + ")");
                    return false;
                }
            }
            try {
                request("PUT", base() + "/ping.json?print=silent&" + auth, serverTime().toString(), JSON_TYPE);
            } catch (IOException ignored) {
            }
            SharedPreferences.Editor editor = store.edit().putLong(KEY_SENT_AT, now()).putInt(KEY_REPLAY_WEEK, thisWeek)
                    .putInt(KEY_REPLAY_WEEK_BEST, Math.max(score, replayWeekBest(store)));
            if (allTime) editor.putInt(KEY_REPLAY_BEST, score);
            editor.apply();
            log(app, "Run of " + score + " sent for verification (" + (data.length() / 1024 + 1) + " KB)");
            return true;
        }

        private static Entry entry(String key, JSONObject raw, boolean verified) {
            Entry entry = new Entry();
            entry.uid = key;
            entry.name = cleanName(string(raw.opt("n")));
            if (!entry.name.isEmpty() && !nameAllowed(entry.name)) entry.name = "Player";
            entry.score = (int) Math.max(0L, Math.min(MAX_SCORE, number(raw.opt("s"))));
            entry.classic = Boolean.TRUE.equals(raw.opt("c"));
            entry.tv = Boolean.TRUE.equals(raw.opt("tv"));
            entry.time = number(raw.opt("t"));
            entry.verified = verified || (entry.score > 0 && raw.has("vs") && number(raw.opt("vs")) == entry.score);
            entry.version = versionText(raw.opt("vn"));
            entry.seconds = (int) Math.max(0L, Math.min(86400L, number(raw.opt("d"))));
            entry.look = look(raw.opt("y"));
            return entry;
        }

        static final String STYLE_KINDS = Shop.KINDS;

        static String[] look(Object raw) {
            if (!(raw instanceof JSONObject)) return null;
            JSONObject style = (JSONObject) raw;
            String[] ids = new String[STYLE_KINDS.length()];
            boolean any = false;
            for (int i = 0; i < ids.length; i++) {
                String id = string(style.opt(String.valueOf(STYLE_KINDS.charAt(i))));
                if (id.length() >= 3 && id.length() <= 24 && id.charAt(0) == STYLE_KINDS.charAt(i) && id.matches("[a-z]_[a-z0-9]{1,22}")) {
                    ids[i] = id;
                    any = true;
                }
            }
            return any ? ids : null;
        }

        static JSONObject boardStyle(JSONObject style) throws JSONException {
            JSONObject trimmed = new JSONObject();
            for (int i = 0; i < Shop.BOARD_KINDS.length(); i++) {
                String kind = String.valueOf(Shop.BOARD_KINDS.charAt(i));
                if (style.has(kind)) trimmed.put(kind, style.opt(kind));
            }
            return trimmed;
        }

        static JSONObject styleJson(String[] ids) throws JSONException {
            JSONObject style = new JSONObject();
            if (ids == null) return style;
            for (int i = 0; i < STYLE_KINDS.length() && i < ids.length; i++) {
                if (ids[i] != null && !ids[i].isEmpty()) style.put(String.valueOf(STYLE_KINDS.charAt(i)), ids[i]);
            }
            return style;
        }

        private static final String KEY_BIRD_LOOK = "birdLook";
        private static final String KEY_BIRD_SEAL = "birdLookSeal";

        static String[] birdLook(Context context) {
            String[] look = new String[STYLE_KINDS.length()];
            SharedPreferences store = store(context);
            String saved = text(store, KEY_BIRD_LOOK);
            if (saved.isEmpty() || !text(store, KEY_BIRD_SEAL).equals(scoreSeal(saved.length(), "bird|" + saved, installSalt(store)))) return look;
            for (String id : saved.split(",")) {
                Shop.Item item = Shop.item(id);
                if (item != null && item.inGame()) look[item.kind] = id;
            }
            return look;
        }

        static void keepBirdLook(Context context, String[] style) {
            StringBuilder ids = new StringBuilder();
            for (int i = Shop.SKIN; i < style.length; i++) {
                if (style[i] == null) continue;
                if (ids.length() > 0) ids.append(',');
                ids.append(style[i]);
            }
            SharedPreferences store = store(context);
            String fresh = ids.toString();
            if (fresh.equals(text(store, KEY_BIRD_LOOK))) return;
            store.edit().putString(KEY_BIRD_LOOK, fresh)
                    .putString(KEY_BIRD_SEAL, scoreSeal(fresh.length(), "bird|" + fresh, installSalt(store))).apply();
        }

        static final class Wallet {
            int balance;
            int earned;
            long day = -1L;
            String[] goals;
            final int[] progress = new int[Challenges.TIERS];
            int extremes;
            String unlocked = "";
            int doneMask;
            int streak;
            long lastFull = -1L;
            final Set<String> owned = new HashSet<>();
            String[] style = new String[STYLE_KINDS.length()];
            long newsTime;
            int newsGain;
            int newsMask;
            boolean newsOk = true;
            String newsWhy = "";
            String boughtItem = "";
            boolean boughtOk;
            long boughtTime;
            String buying = "";
            long fetchedAt;
            int first;
            final HashMap<String, Integer> places = new HashMap<>();
            boolean newsCode;

            int place(String hat) {
                Integer place = Shop.FIRST_HAT.equals(hat) ? Integer.valueOf(first) : places.get(hat);
                return Math.max(1, place == null ? 1 : place);
            }

            int progressFor(long today, int slot) {
                return day == today && slot >= 0 && slot < progress.length ? progress[slot] : 0;
            }

            boolean doneFor(long today, int slot) {
                return day == today && (doneMask & (1 << slot)) != 0;
            }

            int streakFor(long today) {
                return lastFull == today || lastFull == today - 1 ? streak : 0;
            }
        }

        private static final String KEY_COIN_SLOT = "coinSlot";
        private static final String KEY_COIN_WEEK = "coinWeek";
        private static final String KEY_COIN_WEEK_BEST = "coinWeekBest";

        static int coinWeekBest(SharedPreferences store) {
            Map<String, ?> all = store.getAll();
            return whole(all, KEY_COIN_WEEK) == week(now()) ? whole(all, KEY_COIN_WEEK_BEST) : 0;
        }

        static void noteCoinWeekBest(SharedPreferences store, int score) {
            int thisWeek = week(now());
            if (score <= coinWeekBest(store)) return;
            store.edit().putInt(KEY_COIN_WEEK, thisWeek).putInt(KEY_COIN_WEEK_BEST, score).apply();
        }

        static Wallet readWallet(JSONObject raw) {
            Wallet wallet = new Wallet();
            wallet.fetchedAt = now();
            if (raw == null) return wallet;
            wallet.balance = (int) Math.max(0L, Math.min(Challenges.MAX_BALANCE, number(raw.opt("b"))));
            wallet.earned = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, number(raw.opt("e"))));
            wallet.streak = (int) Math.max(0L, Math.min(100000L, number(raw.opt("s"))));
            wallet.lastFull = raw.has("l") ? number(raw.opt("l")) : -1L;
            wallet.first = (int) Math.max(0L, Math.min(FIRST_PLAYERS, number(raw.opt("f"))));
            JSONObject places = raw.optJSONObject("g");
            for (Shop.Drop drop : Shop.DROPS) if (places != null && places.has(drop.hat)) wallet.places.put(drop.hat, (int) Math.max(1L, Math.min(drop.players, number(places.opt(drop.hat)))));
            wallet.extremes = (int) Math.max(0L, Math.min(1000000L, number(raw.opt("x"))));
            JSONObject daily = raw.optJSONObject("d");
            if (daily != null) {
                wallet.day = number(daily.opt("d"));
                String goals = string(daily.opt("g"));
                if (!goals.isEmpty()) {
                    String[] ids = goals.split(",");
                    if (ids.length == Challenges.TIERS) wallet.goals = ids;
                    else if (ids.length == 3) wallet.goals = new String[] {ids[0], ids[1], ids[2], null};
                }
                for (int i = 0; i < Challenges.TIERS; i++) wallet.progress[i] = (int) Math.max(0L, Math.min(1000000L, number(daily.opt("p" + i))));
                wallet.doneMask = (int) (number(daily.opt("m")) & 15L);
            }
            JSONObject owned = raw.optJSONObject("o");
            if (owned != null) {
                java.util.Iterator<String> keys = owned.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    if (Shop.validId(key)) wallet.owned.add(key);
                }
            }
            String[] style = look(raw.opt("y"));
            if (style != null) {
                for (int i = 0; i < style.length; i++) if (style[i] != null && wallet.owned.contains(style[i])) wallet.style[i] = style[i];
            }
            JSONObject news = raw.optJSONObject("n");
            if (news != null) {
                wallet.newsTime = number(news.opt("t"));
                wallet.newsGain = (int) Math.max(0L, Math.min(100000L, number(news.opt("g"))));
                wallet.newsMask = (int) (number(news.opt("m")) & 15L);
                wallet.newsCode = Boolean.TRUE.equals(news.opt("z"));
                wallet.newsOk = !Boolean.FALSE.equals(news.opt("ok"));
                wallet.newsWhy = string(news.opt("why"));
                wallet.unlocked = string(news.opt("u"));
                if (wallet.newsWhy.length() > 160) wallet.newsWhy = wallet.newsWhy.substring(0, 160);
            }
            JSONObject bought = raw.optJSONObject("r");
            if (bought != null) {
                wallet.boughtItem = string(bought.opt("i"));
                wallet.boughtOk = Boolean.TRUE.equals(bought.opt("ok"));
                wallet.boughtTime = number(bought.opt("t"));
            }
            return wallet;
        }

        static boolean coinsReady() {
            return configured();
        }

        static void fetchWallet(final Context context, final Poster poster, final Callback<Wallet> callback) {
            if (!configured()) {
                finish(poster, callback, null, "Flight Coins are not set up in this build");
                return;
            }
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false);
                    String user = uid(store);
                    JSONObject raw;
                    try {
                        raw = parse(request("GET", path("wallet", user, token), null, null));
                    } catch (HttpError e) {
                        if (e.code != 401) throw e;
                        token = token(store, true);
                        raw = parse(request("GET", path("wallet", user, token), null, null));
                    }
                    Wallet wallet = readWallet(raw);
                    if (raw != null) keepWallet(store, raw.toString());
                    try {
                        JSONObject buy = parse(request("GET", path("buy", user, token), null, null));
                        if (buy != null) wallet.buying = string(buy.opt("i"));
                    } catch (HttpError ignored) {
                    }
                    finish(poster, callback, wallet, null);
                } catch (HttpError e) {
                    finish(poster, callback, null, describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static void buy(final Context context, final String item, final int price, final int balance, final Poster poster, final Callback<Wallet> callback) {
            if (!configured() || !Shop.validId(item) || price <= 0) {
                finish(poster, callback, null, "That item can't be bought");
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            fetchPool().execute(() -> {
                try {
                    String user = uid(store);
                    int known = balance;
                    for (int tries = 0; tries < 2; tries++) {
                        String token = token(store, tries > 0);
                        String place = base() + "/wallet/" + URLEncoder.encode(user, "UTF-8") + ".json?auth=" + URLEncoder.encode(token, "UTF-8");
                        JSONObject receipt = new JSONObject().put("i", item).put("ok", true).put("t", serverTime());
                        String order = new JSONObject().put("b", known - price).put("o/" + item, true).put("r", receipt).toString();
                        try {
                            request("PATCH", place + "&print=silent", order, JSON_TYPE);
                            log(app, "Bought " + item + " for " + price);
                            finish(poster, callback, readWallet(parse(request("GET", place, null, null))), null);
                            return;
                        } catch (HttpError e) {
                            if (e.code != 401 && e.code != 403) throw e;
                            Wallet fresh = readWallet(parse(request("GET", place, null, null)));
                            if (fresh.owned.contains(item)) {
                                finish(poster, callback, fresh, null);
                                return;
                            }
                            if (fresh.balance < price) {
                                finish(poster, callback, null, "You need more Flight Coins");
                                return;
                            }
                            known = fresh.balance;
                        }
                    }
                    try {
                        order(app, store, item);
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        JSONObject waiting = parse(request("GET", path("buy", user, token(store, false)), null, null));
                        if (waiting == null || !item.equals(string(waiting.opt("i")))) throw e;
                    }
                    finish(poster, callback, null, null);
                } catch (HttpError e) {
                    log(app, "Buying " + item + " was refused (" + e.getMessage() + ")");
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? "Wait a moment and try again" : describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        private static final String KEY_FIRST_GIVEN = "firstGiven";
        private static final String KEY_FIRST_ASKED = "firstAsked";
        private static final String KEY_DROP_GIVEN = "dropGiven_";
        static final String KEY_DROP_ASKED = "dropAsked_";
        private static final String KEY_BIO = "profileBio";
        private static final String KEY_PROFILE_SENT = "profileSent";
        private static final String KEY_PROFILE_AT = "profileAt";
        private static final long PROFILE_EVERY_MS = 8L * 3600000L;
        static final int FIRST_PLAYERS = 100;

        static final class Profile {
            String handle = "";
            String bio = "";
            String model = "";
            String android = "";
            long seen;
            long joined;
            JSONObject modes;
            int topScore;
            boolean classicBest, noRequests, noStats;

            long total(String key) {
                JSONObject all = modes == null ? null : modes.optJSONObject("all");
                return all == null ? 0L : Math.max(0L, Math.min(1000000000L, number(all.opt(key))));
            }

            int weekBest(int category) {
                JSONObject one = modes == null ? null : modes.optJSONObject("c" + category);
                return one == null || number(one.opt("w")) != week(now()) ? 0 : (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt("ws"))));
            }

            int best(int category) {
                JSONObject one = modes == null ? null : modes.optJSONObject("c" + category);
                return one == null ? 0 : (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt("s"))));
            }
        }

        static String bio(SharedPreferences store) {
            return cleanBio(text(store, KEY_BIO));
        }

        static String deviceName() {
            String maker = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
            String model = Build.MODEL == null ? "" : Build.MODEL.trim();
            String all = model.toLowerCase(Locale.US).startsWith(maker.toLowerCase(Locale.US)) ? model : maker + " " + model;
            all = all.replaceAll("[^A-Za-z0-9 ._()+-]", "").replaceAll(" +", " ").trim();
            if (!all.isEmpty()) all = all.substring(0, 1).toUpperCase(Locale.US) + all.substring(1);
            return all.length() > 40 ? all.substring(0, 40).trim() : all;
        }

        static String androidName() {
            String release = Build.VERSION.RELEASE == null ? "" : Build.VERSION.RELEASE.replaceAll("[^A-Za-z0-9 ._-]", "").trim();
            if (release.isEmpty()) release = String.valueOf(Build.VERSION.SDK_INT);
            return release.length() > 12 ? release.substring(0, 12) : release;
        }

        private static JSONObject ownProfile(Context context, SharedPreferences store) throws JSONException {
            Map<String, ?> all = store.getAll();
            JSONObject profile = new JSONObject();
            String bio = bio(store);
            if (!Boolean.FALSE.equals(all.get(PREF_PROFILE_ABOUT)) && !bio.isEmpty() && bioAllowed(bio)) profile.put("b", bio.replace('\'', '_'));
            String device = deviceName();
            if (!Boolean.FALSE.equals(all.get(PREF_PROFILE_DEVICE)) && !device.isEmpty()) profile.put("m", device);
            if (!Boolean.FALSE.equals(all.get(PREF_PROFILE_ANDROID))) profile.put("a", androidName());
            if (!Boolean.FALSE.equals(all.get(PREF_PROFILE_SEEN))) {
                long since = 0L;
                try {
                    since = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).firstInstallTime;
                } catch (Exception ignored) {
                }
                if (since > 1577836800000L && since <= now()) profile.put("j", since / DAY * DAY);
            }
            return profile;
        }

        private static final long DAY = 86400000L;

        private static final String KEY_VERSION_SENT = "versionSent";
        static final String VERSION_NOTE = "APP";

        private static void shareVersion(Context app, SharedPreferences store) {
            int code = codeOf(versionName(app));
            String user = uid(store), mark = user + ":" + code;
            if (open() || code < 100 || code > 9999 || name(store).isEmpty() || mark.equals(text(store, KEY_VERSION_SENT)) || dropAwaited(store, versionCode(app))) return;
            for (Shop.Drop drop : Shop.DROPS) if (dropOpen(app, drop)) return;
            try {
                JSONObject note = new JSONObject().put("c", VERSION_NOTE + code).put("t", serverTime());
                request("PUT", path("codes", user, token(store, false)) + "&print=silent", note.toString(), JSON_TYPE);
                store.edit().putString(KEY_VERSION_SENT, mark).apply();
            } catch (IOException | JSONException | RuntimeException ignored) {
            }
        }

        private static final String KEY_PRIVACY_SENT = "privacySent";

        static boolean allows(SharedPreferences store, String key) {
            try {
                return store.getBoolean(key, true);
            } catch (ClassCastException e) {
                return true;
            }
        }

        private static void sharePrivacy(Context app, SharedPreferences store) {
            String user = uid(store);
            StringBuilder closed = new StringBuilder();
            String[] keys = {PREF_PROFILE_REQUESTS, PREF_PROFILE_INVITES, PREF_PROFILE_STATS, PREF_PROFILE_HANDLE};
            for (int i = 0; i < keys.length; i++) if (!allows(store, keys[i])) closed.append("rish".charAt(i));
            String mark = user + ":" + closed, sent = text(store, KEY_PRIVACY_SENT);
            if (mark.equals(sent) || closed.length() == 0 && !sent.startsWith(user + ":")) return;
            try {
                JSONObject choices = new JSONObject();
                for (int i = 0; i < closed.length(); i++) choices.put(String.valueOf(closed.charAt(i)), true);
                String token = token(store, false);
                request(closed.length() == 0 ? "DELETE" : "PUT", path("privacy", user, token) + "&print=silent", closed.length() == 0 ? null : choices.toString(), JSON_TYPE);
                touch(user, token);
                store.edit().putString(KEY_PRIVACY_SENT, mark).apply();
            } catch (IOException | JSONException | RuntimeException e) {
                log(app, "Saving your privacy choices failed, trying again later (" + e.getMessage() + ")");
            }
        }

        static void syncProfile(final Context context, final boolean force, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            if (!ready(store) || uid(store).isEmpty()) {
                finish(poster, callback, CURRENT, null);
                return;
            }
            final Context app = app(context);
            fetchPool().execute(() -> {
                shareVersion(app, store);
                sharePrivacy(app, store);
                try {
                    JSONObject profile = ownProfile(app, store);
                    String sent = profile.toString();
                    Object at = store.getAll().get(KEY_PROFILE_AT);
                    long gone = now() - (at instanceof Long ? (Long) at : 0L);
                    boolean showSeen = !Boolean.FALSE.equals(store.getAll().get(PREF_PROFILE_SEEN));
                    boolean same = (showSeen + sent).equals(text(store, KEY_PROFILE_SENT));
                    if (!force && same && gone >= 0L && gone < PROFILE_EVERY_MS) {
                        finish(poster, callback, CURRENT, null);
                        return;
                    }
                    if (showSeen) profile.put("t", serverTime());
                    String token = token(store, false);
                    if (profile.length() == 0) request("DELETE", path("profiles", uid(store), token) + "&print=silent", null, null);
                    else request("PUT", path("profiles", uid(store), token) + "&print=silent", profile.toString(), JSON_TYPE);
                    if (force) touch(uid(store), token);
                    store.edit().putString(KEY_PROFILE_SENT, showSeen + sent).putLong(KEY_PROFILE_AT, now()).apply();
                    finish(poster, callback, POSTED, null);
                } catch (HttpError e) {
                    log(app, "Saving your profile was refused (" + e.getMessage() + ")");
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? BIO_REFUSED : describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static void setBio(final Context context, String raw, final Poster poster, final Callback<String> callback) {
            String bio = cleanBio(raw);
            if (!bioAllowed(bio)) {
                finish(poster, callback, null, BIO_REFUSED);
                return;
            }
            final SharedPreferences store = store(context);
            final String before = bio(store);
            store.edit().putString(KEY_BIO, bio).apply();
            syncProfile(context, true, poster, (status, error) -> {
                if (error != null && !troubled(error)) store.edit().putString(KEY_BIO, before).apply();
                if (callback != null) callback.done(status, troubled(error) ? null : error);
            });
        }

        static void fetchProfile(final Context context, final String user, final Poster poster, final Callback<Profile> callback) {
            if (!configured() || user == null || user.isEmpty()) return;
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    String key = URLEncoder.encode(user, "UTF-8");
                    JSONObject raw = parse(request("GET", base() + "/profiles/" + key + ".json", null, null));
                    Profile profile = new Profile();
                    try {
                        JSONObject at = parse(request("GET", base() + "/at/" + key + ".json", null, null));
                        if (at != null) profile.handle = shownHandle(string(at.opt("h")));
                    } catch (HttpError ignored) {
                    }
                    try {
                        JSONObject closed = parse(request("GET", base() + "/privacy/" + key + ".json", null, null));
                        if (closed != null) {
                            profile.noRequests = Boolean.TRUE.equals(closed.opt("r"));
                            profile.noStats = Boolean.TRUE.equals(closed.opt("s"));
                        }
                    } catch (HttpError ignored) {
                    }
                    if (raw != null) {
                        String bio = !allows(store, PREF_SEE_ABOUT) && !user.equals(uid(store)) ? "" : cleanBio(string(raw.opt("b")).replace('_', '\''));
                        if (bioAllowed(bio)) profile.bio = bio;
                        profile.model = string(raw.opt("m")).replaceAll("[^A-Za-z0-9 ._()+-]", "");
                        profile.android = string(raw.opt("a")).replaceAll("[^A-Za-z0-9 ._-]", "");
                        if (profile.model.length() > 40) profile.model = profile.model.substring(0, 40);
                        if (profile.android.length() > 12) profile.android = profile.android.substring(0, 12);
                        profile.seen = number(raw.opt("t"));
                        profile.joined = number(raw.opt("j"));
                    }
                    try {
                        if (!profile.noStats || user.equals(uid(store))) profile.modes = parse(request("GET", user.equals(uid(store)) ? path("modes", user, token(store, false)) : base() + "/modes/" + key + ".json", null, null));
                        if (profile.best(NORMAL_ONLY) == 0 || profile.best(CLASSIC_ONLY) == 0) {
                            JSONObject top = parse(request("GET", base() + "/scores/" + key + ".json", null, null));
                            if (top != null) {
                                profile.topScore = (int) Math.max(0L, Math.min(MAX_SCORE, number(top.opt("s"))));
                                profile.classicBest = Boolean.TRUE.equals(top.opt("c"));
                            }
                        }
                    } catch (HttpError ignored) {
                    }
                    finish(poster, callback, profile, null);
                } catch (HttpError e) {
                    finish(poster, callback, null, describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static void sendCode(final Context context, final String code, final Poster poster, final Callback<String> callback) {
            if (ownServer()) {
                finish(poster, callback, null, "Codes only work on the official server");
                return;
            }
            if (!configured()) {
                finish(poster, callback, null, "Flight Coins are not set up in this build");
                return;
            }
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false);
                    JSONObject order = new JSONObject().put("c", code).put("t", serverTime());
                    request("PUT", path("codes", uid(store), token) + "&print=silent", order.toString(), JSON_TYPE);
                    ping(token);
                    finish(poster, callback, VERIFYING, null);
                } catch (HttpError e) {
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? "Wait a moment and try again" : describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static boolean firstLeft(SharedPreferences store) {
            return store.getInt(KEY_FIRST_GIVEN, 0) < FIRST_PLAYERS;
        }

        static boolean firstOpen(Context context) {
            SharedPreferences store = store(context);
            Map<String, ?> all = store.getAll();
            return configured() && versionCode(app(context)) >= FORCE_VERSION && !Boolean.TRUE.equals(all.get(KEY_FIRST_ASKED))
                    && whole(all, KEY_CONFIG_LATEST) >= FORCE_VERSION && whole(all, KEY_FIRST_GIVEN) < FIRST_PLAYERS;
        }

        static void askFirst(final Context context, final Poster poster, final Callback<String> callback) {
            if (!firstOpen(context)) return;
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false);
                    request("PUT", path("first", uid(store), token) + "&print=silent", serverTime().toString(), JSON_TYPE);
                    store.edit().putBoolean(KEY_FIRST_ASKED, true).apply();
                    ping(token);
                    finish(poster, callback, VERIFYING, null);
                } catch (HttpError e) {
                    log(app(context), "The first players hat is not being given out right now (" + e.getMessage() + ")");
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
            });
        }

        static boolean dropLeft(SharedPreferences store, Shop.Drop drop) {
            return store.getInt(KEY_DROP_GIVEN + drop.claim, 0) < drop.players;
        }

        private static boolean dropAwaited(SharedPreferences store, int version) {
            Map<String, ?> all = store.getAll();
            for (Shop.Drop drop : Shop.DROPS) {
                if (version >= drop.version && !Boolean.TRUE.equals(all.get(KEY_DROP_ASKED + drop.claim)) && !all.containsKey(KEY_DROP_GIVEN + drop.claim)) return true;
            }
            return false;
        }

        static boolean dropOpen(Context context, Shop.Drop drop) {
            Map<String, ?> all = store(context).getAll();
            Object given = all.get(KEY_DROP_GIVEN + drop.claim);
            return configured() && versionCode(app(context)) >= drop.version && !Boolean.TRUE.equals(all.get(KEY_DROP_ASKED + drop.claim))
                    && whole(all, KEY_CONFIG_LATEST) >= drop.version && given instanceof Integer && (Integer) given < drop.players;
        }

        static void askDrop(final Context context, final Shop.Drop drop, final Poster poster, final Callback<String> callback) {
            if (!dropOpen(context, drop)) return;
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false), user = uid(store), auth = "?auth=" + URLEncoder.encode(token, "UTF-8");
                    for (int tries = 0; tries < 6; tries++) {
                        String reply = request("GET", base() + "/drops/" + drop.claim + "/n.json" + auth, null, null).trim();
                        if (!reply.matches("[0-9]{1,6}")) break;
                        int given = Integer.parseInt(reply);
                        if (given >= drop.players) {
                            store.edit().putInt(KEY_DROP_GIVEN + drop.claim, given).apply();
                            break;
                        }
                        JSONObject update = new JSONObject().put("drops/" + drop.claim + "/n", given + 1).put("drops/" + drop.claim + "/u/" + user, given + 1)
                                .put("wallet/" + user + "/o/" + drop.hat, true).put("wallet/" + user + "/g/" + drop.hat, given + 1);
                        try {
                            request("PATCH", base() + "/.json" + auth + "&print=silent", update.toString(), JSON_TYPE);
                        } catch (HttpError e) {
                            if (e.code != 401 && e.code != 403) throw e;
                            if (!request("GET", base() + "/wallet/" + user + "/g/" + drop.hat + ".json" + auth, null, null).trim().matches("[0-9]+")) {
                                Thread.sleep(120L + new SecureRandom().nextInt(500));
                                continue;
                            }
                        }
                        store.edit().putBoolean(KEY_DROP_ASKED + drop.claim, true).apply();
                        log(app(context), "Got a special hat, number " + (given + 1));
                        finish(poster, callback, POSTED, null);
                        return;
                    }
                    finish(poster, callback, null, NO_CONNECTION);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        private static long skinsAt;

        static void saveSkin(final Context context, final String design, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            if (!configured()) return;
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false), user = uid(store);
                    request("PUT", path("skins", user, token) + "&print=silent", new JSONObject().put("d", design).put("t", serverTime()).toString(), JSON_TYPE);
                    touch(user, token);
                    finish(poster, callback, POSTED, null);
                } catch (HttpError e) {
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? "Saved here. Wait a bit before sharing it again" : describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, "Saved here. Others see it once you're online");
                }
            });
        }

        static void reportSkin(final Context context, final String uid) {
            work(context, null, null, "", (token, user) -> {
                request("PUT", spot("reports/" + uid + "/" + user, token) + "&print=silent", serverTime().toString(), JSON_TYPE);
                return null;
            });
        }

        static void fetchSkins(final Context context, final List<String> owners, final Poster poster, final Runnable done) {
            final SharedPreferences store = store(context);
            if (!configured() || owners.isEmpty()) return;
            fetchPool().execute(() -> {
                long now = SystemClock.elapsedRealtime();
                if (skinsAt == 0L || now - skinsAt > 5L * 60000L) {
                    skinsAt = now;
                    try {
                        JSONObject page = BOARDS_URL.isEmpty() ? null : parse(request("GET", BOARDS_URL + "/skins.json", null, null)), all = page == null ? null : page.optJSONObject("s");
                        java.util.Iterator<String> keys = all == null ? null : all.keys();
                        while (keys != null && keys.hasNext()) {
                            String uid = keys.next();
                            CustomSkins.put(uid, string(all.opt(uid)));
                        }
                    } catch (IOException | JSONException | RuntimeException ignored) {
                    }
                }
                int asked = 0;
                for (String owner : owners) {
                    if (CustomSkins.known(owner)) continue;
                    if (++asked > 8) break;
                    try {
                        JSONObject one = parse(request("GET", path("skins", owner, token(store, false)), null, null));
                        CustomSkins.put(owner, one == null ? null : string(one.opt("d")));
                    } catch (HttpError e) {
                        CustomSkins.put(owner, null);
                    } catch (IOException | JSONException | RuntimeException e) {
                        break;
                    }
                }
                poster.post(done);
            });
        }

        private static final String KEY_HANDLE = "boardHandle", KEY_CHECKED_IN = "boardCheckedIn";
        static final int HANDLE_MIN = 3, HANDLE_MAX = 15;
        static final String HANDLE_TAKEN = "Someone already has that handle. Try another one";

        static String handle(SharedPreferences store) {
            return cleanHandle(text(store, KEY_HANDLE));
        }

        static boolean needsHandle(SharedPreferences store) {
            return configured() && !name(store).isEmpty() && handle(store).isEmpty();
        }

        static String cleanHandle(String raw) {
            if (raw == null) return "";
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < raw.length() && out.length() < HANDLE_MAX; i++) {
                char c = Character.toLowerCase(raw.charAt(i));
                if (c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_') out.append(c);
                else if ((c == ' ' || c == '-' || c == '.') && out.length() > 0 && out.charAt(out.length() - 1) != '_') out.append('_');
            }
            return out.toString();
        }

        static String handleProblem(String handle) {
            if (handle.length() < HANDLE_MIN) return "Use at least " + HANDLE_MIN + " letters or numbers";
            boolean letter = false;
            for (int i = 0; i < handle.length(); i++) letter |= handle.charAt(i) >= 'a' && handle.charAt(i) <= 'z';
            if (!letter) return "Use at least one letter";
            if (handle.matches("admin|administrator|moderator|mod|official|support|staff|system|server|everyone|gears") || !nameAllowed(handle)) return "That handle isn't allowed. Try another one";
            return null;
        }

        private static String handleOwner(String handle) throws IOException, JSONException {
            return string(new JSONArray("[" + request("GET", base() + "/handles/" + URLEncoder.encode(handle, "UTF-8") + ".json", null, null) + "]").opt(0));
        }

        static String handleIdea(String name, int tries) {
            String start = cleanHandle(name);
            while (start.endsWith("_")) start = start.substring(0, start.length() - 1);
            if (start.length() < HANDLE_MIN || handleProblem(start) != null) start = "bird" + (start.matches("[0-9]+") ? start : "");
            if (tries == 0 && start.length() >= HANDLE_MIN && !start.equals("bird")) return start;
            int digits = tries < 4 ? 2 : 4;
            if (start.length() > HANDLE_MAX - digits) start = start.substring(0, HANDLE_MAX - digits);
            StringBuilder made = new StringBuilder(start);
            synchronized (nameDice) {
                for (int i = 0; i < digits; i++) made.append((char) ('0' + (i == 0 ? 1 + nameDice.nextInt(9) : nameDice.nextInt(10))));
            }
            return made.toString();
        }

        static void freeHandle(final String name, final boolean another, final Poster poster, final Callback<String> callback) {
            fetchPool().execute(() -> {
                try {
                    for (int tries = another ? 1 : 0; tries < 8; tries++) {
                        String idea = handleIdea(name, tries);
                        if (!handleOwner(idea).isEmpty()) continue;
                        finish(poster, callback, idea, null);
                        return;
                    }
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
                finish(poster, callback, handleIdea(name, 7), OFFLINE);
            });
        }

        private static void claimHandle(SharedPreferences store, String token, String handle) throws IOException, JSONException, MatchError {
            String user = uid(store), before = "";
            JSONObject mine = parse(request("GET", path("at", user, token), null, null));
            if (mine != null) before = string(mine.opt("h"));
            if (before.equals(handle)) return;
            if (!before.isEmpty()) {
                store.edit().putString(KEY_HANDLE, before).apply();
                throw new MatchError("You already have @" + before + ", and a handle can't be changed");
            }
            String owner = handleOwner(handle);
            if (!owner.isEmpty() && !owner.equals(user)) throw new MatchError(HANDLE_TAKEN);
            JSONObject update = new JSONObject();
            update.put("at/" + user, new JSONObject().put("h", handle).put("t", serverTime()));
            update.put("handles/" + handle, user);
            try {
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
            } catch (HttpError e) {
                if (e.code != 401 && e.code != 403) throw e;
                owner = handleOwner(handle);
                if (!owner.isEmpty() && !owner.equals(user)) throw new MatchError(HANDLE_TAKEN);
                throw e;
            }
        }

        static void setHandle(final Context context, String raw, final Poster poster, final Callback<String> callback) {
            final String handle = cleanHandle(raw), problem = handleProblem(handle);
            if (problem != null) {
                finish(poster, callback, null, problem);
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            fetchPool().execute(() -> {
                try {
                    try {
                        claimHandle(store, token(store, false), handle);
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        claimHandle(store, token(store, true), handle);
                    }
                    store.edit().putString(KEY_HANDLE, handle).remove(KEY_FRIENDS_TOLD).apply();
                    log(app, "Handle set to @" + handle);
                    touch(uid(store), token(store, false));
                    finish(poster, callback, handle, null);
                } catch (MatchError e) {
                    finish(poster, callback, null, e.getMessage());
                } catch (HttpError e) {
                    log(app, "Saving the handle failed: " + e);
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? "That handle can't be used. Try another one" : describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    log(app, "Saving the handle failed: " + e);
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static void checkIn(final Context context, final Poster poster, final Callback<Boolean> callback) {
            final SharedPreferences store = store(context);
            if (!configured() || name(store).isEmpty()) return;
            final Context app = app(context);
            Object at = store.getAll().get(KEY_CHECKED_IN);
            long gone = now() - (at instanceof Long ? (Long) at : 0L);
            if (!handle(store).isEmpty() && gone >= 0L && gone < 20L * 3600000L) {
                finish(poster, callback, false, null);
                return;
            }
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false), user = uid(store), mine = handle(store);
                    try {
                        request("PUT", path("seen", user, token) + "&print=silent", serverTime().toString(), JSON_TYPE);
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                    }
                    JSONObject kept = parse(request("GET", path("at", user, token), null, null));
                    String known = kept == null ? "" : cleanHandle(string(kept.opt("h")));
                    if (known.isEmpty() && !mine.isEmpty()) {
                        try {
                            claimHandle(store, token, mine);
                            known = mine;
                        } catch (MatchError e) {
                            log(app, "The handle @" + mine + " belongs to someone else now");
                        }
                    }
                    if (!text(store, KEY_NAME_SENT).isEmpty()) {
                        String there = request("GET", spot("scores/" + user + "/n", token), null, null).trim();
                        if (there.isEmpty() || there.equals("null")) ensureEntry(app, store, token);
                    }
                    SharedPreferences.Editor editor = store.edit();
                    if (known.isEmpty()) editor.remove(KEY_HANDLE);
                    else editor.putString(KEY_HANDLE, known).putLong(KEY_CHECKED_IN, now());
                    editor.apply();
                    finish(poster, callback, known.isEmpty(), null);
                } catch (NameTaken e) {
                    finish(poster, callback, false, NAME_TAKEN);
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        static void checkUpdate(final Context context, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            fetchPool().execute(() -> {
                String name = "";
                try {
                    name = string(parse(request("GET", LATEST_URL, null, null)).opt("tag_name")).trim();
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
                if (codeOf(name) == 0) {
                    try {
                        name = string(parse(request("GET", base() + "/config.json", null, null)).opt("name")).trim();
                    } catch (IOException | JSONException | RuntimeException ignored) {
                    }
                }
                int code = codeOf(name);
                if (code == 0) {
                    finish(poster, callback, null, NO_CONNECTION);
                    return;
                }
                if (name.startsWith("v") || name.startsWith("V")) name = name.substring(1);
                if (code > store.getInt(KEY_CONFIG_LATEST, 0)) store.edit().putInt(KEY_CONFIG_LATEST, code).putString(KEY_CONFIG_NAME, name.length() > 12 ? name.substring(0, 12) : name).apply();
                finish(poster, callback, code > versionCode(app(context)) ? name : "", null);
            });
        }

        private static void touch(String user, String token) {
            try {
                request("PUT", path("touch", user, token) + "&print=silent", serverTime().toString(), JSON_TYPE);
            } catch (IOException | JSONException | RuntimeException ignored) {
            }
        }

        private static void ping(String token) {
            try {
                request("PUT", base() + "/ping.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), serverTime().toString(), JSON_TYPE);
            } catch (IOException | JSONException ignored) {
            }
        }

        private static void order(Context app, SharedPreferences store, String item) throws IOException, JSONException {
            String token = token(store, false);
            request("PUT", path("buy", uid(store), token) + "&print=silent", new JSONObject().put("i", item).put("t", serverTime()).toString(), JSON_TYPE);
            try {
                request("PUT", base() + "/ping.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), serverTime().toString(), JSON_TYPE);
            } catch (IOException ignored) {
            }
            log(app, "Ordered " + item);
        }

        static void equip(final Context context, final String[] style, final Poster poster, final Callback<String> callback) {
            if (!configured()) {
                finish(poster, callback, null, "Flight Coins are not set up in this build");
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false);
                    String user = uid(store);
                    JSONObject look = styleJson(style);
                    String auth = "auth=" + URLEncoder.encode(token, "UTF-8");
                    String place = base() + "/wallet/" + URLEncoder.encode(user, "UTF-8") + "/y.json?print=silent&";
                    try {
                        if (look.length() == 0) request("DELETE", place + auth, null, null);
                        else request("PUT", place + auth, look.toString(), JSON_TYPE);
                    } catch (HttpError e) {
                        if (e.code != 401) throw e;
                        token = token(store, true);
                        auth = "auth=" + URLEncoder.encode(token, "UTF-8");
                        if (look.length() == 0) request("DELETE", place + auth, null, null);
                        else request("PUT", place + auth, look.toString(), JSON_TYPE);
                    }
                    look = boardStyle(look);
                    for (String branch : new String[] {"scores", "weekly", "vscores", "vweekly"}) {
                        String spot = base() + "/" + branch + "/" + URLEncoder.encode(user, "UTF-8") + "/y.json?print=silent&" + auth;
                        try {
                            if (look.length() == 0) request("DELETE", spot, null, null);
                            else request("PUT", spot, look.toString(), JSON_TYPE);
                        } catch (HttpError ignored) {
                        }
                    }
                    if (!name(store).isEmpty()) touch(user, token);
                    forgetMine();
                    finish(poster, callback, POSTED, null);
                } catch (HttpError e) {
                    log(app, "Changing your leaderboard style was refused (" + e.getMessage() + ")");
                    finish(poster, callback, null, describe(e));
                } catch (IOException | JSONException | RuntimeException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        private static void styleEntries(SharedPreferences store, String token) {
            try {
                String user = uid(store);
                JSONObject raw = parse(request("GET", path("wallet", user, token).replace(".json?", "/y.json?"), null, null));
                if (raw == null || raw.length() == 0) return;
                JSONObject look = boardStyle(raw);
                if (look.length() == 0) return;
                String auth = "auth=" + URLEncoder.encode(token, "UTF-8");
                for (String branch : new String[] {"scores", "weekly"}) {
                    try {
                        request("PUT", base() + "/" + branch + "/" + URLEncoder.encode(user, "UTF-8") + "/y.json?print=silent&" + auth, look.toString(), JSON_TYPE);
                    } catch (HttpError ignored) {
                    }
                }
            } catch (IOException | JSONException | RuntimeException ignored) {
            }
        }

        static void claim(final Context context, final int score, final boolean classic, final Replay replay, final Poster poster,
                final Callback<String> callback) {
            if (!configured() || replay == null || score < 1 || score > MAX_SCORE) {
                finish(poster, callback, null, "This round can't be checked");
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            worker().execute(() -> {
                IOException lastError = null;
                for (int attempt = 0; attempt < 3; attempt++) {
                    if (attempt > 0) {
                        try {
                            Thread.sleep(retryDelayMs * attempt);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    try {
                        String token = token(store, false);
                        JSONObject entry = runEntry(app, store, token, score, classic, replay, versionCode(app), "challenge run of " + score);
                        if (entry == null) {
                            finish(poster, callback, null, "This round can't be checked");
                            return;
                        }
                        entry.put("q", true);
                        String user = uid(store);
                        String auth = "auth=" + URLEncoder.encode(token, "UTF-8");
                        String slot = freeSlot(store, user, auth);
                        String place = base() + "/replays/" + URLEncoder.encode(user, "UTF-8") + "/" + slot;
                        request("PUT", place + ".json?print=silent&" + auth, entry.toString(), JSON_TYPE);
                        try {
                            request("PUT", base() + "/ping.json?print=silent&" + auth, serverTime().toString(), JSON_TYPE);
                        } catch (IOException ignored) {
                        }
                        forgetMine();
                        log(app, "Run of " + score + " sent to be checked");
                        finish(poster, callback, VERIFYING, null);
                        return;
                    } catch (HttpError e) {
                        log(app, "Special run of " + score + " was not accepted (" + e.getMessage() + ")");
                        finish(poster, callback, null, describe(e));
                        return;
                    } catch (IOException e) {
                        lastError = e;
                    } catch (JSONException | RuntimeException e) {
                        finish(poster, callback, null, describe(e));
                        return;
                    }
                }
                log(app, "Special run of " + score + " could not be sent, no connection" + (lastError != null ? " (" + lastError.getMessage() + ")" : ""));
                finish(poster, callback, null, NO_CONNECTION);
            });
        }

        private static String freeSlot(SharedPreferences store, String user, String auth) {
            int next = Math.max(0, number(store, KEY_COIN_SLOT));
            try {
                JSONObject taken = parse(request("GET", base() + "/replays/" + URLEncoder.encode(user, "UTF-8") + ".json?shallow=true&" + auth, null, null));
                for (int i = 0; i < 8; i++) {
                    int slot = (next + i) % 8;
                    if (taken == null || !taken.has("x" + slot)) {
                        next = slot;
                        break;
                    }
                }
            } catch (IOException | JSONException | RuntimeException ignored) {
            }
            store.edit().putInt(KEY_COIN_SLOT, (next + 1) % 8).apply();
            return "x" + (next % 8);
        }

        static final int LAST_BIRD = 0, TIME_ATTACK = 1, SQUEEZE = 2, SURPRISE = 3, STANDARD = 4, TURBO = 5;
        static final String[] MATCH_NAMES = {"LAST BIRD", "TIME ATTACK", "SQUEEZE", "SURPRISE", "STANDARD", "TURBO"};
        static final String[] MATCH_NOTES = {"It gets faster. Last one flying wins", "90 seconds, as many tries as you want. Best run wins",
                "The gaps keep shrinking. Last one flying wins", "A random special mode for everyone", "Normal speed. Last one flying wins", "Fast from the start. Last one flying wins"};
        static final String[] MATCH_MAPS = {"*", "=", "@day", "@night", "k_meadow", "k_beach", "k_forest", "k_snow", "k_night", "k_sunset", "k_blossom", "k_candy", "k_sea", "k_rainbow", "k_desert",
                "k_jungle", "k_neon", "k_space", "k_windmills", "k_lake", "k_balloons", "k_volcano", "k_isles", "k_fair", "k_bamboo", "k_harbor", "k_whales", "k_ringed"};
        static final int DUEL_SEATS = 2, ROYALE_SEATS = 20, WINS = 5;
        static final long COUNTDOWN_MS = 6000L, ATTACK_MS = 90000L, MATCH_MAX_MS = 15L * 60000L, SEAT_LOST_MS = 25000L;
        private static final String ROOM_LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        private static final String KEY_MATCH_CODE = "boardMatchCode", KEY_MATCH_SLOT = "boardMatchSlot";
        private static final int[] SURPRISES = {Challenges.STORM, Challenges.UPSIDE, Challenges.DIZZY, Challenges.REVERSE, Challenges.GIANT, Challenges.WIDE, Challenges.MOON, Challenges.TINY, Challenges.CLOSE, Challenges.TIGHT};

        static final class Seat {
            String uid = "", name = "";
            String[] look;
            Object lookCache;
            long at, joined;
            boolean live, out;
            int score, y, emote;
            long lasted, heard;
            String path = "";
        }

        static final class Room {
            String code = "", host = "", next = "";
            int mode, map, seats;
            boolean open;
            long made, start;
            final List<Seat> players = new ArrayList<>();

            Seat seat(String uid) {
                for (Seat seat : players) if (seat.uid.equals(uid)) return seat;
                return null;
            }
        }

        static final class Friend {
            String uid = "", name = "";
            String handle = "";
            String[] look;
            Object lookCache;
            long seen;
            boolean online;
            int score;
        }

        static final class Invite {
            String uid = "", name = "", code = "";
            int mode;
            long at;
        }

        static final class Crew {
            final List<Friend> friends = new ArrayList<>(), asking = new ArrayList<>();
            final List<Invite> invites = new ArrayList<>();
        }

        static long matchSeed(String code, long start) {
            long mixed = start * 0x9E3779B97F4A7C15L;
            for (int i = 0; i < code.length(); i++) mixed = (mixed ^ code.charAt(i)) * 0x100000001B3L;
            mixed ^= mixed >>> 31;
            mixed *= 0xBF58476D1CE4E5B9L;
            return mixed ^ mixed >>> 29;
        }

        static int matchTwist(int mode, long seed) {
            switch (mode) {
                case LAST_BIRD: return Challenges.RAMP;
                case SQUEEZE: return Challenges.SHRINK;
                case TURBO: return Challenges.FAST;
                case SURPRISE: return SURPRISES[(int) ((seed >>> 7 & 0x7FFFFFFFL) % SURPRISES.length)];
                default: return Challenges.ANY;
            }
        }

        static String matchMap(int map, long seed) {
            return MATCH_MAPS[map > 0 && map < MATCH_MAPS.length ? map : 2 + (int) ((seed >>> 23 & 0x7FFFFFFFL) % (MATCH_MAPS.length - 2))];
        }

        static boolean roomCode(String code) {
            if (code == null || code.length() != 5) return false;
            for (int i = 0; i < 5; i++) if (ROOM_LETTERS.indexOf(code.charAt(i)) < 0) return false;
            return true;
        }

        private static String freshCode() {
            SecureRandom dice = new SecureRandom();
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 5; i++) code.append(ROOM_LETTERS.charAt(dice.nextInt(ROOM_LETTERS.length())));
            return code.toString();
        }

        private static ExecutorService crewPool;

        private static synchronized ExecutorService crew() {
            if (crewPool == null) {
                crewPool = Executors.newSingleThreadExecutor(task -> {
                    Thread thread = new Thread(task, "Matches");
                    thread.setDaemon(true);
                    return thread;
                });
            }
            return crewPool;
        }

        private static volatile long matchClock = Long.MIN_VALUE;

        static long matchNow() {
            long clock = matchClock;
            return clock == Long.MIN_VALUE ? now() : SystemClock.elapsedRealtime() + clock;
        }

        private static final String KEY_SEEN_FRIENDS = "friendCount", KEY_FRIENDS_TOLD = "friendsTold", KEY_FRIENDS_AT = "friendsToldAt";
        private static final long FRIENDS_EVERY_MS = 10L * 60000L;

        static boolean friendly(SharedPreferences store) {
            return number(store, KEY_SEEN_FRIENDS) != 0;
        }

        interface Job<T> {
            T run(String token, String user) throws IOException, JSONException, MatchError, NameTaken;
        }

        static final class MatchError extends Exception {
            private static final long serialVersionUID = 1L;

            MatchError(String why) {
                super(why);
            }
        }

        private static <T> void work(final Context context, final Poster poster, final Callback<T> callback, final String refused, final Job<T> job) {
            if (!configured()) {
                finish(poster, callback, null, "Multiplayer is not set up in this build");
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            crew().execute(() -> {
                try {
                    T value;
                    try {
                        String token = token(store, false);
                        value = job.run(token, uid(store));
                    } catch (HttpError e) {
                        if (e.code != 401 || e.body.contains("denied")) throw e;
                        String token = token(store, true);
                        value = job.run(token, uid(store));
                    }
                    finish(poster, callback, value, null);
                } catch (MatchError e) {
                    finish(poster, callback, null, e.getMessage());
                } catch (NameTaken e) {
                    finish(poster, callback, null, NAME_TAKEN);
                } catch (HttpError e) {
                    log(app, "Multiplayer: " + refused + " (" + e.getMessage() + ")");
                    finish(poster, callback, null, e.code == 401 || e.code == 403 ? refused : describe(e));
                } catch (IOException e) {
                    finish(poster, callback, null, NO_CONNECTION);
                } catch (JSONException | RuntimeException e) {
                    log(app, "Multiplayer: " + e);
                    finish(poster, callback, null, NO_CONNECTION);
                }
            });
        }

        private static String spot(String path, String token) throws IOException {
            return base() + "/" + path + ".json?auth=" + URLEncoder.encode(token, "UTF-8");
        }

        private static JSONObject seatEntry(Context context) throws JSONException {
            SharedPreferences store = store(context);
            JSONObject seat = new JSONObject().put("n", name(store)).put("t", serverTime()).put("j", serverTime());
            JSONObject look = styleJson(birdLook(context)), worn = new JSONObject();
            for (String kind : new String[] {"s", "h"}) if (look.has(kind)) worn.put(kind, look.opt(kind));
            if (worn.length() > 0) seat.put("y", worn);
            return seat;
        }

        private static void takeClock(JSONObject seat, long sent) {
            if (seat == null) return;
            long back = SystemClock.elapsedRealtime(), time = number(seat.opt("t"));
            if (time > 0L && (back - sent < 1500L || matchClock == Long.MIN_VALUE)) matchClock = time - (sent + back) / 2L;
        }

        private static void sit(Context context, String code, String token, String user) throws IOException, JSONException, MatchError {
            String place = spot("rooms/" + code + "/p/" + user, token);
            for (int tries = 0; tries < 2; tries++) {
                JSONObject seat = seatEntry(context);
                if (tries > 0) seat.remove("y");
                long sent = SystemClock.elapsedRealtime();
                try {
                    takeClock(parse(request("PUT", place, seat.toString(), JSON_TYPE)), sent);
                    return;
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403 || tries > 0 || !seat.has("y")) throw e;
                }
            }
        }

        private static Room readRoom(String code, JSONObject raw) {
            if (raw == null || raw.opt("p") == null && raw.opt("l") == null) return null;
            Room room = new Room();
            room.code = code;
            room.host = string(raw.opt("h"));
            room.mode = (int) Math.max(0L, Math.min(MATCH_NAMES.length - 1, number(raw.opt("m"))));
            room.map = (int) Math.max(0L, Math.min(MATCH_MAPS.length - 1, number(raw.opt("b"))));
            room.seats = (int) Math.max(2L, Math.min(ROYALE_SEATS, number(raw.opt("z"))));
            room.open = Boolean.TRUE.equals(raw.opt("q"));
            room.made = number(raw.opt("c"));
            room.start = number(raw.opt("st"));
            String next = string(raw.opt("nx"));
            if (roomCode(next)) room.next = next;
            JSONObject seats = raw.optJSONObject("p"), live = raw.optJSONObject("l");
            if (seats != null) {
                java.util.Iterator<String> keys = seats.keys();
                while (keys.hasNext()) {
                    String uid = keys.next();
                    JSONObject one = seats.optJSONObject(uid);
                    if (one == null) continue;
                    Seat seat = new Seat();
                    seat.uid = uid;
                    seat.name = cleanName(string(one.opt("n")));
                    if (seat.name.isEmpty() || !nameAllowed(seat.name)) seat.name = "Player";
                    seat.at = number(one.opt("t"));
                    seat.joined = number(one.opt("j"));
                    seat.look = look(one.opt("y"));
                    if (live != null) readSeat(seat, live.optJSONObject(uid));
                    room.players.add(seat);
                }
            }
            java.util.Collections.sort(room.players, (a, b) -> a.joined != b.joined ? Long.compare(a.joined, b.joined) : a.uid.compareTo(b.uid));
            while (room.players.size() > room.seats) room.players.remove(room.players.size() - 1);
            return room;
        }

        private static void readSeat(Seat seat, JSONObject one) {
            if (one == null) return;
            seat.live = true;
            seat.score = (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt("s"))));
            seat.y = (int) Math.max(-4000L, Math.min(4000L, number(one.opt("y"))));
            seat.lasted = Math.max(0L, number(one.opt("k")));
            seat.out = Boolean.TRUE.equals(one.opt("x"));
            seat.emote = (int) Math.max(0L, Math.min(9999999L, number(one.opt("e"))));
            seat.path = string(one.opt("m"));
        }

        private static Room look(String code, String token) throws IOException, JSONException {
            return readRoom(code, parse(request("GET", spot("rooms/" + code, token), null, null)));
        }

        private static void ready(Context app, SharedPreferences store, String token) throws MatchError, IOException, JSONException, NameTaken {
            if (outdated(app)) throw new MatchError("Update the game to play online");
            if (name(store).isEmpty() || nameTaken(store)) throw new MatchError("Pick a name first");
            if (!name(store).equals(text(store, KEY_NAME_SENT))) ensureEntry(app, store, token);
        }

        private static Room openRoom(Context app, SharedPreferences store, String token, String user, int mode, int map, boolean open, int seats) throws IOException, JSONException, MatchError, NameTaken {
            ready(app, store, token);
            for (int tries = 0; ; tries++) {
                String code = freshCode();
                JSONObject seat = seatEntry(app);
                if (tries > 0) seat.remove("y");
                JSONObject raw = new JSONObject().put("h", user).put("m", mode).put("c", serverTime()).put("q", open).put("z", seats).put("p", new JSONObject().put(user, seat));
                if (map > 0) raw.put("b", map);
                long sent = SystemClock.elapsedRealtime();
                try {
                    JSONObject saved = parse(request("PUT", spot("rooms/" + code, token), raw.toString(), JSON_TYPE));
                    Room room = readRoom(code, saved);
                    if (room == null) throw new IOException("The room was not saved");
                    takeClock(new JSONObject().put("t", room.made), sent);
                    return room;
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403 || tries >= 2) throw e;
                }
            }
        }

        static void roomMake(final Context context, final int mode, final Poster poster, final Callback<Room> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "The room couldn't be made", (token, user) -> openRoom(app, store, token, user, mode, 0, false, ROYALE_SEATS));
        }

        static void roomJoin(final Context context, final String code, final Poster poster, final Callback<Room> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "You can't join that room", (token, user) -> joinRoom(app, store, token, user, code));
        }

        private static Room joinRoom(Context app, SharedPreferences store, String token, String user, String code) throws IOException, JSONException, MatchError, NameTaken {
            ready(app, store, token);
            Room room = look(code, token);
            if (room == null) throw new MatchError("That room doesn't exist");
            if (room.start > 0L) throw new MatchError("That match already started");
            if (room.seat(user) == null && seated(room) >= room.seats) throw new MatchError("That room is full");
            sit(app, code, token, user);
            room = look(code, token);
            if (room == null || room.seat(user) == null) throw new MatchError("That room is full");
            return room;
        }

        static int seated(Room room) {
            int count = 0;
            long now = matchNow();
            for (Seat seat : room.players) if (now - seat.at < SEAT_LOST_MS) count++;
            return count;
        }

        static void roomFind(final Context context, final boolean duel, final Poster poster, final Callback<Room> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "No match right now. Try again", (token, user) -> {
                ready(app, store, token);
                Room found = waitingRoom(app, store, token, user, duel, "");
                if (found != null) return found;
                Room room = openRoom(app, store, token, user, new SecureRandom().nextInt(MATCH_NAMES.length), 0, true, duel ? DUEL_SEATS : ROYALE_SEATS);
                advertise(room.code, duel, token);
                return room;
            });
        }

        private static void advertise(String code, boolean duel, String token) throws IOException, JSONException {
            request("PUT", spot("open/" + (duel ? "d" : "r"), token) + "&print=silent", new JSONObject().put("r", code).put("t", serverTime()).toString(), JSON_TYPE);
        }

        private static Room waitingRoom(Context app, SharedPreferences store, String token, String user, boolean duel, String mine) throws IOException, JSONException, NameTaken {
            JSONObject sign = parse(request("GET", spot("open/" + (duel ? "d" : "r"), token), null, null));
            String code = sign == null ? "" : string(sign.opt("r"));
            if (!roomCode(code) || code.equals(mine) || Math.abs(now() - number(sign.opt("t"))) > 60000L) return null;
            try {
                return joinRoom(app, store, token, user, code);
            } catch (MatchError e) {
                return null;
            } catch (HttpError e) {
                if (e.code == 401 || e.code == 403) return null;
                throw e;
            }
        }

        static void roomWait(final Context context, final Room now, final boolean duel, final boolean lonely, final Poster poster, final Callback<Room> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "The room is closed", (token, user) -> {
                if (lonely) {
                    Room other = waitingRoom(app, store, token, user, duel, now.code);
                    if (other != null) {
                        try {
                            request("DELETE", spot("rooms/" + now.code, token), null, null);
                        } catch (IOException ignored) {
                        }
                        return other;
                    }
                    advertise(now.code, duel, token);
                }
                Room room = look(now.code, token);
                if (room == null) throw new MatchError("The room is closed");
                if (room.start == 0L) {
                    Seat mine = room.seat(user);
                    if (mine == null || matchNow() - mine.at > 9000L) try {
                        if (mine == null) {
                            sit(app, now.code, token, user);
                            room = look(now.code, token);
                        } else {
                            long sent = SystemClock.elapsedRealtime();
                            String at = request("PUT", spot("rooms/" + now.code + "/p/" + user + "/t", token), serverTime().toString(), JSON_TYPE).trim();
                            takeClock(new JSONObject().put("t", number(at)), sent);
                            mine.at = matchNow();
                        }
                        if (room == null) throw new MatchError("The room is closed");
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        room = look(now.code, token);
                        if (room == null || room.seat(user) == null) throw new MatchError("The match already started");
                        if (room.start > 0L) return room;
                    }
                    if (room.seat(room.host) == null || matchNow() - room.seat(room.host).at > SEAT_LOST_MS) {
                        boolean first = true;
                        for (Seat seat : room.players) {
                            if (matchNow() - seat.at > SEAT_LOST_MS || seat.uid.equals(room.host)) continue;
                            first = seat.uid.equals(user);
                            break;
                        }
                        if (first) {
                            try {
                                request("PUT", spot("rooms/" + now.code + "/h", token) + "&print=silent", JSONObject.quote(user), JSON_TYPE);
                                room.host = user;
                            } catch (HttpError ignored) {
                            }
                        }
                    }
                }
                return room;
            });
        }

        static void roomMode(final Context context, final String code, final int mode, final int map, final Poster poster, final Callback<String> callback) {
            work(context, poster, callback, "Only the host can change that", (token, user) -> {
                request("PATCH", spot("rooms/" + code, token) + "&print=silent", new JSONObject().put("m", mode).put("b", map).toString(), JSON_TYPE);
                return CURRENT;
            });
        }

        static void roomStart(final Context context, final String code, final Poster poster, final Callback<Room> callback) {
            work(context, poster, callback, "The match couldn't start", (token, user) -> {
                try {
                    request("PUT", spot("rooms/" + code + "/st", token) + "&print=silent", serverTime().toString(), JSON_TYPE);
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403) throw e;
                }
                return look(code, token);
            });
        }

        static void roomLeave(final Context context, final Room room, final int score, final long lasted) {
            if (room == null) return;
            work(context, null, null, "", (token, user) -> {
                if (room.start > 0L) {
                    JSONObject state = new JSONObject().put("s", score).put("y", 0).put("k", Math.max(0L, lasted)).put("x", true);
                    request("PUT", spot("rooms/" + room.code + "/l/" + user, token) + "&print=silent", state.toString(), JSON_TYPE);
                } else if (room.players.size() < 2 && room.host.equals(user)) {
                    request("DELETE", spot("rooms/" + room.code, token), null, null);
                } else {
                    request("DELETE", spot("rooms/" + room.code + "/p/" + user, token), null, null);
                }
                return null;
            });
        }

        static final class Wire {
            private static final long GIVE_UP_MS = 25000L, STREAM_QUIET_MS = 45000L;
            private final Context app;
            private final SharedPreferences store;
            private final String code, only;
            private final Poster poster;
            private final Callback<Map<String, Seat>> callback;
            private final long pollMs;
            private final Object lock = new Object();
            private final JSONObject live = new JSONObject();
            private JSONObject waiting;
            private boolean owed, plain, closed;
            private long owedSince;
            private volatile long touched = SystemClock.elapsedRealtime();
            private volatile HttpURLConnection line;
            private volatile Thread listener;

            Wire(Context context, Room room, String only, long pollMs, Poster poster, Callback<Map<String, Seat>> callback) {
                app = app(context);
                store = store(context);
                code = room.code;
                this.only = only == null ? "" : only;
                this.pollMs = pollMs;
                this.poster = poster;
                this.callback = callback;
                start("Match sender", this::sending);
                listener = start("Match listener", this::listening);
            }

            private Thread start(String name, Runnable task) {
                Thread thread = new Thread(task, name);
                thread.setDaemon(true);
                thread.start();
                return thread;
            }

            long quiet() {
                return SystemClock.elapsedRealtime() - touched;
            }

            void send(JSONObject state, boolean must) {
                if (state == null) return;
                synchronized (lock) {
                    if (closed || owed && !must) return;
                    if (must && !owed) owedSince = SystemClock.elapsedRealtime();
                    waiting = state;
                    owed = must;
                    lock.notifyAll();
                }
            }

            void close() {
                synchronized (lock) {
                    if (closed) return;
                    closed = true;
                    lock.notifyAll();
                }
                final HttpURLConnection open = line;
                final Thread reader = listener;
                start("Match closer", () -> {
                    if (reader != null) reader.interrupt();
                    if (open != null) open.disconnect();
                });
            }

            private boolean over() {
                synchronized (lock) {
                    return closed;
                }
            }

            private void sending() {
                boolean fresh = false;
                int refused = 0;
                while (true) {
                    JSONObject state;
                    boolean must;
                    synchronized (lock) {
                        while (waiting == null && !closed) {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                return;
                            }
                        }
                        if (waiting == null || closed && !owed) return;
                        state = waiting;
                        must = owed;
                        if (must && SystemClock.elapsedRealtime() - owedSince > GIVE_UP_MS) return;
                    }
                    boolean sent = false;
                    long rest = 0L;
                    try {
                        if (plain) state.remove("m");
                        String token = token(store, fresh);
                        fresh = false;
                        request("PUT", spot("rooms/" + code + "/l/" + uid(store), token) + "&print=silent", state.toString(), JSON_TYPE);
                        touched = SystemClock.elapsedRealtime();
                        sent = true;
                        refused = 0;
                    } catch (HttpError e) {
                        if (e.code == 401 && !e.body.contains("denied")) fresh = true;
                        else if (e.code == 401 || e.code == 403) {
                            touched = SystemClock.elapsedRealtime();
                            if (++refused == 2 && !plain) plain = true;
                            else if (refused > 5) sent = true;
                        }
                        rest = 250L;
                    } catch (IOException e) {
                        rest = 350L;
                    } catch (JSONException | RuntimeException e) {
                        log(app, "Match sender: " + e);
                        rest = 1000L;
                    }
                    synchronized (lock) {
                        if (waiting == state && (sent || !must)) {
                            waiting = null;
                            owed = false;
                        }
                        if (rest > 0L) {
                            try {
                                lock.wait(rest);
                            } catch (InterruptedException e) {
                                return;
                            }
                        }
                    }
                }
            }

            private void listening() {
                int failed = 0;
                boolean fresh = false;
                while (!over()) {
                    try {
                        String token = token(store, fresh);
                        fresh = false;
                        if (failed < 3) {
                            long began = SystemClock.elapsedRealtime();
                            boolean spoke = stream(token);
                            if (over()) return;
                            failed = spoke && SystemClock.elapsedRealtime() - began > 5000L ? 0 : failed + 1;
                            rest(200L);
                            if (failed < 3) continue;
                        }
                        take("/", new JSONArray("[" + request("GET", spot(place(), token), null, null) + "]").opt(0));
                        rest(pollMs);
                    } catch (HttpError e) {
                        failed++;
                        fresh = e.code == 401 && !e.body.contains("denied");
                        rest(800L);
                    } catch (IOException e) {
                        if (!over()) rest(500L);
                    } catch (JSONException | RuntimeException e) {
                        if (over()) return;
                        failed++;
                        rest(800L);
                    }
                }
            }

            private void rest(long time) {
                synchronized (lock) {
                    if (closed) return;
                    try {
                        lock.wait(time);
                    } catch (InterruptedException ignored) {
                    }
                }
            }

            private String place() {
                return "rooms/" + code + "/l" + (only.isEmpty() ? "" : "/" + only);
            }

            private boolean stream(String token) throws IOException, JSONException {
                HttpURLConnection connection = (HttpURLConnection) new URL(spot(place(), token)).openConnection();
                boolean spoke = false;
                try {
                    connection.setConnectTimeout(6000);
                    connection.setReadTimeout((int) STREAM_QUIET_MS);
                    connection.setUseCaches(false);
                    connection.setRequestProperty("Accept", "text/event-stream");
                    connection.setRequestProperty("Accept-Encoding", "identity");
                    line = connection;
                    if (over()) return false;
                    int status = connection.getResponseCode();
                    if (status >= 400) throw new HttpError(status, connection.getErrorStream() == null ? "" : readText(connection.getErrorStream()));
                    String type = connection.getContentType();
                    if (type == null || !type.contains("event-stream")) throw new HttpError(400, "no stream");
                    java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(connection.getInputStream(), "UTF-8"), 1024);
                    String kind = "", row;
                    while (!over() && (row = reader.readLine()) != null) {
                        if (row.startsWith("event:")) {
                            kind = row.substring(6).trim();
                            if (kind.equals("cancel") || kind.equals("auth_revoked")) return spoke;
                        } else if (row.startsWith("data:")) {
                            touched = SystemClock.elapsedRealtime();
                            if (!kind.equals("put") && !kind.equals("patch")) continue;
                            JSONObject news = parse(row.substring(5).trim());
                            if (news == null) continue;
                            String path = string(news.opt("path"));
                            if (kind.equals("patch")) {
                                JSONObject parts = news.optJSONObject("data");
                                java.util.Iterator<String> keys = parts == null ? null : parts.keys();
                                while (keys != null && keys.hasNext()) {
                                    String key = keys.next();
                                    put(path + "/" + key, parts.opt(key));
                                }
                                tell();
                            } else {
                                take(path, news.opt("data"));
                            }
                            spoke = true;
                        }
                    }
                } finally {
                    line = null;
                    connection.disconnect();
                }
                return spoke;
            }

            private void take(String path, Object value) throws JSONException {
                touched = SystemClock.elapsedRealtime();
                put(path, value);
                tell();
            }

            private void put(String path, Object value) throws JSONException {
                List<String> steps = new ArrayList<>();
                if (!only.isEmpty()) steps.add(only);
                for (String step : path.split("/")) if (!step.isEmpty()) steps.add(step);
                boolean gone = value == null || value == JSONObject.NULL;
                if (steps.isEmpty()) {
                    List<String> old = new ArrayList<>();
                    java.util.Iterator<String> keys = live.keys();
                    while (keys.hasNext()) old.add(keys.next());
                    for (String key : old) live.remove(key);
                    JSONObject all = value instanceof JSONObject ? (JSONObject) value : null;
                    keys = all == null ? null : all.keys();
                    while (keys != null && keys.hasNext()) {
                        String key = keys.next();
                        live.put(key, all.opt(key));
                    }
                    return;
                }
                JSONObject at = live;
                for (int i = 0; i < steps.size() - 1; i++) {
                    JSONObject next = at.optJSONObject(steps.get(i));
                    if (next == null) {
                        if (gone) return;
                        next = new JSONObject();
                        at.put(steps.get(i), next);
                    }
                    at = next;
                }
                if (gone) at.remove(steps.get(steps.size() - 1));
                else at.put(steps.get(steps.size() - 1), value);
            }

            private void tell() {
                if (over()) return;
                final Map<String, Seat> heard = new HashMap<>();
                java.util.Iterator<String> keys = live.keys();
                while (keys.hasNext()) {
                    String uid = keys.next();
                    JSONObject one = live.optJSONObject(uid);
                    if (one == null) continue;
                    Seat seat = new Seat();
                    seat.uid = uid;
                    readSeat(seat, one);
                    heard.put(uid, seat);
                }
                poster.post(() -> {
                    if (!over()) callback.done(heard, null);
                });
            }
        }

        static void roomAgain(final Context context, final Room old, final Poster poster, final Callback<Room> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "The next match couldn't be made", (token, user) -> {
                for (int tries = 0; tries < 2; tries++) {
                    String next = string(new JSONArray("[" + request("GET", spot("rooms/" + old.code + "/nx", token), null, null) + "]").opt(0));
                    if (roomCode(next)) return joinRoom(app, store, token, user, next);
                    Room room = openRoom(app, store, token, user, old.mode, old.map, false, old.seats);
                    try {
                        request("PUT", spot("rooms/" + old.code + "/nx", token) + "&print=silent", JSONObject.quote(room.code), JSON_TYPE);
                        return room;
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        request("DELETE", spot("rooms/" + room.code, token), null, null);
                    }
                }
                throw new MatchError("The next match couldn't be made");
            });
        }

        private static int matchSlot(SharedPreferences store, String code) {
            int slot = store.getInt(KEY_MATCH_SLOT, 0) & 3;
            if (code.equals(store.getString(KEY_MATCH_CODE, ""))) return slot;
            slot = slot + 1 & 3;
            store.edit().putString(KEY_MATCH_CODE, code).putInt(KEY_MATCH_SLOT, slot).apply();
            return slot;
        }

        static void matchClaim(final Context context, final String code, final int score, final boolean last, final Replay replay, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            if (open()) {
                finish(poster, callback, POSTED, null);
                return;
            }
            if (!configured() || replay == null || score < 1 || score > MAX_SCORE) {
                finish(poster, callback, null, "This round can't be checked");
                return;
            }
            worker().execute(() -> {
                String why = NO_CONNECTION;
                for (int attempt = 0; attempt < 3; attempt++) {
                    try {
                        if (attempt > 0) Thread.sleep(retryDelayMs * attempt);
                        String token = token(store, false);
                        JSONObject entry = runEntry(app, store, token, score, false, replay, versionCode(app), "match run of " + score);
                        if (entry == null) {
                            finish(poster, callback, null, "Your run couldn't be checked");
                            return;
                        }
                        entry.put("g", code);
                        request("PUT", path("replays/" + URLEncoder.encode(uid(store), "UTF-8"), "m" + matchSlot(store, code), token) + "&print=silent", entry.toString(), JSON_TYPE);
                        if (last) ping(token);
                        log(app, "Match run of " + score + " sent to be checked");
                        finish(poster, callback, VERIFYING, null);
                        return;
                    } catch (HttpError e) {
                        log(app, "Match run of " + score + " was not accepted (" + e.getMessage() + ")");
                        finish(poster, callback, null, describe(e));
                        return;
                    } catch (IOException e) {
                        why = NO_CONNECTION;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (JSONException | RuntimeException e) {
                        why = describe(e);
                        break;
                    }
                }
                finish(poster, callback, null, why);
            });
        }

        static void matchPing(final Context context) {
            final SharedPreferences store = store(context);
            if (!configured()) return;
            worker().execute(() -> {
                try {
                    ping(token(store, false));
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
            });
        }

        static void crewLoad(final Context context, final Poster poster, final Callback<Crew> callback) {
            final SharedPreferences store = store(context);
            work(context, poster, callback, "Friends couldn't load", (token, user) -> {
                Crew crew = new Crew();
                JSONObject inbox = parse(request("GET", spot("inbox/" + user, token), null, null));
                JSONObject friends = parse(request("GET", spot("friends/" + user, token), null, null));
                if (friends != null) {
                    java.util.Iterator<String> keys = friends.keys();
                    while (keys.hasNext()) {
                        String uid = keys.next();
                        Friend friend = readFriend(uid, friends.optJSONObject(uid));
                        if (friend != null) crew.friends.add(friend);
                    }
                    java.util.Collections.sort(crew.friends, (a, b) -> a.seen != b.seen ? Long.compare(b.seen, a.seen) : a.name.compareToIgnoreCase(b.name));
                }
                readAsking(inbox == null ? null : inbox.optJSONObject("a"), friends, crew);
                readInvites(inbox == null ? null : inbox.optJSONObject("i"), friends, crew);
                StringBuilder who = new StringBuilder();
                for (Friend friend : crew.friends) who.append(who.length() == 0 ? "" : ",").append(friend.uid);
                store.edit().putInt(KEY_SEEN_FRIENDS, crew.friends.isEmpty() ? 0 : 1).putString(KEY_FRIEND_IDS, who.toString()).apply();
                return crew;
            });
        }

        private static void readAsking(JSONObject asking, JSONObject friends, Crew crew) {
            if (asking == null) return;
            java.util.Iterator<String> keys = asking.keys();
            while (keys.hasNext()) {
                String uid = keys.next();
                JSONObject one = asking.optJSONObject(uid);
                if (one == null || Boolean.TRUE.equals(one.opt("x")) || friends != null && friends.has(uid)) continue;
                Friend friend = readFriend(uid, one);
                if (friend != null) crew.asking.add(friend);
            }
            java.util.Collections.sort(crew.asking, (a, b) -> Long.compare(b.seen, a.seen));
        }

        private static void readInvites(JSONObject raw, JSONObject friends, Crew crew) {
            if (raw == null) return;
            java.util.Iterator<String> keys = raw.keys();
            while (keys.hasNext()) {
                String uid = keys.next();
                JSONObject one = raw.optJSONObject(uid);
                if (one == null || friends != null && !friends.has(uid)) continue;
                Invite invite = new Invite();
                invite.uid = uid;
                invite.code = string(one.opt("r"));
                invite.name = cleanName(string(one.opt("n")));
                invite.mode = (int) Math.max(0L, Math.min(MATCH_NAMES.length - 1, number(one.opt("m"))));
                invite.at = number(one.opt("t"));
                if (!roomCode(invite.code) || invite.name.isEmpty() || Math.abs(now() - invite.at) > 180000L) continue;
                if (!nameAllowed(invite.name)) invite.name = "Player";
                crew.invites.add(invite);
            }
            java.util.Collections.sort(crew.invites, (a, b) -> Long.compare(b.at, a.at));
        }

        static void mail(final Context context, final Poster poster, final Callback<Crew> callback) {
            final SharedPreferences store = store(context);
            if (!configured() || uid(store).isEmpty()) return;
            work(context, poster, callback, "", (token, user) -> {
                Crew crew = new Crew();
                JSONObject inbox = parse(request("GET", spot("inbox/" + user, token), null, null));
                if (inbox == null) return crew;
                readAsking(inbox.optJSONObject("a"), null, crew);
                readInvites(inbox.optJSONObject("i"), null, crew);
                return crew;
            });
        }

        private static Friend readFriend(String uid, JSONObject one) {
            if (one == null) return null;
            Friend friend = new Friend();
            friend.uid = uid;
            friend.name = cleanName(string(one.opt("n")));
            if (friend.name.isEmpty()) return null;
            if (!nameAllowed(friend.name)) friend.name = "Player";
            friend.seen = number(one.opt("t"));
            friend.online = Boolean.TRUE.equals(one.opt("o")) && Math.abs(now() - friend.seen) < HERE_MS;
            friend.score = (int) Math.max(0L, Math.min(MAX_SCORE, number(one.opt("s"))));
            friend.look = look(one.opt("y"));
            friend.handle = shownHandle(string(one.opt("h")));
            return friend;
        }

        private static JSONObject friendEntry(Context app, SharedPreferences store, int less, boolean fresh) throws JSONException {
            JSONObject entry = seatEntry(app);
            entry.remove("j");
            if (less > 1) entry.remove("y");
            else if (!allows(store, PREF_PROFILE_LOOK)) {
                if (fresh) entry.remove("y");
                else entry.put("y", JSONObject.NULL);
            }
            int score = posted(store);
            if (less == 0 && score > 0 && allows(store, PREF_PROFILE_SCORE)) entry.put("s", score);
            else if (less == 0 && !fresh) entry.put("s", JSONObject.NULL);
            if (less < 2 && !handle(store).isEmpty()) entry.put("h", handle(store));
            boolean shows = allows(store, PREF_PROFILE_ONLINE);
            if (!shows) entry.put("t", 0);
            if (less < 2 && shows && here > 0) entry.put("o", true);
            else if (less < 2 && !fresh) entry.put("o", JSONObject.NULL);
            return entry;
        }

        private static final String KEY_FRIEND_IDS = "friendIds";
        static final long HERE_MS = 200000L, HERE_EVERY_MS = 90000L;
        private static volatile int here;
        private static long hereTold = -HERE_EVERY_MS;
        private static Handler hereClock;

        static void shown(final Context context, boolean open) {
            final Context app = app(context);
            here = Math.max(0, here + (open ? 1 : -1));
            if (hereClock == null) hereClock = new Handler(Looper.getMainLooper());
            hereClock.removeCallbacksAndMessages(null);
            if (here > 0) hereAgain(app);
            else hereClock.postDelayed(() -> {
                if (here == 0) tellHere(app, false);
            }, 2500L);
        }

        private static void hereAgain(final Context app) {
            if (here == 0) return;
            if (SystemClock.elapsedRealtime() - hereTold >= HERE_EVERY_MS - 2000L) tellHere(app, true);
            hereClock.postDelayed(() -> hereAgain(app), 15000L);
        }

        private static void tellHere(final Context context, final boolean open) {
            final SharedPreferences store = store(context);
            final String ids = text(store, KEY_FRIEND_IDS);
            if (ids.isEmpty() || !configured() || uid(store).isEmpty() || !allows(store, PREF_PROFILE_ONLINE)) return;
            hereTold = open ? SystemClock.elapsedRealtime() : -HERE_EVERY_MS;
            fetchPool().execute(() -> {
                try {
                    String token = token(store, false), user = uid(store);
                    if (open != here > 0) return;
                    JSONObject all = new JSONObject();
                    for (String id : ids.split(",")) all.put(id + "/" + user + "/t", serverTime()).put(id + "/" + user + "/o", open ? Boolean.TRUE : JSONObject.NULL);
                    try {
                        request("PATCH", spot("friends", token) + "&print=silent", all.toString(), JSON_TYPE);
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                        for (String id : ids.split(",")) {
                            JSONObject one = new JSONObject().put("t", serverTime()).put("o", open ? Boolean.TRUE : JSONObject.NULL);
                            try {
                                request("PATCH", spot("friends/" + id + "/" + user, token) + "&print=silent", one.toString(), JSON_TYPE);
                            } catch (HttpError ignored) {
                            }
                        }
                    }
                } catch (IOException | JSONException | RuntimeException ignored) {
                }
            });
        }

        static void forgetDeclined(final Context context, final Poster poster, final Callback<Integer> callback) {
            work(context, poster, callback, "That didn't work. Try again later", (token, user) -> {
                JSONObject asking = parse(request("GET", spot("inbox/" + user + "/a", token), null, null)), gone = new JSONObject();
                java.util.Iterator<String> keys = asking == null ? null : asking.keys();
                while (keys != null && keys.hasNext()) {
                    String uid = keys.next();
                    JSONObject one = asking.optJSONObject(uid);
                    if (one != null && Boolean.TRUE.equals(one.opt("x"))) gone.put("inbox/" + user + "/a/" + uid, JSONObject.NULL);
                }
                if (gone.length() > 0) request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), gone.toString(), JSON_TYPE);
                return gone.length();
            });
        }

        static void dropFriends(final Context context, final Poster poster, final Callback<Integer> callback) {
            final SharedPreferences store = store(context);
            work(context, poster, callback, "That didn't work. Try again later", (token, user) -> {
                JSONObject friends = parse(request("GET", spot("friends/" + user, token), null, null)), gone = new JSONObject();
                java.util.Iterator<String> keys = friends == null ? null : friends.keys();
                int count = 0;
                while (keys != null && keys.hasNext()) {
                    String uid = keys.next();
                    gone.put("friends/" + uid + "/" + user, JSONObject.NULL).put("friends/" + user + "/" + uid, JSONObject.NULL);
                    count++;
                }
                if (count > 0) request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), gone.toString(), JSON_TYPE);
                store.edit().putString(KEY_FRIEND_IDS, "").putInt(KEY_SEEN_FRIENDS, 0).apply();
                return count;
            });
        }

        static void friendAsk(final Context context, final String rawName, final String knownUid, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "You already asked, or they can't be added", (token, user) -> {
                ready(app, store, token);
                String uid = knownUid;
                if (uid == null || uid.isEmpty()) {
                    String handle = cleanHandle(rawName);
                    if (handle.length() < HANDLE_MIN) throw new MatchError("Type their whole @handle");
                    uid = handleOwner(handle);
                    if (uid.isEmpty()) throw new MatchError("No player has the handle @" + handle);
                }
                if (uid.equals(user)) throw new MatchError("That's you");
                String known = request("GET", spot("friends/" + user + "/" + uid + "/n", token), null, null).trim();
                if (known.startsWith("\"")) throw new MatchError("You're already friends");
                JSONObject theirs = parse(request("GET", spot("inbox/" + user + "/a/" + uid, token), null, null));
                if (theirs != null) {
                    accept(app, store, token, user, uid, cleanName(string(theirs.opt("n"))));
                    return "friends";
                }
                try {
                    JSONObject closed = parse(request("GET", spot("privacy/" + uid, token), null, null));
                    if (closed != null && Boolean.TRUE.equals(closed.opt("r"))) throw new MatchError("They don't take friend requests");
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403) throw e;
                }
                JSONObject update = new JSONObject();
                update.put("asks/" + user, serverTime());
                JSONObject note = new JSONObject().put("n", name(store)).put("t", serverTime());
                if (!handle(store).isEmpty()) note.put("h", handle(store));
                update.put("inbox/" + uid + "/a/" + user, note);
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                return "asked";
            });
        }

        private static void accept(Context app, SharedPreferences store, String token, String user, String uid, String theirName) throws IOException, JSONException, MatchError {
            String owned = string(new JSONArray("[" + request("GET", spot("scores/" + uid + "/n", token), null, null) + "]").opt(0));
            if (!owned.isEmpty()) theirName = owned;
            JSONObject theirs = null;
            try {
                theirs = parse(request("GET", spot("at/" + uid, token), null, null));
            } catch (HttpError e) {
                if (e.code != 401 && e.code != 403) throw e;
            }
            String handle = theirs == null ? "" : string(theirs.opt("h"));
            for (int tries = 0; tries < 3; tries++) {
                JSONObject update = new JSONObject();
                JSONObject them = new JSONObject().put("n", theirName).put("t", 0);
                if (!handle.isEmpty() && tries < 2) them.put("h", handle);
                update.put("friends/" + user + "/" + uid, them);
                update.put("friends/" + uid + "/" + user, friendEntry(app, store, tries, true));
                update.put("inbox/" + user + "/a/" + uid, JSONObject.NULL);
                try {
                    request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                    break;
                } catch (HttpError e) {
                    if (e.code != 401 && e.code != 403 || tries > 1) throw e;
                }
            }
            store.edit().putInt(KEY_SEEN_FRIENDS, 1).remove(KEY_FRIENDS_TOLD).apply();
        }

        static void friendAnswer(final Context context, final Friend friend, final boolean yes, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            work(context, poster, callback, "That request is gone", (token, user) -> {
                ready(app, store, token);
                if (yes) accept(app, store, token, user, friend.uid, friend.name);
                else request("PUT", spot("inbox/" + user + "/a/" + friend.uid + "/x", token) + "&print=silent", "true", JSON_TYPE);
                return yes ? "friends" : "declined";
            });
        }

        static void friendDrop(final Context context, final String uid, final Poster poster, final Callback<String> callback) {
            work(context, poster, callback, "They couldn't be removed", (token, user) -> {
                JSONObject update = new JSONObject();
                update.put("friends/" + user + "/" + uid, JSONObject.NULL);
                update.put("friends/" + uid + "/" + user, JSONObject.NULL);
                request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), update.toString(), JSON_TYPE);
                return "removed";
            });
        }

        static void friendInvite(final Context context, final Friend friend, final Room room, final Poster poster, final Callback<String> callback) {
            final SharedPreferences store = store(context);
            work(context, poster, callback, "They can't be invited, or they turned invites off", (token, user) -> {
                JSONObject invite = new JSONObject().put("r", room.code).put("m", room.mode).put("n", name(store)).put("t", serverTime());
                request("PUT", spot("inbox/" + friend.uid + "/i/" + user, token) + "&print=silent", invite.toString(), JSON_TYPE);
                return "invited";
            });
        }

        static void inviteDone(final Context context, final Invite invite) {
            work(context, null, null, "", (token, user) -> {
                request("DELETE", spot("inbox/" + user + "/i/" + invite.uid, token), null, null);
                return null;
            });
        }

        static void crewShare(final Context context, final List<Friend> friends) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            if (friends == null || friends.isEmpty() || name(store).isEmpty()) return;
            final StringBuilder who = new StringBuilder(name(store)).append('|').append(posted(store));
            for (String key : new String[] {PREF_PROFILE_ONLINE, PREF_PROFILE_SCORE, PREF_PROFILE_LOOK}) who.append(allows(store, key) ? '+' : '-');
            for (Friend friend : friends) who.append('|').append(friend.uid);
            Map<String, ?> all = store.getAll();
            Object at = all.get(KEY_FRIENDS_AT);
            long gone = now() - (at instanceof Long ? (Long) at : 0L);
            if (gone >= 0L && gone < FRIENDS_EVERY_MS && who.toString().equals(text(store, KEY_FRIENDS_TOLD))) return;
            work(context, null, null, "", (token, user) -> {
                boolean told = false;
                for (int tries = 0; tries < 3 && !told; tries++) {
                    JSONObject update = new JSONObject(), mine = friendEntry(app, store, tries, false);
                    java.util.Iterator<String> keys = mine.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        for (Friend friend : friends) update.put(friend.uid + "/" + user + "/" + key, mine.opt(key));
                    }
                    try {
                        request("PATCH", spot("friends", token) + "&print=silent", update.toString(), JSON_TYPE);
                        told = true;
                    } catch (HttpError e) {
                        if (e.code != 401 && e.code != 403) throw e;
                    }
                }
                if (!told && friends.size() > 1) {
                    List<Friend> lost = new ArrayList<>();
                    for (Friend friend : friends) {
                        try {
                            request("PATCH", spot("friends/" + friend.uid + "/" + user, token) + "&print=silent", friendEntry(app, store, 2, false).toString(), JSON_TYPE);
                        } catch (HttpError e) {
                            if (e.code != 401 && e.code != 403) throw e;
                            lost.add(friend);
                        }
                    }
                    if (lost.size() < friends.size()) for (Friend friend : lost) request("DELETE", spot("friends/" + user + "/" + friend.uid, token), null, null);
                }
                store.edit().putString(KEY_FRIENDS_TOLD, who.toString()).putLong(KEY_FRIENDS_AT, now()).apply();
                return null;
            });
        }

        private static List<Entry> list(JSONObject reply, boolean verified) {
            List<Entry> entries = new ArrayList<>();
            if (reply == null) return entries;
            java.util.Iterator<String> keys = reply.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject raw = reply.optJSONObject(key);
                if (raw == null) continue;
                Entry entry = entry(key, raw, verified);
                if (entry.score > 0 && !entry.name.isEmpty()) entries.add(entry);
            }
            java.util.Collections.sort(entries, BOARD_ORDER);
            return entries;
        }

        static void confirm(List<Entry> entries, List<Entry> checked, int size) {
            if (checked == null) return;
            Map<String, Integer> best = new HashMap<>();
            int lowest = checked.size() >= size && !checked.isEmpty() ? checked.get(checked.size() - 1).score : 0;
            for (Entry entry : checked) best.put(entry.uid, entry.score);
            for (Entry entry : entries) {
                Integer proved = best.get(entry.uid);
                entry.verified = proved != null ? proved >= entry.score : entry.verified && entry.score <= lowest;
            }
        }

        private static boolean listed(List<Entry> entries, String user) {
            for (Entry entry : entries) if (entry.uid.equals(user)) return true;
            return false;
        }

        private static synchronized ExecutorService fetchPool() {
            if (fetchPool == null) {
                fetchPool = Executors.newFixedThreadPool(3, task -> {
                    Thread thread = new Thread(task, "LeaderboardFetch");
                    thread.setDaemon(true);
                    return thread;
                });
            }
            return fetchPool;
        }

        private static Future<String> later(final String address) {
            return fetchPool().submit(() -> request("GET", address, null, null));
        }

        private static JSONObject result(Future<String> reply) throws IOException, JSONException {
            if (reply == null) return null;
            try {
                return parse(reply.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted");
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof IOException) throw (IOException) cause;
                if (cause instanceof JSONException) throw (JSONException) cause;
                if (cause instanceof RuntimeException) throw (RuntimeException) cause;
                throw new IOException(String.valueOf(cause));
            }
        }

        private static JSONObject quiet(Future<String> reply) {
            try {
                return result(reply);
            } catch (IOException | JSONException | RuntimeException e) {
                return null;
            }
        }

        static int rankAbove(JSONObject counts) {
            if (counts == null || !counts.has(COUNTS_DONE)) return 0;
            long above = 0L;
            java.util.Iterator<String> keys = counts.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (key.startsWith("s")) above += Math.max(0L, number(counts.opt(key)));
            }
            return (int) Math.min(Integer.MAX_VALUE - 1L, above + 1L);
        }

        static String countKey(int score) {
            return "s" + String.format(java.util.Locale.US, "%04d", Math.max(0, Math.min(MAX_SCORE, score)));
        }

        static int boardSize(int choice) {
            if (choice < 0) return BOARD_SIZES[DEFAULT_BOARD_SIZE];
            return BOARD_SIZES[Math.min(choice, BOARD_SIZES.length - 1)];
        }

        static void fetch(final Context context, final int limit, final int view, final int category, final Poster poster, final Callback<Board> callback) {
            if (!configured()) {
                finish(poster, callback, null, "The leaderboard is not set up in this build");
                return;
            }
            final SharedPreferences store = store(context);
            final Context app = app(context);
            worker().execute(() -> {
                try {
                    Board board = new Board();
                    int thisWeek = week(now());
                    int size = Math.max(1, Math.min(MAX_BOARD_SIZE, limit));
                    boolean weekly = view == VIEW_WEEKLY || view == VIEW_VERIFIED_WEEKLY;
                    boolean verified = view == VIEW_VERIFIED_ALL_TIME || view == VIEW_VERIFIED_WEEKLY;
                    final boolean free = open();
                    Future<Page> paged = free ? null : fetchPool().submit(() -> page(category));
                    Mine known = null;
                    IOException offline = null;
                    try {
                        known = mine(store);
                    } catch (IOException e) {
                        offline = e;
                    } catch (JSONException | RuntimeException e) {
                        log(app, "Your own leaderboard entry could not be read: " + e);
                    }
                    JSONObject data = null;
                    try {
                        if (!free) data = paged.get().data;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IOException("Interrupted");
                    } catch (ExecutionException e) {
                        if (offline != null || category != EVERYONE) throw new IOException(String.valueOf(e.getCause()));
                    }
                    if (data != null && category == EVERYONE && now() - number(data.opt("t")) > PAGE_OLD_MS) data = null;
                    List<Entry> entries = new ArrayList<>();
                    JSONObject counts = null;
                    if (free) {
                        entries = openRows(store, category, weekly, size, thisWeek);
                    } else if (data != null) {
                        if (!weekly || number(data.opt("w")) == thisWeek) {
                            String part = (verified ? "v" : "") + (weekly ? "k" : "a");
                            JSONArray rows = data.optJSONArray(part);
                            for (int i = 0; rows != null && i < rows.length() && entries.size() < size; i++) {
                                Entry entry = rowEntry(rows.optJSONArray(i));
                                if (entry != null) entries.add(entry);
                            }
                            counts = data.optJSONObject(part + "c");
                        }
                    } else if (category == EVERYONE) {
                        size = Math.min(size, DIRECT_ROWS);
                        entries = direct(weekly, verified, size, thisWeek);
                    }
                    board.weekEnds = weekEnds(thisWeek);
                    Entry own = ownEntry(store, known, category, weekly, verified, thisWeek);
                    placeOwn(entries, own, size);
                    int rank = 0;
                    if (own != null && counts != null && !listed(entries, own.uid)) {
                        long above = 0L;
                        java.util.Iterator<String> keys = counts.keys();
                        while (keys.hasNext()) {
                            String key = keys.next();
                            if (number(key) > own.score) above += Math.max(0L, number(counts.opt(key)));
                        }
                        rank = (int) Math.min(Integer.MAX_VALUE - 1L, Math.max(above, entries.size()) + 1L);
                    }
                    if (known != null) {
                        board.verdictKnown = true;
                        board.verifying = known.waiting;
                        if (known.verdict != null) {
                            board.verdictScore = (int) number(known.verdict.opt("s"));
                            board.verdictOk = Boolean.TRUE.equals(known.verdict.opt("ok"));
                            board.verdictWhy = string(known.verdict.opt("why"));
                            board.verdictTime = number(known.verdict.opt("t"));
                        }
                        board.mineMissing = known.all == null;
                        if (board.mineMissing && posted(store) > 0) {
                            store.edit().putInt(KEY_POSTED, 0).apply();
                            log(app, "Your leaderboard entry was cleared after a long break. Your next score will post again");
                        }
                    }
                    switch (view) {
                        case VIEW_ALL_TIME: board.allTime = entries; board.mineAllTime = own; board.rankAllTime = rank; break;
                        case VIEW_WEEKLY: board.weekly = entries; board.mineWeekly = own; board.rankWeekly = rank; break;
                        case VIEW_VERIFIED_ALL_TIME: board.verifiedAllTime = entries; board.mineVerifiedAllTime = own; board.rankVerifiedAllTime = rank; break;
                        default: board.verifiedWeekly = entries; board.mineVerifiedWeekly = own; board.rankVerifiedWeekly = rank; break;
                    }
                    board.loaded[view] = true;
                    board.loadedAt[view] = now();
                    finish(poster, callback, board, null);
                } catch (IOException | JSONException | RuntimeException e) {
                    log(app, "Loading the leaderboard failed: " + e);
                    finish(poster, callback, null, describe(e));
                }
            });
        }

        private static List<Entry> direct(boolean weekly, boolean verified, int size, int week) throws IOException, JSONException {
            String range = weekly ? "?orderBy=%22k%22&startAt=" + (week * WEEK_KEY + 1) + "&endAt=" + (week * WEEK_KEY + MAX_SCORE) + "&limitToLast=" + size
                    : "?orderBy=%22s%22&startAt=1&limitToLast=" + size;
            Future<String> top = later(base() + "/" + (verified ? "v" : "") + (weekly ? "weekly" : "scores") + ".json" + range);
            Future<String> proof = verified ? null : later(base() + "/" + (weekly ? "vweekly" : "vscores") + ".json" + range);
            List<Entry> entries = list(result(top), verified);
            JSONObject checked = quiet(proof);
            if (checked != null) confirm(entries, list(checked, true), size);
            return entries;
        }

        static void leave(final Context context, final Poster poster, final Callback<Boolean> callback) {
            final SharedPreferences store = store(context);
            final Context app = app(context);
            final Runnable forget = () -> {
                store.edit().remove(KEY_BEST).remove(KEY_CLASSIC).remove(KEY_SECONDS).remove(KEY_FLAPS).remove(KEY_SEAL)
                        .remove(KEY_POSTED).remove(KEY_WEEK_POSTED).remove(KEY_WEEK).remove(KEY_NAME).remove(KEY_NAME_SENT)
                        .remove(KEY_UID).remove(KEY_REFRESH).remove(KEY_NAME_CLAIMED).remove(KEY_NAME_TAKEN).remove(KEY_REPLAY_BEST)
                        .remove(KEY_REPLAY_WEEK_BEST).remove(KEY_REPLAY_WEEK).remove(KEY_BIRD_LOOK).remove(KEY_BIRD_SEAL).remove(KEY_HANDLE).remove(KEY_CHECKED_IN).putBoolean(KEY_ASKED, true).apply();
                synchronized (Leaderboard.class) {
                    idToken = null;
                }
            };
            if (!configured() || uid(store).isEmpty()) {
                forget.run();
                finish(poster, callback, true, null);
                return;
            }
            worker().execute(() -> {
                try {
                    String token = token(store, false);
                    String user = uid(store);
                    try {
                        JSONObject friends = parse(request("GET", spot("friends/" + user, token), null, null)), gone = new JSONObject();
                        java.util.Iterator<String> others = friends == null ? null : friends.keys();
                        while (others != null && others.hasNext()) gone.put(others.next() + "/" + user, JSONObject.NULL);
                        if (gone.length() > 0) request("PATCH", spot("friends", token) + "&print=silent", gone.toString(), JSON_TYPE);
                    } catch (HttpError ignored) {
                    }
                    for (String branch : new String[] {"privacy", "seen", "skins", "friends", "inbox", "replays", "verdicts", "vscores", "vweekly", "modes", "profiles", "buy", "wallet"}) {
                        try {
                            request("DELETE", path(branch, user, token), null, null);
                        } catch (HttpError ignored) {
                        }
                    }
                    request("DELETE", path("scores", user, token), null, null);
                    String handle = handle(store);
                    if (!handle.isEmpty()) {
                        try {
                            JSONObject gone = new JSONObject().put("handles/" + handle, JSONObject.NULL).put("at/" + user, JSONObject.NULL);
                            request("PATCH", base() + "/.json?print=silent&auth=" + URLEncoder.encode(token, "UTF-8"), gone.toString(), JSON_TYPE);
                        } catch (HttpError ignored) {
                        }
                    }
                    try {
                        request("DELETE", path("renames", user, token), null, null);
                    } catch (HttpError ignored) {
                    }
                    request("DELETE", path("weekly", user, token), null, null);
                    request("DELETE", path("sessions", user, token), null, null);
                    touch(user, token);
                    String claimed = text(store, KEY_NAME_CLAIMED);
                    if (!claimed.isEmpty()) request("DELETE", path("names", claimed, token), null, null);
                    if (!onDevice()) try {
                        request("POST", DELETE_ACCOUNT_URL + "?key=" + URLEncoder.encode(API_KEY.trim(), "UTF-8"),
                                new JSONObject().put("idToken", token).toString(), JSON_TYPE);
                    } catch (IOException ignored) {
                    }
                    forget.run();
                    log(app, "Leaderboard entry removed");
                    finish(poster, callback, true, null);
                } catch (IOException | JSONException | RuntimeException e) {
                    log(app, "Removing the leaderboard entry failed: " + e);
                    finish(poster, callback, false, describe(e));
                }
            });
        }
    }

    public static boolean isUsableKey(int code) {
        if (code == KeyEvent.KEYCODE_UNKNOWN) return true;
        if (code < 0 || code > KeyEvent.getMaxKeyCode()) return false;
        switch (code) {
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_HOME:
            case KeyEvent.KEYCODE_POWER:
            case KeyEvent.KEYCODE_APP_SWITCH:
            case KeyEvent.KEYCODE_VOLUME_UP:
            case KeyEvent.KEYCODE_VOLUME_DOWN:
            case KeyEvent.KEYCODE_VOLUME_MUTE:
            case KeyEvent.KEYCODE_SLEEP:
            case KeyEvent.KEYCODE_WAKEUP:
            case KeyEvent.KEYCODE_ASSIST:
            case KeyEvent.KEYCODE_VOICE_ASSIST:
            case KeyEvent.KEYCODE_ENDCALL:
            case KeyEvent.KEYCODE_CALL:
                return false;
            default:
                return true;
        }
    }

    public static final int SCORE_POINT_END = 0;
    public static final int SCORE_POINT_MIDDLE = 1;
    public static final int SCORE_POINT_START = 2;
    public static final int SCORE_POINT_CLASSIC = 3;
    public static final int TILT_STYLE_SMOOTH = 0;
    public static final int TILT_STYLE_CLASSIC = 1;
    public static final int HITBOX_SHAPE_BIRD = 0;
    public static final int HITBOX_SHAPE_SQUARE = 1;
    public static final int GAP_PLACEMENT_EVEN = 0;
    public static final int GAP_PLACEMENT_CLASSIC = 1;
    public static final int FLASH_FADE_EVEN = 0;
    public static final int FLASH_FADE_SHARP = 1;

    private static final String PROFILE_PREFS_PREFIX = "FlappyBirdProfile_";
    private static final String PROFILE_SAVED_AT = "profile_saved_at";
    private static final String STATE_PAGE = "settings_page";
    private static final String KEY_HIGH_SCORE = "highScore";
    public static final String KEY_EARNED_HIGH_SCORE = "earnedHighScore";
    public static final String KEY_HIGH_SCORE_ASSISTS = "highScoreAssists";
    public static final String KEY_HIGH_SCORE_SEAL = "highScoreSeal";
    public static final String KEY_INSTALL_SALT = "installSalt";
    private static final int REQUEST_EXPORT_LOG = 4103;
    private static final int LOG_VIEW_LINES = 500;
    private static final int LOG_SHARE_CHARS = 100000;
    private static final String EXPORT_FORMAT = "flappy-bird-settings";
    private static final int EXPORT_VERSION = 1;
    private static final int REQUEST_EXPORT = 4101;
    private static final int REQUEST_IMPORT = 4102;
    private static final int MAX_IMPORT_BYTES = 512 * 1024;
    private static final float CLASSIC_GRAVITY = 0.75f;
    private static final float CLASSIC_FLAP = 0.78f;
    private static final float CLASSIC_SPEED = 0.91f;
    private static final float CLASSIC_GAP = 0.91f;
    private static final float CLASSIC_SPACING = 0.8f;
    private static final float CLASSIC_MAX_FALL_SPEED = 1.25f;
    private static final float CLASSIC_WING_SPEED = 1.7f;
    private static final int CLASSIC_TILT_UP = 20;
    private static final int CLASSIC_TILT_DOWN = 90;
    private static final int CLASSIC_FLASH_LENGTH = 1000;
    private static final int CLASSIC_BIRD_POSITION = 31;
    private static final int CLASSIC_START_HEIGHT = 36;
    private static final String PREF_TEXT_EDITOR_WARNED = "pref_text_editor_warned";
    private static final String PREF_TEXT_EDITOR_NOTES = "pref_text_editor_notes";
    private static final int MAX_TEXT_CHARS = 200000;
    private static final int MAX_TEXT_LINES = 5000;
    private static final int MAX_LINE_CHARS = 2000;
    private static final int MAX_LISTED_PROBLEMS = 15;
    private static final Pattern NUMBER_TEXT = Pattern.compile(
            "^\\+?(-?(?:[0-9]{1,9}(?:[.,][0-9]{0,6})?|[.,][0-9]{1,6}))\\s*(x|%|ms|s|sec|deg|degrees|points?|pts?)?$",
            Pattern.CASE_INSENSITIVE);
    private static final String TEXT_HEADER = "# Flappy Bird settings\n"
            + "# Change a value after the = sign, then tap Apply.\n"
            + "# Lines that start with # are notes and are ignored.\n"
            + "# Values outside the allowed range are moved back inside it.\n"
            + "# Type default as a value to go back to the default.\n"
            + "# Settings you delete keep their current value.\n";
    private static final String CLASSIC_SUMMARY = "Matches the flight, pipes and scoring of the 2013 Android game";
    public static final String PROJECT_URL = "https://github.com/FlappyRecreator/FlappyB64bitAndroid";
    private static final String MADE_BY = "Breathe";
    public static final String APP_NAME = "Flappy Bird Recreation";
    private static final int[] CRASH_FLASH_COLORS = {0xFFFFFFFF, 0xFFFF3B30, 0xFFFFD23F, 0xFF000000};
    private static final int PROFILE_COUNT = 3;
    private static final long SAVE_DELAY_MS = 250L;
    private static final long CAPTION_VISIBLE_MS = 2200L;
    private static final int MAX_LIGHTNING_SCORES = 24;
    private static final int MAX_SCORE_VALUE = 1000000;

    private static final int WEATHER_STORM = 2;
    private static final int WEATHER_SNOW = 3;

    private static final int UNIT_TIMES = 0;
    private static final int UNIT_PERCENT = 1;
    private static final int UNIT_POINTS = 2;
    private static final int UNIT_SCORE = 3;
    private static final int UNIT_DEGREES = 4;
    private static final int UNIT_MS = 5;
    private static final int UNIT_SECONDS = 6;

    private static final int COLOR_ON = 0xFFE8ECF6, COLOR_PRIMARY = 0xFFFFD23F, COLOR_SKY = 0xFF63D2E0;

    private final Random random = new Random();
    private final List<Setting> settings = new ArrayList<>();
    private final Map<String, Setting> settingsByKey = new HashMap<>();
    private final Set<Setting> unsaved = new LinkedHashSet<>();

    private SharedPreferences prefs;
    private SettingsPreviewView previewView;
    private float density;

    private ToggleSetting wingAnimation;
    private ToggleSetting dayNight;
    private ToggleSetting randomPipeColors;
    private ToggleSetting movingPipes;
    private ToggleSetting goldenPipes;
    private ToggleSetting screenShake;
    private ToggleSetting motionBlur;
    private ToggleSetting drunkMode;
    private ToggleSetting vibration;
    private ChoiceSetting background;
    private ChoiceSetting weather;
    private ChoiceSetting pipeColor;
    private NumberSetting drunkStrength;
    private ToggleSetting crashFlash;
    private ToggleSetting fixedStep;
    private ChoiceSetting resetTo;
    private ToggleSetting birdTilt;
    private NumberSetting maxFall;
    private ToggleSetting sound;
    private ToggleSetting keyboard;
    private final List<KeySetting> keySettings = new ArrayList<>();
    private Map<String, Setting> textNames;
    private List<HiddenValue> hiddenValues;
    private ToggleSetting activityLog;
    private final Map<String, String> loggedValues = new HashMap<>();
    private String changeSource;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(roomier(base));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        setTheme(R.style.Theme_Material3Expressive_Dark_NoActionBar);
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        Leaderboard.wake(this);
        adoptOldHighScore(prefs);
        Object logSetting = prefs.getAll().get(PREF_ACTIVITY_LOG_ENABLED);
        ActivityLog.setEnabled(!(logSetting instanceof Boolean) || (Boolean) logSetting);
        density = getResources().getDisplayMetrics().density;
        Object calm = prefs.getAll().get(PREF_CALM), size = prefs.getAll().get(PREF_TEXT_SIZE);
        Flap.calm = Boolean.TRUE.equals(calm);
        textScale = size instanceof Integer ? textScales[Math.max(0, Math.min(2, (Integer) size))] : 1f;
        Flap.meet(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        previewView = new SettingsPreviewView(this);
        bindLayout();
        hideSystemBars();
        stage.addView(previewView, new FrameLayout.LayoutParams(MATCH, MATCH));
        previewView.setHostResumed(false);
        buildPages();
        createSettings();
        bindRows();
        readAll(prefs.getAll());
        resolveAllKeyConflicts(null);
        for (Setting setting : settings) loggedValues.put(setting.key, setting.textValue());
        ActivityLog.add(this, "SETTINGS", "Settings opened");
        refreshBoardName();
        syncAllViews();
        refreshDependencies(false, true);
        refreshSlots();
        buildHome();
        pushPreview();
        int start = savedInstanceState == null ? HOME : savedInstanceState.getInt(STATE_PAGE, HOME);
        goHome(0);
        if (start >= 0) openPage(start, 0, null);
        if (!isDisclaimerShown()) showDisclaimerDialog();
    }

    private static final float[] textScales = {0.88f, 1f, 1.2f};

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        preferSmoothDisplay(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Leaderboard.shown(this, true);
        hideSystemBars();
        awake = true;
        if (previewView != null) previewView.setHostResumed(frame.getVisibility() == View.VISIBLE);
        if (lightView != null) lightView.onResume();
        if (currentPage == P_ABOUT) refreshAbout();
        if (currentPage == P_REPLAYS) refreshReplayHero();
        refreshBoardName();
        refreshHome();
        if (sky != null) sky.invalidate();
        if (scene != null) scene.invalidate();
        root.removeCallbacks(readyPages);
        root.postDelayed(readyPages, 900L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Leaderboard.shown(this, false);
        awake = false;
        flushSave();
        if (root != null) root.removeCallbacks(readyPages);
        if (isFinishing()) ActivityLog.add(this, "SETTINGS", "Settings closed");
        if (previewView != null) previewView.setHostResumed(false);
        if (lightView != null) {
            lightView.onPause();
            prefs.edit().remove(MainActivity.KEY_LIGHTS_TRYING).apply();
        }
    }

    @Override
    protected void onDestroy() {
        if (root != null) {
            root.removeCallbacks(saveRunnable);
            root.removeCallbacks(hideCaptionRunnable);
            root.removeCallbacks(readyPages);
            root.removeCallbacks(startLight);
            stopGlide();
            dropLight();
        }
        if (replayHeroWorker != null) replayHeroWorker.shutdownNow();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_PAGE, currentPage);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }

    private boolean isDisclaimerShown() {
        Object shown = prefs.getAll().get(PREF_SETTINGS_DISCLAIMER_SHOWN);
        return shown instanceof Boolean && (Boolean) shown;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private boolean updateChecking;

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    public static final String[] PIPE_COLOR_NAMES = {"Green", "Red", "Blue", "Yellow", "White", "Pink", "Black", "Purple", "Orange",
            "Teal", "Sky", "Mint", "Brown", "Navy", "Wine"};
    private static final int[] PIPE_COLORS = {0xFF73BF2E, 0xFFCF5B55, 0xFF638ED4, 0xFFDCC357, 0xFFE6E9EA, 0xFFDD84C7, 0xFF484B51, 0xFF9566CA,
            0xFFDD8D4C, 0xFF58B9AC, 0xFF8AC7EA, 0xFF83D2AC, 0xFFAC815B, 0xFF4F5E9E, 0xFFA14A62};
    public static final int PIPE_COLOR_COUNT = 15;
    public static final int CLASSIC_PIPE_COLOR_COUNT = 9;
    private static final int PIPE_OUTLINE = 0x543847;
    private static final int[][] PIPE_TINTS = {
            null,
            {0xFF9C8A, 0xA8262A, PIPE_OUTLINE},
            {0xA8D4FF, 0x2A55B0, PIPE_OUTLINE},
            {0xFFF6A0, 0xC09A1C, PIPE_OUTLINE},
            {0xF4F6F2, 0xA4ACB4, PIPE_OUTLINE},
            {0xFFC4F0, 0xC24FA6, PIPE_OUTLINE},
            {0x7A7E86, 0x1F2126, 0x101114},
            {0xD9B0FF, 0x5E2A9E, PIPE_OUTLINE},
            {0xFFD08A, 0xC2561A, PIPE_OUTLINE},
            {0x9FF2E2, 0x1E8A80, PIPE_OUTLINE},
            {0xD2F2FF, 0x4FA3D9, PIPE_OUTLINE},
            {0xD8FFE8, 0x3DAE7A, PIPE_OUTLINE},
            {0xE8C59A, 0x7A4A28, 0x3A2418},
            {0x8FA4E8, 0x1B2462, 0x121530},
            {0xE48A9E, 0x6B1530, 0x3A0E1C}};

    public static ColorFilter pipeColorFilter(int index) {
        if (index <= 0 || index >= PIPE_TINTS.length) return null;
        int[] tint = PIPE_TINTS[index];
        float[] matrix = pipeTintMatrix(tint[0], tint[1], tint[2]);
        return LightScene.teach(new ColorMatrixColorFilter(new ColorMatrix(matrix)), matrix);
    }

    static float[] pipeTintMatrix(int light, int dark, int outline) {
        double[] darkFrom = channels(0x558022);
        double[] along = minus(channels(0xE4FD8B), darkFrom);
        double[] across = minus(channels(PIPE_OUTLINE), darkFrom);
        double[] rest = {along[1] * across[2] - along[2] * across[1], along[2] * across[0] - along[0] * across[2], along[0] * across[1] - along[1] * across[0]};
        double[] darkTo = channels(dark);
        double[] alongTo = minus(channels(light), darkTo);
        double[] acrossTo = minus(channels(outline), darkTo);
        double[][] from = {{along[0], across[0], rest[0]}, {along[1], across[1], rest[1]}, {along[2], across[2], rest[2]}};
        double[][] inverse = invert3(from);
        float[] out = new float[20];
        for (int r = 0; r < 3; r++) {
            double[] to = {alongTo[r], acrossTo[r], 0};
            double offset = darkTo[r];
            for (int c = 0; c < 3; c++) {
                double value = to[0] * inverse[0][c] + to[1] * inverse[1][c] + to[2] * inverse[2][c];
                out[r * 5 + c] = (float) value;
                offset -= value * darkFrom[c];
            }
            out[r * 5 + 4] = (float) offset;
        }
        out[18] = 1f;
        return out;
    }

    private static double[] channels(int color) {
        return new double[] {(color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF};
    }

    private static double[] minus(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    private static double[][] invert3(double[][] m) {
        double a = m[0][0], b = m[0][1], c = m[0][2], d = m[1][0], e = m[1][1], f = m[1][2], g = m[2][0], h = m[2][1], i = m[2][2];
        double co0 = e * i - f * h, co1 = f * g - d * i, co2 = d * h - e * g;
        double det = a * co0 + b * co1 + c * co2;
        return new double[][] {
                {co0 / det, (c * h - b * i) / det, (b * f - c * e) / det},
                {co1 / det, (a * i - c * g) / det, (c * d - a * f) / det},
                {co2 / det, (b * g - a * h) / det, (a * e - b * d) / det}};
    }

    private static final String[] LOOK_NAMES = {"Natural", "Bright sun", "Dreamy", "Movie", "Vivid", "Golden hour", "Big storms", "Gentle", "Old film"};
    private static final Object[][] LOOK_VALUES = {
            {},
            {PREF_LIGHT_SUN, 2f, PREF_LIGHT_GLOW, 1.6f, PREF_LIGHT_RAYS, 1.5f, PREF_LIGHT_POWER, 1.2f},
            {PREF_LIGHT_SUN, 1.5f, PREF_LIGHT_GLOW, 2f, PREF_LIGHT_HAZE, 2f, PREF_LIGHT_CONTRAST, 0.4f, PREF_LIGHT_WARMTH, 35f, PREF_LIGHT_DUST, 1.8f, PREF_LIGHT_VIGNETTE, 0.3f},
            {PREF_LIGHT_COLOR, 2, PREF_LIGHT_SHADOWS, 1.25f, PREF_LIGHT_VIGNETTE, 1.3f, PREF_LIGHT_RAYS, 1.2f, PREF_LIGHT_DEPTH, 1.2f},
            {PREF_LIGHT_COLOR, 1, PREF_LIGHT_DEPTH, 1.3f, PREF_LIGHT_REFLECT, 1.3f, PREF_LIGHT_GLOW, 1.1f},
            {PREF_LIGHT_COLOR, 3, PREF_LIGHT_SUN, 1.35f, PREF_LIGHT_SUN_SIZE, 1.5f, PREF_LIGHT_RAYS, 1.5f, PREF_LIGHT_WARMTH, 25f, PREF_LIGHT_SHADOWS, 1.2f},
            {PREF_LIGHT_FLASH, 1.5f, PREF_LIGHT_RAIN, 1.7f, PREF_LIGHT_CLOUDS, 1.5f, PREF_LIGHT_REFLECT, 1.6f, PREF_LIGHT_HAZE, 1.2f, PREF_LIGHT_CONTRAST, 1.15f},
            {PREF_LIGHT_FLASH, 0.25f, PREF_LIGHT_GLOW, 0.5f, PREF_LIGHT_RAYS, 0.5f, PREF_LIGHT_DUST, 0.4f, PREF_LIGHT_DEPTH, 0.5f, PREF_LIGHT_VIGNETTE, 0.5f, PREF_LIGHT_DROPS, false},
            {PREF_LIGHT_COLOR, 5, PREF_LIGHT_VIGNETTE, 1.5f, PREF_LIGHT_CONTRAST, 1.25f, PREF_LIGHT_GLOW, 0.8f}};
    private static final int STORM_LOOK = 6;
    private static final String KEY_MY_LOOK = "graphicsMyLook";
    private final List<Setting> lookSettings = new ArrayList<>();
    private int shownLook = -2;
    private LightView lightView;

    private static final int P_BIRD = 0, P_SKY = 1, P_PIPES = 2, P_GRAPHICS = 3, P_SCREEN = 4, P_FEEL = 5, P_POINTS = 6, P_FUN = 7, P_SOUND = 8, P_CONTROLS = 9,
            P_PROFILE = 10, P_ONLINE = 11, P_SERVER = 12, P_REPLAYS = 13, P_SAVE = 14, P_ABOUT = 15, P_CLASSIC = 16, P_CHANGED = 17, P_PRIVACY = 18, PAGE_COUNT = 19, HOME = -1;
    private static final int TOGGLE = 0, SLIDER = 1, CHOICE = 2, SWATCH = 3, LOOKS = 4, VALUE = 5, ACTION = 6, INFO = 7, KEYS = 8;
    private static final String[] HOME_TITLES = {"HOW IT LOOKS", "HOW IT PLAYS", "ONLINE", "THE APP"};
    private static final int[][] HOME_PAGES = {{P_BIRD, P_SKY, P_PIPES, P_GRAPHICS, P_SCREEN}, {P_FEEL, P_POINTS, P_FUN, P_SOUND, P_CONTROLS}, {P_PROFILE, P_PRIVACY, P_ONLINE, P_SERVER}, {P_REPLAYS, P_SAVE, P_ABOUT}};
    private static final String[] IDEAS = {"volume", "graphics", "my name", "classic", "rain", "vibration", "pipe color", "reset", "FPS", "pause", "friends server", "gravity"};
    private static final String KEY_RECENT = "settingsRecent", KEY_SMALL_VIEW = "settingsSmallView";

    private interface Check {
        boolean ok();
    }

    private final class Block {
        final Page page;
        final String title;
        final List<Spec> specs = new ArrayList<>();
        BlockView view;

        Block(Page page, String title) {
            this.page = page;
            this.title = title;
        }
    }

    private final class Page {
        final int id;
        final String title, icon, note;
        final boolean seen;
        final List<Block> blocks = new ArrayList<>();
        PageView view;

        Page(int id, String title, String icon, boolean seen, String note) {
            this.id = id;
            this.title = title;
            this.icon = icon;
            this.seen = seen;
            this.note = note;
        }
    }

    private final class Spec {
        final String name, title;
        final int kind;
        final Block block;
        String note, value = "", words = "", icon;
        String[] options, keyNames;
        Runnable[] keyRuns;
        boolean[] keyOn;
        int[] colors;
        Setting setting;
        Runnable go;
        int tone;
        Bitmap picture;
        boolean pictured, big;
        Check need;
        Spec owner;
        boolean shown = true, usable = true;
        String usual;
        final List<Row> rows = new ArrayList<>(2);
        String[] findTitle, findWords, findMore;

        Spec(Block block, int kind, String name, String title, String note) {
            this.block = block;
            this.kind = kind;
            this.name = name;
            this.title = title;
            this.note = note;
            this.usual = note;
            block.specs.add(this);
            specs.put(name, this);
            allSpecs.add(this);
        }

        Spec words(String words) {
            this.words = words;
            return this;
        }

        Spec tone(int tone) {
            this.tone = tone;
            return this;
        }

        Spec go(Runnable go) {
            this.go = go;
            return this;
        }

        Spec icon(String icon) {
            this.icon = icon;
            return this;
        }

        Spec need(Spec owner, Check need) {
            this.owner = owner;
            this.need = need;
            return this;
        }

        void say(String text) {
            if (text == null ? note == null : text.equals(note)) return;
            note = text;
            for (Row row : rows) row.stale();
        }

        void show(String text) {
            if (text.equals(value)) return;
            value = text;
            for (Row row : rows) row.stale();
        }

        void usable(boolean on, String why) {
            if (usable == on) return;
            usable = on;
            say(on ? usual : why);
            for (Row row : rows) row.invalidate();
        }

        void sync(boolean animate) {
            for (Row row : rows) row.sync(animate);
        }

        Row make() {
            Row row = kind == TOGGLE ? new ToggleRow(this) : kind == SLIDER ? new SliderRow(this) : kind == CHOICE || kind == SWATCH ? new ChoiceRow(this)
                    : kind == LOOKS ? new LooksRow(this) : kind == KEYS ? new KeysRow(this) : new TextRow(this);
            rows.add(row);
            row.sync(false);
            return row;
        }
    }

    private final Map<String, Spec> specs = new HashMap<>();
    private final List<Spec> allSpecs = new ArrayList<>();
    private final Page[] pageList = new Page[PAGE_COUNT];
    private Page building;
    private Block blocking;

    private Spec row(String name) {
        Spec spec = specs.get(name);
        if (spec == null) throw new IllegalStateException("Missing settings row " + name);
        return spec;
    }

    private void page(int id, String title, String icon, boolean seen, String note) {
        building = pageList[id] = new Page(id, title, icon, seen, note);
    }

    private void block(String title) {
        blocking = new Block(building, title);
        building.blocks.add(blocking);
    }

    private Spec toggle(String name, String title, String note, String words) {
        return new Spec(blocking, TOGGLE, name, title, note).words(words);
    }

    private Spec slider(String name, String title, String note, String words) {
        return new Spec(blocking, SLIDER, name, title, note).words(words);
    }

    private Spec choice(String name, String title, String note, String words, String... options) {
        Spec spec = new Spec(blocking, CHOICE, name, title, note).words(words);
        spec.options = options;
        return spec;
    }

    private Spec value(String name, String title, String note, String words) {
        return new Spec(blocking, VALUE, name, title, note).words(words);
    }

    private Spec action(String name, String title, String note, String words) {
        return new Spec(blocking, ACTION, name, title, note).words(words);
    }

    private Spec info(String name, String title, String note) {
        return new Spec(blocking, INFO, name, title, note);
    }

    private float sp(float size) {
        return size * getResources().getDisplayMetrics().scaledDensity * textScale;
    }

    private float textScale = 1f;
    private int px;
    private Typeface plainFace, boldFace;

    private abstract class Row extends View {
        final Spec spec;
        final Paint paint = new Paint(), title = new Paint(Paint.ANTI_ALIAS_FLAG), small = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Flap.Spring press = new Flap.Spring(700f, 40f, 0.004f), ring = new Flap.Spring(620f, 26f, 0.004f);
        final int slop = ViewConfiguration.get(SettingsActivity.this).getScaledTouchSlop();
        String[] titleLines = {}, noteLines = {}, extraLines = {};
        String crumb, extra, mark;
        Runnable crumbGo;
        boolean extraGood, first = true, held, stale = true, changed, unfair;
        float textTall, fullTall, open = 1f, downX, downY, crumbTall, tagTall;
        long before, flashAt;
        private int madeFor = -1;
        private ValueAnimator opening;

        Row(Spec spec) {
            super(SettingsActivity.this);
            this.spec = spec;
            title.setTypeface(plainFace);
            small.setTypeface(plainFace);
            setFocusable(true);
            setClickable(true);
        }

        void stale() {
            stale = true;
            describe();
            requestLayout();
            invalidate();
        }

        void describe() {
            String now = status();
            setContentDescription(spec.title + (now.isEmpty() ? "" : ", " + now) + (spec.note == null ? "" : ". " + spec.note));
        }

        String status() {
            return spec.setting == null ? spec.value : spec.setting.describe();
        }

        void sync(boolean animate) {
            boolean was = changed, wasUnfair = unfair;
            changed = spec.setting != null && !spec.setting.capture().equals(spec.setting.defaultObject());
            unfair = spec.setting != null && spoils(spec.setting);
            if (was != changed || wasUnfair != unfair) stale = true;
            describe();
            if (stale) requestLayout();
            invalidate();
        }

        float side() {
            return 0f;
        }

        float below(float wide) {
            return 0f;
        }

        void act() {
        }

        void tap(float x, float y) {
            act();
        }

        boolean nudge(int way) {
            return false;
        }

        boolean undoable() {
            return changed && spec.kind != TOGGLE && spec.usable;
        }

        float pad() {
            return dp(15);
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = MeasureSpec.getSize(wideSpec);
            if (stale || wide != madeFor) {
                stale = false;
                madeFor = wide;
                arrange(wide);
            }
            setMeasuredDimension(wide, Math.max(1, Math.round(fullTall * open)));
        }

        void arrange(int wide) {
            title.setTextSize(sp(16.5f));
            small.setTextSize(sp(13.5f));
            float room = wide - 2f * pad() - side() - (side() > 0f ? dp(12) : 0f), head = room - (undoable() ? dp(34) : 0f);
            titleLines = Flap.wrap(spec.title, title, Math.max(dp(60), head));
            noteLines = spec.note == null || spec.note.isEmpty() ? new String[0] : Flap.wrap(spec.note, small, Math.max(dp(60), room));
            extraLines = extra == null ? new String[0] : Flap.wrap(extra, small, Math.max(dp(60), room));
            crumbTall = crumb == null ? 0f : small.getTextSize() * 1.5f;
            tagTall = unfair ? small.getTextSize() * 1.75f : 0f;
            textTall = crumbTall + titleLines.length * lineTall(title) + (noteLines.length + extraLines.length) * lineTall(small) + tagTall
                    + (noteLines.length + extraLines.length > 0 ? dp(3) : 0f);
            float under = below(wide);
            fullTall = Math.max(dp(under > 0f ? 0 : 60), textTall + dp(24)) + under;
        }

        float lineTall(Paint paint) {
            return paint.getTextSize() * 1.28f;
        }

        float head() {
            return below(getWidth()) > 0f ? dp(12) : (fullTall - textTall) / 2f;
        }

        float tick() {
            long now = SystemClock.uptimeMillis();
            float time = Math.max(0f, Math.min(0.04f, (now - before) / 1000f));
            before = now;
            return time;
        }

        void reveal(final boolean show, boolean animate) {
            if (opening != null) opening.cancel();
            opening = null;
            if (!animate || Flap.calm || !isShown() && getVisibility() == VISIBLE) {
                open = 1f;
                setAlpha(1f);
                setVisibility(show ? VISIBLE : GONE);
                requestLayout();
                return;
            }
            if (show && getVisibility() != VISIBLE) {
                open = 0f;
                setVisibility(VISIBLE);
            }
            opening = ValueAnimator.ofFloat(open, show ? 1f : 0f);
            opening.setDuration(210L);
            opening.setInterpolator(new DecelerateInterpolator(1.8f));
            opening.addUpdateListener(animation -> {
                open = (Float) animation.getAnimatedValue();
                setAlpha(open * open);
                requestLayout();
                if (!show && open <= 0.001f) setVisibility(GONE);
            });
            opening.start();
        }

        void flash() {
            flashAt = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float time = tick(), wide = getWidth(), tall = fullTall;
            press.to = held ? 1f : 0f;
            ring.to = isFocused() && !isInTouchMode() ? 1f : 0f;
            boolean moving = press.step(time) | ring.step(time);
            if (!first) Flap.bar(canvas, pad(), 0f, wide - pad(), px, Flap.LINE, paint);
            if (press.at > 0.01f || isHovered()) Flap.plate(canvas, 3f * px, 3f * px, wide - 3f * px, tall - 3f * px, 2, px, Flap.fade(0xFFFFC632, 0.10f + 0.16f * press.at), paint);
            if (flashAt > 0L) {
                float age = (SystemClock.uptimeMillis() - flashAt) / 1500f;
                if (age < 1f) {
                    float beat = (0.5f + 0.5f * (float) Math.cos(age * Math.PI * 5f)) * (1f - age);
                    Flap.plate(canvas, 3f * px, 3f * px, wide - 3f * px, tall - 3f * px, 2, px, Flap.fade(Flap.GOLD, 0.2f + 0.6f * beat), paint);
                    moving = true;
                } else {
                    flashAt = 0L;
                }
            }
            drawText(canvas);
            moving |= drawControl(canvas, time);
            if (ring.at > 0.02f) {
                float out = (1f - ring.at) * dp(6);
                Flap.brackets(canvas, 2f * px + out, 2f * px + out, wide - 2f * px - out, tall - 2f * px - out, px, paint);
            }
            if (moving) postInvalidateOnAnimation();
        }

        abstract boolean drawControl(Canvas canvas, float time);

        float textLeft() {
            return pad();
        }

        int titleInk() {
            return !spec.usable ? Flap.FAINT : spec.tone == Flap.BAD ? 0xFFC8402A : Flap.INK;
        }

        void drawText(Canvas canvas) {
            float x = textLeft(), y = head();
            if (crumb != null) {
                small.setColor(Flap.RUST);
                canvas.drawText(crumb, x, y + small.getTextSize() * 0.95f, small);
                float after = x + small.measureText(crumb) + dp(9);
                Flap.stamp(canvas, "next", Flap.RUST, after, y + small.getTextSize() * 0.62f, Math.max(1, Math.round(dp(1))), paint);
                y += crumbTall;
            }
            for (int i = 0; i < titleLines.length; i++) {
                float base = y + title.getTextSize();
                if (mark != null) mark(canvas, titleLines[i], x, base);
                title.setColor(titleInk());
                canvas.drawText(titleLines[i], x, base, title);
                y += lineTall(title);
            }
            if (undoable()) {
                float at = x + title.measureText(titleLines[titleLines.length - 1]) + dp(17);
                Flap.stamp(canvas, "undo", Flap.RUST, at, y - lineTall(title) * 0.52f, Math.round(dp(1.6f)), paint);
            }
            if (noteLines.length + extraLines.length > 0) y += dp(3);
            small.setColor(spec.usable ? Flap.SOFT : Flap.FAINT);
            for (String line : noteLines) {
                canvas.drawText(line, x, y + small.getTextSize() * 0.95f, small);
                y += lineTall(small);
            }
            small.setColor(extraGood ? 0xFF3F7F30 : Flap.RUST);
            for (String line : extraLines) {
                canvas.drawText(line, x, y + small.getTextSize() * 0.95f, small);
                y += lineTall(small);
            }
            if (unfair) {
                float size = small.getTextSize();
                small.setTextSize(size * 0.88f);
                float wide = small.measureText("SCORES WON'T POST") + dp(14), top = y + dp(3);
                Flap.plate(canvas, x, top, x + wide, top + size * 1.4f, 2, px, 0xFFF9D3BF, paint);
                small.setColor(0xFFB23A1C);
                canvas.drawText("SCORES WON'T POST", x + dp(7), top + size * 1.02f, small);
                small.setTextSize(size);
            }
        }

        private void mark(Canvas canvas, String line, float x, float base) {
            String low = searchable(line);
            for (String word : mark.split(" ")) {
                int at = word.isEmpty() ? -1 : low.indexOf(word);
                if (at < 0) continue;
                float left = x + title.measureText(line, 0, at), right = left + title.measureText(line, at, Math.min(line.length(), at + word.length()));
                Flap.plate(canvas, left - px, base - title.getTextSize() * 0.86f, right + px, base + title.getTextSize() * 0.22f, 1, px, 0xFFFFDF7A, paint);
            }
        }

        private boolean overUndo(float x, float y) {
            if (!undoable()) return false;
            float at = textLeft() + title.measureText(titleLines[titleLines.length - 1]) + dp(17), middle = head() + crumbTall + lineTall(title) * (titleLines.length - 0.5f);
            return Math.abs(x - at) < dp(22) && Math.abs(y - middle) < dp(22);
        }

        boolean drag(MotionEvent event) {
            return false;
        }

        boolean dragging() {
            return false;
        }

        void grab(float x, float y) {
        }

        void letGo() {
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX(), y = event.getY();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = x;
                    downY = y;
                    held = true;
                    grab(x, y);
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (drag(event)) {
                        held = false;
                    } else if (held && (Math.abs(x - downX) > slop || Math.abs(y - downY) > slop)) {
                        held = false;
                        letGo();
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                    boolean tapped = held && !dragging();
                    held = false;
                    letGo();
                    invalidate();
                    if (!tapped) return true;
                    if (crumbGo != null && y < head() + crumbTall + dp(2)) {
                        feel().play(Feel.TICK);
                        crumbGo.run();
                    } else if (overUndo(x, y)) {
                        undo();
                    } else {
                        tap(x, y);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    held = false;
                    letGo();
                    invalidate();
                    return true;
                default:
                    return true;
            }
        }

        void undo() {
            Setting setting = spec.setting;
            setting.reset();
            spec.sync(true);
            feel().play(Feel.CONFIRM);
            onUserChange(setting);
        }

        @Override
        public boolean performClick() {
            super.performClick();
            act();
            return true;
        }

        @Override
        public boolean onKeyDown(int code, KeyEvent event) {
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_SPACE || code == KeyEvent.KEYCODE_BUTTON_A) {
                if (event.getRepeatCount() == 0) act();
                return true;
            }
            if (code == KeyEvent.KEYCODE_DPAD_LEFT && nudge(-1) || code == KeyEvent.KEYCODE_DPAD_RIGHT && nudge(1)) return true;
            if ((code == KeyEvent.KEYCODE_DEL || code == KeyEvent.KEYCODE_BUTTON_X) && undoable()) {
                undo();
                return true;
            }
            return super.onKeyDown(code, event);
        }

        @Override
        protected void onFocusChanged(boolean gain, int direction, Rect from) {
            super.onFocusChanged(gain, direction, from);
            invalidate();
        }

        @Override
        public void onHoverChanged(boolean hovered) {
            super.onHoverChanged(hovered);
            invalidate();
        }
    }

    private final class ToggleRow extends Row {
        private final Flap.Spring knob = new Flap.Spring(420f, 27f, 0.003f);
        private long lit;

        ToggleRow(Spec spec) {
            super(spec);
        }

        @Override
        float side() {
            return dp(58);
        }

        private boolean on() {
            return spec.setting != null && ((ToggleSetting) spec.setting).value;
        }

        @Override
        void sync(boolean animate) {
            super.sync(animate);
            float to = on() ? 1f : 0f;
            if (!animate || !isShown()) {
                knob.jump(to);
            } else if (knob.to != to) {
                knob.to = to;
                if (to > 0f) lit = SystemClock.uptimeMillis();
            }
        }

        @Override
        void act() {
            if (!spec.usable) return;
            ToggleSetting setting = (ToggleSetting) spec.setting;
            setting.value = !setting.value;
            spec.sync(true);
            onUserChange(setting);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Switch";
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            boolean moving = knob.step(time);
            float wide = dp(56), tall = dp(30), left = getWidth() - pad() - wide, top = head() + textTall / 2f - tall / 2f;
            if (below(getWidth()) <= 0f) top = fullTall / 2f - tall / 2f;
            moving |= drawSwitch(canvas, paint, left, top, wide, tall, knob, press.at, spec.usable, lit);
            return moving;
        }
    }

    private boolean drawSwitch(Canvas canvas, Paint paint, float left, float top, float wide, float tall, Flap.Spring knob, float press, boolean usable, long lit) {
        float on = Math.max(0f, Math.min(1f, knob.at));
        int line = usable ? Flap.INK : Flap.FAINT;
        int body = Flap.mix(Flap.GROOVE, 0xFF6CC24A, on), light = Flap.mix(0xFFBDB07A, 0xFFB4F07C, on), low = Flap.mix(0xFFDCD19C, 0xFF3F8F35, on);
        Flap.plate(canvas, left, top + 2f * px, left + wide, top + tall - px, 4, px, line, paint);
        Flap.plate(canvas, left + px, top + 3f * px, left + wide - px, top + tall - 2f * px, 3, px, body, paint);
        Flap.bar(canvas, left + 3f * px, top + 3f * px, left + wide - 3f * px, top + 5f * px, light, paint);
        Flap.bar(canvas, left + 3f * px, top + tall - 4f * px, left + wide - 3f * px, top + tall - 2f * px, low, paint);
        int cell = Math.max(1, Math.round(dp(1.3f)));
        float middle = top + tall / 2f + px / 2f;
        if (on > 0.15f) Flap.stamp(canvas, "tick", Flap.fade(Flap.WHITE, Math.round(on * 8f) / 8f), left + wide * 0.28f, middle, cell, paint);
        if (on < 0.85f) Flap.stamp(canvas, "minus", Flap.fade(0xFF8F8050, Math.round((1f - on) * 8f) / 8f), left + wide * 0.74f, middle, cell, paint);
        paint.setColor(Flap.INK);
        float size = tall - px, stretch = Math.min(dp(9), Math.abs(knob.speed) * dp(0.9f)) + press * dp(3), reach = wide - size;
        float x = left + reach * Math.max(-0.04f, Math.min(1.04f, knob.at)), start = x - (knob.at > 0.5f ? stretch : 0f), end = start + size + stretch;
        start = Math.max(left - px, start);
        end = Math.min(left + wide + px, end);
        Flap.plate(canvas, start, top, end, top + tall + px, 3, px, line, paint);
        Flap.plate(canvas, start + px, top + px, end - px, top + tall, 2, px, usable ? 0xFFE3D9AE : 0xFFEAE2C0, paint);
        Flap.plate(canvas, start + px, top + px, end - px, top + tall - 2f * px, 2, px, usable ? Flap.WHITE : 0xFFF4EDD0, paint);
        float grip = (start + end) / 2f;
        for (int i = -1; i <= 1; i++) Flap.bar(canvas, grip + i * 3f * px - px / 2f, top + tall * 0.34f, grip + i * 3f * px + px / 2f, top + tall * 0.64f, Flap.mix(0xFFD5C99A, 0xFF6CC24A, on), paint);
        float age = lit == 0L ? 1f : (SystemClock.uptimeMillis() - lit) / 480f;
        if (age >= 1f || Flap.calm) return false;
        for (int i = 0; i < 8; i++) {
            double way = i * Math.PI / 4.0 + 0.3;
            float out = dp(13) + dp(15) * Flap.ease(age), sx = left + wide - size / 2f + (float) Math.cos(way) * out, sy = middle + (float) Math.sin(way) * out * 0.8f, bit = (i % 2 == 0 ? 2f : 1.3f) * px * (1f - age);
            Flap.bar(canvas, sx - bit, sy - bit, sx + bit, sy + bit, i % 2 == 0 ? Flap.GOLD : 0xFF7CD25A, paint);
        }
        return true;
    }

    private static final int NOWHERE = 0, TRACK = 1, LESS = 2, MORE = 3, PLATE = 4;

    private final class SliderRow extends Row {
        private final Flap.Spring spot = new Flap.Spring(900f, 52f, 0.0008f), grip = new Flap.Spring(560f, 24f, 0.004f), pop = new Flap.Spring(560f, 16f, 0.004f);
        private int zone;
        private float offset;
        private boolean sliding, repeated;
        private final Runnable again = new Runnable() {
            @Override
            public void run() {
                if (!held || zone != LESS && zone != MORE) return;
                repeated = true;
                step(zone == LESS ? -1 : 1);
                postDelayed(this, 65L);
            }
        };

        SliderRow(Spec spec) {
            super(spec);
            pop.jump(1f);
        }

        private NumberSetting setting() {
            return (NumberSetting) spec.setting;
        }

        @Override
        float side() {
            if (spec.setting == null) return dp(64);
            small.setTextSize(sp(15f));
            float need = Math.max(small.measureText(status()), small.measureText("0.95x")) + dp(20);
            small.setTextSize(sp(13.5f));
            return Math.max(dp(62), need);
        }

        @Override
        float below(float wide) {
            return dp(50);
        }

        @Override
        void sync(boolean animate) {
            super.sync(animate);
            if (spec.setting == null) return;
            float to = setting().fraction();
            if (!animate || !isShown()) spot.jump(to);
            else spot.to = to;
        }

        private float trackLeft() {
            return pad() + dp(48);
        }

        private float trackRight() {
            return getWidth() - pad() - dp(48);
        }

        private float trackY() {
            return fullTall - dp(29);
        }

        @Override
        void grab(float x, float y) {
            repeated = false;
            sliding = false;
            zone = NOWHERE;
            if (!spec.usable) return;
            if (Math.abs(y - trackY()) < dp(24)) {
                zone = x < trackLeft() - dp(6) ? LESS : x > trackRight() + dp(6) ? MORE : TRACK;
                if (zone == TRACK) {
                    float thumb = trackLeft() + (trackRight() - trackLeft()) * spot.at;
                    offset = Math.abs(x - thumb) < dp(26) ? thumb - x : 0f;
                } else {
                    postDelayed(again, 360L);
                }
            } else if (x > getWidth() - pad() - side() - dp(6) && y < head() + dp(40)) {
                zone = PLATE;
            }
        }

        @Override
        boolean drag(MotionEvent event) {
            if (zone != TRACK) return false;
            float x = event.getX(), dx = Math.abs(x - downX), dy = Math.abs(event.getY() - downY);
            if (!sliding) {
                if (dx < slop * 0.7f || dx < dy) return false;
                sliding = true;
                downX = x;
                if (offset == 0f) offset = 0.001f;
                getParent().requestDisallowInterceptTouchEvent(true);
                feel().play(Feel.PRESS);
            }
            place(x + offset);
            return true;
        }

        @Override
        boolean dragging() {
            return sliding;
        }

        @Override
        void letGo() {
            removeCallbacks(again);
            if (sliding) {
                sliding = false;
                spot.to = setting().fraction();
                settle();
            }
        }

        private void place(float x) {
            float to = Math.max(0f, Math.min(1f, (x - trackLeft()) / Math.max(1f, trackRight() - trackLeft())));
            NumberSetting setting = setting();
            if (setting.slide(to)) {
                pop.at = 1.1f;
                spec.sync(true);
                feelSlider(setting.isDefault());
                onUserSlide(setting);
            }
            spot.to = sliding ? to : setting.fraction();
            invalidate();
        }

        private void step(int way) {
            NumberSetting setting = setting();
            if (!setting.nudge(way)) {
                feel().play(Feel.REJECT);
                return;
            }
            pop.at = 1.14f;
            spec.sync(true);
            feelSlider(true);
            onUserSlide(setting);
            settle();
        }

        @Override
        void act() {
            if (spec.usable) showNumberDialog(setting());
        }

        @Override
        void tap(float x, float y) {
            if (!spec.usable) return;
            if (zone == TRACK) {
                offset = 0f;
                place(x);
                settle();
            } else if (zone == LESS || zone == MORE) {
                if (!repeated) step(zone == LESS ? -1 : 1);
            } else if (zone == PLATE) {
                act();
            }
        }

        @Override
        boolean nudge(int way) {
            if (!spec.usable) return false;
            step(way);
            return true;
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            grip.to = sliding ? 1f : held && zone == TRACK ? 0.5f : 0f;
            boolean moving = spot.step(time) | grip.step(time) | pop.step(time), on = spec.usable;
            float wide = getWidth(), y = trackY(), left = trackLeft(), right = trackRight();
            float plateWide = side(), plateLeft = wide - pad() - plateWide, plateTop = head() + crumbTall - dp(3), plateTall = Math.max(dp(28), sp(15f) * 1.7f);
            canvas.save();
            canvas.scale(pop.at, pop.at, plateLeft + plateWide / 2f, plateTop + plateTall / 2f);
            Flap.framed(canvas, plateLeft, plateTop, plateLeft + plateWide, plateTop + plateTall, 2, px, on ? Flap.INK : Flap.FAINT, held && zone == PLATE ? Flap.PALE_GOLD : changed ? 0xFFFFEFB8 : Flap.WHITE, paint);
            small.setTextSize(sp(15f));
            small.setColor(on ? Flap.INK : Flap.FAINT);
            small.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(status(), plateLeft + plateWide / 2f, plateTop + plateTall / 2f + sp(15f) * 0.34f, small);
            small.setTextAlign(Paint.Align.LEFT);
            small.setTextSize(sp(13.5f));
            canvas.restore();

            float key = dp(36);
            for (int way = 0; way < 2; way++) {
                float x = way == 0 ? pad() : wide - pad() - key;
                boolean down = held && zone == (way == 0 ? LESS : MORE), can = on && (way == 0 ? spot.to > 0.0001f : spot.to < 0.9999f);
                Flap.slab(canvas, x, y - key / 2f, x + key, y + key / 2f, down ? 1f : 0f, Flap.PLAIN, can, px, paint);
                Flap.stamp(canvas, way == 0 ? "minus" : "plus", can ? Flap.INK : 0xFFC9BC94, x + key / 2f, y - px + (down ? 2f * px : 0f), Math.round(dp(1.5f)), paint);
            }

            float half = dp(8), at = left + (right - left) * Math.max(0f, Math.min(1f, spot.at));
            int line = on ? Flap.INK : Flap.FAINT;
            Flap.framed(canvas, left - dp(6), y - half, right + dp(6), y + half, 2, px, line, on ? Flap.GROOVE : 0xFFE3DAB4, paint);
            Flap.bar(canvas, left - dp(4), y - half + px, right + dp(4), y - half + 2f * px, on ? 0xFFB9AC74 : 0xFFD6CBA0, paint);
            NumberSetting setting = setting();
            float usual = setting.fractionOf(setting.defaultValue);
            if (usual >= 0f && usual <= 1f) {
                float mark = left + (right - left) * usual;
                Flap.bar(canvas, mark - px, y + half + 2f * px, mark + px, y + half + 5f * px, setting.isDefault() ? Flap.LEAF : 0xFFB0A070, paint);
            }
            if (at > left - dp(4)) {
                float from = left - dp(6) + px;
                Flap.bar(canvas, from, y - half + px, at, y + half - px, on ? 0xFF73BF2E : 0xFFC9D6A0, paint);
                Flap.bar(canvas, from, y - half + px, at, y - half + 2f * px, on ? 0xFF9CE659 : 0xFFDCE6BC, paint);
                Flap.bar(canvas, from, y - half + 2f * px, at, y - half + 3f * px, on ? 0xFFE4FD8B : 0xFFE9F2CC, paint);
                Flap.bar(canvas, from, y + half - 3f * px, at, y + half - px, on ? 0xFF558022 : 0xFFB2C084, paint);
            }
            float capWide = dp(8) + dp(1.5f) * grip.at, capTall = dp(14) + dp(3) * grip.at;
            float l = at - capWide, r = at + capWide, t = y - capTall, b = y + capTall;
            Flap.plate(canvas, l, t, r, b, 1, px, line, paint);
            Flap.bar(canvas, l + px, t + px, r - px, b - px, on ? 0xFF73BF2E : 0xFFC9D6A0, paint);
            Flap.bar(canvas, l + px, t + px, r - px, t + 2f * px, on ? 0xFF9CE659 : 0xFFDCE6BC, paint);
            Flap.bar(canvas, l + px, t + 2f * px, r - px, t + 5f * px, on ? 0xFFE4FD8B : 0xFFE9F2CC, paint);
            Flap.bar(canvas, l + px, b - 5f * px, r - px, b - px, on ? 0xFF558022 : 0xFFB2C084, paint);
            return moving;
        }
    }

    private final class ChoiceRow extends Row {
        private final Flap.Spring x = new Flap.Spring(520f, 36f, 0.2f), y = new Flap.Spring(520f, 36f, 0.2f), w = new Flap.Spring(520f, 40f, 0.2f), pop = new Flap.Spring(560f, 17f, 0.004f);
        private float[] left, top, wide;
        private float tall, under;
        private int pressed = -1;
        private boolean placed;

        ChoiceRow(Spec spec) {
            super(spec);
            pop.jump(1f);
        }

        private ChoiceSetting setting() {
            return (ChoiceSetting) spec.setting;
        }

        private int chosen() {
            return spec.setting == null ? 0 : Math.max(0, setting().indexOf(setting().value));
        }

        private boolean swatch() {
            return spec.kind == SWATCH;
        }

        @Override
        float side() {
            return swatch() ? dp(84) : 0f;
        }

        @Override
        float below(float across) {
            lay(across);
            return under;
        }

        private void lay(float across) {
            int count = spec.options.length;
            float room = across - 2f * pad(), gap = dp(6);
            if (left == null) {
                left = new float[count];
                top = new float[count];
                wide = new float[count];
            }
            tall = swatch() ? dp(38) : Math.max(dp(40), sp(15f) * 2.2f);
            title.setTextSize(sp(15f));
            float widest = 0f;
            for (String option : spec.options) widest = Math.max(widest, title.measureText(option) + dp(13));
            title.setTextSize(sp(16.5f));
            int per = swatch() ? Math.min(count, room > dp(420) ? 8 : 5) : Math.max(1, Math.min(count, (int) ((room + gap) / (widest + gap))));
            if (!swatch() && per < count && per > 1) {
                int lines = (count + per - 1) / per;
                per = Math.min(per, (count + lines - 1) / lines);
            }
            float each = (room - gap * (per - 1)) / per;
            for (int i = 0; i < count; i++) {
                left[i] = pad() + i % per * (each + gap);
                top[i] = i / per * (tall + gap);
                wide[i] = each;
            }
            under = (count + per - 1) / per * (tall + gap) + dp(8);
        }

        private float start() {
            return fullTall - under - dp(1);
        }

        @Override
        void sync(boolean animate) {
            super.sync(animate);
            if (left == null) return;
            aim(animate && isShown() && placed);
        }

        private void aim(boolean glide) {
            int at = chosen();
            if (!glide) {
                x.jump(left[at]);
                y.jump(top[at]);
                w.jump(wide[at]);
            } else if (x.to != left[at] || y.to != top[at]) {
                x.to = left[at];
                y.to = top[at];
                w.to = wide[at];
                pop.at = 0.9f;
            }
            placed = true;
        }

        @Override
        void arrange(int across) {
            super.arrange(across);
            aim(false);
        }

        private int over(float px, float py) {
            for (int i = 0; i < left.length; i++) if (px >= left[i] - dp(3) && px <= left[i] + wide[i] + dp(3) && py >= start() + top[i] - dp(3) && py <= start() + top[i] + tall + dp(3)) return i;
            return -1;
        }

        @Override
        void grab(float px, float py) {
            pressed = spec.usable ? over(px, py) : -1;
        }

        @Override
        void letGo() {
        }

        @Override
        void tap(float px, float py) {
            int at = over(px, py);
            if (at >= 0) choose(at);
        }

        private void choose(int at) {
            if (!spec.usable || at == chosen()) return;
            ChoiceSetting setting = setting();
            setting.value = setting.values[at];
            spec.sync(true);
            onUserChange(setting);
        }

        @Override
        void act() {
            choose((chosen() + 1) % spec.options.length);
        }

        @Override
        boolean nudge(int way) {
            int next = chosen() + way;
            if (!spec.usable || next < 0 || next >= spec.options.length) return spec.usable;
            choose(next);
            return true;
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            boolean moving = x.step(time) | y.step(time) | w.step(time) | pop.step(time), on = spec.usable;
            float from = start();
            int at = chosen();
            if (swatch()) {
                float plate = side(), l = getWidth() - pad() - plate, t = head() + crumbTall - dp(3), high = Math.max(dp(28), sp(14f) * 1.8f);
                Flap.framed(canvas, l, t, l + plate, t + high, 2, px, on ? Flap.INK : Flap.FAINT, Flap.WHITE, paint);
                small.setColor(on ? Flap.INK : Flap.FAINT);
                small.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(spec.options[at], l + plate / 2f, t + high / 2f + small.getTextSize() * 0.34f, small);
                small.setTextAlign(Paint.Align.LEFT);
                for (int i = 0; i < left.length; i++) {
                    boolean picked = i == at;
                    float grow = picked ? dp(2) * pop.at : held && pressed == i ? -dp(2) : 0f;
                    float sl = left[i] - grow, st = from + top[i] - grow, sr = left[i] + wide[i] + grow, sb = from + top[i] + tall + grow;
                    if (picked && on) Flap.plate(canvas, sl - 2f * px, st - 2f * px, sr + 2f * px, sb + 2f * px, 3, px, Flap.ORANGE, paint);
                    int tone = on ? spec.colors[i] : Flap.mix(spec.colors[i], Flap.CARD, 0.65f);
                    Flap.framed(canvas, sl, st, sr, sb, 2, px, on ? Flap.INK : Flap.FAINT, tone, paint);
                    Flap.bar(canvas, sl + 3f * px, st + 2f * px, sl + 6f * px, sb - 2f * px, Flap.mix(tone, Flap.WHITE, 0.5f), paint);
                    Flap.bar(canvas, sr - 5f * px, st + 2f * px, sr - 2f * px, sb - 2f * px, Flap.mix(tone, 0xFF000000, 0.22f), paint);
                    if (picked) {
                        paint.setColor(Flap.INK);
                        Flap.stamp(canvas, "tick", Flap.INK, (sl + sr) / 2f, (st + sb) / 2f + px, Math.round(dp(1.4f)), paint);
                        Flap.stamp(canvas, "tick", Flap.WHITE, (sl + sr) / 2f, (st + sb) / 2f, Math.round(dp(1.4f)), paint);
                    }
                }
                return moving;
            }
            title.setTextSize(sp(15f));
            title.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < left.length; i++) {
                boolean down = held && pressed == i;
                Flap.slab(canvas, left[i], from + top[i], left[i] + wide[i], from + top[i] + tall, down && i != at ? 1f : 0f, Flap.PLAIN, on, px, paint);
            }
            float half = w.at / 2f, middle = x.at + half, line = from + y.at + tall / 2f;
            canvas.save();
            canvas.scale(pop.at, pop.at, middle, line);
            Flap.slab(canvas, x.at, from + y.at, x.at + w.at, from + y.at + tall, 0f, Flap.BAD, on, px, paint);
            canvas.restore();
            for (int i = 0; i < left.length; i++) {
                float over = Math.max(0f, 1f - Math.abs(left[i] - x.at) / Math.max(1f, wide[i]) - Math.abs(top[i] - y.at) / tall), sink = held && pressed == i && i != at ? 2f * px : 0f;
                title.setColor(!on ? 0xFFB9AC8A : Flap.mix(Flap.INK, Flap.WHITE, over));
                float size = title.getTextSize(), need = title.measureText(spec.options[i]), room = wide[i] - dp(8);
                if (need > room) title.setTextSize(size * room / need);
                canvas.drawText(spec.options[i], left[i] + wide[i] / 2f, from + top[i] + (tall - 2f * px) / 2f + title.getTextSize() * 0.34f + sink, title);
                title.setTextSize(size);
            }
            title.setTextAlign(Paint.Align.LEFT);
            title.setTextSize(sp(16.5f));
            return moving;
        }
    }

    private final class LooksRow extends Row {
        private final Bitmap[] pictures = new Bitmap[LOOK_NAMES.length];
        private final Flap.Spring pop = new Flap.Spring(560f, 17f, 0.004f);
        private int per, pressed = -1, cursor;
        private float each, high, under;
        private boolean broken;

        LooksRow(Spec spec) {
            super(spec);
            pop.jump(1f);
        }

        @Override
        float below(float across) {
            per = across > dp(560) ? 5 : 3;
            each = (across - 2f * pad() - dp(8) * (per - 1)) / per;
            high = each * 0.66f + dp(8) + sp(13f) * 1.5f;
            under = (LOOK_NAMES.length + per - 1) / per * (high + dp(8)) + dp(6);
            return under;
        }

        @Override
        void sync(boolean animate) {
            super.sync(animate);
            if (animate) pop.at = 0.92f;
        }

        private float left(int i) {
            return pad() + i % per * (each + dp(8));
        }

        private float top(int i) {
            return fullTall - under + i / per * (high + dp(8));
        }

        private int over(float x, float y) {
            for (int i = 0; i < LOOK_NAMES.length; i++) if (x >= left(i) && x <= left(i) + each && y >= top(i) && y <= top(i) + high) return i;
            return -1;
        }

        @Override
        void grab(float x, float y) {
            pressed = over(x, y);
        }

        @Override
        void tap(float x, float y) {
            int at = over(x, y);
            if (at < 0) return;
            cursor = at;
            useLook(at);
        }

        @Override
        void act() {
            useLook(cursor);
        }

        @Override
        boolean nudge(int way) {
            int next = cursor + way;
            if (next < 0 || next >= LOOK_NAMES.length) return false;
            cursor = next;
            feel().play(Feel.TICK);
            invalidate();
            return true;
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            boolean moving = pop.step(time), made = false;
            float size = small.getTextSize();
            small.setTextSize(sp(13f));
            small.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < LOOK_NAMES.length; i++) {
                boolean on = i == shownLook, down = held && pressed == i;
                float l = left(i), t = top(i), r = l + each, b = t + high, high = each * 0.66f;
                canvas.save();
                if (on) canvas.scale(pop.at, pop.at, (l + r) / 2f, (t + b) / 2f);
                if (on) Flap.plate(canvas, l - 2f * px, t - 2f * px, r + 2f * px, b + 2f * px, 4, px, Flap.ORANGE, paint);
                Flap.slab(canvas, l, t, r, b, down ? 1f : 0f, on ? Flap.MAIN : Flap.PLAIN, true, px, paint);
                float sink = down ? 2f * px : 0f;
                int wide = Math.max(1, Math.round(each - 6f * px)), tall = Math.max(1, Math.round(high - 2f * px));
                if ((pictures[i] == null || pictures[i].getWidth() != wide) && !made && !broken) {
                    made = true;
                    try {
                        pictures[i] = previewView.lookPicture(i, lookValues(i), wide, tall);
                        broken = pictures[i] == null;
                    } catch (RuntimeException | OutOfMemoryError e) {
                        broken = true;
                    }
                }
                paint.setColor(Flap.INK);
                if (pictures[i] != null) canvas.drawBitmap(pictures[i], Math.round(l + 3f * px), Math.round(t + 3f * px + sink), paint);
                else Flap.bar(canvas, l + 3f * px, t + 3f * px + sink, r - 3f * px, t + high + sink, 0xFF9CD8DE, paint);
                small.setColor(on ? Flap.GOLD_INK : Flap.INK);
                canvas.drawText(LOOK_NAMES[i], (l + r) / 2f, t + high + dp(3) + sp(13f) * 1.05f + sink, small);
                if (ring.at > 0.02f && i == cursor) Flap.brackets(canvas, l - 2f * px, t - 2f * px, r + 2f * px, b + 2f * px, px, paint);
                canvas.restore();
            }
            small.setTextAlign(Paint.Align.LEFT);
            small.setTextSize(size);
            return moving | made;
        }
    }

    private final class TextRow extends Row {
        private long shownAt;

        TextRow(Spec spec) {
            super(spec);
            if (spec.kind == INFO) {
                setClickable(false);
                setFocusable(spec.go != null);
            }
        }

        private String plate() {
            return spec.kind != VALUE ? "" : spec.setting != null ? spec.setting.describe() : spec.value;
        }

        @Override
        float side() {
            if (spec.kind == VALUE) {
                small.setTextSize(sp(15f));
                float need = small.measureText(plate()) + dp(24);
                small.setTextSize(sp(13.5f));
                return Math.min(need, dp(150));
            }
            return spec.kind == ACTION ? dp(20) : 0f;
        }

        private float art() {
            return spec.pictured ? dp(74) : spec.icon != null ? dp(44) : 0f;
        }

        @Override
        float textLeft() {
            return pad() + art();
        }

        @Override
        void arrange(int wide) {
            super.arrange(wide - Math.round(art()));
            if (spec.pictured) fullTall = Math.max(fullTall, dp(104));
        }

        @Override
        void act() {
            if (!spec.usable) return;
            if (spec.setting instanceof ListSetting) showListDialog((ListSetting) spec.setting);
            else if (spec.setting instanceof KeySetting) showKeyDialog((KeySetting) spec.setting);
            else if (spec.go != null) {
                feel().play(Feel.BUTTON);
                spec.go.run();
            }
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            float wide = getWidth(), middle = fullTall / 2f;
            boolean moving = false;
            if (spec.pictured) {
                float l = pad(), t = middle - dp(40), r = l + dp(60), b = middle + dp(40);
                Flap.framed(canvas, l, t, r, b, 2, px, Flap.INK, 0xFF8BD3DC, paint);
                if (spec.picture != null) {
                    if (shownAt == 0L) shownAt = SystemClock.uptimeMillis();
                    float show = Math.min(1f, (SystemClock.uptimeMillis() - shownAt) / 260f);
                    float scale = Math.max((r - l - 2f * px) / spec.picture.getWidth(), (b - t - 2f * px) / spec.picture.getHeight());
                    float pw = spec.picture.getWidth() * scale, ph = spec.picture.getHeight() * scale;
                    canvas.save();
                    canvas.clipRect(l + px, t + px, r - px, b - px);
                    paint.setColor(Flap.INK);
                    paint.setAlpha(Math.round(255f * show));
                    paint.setFilterBitmap(true);
                    canvas.drawBitmap(spec.picture, null, new RectF((l + r - pw) / 2f, (t + b - ph) / 2f, (l + r + pw) / 2f, (t + b + ph) / 2f), paint);
                    paint.setAlpha(255);
                    canvas.restore();
                    moving = show < 1f;
                }
                Flap.stamp(canvas, "play", Flap.INK, (l + r) / 2f + px, middle + px, Math.round(dp(2.4f)), paint);
                Flap.stamp(canvas, "play", Flap.WHITE, (l + r) / 2f, middle, Math.round(dp(2.4f)), paint);
            } else if (spec.icon != null) {
                float bob = press.at * dp(2);
                paint.setColor(Flap.INK);
                Flap.stamp(canvas, spec.icon, 0, pad() + dp(15), middle + bob, Flap.cell(spec.icon, dp(29), dp(2.4f)), paint);
            }
            if (spec.kind == ACTION) {
                Flap.stamp(canvas, "next", spec.usable ? titleInk() == Flap.INK ? Flap.ORANGE : titleInk() : Flap.FAINT, wide - pad() - dp(5) + press.at * dp(3), middle, Math.round(dp(1.5f)), paint);
            } else if (spec.kind == VALUE) {
                float plate = side(), l = wide - pad() - plate, high = Math.max(dp(30), sp(15f) * 1.8f), t = middle - high / 2f;
                boolean live = spec.setting != null || spec.go != null;
                Flap.framed(canvas, l, t, l + plate, t + high, 2, px, spec.usable ? Flap.INK : Flap.FAINT, held ? Flap.PALE_GOLD : live ? Flap.WHITE : 0xFFF1E8C4, paint);
                small.setTextSize(sp(15f));
                small.setColor(spec.usable ? Flap.INK : Flap.FAINT);
                small.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(Flap.clip(plate(), small, plate - dp(14)), l + plate / 2f, middle + sp(15f) * 0.34f, small);
                small.setTextAlign(Paint.Align.LEFT);
                small.setTextSize(sp(13.5f));
            }
            return moving;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return !(spec.kind == INFO && spec.go == null || spec.kind == VALUE && spec.go == null && spec.setting == null) && super.onTouchEvent(event);
        }
    }

    private final class KeysRow extends Row {
        private int pressed = -1, cursor;

        KeysRow(Spec spec) {
            super(spec);
        }

        @Override
        float below(float wide) {
            return dp(56);
        }

        private float each() {
            return (getWidth() - 2f * pad() - dp(8) * (spec.keyNames.length - 1)) / spec.keyNames.length;
        }

        private float left(int i) {
            return pad() + i * (each() + dp(8));
        }

        private float top() {
            return fullTall - dp(56);
        }

        @Override
        void grab(float x, float y) {
            pressed = -1;
            for (int i = 0; i < spec.keyNames.length; i++) if (spec.keyOn[i] && x >= left(i) && x <= left(i) + each() && y >= top()) pressed = i;
        }

        @Override
        void tap(float x, float y) {
            if (pressed < 0) return;
            cursor = pressed;
            act();
        }

        @Override
        void act() {
            if (!spec.keyOn[cursor]) {
                feel().play(Feel.REJECT);
                return;
            }
            feel().play(Feel.BUTTON);
            spec.keyRuns[cursor].run();
        }

        @Override
        boolean nudge(int way) {
            int next = cursor + way;
            if (next < 0 || next >= spec.keyNames.length) return false;
            cursor = next;
            feel().play(Feel.TICK);
            invalidate();
            return true;
        }

        @Override
        boolean drawControl(Canvas canvas, float time) {
            title.setTextSize(sp(15f));
            title.setTextAlign(Paint.Align.CENTER);
            float t = top(), b = t + dp(42);
            for (int i = 0; i < spec.keyNames.length; i++) {
                boolean down = held && pressed == i, on = spec.keyOn[i];
                int tone = i == 0 ? Flap.MAIN : Flap.PLAIN;
                Flap.slab(canvas, left(i), t, left(i) + each(), b, down ? 1f : 0f, tone, on, px, paint);
                title.setColor(Flap.slabInk(tone, on));
                canvas.drawText(spec.keyNames[i], left(i) + each() / 2f, (t + b) / 2f - px + title.getTextSize() * 0.34f + (down ? 2f * px : 0f), title);
                if (ring.at > 0.02f && i == cursor) Flap.brackets(canvas, left(i) - 2f * px, t - 2f * px, left(i) + each() + 2f * px, b + 2f * px, px, paint);
            }
            title.setTextAlign(Paint.Align.LEFT);
            title.setTextSize(sp(16.5f));
            return false;
        }
    }

    private final class BlockView extends LinearLayout {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String title;
        private final float head;

        BlockView(String title) {
            super(SettingsActivity.this);
            this.title = title == null ? "" : title.toUpperCase(Locale.US);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
            ink.setTypeface(boldFace);
            ink.setTextSize(sp(15f));
            head = this.title.isEmpty() ? 0f : ink.getTextSize() * 1.9f;
            setPadding(0, Math.round(head) + px, 0, 3 * px);
        }

        void line() {
            boolean first = true;
            for (int i = 0; i < getChildCount(); i++) {
                View view = getChildAt(i);
                if (!(view instanceof Row) || view.getVisibility() != VISIBLE) continue;
                ((Row) view).first = first;
                view.invalidate();
                first = false;
            }
            setVisibility(first ? GONE : VISIBLE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float wide = getWidth(), tall = getHeight();
            if (head > 0f) {
                float base = head * 0.68f;
                ink.setColor(Flap.WHITE);
                ink.setColor(Flap.INK);
                canvas.drawText(title, dp(5), base, ink);
                float from = dp(13) + ink.measureText(title), y = base - ink.getTextSize() * 0.32f;
                for (float x = from; x < wide - dp(8); x += 6f * px) Flap.bar(canvas, x, y, x + 2f * px, y + px, 0xFFB8A870, paint);
            }
            Flap.plate(canvas, 0f, head, wide, tall, 5, px, Flap.INK, paint);
            Flap.plate(canvas, px, head + px, wide - px, tall - px, 4, px, 0xFFD9CC98, paint);
            Flap.plate(canvas, px, head + px, wide - px, tall - 3f * px, 4, px, Flap.CARD, paint);
        }
    }

    private class PageView extends NestedScrollView {
        final LinearLayout column;
        final List<View> marks = new ArrayList<>();
        boolean full;

        PageView() {
            super(SettingsActivity.this);
            setVerticalScrollBarEnabled(false);
            setClipToPadding(false);
            setSmoothScrollingEnabled(true);
            column = new LinearLayout(SettingsActivity.this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setClipChildren(false);
            column.setPadding(dp(14), dp(12), dp(14), dp(36));
            addView(column, new FrameLayout.LayoutParams(MATCH, WRAP));
        }

        @Override
        public boolean hasOverlappingRendering() {
            return false;
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = MeasureSpec.getSize(wideSpec), side = full ? 0 : Math.max(dp(14), (wide - dp(700)) / 2);
            if (column.getPaddingLeft() != side) column.setPadding(side, column.getPaddingTop(), side, column.getPaddingBottom());
            super.onMeasure(wideSpec, tallSpec);
        }

        @Override
        protected void onScrollChanged(int x, int y, int oldX, int oldY) {
            super.onScrollChanged(x, y, oldX, oldY);
            if (this == showing) scrolled(y);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) stopGlide();
            return super.onInterceptTouchEvent(event);
        }

        void add(View view, int gap) {
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(MATCH, WRAP);
            place.topMargin = column.getChildCount() == 0 ? 0 : dp(gap);
            column.addView(view, place);
        }
    }

    private ValueAnimator glide;

    private void stopGlide() {
        if (glide != null) glide.cancel();
        glide = null;
        gliding = false;
    }

    private boolean gliding;

    private void glideTo(final PageView page, int to, boolean aimed) {
        stopGlide();
        final int most = Math.max(0, page.column.getHeight() - page.getHeight()), target = Math.max(0, Math.min(most, to));
        if (Flap.calm) {
            page.scrollTo(0, target);
            return;
        }
        int from = page.getScrollY();
        if (from == target) return;
        gliding = aimed;
        glide = ValueAnimator.ofInt(from, target);
        glide.setDuration(Math.min(520L, 220L + Math.abs(target - from) / 6));
        glide.setInterpolator(new DecelerateInterpolator(2.2f));
        glide.addUpdateListener(animation -> {
            int at = (Integer) animation.getAnimatedValue();
            page.scrollTo(0, at);
            if (at == target) gliding = false;
        });
        glide.start();
    }

    private final class Note extends View {
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;
        private final float size;
        private final boolean center;
        private String text;
        private String[] lines = {};

        Note(String text, float size, int color, boolean center) {
            super(SettingsActivity.this);
            this.text = text;
            this.color = color;
            this.size = size;
            this.center = center;
            ink.setTypeface(plainFace);
        }

        void put(String text) {
            if (text.equals(this.text)) return;
            this.text = text;
            requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = MeasureSpec.getSize(wideSpec);
            ink.setTextSize(sp(size));
            lines = Flap.wrap(text, ink, wide - dp(10));
            setMeasuredDimension(wide, Math.round(lines.length * ink.getTextSize() * 1.32f + dp(4)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            ink.setColor(color);
            ink.setTextAlign(center ? Paint.Align.CENTER : Paint.Align.LEFT);
            for (int i = 0; i < lines.length; i++) canvas.drawText(lines[i], center ? getWidth() / 2f : dp(5), ink.getTextSize() * (1.32f * i + 1f), ink);
        }
    }

    private final class Tile extends View {
        private final Paint paint = new Paint(), title = new Paint(Paint.ANTI_ALIAS_FLAG), small = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Flap.Spring press = new Flap.Spring(800f, 34f, 0.004f), hop = new Flap.Spring(420f, 13f, 0.01f);
        private final String name, icon;
        private String note, badge;
        private final Runnable go;
        private String[] titleLines = {}, noteLines = {};
        private boolean held;
        private float downX, downY;
        private long before;
        int tone = Flap.CARD;

        Tile(String name, String note, String icon, Runnable go) {
            super(SettingsActivity.this);
            this.name = name;
            this.note = note;
            this.icon = icon;
            this.go = go;
            title.setTypeface(boldFace);
            small.setTypeface(plainFace);
            setFocusable(true);
            setClickable(true);
            setContentDescription(name + ". " + note);
        }

        void put(String note, String badge) {
            if (note.equals(this.note) && (badge == null ? this.badge == null : badge.equals(this.badge))) return;
            this.note = note;
            this.badge = badge;
            setContentDescription(name + ". " + note + (badge == null ? "" : ". " + badge));
            requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = MeasureSpec.getSize(wideSpec);
            title.setTextSize(sp(15.5f));
            small.setTextSize(sp(12.5f));
            float room = wide - dp(54) - dp(10);
            titleLines = Flap.wrap(name, title, room);
            noteLines = Flap.wrap(note, small, room);
            int tall = Math.round(Math.max(dp(66), titleLines.length * title.getTextSize() * 1.2f + noteLines.length * small.getTextSize() * 1.24f + dp(26)));
            setMeasuredDimension(wide, MeasureSpec.getMode(tallSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(tallSpec) : tall);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                held = true;
                downX = event.getX();
                downY = event.getY();
            } else if (action == MotionEvent.ACTION_MOVE) {
                held &= Math.abs(event.getX() - downX) < dp(14) && Math.abs(event.getY() - downY) < dp(14);
            } else if (action == MotionEvent.ACTION_UP) {
                boolean tapped = held;
                held = false;
                if (tapped) performClick();
            } else if (action == MotionEvent.ACTION_CANCEL) {
                held = false;
            }
            invalidate();
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            feel().play(Feel.BUTTON);
            hop.speed = 9f;
            invalidate();
            lastTile = this;
            go.run();
            return true;
        }

        @Override
        public boolean onKeyDown(int code, KeyEvent event) {
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_SPACE || code == KeyEvent.KEYCODE_BUTTON_A) {
                if (event.getRepeatCount() == 0) performClick();
                return true;
            }
            return super.onKeyDown(code, event);
        }

        @Override
        protected void onFocusChanged(boolean gain, int direction, Rect from) {
            super.onFocusChanged(gain, direction, from);
            if (gain) hop.speed = 5f;
            invalidate();
        }

        @Override
        public void onHoverChanged(boolean hovered) {
            super.onHoverChanged(hovered);
            if (hovered) hop.speed = 5f;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float time = Math.max(0f, Math.min(0.04f, (now - before) / 1000f)), wide = getWidth(), tall = getHeight(), depth = 3f * px;
            before = now;
            press.to = held ? 1f : 0f;
            boolean moving = press.step(time) | hop.step(time);
            float down = Math.max(0f, Math.min(1f, press.at)) * depth;
            Flap.plate(canvas, 0f, down, wide, tall, 4, px, Flap.INK, paint);
            Flap.plate(canvas, px, px + down, wide - px, tall - px, 3, px, Flap.mix(tone, 0xFF9A8648, 0.42f), paint);
            Flap.plate(canvas, px, px + down, wide - px, tall - px - depth + down * 0.6f, 3, px, held || isHovered() ? Flap.mix(tone, Flap.GOLD, 0.22f) : tone, paint);
            float middle = (tall - depth) / 2f + down;
            paint.setColor(Flap.INK);
            Flap.stamp(canvas, icon, 0, dp(28), middle - hop.at * dp(5), Flap.cell(icon, dp(39), dp(2.6f)), paint);
            float high = titleLines.length * title.getTextSize() * 1.2f + noteLines.length * small.getTextSize() * 1.24f, y = middle - high / 2f;
            title.setColor(Flap.INK);
            for (String line : titleLines) {
                canvas.drawText(line, dp(54), y + title.getTextSize() * 0.95f, title);
                y += title.getTextSize() * 1.2f;
            }
            small.setColor(badge != null ? Flap.RUST : Flap.SOFT);
            for (String line : noteLines) {
                canvas.drawText(line, dp(54), y + small.getTextSize() * 0.95f, small);
                y += small.getTextSize() * 1.24f;
            }
            if (isFocused() && !isInTouchMode()) Flap.brackets(canvas, -px, -px, wide + px, tall + px, px, paint);
            if (moving) postInvalidateOnAnimation();
        }
    }

    private Tile lastTile;

    private final class Tiles extends ViewGroup {
        Tiles() {
            super(SettingsActivity.this);
            setClipChildren(false);
        }

        private int across(int wide) {
            return Math.max(1, Math.min(4, wide / dp(textScale > 1.1f ? 210 : 160)));
        }

        private int shown() {
            int count = 0;
            for (int i = 0; i < getChildCount(); i++) if (getChildAt(i).getVisibility() != GONE) count++;
            return count;
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = MeasureSpec.getSize(wideSpec), per = Math.max(1, Math.min(across(wide), shown())), gap = dp(9), each = (wide - gap * (per - 1)) / per, tall = 0;
            List<View> line = new ArrayList<>();
            for (int i = 0, seen = 0; i < getChildCount(); i++) {
                View view = getChildAt(i);
                if (view.getVisibility() == GONE) continue;
                line.add(view);
                seen++;
                if (line.size() < per && seen < shown()) continue;
                int mine = (wide - gap * (line.size() - 1)) / line.size(), high = 0;
                for (View one : line) {
                    one.measure(MeasureSpec.makeMeasureSpec(mine, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                    high = Math.max(high, one.getMeasuredHeight());
                }
                for (View one : line) one.measure(MeasureSpec.makeMeasureSpec(mine, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(high, MeasureSpec.EXACTLY));
                tall += high + gap;
                line.clear();
            }
            setMeasuredDimension(wide, Math.max(0, tall - gap));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int x = 0, y = 0, gap = dp(9), wide = right - left;
            for (int i = 0; i < getChildCount(); i++) {
                View view = getChildAt(i);
                if (view.getVisibility() == GONE) continue;
                if (x > 0 && x + view.getMeasuredWidth() > wide + 2) {
                    x = 0;
                    y += gap + rowTall;
                }
                rowTall = view.getMeasuredHeight();
                view.layout(x, y, x + view.getMeasuredWidth(), y + view.getMeasuredHeight());
                x += view.getMeasuredWidth() + gap;
            }
        }

        private int rowTall;
    }

    private final class Chips extends View {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Flap.Spring x = new Flap.Spring(480f, 40f, 0.3f), w = new Flap.Spring(480f, 40f, 0.3f);
        private String[] names = {};
        private float[] left = {}, wide = {};
        private int at, cursor, pressed = -1;
        private float downX, downY;
        private long before;

        Chips() {
            super(SettingsActivity.this);
            ink.setTypeface(plainFace);
            ink.setTextAlign(Paint.Align.CENTER);
            setFocusable(true);
            setClickable(true);
        }

        void fill(String[] names) {
            this.names = names;
            left = new float[names.length];
            wide = new float[names.length];
            at = cursor = 0;
            ink.setTextSize(sp(14.5f));
            float along = dp(14);
            for (int i = 0; i < names.length; i++) {
                left[i] = along;
                wide[i] = ink.measureText(names[i]) + dp(24);
                along += wide[i] + dp(6);
            }
            span = Math.round(along + dp(8));
            x.jump(names.length > 0 ? left[0] : 0f);
            w.jump(names.length > 0 ? wide[0] : 0f);
            requestLayout();
            invalidate();
        }

        private int span;

        void pick(int index) {
            if (index == at || index < 0 || index >= names.length) return;
            at = cursor = index;
            x.to = left[at];
            w.to = wide[at];
            int target = Math.max(0, Math.round(left[at] + wide[at] / 2f - chipScroll.getWidth() / 2f));
            chipScroll.smoothScrollTo(target, 0);
            invalidate();
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            setMeasuredDimension(Math.max(span, chipScroll.getWidth()), Math.round(Math.max(dp(38), sp(14.5f) * 2.3f) + dp(12)));
        }

        private int over(float px) {
            for (int i = 0; i < names.length; i++) if (px >= left[i] - dp(3) && px <= left[i] + wide[i] + dp(3)) return i;
            return -1;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                pressed = over(event.getX());
                downX = event.getX();
                downY = event.getY();
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (Math.abs(event.getX() - downX) > dp(12) || Math.abs(event.getY() - downY) > dp(18)) pressed = -1;
            } else if (action == MotionEvent.ACTION_UP) {
                int hit = pressed;
                pressed = -1;
                if (hit >= 0) {
                    feel().play(Feel.TICK);
                    jumpTo(hit);
                }
            } else if (action == MotionEvent.ACTION_CANCEL) {
                pressed = -1;
            }
            invalidate();
            return true;
        }

        @Override
        public boolean onKeyDown(int code, KeyEvent event) {
            int way = code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
            if (way != 0 && cursor + way >= 0 && cursor + way < names.length) {
                feel().play(Feel.TICK);
                jumpTo(cursor + way);
                return true;
            }
            return super.onKeyDown(code, event);
        }

        @Override
        protected void onFocusChanged(boolean gain, int direction, Rect from) {
            super.onFocusChanged(gain, direction, from);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float time = Math.max(0f, Math.min(0.04f, (now - before) / 1000f)), top = dp(6), bottom = getHeight() - dp(6);
            before = now;
            boolean moving = x.step(time) | w.step(time);
            for (int i = 0; i < names.length; i++) Flap.framed(canvas, left[i], top, left[i] + wide[i], bottom, 3, px, 0xFFA8956A, pressed == i ? Flap.PALE_GOLD : 0xFFEDE4B8, paint);
            if (names.length > 0) Flap.slab(canvas, x.at, top, x.at + w.at, bottom, 0f, Flap.BAD, true, px, paint);
            ink.setTextSize(sp(14.5f));
            for (int i = 0; i < names.length; i++) {
                float over = Math.max(0f, 1f - Math.abs(left[i] - x.at) / Math.max(1f, left[i] < x.at ? wide[i] : w.at));
                ink.setColor(Flap.mix(Flap.INK, Flap.WHITE, over));
                canvas.drawText(names[i], left[i] + wide[i] / 2f, (top + bottom) / 2f - px + ink.getTextSize() * 0.34f, ink);
            }
            if (isFocused() && !isInTouchMode() && names.length > 0) Flap.brackets(canvas, left[at] - 2f * px, top - 2f * px, left[at] + wide[at] + 2f * px, bottom + 2f * px, px, paint);
            if (moving) postInvalidateOnAnimation();
        }
    }

    private final class Flow extends ViewGroup {
        private final int tall = dp(44), gap = dp(8);

        Flow() {
            super(SettingsActivity.this);
            setClipChildren(false);
        }

        void put(String label, final Runnable run) {
            Flap.Key key = new Flap.Key(SettingsActivity.this, label, null, Flap.PLAIN);
            key.setOnClickListener(view -> {
                feel().play(Feel.TICK);
                run.run();
            });
            addView(key);
        }

        private int settle(int across, boolean lay) {
            int x = 0, y = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View view = getChildAt(i);
                int wide = Math.min(across, Math.round(((Flap.Key) view).room()));
                if (x > 0 && x + wide > across) {
                    x = 0;
                    y += tall + gap;
                }
                if (lay) view.layout(x, y, x + wide, y + tall);
                else view.measure(MeasureSpec.makeMeasureSpec(wide, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(tall, MeasureSpec.EXACTLY));
                x += wide + gap;
            }
            return getChildCount() == 0 ? 0 : y + tall;
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            boolean strip = MeasureSpec.getMode(wideSpec) == MeasureSpec.UNSPECIFIED;
            int across = strip ? 1 << 20 : MeasureSpec.getSize(wideSpec), high = settle(across, false), length = 0;
            for (int i = 0; i < getChildCount(); i++) length += getChildAt(i).getMeasuredWidth() + (i > 0 ? gap : 0);
            setMeasuredDimension(strip ? length : across, high);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            settle(right - left + 1, true);
        }
    }

    private final class Sky extends View {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Flap.Spring fold = new Flap.Spring(520f, 24f, 0.004f);
        private final float dense = Flap.dense(SettingsActivity.this);
        private String text = "", next;
        private long before;
        private boolean ribbon = true, onGrass;
        private float grass;
        int inset;

        Sky() {
            super(SettingsActivity.this);
            ink.setTypeface(boldFace);
            ink.setTextAlign(Paint.Align.CENTER);
            edge.setTypeface(boldFace);
            edge.setTextAlign(Paint.Align.CENTER);
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeJoin(Paint.Join.MITER);
            fold.jump(1f);
        }

        void title(String title) {
            title = title.toUpperCase(Locale.US);
            if (title.equals(next == null ? text : next)) return;
            if (text.isEmpty() || Flap.calm) {
                text = title;
            } else {
                next = title;
                fold.to = 0f;
            }
            invalidate();
        }

        void ribbon(boolean on) {
            ribbon = on;
            invalidate();
        }

        void grounded(boolean on) {
            if (onGrass == on) return;
            onGrass = on;
            if (Flap.calm) grass = on ? 1f : 0f;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float time = Math.max(0f, Math.min(0.04f, (now - before) / 1000f)), wide = getWidth(), tall = getHeight();
            before = now;
            boolean moving = fold.step(time) | grass != (onGrass ? 1f : 0f);
            grass = onGrass ? Math.min(1f, grass + time / 0.13f) : Math.max(0f, grass - time / 0.08f);
            if (next != null && fold.at < 0.12f) {
                text = next;
                next = null;
                fold.to = 1f;
                fold.speed = 0f;
                moving = true;
            }
            boolean dark = darkOutside;
            Flap.bar(canvas, 0f, 0f, wide, tall, dark ? 0xFF008793 : 0xFF4EC0CA, paint);
            if (dark) for (int i = 0; i < 14; i++) {
                float glow = 0.4f + 0.6f * Math.abs((float) Math.sin(now / 900.0 + i * 1.7));
                float x = wide * ((i * 0.618f + 0.07f) % 1f), y = inset + (tall - inset) * ((i * 0.37f + 0.12f) % 0.8f);
                Flap.bar(canvas, x, y, x + px, y + px, Flap.fade(Flap.WHITE, glow), paint);
            }
            for (int i = 0; i < 3; i++) {
                float span = wide + dp(90), x = (now % 1000000L / 1000f * dp(2.5f + i) + span * i * 0.37f) % span - dp(60);
                cloud(canvas, paint, x, inset + dp(7 + i * 15), Math.max(1f, Math.round(dp(1.2f))), dark);
            }
            Flap.bunting(canvas, inset, wide, now, dense, px, paint);
            if (ribbon && !text.isEmpty()) Flap.ribbon(canvas, text, wide, inset, Math.min(sp(20f), dp(25)), dp(132), fold.at, dense, px, paint, ink, edge);
            int rise = Math.round(6f * px * grass * (2f - grass));
            if (rise > 0) {
                float top = tall - rise, low = top + 6f * px;
                Flap.bar(canvas, 0f, top, wide, low, Flap.INK, paint);
                Flap.bar(canvas, 0f, top + px, wide, low - px, 0xFF9CE659, paint);
                for (float x = 0f; x < wide; x += 8f * px) Flap.bar(canvas, x, top + 2f * px, x + 4f * px, low - px, 0xFF73BF2E, paint);
            }
            if (moving) postInvalidateOnAnimation();
            else if (isShown() && !Flap.calm && awake) postInvalidateDelayed(33L);
        }
    }

    private boolean darkOutside, awake = true;

    private void cloud(Canvas canvas, Paint paint, float x, float y, float bit, boolean dark) {
        int light = dark ? 0xFF2C9CA8 : 0xFFF2FCFC, low = dark ? 0xFF1C8492 : 0xFFC8EEF0;
        Flap.bar(canvas, x + 8f * bit, y, x + 18f * bit, y + 3f * bit, light, paint);
        Flap.bar(canvas, x + 4f * bit, y + 3f * bit, x + 25f * bit, y + 6f * bit, light, paint);
        Flap.bar(canvas, x, y + 6f * bit, x + 30f * bit, y + 9f * bit, light, paint);
        Flap.bar(canvas, x + 2f * bit, y + 9f * bit, x + 28f * bit, y + 10f * bit, low, paint);
    }

    private final class Scene extends View {
        private final Paint paint = new Paint(), mirror = new Paint();
        private final Bitmap[] birds = new Bitmap[3];
        private Bitmap band, pipe, pipeDown;
        private float y = 0.45f, speed, along, tilt;
        private long before;
        private int look = -9;
        private boolean shut;

        Scene() {
            super(SettingsActivity.this);
            setClickable(true);
            setContentDescription("Your bird");
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            setMeasuredDimension(MeasureSpec.getSize(wideSpec), Math.max(dp(46), Math.min(dp(104), Math.round((lastHeight > 0 ? lastHeight : dp(600)) * 0.17f))));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN && y > 0.02f) {
                speed = -1.55f;
                feel().play(Feel.FLAP);
            }
            return true;
        }

        private Bitmap load(int id, int tall) {
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inScaled = false;
                Bitmap raw = BitmapFactory.decodeResource(getResources(), id, options);
                return raw == null ? null : Bitmap.createScaledBitmap(raw, Math.max(1, raw.getWidth() * tall / raw.getHeight()), Math.max(1, tall), false);
            } catch (RuntimeException | OutOfMemoryError e) {
                return null;
            }
        }

        private void prepare(int tall) {
            int wanted = option(PREF_BIRD_COLOR);
            if (wanted < 0 || wanted > 2) wanted = 0;
            if (look != wanted) {
                look = wanted;
                int[][] ids = {{R.drawable.yellowbird_upflap, R.drawable.yellowbird_midflap, R.drawable.yellowbird_downflap}, {R.drawable.bluebird_upflap, R.drawable.bluebird_midflap, R.drawable.bluebird_downflap},
                        {R.drawable.redbird_upflap, R.drawable.redbird_midflap, R.drawable.redbird_downflap}};
                for (int i = 0; i < 3; i++) birds[i] = load(ids[look][i], dp(24));
            }
            if (band != null || shut) return;
            shut = true;
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inScaled = false;
                Bitmap atlas = BitmapFactory.decodeResource(getResources(), R.drawable.atlas, options);
                if (atlas != null) {
                    Bitmap cut = Bitmap.createBitmap(atlas, darkOutside ? 292 : 0, 300, 288, 100);
                    band = Bitmap.createScaledBitmap(cut, 288 * tall / 118, 100 * tall / 118, false);
                    atlas.recycle();
                }
                Bitmap raw = BitmapFactory.decodeResource(getResources(), R.drawable.pipe_green, options);
                if (raw != null) {
                    pipe = Bitmap.createScaledBitmap(raw, dp(34), Math.max(1, dp(34) * raw.getHeight() / raw.getWidth()), false);
                    Matrix flip = new Matrix();
                    flip.setScale(1f, -1f);
                    pipeDown = Bitmap.createBitmap(pipe, 0, 0, pipe.getWidth(), pipe.getHeight(), flip, false);
                }
            } catch (RuntimeException | OutOfMemoryError ignored) {
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float time = Math.max(0f, Math.min(0.04f, (now - before) / 1000f)), wide = getWidth(), tall = getHeight(), floor = tall - 6f * px;
            before = now;
            prepare(Math.round(tall));
            Flap.bar(canvas, 0f, 0f, wide, floor, darkOutside ? 0xFF008793 : 0xFF4EC0CA, paint);
            along += time * dp(34);
            float gap = dp(150), first = -(along % gap), hole = floor * 0.62f;
            for (int i = 0; i < 2; i++) cloud(canvas, paint, (wide + dp(80)) * (((now % 1000000L) / 1000f * 0.006f * (i + 1) + i * 0.5f) % 1f) - dp(60), dp(6 + 20 * i), Math.max(1f, Math.round(dp(1.1f))), darkOutside);
            paint.setColor(Flap.INK);
            if (band != null) {
                float shift = -(along * 0.25f % band.getWidth());
                for (float x = shift; x < wide; x += band.getWidth()) canvas.drawBitmap(band, Math.round(x), Math.round(floor - band.getHeight()), paint);
            }
            float birdX = wide * 0.3f, aim = 0.45f;
            for (int i = 0; first + i * gap < wide + dp(40); i++) {
                long number = (long) (along / gap) + i;
                float middle = floor * (0.44f + 0.13f * (float) Math.sin(number * 2.3)), x = first + i * gap;
                if (x + dp(34) > birdX - dp(16) && x < birdX + dp(110)) aim = middle / floor;
                if (pipe == null || pipeDown == null) continue;
                canvas.save();
                canvas.clipRect(0f, 0f, wide, floor);
                canvas.drawBitmap(pipeDown, Math.round(x), Math.round(middle - hole / 2f - pipeDown.getHeight()), paint);
                canvas.drawBitmap(pipe, Math.round(x), Math.round(middle + hole / 2f), paint);
                canvas.restore();
            }
            if (!Flap.calm) {
                speed += 3.4f * time;
                y += speed * time;
                if (y > aim + 0.05f && speed > 0f) speed = -0.72f;
                y = Math.max(0f, Math.min(0.9f, y));
                tilt += (Math.max(-20f, Math.min(35f, speed * 34f)) - tilt) * Math.min(1f, time * 12f);
            }
            Bitmap bird = birds[(int) (now / 90L % 4L) == 3 ? 1 : (int) (now / 90L % 4L)];
            if (bird != null) {
                canvas.save();
                canvas.rotate(tilt, birdX, y * floor);
                canvas.drawBitmap(bird, birdX - bird.getWidth() / 2f, y * floor - bird.getHeight() / 2f, paint);
                canvas.restore();
            }
            Flap.bar(canvas, 0f, floor, wide, tall, Flap.INK, paint);
            Flap.bar(canvas, 0f, floor + px, wide, tall - px, 0xFF9CE659, paint);
            float step = 8f * px, from = -(along % step);
            for (float x = from; x < wide; x += step) Flap.bar(canvas, x, floor + 2f * px, x + 4f * px, tall - px, 0xFF73BF2E, paint);
            if (isShown() && awake && !Flap.calm && home.getScrollY() < getBottom()) postInvalidateOnAnimation();
        }
    }

    private final class Sand extends View {
        private final Paint paint = new Paint();

        Sand() {
            super(SettingsActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(Flap.SAND);
            paint.setColor(0xFFEBE3A4);
            float tile = dp(38);
            int row = 0;
            for (float y = dp(12); y < getHeight(); y += tile / 2f, row++) for (float x = row % 2 * tile / 2f + dp(8); x < getWidth(); x += tile) canvas.drawRect(Math.round(x), Math.round(y), Math.round(x) + 2 * px, Math.round(y) + px, paint);
        }
    }

    private final class Finder extends View {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean held;

        Finder() {
            super(SettingsActivity.this);
            ink.setTypeface(plainFace);
            setClickable(true);
            setFocusable(true);
            setContentDescription("Search settings");
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            setMeasuredDimension(MeasureSpec.getSize(wideSpec), dp(52));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) held = true;
            else if (action == MotionEvent.ACTION_CANCEL) held = false;
            else if (action == MotionEvent.ACTION_UP && held) {
                held = false;
                performClick();
            }
            invalidate();
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            feel().play(Feel.TICK);
            openSearch();
            return true;
        }

        @Override
        protected void onFocusChanged(boolean gain, int direction, Rect from) {
            super.onFocusChanged(gain, direction, from);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float wide = getWidth(), tall = getHeight();
            Flap.framed(canvas, 0f, 0f, wide, tall, 4, px, Flap.INK, held ? Flap.PALE_GOLD : Flap.WHITE, paint);
            Flap.bar(canvas, 3f * px, px, wide - 3f * px, 3f * px, 0xFFE9E2C6, paint);
            Flap.stamp(canvas, "search", Flap.ORANGE, dp(28), tall / 2f, Math.round(dp(1.8f)), paint);
            ink.setTextSize(sp(16.5f));
            ink.setColor(0xFF9A8670);
            canvas.drawText(Flap.clip("What do you want to change?", ink, wide - dp(62)), dp(50), tall / 2f + ink.getTextSize() * 0.34f, ink);
            if (isFocused() && !isInTouchMode()) Flap.brackets(canvas, -px, -px, wide + px, tall + px, px, paint);
        }
    }

    private final class Frame extends FrameLayout {
        private final Paint paint = new Paint();

        Frame() {
            super(SettingsActivity.this);
            setWillNotDraw(false);
            setPadding(2 * px, 2 * px, 2 * px, 2 * px);
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            float wide = getWidth(), tall = getHeight();
            Flap.bar(canvas, 2f * px, 0f, wide - 2f * px, 2f * px, Flap.INK, paint);
            Flap.bar(canvas, 2f * px, tall - 2f * px, wide - 2f * px, tall, Flap.INK, paint);
            Flap.bar(canvas, 0f, 2f * px, 2f * px, tall - 2f * px, Flap.INK, paint);
            Flap.bar(canvas, wide - 2f * px, 2f * px, wide, tall - 2f * px, Flap.INK, paint);
            for (int i = 0; i < 4; i++) {
                float x = i % 2 == 0 ? 2f * px : wide - 4f * px, y = i < 2 ? 2f * px : tall - 4f * px;
                Flap.bar(canvas, x, y, x + 2f * px, y + 2f * px, Flap.INK, paint);
            }
        }
    }

    private FrameLayout root, stack, stage;
    private LinearLayout column, panes, rightSide;
    private FrameLayout topBar;
    private Sky sky;
    private Frame frame;
    private Flap.Key backKey, findKey, sizeKey;
    private HorizontalScrollView chipScroll;
    private Chips chips;
    private PageView home, showing, searchPage;
    private Scene scene;
    private Tile changedTile, replayTile, updateTile;
    private Tiles changedTiles;
    private TextView caption;
    private ToastCard.Plate captionPlate;
    private int currentPage = HOME, lastWidth = -1, lastHeight = -1, tallest;
    private boolean fromSearch, smallView, previewSeen, wideScreen;
    private OnBackPressedCallback backCall;

    private void bindLayout() {
        px = Flap.px(this);
        plainFace = Flap.font(this);
        boldFace = Flap.bold(this);
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        darkOutside = hour < 6 || hour >= 20;
        smallView = Boolean.TRUE.equals(prefs.getAll().get(KEY_SMALL_VIEW));
        root = new FrameLayout(this);
        root.setBackgroundColor(Flap.SAND);
        root.addView(new Sand(), new FrameLayout.LayoutParams(MATCH, MATCH));
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, new FrameLayout.LayoutParams(MATCH, MATCH));

        topBar = new FrameLayout(this);
        sky = new Sky();
        topBar.addView(sky, new FrameLayout.LayoutParams(MATCH, MATCH));
        backKey = new Flap.Key(this, null, "back", Flap.PLAIN);
        backKey.setContentDescription("Back");
        backKey.setOnClickListener(v -> {
            feel().play(Feel.BUTTON);
            goBack();
        });
        topBar.addView(backKey, new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.LEFT | Gravity.BOTTOM));
        findKey = new Flap.Key(this, null, "search", Flap.PLAIN);
        findKey.setContentDescription("Search settings");
        findKey.setOnClickListener(v -> {
            feel().play(Feel.BUTTON);
            if (!searching) openSearch();
            else if (searchField.getText().length() > 0) searchField.setText("");
            else closeSearch();
        });
        topBar.addView(findKey, new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.RIGHT | Gravity.BOTTOM));
        createSearch();
        column.addView(topBar, new LinearLayout.LayoutParams(MATCH, dp(62)));

        panes = new LinearLayout(this);
        panes.setBaselineAligned(false);
        column.addView(panes, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        frame = new Frame();
        stage = new FrameLayout(this);
        frame.addView(stage, new FrameLayout.LayoutParams(MATCH, MATCH));
        captionPlate = new ToastCard.Plate(this, ToastCard.DONE);
        caption = Flap.words(this, "", 14, Flap.INK, false);
        caption.setBackground(captionPlate);
        caption.setPadding(dp(48), dp(8), dp(16), dp(11));
        caption.setMinHeight(dp(44));
        caption.setGravity(Gravity.CENTER_VERTICAL);
        caption.setMaxLines(2);
        caption.setAlpha(0f);
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        at.setMargins(dp(8), dp(8), dp(8), dp(8));
        frame.addView(caption, at);
        sizeKey = new Flap.Key(this, null, smallView ? "unfold" : "fold", Flap.PLAIN);
        sizeKey.setContentDescription("Change the preview size");
        sizeKey.setOnClickListener(v -> {
            smallView = !smallView;
            prefs.edit().putBoolean(KEY_SMALL_VIEW, smallView).apply();
            sizeKey.put(null, smallView ? "unfold" : "fold", Flap.PLAIN);
            feel().play(Feel.TICK);
            applyPaneLayout(lastWidth, lastHeight, true);
        });
        FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.TOP | Gravity.RIGHT);
        corner.setMargins(0, dp(6), dp(6), 0);
        frame.addView(sizeKey, corner);
        panes.addView(frame, new LinearLayout.LayoutParams(MATCH, dp(200)));
        frame.setVisibility(View.GONE);

        rightSide = new LinearLayout(this);
        rightSide.setOrientation(LinearLayout.VERTICAL);
        panes.addView(rightSide, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chips = new Chips();
        chipScroll.addView(chips, new FrameLayout.LayoutParams(WRAP, WRAP));
        chipScroll.setFillViewport(true);
        chipScroll.setVisibility(View.GONE);
        chipScroll.setOnGenericMotionListener((view, event) -> {
            if (event.getActionMasked() != MotionEvent.ACTION_SCROLL) return false;
            float amount = event.getAxisValue(MotionEvent.AXIS_HSCROLL) - event.getAxisValue(MotionEvent.AXIS_VSCROLL);
            if (amount == 0f) return false;
            chipScroll.smoothScrollBy(Math.round(amount * dp(56)), 0);
            return true;
        });
        rightSide.addView(chipScroll, new LinearLayout.LayoutParams(MATCH, WRAP));
        stack = new FrameLayout(this);
        rightSide.addView(stack, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        setContentView(root);

        backCall = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backCall);

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets safe = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            int typing = windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom, under = Popup.keyboard(root, typing, safe.bottom) ? safe.bottom : Math.max(safe.bottom, typing);
            if (view.getPaddingBottom() != under) view.setPadding(0, 0, 0, under);
            panes.setPadding(safe.left, 0, safe.right, 0);
            barInset(safe.top, safe.left, safe.right);
            return WindowInsetsCompat.CONSUMED;
        });
        barInset(0, 0, 0);
        root.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            final int width = right - left - panes.getPaddingLeft() - panes.getPaddingRight(), height = bottom - top - view.getPaddingBottom() - topBar.getHeight();
            if (width == lastWidth && height == lastHeight) return;
            view.post(() -> applyPaneLayout(width, height, false));
        });
    }

    private void barInset(int top, int left, int right) {
        sky.inset = top;
        LinearLayout.LayoutParams at = (LinearLayout.LayoutParams) topBar.getLayoutParams();
        at.height = dp(62) + top;
        topBar.setLayoutParams(at);
        FrameLayout.LayoutParams one = (FrameLayout.LayoutParams) backKey.getLayoutParams(), two = (FrameLayout.LayoutParams) findKey.getLayoutParams(), field = (FrameLayout.LayoutParams) searchField.getLayoutParams();
        one.leftMargin = dp(12) + left;
        two.rightMargin = dp(12) + right;
        one.bottomMargin = two.bottomMargin = field.bottomMargin = dp(10);
        field.leftMargin = dp(62) + left;
        field.rightMargin = dp(62) + right;
        backKey.setLayoutParams(one);
        findKey.setLayoutParams(two);
        searchField.setLayoutParams(field);
    }

    private void applyPaneLayout(int width, int height, boolean again) {
        if (width <= 0 || height <= 0) return;
        if (width != lastWidth) tallest = 0;
        lastWidth = width;
        lastHeight = height;
        tallest = Math.max(tallest, height);
        wideScreen = width > tallest && width >= dp(520);
        panes.setOrientation(wideScreen ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams one = (LinearLayout.LayoutParams) frame.getLayoutParams(), two = (LinearLayout.LayoutParams) rightSide.getLayoutParams();
        if (wideScreen) {
            one.width = Math.max(dp(200), Math.min(Math.round(width * (smallView ? 0.28f : 0.4f)), dp(460)));
            one.height = MATCH;
            one.setMargins(dp(14), dp(12), 0, dp(14));
            two.width = 0;
            two.height = MATCH;
        } else {
            float share = smallView ? 0.17f : 0.31f;
            one.width = MATCH;
            one.height = Math.max(dp(96), Math.min(Math.min(Math.round(tallest * share), Math.round(height * 0.5f)), dp(320)));
            one.setMargins(dp(14), dp(10), dp(14), 0);
            two.width = MATCH;
            two.height = 0;
        }
        one.weight = 0f;
        two.weight = 1f;
        frame.setLayoutParams(one);
        rightSide.setLayoutParams(two);
    }

    private final Runnable startLight = this::syncLight;

    private void showPreview(boolean on) {
        if (on && !previewSeen) {
            previewSeen = true;
            root.removeCallbacks(startLight);
            root.postDelayed(startLight, 380L);
        }
        if ((frame.getVisibility() == View.VISIBLE) != on) frame.setVisibility(on ? View.VISIBLE : View.GONE);
        previewView.setHostResumed(on && awake);
        if (!on && previewView.scene != 0) {
            previewView.showScene(0);
            sceneNow = 0;
        }
    }

    private int sceneNow;

    private int swaps;
    private long lastSwap;

    private void swap(final PageView to, final int way) {
        final PageView from = showing;
        stopGlide();
        if (from == to) return;
        showing = to;
        lastSwap = SystemClock.uptimeMillis();
        final int turn = ++swaps;
        if (to.getParent() == null) stack.addView(to, new FrameLayout.LayoutParams(MATCH, MATCH));
        for (int i = 0; i < stack.getChildCount(); i++) {
            View old = stack.getChildAt(i);
            if (old == to || old == from) continue;
            old.animate().cancel();
            old.setVisibility(View.GONE);
        }
        to.animate().cancel();
        to.setVisibility(View.VISIBLE);
        if (Flap.calm || way == 0) {
            if (from != null) {
                from.animate().cancel();
                from.setVisibility(View.GONE);
            }
            to.setAlpha(1f);
            to.setTranslationX(0f);
            return;
        }
        to.setAlpha(0f);
        to.setTranslationX(way * dp(36));
        if (from != null) {
            from.animate().cancel();
            from.animate().alpha(0f).translationX(-way * dp(20)).setInterpolator(EASE).setDuration(90L).withEndAction(() -> {
                if (from != showing) from.setVisibility(View.GONE);
            }).start();
        }
        to.postOnAnimation(() -> to.postOnAnimation(() -> {
            if (turn != swaps) return;
            to.animate().alpha(1f).translationX(0f).setInterpolator(EASE).setDuration(220L).withEndAction(null).start();
        }));
    }

    private static final DecelerateInterpolator EASE = new DecelerateInterpolator(2f);
    private int nextReady;

    private final Runnable readyPages = new Runnable() {
        @Override
        public void run() {
            if (root == null || isFinishing() || stack.getWidth() <= 0) return;
            if (SystemClock.uptimeMillis() - lastSwap < 500L || searching) {
                root.postDelayed(this, 300L);
                return;
            }
            while (nextReady < pageList.length && (pageList[nextReady] == null || pageList[nextReady].view != null || nextReady == P_CHANGED)) nextReady++;
            if (nextReady >= pageList.length) return;
            PageView view = pageView(pageList[nextReady++]);
            view.setVisibility(View.GONE);
            stack.addView(view, new FrameLayout.LayoutParams(MATCH, MATCH));
            view.measure(View.MeasureSpec.makeMeasureSpec(stack.getWidth(), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(stack.getHeight(), View.MeasureSpec.EXACTLY));
            view.layout(0, 0, stack.getWidth(), stack.getHeight());
            root.postDelayed(this, 90L);
        }
    };

    private void aimFocus(final View view) {
        if (root.isInTouchMode()) return;
        root.post(() -> {
            if (view != null && view.isShown()) view.requestFocus();
            else if (showing != null) {
                List<View> able = new ArrayList<>();
                ableIn(showing.column, able);
                if (!able.isEmpty()) able.get(0).requestFocus();
            }
        });
    }

    private static void ableIn(View view, List<View> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view.isFocusable() && !(view instanceof ViewGroup)) out.add(view);
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) ableIn(((ViewGroup) view).getChildAt(i), out);
    }

    private void goHome(int way) {
        currentPage = HOME;
        fromSearch = false;
        endSearch();
        chipScroll.setVisibility(View.GONE);
        showPreview(false);
        sky.title("Settings");
        refreshHome();
        swap(home, way);
        sky.grounded(home.getScrollY() > dp(96));
        findKey.setVisibility(View.VISIBLE);
        backCall.setEnabled(false);
        aimFocus(lastTile);
    }

    private void openPage(int id, int way, Spec target) {
        Page page = id >= 0 && id < pageList.length ? pageList[id] : null;
        if (page == null) {
            goHome(way);
            return;
        }
        fromSearch = searching && way > 0;
        endSearch();
        currentPage = id;
        if (id == P_CHANGED) buildChanged();
        PageView view = pageView(page);
        sky.title(page.title);
        sky.grounded(true);
        showPreview(page.seen);
        fillChips(page);
        if (id == P_ABOUT) refreshAbout();
        if (id == P_SERVER) refreshServer();
        if (id == P_REPLAYS) refreshReplayHero();
        swap(view, way);
        backCall.setEnabled(true);
        if (target == null) {
            view.scrollTo(0, 0);
            aimFocus(null);
            return;
        }
        view.post(() -> {
            Row found = null;
            for (Row row : target.rows) if (inside(row, view)) found = row;
            if (found == null || found.getVisibility() != View.VISIBLE) return;
            int top = 0;
            for (View at = found; at != null && at != view; at = (View) at.getParent()) top += at.getTop();
            view.scrollTo(0, Math.max(0, top - Math.max(dp(20), (view.getHeight() - found.getHeight()) / 3)));
            found.flash();
            aimFocus(found);
        });
    }

    private static boolean inside(View view, View parent) {
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) if (at == parent) return true;
        return false;
    }

    private void fillChips(Page page) {
        List<String> names = new ArrayList<>();
        page.view.marks.clear();
        for (Block block : page.blocks) {
            if (block.title == null || block.view == null || block.view.getVisibility() != View.VISIBLE) continue;
            names.add(block.title);
            page.view.marks.add(block.view);
        }
        boolean show = names.size() > 1;
        chipScroll.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            chips.fill(names.toArray(new String[0]));
            chipScroll.scrollTo(0, 0);
        }
    }

    private void jumpTo(int index) {
        if (showing == null || index >= showing.marks.size()) return;
        chips.pick(index);
        glideTo(showing, showing.marks.get(index).getTop() - dp(4), true);
    }

    private void scrolled(int y) {
        if (showing == home) {
            sky.grounded(y > dp(96));
            return;
        }
        if (gliding || showing.marks.size() < 2 || chipScroll.getVisibility() != View.VISIBLE) return;
        int at = 0, most = showing.column.getHeight() - showing.getHeight();
        for (int i = 0; i < showing.marks.size(); i++) if (showing.marks.get(i).getTop() - showing.getHeight() * 0.32f <= y) at = i;
        if (y >= most - dp(2) && most > 0) at = showing.marks.size() - 1;
        chips.pick(at);
    }

    private PageView pageView(Page page) {
        if (page.view != null) return page.view;
        PageView view = page.view = new PageView();
        if (page.note != null) view.add(new Note(page.note, 14.5f, Flap.INK, false), 0);
        for (Block block : page.blocks) {
            block.view = new BlockView(block.title);
            for (Spec spec : block.specs) {
                Row row = spec.make();
                if (!spec.shown) row.setVisibility(View.GONE);
                block.view.addView(row, new LinearLayout.LayoutParams(MATCH, WRAP));
            }
            block.view.line();
            view.add(block.view, 14);
        }
        if (page.id == P_CLASSIC) refreshClassicTab();
        return view;
    }

    private void goBack() {
        Popup popup = Popup.top(root);
        if (popup != null) {
            popup.back();
            return;
        }
        if (searching) {
            closeSearch();
        } else if (currentPage == HOME) {
            finish();
        } else if (fromSearch) {
            reopenSearch();
        } else if (currentPage == P_CLASSIC) {
            openPage(P_FEEL, -1, null);
        } else {
            goHome(-1);
        }
    }

    private void buildHome() {
        home = new PageView();
        home.full = true;
        home.column.setPadding(0, 0, 0, dp(36));
        scene = new Scene();
        home.column.addView(scene, new LinearLayout.LayoutParams(MATCH, WRAP));
        LinearLayout body = new LinearLayout(this) {
            @Override
            protected void onMeasure(int wideSpec, int tallSpec) {
                int side = Math.max(dp(14), (MeasureSpec.getSize(wideSpec) - dp(860)) / 2);
                if (getPaddingLeft() != side) setPadding(side, dp(14), side, 0);
                super.onMeasure(wideSpec, tallSpec);
            }
        };
        body.setOrientation(LinearLayout.VERTICAL);
        body.setClipChildren(false);
        body.setClipToPadding(false);
        body.setPadding(dp(14), dp(14), dp(14), 0);
        home.column.setClipChildren(false);
        home.column.addView(body, new LinearLayout.LayoutParams(MATCH, WRAP));
        body.addView(new Finder(), new LinearLayout.LayoutParams(MATCH, WRAP));
        changedTiles = new Tiles();
        updateTile = new Tile("New version", "", "c_new", () -> openLink(Leaderboard.RELEASES_URL));
        updateTile.tone = Flap.PALE_GOLD;
        updateTile.setVisibility(View.GONE);
        changedTiles.addView(updateTile);
        changedTile = new Tile("What you changed", "", "c_tools", () -> openPage(P_CHANGED, 1, null));
        changedTiles.addView(changedTile);
        homeBlock(body, null, changedTiles);
        shortcuts = new Flow();
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setClipToPadding(false);
        strip.setPadding(dp(14), dp(3), dp(14), dp(3));
        strip.setFocusable(false);
        strip.addView(shortcuts, new FrameLayout.LayoutParams(WRAP, WRAP));
        homeBlock(body, "JUMP TO", strip);
        LinearLayout.LayoutParams wideStrip = (LinearLayout.LayoutParams) strip.getLayoutParams();
        wideStrip.leftMargin = wideStrip.rightMargin = -dp(14);
        for (int i = 0; i < HOME_PAGES.length; i++) {
            Tiles tiles = new Tiles();
            for (final int id : HOME_PAGES[i]) {
                Page page = pageList[id];
                Tile tile = new Tile(page.title, HOME_NOTES[id], page.icon, () -> openPage(id, 1, null));
                if (id == P_SERVER) serverTile = tile;
                tiles.addView(tile);
            }
            homeBlock(body, HOME_TITLES[i], tiles);
        }
    }

    private Tile serverTile;
    private Flow shortcuts;
    private String shortcutsFor;
    private static final String[][] SHORTCUTS = {{"Sound", "row_sound"}, {"Vibration", "row_haptic_feedback"}, {"Weather", "row_weather"}, {"Classic feel", "button_classic_feel"}, {"Day or night", "row_background"},
            {"Better graphics", "row_enhanced_graphics"}, {"My name", "button_board_name"}, {"Friend requests", "row_profile_requests"}, {"Pause button", "row_pause_button"}, {"Reset", "button_reset_all"}};

    private void fillShortcuts() {
        String now = TextUtils.join(",", recentNames());
        if (now.equals(shortcutsFor)) return;
        shortcutsFor = now;
        shortcuts.removeAllViews();
        List<String> used = new ArrayList<>();
        for (String name : recentNames()) {
            Spec spec = specs.get(name);
            if (used.size() > 2 || spec == null || !spec.shown || spec.title.length() > 22) continue;
            used.add(name);
            shortcut(spec.title, spec);
        }
        for (String[] pick : SHORTCUTS) {
            Spec spec = specs.get(pick[1]);
            if (shortcuts.getChildCount() >= 8 || spec == null || !spec.shown || used.contains(pick[1])) continue;
            shortcut(pick[0], spec);
        }
    }

    private void shortcut(String label, final Spec spec) {
        shortcuts.put(label, () -> openPage(spec.block.page.id, 1, spec));
    }

    private void homeBlock(LinearLayout body, String title, View tiles) {
        if (title != null) {
            TextView label = Flap.words(this, title, 15 * textScale, Flap.INK, true);
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(MATCH, WRAP);
            place.setMargins(dp(4), dp(20), 0, dp(9));
            body.addView(label, place);
        }
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(MATCH, WRAP);
        place.topMargin = title == null ? dp(12) : 0;
        body.addView(tiles, place);
    }

    private void refreshHome() {
        if (home == null) return;
        fillShortcuts();
        int changed = changedSettings();
        changedTile.put(changed == 0 ? "Nothing yet. Everything is as it came" : changed + (changed == 1 ? " setting" : " settings") + ". See them or put them back", null);
        String newer = Leaderboard.newerVersion(this);
        boolean show = newer != null && !newer.isEmpty();
        updateTile.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) updateTile.put("Version " + newer + " is out. Tap to get it", null);
        if (serverTile != null) serverTile.put(serverNote(), null);
    }

    private void buildChanged() {
        Page page = pageList[P_CHANGED];
        if (page.view != null) {
            for (Row row : changedRows) row.spec.rows.remove(row);
            if (page.view.getParent() != null) stack.removeView(page.view);
            if (showing == page.view) showing = null;
        }
        changedRows.clear();
        PageView view = page.view = new PageView();
        view.add(new Note(page.note, 14.5f, Flap.INK, false), 0);
        BlockView top = new BlockView(null);
        top.addView(row("button_reset_all_quick").make(), new LinearLayout.LayoutParams(MATCH, WRAP));
        changedRows.add((Row) top.getChildAt(0));
        top.line();
        view.add(top, 14);
        int found = 0;
        for (Page from : pageList) {
            if (from == null || from.id == P_CLASSIC || from.id == P_CHANGED) continue;
            BlockView block = null;
            for (Block one : from.blocks) for (Spec spec : one.specs) {
                if (spec.setting == null || spec.kind == LOOKS || spec.setting.capture().equals(spec.setting.defaultObject())) continue;
                if (block == null) block = new BlockView(from.title);
                Row row = spec.make();
                link(row, spec);
                block.addView(row, new LinearLayout.LayoutParams(MATCH, WRAP));
                changedRows.add(row);
                found++;
            }
            if (block == null) continue;
            block.line();
            view.add(block, 14);
        }
        if (found == 0) view.add(new Note("Nothing is changed right now. Every setting is the way it came.", 16f, Flap.SOFT, true), 30);
    }

    private final List<Row> changedRows = new ArrayList<>();

    private void link(Row row, final Spec spec) {
        row.crumb = spec.block.page.title + (spec.block.title == null ? "" : " / " + spec.block.title);
        row.crumbGo = () -> openPage(spec.block.page.id, 1, spec);
        row.stale();
    }

    private void announce(String message, String actionLabel, View.OnClickListener action) {
        ToastCard.show(root, message, actionLabel, action, 0);
    }

    private void showCaption(String text) {
        if (frame.getVisibility() != View.VISIBLE) return;
        int cut = text.indexOf(": ");
        String value = cut < 0 ? text : text.substring(cut + 2);
        captionPlate.dress(value.startsWith("Off") ? ToastCard.OFF : ToastCard.DONE);
        caption.setText(text);
        if (!captionUp) {
            captionUp = true;
            caption.animate().cancel();
            caption.setTranslationY(dp(14));
            caption.animate().alpha(1f).translationY(0f).setInterpolator(new OvershootInterpolator(1.6f)).setDuration(240L).start();
        }
        root.removeCallbacks(hideCaptionRunnable);
        root.postDelayed(hideCaptionRunnable, CAPTION_VISIBLE_MS);
    }

    private boolean captionUp;
    private final Runnable saveRunnable = this::flushSave;
    private final Runnable hideCaptionRunnable = () -> {
        captionUp = false;
        caption.animate().alpha(0f).translationY(dp(8)).setInterpolator(null).setDuration(200L).start();
    };

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Popup popup = root == null ? null : Popup.top(root);
        if (popup != null && popup.key(event)) return true;
        if (popup == null && event.getAction() == KeyEvent.ACTION_DOWN && shortcut(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    private boolean shortcut(KeyEvent event) {
        if (showing == null) return false;
        int code = event.getKeyCode();
        boolean ctrl = event.isCtrlPressed();
        View focus = getCurrentFocus();
        boolean typing = focus instanceof EditText && focus.getVisibility() == View.VISIBLE;
        if (ctrl && code == KeyEvent.KEYCODE_F || !typing && !ctrl && (code == KeyEvent.KEYCODE_SLASH || code == KeyEvent.KEYCODE_SEARCH || code == KeyEvent.KEYCODE_BUTTON_Y)) {
            if (searching) {
                searchField.requestFocus();
                searchField.selectAll();
            } else {
                openSearch();
            }
            return true;
        }
        if (ctrl && (code == KeyEvent.KEYCODE_TAB || code == KeyEvent.KEYCODE_PAGE_DOWN || code == KeyEvent.KEYCODE_PAGE_UP)
                || code == KeyEvent.KEYCODE_BUTTON_R1 || code == KeyEvent.KEYCODE_BUTTON_L1) {
            boolean back = code == KeyEvent.KEYCODE_PAGE_UP || code == KeyEvent.KEYCODE_BUTTON_L1 || code == KeyEvent.KEYCODE_TAB && event.isShiftPressed();
            stepPage(back ? -1 : 1);
            return true;
        }
        if (typing) return false;
        int height = Math.max(1, showing.getHeight() - dp(64));
        switch (code) {
            case KeyEvent.KEYCODE_PAGE_DOWN: glideTo(showing, showing.getScrollY() + height, false); return true;
            case KeyEvent.KEYCODE_PAGE_UP: glideTo(showing, showing.getScrollY() - height, false); return true;
            case KeyEvent.KEYCODE_MOVE_HOME: glideTo(showing, 0, false); return true;
            case KeyEvent.KEYCODE_MOVE_END: glideTo(showing, Integer.MAX_VALUE / 2, false); return true;
            default: return false;
        }
    }

    private void stepPage(int way) {
        List<Integer> order = new ArrayList<>();
        order.add(HOME);
        for (int[] some : HOME_PAGES) for (int id : some) order.add(id);
        int at = Math.max(0, order.indexOf(currentPage)), next = order.get((at + way + order.size()) % order.size());
        feel().play(Feel.TICK);
        if (next == HOME) goHome(way);
        else {
            endSearch();
            openPage(next, way, null);
        }
    }

    private EditText searchField;
    private boolean searching;
    private int beforeSearch = HOME, findToken;
    private Tiles foundTiles;
    private Note foundNote, recentNote, ideasNote;
    private BlockView foundBlock, recentBlock;
    private Flow ideas;
    private final Map<Spec, Row> foundRows = new HashMap<>();
    private static final HashSet<String> FILLER = new HashSet<>(Arrays.asList("how", "to", "the", "change", "turn", "on", "off", "so", "that", "is", "have", "get", "make", "my", "a", "an", "i", "want", "do", "where", "set", "setting", "settings", "please", "can", "of", "in", "for", "and", "me", "it", "with", "when", "your", "too", "more", "less", "be", "enable", "disable", "stop", "show", "option", "options", "why", "who", "no", "without", "rid", "not", "dont", "don", "t", "add", "need"));

    private void createSearch() {
        searchField = Flap.field(this, "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "Search settings");
        searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        searchField.setPadding(dp(14), 0, dp(14), 0);
        searchField.setGravity(Gravity.CENTER_VERTICAL);
        searchField.setSelectAllOnFocus(false);
        searchField.setFilters(new InputFilter[] {new InputFilter.LengthFilter(50)});
        searchField.setVisibility(View.GONE);
        topBar.addView(searchField, new FrameLayout.LayoutParams(MATCH, dp(42), Gravity.BOTTOM));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                if (searching) find(text.toString());
            }
        });
        searchField.setOnEditorActionListener((view, action, event) -> {
            hideKeyboard();
            if (!root.isInTouchMode()) aimFocus(null);
            return true;
        });
    }

    private void buildSearch() {
        if (searchPage != null) return;
        searchPage = new PageView();
        foundNote = new Note("", 14.5f, Flap.INK, false);
        foundTiles = new Tiles();
        foundBlock = new BlockView(null);
        ideasNote = new Note("Type anything, like \"make it louder\" or \"night\". Small typos are fine.", 14.5f, Flap.INK, false);
        ideas = new Flow();
        for (final String idea : IDEAS) ideas.put(idea, () -> {
            searchField.setText(idea);
            searchField.setSelection(idea.length());
        });
        recentNote = new Note("You changed these lately", 14.5f, Flap.INK, false);
        recentBlock = new BlockView(null);
        searchPage.add(foundNote, 0);
        searchPage.add(foundTiles, 8);
        searchPage.add(foundBlock, 8);
        searchPage.add(ideasNote, 0);
        searchPage.add(ideas, 8);
        searchPage.add(recentNote, 22);
        searchPage.add(recentBlock, 4);
        for (Spec spec : allSpecs) {
            StringBuilder more = new StringBuilder(spec.block.page.title);
            if (spec.block.title != null) more.append(' ').append(spec.block.title);
            if (spec.usual != null) more.append(' ').append(spec.usual);
            StringBuilder words = new StringBuilder(spec.words);
            if (spec.options != null) for (String option : spec.options) words.append(' ').append(option);
            if (spec.setting != null) words.append(' ').append(textName(spec.setting).replace('_', ' '));
            spec.findTitle = pieces(spec.title);
            spec.findWords = pieces(words.toString());
            spec.findMore = pieces(more.toString());
        }
    }

    private void openSearch() {
        if (searching) return;
        beforeSearch = currentPage;
        buildSearch();
        startSearch();
        searchField.setText("");
        find("");
        swap(searchPage, 1);
        searchField.requestFocus();
        searchField.post(() -> {
            InputMethodManager keyboardService = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboardService != null && searching) keyboardService.showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    private void startSearch() {
        searching = true;
        fromSearch = false;
        backCall.setEnabled(true);
        sky.ribbon(false);
        sky.grounded(true);
        searchField.setVisibility(View.VISIBLE);
        findKey.put(null, "close", Flap.PLAIN);
        findKey.setContentDescription("Clear search");
        chipScroll.setVisibility(View.GONE);
        showPreview(false);
    }

    private void reopenSearch() {
        String query = searchField.getText().toString();
        startSearch();
        find(query);
        swap(searchPage, -1);
        aimFocus(null);
    }

    private void endSearch() {
        if (!searching) return;
        searching = false;
        findToken++;
        hideKeyboard();
        searchField.clearFocus();
        searchField.setVisibility(View.GONE);
        sky.ribbon(true);
        findKey.put(null, "search", Flap.PLAIN);
        findKey.setContentDescription("Search settings");
    }

    private void closeSearch() {
        if (!searching) return;
        if (beforeSearch == HOME) goHome(-1);
        else {
            int back = beforeSearch;
            endSearch();
            openPage(back, -1, null);
        }
    }

    private void hideKeyboard() {
        InputMethodManager keyboardService = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboardService != null) keyboardService.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
    }

    private static String searchable(String text) {
        return text == null ? "" : text.toLowerCase(Locale.US).replace('_', ' ').replace('-', ' ');
    }

    private static String[] pieces(String text) {
        List<String> out = new ArrayList<>();
        for (String word : searchable(text).split("[^a-z0-9]+")) if (!word.isEmpty()) out.add(word);
        return out.toArray(new String[0]);
    }

    private static boolean near(String a, String b, int most) {
        int n = a.length(), m = b.length();
        if (Math.abs(n - m) > most) return false;
        int[] older = new int[m + 1], old = new int[m + 1], now = new int[m + 1];
        for (int j = 0; j <= m; j++) old[j] = j;
        for (int i = 1; i <= n; i++) {
            now[0] = i;
            int least = i;
            for (int j = 1; j <= m; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                now[j] = Math.min(Math.min(now[j - 1] + 1, old[j] + 1), old[j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) now[j] = Math.min(now[j], older[j - 2] + 1);
                least = Math.min(least, now[j]);
            }
            if (least > most) return false;
            int[] spare = older;
            older = old;
            old = now;
            now = spare;
        }
        return old[m] <= most;
    }

    private static int best(String word, String[] list, int same, int start, int within, int close) {
        int best = 0, slips = word.length() >= 8 ? 2 : word.length() >= 4 ? 1 : 0;
        for (String one : list) {
            if (one.equals(word)) return same;
            if (one.startsWith(word)) best = Math.max(best, start);
            else if (one.length() >= 4 && word.startsWith(one)) best = Math.max(best, start - 12);
            else if (word.length() >= 3 && one.contains(word)) best = Math.max(best, within);
            else if (slips > 0 && one.length() >= 3 && (near(word, one, slips) || one.length() > word.length() && near(word, one.substring(0, word.length()), 1))) best = Math.max(best, close);
        }
        return best;
    }

    private static final String[] SAME = {"fast faster fastest quick quicker speed slow slower slowest pace", "loud louder quiet quieter volume sound sounds audio mute silent noise music", "big bigger size small smaller large larger tiny huge scale",
            "dark darker night", "bright brighter light lighting day sun", "lag laggy lagging fps smooth stutter stuttering performance choppy freeze", "battery power hot heat", "buzz buzzing vibrate vibration vibrations haptic rumble",
            "friend friends invite invites request requests block", "username name nickname", "handle id username", "old original classic 2013 authentic real retro", "coin coins money shop store buy", "skin skins outfit cosmetics hat costume",
            "easy easier hard harder difficulty", "jump flap tap", "fall drop gravity heavy", "color colour colors tint hue", "lightning thunder storm bolt", "multiplayer online versus match matches 1v1", "leaderboard board rank ranking scores", "photo video record recording replay replays film",
            "language text font letters words", "remove delete erase clear", "restore reset default undo", "device phone model", "private privacy hide hidden", "controller gamepad remote keyboard keys", "shake shaking shakes", "bird character player", "pipe pipes tube tubes obstacle"};
    private static final HashSet<String> SOFT = new HashSet<>(Arrays.asList("bird", "game", "screen", "play", "playing", "hide", "remove", "bigger", "smaller", "faster", "slower", "button", "color", "new", "mode", "phone", "app", "thing", "stuff", "all"));
    private static HashMap<String, List<String>> kin;

    private static List<String> kin(String word) {
        if (kin == null) {
            kin = new HashMap<>();
            for (String group : SAME) {
                String[] all = group.split(" ");
                for (String one : all) {
                    List<String> known = kin.get(one);
                    if (known == null) kin.put(one, known = new ArrayList<>());
                    for (String other : all) if (!other.equals(one) && !known.contains(other)) known.add(other);
                }
            }
        }
        List<String> found = kin.get(word);
        return found == null ? Collections.<String>emptyList() : found;
    }

    private static int hit(String word, String[] title, String[] keys, String[] more) {
        int score = Math.max(best(word, title, 100, 84, 50, 46), Math.max(best(word, keys, 76, 62, 26, 34), best(word, more, 34, 26, 8, 0)));
        if (score >= 76) return score;
        for (String other : kin(word)) {
            for (String one : title) if (one.equals(other)) return Math.max(score, 78);
            for (String one : keys) if (one.equals(other)) score = Math.max(score, 50);
        }
        return score;
    }

    private static int rate(String[] words, String[] title, String[] keys, String[] more, boolean all) {
        float total = 0f, weight = 0f;
        int missed = 0, strong = 0, soft = 0;
        for (String word : words) if (SOFT.contains(word)) soft++;
        for (String word : words) {
            boolean light = soft < words.length && SOFT.contains(word);
            int score = hit(word, title, keys, more);
            if (score == 0 && light) {
                total -= 6f;
                continue;
            }
            float share = light ? 0.45f : 1f;
            if (score == 0) missed++;
            else if (!light) strong++;
            total += score * share;
            weight += share;
        }
        if (weight <= 0f || strong == 0 && soft < words.length || all && missed > 0 || missed == words.length) return 0;
        return Math.round(total / weight) - missed * 20 + (words.length >= title.length && missed == 0 && Arrays.asList(words).containsAll(Arrays.asList(title)) ? 40 : 0);
    }

    private void find(String text) {
        final int token = ++findToken;
        List<String> words = new ArrayList<>(), plain = new ArrayList<>(Arrays.asList(pieces(text)));
        for (String word : plain) if (!FILLER.contains(word)) words.add(word);
        if (words.isEmpty()) words = plain;
        boolean empty = words.isEmpty();
        ideasNote.setVisibility(empty ? View.VISIBLE : View.GONE);
        ideas.setVisibility(empty ? View.VISIBLE : View.GONE);
        foundNote.setVisibility(empty ? View.GONE : View.VISIBLE);
        foundTiles.setVisibility(View.GONE);
        foundBlock.setVisibility(View.GONE);
        foundBlock.removeAllViews();
        recentBlock.removeAllViews();
        searchPage.scrollTo(0, 0);
        if (empty) {
            for (String name : recentNames()) {
                Spec spec = specs.get(name);
                if (spec != null && spec.shown) recentBlock.addView(foundRow(spec, null), new LinearLayout.LayoutParams(MATCH, WRAP));
            }
            recentBlock.line();
            recentNote.setVisibility(recentBlock.getVisibility());
            return;
        }
        recentNote.setVisibility(View.GONE);
        recentBlock.setVisibility(View.GONE);
        final String[] asked = words.toArray(new String[0]);
        final String mark = TextUtils.join(" ", asked);
        final Map<Spec, Integer> marks = new HashMap<>();
        boolean loose = false;
        for (int round = 0; round < 2 && marks.isEmpty(); round++) {
            loose = round == 1;
            for (int i = 0; i < allSpecs.size(); i++) {
                Spec spec = allSpecs.get(i);
                int score = rate(asked, spec.findTitle, spec.findWords, spec.findMore, round == 0);
                if (score <= 0) continue;
                if (spec.kind == INFO) score = score * 2 / 3;
                Spec owner = spec.shown ? spec : spec.owner;
                if (owner == null || !owner.shown) continue;
                if (owner != spec) score -= 6;
                Integer had = marks.get(owner);
                if (had == null || had < score) marks.put(owner, score);
            }
        }
        final List<Spec> found = new ArrayList<>(marks.keySet());
        Collections.sort(found, (a, b) -> {
            int by = marks.get(b) - marks.get(a);
            return by != 0 ? by : allSpecs.indexOf(a) - allSpecs.indexOf(b);
        });
        int top = found.isEmpty() ? 0 : marks.get(found.get(0)), keep = 0;
        while (keep < found.size() && keep < 30 && marks.get(found.get(keep)) >= Math.min(30, top * 0.42f)) keep++;
        final List<Spec> show = found.subList(0, keep);
        foundTiles.removeAllViews();
        for (Page page : pageList) {
            if (page == null || page.id == P_CLASSIC || foundTiles.getChildCount() >= 2) continue;
            if (rate(asked, pieces(page.title), pieces(PAGE_WORDS[page.id]), new String[0], true) < 60) continue;
            final int id = page.id;
            foundTiles.addView(new Tile(page.title, id < HOME_NOTES.length ? HOME_NOTES[id] : "See them all in one place", page.icon, () -> openPage(id, 1, null)));
        }
        foundTiles.setVisibility(foundTiles.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        if (show.isEmpty() && foundTiles.getChildCount() == 0) {
            foundNote.put("Nothing found for \"" + text.trim() + "\". Try a simpler word, like sound, color or name.");
            return;
        }
        foundNote.put(loose ? "No exact match. These are the closest" : show.size() == 1 ? "1 setting found" : show.size() + " settings found");
        pour(show, 0, token, mark);
    }

    private void pour(final List<Spec> show, final int from, final int token, final String mark) {
        if (token != findToken) return;
        int to = Math.min(show.size(), from + (from == 0 ? 7 : 5));
        for (int i = from; i < to; i++) foundBlock.addView(foundRow(show.get(i), mark), new LinearLayout.LayoutParams(MATCH, WRAP));
        foundBlock.line();
        if (to < show.size()) root.postOnAnimation(() -> pour(show, to, token, mark));
    }

    private Row foundRow(Spec spec, String mark) {
        Row row = foundRows.get(spec);
        if (row == null) {
            row = spec.make();
            link(row, spec);
            foundRows.put(spec, row);
        }
        if (row.getParent() instanceof ViewGroup) ((ViewGroup) row.getParent()).removeView(row);
        row.mark = mark;
        row.setAlpha(1f);
        row.open = 1f;
        row.setVisibility(View.VISIBLE);
        row.sync(false);
        return row;
    }

    private List<String> recentNames() {
        Object raw = prefs.getAll().get(KEY_RECENT);
        List<String> names = new ArrayList<>();
        if (raw instanceof String) for (String name : ((String) raw).split(",")) if (!name.isEmpty() && names.size() < 6) names.add(name);
        return names;
    }

    private void remember(Setting setting) {
        List<String> names = recentNames();
        if (!names.isEmpty() && names.get(0).equals(setting.row.name)) return;
        names.remove(setting.row.name);
        names.add(0, setting.row.name);
        while (names.size() > 6) names.remove(names.size() - 1);
        prefs.edit().putString(KEY_RECENT, TextUtils.join(",", names)).apply();
    }

    private Map<String, Object[]> fairKeys;

    private boolean spoils(Setting setting) {
        if (setting.key.equals(PREF_WEATHER_EFFECT)) return ((ChoiceSetting) setting).value == WEATHER_STORM;
        if (fairKeys == null) {
            fairKeys = new HashMap<>();
            for (Object[] rule : fairRules()) fairKeys.put((String) rule[0], rule);
        }
        Object[] rule = fairKeys.get(setting.key);
        if (rule == null) return false;
        Object now = setting.capture();
        return !sameValue(now, rule[1]) && (rule[2] == null || !sameValue(now, rule[2]));
    }

    private static final String[] HOME_NOTES = {"Color, size, wings, tilt", "Day, night, rain, snow", "Color, gaps, movement", "Lights, shadows, quality", "Score, buttons, shake, flash, frame rate",
            "Classic or normal, gravity, speed", "Speeds up, points, medals", "Lives, jetpack, autopilot", "Volume and vibration", "Pausing, keyboard, controller, mouse",
            "Name, @handle, about you", "Scores, matches, coins, shop", "Play on the official server or your own", "Watch rounds, save videos", "Setups, sharing, starting over", "Updates, bug reports, credits", "", "", "Requests, invites, who sees what"};
    private static final String[] PAGE_WORDS = {"character flappy", "world background weather time", "obstacles tubes", "enhanced lights opengl quality lighting", "display hud interface ui", "physics original 2013 standard",
            "hard harder challenge score medal", "modes hacks twist", "audio music noise haptic volume loud", "keys remote controller gamepad keyboard", "account username", "scores friends shop multiplayer coins",
            "firebase database host", "recording video", "backup export import setups presets", "info credits version update", "", "modified different edited", "private hide block friends security safety"};

    private void buildPages() {
        page(P_BIRD, "Bird", "c_bird", true, "How your bird looks, how big it is and how it leans while it flies.");
        block("Look");
        choice("row_bird_color", "Bird color", "Skins from the shop are worn over this", "yellow blue red random", "Yellow", "Blue", "Red", "Random");
        slider("row_bird_hue", "Tint", "Shifts the color. 0 is the normal color", "hue shade recolor");
        toggle("row_rainbow_bird", "Rainbow bird", "Goes through every color while you fly", "colorful");
        toggle("row_bird_trail", "Trail", "Fading copies follow the bird", "tail shadow");
        toggle("row_ghost_mode", "See-through bird", "Makes the bird partly see-through", "transparent invisible opacity");
        block("Wings");
        toggle("row_wing_animation", "Wings move", "The wings beat after each tap", "flap animation");
        slider("row_wing_speed", "Wing speed", "How quickly the wings beat", "faster flapping").need(row("row_wing_animation"), () -> flag(PREF_WING_ANIMATION_ENABLED));
        toggle("row_flap_timeout", "Keep flapping", "The wings never rest between taps", "always").need(row("row_wing_animation"), () -> flag(PREF_WING_ANIMATION_ENABLED));
        block("Size");
        slider("row_bird_size", "Bird size", "Bigger or smaller. The hitbox grows with it", "giant tiny huge small big scale");
        slider("row_bird_hitbox", "Hitbox", "How much of the bird can be hit. Lower is easier", "collision hit box forgiving");
        choice("row_hitbox_shape", "Hitbox shape", "Square is how the 2013 game did it", "collision", "Bird", "Square");
        block("Position");
        slider("row_bird_position", "Distance across", "How far from the left edge the bird flies", "left right side place x");
        slider("row_start_height", "Starting height", "Where the bird waits for your first tap", "begin y");
        block("Tilt");
        toggle("row_bird_tilt", "Bird tilts", "Nose up on a flap, nose down in a fall", "rotate rotation lean angle");
        Spec tilts = row("row_bird_tilt");
        choice("row_tilt_style", "Tilt style", "Classic snaps up fast, then dives like 2013", "rotation", "Smooth", "Classic").need(tilts, () -> flag(PREF_BIRD_TILT_ENABLED));
        slider("row_max_tilt_up", "Nose-up angle", "How far it points up after a flap", "rotation degrees").need(tilts, () -> flag(PREF_BIRD_TILT_ENABLED));
        slider("row_max_tilt_down", "Dive angle", "How far it points down when falling", "rotation degrees").need(tilts, () -> flag(PREF_BIRD_TILT_ENABLED));
        slider("row_tilt_speed", "Tilt speed", "How quickly it turns", "rotation").need(tilts, () -> flag(PREF_BIRD_TILT_ENABLED));

        page(P_SKY, "Sky", "c_sky", true, "What's behind the game. Only the storm changes how it plays.");
        block("Changing sky");
        toggle("row_scenery", "Changing sky", "Day, night, rain, snow and storms come and go by themselves. Your scores still count", "dynamic scenery weather map automatic");
        toggle("row_scenery_maps", "Switch between my maps", "A different background you own every round", "random backgrounds scenery");
        block("Day and night");
        choice("row_background", "Background", "Used when the changing sky is off", "sky dark light time", "Day", "Night", "Random");
        toggle("row_day_night_cycle", "Day and night cycle", "Slowly fades from day to night and back", "time dark sunset");
        slider("row_day_night_length", "Cycle length", "Time for one full day and night", "duration").need(row("row_day_night_cycle"), () -> flag(PREF_DYNAMIC_DAY_NIGHT_ENABLED));
        slider("row_bg_scroll", "Sky speed", "How fast the background drifts. 0x is still, like 2013", "scroll parallax move clouds");
        slider("row_ground_scroll", "Ground speed", "How fast the ground slides by. Looks only", "scroll floor");
        block("Weather");
        choice("row_weather", "Weather", "Storm bolts slow time, so storm scores have their own leaderboard", "rain snow storm thunder lightning clear", "Clear", "Rain", "Storm", "Snow");
        value("row_lightning_scores", "Lightning strikes", "Scores where a bolt hits the bird", "thunder bolt").need(row("row_weather"), () -> weather.value == WEATHER_STORM);
        slider("row_mega_strike_score", "Mega strike", "The score that calls down the big one", "thunder bolt lightning").need(row("row_weather"), () -> weather.value == WEATHER_STORM);

        page(P_PIPES, "Pipes", "c_pipe", true, "How the pipes look, how far apart they are and whether they move.");
        block("Look");
        Spec colors = new Spec(blocking, SWATCH, "row_pipe_color", "Pipe color", null).words("tube paint skin");
        colors.options = PIPE_COLOR_NAMES;
        colors.colors = PIPE_COLORS;
        toggle("row_random_pipe_colors", "Random colors", "Every pipe picks its own color", "rainbow mixed");
        slider("row_pipe_width", "Pipe width", "Wider pipes take longer to pass", "thick thin size");
        block("Gaps");
        slider("row_pipe_gap", "Gap size", "The opening you fly through. Higher is easier", "hole space opening easy hard");
        slider("row_pipe_spacing", "Space between pipes", "Distance from one pipe to the next", "distance apart close");
        slider("row_pipe_variation", "Height changes", "How far the gaps wander up and down", "variation random");
        choice("row_gap_placement", "Gap heights", "Classic picks heights the way 2013 did", "placement random", "Even", "Classic");
        block("Moving pipes");
        toggle("row_moving_pipes", "Moving pipes", "Pipes drift up and down at high scores", "motion slide");
        slider("row_pipe_move_tier1", "Start moving at", "Score where pipes begin to drift", "").need(row("row_moving_pipes"), () -> flag(PREF_MOVING_PIPES_ENABLED));
        slider("row_pipe_move_tier2", "Move faster at", "Score where they speed up", "").need(row("row_moving_pipes"), () -> flag(PREF_MOVING_PIPES_ENABLED));
        block("Golden pipes");
        toggle("row_golden_pipe", "Golden pipes", "Rare shiny pipes worth bonus points", "gold bonus");
        slider("row_golden_pipe_chance", "Chance", "How often a pipe turns golden", "gold rare").need(row("row_golden_pipe"), () -> flag(PREF_GOLDEN_PIPE_ENABLED));
        slider("row_golden_pipe_bonus", "Bonus", "Extra points for passing one", "gold").need(row("row_golden_pipe"), () -> flag(PREF_GOLDEN_PIPE_ENABLED));

        Check lit = () -> flag(PREF_LIGHTS);
        page(P_GRAPHICS, "Graphics", "c_light", true, "Lighting, shadows, weather and color. Watch the preview while you change things.");
        block("Start");
        toggle("row_enhanced_graphics", "Enhanced graphics", lightsFit(this) ? "Lighting, shadows and better weather. Uses more battery" : "Needs Android 6 or newer and a graphics chip with OpenGL ES 2", "lights shaders ray hd realistic opengl better");
        Spec lights = row("row_enhanced_graphics");
        choice("row_light_quality", "Quality", "Auto picks what your device can handle. XHigh is for fast phones", "performance lag fps smooth ultra", "Auto", "XHigh", "High", "Mid", "Low").need(lights, lit);
        toggle("row_light_menus", "Polished menus", "Shine and shading on buttons, coins, the shop and the leaderboard", "ui").need(lights, lit);
        Spec scenes = choice("row_light_scene", "Show me", "Only changes the preview, not your game", "preview scene", SettingsPreviewView.SCENES);
        scenes.need(lights, lit);
        block("Looks");
        new Spec(blocking, LOOKS, "row_light_looks", "Pick a look", "").words("preset filter style theme " + TextUtils.join(" ", LOOK_NAMES)).need(lights, lit);
        Spec mine = new Spec(blocking, KEYS, "row_light_mine", "My look", "Nothing saved yet");
        mine.words("save custom preset").need(lights, lit);
        mine.keyNames = new String[] {"Use", "Save this look"};
        mine.keyRuns = new Runnable[] {this::useMyLook, this::saveMyLook};
        mine.keyOn = new boolean[] {false, true};
        action("button_reset_graphics", "Reset graphics", "Puts every slider below back to normal", "default").need(lights, lit);
        block("Light");
        slider("row_light_power", "Light strength", "How bright the sun and moon shine", "brightness intensity").need(lights, lit);
        slider("row_light_sun", "Sun brightness", "2x is the super bright sun", "").need(lights, lit);
        slider("row_light_sun_size", "Sun and moon size", null, "big").need(lights, lit);
        slider("row_light_rays", "Light rays", "Beams that shine past the pipes", "god rays volumetric").need(lights, lit);
        slider("row_light_glow", "Glow", "A soft shine around bright things", "bloom").need(lights, lit);
        slider("row_light_shadows", "Shadows", "How dark the shadows are", "shade").need(lights, lit);
        block("Color");
        choice("row_light_color", "Color style", null, "filter grade tone", "Natural", "Vivid", "Movie", "Golden", "Cool", "Old film").need(lights, lit);
        slider("row_light_saturation", "Color strength", "0x is black and white", "saturation gray vivid").need(lights, lit);
        slider("row_light_contrast", "Contrast", "Difference between light and dark", "").need(lights, lit);
        slider("row_light_warmth", "Warmth", "Left is cooler and bluer, right is warmer", "temperature").need(lights, lit);
        slider("row_light_vignette", "Dark corners", "Darkens the edges of the screen", "vignette").need(lights, lit);
        block("World");
        slider("row_light_depth", "3D depth", "How far apart the background layers feel", "parallax").need(lights, lit);
        slider("row_light_haze", "Distance haze", "Fog over things that are far away", "mist").need(lights, lit);
        slider("row_light_reflect", "Reflections", "On the ground and the sides of pipes", "mirror wet shiny").need(lights, lit);
        slider("row_light_dust", "Floating dust", "Sparkles by day, fireflies at night", "particles").need(lights, lit);
        block("Weather");
        slider("row_light_clouds", "Clouds", "Clouds that move across the sky", "cloudy").need(lights, lit);
        slider("row_light_flash", "Lightning brightness", "Turn this down if bright flashes bother you", "photosensitive epilepsy flashing").need(lights, lit);
        slider("row_light_rain", "Rain amount", null, "drops heavy").need(lights, lit);
        toggle("row_light_drops", "Raindrops on the screen", "Drops on the glass and the pipes when it rains", "wet water").need(lights, lit);

        page(P_SCREEN, "Screen", "c_screen", true, "What you see while playing, and the effects when things happen.");
        block("Score");
        toggle("row_show_score", "Score while playing", "Turn off to play without watching the count", "hide number hud points counter");
        Spec count = row("row_show_score");
        slider("row_score_size", "Score size", "How big the number is", "large small number font").need(count, () -> flag(PREF_SHOW_SCORE));
        slider("row_score_height", "Score height", "How far down from the top it sits", "position place move").need(count, () -> flag(PREF_SHOW_SCORE));
        slider("row_score_opacity", "Score strength", "Lower is more see-through", "opacity transparent fade").need(count, () -> flag(PREF_SHOW_SCORE));
        toggle("row_show_best", "Show my best too", "Your high score in small under the number", "high score record").need(count, () -> flag(PREF_SHOW_SCORE));
        block("Before a round");
        toggle("row_show_get_ready", "Get Ready sign", "Shown before each round starts", "text");
        toggle("row_show_tap_guide", "Tap guide", "The tap hint under the bird", "tutorial help hand");
        block("Buttons");
        toggle("row_hide_settings_icon", "Hide settings button", "Tapping the top right corner still opens settings", "gear icon remove");
        toggle("row_home_button", "Home button after a crash", "Takes you back to the main screen from the score screen", "menu game over");
        toggle("row_classic_menu", "Original menu buttons", "The Rate button, and a leaderboard button after a crash", "classic rate");
        toggle("row_show_clock", "Clock while playing", "The time in small in the top corner", "hour time watch");
        block("Effects");
        toggle("row_screen_shake", "Screen shake", "Shakes on crashes and thunder", "shaking vibrate");
        slider("row_screen_shake_strength", "Shake strength", null, "").need(row("row_screen_shake"), () -> flag(PREF_SCREEN_SHAKE_ENABLED));
        toggle("row_motion_blur", "Motion blur", "Blurs fast movement", "smear");
        slider("row_motion_blur_strength", "Blur strength", null, "").need(row("row_motion_blur"), () -> flag(PREF_MOTION_BLUR_ENABLED));
        block("Crash flash");
        toggle("row_crash_flash", "Crash flash", "Lights up the screen when you hit something", "white flashing photosensitive epilepsy");
        Spec flash = row("row_crash_flash");
        choice("row_crash_flash_color", "Flash color", null, "", "White", "Red", "Yellow", "Black").need(flash, () -> flag(PREF_CRASH_FLASH_ENABLED));
        slider("row_crash_flash_strength", "Flash brightness", null, "opacity").need(flash, () -> flag(PREF_CRASH_FLASH_ENABLED));
        slider("row_crash_flash_length", "Flash length", "How long it takes to fade", "duration").need(flash, () -> flag(PREF_CRASH_FLASH_ENABLED));
        choice("row_crash_flash_fade", "Flash fade", "Sharp stays bright, then drops off", "", "Even", "Sharp").need(flash, () -> flag(PREF_CRASH_FLASH_ENABLED));
        block("Menus");
        toggle("row_menu_blur", "Blur behind menus", "A live blur instead of a dark shade behind menus and pop-ups", "background glass");
        slider("row_opacity", "Screen dimming", "How dark it gets behind the score panel", "game over darkness shade");
        block("Smoothness");
        choice("row_frame_rate_limit", "Frame rate limit", "Lower saves battery. Unlimited follows your screen", "fps hz performance lag 120hz battery", "Unlimited", "30", "60", "90", "120");
        toggle("row_show_fps", "FPS counter", "Frames per second in the top left corner", "performance framerate debug");
        toggle("row_show_hitboxes", "Show hitboxes", "Outlines everything that can collide", "collision debug box");
        block("These settings");
        choice("row_text_size", "Text size in settings", null, "font bigger letters read accessibility", "Small", "Normal", "Big");
        toggle("row_calm", "Less motion in settings", "Pages and switches change without sliding around", "animation reduce accessibility");

        page(P_FEEL, "Game feel", "c_feel", true, "How the bird flies and how fast the game runs.");
        block("Quick pick");
        action("button_classic_feel", "Classic feel", CLASSIC_SUMMARY, "2013 original old real physics authentic").icon("c_classic");
        action("button_original_style", "Just the 2013 game", "Classic feel, and hides everything that was added: coins, the shop, online, unlock animations, new sounds, scenery and lighting. You keep all you own",
                "original style authentic old real pure vanilla hide new stuff no extras").icon("c_pipe");
        action("button_standard_feel", "Standard feel", "This game's own smoother physics", "normal default modern physics").icon("c_feel");
        action("button_classic_list", "See what Classic changes", "Every Classic value next to yours", "compare list 2013");
        block("Flight");
        slider("row_gravity", "Gravity", "How hard the bird is pulled down", "fall heavy light moon");
        slider("row_jump", "Flap strength", "How far one tap lifts the bird", "jump power boost");
        slider("row_hang_delay", "Hang time", "Pause before the bird tips into a dive", "delay float");
        block("Falling");
        slider("row_max_fall_speed", "Fastest fall", "Limits how fast the bird can drop", "max speed terminal cap");
        slider("row_crash_gravity", "Crash fall", "How hard the bird drops after a crash", "death");
        toggle("row_ceiling", "Ceiling", "Keeps the bird from flying far above the screen", "top roof limit");
        toggle("row_flap_limit", "No flapping off screen", "Taps do nothing while the bird is above the top", "ceiling top");
        block("Speed");
        slider("row_game_speed", "Game speed", "How fast everything moves", "fast slow motion pipes quick");
        slider("row_pipe_speed_variation", "Speed surprise", "A random speed change every round", "variation");
        block("Timing");
        toggle("row_original_motion", "Original motion", "Moves 60 times a second like 2013, but looks smooth on any screen", "classic steps");
        toggle("row_fixed_step", "Fixed steps", "For experts. Moves the game in equal steps. Smoothest left off", "physics timing advanced");
        choice("row_fixed_step_rate", "Steps per second", "Classic feel uses 60", "hz", "30 Hz", "60 Hz", "120 Hz").need(row("row_fixed_step"), () -> flag(PREF_FIXED_STEP_ENABLED));
        choice("row_fixed_step_timing", "Step timing", "Smooth fills in the motion between steps. Original is the v1.5.1 timing", "", "Smooth", "Original").need(row("row_fixed_step"), () -> flag(PREF_FIXED_STEP_ENABLED));
        toggle("row_pixel_steps", "Whole-pixel movement", "The bird moves a whole number of game pixels per step", "").need(row("row_fixed_step"), () -> flag(PREF_FIXED_STEP_ENABLED));

        page(P_POINTS, "Difficulty", "c_medal", true, "Make it harder as you go, and choose what points and medals take.");
        block("Gets harder");
        slider("row_speed_ramp", "Speeds up", "Faster for every 10 points you score", "ramp difficulty hard");
        slider("row_ramp_top_speed", "Top speed", "Where the speeding up stops", "limit").need(row("row_speed_ramp"), () -> number(PREF_SPEED_RAMP) > 0f);
        slider("row_gap_shrink", "Gaps shrink", "Tighter for every 10 points you score", "ramp difficulty hard");
        slider("row_ramp_min_gap", "Smallest gap", "Where the shrinking stops", "limit").need(row("row_gap_shrink"), () -> number(PREF_GAP_SHRINK) > 0f);
        block("Points");
        slider("row_score_multiplier", "Points per pipe", "How much each pipe is worth", "multiplier double");
        choice("row_score_point", "When you score", "Which part of the pipe gives you the point", "", "Start", "Middle", "End", "Classic");
        block("Medals");
        slider("row_medal_bronze", "Bronze", "Score needed for a bronze medal", "").icon("medal3");
        slider("row_medal_silver", "Silver", "Score needed for a silver medal", "").icon("medal2");
        slider("row_medal_gold", "Gold", "Score needed for a gold medal", "").icon("medal1");
        slider("row_medal_platinum", "Platinum", "Score needed for a platinum medal", "");

        page(P_FUN, "Cheats", "c_fun", true, "Twists for fun rounds. Turning one on keeps scores off the main leaderboard.");
        block("Cheats");
        toggle("row_no_clip", "Invincible mode", "Nothing can stop the bird", "god noclip immortal cannot die hack");
        toggle("row_god_fall", "Fall out to end the run", "Leaving the screen for too long ends the round", "").need(row("row_no_clip"), () -> flag(PREF_NO_CLIP_ENABLED));
        slider("row_god_fall_seconds", "Time off screen", "How long the bird can stay off screen", "").need(row("row_god_fall"), () -> flag(PREF_NO_CLIP_ENABLED) && flag(PREF_GOD_FALL_ENABLED));
        slider("row_extra_lives", "Extra lives", "Hits you can survive in each round", "hearts health");
        toggle("row_autopilot", "Autopilot", "The bird flies itself after you tap to start", "bot auto play cheat");
        block("Twists");
        toggle("row_jetpack_mode", "Jetpack", "Hold the screen to rise instead of tapping", "fly hold");
        toggle("row_drunk_mode", "Wobble mode", "The bird sways from side to side", "dizzy drunk");
        slider("row_drunk_mode_strength", "Sway strength", null, "dizzy wobble").need(row("row_drunk_mode"), () -> flag(PREF_DRUNK_MODE_ENABLED));
        toggle("row_upside_down", "Upside down", "Flips the whole world over", "flip inverted");
        toggle("row_reverse_pipes", "Reverse pipes", "Pipes come from the left instead", "backwards mirror");
        block("Mix it up");
        action("button_randomize_all", "Surprise me", "Shuffles looks, physics and twists. You can undo it", "random randomize shuffle");

        page(P_SOUND, "Sound", "c_sound", false, "How loud things are, and when your phone buzzes.");
        block("Volume");
        toggle("row_sound", "Sound", "Everything you hear in the game", "mute audio silent noise quiet effects");
        Spec sounds = row("row_sound");
        Check loud = () -> flag(PREF_SOUND_ENABLED);
        slider("row_sound_volume", "Main volume", "How loud the game is", "loud quiet louder audio").need(sounds, loud);
        slider("row_flap_volume", "Flaps", "The swoosh when you tap", "wing volume loud quiet").need(sounds, loud);
        slider("row_point_volume", "Points", "The ding for each pipe", "score volume loud quiet").need(sounds, loud);
        slider("row_crash_volume", "Crashes", "The hit and the fall", "die hit volume loud quiet").need(sounds, loud);
        slider("row_weather_volume", "Weather", "Rain and storms", "thunder volume loud quiet").need(sounds, loud);
        toggle("row_extra_sounds", "Menu and extra sounds", "Buttons, coins, matches, medals and what your bird wears", "shop click").need(sounds, loud);
        slider("row_extra_volume", "Extra sounds volume", "How loud those are", "menu shop loud quiet").need(row("row_extra_sounds"), () -> flag(PREF_SOUND_ENABLED) && flag(PREF_EXTRA_SOUNDS));
        block("Vibration");
        toggle("row_haptic_feedback", "Vibration", "Feel flaps, points, crashes and buttons", "haptic buzz rumble");
        Spec buzz = row("row_haptic_feedback");
        Check felt = () -> flag(PREF_HAPTIC_FEEDBACK_ENABLED);
        choice("row_haptic_strength", "Strength", null, "vibration haptic power", "Light", "Normal", "Strong").need(buzz, felt);
        toggle("row_haptic_flap", "On flaps", "A short click every flap", "vibration haptic").need(buzz, felt);
        toggle("row_haptic_score", "On points", "A soft tick for each pipe", "vibration haptic").need(buzz, felt);
        toggle("row_haptic_crash", "On crashes", "A thud when you hit something", "vibration haptic").need(buzz, felt);
        toggle("row_haptic_best", "On new bests and medals", "A happy buzz", "vibration haptic").need(buzz, felt);
        toggle("row_haptic_menus", "On buttons and menus", "Clicks for buttons, switches and sliders", "vibration haptic").need(buzz, felt);

        page(P_CONTROLS, "Controls", "c_tap", false, "Pausing, keyboards, controllers, TV remotes and the mouse.");
        block("Pausing");
        toggle("row_pause_button", "Pause button", "Shows a pause button while you play", "stop");
        Spec stop = row("row_pause_button");
        choice("row_pause_side", "Pause button side", "Which corner it sits in", "left right handed", "Left", "Right").need(stop, () -> flag(PREF_PAUSE_BUTTON_ENABLED));
        slider("row_pause_size", "Pause button size", null, "big small").need(stop, () -> flag(PREF_PAUSE_BUTTON_ENABLED));
        toggle("row_auto_pause", "Pause when you leave", "Freezes the round if you switch apps or get a call", "background");
        choice("row_resume_count", "Countdown after pausing", "Gives you time to get ready before the bird moves", "resume wait 3 2 1 seconds unpause", "Off", "1 s", "2 s", "3 s");
        block("Keyboard and remote");
        toggle("row_keyboard", "Keyboard controls", "Play with a keyboard, controller or TV remote", "keys gamepad");
        Check typed = () -> flag(PREF_KEYBOARD_ENABLED);
        Spec board = row("row_keyboard");
        value("row_key_flap", "Flap", "Also presses Play on the menus", "key jump button bind").need(board, typed);
        value("row_key_flap_alt", "Flap, second key", null, "key jump button bind").need(board, typed);
        value("row_key_pause", "Pause and resume", "Esc also pauses during a round", "key button bind").need(board, typed);
        value("row_key_play", "Play and restart", null, "key button bind").need(board, typed);
        value("row_key_settings", "Open settings", "From the home and score screens", "key button bind").need(board, typed);
        block("Mouse");
        toggle("row_right_click_pause", "Right click pauses", "The right mouse button pauses and resumes", "");
        toggle("row_hide_cursor", "Hide the pointer", "Hidden during a round until you move the mouse", "cursor");

        page(P_PROFILE, "Profile", "c_person", false, "Who you are online, and what other players can see.");
        block("You");
        action("button_board_name", "Name", "Not set", "username nickname rename change my").icon("c_person");
        action("button_board_handle", "Handle", "Not set", "username @ friends id at").icon("c_at");
        action("button_board_bio", "About you", "Not set", "bio message status description").icon("c_note");
        block("Leave");
        action("about_board_leave", "Delete my online profile", "Your name, score, coins and items are deleted. Your local high score stays", "remove account erase entry").tone(Flap.BAD);

        page(P_PRIVACY, "Privacy", "c_lock", false, "You decide who can reach you and what other players can see.");
        block("Friends");
        toggle("row_profile_requests", "Friend requests", "Off means nobody can send you one. You can still add people yourself", "block add stop disable invites");
        toggle("row_profile_invites", "Match invites", "Off means your friends can't invite you to a match", "block stop disable multiplayer");
        toggle("row_profile_online", "Show friends when I'm online", "Off hides when you're here and when you last were", "status last seen offline invisible");
        toggle("row_profile_score", "Show friends my best score", "The number next to your name in their list", "hide");
        toggle("row_profile_look", "Show friends what I wear", "Your skin and hat in their list", "hide outfit cosmetics");
        action("privacy_declined", "Let declined players ask again", "Players you said no to can't ask twice until you tap this", "unblock forgive requests");
        action("privacy_friends", "Remove all friends", "Empties your friends list, and takes you off theirs", "delete clear unfriend").tone(Flap.BAD);
        block("Your profile");
        toggle("row_profile_handle", "Show my @handle", "Off hides it on the leaderboard and your profile. Friends still see it", "hide username");
        toggle("row_profile_stats", "Show my statistics", "Rounds, flaps, play time and your bests in every mode", "hide stats numbers");
        toggle("row_profile_about", "Show my About you text", "Off keeps the text, but only you see it", "hide bio message");
        toggle("row_profile_seen", "Show when I play", "Players see when you last played and when you started", "last seen online hide private");
        toggle("row_profile_device", "Show my device", "Players see which phone, tablet or TV you play on", "model hide private");
        toggle("row_profile_android", "Show my Android version", "Players see which Android version you use", "hide private");
        block("What you see");
        toggle("row_tell_requests", "Tell me about friend requests", "A note on the main screen. The red dot shows either way", "notification alert");
        toggle("row_tell_invites", "Tell me about match invites", "A note on the main screen. The blue dot shows either way", "notification alert");
        toggle("row_see_about", "Show other players' About text", "Off hides what others wrote about themselves", "bio hide message");

        page(P_ONLINE, "Online", "c_online", false, "The leaderboard, online matches, Flight Coins and the shop.");
        block("Posting scores");
        toggle("row_board_auto_post", "Post scores automatically", "Fair rounds go to the leaderboard when you're connected", "upload submit automatic leaderboard");
        action("button_board_rules", "Do my scores count?", "Checking your settings...", "fair rules why not posted verified");
        toggle("row_board_show_status", "Say if a round was posted", "A short note on the score screen", "status");
        block("Matches");
        toggle("row_show_versus", "Online matches", "The ONLINE button on the home screen, for matches and friends", "multiplayer versus friends");
        Spec online = row("row_show_versus");
        Check meets = () -> flag(PREF_SHOW_VERSUS);
        toggle("row_rival_names", "Names over other birds", "Off is less busy", "opponent tags").need(online, meets);
        slider("row_rival_fade", "Other birds", "Lower makes them more see-through", "opponent opacity ghost transparent visible").need(online, meets);
        toggle("row_rival_chat", "Quick messages", "GG, NICE! and the others over birds", "chat emote mute").need(online, meets);
        block("Coins and shop");
        toggle("row_show_coins", "Flight Coins and shop", "Off hides coins, the shop and what you're wearing. You keep it all", "money items cosmetics store");
        Spec coins = row("row_show_coins");
        toggle("row_show_unlocks", "Unlock animations", "The show when you get a rare hat or a new item. Off, new items just appear in the shop", "reveal gift box comet rocket hat popup hide unlocked").need(coins, () -> flag(PREF_SHOW_COINS));
        toggle("row_daily_challenges", "Daily challenges", "Four new ones every 8 hours that pay Flight Coins", "tasks goals");
        toggle("row_custom_skins", "Custom skins", "Shows the skins other players made", "painted");
        block("Leaderboard screen");
        toggle("row_board_styles", "Show player styles", "Colors, badges and effects on other players' rows", "cosmetics");
        toggle("row_board_open_on_best", "Open it after a new best", "Shows where you placed", "automatic high score");
        choice("row_board_tab", "Opens on", null, "leaderboard weekly", "Weekly", "All time");
        choice("row_board_size", "Players shown", null, "leaderboard top list amount", "10", "25", "50", "100");

        page(P_SERVER, "Server", "c_server", false, "Online play needs a server. The official one just works. You can also run your own, only for you and your friends.");
        buildServerPage();

        page(P_REPLAYS, "Replays", "c_film", false, "Watch your rounds again and save them as videos.");
        block("Watch");
        Spec hero = action("button_replays", "Watch replays", "Every round is recorded. Watch it again or save it as a video", "recording film last round");
        hero.pictured = true;
        block("Recording");
        toggle("row_replay_enabled", "Record rounds", "Saves your rounds so you can watch them later", "replay");
        choice("row_replay_mode", "Which rounds to keep", "Best keeps your top round until you beat it", "replays", "Latest", "Best only").need(row("row_replay_enabled"), () -> flag(PREF_REPLAY_ENABLED));
        choice("row_replay_keep", "How many", null, "replays rounds kept amount storage", "1", "3", "5", "10").need(row("row_replay_mode"), () -> flag(PREF_REPLAY_ENABLED) && option(PREF_REPLAY_MODE) == REPLAY_MODE_RECENT);
        block("Videos");
        choice("row_replay_resolution", "Video size", "Full is the size of your screen", "resolution", "Full", "1080p", "720p");
        choice("row_replay_fps", "Video frame rate", null, "fps", "30 fps", "60 fps");
        choice("row_replay_quality", "Video quality", "Higher makes bigger files", "bitrate", "High", "Very high", "Best");
        toggle("row_replay_sound", "Sound in videos", "Mixes the game's sounds into saved videos", "audio");
        toggle("row_replay_credit", "Credit on videos", "A small tag with the game's name and version in the corner", "watermark logo");

        page(P_SAVE, "Save and reset", "c_disk", false, "Keep setups you like, send them to friends, or start over.");
        block("Saved setups");
        for (int slot = 1; slot <= PROFILE_COUNT; slot++) {
            final int which = slot;
            Spec spec = new Spec(blocking, KEYS, "slot_" + slot, "Setup " + slot, "Empty").words("slot preset profile save load backup");
            spec.keyNames = new String[] {"Load", "Save", "Clear"};
            spec.keyRuns = new Runnable[] {() -> onLoadSlot(which), () -> onSaveSlot(which), () -> onClearSlot(which)};
            spec.keyOn = new boolean[] {false, true, false};
        }
        block("Reset");
        action("button_reset_all", "Reset all settings", "Your scores, items and saved setups are kept", "default restore factory start over undo").icon("c_reset");
        choice("row_reset_to", "Reset goes back to", "First picks", "default", "First picks", "Standard", "My setup");
        action("button_keep_reset", "Use my settings now as My setup", "Reset will bring back exactly how the game is right now", "default");
        toggle("row_reset_keep_graphics", "Keep graphics when resetting", "Leaves enhanced graphics, looks and menu blur alone", "");
        toggle("row_reset_keep_controls", "Keep sound and controls when resetting", "Leaves volume, vibration and keys alone", "");
        block("Share and back up");
        action("button_share_settings", "Send my setup", "Sends your settings to a friend as text", "share export copy");
        action("button_paste_settings", "Paste a setup", "Uses a setup someone sent you", "import");
        action("button_export_settings", "Save to a file", "Every setting as a .json file", "export backup");
        action("button_import_settings", "Load from a file", "Can be undone", "import restore backup");
        action("button_edit_text", "Edit as text", "For experts. Every setting at once, past the slider limits", "advanced code");
        block("Delete");
        action("button_reset_high_score", "Reset high score", "Current high score: 0", "erase best record").tone(Flap.BAD);
        action("button_reset_profiles", "Delete saved setups", "Clears all three", "erase slots").tone(Flap.BAD);

        buildAboutPage();

        page(P_CLASSIC, "Classic values", "c_classic", true, "What Classic feel sets, next to your own values. Change any of them here too.");
        page(P_CHANGED, "What you changed", "c_tools", false, "Only the settings that are different from how the game came. Tap a curved arrow to put one back.");
        block(null);
        action("button_reset_all_quick", "Put everything back", "Goes back to your first picks", "reset all default");
    }

    private void buildAboutPage() {
        page(P_ABOUT, "Help", "c_help", false, null);
        block(null);
        info("about_header", APP_NAME, "Made by " + MADE_BY).icon("c_bird");
        action("about_update", "Check for updates", "You have version " + appVersion(this), "new version download latest");
        block("Something wrong?");
        action("about_report", "Report a bug", "Opens the issues page. Attach your activity log if you can", "help problem crash broken contact support");
        action("button_activity_log", "Activity log", "Every round, change and error, ready to send with a bug report", "history debug");
        toggle("row_activity_log_enabled", "Keep an activity log", "Best left on. Without it bugs are hard to find", "history record");
        action("about_copy", "Copy app info", "Version, device and setup, to paste in a bug report", "clipboard");
        block("This app");
        info("about_build", "Build", "");
        info("about_installed", "Installed and updated", "");
        info("about_device", "Your device", "");
        info("about_install_id", "Install ID", "");
        info("about_high_score", "High score", "");
        info("about_setup", "Your setup", "");
        info("about_board_status", "Leaderboard", "");
        info("about_board_entry", "Your entry", "");
        action("about_github", "GitHub page", "Source code, updates and the license", "website project");
        block("Thank you");
        info("about_respect", "Flappy Bird", "Flappy Bird was created by Dong Nguyen and released by .GEARS Studios in 2013. All credit for the original idea, "
                + "design, characters, artwork and sounds belongs to its creator. Flappy Bird is a trademark of its owner, used here only to "
                + "describe the game this app recreates.\n\n"
                + "This recreation was made out of deep respect and admiration for the original game. It is a free, non-commercial fan project "
                + "and is not affiliated with, endorsed by or connected to the original creator or the owner of the Flappy Bird name.\n\n"
                + "If the creator or the owner of the name or assets has any concern, the project will be taken down, "
                + "or may possibly be handed over in full if they ask.").words("credits original legal");
        info("about_sounds", "Weather sounds", "Rain by alex36917 (freesound.org/s/524605) and thunderstorm by digifishmusic (freesound.org/s/41739). "
                + "Both are shared under a Creative Commons Attribution license and were edited for this game.").words("credits rain thunder");
    }

    private void bindRows() {
        row("button_reset_all").go(this::confirmReset);
        row("button_reset_all_quick").go(this::confirmReset);
        row("button_keep_reset").go(this::keepReset);
        row("button_randomize_all").go(() -> applyBulkChange(() -> {
            for (Setting setting : settings) if (setting.randomizable) setting.randomize();
        }, "Everything shuffled"));
        row("button_reset_high_score").go(() -> confirm("Reset high score?", "Your best score of " + storedHighScore() + " will be erased.", "Reset", () -> {
            ActivityLog.add(this, "SCORE", "High score reset from " + storedHighScore() + " (best earned by playing was " + earnedHighScore(prefs) + ")");
            prefs.edit().remove(KEY_HIGH_SCORE).apply();
            recordEarnedScore(prefs, 0, "");
            refreshHighScore();
            announce("High score reset", null, null);
        }));
        row("button_classic_feel").go(() -> applyBulkChange(this::applyClassicFeel, "Classic feel is on"));
        row("button_original_style").go(() -> applyBulkChange(this::applyOriginal, "It's just the 2013 game now"));
        row("button_standard_feel").go(() -> applyBulkChange(this::applyStandardFeel, "Standard feel is on"));
        row("button_classic_list").go(() -> openPage(P_CLASSIC, 1, null));
        row("button_reset_graphics").go(() -> applyBulkChange(() -> applyLook(lookValues(0)), "Graphics reset"));
        row("button_export_settings").go(this::startExport);
        row("button_import_settings").go(this::startImport);
        row("button_share_settings").go(this::shareSettings);
        row("button_paste_settings").go(this::pasteSettings);
        row("button_edit_text").go(this::openTextEditor);
        row("button_activity_log").go(this::showActivityLog);
        row("button_reset_profiles").go(() -> confirm("Delete saved setups?", "This clears all three and can't be undone.", "Delete", () -> {
            for (int slot = 1; slot <= PROFILE_COUNT; slot++) profile(slot).edit().clear().apply();
            refreshSlots();
            ActivityLog.add(this, "FILE", "All saved setups deleted");
            announce("All saved setups deleted", null, null);
        }));
        row("button_replays").go(this::openReplays);
        row("button_board_rules").go(this::showScoreRules);
        row("button_board_bio").go(this::showBioDialog);
        row("button_board_handle").go(this::showHandleDialog);
        row("privacy_declined").go(() -> Leaderboard.forgetDeclined(this, this::runOnUiThread, (count, error) -> announce(error != null ? error : count == 0 ? "Nobody is waiting on that" : count == 1 ? "1 player can ask again" : count + " players can ask again", null, null)));
        row("privacy_friends").go(() -> confirm("Remove all friends?", "Your list will be empty. To be friends again, someone has to send a new request.", "Remove", () -> Leaderboard.dropFriends(this, this::runOnUiThread, (count, error) -> announce(error != null ? error : count == 0 ? "You have no friends to remove" : "Your friends list is empty now", null, null))));
        row("button_board_name").go(this::showNameDialog);
        row("about_board_leave").go(() -> confirm("Delete your online profile?", "Your name, handle, score, Flight Coins and items are deleted from the server. This can't be undone. Your local high score is kept.", "Delete", this::leaveLeaderboard));
        row("about_update").go(this::checkUpdates);
        row("about_copy").go(this::copyAppInfo);
        row("about_github").go(() -> openLink(PROJECT_URL));
        row("about_report").go(() -> {
            openLink(PROJECT_URL + "/issues");
            announce("Tip: attach your activity log to the report", "Open log", view -> showActivityLog());
        });
        bindServer();
        refreshHighScore();
        for (Object[] entry : CLASSIC_VALUES) {
            Setting source = settingsByKey.get(entry[1]);
            if (source == null) continue;
            Page page = pageList[P_CLASSIC];
            Block into = null;
            for (Block block : page.blocks) if (entry[0].equals(block.title)) into = block;
            if (into == null) {
                into = new Block(page, (String) entry[0]);
                page.blocks.add(into);
            }
            into.specs.add(source.row);
            classicValues.put(source.key, entry[2]);
        }
    }

    private final Map<String, Object> classicValues = new HashMap<>();

    private void refreshClassicTab() {
        PageView view = pageList[P_CLASSIC].view;
        if (view == null) return;
        for (Block block : pageList[P_CLASSIC].blocks) for (Spec spec : block.specs) {
            Setting setting = spec.setting;
            Object value = classicValues.get(setting.key), now = setting.capture();
            setting.restore(value);
            String classic = setting.describe();
            boolean same = setting.capture().equals(now);
            setting.restore(now);
            for (Row row : spec.rows) {
                if (!inside(row, view) && row.getParent() != block.view) continue;
                String text = same ? "Classic: " + classic + ". Yours matches" : "Classic: " + classic;
                if (text.equals(row.extra)) continue;
                row.extra = text;
                row.extraGood = same;
                row.stale();
            }
        }
    }

    private void refreshClassicSummary() {
        Map<String, Object> current = snapshot();
        applyClassicFeel();
        boolean active = current.equals(snapshot());
        restore(current);
        boolean standard = !active;
        if (standard) for (Object[] entry : CLASSIC_VALUES) {
            Setting setting = settingsByKey.get(entry[1]);
            if (setting != null && !setting.capture().equals(setting.defaultObject())) standard = false;
        }
        row("button_classic_feel").say(active ? "In use. " + CLASSIC_SUMMARY : CLASSIC_SUMMARY);
        row("button_standard_feel").say(standard ? "In use. This game's own smoother physics" : "This game's own smoother physics");
    }

    private void refreshDependencies(boolean animate, boolean force) {
        Set<BlockView> touched = new HashSet<>();
        boolean chipsChanged = false;
        for (Spec spec : allSpecs) {
            if (spec.need == null) continue;
            boolean show = spec.need.ok() && (spec.owner == null || spec.owner.need == null || spec.owner.need.ok());
            if (show == spec.shown && !force) continue;
            spec.shown = show;
            for (Row row : spec.rows) {
                if (!(row.getParent() instanceof BlockView) || row.getParent() == foundBlock || row.getParent() == recentBlock) continue;
                row.reveal(show, animate);
                touched.add((BlockView) row.getParent());
            }
        }
        for (final BlockView block : touched) {
            boolean before = block.getVisibility() == View.VISIBLE;
            block.line();
            if (animate) block.postDelayed(block::line, 240L);
            chipsChanged |= before != (block.getVisibility() == View.VISIBLE);
        }
        if (chipsChanged && !searching && currentPage >= 0 && pageList[currentPage].view == showing) {
            fillChips(pageList[currentPage]);
            if (animate) root.postDelayed(() -> {
                if (!searching && currentPage >= 0 && pageList[currentPage].view == showing) fillChips(pageList[currentPage]);
            }, 260L);
        }
        refreshLooks(animate);
        row("row_background").usable(!dayNight.value, "Off while the day and night cycle is on");
        row("row_pipe_color").usable(!randomPipeColors.value, "Off while Random colors is on");
        refreshClassicSummary();
        refreshClassicTab();
        refreshReset();
    }

    private void refreshReset() {
        String text = resetSummary();
        row("row_reset_to").say(resetTo.value == RESET_MINE && resetTarget() != RESET_MINE ? "Nothing kept yet, so your first picks are used" : text);
        row("button_reset_all_quick").say("Goes back to: " + text.substring(0, 1).toLowerCase(Locale.US) + text.substring(1));
    }

    private void refreshLooks(boolean animate) {
        if (lookSettings.isEmpty()) return;
        Map<String, Object> now = currentLook();
        int match = -1;
        for (int i = 0; i < LOOK_NAMES.length && match < 0; i++) if (now.equals(lookValues(i))) match = i;
        Map<String, Object> mine = savedLook();
        boolean own = mine != null && now.equals(mine);
        Spec looks = row("row_light_looks"), kept = row("row_light_mine");
        if (match != shownLook) {
            shownLook = match;
            looks.sync(animate);
        }
        looks.say(match >= 0 ? "Each one sets all the sliders below" : own ? "You're using your own look" : "This is your own mix. Save it below to keep it");
        kept.say(mine == null ? "Save your own mix to use it again" : own ? "In use" : "Saved. Tap Use to bring it back");
        kept.keyOn[0] = mine != null && !own;
        kept.sync(false);
    }

    private void pickScene(int scene) {
        sceneNow = scene;
        previewView.showScene(scene);
        if (sceneSetting != null) {
            sceneSetting.value = scene;
            sceneSetting.row.sync(true);
        }
    }

    private ChoiceSetting sceneSetting;

    private void refreshSlots() {
        for (int i = 1; i <= PROFILE_COUNT; i++) {
            Map<String, ?> stored = profile(i).getAll();
            boolean filled = !stored.isEmpty();
            String status = "Empty";
            if (filled) {
                Object savedAt = stored.get(PROFILE_SAVED_AT);
                status = savedAt instanceof Long ? "Saved " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(new Date((Long) savedAt)) : "Saved";
            }
            Spec spec = row("slot_" + i);
            spec.keyOn[0] = spec.keyOn[2] = filled;
            spec.say(status);
            spec.sync(true);
        }
    }

    private void refreshHighScore() {
        row("button_reset_high_score").say(highScoreStatus());
    }

    private void refreshBoardName() {
        if (specs.isEmpty()) return;
        String name = Leaderboard.name(prefs), handle = Leaderboard.handle(prefs), bio = Leaderboard.bio(prefs);
        row("button_board_name").say(name.isEmpty() ? "Not set. Tap to pick one" : Leaderboard.nameRefused(prefs) ? name + ". Not allowed, choose another" : Leaderboard.nameTaken(prefs) ? name + ". Taken, choose another" : name);
        row("button_board_handle").say(name.isEmpty() ? "Choose a name first" : handle.isEmpty() ? "Not set. Tap to pick one" : "@" + handle + ". Yours for good. Tap to copy it");
        row("button_board_bio").say(name.isEmpty() ? "Choose a name first" : bio.isEmpty() ? "Other players see this on your profile" : bio);
        row("button_board_rules").say(leaderboardStatus());
    }

    private void refreshAbout() {
        String version = appVersion(this);
        row("about_header").say("Made by " + MADE_BY + "\nVersion " + version);
        String build;
        try {
            build = buildType();
        } catch (RuntimeException e) {
            build = "Unknown";
        }
        row("about_build").say(build);
        row("about_installed").say(installDates());
        row("about_device").say(Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        row("about_install_id").say(installId() + ". Also shown in exported activity logs");
        row("about_high_score").say(highScoreStatus().replace("Current high score: ", "").replace("\n", ". "));
        int changed = changedSettings();
        row("about_setup").say(changed == 0 ? "All " + settings.size() + " settings are how they came" : changed + " of " + settings.size() + " settings changed");
        row("about_board_status").say(leaderboardStatus());
        row("about_board_entry").say(leaderboardEntry());
    }

    private String appInfoText() {
        refreshAbout();
        StringBuilder out = new StringBuilder("Flappy Bird Recreation by ").append(MADE_BY).append('\n');
        out.append("Version: ").append(appVersion(this)).append('\n');
        out.append("Build: ").append(row("about_build").note).append('\n');
        out.append(row("about_installed").note).append('\n');
        out.append("Device: ").append(row("about_device").note).append('\n');
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        out.append("Screen: ").append(metrics.widthPixels).append(" x ").append(metrics.heightPixels).append(" px, ")
                .append(metrics.densityDpi).append(" dpi\n");
        out.append("Install ID: ").append(installId()).append('\n');
        out.append("High score: ").append(row("about_high_score").note).append('\n');
        out.append("Setup: ").append(row("about_setup").note).append('\n');
        out.append("Server: ").append(Leaderboard.ownServer() ? "own" : "official").append('\n');
        out.append("Activity log: ").append(activityLog == null || activityLog.value ? "on" : "off").append('\n');
        return out.toString();
    }

    private void checkUpdates() {
        if (updateChecking) return;
        updateChecking = true;
        final Spec spec = row("about_update");
        spec.say("Checking...");
        Leaderboard.checkUpdate(this, root::post, (name, error) -> {
            updateChecking = false;
            if (isFinishing() || isDestroyed()) return;
            spec.say(error != null ? "Couldn't check. Are you online?" : name.isEmpty() ? "You have the newest version" : "Version " + name + " is out. Tap to get it");
            if (error == null && !name.isEmpty()) {
                confirm("Version " + name + " is out", "You have " + appVersion(this) + ". Get the new one from the releases page. Your scores, coins and settings stay.", "Get it", () -> openLink(Leaderboard.RELEASES_URL));
            }
        });
    }

    private void confirm(String title, String message, String positive, Runnable onConfirmed) {
        boolean danger = positive.equals("Delete") || positive.equals("Clear") || positive.equals("Replace");
        new Popup(root, title).text(message).key("Cancel", Flap.PLAIN, null).key(positive, danger ? Flap.BAD : Flap.MAIN, onConfirmed).show();
    }

    private void leaveLeaderboard() {
        announce("Removing your profile...", null, null);
        Leaderboard.leave(this, this::runOnUiThread, (done, error) -> {
            announce(error == null ? "Your online profile was removed" : "Could not remove it: " + error, null, null);
            refreshBoardName();
            refreshAbout();
        });
    }

    private void showReplayHero(int token, GameView.Film latest, int count, Bitmap still, boolean recording) {
        if (token != replayHeroToken || isDestroyed()) return;
        String text;
        if (latest != null) text = "Last round: score " + latest.score + ", " + replayWhen(latest.savedAt) + (count > 1 ? ". " + count + " saved" : "");
        else if (recording) text = "Every round is recorded. Play one, then watch it here or save it as a video";
        else text = "Recording is off. Turn on Record rounds below to save your rounds";
        Spec spec = row("button_replays");
        spec.picture = still;
        spec.say(text);
        spec.sync(true);
    }

    private interface Submit {
        void send(String text, Leaderboard.Callback<String> done);
    }

    private void askText(String title, String message, String current, int type, int most, String hint, final Submit submit) {
        final EditText field = Flap.field(this, current, type, hint);
        field.setFilters(new InputFilter[] {new InputFilter.LengthFilter(most)});
        field.setSelection(field.getText().length());
        final Popup popup = new Popup(root, title).text(message).body(field);
        final Runnable send = () -> {
            popup.busy(true);
            popup.say("Checking...", false);
            submit.send(field.getText().toString(), (done, error) -> {
                if (isFinishing() || isDestroyed()) return;
                popup.busy(false);
                if (error != null) {
                    feel().play(Feel.REJECT);
                    popup.say(error, true);
                    return;
                }
                feel().play(Feel.CONFIRM);
                popup.close();
                refreshBoardName();
                if (done != null && !done.isEmpty()) announce(done, null, null);
            });
        };
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            send.run();
            return true;
        });
        popup.key("Cancel", Flap.PLAIN, null).key("Save", Flap.MAIN, false, send).show();
    }

    private void showNameDialog() {
        askText("Your name", "This is what people see. Letters, numbers, spaces and _. You can change it twice a week.", Leaderboard.name(prefs), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_PERSON_NAME,
                Leaderboard.NAME_MAX, "Your name", (text, done) -> {
                    String name = Leaderboard.cleanName(text);
                    if (name.isEmpty()) done.done(null, "Use at least one letter or number");
                    else Leaderboard.setName(this, name, this::runOnUiThread, (status, error) -> done.done(Leaderboard.OFFLINE.equals(status) ? "Name saved. It will be checked when you're online" : "You're " + name + " now", error));
                });
    }

    private void showHandleDialog() {
        if (Leaderboard.name(prefs).isEmpty()) {
            announce("Choose a name first", null, null);
            return;
        }
        String current = Leaderboard.handle(prefs);
        if (!current.isEmpty()) {
            copyText("@" + current);
            return;
        }
        askText("Your @handle", "Friends type this to add you, and only one player can have it. Choose well: you can never change it.", Leaderboard.handleIdea(Leaderboard.name(prefs), 0),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_PERSON_NAME, Leaderboard.HANDLE_MAX + 1, "yourhandle", new Submit() {
                    private String sure = "";

                    @Override
                    public void send(String text, Leaderboard.Callback<String> done) {
                        String wanted = Leaderboard.cleanHandle(text), problem = Leaderboard.handleProblem(wanted);
                        if (problem != null) {
                            done.done(null, problem);
                        } else if (!wanted.equals(sure)) {
                            sure = wanted;
                            done.done(null, "@" + wanted + " is yours for good. Tap Save again if you're sure");
                        } else {
                            Leaderboard.setHandle(SettingsActivity.this, wanted, SettingsActivity.this::runOnUiThread, (status, error) -> done.done("You're @" + status + " now", error));
                        }
                    }
                });
    }

    private void showBioDialog() {
        if (Leaderboard.name(prefs).isEmpty()) {
            announce("Choose a name first", null, null);
            return;
        }
        askText("About you", "Shown when someone taps you on the leaderboard. Keep it friendly, with no links, phone numbers or real names.", Leaderboard.bio(prefs), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                Leaderboard.BIO_MAX, "I like to fly", (text, done) -> Leaderboard.setBio(this, text, this::runOnUiThread, (status, error) -> done.done("Saved", error)));
    }

    private void showNumberDialog(final NumberSetting setting) {
        final EditText field = Flap.field(this, setting.plain(setting.value), setting.integer ? InputType.TYPE_CLASS_NUMBER | (setting.min < 0f ? InputType.TYPE_NUMBER_FLAG_SIGNED : 0)
                : InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, setting.plain(setting.defaultValue));
        field.setSelectAllOnFocus(true);
        field.setGravity(Gravity.CENTER);
        final Popup popup = new Popup(root, setting.label).text("Type a number from " + setting.plain(setting.min) + " to " + setting.plain(setting.max) + ".").body(field);
        final Runnable set = () -> {
            popup.close();
            setting.setFromText(field.getText().toString());
        };
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            set.run();
            return true;
        });
        popup.key("Default", Flap.PLAIN, () -> setting.setFromUser(setting.defaultValue)).key("Set", Flap.MAIN, false, set).show();
    }

    private void showListDialog(final ListSetting setting) {
        final EditText field = Flap.field(this, setting.value.replace(",", ", "), InputType.TYPE_CLASS_TEXT, "11, 34, 79, 210");
        new Popup(root, setting.label).text("The scores where lightning should hit the bird, with commas between them. Leave it empty for none.").body(field)
                .key("Default", Flap.PLAIN, () -> setting.setFromUser(setting.defaultValue)).key("Set", Flap.MAIN, () -> setting.setFromUser(field.getText().toString())).show();
    }

    private void showKeyDialog(final KeySetting setting) {
        final boolean[] captured = {false};
        final Popup popup = new Popup(root, setting.label).text("Press a key on your keyboard, controller or TV remote.\n\nRight now it's " + setting.describe() + ".");
        popup.keys((view, code, event) -> {
            if (code == KeyEvent.KEYCODE_UNKNOWN || !isUsableKey(code)) return false;
            if (captured[0] || event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return true;
            captured[0] = true;
            popup.close();
            setting.setFromUser(code);
            return true;
        });
        popup.key("Cancel", Flap.PLAIN, null).key("No key", Flap.PLAIN, () -> setting.setFromUser(KeyEvent.KEYCODE_UNKNOWN)).show();
    }

    private void showProblems(String title, List<String> problems, final CharSequence editAgain) {
        StringBuilder message = new StringBuilder();
        int shown = Math.min(problems.size(), MAX_LISTED_PROBLEMS);
        for (int i = 0; i < shown; i++) {
            if (i > 0) message.append("\n\n");
            message.append(problems.get(i));
        }
        if (problems.size() > shown) message.append("\n\n").append(problems.size() - shown).append(" more not shown");
        Popup popup = new Popup(root, title).text(message.toString());
        if (editAgain != null) popup.key("Edit again", Flap.PLAIN, () -> showTextEditor(editAgain.toString()));
        popup.key("OK", Flap.MAIN, null).show();
    }

    private void openTextEditor() {
        Object warned = prefs.getAll().get(PREF_TEXT_EDITOR_WARNED);
        if (warned instanceof Boolean && (Boolean) warned) {
            showTextEditor(startingText());
            return;
        }
        new Popup(root, "Editing by hand").text("This shows every setting as text so you can change many at once, even past the slider limits. Extreme values can make the game very hard or strange.\n\n"
                + "Everything is checked first, and you can undo it afterward.").key("Cancel", Flap.PLAIN, null).key("Continue", Flap.MAIN, () -> {
                    prefs.edit().putBoolean(PREF_TEXT_EDITOR_WARNED, true).apply();
                    showTextEditor(startingText());
                }).show();
    }

    private void showTextEditor(String text) {
        flushSave();
        final EditText editor = Flap.field(this, "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "");
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setTextSize(13);
        editor.setGravity(Gravity.TOP | Gravity.LEFT);
        editor.setHorizontallyScrolling(false);
        editor.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_TEXT_CHARS)});
        editor.setText(text);
        final Flap.Key notes = new Flap.Key(this, notesShown() ? "Hide the notes" : "Show the notes", null, Flap.PLAIN);
        notes.setOnClickListener(v -> {
            boolean show = !notesShown();
            String current = editor.getText().toString();
            editor.setText(show ? withNotes(current) : withoutNotes(current));
            prefs.edit().putBoolean(PREF_TEXT_EDITOR_NOTES, show).apply();
            notes.put(show ? "Hide the notes" : "Show the notes", null, Flap.PLAIN);
        });
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(Flap.words(this, "Anything outside the safe range is limited, and lines that can't be read are skipped.", 13, Flap.SOFT, false), new LinearLayout.LayoutParams(MATCH, WRAP));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(MATCH, dp(42));
        place.topMargin = dp(10);
        body.addView(notes, place);
        place = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        place.topMargin = dp(10);
        body.addView(editor, place);
        new Popup(root, "Edit as text").fill(body).key("Cancel", Flap.PLAIN, null).key("Copy", Flap.PLAIN, false, () -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText("Flappy Bird settings", editor.getText().toString()));
            announce("Settings text copied", null, null);
        }).key("Apply", Flap.MAIN, () -> applySettingsText(editor.getText().toString(), true)).show();
    }

    private void showActivityLog() {
        flushSave();
        String log = ActivityLog.read(this);
        String[] lines = log.isEmpty() ? new String[0] : log.split("\n");
        int from = Math.max(0, lines.length - LOG_VIEW_LINES);
        StringBuilder shown = new StringBuilder();
        if (from > 0) shown.append("Showing the latest ").append(LOG_VIEW_LINES).append(" lines. Save it to get everything.\n\n");
        for (int i = from; i < lines.length; i++) shown.append(lines[i]).append('\n');
        if (lines.length == 0) shown.append("Nothing has been logged yet.");
        if (activityLog != null && !activityLog.value) shown.insert(0, "The activity log is off, so nothing new is being recorded.\n\n");
        TextView text = Flap.words(this, shown.toString(), 11, Flap.INK, false);
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextIsSelectable(true);
        text.setPadding(dp(12), dp(12), dp(12), dp(12));
        final NestedScrollView scroller = new NestedScrollView(this);
        scroller.setBackground(new Flap.Sheet(this, 3, Flap.INK, Flap.CARD));
        scroller.setPadding(px, px, px, px);
        scroller.addView(text, new FrameLayout.LayoutParams(MATCH, WRAP));
        scroller.post(() -> scroller.scrollTo(0, Integer.MAX_VALUE / 4));
        new Popup(root, "Activity log").fill(scroller).key("Close", Flap.PLAIN, null).key("Share", Flap.PLAIN, this::shareLog).key("Save", Flap.MAIN, this::startLogExport).show();
    }

    private void showDisclaimerDialog() {
        new Popup(root, "Before you change things").text("Play with anything you like. Some of these make the game very hard or strange, and that's part of the fun.\n\nLost? Open \"What you changed\" to put things back.")
                .stuck().key("Got it", Flap.MAIN, () -> prefs.edit().putBoolean(PREF_SETTINGS_DISCLAIMER_SHOWN, true).apply()).show();
    }

    private void buildServerPage() {
        block("Right now");
        info("server_now", "Connected to", "").icon("c_server").words("server connection status firebase");
        action("server_test", "Check the connection", "Sees if the server answers", "test ping online status").need(null, () -> !Leaderboard.onDevice());
        Check mineOnly = () -> Leaderboard.ownServer() && !Leaderboard.onDevice();
        action("server_share", "Invite friends", "Sends a code that puts them on this server", "share code link").need(null, mineOnly);
        action("server_edit", "Change this server", "Its address, key or checker", "edit").need(null, mineOnly);
        action("server_back", "Back to the official server", "Your official name, coins and items are waiting there", "default leave").need(null, Leaderboard::ownServer);
        block("Use another server");
        action("server_device", "Just this device", "No server and no internet needed. Coins, challenges, the shop and records stay on this device, starting with a copy of what you have now", "offline local alone without internet private no server").need(null, () -> !Leaderboard.onDevice());
        action("server_join", "Join a friend's server", "Paste the code they sent you", "code paste private");
        action("server_new", "Set up my own", "Free with Firebase, in about 15 minutes. Only you and your friends play on it", "firebase host private database create");
        action("server_guide", "Read the guide", "Every step, with the files you need", "help how firebase github");
        block("Good to know");
        info("server_apart", "Servers are separate", "Your name, handle, coins, items, friends and scores belong to one server. Switch any time, nothing is lost. Your settings, high score and replays stay the same everywhere.");
        info("server_checks", "Score checking", "The official server plays every top round again to catch cheating. On your own server you either run your own checker, or turn checking off. Without it scores, wins and coins are simply trusted, so only share it with people you know.").words("anticheat anti cheat checker verify");
        info("server_seen", "Privacy", "Whoever owns a server can see what's stored on it, like names, scores and profile messages.");
    }

    private Boolean serverAnswers;

    private String serverLine() {
        Leaderboard.Server server = Leaderboard.own();
        if (server == null) return "The official server. Nothing to set up";
        if (Leaderboard.onDevice()) return "Just this device. Nothing is sent anywhere";
        return "Your own server: " + server.host() + (server.open ? ". Score checking is off" : ". Needs its own checker");
    }

    private void refreshServer() {
        String line = serverLine();
        if (Boolean.TRUE.equals(serverAnswers)) line += ". It's answering";
        else if (Boolean.FALSE.equals(serverAnswers)) line += Leaderboard.online(this) ? ". It isn't answering right now" : ". You're offline";
        row("server_now").say(line);
        refreshDependencies(false, false);
        final Leaderboard.Server server = Leaderboard.own();
        if (server == null || server.open) return;
        Leaderboard.checkerSeen(this, root::post, (when, error) -> {
            if (when == null || isFinishing() || Leaderboard.own() != server) return;
            long past = Math.max(0L, Leaderboard.now() - when) / 60000L;
            row("server_now").say(serverLine() + (when == 0L ? ". The checker hasn't run yet" : ". The checker last ran " + (past < 1 ? "just now" : past < 90 ? past + " minutes ago" : past < 2880 ? past / 60 + " hours ago" : past / 1440 + " days ago")));
        });
    }

    private String serverNote() {
        Leaderboard.Server server = Leaderboard.own();
        return server == null ? HOME_NOTES[P_SERVER] : Leaderboard.onDevice() ? "Just this device" : "Yours: " + server.host();
    }

    private void bindServer() {
        row("server_guide").go(() -> openLink(Leaderboard.GUIDE_URL));
        row("server_test").go(() -> {
            final Spec spec = row("server_test");
            spec.say("Checking...");
            final long began = SystemClock.elapsedRealtime();
            Leaderboard.reach(root::post, (yes, error) -> {
                if (isFinishing()) return;
                serverAnswers = Boolean.TRUE.equals(yes);
                spec.say(serverAnswers ? "It answered in " + (SystemClock.elapsedRealtime() - began) + " ms" : Leaderboard.online(this) ? "No answer. Try again in a few minutes" : "You're offline. Connect to the internet and try again");
                refreshServer();
            });
        });
        row("server_share").go(() -> {
            Leaderboard.Server server = Leaderboard.own();
            if (server == null) return;
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, "Play Flappy Bird Recreation on my server. In the game open Settings, Server, Join a friend's server, and paste this:\n\n" + server.share());
            try {
                startActivity(Intent.createChooser(send, "Invite friends"));
            } catch (ActivityNotFoundException e) {
                announce("No app can share text on this device", null, null);
            }
        });
        row("server_device").go(() -> confirm("Play on just this device?", "You start with a copy of your coins and items. There are no other players, but challenges, the shop, your records and computer birds all work. Everything online is kept for when you go back. The game restarts now.", "Switch", () -> {
            flushSave();
            announce("Moving your things here...", null, null);
            Leaderboard.moveHere(this, true, root::post, (done, error) -> restartGame());
        }));
        row("server_edit").go(() -> askServer(Leaderboard.own()));
        row("server_new").go(() -> askServer(null));
        row("server_back").go(() -> confirm("Back to the official server?", "Your name, coins and items there are just as you left them. What you have on this server stays here for next time.", "Switch", () -> switchServer(null)));
        row("server_join").go(() -> {
            String pasted = "";
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence text = clip.getItemAt(0).coerceToText(this);
                if (text != null && Leaderboard.Server.read(text.toString()) != null) pasted = text.toString().trim();
            }
            final EditText field = Flap.field(this, pasted, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "FLAPSERVER1:...");
            final Popup popup = new Popup(root, "Join a server").text(pasted.isEmpty() ? "Paste the whole code your friend sent you." : "Found a server code you copied.").body(field);
            popup.key("Cancel", Flap.PLAIN, null).key("Join", Flap.MAIN, false, () -> {
                Leaderboard.Server server = Leaderboard.Server.read(field.getText().toString());
                if (server == null) popup.say("That isn't a server code. Ask your friend to send it again", true);
                else tryServer(popup, server);
            }).show();
        });
    }

    private void askServer(Leaderboard.Server from) {
        int type = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_URI;
        final EditText address = Flap.field(this, from == null ? "" : from.url, type, "https://...firebaseio.com"), key = Flap.field(this, from == null ? "" : from.key, type, "AIza..."),
                repo = Flap.field(this, from == null ? "" : from.repo, type, "yourname/yourcopy");
        final Popup popup = new Popup(root, from == null ? "Your own server" : "Change this server");
        popup.text("Make a free Firebase project first. The guide shows every step and has the files you need.");
        popup.body(Flap.words(this, "Database address", 15, Flap.INK, true)).body(address);
        popup.body(Flap.words(this, "Web API key", 15, Flap.INK, true)).body(key);
        popup.body(Flap.words(this, "Your GitHub copy", 15, Flap.INK, true)).body(Flap.words(this, "Only if you run your own checker. Leave it empty for a friends server without score checking.", 13, Flap.SOFT, false)).body(repo);
        popup.key("Guide", Flap.PLAIN, false, () -> openLink(Leaderboard.GUIDE_URL)).key("Cancel", Flap.PLAIN, null).key("Test", Flap.MAIN, false, () -> {
            Leaderboard.Server server = new Leaderboard.Server();
            server.url = Leaderboard.cleanAddress(address.getText().toString());
            server.key = key.getText().toString().trim();
            server.repo = Leaderboard.cleanRepo(repo.getText().toString());
            if (server.url.isEmpty()) popup.say("That isn't a Realtime Database address. It ends with firebaseio.com or firebasedatabase.app", true);
            else if (server.repo.isEmpty() && repo.getText().toString().trim().length() > 0) popup.say("The GitHub copy looks like yourname/yourcopy", true);
            else tryServer(popup, server);
        }).show();
    }

    private void tryServer(final Popup popup, final Leaderboard.Server server) {
        popup.busy(true);
        popup.say("Talking to the server...", false);
        Leaderboard.testServer(server.url, server.key, root::post, (free, error) -> {
            if (isFinishing() || !popup.open()) return;
            popup.busy(false);
            if (error != null) {
                feel().play(Feel.REJECT);
                popup.say(error, true);
                return;
            }
            if (!free && server.repo.isEmpty()) {
                feel().play(Feel.REJECT);
                popup.say("This server has score checking on, so it needs its own checker and your GitHub copy. To play without checking, publish the no-checker rules from the guide", true);
                return;
            }
            server.open = free;
            feel().play(Feel.CONFIRM);
            popup.close();
            new Popup(root, "It works!").text(free ? "Score checking is off on this server. Scores, wins and coins are trusted as they are, so only share it with people you know."
                    : "Score checking is on, so this server needs its own checker running. Without it scores stay unverified and coins never arrive. The official checker doesn't look after other servers.")
                    .text("You'll start fresh here with a new name. Everything on the other server is kept for when you go back. The game restarts now.")
                    .key("Not now", Flap.PLAIN, null).key("Switch", Flap.MAIN, () -> switchServer(server)).show();
        });
    }

    private void switchServer(Leaderboard.Server server) {
        flushSave();
        Leaderboard.useServer(this, server);
        restartGame();
    }

    private void restartGame() {
        GameView.forgetServer();
        Intent again = new Intent(this, MainActivity.class);
        again.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(again);
        finish();
    }

    private Map<String, Object> lookValues(int look) {
        Map<String, Object> values = new HashMap<>();
        for (Setting setting : lookSettings) values.put(setting.key, setting.defaultObject());
        Object[] changes = LOOK_VALUES[look];
        for (int i = 0; i + 1 < changes.length; i += 2) values.put((String) changes[i], changes[i + 1]);
        return values;
    }

    private Map<String, Object> currentLook() {
        Map<String, Object> values = new HashMap<>();
        for (Setting setting : lookSettings) values.put(setting.key, setting.capture());
        return values;
    }

    private void applyLook(Map<String, Object> values) {
        for (Setting setting : lookSettings) {
            Object value = values.get(setting.key);
            if (value == null) setting.reset();
            else setting.restore(value);
        }
    }

    private void useLook(final int look) {
        if (look == shownLook) return;
        feel().play(Feel.TICK);
        applyBulkChange(() -> applyLook(lookValues(look)), LOOK_NAMES[look] + " look");
        if (look == STORM_LOOK && previewView.scene != SettingsPreviewView.SCENE_STRIKE) pickScene(SettingsPreviewView.SCENE_STORM);
    }

    private void saveMyLook() {
        JSONObject out = new JSONObject();
        try {
            for (Setting setting : lookSettings) setting.export(out);
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(KEY_MY_LOOK, out.toString()).apply();
        feel().play(Feel.TICK);
        refreshLooks(true);
        announce("Saved as your look", null, null);
    }

    private Map<String, Object> savedLook() {
        Object stored = prefs.getAll().get(KEY_MY_LOOK);
        if (!(stored instanceof String)) return null;
        try {
            JSONObject in = new JSONObject((String) stored);
            Map<String, Object> values = new HashMap<>();
            for (Setting setting : lookSettings) {
                Object value = in.opt(setting.key);
                if (value == null || !setting.accepts(value)) continue;
                if (setting instanceof NumberSetting) value = ((Number) value).floatValue();
                else if (setting instanceof ChoiceSetting) value = ((Number) value).intValue();
                values.put(setting.key, value);
            }
            return values;
        } catch (JSONException | ClassCastException e) {
            return null;
        }
    }

    private void useMyLook() {
        final Map<String, Object> mine = savedLook();
        if (mine == null) {
            announce("Save a look first", null, null);
            return;
        }
        feel().play(Feel.TICK);
        applyBulkChange(() -> applyLook(mine), "Your look");
    }

    private final Runnable lightCheck = this::checkLight;

    private void syncLight() {
        if (previewView == null) return;
        boolean wanted = flag(PREF_LIGHTS) && lightsFit(this) && previewSeen;
        if (lightView != null) {
            if (wanted) previewView.keepLight(null);
            else if (flag(PREF_LIGHTS) || !previewView.running) dropLight();
            else previewView.keepLight(this::dropLight);
            return;
        }
        if (!wanted) return;
        prefs.edit().putBoolean(MainActivity.KEY_LIGHTS_TRYING, true).commit();
        try {
            lightView = new LightView(this);
            stage.addView(lightView, 0, new FrameLayout.LayoutParams(MATCH, MATCH));
            previewView.setLight(lightView);
            root.removeCallbacks(lightCheck);
            root.postDelayed(lightCheck, 3000L);
        } catch (RuntimeException e) {
            lightView = null;
            prefs.edit().remove(MainActivity.KEY_LIGHTS_TRYING).apply();
        }
    }

    private void checkLight() {
        prefs.edit().remove(MainActivity.KEY_LIGHTS_TRYING).apply();
        if (lightView != null && !lightView.usable()) {
            dropLight();
            announce("Enhanced graphics may not work on this device", null, null);
        }
    }

    private void dropLight() {
        if (lightView == null) return;
        root.removeCallbacks(lightCheck);
        prefs.edit().remove(MainActivity.KEY_LIGHTS_TRYING).apply();
        previewView.setLight(null);
        lightView.discard();
        stage.removeView(lightView);
        lightView = null;
    }

    private String leaderboardStatus() {
        if (!Leaderboard.configured()) return "Not available in this build";
        Map<String, Object> current = snapshot();
        String blocker = fairPlayBlocker(current);
        if (blocker == null) {
            return fairPlayMode(current) == FAIR_CLASSIC ? "Your scores count, with a Classic label" : "Your scores count";
        }
        if (FAIR_MIXED.equals(blocker)) return "Scores are not posted: mix of Classic and normal settings. Pick Classic feel or Standard feel in Game feel";
        if (PREF_WEATHER_EFFECT.equals(blocker)) return "Scores are not posted: thunderstorm slows time when lightning strikes";
        return "Scores are not posted: \"" + settingTitle(blocker) + "\" is changed";
    }

    private String leaderboardEntry() {
        String name = Leaderboard.name(prefs);
        if (name.isEmpty()) return "No name set. Choose one in Profile";
        int best = Leaderboard.best(prefs);
        int posted = Leaderboard.posted(prefs);
        String text = name + "  \u00B7  all-time " + posted + "  \u00B7  this week " + Leaderboard.weekPosted(prefs);
        if (best > posted) text += "  \u00B7  best fair round " + best + (Leaderboard.bestIsClassic(prefs) ? " (Classic)" : "");
        Setting autoPost = settingsByKey.get(PREF_BOARD_AUTO_POST);
        if (autoPost instanceof ToggleSetting && !((ToggleSetting) autoPost).value) text += "  \u00B7  posting is off";
        return text;
    }

    private String buildType() {
        boolean debuggable = (getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        return (debuggable ? "Debug" : "Release") + " build, target API " + getApplicationInfo().targetSdkVersion;
    }

    private String installDates() {
        try {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            SimpleDateFormat day = new SimpleDateFormat("MMM d, yyyy", Locale.US);
            return "Installed " + day.format(new Date(info.firstInstallTime)) + ", updated " + day.format(new Date(info.lastUpdateTime));
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String installId() {
        long salt = installSalt(prefs);
        return String.format(Locale.US, "%08x", (int) (salt ^ (salt >>> 32)));
    }

    private int changedSettings() {
        int changed = 0;
        for (Setting setting : settings) {
            Object now = setting.capture();
            if (now != null && !now.equals(setting.defaultObject())) changed++;
        }
        return changed;
    }

    private void copyText(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("Flappy Bird", text));
        announce("Copied " + text, null, null);
    }

    private void copyAppInfo() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            announce("Could not reach the clipboard", null, null);
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("Flappy Bird app info", appInfoText()));
        announce("App info copied", null, null);
    }

    private String settingTitle(String key) {
        Setting setting = settingsByKey.get(key);
        return setting != null ? setting.label : fairKeyName(key);
    }

    private void openLink(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException | SecurityException e) {
            announce("No browser found to open " + url, null, null);
        }
    }

    private void showScoreRules() {
        new Popup(root, "Do my scores count?").text("Right now: " + leaderboardStatus() + ".")
                .text("A round counts when:\n\u2022 the gameplay settings are normal, or exactly Classic feel\n\u2022 you're online when it starts and when it ends\n\u2022 nothing is sped up or changed while you play")
                .text("These never matter: colors, skins, backgrounds, sound, vibration, rain and snow, day and night, effects, tilt, controls, the score on screen and the starting height.")
                .text("These keep scores off the main leaderboard: cheats, golden pipes, the storm, and any change to gravity, flaps, speed, pipes, bird size, hitbox, falling, points or difficulty. Settings like that show a small tag when they're in the way.")
                .text("Some of them have their own leaderboard, like Thunderstorm, Upside down and Giant bird. Open the leaderboard, tap the top bar and pick one.")
                .text("The purple check: after a new best, a recording of your taps is played back by a checker. If it gets the same score, you get the check. It usually takes a few minutes. Turning or resizing the screen during a round means it can't be checked.")
                .key("Got it", Flap.MAIN, null).show();
    }

    private void createSettings() {
        new ChoiceSetting(PREF_BIRD_COLOR, DEFAULT_BIRD_COLOR, row("row_bird_color"),
                new int[]{0, 1, 2, -1},
                new int[]{0xFFFAD337, 0xFF5AA9F8, 0xFFF26B5E, COLOR_PRIMARY}, null);
        whole(PREF_BIRD_HUE, DEFAULT_BIRD_HUE, 0, 350, 10, 0, 359, UNIT_DEGREES,
                row("row_bird_hue"));
        toggle(PREF_RAINBOW_BIRD_ENABLED, DEFAULT_RAINBOW_BIRD_ENABLED, row("row_rainbow_bird"));
        toggle(PREF_BIRD_TRAIL_ENABLED, DEFAULT_BIRD_TRAIL_ENABLED, row("row_bird_trail"));
        wingAnimation = toggle(PREF_WING_ANIMATION_ENABLED, DEFAULT_WING_ANIMATION_ENABLED, row("row_wing_animation"));
        times(PREF_WING_SPEED, DEFAULT_WING_SPEED, 0.25f, 4f, 0.1f, 10f, row("row_wing_speed"));
        toggle(PREF_INFINITE_FLAP_ENABLED, DEFAULT_INFINITE_FLAP_ENABLED, row("row_flap_timeout"));
        toggle(PREF_GHOST_MODE_ENABLED, DEFAULT_GHOST_MODE_ENABLED, row("row_ghost_mode"));
        times(PREF_BIRD_SIZE, DEFAULT_BIRD_SIZE, 0.25f, 3f, 0.1f, 10f, row("row_bird_size"));
        times(PREF_BIRD_HITBOX, DEFAULT_BIRD_HITBOX, 0f, 2f, 0f, 5f, row("row_bird_hitbox"));
        pair(PREF_HITBOX_SHAPE, DEFAULT_HITBOX_SHAPE, "row_hitbox_shape");
        whole(PREF_BIRD_POSITION, DEFAULT_BIRD_POSITION, 10, 50, 1, 10, 90, UNIT_PERCENT, row("row_bird_position"));
        whole(PREF_START_HEIGHT, DEFAULT_START_HEIGHT, 20, 80, 2, 10, 90, UNIT_PERCENT,
                row("row_start_height")).note = "applies in the game";

        dayNight = toggle(PREF_DYNAMIC_DAY_NIGHT_ENABLED, DEFAULT_DYNAMIC_DAY_NIGHT_ENABLED, row("row_day_night_cycle"));
        whole(PREF_DAY_NIGHT_LENGTH, DEFAULT_DAY_NIGHT_LENGTH, 15, 600, 15, 5, 3600, UNIT_SECONDS,
                row("row_day_night_length")).note = "the preview runs it faster";
        background = new ChoiceSetting(PREF_BACKGROUND, DEFAULT_BACKGROUND, row("row_background"),
                new int[]{0, 1, -1},
                new int[]{COLOR_SKY, 0xFF9C8CFF, COLOR_PRIMARY}, null);
        times(PREF_BG_SCROLL_SPEED, DEFAULT_BG_SCROLL_SPEED, 0f, 3f, 0f, 10f, row("row_bg_scroll"));
        times(PREF_GROUND_SCROLL_SPEED, DEFAULT_GROUND_SCROLL_SPEED, 0f, 3f, 0f, 10f, row("row_ground_scroll"));
        resetTo = new ChoiceSetting(PREF_RESET_TO, 0, row("row_reset_to"), new int[]{0, 1, 2}, new int[]{COLOR_PRIMARY, COLOR_PRIMARY, COLOR_PRIMARY}, null);
        resetTo.randomizable = false;
        toggle(PREF_RESET_KEEP_GRAPHICS, false, row("row_reset_keep_graphics")).randomizable = false;
        toggle(PREF_RESET_KEEP_CONTROLS, false, row("row_reset_keep_controls")).randomizable = false;
        weather = new ChoiceSetting(PREF_WEATHER_EFFECT, DEFAULT_WEATHER_EFFECT, row("row_weather"),
                new int[]{0, 1, 2, 3},
                new int[]{0xFF9BE15D, 0xFF5AA9F8, COLOR_PRIMARY, 0xFFE6EEFB}, null);
        new ListSetting(PREF_LIGHTNING_SCORES, DEFAULT_LIGHTNING_SCORES, row("row_lightning_scores"));
        whole(PREF_MEGA_STRIKE_SCORE, DEFAULT_MEGA_STRIKE_SCORE, 0, 1000, 10, 0, MAX_SCORE_VALUE, UNIT_SCORE,
                row("row_mega_strike_score"));

        pipeColor = new ChoiceSetting(PREF_PIPE_COLOR, DEFAULT_PIPE_COLOR, row("row_pipe_color"),
                new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14},
                PIPE_COLORS, PIPE_COLOR_NAMES);
        randomPipeColors = toggle(PREF_RANDOM_PIPE_COLORS_ENABLED, DEFAULT_RANDOM_PIPE_COLORS_ENABLED, row("row_random_pipe_colors"));
        times(PREF_PIPE_WIDTH, DEFAULT_PIPE_WIDTH, 0.25f, 3f, 0.1f, 10f, row("row_pipe_width"));
        times(PREF_PIPE_GAP, DEFAULT_PIPE_GAP, 0.5f, 3f, 0.1f, 10f, row("row_pipe_gap"));
        times(PREF_PIPE_SPACING, DEFAULT_PIPE_SPACING, 0.5f, 3f, 0.1f, 10f, row("row_pipe_spacing"));
        times(PREF_PIPE_VARIATION, DEFAULT_PIPE_VARIATION, 0f, 3f, 0f, 10f, row("row_pipe_variation"));
        pair(PREF_GAP_PLACEMENT, DEFAULT_GAP_PLACEMENT, "row_gap_placement");
        movingPipes = toggle(PREF_MOVING_PIPES_ENABLED, DEFAULT_MOVING_PIPES_ENABLED, row("row_moving_pipes"));
        whole(PREF_PIPE_MOVE_TIER_1_SCORE, DEFAULT_PIPE_MOVE_TIER_1_SCORE, 0, 5000, 50, 0, MAX_SCORE_VALUE, UNIT_SCORE,
                row("row_pipe_move_tier1")).note = "sample shown";
        whole(PREF_PIPE_MOVE_TIER_2_SCORE, DEFAULT_PIPE_MOVE_TIER_2_SCORE, 0, 5000, 50, 0, MAX_SCORE_VALUE, UNIT_SCORE,
                row("row_pipe_move_tier2")).note = "sample shown";
        goldenPipes = toggle(PREF_GOLDEN_PIPE_ENABLED, DEFAULT_GOLDEN_PIPE_ENABLED, row("row_golden_pipe"));
        whole(PREF_GOLDEN_PIPE_CHANCE, DEFAULT_GOLDEN_PIPE_CHANCE, 0, 100, 1, 0, 100, UNIT_PERCENT,
                row("row_golden_pipe_chance"));
        whole(PREF_GOLDEN_PIPE_BONUS, DEFAULT_GOLDEN_PIPE_BONUS, 0, 100, 1, 0, 100000, UNIT_POINTS,
                row("row_golden_pipe_bonus"));

        times(PREF_GRAVITY, DEFAULT_GRAVITY, 0f, 3f, 0f, 10f, row("row_gravity"));
        times(PREF_JUMP_STRENGTH, DEFAULT_JUMP_STRENGTH, 0f, 3f, 0f, 10f, row("row_jump"));
        times(PREF_BIRD_HANG_DELAY, DEFAULT_BIRD_HANG_DELAY, 0f, 3f, 0f, 10f, row("row_hang_delay"));
        times(PREF_GAME_SPEED, DEFAULT_GAME_SPEED, 0.25f, 3f, 0.1f, 10f, row("row_game_speed"));
        times(PREF_PIPE_SPEED_VARIATION, DEFAULT_PIPE_SPEED_VARIATION, 0f, 1f, 0f, 1f,
                row("row_pipe_speed_variation"));
        whole(PREF_SPEED_RAMP, DEFAULT_SPEED_RAMP, 0, 25, 1, 0, 100, UNIT_PERCENT,
                row("row_speed_ramp")).note = "builds up as the score climbs";
        whole(PREF_GAP_SHRINK, DEFAULT_GAP_SHRINK, 0, 25, 1, 0, 100, UNIT_PERCENT,
                row("row_gap_shrink")).note = "builds up as the score climbs";
        times(PREF_RAMP_TOP_SPEED, DEFAULT_RAMP_TOP_SPEED, 1f, 5f, 1f, 10f, row("row_ramp_top_speed"));
        whole(PREF_RAMP_MIN_GAP, DEFAULT_RAMP_MIN_GAP, 30, 100, 5, 10, 100, UNIT_PERCENT, row("row_ramp_min_gap"));
        whole(PREF_SCORE_MULTIPLIER, DEFAULT_SCORE_MULTIPLIER, 1, 10, 1, 0, 1000, UNIT_SCORE,
                row("row_score_multiplier"));
        medal(PREF_MEDAL_BRONZE_SCORE, DEFAULT_MEDAL_BRONZE_SCORE, row("row_medal_bronze"));
        medal(PREF_MEDAL_SILVER_SCORE, DEFAULT_MEDAL_SILVER_SCORE, row("row_medal_silver"));
        medal(PREF_MEDAL_GOLD_SCORE, DEFAULT_MEDAL_GOLD_SCORE, row("row_medal_gold"));
        medal(PREF_MEDAL_PLATINUM_SCORE, DEFAULT_MEDAL_PLATINUM_SCORE, row("row_medal_platinum"));

        screenShake = toggle(PREF_SCREEN_SHAKE_ENABLED, DEFAULT_SCREEN_SHAKE_ENABLED, row("row_screen_shake"));
        times(PREF_SCREEN_SHAKE_STRENGTH, DEFAULT_SCREEN_SHAKE_STRENGTH, 0f, 3f, 0f, 10f,
                row("row_screen_shake_strength"));
        motionBlur = toggle(PREF_MOTION_BLUR_ENABLED, DEFAULT_MOTION_BLUR_ENABLED, row("row_motion_blur"));
        new NumberSetting(PREF_MOTION_BLUR_STRENGTH, DEFAULT_MOTION_BLUR_STRENGTH, false, 1f, 10f, 0.5f, 1f, 10f, UNIT_TIMES,
                row("row_motion_blur_strength"));
        whole(PREF_GAMEOVER_OPACITY, DEFAULT_GAMEOVER_OPACITY, 0, 100, 1, 0, 100, UNIT_PERCENT,
                row("row_opacity"));
        crashFlash = toggle(PREF_CRASH_FLASH_ENABLED, DEFAULT_CRASH_FLASH_ENABLED, row("row_crash_flash"));
        new ChoiceSetting(PREF_CRASH_FLASH_COLOR, DEFAULT_CRASH_FLASH_COLOR, row("row_crash_flash_color"),
                new int[]{0, 1, 2, 3},
                new int[]{0xFFF2F2F2, 0xFFFF6B60, COLOR_PRIMARY, 0xFF8791A8}, null);
        whole(PREF_CRASH_FLASH_STRENGTH, DEFAULT_CRASH_FLASH_STRENGTH, 0, 100, 5, 0, 100, UNIT_PERCENT,
                row("row_crash_flash_strength"));
        whole(PREF_CRASH_FLASH_LENGTH, DEFAULT_CRASH_FLASH_LENGTH, 50, 1500, 10, 10, 5000, UNIT_MS,
                row("row_crash_flash_length"));
        pair(PREF_CRASH_FLASH_FADE, DEFAULT_CRASH_FLASH_FADE, "row_crash_flash_fade");

        fixedStep = toggle(PREF_FIXED_STEP_ENABLED, DEFAULT_FIXED_STEP_ENABLED, row("row_fixed_step"));
        toggle(PREF_ORIGINAL_MOTION_ENABLED, DEFAULT_ORIGINAL_MOTION_ENABLED, row("row_original_motion"));
        maxFall = times(PREF_MAX_FALL_SPEED, DEFAULT_MAX_FALL_SPEED, 0f, 4f, 0f, 10f, row("row_max_fall_speed"));
        maxFall.zeroLabel = "Off";
        toggle(PREF_PIXEL_STEPS_ENABLED, DEFAULT_PIXEL_STEPS_ENABLED, row("row_pixel_steps")).randomizable = false;
        toggle(PREF_CEILING_ENABLED, DEFAULT_CEILING_ENABLED, row("row_ceiling"));
        toggle(PREF_FLAP_LIMIT_ENABLED, DEFAULT_FLAP_LIMIT_ENABLED, row("row_flap_limit")).note = "applies in the game";
        times(PREF_CRASH_GRAVITY, DEFAULT_CRASH_GRAVITY, 0.5f, 3f, 0f, 10f,
                row("row_crash_gravity")).note = "applies in the game";
        birdTilt = toggle(PREF_BIRD_TILT_ENABLED, DEFAULT_BIRD_TILT_ENABLED, row("row_bird_tilt"));
        pair(PREF_TILT_STYLE, DEFAULT_TILT_STYLE, "row_tilt_style");
        whole(PREF_MAX_TILT_UP, DEFAULT_MAX_TILT_UP, 0, 90, 5, 0, 90, UNIT_DEGREES, row("row_max_tilt_up"));
        whole(PREF_MAX_TILT_DOWN, DEFAULT_MAX_TILT_DOWN, 0, 90, 5, 0, 90, UNIT_DEGREES, row("row_max_tilt_down"));
        times(PREF_TILT_SPEED, DEFAULT_TILT_SPEED, 0.25f, 3f, 0.1f, 10f, row("row_tilt_speed"));
        new ChoiceSetting(PREF_SCORE_POINT, DEFAULT_SCORE_POINT, row("row_score_point"),
                new int[]{SCORE_POINT_START, SCORE_POINT_MIDDLE, SCORE_POINT_END, SCORE_POINT_CLASSIC},
                new int[]{COLOR_SKY, 0xFF9C8CFF, COLOR_PRIMARY, 0xFF9BE15D}, null);

        toggle(PREF_NO_CLIP_ENABLED, DEFAULT_NO_CLIP_ENABLED, row("row_no_clip")).note = "applies in the game";
        toggle(PREF_GOD_FALL_ENABLED, DEFAULT_GOD_FALL_ENABLED, row("row_god_fall")).note = "applies in the game";
        new NumberSetting(PREF_GOD_FALL_SECONDS, DEFAULT_GOD_FALL_SECONDS, false, 0.5f, 10f, 0.5f, 0.1f, 60f, UNIT_SECONDS,
                row("row_god_fall_seconds")).note = "applies in the game";
        activityLog = toggle(PREF_ACTIVITY_LOG_ENABLED, DEFAULT_ACTIVITY_LOG_ENABLED, row("row_activity_log_enabled"));
        activityLog.randomizable = false;
        activityLog.note = "not recommended to turn off";
        whole(PREF_EXTRA_LIVES, DEFAULT_EXTRA_LIVES, 0, 5, 1, 0, 9, UNIT_SCORE,
                row("row_extra_lives"));
        toggle(PREF_AUTOPILOT_ENABLED, DEFAULT_AUTOPILOT_ENABLED, row("row_autopilot")).note = "the preview bird already flies itself";
        toggle(PREF_JETPACK_MODE_ENABLED, DEFAULT_JETPACK_MODE_ENABLED, row("row_jetpack_mode"));
        drunkMode = toggle(PREF_DRUNK_MODE_ENABLED, DEFAULT_DRUNK_MODE_ENABLED, row("row_drunk_mode"));
        drunkStrength = times(PREF_DRUNK_MODE_STRENGTH, DEFAULT_DRUNK_MODE_STRENGTH, 0f, 3f, 0f, 10f,
                row("row_drunk_mode_strength"));
        toggle(PREF_UPSIDE_DOWN_ENABLED, DEFAULT_UPSIDE_DOWN_ENABLED, row("row_upside_down"));
        toggle(PREF_REVERSE_PIPES_ENABLED, DEFAULT_REVERSE_PIPES_ENABLED, row("row_reverse_pipes"));

        fixedStep.randomizable = false;
        sound = toggle(PREF_SOUND_ENABLED, DEFAULT_SOUND_ENABLED, row("row_sound"));
        sound.note = "heard in the game";
        sound.randomizable = false;
        volume(PREF_SOUND_VOLUME, DEFAULT_SOUND_VOLUME, "row_sound_volume");
        volume(PREF_WEATHER_VOLUME, DEFAULT_WEATHER_VOLUME, "row_weather_volume");
        vibration = toggle(PREF_HAPTIC_FEEDBACK_ENABLED, DEFAULT_HAPTIC_FEEDBACK_ENABLED, row("row_haptic_feedback"));
        vibration.note = "felt in the game";
        vibration.randomizable = false;
        ChoiceSetting hapticStrength = new ChoiceSetting(PREF_HAPTIC_STRENGTH, DEFAULT_HAPTIC_STRENGTH, row("row_haptic_strength"),
                new int[]{0, 1, 2}, new int[]{COLOR_SKY, COLOR_PRIMARY, 0xFFFC7858}, null);
        hapticStrength.randomizable = false;
        toggle(PREF_HAPTIC_FLAP, DEFAULT_HAPTIC_FLAP, row("row_haptic_flap")).randomizable = false;
        toggle(PREF_HAPTIC_SCORE, DEFAULT_HAPTIC_SCORE, row("row_haptic_score")).randomizable = false;
        toggle(PREF_HAPTIC_CRASH, DEFAULT_HAPTIC_CRASH, row("row_haptic_crash")).randomizable = false;
        toggle(PREF_HAPTIC_BEST, DEFAULT_HAPTIC_BEST, row("row_haptic_best")).randomizable = false;
        toggle(PREF_HAPTIC_MENUS, DEFAULT_HAPTIC_MENUS, row("row_haptic_menus")).randomizable = false;
        toggle(PREF_PAUSE_BUTTON_ENABLED, DEFAULT_PAUSE_BUTTON_ENABLED, row("row_pause_button")).randomizable = false;
        ToggleSetting autoPause = toggle(PREF_AUTO_PAUSE_ENABLED, DEFAULT_AUTO_PAUSE_ENABLED, row("row_auto_pause"));
        autoPause.note = "applies in the game";
        autoPause.randomizable = false;
        toggle(PREF_HIDE_SETTINGS_ICON, DEFAULT_HIDE_SETTINGS_ICON, row("row_hide_settings_icon")).randomizable = false;
        toggle(PREF_SHOW_GET_READY, DEFAULT_SHOW_GET_READY, row("row_show_get_ready")).randomizable = false;
        toggle(PREF_SHOW_TAP_GUIDE, DEFAULT_SHOW_TAP_GUIDE, row("row_show_tap_guide")).randomizable = false;
        toggle(PREF_SHOW_SCORE, DEFAULT_SHOW_SCORE, row("row_show_score")).randomizable = false;
        toggle(PREF_HOME_BUTTON, !first(FIRST_ORIGINAL), row("row_home_button"));
        toggle(PREF_SCENERY, false, row("row_scenery"));
        toggle(PREF_SCENERY_MAPS, false, row("row_scenery_maps"));
        toggle(PREF_EXTRA_SOUNDS, true, row("row_extra_sounds"));
        toggle(PREF_CUSTOM_SKINS, true, row("row_custom_skins"));
        ToggleSetting classicMenu = toggle(PREF_CLASSIC_MENU_ENABLED, DEFAULT_CLASSIC_MENU_ENABLED, row("row_classic_menu"));
        classicMenu.note = "shown on the home and score screens";
        classicMenu.randomizable = false;
        ToggleSetting showFps = toggle(PREF_SHOW_FPS, DEFAULT_SHOW_FPS, row("row_show_fps"));
        showFps.note = "shown in the game";
        showFps.randomizable = false;
        toggle(PREF_SHOW_HITBOXES, DEFAULT_SHOW_HITBOXES, row("row_show_hitboxes")).randomizable = false;
        keyboard = toggle(PREF_KEYBOARD_ENABLED, DEFAULT_KEYBOARD_ENABLED, row("row_keyboard"));
        keyboard.note = "used in the game";
        keyboard.randomizable = false;
        new KeySetting(PREF_KEY_FLAP, DEFAULT_KEY_FLAP, row("row_key_flap"));
        new KeySetting(PREF_KEY_FLAP_ALT, DEFAULT_KEY_FLAP_ALT, row("row_key_flap_alt"));
        new KeySetting(PREF_KEY_PAUSE, DEFAULT_KEY_PAUSE, row("row_key_pause"));
        new KeySetting(PREF_KEY_PLAY, DEFAULT_KEY_PLAY, row("row_key_play"));
        new KeySetting(PREF_KEY_SETTINGS, DEFAULT_KEY_SETTINGS, row("row_key_settings"));
        ToggleSetting rightClick = toggle(PREF_RIGHT_CLICK_PAUSES, DEFAULT_RIGHT_CLICK_PAUSES, row("row_right_click_pause"));
        rightClick.note = "used in the game";
        rightClick.randomizable = false;
        ToggleSetting hideCursor = toggle(PREF_HIDE_CURSOR, DEFAULT_HIDE_CURSOR, row("row_hide_cursor"));
        hideCursor.note = "used in the game";
        hideCursor.randomizable = false;
        ToggleSetting autoPost = toggle(PREF_BOARD_AUTO_POST, DEFAULT_BOARD_AUTO_POST, row("row_board_auto_post"));
        autoPost.note = "used in the game";
        autoPost.randomizable = false;
        toggle(PREF_SHOW_VERSUS, true, row("row_show_versus"));
        ToggleSetting showCoins = toggle(PREF_SHOW_COINS, DEFAULT_SHOW_COINS, row("row_show_coins"));
        showCoins.note = "used in the game";
        showCoins.randomizable = false;
        ToggleSetting menuBlur = toggle(PREF_MENU_BLUR, DEFAULT_MENU_BLUR, row("row_menu_blur"));
        menuBlur.note = "used in the game";
        menuBlur.randomizable = false;
        ToggleSetting lights = toggle(PREF_LIGHTS, DEFAULT_LIGHTS, row("row_enhanced_graphics"));
        lights.randomizable = false;
        ChoiceSetting lightQuality = new ChoiceSetting(PREF_LIGHT_QUALITY, 0, row("row_light_quality"),
                new int[]{0, 4, 1, 2, 3}, new int[]{COLOR_PRIMARY, 0xFFFF8A65, COLOR_SKY, 0xFF9C8CFF, 0xFF9BE15D}, null);
        ToggleSetting lightMenus = toggle(PREF_LIGHT_MENUS, true, row("row_light_menus"));
        ChoiceSetting lightColor = new ChoiceSetting(PREF_LIGHT_COLOR, 0, row("row_light_color"),
                new int[]{0, 1, 2, 3, 4, 5}, new int[]{COLOR_SKY, 0xFF9BE15D, 0xFF9C8CFF, COLOR_PRIMARY, 0xFF7DB4FF, 0xFFD5D9E4}, null);
        NumberSetting warmth = whole(PREF_LIGHT_WARMTH, 0, -100, 100, 5, -100, 100, UNIT_PERCENT, row("row_light_warmth"));
        warmth.zeroLabel = "Neutral";
        lookSettings.addAll(Arrays.asList(lightColor, warmth,
                times(PREF_LIGHT_POWER, 1f, 0.2f, 1.8f, 0.2f, 1.8f, row("row_light_power")),
                times(PREF_LIGHT_SUN, 1f, 0f, 2f, 0f, 2f, row("row_light_sun")),
                times(PREF_LIGHT_SUN_SIZE, 1f, 0.4f, 2.5f, 0.4f, 2.5f, row("row_light_sun_size")),
                times(PREF_LIGHT_RAYS, 1f, 0f, 2f, 0f, 2f, row("row_light_rays")),
                times(PREF_LIGHT_GLOW, 1f, 0f, 2f, 0f, 2f, row("row_light_glow")),
                times(PREF_LIGHT_SHADOWS, 1f, 0f, 1.6f, 0f, 1.6f, row("row_light_shadows")),
                times(PREF_LIGHT_SATURATION, 1f, 0f, 2f, 0f, 2f, row("row_light_saturation")),
                times(PREF_LIGHT_CONTRAST, 1f, 0f, 2f, 0f, 2f, row("row_light_contrast")),
                times(PREF_LIGHT_VIGNETTE, 1f, 0f, 2f, 0f, 2f, row("row_light_vignette")),
                times(PREF_LIGHT_DEPTH, 1f, 0f, 1.6f, 0f, 1.6f, row("row_light_depth")),
                times(PREF_LIGHT_HAZE, 1f, 0f, 2f, 0f, 2f, row("row_light_haze")),
                times(PREF_LIGHT_REFLECT, 1f, 0f, 2f, 0f, 2f, row("row_light_reflect")),
                times(PREF_LIGHT_DUST, 1f, 0f, 2f, 0f, 2f, row("row_light_dust")),
                times(PREF_LIGHT_CLOUDS, 1f, 0f, 2f, 0f, 2f, row("row_light_clouds")),
                times(PREF_LIGHT_FLASH, 1f, 0f, 2f, 0f, 2f, row("row_light_flash")),
                times(PREF_LIGHT_RAIN, 1f, 0.2f, 2f, 0.2f, 2f, row("row_light_rain")),
                toggle(PREF_LIGHT_DROPS, true, row("row_light_drops"))));
        List<Setting> lightRows = new ArrayList<>(lookSettings);
        lightRows.add(lightQuality);
        lightRows.add(lightMenus);
        for (Setting lightRow : lightRows) {
            lightRow.randomizable = false;
        }
        lightQuality.note = "used in the game";
        lightMenus.note = "used in the game";
        ToggleSetting dailyChallenges = toggle(PREF_DAILY_CHALLENGES, DEFAULT_DAILY_CHALLENGES, row("row_daily_challenges"));
        ToggleSetting showUnlocks = toggle(PREF_SHOW_UNLOCKS, !first(FIRST_ORIGINAL), row("row_show_unlocks"));
        showUnlocks.note = "used in the game";
        showUnlocks.randomizable = false;
        dailyChallenges.note = "used in the game";
        dailyChallenges.randomizable = false;
        ToggleSetting showStatus = toggle(PREF_BOARD_SHOW_STATUS, DEFAULT_BOARD_SHOW_STATUS, row("row_board_show_status"));
        showStatus.note = "used in the game";
        showStatus.randomizable = false;
        ToggleSetting boardStyles = toggle(PREF_BOARD_STYLES, DEFAULT_BOARD_STYLES, row("row_board_styles"));
        boardStyles.note = "used in the game";
        boardStyles.randomizable = false;
        for (String[] shown : PRIVACY_ROWS) {
            ToggleSetting part = toggle(shown[0], true, row(shown[1]));
            part.note = "used on your profile";
            part.randomizable = false;
        }
        ToggleSetting openOnBest = toggle(PREF_BOARD_OPEN_ON_BEST, DEFAULT_BOARD_OPEN_ON_BEST, row("row_board_open_on_best"));
        openOnBest.note = "used in the game";
        openOnBest.randomizable = false;
        ChoiceSetting boardTab = new ChoiceSetting(PREF_BOARD_TAB, DEFAULT_BOARD_TAB, row("row_board_tab"),
                new int[]{1, 0}, new int[]{COLOR_SKY, COLOR_PRIMARY}, null);
        boardTab.randomizable = false;
        ChoiceSetting stepRate = new ChoiceSetting(PREF_FIXED_STEP_RATE, DEFAULT_FIXED_STEP_RATE, row("row_fixed_step_rate"),
                STEP_RATES, new int[]{COLOR_SKY, COLOR_PRIMARY, 0xFF9C8CFF}, null);
        stepRate.randomizable = false;
        ChoiceSetting stepTiming = new ChoiceSetting(PREF_FIXED_STEP_TIMING, DEFAULT_FIXED_STEP_TIMING, row("row_fixed_step_timing"),
                new int[]{STEP_TIMING_SMOOTH, STEP_TIMING_ORIGINAL}, new int[]{COLOR_PRIMARY, COLOR_SKY}, null);
        stepTiming.randomizable = false;
        ChoiceSetting frameLimit = new ChoiceSetting(PREF_FRAME_RATE_LIMIT, DEFAULT_FRAME_RATE_LIMIT, row("row_frame_rate_limit"),
                FRAME_LIMITS, new int[]{COLOR_PRIMARY, 0xFFFC7858, COLOR_SKY, 0xFF9C8CFF, 0xFF9BE15D}, null);
        frameLimit.randomizable = false;
        frameLimit.note = "used in the game";
        ChoiceSetting boardSize = new ChoiceSetting(PREF_BOARD_SIZE, DEFAULT_BOARD_SIZE, row("row_board_size"),
                new int[]{0, 1, 2, 3}, new int[]{COLOR_PRIMARY, COLOR_SKY, 0xFF9C8CFF, 0xFF9BE15D}, null);
        boardSize.randomizable = false;
        boardSize.note = "used in the game";
        ToggleSetting replayEnabled = toggle(PREF_REPLAY_ENABLED, DEFAULT_REPLAY_ENABLED, row("row_replay_enabled"));
        replayEnabled.note = "used in the game";
        replayEnabled.randomizable = false;
        ChoiceSetting replayMode = new ChoiceSetting(PREF_REPLAY_MODE, DEFAULT_REPLAY_MODE, row("row_replay_mode"),
                new int[]{REPLAY_MODE_RECENT, REPLAY_MODE_BEST}, new int[]{COLOR_SKY, COLOR_PRIMARY}, null);
        replayMode.randomizable = false;
        ChoiceSetting replayKeep = new ChoiceSetting(PREF_REPLAY_KEEP, DEFAULT_REPLAY_KEEP, row("row_replay_keep"),
                REPLAY_KEEPS, new int[]{COLOR_SKY, COLOR_PRIMARY, 0xFF9C8CFF, 0xFF9BE15D}, null);
        replayKeep.randomizable = false;
        ChoiceSetting replayResolution = new ChoiceSetting(PREF_REPLAY_RESOLUTION, DEFAULT_REPLAY_RESOLUTION, row("row_replay_resolution"),
                new int[]{REPLAY_RESOLUTION_ORIGINAL, REPLAY_RESOLUTION_1080, REPLAY_RESOLUTION_720}, new int[]{COLOR_PRIMARY, COLOR_SKY, 0xFF9C8CFF}, null);
        replayResolution.randomizable = false;
        ChoiceSetting replayFps = new ChoiceSetting(PREF_REPLAY_FPS, DEFAULT_REPLAY_FPS, row("row_replay_fps"),
                REPLAY_FPS_CHOICES, new int[]{COLOR_SKY, COLOR_PRIMARY}, null);
        replayFps.randomizable = false;
        ChoiceSetting replayQuality = new ChoiceSetting(PREF_REPLAY_QUALITY, DEFAULT_REPLAY_QUALITY, row("row_replay_quality"),
                new int[]{0, 1, 2}, new int[]{COLOR_SKY, COLOR_PRIMARY, 0xFF9C8CFF}, null);
        replayQuality.randomizable = false;
        ToggleSetting replaySound = toggle(PREF_REPLAY_SOUND, DEFAULT_REPLAY_SOUND, row("row_replay_sound"));
        replaySound.randomizable = false;
        toggle(PREF_REPLAY_CREDIT, DEFAULT_REPLAY_CREDIT, row("row_replay_credit")).randomizable = false;
        int[] plain = {COLOR_PRIMARY, COLOR_PRIMARY, COLOR_PRIMARY, COLOR_PRIMARY};
        times(PREF_SCORE_SIZE, 1f, 0.5f, 2f, 0.4f, 3f, row("row_score_size")).randomizable = false;
        whole(PREF_SCORE_HEIGHT, 15, 5, 40, 1, 4, 60, UNIT_PERCENT, row("row_score_height")).randomizable = false;
        whole(PREF_SCORE_OPACITY, 100, 15, 100, 5, 10, 100, UNIT_PERCENT, row("row_score_opacity")).randomizable = false;
        toggle(PREF_SHOW_BEST, false, row("row_show_best")).randomizable = false;
        toggle(PREF_SHOW_CLOCK, false, row("row_show_clock")).randomizable = false;
        new ChoiceSetting(PREF_PAUSE_SIDE, 1, row("row_pause_side"), new int[] {0, 1}, plain, null).randomizable = false;
        times(PREF_PAUSE_SIZE, 1f, 0.6f, 2f, 0.5f, 2.5f, row("row_pause_size")).randomizable = false;
        new ChoiceSetting(PREF_RESUME_COUNT, 0, row("row_resume_count"), new int[] {0, 1, 2, 3}, plain, null).randomizable = false;
        toggle(PREF_RIVAL_NAMES, true, row("row_rival_names")).randomizable = false;
        whole(PREF_RIVAL_FADE, 100, 10, 100, 5, 0, 100, UNIT_PERCENT, row("row_rival_fade")).randomizable = false;
        toggle(PREF_RIVAL_CHAT, true, row("row_rival_chat")).randomizable = false;
        volume(PREF_FLAP_VOLUME, 100, "row_flap_volume");
        volume(PREF_POINT_VOLUME, 100, "row_point_volume");
        volume(PREF_CRASH_VOLUME, 100, "row_crash_volume");
        volume(PREF_EXTRA_VOLUME, 100, "row_extra_volume");
        new ChoiceSetting(PREF_TEXT_SIZE, 1, row("row_text_size"), new int[] {0, 1, 2}, plain, null).randomizable = false;
        toggle(PREF_CALM, false, row("row_calm")).randomizable = false;
        loose = true;
        int[] scenes = new int[SettingsPreviewView.SCENES.length];
        for (int i = 0; i < scenes.length; i++) scenes[i] = i;
        sceneSetting = new ChoiceSetting("scene", 0, row("row_light_scene"), scenes, scenes, null);
        loose = false;
    }

    private void pair(String key, int defaultValue, String rowName) {
        new ChoiceSetting(key, defaultValue, row(rowName), new int[]{0, 1}, new int[]{COLOR_SKY, COLOR_PRIMARY}, null);
    }

    private void volume(String key, int defaultValue, String rowName) {
        NumberSetting setting = whole(key, defaultValue, 0, 100, 5, 0, 100, UNIT_PERCENT, row(rowName));
        setting.note = "heard in the game";
        setting.randomizable = false;
    }

    private void medal(String key, int defaultValue, Spec rowId) {
        NumberSetting setting = whole(key, defaultValue, 0, 200, 5, 0, MAX_SCORE_VALUE, UNIT_SCORE, rowId);
        setting.note = "applies in the game";
        setting.randomizable = false;
    }

    private ToggleSetting toggle(String key, boolean defaultValue, Spec rowId) {
        return new ToggleSetting(key, defaultValue, rowId);
    }

    private NumberSetting times(String key, float defaultValue, float sliderMin, float sliderMax, float min, float max,
                                Spec rowId) {
        return new NumberSetting(key, defaultValue, false, sliderMin, sliderMax, 0.05f, min, max, UNIT_TIMES, rowId);
    }

    private NumberSetting whole(String key, int defaultValue, int sliderMin, int sliderMax, int step, int min, int max, int unit,
                                Spec rowId) {
        return new NumberSetting(key, defaultValue, true, sliderMin, sliderMax, step, min, max, unit, rowId);
    }

    private Feel settingsFeel;
    private long sliderFeltAt;

    private void syncFeel() {
        if (settingsFeel == null) settingsFeel = new Feel(this, root);
        if (settingsByKey.get(PREF_HAPTIC_MENUS) == null) {
            settingsFeel.load(prefs.getAll());
            return;
        }
        settingsFeel.set(flag(PREF_HAPTIC_FEEDBACK_ENABLED), option(PREF_HAPTIC_STRENGTH), flag(PREF_HAPTIC_FLAP), flag(PREF_HAPTIC_SCORE),
                flag(PREF_HAPTIC_CRASH), flag(PREF_HAPTIC_BEST), flag(PREF_HAPTIC_MENUS));
    }

    private Feel feel() {
        if (settingsFeel == null) syncFeel();
        return settingsFeel;
    }

    private static int feelSample(String key) {
        if (key.equals(PREF_HAPTIC_FLAP)) return Feel.FLAP;
        if (key.equals(PREF_HAPTIC_SCORE)) return Feel.GOLDEN;
        if (key.equals(PREF_HAPTIC_CRASH)) return Feel.CRASH;
        if (key.equals(PREF_HAPTIC_BEST)) return Feel.BEST;
        return Feel.TOGGLE;
    }

    private void feelChange(Setting setting) {
        if (setting == vibration && vibration.value) settingsFeel.play(Feel.CONFIRM);
        else if (setting.key.equals(PREF_HAPTIC_STRENGTH)) settingsFeel.play(Feel.CRASH);
        else if (setting.key.startsWith("pref_haptic_") && setting instanceof ToggleSetting && ((ToggleSetting) setting).value) settingsFeel.play(feelSample(setting.key));
        else if (setting instanceof ToggleSetting) settingsFeel.play(Feel.TOGGLE);
        else settingsFeel.play(Feel.TICK);
    }

    private void feelSlider(boolean landmark) {
        long now = SystemClock.uptimeMillis();
        if (!landmark && now - sliderFeltAt < 45L) return;
        sliderFeltAt = now;
        feel().play(landmark ? Feel.PRESS : Feel.TICK);
    }

    private boolean flag(String key) {
        Setting setting = settingsByKey.get(key);
        return setting instanceof ToggleSetting && ((ToggleSetting) setting).value;
    }

    private float number(String key) {
        Setting setting = settingsByKey.get(key);
        return setting instanceof NumberSetting ? ((NumberSetting) setting).value : 0f;
    }

    private int option(String key) {
        Setting setting = settingsByKey.get(key);
        return setting instanceof ChoiceSetting ? ((ChoiceSetting) setting).value : 0;
    }

    private void readAll(Map<String, ?> source) {
        for (Setting setting : settings) setting.read(source);
    }

    private void syncAllViews() {
        for (Setting setting : settings) setting.row.sync(true);
    }

    private Map<String, Object> snapshot() {
        Map<String, Object> values = new HashMap<>();
        for (Setting setting : settings) values.put(setting.key, setting.capture());
        return values;
    }

    private void restore(Map<String, Object> values) {
        for (Setting setting : settings) {
            Object value = values.get(setting.key);
            if (value != null) setting.restore(value);
        }
    }

    private void scheduleSave(Setting setting) {
        unsaved.add(setting);
        root.removeCallbacks(saveRunnable);
        root.postDelayed(saveRunnable, SAVE_DELAY_MS);
    }

    private void flushSave() {
        if (root != null) root.removeCallbacks(saveRunnable);
        if (unsaved.isEmpty() || prefs == null) return;
        SharedPreferences.Editor editor = prefs.edit();
        for (Setting setting : unsaved) setting.write(editor);
        editor.apply();
        refreshBoardName();
        String source = changeSource != null ? changeSource : "changed in settings";
        List<String> changes = new ArrayList<>();
        for (Setting setting : settings) {
            if (!unsaved.contains(setting)) continue;
            String now = setting.textValue();
            String before = loggedValues.get(setting.key);
            if (now.equals(before)) continue;
            loggedValues.put(setting.key, now);
            changes.add(textName(setting) + ": " + before + " -> " + now + "  (" + source + ")");
        }
        boolean logOn = activityLog == null || activityLog.value;
        if (logOn || ActivityLog.isEnabled(this)) {
            ActivityLog.setEnabled(true);
            ActivityLog.add(this, "SETTING", changes);
        }
        ActivityLog.setEnabled(logOn);
        changeSource = null;
        boolean profileChanged = false;
        for (Setting setting : unsaved) profileChanged |= setting.key.startsWith("pref_profile_");
        unsaved.clear();
        if (profileChanged) Leaderboard.syncProfile(this, false, null, null);
    }

    private void onUserChange(Setting setting) {
        if (setting == sceneSetting) {
            feel().play(Feel.TICK);
            sceneNow = sceneSetting.value;
            previewView.showScene(sceneNow);
            return;
        }
        if (setting.key.equals(PREF_CALM)) Flap.calm = flag(PREF_CALM);
        String extra = null;
        if (setting == weather && weather.value == WEATHER_STORM && !screenShake.value) {
            screenShake.value = true;
            show(screenShake);
            scheduleSave(screenShake);
            extra = "screen shake turned on for thunder";
        }
        if (setting.key.equals(PREF_LIGHTS) && flag(PREF_LIGHTS) && !screenShake.value) {
            screenShake.value = true;
            show(screenShake);
            scheduleSave(screenShake);
            extra = "screen shake turned on too";
        }
        if (setting == drunkMode && drunkMode.value && drunkStrength.value <= 0f) {
            drunkStrength.value = 1f;
            show(drunkStrength);
            scheduleSave(drunkStrength);
        }
        if (setting == activityLog && !activityLog.value) {
            extra = "not recommended";
            announce("Activity log off. Bug reports won't show what happened", "Turn on", v -> {
                activityLog.value = true;
                show(activityLog);
                scheduleSave(activityLog);
                showCaption("Activity log: on");
            });
        }
        syncFeel();
        if (!(setting instanceof NumberSetting)) feelChange(setting);
        if (setting == movingPipes && movingPipes.value) {
            extra = "sample shown, starts at score " + Math.round(number(PREF_PIPE_MOVE_TIER_1_SCORE));
        }

        scheduleSave(setting);
        remember(setting);
        refreshDependencies(true, false);
        pushPreview();
        playDemo(setting);
        if (setting.key.equals(PREF_TEXT_SIZE)) resize();

        String note = extra != null ? extra : setting.note;
        showCaption(setting.label + ": " + setting.describe() + (note != null ? " (" + note + ")" : ""));
    }

    private boolean previewQueued;
    private Setting slid;

    private void onUserSlide(Setting setting) {
        slid = setting;
        scheduleSave(setting);
        if (!previewQueued) {
            previewQueued = true;
            root.postOnAnimation(() -> {
                previewQueued = false;
                pushPreview();
            });
        }
        playDemo(setting);
        showCaption(setting.label + ": " + setting.describe() + (setting.note != null ? " (" + setting.note + ")" : ""));
    }

    private void settle() {
        if (slid == null) return;
        remember(slid);
        slid = null;
        syncFeel();
        refreshDependencies(true, false);
        pushPreview();
    }

    private void resize() {
        textScale = textScales[Math.max(0, Math.min(2, option(PREF_TEXT_SIZE)))];
        for (Spec spec : allSpecs) for (Row row : spec.rows) row.stale();
        PageView from = showing;
        int at = from == null ? 0 : from.getScrollY();
        stack.removeAllViews();
        showing = null;
        for (Page page : pageList) {
            if (page == null || page.view == null) continue;
            for (Spec spec : allSpecs) for (int i = spec.rows.size() - 1; i >= 0; i--) if (inside(spec.rows.get(i), page.view)) spec.rows.remove(i);
            page.view = null;
        }
        changedRows.clear();
        foundRows.clear();
        searchPage = null;
        lastTile = null;
        buildHome();
        int back = currentPage;
        if (back == HOME || searching) {
            goHome(0);
            return;
        }
        openPage(back, 0, null);
        final PageView now = showing;
        now.post(() -> now.scrollTo(0, at));
    }

    private void playDemo(Setting setting) {
        String key = setting.key;
        if (key.equals(PREF_SCREEN_SHAKE_ENABLED) || key.equals(PREF_SCREEN_SHAKE_STRENGTH)) {
            previewView.demo(SettingsPreviewView.DEMO_SHAKE);
        } else if (key.equals(PREF_GAMEOVER_OPACITY)) {
            previewView.demo(SettingsPreviewView.DEMO_DIM);
        } else if (key.equals(PREF_BIRD_HITBOX) || key.equals(PREF_BIRD_SIZE) || key.equals(PREF_HITBOX_SHAPE)) {
            previewView.demo(SettingsPreviewView.DEMO_HITBOX);
        } else if (key.equals(PREF_LIGHT_FLASH)) {
            previewView.demo(SettingsPreviewView.DEMO_FLASH);
        } else if (key.equals(PREF_LIGHTNING_SCORES)) {
            previewView.demo(SettingsPreviewView.DEMO_STRIKE);
        } else if (key.equals(PREF_MEGA_STRIKE_SCORE)) {
            previewView.demo(SettingsPreviewView.DEMO_MEGA_STRIKE);
        } else if (key.equals(PREF_MOVING_PIPES_ENABLED) || key.equals(PREF_PIPE_MOVE_TIER_1_SCORE)) {
            previewView.demo(SettingsPreviewView.DEMO_MOVING_PIPES);
        } else if (key.equals(PREF_CRASH_FLASH_ENABLED) || key.equals(PREF_CRASH_FLASH_COLOR)
                || key.equals(PREF_CRASH_FLASH_STRENGTH) || key.equals(PREF_CRASH_FLASH_LENGTH)
                || key.equals(PREF_CRASH_FLASH_FADE)) {
            previewView.demo(SettingsPreviewView.DEMO_CRASH_FLASH);
        } else if (key.equals(PREF_PIPE_MOVE_TIER_2_SCORE)) {
            previewView.demo(SettingsPreviewView.DEMO_FAST_PIPES);
        }
    }

    private void pushPreview() {
        PreviewConfig config = previewView.config;
        config.birdColor = option(PREF_BIRD_COLOR);
        config.birdHue = Math.round(number(PREF_BIRD_HUE));
        config.extraLives = Math.round(number(PREF_EXTRA_LIVES));
        config.speedRamp = Math.round(number(PREF_SPEED_RAMP));
        config.gapShrink = Math.round(number(PREF_GAP_SHRINK));
        config.pauseButton = flag(PREF_PAUSE_BUTTON_ENABLED);
        config.rainbowBird = flag(PREF_RAINBOW_BIRD_ENABLED);
        config.birdTrail = flag(PREF_BIRD_TRAIL_ENABLED);
        config.wingAnimation = flag(PREF_WING_ANIMATION_ENABLED);
        config.keepFlapping = flag(PREF_INFINITE_FLAP_ENABLED);
        config.ghostBird = flag(PREF_GHOST_MODE_ENABLED);
        config.birdSize = number(PREF_BIRD_SIZE);
        config.birdHitbox = number(PREF_BIRD_HITBOX);
        config.dayNight = flag(PREF_DYNAMIC_DAY_NIGHT_ENABLED);
        config.background = option(PREF_BACKGROUND);
        config.bgScroll = number(PREF_BG_SCROLL_SPEED);
        config.groundScroll = number(PREF_GROUND_SCROLL_SPEED);
        config.weather = option(PREF_WEATHER_EFFECT);
        config.pipeColor = option(PREF_PIPE_COLOR);
        config.randomPipeColors = flag(PREF_RANDOM_PIPE_COLORS_ENABLED);
        config.pipeWidth = number(PREF_PIPE_WIDTH);
        config.pipeGap = number(PREF_PIPE_GAP);
        config.pipeSpacing = number(PREF_PIPE_SPACING);
        config.pipeVariation = number(PREF_PIPE_VARIATION);
        config.movingPipes = flag(PREF_MOVING_PIPES_ENABLED);
        config.crashFlash = flag(PREF_CRASH_FLASH_ENABLED);
        config.crashFlashColor = option(PREF_CRASH_FLASH_COLOR);
        config.crashFlashStrength = Math.round(number(PREF_CRASH_FLASH_STRENGTH));
        config.crashFlashLength = Math.round(number(PREF_CRASH_FLASH_LENGTH));
        config.fixedStep = flag(PREF_FIXED_STEP_ENABLED);
        config.maxFallSpeed = number(PREF_MAX_FALL_SPEED);
        config.ceiling = flag(PREF_CEILING_ENABLED);
        config.birdTilt = flag(PREF_BIRD_TILT_ENABLED);
        config.maxTiltUp = Math.round(number(PREF_MAX_TILT_UP));
        config.maxTiltDown = Math.round(number(PREF_MAX_TILT_DOWN));
        config.tiltSpeed = number(PREF_TILT_SPEED);
        config.scorePoint = option(PREF_SCORE_POINT);
        config.pixelSteps = flag(PREF_PIXEL_STEPS_ENABLED);
        config.tiltStyle = option(PREF_TILT_STYLE);
        config.hitboxShape = option(PREF_HITBOX_SHAPE);
        config.gapPlacement = option(PREF_GAP_PLACEMENT);
        config.crashFlashFade = option(PREF_CRASH_FLASH_FADE);
        config.birdPosition = Math.round(number(PREF_BIRD_POSITION));
        config.wingSpeed = number(PREF_WING_SPEED);
        config.dayNightLength = Math.round(number(PREF_DAY_NIGHT_LENGTH));
        config.showHitboxes = flag(PREF_SHOW_HITBOXES);
        config.rampTopSpeed = number(PREF_RAMP_TOP_SPEED);
        config.rampMinGap = Math.round(number(PREF_RAMP_MIN_GAP));
        config.moveTier1 = Math.round(number(PREF_PIPE_MOVE_TIER_1_SCORE));
        config.moveTier2 = Math.round(number(PREF_PIPE_MOVE_TIER_2_SCORE));
        config.goldenPipes = flag(PREF_GOLDEN_PIPE_ENABLED);
        config.goldenChance = Math.round(number(PREF_GOLDEN_PIPE_CHANCE));
        config.goldenBonus = Math.round(number(PREF_GOLDEN_PIPE_BONUS));
        config.gravity = number(PREF_GRAVITY);
        config.jump = number(PREF_JUMP_STRENGTH);
        config.hangDelay = number(PREF_BIRD_HANG_DELAY);
        config.gameSpeed = number(PREF_GAME_SPEED);
        config.speedVariation = number(PREF_PIPE_SPEED_VARIATION);
        config.scoreMultiplier = Math.round(number(PREF_SCORE_MULTIPLIER));
        config.screenShake = flag(PREF_SCREEN_SHAKE_ENABLED);
        config.shakeStrength = number(PREF_SCREEN_SHAKE_STRENGTH);
        config.motionBlur = flag(PREF_MOTION_BLUR_ENABLED);
        config.blurStrength = number(PREF_MOTION_BLUR_STRENGTH);
        config.gameOverOpacity = Math.round(number(PREF_GAMEOVER_OPACITY));
        config.jetpack = flag(PREF_JETPACK_MODE_ENABLED);
        config.drunk = flag(PREF_DRUNK_MODE_ENABLED);
        config.drunkStrength = number(PREF_DRUNK_MODE_STRENGTH);
        config.upsideDown = flag(PREF_UPSIDE_DOWN_ENABLED);
        config.reversePipes = flag(PREF_REVERSE_PIPES_ENABLED);
        config.hideSettingsIcon = flag(PREF_HIDE_SETTINGS_ICON);
        previewView.lightLook.read(snapshot());
        syncLight();
        previewView.onConfigChanged();
    }

    private void afterBulkChange() {
        resolveAllKeyConflicts(null);
        syncAllViews();
        unsaved.addAll(settings);
        flushSave();
        refreshDependencies(true, false);
        pushPreview();
        refreshHome();
        if (currentPage == P_CHANGED && !searching) openPage(P_CHANGED, 0, null);
    }

    private void applyBulkChange(Runnable change, final String message) {
        flushSave();
        final Map<String, Object> before = snapshot();
        changeSource = message;
        change.run();
        for (Setting setting : settings) {
            if ((setting.key.startsWith("pref_profile_") || setting.key.startsWith("pref_reset_") || setting.key.equals(PREF_CALM) || setting.key.equals(PREF_TEXT_SIZE)) && before.get(setting.key) != null) setting.restore(before.get(setting.key));
        }
        afterBulkChange();
        announce(message, "Undo", v -> {
            flushSave();
            changeSource = "undo of: " + message;
            restore(before);
            afterBulkChange();
            announce("Undone", null, null);
        });
    }

    private static final int RESET_FIRST = 0, RESET_STANDARD = 1, RESET_MINE = 2, RESET_SLOT = 9;

    static void keepFirstChoices(SharedPreferences prefs) {
        Map<String, ?> all = prefs.getAll();
        if (all.containsKey(FIRST_KEPT) || !Boolean.TRUE.equals(all.get(KEY_PHYSICS_CHOSEN))) return;
        int same = 0, total = 0;
        for (Object[] entry : CLASSIC_VALUES) {
            Object now = all.get((String) entry[1]);
            total++;
            if (now == null) continue;
            if (entry[2] instanceof Boolean ? entry[2].equals(now)
                    : now instanceof Number && Math.abs(((Number) now).floatValue() - ((Number) entry[2]).floatValue()) < 0.01f) same++;
        }
        boolean classic = same * 10 >= total * 8;
        prefs.edit().putBoolean(FIRST_KEPT, true).putBoolean(FIRST_CLASSIC, classic)
                .putBoolean(FIRST_ORIGINAL, classic && Boolean.FALSE.equals(all.get(PREF_SHOW_COINS)))
                .putBoolean(FIRST_BLUR, Boolean.TRUE.equals(all.get(PREF_MENU_BLUR)))
                .putBoolean(FIRST_LIGHTS, Boolean.TRUE.equals(all.get(PREF_LIGHTS)))
                .putBoolean(FIRST_NO_ICON, Boolean.TRUE.equals(all.get(PREF_HIDE_SETTINGS_ICON))).apply();
    }

    private boolean first(String key) {
        return Boolean.TRUE.equals(prefs.getAll().get(key));
    }

    private int resetTarget() {
        int target = resetTo == null ? RESET_FIRST : resetTo.value;
        return target == RESET_MINE && profile(RESET_SLOT).getAll().isEmpty() ? RESET_FIRST : target;
    }

    private String resetSummary() {
        int target = resetTarget();
        if (target == RESET_STANDARD) return "The game's own defaults";
        if (target == RESET_MINE) return "The setup you kept";
        if (!first(FIRST_KEPT)) return "What you picked when you first opened the game";
        return (first(FIRST_ORIGINAL) ? "Original style" : first(FIRST_CLASSIC) ? "Classic physics" : "Default physics")
                + ", " + (first(FIRST_LIGHTS) ? "enhanced" : "regular") + " graphics, blur " + (first(FIRST_BLUR) ? "on" : "off")
                + ", settings button " + (first(FIRST_NO_ICON) ? "hidden" : "shown");
    }

    private void hideExtras() {
        setFlag(PREF_SHOW_COINS, false);
        setFlag(PREF_SHOW_VERSUS, false);
        setFlag(PREF_EXTRA_SOUNDS, false);
        setFlag(PREF_BOARD_STYLES, false);
        setFlag(PREF_SHOW_UNLOCKS, false);
        setFlag(PREF_HOME_BUTTON, false);
    }

    private void applyOriginal() {
        applyClassicFeel();
        hideExtras();
        setFlag(PREF_SCENERY, false);
        setFlag(PREF_SCENERY_MAPS, false);
        setFlag(PREF_LIGHTS, false);
    }

    private void applyReset() {
        int target = resetTarget();
        boolean graphics = flag(PREF_RESET_KEEP_GRAPHICS), controls = flag(PREF_RESET_KEEP_CONTROLS);
        Map<String, Object> kept = new HashMap<>();
        for (Setting setting : settings) {
            String key = setting.key;
            boolean looks = key.equals(PREF_LIGHTS) || key.startsWith("pref_light_") || key.equals(PREF_MENU_BLUR);
            boolean hands = key.equals(PREF_SOUND_ENABLED) || key.equals(PREF_SOUND_VOLUME) || key.equals(PREF_WEATHER_VOLUME) || key.startsWith("pref_haptic_")
                    || key.equals(PREF_KEYBOARD_ENABLED) || key.equals(PREF_RIGHT_CLICK_PAUSES) || key.equals(PREF_HIDE_CURSOR) || setting instanceof KeySetting;
            if (looks && graphics || hands && controls || key.startsWith("pref_profile_")) kept.put(key, setting.capture());
            setting.reset();
        }
        if (target == RESET_MINE) {
            readAll(profile(RESET_SLOT).getAll());
        } else if (target == RESET_FIRST && first(FIRST_KEPT)) {
            if (first(FIRST_CLASSIC)) for (Object[] entry : CLASSIC_VALUES) setClassicValue((String) entry[1], entry[2]);
            if (first(FIRST_ORIGINAL)) hideExtras();
            setFlag(PREF_MENU_BLUR, first(FIRST_BLUR));
            setFlag(PREF_SCENERY, first(FIRST_SCENE));
            setFlag(PREF_SCENERY_MAPS, first(FIRST_SCENE));
            setFlag(PREF_HIDE_SETTINGS_ICON, first(FIRST_NO_ICON));
            boolean lights = first(FIRST_LIGHTS) && lightsFit(this);
            setFlag(PREF_LIGHTS, lights);
            if (lights) setFlag(PREF_SCREEN_SHAKE_ENABLED, true);
        }
        restore(kept);
    }

    private void confirmReset() {
        confirm("Reset to defaults", resetSummary() + ".\n\nEvery setting goes back to this. Saved setups, your high score and your items are kept. You can change what reset goes back to in Save and reset.", "Reset",
                () -> applyBulkChange(this::applyReset, "Settings reset to defaults"));
    }

    private void keepReset() {
        flushSave();
        SharedPreferences.Editor editor = profile(RESET_SLOT).edit();
        editor.clear();
        for (Setting setting : settings) setting.write(editor);
        editor.apply();
        resetTo.value = RESET_MINE;
        show(resetTo);
        scheduleSave(resetTo);
        refreshReset();
        ActivityLog.add(this, "FILE", "Current settings kept for reset");
        announce("Reset now goes back to this setup", null, null);
    }

    private int storedHighScore() {
        Object stored = prefs.getAll().get(KEY_HIGH_SCORE);
        return stored instanceof Integer ? (Integer) stored : 0;
    }

    private String highScoreStatus() {
        int shown = storedHighScore();
        int earned = earnedHighScore(prefs);
        String assists = highScoreAssists(prefs);
        StringBuilder text = new StringBuilder("Current high score: ").append(shown);
        if (!highScoreSealIntact(prefs)) {
            text.append("\nThe saved record was changed outside the game, so this score can't be trusted");
        } else if (shown != earned) {
            text.append("\nChanged by hand. Best earned by playing: ").append(earned);
        } else if (!assists.isEmpty()) {
            text.append("\nSet with ").append(assists);
        } else if (shown > 0) {
            text.append(" \u00B7 earned by playing");
        }
        return text.toString();
    }

    private ExecutorService replayHeroWorker;
    private int replayHeroToken;

    private void refreshReplayHero() {
        if (isFinishing()) return;
        Map<String, ?> all = prefs.getAll();
        Object keepValue = all.get(PREF_REPLAY_KEEP);
        final int keep = replayKeep(keepValue instanceof Integer ? (Integer) keepValue : DEFAULT_REPLAY_KEEP);
        Object enabled = all.get(PREF_REPLAY_ENABLED);
        final boolean recording = enabled instanceof Boolean ? (Boolean) enabled : DEFAULT_REPLAY_ENABLED;
        final File dir = new File(getFilesDir(), GameView.FILM_DIR);
        final int token = ++replayHeroToken;
        if (replayHeroWorker == null) {
            replayHeroWorker = Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "ReplayCard");
                thread.setPriority(Thread.MIN_PRIORITY);
                return thread;
            });
        }
        try {
            replayHeroWorker.execute(() -> {
                List<File> films = GameView.newestFilms(dir, keep);
                GameView.Film info = null;
                File newest = null;
                for (File file : films) {
                    try {
                        info = GameView.Film.readInfo(file);
                        newest = file;
                        break;
                    } catch (IOException e) {
                        info = null;
                    }
                }
                final GameView.Film latest = info;
                final int count = films.size();
                final Bitmap still = newest != null ? GameView.snapshot(SettingsActivity.this, newest) : null;
                runOnUiThread(() -> showReplayHero(token, latest, count, still, recording));
            });
        } catch (RejectedExecutionException ignored) {
        }
    }

    private String replayWhen(long time) {
        java.util.Date date = new java.util.Date(time);
        String clock = android.text.format.DateFormat.getTimeFormat(this).format(date);
        if (android.text.format.DateUtils.isToday(time)) return "today " + clock;
        if (android.text.format.DateUtils.isToday(time + android.text.format.DateUtils.DAY_IN_MILLIS)) return "yesterday " + clock;
        return android.text.format.DateFormat.getMediumDateFormat(this).format(date) + " " + clock;
    }

    private void openReplays() {
        Intent replays = new Intent();
        replays.setClassName(getPackageName(), SettingsActivity.class.getPackage().getName() + ".ReplayActivity");
        try {
            startActivity(replays);
        } catch (RuntimeException e) {
            announce("Replays aren't available in this build", null, null);
        }
    }

    private boolean isPersonal(Setting setting) {
        String key = setting.key;
        return key.startsWith("pref_reset_") || key.equals(PREF_SOUND_ENABLED) || key.equals(PREF_HAPTIC_FEEDBACK_ENABLED) || key.startsWith("pref_haptic_")
                || key.equals(PREF_HIDE_SETTINGS_ICON) || key.equals(PREF_PAUSE_BUTTON_ENABLED)
                || key.equals(PREF_SHOW_TAP_GUIDE) || key.equals(PREF_SHOW_GET_READY) || key.equals(PREF_SHOW_SCORE)
                || key.equals(PREF_AUTO_PAUSE_ENABLED) || key.equals(PREF_SOUND_VOLUME)
                || key.equals(PREF_WEATHER_VOLUME) || key.equals(PREF_SHOW_FPS) || key.equals(PREF_MENU_BLUR) || key.equals(PREF_LIGHTS) || key.startsWith("pref_light_") || key.equals(PREF_SHOW_HITBOXES)
                || key.equals(PREF_CLASSIC_MENU_ENABLED) || key.equals(PREF_HOME_BUTTON) || key.equals(PREF_KEYBOARD_ENABLED)
                || key.equals(PREF_RIGHT_CLICK_PAUSES) || key.equals(PREF_HIDE_CURSOR) || key.startsWith("pref_replay_")
                || key.equals(PREF_SHOW_COINS) || key.equals(PREF_SHOW_VERSUS) || key.equals(PREF_EXTRA_SOUNDS) || key.equals(PREF_BOARD_STYLES) || key.equals(PREF_SHOW_UNLOCKS)
                || setting instanceof KeySetting;
    }

    private void setFlag(String key, boolean value) {
        ((ToggleSetting) settingsByKey.get(key)).value = value;
    }

    private void setNumber(String key, float value) {
        NumberSetting setting = (NumberSetting) settingsByKey.get(key);
        setting.value = setting.sanitize(value);
    }

    private void setOption(String key, int value) {
        ((ChoiceSetting) settingsByKey.get(key)).value = value;
    }

    private static final Object[][] CLASSIC_VALUES = {
            {"Flight", PREF_GRAVITY, CLASSIC_GRAVITY},
            {"Flight", PREF_JUMP_STRENGTH, CLASSIC_FLAP},
            {"Flight", PREF_MAX_FALL_SPEED, CLASSIC_MAX_FALL_SPEED},
            {"Flight", PREF_CEILING_ENABLED, false},
            {"Flight", PREF_FLAP_LIMIT_ENABLED, true},
            {"Flight", PREF_CRASH_GRAVITY, 1f},
            {"Pipes", PREF_GAME_SPEED, CLASSIC_SPEED},
            {"Pipes", PREF_PIPE_GAP, CLASSIC_GAP},
            {"Pipes", PREF_PIPE_SPACING, CLASSIC_SPACING},
            {"Pipes", PREF_GAP_PLACEMENT, GAP_PLACEMENT_CLASSIC},
            {"Pipes", PREF_MOVING_PIPES_ENABLED, false},
            {"Bird", PREF_HITBOX_SHAPE, HITBOX_SHAPE_SQUARE},
            {"Bird", PREF_BIRD_POSITION, (float) CLASSIC_BIRD_POSITION},
            {"Bird", PREF_START_HEIGHT, (float) CLASSIC_START_HEIGHT},
            {"Bird", PREF_WING_SPEED, CLASSIC_WING_SPEED},
            {"Bird", PREF_TILT_STYLE, TILT_STYLE_CLASSIC},
            {"Bird", PREF_MAX_TILT_UP, (float) CLASSIC_TILT_UP},
            {"Bird", PREF_MAX_TILT_DOWN, (float) CLASSIC_TILT_DOWN},
            {"Timing", PREF_ORIGINAL_MOTION_ENABLED, true},
            {"Timing", PREF_FIXED_STEP_ENABLED, false},
            {"Timing", PREF_PIXEL_STEPS_ENABLED, false},
            {"Look", PREF_BG_SCROLL_SPEED, 0f},
            {"Look", PREF_GAMEOVER_OPACITY, 0f},
            {"Look", PREF_SCREEN_SHAKE_ENABLED, false},
            {"Look", PREF_CRASH_FLASH_ENABLED, true},
            {"Look", PREF_CRASH_FLASH_LENGTH, (float) CLASSIC_FLASH_LENGTH},
            {"Look", PREF_CRASH_FLASH_FADE, FLASH_FADE_SHARP},
            {"Scoring", PREF_SCORE_POINT, SCORE_POINT_CLASSIC},
    };

    private static final Set<String> CLASSIC_WHOLE = new HashSet<>(Arrays.asList(PREF_BIRD_POSITION, PREF_START_HEIGHT,
            PREF_MAX_TILT_UP, PREF_MAX_TILT_DOWN, PREF_CRASH_FLASH_LENGTH, PREF_GAMEOVER_OPACITY));

    static boolean lightsFit(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return false;
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        return manager == null || manager.getDeviceConfigurationInfo() == null || manager.getDeviceConfigurationInfo().reqGlEsVersion >= 0x20000;
    }

    static boolean lightsOn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Object on = prefs.getAll().get(PREF_LIGHTS);
        return (on instanceof Boolean ? (Boolean) on : DEFAULT_LIGHTS) && lightsFit(context);
    }

    static void writeClassicFeel(SharedPreferences.Editor editor) {
        for (Object[] entry : CLASSIC_VALUES) {
            String key = (String) entry[1];
            Object value = entry[2];
            if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (CLASSIC_WHOLE.contains(key)) editor.putInt(key, Math.round((Float) value));
            else editor.putFloat(key, (Float) value);
        }
    }

    private void setClassicValue(String key, Object value) {
        if (value instanceof Boolean) setFlag(key, (Boolean) value);
        else if (value instanceof Float) setNumber(key, (Float) value);
        else setOption(key, (Integer) value);
    }

    private void applyClassicFeel() {
        for (Setting setting : settings) {
            if (!isPersonal(setting)) setting.reset();
        }
        for (Object[] entry : CLASSIC_VALUES) setClassicValue((String) entry[1], entry[2]);
    }

    private void applyStandardFeel() {
        for (Object[] entry : CLASSIC_VALUES) {
            Setting setting = settingsByKey.get(entry[1]);
            if (setting != null) setting.reset();
        }
    }

    private void show(Setting setting) {
        setting.row.sync(true);
    }

    private String exportJson() {
        flushSave();
        try {
            JSONObject values = new JSONObject();
            for (Setting setting : settings) setting.export(values);
            JSONObject file = new JSONObject();
            file.put("format", EXPORT_FORMAT);
            file.put("version", EXPORT_VERSION);
            file.put("exported", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
            file.put("settings", values);
            return file.toString(2);
        } catch (JSONException e) {
            return null;
        }
    }

    private Map<String, Object> parseSettings(CharSequence text) {
        if (text == null) return null;
        String raw = text.toString();
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) return null;
        JSONObject root;
        try {
            root = new JSONObject(raw.substring(start, end + 1));
        } catch (JSONException e) {
            return null;
        }
        JSONObject values = root.optJSONObject("settings");
        if (values == null) values = root;
        Map<String, Object> found = new HashMap<>();
        for (Setting setting : settings) {
            Object value = values.opt(setting.key);
            if (value != null && setting.accepts(value)) found.put(setting.key, value);
        }
        return found.isEmpty() ? null : found;
    }

    private void applyImport(CharSequence text) {
        final Map<String, Object> imported = parseSettings(text);
        if (imported == null) {
            TextImport fromText = parseSettingsText(text);
            if (!fromText.values.isEmpty() || !fromText.hidden.isEmpty()) {
                applySettingsText(text, false);
                return;
            }
            ActivityLog.add(this, "FILE", "Import refused: not a settings file");
            announce("That is not a Flappy Bird settings file", null, null);
            return;
        }
        ActivityLog.add(this, "FILE", "Imported a .json settings file with " + imported.size() + " settings");
        applyBulkChange(() -> {
            Map<String, Object> merged = snapshot();
            merged.putAll(imported);
            readAll(merged);
        }, imported.size() + " settings imported");
    }

    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "flappy-settings-" + day + ".json");
        launchPicker(intent, REQUEST_EXPORT);
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
        launchPicker(intent, REQUEST_IMPORT);
    }

    private void launchPicker(Intent intent, int requestCode) {
        try {
            startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            announce("No file picker is available on this device", null, null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_EXPORT && requestCode != REQUEST_IMPORT && requestCode != REQUEST_EXPORT_LOG) return;
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == REQUEST_EXPORT_LOG) writeLogExport(data.getData());
        else if (requestCode == REQUEST_EXPORT) writeExport(data.getData());
        else readImport(data.getData());
    }

    private OutputStream openForWriting(Uri uri) throws IOException {
        OutputStream out;
        try {
            out = getContentResolver().openOutputStream(uri, "wt");
        } catch (FileNotFoundException | IllegalArgumentException e) {
            out = getContentResolver().openOutputStream(uri);
        }
        if (out == null) throw new IOException("No output stream");
        return out;
    }

    private void writeExport(Uri uri) {
        String json = exportJson();
        if (json == null) {
            announce("Could not create the settings file", null, null);
            return;
        }
        try (OutputStream out = openForWriting(uri)) {
            out.write(json.getBytes("UTF-8"));
            ActivityLog.add(this, "FILE", "Settings exported to a file");
            announce("Settings exported", null, null);
        } catch (IOException | SecurityException e) {
            announce("Could not save the file", null, null);
        }
    }

    private void readImport(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("No input stream");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                bytes.write(buffer, 0, read);
                if (bytes.size() > MAX_IMPORT_BYTES) {
                    announce("That file is too big to be a settings file", null, null);
                    return;
                }
            }
            applyImport(bytes.toString("UTF-8"));
        } catch (IOException | SecurityException e) {
            announce("Could not read that file", null, null);
        }
    }

    private interface Fact {
        String get() throws Exception;
    }

    private static void fact(StringBuilder out, String label, Fact fact) {
        String value;
        try {
            value = fact.get();
        } catch (Throwable e) {
            value = "unavailable";
        }
        if (value != null) out.append(label).append(": ").append(value).append('\n');
    }

    private String logReport() {
        flushSave();
        final String log = ActivityLog.read(this);
        int entries = 0;
        for (int i = 0; i < log.length(); i++) {
            if (log.charAt(i) == '\n' && i + 1 < log.length() && log.charAt(i + 1) != ' ') entries++;
        }
        if (!log.isEmpty()) entries++;
        final int entryCount = entries;
        StringBuilder out = new StringBuilder("Flappy Bird activity log\n");
        out.append("Exported: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(new Date())).append('\n');
        out.append("\n----- App -----\n");
        fact(out, "Version", () -> appVersion(this));
        fact(out, "Package", this::getPackageName);
        fact(out, "Installed / updated", () -> {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            SimpleDateFormat day = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            return day.format(new Date(info.firstInstallTime)) + " / " + day.format(new Date(info.lastUpdateTime));
        });
        fact(out, "Install ID", () -> {
            long salt = installSalt(prefs);
            return String.format(Locale.US, "%08x", (int) (salt ^ (salt >>> 32)));
        });
        fact(out, "High score", () -> highScoreStatus().replace("\n", ". "));
        fact(out, "Activity log", () -> (activityLog == null || activityLog.value ? "on" : "OFF")
                + ", " + entryCount + " entries, " + (ActivityLog.size(this) / 1024) + " KB");
        out.append("\n----- Device -----\n");
        fact(out, "Android", () -> Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + (Build.VERSION.SDK_INT >= 23 ? ", security patch " + Build.VERSION.SECURITY_PATCH : ""));
        fact(out, "Model", () -> Build.MANUFACTURER + " " + Build.MODEL);
        fact(out, "Brand / device / product", () -> Build.BRAND + " / " + Build.DEVICE + " / " + Build.PRODUCT);
        fact(out, "Hardware", () -> Build.HARDWARE + ", " + Runtime.getRuntime().availableProcessors() + " cores");
        fact(out, "CPU types", () -> java.util.Arrays.toString(Build.SUPPORTED_ABIS));
        fact(out, "Build", () -> Build.FINGERPRINT);
        fact(out, "Memory", () -> {
            ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (manager == null) return "unavailable";
            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(memory);
            return (memory.availMem >> 20) + " MB free of " + (memory.totalMem >> 20) + " MB"
                    + (memory.lowMemory ? " (low now)" : "") + ", app limit " + manager.getMemoryClass() + " MB"
                    + (manager.isLowRamDevice() ? ", low-RAM device" : "");
        });
        fact(out, "App memory in use", () -> {
            Runtime runtime = Runtime.getRuntime();
            return ((runtime.totalMemory() - runtime.freeMemory()) >> 20) + " MB of " + (runtime.maxMemory() >> 20) + " MB";
        });
        fact(out, "Free storage", () -> (getFilesDir().getUsableSpace() >> 20) + " MB");
        fact(out, "Battery saver", () -> {
            PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
            return power == null ? "unknown" : power.isPowerSaveMode() ? "on" : "off";
        });
        out.append("\n----- Screen and input -----\n");
        fact(out, "Screen", () -> {
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            String text = metrics.widthPixels + " x " + metrics.heightPixels + " px, " + metrics.densityDpi + " dpi ("
                    + metrics.density + "x)";
            android.view.Display display = getWindow().getDecorView().getDisplay();
            if (display != null) text += ", " + Math.round(display.getRefreshRate()) + " Hz";
            return text;
        });
        fact(out, "Layout", () -> {
            Configuration config = getResources().getConfiguration();
            return (config.orientation == Configuration.ORIENTATION_LANDSCAPE ? "landscape" : "portrait")
                    + ", " + config.screenWidthDp + " x " + config.screenHeightDp + " dp, font scale " + config.fontScale
                    + ((config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES ? ", dark theme" : ", light theme");
        });
        fact(out, "Input", () -> {
            Configuration config = getResources().getConfiguration();
            return (config.touchscreen == Configuration.TOUCHSCREEN_NOTOUCH ? "no touch screen" : "touch screen")
                    + (config.keyboard == Configuration.KEYBOARD_QWERTY ? ", hardware keyboard" : "")
                    + (config.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO ? " (open)" : "");
        });
        fact(out, "Language / time zone", () -> Locale.getDefault() + " / " + TimeZone.getDefault().getID());
        out.append('\n');
        out.append("===== Current settings =====\n");
        out.append(withoutNotes(buildSettingsText())).append('\n');
        out.append("===== Log =====\n");
        out.append(log.isEmpty() ? "(empty)\n" : log);
        return out.toString();
    }

    private void startLogExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "flappy-bird-log-" + day + ".txt");
        launchPicker(intent, REQUEST_EXPORT_LOG);
    }

    private void writeLogExport(Uri uri) {
        String report = logReport();
        try (OutputStream out = openForWriting(uri)) {
            out.write(report.getBytes("UTF-8"));
            ActivityLog.add(this, "FILE", "Activity log exported");
            announce("Activity log exported", null, null);
        } catch (IOException | SecurityException e) {
            announce("Could not save the file", null, null);
        }
    }

    private void shareLog() {
        String report = logReport();
        if (report.length() > LOG_SHARE_CHARS) {
            int cut = report.indexOf("===== Log =====");
            String head = cut > 0 ? report.substring(0, cut) : "";
            String tail = report.substring(report.length() - Math.max(0, LOG_SHARE_CHARS - head.length()));
            report = head + "===== Log (latest part only, export the file for everything) =====\n" + tail.substring(Math.max(0, tail.indexOf('\n') + 1));
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Flappy Bird activity log");
        send.putExtra(Intent.EXTRA_TEXT, report);
        try {
            startActivity(Intent.createChooser(send, "Share activity log"));
            ActivityLog.add(this, "FILE", "Activity log shared");
        } catch (ActivityNotFoundException e) {
            announce("No app can share text on this device", null, null);
        }
    }

    private void shareSettings() {
        String json = exportJson();
        if (json == null) return;
        ActivityLog.add(this, "FILE", "Settings shared as text");
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Flappy Bird settings");
        send.putExtra(Intent.EXTRA_TEXT, json);
        try {
            startActivity(Intent.createChooser(send, "Share settings"));
        } catch (ActivityNotFoundException e) {
            announce("No app can share text on this device", null, null);
        }
    }

    private void pasteSettings() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = clipboard != null ? clipboard.getPrimaryClip() : null;
        if (clip == null || clip.getItemCount() == 0) {
            announce("Copy a shared settings text first", null, null);
            return;
        }
        ActivityLog.add(this, "FILE", "Settings pasted from the clipboard");
        applyImport(clip.getItemAt(0).coerceToText(this));
    }

    private SharedPreferences profile(int slot) {
        return getSharedPreferences(PROFILE_PREFS_PREFIX + slot, MODE_PRIVATE);
    }

    private void onSaveSlot(final int slot) {
        if (profile(slot).getAll().isEmpty()) {
            writeSlot(slot);
            return;
        }
        confirm("Replace slot " + slot, "The setup saved in this slot will be overwritten.", "Replace", () -> writeSlot(slot));
    }

    private void writeSlot(int slot) {
        flushSave();
        SharedPreferences.Editor editor = profile(slot).edit();
        editor.clear();
        for (Setting setting : settings) setting.write(editor);
        editor.putLong(PROFILE_SAVED_AT, System.currentTimeMillis());
        editor.apply();
        ActivityLog.add(this, "FILE", "Current setup saved to slot " + slot);
        refreshSlots();
        announce("Saved to slot " + slot, null, null);
    }

    private void onLoadSlot(final int slot) {
        final Map<String, ?> stored = profile(slot).getAll();
        if (stored.isEmpty()) {
            announce("Slot " + slot + " is empty", null, null);
            return;
        }
        applyBulkChange(() -> {
            Map<String, Object> kept = new HashMap<>();
            for (Setting setting : settings) if (setting.key.startsWith("pref_profile_")) kept.put(setting.key, setting.capture());
            readAll(stored);
            restore(kept);
        }, "Slot " + slot + " loaded");
    }

    private void onClearSlot(final int slot) {
        confirm("Clear slot " + slot, "The setup saved in this slot will be deleted.", "Clear", () -> {
            profile(slot).edit().clear().apply();
            ActivityLog.add(this, "FILE", "Slot " + slot + " cleared");
            refreshSlots();
            announce("Slot " + slot + " cleared", null, null);
        });
    }

    private String textName(Setting setting) {
        String name = setting.key.startsWith("pref_") ? setting.key.substring(5) : setting.key;
        if (name.endsWith("_enabled")) name = name.substring(0, name.length() - 8);
        return name;
    }

    private static String nameKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.US).replace('-', '_').replace(' ', '_');
    }

    private Map<String, Setting> textLookup() {
        if (textNames != null) return textNames;
        Map<String, Setting> names = new HashMap<>();
        for (Setting setting : settings) {
            names.put(nameKey(setting.key), setting);
            if (setting.key.startsWith("pref_")) names.put(nameKey(setting.key.substring(5)), setting);
        }
        for (Setting setting : settings) {
            String name = nameKey(textName(setting));
            if (!names.containsKey(name)) names.put(name, setting);
        }
        textNames = names;
        return names;
    }

    private final class HiddenValue {
        final String key;
        final String name;
        final String label;
        final boolean flag;
        final int max;
        final Object fallback;

        HiddenValue(String key, String name, String label, boolean flag, int max, Object fallback) {
            this.key = key;
            this.name = name;
            this.label = label;
            this.flag = flag;
            this.max = max;
            this.fallback = fallback;
        }

        Object current() {
            Object stored = prefs.getAll().get(key);
            if (flag) return stored instanceof Boolean ? stored : fallback;
            return stored instanceof Integer ? Math.max(0, Math.min(max, (Integer) stored)) : fallback;
        }

        String textValue() {
            Object value = current();
            return flag ? ((Boolean) value ? "on" : "off") : String.valueOf(value);
        }

        String textHint() {
            return flag ? "on or off" : "0 to " + max;
        }

        Object parse(String text) {
            String word = compact(text);
            if (word.equals("default")) return fallback;
            if (flag) {
                if (word.equals("on") || word.equals("true") || word.equals("yes") || word.equals("1")) return Boolean.TRUE;
                if (word.equals("off") || word.equals("false") || word.equals("no") || word.equals("0")) return Boolean.FALSE;
                return null;
            }
            String trimmed = text.trim();
            if (!trimmed.matches("-?[0-9]{1,12}")) return null;
            long number = Long.parseLong(trimmed);
            return (int) Math.max(0, Math.min(max, number));
        }

        String limitNote(String text) {
            if (flag) return null;
            String trimmed = text.trim();
            if (!trimmed.matches("-?[0-9]{1,12}")) return null;
            long number = Long.parseLong(trimmed);
            if (number > max) return "can't go above " + max + ", so it was set to " + max;
            if (number < 0) return "can't go below 0, so it was set to 0";
            return null;
        }

        void write(SharedPreferences.Editor editor, Object value) {
            if (value == null) editor.remove(key);
            else if (flag) editor.putBoolean(key, (Boolean) value);
            else editor.putInt(key, (Integer) value);
        }
    }

    private List<HiddenValue> hiddenValues() {
        if (hiddenValues != null) return hiddenValues;
        List<HiddenValue> list = new ArrayList<>();
        list.add(new HiddenValue(KEY_HIGH_SCORE, "high_score", "High score (changing it here is recorded and shown in Save and reset)", false, MAX_SCORE_VALUE, 0));
        list.add(new HiddenValue(PREF_SETTINGS_DISCLAIMER_SHOWN, "settings_disclaimer_shown", "Settings disclaimer already seen", true, 0, Boolean.FALSE));
        list.add(new HiddenValue(PREF_TEXT_EDITOR_WARNED, "text_editor_warned", "Text editor warning already seen", true, 0, Boolean.FALSE));
        list.add(new HiddenValue(PREF_TEXT_EDITOR_NOTES, "text_editor_notes", "Show notes in this editor", true, 0, Boolean.TRUE));
        hiddenValues = list;
        return list;
    }

    private HiddenValue hiddenNamed(String name) {
        String wanted = nameKey(name);
        for (HiddenValue value : hiddenValues()) {
            if (nameKey(value.name).equals(wanted) || nameKey(value.key).equals(wanted)) return value;
        }
        return null;
    }

    private boolean notesShown() {
        return (Boolean) hiddenNamed("text_editor_notes").current();
    }

    private static boolean isNote(String line) {
        return line.trim().startsWith("#");
    }

    private static String settingName(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("[")) return null;
        int split = trimmed.indexOf('=');
        if (split < 0) split = trimmed.indexOf(':');
        return split > 0 ? nameKey(trimmed.substring(0, split)) : null;
    }

    private static String withoutNotes(String text) {
        StringBuilder out = new StringBuilder();
        for (String line : text.split("\\r\\n|\\r|\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || isNote(trimmed)) continue;
            if (trimmed.startsWith("[") && out.length() > 0) out.append('\n');
            out.append(line).append('\n');
        }
        return out.toString();
    }

    private String withNotes(String edited) {
        Map<String, String> typed = new HashMap<>();
        List<String> extra = new ArrayList<>();
        for (String line : edited.split("\\r\\n|\\r|\\n")) {
            String name = settingName(line);
            if (name != null && (textLookup().containsKey(name) || hiddenNamed(name) != null)) typed.put(name, line.trim());
            else if (!line.trim().isEmpty() && !isNote(line) && !line.trim().startsWith("[")) extra.add(line);
        }
        StringBuilder out = new StringBuilder();
        for (String line : buildSettingsText().split("\n")) {
            String name = settingName(line);
            String replacement = name != null ? typed.get(name) : null;
            out.append(replacement != null ? replacement : line).append('\n');
        }
        if (!extra.isEmpty()) {
            out.append("\n# These lines were not recognised\n");
            for (String line : extra) out.append(line).append('\n');
        }
        return out.toString();
    }

    private String buildSettingsText() {
        StringBuilder out = new StringBuilder(TEXT_HEADER);
        Set<Setting> written = new HashSet<>();
        for (Page page : pageList) {
            if (page.id == P_CLASSIC) continue;
            boolean pageWritten = false;
            for (Block block : page.blocks) {
                boolean blockWritten = false;
                for (Spec spec : block.specs) {
                    Setting setting = spec.setting;
                    if (setting == null || settingsByKey.get(setting.key) != setting) continue;
                    if (!pageWritten) {
                        out.append("\n[").append(page.title).append("]\n");
                        pageWritten = true;
                    }
                    if (!blockWritten && block.title != null) {
                        out.append("\n## ").append(block.title).append('\n');
                        blockWritten = true;
                    }
                    out.append("# ").append(setting.label).append(": ").append(setting.textHint()).append('\n');
                    out.append(textName(setting)).append(" = ").append(setting.textValue()).append('\n');
                    written.add(setting);
                }
            }
        }
        boolean otherWritten = false;
        for (Setting setting : settings) {
            if (written.contains(setting)) continue;
            if (!otherWritten) {
                out.append("\n[Other]\n");
                otherWritten = true;
            }
            out.append("# ").append(setting.label).append(": ").append(setting.textHint()).append('\n');
            out.append(textName(setting)).append(" = ").append(setting.textValue()).append('\n');
        }
        out.append("\n[Hidden]\n");
        out.append("# Values the game keeps behind the scenes. They are only changed from this editor.\n");
        for (HiddenValue value : hiddenValues()) {
            out.append("# ").append(value.label).append(": ").append(value.textHint()).append('\n');
            out.append(value.name).append(" = ").append(value.textValue()).append('\n');
        }
        return out.toString();
    }

    private final class TextImport {
        final Map<String, Object> values = new HashMap<>();
        final Map<HiddenValue, Object> hidden = new HashMap<>();
        final List<String> problems = new ArrayList<>();
    }

    private static String clip(String text) {
        return text.length() > 40 ? text.substring(0, 40) + "..." : text;
    }

    private TextImport parseSettingsText(CharSequence text) {
        TextImport result = new TextImport();
        if (text == null) return result;
        String raw = text.toString();
        if (raw.length() > MAX_TEXT_CHARS) {
            raw = raw.substring(0, MAX_TEXT_CHARS);
            result.problems.add("The text is very long, so only the start was read");
        }
        Map<String, Setting> lookup = textLookup();
        String[] lines = raw.split("\r\n|\r|\n");
        int count = Math.min(lines.length, MAX_TEXT_LINES);
        if (lines.length > MAX_TEXT_LINES) result.problems.add("Only the first " + MAX_TEXT_LINES + " lines were read");
        for (int i = 0; i < count; i++) {
            String line = lines[i].trim();
            int number = i + 1;
            if (line.isEmpty() || line.startsWith("#") || (line.startsWith("[") && line.endsWith("]"))) continue;
            if (line.length() > MAX_LINE_CHARS) {
                result.problems.add("Line " + number + " is too long");
                continue;
            }
            int split = line.indexOf('=');
            if (split < 0) split = line.indexOf(':');
            if (split <= 0) {
                result.problems.add("Line " + number + ": write it as name = value");
                continue;
            }
            String name = line.substring(0, split).trim();
            String value = line.substring(split + 1).trim();
            int note = value.indexOf(" #");
            if (note >= 0) value = value.substring(0, note).trim();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) value = value.substring(1, value.length() - 1).trim();
            Setting setting = lookup.get(nameKey(name));
            HiddenValue hidden = setting == null ? hiddenNamed(name) : null;
            if (hidden != null) {
                Object parsed = hidden.parse(value);
                if (parsed == null) {
                    result.problems.add("Line " + number + ": \"" + clip(value) + "\" can't be used for " + hidden.name + " (" + hidden.textHint() + ")");
                    continue;
                }
                String limited = hidden.limitNote(value);
                if (limited != null) result.problems.add("Line " + number + ": " + hidden.name + " " + limited);
                result.hidden.put(hidden, parsed);
                continue;
            }
            if (setting == null) {
                result.problems.add("Line " + number + ": there is no setting called \"" + clip(name) + "\"");
                continue;
            }
            Object parsed = nameKey(value).equals("default") ? setting.defaultObject() : setting.parseText(value);
            if (parsed == null) {
                result.problems.add("Line " + number + ": \"" + clip(value) + "\" can't be used for " + textName(setting) + " (" + setting.textHint() + ")");
                continue;
            }
            String limited = setting.limitNote(parsed);
            if (limited != null) result.problems.add("Line " + number + ": " + textName(setting) + " " + limited);
            result.values.put(setting.key, parsed);
        }
        return result;
    }

    private boolean looksLikeJson(CharSequence text) {
        if (text == null) return false;
        String trimmed = text.toString().trim();
        return trimmed.startsWith("{");
    }

    private void applySettingsText(final CharSequence text, final boolean fromEditor) {
        final TextImport parsed;
        if (looksLikeJson(text)) {
            parsed = new TextImport();
            Map<String, Object> json = parseSettings(text);
            if (json != null) parsed.values.putAll(json);
            else parsed.problems.add("The text starts like a .json settings file but could not be read");
        } else {
            parsed = parseSettingsText(text);
        }
        if (!fromEditor) parsed.hidden.clear();
        if (parsed.values.isEmpty() && parsed.hidden.isEmpty()) {
            if (parsed.problems.isEmpty()) parsed.problems.add("No settings were found in the text");
            showProblems("Nothing was changed", parsed.problems, fromEditor ? text : null);
            return;
        }
        flushSave();
        final String message;
        final Map<String, Object> before = snapshot();
        final Map<HiddenValue, Object> hiddenBefore = new HashMap<>();
        final Map<HiddenValue, Object> hiddenShown = new HashMap<>();
        Map<String, ?> stored = prefs.getAll();
        for (HiddenValue value : parsed.hidden.keySet()) {
            hiddenBefore.put(value, stored.get(value.key));
            hiddenShown.put(value, value.current());
        }
        changeSource = fromEditor ? "Edit as text" : "imported text";
        try {
            Map<String, Object> merged = snapshot();
            Map<String, Object> mine = new HashMap<>();
            for (String[] shown : PRIVACY_ROWS) mine.put(shown[0], merged.get(shown[0]));
            merged.putAll(parsed.values);
            if (!fromEditor) merged.putAll(mine);
            readAll(merged);
            parsed.problems.addAll(resolveAllKeyConflicts(before));
            afterBulkChange();
            writeHidden(parsed.hidden, fromEditor ? "Edit as text" : "import");
        } catch (RuntimeException e) {
            ActivityLog.add(this, "ERROR", "Applying settings text failed, everything was put back: " + Log.getStackTraceString(e));
            changeSource = "automatic undo after an error";
            restore(before);
            afterBulkChange();
            writeHidden(hiddenBefore, "automatic undo after an error");
            showProblems("Nothing was changed", Collections.singletonList("The settings could not be applied, so everything was left as it was"), fromEditor ? text : null);
            return;
        }
        int changed = 0;
        Map<String, Object> after = snapshot();
        for (Map.Entry<String, Object> entry : before.entrySet()) {
            if (!entry.getValue().equals(after.get(entry.getKey()))) changed++;
        }
        for (Map.Entry<HiddenValue, Object> entry : hiddenShown.entrySet()) {
            if (!entry.getValue().equals(entry.getKey().current())) changed++;
        }
        message = changed == 0 ? "No settings changed" : changed == 1 ? "1 setting changed" : changed + " settings changed";
        ActivityLog.add(this, "FILE", (fromEditor ? "Edit as text applied: " : "Settings text imported: ") + message.toLowerCase(Locale.US)
                + (parsed.problems.isEmpty() ? "" : ", " + parsed.problems.size() + " line(s) skipped or limited"));
        if (changed > 0) {
            announce(message, "Undo", v -> {
                flushSave();
                changeSource = "undo of: Edit as text";
                restore(before);
                afterBulkChange();
                writeHidden(hiddenBefore, "undo");
                announce("Undone", null, null);
            });
        } else {
            announce(message, null, null);
        }
        if (!parsed.problems.isEmpty()) showProblems(changed == 0 ? "Nothing was changed" : "Applied, with notes", parsed.problems, fromEditor ? text : null);
    }

    private void writeHidden(Map<HiddenValue, Object> values, String source) {
        if (values.isEmpty()) return;
        Map<HiddenValue, String> before = new HashMap<>();
        for (HiddenValue value : values.keySet()) before.put(value, value.textValue());
        SharedPreferences.Editor editor = prefs.edit();
        for (Map.Entry<HiddenValue, Object> entry : values.entrySet()) entry.getKey().write(editor, entry.getValue());
        editor.apply();
        for (HiddenValue value : values.keySet()) {
            String was = before.get(value);
            String now = value.textValue();
            if (was.equals(now)) continue;
            if (value.key.equals(KEY_HIGH_SCORE)) {
                ActivityLog.add(this, "SCORE", "High score changed by hand: " + was + " -> " + now + "  (" + source
                        + "). Best earned by playing stays " + earnedHighScore(prefs));
            } else {
                ActivityLog.add(this, "SETTING", value.name + ": " + was + " -> " + now + "  (" + source + ")");
            }
        }
        refreshHighScore();
    }

    private String startingText() {
        String text = buildSettingsText();
        return notesShown() ? text : withoutNotes(text);
    }

    private List<String> resolveAllKeyConflicts(Map<String, Object> before) {
        List<String> notes = new ArrayList<>();
        for (int i = 0; i < keySettings.size(); i++) {
            KeySetting later = keySettings.get(i);
            if (later.value == KeyEvent.KEYCODE_UNKNOWN) continue;
            for (int j = 0; j < i; j++) {
                KeySetting earlier = keySettings.get(j);
                if (earlier.value != later.value) continue;
                KeySetting cleared = later;
                if (before != null && Integer.valueOf(later.value).equals(before.get(later.key))) cleared = earlier;
                notes.add(keyName(cleared.value) + " was used twice, so it was removed from " + textName(cleared));
                cleared.value = KeyEvent.KEYCODE_UNKNOWN;
                unsaved.add(cleared);
                if (cleared == later) break;
            }
        }
        return notes;
    }

    static String keyName(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_UNKNOWN: return "None";
            case KeyEvent.KEYCODE_SPACE: return "Space";
            case KeyEvent.KEYCODE_ENTER: return "Enter";
            case KeyEvent.KEYCODE_NUMPAD_ENTER: return "Numpad Enter";
            case KeyEvent.KEYCODE_DPAD_UP: return "Up arrow";
            case KeyEvent.KEYCODE_DPAD_DOWN: return "Down arrow";
            case KeyEvent.KEYCODE_DPAD_LEFT: return "Left arrow";
            case KeyEvent.KEYCODE_DPAD_RIGHT: return "Right arrow";
            case KeyEvent.KEYCODE_DPAD_CENTER: return "D-pad center";
            case KeyEvent.KEYCODE_ESCAPE: return "Esc";
            case KeyEvent.KEYCODE_DEL: return "Backspace";
            case KeyEvent.KEYCODE_FORWARD_DEL: return "Delete";
            case KeyEvent.KEYCODE_SHIFT_LEFT: return "Left Shift";
            case KeyEvent.KEYCODE_SHIFT_RIGHT: return "Right Shift";
            case KeyEvent.KEYCODE_CTRL_LEFT: return "Left Ctrl";
            case KeyEvent.KEYCODE_CTRL_RIGHT: return "Right Ctrl";
            case KeyEvent.KEYCODE_ALT_LEFT: return "Left Alt";
            case KeyEvent.KEYCODE_ALT_RIGHT: return "Right Alt";
            default: break;
        }
        String raw = KeyEvent.keyCodeToString(code);
        if (raw == null || !raw.startsWith("KEYCODE_")) return "Key " + code;
        String[] parts = raw.substring(8).toLowerCase(Locale.US).split("_");
        StringBuilder name = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (name.length() > 0) name.append(' ');
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return name.length() > 0 ? name.toString() : "Key " + code;
    }

    private static String compact(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }

    static int parseKey(String text) {
        if (text == null) return -1;
        String wanted = compact(text);
        if (wanted.isEmpty() || wanted.equals("none") || wanted.equals("off") || wanted.equals("nokey")) return KeyEvent.KEYCODE_UNKNOWN;
        if (wanted.equals("esc")) return KeyEvent.KEYCODE_ESCAPE;
        if (wanted.equals("return")) return KeyEvent.KEYCODE_ENTER;
        if (wanted.equals("spacebar")) return KeyEvent.KEYCODE_SPACE;
        if (wanted.equals("up") || wanted.equals("arrowup")) return KeyEvent.KEYCODE_DPAD_UP;
        if (wanted.equals("down") || wanted.equals("arrowdown")) return KeyEvent.KEYCODE_DPAD_DOWN;
        if (wanted.equals("left") || wanted.equals("arrowleft")) return KeyEvent.KEYCODE_DPAD_LEFT;
        if (wanted.equals("right") || wanted.equals("arrowright")) return KeyEvent.KEYCODE_DPAD_RIGHT;
        if (wanted.equals("shift")) return KeyEvent.KEYCODE_SHIFT_LEFT;
        if (wanted.equals("ctrl") || wanted.equals("control")) return KeyEvent.KEYCODE_CTRL_LEFT;
        if (wanted.equals("alt")) return KeyEvent.KEYCODE_ALT_LEFT;
        String digits = wanted.startsWith("key") ? wanted.substring(3) : wanted;
        if (digits.length() > 0 && digits.length() <= 4 && digits.matches("[0-9]+") && wanted.length() > 1) {
            int code = Integer.parseInt(digits);
            if (code > 0 && code <= KeyEvent.getMaxKeyCode() && !wanted.equals(digits)) return code;
        }
        for (int code = 1; code <= KeyEvent.getMaxKeyCode(); code++) {
            if (compact(keyName(code)).equals(wanted)) return code;
            String raw = KeyEvent.keyCodeToString(code);
            if (raw != null && raw.startsWith("KEYCODE_") && compact(raw.substring(8)).equals(wanted)) return code;
        }
        return -1;
    }

    private static float round2(float value) {
        return Math.round(value * 100f) / 100f;
    }

    private static float parseNumber(String text, float fallback) {
        if (text == null) return fallback;
        try {
            return Float.parseFloat(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String normalizeScores(String text) {
        TreeSet<Integer> scores = new TreeSet<>();
        if (text != null) {
            for (String part : text.split("[^0-9]+")) {
                if (part.isEmpty() || part.length() > 7) continue;
                int score = Integer.parseInt(part);
                if (score <= MAX_SCORE_VALUE && scores.size() < MAX_LIGHTNING_SCORES) scores.add(score);
            }
        }
        StringBuilder joined = new StringBuilder();
        for (int score : scores) {
            if (joined.length() > 0) joined.append(',');
            joined.append(score);
        }
        return joined.toString();
    }

    private boolean loose;

    private abstract class Setting {
        final String key;
        final Spec row;
        final String label;
        boolean randomizable = true;
        String note;

        Setting(String key, Spec rowId) {
            this.key = key;
            this.row = rowId;
            this.label = rowId.title;
            rowId.setting = this;
            if (loose) return;
            settings.add(this);
            settingsByKey.put(key, this);
        }

        abstract void read(Map<String, ?> source);

        abstract void write(SharedPreferences.Editor editor);

        abstract void reset();

        abstract void randomize();

        void syncView() {
            row.sync(true);
        }

        abstract Object capture();

        abstract void restore(Object captured);

        abstract String describe();

        abstract void export(JSONObject out) throws JSONException;

        abstract boolean accepts(Object value);

        abstract String textValue();

        abstract String textHint();

        abstract Object parseText(String text);

        abstract Object defaultObject();

        String limitNote(Object parsed) {
            return null;
        }
    }

    private final class ToggleSetting extends Setting {
        final boolean defaultValue;
        boolean value;

        ToggleSetting(String key, boolean defaultValue, Spec rowId) {
            super(key, rowId);
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        @Override
        void read(Map<String, ?> source) {
            Object stored = source.get(key);
            value = stored instanceof Boolean ? (Boolean) stored : defaultValue;
            if (stored != null && !(stored instanceof Boolean)) unsaved.add(this);
        }

        @Override
        void write(SharedPreferences.Editor editor) {
            editor.putBoolean(key, value);
        }

        @Override
        void reset() {
            value = defaultValue;
        }

        @Override
        void randomize() {
            value = random.nextBoolean();
        }

        @Override
        Object capture() {
            return value;
        }

        @Override
        void restore(Object captured) {
            if (captured instanceof Boolean) value = (Boolean) captured;
        }

        @Override
        String describe() {
            return value ? "On" : "Off";
        }

        @Override
        void export(JSONObject out) throws JSONException {
            out.put(key, value);
        }

        @Override
        boolean accepts(Object candidate) {
            return candidate instanceof Boolean;
        }

        @Override
        String textValue() {
            return value ? "on" : "off";
        }

        @Override
        String textHint() {
            return "on or off";
        }

        @Override
        Object parseText(String text) {
            String word = compact(text);
            if (word.equals("on") || word.equals("true") || word.equals("yes") || word.equals("1") || word.equals("enabled")) return Boolean.TRUE;
            if (word.equals("off") || word.equals("false") || word.equals("no") || word.equals("0") || word.equals("disabled")) return Boolean.FALSE;
            return null;
        }

        @Override
        Object defaultObject() {
            return defaultValue;
        }
    }

    private final class NumberSetting extends Setting {
        final float defaultValue;
        final boolean integer;
        final float sliderMin;
        final float sliderMax;
        final float step;
        final float min;
        final float max;
        final int unit;
        String zeroLabel;
        float value;

        NumberSetting(String key, float defaultValue, boolean integer, float sliderMin, float sliderMax, float step,
                      float min, float max, int unit, Spec rowId) {
            super(key, rowId);
            this.defaultValue = defaultValue;
            this.integer = integer;
            this.sliderMin = sliderMin;
            this.sliderMax = sliderMax;
            this.step = step;
            this.min = min;
            this.max = max;
            this.unit = unit;
            this.value = defaultValue;
        }

        float fractionOf(float number) {
            return (number - sliderMin) / Math.max(0.0001f, sliderMax - sliderMin);
        }

        float fraction() {
            return Math.max(0f, Math.min(1f, fractionOf(value)));
        }

        boolean slide(float to) {
            float next = snap(sliderMin + (sliderMax - sliderMin) * to);
            if (next == value) return false;
            value = next;
            return true;
        }

        boolean nudge(int way) {
            float next = value + step * way;
            if (integer || Math.abs(next / step - Math.round(next / step)) > 0.02f) next = round2((float) (way > 0 ? Math.floor(value / step + 0.001f) + 1 : Math.ceil(value / step - 0.001f) - 1) * step);
            float low = Math.min(sliderMin, value), high = Math.max(sliderMax, value);
            next = sanitize(Math.max(low, Math.min(high, next)));
            if (next == value) return false;
            value = next;
            return true;
        }

        boolean isDefault() {
            return value == defaultValue;
        }

        private float snap(float position) {
            float snapped = round2(Math.round(position / step) * step);
            snapped = Math.max(sliderMin, Math.min(sliderMax, snapped));
            boolean dense = (sliderMax - sliderMin) / step >= 50f;
            boolean defaultOnSlider = defaultValue >= sliderMin && defaultValue <= sliderMax;
            if (dense && defaultOnSlider && Math.abs(snapped - defaultValue) <= step * 1.01f) snapped = defaultValue;
            return integer ? Math.round(snapped) : snapped;
        }

        private float sanitize(float raw) {
            if (Float.isNaN(raw) || Float.isInfinite(raw)) return defaultValue;
            float clamped = Math.max(min, Math.min(max, raw));
            return integer ? Math.round(clamped) : round2(clamped);
        }

        String plain(float number) {
            if (integer) return String.valueOf(Math.round(number));
            String text = String.format(Locale.US, "%.2f", number);
            if (text.endsWith("00")) return text.substring(0, text.length() - 3);
            if (text.endsWith("0")) return text.substring(0, text.length() - 1);
            return text;
        }

        void setFromText(String text) {
            float parsed = parseNumber(text, Float.NaN);
            if (Float.isNaN(parsed) || Float.isInfinite(parsed)) {
                announce("That is not a number", null, null);
                return;
            }
            setFromUser(parsed);
        }

        void setFromUser(float number) {
            value = sanitize(number);
            syncView();
            onUserChange(this);
        }

        @Override
        void read(Map<String, ?> source) {
            Object stored = source.get(key);
            float raw = defaultValue;
            if (stored instanceof Number) raw = ((Number) stored).floatValue();
            else if (stored instanceof String) raw = parseNumber((String) stored, defaultValue);
            value = sanitize(raw);
            boolean rightType = integer ? stored instanceof Integer : stored instanceof Float;
            if (stored != null && (!rightType || value != raw)) unsaved.add(this);
        }

        @Override
        void write(SharedPreferences.Editor editor) {
            if (integer) editor.putInt(key, Math.round(value));
            else editor.putFloat(key, value);
        }

        @Override
        void reset() {
            value = defaultValue;
        }

        @Override
        void randomize() {
            value = snap(sliderMin + random.nextFloat() * (sliderMax - sliderMin));
        }

        @Override
        Object capture() {
            return value;
        }

        @Override
        void restore(Object captured) {
            if (captured instanceof Float) value = sanitize((Float) captured);
        }

        @Override
        void export(JSONObject out) throws JSONException {
            if (integer) out.put(key, Math.round(value));
            else out.put(key, Double.parseDouble(plain(value)));
        }

        @Override
        boolean accepts(Object candidate) {
            float parsed = Float.NaN;
            if (candidate instanceof Number) parsed = ((Number) candidate).floatValue();
            else if (candidate instanceof String) parsed = parseNumber((String) candidate, Float.NaN);
            return !Float.isNaN(parsed) && !Float.isInfinite(parsed);
        }

        @Override
        String textValue() {
            return zeroLabel != null && value == 0f ? zeroLabel : withUnit(value);
        }

        @Override
        String textHint() {
            String range = sliderMin == min && sliderMax == max
                    ? withUnit(min) + " to " + withUnit(max)
                    : "slider " + withUnit(sliderMin) + " to " + withUnit(sliderMax) + ", allowed " + withUnit(min) + " to " + withUnit(max);
            String zero = zeroLabel != null ? ", 0 means " + zeroLabel : "";
            return range + zero + ", default " + withUnit(defaultValue);
        }

        @Override
        Object parseText(String text) {
            String trimmed = text.trim();
            if (zeroLabel != null && compact(trimmed).equals(compact(zeroLabel))) return 0f;
            Matcher match = NUMBER_TEXT.matcher(trimmed);
            if (!match.matches()) return null;
            float parsed = parseNumber(match.group(1), Float.NaN);
            if (Float.isNaN(parsed) || Float.isInfinite(parsed)) return null;
            return parsed;
        }

        @Override
        Object defaultObject() {
            return defaultValue;
        }

        @Override
        String limitNote(Object parsed) {
            float wanted = ((Number) parsed).floatValue();
            if (wanted > max) return "can't go above " + withUnit(max) + ", so it was set to " + withUnit(max);
            if (wanted < min) return "can't go below " + withUnit(min) + ", so it was set to " + withUnit(min);
            return null;
        }

        String withUnit(float number) {
            String text = plain(number);
            if (unit == UNIT_TIMES) return text + "x";
            if (unit == UNIT_PERCENT) return text + "%";
            if (unit == UNIT_DEGREES) return text + " deg";
            if (unit == UNIT_MS) return text + " ms";
            if (unit == UNIT_SECONDS) return text + " s";
            return text;
        }

        @Override
        String describe() {
            if (zeroLabel != null && value == 0f) return zeroLabel;
            String number = plain(value);
            if (unit == UNIT_TIMES) return number + "x";
            if (unit == UNIT_PERCENT) return number + "%";
            if (unit == UNIT_POINTS) return "+" + number;
            if (unit == UNIT_DEGREES) return number + " deg";
            if (unit == UNIT_MS) return number + " ms";
            if (unit == UNIT_SECONDS) return number + " s";
            return number;
        }
    }

    private final class ChoiceSetting extends Setting {
        final int defaultValue;
        final int[] values;
        final String[] names;
        int value;

        ChoiceSetting(String key, int defaultValue, Spec rowId, int[] values, int[] colors, String[] swatchNames) {
            super(key, rowId);
            this.defaultValue = defaultValue;
            this.values = values;
            this.value = defaultValue;
            this.names = rowId.options;
            if (names.length != values.length) throw new IllegalStateException(key + ": " + names.length + " options, " + values.length + " values");
        }

        private int indexOf(int candidate) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == candidate) return i;
            }
            return -1;
        }

        @Override
        void read(Map<String, ?> source) {
            Object stored = source.get(key);
            int raw = stored instanceof Number ? ((Number) stored).intValue() : defaultValue;
            value = indexOf(raw) >= 0 ? raw : defaultValue;
            if (stored != null && (!(stored instanceof Integer) || value != raw)) unsaved.add(this);
        }

        @Override
        void write(SharedPreferences.Editor editor) {
            editor.putInt(key, value);
        }

        @Override
        void reset() {
            value = defaultValue;
        }

        @Override
        void randomize() {
            value = values[random.nextInt(values.length)];
        }

        @Override
        Object capture() {
            return value;
        }

        @Override
        void restore(Object captured) {
            if (captured instanceof Integer && indexOf((Integer) captured) >= 0) value = (Integer) captured;
        }

        @Override
        String describe() {
            return names[Math.max(0, indexOf(value))];
        }

        @Override
        void export(JSONObject out) throws JSONException {
            out.put(key, value);
        }

        @Override
        boolean accepts(Object candidate) {
            return candidate instanceof Number && indexOf(((Number) candidate).intValue()) >= 0;
        }

        @Override
        String textValue() {
            return describe();
        }

        @Override
        String textHint() {
            StringBuilder hint = new StringBuilder();
            for (int i = 0; i < names.length; i++) {
                if (i > 0) hint.append(i == names.length - 1 ? " or " : ", ");
                hint.append(names[i]);
            }
            return hint.toString();
        }

        @Override
        Object parseText(String text) {
            String wanted = compact(text);
            for (int i = 0; i < names.length; i++) {
                if (compact(names[i]).equals(wanted)) return values[i];
            }
            if (wanted.matches("[0-9]{1,3}")) {
                int number = Integer.parseInt(wanted);
                if (indexOf(number) >= 0) return number;
            }
            return null;
        }

        @Override
        Object defaultObject() {
            return defaultValue;
        }
    }

    private final class ListSetting extends Setting {
        final String defaultValue;
        String value;

        ListSetting(String key, String defaultValue, Spec rowId) {
            super(key, rowId);
            this.defaultValue = normalizeScores(defaultValue);
            this.value = this.defaultValue;
        }

        void setFromUser(String text) {
            value = normalizeScores(text);
            syncView();
            onUserChange(this);
        }

        @Override
        void read(Map<String, ?> source) {
            Object stored = source.get(key);
            value = stored instanceof String ? normalizeScores((String) stored) : defaultValue;
            if (stored != null && !value.equals(stored)) unsaved.add(this);
        }

        @Override
        void write(SharedPreferences.Editor editor) {
            editor.putString(key, value);
        }

        @Override
        void reset() {
            value = defaultValue;
        }

        @Override
        void randomize() {
            value = normalizeScores((1 + random.nextInt(20)) + "," + (21 + random.nextInt(50)) + "," + (71 + random.nextInt(100)));
        }

        @Override
        Object capture() {
            return value;
        }

        @Override
        void restore(Object captured) {
            if (captured instanceof String) value = normalizeScores((String) captured);
        }

        @Override
        String describe() {
            return value.isEmpty() ? "None" : value.replace(",", ", ");
        }

        @Override
        void export(JSONObject out) throws JSONException {
            out.put(key, value);
        }

        @Override
        boolean accepts(Object candidate) {
            return candidate instanceof String;
        }

        @Override
        String textValue() {
            return value.isEmpty() ? "none" : value.replace(",", ", ");
        }

        @Override
        String textHint() {
            return "scores separated by commas, or none";
        }

        @Override
        Object parseText(String text) {
            String trimmed = text.trim();
            if (trimmed.isEmpty() || compact(trimmed).equals("none")) return "";
            if (!trimmed.matches("[0-9,;\\s]+")) return null;
            return normalizeScores(trimmed);
        }

        @Override
        Object defaultObject() {
            return defaultValue;
        }

        @Override
        String limitNote(Object parsed) {
            String text = (String) parsed;
            int count = text.isEmpty() ? 0 : text.split(",").length;
            return count >= MAX_LIGHTNING_SCORES ? "keeps at most " + MAX_LIGHTNING_SCORES + " scores" : null;
        }
    }

    private final class KeySetting extends Setting {
        final int defaultValue;
        int value;

        KeySetting(String key, int defaultValue, Spec rowId) {
            super(key, rowId);
            this.defaultValue = defaultValue;
            this.value = defaultValue;
            randomizable = false;
            note = "used in the game";
            keySettings.add(this);
        }

        void setFromUser(int code) {
            if (!isUsableKey(code)) return;
            value = code;
            KeySetting moved = null;
            if (code != KeyEvent.KEYCODE_UNKNOWN) {
                for (KeySetting other : keySettings) {
                    if (other == this || other.value != code) continue;
                    other.value = KeyEvent.KEYCODE_UNKNOWN;
                    other.syncView();
                    scheduleSave(other);
                    moved = other;
                }
            }
            syncView();
            onUserChange(this);
            if (moved != null) announce(keyName(code) + " was removed from " + moved.label, null, null);
        }

        private int decode(Object stored) {
            if (stored instanceof Number) {
                double number = ((Number) stored).doubleValue();
                if (number != Math.rint(number) || number < 0 || number > KeyEvent.getMaxKeyCode()) return -1;
                int code = (int) number;
                return isUsableKey(code) ? code : -1;
            }
            if (stored instanceof String) {
                int code = parseKey((String) stored);
                return code >= 0 && isUsableKey(code) ? code : -1;
            }
            return -1;
        }

        @Override
        void read(Map<String, ?> source) {
            Object stored = source.get(key);
            int code = decode(stored);
            value = code >= 0 ? code : defaultValue;
            if (stored != null && (!(stored instanceof Integer) || code < 0)) unsaved.add(this);
        }

        @Override
        void write(SharedPreferences.Editor editor) {
            editor.putInt(key, value);
        }

        @Override
        void reset() {
            value = defaultValue;
        }

        @Override
        void randomize() {
        }

        @Override
        Object capture() {
            return value;
        }

        @Override
        void restore(Object captured) {
            int code = decode(captured);
            if (code >= 0) value = code;
        }

        @Override
        String describe() {
            return keyName(value);
        }

        @Override
        void export(JSONObject out) throws JSONException {
            out.put(key, value);
        }

        @Override
        boolean accepts(Object candidate) {
            return decode(candidate) >= 0;
        }

        @Override
        String textValue() {
            return keyName(value);
        }

        @Override
        String textHint() {
            return "a key such as Space, Enter, P, Esc or Up arrow, or none";
        }

        @Override
        Object parseText(String text) {
            int code = parseKey(text);
            return code >= 0 && isUsableKey(code) ? code : null;
        }

        @Override
        Object defaultObject() {
            return defaultValue;
        }
    }

    static final class PreviewConfig {
        int birdColor = DEFAULT_BIRD_COLOR;
        int birdHue;
        int extraLives;
        int speedRamp;
        int gapShrink;
        boolean pauseButton;
        boolean rainbowBird;
        boolean birdTrail;
        boolean wingAnimation = true;
        boolean keepFlapping;
        boolean ghostBird;
        float birdSize = 1f;
        float birdHitbox = 1f;
        boolean dayNight;
        int background = DEFAULT_BACKGROUND;
        float bgScroll = DEFAULT_BG_SCROLL_SPEED;
        float groundScroll = DEFAULT_GROUND_SCROLL_SPEED;
        int weather;
        int pipeColor;
        boolean randomPipeColors;
        float pipeWidth = 1f;
        float pipeGap = 1f;
        float pipeSpacing = 1f;
        float pipeVariation = 1f;
        boolean crashFlash = DEFAULT_CRASH_FLASH_ENABLED;
        int crashFlashColor;
        int crashFlashStrength = DEFAULT_CRASH_FLASH_STRENGTH;
        int crashFlashLength = DEFAULT_CRASH_FLASH_LENGTH;
        boolean fixedStep;
        float maxFallSpeed;
        boolean ceiling = true;
        boolean birdTilt = true;
        int maxTiltUp = DEFAULT_MAX_TILT_UP;
        int maxTiltDown = DEFAULT_MAX_TILT_DOWN;
        float tiltSpeed = DEFAULT_TILT_SPEED;
        int scorePoint;
        boolean pixelSteps;
        int tiltStyle;
        int hitboxShape;
        int gapPlacement;
        int crashFlashFade;
        int birdPosition = DEFAULT_BIRD_POSITION;
        float wingSpeed = DEFAULT_WING_SPEED;
        int dayNightLength = DEFAULT_DAY_NIGHT_LENGTH;
        boolean showHitboxes;
        float rampTopSpeed = DEFAULT_RAMP_TOP_SPEED;
        int rampMinGap = DEFAULT_RAMP_MIN_GAP;
        boolean movingPipes;
        int moveTier1 = DEFAULT_PIPE_MOVE_TIER_1_SCORE;
        int moveTier2 = DEFAULT_PIPE_MOVE_TIER_2_SCORE;
        boolean goldenPipes;
        int goldenChance;
        int goldenBonus;
        float gravity = 1f;
        float jump = 1f;
        float hangDelay = 1f;
        float gameSpeed = 1f;
        float speedVariation;
        int scoreMultiplier = 1;
        boolean screenShake;
        float shakeStrength = 1f;
        boolean motionBlur;
        float blurStrength = 1f;
        int gameOverOpacity;
        boolean jetpack;
        boolean drunk;
        float drunkStrength;
        boolean upsideDown;
        boolean reversePipes;
        boolean hideSettingsIcon;
    }

    static class SettingsPreviewView extends View implements Choreographer.FrameCallback {

        static final int DEMO_SHAKE = 1;
        static final int DEMO_DIM = 2;
        static final int DEMO_HITBOX = 3;
        static final int DEMO_STRIKE = 4;
        static final int DEMO_MEGA_STRIKE = 5;
        static final int DEMO_MOVING_PIPES = 6;
        static final int DEMO_FAST_PIPES = 7;
        static final int DEMO_CRASH_FLASH = 8;
        static final int DEMO_FLASH = 9;
        static final String[] SCENES = {"My game", "Day", "Night", "Storm", "Strike", "Rain", "Night rain", "Snow"};
        static final int SCENE_STORM = 3;
        static final int SCENE_STRIKE = 4;
        private static final int[] SCENE_WEATHER = {-1, 0, 0, 2, 2, 1, 1, 3};

        private static final float TARGET_FPS = 120f;
        private static final float MAX_FRAME_DELTA = 1f / 30f;
        private static final float REFERENCE_SCALE = 4.5f;
        private static final int SOURCE_WIDTH = 288;
        private static final int SOURCE_HEIGHT = 512;
        private static final int MIN_HEIGHT_PX = 48;
        private static final int MAX_PIPES = 40;
        private static final int TRAIL_LENGTH = 15;
        private static final int HUE_STEPS = 120;
        private static final int MAX_BLUR_SAMPLES = 8;
        private static final float BLUR_SHUTTER_SEC = 1f / 48f;
        private static final float BLUR_MAX_LENGTH = 48f;
        private static final float BLUR_MAX_ROTATION = 60f;
        private static final float GRAVITY_PER_FRAME = 0.10f;
        private static final float FLAP_PER_FRAME = -3.2f;
        private static final float PIPE_SPEED_PER_FRAME = 1.1f;
        private static final float ROTATION_DELAY_PER_FRAME = 2.7f;
        private static final float ROTATION_UP_PER_SEC = 6.0f * TARGET_FPS;
        private static final float ROTATION_DOWN_PER_SEC = 2.5f * TARGET_FPS;
        private static final float FLAP_COOLDOWN_SEC = 0.12f;
        private static final float FLAP_ANIMATION_SEC = 0.48f;
        private static final float WING_FRAME_SEC = 0.075f;
        private static final float DAY_NIGHT_SPEED_UP = 6f;
        private static final float PIXEL_STEP_EPSILON = 0.001f;
        private static final float CLASSIC_TILT_KICK_PER_SEC = -600f;
        private static final float CLASSIC_TILT_PULL_PER_SEC2 = 1440f;
        private static final float SQUARE_HITBOX_SIZE = 20f;
        private static final float CLASSIC_GAP_BOTTOM_CENTER = 270f;
        private static final float CLASSIC_GAP_BOTTOM_SPREAD = 180f;
        private static final float RANDOM_BIRD_SEC = 2.5f;
        private static final float RANDOM_BACKGROUND_SEC = 6f;
        private static final float SPEED_REROLL_SEC = 3f;
        private static final float LIGHTNING_PER_SEC = 0.4f;
        private static final float DIM_PEEK_SEC = 1.6f;
        private static final float HITBOX_PEEK_SEC = 2.5f;
        private static final float MOVING_PEEK_SEC = 6f;
        private static final float MOVING_PIPES_SEC = 30f;
        private static final float MOVE_SPEED_TIER_1 = 0.03f;
        private static final float MOVE_SPEED_TIER_2 = 0.06f;
        private static final float PILOT_STEP_SEC = 1f / 60f;
        private static final int PILOT_STEPS = 96;
        private static final float PILOT_CRASH_COST = 1000f;
        private static final int[] PILOT_WAITS = {0, 3, 6, 9, 12, 16, 20, 25, 30, 38, 45};
        private static final int MAX_SCORE = 99999;
        private static final int RAMP_LOOP_SCORE = 100;

        final PreviewConfig config = new PreviewConfig();

        private final Choreographer choreographer = Choreographer.getInstance();
        private final Random random = new Random();
        private final Weather weather = new Weather(random);
        private final List<PreviewPipe> pipes = new ArrayList<>();

        private final Paint pixelPaint = new Paint();
        private final Paint birdPaint = new Paint();
        private final Paint trailPaint = new Paint();
        private final Paint nightPaint = new Paint();
        private final Paint pipePaint = new Paint();
        private final Paint goldenPaint = new Paint();
        private final Paint overlayPaint = new Paint();
        private final Paint iconPaint = new Paint();
        private final Paint hitboxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final PorterDuffXfermode additive = new PorterDuffXfermode(PorterDuff.Mode.ADD);
        private final ColorFilter burntFilter = new PorterDuffColorFilter(Color.rgb(40, 40, 40), PorterDuff.Mode.MULTIPLY);
        private final ColorFilter[] pipeFilters = new ColorFilter[PIPE_COLOR_COUNT];
        private final ColorFilter[] hueFilters = new ColorFilter[HUE_STEPS];
        private final ColorMatrix colorMatrix = new ColorMatrix();
        private final Matrix birdMatrix = new Matrix();
        private final Matrix shineMatrix = new Matrix();
        private final RectF destination = new RectF();
        private final Rect edgeSource = new Rect();
        private final Rect birdRect = new Rect();
        private final int[] digitBuffer = new int[10];
        private Shader shineShader;

        final LightLook lightLook = new LightLook();
        int scene;
        private WorldLight light;
        private boolean inkLit, litFirst = true;
        private float litWet, litStorm, litScroll, litGround, litBackX, litGroundX, gaze, gazeSpeed, litDrift, litPile, litSnow;
        private final SnowField snowField = new SnowField();
        private final PreviewPipe[] shownPipes = new PreviewPipe[LightScene.PIPES];
        private final float[] litBolts = new float[LightScene.BOLTS * 4];
        private int litBoltCount, litSerial;
        private double litHitAt = -99, litDrawnAt, nextFlashDemo;
        private float litHitPower;
        private final Paint goldPaint = new Paint();
        private Bitmap sourcePipeDown;

        private Bitmap sourceDay;
        private Bitmap sourceNight;
        private Bitmap sourceGround;
        private Bitmap sourcePipe;
        private Bitmap sourceGameOver;
        private Bitmap sourceGear;
        private final Bitmap[][] sourceBirds = new Bitmap[3][3];
        private final Bitmap[] sourceDigits = new Bitmap[10];

        private Bitmap day;
        private Bitmap night;
        private Bitmap ground;
        private Bitmap pipeUp;
        private Bitmap pipeDown;
        private Bitmap gameOver;
        private Bitmap gear;
        private final Bitmap[][] birds = new Bitmap[3][3];
        private final Bitmap[] digits = new Bitmap[10];

        private boolean spritesLoaded;
        private boolean digitsLoaded;
        private boolean ready;
        private boolean attached;
        private boolean hostResumed;
        private boolean running;
        private long lastFrameNanos;
        private double clock;

        private int width;
        private int height;
        private float scale = 1f;
        private float fx = 1f;
        private float groundTop;

        private float pipeGap;
        private float pipeSpacing;
        private float pipeSpeed;
        private float speedVariation = 1f;
        private float gravity;
        private float flapVelocity;
        private float jetpackThrust;
        private float rotationDelay;
        private float maxMoveRange;
        private float moveRange;
        private float moveCounter;
        private float moveTimer;
        private float moveSpeed = MOVE_SPEED_TIER_1;
        private boolean tier1Reached;
        private boolean tier2Reached;

        private float birdBaseX;
        private float birdX;
        private float birdY;
        private float birdVelocity;
        private float birdRotation;
        private int birdFrame = 1;
        private int birdColorIndex;
        private int randomBird;
        private boolean randomNight;
        private boolean thrusting;
        private double lastFlap = -10;
        private double lastBirdSwap;
        private double lastBackgroundSwap;
        private double lastSpeedRoll;
        private float drunkPhase;

        private float backgroundX;
        private float groundX;
        private float dayNightProgress;
        private float rainbowHue;
        private float shineOffset;
        private float shinePeriod = 200f;
        private int score;

        private float shakeTimer;
        private float shakeMagnitude;
        private float flash;
        private int flashColor = Color.WHITE;
        private float flashPeak;
        private float flashElapsed;
        private float flashLength = 1f;
        private boolean flashSharp;
        private float tiltVelocity;
        private float stepAccumulator;
        private float fallLimit;
        private float burntTimer;
        private float dimTimer;
        private float hitboxTimer;

        private float backgroundBlur;
        private float groundBlur;
        private float pipeBlur;
        private float birdBlurX;
        private float birdBlurY;
        private float birdBlurRotation;

        private final float[] trailX = new float[TRAIL_LENGTH];
        private final float[] trailY = new float[TRAIL_LENGTH];
        private final float[] trailRotation = new float[TRAIL_LENGTH];
        private final float[] trailHue = new float[TRAIL_LENGTH];
        private final int[] trailColor = new int[TRAIL_LENGTH];
        private final int[] trailFrame = new int[TRAIL_LENGTH];
        private int trailStart;
        private int trailCount;

        private int lastWeather = -1;
        private boolean lastReverse;
        private float lastSpacing = -1f;
        private float lastSpeedVariation = -1f;
        private int lastTier1 = -1;
        private int lastTier2 = -1;
        private int lastRamp = -1;
        private int lastShrink = -1;
        private int tunedScore = -1;
        private float pilotFrameDelta = 1f / TARGET_FPS;

        public SettingsPreviewView(Context context) {
            super(context);
            createPaints();
            loadSprites();
        }

        private void createPaints() {
            Paint[] pixelPaints = {pixelPaint, birdPaint, trailPaint, nightPaint, pipePaint, goldenPaint};
            for (Paint paint : pixelPaints) {
                paint.setFilterBitmap(false);
                paint.setAntiAlias(false);
            }
            goldenPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
            hitboxPaint.setStyle(Paint.Style.STROKE);
            hitboxPaint.setColor(COLOR_SKY);

            for (int i = 0; i < PIPE_COLOR_COUNT; i++) pipeFilters[i] = pipeColorFilter(i);
            goldPaint.setXfermode(goldenPaint.getXfermode());
            LightScene.teach(goldPaint.getXfermode(), 2);
            LightScene.teach(additive, 1);
            LightScene.teach(burntFilter, new float[] {0.157f, 0f, 0f, 0f, 0f, 0f, 0.157f, 0f, 0f, 0f, 0f, 0f, 0.157f, 0f, 0f, 0f, 0f, 0f, 1f, 0f});
        }

        void setLight(WorldLight light) {
            this.light = light;
            litFirst = true;
            litMix = 0f;
            litGone = null;
            invalidate();
        }

        private float litMix;
        private Runnable litGone;

        void keepLight(Runnable gone) {
            litGone = gone;
            invalidate();
        }

        private void mixLight(float dt) {
            if (light == null) return;
            if (litGone == null) {
                if (light.lit()) litMix = Math.min(1f, litMix + Math.min(dt, 0.05f) / 0.55f);
                else if (!light.usable()) litMix = 0f;
            } else if (litMix > 0f) {
                litMix = Math.max(0f, litMix - Math.min(dt, 0.05f) / 0.45f);
            } else {
                Runnable gone = litGone;
                litGone = null;
                post(gone);
            }
        }

        void showScene(int next) {
            scene = next;
            if (!ready) return;
            litFirst = true;
            weather.setType(weatherNow());
            if (next == SCENE_STRIKE) demo(DEMO_STRIKE);
            else if (next == SCENE_STORM) strike();
            invalidate();
        }

        private int weatherNow() {
            return SCENE_WEATHER[scene] >= 0 ? SCENE_WEATHER[scene] : config.weather;
        }

        private float nightNow() {
            if (scene > 0) return scene == 2 || scene == 6 ? 1f : 0f;
            if (config.dayNight) return (float) (1 - Math.cos(dayNightProgress * 2 * Math.PI)) / 2f;
            return config.background == 1 || (config.background != 0 && randomNight) ? 1f : 0f;
        }

        private void litStrike(float targetX, float targetY, boolean aimed) {
            litBoltCount = 0;
            litSerial++;
            int steps = 9;
            float x = aimed ? targetX + (random.nextFloat() - 0.5f) * width * 0.2f : targetX, y = -height * 0.04f, fromX = x;
            for (int i = 1; i <= steps; i++) {
                float share = i / (float) steps;
                float nextX = fromX + (targetX - fromX) * share + (i == steps ? 0f : (random.nextFloat() - 0.5f) * height * 0.11f);
                float nextY = -height * 0.04f + (targetY + height * 0.04f) * share;
                litLine(x, y, nextX, nextY);
                if (i < steps - 1 && random.nextFloat() < 0.45f) {
                    litLine(nextX, nextY, nextX + (random.nextFloat() - 0.5f) * height * 0.3f, nextY + (0.05f + random.nextFloat() * 0.1f) * height);
                }
                x = nextX;
                y = nextY;
            }
        }

        private void litLine(float x1, float y1, float x2, float y2) {
            if (litBoltCount >= LightScene.BOLTS) return;
            int at = litBoltCount++ * 4;
            litBolts[at] = x1;
            litBolts[at + 1] = y1;
            litBolts[at + 2] = x2;
            litBolts[at + 3] = y2;
        }

        private boolean drawLit(float shiftX, float shiftY) {
            if (light == null || !light.usable()) return false;
            Canvas pen = light.begin(width, height);
            if (pen != null) {
                inkLit = true;
                try {
                    pen.save();
                    pen.translate(shiftX, shiftY);
                    if (config.upsideDown) pen.scale(1f, -1f, width / 2f, height / 2f);
                    drawPipes(pen);
                    light.steady(true);
                    drawGround(pen);
                    light.steady(false);
                    drawTrail(pen);
                    drawBird(pen);
                    pen.restore();
                    describe(light.scene(), shiftX, shiftY);
                } finally {
                    inkLit = false;
                    light.end(width, height);
                }
            }
            return light.lit();
        }

        private void describe(LightScene to, float shiftX, float shiftY) {
            float flip = config.upsideDown ? -1f : 1f, baseY = shiftY + (flip < 0f ? height : 0f);
            float step = Math.min(0.1f, Math.max(0f, (float) (clock - litDrawnAt)));
            litDrawnAt = clock;
            Arrays.fill(to.pipes, 0f);
            float pipeWidth = sourcePipe.getWidth() * scale, half = pipeWidth * Math.max(0.1f, config.pipeWidth) / 2f;
            int count = 0;
            to.width = width;
            to.unit = Math.max(0.5f, scale);
            to.bare = !config.birdTrail || trailCount == 0;
            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                float top = gapTop(pipe) * flip + baseY, bottom = (gapTop(pipe) + pipeGap) * flip + baseY;
                if (to.addPipe(count, pipe.x + pipeWidth / 2f + shiftX, half, top, bottom)) shownPipes[count++] = pipe;
            }
            to.headTall = 24f * scale;
            to.bodyShare = 48f / 52f;
            to.birdX = birdX + shiftX;
            to.birdY = birdY * flip + baseY;
            to.birdSize = birds[0][1].getWidth() * Math.max(0.1f, config.birdSize) * 0.5f;
            to.groundY = groundTop * flip + baseY;
            to.groundSide = flip;
            to.time = (float) (clock % 3600.0);
            float tile = day.getWidth(), moved = litBackX - backgroundX;
            if (moved < -tile * 0.5f) moved += tile;
            else if (moved > tile * 0.5f) moved -= tile;
            litScroll = (litScroll + moved) % (tile * 400f);
            litBackX = backgroundX;
            float strip = ground.getWidth(), slid = litGroundX - groundX;
            if (slid < -strip * 0.5f) slid += strip;
            else if (slid > strip * 0.5f) slid -= strip;
            litGround = (litGround + slid) % (strip * 400f);
            litGroundX = groundX;
            float wanted = Math.max(-1f, Math.min(1f, (birdY - height * 0.42f) / (height * 0.36f)));
            gazeSpeed += ((wanted - gaze) * 2.6f - gazeSpeed * 3.2f) * Math.min(0.05f, step);
            gaze += gazeSpeed * Math.min(0.05f, step);
            to.tile = tile;
            to.scroll = litScroll;
            to.groundScroll = litGround - shiftX;
            to.look = gaze;
            int falling = weatherNow();
            float ease = litFirst ? 1f : 1f - (float) Math.exp(-step * 2.6f);
            litFirst = false;
            litWet += ((falling == 1 || falling == WEATHER_STORM ? 1f : 0f) - litWet) * ease;
            litStorm += ((falling == WEATHER_STORM ? 1f : 0f) - litStorm) * ease;
            litSnow += ((falling == WEATHER_SNOW && litWet < 0.08f ? 1f : 0f) - litSnow) * ease;
            to.wet = Math.max(0f, (litWet - 0.015f) / 0.985f);
            to.storm = Math.max(0f, (litStorm - 0.015f) / 0.985f);
            to.snow = litSnow > 0.015f && litWet < 0.08f ? 1f : 0f;
            to.falling = litSnow;
            to.wind = -0.10f - 0.13f * to.storm - 0.03f * (float) Math.sin(to.time * 0.7f);
            to.heavy = false;
            to.pour = 0f;
            to.drift = litDrift;
            to.weather(step);
            litDrift = to.drift;
            litPile = Math.max(0f, Math.min(1f, litPile + (falling == WEATHER_SNOW ? step / 14f : -step / 2f)));
            to.pile = litPile < 0.002f ? 0f : 0.10f * Math.min(1f, litPile * 20f) + 0.90f * litPile;
            if (to.pile > 0f || to.snow > 0f) {
                snowField.begin(step, to.unit, width, groundTop, litGround, to.pile, to.snow > 0f);
                for (int i = 0; i < pipes.size(); i++) {
                    PreviewPipe pipe = pipes.get(i);
                    if (pipe.x + half + pipeWidth < 0f || pipe.x - half > width) continue;
                    snowField.pipe(pipe, pipe.x + pipeWidth / 2f - half, half * 2f, gapTop(pipe) + pipeGap, gapTop(pipe));
                }
                snowField.bird(birdX, birdY, 11f * scale * Math.max(0.1f, config.birdSize), false);
                for (int i = 0; i < count; i++) snowField.row(to, i, shownPipes[i], 1f);
                snowField.show(to, 1f, shiftX, flip, baseY);
            } else {
                snowField.clear();
                to.flurryCount = 0;
                to.snowTop = 0f;
            }
            to.boltCount = 0;
            if (falling == WEATHER_STORM || clock - litHitAt < 2.4) {
                to.boltCount = litBoltCount;
                to.boltSerial = litSerial;
                for (int i = 0; i < litBoltCount * 4; i += 2) {
                    to.bolts[i] = litBolts[i] + shiftX;
                    to.bolts[i + 1] = litBolts[i + 1] * flip + baseY;
                }
            }
            float sun = scene == 0 && config.dayNight ? dayNightProgress : nightNow() > 0.5f ? 0.5f : 0f;
            boolean turning = scene == 0 && config.dayNight;
            if (skyShare < 0f || turning) {
                skyShare = sun;
            } else {
                float left = (sun - skyShare + 1f) % 1f;
                if (left > 0.0005f) skyShare = (skyShare + Math.min(left, step * Math.max(0.12f, Math.min(0.30f, left * 1.4f)))) % 1f;
                if ((sun - skyShare + 1f) % 1f < 0.0006f) skyShare = sun;
            }
            to.blur = 0f;
            if (turning || skyShare != sun) {
                to.nightArt = false;
                to.plainArt = sourceDay;
                to.plainOther = sourceNight;
                to.cycle(lightLook, skyShare, litSnow, flip < 0f, !turning);
            } else {
                boolean moon = sun > 0.25f;
                to.style = -1;
                to.phase = 0;
                to.plain = 1f;
                to.nightArt = moon;
                to.plainArt = moon ? sourceNight : sourceDay;
                to.dim = moon ? 1f : 0f;
                to.tone(lightLook, moon, moon ? 1f : 0f, 1f, litSnow, flip < 0f, null, null, null);
                to.still();
            }
            to.hitX = to.birdX;
            to.hitY = to.birdY;
            to.hitAge = (float) Math.min(99.0, clock - litHitAt);
            to.hitPower = to.hitAge < 2.4f ? litHitPower : 0f;
        }

        Bitmap lookPicture(int look, Map<String, Object> values, int wide, int tall) {
            if (sourceDay == null || sourcePipe == null || sourceBirds[0][1] == null) return null;
            LightLook dress = new LightLook();
            dress.read(values);
            LightScene tone = new LightScene();
            boolean wild = look == 6;
            tone.storm = wild ? 1f : 0f;
            tone.tone(dress, false, 0f, 1f, 0f, false, null, null, null);
            Bitmap raw = Bitmap.createBitmap(wide, tall, Bitmap.Config.ARGB_8888);
            Canvas to = new Canvas(raw);
            Paint paint = new Paint();
            float zoom = tall / 150f, span = wide / zoom;
            to.save();
            to.scale(zoom, zoom);
            paint.setFilterBitmap(false);
            to.drawBitmap(wild ? sourceNight : sourceDay, new Rect(0, 262, Math.round(span), 412), new RectF(0f, 0f, Math.round(span), 150f), paint);
            paint.setShader(new LinearGradient(0f, 0f, 0f, 150f, wild ? 0xE6202A3E : 0x8C2B8FC8, wild ? 0x5A18202E : 0x00FFFFFF, Shader.TileMode.CLAMP));
            to.drawRect(0f, 0f, span, 150f, paint);
            float sunX = span * 0.80f, sunY = 30f, shine = Math.min(2f, dress.sun);
            if (!wild) {
                float reach = 26f + 54f * shine * (0.3f + 0.7f * dress.glow);
                paint.setShader(new RadialGradient(sunX, sunY, reach, new int[] {Color.argb((int) Math.min(255f, 120f + 80f * shine), 255, 244, 214), Color.argb((int) (52f * shine), 255, 230, 170), 0x00FFE6AA}, new float[] {0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
                to.drawRect(0f, 0f, span, 150f, paint);
                paint.setShader(null);
                paint.setAntiAlias(true);
                paint.setColor(0xFFFFFBEF);
                to.drawCircle(sunX, sunY, 9f * dress.sunSize, paint);
                Path beam = new Path();
                for (int i = 0; i < 4; i++) {
                    double angle = Math.PI * (0.58 + i * 0.13);
                    beam.reset();
                    beam.moveTo(sunX, sunY);
                    beam.lineTo(sunX + (float) Math.cos(angle) * 190f, sunY + (float) Math.sin(angle) * 190f);
                    beam.lineTo(sunX + (float) Math.cos(angle + 0.09) * 190f, sunY + (float) Math.sin(angle + 0.09) * 190f);
                    beam.close();
                    paint.setColor(Color.argb((int) (26f * dress.rays), 255, 244, 205));
                    to.drawPath(beam, paint);
                }
            }
            paint.setShader(null);
            paint.setAntiAlias(false);
            paint.setColor(Color.BLACK);
            float pipeX = span * 0.52f;
            to.drawBitmap(sourcePipe, new Rect(0, 0, 52, 70), new RectF(pipeX, 84f, pipeX + 52f, 154f), paint);
            float dark = 0.55f * Math.min(1.5f, dress.shadows);
            paint.setShader(new LinearGradient(pipeX, 0f, pipeX + 52f, 0f, new int[] {Color.argb((int) (150f * dark), 0, 20, 10), Color.argb((int) (60f * dark), 0, 20, 10), Color.argb((int) (90f * Math.min(1.6f, dress.power)), 255, 250, 210), Color.argb((int) (190f * dark), 0, 20, 10)}, new float[] {0f, 0.35f, 0.66f, 1f}, Shader.TileMode.CLAMP));
            to.drawRect(pipeX + 2f, 84f, pipeX + 50f, 154f, paint);
            paint.setShader(null);
            if (wild) {
                float[] path = {span * 0.80f, -4f, span * 0.74f, 26f, span * 0.82f, 44f, span * 0.72f, 78f, span * 0.77f, 96f, span * 0.70f, 130f};
                paint.setAntiAlias(true);
                paint.setStrokeCap(Paint.Cap.ROUND);
                int[] tints = {0x30A8C4FF, 0x70BCD2FF, 0xFFFFFFFF};
                float[] sizes = {17f, 8f, 3.2f};
                for (int pass = 0; pass < 3; pass++) {
                    paint.setColor(tints[pass]);
                    paint.setStrokeWidth(sizes[pass]);
                    for (int i = 0; i + 3 < path.length; i += 2) to.drawLine(path[i], path[i + 1], path[i + 2], path[i + 3], paint);
                }
                paint.setColor(0x66DCE8FF);
                paint.setStrokeWidth(1f);
                Random dice = new Random(5L);
                for (int i = 0; i < 34; i++) {
                    float x = dice.nextFloat() * span * 1.1f, y = dice.nextFloat() * 150f;
                    to.drawLine(x, y, x - 4f, y + 14f, paint);
                }
                paint.setAntiAlias(false);
            }
            if (dress.haze > 1f && !wild) {
                paint.setColor(Color.argb((int) ((dress.haze - 1f) * 130f), 255, 250, 236));
                to.drawRect(0f, 0f, span, 150f, paint);
            }
            paint.setColor(Color.BLACK);
            to.save();
            to.rotate(-12f, span * 0.27f, 74f);
            to.drawBitmap(sourceBirds[0][1], new Rect(0, 0, sourceBirds[0][1].getWidth(), sourceBirds[0][1].getHeight()), new RectF(span * 0.27f - 20f, 60f, span * 0.27f + 20f, 88f), paint);
            to.restore();
            to.restore();

            Bitmap done = Bitmap.createBitmap(wide, tall, Bitmap.Config.ARGB_8888);
            Canvas last = new Canvas(done);
            ColorMatrix grade = new ColorMatrix();
            grade.setSaturation(Math.min(1.9f, tone.grade[0]));
            float warm = tone.grade[2] * 0.12f, punch = 1f + (tone.grade[1] - 0.2f) * 0.55f, lift = 128f * (1f - punch);
            ColorMatrix tint = new ColorMatrix(new float[] {punch * (1f + warm), 0f, 0f, 0f, lift, 0f, punch, 0f, 0f, lift, 0f, 0f, punch * (1f - warm * 1.3f), 0f, lift, 0f, 0f, 0f, 1f, 0f});
            grade.postConcat(tint);
            Paint finish = new Paint();
            finish.setColorFilter(new ColorMatrixColorFilter(grade));
            last.drawBitmap(raw, 0f, 0f, finish);
            raw.recycle();
            finish.setColorFilter(null);
            finish.setShader(new RadialGradient(wide / 2f, tall / 2f, wide * 0.72f, new int[] {0x00000000, 0x00000000, Color.argb((int) Math.min(230f, 300f * tone.grade[3]), 0, 0, 0)}, new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            last.drawRect(0f, 0f, wide, tall, finish);
            return done;
        }

        private void loadSprites() {
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inScaled = false;
                Bitmap atlas = BitmapFactory.decodeResource(getResources(), R.drawable.atlas, options);
                if (atlas == null) return;
                sourceDay = Bitmap.createBitmap(atlas, 0, 0, SOURCE_WIDTH, SOURCE_HEIGHT);
                sourceNight = Bitmap.createBitmap(atlas, 292, 0, SOURCE_WIDTH, SOURCE_HEIGHT);
                sourceGround = Bitmap.createBitmap(atlas, 584, 0, 336, 112);
                sourceGameOver = Bitmap.createBitmap(atlas, 784, 116, 204, 54);
                atlas.recycle();

                sourcePipe = BitmapFactory.decodeResource(getResources(), R.drawable.pipe_green, options);
                int[][] birdIds = {
                        {R.drawable.yellowbird_upflap, R.drawable.yellowbird_midflap, R.drawable.yellowbird_downflap},
                        {R.drawable.bluebird_upflap, R.drawable.bluebird_midflap, R.drawable.bluebird_downflap},
                        {R.drawable.redbird_upflap, R.drawable.redbird_midflap, R.drawable.redbird_downflap}};
                boolean complete = sourcePipe != null;
                for (int color = 0; color < 3; color++) {
                    for (int frame = 0; frame < 3; frame++) {
                        sourceBirds[color][frame] = BitmapFactory.decodeResource(getResources(), birdIds[color][frame], options);
                        if (sourceBirds[color][frame] == null) complete = false;
                    }
                }

                String packageName = getContext().getPackageName();
                int gearId = getResources().getIdentifier("settingsbutton", "drawable", packageName);
                if (gearId != 0) sourceGear = BitmapFactory.decodeResource(getResources(), gearId, options);

                digitsLoaded = true;
                for (int i = 0; i < 10; i++) {
                    int digitId = getResources().getIdentifier("number_" + i, "drawable", packageName);
                    if (digitId != 0) sourceDigits[i] = BitmapFactory.decodeResource(getResources(), digitId, options);
                    if (sourceDigits[i] == null) digitsLoaded = false;
                }
                spritesLoaded = complete;
            } catch (RuntimeException e) {
                spritesLoaded = false;
            }
        }

        private static Bitmap rescale(Bitmap previous, Bitmap source, float targetWidth, float targetHeight) {
            if (source == null) return null;
            Bitmap scaled = Bitmap.createScaledBitmap(source, Math.max(1, (int) targetWidth), Math.max(1, (int) targetHeight), false);
            return scaled;
        }

        private static Bitmap rescale(Bitmap previous, Bitmap source, float factor) {
            if (source == null) return null;
            return rescale(previous, source, source.getWidth() * factor, source.getHeight() * factor);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            attached = true;
            updateLoop();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            attached = false;
            updateLoop();
        }

        void setHostResumed(boolean resumed) {
            hostResumed = resumed;
            updateLoop();
        }

        private void updateLoop() {
            boolean shouldRun = attached && hostResumed && ready;
            if (shouldRun == running) return;
            running = shouldRun;
            if (running) {
                lastFrameNanos = 0;
                choreographer.postFrameCallback(this);
            } else {
                choreographer.removeFrameCallback(this);
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
            super.onSizeChanged(w, h, oldWidth, oldHeight);
            if (ready && w == width && h == height) return;
            width = w;
            height = h;
            ready = false;
            if (spritesLoaded && w > 0 && h >= MIN_HEIGHT_PX) {
                try {
                    rebuild();
                    ready = true;
                } catch (RuntimeException e) {
                    ready = false;
                }
            }
            updateLoop();
            invalidate();
        }

        private void rebuild() {
            float before = scale, baseBefore = birdBaseX;
            boolean carry = before > 0f && !pipes.isEmpty() && day != null;
            scale = height / (float) SOURCE_HEIGHT;
            fx = scale / REFERENCE_SCALE;

            day = rescale(day, sourceDay, SOURCE_WIDTH * scale, height);
            night = rescale(night, sourceNight, SOURCE_WIDTH * scale, height);
            ground = rescale(ground, sourceGround, scale);
            pipeUp = rescale(pipeUp, sourcePipe, scale);
            Matrix flip = new Matrix();
            flip.setScale(1f, -1f);
            if (sourcePipeDown == null) sourcePipeDown = Bitmap.createBitmap(sourcePipe, 0, 0, sourcePipe.getWidth(), sourcePipe.getHeight(), flip, false);
            pipeDown = Bitmap.createBitmap(pipeUp, 0, 0, pipeUp.getWidth(), pipeUp.getHeight(), flip, true);
            for (int color = 0; color < 3; color++) {
                for (int frame = 0; frame < 3; frame++) {
                    birds[color][frame] = rescale(birds[color][frame], sourceBirds[color][frame], scale);
                }
            }
            for (int i = 0; i < 10; i++) digits[i] = rescale(digits[i], sourceDigits[i], scale);
            gear = rescale(gear, sourceGear, scale * 0.75f);
            gameOver = rescale(gameOver, sourceGameOver, scale);

            groundTop = height - ground.getHeight();
            maxMoveRange = height * 0.08f;
            hitboxPaint.setStrokeWidth(Math.max(2f, 1.5f * scale));

            float shineWidth = Math.max(1f, 100f * fx);
            shinePeriod = shineWidth * 2f;
            shineShader = new LinearGradient(0, 0, shineWidth, 0,
                    new int[]{Color.argb(0, 255, 215, 0), Color.argb(150, 255, 255, 100), Color.argb(0, 255, 215, 0)},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.MIRROR);
            goldenPaint.setShader(shineShader);

            weather.resize(width, height, fx);
            weather.setType(weatherNow());

            trailCount = 0;
            held = false;
            stepAccumulator = 0f;
            if (carry) {
                float ratio = scale / before;
                tune();
                pipeGap = gapAim;
                pipeSpacing = spacingAim;
                for (int i = 0; i < pipes.size(); i++) {
                    PreviewPipe pipe = pipes.get(i);
                    pipe.x = birdBaseX + (pipe.x - baseBefore) * ratio;
                    pipe.offset *= ratio;
                }
                moveRange *= ratio;
                birdX = birdBaseX;
                birdY *= ratio;
                birdVelocity *= ratio;
                backgroundX = backgroundX * ratio % day.getWidth();
                groundX = groundX * ratio % ground.getWidth();
                relayoutPipes();
            } else {
                rollSpeed();
                tune();
                spawnPipes();
                birdX = birdBaseX;
                birdY = groundTop / 2f;
                birdVelocity = 0f;
                birdRotation = 0f;
                backgroundX = 0f;
                groundX = 0f;
            }
            remember();
        }

        private void remember() {
            lastWeather = config.weather;
            lastReverse = config.reversePipes;
            lastSpacing = config.pipeSpacing;
            lastSpeedVariation = config.speedVariation;
            lastTier1 = config.moveTier1;
            lastTier2 = config.moveTier2;
            lastRamp = config.speedRamp;
            lastShrink = config.gapShrink;
        }

        private void rollSpeed() {
            float spread = Math.max(0f, Math.min(1f, config.speedVariation));
            speedVariation = 1f + (random.nextFloat() - 0.5f) * 2f * spread;
            lastSpeedRoll = clock;
        }

        private void tune() {
            float direction = config.reversePipes ? -1f : 1f;
            float flip = config.upsideDown ? -1f : 1f;
            float baseGravity = GRAVITY_PER_FRAME * scale * TARGET_FPS * TARGET_FPS;

            float tensOfPoints = Math.max(0, score) / 10f;
            float topSpeed = Math.max(1f, config.rampTopSpeed);
            float smallestGap = Math.max(10, Math.min(100, config.rampMinGap)) / 100f;
            float speedRamp = Math.min(topSpeed, 1f + Math.max(0, config.speedRamp) / 100f * tensOfPoints);
            float gapSqueeze = Math.max(smallestGap, 1f - Math.max(0, config.gapShrink) / 100f * tensOfPoints);
            tunedScore = score;

            gapAim = 48f * scale * 2.2f * Math.max(0.1f, config.pipeGap) * gapSqueeze;
            float spacing = SOURCE_WIDTH * 0.68f * scale * Math.max(0.1f, config.pipeSpacing);
            spacingAim = Math.max(spacing, width / (float) (MAX_PIPES - 3));
            if (pipes.isEmpty()) {
                pipeGap = gapAim;
                pipeSpacing = spacingAim;
            }
            pipeSpeed = PIPE_SPEED_PER_FRAME * scale * TARGET_FPS * config.gameSpeed * speedVariation * direction * speedRamp;
            if (config.birdPosition == DEFAULT_BIRD_POSITION) {
                birdBaseX = config.reversePipes ? width * 2f / 3f : width / 3f;
            } else {
                float share = Math.max(10, Math.min(90, config.birdPosition)) / 100f;
                birdBaseX = width * (config.reversePipes ? 1f - share : share);
            }
            gravity = baseGravity * config.gravity * flip;
            flapVelocity = FLAP_PER_FRAME * scale * TARGET_FPS * config.jump * flip;
            jetpackThrust = baseGravity * 1.3f * config.jump * flip;
            rotationDelay = ROTATION_DELAY_PER_FRAME * scale * TARGET_FPS * config.hangDelay;
            fallLimit = Math.abs(FLAP_PER_FRAME * scale * TARGET_FPS) * Math.max(0f, config.maxFallSpeed);
        }

        private int requiredPipes() {
            int needed = (int) Math.ceil(width / pipeSpacing) + 2;
            return Math.max(3, Math.min(MAX_PIPES, needed));
        }

        private void spawnPipes() {
            pipes.clear();
            float direction = config.reversePipes ? -1f : 1f;
            float first = config.reversePipes
                    ? birdBaseX - pipeSpacing * 0.75f - pipeUp.getWidth()
                    : birdBaseX + pipeSpacing * 0.75f;
            int count = requiredPipes();
            for (int i = 0; i < count; i++) {
                PreviewPipe pipe = new PreviewPipe();
                pipe.randomize(random);
                pipe.x = first + i * pipeSpacing * direction;
                pipes.add(pipe);
            }
        }

        private void relayoutPipes() {
            if (pipes.isEmpty()) {
                spawnPipes();
                return;
            }
            final float direction = config.reversePipes ? -1f : 1f;
            Collections.sort(pipes, (a, b) -> Float.compare(a.x * direction, b.x * direction));
            int count = requiredPipes(), middle = 0;
            for (int i = 1; i < pipes.size(); i++) if (Math.abs(pipes.get(i).x - birdX) < Math.abs(pipes.get(middle).x - birdX)) middle = i;
            float anchor = pipes.get(middle).x;
            while (pipes.size() > count && middle < pipes.size() - 1) pipes.remove(pipes.size() - 1);
            while (pipes.size() < count) {
                PreviewPipe pipe = new PreviewPipe();
                pipe.randomize(random);
                pipes.add(pipe);
            }
            for (int i = 0; i < pipes.size(); i++) pipes.get(i).x = anchor + (i - middle) * pipeSpacing * direction;
        }

        void onConfigChanged() {
            if (!ready) return;
            boolean reverseChanged = config.reversePipes != lastReverse;
            if (config.speedVariation != lastSpeedVariation) rollSpeed();
            if (config.speedRamp != lastRamp || config.gapShrink != lastShrink) restartScore();
            tune();
            if (reverseChanged) spawnPipes();
            if (config.weather != lastWeather) {
                weather.setType(weatherNow());
                if (config.weather == WEATHER_STORM) strike();
            }
            if (!config.birdTrail) trailCount = 0;
            if (config.moveTier1 != lastTier1 || config.moveTier2 != lastTier2) {
                tier1Reached = false;
                tier2Reached = false;
            }
            remember();
            invalidate();
        }

        void demo(int type) {
            if (!ready) return;
            if (type == DEMO_SHAKE) {
                startShake(5f, 0.4f);
            } else if (type == DEMO_DIM) {
                dimTimer = DIM_PEEK_SEC;
            } else if (type == DEMO_HITBOX) {
                hitboxTimer = HITBOX_PEEK_SEC;
            } else if (type == DEMO_FLASH) {
                if (weatherNow() == WEATHER_STORM && clock > nextFlashDemo) {
                    nextFlashDemo = clock + 0.7;
                    strike();
                }
            } else if (type == DEMO_STRIKE) {
                weather.strikeAt(birdX, birdY);
                litHit(1f);
                burntTimer = 1.5f;
                whiteFlash();
                startShake(15f, 0.8f);
            } else if (type == DEMO_MEGA_STRIKE) {
                weather.megaStrike(birdX, birdY);
                litHit(1.6f);
                burntTimer = 2.5f;
                whiteFlash();
                startShake(25f, 1.5f);
            } else if (type == DEMO_CRASH_FLASH) {
                if (config.crashFlash) {
                    int index = config.crashFlashColor >= 0 && config.crashFlashColor < CRASH_FLASH_COLORS.length ? config.crashFlashColor : 0;
                    startFlash(CRASH_FLASH_COLORS[index], 255f * Math.max(0, Math.min(100, config.crashFlashStrength)) / 100f,
                            Math.max(10, config.crashFlashLength) / 1000f, config.crashFlashFade == FLASH_FADE_SHARP);
                    startShake(5f, 0.4f);
                }
            } else if (type == DEMO_MOVING_PIPES || type == DEMO_FAST_PIPES) {
                moveTimer = Math.max(moveTimer, MOVING_PEEK_SEC);
                moveSpeed = type == DEMO_FAST_PIPES ? MOVE_SPEED_TIER_2 : MOVE_SPEED_TIER_1;
            }
            invalidate();
        }

        private void restartScore() {
            score = 0;
            tier1Reached = false;
            tier2Reached = false;
        }

        private void litHit(float power) {
            litStrike(birdX, birdY, true);
            litHitAt = clock;
            litHitPower = power;
        }

        private void strike() {
            weather.strikeRandom();
            litStrike((0.12f + 0.76f * random.nextFloat()) * width, groundTop, false);
            startShake(7f, 0.5f);
        }

        private void whiteFlash() {
            startFlash(Color.WHITE, light != null && light.lit() ? 70f * Math.min(1f, lightLook.flash) : 255f, 0.17f, false);
        }

        private void startFlash(int color, float peak, float length, boolean sharp) {
            flashColor = color;
            flashPeak = peak;
            flash = peak;
            flashLength = Math.max(0.01f, length);
            flashElapsed = 0f;
            flashSharp = sharp;
        }

        private void startShake(float magnitude, float duration) {
            if (!config.screenShake) return;
            shakeMagnitude = magnitude * scale * Math.max(0f, config.shakeStrength);
            shakeTimer = duration;
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running) return;
            choreographer.postFrameCallback(this);
            if (lastFrameNanos == 0) {
                lastFrameNanos = frameTimeNanos;
                return;
            }
            float delta = (frameTimeNanos - lastFrameNanos) / 1_000_000_000f;
            lastFrameNanos = frameTimeNanos;
            if (delta <= 0f || !ready) return;
            mixLight(delta);
            if (config.fixedStep) {
                stepAccumulator += Math.min(delta, 6f / 60f);
                int steps = 0;
                while (stepAccumulator >= STEP_SEC && steps < 8) {
                    pastBirdX = birdX;
                    pastBirdY = birdY;
                    pastBirdRotation = birdRotation;
                    for (int i = 0; i < pipes.size(); i++) pipes.get(i).past = pipes.get(i).offset;
                    held = true;
                    update(STEP_SEC);
                    stepAccumulator -= STEP_SEC;
                    steps++;
                }
            } else {
                held = false;
                stepAccumulator = 0f;
                update(Math.min(delta, MAX_FRAME_DELTA));
            }
            invalidate();
        }

        private static final float STEP_SEC = 1f / 60f;
        private float pastBirdX, pastBirdY, pastBirdRotation, keptBirdX, keptBirdY, keptBirdRotation, keptBackX, keptGroundX;
        private double keptClock;
        private boolean held, showing;
        private float gapAim, spacingAim, skyShare = -1f, nightEase = -1f;

        private void showBetween() {
            showing = held && config.fixedStep && stepAccumulator < STEP_SEC;
            if (!showing) return;
            float lag = STEP_SEC - Math.max(0f, stepAccumulator), back = lag / STEP_SEC;
            keptBirdX = birdX;
            keptBirdY = birdY;
            keptBirdRotation = birdRotation;
            keptBackX = backgroundX;
            keptGroundX = groundX;
            keptClock = clock;
            clock -= lag;
            if (Math.abs(pastBirdY - birdY) < height * 0.2f) {
                birdX += (pastBirdX - birdX) * back;
                birdY += (pastBirdY - birdY) * back;
                birdRotation += (pastBirdRotation - birdRotation) * back;
            }
            backgroundX = (backgroundX + pipeSpeed * config.bgScroll * lag) % day.getWidth();
            groundX = (groundX + pipeSpeed * config.groundScroll * lag) % ground.getWidth();
            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                pipe.keptX = pipe.x;
                pipe.keptOffset = pipe.offset;
                pipe.x += pipeSpeed * lag;
                pipe.offset += (pipe.past - pipe.offset) * back;
            }
        }

        private void showNow() {
            if (!showing) return;
            showing = false;
            birdX = keptBirdX;
            birdY = keptBirdY;
            birdRotation = keptBirdRotation;
            backgroundX = keptBackX;
            groundX = keptGroundX;
            clock = keptClock;
            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                pipe.x = pipe.keptX;
                pipe.offset = pipe.keptOffset;
            }
        }

        private void settleLayout(float dt) {
            float ease = 1f - (float) Math.exp(-dt * 11f);
            if (pipeGap != gapAim) {
                pipeGap += (gapAim - pipeGap) * ease;
                if (Math.abs(gapAim - pipeGap) < 0.25f) pipeGap = gapAim;
            }
            if (pipeSpacing != spacingAim) {
                pipeSpacing += (spacingAim - pipeSpacing) * ease;
                if (Math.abs(spacingAim - pipeSpacing) < 0.25f) pipeSpacing = spacingAim;
                relayoutPipes();
            }
        }

        private void update(float dt) {
            clock += dt;
            settleLayout(dt);
            float dark = nightNow() > 0.5f ? 1f : 0f;
            nightEase = nightEase < 0f ? dark : nightEase + Math.max(-dt * 1.2f, Math.min(dt * 1.2f, dark - nightEase));
            float previousX = birdX;
            float previousY = birdY;
            float previousRotation = birdRotation;

            if (clock - lastBirdSwap > RANDOM_BIRD_SEC) {
                lastBirdSwap = clock;
                randomBird = (randomBird + 1 + random.nextInt(2)) % 3;
            }
            if (clock - lastBackgroundSwap > RANDOM_BACKGROUND_SEC) {
                lastBackgroundSwap = clock;
                randomNight = !randomNight;
            }
            if (config.speedVariation > 0f && clock - lastSpeedRoll > SPEED_REROLL_SEC) {
                rollSpeed();
                tune();
            }
            birdColorIndex = config.birdColor >= 0 && config.birdColor <= 2 ? config.birdColor : randomBird;

            backgroundX = (backgroundX - pipeSpeed * config.bgScroll * dt) % day.getWidth();
            groundX = (groundX - pipeSpeed * config.groundScroll * dt) % ground.getWidth();
            rainbowHue = (rainbowHue + 150f * dt) % 360f;
            shineOffset = (shineOffset + 200f * fx * dt) % shinePeriod;
            if (config.dayNight) {
                float cycle = Math.max(5, config.dayNightLength) / DAY_NIGHT_SPEED_UP;
                dayNightProgress = (dayNightProgress + dt / cycle) % 1f;
            }

            if (shakeTimer > 0f) shakeTimer -= dt;
            if (flash > 0f) {
                flashElapsed += dt;
                float left = Math.max(0f, 1f - flashElapsed / flashLength);
                flash = flashPeak * (flashSharp ? left * left * left * left * left : left);
            }
            if (burntTimer > 0f) burntTimer -= dt;
            if (dimTimer > 0f) dimTimer -= dt;
            if (hitboxTimer > 0f) hitboxTimer -= dt;

            updatePipes(dt);
            updateBird(dt);
            updateBirdRect();
            if (config.birdTrail) recordTrail();

            if (weatherNow() > 0) {
                weather.update(dt, pipeSpeed * 0.1f, birdRect, light != null && light.lit());
                if (weatherNow() == WEATHER_STORM && random.nextFloat() < LIGHTNING_PER_SEC * dt) strike();
            }
            updateBlur(dt, previousX, previousY, previousRotation);
        }

        private boolean isGolden(PreviewPipe pipe) {
            return config.goldenPipes && pipe.goldenRoll < config.goldenChance;
        }

        private float gapTop(PreviewPipe pipe) {
            float variation = Math.max(0.001f, config.pipeVariation);
            float marginPercent = Math.max(0f, Math.min(0.49f, 0.08f / variation));
            float margin = groundTop * marginPercent;
            float available = groundTop - 2f * margin - pipeGap;
            float base = available <= 0f ? groundTop / 2f - pipeGap / 2f : margin + pipe.heightRoll * available;
            if (config.gapPlacement == GAP_PLACEMENT_CLASSIC) {
                float spread = CLASSIC_GAP_BOTTOM_SPREAD * Math.max(0f, config.pipeVariation);
                float bottom = (CLASSIC_GAP_BOTTOM_CENTER + (pipe.heightRoll - 0.5f) * spread) * scale;
                float lowest = groundTop - pipeGap;
                base = lowest <= 0f ? lowest / 2f : Math.max(0f, Math.min(lowest, bottom - pipeGap));
            }
            return base + pipe.offset;
        }

        private float gapTopAt(PreviewPipe pipe, float shift, float time) {
            if (moveRange <= 0f) return gapTop(pipe);
            boolean moving = config.movingPipes && moveTimer > time;
            float counter = moveCounter + (moving ? moveSpeed * TARGET_FPS * time : 0f);
            float phase = (pipe.x - shift) / Math.max(1f, 500f * fx) * (float) Math.PI;
            return gapTop(pipe) - pipe.offset + (float) Math.sin(counter + phase) * moveRange;
        }

        private void updatePipes(float dt) {
            boolean reverse = config.reversePipes;
            float direction = reverse ? -1f : 1f;
            float pipeWidth = pipeUp.getWidth();
            float visualWidth = pipeWidth * Math.max(0.1f, config.pipeWidth);

            if (config.movingPipes && score >= config.moveTier1 && !tier1Reached) {
                tier1Reached = true;
                moveTimer = MOVING_PIPES_SEC;
                moveSpeed = MOVE_SPEED_TIER_1;
            }
            if (config.movingPipes && score >= config.moveTier2 && !tier2Reached) {
                tier2Reached = true;
                moveTimer = MOVING_PIPES_SEC;
                moveSpeed = MOVE_SPEED_TIER_2;
            }
            if (moveTimer > 0f) moveTimer -= dt;
            if (config.movingPipes && moveTimer > 0f) {
                moveCounter += moveSpeed * TARGET_FPS * dt;
                moveRange = Math.min(maxMoveRange, moveRange + 0.15f * scale * TARGET_FPS * dt);
            } else {
                moveRange = Math.max(0f, moveRange - maxMoveRange * 3f * dt);
            }
            float waveLength = Math.max(1f, 500f * fx);

            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                pipe.x -= pipeSpeed * dt;
                pipe.offset = moveRange > 0f ? (float) Math.sin(moveCounter + pipe.x / waveLength * Math.PI) * moveRange : 0f;

                float share = config.scorePoint == SCORE_POINT_START ? 0f : config.scorePoint == SCORE_POINT_MIDDLE ? 0.5f : 1f;
                boolean passed = reverse ? pipe.x + pipeWidth * (1f - share) > birdX : pipe.x + pipeWidth * share < birdX;
                if (config.scorePoint == SCORE_POINT_CLASSIC) {
                    passed = reverse ? pipe.x + pipeWidth >= birdRect.right : pipe.x <= birdRect.left;
                }
                if (!pipe.scored && passed) {
                    pipe.scored = true;
                    score += Math.max(0, config.scoreMultiplier);
                    if (isGolden(pipe)) score += Math.max(0, config.goldenBonus);
                    boolean growing = config.speedRamp > 0 || config.gapShrink > 0;
                    if (score > MAX_SCORE || score < 0 || (growing && score >= RAMP_LOOP_SCORE)) restartScore();
                }

                boolean gone = reverse ? pipe.x - visualWidth > width : pipe.x + visualWidth < 0f;
                if (gone) {
                    pipe.x += pipes.size() * pipeSpacing * direction;
                    pipe.randomize(random);
                }
            }
            if (score != tunedScore) tune();
        }

        private PreviewPipe nextPipe(float shift, float pilotX, float birdHalfWidth, float pipeLeftInset, float visualWidth) {
            PreviewPipe best = null;
            float bestDistance = Float.MAX_VALUE;
            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                float left = pipe.x - shift - pipeLeftInset;
                float distance = config.reversePipes
                        ? (pilotX + birdHalfWidth) - left
                        : (left + visualWidth) - (pilotX - birdHalfWidth);
                if (distance >= 0f && distance < bestDistance) {
                    bestDistance = distance;
                    best = pipe;
                }
            }
            return best;
        }

        private boolean wantsLift(float y, float velocity, float top, float halfHeight) {
            boolean flipped = config.upsideDown;
            if (config.jetpack) {
                float side = flipped ? -1f : 1f;
                float aim = (top + pipeGap / 2f) * side;
                float position = y * side;
                float speed = velocity * side;
                float pull = Math.abs(gravity);
                float push = Math.abs(jetpackThrust) - pull;
                float rest;
                if (speed < 0f) rest = pull > 0f ? position - speed * speed / (2f * pull) : -Float.MAX_VALUE;
                else rest = push > 0f ? position + speed * speed / (2f * push) : Float.MAX_VALUE;
                return rest > aim;
            }
            float margin = pipeGap * 0.14f;
            return flipped ? y < top + halfHeight + margin : y > top + pipeGap - halfHeight - margin;
        }

        private float flightCost(boolean liftNow, int waitSteps, float halfWidth, float halfHeight) {
            boolean flipped = config.upsideDown;
            float pipeWidth = pipeUp.getWidth();
            float visualWidth = pipeWidth * Math.max(0.1f, config.pipeWidth);
            float inset = (visualWidth - pipeWidth) / 2f;
            float y = birdY;
            float velocity = birdVelocity;
            float sinceFlap = (float) (clock - lastFlap);
            float drift = Math.min(width, SOURCE_WIDTH * scale) * 0.15f * config.drunkStrength;
            float cost = 0f;

            for (int step = 0; step < PILOT_STEPS; step++) {
                float time = PILOT_STEP_SEC * step;
                float shift = pipeSpeed * time;
                float pilotX = config.drunk
                        ? birdBaseX + (float) Math.sin(drunkPhase + 2f * (time + PILOT_STEP_SEC)) * drift
                        : birdX;
                PreviewPipe next = nextPipe(shift, pilotX, halfWidth, inset, visualWidth);
                float top = next != null ? gapTopAt(next, shift, time) : groundTop / 2f - pipeGap / 2f;
                float bottom = top + pipeGap;

                boolean lift;
                if (step == 0) lift = liftNow;
                else if (step <= waitSteps) lift = config.jetpack && liftNow;
                else lift = wantsLift(y, velocity, top, halfHeight);
                if (config.jetpack) {
                    if (lift) velocity -= jetpackThrust * PILOT_STEP_SEC;
                } else if (lift && sinceFlap > FLAP_COOLDOWN_SEC) {
                    velocity = flapVelocity;
                    sinceFlap = 0f;
                }
                float nextVelocity = velocity + gravity * PILOT_STEP_SEC;
                float cappedVelocity = capFall(nextVelocity);
                if (pixelSteps()) y = moveBird(y, cappedVelocity * PILOT_STEP_SEC);
                else if (cappedVelocity != nextVelocity) y += cappedVelocity * PILOT_STEP_SEC;
                else y += velocity * PILOT_STEP_SEC + gravity * PILOT_STEP_SEC * (PILOT_STEP_SEC + pilotFrameDelta) / 2f;
                velocity = cappedVelocity;
                sinceFlap += PILOT_STEP_SEC;

                boolean crashed = flipped ? y - halfHeight < 0f : y + halfHeight > groundTop;
                if (flipped && y + halfHeight > groundTop) {
                    y = groundTop - halfHeight;
                    if (velocity > 0f) velocity = 0f;
                }
                if (!flipped && y < ceilingY(halfHeight)) {
                    y = ceilingY(halfHeight);
                    if (velocity < 0f) velocity = 0f;
                }
                if (next != null && !crashed) {
                    float left = next.x - shift - inset;
                    boolean inside = pilotX + halfWidth > left && pilotX - halfWidth < left + visualWidth;
                    crashed = inside && (y - halfHeight < top || y + halfHeight > bottom);
                }
                if (crashed) return cost + PILOT_CRASH_COST - step;
                cost += Math.abs(y - (top + bottom) / 2f) / pipeGap * 0.01f;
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

        private void updateBird(float dt) {
            boolean flipped = config.upsideDown;
            float size = Math.max(0.1f, config.birdSize);
            Bitmap sprite = birds[birdColorIndex][1];
            float halfHeight = sprite.getHeight() * size / 2f;
            float hitbox = Math.max(0f, config.birdHitbox);
            boolean square = config.hitboxShape == HITBOX_SHAPE_SQUARE;
            float boxWidth = square ? SQUARE_HITBOX_SIZE * scale : sprite.getWidth() * 0.8f;
            float boxHeight = square ? SQUARE_HITBOX_SIZE * scale : sprite.getHeight() * 0.8f;
            float pilotHalfWidth = boxWidth * hitbox * size / 2f + sprite.getWidth() * size * 0.1f;
            float pilotHalfHeight = Math.max(halfHeight, boxHeight * hitbox * size / 2f + sprite.getHeight() * size * 0.1f);
            pilotFrameDelta = dt;

            if (config.drunk) {
                drunkPhase += dt * 2f;
                float drift = Math.min(width, SOURCE_WIDTH * scale) * 0.15f * config.drunkStrength;
                birdX = birdBaseX + (float) Math.sin(drunkPhase) * drift;
            } else {
                birdX = birdBaseX;
            }

            thrusting = false;
            boolean canAct = config.jetpack || clock - lastFlap > FLAP_COOLDOWN_SEC;
            if (canAct && bestFlightCost(true, pilotHalfWidth, pilotHalfHeight) < bestFlightCost(false, pilotHalfWidth, pilotHalfHeight)) {
                if (config.jetpack) {
                    thrusting = true;
                    birdVelocity -= jetpackThrust * dt;
                    kickTilt();
                } else {
                    flap();
                }
            }

            birdVelocity = capFall(birdVelocity + gravity * dt);
            birdY = moveBird(birdY, birdVelocity * dt);

            if (flipped) {
                if (birdY - halfHeight < 0f) {
                    birdY = halfHeight;
                    bounce();
                }
                if (birdY + halfHeight > groundTop) {
                    birdY = groundTop - halfHeight;
                    if (birdVelocity > 0f) birdVelocity = 0f;
                }
            } else {
                float ceiling = ceilingY(halfHeight);
                if (birdY < ceiling) {
                    birdY = ceiling;
                    if (birdVelocity < 0f) birdVelocity = 0f;
                }
                if (birdY + halfHeight > groundTop) {
                    birdY = groundTop - halfHeight;
                    bounce();
                }
            }

            if (!config.birdTilt) {
                birdRotation = 0f;
            } else {
                float up = Math.max(0, Math.min(90, config.maxTiltUp));
                float down = Math.max(0, Math.min(90, config.maxTiltDown));
                float turn = Math.max(0.05f, config.tiltSpeed);
                if (config.tiltStyle == TILT_STYLE_CLASSIC) {
                    float side = flipped ? -1f : 1f;
                    float angle = birdRotation * side + tiltVelocity * dt;
                    tiltVelocity += CLASSIC_TILT_PULL_PER_SEC2 * turn * turn * dt;
                    birdRotation = Math.max(-up, Math.min(down, angle)) * side;
                } else if (flipped) {
                    if (birdVelocity > 0f) birdRotation = Math.min(up, birdRotation + ROTATION_UP_PER_SEC * turn * dt);
                    else if (birdVelocity < -rotationDelay) birdRotation = Math.max(-down, birdRotation - ROTATION_DOWN_PER_SEC * turn * dt);
                } else {
                    if (birdVelocity < 0f) birdRotation = Math.max(-up, birdRotation - ROTATION_UP_PER_SEC * turn * dt);
                    else if (birdVelocity > rotationDelay) birdRotation = Math.min(down, birdRotation + ROTATION_DOWN_PER_SEC * turn * dt);
                }
            }

            boolean recentlyFlapped = clock - lastFlap < FLAP_ANIMATION_SEC;
            boolean flapping = (config.wingAnimation && (config.keepFlapping || recentlyFlapped)) || (config.jetpack && thrusting);
            float wingSpeed = Math.max(0.1f, Math.min(10f, config.wingSpeed));
            birdFrame = flapping ? (int) (clock / (WING_FRAME_SEC / wingSpeed)) % 3 : 1;
        }

        private boolean pixelSteps() {
            return config.pixelSteps && config.fixedStep;
        }

        private float moveBird(float y, float travel) {
            if (!pixelSteps()) return y + travel;
            float source = (y + travel) / scale;
            float snapped = config.upsideDown
                    ? (float) Math.ceil(source - PIXEL_STEP_EPSILON)
                    : (float) Math.floor(source + PIXEL_STEP_EPSILON);
            return snapped * scale;
        }

        private void kickTilt() {
            tiltVelocity = CLASSIC_TILT_KICK_PER_SEC * Math.max(0.05f, config.tiltSpeed);
        }

        private float capFall(float velocity) {
            if (config.maxFallSpeed <= 0f) return velocity;
            return config.upsideDown ? Math.max(-fallLimit, velocity) : Math.min(fallLimit, velocity);
        }

        private float ceilingY(float halfHeight) {
            return config.ceiling ? -halfHeight * 1.8f : -height * 0.5f;
        }

        private void flap() {
            birdVelocity = flapVelocity;
            lastFlap = clock;
            kickTilt();
        }

        private void bounce() {
            if (config.jetpack) birdVelocity = 0f;
            else flap();
        }

        private void updateBirdRect() {
            Bitmap sprite = birds[birdColorIndex][birdFrame];
            float size = Math.max(0.1f, config.birdSize);
            float hitbox = Math.max(0f, config.birdHitbox);
            float halfWidth = sprite.getWidth() * 0.8f * hitbox * size / 2f;
            float halfHeight = sprite.getHeight() * 0.8f * hitbox * size / 2f;
            if (config.hitboxShape == HITBOX_SHAPE_SQUARE) {
                halfWidth = SQUARE_HITBOX_SIZE * scale * hitbox * size / 2f;
                halfHeight = halfWidth;
            }
            birdRect.set((int) (birdX - halfWidth), (int) (birdY - halfHeight), (int) (birdX + halfWidth), (int) (birdY + halfHeight));
        }

        private void recordTrail() {
            int index;
            if (trailCount < TRAIL_LENGTH) {
                index = (trailStart + trailCount) % TRAIL_LENGTH;
                trailCount++;
            } else {
                index = trailStart;
                trailStart = (trailStart + 1) % TRAIL_LENGTH;
            }
            trailX[index] = birdX;
            trailY[index] = birdY;
            trailRotation[index] = birdRotation;
            trailColor[index] = birdColorIndex;
            trailFrame[index] = birdFrame;
            trailHue[index] = config.rainbowBird ? rainbowHue : (config.birdHue != 0 ? config.birdHue : -1f);
        }

        private void updateBlur(float dt, float previousX, float previousY, float previousRotation) {
            if (!config.motionBlur) {
                backgroundBlur = 0f;
                groundBlur = 0f;
                pipeBlur = 0f;
                birdBlurX = 0f;
                birdBlurY = 0f;
                birdBlurRotation = 0f;
                return;
            }
            float strength = Math.max(1f, Math.min(10f, config.blurStrength));
            float shutter = BLUR_SHUTTER_SEC * strength;
            float limit = BLUR_MAX_LENGTH * scale;
            float travel = Math.abs(pipeSpeed) * shutter;
            backgroundBlur = Math.min(limit, travel * Math.abs(config.bgScroll));
            groundBlur = Math.min(limit, travel * Math.abs(config.groundScroll));
            pipeBlur = Math.min(limit, travel);

            float exposure = shutter / dt;
            birdBlurX = (birdX - previousX) * exposure;
            birdBlurY = (birdY - previousY) * exposure;
            birdBlurRotation = (birdRotation - previousRotation) * exposure;
            float length = (float) Math.hypot(birdBlurX, birdBlurY);
            if (length > limit) {
                float shrink = limit / length;
                birdBlurX *= shrink;
                birdBlurY *= shrink;
                birdBlurRotation *= shrink;
            }
            birdBlurRotation = Math.max(-BLUR_MAX_ROTATION, Math.min(BLUR_MAX_ROTATION, birdBlurRotation));
        }

        private int blurSamples(float length) {
            if (length < 1f) return 1;
            int samples = (int) Math.ceil(length / Math.max(1f, scale)) + 1;
            return Math.max(2, Math.min(MAX_BLUR_SAMPLES, samples));
        }

        private static float samplePosition(int index, int samples) {
            return (index + 0.5f) / samples - 0.5f;
        }

        private static int sampleAlpha(int total, int index, int samples) {
            return Math.round(total * (index + 1) / (float) samples) - Math.round(total * index / (float) samples);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!ready) return;
            showBetween();
            try {
                drawAll(canvas);
            } finally {
                showNow();
            }
        }

        private void drawAll(Canvas canvas) {
            boolean shaking = shakeTimer > 0f;
            float shiftX = 0f, shiftY = 0f;
            if (shaking) {
                float magnitude = shakeMagnitude * (shakeTimer / 0.5f);
                shiftX = (random.nextFloat() - 0.5f) * 2f * magnitude;
                shiftY = (random.nextFloat() - 0.5f) * 2f * magnitude;
            }
            boolean lit = drawLit(shiftX, shiftY);
            float mix = lit ? litMix * litMix * (3f - 2f * litMix) : 0f;
            boolean plain = mix < 1f, blend = plain && mix > 0f;
            if (shaking && !lit) canvas.drawColor(Color.BLACK);

            canvas.save();
            canvas.translate(shiftX, shiftY);
            if (config.upsideDown) canvas.scale(1f, -1f, width / 2f, height / 2f);

            if (blend) canvas.saveLayerAlpha(null, Math.round(255f * (1f - mix)));
            if (plain) {
                drawBackground(canvas);
                if (weatherNow() > 0) weather.drawBack(canvas);
                drawPipes(canvas);
                drawGround(canvas);
                drawTrail(canvas);
                drawBird(canvas);
                if (weatherNow() > 0) {
                    weather.drawFront(canvas);
                    weather.drawOverlay(canvas);
                }
            }
            if (blend) canvas.restore();
            if (hitboxTimer > 0f || config.showHitboxes) {
                hitboxPaint.setAlpha(config.showHitboxes ? 255 : Math.round(255f * Math.min(1f, hitboxTimer / 0.6f)));
                canvas.drawRect(birdRect.left, birdRect.top, birdRect.right, birdRect.bottom, hitboxPaint);
            }
            canvas.restore();

            drawHud(canvas);
        }

        private void drawBackground(Canvas canvas) {
            int samples = blurSamples(backgroundBlur);
            boolean turning = config.dayNight && scene == 0;
            if (nightEase < 0f) nightEase = nightNow() > 0.5f ? 1f : 0f;
            float ease = nightEase * nightEase * (3f - 2f * nightEase);
            float amount = turning ? (float) (1 - Math.cos(dayNightProgress * 2 * Math.PI)) / 2f : ease;
            int nightAlpha = Math.max(0, Math.min(255, (int) (amount * 255)));
            if (nightAlpha < 255) drawExposedBackground(canvas, day, samples);
            if (nightAlpha == 255) {
                drawExposedBackground(canvas, night, samples);
            } else if (nightAlpha > 0 && samples > 1) {
                canvas.saveLayerAlpha(null, nightAlpha);
                drawExposedBackground(canvas, night, samples);
                canvas.restore();
            } else if (nightAlpha > 0) {
                nightPaint.setAlpha(nightAlpha);
                drawBackgroundTiles(canvas, night, nightPaint, 0f);
            }
        }

        private void drawExposedBackground(Canvas canvas, Bitmap bitmap, int samples) {
            for (int sample = 0; sample < samples; sample++) {
                pixelPaint.setAlpha(255 / (sample + 1));
                drawBackgroundTiles(canvas, bitmap, pixelPaint, samplePosition(sample, samples) * backgroundBlur);
            }
            pixelPaint.setAlpha(255);
        }

        private void drawBackgroundTiles(Canvas canvas, Bitmap bitmap, Paint paint, float shift) {
            float tile = bitmap.getWidth();
            float start = (backgroundX + shift) % tile;
            if (start > 0f) start -= tile;
            for (float x = start - tile; x < width + tile; x += tile) {
                canvas.drawBitmap(bitmap, x, 0f, paint);
            }
        }

        private void drawPipes(Canvas canvas) {
            int samples = blurSamples(pipeBlur);
            boolean blurred = samples > 1;
            float reach = blurred ? pipeBlur / 2f : 0f;
            float pipeWidth = pipeUp.getWidth();
            float pipeHeight = pipeUp.getHeight();
            float visualWidth = pipeWidth * Math.max(0.1f, config.pipeWidth);
            boolean shineReady = false;

            if (blurred) canvas.saveLayer(0f, -1f, width, groundTop, null);

            for (int i = 0; i < pipes.size(); i++) {
                PreviewPipe pipe = pipes.get(i);
                float left = pipe.x - (visualWidth - pipeWidth) / 2f;
                float right = left + visualWidth;
                if (right + reach < 0f || left - reach > width) continue;

                float top = gapTop(pipe);
                float topY = top - pipeHeight;
                float bottomY = top + pipeGap;
                int color = config.randomPipeColors ? pipe.randomColor : config.pipeColor;
                pipePaint.setColorFilter(color > 0 && color < PIPE_COLOR_COUNT ? pipeFilters[color] : null);

                if (blurred) pipePaint.setXfermode(additive);
                for (int sample = 0; sample < samples; sample++) {
                    float shift = samplePosition(sample, samples) * pipeBlur;
                    if (blurred) pipePaint.setAlpha(sampleAlpha(255, sample, samples));
                    drawPipePair(canvas, left + shift, right + shift, topY, bottomY, pipeHeight);
                }
                if (blurred) {
                    pipePaint.setXfermode(null);
                    pipePaint.setAlpha(255);
                }

                if (isGolden(pipe) && inkLit) {
                    goldPaint.setColor(Color.argb(105 + (int) (45f * Math.sin(clock * 5.0)), 255, 214, 64));
                    canvas.drawRect(left - reach, topY, right + reach, topY + pipeHeight, goldPaint);
                    canvas.drawRect(left - reach, bottomY, right + reach, bottomY + pipeHeight, goldPaint);
                } else if (isGolden(pipe)) {
                    if (!shineReady) {
                        shineMatrix.setTranslate(shineOffset, 0f);
                        shineShader.setLocalMatrix(shineMatrix);
                        shineReady = true;
                    }
                    destination.set(left - reach, topY, right + reach, topY + pipeHeight);
                    canvas.drawRect(destination, goldenPaint);
                    destination.set(left - reach, bottomY, right + reach, bottomY + pipeHeight);
                    canvas.drawRect(destination, goldenPaint);
                }
            }

            if (blurred) canvas.restore();
        }

        private void drawPipePair(Canvas canvas, float left, float right, float topY, float bottomY, float pipeHeight) {
            Bitmap pipeUp = inkLit ? sourcePipe : this.pipeUp, pipeDown = inkLit ? sourcePipeDown : this.pipeDown;
            int bitmapWidth = pipeUp.getWidth();
            int bitmapHeight = pipeUp.getHeight();

            destination.set(left, topY, right, topY + pipeHeight);
            canvas.drawBitmap(pipeDown, null, destination, pipePaint);
            if (topY > -1f) {
                edgeSource.set(0, 0, bitmapWidth, 1);
                destination.set(left, -1f, right, topY);
                canvas.drawBitmap(pipeDown, edgeSource, destination, pipePaint);
            }

            destination.set(left, bottomY, right, bottomY + pipeHeight);
            canvas.drawBitmap(pipeUp, null, destination, pipePaint);
            if (bottomY + pipeHeight < groundTop) {
                edgeSource.set(0, bitmapHeight - 1, bitmapWidth, bitmapHeight);
                destination.set(left, bottomY + pipeHeight, right, groundTop + 1f);
                canvas.drawBitmap(pipeUp, edgeSource, destination, pipePaint);
            }
        }

        private void drawGround(Canvas canvas) {
            float tile = ground.getWidth();
            int samples = blurSamples(groundBlur);
            for (int sample = 0; sample < samples; sample++) {
                float start = (groundX + samplePosition(sample, samples) * groundBlur) % tile;
                if (start > 0f) start -= tile;
                pixelPaint.setAlpha(255 / (sample + 1));
                for (float x = start - tile; x < width + tile; x += tile) {
                    destination.set(x, groundTop, x + tile, height);
                    canvas.drawBitmap(inkLit ? sourceGround : ground, null, destination, pixelPaint);
                    if (!inkLit || shakeTimer <= 0f) continue;
                    edgeSource.set(0, sourceGround.getHeight() - 4, sourceGround.getWidth(), sourceGround.getHeight());
                    destination.set(x, height, x + tile, height + 40f * scale);
                    canvas.drawBitmap(sourceGround, edgeSource, destination, pixelPaint);
                }
            }
            pixelPaint.setAlpha(255);
        }

        private ColorFilter hueFilter(float hue) {
            int index = (int) (hue / 360f * HUE_STEPS) % HUE_STEPS;
            if (index < 0) index += HUE_STEPS;
            ColorFilter filter = hueFilters[index];
            if (filter == null) {
                colorMatrix.setRotate(2, index * (360f / HUE_STEPS));
                filter = LightScene.teach(new ColorMatrixColorFilter(colorMatrix), colorMatrix.getArray());
                hueFilters[index] = filter;
            }
            return filter;
        }

        private void placeBird(Bitmap sprite, float x, float y, float rotation) {
            float size = Math.max(0.1f, config.birdSize);
            birdMatrix.reset();
            birdMatrix.postTranslate(-sprite.getWidth() / 2f, -sprite.getHeight() / 2f);
            birdMatrix.postRotate(rotation);
            birdMatrix.postScale(size, size, 0f, 0f);
            birdMatrix.postTranslate(x, y);
        }

        private void drawTrail(Canvas canvas) {
            if (!config.birdTrail) return;
            for (int i = 0; i < trailCount; i++) {
                int index = (trailStart + i) % TRAIL_LENGTH;
                trailPaint.setColorFilter(trailHue[index] >= 0f ? hueFilter(trailHue[index]) : null);
                trailPaint.setAlpha((int) ((float) i / trailCount * 100f));
                Bitmap sprite = birds[trailColor[index]][trailFrame[index]];
                placeBird(sprite, trailX[index], trailY[index], trailRotation[index]);
                canvas.drawBitmap(sprite, birdMatrix, trailPaint);
            }
        }

        private void drawBird(Canvas canvas) {
            ColorFilter filter = null;
            if (burntTimer > 0f) filter = burntFilter;
            else if (config.rainbowBird) filter = hueFilter(rainbowHue);
            else if (config.birdHue != 0) filter = hueFilter(config.birdHue);
            birdPaint.setColorFilter(filter);

            int alpha = config.ghostBird ? 128 : 255;
            Bitmap sprite = birds[birdColorIndex][birdFrame];
            float span = (sprite.getWidth() + sprite.getHeight()) * Math.max(0.1f, config.birdSize) / 2f;
            float turnTravel = (float) Math.toRadians(Math.abs(birdBlurRotation)) * span / 2f;
            int samples = blurSamples(Math.max((float) Math.hypot(birdBlurX, birdBlurY), turnTravel));

            if (samples <= 1) {
                birdPaint.setAlpha(alpha);
                placeBird(sprite, birdX, birdY, birdRotation);
                canvas.drawBitmap(sprite, birdMatrix, birdPaint);
                return;
            }

            float reachX = span + Math.abs(birdBlurX) / 2f + 2f;
            float reachY = span + Math.abs(birdBlurY) / 2f + 2f;
            canvas.saveLayer(birdX - reachX, birdY - reachY, birdX + reachX, birdY + reachY, null);
            birdPaint.setXfermode(additive);
            for (int sample = 0; sample < samples; sample++) {
                float position = samplePosition(sample, samples);
                birdPaint.setAlpha(sampleAlpha(alpha, sample, samples));
                placeBird(sprite, birdX + birdBlurX * position, birdY + birdBlurY * position, birdRotation + birdBlurRotation * position);
                canvas.drawBitmap(sprite, birdMatrix, birdPaint);
            }
            birdPaint.setXfermode(null);
            birdPaint.setAlpha(alpha);
            canvas.restore();
        }

        private void drawHud(Canvas canvas) {
            if (digitsLoaded) drawScore(canvas);

            float inset = Math.min(width, height) * 0.04f;
            float cornerRight = width - inset;
            if (gear != null && !config.hideSettingsIcon) {
                canvas.drawBitmap(gear, cornerRight - gear.getWidth(), inset, pixelPaint);
                cornerRight -= gear.getWidth() + inset;
            }
            if (config.pauseButton) {
                float size = Math.max(4f, 22f * scale);
                float left = cornerRight - size;
                float bar = size * 0.18f;
                float pad = size * 0.26f;
                iconPaint.setColor(Color.BLACK);
                iconPaint.setAlpha(90);
                canvas.drawRect(left, inset, cornerRight, inset + size, iconPaint);
                iconPaint.setColor(Color.WHITE);
                iconPaint.setAlpha(235);
                canvas.drawRect(left + pad, inset + pad, left + pad + bar, inset + size - pad, iconPaint);
                canvas.drawRect(cornerRight - pad - bar, inset + pad, cornerRight - pad, inset + size - pad, iconPaint);
            }
            if (config.extraLives > 0) drawLives(canvas);

            if (dimTimer > 0f) {
                float envelope = Math.min(1f, (DIM_PEEK_SEC - dimTimer) / 0.15f) * Math.min(1f, dimTimer / 0.4f);
                envelope = Math.max(0f, Math.min(1f, envelope));
                int opacity = Math.max(0, Math.min(100, config.gameOverOpacity));
                overlayPaint.setColor(Color.BLACK);
                overlayPaint.setAlpha(Math.round(opacity / 100f * 255f * envelope));
                canvas.drawRect(0f, 0f, width, height, overlayPaint);

                if (gameOver != null) {
                    float fit = Math.min(1f, width * 0.8f / gameOver.getWidth());
                    float bannerWidth = gameOver.getWidth() * fit;
                    float bannerHeight = gameOver.getHeight() * fit;
                    float left = (width - bannerWidth) / 2f;
                    float top = groundTop * 0.42f - bannerHeight / 2f;
                    destination.set(left, top, left + bannerWidth, top + bannerHeight);
                    pixelPaint.setAlpha(Math.round(255f * envelope));
                    canvas.drawBitmap(gameOver, null, destination, pixelPaint);
                    pixelPaint.setAlpha(255);
                }
            }

            if (flash > 0f) {
                overlayPaint.setColor(flashColor);
                overlayPaint.setAlpha(Math.max(0, Math.min(255, (int) flash)));
                canvas.drawRect(0f, 0f, width, height, overlayPaint);
            }
        }

        private void drawLives(Canvas canvas) {
            Bitmap icon = birds[birdColorIndex][1];
            int lives = Math.min(9, config.extraLives);
            float iconWidth = icon.getWidth() * 0.6f;
            float iconHeight = icon.getHeight() * 0.6f;
            float gap = iconWidth * 0.25f;
            float digitHeight = digitsLoaded ? digits[0].getHeight() : 36f * scale;
            float top = height * 0.15f + digitHeight / 2f + 6f * scale;
            float x = (width - (lives * iconWidth + (lives - 1) * gap)) / 2f;
            for (int i = 0; i < lives; i++) {
                destination.set(x, top, x + iconWidth, top + iconHeight);
                canvas.drawBitmap(icon, null, destination, pixelPaint);
                x += iconWidth + gap;
            }
        }

        private void drawScore(Canvas canvas) {
            int remaining = Math.max(0, score);
            int count = 0;
            do {
                digitBuffer[count++] = remaining % 10;
                remaining /= 10;
            } while (remaining > 0 && count < digitBuffer.length);

            float total = 0f;
            for (int i = 0; i < count; i++) total += digits[digitBuffer[i]].getWidth();
            float x = width / 2f - total / 2f;
            float centerY = height * 0.15f;
            for (int i = count - 1; i >= 0; i--) {
                Bitmap digit = digits[digitBuffer[i]];
                canvas.drawBitmap(digit, x, centerY - digit.getHeight() / 2f, pixelPaint);
                x += digit.getWidth();
            }
        }

        private static final class PreviewPipe {
            float x;
            float heightRoll;
            float goldenRoll;
            float offset;
            int randomColor;
            boolean scored;
            float past, keptX, keptOffset;

            void randomize(Random random) {
                heightRoll = random.nextFloat();
                goldenRoll = random.nextFloat() * 100f;
                randomColor = random.nextInt(PIPE_COLOR_COUNT);
                offset = 0f;
                scored = false;
            }
        }

        private static final class Bolt {
            final Path path = new Path();
            float life = 0.25f;
        }

        private static final class Drop {
            float x;
            float y;
            float depth;
            float speed;
            float size;
            float length;
            float phase;
            float bounceX;
            float bounceY;
        }

        private static final class Weather {
            private static final int LAYER_SIZE = 80;
            private static final int BANDS = 4;
            private static final int BAND_SIZE = LAYER_SIZE / BANDS;
            private static final float BOLT_LIFE_SEC = 0.25f;

            private final Random random;
            private final Drop[] front = new Drop[LAYER_SIZE];
            private final Drop[] back = new Drop[LAYER_SIZE];
            private final float[] lines = new float[BAND_SIZE * 4];
            private final List<Bolt> bolts = new ArrayList<>();
            private final Paint rainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint snowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint stormPaint = new Paint();
            private final Paint frostPaint = new Paint();
            private final Paint flashPaint = new Paint();
            private int type;
            private int width;
            private int height;
            private float fx = 1f;
            private float flash;

            Weather(Random random) {
                this.random = random;
                float bandWidth = 0.5f / BANDS;
                for (int i = 0; i < LAYER_SIZE; i++) {
                    int band = i / BAND_SIZE;
                    front[i] = new Drop();
                    front[i].depth = 1.0f + (band + 0.5f) * bandWidth;
                    back[i] = new Drop();
                    back[i].depth = 0.5f + (band + 0.5f) * bandWidth;
                }
                rainPaint.setColor(Color.WHITE);
                snowPaint.setColor(Color.WHITE);
                boltPaint.setColor(Color.WHITE);
                boltPaint.setStyle(Paint.Style.STROKE);
                boltPaint.setStrokeCap(Paint.Cap.ROUND);
                boltPaint.setStrokeJoin(Paint.Join.ROUND);
                glowPaint.setColor(Color.argb(255, 200, 230, 255));
                glowPaint.setStyle(Paint.Style.STROKE);
                glowPaint.setStrokeCap(Paint.Cap.ROUND);
                glowPaint.setStrokeJoin(Paint.Join.ROUND);
                flashPaint.setColor(Color.WHITE);
                flashPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
            }

            void resize(int width, int height, float fx) {
                this.width = width;
                this.height = height;
                this.fx = fx;
                boltPaint.setStrokeWidth(Math.max(1.5f, 4f * REFERENCE_SCALE * fx));
                glowPaint.setStrokeWidth(Math.max(4f, 16f * REFERENCE_SCALE * fx));
                bolts.clear();

                float radius = Math.max(1f, (float) Math.hypot(width, height) / 2f * 1.09f);
                frostPaint.setShader(new RadialGradient(width / 2f, height / 2f, radius,
                        new int[]{Color.TRANSPARENT, Color.argb(200, 230, 230, 250)},
                        new float[]{0.3f, 1f}, Shader.TileMode.CLAMP));
                stormPaint.setShader(new RadialGradient(width / 2f, height / 2f, radius,
                        new int[]{Color.TRANSPARENT, Color.argb(200, 0, 0, 20)},
                        new float[]{0.3f, 1f}, Shader.TileMode.CLAMP));
                scatter();
            }

            void setType(int type) {
                this.type = type;
                scatter();
            }

            private void scatter() {
                for (int i = 0; i < LAYER_SIZE; i++) {
                    respawn(front[i]);
                    front[i].y = random.nextFloat() * height;
                    respawn(back[i]);
                    back[i].y = random.nextFloat() * height;
                }
            }

            private void respawn(Drop drop) {
                drop.x = random.nextFloat() * width;
                drop.y = (-50f - random.nextFloat() * 50f) * fx;
                drop.bounceX = 0f;
                drop.bounceY = 0f;
                drop.phase = random.nextFloat() * 100f;
                if (type == WEATHER_SNOW) {
                    drop.size = (2f + random.nextFloat() * 4f) * drop.depth * fx;
                    drop.speed = (30f + random.nextFloat() * 40f) * drop.depth * fx;
                    drop.length = 0f;
                } else {
                    drop.size = (2f + random.nextFloat()) * drop.depth * fx;
                    drop.length = (30f + random.nextFloat() * 40f) * drop.depth * fx;
                    drop.speed = (700f + random.nextFloat() * 300f) * drop.depth * fx;
                }
            }

            private Bolt newBolt(float startX, float startY) {
                Bolt bolt = new Bolt();
                bolt.life = BOLT_LIFE_SEC;
                bolt.path.moveTo(startX, startY);
                bolts.add(bolt);
                flash = 1f;
                return bolt;
            }

            void strikeRandom() {
                float x = random.nextFloat() * width;
                float y = -50f * fx;
                Bolt bolt = newBolt(x, y);
                float limit = height * 0.8f;
                int guard = 0;
                while (y < limit && guard++ < 200) {
                    y += (30f + random.nextFloat() * 50f) * fx;
                    x += (random.nextFloat() - 0.5f) * 80f * fx;
                    bolt.path.lineTo(x, y);
                    if (random.nextBoolean()) {
                        bolt.path.lineTo(x + (random.nextFloat() - 0.5f) * 100f * fx, y + (50f + random.nextFloat() * 50f) * fx);
                        bolt.path.moveTo(x, y);
                    }
                }
            }

            private void strikeFrom(float startX, float startY, float endX, float endY) {
                Bolt bolt = newBolt(startX, startY);
                int segments = 8;
                float x = startX;
                float y = startY;
                for (int i = 0; i < segments; i++) {
                    x += (endX - startX) / segments;
                    y += (endY - startY) / segments;
                    if (i == segments - 1) {
                        x = endX;
                        y = endY;
                    } else {
                        x += (random.nextFloat() - 0.5f) * 100f * fx;
                        y += (random.nextFloat() - 0.5f) * 50f * fx;
                    }
                    bolt.path.lineTo(x, y);
                }
            }

            void strikeAt(float targetX, float targetY) {
                strikeFrom(targetX, -50f * fx, targetX, targetY);
            }

            void megaStrike(float targetX, float targetY) {
                float away = 50f * fx;
                strikeFrom(targetX, -away, targetX, targetY);
                strikeFrom(0f, -away, targetX, targetY);
                strikeFrom(width, -away, targetX, targetY);
                strikeFrom(-away, height * 0.2f, targetX, targetY);
                strikeFrom(width + away, height * 0.2f, targetX, targetY);
            }

            void update(float dt, float wind, Rect bird, boolean still) {
                float decay = still ? 1f : (float) Math.pow(0.9, dt * TARGET_FPS);
                for (int i = 0; i < LAYER_SIZE && !still; i++) {
                    move(front[i], dt, wind, bird, decay);
                    move(back[i], dt, wind * 0.5f, bird, decay);
                }
                for (int i = bolts.size() - 1; i >= 0; i--) {
                    Bolt bolt = bolts.get(i);
                    bolt.life -= dt;
                    if (bolt.life <= 0f) bolts.remove(i);
                }
                if (flash > 0f) flash = Math.max(0f, flash - 4f * dt);
            }

            private void move(Drop drop, float dt, float wind, Rect bird, float decay) {
                drop.y += drop.speed * dt;
                drop.x += drop.bounceX * dt;
                drop.y += drop.bounceY * dt;
                drop.bounceX *= decay;
                drop.bounceY *= decay;

                if (type == WEATHER_SNOW) {
                    float sway = (float) Math.sin(drop.y / fx * 0.01f + drop.phase) * 50f * drop.depth * fx;
                    drop.x += (wind * 0.1f * drop.depth + sway) * dt;
                    if (bird.contains((int) drop.x, (int) drop.y)) {
                        float dx = drop.x - bird.centerX();
                        float dy = drop.y - bird.centerY();
                        float distance = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
                        drop.bounceX = dx / distance * 200f * fx;
                        drop.bounceY = -Math.abs(drop.speed) * 0.8f;
                        drop.x += dx / distance * 5f * fx;
                        drop.y += dy / distance * 5f * fx;
                    }
                } else {
                    drop.x -= wind * drop.depth * dt;
                }

                float side = 100f * fx;
                if (drop.y > height + drop.length || drop.x < -side || drop.x > width + side) respawn(drop);
            }

            void drawBack(Canvas canvas) {
                drawLayer(canvas, back);
            }

            void drawFront(Canvas canvas) {
                drawLayer(canvas, front);
            }

            private void drawLayer(Canvas canvas, Drop[] drops) {
                if (type == WEATHER_SNOW) {
                    for (int i = 0; i < LAYER_SIZE; i++) {
                        Drop drop = drops[i];
                        snowPaint.setAlpha(Math.min(255, (int) (180 * drop.depth)));
                        canvas.drawCircle(drop.x, drop.y, drop.size, snowPaint);
                    }
                    return;
                }
                for (int band = 0; band < BANDS; band++) {
                    int first = band * BAND_SIZE;
                    int count = 0;
                    for (int i = first; i < first + BAND_SIZE; i++) {
                        Drop drop = drops[i];
                        lines[count++] = drop.x;
                        lines[count++] = drop.y;
                        lines[count++] = drop.x - 20f * drop.depth * fx;
                        lines[count++] = drop.y + drop.length;
                    }
                    float depth = drops[first].depth;
                    rainPaint.setAlpha(Math.min(255, (int) (160 * depth)));
                    rainPaint.setStrokeWidth(Math.max(1f, 2.5f * depth * fx));
                    canvas.drawLines(lines, 0, count, rainPaint);
                }
            }

            void drawOverlay(Canvas canvas) {
                float overscan = Math.max(width, height) * 0.25f;
                if (type == WEATHER_STORM) {
                    canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, stormPaint);
                } else if (type == WEATHER_SNOW) {
                    canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, frostPaint);
                }
                for (int i = 0; i < bolts.size(); i++) {
                    Bolt bolt = bolts.get(i);
                    int alpha = Math.max(0, Math.min(255, (int) (bolt.life / BOLT_LIFE_SEC * 255f)));
                    glowPaint.setAlpha((int) (alpha * 0.4f));
                    boltPaint.setAlpha(alpha);
                    canvas.drawPath(bolt.path, glowPaint);
                    canvas.drawPath(bolt.path, boltPaint);
                }
                if (flash > 0f) {
                    flashPaint.setAlpha((int) (flash * 100f));
                    canvas.drawRect(-overscan, -overscan, width + overscan, height + overscan, flashPaint);
                }
            }
        }
    }
}

final class Cards {
    private static final int SIDE = 26, INK = 0xFF543847, WHITE = 0xFFFAFAFA, SHADE = 0xFFEBEBEB, LIP = 0xFFD6BE9B, SALMON = 0xFFFC7858, GREEN = 0xFF00A848, YELLOW = 0xFFFCB800, BLUE = 0xFF3F8FD8, PURPLE = 0xFF8A5FD0;
    private static final int[] CORNER = {4, 2, 1, 1};
    private static final HashMap<String, Bitmap> MADE = new HashMap<>();
    private static final Object[][] KEYS = {
            {"c_sound", GREEN, "......##........", "....####....#...", ".#######..#..#..", "########...#..#.", "########...#..#.", "########...#..#.", "########...#..#.", ".#######..#..#..", "....####....#...", "......##........"},
            {"c_lock", SALMON, "...####...", "..######..", ".###..###.", ".##....##.", ".##....##.", "##########", "##########", "####..####", "####..####", "#####.####", "##########", "##########"},
            {"c_server", BLUE, "##############", "#ww#w########w", "##############", "..............", "##############", "#ww#w########w", "##############", "..............", "##############", "#ww#w########w", "##############"},
            {"c_disk", SALMON, "############.", "###wwwww####.", "###www#w#####", "###wwwww#####", "#############", "#############", "##wwwwwwwww##", "##w#######w##", "##wwwwwwwww##", "##w#####www##", "##wwwwwwwww##", "#############"},
            {"c_help", YELLOW, "..######..", ".########.", "###....###", "###....###", ".......###", "......###.", "....###...", "....###...", "..........", "....###...", "....###..."},
            {"c_tools", GREEN, "...###........", "####w#########", "...###........", "..............", "........###...", "#########w####", "........###...", "..............", ".###..........", "##w###########", ".###.........."},
            {"c_new", GREEN, ".....####.....", ".....####.....", ".....####.....", ".....####.....", "..##########..", "...########...", "....######....", ".....####.....", "......##......", "..............", "##############", "##############"},
            {"c_at", SALMON, "...######...", ".##......##.", ".#........#.", "#...####...#", "#..##..#...#", "#..#...#...#", "#..#...#...#", "#..##..#..#.", "#...##.###..", ".#..........", ".##......##.", "...######..."},
            {"c_note", PURPLE, ".........##.", "........####", ".......#####", "......#####.", ".....#####..", "....#####...", "...#####....", "..#####.....", ".#####......", "####........", "##..........", "............"},
            {"c_reset", YELLOW, "...######.##", "..#########.", ".###...####.", "###...#####.", "##..........", "##..........", "##........##", "###......###", ".###....###.", "..########..", "...######..."}};

    private static final String[] MEDAL = {
            ".kkkkkkkkkkkk.",
            ".ksswwwwwwssk.",
            ".ksswwwwwwssk.",
            ".krrwwwwwwrrk.",
            "..krrwwwwrrk..",
            "...kkkkkkkk...",
            "..kkllllllkk..",
            ".kllggggggddk.",
            ".klggllllggdk.",
            "klggllggddggdk",
            "klggllggddggdk",
            "klggllggddggdk",
            "klggllggddggdk",
            ".klggddddggdk.",
            ".kddggggggddk.",
            "..kkddddddkk..",
            "....kkkkkk...."};

    private static int[] medal() {
        int wide = MEDAL[0].length();
        int[] out = new int[wide * MEDAL.length];
        for (int i = 0; i < out.length; i++) {
            char dot = MEDAL[i / wide].charAt(i % wide);
            out[i] = dot == 'k' ? INK : dot == 's' ? SALMON : dot == 'r' ? 0xFFD0503C : dot == 'w' ? WHITE : dot == 'l' ? 0xFFFFEC9C : dot == 'g' ? 0xFFF8C038 : dot == 'd' ? 0xFFC8841C : 0;
        }
        return out;
    }

    private Cards() {
    }

    static Bitmap get(Context context, String name) {
        if (MADE.isEmpty()) make(context);
        return MADE.get(name);
    }

    private static Bitmap[] cut(Bitmap from, int[][] places) {
        Bitmap[] parts = new Bitmap[places.length];
        for (int i = 0; i < parts.length; i++) parts[i] = Bitmap.createBitmap(from, places[i][0], places[i][1], places[i][2], places[i][3]);
        return parts;
    }

    private static int[] halved(Bitmap art, int[] size) {
        int wide = art.getWidth(), tall = art.getHeight(), step = 2;
        int[] all = new int[wide * tall], out = new int[(wide / step) * (tall / step)];
        art.getPixels(all, 0, wide, 0, 0, wide, tall);
        for (int y = 0; y < tall / step; y++) for (int x = 0; x < wide / step; x++) out[y * (wide / step) + x] = all[y * step * wide + x * step];
        size[0] = wide / step;
        size[1] = tall / step;
        return out;
    }

    private static void make(Context context) {
        for (Object[] key : KEYS) MADE.put((String) key[0], key(key));
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        try {
            Bitmap atlas = BitmapFactory.decodeResource(context.getResources(), R.drawable.atlas, options);
            if (atlas == null) return;
            Bitmap[] parts = cut(atlas, new int[][] {{0, 0, 288, 512}, {292, 0, 288, 512}, {242, 564, 48, 48}, {628, 244, 24, 36}});
            atlas.recycle();
            int[][] size = new int[10][2], art = new int[10][];
            for (int i = 0; i < 4; i++) art[i] = halved(parts[i], size[i]);
            int[] ids = {R.drawable.yellowbird_midflap, R.drawable.bluebird_midflap, R.drawable.redbird_midflap, R.drawable.pipe_green, R.drawable.number_1, R.drawable.number_2};
            for (int i = 0; i < ids.length; i++) art[i + 4] = halved(BitmapFactory.decodeResource(context.getResources(), ids[i], options), size[i + 4]);
            int[] day = art[0], night = art[1], card;
            card = sky(day, 8, 152);
            put(card, art[4], size[4], 5, 7, 1, 1f);
            keep("c_bird", card);
            card = sky(day, 100, 157);
            int[] late = sky(night, 100, 157);
            for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++) if (x + y > SIDE) card[y * SIDE + x] = late[y * SIDE + x];
            keep("c_sky", card);
            card = sky(day, 60, 150);
            put(card, art[7], size[7], 7, 9, 1, 1f);
            keep("c_pipe", card);
            card = sky(day, 20, 150);
            put(card, art[4], size[4], 4, 9, 1, 1f);
            glow(card);
            keep("c_light", card);
            card = sky(day, 20, 140);
            put(card, art[9], size[9], 2, 4, 1, 1f);
            put(card, art[8], size[8], 15, 4, 1, 1f);
            keep("c_screen", card);
            card = sky(day, 90, 150);
            int[][] dots = {{3, 19}, {5, 14}, {8, 10}};
            for (int[] dot : dots) for (int k = 0; k < 4; k++) card[(dot[1] + k / 2) * SIDE + dot[0] + k % 2] = SALMON;
            put(card, art[4], size[4], 8, 3, 1, 1f);
            keep("c_feel", card);
            card = new int[SIDE * SIDE];
            Arrays.fill(card, 0xFF6CC4CC);
            put(card, medal(), new int[] {MEDAL[0].length(), MEDAL.length}, (SIDE - MEDAL[0].length()) / 2, (SIDE - MEDAL.length) / 2, 1, 1f);
            keep("c_medal", card);
            card = sky(day, 60, 150);
            put(card, art[7], size[7], 1, 2, 1, 1f);
            put(card, art[4], size[4], 5, 7, 1, 0.8f);
            keep("c_fun", card);
            card = sky(day, 100, 146);
            put(card, art[3], size[3], 7, 4, 1, 1f);
            keep("c_tap", card);
            card = new int[SIDE * SIDE];
            Arrays.fill(card, 0xFFF4E0A8);
            put(card, art[6], size[6], -4, 3, 2, 1f);
            keep("c_person", card);
            card = sky(day, 100, 150);
            put(card, art[5], size[5], 8, 12, 1, 1f);
            put(card, art[4], size[4], 2, 3, 1, 1f);
            keep("c_online", card);
            card = sky(day, 8, 150);
            put(card, art[4], size[4], 5, 7, 1, 1f);
            for (int y = 1; y < 4; y++) for (int x = 0; x < SIDE; x++) {
                int ink = y == 2 && x % 4 > 1 ? WHITE : INK;
                card[y * SIDE + x] = card[(SIDE - 1 - y) * SIDE + x] = ink;
            }
            keep("c_film", card);
            card = sky(day, 40, 150);
            for (int y = 19; y < SIDE; y++) for (int x = 0; x < SIDE; x++) card[y * SIDE + x] = y == 19 ? INK : y == 20 ? 0xFFE4FC94 : y < 23 ? ((x + y) / 3 % 2 == 0 ? 0xFF9CE65C : 0xFF74BF2E) : 0xFFDED895;
            put(card, art[4], size[4], 5, 4, 1, 1f);
            keep("c_classic", card);
        } catch (RuntimeException | OutOfMemoryError ignored) {
        }
    }

    private static int[] sky(int[] from, int left, int top) {
        int[] card = new int[SIDE * SIDE];
        for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++) card[y * SIDE + x] = from[(top + y) * 144 + (left + x) % 144] | 0xFF000000;
        return card;
    }

    private static void put(int[] card, int[] art, int[] size, int left, int top, int zoom, float share) {
        for (int y = 0; y < size[1] * zoom; y++) {
            for (int x = 0; x < size[0] * zoom; x++) {
                int color = art[y / zoom * size[0] + x / zoom], toX = left + x, toY = top + y;
                if (color >>> 24 < 128 || toX < 0 || toY < 0 || toX >= SIDE || toY >= SIDE) continue;
                card[toY * SIDE + toX] = Flap.mix(card[toY * SIDE + toX], color | 0xFF000000, share);
            }
        }
    }

    private static void glow(int[] card) {
        for (int y = 0; y < SIDE; y++) {
            for (int x = 13; x < SIDE; x++) {
                float far = (float) Math.hypot(x - 20, y - 6), lit = Math.max(0f, 1f - far / 15f);
                int color = Flap.mix(card[y * SIDE + x], 0xFF3A2456, 0.42f);
                color = Flap.mix(color, 0xFFFFB24A, lit * lit * 0.95f);
                card[y * SIDE + x] = x == 13 ? WHITE : far < 3.6f ? 0xFFFFF6D0 : color;
            }
        }
    }

    private static Bitmap key(Object[] art) {
        int[] card = new int[SIDE * SIDE];
        for (int i = 0; i < card.length; i++) card[i] = i / SIDE < SIDE / 2 ? WHITE : SHADE;
        int tall = art.length - 2, wide = ((String) art[2]).length(), left = (SIDE - wide) / 2, top = (SIDE - tall) / 2;
        for (int y = 0; y < tall; y++) {
            for (int x = 0; x < wide; x++) {
                char ink = ((String) art[y + 2]).charAt(x);
                if (ink != '.') card[(top + y) * SIDE + left + x] = ink == '#' ? (Integer) art[1] : 0xFFFFFFFF;
            }
        }
        return frame(card, true);
    }

    private static void keep(String name, int[] card) {
        MADE.put(name, frame(card, false));
    }

    private static Bitmap frame(int[] card, boolean raised) {
        for (int y = 0; y < SIDE; y++) {
            int edge = Math.min(y, SIDE - 1 - y), inset = edge < 4 ? CORNER[edge] : 0, inner = edge == 0 ? SIDE : edge < 5 ? Math.max(CORNER[edge - 1], inset + 1) : 1;
            for (int x = 0; x < SIDE; x++) {
                int side = Math.min(x, SIDE - 1 - x);
                if (side < inset) card[y * SIDE + x] = 0;
                else if (side < inner) card[y * SIDE + x] = INK;
                else if (raised && (y == SIDE - 2 || y > SIDE - 5 && side <= inner)) card[y * SIDE + x] = LIP;
            }
        }
        return Bitmap.createBitmap(card, SIDE, SIDE, Bitmap.Config.ARGB_8888);
    }
}

final class Flap {
    static final int SAND = 0xFFDED895, EDGE = 0xFFF8F0B0, CARD = 0xFFFAF4DA, LINE = 0xFFE9E0B8, INK = 0xFF543847, SOFT = 0xFF806A58, FAINT = 0xFFB0A07A,
            ORANGE = 0xFFFC7858, RUST = 0xFFD0532F, GOLD = 0xFFFFC632, PALE_GOLD = 0xFFFFE68A, DEEP_GOLD = 0xFFF09A12, GOLD_INK = 0xFF6A3A00,
            LEAF = 0xFF5DBB4A, LIGHT_LEAF = 0xFFA6E46A, DARK_LEAF = 0xFF3C8A34, GROOVE = 0xFFCFC28A, WHITE = 0xFFFFFFFF, SHADE = 0xFFE8E0C0;
    static final int PLAIN = 0, MAIN = 1, GOOD = 2, BAD = 3;
    static boolean calm;

    private static final RectF SHAPE = new RectF();
    private static Typeface font, bold;
    private static final HashMap<String, Bitmap> ICONS = new HashMap<>();

    private static final String[][] DRAWN = {
            {"person", "...ooooo...", "..oyyyyyo..", "..oyoyoyo..", "..oyyyyyo..", "...oyyyo...", "..ooooooo..", ".obbbbbbBo.", "obbbbbbbbBo", "obBbbbbbBBo", "ooooooooooo"},
            {"server", "ooooooooooo", "owwwwwwweeo", "owgwDDDDweo", "ooooooooooo", "owwwwwwweeo", "owywDDDDweo", "ooooooooooo", "owwwwwwweeo", "owrwDDDDweo", "ooooooooooo"},
            {"disk", "oooooooooo.", "obweeoobboo", "obweeoobbbo", "obwwwwwbbBo", "obbbbbbbbBo", "obwwwwwwwBo", "obwEEEEEwBo", "obwwwwwwwBo", "obwEEEwwwBo", "ooooooooooo"},
            {"film", "ooooooooooo", "oDwDwDwDwDo", "ooooooooooo", "occcrccccco", "occcrrcccco", "occcrrrccco", "occcrrcccco", "occcrccccco", "ooooooooooo", "oDwDwDwDwDo", "ooooooooooo"},
            {"screen", "ooooooooooo", "owwwwwwwweo", "owcccccceeo", "owcyyccccwo", "owcyycgccwo", "owgggggggwo", "owQQQQQQQwo", "owwwwwwwweo", "ooooooooooo", "....oEo....", "...oooooo.."},
            {"help", "...ooooo...", "..obbbbbo..", ".obbwwwbbo.", "obbwbbbwbBo", "obbbbbbwbBo", "obbbbbwbbBo", "obbbbwbbbBo", "obbbbbbbbBo", ".obbbwbbBo.", "..obbbbBo..", "...ooooo..."},
            {"wing", ".......oo..", ".....oowwo.", "...oowwwwo.", "..owwwwweo.", ".owwwwweeo.", "owwwwweeo..", "owwweeeo...", ".oweeoo....", "..ooo......"},
            {"tools", ".oo....ooo.", "oyyo..oeeo.", "oyyyo.oeo..", ".oyyyoeo...", "..oyyyo....", "..oeoyyo...", ".oeo.oyyo..", "oeeo..oyyo.", "ooo....oyo.", "........oo."},
            {"bird", "....oooooo...", "...oyywwwwo..", "..oyyywwwowo.", ".owyyyywwowo.", "owwwyyyywwwo.", "owwwwyyyooooo", ".owwwyyorrrro", "..oooYyoooooo", "...oYYYorrro.", "....oooooooo."},
            {"search", "..oooo.....", ".oo..oo....", "oo....oo...", "o......o...", "o......o...", "oo....oo...", ".oo..ooo...", "..oooooooo.", ".......ooo.", "........ooo", ".........oo"},
            {"back", "....oo.", "...ooo.", "..ooo..", ".ooo...", "ooo....", ".ooo...", "..ooo..", "...ooo.", "....oo."},
            {"next", ".oo....", ".ooo...", "..ooo..", "...ooo.", "....ooo", "...ooo.", "..ooo..", ".ooo...", ".oo...."},
            {"close", "oo.....oo", "ooo...ooo", ".ooo.ooo.", "..ooooo..", "...ooo...", "..ooooo..", ".ooo.ooo.", "ooo...ooo", "oo.....oo"},
            {"undo", "...o......", "..oo......", ".oooooo...", "oooooooo..", ".oo....oo.", "..o.....oo", "........oo", ".......oo.", "..oooooo..", "..oooo...."},
            {"tick", "........oo", ".......ooo", "......ooo.", "oo...ooo..", "ooo.ooo...", ".ooooo....", "..ooo.....", "...o......"},
            {"play", "oo......", "oooo....", "oooooo..", "oooooooo", "oooooo..", "oooo....", "oo......"},
            {"minus", "oooooooo", "oooooooo"},
            {"plus", "...oo...", "...oo...", "...oo...", "oooooooo", "oooooooo", "...oo...", "...oo...", "...oo..."},
            {"warn", "....oo....", "....oo....", "....oo....", "....oo....", "....oo....", "..........", "....oo....", "....oo...."},
            {"smaller", ".........", "..o...o..", "..oo.oo..", "...ooo...", "....o....", "...ooo...", "..oo.oo..", "..o...o.."},
            {"fold", "....oo....", "...oooo...", "..oo..oo..", ".oo....oo.", "oo......oo"},
            {"unfold", "oo......oo", ".oo....oo.", "..oo..oo..", "...oooo...", "....oo...."},
            {"lock", "...oooo...", "..oyyyyo..", ".oyo..oyo.", ".oyo..oyo.", "oooooooooo", "obbbbbbbBo", "obbboobbBo", "obbboobbBo", "obBbbbbBBo", "oooooooooo"},
            {"link", ".oooo.....", "oo..oo....", "o....oooo.", "oo..oo..oo", ".oooo....o", "....oo..oo", ".....oooo."},
            {"clock", "...oooo...", ".oo....oo.", ".o..o...o.", "o...o....o", "o...o....o", "o...oooo.o", "o........o", ".o......o.", ".oo....oo.", "...oooo..."}
    };

    private Flap() {
    }

    static float dense(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    static int px(Context context) {
        return Math.max(1, Math.round(dense(context) * 1.4f));
    }

    static Typeface font(Context context) {
        if (font == null) font = face(context, R.font.flappy_font);
        return font;
    }

    static Typeface bold(Context context) {
        if (bold == null) bold = face(context, R.font.flappy_bold);
        return bold;
    }

    private static Typeface face(Context context, int id) {
        try {
            Typeface found = ResourcesCompat.getFont(context, id);
            if (found != null) return found;
        } catch (RuntimeException ignored) {
        }
        return Typeface.DEFAULT_BOLD;
    }

    static int mix(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        return Color.argb(Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t), Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t), Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t));
    }

    static int fade(int color, float amount) {
        return color & 0xFFFFFF | Math.round(Color.alpha(color) * Math.max(0f, Math.min(1f, amount))) << 24;
    }

    static float ease(float t) {
        float left = 1f - Math.max(0f, Math.min(1f, t));
        return 1f - left * left * left;
    }

    private static Context app;

    static void meet(Context context) {
        app = context.getApplicationContext() == null ? context : context.getApplicationContext();
    }

    static int cell(String name, float room, float usual) {
        return Math.max(1, name != null && name.startsWith("c_") ? Math.round(room / 26f) : Math.round(usual));
    }

    static Bitmap icon(String name, int color, int cell) {
        String key = name + '|' + color + '|' + cell;
        Bitmap ready = ICONS.get(key);
        if (ready != null) return ready;
        Bitmap small = null;
        for (String[] art : DRAWN) {
            if (!art[0].equals(name)) continue;
            if (color == 0) {
                small = Pixels.paint(Arrays.copyOfRange(art, 1, art.length));
                continue;
            }
            int tall = art.length - 1, wide = art[1].length();
            int[] cells = new int[wide * tall];
            for (int y = 0; y < tall; y++) for (int x = 0; x < wide; x++) cells[y * wide + x] = art[y + 1].charAt(x) == '.' ? 0 : color;
            small = Pixels.make(cells, wide, tall);
        }
        if (small == null && name.startsWith("c_") && app != null) small = Cards.get(app, name);
        if (small == null) small = Pixels.get(Pixels.index(name));
        if (small == null) return null;
        try {
            ready = Bitmap.createScaledBitmap(small, small.getWidth() * cell, small.getHeight() * cell, false);
        } catch (RuntimeException | OutOfMemoryError e) {
            return null;
        }
        ICONS.put(key, ready);
        return ready;
    }

    static void stamp(Canvas canvas, String name, int color, float x, float y, int cell, Paint paint) {
        Bitmap art = icon(name, color, Math.max(1, cell));
        if (art == null) return;
        paint.setAlpha(255);
        canvas.drawBitmap(art, Math.round(x - art.getWidth() / 2f), Math.round(y - art.getHeight() / 2f), paint);
    }

    static void plate(Canvas canvas, float left, float top, float right, float bottom, int corner, int px, int color, Paint paint) {
        if (right <= left || bottom <= top) return;
        paint.setColor(color);
        SHAPE.set(left, top, right, bottom);
        Pixels.round(canvas, SHAPE, corner * px, px, paint);
    }

    static void framed(Canvas canvas, float left, float top, float right, float bottom, int corner, int px, int line, int fill, Paint paint) {
        plate(canvas, left, top, right, bottom, corner, px, line, paint);
        plate(canvas, left + px, top + px, right - px, bottom - px, Math.max(1, corner - 1), px, fill, paint);
    }

    static void bar(Canvas canvas, float left, float top, float right, float bottom, int color, Paint paint) {
        paint.setColor(color);
        canvas.drawRect(Math.round(left), Math.round(top), Math.round(right), Math.round(bottom), paint);
    }

    static void slab(Canvas canvas, float left, float top, float right, float bottom, float down, int tone, boolean on, int px, Paint paint) {
        float depth = 2f * px, drop = Math.round(depth * down);
        int line = on ? INK : FAINT;
        int face = !on ? 0xFFEFE8CB : tone == MAIN ? GOLD : tone == GOOD ? LEAF : tone == BAD ? ORANGE : WHITE;
        int low = !on ? 0xFFE2D9B4 : tone == MAIN ? DEEP_GOLD : tone == GOOD ? DARK_LEAF : tone == BAD ? RUST : SHADE;
        plate(canvas, left, top + drop, right, bottom, 3, px, line, paint);
        plate(canvas, left + px, top + px + drop, right - px, bottom - px, 2, px, low, paint);
        plate(canvas, left + px, top + px + drop, right - px, bottom - px - depth + drop * 0.5f, 2, px, face, paint);
        if (on && tone != PLAIN) bar(canvas, left + 3f * px, top + 2f * px + drop, right - 3f * px, top + 3f * px + drop, mix(face, WHITE, 0.45f), paint);
    }

    static int slabInk(int tone, boolean on) {
        return !on ? 0xFFB9AC8A : tone == MAIN ? GOLD_INK : tone == PLAIN ? INK : WHITE;
    }

    static String[] wrap(String text, Paint paint, float wide) {
        ArrayList<String> lines = new ArrayList<>();
        for (String part : text.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : part.split(" ")) {
                String longer = line.length() == 0 ? word : line + " " + word;
                if (line.length() == 0 || paint.measureText(longer) <= wide) {
                    line.setLength(0);
                    line.append(longer);
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
                while (line.length() > 1 && paint.measureText(line.toString()) > wide) {
                    int fit = line.length() - 1;
                    while (fit > 1 && paint.measureText(line, 0, fit) > wide) fit--;
                    lines.add(line.substring(0, fit));
                    line.delete(0, fit);
                }
            }
            lines.add(line.toString());
        }
        return lines.toArray(new String[0]);
    }

    static String clip(String text, Paint paint, float wide) {
        if (paint.measureText(text) <= wide) return text;
        int end = text.length();
        while (end > 1 && paint.measureText(text, 0, end) + paint.measureText("...") > wide) end--;
        return text.substring(0, end).trim() + "...";
    }

    static final class Spring {
        float at, to, speed;
        private final float pull, drag, tiny;

        Spring(float pull, float drag, float tiny) {
            this.pull = pull;
            this.drag = drag;
            this.tiny = tiny;
        }

        void jump(float value) {
            at = to = value;
            speed = 0f;
        }

        boolean step(float time) {
            if (at == to && speed == 0f) return false;
            if (calm) {
                jump(to);
                return false;
            }
            int parts = Math.max(1, (int) Math.ceil(time / 0.006f));
            float bit = time / parts;
            for (int i = 0; i < parts; i++) {
                speed += ((to - at) * pull - speed * drag) * bit;
                at += speed * bit;
            }
            if (Math.abs(to - at) < tiny && Math.abs(speed) < tiny * 20f) jump(to);
            return true;
        }
    }

    static final class Sheet extends Drawable {
        private final Paint paint = new Paint();
        private final int px, corner;
        private int line, fill;

        Sheet(Context context, int corner, int line, int fill) {
            px = px(context);
            this.corner = corner;
            this.line = line;
            this.fill = fill;
        }

        void dress(int line, int fill) {
            if (this.line == line && this.fill == fill) return;
            this.line = line;
            this.fill = fill;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect at = getBounds();
            framed(canvas, at.left, at.top, at.right, at.bottom, corner, px, line, fill, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final int[] FLAGS = {0xFFFC7858, 0xFFFFD23F, 0xFF63D2E0, 0xFF8CD65A, 0xFFFFFFFF};

    static void bunting(Canvas canvas, float top, float wide, long now, float dense, int px, Paint paint) {
        float cell = 13f * dense, span = 78f * dense;
        int count = (int) Math.ceil(wide / cell) + 1;
        for (int i = 0; i < count; i++) {
            float x = i * cell, along = x % span / span, sag = top + 4f * along * (1f - along) * 6f * dense, swing = calm ? 0f : (float) Math.sin(now / 520.0 + i * 0.8) * dense;
            bar(canvas, x, sag, x + cell, sag + px, INK, paint);
            int tone = FLAGS[i % FLAGS.length];
            for (int k = 0; k < 4; k++) {
                float half = (4.2f - k) * dense, move = swing * k / 4f;
                bar(canvas, x + cell / 2f - half + move, sag + px + k * 1.9f * dense, x + cell / 2f + half + move, sag + px + (k + 1) * 1.9f * dense, k == 0 ? mix(tone, WHITE, 0.35f) : tone, paint);
            }
        }
    }

    static void ribbon(Canvas canvas, String text, float wide, float inset, float size, float keep, float fold, float dense, int px, Paint paint, Paint ink, Paint edge) {
        float room = wide - keep;
        ink.setTextSize(size);
        float need = ink.measureText(text);
        if (need > room - 18f * dense) {
            size *= (room - 18f * dense) / need;
            ink.setTextSize(size);
            need = ink.measureText(text);
        }
        float half = Math.min(room / 2f, Math.max(64f * dense, need / 2f + 16f * dense)), middle = wide / 2f, top = inset + 9f * dense, high = 36f * dense, show = Math.max(0f, fold);
        half *= 0.55f + 0.45f * Math.min(1.06f, show);
        for (int side = -1; side <= 1; side += 2) {
            float near = middle + side * (half - 5f * dense), far = middle + side * (half + 9f * dense), l = Math.min(near, far), r = Math.max(near, far);
            plate(canvas, l, top + 6f * dense, r, top + high + 5f * dense, 1, px, INK, paint);
            bar(canvas, l + px, top + 6f * dense + px, r - px, top + high + 5f * dense - px, 0xFFC9502F, paint);
        }
        plate(canvas, middle - half, top, middle + half, top + high, 1, px, INK, paint);
        bar(canvas, middle - half + px, top + px, middle + half - px, top + high - px, 0xFFE0633F, paint);
        bar(canvas, middle - half + px, top + px, middle + half - px, top + high - 3f * px, ORANGE, paint);
        bar(canvas, middle - half + px, top + px, middle + half - px, top + 2f * px, 0xFFFFA48C, paint);
        float seen = Math.max(0f, Math.min(1f, (show - 0.4f) / 0.5f));
        if (seen <= 0f) return;
        edge.setTextSize(size);
        edge.setStrokeWidth(3f * px);
        edge.setColor(fade(INK, seen));
        float base = top + high / 2f - px + size * 0.34f;
        canvas.drawText(text, middle, base, edge);
        ink.setColor(fade(WHITE, seen));
        canvas.drawText(text, middle, base, ink);
    }

    static final class Banner extends View {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String text;
        private final float dense;
        private final int px;
        private final boolean dark;
        int inset;

        Banner(Context context, String text) {
            super(context);
            this.text = text;
            dense = dense(context);
            px = px(context);
            int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            dark = hour < 6 || hour >= 20;
            for (Paint one : new Paint[] {ink, edge}) {
                one.setTypeface(bold(context));
                one.setTextAlign(Paint.Align.CENTER);
            }
            edge.setStyle(Paint.Style.STROKE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float wide = getWidth(), tall = getHeight(), high = 6f * px, top = tall - high;
            bar(canvas, 0f, 0f, wide, tall, dark ? 0xFF008793 : 0xFF4EC0CA, paint);
            bunting(canvas, inset, wide, SystemClock.uptimeMillis(), dense, px, paint);
            ribbon(canvas, text, wide, inset, 25f * dense, 132f * dense, 1f, dense, px, paint, ink, edge);
            bar(canvas, 0f, top, wide, tall, INK, paint);
            bar(canvas, 0f, top + px, wide, tall - px, 0xFF9CE659, paint);
            for (float x = 0f; x < wide; x += 8f * px) bar(canvas, x, top + 2f * px, x + 4f * px, tall - px, 0xFF73BF2E, paint);
            if (isShown() && !calm) postInvalidateDelayed(33L);
        }
    }

    static final class Face extends Drawable {
        private final Paint paint = new Paint();
        private final int px, tone;
        private final int fill;
        private boolean down;

        Face(Context context, int tone, int fill) {
            px = px(context);
            this.tone = tone;
            this.fill = fill;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int one : state) now |= one == android.R.attr.state_pressed || one == android.R.attr.state_focused;
            if (now == down) return false;
            down = now;
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect at = getBounds();
            if (fill == 0) {
                slab(canvas, at.left, at.top, at.right, at.bottom, 0f, down && tone == PLAIN ? MAIN : tone, true, px, paint);
                return;
            }
            plate(canvas, at.left, at.top, at.right, at.bottom, 4, px, INK, paint);
            plate(canvas, at.left + px, at.top + px, at.right - px, at.bottom - px, 3, px, 0xFFCFC28F, paint);
            plate(canvas, at.left + px, at.top + px, at.right - px, at.bottom - 4f * px, 3, px, down ? mix(fill, GOLD, 0.3f) : fill, paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static final class Key extends View {
        private final Paint paint = new Paint(), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Spring press = new Spring(900f, 38f, 0.004f), pop = new Spring(520f, 17f, 0.004f);
        private final int px;
        private final float dense;
        private String label, icon;
        private int tone;
        private boolean held;
        private long before;

        Key(Context context, String label, String icon, int tone) {
            super(context);
            dense = dense(context);
            px = px(context);
            this.label = label;
            this.icon = icon;
            this.tone = tone;
            ink.setTypeface(font(context));
            ink.setTextSize(16f * context.getResources().getDisplayMetrics().scaledDensity);
            ink.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
            setFocusable(true);
            if (label != null) setContentDescription(label);
            pop.jump(1f);
        }

        void put(String label, String icon, int tone) {
            this.label = label;
            this.icon = icon;
            this.tone = tone;
            requestLayout();
            invalidate();
        }

        void bounce() {
            pop.at = 0.82f;
            invalidate();
        }

        float room() {
            return label == null ? 0f : ink.measureText(label) + 28f * dense;
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            int wide = Math.round(label == null ? 44f * dense : Math.max(64f * dense, room())), tall = Math.round(46f * dense);
            setMeasuredDimension(resolveSize(wide, wideSpec), resolveSize(tall, tallSpec));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) return false;
            int action = event.getActionMasked();
            boolean inside = event.getX() >= 0 && event.getY() >= 0 && event.getX() <= getWidth() && event.getY() <= getHeight();
            if (action == MotionEvent.ACTION_DOWN) held = true;
            else if (action == MotionEvent.ACTION_MOVE) held &= inside;
            else if (action == MotionEvent.ACTION_CANCEL) held = false;
            else if (action == MotionEvent.ACTION_UP && held) {
                held = false;
                performClick();
            }
            invalidate();
            return true;
        }

        @Override
        protected void onFocusChanged(boolean gain, int direction, Rect from) {
            super.onFocusChanged(gain, direction, from);
            invalidate();
        }

        @Override
        public void onHoverChanged(boolean hovered) {
            super.onHoverChanged(hovered);
            invalidate();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            float time = Math.min(0.04f, (now - before) / 1000f);
            before = now;
            press.to = held || isPressed() ? 1f : 0f;
            boolean moving = press.step(time) | pop.step(time);
            boolean on = isEnabled(), lit = on && isFocused() && !isInTouchMode();
            float wide = getWidth(), tall = getHeight(), down = Math.max(0f, Math.min(1f, press.at));
            canvas.save();
            canvas.scale(pop.at, pop.at, wide / 2f, tall / 2f);
            slab(canvas, 0f, 0f, wide, tall, down, tone, on, px, paint);
            if (on && isHovered() && !held) plate(canvas, px, px, wide - px, tall - 3f * px, 2, px, 0x18543847, paint);
            float y = (tall - 2f * px) / 2f + 2f * px * down;
            int color = slabInk(tone, on);
            if (icon != null) {
                float x = wide / 2f;
                if (label != null) x -= (ink.measureText(label) + 6f * dense) / 2f;
                paint.setColor(INK);
                stamp(canvas, icon, color, x, y, Math.round(dense * 1.7f), paint);
            }
            if (label != null) {
                ink.setColor(color);
                float size = ink.getTextSize(), need = ink.measureText(label), space = wide - 14f * dense - (icon == null ? 0f : 26f * dense);
                if (need > space) ink.setTextSize(size * space / need);
                canvas.drawText(label, wide / 2f + (icon == null ? 0f : 13f * dense), y + ink.getTextSize() * 0.34f, ink);
                ink.setTextSize(size);
            }
            if (lit) brackets(canvas, -px, -px, wide + px, tall + px, px, paint);
            canvas.restore();
            if (moving) postInvalidateOnAnimation();
        }
    }

    static void brackets(Canvas canvas, float left, float top, float right, float bottom, int px, Paint paint) {
        float arm = 6f * px, thick = 2f * px;
        paint.setColor(ORANGE);
        for (int side = 0; side < 4; side++) {
            boolean east = side % 2 == 1, south = side > 1;
            float x = east ? right : left, y = south ? bottom : top, wx = east ? -1f : 1f, wy = south ? -1f : 1f;
            canvas.drawRect(Math.min(x, x + wx * arm), Math.min(y, y + wy * thick), Math.max(x, x + wx * arm), Math.max(y, y + wy * thick), paint);
            canvas.drawRect(Math.min(x, x + wx * thick), Math.min(y, y + wy * arm), Math.max(x, x + wx * thick), Math.max(y, y + wy * arm), paint);
        }
    }

    static EditText field(Context context, String text, int type, String hint) {
        final EditText field = new EditText(context);
        float dense = dense(context);
        final Sheet sheet = new Sheet(context, 3, INK, WHITE);
        field.setInputType(type);
        field.setSingleLine((type & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        field.setTypeface(font(context));
        field.setTextSize(17);
        field.setTextColor(INK);
        field.setHintTextColor(0x80543847);
        field.setHint(hint);
        field.setText(text);
        field.setBackground(sheet);
        field.setPadding(Math.round(14 * dense), Math.round(12 * dense), Math.round(14 * dense), Math.round(12 * dense));
        field.setHighlightColor(0x66FFC632);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setOnFocusChangeListener((view, focused) -> sheet.dress(focused ? ORANGE : INK, WHITE));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(ORANGE);
            cursor.setSize(Math.max(2, Math.round(2 * dense)), Math.round(20 * dense));
            field.setTextCursorDrawable(cursor);
            field.setTextSelectHandle(tint(field.getTextSelectHandle()));
            field.setTextSelectHandleLeft(tint(field.getTextSelectHandleLeft()));
            field.setTextSelectHandleRight(tint(field.getTextSelectHandleRight()));
        }
        return field;
    }

    private static Drawable tint(Drawable drawable) {
        if (drawable == null) return null;
        Drawable copy = drawable.mutate();
        copy.setTint(ORANGE);
        return copy;
    }

    static TextView words(Context context, String text, float size, int color, boolean strong) {
        TextView view = new TextView(context);
        view.setTypeface(strong ? bold(context) : font(context));
        view.setTextSize(size);
        view.setTextColor(color);
        view.setText(text);
        view.setIncludeFontPadding(false);
        view.setLineSpacing(3f * dense(context), 1f);
        return view;
    }
}

final class Popup extends FrameLayout {
    private static final String MARK = "popup";
    private final FrameLayout root;
    private final Sheet card;
    private final LinearLayout keys;
    private final TextView status;
    private final List<View> shut = new ArrayList<>();
    private final float dense;
    private final View scrim;
    private View back, first;
    private NestedScrollView scroller;
    private LinearLayout stack;
    private boolean closing, stuck, busy, begun;
    private float open, typed, typedGoal;
    private ValueAnimator opening, typing;
    private int natural;
    private Runnable closed;
    private View.OnKeyListener listener;
    EditText field;

    private static final class Sheet extends LinearLayout {
        private final Paint paint = new Paint();
        private final int px;
        int most;

        Sheet(Context context) {
            super(context);
            px = Flap.px(context);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
            setClickable(true);
        }

        @Override
        protected void onMeasure(int wideSpec, int tallSpec) {
            super.onMeasure(wideSpec, tallSpec);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float wide = getWidth(), tall = getHeight();
            Flap.plate(canvas, 0f, 0f, wide, tall, 6, px, Flap.INK, paint);
            Flap.plate(canvas, px, px, wide - px, tall - px, 5, px, Flap.EDGE, paint);
            Flap.plate(canvas, 3f * px, 3f * px, wide - 3f * px, tall - 3f * px, 4, px, Flap.SAND, paint);
            super.onDraw(canvas);
        }
    }

    Popup(FrameLayout root, String title) {
        super(root.getContext());
        this.root = root;
        Context context = getContext();
        dense = Flap.dense(context);
        setTag(MARK);
        scrim = new View(context);
        scrim.setBackgroundColor(0xB0201420);
        scrim.setOnClickListener(v -> back());
        scrim.setFocusable(false);
        addView(scrim, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        card = new Sheet(context);
        card.setPadding(dp(20), dp(20), dp(20), dp(18));
        TextView head = Flap.words(context, title, 21, Flap.RUST, true);
        head.setGravity(Gravity.CENTER);
        card.addView(head, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        status = Flap.words(context, "", 13, Flap.RUST, false);
        status.setVisibility(GONE);
        keys = new LinearLayout(context);
        keys.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        addView(card, place);
    }

    private int dp(float value) {
        return Math.round(value * dense);
    }

    private LinearLayout stack() {
        if (stack != null) return stack;
        stack = new LinearLayout(getContext());
        stack.setOrientation(LinearLayout.VERTICAL);
        scroller = new NestedScrollView(getContext());
        scroller.addView(stack, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f);
        place.topMargin = dp(12);
        card.addView(scroller, place);
        return stack;
    }

    Popup text(String text) {
        TextView words = Flap.words(getContext(), text, 15, Flap.INK, false);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        place.topMargin = stack == null ? 0 : dp(12);
        stack().addView(words, place);
        return this;
    }

    Popup body(View view) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        place.topMargin = stack == null ? 0 : dp(12);
        stack().addView(view, place);
        if (view instanceof EditText && field == null) field = (EditText) view;
        return this;
    }

    Popup fill(View view) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f);
        place.topMargin = dp(12);
        card.addView(view, place);
        tall = true;
        return this;
    }

    private boolean tall;

    Popup key(String label, int tone, final Runnable run) {
        return key(label, tone, true, run);
    }

    Popup key(String label, int tone, final boolean leave, final Runnable run) {
        Flap.Key key = new Flap.Key(getContext(), label, null, tone);
        key.setOnClickListener(v -> {
            if (busy || closing) return;
            if (leave) close();
            if (run != null) run.run();
        });
        keys.addView(key);
        if (tone == Flap.MAIN || first == null) first = key;
        return this;
    }

    Popup stuck() {
        stuck = true;
        return this;
    }

    Popup closed(Runnable closed) {
        this.closed = closed;
        return this;
    }

    Popup keys(View.OnKeyListener listener) {
        this.listener = listener;
        return this;
    }

    void say(String text, boolean trouble) {
        status.setText(text == null ? "" : text);
        status.setTextColor(trouble ? Flap.RUST : Flap.SOFT);
        status.setVisibility(text == null || text.isEmpty() ? GONE : VISIBLE);
        if (!trouble || text == null || Flap.calm) return;
        status.setAlpha(0f);
        status.animate().alpha(1f).setDuration(160L).start();
        card.animate().cancel();
        card.setTranslationX(dp(9));
        card.animate().translationX(0f).setInterpolator(new OvershootInterpolator(6f)).setDuration(320L).start();
    }

    void busy(boolean on) {
        busy = on;
        for (int i = 0; i < keys.getChildCount(); i++) keys.getChildAt(i).setEnabled(!on);
        if (field != null) field.setEnabled(!on);
    }

    boolean open() {
        return !closing && getParent() != null;
    }

    Popup show() {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        place.topMargin = dp(8);
        card.addView(status, place);
        place = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        place.topMargin = dp(16);
        card.addView(keys, place);
        for (int i = 0; i < root.getChildCount(); i++) {
            View view = root.getChildAt(i);
            if (!(view instanceof ViewGroup) || view instanceof ToastCard) continue;
            if (((ViewGroup) view).getDescendantFocusability() == ViewGroup.FOCUS_BLOCK_DESCENDANTS) continue;
            shut.add(view);
        }
        back = root.findFocus();
        InputMethodManager keyboard = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null && back != null) keyboard.hideSoftInputFromWindow(back.getWindowToken(), 0);
        for (View view : shut) ((ViewGroup) view).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        root.addView(this, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setElevation(dp(16));
        typed = typedGoal = lastTyped;
        place();
        postOnAnimation(() -> postOnAnimation(() -> {
            if (closing) return;
            begun = true;
            swing(1f, Flap.calm ? 1L : 300L);
        }));
        if (field != null && !SettingsActivity.bigScreen(getContext())) {
            field.requestFocus();
            field.postDelayed(() -> {
                if (keyboard != null && open()) keyboard.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
            }, 60L);
        } else if (first != null && !isInTouchMode()) {
            first.requestFocus();
        }
        return this;
    }

    private static int lastTyped;

    static boolean keyboard(FrameLayout root, int tall, int bars) {
        boolean any = false;
        lastTyped = Math.max(0, tall - bars);
        for (int i = 0; i < root.getChildCount(); i++) {
            View view = root.getChildAt(i);
            if (!(view instanceof Popup)) continue;
            any = true;
            ((Popup) view).follow(lastTyped);
        }
        return any;
    }

    private void follow(int goal) {
        if (goal == typedGoal) return;
        typedGoal = goal;
        if (typing != null) typing.cancel();
        if (Flap.calm) {
            typed = goal;
            squeeze();
            return;
        }
        final float from = typed;
        typing = ValueAnimator.ofFloat(0f, 1f);
        typing.setDuration(285L);
        typing.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        typing.addUpdateListener(step -> {
            float share = (Float) step.getAnimatedValue();
            typed = share >= 1f ? typedGoal : from + (typedGoal - from) * share;
            squeeze();
        });
        typing.start();
    }

    private void squeeze() {
        int room = Math.round(getHeight() - Math.max(typed, 0f)) - dp(24);
        if (tall || natural > room || card.getHeight() < natural) requestLayout();
        place();
    }

    private void swing(final float goal, long time) {
        if (opening != null) opening.cancel();
        final float from = open;
        card.setLayerType(LAYER_TYPE_HARDWARE, null);
        opening = ValueAnimator.ofFloat(0f, 1f);
        opening.setDuration(time);
        opening.setInterpolator(goal > 0f ? new PathInterpolator(0.16f, 1f, 0.3f, 1f) : new PathInterpolator(0.4f, 0f, 0.8f, 0.6f));
        opening.addUpdateListener(step -> {
            float share = (Float) step.getAnimatedValue();
            open = share >= 1f ? goal : from + (goal - from) * share;
            place();
            if (open != goal) return;
            card.setLayerType(LAYER_TYPE_NONE, null);
            if (goal == 0f && getParent() != null) root.post(() -> root.removeView(this));
        });
        opening.start();
    }

    private void place() {
        float show = begun ? Math.min(1f, open * (closing ? 1f : 1.6f)) : 0.01f, size = (closing ? 0.96f : 0.9f) + (closing ? 0.04f : 0.1f) * open;
        scrim.setAlpha(begun ? Math.min(1f, open * 1.2f) : 0f);
        card.setAlpha(show);
        card.setScaleX(size);
        card.setScaleY(size);
        card.setTranslationY((1f - open) * dp(closing ? 10 : 26) - typed / 2f);
    }

    @Override
    protected void onMeasure(int wideSpec, int tallSpec) {
        int wide = MeasureSpec.getSize(wideSpec), high = MeasureSpec.getSize(tallSpec), most = Math.max(dp(150), high - Math.round(typed) - dp(24));
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) card.getLayoutParams();
        int across = Math.min(wide - dp(28), dp(tall ? 620 : 440));
        place.width = across;
        int inner = across - card.getPaddingLeft() - card.getPaddingRight();
        lineUp(inner);
        if (tall) {
            place.height = most;
        } else {
            place.height = LayoutParams.WRAP_CONTENT;
            if (scroller != null) {
                stack.measure(MeasureSpec.makeMeasureSpec(inner, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                LinearLayout.LayoutParams at = (LinearLayout.LayoutParams) scroller.getLayoutParams();
                at.weight = 0f;
                at.height = 0;
                card.measure(MeasureSpec.makeMeasureSpec(across, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int rest = card.getMeasuredHeight();
                natural = rest + stack.getMeasuredHeight();
                at.height = Math.max(dp(40), Math.min(stack.getMeasuredHeight(), most - rest));
            }
        }
        super.onMeasure(wideSpec, tallSpec);
    }

    private void lineUp(int inner) {
        int count = keys.getChildCount();
        if (count == 0) return;
        float widest = 0f;
        for (int i = 0; i < count; i++) widest = Math.max(widest, ((Flap.Key) keys.getChildAt(i)).room());
        boolean side = widest * count + dp(8) * (count - 1) <= inner;
        keys.setOrientation(side ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        for (int i = 0; i < count; i++) {
            LinearLayout.LayoutParams at = (LinearLayout.LayoutParams) keys.getChildAt(i).getLayoutParams();
            at.width = side && count > 1 ? 0 : side ? Math.min(inner, dp(220)) : LayoutParams.MATCH_PARENT;
            at.weight = side && count > 1 ? 1f : 0f;
            at.height = dp(48);
            at.leftMargin = side && i > 0 ? dp(8) : 0;
            at.topMargin = !side && i > 0 ? dp(8) : 0;
        }
    }

    void back() {
        if (!stuck && !busy) close();
    }

    void close() {
        if (closing) return;
        closing = true;
        InputMethodManager keyboard = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(getWindowToken(), 0);
        for (View view : shut) ((ViewGroup) view).setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        if (back != null && back.isShown()) back.requestFocus();
        if (!begun) {
            open = 0f;
            begun = true;
        }
        swing(0f, Flap.calm ? 1L : 170L);
        if (closed != null) closed.run();
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        super.onGenericMotionEvent(event);
        return true;
    }

    static Popup top(FrameLayout root) {
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View view = root.getChildAt(i);
            if (view instanceof Popup && !((Popup) view).closing) return (Popup) view;
        }
        return null;
    }

    boolean key(KeyEvent event) {
        return listener != null && listener.onKey(this, event.getKeyCode(), event);
    }
}

final class ToastCard extends LinearLayout {
    static final int DONE = 0, OFF = 1, WARN = 2;
    private static final String[] TROUBLE = {"could not", "couldn't", "no app", "no browser", "no file", "too big", "is empty", "may not", "aren't", " first", "not a ", "won't"};
    private static final String[] QUIET = {" off", "removed", "deleted", "cleared", "reset", "removing", "no settings"};
    private static final String MARK = "toastCard";

    private final float density;
    private final Runnable leave = this::dismiss;
    private boolean leaving;

    private ToastCard(FrameLayout root, String message, String action, OnClickListener listener) {
        super(root.getContext());
        density = getResources().getDisplayMetrics().density;
        setTag(MARK);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(dp(56));
        setBackground(new Plate(getContext(), kind(message)));
        setPadding(dp(52), dp(12), dp(action == null ? 20 : 10), dp(14));
        TextView text = Flap.words(getContext(), message, 14.5f, Flap.INK, false);
        text.setMaxLines(4);
        int room = Math.min(root.getWidth() > 0 ? root.getWidth() : getResources().getDisplayMetrics().widthPixels, dp(520));
        text.setMaxWidth(Math.max(dp(90), room - dp(52 + 44) - (action == null ? 0 : dp(50) + Math.round(action.length() * 10f * density))));
        addView(text, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        if (action != null) {
            Flap.Key button = new Flap.Key(getContext(), action, null, Flap.MAIN);
            button.setOnClickListener(v -> {
                if (leaving) return;
                dismiss();
                if (listener != null) listener.onClick(v);
            });
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40));
            place.setMarginStart(dp(12));
            addView(button, place);
        }
        setOnClickListener(v -> dismiss());
        setFocusable(false);
    }

    static void show(FrameLayout root, String message, String action, OnClickListener listener, int under) {
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View old = root.getChildAt(i);
            if (old instanceof ToastCard) ((ToastCard) old).dismiss();
        }
        ToastCard card = new ToastCard(root, message, action, listener);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        place.bottomMargin = under + card.dp(14);
        place.leftMargin = place.rightMargin = card.dp(12);
        root.addView(card, place);
        card.setElevation(card.dp(20));
        card.setAlpha(0f);
        card.setTranslationY(card.dp(46));
        card.animate().alpha(1f).translationY(0f).setInterpolator(new OvershootInterpolator(1.6f)).setDuration(320L).start();
        card.postDelayed(card.leave, action == null ? 2200L + message.length() * 22L : 5600L);
    }

    private static int kind(String message) {
        String low = message.toLowerCase(Locale.US);
        for (String word : TROUBLE) if (low.contains(word)) return WARN;
        for (String word : QUIET) if (low.contains(word)) return OFF;
        return DONE;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private void dismiss() {
        if (leaving) return;
        leaving = true;
        removeCallbacks(leave);
        animate().cancel();
        animate().alpha(0f).translationY(getTranslationY() + dp(26)).setInterpolator(null).setDuration(170L).withEndAction(() -> {
            if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
        }).start();
    }

    static final class Plate extends Drawable {
        private static final int[] BADGE = {Flap.LEAF, Flap.FAINT, Flap.ORANGE};
        private static final String[] GLYPH = {"tick", "minus", "warn"};
        private final Paint paint = new Paint();
        private final int px;
        private final float dense;
        private int kind;

        Plate(Context context, int kind) {
            px = Flap.px(context);
            dense = Flap.dense(context);
            this.kind = kind;
        }

        void dress(int kind) {
            if (this.kind == kind) return;
            this.kind = kind;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect at = getBounds();
            Flap.plate(canvas, at.left, at.top, at.right, at.bottom, 4, px, Flap.INK, paint);
            Flap.plate(canvas, at.left + px, at.top + px, at.right - px, at.bottom - 3f * px, 3, px, Flap.CARD, paint);
            float side = 26f * dense, left = at.left + 13f * dense, y = at.top + (at.height() - 2f * px) / 2f;
            Flap.framed(canvas, left, y - side / 2f, left + side, y + side / 2f, 3, px, Flap.INK, BADGE[kind], paint);
            Flap.stamp(canvas, GLYPH[kind], Flap.WHITE, left + side / 2f, y, Math.round(dense * 1.4f), paint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
