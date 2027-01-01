package mg.turbobot.ui;

import mg.turbobot.R;
import mg.turbobot.data.Prefs;
import mg.turbobot.license.LicenseManager;
import mg.turbobot.rules.Rules;
import mg.turbobot.service.TurboBotService;
import mg.turbobot.util.NetTime;

import android.annotation.SuppressLint;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.res.ResourcesCompat;
import androidx.appcompat.widget.SwitchCompat;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
@SuppressLint({"NewApi", "LocalSuppress", "DiscouragedApi"})
public class MainActivity extends Activity {
    private static final boolean ANIMATE_LOGO = false;
    private static final String CONTACT_NUMBER = "261340181327";
    private Typeface GX;
    private Typeface GX_BOLD;
    private static final String[] KNOWN_BROWSERS = {"com.android.chrome", "com.chrome.beta", "com.sec.android.app.sbrowser", "org.mozilla.firefox", "com.brave.browser", "com.microsoft.emmx", "com.opera.browser", "com.opera.mini.native", "com.kiwibrowser.browser", "com.vivaldi.browser", "com.duckduckgo.mobile.android"};
    private static final int MATCH = -1;
    private static final String TELEGRAM_USER = "NestorAlvisy";
    private static final int WRAP = -2;
    private static boolean reopenSettings;
    private Button btnBattery;
    private Button btnPick;
    private Button btnWebOpen;
    private Button btnWebToggle;
    private TextView capDone;
    private TextView capTime;
    private TextView capToday;
    private EditText etToken;
    private View fabView;
    private AnimatorSet floatAnim;
    private LicenseManager license;
    private View licenseCardView;
    private View licensePanel;
    private boolean light;
    private LinearLayout logCard;
    private ImageView logo;
    private LinearLayout modePr;
    private LinearLayout modeTurbo;
    private GxViews.PowerButton power;
    private Prefs prefs;
    private FrameLayout rootFrame;
    private ScrollView scroll;
    private boolean settingsOpen;
    private View settingsPanel;
    private TextView statsTv;
    private TextView tvAccess;
    private TextView tvBrowser;
    private TextView tvBrowserSet;
    private TextView tvCommandBadge;
    private TextView tvSpeedValue;
    private TextView tvSpeedFactor;
    private TextView tvSettingsSite;
    private TextView tvCounters;
    private TextView tvDevice;
    private TextView tvDone;
    private TextView tvEvents;
    private TextView tvLicInfo;
    private TextView tvLicStatus;
    private TextView tvLog;
    private TextView tvPowerHint;
    private TextView tvPowerLabel;
    private TextView tvSpeedDesc;
    private TextView tvStatus;
    private TextView tvTime;
    private TextView tvToday;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final TextView[] stepChips = new TextView[5];
    private int toggleState = MATCH;
    private int pillColor = 0;
    private int licenseStatusColor;
    private int lastPhase = WRAP;
    private int lastModeStyled = MATCH;
    private SeekBar speedSeek;
    private final Map<String, EditText> fields = new LinkedHashMap();
    private final Runnable refresher = new Runnable() { // from class: mg.turbobot.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            MainActivity.this.refresh();
            MainActivity.this.ui.postDelayed(this, 600L);
        }
    };

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        this.prefs = new Prefs(this);
        this.light = this.prefs.uiLight();
        setTheme(this.light ? R.style.AppThemeLight : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        this.GX = ResourcesCompat.getFont(this, R.font.poppins_regular);
        this.GX_BOLD = ResourcesCompat.getFont(this, R.font.poppins_semibold);
        this.license = new LicenseManager(this);
        setContentView(buildUi());
        if (this.light && Build.VERSION.SDK_INT >= 26) {
            try {
                getWindow().getDecorView().setSystemUiVisibility(getWindow().getDecorView().getSystemUiVisibility() | 16);
            } catch (Throwable th) {
            }
        }
        refresh();
        if (reopenSettings) {
            reopenSettings = ANIMATE_LOGO;
            this.ui.post(new Runnable() { // from class: mg.turbobot.MainActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.openSettings();
                }
            });
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        refresh();
        this.ui.removeCallbacks(this.refresher);
        this.ui.postDelayed(this.refresher, 600L);
        startFloat();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.ui.removeCallbacks(this.refresher);
        stopFloat();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.licensePanel != null && this.licensePanel.getVisibility() == View.VISIBLE) {
            closeLicensePanel();
        } else if (this.settingsOpen) {
            closeSettings();
        } else {
            super.onBackPressed();
        }
    }

    private void startFloat() {
        if (this.logo == null || (this.floatAnim != null && this.floatAnim.isRunning())) {
            return;
        }
        ObjectAnimator bob = ObjectAnimator.ofFloat(this.logo, View.TRANSLATION_Y, 0.0f, -dp(7), 0.0f);
        bob.setDuration(2200L);
        bob.setRepeatCount(ObjectAnimator.INFINITE);
        bob.setInterpolator(new AccelerateDecelerateInterpolator());
        ObjectAnimator tilt = ObjectAnimator.ofFloat(this.logo, View.ROTATION, -3.0f, 3.0f, -3.0f);
        tilt.setDuration(3600L);
        tilt.setRepeatCount(ObjectAnimator.INFINITE);
        tilt.setInterpolator(new AccelerateDecelerateInterpolator());
        this.floatAnim = new AnimatorSet();
        this.floatAnim.playTogether(bob, tilt);
        this.floatAnim.start();
    }

    private void stopFloat() {
        if (this.floatAnim != null) {
            this.floatAnim.cancel();
            this.floatAnim = null;
        }
        if (this.logo != null) {
            this.logo.setTranslationY(0.0f);
            this.logo.setRotation(0.0f);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int c(int colorRes) {
        int v = getColor(colorRes);
        if (!this.light) {
            return v;
        }
        if (colorRes == R.color.bg) {
            return getColor(R.color.bg_light);
        }
        if (colorRes == R.color.text) {
            return getColor(R.color.text_light);
        }
        if (colorRes == R.color.card || colorRes == R.color.panel) {
            return getColor(R.color.card_light);
        }
        if (colorRes == R.color.muted) {
            return getColor(R.color.muted_light);
        }
        if (colorRes == R.color.field) {
            return 0xFFFFFFFF;
        }
        if (colorRes == R.color.border) {
            return 0xFFD0DCEC;
        }
        if (colorRes == R.color.green) {
            return 0xFF087D5B;
        }
        if (colorRes == R.color.amber) {
            return 0xFF936000;
        }
        if (colorRes == R.color.violet) {
            return 0xFF7046BE;
        }
        if (colorRes == R.color.orange) {
            return 0xFFB85511;
        }
        if (colorRes == R.color.cyan) {
            return 0xFF087F9C;
        }
        if (colorRes == R.color.blue) {
            return 0xFF4657C8;
        }
        if (colorRes == R.color.pink) {
            return 0xFFB83273;
        }
        if (colorRes == R.color.red) {
            return 0xFFC63850;
        }
        if (colorRes == R.color.ink) {
            return getColor(R.color.text_light);
        }
        return v;
    }

    private int cCard() {
        return c(this.light ? R.color.card_light : R.color.card);
    }

    private int cTile() {
        return this.light ? 0xFFE8EFF8 : 0xFF15263D;
    }

    private int cChip() {
        return this.light ? 0xFFE1EAF5 : 0xFF172840;
    }

    private int cBar() {
        return this.light ? 0xFFFFFFFF : 0xFF122139;
    }

    private int cGhost() {
        return this.light ? 0xFFE5EDF7 : 0xFF172941;
    }

    private int cGhostText() {
        return this.light ? 0xFF334761 : 0xFFD8E5F5;
    }

    private int tintBg(int accent, float dark) {
        return this.light ? shade(accent, 0.84f) : shade(accent, dark);
    }

    private int tintFg(int accent) {
        return this.light ? shade(accent, -0.3f) : accent;
    }

    private void glowText(TextView t, int radiusPx, int color) {
        if (this.light) {
            return;
        }
        t.setShadowLayer(radiusPx, 0.0f, 0.0f, color);
    }

    private View buildUi() {
        this.rootFrame = new FrameLayout(this);
        this.rootFrame.setBackgroundColor(c(R.color.bg));
        addAppBackground(this.rootFrame);
        ScrollView sv = new ScrollView(this);
        this.scroll = sv;
        sv.setFillViewport(ANIMATE_LOGO);
        sv.setVerticalScrollBarEnabled(ANIMATE_LOGO);
        sv.setVerticalFadingEdgeEnabled(ANIMATE_LOGO);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(112));
        root.setClipChildren(ANIMATE_LOGO);
        sv.addView(root, new ViewGroup.LayoutParams(MATCH, WRAP));
        root.addView(buildHeader());
        root.addView(buildModeSelector());
        root.addView(buildPowerZone());
        root.addView(buildStateCard());
        this.rootFrame.addView(sv, new FrameLayout.LayoutParams(MATCH, MATCH));
        GxViews.GearButton fab = new GxViews.GearButton(this);
        fab.setPalette(c(R.color.card), c(R.color.cyan), c(R.color.text), c(R.color.green));
        fab.setContentDescription("Paramètres");
        fab.setOnClickListener(new View.OnClickListener() { // from class: mg.turbobot.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                v.performHapticFeedback(1);
                MainActivity.this.openSettings();
            }
        });
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(62), dp(62), Gravity.BOTTOM | Gravity.END);
        flp.rightMargin = dp(18);
        flp.bottomMargin = dp(22);
        this.rootFrame.addView(fab, flp);
        this.fabView = fab;
        attachDraggableSettingsButton(fab);
        FrameLayout spWrap = new FrameLayout(this);
        spWrap.setBackgroundColor(c(R.color.bg));
        addAppBackground(spWrap);
        spWrap.addView(buildSettingsPanel(), new FrameLayout.LayoutParams(MATCH, MATCH));
        this.settingsPanel = spWrap;
        this.settingsPanel.setVisibility(View.GONE);
        this.rootFrame.addView(this.settingsPanel, new FrameLayout.LayoutParams(MATCH, MATCH));
        if (LicenseManager.ENFORCEMENT_ENABLED) {
            this.licensePanel = buildLicensePanel();
            this.licensePanel.setVisibility(View.GONE);
            this.rootFrame.addView(this.licensePanel, new FrameLayout.LayoutParams(MATCH, MATCH));
        }
        return this.rootFrame;
    }

    private void addAppBackground(FrameLayout f) {
        int top = c(R.color.bg);
        int bottom = this.light ? 0xFFE7EEF8 : 0xFF0B1727;
        GradientDrawable surface = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        f.setBackground(surface);
        View glowTop = new View(this);
        GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.OVAL);
        glow.setColor(alpha(c(R.color.cyan), this.light ? 18 : 14));
        glowTop.setBackground(glow);
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(dp(280), dp(280), Gravity.TOP | Gravity.END);
        gp.rightMargin = -dp(105);
        gp.topMargin = dp(80);
        f.addView(glowTop, gp);
        View glowBottom = new View(this);
        GradientDrawable pinkGlow = new GradientDrawable();
        pinkGlow.setShape(GradientDrawable.OVAL);
        pinkGlow.setColor(alpha(c(R.color.pink), this.light ? 12 : 9));
        glowBottom.setBackground(pinkGlow);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(240), dp(240), Gravity.BOTTOM | Gravity.START);
        bp.leftMargin = -dp(140);
        bp.bottomMargin = dp(100);
        f.addView(glowBottom, bp);
    }

    private Drawable clayCut(int base, int cutDp, int depthDp) {
        return new GxViews.ClayCutDrawable(base, dp(cutDp), dp(depthDp));
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        LinearLayout brandBar = new LinearLayout(this);
        brandBar.setOrientation(LinearLayout.HORIZONTAL);
        brandBar.setGravity(Gravity.CENTER_VERTICAL);
        brandBar.setPadding(dp(2), dp(2), dp(2), dp(16));
        ImageView brandMark = new ImageView(this);
        brandMark.setImageResource(R.mipmap.ic_launcher_round);
        brandMark.setScaleType(ImageView.ScaleType.FIT_CENTER);
        brandBar.addView(brandMark, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout brandCopy = new LinearLayout(this);
        brandCopy.setOrientation(LinearLayout.VERTICAL);
        TextView brandName = text("TurboPR", 20, R.color.text, true);
        brandName.setLetterSpacing(0.01f);
        TextView brandCaption = text("SOCIAL AUTOMATION", 9, R.color.muted, true);
        brandCaption.setLetterSpacing(0.10f);
        brandCopy.addView(brandName);
        brandCopy.addView(brandCaption);
        LinearLayout.LayoutParams brandCopyLp = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        brandCopyLp.leftMargin = dp(10);
        brandBar.addView(brandCopy, brandCopyLp);
        TextView productPill = text("DASHBOARD", 9, R.color.cyan, true);
        productPill.setLetterSpacing(0.055f);
        productPill.setPadding(dp(10), dp(7), dp(10), dp(7));
        productPill.setBackground(rounded(tintBg(c(R.color.cyan), -0.72f), 14, alpha(c(R.color.cyan), 110), 1));
        brandBar.addView(productPill);
        header.addView(brandBar);

        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(gradient(c(R.color.card), this.light ? tintBg(c(R.color.cyan), -0.2f) : shade(c(R.color.blue), -0.68f), 24, c(R.color.border), 1));
        hero.setPadding(dp(20), dp(20), dp(14), dp(20));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClipChildren(ANIMATE_LOGO);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView overline = text("VOTRE ESPACE DE PILOTAGE", 9, R.color.cyan, true);
        overline.setLetterSpacing(0.08f);
        TextView title = text("Pilotez vos tâches\nen toute simplicité", 21, R.color.text, true);
        title.setLineSpacing(dp(1), 1.0f);
        title.setPadding(0, dp(8), 0, dp(4));
        TextView sub = text("TurboAbonnes et PR.SOCIAL\nréunis dans un seul espace.", 11, R.color.muted, ANIMATE_LOGO);
        col.addView(overline);
        col.addView(title);
        col.addView(sub);
        row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        this.logo = new ImageView(this);
        this.logo.setImageResource(R.drawable.ic_robot_foreground);
        this.logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.logo.setContentDescription(LicenseManager.ENFORCEMENT_ENABLED
                ? "Robot TurboPR mihetsiketsika. Tsindrio hanokatra ny activation licence."
                : "Sary robot TurboPR mihetsiketsika");
        if (LicenseManager.ENFORCEMENT_ENABLED) {
            this.logo.setFocusable(true);
            this.logo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(1);
                    MainActivity.this.showLicensePanel();
                }
            });
        }
        LinearLayout.LayoutParams robotLp = new LinearLayout.LayoutParams(dp(94), dp(112));
        robotLp.leftMargin = dp(8);
        row.addView(this.logo, robotLp);
        hero.addView(row, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        header.addView(hero, heroLp);
        header.setPadding(0, 0, 0, dp(20));
        return header;
    }

    private View buildModeSelector() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        TextView cap = text("PLATEFORMES", 11, R.color.muted, true);
        cap.setLetterSpacing(0.10f);
        cap.setPadding(dp(4), 0, 0, dp(6));
        linearLayout.addView(cap);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        this.modeTurbo = modeTile("TURBO", "TurboAbonnes", "turbo");
        this.modePr = modeTile("PR.SOCIAL", "pr.social", "pr");
        LinearLayout modeAviso = manualAvisoTile();
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        a.rightMargin = dp(4);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        b.leftMargin = dp(4);
        b.rightMargin = dp(4);
        LinearLayout.LayoutParams c = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        c.leftMargin = dp(4);
        row.addView(this.modeTurbo, a);
        row.addView(this.modePr, b);
        row.addView(modeAviso, c);
        linearLayout.addView(row);
        TextView avisoHint = text("AVISO s'ouvre en manuel ; le robot reste arrêté.", 10, R.color.muted, ANIMATE_LOGO);
        avisoHint.setPadding(dp(4), dp(5), dp(4), 0);
        linearLayout.addView(avisoHint);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(MATCH, WRAP);
        wl.bottomMargin = dp(8);
        linearLayout.setLayoutParams(wl);
        return linearLayout;
    }

    private LinearLayout modeTile(String title, String sub, final String site) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10), dp(16), dp(10), dp(14));
        TextView a = text(title, 16, R.color.text, true);
        a.setLetterSpacing(0.035f);
        a.setGravity(Gravity.CENTER);
        try {
            Drawable ic = ResourcesCompat.getDrawable(getResources(),
                    "pr".equals(site) ? R.drawable.ic_site_pr : R.drawable.ic_site_turbo, getTheme());
            ic.setBounds(0, 0, dp(46), dp(46));
            a.setCompoundDrawables(null, ic, null, null);
            a.setCompoundDrawablePadding(dp(6));
        } catch (Throwable th) {
        }
        TextView b = text(sub, 11, R.color.muted, ANIMATE_LOGO);
        b.setGravity(Gravity.CENTER);
        t.addView(a);
        t.addView(b);
        t.setOnClickListener(new View.OnClickListener() { // from class: mg.turbobot.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (TurboBotService.isRunning()) {
                    MainActivity.this.toast("Désactivez d'abord la tâche pour changer de site");
                    return;
                }
                if (!site.equals(MainActivity.this.prefs.site())) {
                    v.performHapticFeedback(1);
                    MainActivity.this.prefs.setSite(site);
                    MainActivity.this.ensureBrowserQuiet();
                    MainActivity.this.lastModeStyled = MainActivity.MATCH;
                    MainActivity.this.refresh();
                }
            }
        });
        return t;
    }

    private LinearLayout manualAvisoTile() {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(13), dp(5), dp(12));
        tile.setBackground(ripple(rounded(cTile(), 16, c(R.color.border), 1), 16));
        tile.setElevation(dp(1));

        TextView icon = text("A", 19, R.color.blue, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(rounded(tintBg(c(R.color.blue), -0.72f), 14, alpha(c(R.color.blue), 120), 1));
        tile.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView title = text("AVISO", 14, R.color.text, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(5), 0, 0);
        tile.addView(title);
        TextView subtitle = text("manuel", 10, R.color.muted, ANIMATE_LOGO);
        subtitle.setGravity(Gravity.CENTER);
        tile.addView(subtitle);
        tile.setContentDescription("Ouvrir AVISO en mode manuel. Le robot n'exécute pas ces tâches.");
        tile.setFocusable(true);
        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TurboBotService.isRunning()) {
                    MainActivity.this.toast("Arrêtez le robot avant d'ouvrir AVISO");
                    return;
                }
                v.performHapticFeedback(1);
                try {
                    MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://aviso.bz/")));
                } catch (Throwable th) {
                    MainActivity.this.toast("Impossible d'ouvrir AVISO");
                }
            }
        });
        return tile;
    }

    private void styleModes() {
        boolean zIsPr = this.prefs.isPr();
        boolean zIsRunning = TurboBotService.isRunning();
        int i = ((zIsPr ? 1 : 0) * 2) + (zIsRunning ? 1 : 0);
        if (i == this.lastModeStyled) {
            return;
        }
        this.lastModeStyled = i;
        styleTile(this.modeTurbo, !zIsPr, c(R.color.cyan), c(R.color.blue), zIsRunning);
        styleTile(this.modePr, zIsPr, c(R.color.orange), c(R.color.pink), zIsRunning);
    }

    private int shade(int color, float f) {
        int r;
        int g;
        int b;
        int r2 = (color >> 16) & 255;
        int g2 = (color >> 8) & 255;
        int b2 = color & 255;
        if (f >= 0.0f) {
            r = r2 + ((int) ((255 - r2) * f));
            g = g2 + ((int) ((255 - g2) * f));
            b = b2 + ((int) ((255 - b2) * f));
        } else {
            r = (int) (r2 * (f + 1.0f));
            g = (int) (g2 * (f + 1.0f));
            b = (int) (b2 * (1.0f + f));
        }
        return Math.max(0, Math.min(255, b)) | (Math.max(0, Math.min(255, r)) << 16) | (-16777216) | (Math.max(0, Math.min(255, g)) << 8);
    }

    private Drawable clay(int base, int radiusDp, boolean pressedLook) {
        int depth = dp(pressedLook ? 3 : 7);
        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(shade(base, -0.45f));
        shadow.setCornerRadius(dp(radiusDp));
        GradientDrawable body = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{shade(base, 0.28f), base, shade(base, -0.12f)});
        body.setCornerRadius(dp(radiusDp));
        body.setStroke(dp(1), shade(base, 0.45f));
        GradientDrawable gloss = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{1728053247, 16777215});
        gloss.setCornerRadius(dp(radiusDp));
        LayerDrawable ld = new LayerDrawable(new Drawable[]{shadow, body, gloss});
        ld.setLayerInset(0, 0, depth, 0, 0);
        ld.setLayerInset(1, 0, 0, 0, depth);
        ld.setLayerInset(2, dp(5), dp(3), dp(5), depth + dp(26));
        return ld;
    }

    private void styleTile(LinearLayout t, boolean selected, int c1, int c2, boolean locked) {
        TextView a = (TextView) t.getChildAt(0);
        TextView b = (TextView) t.getChildAt(1);
        int base = selected ? c1 : cTile();
        Drawable surface = selected
                ? gradient(c1, c2, 16, alpha(c(R.color.text), 72), 1)
                : rounded(base, 16, c(R.color.border), 1);
        t.setBackground(ripple(surface, 16));
        t.setPadding(dp(8), dp(14), dp(8), dp(selected ? 19 : 17));
        int primaryText = selected && this.light ? c(R.color.ink) : c(R.color.text);
        a.setTextColor(primaryText);
        a.setShadowLayer(this.light ? 0.0f : dp(2), 0.0f, dp(1), shade(base, -0.6f));
        b.setTextColor(selected ? primaryText : c(R.color.muted));
        if (selected) {
            glow(t, c1);
        } else {
            t.setElevation(0.0f);
        }
        t.setAlpha((!locked || selected) ? 1.0f : 0.8f);
    }

    private View buildPowerZone() {
        LinearLayout z = card();
        z.setGravity(Gravity.CENTER_HORIZONTAL);
        z.setPadding(dp(16), dp(16), dp(16), dp(18));
        LinearLayout commandHead = new LinearLayout(this);
        commandHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView commandTitle = text("COMMANDE PRINCIPALE", 11, R.color.muted, true);
        commandTitle.setLetterSpacing(0.06f);
        commandHead.addView(commandTitle, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        this.tvCommandBadge = text("PRÊT", 10, R.color.green, true);
        this.tvCommandBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        this.tvCommandBadge.setBackground(rounded(tintBg(c(R.color.green), -0.72f), 12, alpha(c(R.color.green), 120), 1));
        commandHead.addView(this.tvCommandBadge);
        z.addView(commandHead);
        this.power = new GxViews.PowerButton(this);
        this.power.setPalette(c(R.color.card), c(R.color.green), c(R.color.pink), c(R.color.green), c(R.color.text));
        this.power.setContentDescription("Activer ou désactiver la tâche");
        this.power.setOnClickListener(new View.OnClickListener() { // from class: mg.turbobot.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                v.performHapticFeedback(0);
                MainActivity.this.onToggle();
            }
        });
        LinearLayout.LayoutParams powerLp = new LinearLayout.LayoutParams(dp(172), dp(172));
        powerLp.topMargin = dp(8);
        z.addView(this.power, powerLp);
        this.tvPowerLabel = text("DÉMARRER LE ROBOT", 16, R.color.green, true);
        this.tvPowerLabel.setLetterSpacing(0.035f);
        this.tvPowerLabel.setGravity(Gravity.CENTER);
        this.tvPowerLabel.setPadding(0, dp(2), 0, dp(3));
        z.addView(this.tvPowerLabel);
        this.tvPowerHint = text("", 12, R.color.muted, ANIMATE_LOGO);
        this.tvPowerHint.setGravity(Gravity.CENTER);
        this.tvPowerHint.setPadding(dp(8), dp(2), dp(8), 0);
        z.addView(this.tvPowerHint);
        return z;
    }

    private View buildStateCard() {
        LinearLayout linearLayoutCard = card();
        TextView overview = text("VUE D’ENSEMBLE", 14, R.color.text, true);
        overview.setLetterSpacing(0.055f);
        overview.setPadding(0, 0, 0, dp(8));
        linearLayoutCard.addView(overview);
        this.tvAccess = text("", 14, R.color.text, true);
        this.tvBrowser = text("", 12, R.color.muted, ANIMATE_LOGO);
        this.tvBrowser.setPadding(0, dp(4), 0, 0);
        linearLayoutCard.addView(this.tvAccess);
        linearLayoutCard.addView(this.tvBrowser);
        this.tvStatus = text("", 14, R.color.amber, true);
        int i = 17;
        this.tvStatus.setGravity(Gravity.CENTER);
        this.tvStatus.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(MATCH, WRAP);
        stp.topMargin = dp(12);
        linearLayoutCard.addView(this.tvStatus, stp);
        LinearLayout steps = new LinearLayout(this);
        steps.setOrientation(LinearLayout.HORIZONTAL);
        int i2 = 0;
        while (i2 < 5) {
            TextView t = text(TurboBotService.PHASES[i2], 9, R.color.muted, true);
            t.setGravity(i);
            t.setSingleLine(true);
            t.setPadding(0, dp(7), 0, dp(7));
            t.setBackground(rounded(cChip(), 10, c(R.color.border), 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
            lp.leftMargin = i2 == 0 ? 0 : dp(4);
            steps.addView(t, lp);
            this.stepChips[i2] = t;
            i2++;
            i = 17;
        }
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(MATCH, WRAP);
        slp.topMargin = dp(10);
        linearLayoutCard.addView(steps, slp);
        this.tvEvents = text("", 11, R.color.muted, ANIMATE_LOGO);
        this.tvEvents.setTypeface(this.GX);
        this.tvEvents.setPadding(dp(2), dp(8), 0, 0);
        linearLayoutCard.addView(this.tvEvents);
        LinearLayout tiles = new LinearLayout(this);
        tiles.setOrientation(LinearLayout.HORIZONTAL);
        TextView[] refs = new TextView[2];
        LinearLayout t1 = statTile(R.color.pink, "session", refs);
        this.tvDone = refs[0];
        this.capDone = refs[1];
        LinearLayout t2 = statTile(R.color.cyan, "aujourd'hui", refs);
        this.tvToday = refs[0];
        this.capToday = refs[1];
        LinearLayout t3 = statTile(R.color.violet, "durée", refs);
        this.tvTime = refs[0];
        this.capTime = refs[1];
        LinearLayout.LayoutParams tl1 = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        tl1.rightMargin = dp(8);
        LinearLayout.LayoutParams tl2 = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        tl2.rightMargin = dp(8);
        LinearLayout.LayoutParams tl3 = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        tiles.addView(t1, tl1);
        tiles.addView(t2, tl2);
        tiles.addView(t3, tl3);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(MATCH, WRAP);
        tlp.topMargin = dp(14);
        linearLayoutCard.addView(tiles, tlp);
        this.tvCounters = text("", 12, R.color.muted, ANIMATE_LOGO);
        this.tvCounters.setGravity(Gravity.CENTER);
        this.tvCounters.setPadding(0, dp(10), 0, 0);
        linearLayoutCard.addView(this.tvCounters);
        return linearLayoutCard;
    }

    private void attachDraggableSettingsButton(final View button) {
        final android.content.SharedPreferences pos = getSharedPreferences("turbopr_ui", MODE_PRIVATE);
        button.post(new Runnable() {
            @Override
            public void run() {
                if (pos.contains("fab_x") && pos.contains("fab_y")) {
                    float maxX = Math.max(0.0f, MainActivity.this.rootFrame.getWidth() - button.getWidth());
                    float maxY = Math.max(0.0f, MainActivity.this.rootFrame.getHeight() - button.getHeight());
                    button.setX(pos.getFloat("fab_x", 0.92f) * maxX);
                    button.setY(pos.getFloat("fab_y", 0.88f) * maxY);
                }
            }
        });
        button.setOnTouchListener(new View.OnTouchListener() {
            private float downX;
            private float downY;
            private float startX;
            private float startY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        this.downX = event.getRawX();
                        this.downY = event.getRawY();
                        this.startX = v.getX();
                        this.startY = v.getY();
                        this.moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - this.downX;
                        float dy = event.getRawY() - this.downY;
                        int slop = ViewConfiguration.get(MainActivity.this).getScaledTouchSlop();
                        if (!this.moved && (Math.abs(dx) > slop || Math.abs(dy) > slop)) {
                            this.moved = true;
                            v.performHapticFeedback(1);
                        }
                        if (this.moved) {
                            float maxX = Math.max(0.0f, MainActivity.this.rootFrame.getWidth() - v.getWidth());
                            float maxY = Math.max(0.0f, MainActivity.this.rootFrame.getHeight() - v.getHeight());
                            v.setX(Math.max(0.0f, Math.min(maxX, this.startX + dx)));
                            v.setY(Math.max(0.0f, Math.min(maxY, this.startY + dy)));
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (this.moved) {
                            float maxX = Math.max(1.0f, MainActivity.this.rootFrame.getWidth() - v.getWidth());
                            float maxY = Math.max(1.0f, MainActivity.this.rootFrame.getHeight() - v.getHeight());
                            pos.edit().putFloat("fab_x", v.getX() / maxX).putFloat("fab_y", v.getY() / maxY).apply();
                        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                            v.performClick();
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });
    }

    private View buildSettingsPanel() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        linearLayout.setClickable(true);
        final Map<String, View> sections = new LinkedHashMap<>();
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10), dp(11), dp(16), dp(11));
        bar.setBackground(rounded(cBar(), 20, c(R.color.border), 1));
        FrameLayout back = new FrameLayout(this);
        back.setBackground(ripple(rounded(cGhost(), 16, c(R.color.border), 1), 16));
        back.addView(new IconView(this, 1, c(R.color.cyan)), new FrameLayout.LayoutParams(dp(22), dp(22), 17));
        back.setContentDescription("Retour");
        back.setOnClickListener(new View.OnClickListener() { // from class: mg.turbobot.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.closeSettings();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout tc = new LinearLayout(this);
        tc.setOrientation(LinearLayout.VERTICAL);
        TextView t = text("Réglages", 20, R.color.text, true);
        t.setLetterSpacing(0.01f);
        tc.addView(t);
        tc.addView(text("Personnalisez votre robot", 11, R.color.muted, ANIMATE_LOGO));
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        tcLp.leftMargin = dp(12);
        bar.addView(tc, tcLp);
        this.tvSettingsSite = text(this.prefs.siteName(), 9, R.color.cyan, true);
        this.tvSettingsSite.setGravity(Gravity.CENTER);
        this.tvSettingsSite.setSingleLine(true);
        this.tvSettingsSite.setPadding(dp(10), dp(8), dp(10), dp(8));
        this.tvSettingsSite.setBackground(rounded(tintBg(c(R.color.cyan), -0.72f), 12, alpha(c(R.color.cyan), 110), 1));
        bar.addView(this.tvSettingsSite);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        barLp.setMargins(dp(16), dp(12), dp(16), dp(8));
        linearLayout.addView(bar, barLp);

        LinearLayout intro = new LinearLayout(this);
        intro.setOrientation(LinearLayout.VERTICAL);
        intro.setPadding(dp(18), dp(15), dp(18), dp(15));
        intro.setBackground(gradient(c(R.color.card), this.light ? tintBg(c(R.color.violet), -0.15f) : shade(c(R.color.violet), -0.72f), 18, c(R.color.border), 1));
        TextView introTitle = text("Configuration du robot", 16, R.color.text, true);
        TextView introHint = text("Choisissez une section pour personnaliser votre expérience.", 11, R.color.muted, ANIMATE_LOGO);
        introHint.setPadding(0, dp(3), 0, 0);
        intro.addView(introTitle);
        intro.addView(introHint);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        introLp.setMargins(dp(16), 0, dp(16), dp(10));
        linearLayout.addView(intro, introLp);

        HorizontalScrollView quickNav = new HorizontalScrollView(this);
        quickNav.setHorizontalScrollBarEnabled(ANIMATE_LOGO);
        quickNav.setClipToPadding(ANIMATE_LOGO);
        LinearLayout quickRow = new LinearLayout(this);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.setPadding(dp(16), dp(1), dp(16), dp(8));
        quickNav.addView(quickRow, new ViewGroup.LayoutParams(WRAP, WRAP));
        linearLayout.addView(quickNav);

        final ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(ANIMATE_LOGO);
        scrollView.setVerticalFadingEdgeEnabled(ANIMATE_LOGO);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(LinearLayout.VERTICAL);
        linearLayout2.setPadding(dp(16), dp(10), dp(16), dp(32));
        scrollView.addView(linearLayout2, new ViewGroup.LayoutParams(MATCH, WRAP));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(MATCH, 0, 1.0f));

        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(sectionTitle("Vitesse du robot", R.color.orange));
        LinearLayout speedSummary = new LinearLayout(this);
        speedSummary.setOrientation(LinearLayout.HORIZONTAL);
        speedSummary.setGravity(Gravity.CENTER_VERTICAL);
        this.tvSpeedValue = text("", 17, R.color.text, true);
        speedSummary.addView(this.tvSpeedValue, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        this.tvSpeedFactor = text("", 12, R.color.cyan, true);
        this.tvSpeedFactor.setPadding(dp(12), dp(7), dp(12), dp(7));
        this.tvSpeedFactor.setBackground(rounded(tintBg(c(R.color.cyan), -0.72f), 14, alpha(c(R.color.cyan), 120), 1));
        speedSummary.addView(this.tvSpeedFactor);
        linearLayoutCard.addView(speedSummary);
        TextView rangeHint = text("Faites glisser pour choisir un niveau", 11, R.color.muted, ANIMATE_LOGO);
        rangeHint.setPadding(0, dp(3), 0, dp(4));
        linearLayoutCard.addView(rangeHint);
        this.speedSeek = new SeekBar(this);
        this.speedSeek.setMax(4);
        this.speedSeek.setProgress(this.prefs.speed() - 1);
        if (Build.VERSION.SDK_INT >= 21) {
            this.speedSeek.setProgressTintList(ColorStateList.valueOf(c(R.color.cyan)));
            this.speedSeek.setThumbTintList(ColorStateList.valueOf(c(R.color.cyan)));
            this.speedSeek.setProgressBackgroundTintList(ColorStateList.valueOf(c(R.color.border)));
        }
        this.speedSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    MainActivity.this.prefs.setSpeed(progress + 1);
                    MainActivity.this.styleSpeed();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                seekBar.performHapticFeedback(1);
            }
        });
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        seekLp.leftMargin = -dp(8);
        seekLp.rightMargin = -dp(8);
        linearLayoutCard.addView(this.speedSeek, seekLp);
        LinearLayout scale = new LinearLayout(this);
        scale.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {"1", "2", "3", "4", "5"};
        for (String label : labels) {
            TextView tick = text(label, 10, R.color.muted, true);
            tick.setGravity(Gravity.CENTER);
            scale.addView(tick, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        }
        linearLayoutCard.addView(scale);
        this.tvSpeedDesc = text("", 12, R.color.muted, ANIMATE_LOGO);
        this.tvSpeedDesc.setPadding(0, dp(12), 0, dp(5));
        linearLayoutCard.addView(this.tvSpeedDesc);
        TextView speedNote = text("Le niveau accélère le délai variable entre deux tâches, sans passer sous votre minimum. Les vérifications et les pauses de protection sont conservées.", 11, R.color.muted, ANIMATE_LOGO);
        speedNote.setPadding(dp(11), dp(9), dp(11), dp(9));
        speedNote.setBackground(rounded(cTile(), 12, c(R.color.border), 1));
        linearLayoutCard.addView(speedNote);
        sections.put("Vitesse", linearLayoutCard);
        linearLayout2.addView(linearLayoutCard);
        LinearLayout linearLayoutCard2 = card();
        linearLayoutCard2.addView(sectionTitle("Panneau de mouvement", R.color.pink));
        LinearLayout hrow = new LinearLayout(this);
        hrow.setOrientation(LinearLayout.HORIZONTAL);
        hrow.setGravity(Gravity.CENTER_VERTICAL);
        TextView htx = text("Afficher le panneau flottant pendant la tâche : étape en cours (Commencer, Instagram, Vérification…), appuis, nouveaux essais, « pas entré ».", 12, R.color.muted, ANIMATE_LOGO);
        hrow.addView(htx, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        SwitchCompat sw = createSwitch();
        sw.setChecked(this.prefs.hud());
        int[][] states = {new int[]{android.R.attr.state_checked}, new int[0]};
        sw.setThumbTintList(new ColorStateList(states, new int[]{c(R.color.cyan), c(R.color.muted)}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{alpha(c(R.color.cyan), 119), alpha(c(R.color.muted), 85)}));
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setHud(on);
            }
        });
        LinearLayout.LayoutParams swl = new LinearLayout.LayoutParams(WRAP, WRAP);
        swl.leftMargin = dp(10);
        hrow.addView(sw, swl);
        linearLayoutCard2.addView(hrow);
        linearLayoutCard2.addView(text("Tout est dans le panneau : pause, ×N vitesse (Prudent à Ultra Pro, en direct) et ARRÊT. Glissez le panneau où vous voulez ; il s'écarte seul s'il gêne un appui du robot.", 11, R.color.muted, ANIMATE_LOGO));
        LinearLayout crow = new LinearLayout(this);
        crow.setOrientation(LinearLayout.HORIZONTAL);
        crow.setGravity(Gravity.CENTER_VERTICAL);
        crow.setPadding(0, dp(10), 0, 0);
        TextView ctx = text("Curseur souris visible : une flèche glisse vers chaque appui du robot et « clique ».", 12, R.color.muted, ANIMATE_LOGO);
        crow.addView(ctx, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        SwitchCompat csw = createSwitch();
        csw.setChecked(this.prefs.cursor());
        int[][] cst = {new int[]{android.R.attr.state_checked}, new int[0]};
        csw.setThumbTintList(new ColorStateList(cst, new int[]{c(R.color.cyan), c(R.color.muted)}));
        csw.setTrackTintList(new ColorStateList(cst, new int[]{alpha(c(R.color.cyan), 119), alpha(c(R.color.muted), 85)}));
        csw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.10
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setCursor(on);
            }
        });
        LinearLayout.LayoutParams cswl = new LinearLayout.LayoutParams(WRAP, WRAP);
        cswl.leftMargin = dp(10);
        crow.addView(csw, cswl);
        linearLayoutCard2.addView(crow);
        linearLayoutCard2.addView(outlineButton("Remettre le bloc flottant en haut", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.prefs.resetDock();
                MainActivity.this.toast("Position remise : prise en compte à la prochaine activation");
            }
        }));
        sections.put("Panneau", linearLayoutCard2);
        linearLayout2.addView(linearLayoutCard2);
        LinearLayout prot = card();
        prot.addView(sectionTitle("Protection du compte Instagram", R.color.violet));
        addField(prot, "max_day", "Limite de tâches par jour (0 = illimité)", String.valueOf(this.prefs.maxPerDay()), ANIMATE_LOGO);
        addField(prot, "min_gap", "Attente minimale entre deux tâches (s)", String.valueOf(this.prefs.minGapS()), ANIMATE_LOGO);
        addField(prot, "max_gap", "Attente maximale entre deux tâches (s)", String.valueOf(this.prefs.maxGapS()), ANIMATE_LOGO);
        addField(prot, "pause_every", "Pause longue toutes les N tâches (0 = jamais)", String.valueOf(this.prefs.pauseEvery()), ANIMATE_LOGO);
        addField(prot, "pause_min", "Durée de pause minimale (s)", String.valueOf(this.prefs.pauseMinS()), ANIMATE_LOGO);
        addField(prot, "pause_max", "Durée de pause maximale (s)", String.valueOf(this.prefs.pauseMaxS()), ANIMATE_LOGO);
        prot.addView(primaryButton("Enregistrer les réglages", R.color.cyan, R.color.blue, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (MainActivity.this.saveSettings()) {
                    MainActivity.this.toast("Réglages enregistrés");
                }
            }
        }));
        prot.addView(ghostButton("Valeurs par défaut", new View.OnClickListener() { // from class: mg.turbobot.MainActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.resetSettings();
            }
        }));
        sections.put("Protection", prot);
        linearLayout2.addView(prot);
        LinearLayout cm = card();
        cm.addView(sectionTitle("Commentaires Instagram", R.color.pink));
        TextView cml = text("Un commentaire par ligne : le robot en colle un au hasard sur les tâches « Commenter ». Vide = ces tâches sont ignorées. Positif ou neutre, sans lien.", 12, R.color.muted, ANIMATE_LOGO);
        cml.setPadding(0, 0, 0, dp(6));
        cm.addView(cml);
        final EditText cme = new EditText(this);
        cme.setText(this.prefs.comments());
        cme.setTextColor(c(R.color.text));
        cme.setHintTextColor(c(R.color.muted));
        cme.setHint("Super contenu !\nTrès beau 👌\nMerci pour le partage");
        cme.setInputType(147457);
        cme.setMinLines(4);
        cme.setGravity(Gravity.TOP | Gravity.START);
        StateListDrawable commentsBg = new StateListDrawable();
        commentsBg.addState(new int[]{android.R.attr.state_focused}, rounded(c(R.color.field), 12, c(R.color.pink), 2));
        commentsBg.addState(new int[0], rounded(c(R.color.field), 12, c(R.color.border), 1));
        cme.setBackground(commentsBg);
        cme.setPadding(dp(14), dp(11), dp(14), dp(11));
        cme.addTextChangedListener(new TextWatcher() { // from class: mg.turbobot.MainActivity.14
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence x, int a1, int b1, int c1) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence x, int a1, int b1, int c1) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable e) {
                MainActivity.this.prefs.setComments(e.toString());
            }
        });
        cm.addView(cme, new LinearLayout.LayoutParams(MATCH, WRAP));
        cm.addView(outlineButton("Charger 35 commentaires anglais (modèle)", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                cme.setText("Great post, really enjoyed this!\nLove the vibe of this one.\nNice shot, the colors are beautiful.\nThis is really well done, keep it up!\nAmazing content, thanks for sharing.\nSuch a cool idea, I like it a lot.\nVery inspiring, great work!\nThis made my day, well done.\nSolid post, looking forward to more.\nBeautiful composition, great job.\nThanks for sharing this, really nice.\nWow, this looks fantastic!\nReally like the style here.\nClean and simple, well done.\nThis is exactly what I needed to see today.\nGreat energy in this one.\nSuper quality, keep going!\nSuch a nice moment captured.\nImpressive work, congrats!\nNice content, I will follow for more.\nThe details here are great.\nReally creative, I like your approach.\nGood vibes all around.\nWell put together, thank you!\nThis is a great one, thanks.\nLooks awesome, nice job.\nHonestly one of the best I have seen today.\nLovely post, have a great day!\nVery cool, great job on this.\nFresh and original, I like it.\nGreat picture, love the light.\nThanks for the inspiration!\nThis is really good, well done.\nNice work, you should be proud.\nGreat message, thanks for posting.");
                MainActivity.this.toast("35 commentaires chargés : modifiez-les à votre goût");
            }
        }));
        cm.addView(ghostButton("Vider la liste (les tâches « Commenter » seront ignorées)", new View.OnClickListener() { // from class: mg.turbobot.MainActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                cme.setText("");
            }
        }));
        sections.put("Commentaires", cm);
        linearLayout2.addView(cm);
        LinearLayout nc = card();
        nc.addView(sectionTitle("Réseaux des tâches", R.color.blue));
        nc.addView(text("TurboAbonnes : « Abonnement », « J'aime » et « Regarder sur TikTok ». Les partages et commentaires TurboAbonnes ne sont pas pris en charge.", 11, R.color.muted, ANIMATE_LOGO));
        View rowIg = switchRow("Instagram", this.prefs.netIg(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.17
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                if (on || MainActivity.this.prefs.netTt() || MainActivity.this.prefs.netX() || MainActivity.this.prefs.netFb()) {
                    MainActivity.this.prefs.setNetIg(on);
                } else {
                    b2.setChecked(true);
                    MainActivity.this.toast("Au moins un réseau doit rester coché");
                }
            }
        });
        View rowTt = switchRow("TikTok", this.prefs.netTt(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.18
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                if (on || MainActivity.this.prefs.netIg() || MainActivity.this.prefs.netX() || MainActivity.this.prefs.netFb()) {
                    MainActivity.this.prefs.setNetTt(on);
                } else {
                    b2.setChecked(true);
                    MainActivity.this.toast("Au moins un réseau doit rester coché");
                }
            }
        });
        View rowX = switchRow("X (Twitter) : PR.SOCIAL, Abonnement + J'aime", this.prefs.netX(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.19
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                if (on || MainActivity.this.prefs.netIg() || MainActivity.this.prefs.netTt() || MainActivity.this.prefs.netFb()) {
                    MainActivity.this.prefs.setNetX(on);
                } else {
                    b2.setChecked(true);
                    MainActivity.this.toast("Au moins un réseau doit rester coché");
                }
            }
        });
        View rowFb = switchRow("Facebook : TurboAbonnes, S'abonner (avec capture)", this.prefs.netFb(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.20
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                if (on || MainActivity.this.prefs.netIg() || MainActivity.this.prefs.netTt() || MainActivity.this.prefs.netX()) {
                    MainActivity.this.prefs.setNetFb(on);
                } else {
                    b2.setChecked(true);
                    MainActivity.this.toast("Au moins un réseau doit rester coché");
                }
            }
        });
        nc.addView(rowIg);
        nc.addView(rowTt);
        nc.addView(rowX);
        nc.addView(switchRow("X : « Commenter » (copier, répondre, capture) : PR.SOCIAL", this.prefs.xComment(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.21
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setXComment(on);
            }
        }));
        nc.addView(rowFb);
        sections.put("Réseaux", nc);
        linearLayout2.addView(nc);
        LinearLayout tl = card();
        tl.addView(sectionTitle("Outils", R.color.cyan));
        tl.addView(switchRow("Mode clair (décoché : mode sombre). L'écran se recharge.", this.prefs.uiLight(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.22
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                if (on == MainActivity.this.prefs.uiLight()) {
                    return;
                }
                MainActivity.this.prefs.setUiLight(on);
                MainActivity.reopenSettings = true;
                MainActivity.this.recreate();
            }
        }));
        tl.addView(switchRow("Notifications : arrêt du robot, plus de tâche pendant 10 min, mode test.", this.prefs.notif(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.23
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setNotif(on);
                if (on && Build.VERSION.SDK_INT >= 33 && MainActivity.this.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    MainActivity.this.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 77);
                }
            }
        }));
        tl.addView(switchRow("Ne pas déranger pendant le robot (plus de bannières WhatsApp / appels dans les captures ; alarmes gardées). Android demande une autorisation une fois.", this.prefs.dnd(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.24
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setDnd(on);
                if (on) {
                    try {
                        NotificationManager nm = (NotificationManager) MainActivity.this.getSystemService(Context.NOTIFICATION_SERVICE);
                        if (nm != null && !nm.isNotificationPolicyAccessGranted()) {
                            MainActivity.this.toast("Autorisez TurboPR dans « Ne pas déranger »");
                            MainActivity.this.startActivity(new Intent("android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS"));
                        }
                    } catch (Throwable th) {
                        MainActivity.this.toast("Réglages indisponibles");
                    }
                }
            }
        }));
        tl.addView(switchRow("Mode test : le robot s'arrête juste avant d'envoyer (commentaire collé, capture jointe, « Vérifier »). Pour vérifier un flux sans rien valider.", this.prefs.testMode(), new CompoundButton.OnCheckedChangeListener() { // from class: mg.turbobot.MainActivity.25
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton b2, boolean on) {
                MainActivity.this.prefs.setTestMode(on);
            }
        }));
        tl.addView(text("Dump automatique : à chaque annulation ou arrêt, l'écran et le journal sont enregistrés. Utilisez « Partager le dernier dump ».", 11, R.color.muted, ANIMATE_LOGO));
        TextView stTitle = text("Statistiques (7 derniers jours, site choisi)", 12, R.color.text, true);
        stTitle.setPadding(0, dp(12), 0, dp(4));
        tl.addView(stTitle);
        this.statsTv = text(this.prefs.statsText(), 11, R.color.muted, ANIMATE_LOGO);
        tl.addView(this.statsTv);
        sections.put("Préférences", tl);
        linearLayout2.addView(tl);
        LinearLayout app = card();
        app.addView(sectionTitle("Application du site", R.color.cyan));
        this.tvBrowserSet = text("", 12, R.color.muted, ANIMATE_LOGO);
        app.addView(this.tvBrowserSet);
        this.btnPick = outlineButton("Choisir l'application (navigateur ou appli du site)", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.26
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.pickBrowser(null);
            }
        });
        app.addView(this.btnPick);
        this.btnWebOpen = outlineButton("Ouvrir TurboAbonnes (WebView) : connexion", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.27
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) TurboWebActivity.class));
                } catch (Throwable th) {
                    MainActivity.this.toast("Ouverture impossible");
                }
            }
        });
        app.addView(this.btnWebOpen);
        this.btnWebToggle = outlineButton("Mode WebView", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.28
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.prefs.setTurboWeb(!MainActivity.this.prefs.turboWeb());
                MainActivity.this.refresh();
            }
        });
        app.addView(this.btnWebToggle);
        sections.put("Application", app);
        linearLayout2.addView(app);
        LinearLayout actions = card();
        actions.addView(sectionTitle("Outils", R.color.blue));
        actions.addView(outlineButton("Activer l'accessibilité", R.color.blue, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.showAccessibilityDialog();
            }
        }));
        this.btnBattery = outlineButton(batteryLabel(), R.color.blue, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.openBatterySettings();
            }
        });
        actions.addView(this.btnBattery);
        actions.addView(outlineButton("Dump de l'écran (dans 6 s)", R.color.blue, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.31
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.onDump();
            }
        }));
        actions.addView(outlineButton("Partager le dernier dump", R.color.blue, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.32
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.shareDump();
            }
        }));
        actions.addView(outlineButton("Afficher / masquer le journal", R.color.violet, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.33
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.logCard.setVisibility(
                        MainActivity.this.logCard.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                MainActivity.this.refresh();
            }
        }));
        sections.put("Outils", actions);
        linearLayout2.addView(actions);
        this.logCard = card();
        this.logCard.addView(sectionTitle("Journal (récent en bas)", R.color.pink));
        this.tvLog = text("", 11, R.color.muted, ANIMATE_LOGO);
        this.tvLog.setTypeface(this.GX);
        this.tvLog.setTextIsSelectable(true);
        this.logCard.addView(this.tvLog);
        this.logCard.setVisibility(View.GONE);
        linearLayout2.addView(this.logCard);
        LinearLayout help = card();
        help.addView(sectionTitle("Mode d'emploi", R.color.amber));
        help.addView(text("1. Activez l'accessibilité (Outils).\n2. Choisissez le site : TURBO ou PR.SOCIAL.\n3. Ouvrez le site ; le robot retrouve automatiquement l'onglet « Tâches » si besoin.\n4. Touchez le gros bouton POWER.\n\nTURBO : tâche → Commencer → profil Instagram → Suivre → retour → Vérifier mon abonnement → Tâche suivante.\n\nPR.SOCIAL : « Abonnement sur Instagram » → Commencer → lien Instagram → Suivre → retour → Vérifier mon abonnement → Tâche suivante. Si la page a été actualisée (bandeau « Tâche en cours »), le robot touche d'abord « Continuer », puis « Vérifier ».\n\nLe robot ne touche jamais « Le lien ne marche pas » / « Le lien ne fonctionne pas ».", 12, R.color.muted, ANIMATE_LOGO));
        sections.put("Aide", help);
        linearLayout2.addView(help);
        TextView foot = text("TurboPR " + versionName() + " · Aucune donnée personnelle n'est envoyée.", 11, R.color.muted, ANIMATE_LOGO);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(10), 0, 0);
        linearLayout2.addView(foot);
        final List<TextView> navChips = new ArrayList<>();
        for (final Map.Entry<String, View> section : sections.entrySet()) {
            final TextView chip = text(section.getKey(), 11, R.color.muted, true);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(dp(13), dp(9), dp(13), dp(9));
            chip.setBackground(ripple(rounded(cTile(), 14, c(R.color.border), 1), 14));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    for (TextView item : navChips) {
                        styleSettingsChip(item, item == chip);
                    }
                    for (View item : sections.values()) {
                        item.setVisibility(item == section.getValue() ? View.VISIBLE : View.GONE);
                    }
                    scrollView.smoothScrollTo(0, 0);
                }
            });
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(WRAP, WRAP);
            chipLp.rightMargin = dp(7);
            quickRow.addView(chip, chipLp);
            navChips.add(chip);
        }
        if (!navChips.isEmpty()) {
            styleSettingsChip(navChips.get(0), true);
            boolean first = true;
            for (View item : sections.values()) {
                item.setVisibility(first ? View.VISIBLE : View.GONE);
                first = false;
            }
        }
        styleSpeed();
        return linearLayout;
    }

    private void styleSettingsChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setTextColor(c(R.color.ink));
            chip.setBackground(ripple(gradient(c(R.color.cyan), shade(c(R.color.cyan), -0.10f), 14, alpha(c(R.color.cyan), 150), 1), 14));
        } else {
            chip.setTextColor(c(R.color.muted));
            chip.setBackground(ripple(rounded(cTile(), 14, c(R.color.border), 1), 14));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void styleSpeed() {
        int cur = this.prefs.speed();
        if (this.speedSeek != null && this.speedSeek.getProgress() != cur - 1) {
            this.speedSeek.setProgress(cur - 1);
        }
        float f = Prefs.speedFactor(cur);
        if (this.tvSpeedValue != null) {
            this.tvSpeedValue.setText("Niveau " + cur + " · " + Prefs.speedName(cur));
        }
        if (this.tvSpeedFactor != null) {
            this.tvSpeedFactor.setText("×" + fmt(f));
        }
        String d;
        switch (cur) {
            case 1:
                d = "Plus lent : lectures espacées, idéal si le téléphone ou le réseau est lent.";
                break;
            case 2:
                d = "Cadence d'origine (réglage éprouvé).";
                break;
            case 3:
                d = "Lectures et appuis plus rapprochés.";
                break;
            case 4:
                d = "Très rapide : le site et Instagram doivent répondre vite.";
                break;
            default:
                d = "Ultra Pro est le niveau maximal actuel (×3,5). Les délais de sécurité restent actifs.";
                break;
        }
        if (this.tvSpeedDesc != null) {
            this.tvSpeedDesc.setText(getString(R.string.speed_description, Prefs.speedName(cur), fmt(f), d));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openSettings() {
        if (this.settingsOpen) {
            return;
        }
        this.settingsOpen = true;
        if (this.fabView != null) {
            this.fabView.setVisibility(View.GONE);
        }
        refresh();
        this.settingsPanel.setVisibility(View.VISIBLE);
        this.settingsPanel.setTranslationX(this.rootFrame.getWidth() > 0 ? this.rootFrame.getWidth() : dp(400));
        this.settingsPanel.animate().translationX(0.0f).setDuration(220L).setInterpolator(new AccelerateDecelerateInterpolator()).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeSettings() {
        if (this.settingsOpen) {
            this.settingsOpen = ANIMATE_LOGO;
            if (this.fabView != null) {
                this.fabView.setVisibility(View.VISIBLE);
            }
            saveSettingsQuiet();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(this.rootFrame.getWindowToken(), 0);
            }
            this.settingsPanel.animate().translationX(this.rootFrame.getWidth()).setDuration(200L).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(new Runnable() { // from class: mg.turbobot.MainActivity.34
                @Override // java.lang.Runnable
                public void run() {
                    if (MainActivity.this.settingsOpen) {
                        return;
                    }
                    MainActivity.this.settingsPanel.setVisibility(View.GONE);
                }
            }).start();
        }
    }

    private String versionName() {
        try {
            String v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            return v != null ? "v" + v : "";
        } catch (Throwable th) {
            return "";
        }
    }

    private TextView text(String s, int sp, int colorRes, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(c(colorRes));
        t.setTypeface(bold ? GX_BOLD : GX);
        t.setLetterSpacing(bold ? 0.02f : 0.01f);
        return t;
    }

    private GradientDrawable rounded(int fill, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            g.setStroke(dp(strokeDp), strokeColor);
        }
        return g;
    }

    private GradientDrawable gradient(int from, int to, int radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{from, to});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private GradientDrawable gradient(int from, int to, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable g = gradient(from, to, radiusDp);
        if (strokeDp > 0) {
            g.setStroke(dp(strokeDp), strokeColor);
        }
        return g;
    }

    private Drawable cut(int fill, int strokeColor, int strokeDp, int cutDp) {
        return new GxViews.CutDrawable(fill, fill, strokeColor, dp(strokeDp), dp(cutDp));
    }

    private Drawable cutGradient(int from, int to, int cutDp) {
        return new GxViews.CutDrawable(from, to, 0, 0.0f, dp(cutDp));
    }

    private Drawable ripple(Drawable content, int radiusDp) {
        Drawable mask = new GxViews.CutDrawable(MATCH, MATCH, 0, 0.0f, dp(Math.min(radiusDp, 10)));
        return new RippleDrawable(ColorStateList.valueOf(872415231), content, mask);
    }

    private void glow(View v, int color) {
        v.setElevation(dp(6));
        if (Build.VERSION.SDK_INT >= 28) {
            v.setOutlineSpotShadowColor(color);
            v.setOutlineAmbientShadowColor(color);
        }
    }

    private int alpha(int color, int a) {
        return (16777215 & color) | (a << 24);
    }

    private View sectionTitle(String s, int accentRes) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 0, 0, dp(8));
        View bar = new View(this);
        bar.setBackground(rounded(c(accentRes), 2, 0, 0));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(4), dp(18));
        blp.rightMargin = dp(10);
        row.addView(bar, blp);
        TextView st = text(s, 15, R.color.text, true);
        st.setAllCaps(true);
        st.setLetterSpacing(0.06f);
        row.addView(st);
        return row;
    }

    private View switchRow(String label, boolean on, CompoundButton.OnCheckedChangeListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(4));
        row.addView(text(label, 12, R.color.muted, ANIMATE_LOGO), new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        SwitchCompat sw = createSwitch();
        sw.setChecked(on);
        int[][] st = {new int[]{android.R.attr.state_checked}, new int[0]};
        sw.setThumbTintList(new ColorStateList(st, new int[]{c(R.color.cyan), c(R.color.muted)}));
        sw.setTrackTintList(new ColorStateList(st, new int[]{alpha(c(R.color.cyan), 119), alpha(c(R.color.muted), 85)}));
        sw.setOnCheckedChangeListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        lp.leftMargin = dp(10);
        row.addView(sw, lp);
        return row;
    }

    private SwitchCompat createSwitch() {
        SwitchCompat toggle = new SwitchCompat(this);
        toggle.setShowText(false);
        toggle.setTextOn("");
        toggle.setTextOff("");
        return toggle;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(cCard(), 18, c(R.color.border), 1));
        card.setElevation(dp(2));
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);
        return card;
    }

    private LinearLayout statTile(int accentRes, String caption, TextView[] refs) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rounded(cTile(), 14, c(R.color.border), 1));
        t.setPadding(dp(6), dp(14), dp(6), dp(12));
        TextView v = text("0", 22, accentRes, true);
        v.setGravity(Gravity.CENTER);
        glowText(v, dp(6), c(accentRes));
        TextView cap = text(caption, 11, R.color.muted, ANIMATE_LOGO);
        cap.setGravity(Gravity.CENTER);
        t.addView(v, new LinearLayout.LayoutParams(MATCH, WRAP));
        t.addView(cap, new LinearLayout.LayoutParams(MATCH, WRAP));
        refs[0] = v;
        refs[1] = cap;
        return t;
    }

    private Button baseButton(String label, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTypeface(GX_BOLD);
        b.setLetterSpacing(0.01f);
        b.setTextSize(14.0f);
        b.setStateListAnimator(null);
        b.setMinHeight(dp(52));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(4);
        b.setLayoutParams(lp);
        return b;
    }

    private Button primaryButton(String label, int fromRes, int toRes, View.OnClickListener l) {
        Button b = baseButton(label, l);
        b.setTextColor(c(R.color.ink));
        b.setBackground(ripple(gradient(c(fromRes), c(toRes), 14, alpha(c(R.color.text), 48), 1), 14));
        return b;
    }

    private Button outlineButton(String label, int accentRes, View.OnClickListener l) {
        Button b = baseButton(label, l);
        int a = c(accentRes);
        b.setTextColor(shade(a, this.light ? -0.35f : 0.25f));
        b.setBackground(ripple(rounded(tintBg(a, -0.72f), 14, alpha(a, 120), 1), 14));
        return b;
    }

    private Button withIcon(Button b, int res, int color) {
        try {
            Drawable d = ResourcesCompat.getDrawable(getResources(), res, getTheme()).mutate();
            d.setTint(color);
            d.setBounds(0, 0, dp(22), dp(22));
            b.setCompoundDrawables(d, null, null, null);
            b.setCompoundDrawablePadding(dp(10));
            b.setPadding(dp(18), b.getPaddingTop(), dp(18), b.getPaddingBottom());
        } catch (Throwable th) {
        }
        return b;
    }

    private Button ghostButton(String label, View.OnClickListener l) {
        Button b = baseButton(label, l);
        b.setTextColor(cGhostText());
        b.setBackground(ripple(rounded(cGhost(), 14, c(R.color.border), 1), 14));
        return b;
    }

    private void addField(LinearLayout parent, String key, String label, String value, boolean decimal) {
        int i;
        TextView l = text(label, 12, R.color.text, true);
        l.setPadding(dp(2), dp(12), 0, dp(5));
        parent.addView(l);
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(c(R.color.text));
        e.setHintTextColor(c(R.color.muted));
        e.setSingleLine(true);
        if (decimal) {
            i = 8194;
        } else {
            i = 2;
        }
        e.setInputType(i);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, rounded(c(R.color.field), 12, c(R.color.cyan), 2));
        bg.addState(new int[0], rounded(c(R.color.field), 12, c(R.color.border), 1));
        e.setBackground(bg);
        e.setPadding(dp(15), dp(13), dp(15), dp(13));
        e.setMinHeight(dp(50));
        parent.addView(e, new LinearLayout.LayoutParams(MATCH, WRAP));
        this.fields.put(key, e);
    }

    private static String fmt(double v) {
        if (Math.abs(v - Math.rint(v)) < 1.0E-4d) {
            return String.valueOf((long) Math.rint(v));
        }
        String t = String.format(Locale.US, "%.2f", Double.valueOf(v));
        while (t.endsWith("0")) {
            t = t.substring(0, t.length() + MATCH);
        }
        return t;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private static final class IconView extends View {
        static final int BACK = 1;
        static final int GEAR = 0;
        private final int color;
        private final int kind;
        private final Paint p;

        IconView(Context c, int kind, int color) {
            super(c);
            this.p = new Paint(BACK);
            this.kind = kind;
            this.color = color;
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeCap(Paint.Cap.ROUND);
            this.p.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override // android.view.View
        protected void onDraw(Canvas cv) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2.0f;
            float cy = h / 2.0f;
            float r = Math.min(w, h) / 2.0f;
            this.p.setColor(this.color);
            if (this.kind == 0) {
                this.p.setStrokeWidth(0.17f * r);
                cv.drawCircle(cx, cy, 0.5f * r, this.p);
                cv.drawCircle(cx, cy, 0.18f * r, this.p);
                this.p.setStrokeWidth(0.22f * r);
                for (int i = 0; i < 8; i += BACK) {
                    double a = (((double) i) * 3.141592653589793d) / 4.0d;
                    float cs = (float) Math.cos(a);
                    float sn = (float) Math.sin(a);
                    cv.drawLine(cx + (cs * r * 0.66f), cy + (sn * r * 0.66f), cx + (cs * r * 0.9f), cy + (sn * r * 0.9f), this.p);
                }
                return;
            }
            this.p.setStrokeWidth(0.18f * r);
            cv.drawLine(cx + (r * 0.72f), cy, cx - (r * 0.72f), cy, this.p);
            cv.drawLine(cx - (r * 0.72f), cy, cx - (r * 0.12f), cy - (r * 0.62f), this.p);
            cv.drawLine(cx - (0.72f * r), cy, cx - (0.12f * r), cy + (0.62f * r), this.p);
        }
    }

    private boolean isServiceEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(), "enabled_accessibility_services");
        if (enabled == null || enabled.isEmpty()) {
            return ANIMATE_LOGO;
        }
        ComponentName mine = new ComponentName(this, (Class<?>) TurboBotService.class);
        for (String s : enabled.split(":")) {
            ComponentName cn = ComponentName.unflattenFromString(s);
            if (cn != null && cn.equals(mine)) {
                return true;
            }
        }
        return ANIMATE_LOGO;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAccessibilityDialog() {
        new AlertDialog.Builder(this).setTitle("Activer l'accessibilité").setMessage("1. Ouvrez les réglages d'accessibilité.\n2. Choisissez « TurboPR » dans les applications installées.\n3. Activez-le et acceptez.\n\nAndroid 13 et plus : si l'option est grisée, ouvrez « Infos de l'app », puis ⋮ en haut à droite → « Autoriser les paramètres restreints », et recommencez.").setPositiveButton("Réglages d'accessibilité", new DialogInterface.OnClickListener() { // from class: mg.turbobot.MainActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$showAccessibilityDialog$0(dialogInterface, i);
            }
        }).setNeutralButton("Infos de l'app", new DialogInterface.OnClickListener() { // from class: mg.turbobot.MainActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$showAccessibilityDialog$1(dialogInterface, i);
            }
        }).setNegativeButton("Fermer", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showAccessibilityDialog$0(DialogInterface d, int w) {
        try {
            startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        } catch (Throwable th) {
            toast("Ouvrez Réglages → Accessibilité");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showAccessibilityDialog$1(DialogInterface d, int w) {
        openAppInfo();
    }

    private void openAppInfo() {
        try {
            Intent i = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Throwable th) {
            toast("Impossible d'ouvrir les infos de l'app");
        }
    }

    private String batteryLabel() {
        boolean ok = ANIMATE_LOGO;
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            ok = (pm == null || !pm.isIgnoringBatteryOptimizations(getPackageName())) ? ANIMATE_LOGO : true;
        } catch (Throwable th) {
        }
        return ok ? "Batterie : arrière-plan autorisé ✓" : "Autoriser l'arrière-plan (batterie) : à faire";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openBatterySettings() {
        try {
            startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
        } catch (Throwable th) {
            openAppInfo();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareDump() {
        File f = TurboBotService.dumpFile(this);
        if (!f.exists() || f.length() == 0) {
            toast("Aucun dump pour l'instant");
            return;
        }
        try {
            InputStream in = new FileInputStream(f);
            try {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                while (true) {
                    int n = in.read(buf);
                    if (n <= 0) {
                        String text = new String(bo.toByteArray(), StandardCharsets.UTF_8);
                        Intent send = new Intent("android.intent.action.SEND");
                        send.setType("text/plain");
                        send.putExtra("android.intent.extra.SUBJECT", "TurboPR dump");
                        send.putExtra("android.intent.extra.TEXT", text);
                        startActivity(Intent.createChooser(send, "Partager le dump"));
                        in.close();
                        return;
                    }
                    bo.write(buf, 0, n);
                    toast("Lecture du dump impossible");
                }
            } catch (Throwable th) {
                try {
                    in.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            toast("Lecture du dump impossible");
        }
    }

    private double num(String key) {
        EditText e = this.fields.get(key);
        if (e == null) {
            return Double.NaN;
        }
        String s = e.getText().toString().trim().replace(',', '.');
        if (s.isEmpty()) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e2) {
            return Double.NaN;
        }
    }

    private boolean bad(String name, double v, double lo, double hi) {
        if (Double.isNaN(v) || v < lo || v > hi) {
            toast(name + " : valeur entre " + fmt(lo) + " et " + fmt(hi));
            return true;
        }
        return ANIMATE_LOGO;
    }

    private static final class AppItem {
        final String label;
        final String pkg;

        AppItem(String label, String pkg) {
            this.label = label;
            this.pkg = pkg;
        }
    }

    private List<AppItem> launcherApps() {
        String pkg;
        PackageManager pm = getPackageManager();
        Intent i = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
        List<ResolveInfo> list = pm.queryIntentActivities(i, 0);
        Map<String, AppItem> byPkg = new LinkedHashMap<>();
        for (ResolveInfo ri : list) {
            if (ri.activityInfo != null && (pkg = ri.activityInfo.packageName) != null && !pkg.equals(getPackageName()) && !byPkg.containsKey(pkg)) {
                CharSequence lab = ri.loadLabel(pm);
                byPkg.put(pkg, new AppItem(lab == null ? pkg : lab.toString(), pkg));
            }
        }
        List<AppItem> out = new ArrayList<>(byPkg.values());
        Collections.sort(out, new Comparator<AppItem>() { // from class: mg.turbobot.MainActivity.35
            @Override // java.util.Comparator
            public int compare(AppItem a, AppItem b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        return out;
    }

    private String appLabel(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            return String.valueOf(pm.getApplicationLabel(ai));
        } catch (Throwable th) {
            return pkg + " (introuvable)";
        }
    }

    private boolean canLaunch(String pkg) {
        if (pkg != null) {
            try {
                if (pkg.isEmpty() || getPackageManager().getLaunchIntentForPackage(pkg) == null) {
                    return ANIMATE_LOGO;
                }
                return true;
            } catch (Throwable th) {
                return ANIMATE_LOGO;
            }
        }
        return ANIMATE_LOGO;
    }

    private String findSiteApp() {
        String key = this.prefs.isPr() ? "prsocial" : "turboabonnes";
        for (AppItem a : launcherApps()) {
            if (a.label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "").contains(key)) {
                return a.pkg;
            }
        }
        return null;
    }

    private boolean ensureBrowser() {
        if (!this.prefs.isPr() && this.prefs.turboWeb()) {
            return true;
        }
        String cur = this.prefs.browserPkg();
        String site = findSiteApp();
        if (!this.prefs.browserManual()) {
            if (this.prefs.isPr() && site != null && !site.equals(cur)) {
                this.prefs.setBrowserPkg(site);
                return true;
            }
            if (!this.prefs.isPr() && cur.startsWith("org.chromium.webapk")) {
                this.prefs.setBrowserPkg("");
                cur = "";
            }
        }
        if (canLaunch(cur)) {
            return true;
        }
        if (site != null) {
            this.prefs.setBrowserPkg(site);
            return true;
        }
        for (String k : KNOWN_BROWSERS) {
            if (canLaunch(k)) {
                this.prefs.setBrowserPkg(k);
                return true;
            }
        }
        try {
            Intent v = new Intent("android.intent.action.VIEW", Uri.parse(this.prefs.isPr() ? "https://pr.social/" : "https://app.turboabonnes.com/tasks"));
            ResolveInfo ri = getPackageManager().resolveActivity(v, 65536);
            if (ri != null && ri.activityInfo != null && canLaunch(ri.activityInfo.packageName) && !"android".equals(ri.activityInfo.packageName)) {
                this.prefs.setBrowserPkg(ri.activityInfo.packageName);
                return true;
            }
        } catch (Throwable th) {
        }
        return ANIMATE_LOGO;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureBrowserQuiet() {
        if (this.prefs.browserPkg().isEmpty()) {
            try {
                ensureBrowser();
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickBrowser(final Runnable then) {
        final List<AppItem> apps = launcherApps();
        if (apps.isEmpty()) {
            toast("Aucune application trouvée");
            return;
        }
        CharSequence[] labels = new CharSequence[apps.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = apps.get(i).label + "\n" + apps.get(i).pkg;
        }
        new AlertDialog.Builder(this).setTitle("Application où " + this.prefs.siteName() + " est ouvert").setItems(labels, new DialogInterface.OnClickListener() { // from class: mg.turbobot.MainActivity$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                MainActivity.this.lambda$pickBrowser$2(apps, then, dialogInterface, i2);
            }
        }).setNegativeButton("Annuler", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$pickBrowser$2(List apps, Runnable then, DialogInterface d, int which) {
        this.prefs.setBrowserPkg(((AppItem) apps.get(which)).pkg);
        this.prefs.setBrowserManual(true);
        refresh();
        if (then != null) {
            then.run();
        }
    }

    private void withBrowser(Runnable after) {
        if (!ensureBrowser()) {
            toast("Application non détectée : choisissez-la dans la liste");
            pickBrowser(after);
        } else {
            after.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean openBrowser() {
        if (!this.prefs.isPr() && this.prefs.turboWeb()) {
            try {
                startActivity(new Intent(this, (Class<?>) TurboWebActivity.class));
                return true;
            } catch (Throwable th) {
                return ANIMATE_LOGO;
            }
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(this.prefs.browserPkg());
        if (launch == null) {
            return ANIMATE_LOGO;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(launch);
            return true;
        } catch (Throwable th2) {
            return ANIMATE_LOGO;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v0, types: [java.lang.Throwable] */
    public void refresh() {
        String strAppLabel;
        int i;
        int i2;
        boolean z;
        String string;
        ensureBrowserQuiet();
        if (this.tvSettingsSite != null) {
            this.tvSettingsSite.setText(this.prefs.siteName());
        }
        try {
            if (this.btnBattery != null) {
                this.btnBattery.setText(batteryLabel());
            }
        } catch (Throwable th) {
        }
        boolean zIsServiceEnabled = isServiceEnabled();
        boolean zIsConnected = TurboBotService.isConnected();
        boolean zIsRunning = TurboBotService.isRunning();
        boolean zIsPr = this.prefs.isPr();
        styleModes();
        if (!zIsServiceEnabled) {
            this.tvAccess.setText(R.string.accessibility_disabled);
            this.tvAccess.setTextColor(c(R.color.red));
        } else if (!zIsConnected) {
            this.tvAccess.setText(R.string.accessibility_starting);
            this.tvAccess.setTextColor(c(R.color.amber));
        } else {
            this.tvAccess.setText(R.string.accessibility_active);
            this.tvAccess.setTextColor(c(R.color.green));
        }
        String strBrowserPkg = this.prefs.browserPkg();
        boolean z2 = (zIsPr || !this.prefs.turboWeb()) ? ANIMATE_LOGO : true;
        String str = "pas encore choisie";
        if (z2) {
            strAppLabel = "WebView TurboPR";
        } else if (!strBrowserPkg.isEmpty()) {
            strAppLabel = appLabel(strBrowserPkg);
        } else {
            strAppLabel = "pas encore choisie";
        }
        this.tvBrowser.setText(z2 ? this.prefs.siteName() + " · vitesse : " + Prefs.speedName(this.prefs.speed()) : this.prefs.siteName() + " · application : " + strAppLabel + " · vitesse : " + Prefs.speedName(this.prefs.speed()));
        if (this.btnWebOpen != null) {
            this.btnWebOpen.setVisibility(z2 ? View.VISIBLE : View.GONE);
        }
        if (this.btnPick != null) {
            this.btnPick.setVisibility(z2 ? View.GONE : View.VISIBLE);
        }
        if (this.btnWebToggle != null) {
            this.btnWebToggle.setVisibility(zIsPr ? View.GONE : View.VISIBLE);
            this.btnWebToggle.setText(getString(R.string.webview_mode,
                    getString(this.prefs.turboWeb() ? R.string.enabled : R.string.disabled)));
        }
        if (this.tvBrowserSet != null) {
            this.tvBrowserSet.setVisibility(z2 ? View.GONE : View.VISIBLE);
            TextView textView = this.tvBrowserSet;
            if (z2) {
                string = "";
            } else {
                StringBuilder sbAppend = new StringBuilder().append(this.prefs.siteName()).append(" s'ouvre dans : ");
                if (!strBrowserPkg.isEmpty()) {
                    str = appLabel(strBrowserPkg) + "\n" + strBrowserPkg;
                }
                string = sbAppend.append(str).append(zIsPr ? "\nAstuce : si PR.SOCIAL est installé comme appli (PWA), choisissez-la ici." : "").toString();
            }
            textView.setText(string);
        }
        this.tvStatus.setText((zIsRunning || zIsServiceEnabled) ? TurboBotService.status : "Inactif");
        int iC = c(zIsRunning ? R.color.green : R.color.amber);
        if (iC != this.pillColor) {
            this.pillColor = iC;
            this.tvStatus.setTextColor(tintFg(iC));
            this.tvStatus.setBackground(rounded(tintBg(iC, -0.72f), 12, alpha(iC, 120), 1));
        }
        int i3 = zIsRunning ? TurboBotService.phase : MATCH;
        int iC2 = c(zIsPr ? R.color.orange : R.color.cyan);
        int i4 = 0;
        while (i4 < 5) {
            TextView textView2 = this.stepChips[i4];
            if (i4 == i3) {
                i = 1;
            } else {
                i = (i3 < 0 || i4 >= i3) ? 0 : 2;
            }
            int i5 = i;
            if (textView2.getTag() != null) {
                i2 = i5;
                z = zIsServiceEnabled;
                if (((Integer) textView2.getTag()).intValue() != i2 + ((zIsPr ? 1 : 0) * 10)) {
                }
                i4++;
                zIsConnected = zIsConnected;
                zIsServiceEnabled = z;
            } else {
                i2 = i5;
                z = zIsServiceEnabled;
            }
            textView2.setTag(Integer.valueOf(((zIsPr ? 1 : 0) * 10) + i2));
            if (i2 == 1) {
                textView2.setBackground(rounded(iC2, 9, alpha(iC2, 80), 1));
                textView2.setTextColor(c(R.color.ink));
            } else if (i2 == 2) {
                textView2.setBackground(rounded(tintBg(c(R.color.green), -0.55f), 9, alpha(c(R.color.green), 100), 1));
                textView2.setTextColor(tintFg(c(R.color.green)));
            } else {
                textView2.setBackground(rounded(cChip(), 9, c(R.color.border), 1));
                textView2.setTextColor(c(R.color.muted));
            }
            i4++;
            zIsConnected = zIsConnected;
            zIsServiceEnabled = z;
        }
        if (!zIsRunning) {
            this.tvEvents.setText("");
            this.tvEvents.setVisibility(View.GONE);
        } else {
            String[] strArrRecentEvents = TurboBotService.recentEvents();
            StringBuilder sb = new StringBuilder();
            int i6 = 0;
            while (i6 < strArrRecentEvents.length && i6 < 3) {
                if (i6 > 0) {
                    sb.append('\n');
                }
                sb.append(i6 == 0 ? "› " : "  ").append(strArrRecentEvents[i6]);
                i6++;
            }
            this.tvEvents.setText(sb.toString());
            this.tvEvents.setVisibility(View.VISIBLE);
        }
        int iMaxPerDay = this.prefs.maxPerDay();
        this.tvToday.setText(iMaxPerDay > 0
                ? getString(R.string.today_count_limited, this.prefs.doneToday(), iMaxPerDay)
                : getString(R.string.today_count, this.prefs.doneToday()));
        this.capToday.setText(R.string.today);
        if (zIsRunning) {
            long jElapsedRealtime = (SystemClock.elapsedRealtime() - TurboBotService.sessionStartMs) / 1000;
            this.tvDone.setText(String.valueOf(TurboBotService.sessionDone));
            this.tvTime.setText(String.format(Locale.US, "%02d:%02d", Long.valueOf(jElapsedRealtime / 60), Long.valueOf(jElapsedRealtime % 60)));
        } else {
            this.tvDone.setText("0");
            this.tvTime.setText("--:--");
        }
        this.capDone.setText(R.string.session_tasks);
        this.capTime.setText(R.string.duration);
        this.tvCounters.setText(getResources().getQuantityString(
                R.plurals.total_tasks, this.prefs.total() == 1L ? 1 : 0, this.prefs.total()));
        if (this.statsTv != null) {
            this.statsTv.setText(this.prefs.statsText());
        }
        int i7 = (zIsPr ? 2 : 0) + (zIsRunning ? 1 : 0);
        if (i7 != this.toggleState) {
            this.toggleState = i7;
            stylePower(zIsRunning);
        }
        if (this.logCard != null && this.logCard.getVisibility() == View.VISIBLE) {
            this.tvLog.setText(TurboBotService.logText());
        }
        if (LicenseManager.ENFORCEMENT_ENABLED) {
            updateLicenseCard();
        }
    }

    private void stylePower(boolean running) {
        String str;
        this.power.setOn(running);
        this.tvPowerLabel.setText(running ? "ARRÊTER LE ROBOT" : "DÉMARRER LE ROBOT");
        this.tvCommandBadge.setText(running ? "EN COURS" : "PRÊT À LANCER");
        int badge = c(running ? R.color.pink : R.color.green);
        this.tvCommandBadge.setTextColor(badge);
        this.tvCommandBadge.setBackground(rounded(tintBg(badge, -0.72f), 12, alpha(badge, 120), 1));
        this.tvPowerLabel.setTextColor(c(running ? R.color.pink : R.color.green));
        glowText(this.tvPowerLabel, dp(10), c(running ? R.color.red : R.color.green));
        TextView textView = this.tvPowerHint;
        if (running) {
            str = "Le robot travaille sur " + this.prefs.siteName() + ". Touchez pour arrêter.";
        } else {
            str = "Touchez le bouton : le robot ouvre " + this.prefs.siteName() + " et cherche automatiquement une tâche prise en charge.";
        }
        textView.setText(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onToggle() {
        if (TurboBotService.isRunning()) {
            TurboBotService.stopBot("arrêt manuel");
            refresh();
            return;
        }
        if (LicenseManager.ENFORCEMENT_ENABLED && !this.license.isActive()) {
            showLicensePanel();
            toast("Activez une licence valide avant de démarrer le robot.");
            return;
        }
        if (!isServiceEnabled()) {
            showAccessibilityDialog();
            return;
        }
        if (!TurboBotService.isConnected()) {
            toast("Le service démarre, réessayez dans un instant");
        } else if (!saveSettings()) {
            openSettings();
        } else {
            withBrowser(new Runnable() { // from class: mg.turbobot.MainActivity.36
                @Override // java.lang.Runnable
                public void run() {
                    if (!TurboBotService.startBot()) {
                        MainActivity.this.toast("Impossible de démarrer la tâche");
                        return;
                    }
                    if (!MainActivity.this.openBrowser()) {
                        TurboBotService.stopBot("ouverture de l'application impossible");
                        MainActivity.this.toast("Ouverture impossible : choisissez l'application à nouveau");
                    }
                    MainActivity.this.refresh();
                }
            });
        }
    }

    private void showLicensePanel() {
        if (this.licensePanel == null) {
            return;
        }
        updateLicenseCard();
        if (this.fabView != null) {
            this.fabView.setVisibility(View.GONE);
        }
        this.licensePanel.setVisibility(View.VISIBLE);
        this.licensePanel.bringToFront();
    }

    private void closeLicensePanel() {
        if (this.etToken != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(this.etToken.getWindowToken(), 0);
            }
            this.etToken.clearFocus();
        }
        if (this.licensePanel != null) {
            this.licensePanel.setVisibility(View.GONE);
        }
        if (!this.settingsOpen && this.fabView != null) {
            this.fabView.setVisibility(View.VISIBLE);
        }
    }

    private View buildLicensePanel() {
        FrameLayout panel = new FrameLayout(this);
        panel.setBackgroundColor(c(R.color.bg));
        addAppBackground(panel);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(10));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        TextView eyebrow = text("TURBOPR", 9, R.color.cyan, true);
        eyebrow.setLetterSpacing(0.12f);
        TextView title = text("Licence et activation", 19, R.color.text, true);
        heading.addView(eyebrow);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        titleLp.topMargin = dp(2);
        heading.addView(title, titleLp);
        header.addView(heading, new LinearLayout.LayoutParams(0, WRAP, 1.0f));
        Button close = outlineButton("Fermer", R.color.cyan, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeLicensePanel();
            }
        });
        close.setContentDescription("Fermer l'activation et revenir à l'accueil");
        close.setMinHeight(dp(42));
        close.setPadding(dp(13), dp(8), dp(13), dp(8));
        header.addView(close, new LinearLayout.LayoutParams(WRAP, dp(44)));
        content.addView(header);

        ScrollView licenseScroll = new ScrollView(this);
        licenseScroll.setFillViewport(true);
        licenseScroll.setVerticalScrollBarEnabled(false);
        licenseScroll.setClipToPadding(false);
        licenseScroll.setPadding(0, dp(12), 0, dp(4));
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);
        scrollContent.setClipChildren(false);
        scrollContent.setClipToPadding(false);
        scrollContent.addView(buildLicenseHero());
        this.licenseCardView = buildLicenseCard();
        scrollContent.addView(this.licenseCardView, new LinearLayout.LayoutParams(MATCH, WRAP));
        licenseScroll.addView(scrollContent, new ScrollView.LayoutParams(MATCH, WRAP));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(MATCH, 0, 1.0f);
        content.addView(licenseScroll, scrollLp);

        panel.addView(content, new FrameLayout.LayoutParams(MATCH, MATCH));
        return panel;
    }

    private View buildLicenseHero() {
        FrameLayout hero = new FrameLayout(this);
        int heroEnd = shade(c(R.color.cyan), this.light ? -0.20f : -0.38f);
        hero.setBackground(gradient(c(R.color.blue), heroEnd, 22, alpha(c(R.color.text), 42), 1));
        hero.setPadding(dp(17), dp(16), dp(12), dp(16));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        TextView overline = text("ACCÈS PERSONNEL", 9, R.color.text, true);
        overline.setTextColor(0xDFFFFFFF);
        overline.setLetterSpacing(0.11f);
        TextView title = text("Activez TurboPR", 19, R.color.text, true);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(0, dp(5), 0, dp(3));
        TextView caption = text("Saisissez le jeton reçu pour cet appareil.", 11, R.color.text, ANIMATE_LOGO);
        caption.setTextColor(0xE8FFFFFF);
        copy.addView(overline);
        copy.addView(title);
        copy.addView(caption);
        row.addView(copy, new LinearLayout.LayoutParams(0, WRAP, 1.0f));

        ImageView robot = new ImageView(this);
        robot.setImageResource(R.drawable.ic_robot_foreground);
        robot.setScaleType(ImageView.ScaleType.FIT_CENTER);
        robot.setContentDescription("Mascotte TurboPR");
        LinearLayout.LayoutParams robotLp = new LinearLayout.LayoutParams(dp(65), dp(69));
        robotLp.leftMargin = dp(8);
        row.addView(robot, robotLp);
        hero.addView(row, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        heroLp.bottomMargin = dp(13);
        hero.setLayoutParams(heroLp);
        return hero;
    }

    private View buildLicenseCard() {
        LinearLayout sections = new LinearLayout(this);
        sections.setOrientation(LinearLayout.VERTICAL);

        LinearLayout statusCard = card();
        statusCard.addView(sectionTitle("ÉTAT DE LA LICENCE", R.color.green));
        this.tvLicStatus = text("", 14, R.color.amber, true);
        this.tvLicStatus.setPadding(dp(12), dp(9), dp(12), dp(9));
        this.tvLicStatus.setMinHeight(dp(42));
        this.tvLicStatus.setGravity(Gravity.CENTER_VERTICAL);
        this.tvLicStatus.setContentDescription("État de la licence");
        this.tvLicInfo = text("", 12, R.color.muted, ANIMATE_LOGO);
        this.tvLicInfo.setPadding(dp(2), dp(8), dp(2), dp(1));
        statusCard.addView(this.tvLicStatus);
        statusCard.addView(this.tvLicInfo);
        sections.addView(statusCard);

        LinearLayout deviceCard = card();
        deviceCard.addView(sectionTitle("VOTRE APPAREIL", R.color.cyan));
        TextView deviceLabel = text("CODE APPAREIL", 10, R.color.muted, true);
        deviceLabel.setLetterSpacing(0.08f);
        deviceLabel.setPadding(dp(2), dp(1), dp(2), dp(7));
        deviceCard.addView(deviceLabel);
        LinearLayout deviceTile = new LinearLayout(this);
        deviceTile.setOrientation(LinearLayout.VERTICAL);
        deviceTile.setGravity(Gravity.CENTER);
        deviceTile.setBackground(rounded(cTile(), 15, c(R.color.border), 1));
        deviceTile.setPadding(dp(10), dp(11), dp(10), dp(10));
        this.tvDevice = text("", 13, R.color.cyan, true);
        this.tvDevice.setGravity(Gravity.CENTER);
        this.tvDevice.setLetterSpacing(0.025f);
        this.tvDevice.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        this.tvDevice.setContentDescription("Code appareil");
        this.tvDevice.setTextIsSelectable(true);
        deviceTile.addView(this.tvDevice, new LinearLayout.LayoutParams(MATCH, WRAP));
        deviceCard.addView(deviceTile);
        Button copyCode = ghostButton("Copier le code appareil", new View.OnClickListener() { // from class: mg.turbobot.MainActivity.38
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.copyText("TurboPR", MainActivity.this.license.deviceCode());
                MainActivity.this.toast("Code appareil copié");
            }
        });
        copyCode.setContentDescription("Copier le code appareil dans le presse-papiers");
        copyCode.setText("Copier le code");
        LinearLayout.LayoutParams copyCodeLp = new LinearLayout.LayoutParams(WRAP, dp(42));
        copyCodeLp.gravity = Gravity.CENTER_HORIZONTAL;
        copyCodeLp.topMargin = dp(7);
        deviceCard.addView(copyCode, copyCodeLp);
        TextView deviceHint = text("Envoyez ce code à l'administrateur pour recevoir votre jeton personnel.", 11, R.color.muted, ANIMATE_LOGO);
        deviceHint.setGravity(Gravity.CENTER);
        deviceHint.setPadding(dp(3), dp(8), dp(3), 0);
        deviceCard.addView(deviceHint);
        sections.addView(deviceCard);

        LinearLayout activationCard = card();
        activationCard.addView(sectionTitle("ACTIVER LA LICENCE", R.color.green));
        TextView tokenHint = text("Collez le jeton complet reçu par WhatsApp ou Telegram.", 11, R.color.muted, ANIMATE_LOGO);
        tokenHint.setPadding(dp(2), 0, dp(2), dp(8));
        activationCard.addView(tokenHint);
        this.etToken = new EditText(this);
        this.etToken.setHint("Collez votre jeton ici");
        this.etToken.setHintTextColor(c(R.color.muted));
        this.etToken.setTextColor(c(R.color.text));
        this.etToken.setTextSize(12.0f);
        this.etToken.setTypeface(this.GX);
        this.etToken.setInputType(655361);
        this.etToken.setMinLines(3);
        this.etToken.setMaxLines(6);
        this.etToken.setGravity(Gravity.TOP | Gravity.START);
        this.etToken.setPadding(dp(14), dp(12), dp(14), dp(12));
        this.etToken.setContentDescription("Champ de saisie du jeton de licence");
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, rounded(c(R.color.field), 12, c(R.color.green), 2));
        bg.addState(new int[0], rounded(c(R.color.field), 12, c(R.color.border), 1));
        this.etToken.setBackground(bg);
        activationCard.addView(this.etToken, new LinearLayout.LayoutParams(MATCH, WRAP));
        Button activate = primaryButton("Activer ma licence", R.color.green, R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.39
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.onActivateToken();
            }
        });
        activate.setMinHeight(dp(56));
        activate.setContentDescription("Vérifier puis activer le jeton saisi");
        activationCard.addView(activate);
        sections.addView(activationCard);

        LinearLayout contactCard = card();
        contactCard.addView(sectionTitle("BESOIN D'UN JETON ?", R.color.blue));
        TextView ask = text("Contactez l'administrateur pour recevoir un jeton lié à votre appareil.", 11, R.color.muted, ANIMATE_LOGO);
        ask.setPadding(dp(2), 0, dp(2), dp(3));
        contactCard.addView(ask);
        LinearLayout contactRow = new LinearLayout(this);
        contactRow.setOrientation(LinearLayout.HORIZONTAL);
        contactRow.setGravity(Gravity.CENTER_VERTICAL);
        Button whatsapp = withIcon(outlineButton("WhatsApp", R.color.green, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.40
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.openWhatsApp();
            }
        }), R.drawable.ic_chat, c(R.color.green));
        Button telegram = withIcon(outlineButton("Telegram", R.color.cyan, new View.OnClickListener() { // from class: mg.turbobot.MainActivity.41
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.openTelegram();
            }
        }), R.drawable.ic_send, c(R.color.cyan));
        LinearLayout.LayoutParams contactLp = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        contactLp.rightMargin = dp(5);
        contactRow.addView(whatsapp, contactLp);
        LinearLayout.LayoutParams telegramLp = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        telegramLp.leftMargin = dp(5);
        contactRow.addView(telegram, telegramLp);
        contactCard.addView(contactRow);
        TextView contacts = text("+" + CONTACT_NUMBER + "  ·  @" + TELEGRAM_USER, 12, R.color.muted, ANIMATE_LOGO);
        contacts.setGravity(Gravity.CENTER);
        contacts.setPadding(0, dp(4), 0, 0);
        contactCard.addView(contacts);
        sections.addView(contactCard);
        return sections;
    }

    private void updateLicenseCard() {
        int color;
        String title;
        String info;
        if (this.tvLicStatus == null) {
            return;
        }
        int st = this.license.status();
        switch (st) {
            case 1:
                color = R.color.green;
                title = "● Licence active";
                info = "Expire le " + LicenseManager.formatDate(this.license.expiresAt()) + " · reste " + LicenseManager.formatRemaining(this.license.remainingMs());
                break;
            case 2:
                color = R.color.red;
                title = "● Licence expirée";
                info = "Demandez un nouveau jeton sur WhatsApp ou Telegram, puis collez-le ci-dessous.";
                break;
            case 3:
                color = R.color.red;
                title = "● Heure du téléphone incorrecte";
                info = "Remettez l'heure exacte (réglage automatique) pour continuer.";
                break;
            case 4:
                color = R.color.red;
                title = "● Licence non configurée";
                info = "Cette version ne contient pas de clé de licence.";
                break;
            case 5:
                color = R.color.red;
                title = "● Données de licence invalides";
                info = "Collez un nouveau jeton pour réactiver la licence.";
                break;
            default:
                color = R.color.amber;
                title = "● Licence requise";
                info = "Collez le jeton reçu de l'administrateur pour utiliser TurboPR.";
                break;
        }
        if (!title.contentEquals(this.tvLicStatus.getText())) {
            this.tvLicStatus.setText(title);
        }
        int statusColor = c(color);
        if (this.licenseStatusColor != statusColor) {
            this.licenseStatusColor = statusColor;
            this.tvLicStatus.setTextColor(statusColor);
            this.tvLicStatus.setBackground(rounded(tintBg(statusColor, -0.72f), 12, alpha(statusColor, 120), 1));
        }
        if (!info.contentEquals(this.tvLicInfo.getText())) {
            this.tvLicInfo.setText(info);
        }
        this.tvLicStatus.setContentDescription(title + ". " + info);
        String dev = this.license.deviceCode();
        if (!dev.contentEquals(this.tvDevice.getText())) {
            this.tvDevice.setText(dev);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onActivateToken() {
        final String token = this.etToken.getText().toString().trim();
        if (token.isEmpty()) {
            this.etToken.setError("Collez le jeton reçu avant de continuer");
            this.etToken.requestFocus();
            toast("Collez d'abord le jeton");
            return;
        }
        this.etToken.setError(null);
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(this.etToken.getWindowToken(), 0);
        }
        final AlertDialog wait = new AlertDialog.Builder(this).setTitle("Activation…").setMessage("Vérification du jeton et de la date en ligne.").setCancelable(ANIMATE_LOGO).show();
        new Thread(new Runnable() { // from class: mg.turbobot.MainActivity.42
                @Override // java.lang.Runnable
                public void run() {
                    int res;
                    try {
                        res = MainActivity.this.license.activate(token);
                    } catch (Throwable th) {
                        res = 10;
                    }
                    final int r = res;
                    MainActivity.this.runOnUiThread(new Runnable() { // from class: mg.turbobot.MainActivity.42.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                wait.dismiss();
                            } catch (Throwable th2) {
                            }
                            if (MainActivity.this.isFinishing()) {
                                return;
                            }
                            new AlertDialog.Builder(MainActivity.this).setTitle(r == 0 ? "Licence activée" : "Jeton refusé").setMessage(LicenseManager.describeActivation(r) + (r == 0 ? "\n\nValable jusqu'au " + LicenseManager.formatDate(MainActivity.this.license.expiresAt()) + "." : "")).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                            if (r == 0) {
                                MainActivity.this.etToken.setText("");
                            }
                            MainActivity.this.refresh();
                        }
                    });
                }
            }, "turbobot-activate").start();
    }

    private String tokenRequestMessage() {
        return "Bonjour, je souhaite obtenir un jeton TurboPR.\nCode appareil : " + this.license.deviceCode();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openWhatsApp() {
        try {
            Uri u = Uri.parse("https://wa.me/" + CONTACT_NUMBER + "?text=" + Uri.encode(tokenRequestMessage()));
            startActivity(new Intent("android.intent.action.VIEW", u));
        } catch (Throwable th) {
            toast("Impossible d'ouvrir WhatsApp");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openTelegram() {
        copyText("TurboPR", tokenRequestMessage());
        toast("Message copié : collez-le dans Telegram");
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("tg://resolve?domain=" + TELEGRAM_USER)));
        } catch (Throwable th) {
            try {
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://t.me/" + TELEGRAM_USER)));
            } catch (Throwable th2) {
                toast("Impossible d'ouvrir Telegram");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyText(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDump() {
        if (!TurboBotService.scheduleDump(6)) {
            toast("Activez d'abord le service d'accessibilité");
            return;
        }
        toast("Ouverture de l'application : dump dans 6 s");
        if (ensureBrowser()) {
            openBrowser();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean saveSettings() {
        double maxDay = num("max_day");
        double minGap = num("min_gap");
        double maxGap = num("max_gap");
        double pauseEvery = num("pause_every");
        double pauseMin = num("pause_min");
        double pauseMax = num("pause_max");
        if (bad("Limite par jour", maxDay, 0.0d, 100000.0d) || bad("Attente minimale", minGap, 1.0d, 3600.0d) || bad("Attente maximale", maxGap, 1.0d, 7200.0d)) {
            return ANIMATE_LOGO;
        }
        if (maxGap < minGap) {
            toast("L'attente maximale doit être supérieure ou égale à la minimale");
            return ANIMATE_LOGO;
        }
        if (bad("Pause toutes les N tâches", pauseEvery, 0.0d, 10000.0d) || bad("Pause minimale", pauseMin, 1.0d, 3600.0d) || bad("Pause maximale", pauseMax, 1.0d, 7200.0d)) {
            return ANIMATE_LOGO;
        }
        if (pauseMax < pauseMin) {
            toast("La pause maximale doit être supérieure ou égale à la minimale");
            return ANIMATE_LOGO;
        }
        this.prefs.save((int) Math.round(maxDay), (int) Math.round(minGap), (int) Math.round(maxGap), (int) Math.round(pauseEvery), (int) Math.round(pauseMin), (int) Math.round(pauseMax));
        return true;
    }

    private void saveSettingsQuiet() {
        try {
            double a = num("max_day");
            double b = num("min_gap");
            double cc = num("max_gap");
            double d = num("pause_every");
            double e = num("pause_min");
            double f = num("pause_max");
            if (Double.isNaN(a) || Double.isNaN(b) || Double.isNaN(cc) || Double.isNaN(d) || Double.isNaN(e)) {
                return;
            }
            if (Double.isNaN(f)) {
                return;
            }
            if (a < 0.0d || a > 100000.0d || b < 1.0d || b > 3600.0d || cc < b || cc > 7200.0d || d < 0.0d || d > 10000.0d || e < 1.0d || e > 3600.0d || f < e) {
                return;
            }
            if (f > 7200.0d) {
                return;
            }
            this.prefs.save((int) Math.round(a), (int) Math.round(b), (int) Math.round(cc), (int) Math.round(d), (int) Math.round(e), (int) Math.round(f));
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetSettings() {
        this.prefs.resetDefaults();
        this.fields.get("max_day").setText(String.valueOf(0));
        this.fields.get("min_gap").setText(String.valueOf(3));
        this.fields.get("max_gap").setText(String.valueOf(6));
        this.fields.get("pause_every").setText(String.valueOf(40));
        this.fields.get("pause_min").setText(String.valueOf(60));
        this.fields.get("pause_max").setText(String.valueOf(120));
        toast("Valeurs par défaut rétablies");
    }
}
