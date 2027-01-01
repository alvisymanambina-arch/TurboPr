package mg.turbobot.service;

import mg.turbobot.R;
import mg.turbobot.data.Prefs;
import mg.turbobot.license.LicenseManager;
import mg.turbobot.rules.Rules;
import mg.turbobot.ui.MainActivity;
import mg.turbobot.ui.TurboWebActivity;

import android.annotation.SuppressLint;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.accessibilityservice.GestureDescription;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import androidx.core.content.res.ResourcesCompat;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
@SuppressLint({"NewApi", "LocalSuppress", "DiscouragedApi"})
public class TurboBotService extends AccessibilityService {
    private static final int HUD_ACCENT = 0xFF36D9F4;
    private static final int HUD_TEXT = 0xFFF5F8FF;
    private static final int HUD_MUTED = 0xFFA9BAD0;
    private static final int HUD_GREEN = 0xFF43E2A0;
    private static final int HUD_PINK = 0xFFFF5FA5;
    private static final int HUD_BG = 0xF20B1727;
    private static final int HUD_BUTTON_TOP = 0xFF1C2B3F;
    private static final int HUD_BUTTON_BOTTOM = 0xFF142236;
    private static final int HUD_BORDER = 0x8836D9F4;
    private static final int HUD_DONE = 0xFF164437;
    private static final int HUD_SELECTED_TOP = 0xFF43E2A0;
    private static final int HUD_SELECTED_BOTTOM = 0xFF168B69;
    private static final int HUD_SELECTED_CYAN = 0xFF267E96;
    private static final int HUD_SQ = 108;
    private static final int MAX_DEPTH = 70;
    private static final int MAX_NODES = 2500;
    private static final int MAX_TASK_LIST_SCROLLS = 5;
    private static final long TIKTOK_WATCH_MS = 6000L;
    private static final long TIKTOK_CAPTURE_AFTER_MS = 4000L;
    private static final String TAG = "TurboBot";
    static volatile TurboBotService instance;
    static volatile boolean prMode;
    public static volatile int sessionDone;
    public static volatile long sessionStartMs;
    private int abandonSwipes;
    private boolean abortDumped;
    private boolean abortTask;
    private long actAt;
    private boolean actPending;
    private long actSig;
    private int addTries;
    private boolean allowReport;
    private boolean autoRestarting;
    private long awaitBannerSince;
    private int awaitScrolls;
    private boolean bannerLogged;
    private boolean blockLogged;
    private boolean cancelConfirming;
    private boolean cancelLogged;
    private int cancelReloads;
    private int cancelSearchSteps;
    private int clickRepeat;
    private int clipStage;
    private long cmAt;
    private boolean cmPasteChecked;
    private boolean cmPasteTried;
    private int cmSendPhase;
    private int cmSendTries;
    private boolean cmSent;
    private int cmTypeTries;
    private boolean cmTyped;
    private int curKind;
    private ValueAnimator cursorAnim;
    private WindowManager.LayoutParams cursorLp;
    private boolean cursorReady;
    private int cursorSeq;
    private CursorView cursorView;
    private boolean deferredGesture;
    private int dezoomLeft;
    private int diagSeen;
    private boolean dndSet;
    private int errorResets;
    private int errors;
    private boolean failedLink;
    private int fbFavTries;
    private int fbMenuClicks;
    private long fbMoreAt;
    private int fbMoreTries;
    private int fbSheetBacks;
    private boolean followClicked;
    private boolean followDone;
    private int followRetries;
    private boolean gestureBusy;
    private int gestureCycles;
    private int gestureFails;
    private long gestureStartedAt;
    private boolean guardBlocked;
    private Handler handler;
    private boolean heartGuess;
    private TextView hudCCount;
    private ImageView hudCPauseIv;
    private TextView hudCPhase;
    private View hudCompact;
    private TextView hudCount;
    private LinearLayout hudFilterRow;
    private ImageView hudMenuIv;
    private TextView hudMode;
    private TextView hudMsg;
    private TextView hudMsg2;
    private View hudPanel;
    private ImageView hudPauseIv;
    private LinearLayout hudSpeedRow;
    private TextView hudSpeedTv;
    private int idleTicks;
    private int igBacks;
    private long igClickAt;
    private boolean igDoubleTapped;
    private long igFindAt;
    private int igFindScrolls;
    private long igHeartSeenAt;
    private boolean igRetryTap;
    private long igSince;
    private long igSubAt;
    private int igSubBacks;
    private boolean igSubTrap;
    private int igTicks;
    private boolean igVisited;
    private int intent;
    private boolean intentBroken;
    private long intentLaunchedAt;
    private int intentTries;
    private long lastAutoDumpAt;
    private long lastBackAt;
    private long lastBannerTapAt;
    private long lastBtnRefreshAt;
    private long lastCountAt;
    private long lastDezoomAt;
    private long lastExamineAt;
    private long lastGestureAt;
    private long lastHudAt;
    private long lastIgOpenAt;
    private long lastLaunchAt;
    private long lastLicenseCheck;
    private LicenseManager license;
    private long lastMagCheck;
    private long lastProgressAt;
    private long lastRecoverAt;
    private long lastRefreshAt;
    private long lastReturnAt;
    private long lastSampleAt;
    private long lastSig;
    private long lastSkipClearAt;
    private long lastStuckAt;
    private long lastTabAt;
    private long lastWatchdogAt;
    private long turboRowOpenAt;
    private long turboRowLastClickAt;
    private long turboTaskLostAt;
    private long lastWebSnapReq;
    private long lastZoomFixAt;
    private Typeface hudRegular;
    private Typeface hudBold;
    private boolean likeTapped;
    private long linkAt;
    private long linkSeenAt;
    private int linkTries;
    private int linkUnstable;
    private int linkWait;
    private boolean loginLogged;
    private boolean needDezoom;
    private boolean needProof;
    private boolean nextCounted;
    private long nextSeenAt;
    private int noRowTicks;
    private boolean noScaleNext;
    private int noTabTicks;
    private boolean noTaskNotified;
    private long noTaskSince;
    private long notOursSince;
    private int nullRoots;
    private int openWithAlways;
    private boolean openWithRemembered;
    private int openWithTries;
    private boolean otherLogged;
    private boolean paused;
    private boolean pgClicked;
    private int pgSame;
    private int pgSearch;
    private int pgTop;
    private boolean pgWrap;
    private long pickAt;
    private boolean pickHidden;
    private int pickOk;
    private boolean pickTapped;
    private int pickTaps;
    private boolean picking;
    private int plainBlockKind;
    private long plainBlockUntil;
    private boolean pr;
    private long prChipAt;
    private int prChipTries;
    private boolean prNoCap;
    private boolean prRefreshPending;
    private Prefs prefs;
    private long proofLogAt;
    private int proofNoShot;
    private long proofScrollAt;
    private int proofScrolls;
    private long pwaCacheAt;
    private long recentsUntil;
    private boolean reportConfirming;
    private int restartTries;
    private int returnCycles;
    private int returnTries;
    private int returnWait;
    private double rewardPending;
    private int rowTries;
    private int turboRowOpenAttempts;
    private int turboRowPendingY;
    private volatile boolean running;
    private int sendTries;
    private int sheetStuck;
    private long shotAt;
    private int shotFails;
    private int shotPhase;
    private boolean shotTaken;
    private boolean sitePageNow;
    private int softRetries;
    private int splashTicks;
    private long stabSince;
    private int stableCount;
    private long staleAt;
    private int staleTries;
    private long startClickAt;
    private int startRetry;
    private int startTries;
    private int startWakes;
    private View stopBtn;
    private WindowManager.LayoutParams stopLp;
    private int stuckLevel;
    private long tabGiveUpUntil;
    private int tabScroll;
    private int tabSwRounds;
    private int tabTries;
    private boolean tapRefused;
    private boolean taskStarted;
    private boolean turboRowOpenPending;
    private boolean turboRowRecoveryTried;
    private boolean turboTaskRecoveryTried;
    private boolean turboTasksRouted;
    private long tooFastAt;
    private boolean ttBack;
    private long ttClickAt;
    private int ttFollowRetry;
    private Rect ttHeartRect;
    private long ttLikeBlockUntil;
    private boolean ttLikesHidden;
    private long ttMsgSince;
    private long ttPreSince;
    private int ttRelinks;
    private long ttWatchAt;
    private volatile long ttSampleAt;
    private long ttSampleReqAt;
    private volatile int ttSampleState;
    private volatile boolean ttShotBusy;
    private int ttShotFails;
    private boolean ttShotUnsupported;
    private int ttTaps;
    private int turboUnkRounds;
    private int unkScrolls;
    private boolean unknownLogged;
    private long unknownTaskSince;
    private int verifyTries;
    private int verifyWakes;
    private int waitBtnTicks;
    private boolean waitingIg;
    private long webAt;
    private int webRepeat;
    private long webStartAt;
    private int webStartTries;
    private int webUnk;
    private float xLikeBtnY;
    private int xLikeRetries;
    private boolean xcCopied;
    private int xcCopyTries;
    private long xcDetailAt;
    private boolean xcDupSeen;
    private boolean xcHudHold;
    private long xcHudHoldAt;
    private long xcMineClickAt;
    private boolean xcMineClicked;
    private int xcMineRetries;
    private boolean xcReadHigh;
    private int xcReadTries;
    private boolean xcReopened;
    private long xcScrollAt;
    private long xcSheetAt;
    private long xcToastTryAt;
    private long xcViewAt;
    private int xcWaitN;
    private int zoomFixes;
    private long zoomWaitUntil;
    public static volatile String status = "Inactif";
    public static volatile int phase = -1;
    public static final String[] PHASES = {"TÂCHE", "COMMENCER", "LIEN", "VÉRIFIER", "SUIVANTE"};
    private static final ArrayDeque<String> EVENTS = new ArrayDeque<>();
    private static final ArrayDeque<String> LOG = new ArrayDeque<>();
    static long NEXT_WAIT_MS = 5000;
    static long PR_NEXT_WAIT_MS = 1200;
    private static final Pred NEXT = new Pred() { // from class: mg.turbobot.TurboBotService.10
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isNext(t);
        }
    };
    private static final Pred RESTART = new Pred() { // from class: mg.turbobot.TurboBotService.11
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isRestartBtn(t);
        }
    };
    private static final Pred LIKES_HIDDEN = new Pred() { // from class: mg.turbobot.TurboBotService.12
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isLikesHidden(t);
        }
    };
    private static final Pred VERIFY = new Pred() { // from class: mg.turbobot.TurboBotService.13
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isVerify(t);
        }
    };
    private static final Pred WAITBTN = new Pred() { // from class: mg.turbobot.TurboBotService.14
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isWaitBtn(t);
        }
    };
    private static final Pred RESTRICTED = new Pred() { // from class: mg.turbobot.TurboBotService.15
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isRestricted(t);
        }
    };
    private static final Pred EXAMINE = new Pred() { // from class: mg.turbobot.TurboBotService.16
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isExamine(t);
        }
    };
    private static final Pred START = new Pred() { // from class: mg.turbobot.TurboBotService.17
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isStart(t);
        }
    };
    private static final Pred COPY = new Pred() { // from class: mg.turbobot.TurboBotService.18
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isCopy(t);
        }
    };
    private static final Pred LINK = new Pred() { // from class: mg.turbobot.TurboBotService.19
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isLinkText(t);
        }
    };
    private static final Pred BROKEN = new Pred() { // from class: mg.turbobot.TurboBotService.20
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isBrokenLink(t);
        }
    };
    private static final Pred CANCEL = new Pred() { // from class: mg.turbobot.TurboBotService.21
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isCancelTask(t);
        }
    };
    private static final Pred TOOFAST = new Pred() { // from class: mg.turbobot.TurboBotService.22
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTooFast(t);
        }
    };
    private static final Pred RETRY = new Pred() { // from class: mg.turbobot.TurboBotService.23
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isRetryBtn(t);
        }
    };
    private static final Pred T_STRICT = new Pred() { // from class: mg.turbobot.TurboBotService.24
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return (!Rules.isTurboOnly(t) || t.startsWith("confirme ton") || t.contains("abonne-toi") || t.contains("like-la") || t.startsWith("commenter sur instagram")) ? false : true;
        }
    };
    private static final Pred T_ONLY = new Pred() { // from class: mg.turbobot.TurboBotService.25
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTurboOnly(t);
        }
    };
    private static final Pred P_ONLY = new Pred() { // from class: mg.turbobot.TurboBotService.26
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrOnly(t);
        }
    };
    private static final Pred SHARED = new Pred() { // from class: mg.turbobot.TurboBotService.27
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isSharedMarker(t);
        }
    };
    private static final Pred TAB_SW = new Pred() { // from class: mg.turbobot.TurboBotService.28
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTabSwitcher(t);
        }
    };
    private static final Pred OPEN_IG = new Pred() { // from class: mg.turbobot.TurboBotService.29
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isOpenIgBtn(t);
        }
    };
    private static final Pred IG_URL = new Pred() { // from class: mg.turbobot.TurboBotService.30
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return t.contains("instagram.com");
        }
    };
    private static final Pred LOGOUT = new Pred() { // from class: mg.turbobot.TurboBotService.31
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isLogout(t);
        }
    };
    private static final Pred T_HEAD = new Pred() { // from class: mg.turbobot.TurboBotService.32
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTurboListHead(t);
        }
    };
    private static final Pred T_LISTX = new Pred() { // from class: mg.turbobot.TurboBotService.33
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTurboListExtra(t);
        }
    };
    private static final Pred T_OPEN = new Pred() { // from class: mg.turbobot.TurboBotService.34
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return t.length() <= 24 && t.endsWith("ouvertes");
        }
    };
    private static final Pred T_TODAY = new Pred() { // from class: mg.turbobot.TurboBotService.35
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return t.length() <= 32 && t.endsWith("aujourd'hui");
        }
    };
    private static final Pred PR_SHEET = new Pred() { // from class: mg.turbobot.TurboBotService.36
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrSheetText(t);
        }
    };
    private static final Pred MARK = new Pred() { // from class: mg.turbobot.TurboBotService.37
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isTurboMarker(t);
        }
    };
    private static final Pred PR_MARK = new Pred() { // from class: mg.turbobot.TurboBotService.38
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrMarker(t);
        }
    };
    private static final Pred PR_HEAD = new Pred() { // from class: mg.turbobot.TurboBotService.39
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrListHead(t);
        }
    };
    private static final Pred PR_PAGEINFO = new Pred() { // from class: mg.turbobot.TurboBotService.40
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPageInfo(t);
        }
    };
    private static final Pred PR_NOCAP = new Pred() { // from class: mg.turbobot.TurboBotService.41
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isNoCaptureNeeded(t);
        }
    };
    private static final Pred PR_BANNER = new Pred() { // from class: mg.turbobot.TurboBotService.42
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrRunningBanner(t);
        }
    };
    private static final Pred CONTINUE = new Pred() { // from class: mg.turbobot.TurboBotService.43
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isContinue(t);
        }
    };
    private static final Pred BLOCKED = new Pred() { // from class: mg.turbobot.TurboBotService.44
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isActionBlocked(t);
        }
    };
    private static final Pred UNAVAIL = new Pred() { // from class: mg.turbobot.TurboBotService.45
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isUnavailable(t);
        }
    };
    private static final Pred CONFIRM_CANCEL = new Pred() { // from class: mg.turbobot.TurboBotService.46
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isConfirmCancel(t);
        }
    };
    private static final Pred CONFIRM_REPORT = new Pred() { // from class: mg.turbobot.TurboBotService.47
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isConfirmReport(t);
        }
    };
    private static final Pred KEEP = new Pred() { // from class: mg.turbobot.TurboBotService.48
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isKeep(t);
        }
    };
    private static final Pred UNKSHEET = new Pred() { // from class: mg.turbobot.TurboBotService.49
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isUnknownSheetText(t);
        }
    };
    private static final Pred HISTORY = new Pred() { // from class: mg.turbobot.TurboBotService.50
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isHistoryMarker(t);
        }
    };
    private static final Pred SHEET = new Pred() { // from class: mg.turbobot.TurboBotService.51
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isSheetText(t);
        }
    };
    private static final Pred PROOF_ADD = new Pred() { // from class: mg.turbobot.TurboBotService.52
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isProofAdd(t);
        }
    };
    private static final Pred PROOF_ATT = new Pred() { // from class: mg.turbobot.TurboBotService.53
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isProofAttached(t);
        }
    };
    private static final Pred PROOF_SEND = new Pred() { // from class: mg.turbobot.TurboBotService.54
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isProofSend(t);
        }
    };
    private static final Pred NOTASKS = new Pred() { // from class: mg.turbobot.TurboBotService.55
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isNoTasks(t);
        }
    };
    private static final Pred HAVE_TAKEN = new Pred() { // from class: mg.turbobot.TurboBotService.56
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isHaveTaken(t);
        }
    };
    private static final Pred OPEN_MY = new Pred() { // from class: mg.turbobot.TurboBotService.57
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isOpenMyTasks(t);
        }
    };
    private static final Pred OPEN_OTHER = new Pred() { // from class: mg.turbobot.TurboBotService.58
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isOpenOther(t);
        }
    };
    private static final Pred PR_COMMENT = new Pred() { // from class: mg.turbobot.TurboBotService.59
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isPrComment(t);
        }
    };
    private static final Pred OTHER_LINK = new Pred() { // from class: mg.turbobot.TurboBotService.60
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isOtherNetLink(t);
        }
    };
    private static final Pred LIKED = new Pred() { // from class: mg.turbobot.TurboBotService.61
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isLikedIg(t);
        }
    };
    private static final Pred FOLLOWED = new Pred() { // from class: mg.turbobot.TurboBotService.62
        @Override // mg.turbobot.TurboBotService.Pred
        public boolean ok(String t) {
            return Rules.isFollowedText(t);
        }
    };
    private final Random rnd = new Random();
    private final List<Rect> danger = new ArrayList();
    private int hudCState = -2;
    private final TextView[] hudSteps = new TextView[5];
    private float speedF = 1.0f;
    private String taskHandle = "";
    private String turboRowPendingText = "";
    private String ownHandle = "";
    private String lastStartKey = "";
    private final HashSet<String> skipHandles = new HashSet<>();
    private String commentText = "";
    private String xLikeBtnText = "";
    private long actTimeout = 2200;
    private String curLinkKey = "";
    private final HashSet<String> badLinks = new HashSet<>();
    private final Runnable tick = new Runnable() { // from class: mg.turbobot.TurboBotService.1
        @Override // java.lang.Runnable
        public void run() {
            TurboBotService.this.onTick();
        }
    };
    private final Runnable dumpTask = new Runnable() { // from class: mg.turbobot.TurboBotService.2
        @Override // java.lang.Runnable
        public void run() {
            TurboBotService.this.doDump();
        }
    };
    private final ArrayList<Long> restartTimes = new ArrayList<>();
    private String rowHandle = "";
    private String curNet = "";
    private String prChipLast = "";
    private String xPostUrl = "";
    private String xcSheetSig = "";
    private String xcReadPrev = "";
    private final List<String> xcCand = new ArrayList();
    private String xcAcct = "";
    private int stabY = -1;
    private int igCountBefore = -1;
    private String lastSample = "";
    private String pwaCache = "";
    private String rowKeyL = "";
    private String pgInfoPrev = "";
    private String lastRowKey = "";
    private String clipFull = "";
    private String lastPkgSeen = "";
    private int lastScreenKind = -1;
    private String zoomWhy = "";
    private String lastClickKey = "";
    private String webKey = "";
    private final int[] hudStepState = {-1, -1, -1, -1, -1};
    private final ArrayList<View> ctlViews = new ArrayList<>();
    private final ArrayList<Runnable> ctlActs = new ArrayList<>();
    private final TextView[] hudFilterChips = new TextView[8];
    private final String[] hudFilterNet = new String[8];
    private final int[] hudFilterKind = new int[8];
    private final TextView[] hudSpeedChips = new TextView[5];
    private float curX = -1.0f;
    private float curY = -1.0f;

    private interface Pred {
        boolean ok(String str);
    }

    public static boolean isConnected() {
        return instance != null;
    }

    public static boolean isRunning() {
        TurboBotService s = instance;
        return s != null && s.running;
    }

    public static boolean startBot() {
        TurboBotService s = instance;
        return s != null && s.startInternal();
    }

    public static void stopBot(String why) {
        TurboBotService s = instance;
        if (s != null) {
            s.stopInternal(why);
        }
    }

    public static boolean scheduleDump(int seconds) {
        TurboBotService s = instance;
        if (s == null || s.handler == null) {
            return false;
        }
        s.handler.removeCallbacks(s.dumpTask);
        s.handler.postDelayed(s.dumpTask, ((long) Math.max(1, seconds)) * 1000);
        log("Dump programmé dans " + seconds + " s");
        return true;
    }

    public static String[] recentEvents() {
        String[] strArr;
        synchronized (EVENTS) {
            strArr = (String[]) EVENTS.toArray(new String[0]);
        }
        return strArr;
    }

    public static String logText() {
        StringBuilder sb = new StringBuilder();
        synchronized (LOG) {
            for (String l : LOG) {
                sb.append(l).append('\n');
            }
        }
        return sb.toString();
    }

    public static File dumpFile(Context c) {
        return new File(c.getFilesDir(), "dump.txt");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String msg) {
        String line = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()) + "  " + msg;
        synchronized (LOG) {
            LOG.addLast(line);
            while (LOG.size() > 150) {
                LOG.removeFirst();
            }
        }
        Log.d(TAG, msg);
    }

    private void setStatus(String s) {
        if (!s.equals(status)) {
            status = s;
            log(s);
            pushEvent(s);
        }
    }

    private void pushEvent(String m) {
        if (m == null || m.isEmpty()) {
            return;
        }
        synchronized (EVENTS) {
            if (EVENTS.isEmpty() || !EVENTS.peekFirst().equals(m)) {
                EVENTS.addFirst(m);
                while (EVENTS.size() > 5) {
                    EVENTS.removeLast();
                }
                hudRefresh(true);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void togglePause() {
        this.paused = !this.paused;
        long now = SystemClock.uptimeMillis();
        if (!this.paused) {
            this.actPending = false;
            this.lastProgressAt = now;
            this.lastGestureAt = now;
            this.lastWatchdogAt = now;
        }
        log(this.paused ? "Pause" : "Reprise");
        pushEvent(this.paused ? "En pause : touchez le bouton lecture pour reprendre" : "Reprise");
        hudRefresh(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSpeedLevel(int lv) {
        this.prefs.setSpeed(lv);
        this.speedF = Prefs.speedFactor(this.prefs.speed());
        pushEvent("Vitesse : " + Prefs.speedName(this.prefs.speed()) + " (×" + this.speedF + ")");
        hudRefresh(true);
    }

    private void setPhase(int p) {
        if (phase != p) {
            phase = p;
            hudRefresh(true);
        }
    }

    private long fast(long ms) {
        if (this.speedF <= 1.0f || ms >= 10000L) {
            return ms;
        }
        return Math.max(90L, Math.round(ms / this.speedF));
    }

    private long nextWaitMs() {
        long base = this.pr ? PR_NEXT_WAIT_MS : NEXT_WAIT_MS;
        long floor = this.pr ? 400L : 1000L;
        return this.speedF <= 1.0f ? base : Math.max(Math.min(base, floor), Math.round(base / this.speedF));
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        super.onServiceConnected();
        this.handler = new Handler(Looper.getMainLooper());
        this.prefs = new Prefs(this);
        this.hudRegular = ResourcesCompat.getFont(this, R.font.poppins_regular);
        this.hudBold = ResourcesCompat.getFont(this, R.font.poppins_semibold);
        this.license = new LicenseManager(this);
        instance = this;
        status = "Service prêt";
        log("Service d'accessibilité connecté");
        try {
            AccessibilityServiceInfo si = getServiceInfo();
            if (si != null && (si.flags & 64) == 0) {
                si.flags |= 64;
                setServiceInfo(si);
            }
        } catch (Throwable th) {
        }
        dndOff();
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!this.running || this.paused || !this.cmSent) {
            return;
        }
        if (event != null) {
            try {
                CharSequence ep = event.getPackageName();
                if (ep != null && !Rules.isX(ep.toString())) {
                    return;
                }
            } catch (Throwable th) {
                return;
            }
        }
        xcToastFast("événement");
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        log("Android a désactivé/arrêté le service (économiseur de batterie ?)");
        stopInternal("service désactivé par le système");
        instance = null;
        status = "Service d'accessibilité désactivé";
        return super.onUnbind(intent);
    }

    @Override // android.app.Service
    public void onDestroy() {
        stopInternal("service détruit");
        instance = null;
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean startInternal() {
        if (this.handler == null || this.prefs == null) {
            return false;
        }
        if (this.license == null) {
            this.license = new LicenseManager(this);
        }
        if (!this.license.isActive()) {
            status = "Licence requise ou expirée";
            log("Démarrage refusé : licence absente, expirée ou invalide");
            return false;
        }
        if (this.running) {
            return true;
        }
        this.lastLicenseCheck = SystemClock.uptimeMillis();
        this.running = true;
        this.turboTasksRouted = false;
        dndOn();
        resetTask();
        this.pr = this.prefs.isPr();
        prMode = this.pr;
        this.speedF = Prefs.speedFactor(this.prefs.speed());
        this.noScaleNext = false;
        phase = 0;
        synchronized (EVENTS) {
            EVENTS.clear();
        }
        this.skipHandles.clear();
        this.taskHandle = "";
        this.ownHandle = "";
        this.lastStartKey = "";
        this.startTries = 0;
        this.errors = 0;
        this.gestureFails = 0;
        this.nullRoots = 0;
        this.gestureBusy = false;
        this.lastCountAt = -100000L;
        this.lastSig = 0L;
        this.stableCount = 0;
        this.actPending = false;
        this.recentsUntil = 0L;
        if (!this.autoRestarting) {
            sessionDone = 0;
            sessionStartMs = SystemClock.elapsedRealtime();
        }
        this.autoRestarting = false;
        this.ttLikesHidden = false;
        showOverlay();
        status = "Démarrage…";
        this.paused = false;
        log("Tâche activée : " + this.prefs.siteName() + ", vitesse " + Prefs.speedName(this.prefs.speed()) + " (x" + this.speedF + ")");
        this.handler.removeCallbacks(this.tick);
        this.handler.postDelayed(this.tick, 800L);
        return true;
    }

    private void scheduleAutoRestart(String why) {
        if (this.handler == null || why == null) {
            return;
        }
        boolean recoverable = why.startsWith("trop d'erreurs") || why.startsWith("gestes refusés") || why.startsWith("impossible de revenir");
        if (recoverable) {
            long now = SystemClock.elapsedRealtime();
            for (int i = this.restartTimes.size() - 1; i >= 0; i--) {
                if (now - this.restartTimes.get(i).longValue() > 1800000) {
                    this.restartTimes.remove(i);
                }
            }
            if (this.restartTimes.size() >= 4) {
                log("Relance automatique : 4 essais en 30 min, le robot reste arrêté");
                return;
            }
            this.restartTimes.add(Long.valueOf(now));
            log("Relance automatique dans 20 s (" + this.restartTimes.size() + "/4) après : " + why);
            this.handler.postDelayed(new Runnable() { // from class: mg.turbobot.TurboBotService.3
                @Override // java.lang.Runnable
                public void run() {
                    if (TurboBotService.this.running) {
                        return;
                    }
                    TurboBotService.this.autoRestarting = true;
                    if (!TurboBotService.this.startInternal()) {
                        TurboBotService.this.autoRestarting = false;
                    }
                }
            }, 20000L);
        }
    }

    private void dndOn() {
        NotificationManager nm;
        try {
            if (this.prefs == null || !this.prefs.dnd() || (nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)) == null) {
                return;
            }
            if (!nm.isNotificationPolicyAccessGranted()) {
                log("Ne pas déranger : autorisation non accordée (Outils de l'appli)");
            } else {
                if (nm.getCurrentInterruptionFilter() != NotificationManager.INTERRUPTION_FILTER_PRIORITY) {
                    return;
                }
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
                this.dndSet = true;
                this.prefs.setDndSet(true);
                log("Ne pas déranger : activé pendant le robot");
            }
        } catch (Throwable th) {
        }
    }

    private void dndOff() {
        try {
            if (this.prefs != null) {
                if (!this.dndSet && !this.prefs.dndSet()) {
                    return;
                }
                this.dndSet = false;
                this.prefs.setDndSet(false);
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null && nm.isNotificationPolicyAccessGranted() && nm.getCurrentInterruptionFilter() == NotificationManager.INTERRUPTION_FILTER_NONE) {
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY);
                    log("Ne pas déranger : rétabli");
                }
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:31:0x009b A[PHI: r1 r2
      0x009b: PHI (r1v16 'ds' mg.turbobot.TurboBotService$Screen) = (r1v15 'ds' mg.turbobot.TurboBotService$Screen), (r1v17 'ds' mg.turbobot.TurboBotService$Screen) binds: [B:30:0x0099, B:27:0x0095] A[DONT_GENERATE, DONT_INLINE]
      0x009b: PHI (r2v5 'dr' android.view.accessibility.AccessibilityNodeInfo) = 
      (r2v4 'dr' android.view.accessibility.AccessibilityNodeInfo)
      (r2v7 'dr' android.view.accessibility.AccessibilityNodeInfo)
     binds: [B:30:0x0099, B:27:0x0095] A[DONT_GENERATE, DONT_INLINE]] */
    public void stopInternal(String why) {
        boolean was = this.running;
        if (was) {
            dndOff();
        }
        if (was && !why.startsWith("service") && !why.startsWith("arrêt manuel")) {
            autoDump("arrêt : " + why);
            notifyAlert(why.startsWith("mode test") ? "TurboPR : mode test" : "TurboPR arrêté", why);
        }
        if (was && !why.startsWith("service")) {
            Screen ds = null;
            AccessibilityNodeInfo dr = null;
            try {
                dr = getRootInActiveWindow();
                if (dr != null) {
                    CharSequence pc = dr.getPackageName();
                    ds = scan(dr);
                    log("Écran à l'arrêt (" + ((Object) (pc == null ? "?" : pc)) + ", " + ds.items.size() + " él.) : " + ds.sample(30));
                }
                if (ds != null) {
                    ds.release();
                }
            } catch (Throwable th) {
                if (ds != null) {
                    ds.release();
                }
            }
            safeRecycle(dr);
        }
        this.running = false;
        phase = -1;
        if (this.handler != null) {
            this.handler.removeCallbacks(this.tick);
        }
        hideOverlay();
        if (was) {
            status = "Arrêté : " + why;
            log("Tâche arrêtée : " + why);
            scheduleAutoRestart(why);
        }
    }

    private void resetTask() {
        this.turboRowOpenPending = false;
        this.turboRowOpenAt = 0L;
        this.turboRowLastClickAt = 0L;
        this.turboRowOpenAttempts = 0;
        this.turboRowPendingY = 0;
        this.turboRowPendingText = "";
        this.turboRowRecoveryTried = false;
        this.turboTaskLostAt = 0L;
        this.turboTaskRecoveryTried = false;
        this.clipStage = 0;
        this.clipFull = "";
        this.restartTries = 0;
        this.abandonSwipes = 0;
        this.cancelSearchSteps = 0;
        this.cancelLogged = false;
        this.blockLogged = false;
        this.proofNoShot = 0;
        this.ttBack = false;
        this.ttRelinks = 0;
        this.ttClickAt = 0L;
        this.ttWatchAt = 0L;
        this.igClickAt = 0L;
        this.ttFollowRetry = 0;
        this.likeTapped = false;
        this.ttMsgSince = 0L;
        this.fbFavTries = 0;
        this.fbSheetBacks = 0;
        this.fbMoreTries = 0;
        this.fbMenuClicks = 0;
        this.fbMoreAt = 0L;
        this.stabY = -1;
        this.waitBtnTicks = 0;
        this.startClickAt = 0L;
        this.nextSeenAt = 0L;
        this.abortDumped = false;
        this.intentBroken = false;
        this.intentLaunchedAt = 0L;
        if (this.shotPhase != 0 || this.pickHidden || this.xcHudHold) {
            this.pickHidden = false;
            this.xcHudHold = false;
            setOverlayHidden(false);
        }
        ttColorReset();
        this.unknownLogged = false;
        this.shotFails = 0;
        this.staleTries = 0;
        this.prNoCap = false;
        this.needProof = false;
        this.shotTaken = false;
        this.shotPhase = 0;
        this.picking = false;
        this.pickTapped = false;
        this.pickTaps = 0;
        this.pickOk = 0;
        this.sendTries = 0;
        this.addTries = 0;
        this.commentText = "";
        this.cmTyped = false;
        this.cmSent = false;
        this.xcCopied = false;
        this.xcCopyTries = 0;
        this.xcReadTries = 0;
        this.proofScrolls = 0;
        this.cmPasteTried = false;
        this.cmPasteChecked = false;
        this.xcMineClicked = false;
        this.cmSendPhase = 0;
        this.xLikeRetries = 0;
        this.xLikeBtnText = "";
        this.xcViewAt = 0L;
        this.xcDupSeen = false;
        this.xcReopened = false;
        xcResetState();
        this.cmSendTries = 0;
        this.cmTypeTries = 0;
        this.cmAt = 0L;
        this.softRetries = 0;
        this.followDone = false;
        this.igVisited = false;
        this.taskStarted = false;
        this.followClicked = false;
        this.igSubTrap = false;
        this.igSubBacks = 0;
        this.failedLink = false;
        this.waitingIg = false;
        this.linkAt = 0L;
        this.linkTries = 0;
        this.linkWait = 0;
        this.verifyTries = 0;
        this.intentTries = 0;
        this.followRetries = 0;
        this.igTicks = 0;
        this.returnTries = 0;
        this.idleTicks = 0;
        this.curKind = 0;
        this.intent = 0;
        this.linkSeenAt = 0L;
        this.sheetStuck = 0;
        this.abortTask = false;
        this.igSince = 0L;
        this.igFindScrolls = 0;
        this.igDoubleTapped = false;
        this.heartGuess = false;
        this.igFindAt = 0L;
        igHeartReset();
    }

    private static final class ToastHit {
        AccessibilityNodeInfo clk;
        AccessibilityNodeInfo node;
        Rect r;
        String t;
        boolean visible;

        private ToastHit() {
            this.r = new Rect();
            this.t = "";
        }
    }

    private List<AccessibilityNodeInfo> xcToastRoots() {
        AccessibilityNodeInfo r;
        List<AccessibilityNodeInfo> roots = new ArrayList<>();
        AccessibilityNodeInfo a = null;
        try {
            a = getRootInActiveWindow();
        } catch (Throwable th) {
        }
        if (a != null) {
            roots.add(a);
        }
        try {
            List<AccessibilityWindowInfo> ws = getWindows();
            if (ws != null) {
                for (AccessibilityWindowInfo w : ws) {
                    if (w != null && (r = w.getRoot()) != null && r != a) {
                        roots.add(r);
                    }
                }
            }
        } catch (Throwable th2) {
        }
        return roots;
    }

    private void xcToastFind(AccessibilityNodeInfo n, AccessibilityNodeInfo clkAnc, int depth, int screenH, ToastHit hit, int[] counter) {
        if (n == null || hit.node != null || depth > MAX_DEPTH) {
            return;
        }
        if (counter[0] >= MAX_NODES) {
            return;
        }
        counter[0] = counter[0] + 1;
        AccessibilityNodeInfo clk = n.isClickable() ? n : clkAnc;
        String t = Rules.norm(n.getText());
        if (t.isEmpty()) {
            t = Rules.norm(n.getContentDescription());
        }
        String t2 = t;
        if (!t2.isEmpty() && !n.isEditable()) {
            Rect b = new Rect();
            n.getBoundsInScreen(b);
            if (b.width() > 0 && b.height() > 0) {
                if (Rules.isXToastView(t2, ((float) b.centerY()) > ((float) screenH) * 0.45f)) {
                    hit.node = n;
                    hit.clk = clk;
                    hit.r.set(b);
                    hit.t = t2;
                    hit.visible = n.isVisibleToUser();
                    return;
                }
            }
        }
        int cc = n.getChildCount();
        for (int k = 0; k < cc && hit.node == null; k++) {
            AccessibilityNodeInfo c = n.getChild(k);
            if (c != null) {
                xcToastFind(c, clk, depth + 1, screenH, hit, counter);
            }
        }
    }

    private boolean xcToastFast(String why) {
        long now = SystemClock.uptimeMillis();
        int i = 0;
        if (!this.running || this.paused || !this.cmSent) {
            return false;
        }
        if (this.xcDupSeen || now - this.cmAt >= 12000 || now - this.xcViewAt <= 3000 || now - this.xcToastTryAt < 60) {
            return false;
        }
        this.xcToastTryAt = now;
        int sh = screen()[1];
        for (AccessibilityNodeInfo root : xcToastRoots()) {
            CharSequence pc = root.getPackageName();
            if (pc == null) {
                i = 0;
            } else if (Rules.isX(pc.toString())) {
                ToastHit h = new ToastHit();
                xcToastFind(root, null, 0, sh, h, new int[]{i});
                if (h.node == null) {
                    i = 0;
                } else {
                    boolean ok = false;
                    if (h.clk != null) {
                        try {
                            ok = h.clk.performAction(16);
                        } catch (Throwable th) {
                        }
                    }
                    String how = "clic d'accessibilité";
                    if (!ok && h.visible) {
                        this.cursorReady = true;
                        try {
                            ok = tapForce(h.r.centerX(), h.r.centerY());
                            this.cursorReady = false;
                            how = "tap direct";
                        } catch (Throwable th2) {
                            this.cursorReady = false;
                            throw th2;
                        }
                    }
                    if (ok) {
                        this.xcViewAt = now;
                        this.lastGestureAt = now;
                        log("X : « " + Rules.clip(h.t, 20) + " » touché aussitôt (" + why + ", " + how + ", " + (now - this.cmAt) + " ms après l'envoi)");
                        return true;
                    }
                    i = 0;
                }
            } else {
                continue;
            }
        }
        return false;
    }

    private void markAct(long timeoutMs) {
        this.actPending = true;
        this.actSig = this.lastSig;
        this.actAt = SystemClock.uptimeMillis();
        this.actTimeout = timeoutMs;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onTick() {
        long next;
        if (this.running) {
            long nowTick = SystemClock.uptimeMillis();
            if (nowTick - this.lastLicenseCheck >= 15000) {
                this.lastLicenseCheck = nowTick;
                if (this.license == null || !this.license.isActive()) {
                    stopInternal("licence expirée ou invalide");
                    return;
                }
            }
            if (this.paused) {
                this.lastProgressAt = SystemClock.uptimeMillis();
                hudRefresh(false);
                this.handler.postDelayed(this.tick, 400L);
                return;
            }
            try {
                next = step();
                this.errors = 0;
                this.errorResets = 0;
            } catch (Throwable t) {
                this.errors++;
                log("Erreur interne : " + t.getClass().getSimpleName() + " " + t.getMessage());
                if (this.errors >= 8) {
                    this.errors = 0;
                    this.errorResets++;
                    if (this.errorResets >= 6) {
                        stopInternal("trop d'erreurs internes (6 reprises)");
                        return;
                    } else {
                        log("Trop d'erreurs internes : remise à zéro de la tâche (" + this.errorResets + "/6)");
                        try {
                            resetTask();
                        } catch (Throwable th) {
                        }
                    }
                }
                next = 2000;
            }
            if (this.running) {
                long d = this.noScaleNext ? next : fast(next);
                this.noScaleNext = false;
                hudRefresh(false);
                this.handler.postDelayed(this.tick, Math.max(this.speedF >= 2.0f ? 80L : 120L, d));
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:102:0x01ce A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:103:0x01d0  */
    /* JADX WARN: Code duplicated, block: B:106:0x01d7 A[Catch: all -> 0x07e7, TRY_ENTER, TRY_LEAVE, TryCatch #2 {all -> 0x07e7, blocks: (B:63:0x011a, B:68:0x012a, B:80:0x0156, B:86:0x0171, B:99:0x01c2, B:106:0x01d7, B:118:0x01f7, B:123:0x0208, B:127:0x021b, B:131:0x0226, B:167:0x02aa, B:122:0x0202, B:85:0x0169, B:79:0x0151, B:67:0x0126), top: B:491:0x011a }] */
    /* JADX WARN: Code duplicated, block: B:117:0x01f6  */
    /* JADX WARN: Code duplicated, block: B:120:0x01fb A[Catch: all -> 0x014d, TRY_ENTER, TRY_LEAVE, TryCatch #4 {all -> 0x014d, blocks: (B:70:0x0130, B:72:0x013a, B:74:0x0140, B:83:0x0163, B:89:0x0178, B:91:0x017e, B:93:0x01ac, B:108:0x01dd, B:110:0x01e5, B:112:0x01e9, B:114:0x01ee, B:120:0x01fb, B:133:0x0230, B:141:0x0240, B:144:0x024c, B:146:0x0252, B:148:0x0256, B:150:0x025e, B:152:0x0264, B:154:0x026e, B:170:0x02b0, B:172:0x02b4, B:161:0x0295, B:163:0x029d, B:113:0x01ec, B:75:0x0145), top: B:495:0x0130 }] */
    /* JADX WARN: Code duplicated, block: B:122:0x0202 A[Catch: all -> 0x07e7, TRY_ENTER, TryCatch #2 {all -> 0x07e7, blocks: (B:63:0x011a, B:68:0x012a, B:80:0x0156, B:86:0x0171, B:99:0x01c2, B:106:0x01d7, B:118:0x01f7, B:123:0x0208, B:127:0x021b, B:131:0x0226, B:167:0x02aa, B:122:0x0202, B:85:0x0169, B:79:0x0151, B:67:0x0126), top: B:491:0x011a }] */
    /* JADX WARN: Code duplicated, block: B:125:0x0216  */
    /* JADX WARN: Code duplicated, block: B:126:0x0219  */
    /* JADX WARN: Code duplicated, block: B:129:0x0221  */
    /* JADX WARN: Code duplicated, block: B:130:0x0224  */
    /* JADX WARN: Code duplicated, block: B:137:0x0239  */
    /* JADX WARN: Code duplicated, block: B:166:0x02a9  */
    /* JADX WARN: Code duplicated, block: B:193:0x02f1  */
    /* JADX WARN: Code duplicated, block: B:196:0x02f9 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:198:0x0305 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:204:0x0334  */
    /* JADX WARN: Code duplicated, block: B:205:0x0337  */
    /* JADX WARN: Code duplicated, block: B:207:0x0350  */
    /* JADX WARN: Code duplicated, block: B:208:0x0354  */
    /* JADX WARN: Code duplicated, block: B:242:0x0447  */
    /* JADX WARN: Code duplicated, block: B:245:0x0452  */
    /* JADX WARN: Code duplicated, block: B:246:0x0454 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:248:0x045c  */
    /* JADX WARN: Code duplicated, block: B:249:0x045e A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:251:0x0466  */
    /* JADX WARN: Code duplicated, block: B:252:0x0468 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:254:0x0470  */
    /* JADX WARN: Code duplicated, block: B:255:0x0471  */
    /* JADX WARN: Code duplicated, block: B:261:0x0480  */
    /* JADX WARN: Code duplicated, block: B:262:0x0482  */
    /* JADX WARN: Code duplicated, block: B:292:0x0500  */
    /* JADX WARN: Code duplicated, block: B:304:0x0522 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:306:0x0528 A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:308:0x052e  */
    /* JADX WARN: Code duplicated, block: B:311:0x0537 A[Catch: all -> 0x07e5, TRY_ENTER, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:333:0x05cb  */
    /* JADX WARN: Code duplicated, block: B:337:0x05d9 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:338:0x05db  */
    /* JADX WARN: Code duplicated, block: B:341:0x05e4  */
    /* JADX WARN: Code duplicated, block: B:353:0x0634 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:356:0x0642  */
    /* JADX WARN: Code duplicated, block: B:359:0x064b  */
    /* JADX WARN: Code duplicated, block: B:363:0x0654 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:364:0x0656  */
    /* JADX WARN: Code duplicated, block: B:367:0x065f A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:375:0x0683 A[Catch: all -> 0x07e5, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:376:0x0699  */
    /* JADX WARN: Code duplicated, block: B:380:0x06b7 A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:382:0x06bd  */
    /* JADX WARN: Code duplicated, block: B:385:0x06c4 A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:387:0x06ca A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:389:0x06d0  */
    /* JADX WARN: Code duplicated, block: B:392:0x06d7 A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:394:0x06dd A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:396:0x06e3  */
    /* JADX WARN: Code duplicated, block: B:399:0x06ea A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:401:0x06f0 A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:403:0x06f6  */
    /* JADX WARN: Code duplicated, block: B:406:0x06fd A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:408:0x0702 A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:410:0x0708  */
    /* JADX WARN: Code duplicated, block: B:413:0x070f A[Catch: all -> 0x07e5, TRY_ENTER, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:442:0x076c A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:444:0x0776  */
    /* JADX WARN: Code duplicated, block: B:447:0x077f  */
    /* JADX WARN: Code duplicated, block: B:450:0x0785 A[Catch: all -> 0x07e5, TRY_LEAVE, TryCatch #0 {all -> 0x07e5, blocks: (B:187:0x02dd, B:188:0x02e2, B:194:0x02f2, B:196:0x02f9, B:198:0x0305, B:200:0x0316, B:202:0x031e, B:206:0x0339, B:209:0x035b, B:211:0x0361, B:213:0x0369, B:215:0x0373, B:217:0x037b, B:218:0x03c8, B:237:0x0430, B:220:0x03ce, B:225:0x03fd, B:230:0x0417, B:232:0x041d, B:243:0x0449, B:257:0x0474, B:259:0x0478, B:263:0x0483, B:264:0x0485, B:267:0x048d, B:269:0x0491, B:273:0x049f, B:275:0x04a6, B:277:0x04ac, B:279:0x04b0, B:280:0x04b3, B:282:0x04bd, B:283:0x04c0, B:287:0x04d6, B:293:0x0503, B:295:0x0509, B:297:0x0511, B:302:0x051e, B:304:0x0522, B:306:0x0528, B:311:0x0537, B:315:0x0541, B:317:0x0545, B:319:0x054a, B:321:0x0552, B:334:0x05cf, B:342:0x05e5, B:345:0x05f7, B:347:0x05fb, B:349:0x0607, B:352:0x0610, B:354:0x063c, B:353:0x0634, B:360:0x064f, B:367:0x065f, B:369:0x0663, B:371:0x0667, B:373:0x066d, B:375:0x0683, B:377:0x069b, B:378:0x06b1, B:380:0x06b7, B:385:0x06c4, B:387:0x06ca, B:392:0x06d7, B:394:0x06dd, B:399:0x06ea, B:401:0x06f0, B:406:0x06fd, B:408:0x0702, B:413:0x070f, B:415:0x0713, B:418:0x0719, B:420:0x071f, B:422:0x0723, B:423:0x072e, B:428:0x073e, B:430:0x0742, B:432:0x0746, B:433:0x074c, B:436:0x0756, B:438:0x075c, B:440:0x0766, B:442:0x076c, B:448:0x0781, B:450:0x0785, B:458:0x0799, B:464:0x07ac, B:466:0x07b0, B:468:0x07ba, B:475:0x07d8, B:325:0x0560, B:327:0x0575, B:246:0x0454, B:249:0x045e, B:252:0x0468, B:181:0x02d0), top: B:488:0x02be }] */
    /* JADX WARN: Code duplicated, block: B:453:0x078f A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:454:0x0791  */
    /* JADX WARN: Code duplicated, block: B:457:0x0798  */
    /* JADX WARN: Code duplicated, block: B:460:0x07a3  */
    /* JADX WARN: Code duplicated, block: B:463:0x07aa  */
    /* JADX WARN: Code duplicated, block: B:477:0x07de  */
    /* JADX WARN: Code duplicated, block: B:79:0x0151 A[Catch: all -> 0x07e7, TRY_ENTER, TryCatch #2 {all -> 0x07e7, blocks: (B:63:0x011a, B:68:0x012a, B:80:0x0156, B:86:0x0171, B:99:0x01c2, B:106:0x01d7, B:118:0x01f7, B:123:0x0208, B:127:0x021b, B:131:0x0226, B:167:0x02aa, B:122:0x0202, B:85:0x0169, B:79:0x0151, B:67:0x0126), top: B:491:0x011a }] */
    /* JADX WARN: Code duplicated, block: B:83:0x0163 A[Catch: all -> 0x014d, TRY_ENTER, TRY_LEAVE, TryCatch #4 {all -> 0x014d, blocks: (B:70:0x0130, B:72:0x013a, B:74:0x0140, B:83:0x0163, B:89:0x0178, B:91:0x017e, B:93:0x01ac, B:108:0x01dd, B:110:0x01e5, B:112:0x01e9, B:114:0x01ee, B:120:0x01fb, B:133:0x0230, B:141:0x0240, B:144:0x024c, B:146:0x0252, B:148:0x0256, B:150:0x025e, B:152:0x0264, B:154:0x026e, B:170:0x02b0, B:172:0x02b4, B:161:0x0295, B:163:0x029d, B:113:0x01ec, B:75:0x0145), top: B:495:0x0130 }] */
    /* JADX WARN: Code duplicated, block: B:85:0x0169 A[Catch: all -> 0x07e7, TRY_ENTER, TryCatch #2 {all -> 0x07e7, blocks: (B:63:0x011a, B:68:0x012a, B:80:0x0156, B:86:0x0171, B:99:0x01c2, B:106:0x01d7, B:118:0x01f7, B:123:0x0208, B:127:0x021b, B:131:0x0226, B:167:0x02aa, B:122:0x0202, B:85:0x0169, B:79:0x0151, B:67:0x0126), top: B:491:0x011a }] */
    private long step() throws Throwable {
        long sig;
        String pkg;
        long owr;
        boolean tabSw;
        boolean zHas;
        boolean hasT;
        boolean hasP;
        boolean z;
        boolean otherSite;
        boolean hostOk;
        boolean ours;
        boolean z2;
        boolean inBrowser;
        String str;
        boolean ours2;
        long sig2;
        boolean tabSw2;
        int scrKind;
        boolean inBrowser2;
        boolean otherSite2;
        long zr;
        String blockedNet;
        String str2;
        String str3;
        Rules.net = this.prefs.net();
        Rules.netX = this.prefs.isPr() && this.prefs.netX();
        Rules.netFb = !this.prefs.isPr() && this.prefs.netFb();
        long now = SystemClock.uptimeMillis();
        this.sitePageNow = false;
        if (this.cmSent && xcToastFast("tick")) {
            return 700L;
        }
        if (this.xcHudHold && now - this.xcHudHoldAt > 120000) {
            this.xcHudHold = false;
            setOverlayHidden(false);
            log("X : bloc flottant remis (délai de sécurité)");
        }
        if (this.gestureBusy) {
            if (now - this.gestureStartedAt <= 4000) {
                return 250L;
            }
            this.gestureBusy = false;
            this.gestureFails++;
            log("Geste sans réponse");
        }
        if (this.gestureFails >= 10) {
            this.gestureFails = 0;
            this.gestureCycles++;
            if (this.gestureCycles >= 4) {
                stopInternal("gestes refusés (vérifiez les réglages d'accessibilité)");
                return 1000L;
            }
            log("Gestes sans réponse : pause 6 s puis nouvel essai (" + this.gestureCycles + "/4)");
            return 6000L;
        }
        if (now - this.lastGestureAt < Math.max(450L, Math.round(900.0f / Math.max(1.0f, this.speedF)))) {
            return 250L;
        }
        resetMagnification(now);
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root != null) {
            try {
                root.refresh();
            } catch (Throwable th) {
            }
        }
        if (root == null) {
            this.nullRoots++;
            setStatus("Écran illisible, nouvel essai…");
            if (this.nullRoots <= 6) {
                return 1000L;
            }
            if ((this.followDone || this.failedLink || this.abortTask) && now - this.lastReturnAt > 15000) {
                return goBack();
            }
            return 1000L;
        }
        Screen s = null;
        try {
            this.nullRoots = 0;
            CharSequence pc = root.getPackageName();
            String pkg2 = pc == null ? "" : pc.toString();
            if (pkg2.equals(getPackageName()) && !TurboWebActivity.isResumed()) {
                this.lastProgressAt = now;
                setStatus("TurboPR ouvert : aucune action automatique sur cet écran");
                safeRecycle(root);
                return 800L;
            }
            if (!webOn() && !this.pr) {
                s = scan(root);
                computeDanger(s);
                sig = sigOf(pkg2, s);
                if (sig == this.lastSig) {
                    this.stableCount++;
                } else {
                    this.lastSig = sig;
                    this.stableCount = 1;
                    this.lastProgressAt = now;
                    this.stuckLevel = 0;
                }
                pkg = pkg2;
                if (this.pr) {
                }
                this.loginLogged = false;
                owr = stepOpenWith(s);
                if (owr > 0) {
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return owr;
                }
                if (Rules.isKnownBrowser(pkg) || !s.has(TAB_SW)) {
                    tabSw = false;
                } else {
                    tabSw = !s.has(this.pr ? PR_MARK : MARK);
                }
                if (this.pr) {
                    zHas = s.has(T_STRICT);
                } else {
                    zHas = s.has(T_ONLY);
                }
                hasT = zHas;
                hasP = s.has(P_ONLY);
                if (this.pr) {
                    z = hasP;
                } else {
                    z = hasT;
                }
                boolean sameSite = z;
                if (this.pr) {
                    otherSite = hasT;
                } else {
                    otherSite = hasP;
                }
                if (pkg.equals(siteHost()) || hostKindOk(pkg)) {
                    hostOk = true;
                } else {
                    hostOk = false;
                }
                if (!tabSw && sameSite && !otherSite && !pkg.equals(siteHost()) && hostOk && autoPkgOk(pkg)
                        && (!this.pr || this.prefs.browserManual() || !Rules.isKnownBrowser(pkg) || pwaPkgCached().isEmpty())) {
                    this.prefs.setBrowserPkg(pkg);
                    log("Application du site mémorisée : " + pkg);
                }
                if (tabSw || !hostOk || ((!sameSite || otherSite)
                        && (hasT || hasP || !s.has(SHARED) || !pkg.equals(siteHost())))) {
                    ours = false;
                } else {
                    ours = true;
                }
                if (this.xcHudHold && ours && this.pr) {
                    this.xcHudHold = false;
                    setOverlayHidden(false);
                    log("Retour sur PR.SOCIAL : bloc flottant remis");
                }
                if (!ours || tabSw) {
                    this.notOursSince = 0L;
                } else if (this.notOursSince == 0L) {
                    this.notOursSince = now;
                }
                if (pkg.equals(siteHost()) || ours) {
                    z2 = true;
                } else {
                    z2 = false;
                }
                inBrowser = z2;
                this.sitePageNow = inBrowser;
                if (inBrowser) {
                    str = "";
                    ours2 = ours;
                    if (this.nextSeenAt == 0) {
                        sig2 = sig;
                        tabSw2 = tabSw;
                        if (now - Math.max(this.lastProgressAt, this.lastGestureAt) > 20000) {
                            this.lastWatchdogAt = now;
                            this.actPending = false;
                            this.needDezoom = false;
                            StringBuilder sbAppend = new StringBuilder().append("Aucune action depuis 20 s : relance (");
                            if (this.pr) {
                                str3 = "nouvelle lecture";
                            } else {
                                str3 = "dézoom puis nouvelle lecture";
                            }
                            log(sbAppend.append(str3).append(")").toString());
                            pushEvent("Aucune action depuis 20 s : relance");
                        }
                    } else {
                        sig2 = sig;
                        tabSw2 = tabSw;
                    }
                } else {
                    str = "";
                    ours2 = ours;
                    sig2 = sig;
                    tabSw2 = tabSw;
                }
                if (Rules.isSocial(pkg)) {
                    scrKind = 4;
                } else {
                    scrKind = 4;
                }
                if (s.has(NEXT)) {
                    scrKind = 3;
                } else if (s.has(VERIFY)) {
                    scrKind = 2;
                } else if (s.has(START)) {
                    scrKind = 1;
                } else if (s.has(CONFIRM_CANCEL)) {
                    scrKind = 0;
                }
                if (inBrowser) {
                    if (!this.lastPkgSeen.equals(pkg)) {
                    }
                    this.lastScreenKind = scrKind;
                }
                this.lastPkgSeen = pkg;
                if (!this.needDezoom || !inBrowser || this.gestureBusy) {
                    inBrowser2 = inBrowser;
                    otherSite2 = otherSite;
                } else {
                    inBrowser2 = inBrowser;
                    otherSite2 = otherSite;
                    if (now - this.lastDezoomAt > (this.dezoomLeft >= 2 ? 2000L : 900L) && !Rules.isSocial(pkg)) {
                        if (this.dezoomLeft <= 0) {
                            this.dezoomLeft = 1;
                        }
                        this.dezoomLeft--;
                        if (this.dezoomLeft <= 0) {
                            this.needDezoom = false;
                        }
                        this.lastDezoomAt = now;
                        log("Nouvelle page : dézoom préventif (" + (this.dezoomLeft == 0 ? "dernier" : "1er") + " pincement)");
                        setStatus("Dézoom de la page…");
                        pinchIn();
                        markAct(1500L);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 1000L;
                    }
                }
                if (!Rules.isIg(pkg) && s.has(BLOCKED)) {
                    long blocked = stepInstagram(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return blocked;
                }
                if (this.actPending) {
                    if (sig2 != this.actSig) {
                        this.actPending = false;
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 250L;
                    }
                    if (this.pr && inBrowser2 && !this.gestureBusy && this.verifyWakes < 3
                            && (this.webKey.startsWith("vérifier") || this.webKey.startsWith("verifier"))
                            && now - this.actAt > ((long) this.verifyWakes * 1800L) + 1500L) {
                        this.verifyWakes++;
                        long keepAt = this.actAt;
                        long keepTimeout = this.actTimeout;
                        log("Réveil de la page après Vérifier (" + this.verifyWakes + "/3)");
                        wakePage(s);
                        markAct(Math.max(1500L, keepTimeout - (SystemClock.uptimeMillis() - keepAt)));
                        this.actAt = keepAt;
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 400L;
                    }
                    if (now - this.actAt < this.actTimeout) {
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 250L;
                    }
                    this.actPending = false;
                    log("Sans réaction, nouvel essai");
                    pushEvent("Sans réaction : nouvel essai");
                    if (!this.pr) {
                        int[] scw = screen();
                        if (this.webKey.startsWith("vérifier")) {
                            wakePage(s);
                            log("Réveil de la page (texte neutre)");
                        } else {
                            wakePage(s);
                            log("Réveil de la page (texte neutre)");
                        }
                        this.actPending = false;
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 1200L;
                    }
                }
                if (this.stableCount < 2) {
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return 250L;
                }
                if (!this.abortTask && !this.followDone && (blockedNet = appNetBlocked(pkg)) != null) {
                    this.abortTask = true;
                    StringBuilder sbAppend2 = new StringBuilder().append("Réseau / type décoché dans le menu (").append(blockedNet);
                    if (this.curKind != 0) {
                        str2 = ", type " + this.curKind;
                    } else {
                        str2 = str;
                    }
                    log(sbAppend2.append(str2).append(") : tâche abandonnée, aucune action").toString());
                    pushEvent("Décoché : tâche abandonnée");
                }
                if (Rules.isTt(pkg)) {
                    long jStepTikTok = stepTikTok(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepTikTok;
                }
                if (Rules.isX(pkg)) {
                    long jStepX = stepX(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepX;
                }
                if (Rules.isFb(pkg)) {
                    long jStepFacebook = stepFacebook(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepFacebook;
                }
                if (Rules.isIg(pkg)) {
                    long jStepInstagram = stepInstagram(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepInstagram;
                }
                if (this.shotPhase == 2) {
                    long jStepShot = stepShot();
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepShot;
                }
                if (!this.picking) {
                }
                if (this.pickHidden) {
                    this.pickHidden = false;
                    setOverlayHidden(false);
                }
                if (!ours2) {
                    long jStepElsewhere = stepElsewhere(pkg, s, otherSite2);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepElsewhere;
                }
                zr = fixZoomIfNeeded(s, now);
                if (zr > 0) {
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return zr;
                }
                this.tabScroll = 0;
                this.igBacks = 0;
                long jStepSite = stepSite(s);
                if (s != null) {
                    s.release();
                }
                safeRecycle(root);
                return jStepSite;
            }
            try {
                if (pkg2.equals(getPackageName())) {
                    s = TurboWebActivity.isResumed() ? scanWeb() : new Screen();
                } else {
                    s = scan(root);
                }
                computeDanger(s);
                sig = sigOf(pkg2, s);
                if (sig == this.lastSig) {
                    this.stableCount++;
                } else {
                    this.lastSig = sig;
                    this.stableCount = 1;
                    this.lastProgressAt = now;
                    this.stuckLevel = 0;
                }
                pkg = pkg2;
                if ((this.pr || webOn()) && isLoginScreen(s)) {
                    this.lastProgressAt = now;
                    this.lastGestureAt = now;
                    this.lastWatchdogAt = now;
                    this.actPending = false;
                    setStatus("Connectez-vous à " + this.prefs.siteName() + " : j'attends…");
                    if (!this.loginLogged) {
                        this.loginLogged = true;
                        log("Page de connexion : le robot attend");
                        pushEvent("Connexion requise : j'attends");
                    }
                    s.release();
                    safeRecycle(root);
                    return 1500L;
                }
                this.loginLogged = false;
                owr = stepOpenWith(s);
                if (owr > 0) {
                    s.release();
                    safeRecycle(root);
                    return owr;
                }
                if (webOn() && pkg.equals(getPackageName()) && TurboWebActivity.isResumed()) {
                    this.tabScroll = 0;
                    this.igBacks = 0;
                    long webStep = stepSite(s);
                    s.release();
                    safeRecycle(root);
                    return webStep;
                }
                if (Rules.isKnownBrowser(pkg) || !s.has(TAB_SW)) {
                    tabSw = false;
                } else {
                    if (s.has(this.pr ? PR_MARK : MARK)) {
                        tabSw = false;
                    } else {
                        tabSw = true;
                    }
                }
                if (this.pr) {
                    zHas = s.has(T_STRICT);
                } else {
                    zHas = s.has(T_ONLY);
                }
                hasT = zHas;
                hasP = s.has(P_ONLY);
                if (this.pr) {
                    z = hasP;
                } else {
                    z = hasT;
                }
                boolean sameSite2 = z;
                if (this.pr) {
                    otherSite = hasT;
                } else {
                    otherSite = hasP;
                }
                hostOk = pkg.equals(siteHost()) || hostKindOk(pkg);
                if (!tabSw && sameSite2 && !otherSite && !pkg.equals(siteHost()) && hostOk && autoPkgOk(pkg) && (!this.pr || this.prefs.browserManual() || !Rules.isKnownBrowser(pkg) || pwaPkgCached().isEmpty())) {
                    this.prefs.setBrowserPkg(pkg);
                    log("Application du site mémorisée : " + pkg);
                }
                ours = !tabSw && hostOk && ((sameSite2 && !otherSite) || (!hasT && !hasP && s.has(SHARED) && pkg.equals(siteHost())));
                if (this.xcHudHold && ours && this.pr) {
                    this.xcHudHold = false;
                    setOverlayHidden(false);
                    log("Retour sur PR.SOCIAL : bloc flottant remis");
                }
                try {
                    if (!ours) {
                        this.notOursSince = 0L;
                    } else {
                        try {
                            now = now;
                            if (this.notOursSince == 0) {
                                this.notOursSince = now;
                            }
                        } catch (Throwable th2) {
                            log(th2.getMessage());
                        }
                    }
                    z2 = pkg.equals(siteHost()) || ours;
                    inBrowser = z2;
                    this.sitePageNow = inBrowser;
                    str = "";
                    ours2 = ours;
                    if (inBrowser) {
                        if (this.nextSeenAt == 0) {
                            sig2 = sig;
                            tabSw2 = tabSw;
                            if (now - Math.max(this.lastProgressAt, this.lastGestureAt) > 20000 && now - this.lastWatchdogAt > 20000) {
                                this.lastWatchdogAt = now;
                                this.actPending = false;
                                this.needDezoom = false;
                                StringBuilder sbAppend3 = new StringBuilder().append("Aucune action depuis 20 s : relance (");
                                if (this.pr) {
                                    str3 = "nouvelle lecture";
                                } else {
                                    str3 = "dézoom puis nouvelle lecture";
                                }
                                log(sbAppend3.append(str3).append(")").toString());
                                pushEvent("Aucune action depuis 20 s : relance");
                            }
                        } else {
                            sig2 = sig;
                            tabSw2 = tabSw;
                        }
                    } else {
                        sig2 = sig;
                        tabSw2 = tabSw;
                    }
                    if (Rules.isSocial(pkg) || this.nextSeenAt != 0 || now - this.lastProgressAt <= 30000 || now - this.lastStuckAt <= 20000) {
                        scrKind = 4;
                    } else {
                        this.lastStuckAt = now;
                        this.stuckLevel++;
                        this.actPending = false;
                        logSample("blocage " + this.stuckLevel, s);
                        pushEvent("Écran figé : récupération " + (((this.stuckLevel - 1) % 4) + 1) + "/4");
                        scrKind = 4;
                        switch ((this.stuckLevel - 1) % 4) {
                            case 0:
                                Item tab = findTasksTab(s);
                                if (tab != null) {
                                    setStatus("Récupération : onglet Tâches");
                                    clickWeb(tab);
                                    s.release();
                                    safeRecycle(root);
                                    return 1500L;
                                }
                                break;
                            case 1:
                                setStatus("Récupération : touche Retour");
                                performGlobalAction(1);
                                markAct(1500L);
                                s.release();
                                safeRecycle(root);
                                return 1500L;
                            case 2:
                                setStatus("Récupération : réouverture de " + this.prefs.siteName());
                                launchSiteApp(siteHost());
                                s.release();
                                safeRecycle(root);
                                return 2000L;
                            default:
                                setStatus("Récupération : nouvelle tâche");
                                resetTask();
                                this.skipHandles.clear();
                                s.release();
                                safeRecycle(root);
                                return 1000L;
                        }
                    }
                    if (s.has(NEXT)) {
                        scrKind = 3;
                    } else if (s.has(VERIFY)) {
                        scrKind = 2;
                    } else if (s.has(START)) {
                        scrKind = 1;
                    } else if (s.has(CONFIRM_CANCEL)) {
                        scrKind = 0;
                    }
                    if (inBrowser && !this.pr) {
                        this.lastScreenKind = scrKind;
                    }
                    this.lastPkgSeen = pkg;
                    if (!this.needDezoom || !inBrowser || this.gestureBusy) {
                        inBrowser2 = inBrowser;
                        otherSite2 = otherSite;
                    } else {
                        inBrowser2 = true;
                        otherSite2 = otherSite;
                        if (now - this.lastDezoomAt > (this.dezoomLeft >= 2 ? 2000 : 900) && !Rules.isSocial(pkg)) {
                            if (this.dezoomLeft <= 0) {
                                this.dezoomLeft = 1;
                            }
                            this.dezoomLeft--;
                            if (this.dezoomLeft <= 0) {
                                this.needDezoom = false;
                            }
                            this.lastDezoomAt = now;
                            log("Nouvelle page : dézoom préventif (" + (this.dezoomLeft == 0 ? "dernier" : "1er") + " pincement)");
                            setStatus("Dézoom de la page…");
                            pinchIn();
                            markAct(1500L);
                            s.release();
                            safeRecycle(root);
                            return 1000L;
                        }
                    }
                    if (!Rules.isIg(pkg) && s.has(BLOCKED)) {
                        long jStepInstagram2 = stepInstagram(s);
                        s.release();
                        safeRecycle(root);
                        return jStepInstagram2;
                    }
                    if (this.actPending) {
                        if (sig2 != this.actSig) {
                            this.actPending = false;
                            s.release();
                            safeRecycle(root);
                            return 250L;
                        }
                        if (this.pr && inBrowser2 && !this.gestureBusy && this.verifyWakes < 3) {
                            if (this.webKey.startsWith("vérifier") || this.webKey.startsWith("verifier")) {
                                if (now - this.actAt > (((long) this.verifyWakes) * 1800) + 1500) {
                                    this.verifyWakes++;
                                    screen();
                                    long keepAt = this.actAt;
                                    long keepT = this.actTimeout;
                                    log("Réveil de la page après Vérifier (" + this.verifyWakes + "/3)");
                                    wakePage(s);
                                    markAct(Math.max(1500L, keepT - (SystemClock.uptimeMillis() - keepAt)));
                                    this.actAt = keepAt;
                                    if (s != null) {
                                        s.release();
                                    }
                                    safeRecycle(root);
                                    return 400L;
                                }
                            }
                        }
                        if (now - this.actAt < this.actTimeout) {
                            if (s != null) {
                                s.release();
                            }
                            safeRecycle(root);
                            return 250L;
                        }
                        this.actPending = false;
                        log("Sans réaction, nouvel essai");
                        pushEvent("Sans réaction : nouvel essai");
                        if (!this.pr && inBrowser2 && !this.gestureBusy) {
                            int[] scw2 = screen();
                            if (this.webKey.startsWith("vérifier") || this.webKey.startsWith("verifier")) {
                                wakePage(s);
                                log("Réveil de la page (texte neutre)");
                            } else {
                                swipe(scw2[0] * 0.5f, scw2[1] * 0.64f, scw2[0] * 0.5f, scw2[1] * 0.56f);
                                log("Réveil de la page (petit défilement)");
                            }
                            this.actPending = false;
                            if (s != null) {
                                s.release();
                            }
                            safeRecycle(root);
                            return 1200L;
                        }
                    }
                    if (this.stableCount < 2) {
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return 250L;
                    }
                    if (!this.abortTask && !this.followDone && (blockedNet = appNetBlocked(pkg)) != null) {
                        this.abortTask = true;
                        StringBuilder sbAppend4 = new StringBuilder().append("Réseau / type décoché dans le menu (").append(blockedNet);
                        if (this.curKind != 0) {
                            str2 = ", type " + this.curKind;
                        } else {
                            str2 = str;
                        }
                        log(sbAppend4.append(str2).append(") : tâche abandonnée, aucune action").toString());
                        pushEvent("Décoché : tâche abandonnée");
                    }
                    if (Rules.isTt(pkg)) {
                        long jStepTikTok2 = stepTikTok(s);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepTikTok2;
                    }
                    if (Rules.isX(pkg)) {
                        long jStepX2 = stepX(s);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepX2;
                    }
                    if (Rules.isFb(pkg)) {
                        long jStepFacebook2 = stepFacebook(s);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepFacebook2;
                    }
                    if (Rules.isIg(pkg)) {
                        long jStepInstagram3 = stepInstagram(s);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepInstagram3;
                    }
                    if (this.shotPhase == 2) {
                        long jStepShot2 = stepShot();
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepShot2;
                    }
                    if (this.needProof && !ours2 && looksLikePicker(pkg, s)) {
                        if (!this.pickHidden) {
                            this.pickHidden = true;
                            setOverlayHidden(true);
                            log("Sélecteur de photos : bloc flottant masqué");
                        }
                        this.sitePageNow = false;
                        long jStepPicker = stepPicker(s);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepPicker;
                    }
                    if (this.pickHidden && this.shotPhase == 0) {
                        this.pickHidden = false;
                        setOverlayHidden(false);
                    }
                    if (!ours2) {
                        long jStepElsewhere2 = stepElsewhere(pkg, s, otherSite2);
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return jStepElsewhere2;
                    }
                    zr = fixZoomIfNeeded(s, now);
                    if (zr > 0) {
                        if (s != null) {
                            s.release();
                        }
                        safeRecycle(root);
                        return zr;
                    }
                    this.tabScroll = 0;
                    this.igBacks = 0;
                    long jStepSite2 = stepSite(s);
                    if (s != null) {
                        s.release();
                    }
                    safeRecycle(root);
                    return jStepSite2;
                } catch (Throwable th3) {
                    log(th3.getMessage());
                }
            } catch (Throwable th4) {
                log(th4.getMessage());
            }
        } catch (Throwable th5) {
            log(th5.getMessage());
        }
        if (s != null) {
            s.release();
        }
        safeRecycle(root);
        return 900L;
    }

    private boolean hostKindOk(String pkg) {
        return (pkg.isEmpty() || Rules.isSocial(pkg) || pkg.equals(getPackageName()) || pkg.startsWith("com.android.systemui") || pkg.contains("launcher") || this.prefs.isBadHost(pkg)) ? false : true;
    }

    private boolean autoPkgOk(String pkg) {
        if (pkg.isEmpty() || Rules.isSocial(pkg) || pkg.equals(getPackageName()) || this.prefs.browserManual() || pkg.startsWith("com.android.systemui") || pkg.contains("launcher") || this.prefs.isBadHost(pkg)) {
            return false;
        }
        if (this.pr) {
            return !Rules.isKnownBrowser(pkg);
        }
        return Rules.isKnownBrowser(pkg);
    }

    /* JADX WARN: Code duplicated, block: B:1018:0x1495  */
    /* JADX WARN: Code duplicated, block: B:1020:0x14c1  */
    /* JADX WARN: Code duplicated, block: B:1023:0x14c8  */
    /* JADX WARN: Code duplicated, block: B:1028:0x14d3  */
    /* JADX WARN: Code duplicated, block: B:1038:0x1521  */
    /* JADX WARN: Code duplicated, block: B:1041:0x154c  */
    /* JADX WARN: Code duplicated, block: B:1043:0x1555  */
    /* JADX WARN: Code duplicated, block: B:1045:0x155a  */
    /* JADX WARN: Code duplicated, block: B:1047:0x159e  */
    /* JADX WARN: Code duplicated, block: B:1049:0x15a8  */
    /* JADX WARN: Code duplicated, block: B:1051:0x15ac  */
    /* JADX WARN: Code duplicated, block: B:1116:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:1123:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:590:0x0bd0  */
    /* JADX WARN: Code duplicated, block: B:592:0x0be0  */
    /* JADX WARN: Code duplicated, block: B:605:0x0c15  */
    /* JADX WARN: Code duplicated, block: B:607:0x0c28  */
    /* JADX WARN: Code duplicated, block: B:608:0x0c2b  */
    /* JADX WARN: Code duplicated, block: B:611:0x0c48  */
    /* JADX WARN: Code duplicated, block: B:618:0x0c7c  */
    /* JADX WARN: Code duplicated, block: B:620:0x0c80  */
    /* JADX WARN: Code duplicated, block: B:621:0x0c83  */
    /* JADX WARN: Code duplicated, block: B:624:0x0c8b  */
    /* JADX WARN: Code duplicated, block: B:626:0x0c9b  */
    /* JADX WARN: Code duplicated, block: B:629:0x0ca6  */
    /* JADX WARN: Code duplicated, block: B:631:0x0cac  */
    /* JADX WARN: Code duplicated, block: B:634:0x0cbd A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:636:0x0cc0  */
    /* JADX WARN: Code duplicated, block: B:658:0x0d15  */
    /* JADX WARN: Code duplicated, block: B:660:0x0d20  */
    /* JADX WARN: Code duplicated, block: B:662:0x0d26 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:664:0x0d29  */
    /* JADX WARN: Code duplicated, block: B:670:0x0d39  */
    /* JADX WARN: Code duplicated, block: B:729:0x0e62  */
    /* JADX WARN: Code duplicated, block: B:732:0x0e6e  */
    /* JADX WARN: Code duplicated, block: B:734:0x0e76  */
    /* JADX WARN: Code duplicated, block: B:742:0x0e97 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:750:0x0eb0 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:753:0x0eb8  */
    /* JADX WARN: Code duplicated, block: B:754:0x0ec2  */
    /* JADX WARN: Code duplicated, block: B:757:0x0ece  */
    /* JADX WARN: Code duplicated, block: B:882:0x1136  */
    /* JADX WARN: Code duplicated, block: B:884:0x114b  */
    /* JADX WARN: Code duplicated, block: B:885:0x114d  */
    /* JADX WARN: Code duplicated, block: B:891:0x1184  */
    /* JADX WARN: Code duplicated, block: B:894:0x11ae  */
    /* JADX WARN: Code duplicated, block: B:895:0x11b5  */
    /* JADX WARN: Code duplicated, block: B:909:0x11e7  */
    /* JADX WARN: Code duplicated, block: B:922:0x1240  */
    /* JADX WARN: Code duplicated, block: B:925:0x124a A[ORIG_RETURN, RETURN] */
    /* JADX WARN: Code duplicated, block: B:927:0x124d  */
    /* JADX WARN: Code duplicated, block: B:929:0x1251  */
    /* JADX WARN: Code duplicated, block: B:930:0x1254  */
    /* JADX WARN: Code duplicated, block: B:948:0x128c  */
    private boolean turboTaskDetailVisible(Screen s) {
        return s.has(SHEET) || s.has(START) || s.has(VERIFY) || s.has(NEXT) || s.has(CANCEL)
                || s.has(CONFIRM_CANCEL) || s.has(CONFIRM_REPORT) || s.has(KEEP) || s.has(UNKSHEET)
                || s.has(PR_BANNER) || s.has(CONTINUE) || s.has(LINK) || s.has(PROOF_ADD)
                || s.has(PROOF_SEND) || s.has(PROOF_ATT) || s.has(RESTART) || taskLooksRunning(s);
    }

    private Item turboRowActionTarget(Screen s, Item row) {
        int width = screen()[0];
        int tolerance = Math.max(45, row.r.height());
        Item best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Item item : s.items) {
            if (item == row || item.r.top <= 0 || item.r.centerX() <= width * 0.60f) {
                continue;
            }
            int dy = Math.abs(item.r.centerY() - row.r.centerY());
            boolean price = !item.t.isEmpty() && Rules.rewardOf(item.t) >= 0.0d;
            boolean clickableAction = item.isClk() && (item.t.isEmpty() || item.t.startsWith("faire")
                    || item.t.startsWith("commencer") || item.t.startsWith("prendre")
                    || item.t.startsWith("ouvrir") || item.t.equals("go") || item.t.equals("start"));
            if (dy <= tolerance && (price || clickableAction) && dy < bestDistance) {
                best = item;
                bestDistance = dy;
            }
        }
        return best;
    }

    private void clearTurboRowOpenPending() {
        this.turboRowOpenPending = false;
        this.turboRowOpenAt = 0L;
        this.turboRowLastClickAt = 0L;
        this.turboRowOpenAttempts = 0;
        this.turboRowPendingY = 0;
        this.turboRowPendingText = "";
        this.turboRowRecoveryTried = false;
        this.rowTries = 0;
        this.lastRowKey = "";
    }

    private long waitForTurboRowOpen(Screen s, Item visibleRow, long now) {
        long elapsed = now - this.turboRowOpenAt;
        boolean sameRowVisible = visibleRow != null && visibleRow.t.equals(this.turboRowPendingText)
                && Math.abs(visibleRow.r.centerY() - this.turboRowPendingY)
                <= Math.max(120, visibleRow.r.height() * 3);
        if (sameRowVisible && this.turboRowOpenAttempts < 3
                && now - this.turboRowLastClickAt >= 4500L) {
            Item target = visibleRow;
            if (this.turboRowOpenAttempts >= 2) {
                Item action = turboRowActionTarget(s, visibleRow);
                if (action != null) {
                    target = action;
                }
            }
            this.turboRowOpenAttempts++;
            this.turboRowLastClickAt = now;
            setStatus("TurboAbonnes : mbola eo amin'ny lisitra ilay tache, andrana "
                    + this.turboRowOpenAttempts + "/3…");
            log("TurboAbonnes : andrana fanokafana tache " + this.turboRowOpenAttempts + "/3"
                    + (target == visibleRow ? " (andalana)" : " (bokotra amin'ilay andalana)"));
            clickWeb(target);
            return 900L;
        }
        if (elapsed >= 12000L && !this.turboRowRecoveryTried) {
            this.turboRowRecoveryTried = true;
            log("TurboAbonnes : tsy mbola fantatra ny efijery taorian'ny fanokafana; miverina amin'ny Tâches");
            if (reopenTurboTaskList(s)) {
                setStatus("TurboAbonnes : averina vakina ny lisitry ny tache…");
                return 1500L;
            }
            log("TurboAbonnes : tsy nahavita namerina ny lisitry ny tache");
        }
        if (elapsed >= 45000L) {
            logSample("tache Turbo tsy nisokatra", s);
            stopInternal("tache tsy nisokatra na tsy fantatra : najanona mba tsy hitsambikina amin'ny tache hafa");
            return 1000L;
        }
        setStatus("TurboAbonnes : miandry ny efijery an'ilay tache…");
        return 500L;
    }

    private long waitForActiveTurboTask(Screen s, long now) {
        if (this.turboTaskLostAt == 0L) {
            this.turboTaskLostAt = now;
            this.turboTaskRecoveryTried = false;
            log("TurboAbonnes : tache efa natomboka fa tsy misy dingana azo antoka; tsy misafidy tache vaovao");
        }
        long elapsed = now - this.turboTaskLostAt;
        if (!turboTaskDetailVisible(s) && elapsed >= 10000L && !this.turboTaskRecoveryTried) {
            this.turboTaskRecoveryTried = true;
            log("TurboAbonnes : famerenana amin'ny pejy Tâches ho an'ilay tache mbola mandeha");
            if (reopenTurboTaskList(s)) {
                setStatus("TurboAbonnes : averina jerena ilay tache mbola mandeha…");
                return 1500L;
            }
            log("TurboAbonnes : tsy nahavita niverina tamin'ny pejy Tâches");
        }
        if (elapsed >= 45000L) {
            logSample("tache Turbo very", s);
            stopInternal("efijery an'ilay tache very : najanona mba tsy hanomboka tache hafa an-jambany");
            return 1000L;
        }
        setStatus(turboTaskDetailVisible(s)
                ? "TurboAbonnes : miandry ny dingana manaraka amin'ilay tache…"
                : "TurboAbonnes : miaro ilay tache efa natomboka, miandry efijery fantatra…");
        return 600L;
    }

    private boolean reopenTurboTaskList(Screen s) {
        if (webReady()) {
            TurboWebActivity.openTasks();
            markAct(3000L);
            log("TurboAbonnes : pejy Tâches nosokafana indray tao amin'ny WebView");
            return true;
        }
        Item tab = s == null ? null : findTasksTab(s);
        if (tab != null) {
            clickWeb(tab);
            log("TurboAbonnes : niverina tamin'ny onglet Tâches");
            return true;
        }
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("https://app.turboabonnes.com/tasks"));
            String browser = this.prefs.browserPkg();
            if (browser != null && !browser.isEmpty()) {
                intent.setPackage(browser);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            markAct(3500L);
            log("TurboAbonnes : pejy Tâches nosokafana indray tamin'ny navigateur");
            return true;
        } catch (Throwable t) {
            log("TurboAbonnes : tsy afaka manokatra ny pejy Tâches (" + t.getClass().getSimpleName() + ")");
            return false;
        }
    }

    private long stepSite(Screen s) {
        Item retry;
        Pred pred;
        Item best;
        String rowH;
        Item best2;
        Pred pred2;
        boolean headOk;
        int[] sc;
        int kk;
        String str;
        String rk;
        Item target;
        long chip;
        long since;
        Item tab;
        Item cont;
        String str2;
        String hh;
        String string;
        Item pt0;
        Item c;
        Item rs;
        Item tts;
        Item st0;
        Item pt;
        Item mb;
        Item kp;
        this.unknownTaskSince = 0L;
        this.turboUnkRounds = 0;
        this.webUnk = 0;
        this.returnTries = 0;
        this.returnCycles = 0;
        this.returnWait = 0;
        waitingIgCheck();
        long now = SystemClock.uptimeMillis();
        if (!this.pr && this.turboRowOpenPending && turboTaskDetailVisible(s)) {
            long openedAfter = Math.max(0L, now - this.turboRowOpenAt);
            log("TurboAbonnes : efijery tache fantatra taorian'ny " + openedAfter + " ms");
            clearTurboRowOpenPending();
        }
        if (!this.pr && webReady() && !this.turboTasksRouted) {
            this.turboTasksRouted = true;
            this.lastTabAt = now;
            if (!TurboWebActivity.isOnTasksPage()) {
                log("TurboAbonnes : ouverture directe de la page Tâches");
                TurboWebActivity.openTasks();
                markAct(2500L);
                return 1200L;
            }
            log("TurboAbonnes : la page Tâches est déjà ouverte, session WebView conservée");
        }
        if (this.pr) {
            trackOwnHandle(s);
        }
        Item it = s.first(CONFIRM_CANCEL);
        int i = 1;
        if (it != null && this.intent != 1 && !this.cancelConfirming && (kp = s.first(KEEP)) != null) {
            log("Annulation non voulue par le robot : « Garder la tâche »");
            clickWeb(kp);
            return this.guardBlocked ? 500L : 1200L;
        }
        if (it != null) {
            if (!this.cancelConfirming) {
                log("Confirmation d'annulation : « Oui, l'annuler »");
            }
            this.cancelConfirming = true;
            this.intent = 1;
            clickWeb(it);
            return this.guardBlocked ? 500L : 1300L;
        }
        if (this.cancelConfirming) {
            this.cancelConfirming = false;
            log("Tâche annulée (fenêtre de confirmation fermée)");
            resetTask();
            return 1000L;
        }
        Item it2 = s.first(CONFIRM_REPORT);
        if (it2 != null) {
            if (!this.reportConfirming) {
                log("Fenêtre « signaler » ouverte : confirmation « Oui, le signaler »");
            }
            this.reportConfirming = true;
            this.allowReport = true;
            try {
                clickWeb(it2);
                this.allowReport = false;
                return this.guardBlocked ? 500L : 1300L;
            } catch (Throwable th) {
                this.allowReport = false;
                throw th;
            }
        }
        if (this.reportConfirming) {
            this.reportConfirming = false;
            log("Tâche signalée (fenêtre fermée) : on passe à la suivante");
            resetTask();
            return 1000L;
        }
        if (this.cancelLogged && this.intent == 1) {
            if (s.has(NEXT) || s.has(NOTASKS) || (s.first(START) != null && !s.has(CANCEL))) {
                resetTask();
                return 1000L;
            }
            return searchCancelStep(s);
        }
        if (!this.pr && !s.has(NEXT) && !s.has(VERIFY) && s.has(SHEET)) {
            Item unsupported = null;
            for (Item candidate : s.items) {
                if (Rules.isUnsupportedTurboTaskTitle(candidate.t)) {
                    unsupported = candidate;
                    break;
                }
            }
            if (unsupported != null) {
                if (!this.unknownLogged) {
                    this.unknownLogged = true;
                    log("Tâche Turbo non prise en charge : annulation (« " + Rules.clip(unsupported.raw, 32) + " »)");
                    pushEvent("Tâche non prise en charge : annulée");
                }
                if (s.first(START) != null) {
                    this.prefs.statAdd(5);
                    resetTask();
                    closeSheet(s);
                    return 1200L;
                }
                return abandonTask(s, "tâche Turbo non prise en charge");
            }
        }
        Item it3 = s.first(NEXT);
        String str3 = "";
        if (it3 != null) {
            boolean placesTaken = false;
            Iterator<Item> it4 = s.items.iterator();
            while (it4.hasNext()) {
                if (it4.next().t.startsWith("toutes les places sont prises")) {
                    placesTaken = true;
                    break;
                }
            }
            if (!this.nextCounted && placesTaken) {
                this.nextCounted = true;
                log("« Toutes les places sont prises » : tâche non comptée, on passe à la suivante");
            }
            if (!this.nextCounted) {
                this.nextCounted = true;
                this.prefs.addDone();
                this.prefs.statDone(this.curKind);
                if (this.rewardPending > 0.0d) {
                    this.prefs.statEarn(this.rewardPending);
                    this.rewardPending = 0.0d;
                }
                sessionDone++;
                this.lastCountAt = now;
                log("Tâche validée (" + this.prefs.doneToday() + " aujourd'hui)");
            }
            int cap = this.prefs.maxPerDay();
            if (cap <= 0 || this.prefs.doneToday() < cap) {
                setPhase(4);
                if (this.nextSeenAt == 0) {
                    this.nextSeenAt = now;
                }
                long nw = nextWaitMs();
                if (now - this.nextSeenAt < nw) {
                    setStatus(this.pr ? "En vérification côté PR.SOCIAL, tâche suivante…" : "Vérification validée, attente avant la tâche suivante…");
                    return 500L;
                }
                setStatus("Tâche suivante…");
                clickWeb(it3);
                if (!this.guardBlocked) {
                    this.nextSeenAt = 0L;
                    resetTask();
                    this.taskHandle = "";
                    return gapAfterTask();
                }
                return 500L;
            }
            stopInternal("limite quotidienne atteinte (" + cap + ")");
            return 1000L;
        }
        this.nextSeenAt = 0L;
        this.nextCounted = false;
        if (this.pr) {
            Item oo = s.first(OPEN_OTHER);
            if (oo != null) {
                if (!this.otherLogged) {
                    this.otherLogged = true;
                    log("Autre tâche en cours : « Ouvrir l'autre tâche » pour la terminer");
                    pushEvent("Reprise de la tâche en cours");
                }
                setStatus("Reprise de l'autre tâche en cours…");
                clickWeb(oo);
                return 1500L;
            }
            this.otherLogged = false;
            if (s.has(HAVE_TAKEN) && (mb = s.first(OPEN_MY)) != null) {
                String hk = !this.taskHandle.isEmpty() ? this.taskHandle : this.rowKeyL;
                if (!hk.isEmpty()) {
                    this.skipHandles.add(hk);
                }
                log("Tâche déjà prise : « Ouvrir Mes tâches »");
                setStatus("Tâche déjà prise : Mes tâches…");
                resetTask();
                clickWeb(mb);
                return 1500L;
            }
        }
        if (this.pr && prSheetUnknown(s)) {
            String uk = !this.taskHandle.isEmpty() ? this.taskHandle : this.rowKeyL;
            if (!uk.isEmpty()) {
                this.skipHandles.add(uk);
            }
            if (s.first(START) != null) {
                log("Tâche inconnue : rejetée (fenêtre fermée), recherche d'une autre tâche");
                pushEvent("Tâche inconnue : rejetée");
                this.prefs.statAdd(5);
                resetTask();
                closeSheet(s);
                this.prRefreshPending = true;
                return 1200L;
            }
            if (!this.unknownLogged) {
                this.unknownLogged = true;
                log("Tâche inconnue en cours : annulation (« Annuler la tâche »)");
                pushEvent("Tâche inconnue : annulée");
            }
            return abandonTask(s, "tâche inconnue");
        }
        if (this.pr && s.first(START) == null && (pt = prSheetTitle(s)) != null && prForeignTitle(pt.t)) {
            String fk = prSheetHandle(s);
            if (!fk.isEmpty()) {
                this.skipHandles.add(fk);
            }
            if (!this.unknownLogged) {
                this.unknownLogged = true;
                log("Tâche d'un réseau non coché / désactivé : annulation (« " + Rules.clip(pt.raw, 28) + " »)");
                pushEvent("Tâche non prise en charge : annulée");
            }
            return abandonTask(s, "tâche non prise en charge");
        }
        if (this.pr && s.first(START) != null && (st0 = prSheetTitleStrict(s)) != null && prForeignTitle(st0.t)) {
            String fk0 = prSheetHandle(s);
            if (!fk0.isEmpty()) {
                this.skipHandles.add(fk0);
            }
            log("Tâche d'un type / réseau décoché : jamais commencée, fermeture (« " + Rules.clip(st0.raw, 28) + " »)");
            pushEvent("Type décoché : tâche ignorée");
            this.prefs.statAdd(5);
            resetTask();
            closeSheet(s);
            this.prRefreshPending = true;
            return 1200L;
        }
        if (!this.pr && (tts = turboSheetTitle(s)) != null) {
            String tn = Rules.rowNet(tts.t);
            int tk = Rules.rowKind(tts.t);
            if (!netAllows(tn) || !kindAllows(tn, tk)) {
                if (s.first(START) != null) {
                    log("Tâche d'un type / réseau décoché : jamais commencée, fermeture (« " + Rules.clip(tts.raw, 28) + " »)");
                    pushEvent("Type décoché : tâche ignorée");
                    this.prefs.statAdd(5);
                    resetTask();
                    closeSheet(s);
                    return 1200L;
                }
                if (!this.unknownLogged) {
                    this.unknownLogged = true;
                    log("Tâche d'un type / réseau décoché en cours : annulation (« Annuler la tâche », « " + Rules.clip(tts.raw, 28) + " »)");
                    pushEvent("Type décoché : tâche annulée");
                }
                return abandonTask(s, "type décoché");
            }
        }
        if (s.first(START) == null && s.first(PROOF_ADD) != null && sheetIsTtLike(s)) {
            this.ttLikeBlockUntil = SystemClock.uptimeMillis() + 600000;
            log("J'aime TikTok : capture d'écran demandée → tâche annulée (les J'aime TikTok avec capture sont ignorés 10 min)");
            pushEvent("J'aime TikTok : capture demandée, annulée");
            return abandonTask(s, "J'aime TikTok : capture d'écran demandée");
        }
        if (this.pr) {
            if (s.first(START) != null) {
                this.prNoCap = s.has(PR_NOCAP);
            } else if (s.has(PR_NOCAP)) {
                if (!this.prNoCap) {
                    log("PR.SOCIAL : « Aucune capture d'écran n'est nécessaire » : pas de preuve par capture");
                }
                this.prNoCap = true;
            }
        }
        if (s.first(START) == null && (!this.pr || !this.prNoCap)) {
            Item pAdd = bestProofAdd(s);
            Item pSend = s.first(PROOF_SEND);
            Item pAtt = s.first(PROOF_ATT);
            if (pAtt == null && pSend != null) {
                for (Item x : s.items) {
                    if (!x.t.isEmpty() && !x.edit && Rules.isProofFileHint(x.t) && x.r.top > 0) {
                        pAtt = x;
                        break;
                    }
                }
            }
            if (pAdd != null || pSend != null || pAtt != null) {
                return stepProof(s, pAdd, pSend, pAtt);
            }
        }
        if (s.first(START) == null && (rs = s.first(RESTART)) != null) {
            this.restartTries++;
            if (this.restartTries > 3) {
                return abandonTask(s, "tâche inactive après 3 « Recommencer »");
            }
            setStatus("Tâche inactive : « Recommencer » (essai " + this.restartTries + "/3)");
            log("Tâche inactive : « Recommencer » (" + this.restartTries + "/3)");
            pushEvent("Recommencer la tâche");
            softReset();
            clickWeb(rs);
            if (this.guardBlocked) {
                this.restartTries--;
                return 500L;
            }
            markAct(3000L);
            return 1200L;
        }
        Item it5 = s.first(VERIFY);
        if (it5 != null) {
            this.startClickAt = 0L;
            this.idleTicks = 0;
            this.noRowTicks = 0;
            if (this.ttBack) {
                this.ttBack = false;
                this.followClicked = false;
                this.intentTries = 0;
                this.intentBroken = false;
                this.intentLaunchedAt = 0L;
                this.igSince = 0L;
                this.ttWatchAt = 0L;
                this.igFindScrolls = 0;
                this.igDoubleTapped = false;
                this.heartGuess = false;
                this.igFindAt = 0L;
                igHeartReset();
                this.igTicks = 0;
                this.linkTries = 0;
                this.linkWait = 0;
                this.waitingIg = false;
                this.stabY = -1;
                log("TikTok : réouverture du lien (1 seule fois)");
            }
            int k = Rules.verifyKind(it5.t);
            if (k == 0) {
                k = s.kind();
            }
            if (k != 0) {
                this.curKind = k;
            }
            if (s.has(OTHER_LINK) && !s.has(LINK)) {
                this.prefs.statAdd(5);
                return hardCancel(s, "autre réseau (TikTok, YouTube…) : non pris en charge");
            }
            if (this.curKind == 0) {
                return cancelTask(s, "tâche inconnue");
            }
            if (this.abortTask) {
                return cancelTask(s, "Instagram n'a pas répondu");
            }
            grabReward(s);
            if (this.pr && s.has(LIKES_HIDDEN) && !this.ttLikesHidden) {
                this.ttLikesHidden = true;
                log("PR.SOCIAL : vos J'aime TikTok sont masqués (Profil → Paramètres → Confidentialité → Vidéos aimées → Tout le monde)");
                pushEvent("J'aime TikTok masqués");
            }
            if (!this.followDone && Rules.isRecheck(it5.t) && !s.has(LINK)) {
                this.verifyTries++;
                if (this.verifyTries > (this.ttLikesHidden ? 2 : 3)) {
                    return abandonTask(s, this.ttLikesHidden ? "J'aime TikTok masqués : vérification impossible" : "vérification sans résultat après 3 essais");
                }
                setStatus("Revérifier (essai " + this.verifyTries + "/3)");
                this.verifyWakes = 0;
                clickWeb(it5);
                if (this.guardBlocked) {
                    this.verifyTries--;
                    return 500L;
                }
                markAct(8000L);
                return 500L;
            }
            if (this.followDone && !this.igVisited) {
                this.followDone = false;
                log("Vérifier ignoré : Instagram pas encore ouvert pour cette tâche");
            }
            if (this.followDone) {
                setPhase(3);
                if (s.has(TOOFAST)) {
                    long tn2 = SystemClock.uptimeMillis();
                    if (this.tooFastAt == 0) {
                        this.tooFastAt = tn2;
                    }
                    if (tn2 - this.tooFastAt < 6500) {
                        setStatus("« Un peu trop vite » : attente avant de revérifier…");
                        return 600L;
                    }
                    this.tooFastAt = 0L;
                }
                if (this.prefs.testMode()) {
                    stopInternal("mode test : prêt à vérifier, rien envoyé");
                    return 1000L;
                }
                this.verifyTries++;
                if (this.verifyTries > 3) {
                    return abandonTask(s, this.ttLikesHidden ? "J'aime TikTok masqués : vérification impossible" : "vérification sans résultat après 3 essais");
                }
                setStatus("Vérification… (essai " + this.verifyTries + "/3)");
                this.verifyWakes = 0;
                clickWeb(it5);
                if (this.guardBlocked) {
                    this.verifyTries--;
                    return 500L;
                }
                markAct(8000L);
                return 500L;
            }
            return openLink(s);
        }
        long now2 = now;
        if (this.intent == 1 && (c = s.first(CANCEL)) != null) {
            clickWeb(c);
            return 1000L;
        }
        Item it6 = s.first(START);
        Item it7 = (it6 == null && this.pr) ? bareStart(s) : it6;
        if (it7 != null) {
            if (!this.pr || (pt0 = prSheetTitle(s)) == null || !prForeignTitle(pt0.t)) {
                this.idleTicks = 0;
                this.noRowTicks = 0;
                int k2 = s.kind();
                if (k2 != 0) {
                    this.curKind = k2;
                }
                if (this.pr && k2 == 0 && prSheetIsXComment(s)) {
                    this.curKind = 3;
                    if (!this.prefs.testMode()) {
                        log("« Commenter sur X » : tâche prise (copier, répondre, capture)");
                    }
                }
                if (this.pr && k2 == 0 && s.has(PR_COMMENT) && this.curKind != 3) {
                    String ck = prSheetHandle(s);
                    if (ck.isEmpty()) {
                        ck = !this.taskHandle.isEmpty() ? this.taskHandle : this.rowKeyL;
                    }
                    if (!ck.isEmpty()) {
                        this.skipHandles.add(ck);
                    }
                    log("Tâche « Commentaire » PR.SOCIAL ignorée : fermeture (X)");
                    this.prefs.statAdd(5);
                    setStatus("Commentaire PR.SOCIAL : fermeture");
                    resetTask();
                    closeSheet(s);
                    return 1200L;
                }
                if (!this.pr && this.curKind == 3 && !this.prefs.commentsOn()) {
                    log("Tâche « Commenter » ignorée : aucun commentaire dans les réglages");
                    this.prefs.statAdd(5);
                    resetTask();
                    closeSheet(s);
                    return 1200L;
                }
                if (this.pr && this.curKind == 0) {
                    this.curKind = 1;
                }
                if (s.has(WAITBTN)) {
                    int i2 = this.waitBtnTicks;
                    this.waitBtnTicks = i2 + 1;
                    if (i2 < 60) {
                        setStatus(this.pr ? "PR.SOCIAL : le bouton Commencer s'active…" : "« Take a breath » : j'attends que Commencer s'active…");
                        this.startClickAt = 0L;
                        this.webStartAt = 0L;
                        this.actPending = false;
                        return 450L;
                    }
                }
                if (this.curKind == 0) {
                    log("Tâche inconnue ignorée");
                    this.prefs.statAdd(5);
                    resetTask();
                    closeSheet(s);
                    return 1200L;
                }
                int cap2 = this.prefs.maxPerDay();
                if (cap2 > 0 && this.prefs.doneToday() >= cap2) {
                    stopInternal("limite quotidienne atteinte (" + cap2 + ")");
                    return 1000L;
                }
                grabReward(s);
                if (this.pr) {
                    String h = prSheetHandle(s);
                    if (!h.isEmpty()) {
                        this.taskHandle = h;
                    }
                    String stKey = !this.taskHandle.isEmpty() ? this.taskHandle : this.rowKeyL;
                    if (!stKey.isEmpty()) {
                        if (stKey.equals(this.lastStartKey)) {
                            this.startTries++;
                        } else {
                            this.lastStartKey = stKey;
                            this.startTries = 1;
                        }
                        if (this.startTries > 6) {
                            this.skipHandles.add(stKey);
                            log("« Commencer » sans effet sur " + stKey + " : tâche ignorée");
                            pushEvent(stKey + " indisponible : ignorée");
                            this.startTries = 0;
                            this.lastStartKey = "";
                            this.prRefreshPending = true;
                            resetTask();
                            closeSheet(s);
                            return 1200L;
                        }
                    }
                }
                if (!this.pr && webReady()) {
                    long since2 = this.webStartAt > 0 ? SystemClock.uptimeMillis() - this.webStartAt : Long.MAX_VALUE;
                    if (since2 < 3500) {
                        setStatus("Attente de la fenêtre « En cours »…");
                        this.actPending = false;
                        return 700L;
                    }
                    if (since2 < 8000) {
                        this.webStartTries++;
                        if (this.webStartTries > 6) {
                            log("« Commencer » sans effet après 6 essais : tâche ignorée (non annulée)");
                            pushEvent("Commencer sans effet : tâche ignorée");
                            this.prefs.statAdd(5);
                            this.webStartTries = 0;
                            this.webStartAt = 0L;
                            resetTask();
                            closeSheet(s);
                            return 1500L;
                        }
                    } else {
                        this.webStartTries = 0;
                    }
                }
                if (!this.pr && !webReady()) {
                    long tnow = SystemClock.uptimeMillis();
                    if (this.startClickAt > 0 && tnow - this.startClickAt < 60000) {
                        long el = tnow - this.startClickAt;
                        if (el >= 9000 && this.startRetry < 2) {
                            this.startRetry++;
                            this.startClickAt = tnow - 9000;
                            log("« Commencer » encore affiché : essai " + this.startRetry + "/2 (accessibilité seulement)");
                            boolean okc = false;
                            if (it7.clk != null && stillThere(it7)) {
                                try {
                                    okc = it7.clk.performAction(16);
                                } catch (Throwable th2) {
                                }
                            }
                            markAct(5000L);
                            return okc ? 1500L : 1200L;
                        }
                        if (!this.gestureBusy && el > 2500) {
                            int[] sw = screen();
                            swipe(sw[0] * 0.5f, 0.64f * sw[1], sw[0] * 0.5f, sw[1] * 0.56f);
                            log("Attente de la fenêtre « En cours » (réveil de la page)");
                        }
                        this.actPending = false;
                        setStatus("Attente de la fenêtre « En cours »…");
                        return 1500L;
                    }
                }
                int keep = this.curKind;
                resetTask();
                this.curKind = keep;
                if (this.curKind == Rules.KIND_TIKTOK_WATCH) {
                    this.needProof = true;
                    log("TikTok : tâche de visionnage, capture d'écran requise");
                }
                if (!this.pr) {
                    this.startClickAt = SystemClock.uptimeMillis();
                    this.startRetry = 0;
                    this.webStartAt = this.startClickAt;
                }
                setPhase(1);
                if (this.pr) {
                    StringBuilder sbAppend = new StringBuilder().append("Commencer");
                    if (!this.taskHandle.isEmpty()) {
                        str3 = " : @" + this.taskHandle;
                    }
                    string = sbAppend.append(str3).toString();
                } else {
                    string = this.curKind == Rules.KIND_TIKTOK_WATCH
                            ? "Début d'une tâche « Regarder »…"
                            : this.curKind == 2 ? "Début d'une tâche « Liker »…" : "Début d'une tâche « S'abonner »…";
                }
                setStatus(string);
                this.taskStarted = true;
                this.startWakes = 0;
                clickWeb(it7);
                if (this.pr && this.guardBlocked && this.startTries > 0) {
                    this.startTries--;
                }
                return this.pr ? 600L : 1100L;
            }
            String fk1 = prSheetHandle(s);
            if (!fk1.isEmpty()) {
                this.skipHandles.add(fk1);
            }
            log("Tâche d'un type / réseau décoché : jamais commencée, fermeture (« " + Rules.clip(pt0.raw, 28) + " »)");
            pushEvent("Type décoché : tâche ignorée");
            this.prefs.statAdd(5);
            resetTask();
            closeSheet(s);
            return 1200L;
        }
        if (s.has(PR_BANNER) && !s.has(START) && !s.has(PR_SHEET)) {
            if (this.pr || (!s.has(VERIFY) && !s.has(NEXT))) {
                Item cont2 = s.first(CONTINUE);
                if (cont2 == null) {
                    for (Item x2 : s.items) {
                        if (!x2.t.isEmpty() && !x2.edit && x2.t.startsWith("continuer")) {
                            cont2 = x2;
                            break;
                        }
                    }
                }
                if (cont2 != null) {
                    this.idleTicks = 0;
                    this.noRowTicks = 0;
                    setPhase((this.followDone && this.igVisited) ? 3 : 1);
                    setStatus("Retour : « Continuer » la tâche en cours");
                    if (!this.bannerLogged) {
                        this.bannerLogged = true;
                        log("Bandeau « Tâche en cours » : « Continuer »");
                        pushEvent("Continuer la tâche en cours");
                    }
                    clickWeb(cont2);
                    return 1100L;
                }
                Item ban = s.first(PR_BANNER);
                if (ban != null && ban.r.top > 0 && now2 - this.lastBannerTapAt > 2500) {
                    this.lastBannerTapAt = now2;
                    int[] scb = screen();
                    log("Bandeau « Tâche en cours » : « Continuer » touché par position");
                    setStatus("Page actualisée : « Continuer » la tâche en cours");
                    tap(scb[0] * 0.83f, ban.r.centerY());
                    markAct(1500L);
                    return 1200L;
                }
                now2 = now2;
            }
            if (s.has(UNKSHEET) && s.kind() == 0) {
                Item c2 = s.first(CANCEL);
                if (c2 == null) {
                    this.unkScrolls++;
                    int[] sc2 = screen();
                    setStatus("Tâche inconnue : recherche du bouton Annuler (défilement)…");
                    if (this.unkScrolls <= 10) {
                        swipe(sc2[0] * 0.62f, sc2[1] * 0.86f, sc2[0] * 0.62f, sc2[1] * 0.42f);
                    } else if (this.unkScrolls <= 14) {
                        swipe(sc2[0] * 0.62f, sc2[1] * 0.4f, sc2[0] * 0.62f, sc2[1] * 0.8f);
                    } else {
                        this.unkScrolls = 0;
                    }
                    return 900L;
                }
                if (this.intent != 1) {
                    log("Tâche inconnue en cours (story/profil) : annulation");
                }
                this.intent = 1;
                this.unkScrolls = 0;
                clickWeb(c2);
                return 1000L;
            }
            this.unkScrolls = 0;
            if (s.has(LOGOUT)) {
                setStatus("Menu ouvert : fermeture…");
                performGlobalAction(1);
                markAct(1500L);
                return 1300L;
            }
            retry = s.first(RETRY);
            if (retry != null) {
                StringBuilder sbAppend2 = new StringBuilder().append("« ");
                if (retry.raw.isEmpty()) {
                    str2 = retry.t;
                } else {
                    str2 = retry.raw;
                }
                setStatus(sbAppend2.append(Rules.clip(str2, 28)).append(" »").toString());
                if (this.pr) {
                    hh = prSheetHandle(s);
                    if (!hh.isEmpty() && this.skipHandles.add(hh)) {
                        pushEvent("@" + hh + " déjà envoyée : ignorée");
                    }
                }
                clickWeb(retry);
                return 1500L;
            }
            if (this.pr) {
                pred = PR_SHEET;
            } else {
                pred = SHEET;
            }
            if (s.has(pred)) {
                this.sheetStuck++;
                setStatus("Fenêtre de tâche en cours de chargement…");
                if (this.sheetStuck == 20) {
                    logSample("fenêtre", s);
                }
                if (this.sheetStuck > 60) {
                    if (this.sheetStuck == 61) {
                        log("Fenêtre de tâche sans action possible depuis 25 s : annulation");
                        pushEvent("Fenêtre bloquée : tâche annulée");
                    }
                    return hardCancel(s, "fenêtre de tâche illisible ou bloquée");
                }
                return 400L;
            }
            this.sheetStuck = 0;
            if (s.has(PR_BANNER) && ((this.pr || (!s.has(VERIFY) && !s.has(NEXT) && !s.has(START))) && (cont = s.first(CONTINUE)) != null)) {
                this.idleTicks = 0;
                this.noRowTicks = 0;
                if (this.followDone && this.igVisited) {
                    i = 3;
                }
                setPhase(i);
                setStatus("Page actualisée : « Continuer » la tâche en cours");
                clickWeb(cont);
                return 1100L;
            }
            if (s.has(HISTORY)) {
                tab = findTasksTab(s);
                setStatus("Page historique : retour à l'onglet Tâches…");
                if (tab != null && now2 - this.lastTabAt > 3000) {
                    this.lastTabAt = now2;
                    clickWeb(tab);
                    return 1500L;
                }
                return 1500L;
            }
            if (this.followDone || !this.igVisited || s.has(PR_BANNER)) {
                this.awaitBannerSince = 0L;
                this.awaitScrolls = 0;
            }
            if (this.pr && this.followDone && this.igVisited && !s.has(PR_BANNER) && !s.has(NOTASKS) && !s.has(VERIFY) && !s.has(RESTART) && !s.has(NEXT) && !s.has(START)) {
                if (this.awaitBannerSince == 0) {
                    this.awaitBannerSince = now2;
                }
                long since3 = now2 - this.awaitBannerSince;
                if (since3 < 1500) {
                    setStatus("Retour : recherche de « Continuer »…");
                    return 500L;
                }
                if (since3 > 90000) {
                    log("Bandeau « Continuer » introuvable depuis 90 s : tâche abandonnée côté robot");
                    pushEvent("Bandeau introuvable : tâche ignorée");
                    this.awaitBannerSince = 0L;
                    this.awaitScrolls = 0;
                    resetTask();
                    return 800L;
                }
                if (since3 > 40000 && webReady() && now2 - this.lastRefreshAt > 25000) {
                    this.lastRefreshAt = now2;
                    log("Bandeau « Continuer » introuvable : rechargement de la page Tâches");
                    TurboWebActivity.openTasks();
                    markAct(3000L);
                    return 3000L;
                }
                int[] scw = screen();
                int i3 = this.awaitScrolls;
                this.awaitScrolls = i3 + 1;
                int cyc = i3 % 14;
                if (cyc < 7) {
                    setStatus("Retour : défilement vers le haut pour trouver « Continuer »…");
                    swipe(scw[0] * 0.5f, scw[1] * 0.36f, scw[0] * 0.5f, scw[1] * 0.8f);
                } else {
                    setStatus("Retour : défilement vers le bas pour trouver « Continuer »…");
                    swipe(scw[0] * 0.5f, scw[1] * 0.78f, scw[0] * 0.5f, scw[1] * 0.34f);
                }
                return 900L;
            }
            if (this.pr && this.followDone && this.igVisited && !s.has(PR_BANNER) && !s.has(NOTASKS) && !s.has(VERIFY) && !s.has(RESTART)) {
                if (this.awaitBannerSince == 0) {
                    this.awaitBannerSince = now2;
                }
                since = now2 - this.awaitBannerSince;
                if (since < 8000) {
                    setStatus("Retour : attente du bandeau « Tâche en cours »…");
                    return 600L;
                }
                if (since >= 30000 && now2 - this.lastRefreshAt > 9000) {
                    this.lastRefreshAt = now2;
                    log("Bandeau « Tâche en cours » absent : actualisation");
                    prRefresh();
                    return 2500L;
                }
                if (since < 30000) {
                    return 800L;
                }
            }
            if (this.pr && s.has(PR_HEAD)) {
                chip = prChipStep(s, now2);
                if (chip > 0) {
                    return chip;
                }
            }
            best = null;
            if (this.pr) {
                Item best3 = prBestRow(s);
                String rowH2 = this.rowHandle;
                rowH = rowH2;
                best2 = best3;
            } else {
                for (Item x3 : s.items) {
                    int rowKind = Rules.rowKind(x3.t);
                    String rowNet = Rules.rowNet(x3.t);
                    if (x3.r.top > 0 && rowKind != 0 && netAllows(rowNet) && kindAllows(rowNet, rowKind)
                            && (this.plainBlockUntil <= now2 || rowKind != this.plainBlockKind
                            || x3.t.contains("instagram") || x3.t.contains("tiktok") || x3.t.contains("facebook"))
                            && (this.ttLikeBlockUntil <= SystemClock.uptimeMillis()
                            || rowKind != 2 || !"tt".equals(rowNet)) && rowIsInstagram(s, x3)) {
                        if (best == null || x3.r.top < best.r.top) {
                            best = x3;
                        }
                    }
                }
                rowH = "";
                best2 = best;
            }
            if (this.pr && this.prRefreshPending && !s.has(PR_SHEET)) {
                this.prRefreshPending = false;
                log("PR.SOCIAL : actualisation après rejet d'une tâche");
                prRefresh();
                return 2500L;
            }
            if (!this.pr && this.taskStarted && best2 != null && !turboTaskDetailVisible(s)) {
                log("TurboAbonnes : niverina amin'ny lisitra ilay tache tsy voamarina; diovina ny state taloha");
                pushEvent("Tache tsy voamarina : tohizana amin'ny lisitra");
                resetTask();
            }
            if (!this.pr && this.turboRowOpenPending) {
                return waitForTurboRowOpen(s, best2, now2);
            }
            if (!this.pr && this.taskStarted) {
                return waitForActiveTurboTask(s, now2);
            }
            if (!this.pr && best2 == null && !s.has(NOTASKS)
                    && (s.has(T_HEAD) || s.has(T_LISTX))) {
                logSample("lisitra Turbo tsy nahafantarana tache", s);
            }
            if (!this.pr && best2 == null && (s.has(T_HEAD) || s.has(T_LISTX) || s.has(PR_PAGEINFO))
                    && !s.has(NOTASKS) && now2 - this.lastRefreshAt > 9000 && this.idleTicks >= 2) {
                this.lastRefreshAt = now2;
                log("TurboAbonnes : aucune tâche utilisable visible, actualisation");
                prRefresh();
                return 2500L;
            }
            if (this.pr && best2 == null && !this.skipHandles.isEmpty() && now2 - this.lastSkipClearAt > 8000 && !s.has(NOTASKS)) {
                this.lastSkipClearAt = now2;
                this.skipHandles.clear();
                best2 = prBestRow(s);
                rowH = this.rowHandle;
            }
            if (best2 == null && s.has(NOTASKS)) {
                this.idleTicks = 0;
                this.noRowTicks = 0;
                this.lastProgressAt = now2;
                this.actPending = false;
                if (this.noTaskSince == 0) {
                    this.noTaskSince = now2;
                }
                if (!this.noTaskNotified && now2 - this.noTaskSince > 600000) {
                    this.noTaskNotified = true;
                    notifyAlert("TurboPR : pas de tâche", "Aucune tâche disponible depuis 10 min sur " + this.prefs.siteName() + ". Le robot attend.");
                }
                setStatus("Aucune tâche pour le moment : en attente…");
                if (now2 - this.lastBtnRefreshAt > 20000) {
                    for (Item x4 : s.items) {
                        if (!x4.edit && !x4.t.isEmpty() && x4.r.top > 0 && (x4.t.equals("actualiser") || x4.t.equals("rafraîchir") || x4.t.equals("rafraichir") || x4.t.equals("recharger") || x4.t.equals("refresh") || x4.t.equals("actualiser la page"))) {
                            this.lastBtnRefreshAt = now2;
                            log("Page vide : bouton « " + Rules.clip(x4.t, 20) + " »");
                            clickWeb(x4);
                            return 2500L;
                        }
                    }
                }
                if (now2 - this.lastRefreshAt > 120000) {
                    this.lastRefreshAt = now2;
                    int[] scr = screen();
                    swipe(scr[0] * 0.5f, scr[1] * 0.38f, scr[0] * 0.5f, scr[1] * 0.74f);
                    return 3000L;
                }
                return 5000L;
            }
            if (best2 != null) {
                this.noTaskSince = 0L;
                this.noTaskNotified = false;
                this.idleTicks = 0;
                this.noRowTicks = 0;
                pgReset();
                if (this.pr) {
                    kk = 1;
                } else {
                    kk = Rules.rowKind(best2.t);
                }
                resetTask();
                this.curKind = kk;
                this.curNet = Rules.rowNet(best2.t);
                this.taskHandle = rowH;
                setPhase(0);
                if (this.pr || rowH.isEmpty()) {
                    str = "Ouverture d'une tâche…";
                } else {
                    str = "Ouverture de la tâche @" + rowH;
                }
                setStatus(str);
                rk = best2.t + "@" + best2.r.top;
                if (rk.equals(this.lastRowKey)) {
                    this.rowTries++;
                } else {
                    this.lastRowKey = rk;
                    this.rowTries = 1;
                }
                target = best2;
                if (!this.pr) {
                    Item actionTarget = turboRowActionTarget(s, best2);
                    if (actionTarget != null) {
                        target = actionTarget;
                        log("TurboAbonnes : clic sur l'action à droite de la ligne");
                    }
                }
                if (!this.pr && this.rowTries >= 3 && target == best2) {
                        this.rowTries = 0;
                        this.lastRowKey = "";
                        log("La tâche ne s'ouvre pas : actualisation de la page");
                        prRefresh();
                        return 2500L;
                }
                if (!this.pr) {
                    this.turboRowOpenPending = true;
                    this.turboRowOpenAt = now2;
                    this.turboRowLastClickAt = now2;
                    this.turboRowOpenAttempts = 1;
                    this.turboRowPendingText = best2.t;
                    this.turboRowPendingY = best2.r.centerY();
                    this.turboRowRecoveryTried = false;
                    log("TurboAbonnes : tache hita ao anaty lisitra (« "
                            + Rules.clip(best2.t, 42) + " »), karazana " + kk);
                }
                boolean clickSent = clickWeb(target);
                if (!this.pr && !clickSent) {
                    log("TurboAbonnes : tsy nekena ny appui voalohany, hamerina vakina ilay andalana");
                }
                if (this.pr) {
                    return 450L;
                }
                return 900L;
            }
            if (!this.pr && !s.has(T_HEAD) && !s.has(SHEET) && !s.has(START) && !s.has(NEXT) && !taskLooksRunning(s)) {
                Item tasksTab = findTasksTab(s);
                if (tasksTab != null && now2 - this.lastTabAt > 2500) {
                    this.lastTabAt = now2;
                    setStatus("TurboAbonnes : ouverture de l'onglet Tâches…");
                    clickWeb(tasksTab);
                    return 1300L;
                }
            }
            if (this.pr) {
                pred2 = PR_HEAD;
            } else {
                pred2 = T_HEAD;
            }
            if (!s.has(pred2) || (!this.pr ? s.has(T_LISTX) || s.has(PR_PAGEINFO) || (s.has(T_OPEN) && s.has(T_TODAY)) : s.has(PR_PAGEINFO))) {
                headOk = true;
            } else {
                headOk = false;
            }
            if (!headOk && ((this.tabTries >= 6 || this.noTabTicks >= 12) && now2 >= this.tabGiveUpUntil)) {
                this.tabGiveUpUntil = 90000 + now2;
                this.tabTries = 0;
                this.noTabTicks = 0;
                log("Onglet Tâches : 6 essais sans reconnaître la liste : je la parcours quand même (défilement)");
                pushEvent("Liste non reconnue : défilement");
            }
            if (!headOk || now2 < this.tabGiveUpUntil) {
                this.noTabTicks = 0;
                this.tabTries = 0;
                if (!this.pr || !this.taskStarted || this.startWakes >= 5) {
                    this.idleTicks++;
                    this.noRowTicks++;
                    sc = screen();
                    if (this.pgTop > 0) {
                        this.pgTop--;
                        setStatus("Nouvelle page : je remonte au début de la liste…");
                        swipe(sc[0] * 0.5f, sc[1] * 0.26f, sc[0] * 0.5f, sc[1] * 0.8f);
                        if (this.pgTop == 0) {
                            this.noRowTicks = 0;
                            return 800L;
                        }
                        return 800L;
                    }
                    if (this.noRowTicks <= MAX_TASK_LIST_SCROLLS) {
                        setStatus("Recherche d'une tâche connue (défilement " + this.noRowTicks + ")…");
                        swipe(sc[0] * 0.5f, sc[1] * 0.74f, sc[0] * 0.5f, sc[1] * 0.34f);
                        return 900L;
                    }
                    if (clickNextPage(s)) {
                        this.noRowTicks = 0;
                        return 1800L;
                    }
                    setStatus("Aucune tâche connue visible, en attente…");
                    return 4000L;
                }
                this.startWakes++;
                setStatus("Fenêtre de la tâche : lecture en cours…");
                log("Fenêtre de tâche non lue : réveil (texte neutre) " + this.startWakes + "/5");
                wakePage(s);
                this.actPending = false;
                return 1800L;
            }
            if (webReady() && this.tabTries < 4) {
                if (now2 - this.lastTabAt > 6000) {
                    this.lastTabAt = now2;
                    this.tabTries++;
                    setStatus("Retour à la page Tâches…");
                    log("WebView : ouverture de la page Tâches (essai " + this.tabTries + ")");
                    TurboWebActivity.openTasks();
                    markAct(2500L);
                    return 1500L;
                }
                return 1500L;
            }
            Item tab3 = findTasksTab(s);
            if (tab3 != null) {
                this.noTabTicks = 0;
                if (now2 - this.lastTabAt > 3500) {
                    this.lastTabAt = now2;
                    this.tabTries++;
                    setStatus("Retour à l'onglet Tâches…");
                    if (this.tabTries % 3 != 0) {
                        clickWeb(tab3);
                        return 1200L;
                    }
                    int[] sci = screen();
                    log("Onglet Tâches : appui sur l'icône (essai " + this.tabTries + ")");
                    tapForce(tab3.r.centerX(), tab3.r.centerY() - (sci[1] * 0.028f));
                    markAct(1500L);
                    return 1200L;
                }
                return 1200L;
            }
            this.noTabTicks++;
            setStatus(this.prefs.siteName() + " : onglet Tâches introuvable…");
            if (this.noTabTicks == 3) {
                logSample("page", s);
            }
            if (this.noTabTicks == 2 || (this.noTabTicks >= 5 && this.noTabTicks % 3 == 2)) {
                int[] sc1 = screen();
                if ((this.noTabTicks / 3) % 2 == 0) {
                    swipe(sc1[0] * 0.5f, sc1[1] * 0.62f, sc1[0] * 0.5f, sc1[1] * 0.48f);
                } else {
                    swipe(sc1[0] * 0.5f, sc1[1] * 0.48f, sc1[0] * 0.5f, sc1[1] * 0.62f);
                }
                setStatus(this.prefs.siteName() + " : lecture de la page (défilement)…");
                return 1200L;
            }
            if (this.noTabTicks >= 8 && this.noTabTicks % 8 == 0) {
                performGlobalAction(1);
                markAct(1500L);
                return 1500L;
            }
            return 1500L;
        }
        if (!s.has(PR_BANNER)) {
            this.bannerLogged = false;
        }
        if (!s.has(UNKSHEET)) {
        }
        this.unkScrolls = 0;
        if (s.has(LOGOUT)) {
            setStatus("Menu ouvert : fermeture…");
            performGlobalAction(1);
            markAct(1500L);
            return 1300L;
        }
        if (!s.has(HISTORY)) {
        }
        retry = s.first(RETRY);
        if (retry != null) {
            StringBuilder sbAppend3 = new StringBuilder().append("« ");
            if (retry.raw.isEmpty()) {
                str2 = retry.t;
            } else {
                str2 = retry.raw;
            }
            setStatus(sbAppend3.append(Rules.clip(str2, 28)).append(" »").toString());
            if (this.pr) {
                hh = prSheetHandle(s);
                if (!hh.isEmpty()) {
                    pushEvent("@" + hh + " déjà envoyée : ignorée");
                }
            }
            clickWeb(retry);
            return 1500L;
        }
        if (this.pr) {
            pred = PR_SHEET;
        } else {
            pred = SHEET;
        }
        if (s.has(pred)) {
            this.sheetStuck++;
            setStatus("Fenêtre de tâche en cours de chargement…");
            if (this.sheetStuck == 20) {
                logSample("fenêtre", s);
            }
            if (this.sheetStuck > 60) {
                if (this.sheetStuck == 61) {
                    log("Fenêtre de tâche sans action possible depuis 25 s : annulation");
                    pushEvent("Fenêtre bloquée : tâche annulée");
                }
                return hardCancel(s, "fenêtre de tâche illisible ou bloquée");
            }
            return 400L;
        }
        this.sheetStuck = 0;
        if (s.has(PR_BANNER)) {
            this.idleTicks = 0;
            this.noRowTicks = 0;
            if (this.followDone) {
                i = 3;
            }
            setPhase(i);
            setStatus("Page actualisée : « Continuer » la tâche en cours");
            Item contBtn = s.first(CONTINUE);
            if (contBtn == null) {
                for (Item x2 : s.items) {
                    if (!x2.t.isEmpty() && !x2.edit && x2.t.startsWith("continuer")) {
                        contBtn = x2;
                        break;
                    }
                }
            }
            clickWeb(contBtn);
            return 1100L;
        }
        if (s.has(HISTORY)) {
            tab = findTasksTab(s);
            setStatus("Page historique : retour à l'onglet Tâches…");
            if (tab != null && now2 - this.lastTabAt > 3000) {
                this.lastTabAt = now2;
                clickWeb(tab);
                return 1500L;
            }
            return 1500L;
        }
        if (!this.followDone || !this.igVisited || s.has(PR_BANNER)) {
            this.awaitBannerSince = 0L;
            this.awaitScrolls = 0;
        }
        if (this.pr && this.followDone && this.igVisited && !s.has(PR_BANNER)
                && !s.has(NOTASKS) && !s.has(VERIFY) && !s.has(RESTART)) {
            if (this.awaitBannerSince == 0) {
                this.awaitBannerSince = now2;
            }
            since = now2 - this.awaitBannerSince;
            if (since < 8000) {
                setStatus("Retour : attente du bandeau « Tâche en cours »…");
                return 600L;
            }
            if (since < 30000) {
                return 800L;
            }
        }
        if (this.pr) {
            chip = prChipStep(s, now2);
            if (chip > 0) {
                return chip;
            }
        }
        best = null;
        if (this.pr) {
            Item best4 = prBestRow(s);
            String rowH3 = this.rowHandle;
            rowH = rowH3;
            best2 = best4;
        } else {
            rowH = "";
            best2 = best;
        }
        if (!this.pr) {
        }
        if (!this.pr) {
        }
        if (this.pr && best2 == null && !this.skipHandles.isEmpty()
                && now2 - this.lastSkipClearAt > 8000 && !s.has(NOTASKS)) {
            this.lastSkipClearAt = now2;
            this.skipHandles.clear();
            best2 = prBestRow(s);
            rowH = this.rowHandle;
        }
        if (best2 != null) {
        }
        if (best2 != null) {
            this.noTaskSince = 0L;
            this.noTaskNotified = false;
            this.idleTicks = 0;
            this.noRowTicks = 0;
            pgReset();
            if (this.pr) {
                kk = 1;
            } else {
                kk = Rules.rowKind(best2.t);
            }
            resetTask();
            this.curKind = kk;
            this.curNet = Rules.rowNet(best2.t);
            this.taskHandle = rowH;
            setPhase(0);
            if (this.pr) {
                str = "Ouverture d'une tâche…";
            } else {
                str = "Ouverture d'une tâche…";
            }
            setStatus(str);
            rk = best2.t + "@" + best2.r.top;
            if (rk.equals(this.lastRowKey)) {
                this.rowTries++;
            } else {
                this.lastRowKey = rk;
                this.rowTries = 1;
            }
            target = best2;
            if (!this.pr) {
            }
            if (!this.pr) {
                if (this.rowTries >= 6) {
                    this.rowTries = 0;
                }
            }
            clickWeb(target);
            if (this.pr) {
                return 450L;
            }
            return 900L;
        }
        if (this.pr && best2 == null && !s.has(PR_HEAD) && !s.has(PR_SHEET)
                && !s.has(PR_BANNER) && !s.has(START) && !s.has(NEXT) && !taskLooksRunning(s)) {
            Item tasksTab = findTasksTab(s);
            if (tasksTab != null && now2 - this.lastTabAt > 2500) {
                this.lastTabAt = now2;
                setStatus("PR.SOCIAL : ouverture de l'onglet Tâches…");
                clickWeb(tasksTab);
                return 1300L;
            }
        }
        if (this.pr) {
            pred2 = PR_HEAD;
        } else {
            pred2 = T_HEAD;
        }
        if (s.has(pred2)) {
            headOk = true;
        } else {
            headOk = true;
        }
        if (!headOk) {
            this.tabGiveUpUntil = 90000 + now2;
            this.tabTries = 0;
            this.noTabTicks = 0;
            log("Onglet Tâches : 6 essais sans reconnaître la liste : je la parcours quand même (défilement)");
            pushEvent("Liste non reconnue : défilement");
        }
        if (!headOk) {
        }
        this.noTabTicks = 0;
        this.tabTries = 0;
        if (!this.pr) {
        }
        this.idleTicks++;
        this.noRowTicks++;
        sc = screen();
        if (!this.pgWrap) {
        }
        if (this.pgTop > 0) {
            this.pgTop--;
            setStatus("Nouvelle page : je remonte au début de la liste…");
            swipe(sc[0] * 0.5f, sc[1] * 0.26f, sc[0] * 0.5f, sc[1] * 0.8f);
            if (this.pgTop == 0) {
                this.noRowTicks = 0;
                return 800L;
            }
            return 800L;
        }
        if (this.noRowTicks <= MAX_TASK_LIST_SCROLLS) {
            setStatus("Recherche d'une tâche connue (défilement " + this.noRowTicks + ")…");
            swipe(sc[0] * 0.5f, sc[1] * 0.74f, sc[0] * 0.5f, sc[1] * 0.34f);
            return 900L;
        }
        if (clickNextPage(s)) {
            this.noRowTicks = 0;
            return 1800L;
        }
        setStatus("Aucune tâche connue visible, en attente…");
        return 4000L;
    }

    private void waitingIgCheck() {
        if (this.waitingIg && SystemClock.uptimeMillis() - this.linkAt > 2800) {
            this.waitingIg = false;
            pushEvent("Instagram non ouvert : nouvel essai");
        }
    }

    private void closeSheet(Screen s) {
        boolean notStarted = (s.first(START) == null || s.has(CANCEL) || s.has(PROOF_SEND) || s.has(PROOF_ATT) || s.has(VERIFY) || s.has(RESTART)) ? false : true;
        if (!notStarted && taskLooksRunning(s)) {
            log("Fermeture refusée : la tâche est en cours, « Annuler la tâche » à la place");
            searchCancelStep(s);
            return;
        }
        int[] sc = screen();
        Item x = null;
        for (Item i : s.items) {
            if (i.isClk() && (i.t.isEmpty() || i.t.equals("fermer") || i.t.equals("close") || i.t.equals("quitter") || i.t.equals("×") || i.t.equals("✕") || i.t.equals("x"))) {
                if (i.r.centerX() >= sc[0] * 0.85f && i.r.centerY() >= sc[1] * 0.25f && (x == null || i.r.centerY() < x.r.centerY())) {
                    x = i;
                }
            }
        }
        if (x != null) {
            clickWeb(x);
        } else {
            tap(sc[0] * 0.5f, sc[1] * 0.2f);
        }
    }

    private long stepOpenWith(Screen s) {
        boolean title = false;
        Iterator<Item> it = s.items.iterator();
        while (it.hasNext()) {
            if (Rules.isOpenWithTitle(it.next().t)) {
                title = true;
                break;
            }
        }
        if (!title) {
            this.openWithTries = 0;
            this.openWithRemembered = false;
            this.openWithAlways = 0;
            return 0L;
        }
        Item first = null;
        for (Item x : s.items) {
            if (!x.edit && !x.t.isEmpty() && Rules.isOpenWithApp(x.t, this.curNet) && (first == null || x.r.top < first.r.top - 20 || (Math.abs(x.r.top - first.r.top) <= 20 && x.r.left < first.r.left))) {
                first = x;
            }
        }
        if (first == null) {
            return 0L;
        }
        if (!this.openWithRemembered) {
            this.openWithRemembered = true;
            Item rem = null;
            for (Item x2 : s.items) {
                if (!x2.edit && !x2.t.isEmpty() && Rules.isOpenWithRemember(x2.t)) {
                    rem = x2;
                    break;
                }
            }
            if (rem != null) {
                boolean checked = false;
                try {
                    checked = (rem.node != null && rem.node.isChecked()) || (rem.clk != null && rem.clk.isChecked());
                } catch (Throwable th) {
                }
                if (!checked) {
                    log("Ouvrir avec : « Se souvenir de mon choix » coché");
                    click(rem);
                    markAct(1200L);
                    return 700L;
                }
            }
        }
        if (this.openWithTries > 0 && this.openWithAlways < 3) {
            for (Item x3 : s.items) {
                if (!x3.edit && !x3.t.isEmpty() && x3.r.top > 0 && Rules.isOpenWithAlways(x3.t)) {
                    boolean en = true;
                    try {
                        en = x3.clk == null || x3.clk.isEnabled();
                    } catch (Throwable th2) {
                    }
                    if (en) {
                        this.openWithAlways++;
                        log("Ouvrir avec : « " + Rules.clip(x3.raw, 14) + " » (" + this.openWithAlways + "/3)");
                        click(x3);
                        markAct(1500L);
                        return 900L;
                    }
                }
            }
        }
        this.openWithTries++;
        if (this.openWithTries > 8) {
            return 0L;
        }
        log("Ouvrir avec : le premier « " + Rules.clip(first.raw, 16) + " » (réseau « " + this.curNet + " », " + this.openWithTries + "/8)");
        setStatus("Ouvrir avec : " + Rules.clip(first.raw, 16) + " (le premier)");
        click(first);
        markAct(2000L);
        return 900L;
    }

    private void softReset() {
        this.clipStage = 0;
        this.clipFull = "";
        this.followDone = false;
        this.igVisited = false;
        this.taskStarted = false;
        this.followClicked = false;
        this.igSubTrap = false;
        this.igSubBacks = 0;
        if (this.shotPhase != 0 || this.pickHidden || this.xcHudHold) {
            this.pickHidden = false;
            this.xcHudHold = false;
            setOverlayHidden(false);
        }
        ttColorReset();
        this.shotTaken = false;
        this.shotPhase = 0;
        this.picking = false;
        this.sendTries = 0;
        this.addTries = 0;
        this.cmTyped = false;
        this.cmSent = false;
        this.cmSendTries = 0;
        this.shotFails = 0;
        this.staleTries = 0;
        this.cmPasteTried = false;
        this.cmPasteChecked = false;
        this.cmSendPhase = 0;
        this.commentText = "";
        this.xcCopied = false;
        this.xcCopyTries = 0;
        this.xcReadTries = 0;
        this.xcMineClicked = false;
        this.xcViewAt = 0L;
        this.xcDupSeen = false;
        this.xcReopened = false;
        xcResetState();
        this.proofNoShot = 0;
        this.failedLink = false;
        this.abortTask = false;
        this.waitingIg = false;
        this.linkAt = 0L;
        this.linkTries = 0;
        this.linkWait = 0;
        this.verifyTries = 0;
        this.intentTries = 0;
        this.intentBroken = false;
        this.intentLaunchedAt = 0L;
        this.followRetries = 0;
        this.igTicks = 0;
        this.linkSeenAt = 0L;
        this.linkUnstable = 0;
        this.igSince = 0L;
        this.ttWatchAt = 0L;
        this.igFindScrolls = 0;
        this.igDoubleTapped = false;
        this.heartGuess = false;
        this.igFindAt = 0L;
        igHeartReset();
        this.intent = 0;
        setPhase(1);
    }

    private long cancelTask(Screen s, String why) {
        autoDump("annulation / reprise : " + why);
        if (this.curKind == 0 || this.softRetries >= 3) {
            return hardCancel(s, why);
        }
        this.softRetries++;
        log("Reprise de la tâche (" + this.softRetries + "/3) : " + why);
        pushEvent("Reprise : " + why);
        softReset();
        setPhase(1);
        return 1500L;
    }

    private Item turboSheetTitle(Screen s) {
        int[] sc = screen();
        Item rew = null;
        for (Item x : s.items) {
            if (x.r.top > 0 && !x.edit && x.t.startsWith("récompense") && (rew == null || x.r.top < rew.r.top)) {
                rew = x;
            }
        }
        if (rew == null) {
            return null;
        }
        Item best = null;
        for (Item x2 : s.items) {
            if (x2.r.top > 0 && !x2.edit && x2.r.bottom <= rew.r.top && rew.r.top - x2.r.bottom <= sc[1] * 0.25f && x2.t.length() <= 60 && Rules.rowKind(x2.t) != 0 && (x2.t.startsWith("s'abonner sur") || x2.t.startsWith("liker sur") || x2.t.startsWith("aimer sur"))) {
                if (best == null || x2.r.top > best.r.top) {
                    best = x2;
                }
            }
        }
        return best;
    }

    private boolean taskLooksRunning(Screen s) {
        return s.has(CANCEL) || s.has(PROOF_ADD) || s.has(PROOF_SEND) || s.has(PROOF_ATT) || s.has(VERIFY) || s.has(RESTART);
    }

    private Item bareStart(Screen s) {
        if (taskLooksRunning(s) || s.has(NEXT) || s.has(CONTINUE) || s.has(PR_BANNER)) {
            return null;
        }
        for (Item x : s.items) {
            if (!x.t.isEmpty() && !x.edit && x.isClk() && x.r.top > 0 && Rules.isBareStart(x.t) && x.r.height() >= 40) {
                return x;
            }
        }
        return null;
    }

    private long searchCancelStep(Screen s) {
        Item c = s.first(CANCEL);
        if (c != null) {
            this.intent = 1;
            this.cancelSearchSteps = 0;
            clickWeb(c);
            return this.guardBlocked ? 500L : 1000L;
        }
        this.cancelSearchSteps++;
        int[] sc = screen();
        if (this.cancelSearchSteps % 40 == 0) {
            this.cancelReloads++;
            log("« Annuler la tâche » introuvable : actualisation de la page (" + this.cancelReloads + ")");
            if (webReady()) {
                TurboWebActivity.openTasks();
            } else {
                prRefresh();
            }
            markAct(3000L);
            return 3000L;
        }
        setStatus("Annulation : recherche de « Annuler la tâche »…");
        int ph = (this.cancelSearchSteps / 6) % 2;
        if (ph == 0) {
            swipe(sc[0] * 0.5f, sc[1] * 0.8f, sc[0] * 0.5f, sc[1] * 0.45f);
            return 900L;
        }
        swipe(sc[0] * 0.5f, sc[1] * 0.45f, sc[0] * 0.5f, sc[1] * 0.8f);
        return 900L;
    }

    private long abandonTask(Screen s, String why) {
        String hk;
        String ph = prSheetHandle(s);
        if (this.taskHandle.isEmpty()) {
            hk = !ph.isEmpty() ? ph : this.rowKeyL;
        } else {
            hk = this.taskHandle;
        }
        if (!hk.isEmpty()) {
            this.skipHandles.add(hk);
        }
        return hardCancel(s, why);
    }

    private long hardCancel(Screen s, String why) {
        String hk0;
        if (!this.cancelLogged) {
            this.cancelLogged = true;
            String ph0 = prSheetHandle(s);
            if (this.taskHandle.isEmpty()) {
                hk0 = !ph0.isEmpty() ? ph0 : this.rowKeyL;
            } else {
                hk0 = this.taskHandle;
            }
            if (!hk0.isEmpty()) {
                this.skipHandles.add(hk0);
            }
            log("Annulation de la tâche : " + why);
            pushEvent("Annulation : " + why);
            this.prefs.statAdd(4);
        }
        this.intent = 1;
        return searchCancelStep(s);
    }

    private void wakePage(Screen s) {
        if (webReady()) {
            return;
        }
        int[] sc = screen();
        Item best = null;
        if (s != null) {
            for (Item x : s.items) {
                if (!x.edit && !x.t.isEmpty() && x.clk == null && x.node != null && x.r.width() >= 30 && x.r.height() >= 20 && x.r.left >= 0 && x.r.right <= sc[0]) {
                    int cy = x.r.centerY();
                    if (cy >= sc[1] * 0.22f && cy <= sc[1] * 0.88f && !Rules.isBrokenLink(x.t) && !Rules.isCancelTask(x.t) && !Rules.isStart(x.t) && !Rules.isVerify(x.t) && !Rules.isNext(x.t) && !inDanger(x.r.left + 12, cy) && !inDanger(x.r.centerX(), cy) && (best == null || Math.abs(cy - (sc[1] * 0.6f)) < Math.abs(best.r.centerY() - (sc[1] * 0.6f)))) {
                        best = x;
                    }
                }
            }
        }
        if (best == null) {
            swipe(sc[0] * 0.06f, sc[1] * 0.6f, sc[0] * 0.06f, sc[1] * 0.55f);
        } else {
            try {
                best.node.performAction(64);
            } catch (Throwable th) {
            }
            tapForce(best.r.left + Math.min(Math.max(8.0f, best.r.width() * 0.15f), 36.0f), best.r.centerY());
        }
    }

    private void prRefresh() {
        int[] sc = screen();
        swipe(sc[0] * 0.5f, sc[1] * 0.42f, sc[0] * 0.5f, sc[1] * 0.8f);
    }

    private String menuBlockReason(Screen s, Item link) {
        String ln = "";
        String raw = (link == null || link.raw == null) ? "" : link.raw.toLowerCase(Locale.ROOT);
        if (raw.contains("tiktok.com")) {
            ln = "tt";
        } else if (raw.contains("instagram.com")) {
            ln = "ig";
        }
        if (ln.isEmpty()) {
            return null;
        }
        if (!netAllows(ln)) {
            return "réseau décoché";
        }
        int k = 0;
        if (this.pr) {
            Item t = prSheetTitleStrict(s);
            if (t != null && !Rules.isXCommentTitle(t.t)) {
                k = Rules.prRowKind(t.t);
            }
        } else {
            Item t2 = turboSheetTitle(s);
            k = t2 != null ? Rules.rowKind(t2.t) : 0;
            if (k == 0) {
                k = this.curKind;
            }
        }
        if ((k == 1 || k == 2 || k == Rules.KIND_TIKTOK_WATCH) && !kindAllows(ln, k)) {
            return "type décoché";
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:235:0x050d  */
    /* JADX WARN: Code duplicated, block: B:236:0x051b  */
    /* JADX WARN: Code duplicated, block: B:240:0x0525  */
    /* JADX WARN: Code duplicated, block: B:245:0x054b  */
    /* JADX WARN: Code duplicated, block: B:247:0x055a  */
    /* JADX WARN: Code duplicated, block: B:249:0x0564  */
    /* JADX WARN: Code duplicated, block: B:251:0x056c  */
    /* JADX WARN: Code duplicated, block: B:253:0x0585  */
    /* JADX WARN: Code duplicated, block: B:255:0x058d A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:257:0x0595  */
    /* JADX WARN: Code duplicated, block: B:259:0x0598  */
    /* JADX WARN: Code duplicated, block: B:261:0x05a8  */
    /* JADX WARN: Code duplicated, block: B:262:0x05ab  */
    /* JADX WARN: Code duplicated, block: B:264:0x05b4  */
    /* JADX WARN: Code duplicated, block: B:266:0x05c7  */
    /* JADX WARN: Code duplicated, block: B:268:0x05de  */
    /* JADX WARN: Code duplicated, block: B:269:0x05e7  */
    /* JADX WARN: Code duplicated, block: B:270:0x05f7  */
    /* JADX WARN: Code duplicated, block: B:271:0x0600  */
    /* JADX WARN: Code duplicated, block: B:272:0x060f  */
    /* JADX WARN: Code duplicated, block: B:274:0x0617  */
    /* JADX WARN: Code duplicated, block: B:275:0x0624 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:276:0x0626  */
    /* JADX WARN: Code duplicated, block: B:277:0x062a  */
    /* JADX WARN: Code duplicated, block: B:279:0x0630  */
    /* JADX WARN: Code duplicated, block: B:282:0x0642  */
    /* JADX WARN: Code duplicated, block: B:284:0x0648  */
    private long openLink(Screen s) {
        Item linkFull;
        float cy;
        float frameX;
        float frameY;
        float frameX2;
        int k;
        float tl;
        float tw;
        float[] prx;
        float f;
        int i;
        boolean okFrame;
        Item linkFull2;
        Item bt;
        Item link = s.first(LINK);
        long now = SystemClock.uptimeMillis();
        setPhase(2);
        if (this.pr) {
            String h = prSheetHandle(s);
            if (!h.isEmpty()) {
                this.taskHandle = h;
            }
            this.curNet = prSheetNet(s);
        }
        if (link == null) {
            this.linkWait++;
            if (this.pr && this.linkWait >= 3 && !this.taskHandle.isEmpty() && this.intentTries < 2 && !this.intentBroken) {
                this.intentTries++;
                if (openLinkByIntent(null, this.taskHandle)) {
                    this.intentLaunchedAt = now;
                    markAct(5000L);
                    setStatus("Ouverture d'Instagram : @" + this.taskHandle);
                    this.waitingIg = true;
                    this.linkAt = now;
                    return 800L;
                }
            }
            if (this.needProof && (this.linkWait == 2 || this.linkWait == 4)) {
                int[] scl = screen();
                if (this.linkWait == 2) {
                    swipe(scl[0] * 0.5f, scl[1] * 0.6f, scl[0] * 0.5f, scl[1] * 0.82f);
                } else {
                    swipe(scl[0] * 0.5f, scl[1] * 0.8f, scl[0] * 0.5f, scl[1] * 0.58f);
                }
                return 1000L;
            }
            if (this.linkWait == 3) {
                logSample("Lien introuvable", s);
            }
            if (this.linkWait > 6) {
                return cancelTask(s, "lien introuvable");
            }
            return 1000L;
        }
        this.curLinkKey = (!this.pr || this.taskHandle.isEmpty()) ? link.t : "@" + this.taskHandle;
        String why0 = menuBlockReason(s, link);
        if (why0 != null) {
            if (!this.pr && !this.blockLogged && ((bt = turboSheetTitle(s)) == null || (!bt.t.contains("instagram") && !bt.t.contains("tiktok") && !bt.t.contains("facebook")))) {
                this.plainBlockKind = this.curKind;
                this.plainBlockUntil = 120000 + now;
            }
            if (!this.blockLogged) {
                this.blockLogged = true;
                log("Menu : " + why0 + " → tâche annulée (lien " + Rules.clip(link.t, 30) + ")");
                pushEvent("Menu : tâche décochée annulée");
            }
            return abandonTask(s, why0);
        }
        if (this.badLinks.contains(link.t)) {
            return cancelTask(s, "lien déjà reconnu inutilisable");
        }
        if (this.linkSeenAt == 0) {
            this.linkSeenAt = now;
            return 800L;
        }
        if (now - this.linkSeenAt < 800) {
            return 400L;
        }
        String rawL = link.raw == null ? "" : link.raw;
        boolean trunc = rawL.contains("…") || rawL.trim().endsWith("...");
        if (trunc && this.clipFull.isEmpty() && this.clipStage < 2) {
            if (this.clipStage == 0) {
                this.clipStage = 1;
                Item cp = s.first(COPY);
                if (cp == null && this.pr) {
                    int[] scc = screen();
                    for (Item x : s.items) {
                        if (x.t.isEmpty() && x.isClk()) {
                            String rawL2 = rawL;
                            if (x.r.centerX() < scc[0] * 0.85f || Math.abs(x.r.centerY() - link.r.centerY()) > link.r.height()) {
                                rawL = rawL2;
                            } else {
                                cp = x;
                                break;
                            }
                        }
                    }
                }
                if (cp == null) {
                    this.clipStage = 2;
                } else {
                    log("Lien tronqué : « Copier » pour lire le lien complet");
                    clickWeb(cp);
                    markAct(1200L);
                    return 900L;
                }
            } else {
                this.clipStage = 2;
                String cl = readClipLink();
                if (!cl.isEmpty()) {
                    this.clipFull = cl;
                    log("Lien complet lu : " + Rules.clip(cl, 50));
                } else {
                    log("Lien complet illisible (presse-papiers refusé par Android) : on touche le lien");
                }
            }
        }
        if (this.clipFull.isEmpty()) {
            linkFull = link;
        } else {
            Item linkFull3 = new Item();
            linkFull3.raw = this.clipFull;
            linkFull3.t = Rules.norm(this.clipFull);
            linkFull3.r.set(link.r);
            linkFull = linkFull3;
        }
        if (this.intentLaunchedAt != 0 && now - this.intentLaunchedAt > 3500) {
            this.intentLaunchedAt = 0L;
            this.intentBroken = true;
            log("L'ouverture directe n'a pas lancé Instagram (Xiaomi : activer « Afficher des fenêtres pop-up en arrière-plan » pour TurboPR). On passe aux taps.");
            pushEvent("Instagram non ouvert (direct) : on touche le lien");
        }
        if (this.intentTries < 2 && !this.intentBroken) {
            this.intentTries++;
            if (openLinkByIntent(linkFull, this.pr ? this.taskHandle : "")) {
                this.intentLaunchedAt = now;
                markAct(5000L);
                setStatus("Ouverture d'Instagram…");
                this.waitingIg = true;
                this.linkAt = now;
                return 800L;
            }
        }
        this.linkTries++;
        if (this.linkTries > 18) {
            return cancelTask(s, "impossible d'ouvrir le lien");
        }
        int[] sc = screen();
        float w = sc[0];
        Item copier = s.first(COPY);
        float right = link.r.right;
        if (!this.pr) {
            float em = 0.0334f * w;
            float modelW = textWidthEm((link.raw == null || link.raw.isEmpty()) ? link.t : link.raw) * em;
            if (Math.abs(link.r.width() - modelW) > 0.12f * modelW) {
                right = Math.min(link.r.right, link.r.left + modelW);
            }
        }
        if (copier != null) {
            right = Math.min(right, copier.r.left - (0.13f * w));
        }
        if (this.pr) {
            right = Math.min(right, 0.78f * w);
        }
        float right2 = right;
        float cy2 = link.r.centerY();
        float lineH = Math.max(0.05f * w, 40.0f);
        if (copier != null && Math.abs(copier.r.centerY() - link.r.centerY()) <= link.r.height()) {
            float cy3 = copier.r.centerY();
            cy = cy3;
        } else if (link.r.height() <= 1.7f * lineH) {
            cy = cy2;
        } else {
            float cy4 = link.r.bottom - (0.8f * lineH);
            cy = cy4;
        }
        Item icon = null;
        for (Item x2 : s.items) {
            if (!x2.t.isEmpty()) {
                linkFull2 = linkFull;
            } else if (x2.isClk()) {
                linkFull2 = linkFull;
                if (x2.r.left >= link.r.left && Math.abs(x2.r.centerY() - cy) <= link.r.height() && (!this.pr || x2.r.centerX() <= w * 0.85f)) {
                    if (icon == null || x2.r.left < icon.r.left) {
                        icon = x2;
                    }
                    linkFull = linkFull2;
                }
            } else {
                linkFull2 = linkFull;
            }
            linkFull = linkFull2;
        }
        float frameX3 = link.r.centerX();
        float frameY2 = cy;
        okFrame = false;
        frameX2 = 0.0f;
        if (link.clk == null) {
            frameX = frameX3;
        } else {
            Rect cb = new Rect();
            try {
                link.clk.getBoundsInScreen(cb);
            } catch (Throwable th) {
            }
            if (cb.width() > 0 && cb.height() > 0) {
                frameX = frameX3;
                if (cb.contains(link.r.centerX(), link.r.centerY()) && cb.height() <= link.r.height() * 1.8f && cb.width() <= 0.95f * w && Math.abs(cb.centerY() - cy) <= link.r.height() * 0.5f && !inDanger(cb.centerX(), cb.centerY()) && (copier == null || !cb.contains(copier.r.centerX(), copier.r.centerY()))) {
                    okFrame = true;
                }
                if (okFrame) {
                    frameX2 = cb.centerX();
                    float frameY3 = cb.centerY();
                    frameY = frameY3;
                }
                if (copier != null && frameX2 > copier.r.left - (0.02f * w)) {
                    frameX2 = link.r.left + ((right2 - link.r.left) * 0.5f);
                }
                if (!stillAt(link)) {
                    this.linkTries--;
                    i = this.linkUnstable + 1;
                    this.linkUnstable = i;
                    if (i > 10) {
                        this.linkUnstable = 0;
                        return cancelTask(s, "page instable (le lien bouge sans cesse)");
                    }
                    log("Page en mouvement, nouvelle lecture avant de toucher le lien");
                    return 450L;
                }
                this.linkUnstable = 0;
                this.tapRefused = false;
                float[] fArr = {0.034f, 0.026f, 0.043f, 0.018f, 0.052f, 0.06f};
                k = (this.linkTries - 1) % 6;
                if (this.pr) {
                    prx = new float[]{0.0f, 0.5f, 0.2f, 0.06f, 0.12f, 0.2f};
                    if (k != 0 && icon != null) {
                        click(icon);
                    } else if (k <= 2) {
                        float f2 = link.r.left;
                        float fWidth = link.r.width();
                        if (k == 0) {
                            f = 0.5f;
                        } else {
                            f = prx[k];
                        }
                        tapLong(f2 + (fWidth * f), cy);
                    } else {
                        float frameY4 = prx[k];
                        tapLong(Math.min((frameY4 * w) + right2, 0.82f * w), cy);
                    }
                } else {
                    tl = link.r.left;
                    tw = Math.max(link.r.width(), 1.0f);
                    switch (k) {
                        case 0:
                            if (icon != null) {
                                click(icon);
                            } else if (!clickNode(link)) {
                                tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                            }
                            break;
                        case 1:
                            if (!clickNode(link)) {
                                tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                            }
                            break;
                        case 2:
                            tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                            break;
                        case 3:
                            tapLong((0.034f * w) + right2, cy);
                            break;
                        case 4:
                            tapLong((Math.min(tw, right2 - tl) * 0.3f) + tl, cy);
                            break;
                        default:
                            tapLong((0.026f * w) + right2, cy);
                            break;
                    }
                }
                if (this.tapRefused) {
                    this.tapRefused = false;
                    return 300L;
                }
                markAct(4500L);
                log("Lien : essai " + this.linkTries + " sur « " + Rules.clip(link.t, 34) + " »");
                setStatus("Je touche le lien Instagram (essai " + this.linkTries + ")");
                this.waitingIg = true;
                this.linkAt = now;
                return 500L;
            }
            frameX = frameX3;
            okFrame = false;
            if (okFrame) {
                frameX2 = cb.centerX();
                float frameY5 = cb.centerY();
                frameY = frameY5;
            }
            if (copier != null) {
                frameX2 = link.r.left + ((right2 - link.r.left) * 0.5f);
            }
            if (!stillAt(link)) {
                this.linkTries--;
                i = this.linkUnstable + 1;
                this.linkUnstable = i;
                if (i > 10) {
                    this.linkUnstable = 0;
                    return cancelTask(s, "page instable (le lien bouge sans cesse)");
                }
                log("Page en mouvement, nouvelle lecture avant de toucher le lien");
                return 450L;
            }
            this.linkUnstable = 0;
            this.tapRefused = false;
            float[] fArr2 = {0.034f, 0.026f, 0.043f, 0.018f, 0.052f, 0.06f};
            k = (this.linkTries - 1) % 6;
            if (this.pr) {
                prx = new float[]{0.0f, 0.5f, 0.2f, 0.06f, 0.12f, 0.2f};
                if (k != 0) {
                    if (k <= 2) {
                        float f3 = link.r.left;
                        float fWidth2 = link.r.width();
                        if (k == 0) {
                            f = 0.5f;
                        } else {
                            f = prx[k];
                        }
                        tapLong(f3 + (fWidth2 * f), cy);
                    } else {
                        float frameY6 = prx[k];
                        tapLong(Math.min((frameY6 * w) + right2, 0.82f * w), cy);
                    }
                } else if (k <= 2) {
                    float f4 = link.r.left;
                    float fWidth3 = link.r.width();
                    if (k == 0) {
                        f = 0.5f;
                    } else {
                        f = prx[k];
                    }
                    tapLong(f4 + (fWidth3 * f), cy);
                } else {
                    float frameY7 = prx[k];
                    tapLong(Math.min((frameY7 * w) + right2, 0.82f * w), cy);
                }
            } else {
                tl = link.r.left;
                tw = Math.max(link.r.width(), 1.0f);
                switch (k) {
                    case 0:
                        if (icon != null) {
                            click(icon);
                        } else if (!clickNode(link)) {
                            tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                        }
                        break;
                    case 1:
                        if (!clickNode(link)) {
                            tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                        }
                        break;
                    case 2:
                        tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                        break;
                    case 3:
                        tapLong((0.034f * w) + right2, cy);
                        break;
                    case 4:
                        tapLong((Math.min(tw, right2 - tl) * 0.3f) + tl, cy);
                        break;
                    default:
                        tapLong((0.026f * w) + right2, cy);
                        break;
                }
            }
            if (this.tapRefused) {
                this.tapRefused = false;
                return 300L;
            }
            markAct(4500L);
            log("Lien : essai " + this.linkTries + " sur « " + Rules.clip(link.t, 34) + " »");
            setStatus("Je touche le lien Instagram (essai " + this.linkTries + ")");
            this.waitingIg = true;
            this.linkAt = now;
            return 500L;
        }
        frameY = frameY2;
        frameX2 = frameX;
        if (copier != null) {
            frameX2 = link.r.left + ((right2 - link.r.left) * 0.5f);
        }
        if (!stillAt(link)) {
            this.linkTries--;
            i = this.linkUnstable + 1;
            this.linkUnstable = i;
            if (i > 10) {
                this.linkUnstable = 0;
                return cancelTask(s, "page instable (le lien bouge sans cesse)");
            }
            log("Page en mouvement, nouvelle lecture avant de toucher le lien");
            return 450L;
        }
        this.linkUnstable = 0;
        this.tapRefused = false;
        float[] fArr3 = {0.034f, 0.026f, 0.043f, 0.018f, 0.052f, 0.06f};
        k = (this.linkTries - 1) % 6;
        if (this.pr) {
            prx = new float[]{0.0f, 0.5f, 0.2f, 0.06f, 0.12f, 0.2f};
            if (k != 0) {
                if (k <= 2) {
                    float f5 = link.r.left;
                    float fWidth4 = link.r.width();
                    if (k == 0) {
                        f = 0.5f;
                    } else {
                        f = prx[k];
                    }
                    tapLong(f5 + (fWidth4 * f), cy);
                } else {
                    float frameY8 = prx[k];
                    tapLong(Math.min((frameY8 * w) + right2, 0.82f * w), cy);
                }
            } else if (k <= 2) {
                float f6 = link.r.left;
                float fWidth5 = link.r.width();
                if (k == 0) {
                    f = 0.5f;
                } else {
                    f = prx[k];
                }
                tapLong(f6 + (fWidth5 * f), cy);
            } else {
                float frameY9 = prx[k];
                tapLong(Math.min((frameY9 * w) + right2, 0.82f * w), cy);
            }
        } else {
            tl = link.r.left;
            tw = Math.max(link.r.width(), 1.0f);
            switch (k) {
                case 0:
                    if (icon != null) {
                        click(icon);
                    } else if (!clickNode(link)) {
                        tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                    }
                    break;
                case 1:
                    if (!clickNode(link)) {
                        tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                    }
                    break;
                case 2:
                    tapLong((Math.min(tw, right2 - tl) * 0.5f) + tl, cy);
                    break;
                case 3:
                    tapLong((0.034f * w) + right2, cy);
                    break;
                case 4:
                    tapLong((Math.min(tw, right2 - tl) * 0.3f) + tl, cy);
                    break;
                default:
                    tapLong((0.026f * w) + right2, cy);
                    break;
            }
        }
        if (this.tapRefused) {
            this.tapRefused = false;
            return 300L;
        }
        markAct(4500L);
        log("Lien : essai " + this.linkTries + " sur « " + Rules.clip(link.t, 34) + " »");
        setStatus("Je touche le lien Instagram (essai " + this.linkTries + ")");
        this.waitingIg = true;
        this.linkAt = now;
        return 500L;
    }

    private String readClipLink() {
        ClipData cd;
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && (cd = cm.getPrimaryClip()) != null && cd.getItemCount() != 0) {
                CharSequence t = cd.getItemAt(0).coerceToText(this);
                if (t == null) {
                    return "";
                }
                String v = t.toString().trim();
                for (String tok : v.split("\\s+")) {
                    String lo = tok.toLowerCase(Locale.ROOT);
                    if ((lo.contains("instagram.com/") || lo.contains("tiktok.com/") || lo.matches(".*(^|[^a-z0-9])(x\\.com|twitter\\.com)/.*") || lo.matches(".*(^|[^a-z0-9])(facebook\\.com|fb\\.com|fb\\.watch|fb\\.me)/.*")) && !tok.contains("…") && !tok.endsWith("...")) {
                        return tok;
                    }
                }
                return "";
            }
            return "";
        } catch (Throwable th) {
        }
        return "";
    }

    private static float textWidthEm(String t) {
        float v;
        float sum = 0.0f;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            switch (c) {
                case ',':
                case '.':
                case ':':
                    v = 0.27f;
                    break;
                case '-':
                case '/':
                    v = 0.39f;
                    break;
                case 'I':
                    v = 0.3f;
                    break;
                case 'M':
                case 'W':
                    v = 0.95f;
                    break;
                case '_':
                    v = 0.5f;
                    break;
                case 'a':
                case 'b':
                case 'd':
                case 'e':
                case 'g':
                case 'h':
                case 'n':
                case 'o':
                case 'p':
                case 'q':
                case 'u':
                    v = 0.64f;
                    break;
                case 'c':
                case 'v':
                case 'y':
                    v = 0.57f;
                    break;
                case 'f':
                case 't':
                    v = 0.36f;
                    break;
                case 'i':
                case 'j':
                case HUD_SQ /* 108 */:
                    v = 0.25f;
                    break;
                case 'k':
                case 's':
                case 'x':
                case 'z':
                    v = 0.52f;
                    break;
                case 'm':
                    v = 0.95f;
                    break;
                case 'r':
                    v = 0.38f;
                    break;
                case 'w':
                    v = 0.85f;
                    break;
                case 8230:
                    v = 0.9f;
                    break;
                default:
                    if (c >= '0' && c <= '9') {
                        v = 0.64f;
                    } else if (c < 'A' || c > 'Z') {
                        v = 0.6f;
                    } else {
                        v = 0.74f;
                    }
                    break;
            }
            sum += v;
        }
        return sum;
    }

    private boolean openTikTokByIntent(Item link, String handle) {
        String raw = "";
        String use = "";
        String url = "";
        if (link != null) {
            try {
                raw = link.raw == null ? "" : link.raw.trim();
            } catch (Throwable t) {
                log("Ouverture TikTok impossible : " + t.getClass().getSimpleName());
                return false;
            }
        }
        String rawLo = raw.toLowerCase(Locale.ROOT);
        int kShort = Math.max(rawLo.indexOf("vt.tiktok.com/"), rawLo.indexOf("vm.tiktok.com/"));
        if (kShort >= 0 && !raw.contains("…") && !raw.endsWith("...")) {
            String sh = raw.substring(kShort).trim();
            if (sh.matches("[A-Za-z0-9_.\\-/?=&%@:]+")) {
                url = "https://" + sh;
            }
        }
        int k = url.isEmpty() ? rawLo.indexOf("tiktok.com/") : -1;
        if (k >= 0) {
            String r = raw.substring("tiktok.com/".length() + k).trim();
            if (!r.isEmpty() && !r.contains("…") && !r.endsWith("...") && !r.equals("@") && r.matches("[A-Za-z0-9_.\\-/?=&%@]+")) {
                url = "https://www.tiktok.com/" + r;
            } else {
                log("Lien TikTok tronqué : " + Rules.clip(raw, 40));
            }
        }
        if (url.isEmpty() && handle != null && !handle.isEmpty() && this.curKind != 2 && handle.matches("[A-Za-z0-9_.]+")) {
            url = "https://www.tiktok.com/@" + handle;
            log("Compte lu dans la fenêtre : @" + handle);
        }
        if (url.isEmpty()) {
            return false;
        }
        String[] pk = {"com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.zhiliaoapp.musically.go"};
        for (String p : pk) {
            try {
                getPackageManager().getPackageInfo(p, 0);
                use = p;
                break;
            } catch (Throwable th) {
            }
        }
        if (use.isEmpty()) {
            return false;
        }
        Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
        i.setPackage(use);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        log("Lien ouvert directement dans TikTok (essai " + this.intentTries + ") : " + Rules.clip(url, 50));
        pushEvent("TikTok ouvert");
        return true;
    }

    private boolean linkIsTikTok(Item link) {
        String n = this.prefs.net();
        if ("tt".equals(n)) {
            return true;
        }
        if ("ig".equals(n)) {
            return false;
        }
        String raw = (link == null || link.raw == null) ? "" : link.raw.toLowerCase(Locale.ROOT);
        return raw.contains("tiktok.com") && !raw.contains("instagram.com");
    }

    private String linkNetOf(Item link) {
        String raw = (link == null || link.raw == null) ? "" : link.raw.toLowerCase(Locale.ROOT);
        if (raw.contains("instagram.com")) {
            return "ig";
        }
        if (raw.contains("tiktok.com")) {
            return "tt";
        }
        if (raw.matches(".*(^|[^a-z0-9])(x\\.com|twitter\\.com)/.*")) {
            return "x";
        }
        if (raw.matches(".*(^|[^a-z0-9])(facebook\\.com|fb\\.com|fb\\.watch|fb\\.me)/.*")) {
            return "fb";
        }
        if (this.curNet.isEmpty()) {
            return "tt".equals(this.prefs.net()) ? "tt" : "ig";
        }
        return this.curNet;
    }

    private String installedPkg(String[] pk) {
        for (String p : pk) {
            try {
                getPackageManager().getPackageInfo(p, 0);
                return p;
            } catch (Throwable th) {
            }
        }
        return "";
    }

    private boolean openXByIntent(Item link, String handle) {
        String raw = "";
        String url = "";
        if (link != null) {
            try {
                raw = link.raw == null ? "" : link.raw.trim();
            } catch (Throwable t) {
                log("Ouverture X impossible : " + t.getClass().getSimpleName());
                return false;
            }
        }
        String lo = raw.toLowerCase(Locale.ROOT);
        int k = Math.max(lo.indexOf("x.com/"), lo.indexOf("twitter.com/"));
        if (k >= 0) {
            String r = raw.substring(raw.indexOf(47, k) + 1).trim();
            if (!r.isEmpty() && !r.contains("…") && !r.endsWith("...") && r.matches("[A-Za-z0-9_.\\-/?=&%@]+")) {
                url = "https://x.com/" + r;
            } else {
                log("Lien X tronqué : " + Rules.clip(raw, 40));
            }
        }
        if (url.isEmpty() && handle != null && !handle.isEmpty() && this.curKind == 1 && handle.matches("[A-Za-z0-9_]+")) {
            url = "https://x.com/" + handle;
            log("Compte lu dans la fenêtre : @" + handle);
        }
        if (url.isEmpty()) {
            return false;
        }
        String use = installedPkg(new String[]{"com.twitter.android", "com.twitter.android.lite"});
        if (use.isEmpty()) {
            return false;
        }
        Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
        i.setPackage(use);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        this.xPostUrl = url;
        log("Lien ouvert directement dans X (essai " + this.intentTries + ") : " + Rules.clip(url, 50));
        pushEvent("X ouvert");
        return true;
    }

    private boolean openFbByIntent(Item link, String handle) {
        String raw = "";
        String url = "";
        if (link != null) {
            try {
                raw = link.raw == null ? "" : link.raw.trim();
            } catch (Throwable t) {
                log("Ouverture Facebook impossible : " + t.getClass().getSimpleName());
                return false;
            }
        }
        String lo = raw.toLowerCase(Locale.ROOT);
        int k = Math.max(lo.indexOf("facebook.com/"), lo.indexOf("fb.com/"));
        if (k >= 0) {
            String r = raw.substring(raw.indexOf(47, k) + 1).trim();
            if (r.isEmpty() || r.contains("…") || r.endsWith("...") || !r.matches("[A-Za-z0-9_.\\-/?=&%@]+")) {
                log("Lien Facebook tronqué : " + Rules.clip(raw, 40));
            } else {
                url = "https://www.facebook.com/" + r;
            }
        }
        if (url.isEmpty()) {
            return false;
        }
        String use = installedPkg(new String[]{"com.facebook.katana", "com.facebook.lite"});
        if (use.isEmpty()) {
            return false;
        }
        Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
        i.setPackage(use);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        log("Lien ouvert directement dans Facebook (essai " + this.intentTries + ") : " + Rules.clip(url, 50));
        pushEvent("Facebook ouvert");
        return true;
    }

    private boolean openLinkByIntent(Item link, String handle) {
        try {
            String ln = linkNetOf(link);
            if ("tt".equals(ln)) {
                return openTikTokByIntent(link, handle);
            }
            if ("x".equals(ln)) {
                return openXByIntent(link, handle);
            }
            if ("fb".equals(ln)) {
                return openFbByIntent(link, handle);
            }
            String raw = "";
            String rest = "";
            if (link != null && link.raw != null) {
                raw = link.raw.trim();
            }
            int k = raw.toLowerCase(Locale.ROOT).indexOf("instagram.com/");
            if (k >= 0) {
                String r = raw.substring("instagram.com/".length() + k).trim();
                if (r.isEmpty() || r.contains("…") || r.endsWith("...") || !r.matches("[A-Za-z0-9_.\\-/?=&%]+")) {
                    log("Lien tronqué ou illisible : " + Rules.clip(raw, 40));
                } else {
                    rest = r;
                }
            }
            if (rest.isEmpty() && handle != null && !handle.isEmpty() && handle.matches("[A-Za-z0-9_.]+")) {
                rest = handle;
                log("Compte lu dans la fenêtre : @" + handle);
            }
            if (rest.isEmpty()) {
                return false;
            }
            Intent i = new Intent("android.intent.action.VIEW", Uri.parse("https://www.instagram.com/" + rest));
            String igP = "com.instagram.android";
            try {
                getPackageManager().getPackageInfo("com.instagram.android", 0);
            } catch (Throwable th) {
                try {
                    getPackageManager().getPackageInfo("com.instagram.lite", 0);
                    igP = "com.instagram.lite";
                } catch (Throwable th2) {
                }
            }
            i.setPackage(igP);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            log("Lien ouvert directement dans Instagram (essai " + this.intentTries + ") : " + Rules.clip(rest, 40));
            pushEvent("Instagram ouvert : " + Rules.clip(rest, 28));
            return true;
        } catch (Throwable t) {
            log("Ouverture directe impossible : " + t.getClass().getSimpleName());
            return false;
        }
    }

    private boolean stillAt(Item link) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        boolean z = false;
        if (root == null) {
            return false;
        }
        Screen f = null;
        try {
            f = scan(root);
            computeDanger(f);
            Item l2 = f.first(LINK);
            if (l2 == null) {
                return false;
            }
            int tol = Math.max(8, link.r.height() / 5);
            if (Math.abs(l2.r.centerX() - link.r.centerX()) <= tol && Math.abs(l2.r.centerY() - link.r.centerY()) <= tol && l2.t.equals(link.t)) {
                z = true;
            }
            return z;
        } finally {
            if (f != null) {
                f.release();
            }
            safeRecycle(root);
        }
    }

    private void trackOwnHandle(Screen s) {
        for (Item i : s.items) {
            if (!i.t.isEmpty()) {
                String h = Rules.prOwnHandle(i.t);
                if (!h.isEmpty()) {
                    this.ownHandle = h;
                    return;
                }
            }
        }
    }

    private Item prBestRow(Screen s) {
        s = s;
        int[] sc = screen();
        float k = sc[0] / 1080.0f;
        Item best = null;
        String bestH = "";
        String bestL = "";
        for (Item x : s.items) {
            if (!Rules.isPrRowTitle(x.t)) {
                sc = sc;
            } else if (!netAllows(Rules.rowNet(x.t))) {
                sc = sc;
            } else if (!kindAllows(Rules.rowNet(x.t), Rules.isXCommentTitle(x.t) ? 3 : Rules.prRowKind(x.t))) {
                sc = sc;
            } else if (this.ttLikeBlockUntil > SystemClock.uptimeMillis() && x.t.contains("tiktok") && (x.t.startsWith("j'aime") || x.t.startsWith("like"))) {
                sc = sc;
            } else if (Rules.isXCommentTitle(x.t) && !this.prefs.xComment()) {
                sc = sc;
            } else if (this.ttLikesHidden && x.t.contains("j'aime") && x.t.contains("tiktok")) {
                sc = sc;
            } else if (x.r.top <= sc[1] * 0.1f) {
                sc = sc;
            } else if (x.r.centerY() > sc[1] * 0.86f) {
                sc = sc;
            } else {
                boolean places = Rules.isPrPlaces(x.t);
                int at = x.t.indexOf(64);
                String h = at >= 0 ? Rules.prHandleOf(x.t.substring(at)) : "";
                for (Item y : s.items) {
                    if (y != x && !y.t.isEmpty()) {
                        int dy = y.r.centerY() - x.r.centerY();
                        if (dy >= (-20.0f) * k && dy <= 110.0f * k) {
                            if (Rules.isPrPlaces(y.t)) {
                                places = true;
                            }
                            if (h.isEmpty()) {
                                h = Rules.prHandleOf(y.t);
                            }
                        }
                    }
                }
                if (places || x.isClk()) {
                    String lk = "";
                    if (h.isEmpty()) {
                        for (Item y2 : s.items) {
                            if (y2 != x && Rules.isPrPlaces(y2.t) && Math.abs(y2.r.centerY() - x.r.centerY()) <= k * 110.0f) {
                                lk = "#" + y2.t.replaceAll("[^0-9]", "");
                                break;
                            }
                        }
                        if (lk.isEmpty()) {
                            lk = "#row:" + x.r.centerY() + ":" + x.t;
                        }
                    }
                    boolean ownTask = !h.isEmpty() && h.equals(this.ownHandle);
                    boolean alreadySkipped = !h.isEmpty()
                            ? this.skipHandles.contains(h)
                            : (!lk.isEmpty() && this.skipHandles.contains(lk));
                    if (!ownTask && !alreadySkipped) {
                        if (best == null || x.r.top < best.r.top) {
                            String bestH2 = h;
                            bestH = bestH2;
                            bestL = lk;
                            best = x;
                        }
                        sc = sc;
                    }
                } else {
                    sc = sc;
                }
            }
            sc = sc;
        }
        this.rowHandle = bestH;
        this.rowKeyL = bestL;
        if (best != null) {
            this.curNet = Rules.rowNet(best.t);
        }
        return best;
    }

    private boolean kindAllows(String net, int k) {
        if (k >= 1 && k <= Rules.KIND_TIKTOK_WATCH) {
            return this.prefs.kindOn(net, k);
        }
        return true;
    }

    private String appNetBlocked(String pkg) {
        String net;
        if (!Rules.isTt(pkg) && !Rules.isX(pkg) && !Rules.isFb(pkg) && !Rules.isIg(pkg)) {
            return null;
        }
        if (Rules.isTt(pkg)) {
            net = "tt";
        } else if (Rules.isX(pkg)) {
            net = "x";
        } else {
            net = Rules.isFb(pkg) ? "fb" : "ig";
        }
        if (netAllows(net) && (this.curKind == 0 || kindAllows(net, this.curKind))) {
            return null;
        }
        return net;
    }

    private void setNetPref(String net, boolean v) {
        if ("tt".equals(net)) {
            this.prefs.setNetTt(v);
            return;
        }
        if ("x".equals(net)) {
            this.prefs.setNetX(v);
        } else if ("fb".equals(net)) {
            this.prefs.setNetFb(v);
        } else {
            this.prefs.setNetIg(v);
        }
    }

    private boolean netAllows(String rn) {
        if ("tt".equals(rn)) {
            return this.prefs.netTt();
        }
        if ("x".equals(rn)) {
            return this.prefs.isPr() && this.prefs.netX();
        }
        if ("fb".equals(rn)) {
            return !this.prefs.isPr() && this.prefs.netFb();
        }
        return this.prefs.netIg();
    }

    private List<Item> prSheetHeadTexts(Screen s, Item recomp) {
        int[] sc = screen();
        float k = sc[0] / 1080.0f;
        List<Item> out = new ArrayList<>();
        for (Item i : s.items) {
            if (!i.t.isEmpty() && !i.edit && i != recomp) {
                int dy = recomp.r.centerY() - i.r.centerY();
                if (dy >= 80.0f * k && dy <= 260.0f * k) {
                    String t = i.t;
                    if (t.length() >= 6 && !t.startsWith("@") && !t.startsWith("en ") && !t.equals("récompense") && !t.equals("compte") && !t.startsWith("places") && !t.startsWith("début")) {
                        out.add(i);
                    }
                }
            }
        }
        return out;
    }

    private boolean prSheetUnknown(Screen s) {
        int n = 0;
        for (Item i : s.items) {
            if (!i.t.isEmpty() && !i.edit) {
                n++;
            }
        }
        String[] t = new String[n];
        int[] cy = new int[n];
        int j = 0;
        for (Item i2 : s.items) {
            if (!i2.t.isEmpty() && !i2.edit) {
                t[j] = i2.t;
                cy[j] = i2.r.centerY();
                j++;
            }
        }
        return Rules.prSheetState(t, cy, ((float) screen()[0]) / 1080.0f) == 2;
    }

    private boolean prForeignTitle(String t) {
        if (!netAllows(Rules.rowNet(t))) {
            return true;
        }
        if (kindAllows(Rules.rowNet(t), Rules.isXCommentTitle(t) ? 3 : Rules.prRowKind(t))) {
            return Rules.isXCommentTitle(t) && !this.prefs.xComment();
        }
        return true;
    }

    private boolean sheetIsTtLike(Screen s) {
        if (!this.pr) {
            return "tt".equals(this.curNet) && this.curKind == 2;
        }
        Item t = prSheetTitle(s);
        return t != null && t.t.contains("tiktok") && (t.t.startsWith("j'aime") || t.t.startsWith("like"));
    }

    private Item bestProofAdd(Screen s) {
        Item best = null;
        int bs = -1;
        for (Item x : s.items) {
            if (!x.t.isEmpty() && !x.edit && Rules.isProofAdd(x.t)) {
                int sc = (x.t.contains("ajouter une capture") ? 20 : 10) + (x.isClk() ? 5 : 0);
                if (best == null || sc > bs || (sc == bs && x.r.top > best.r.top)) {
                    best = x;
                    bs = sc;
                }
            }
        }
        return best;
    }

    private Item prSheetTitle(Screen s) {
        Item recomp = null;
        for (Item i : s.items) {
            if (i.t.equals("récompense")) {
                recomp = i;
                break;
            }
        }
        if (recomp != null) {
            Item known = null;
            for (Item h : prSheetHeadTexts(s, recomp)) {
                if (Rules.isPrRowTitle(h.t) && (known == null || h.r.top < known.r.top)) {
                    known = h;
                }
            }
            if (known != null) {
                return known;
            }
            if (prSheetUnknown(s)) {
                return null;
            }
        }
        Item title = null;
        for (Item i2 : s.items) {
            if (Rules.isPrRowTitle(i2.t) && (recomp == null || i2.r.top < recomp.r.top)) {
                if (title == null || i2.r.top > title.r.top) {
                    title = i2;
                }
            }
        }
        if (recomp == null) {
            return null;
        }
        return title;
    }

    private Item prSheetTitleStrict(Screen s) {
        Item recomp = null;
        for (Item i : s.items) {
            if (i.t.equals("récompense")) {
                recomp = i;
                break;
            }
        }
        if (recomp == null) {
            return null;
        }
        Item known = null;
        for (Item h : prSheetHeadTexts(s, recomp)) {
            if (Rules.isPrRowTitle(h.t) && (known == null || h.r.top < known.r.top)) {
                known = h;
            }
        }
        return known;
    }

    private String prSheetNet(Screen s) {
        Item t = prSheetTitle(s);
        if (t != null) {
            return Rules.rowNet(t.t);
        }
        return this.curNet.isEmpty() ? "ig" : this.curNet;
    }

    private boolean prSheetIsXComment(Screen s) {
        if (!this.pr || !this.prefs.xComment() || !this.prefs.netX()) {
            return false;
        }
        Item t = prSheetTitle(s);
        if (t != null) {
            return Rules.isXCommentTitle(t.t);
        }
        return "x".equals(this.curNet) && s.has(PR_COMMENT);
    }

    private boolean prSheetIsXLike(Screen s) {
        Item t = prSheetTitle(s);
        if (t != null) {
            return Rules.isXLikeTitle(t.t);
        }
        return "x".equals(this.curNet) && (this.curKind == 2 || s.kind() == 2);
    }

    private String prSheetHandle(Screen s) {
        if (prSheetUnknown(s)) {
            return "";
        }
        int[] sc = screen();
        float k = sc[0] / 1080.0f;
        Item recomp = null;
        for (Item i : s.items) {
            if (i.t.equals("récompense")) {
                recomp = i;
                break;
            }
        }
        Item title = null;
        for (Item i2 : s.items) {
            if (Rules.isPrRowTitle(i2.t) && (recomp == null || i2.r.top < recomp.r.top)) {
                if (title == null || i2.r.top > title.r.top) {
                    title = i2;
                }
            }
        }
        if (title == null) {
            return "";
        }
        String best = "";
        int bestDy = Integer.MAX_VALUE;
        for (Item i3 : s.items) {
            if (Rules.isPrHandle(i3.t)) {
                String h = i3.t.substring(1);
                if (!h.equals(this.ownHandle)) {
                    int dy = i3.r.centerY() - title.r.centerY();
                    if (dy >= (-10.0f) * k && dy <= 130.0f * k && (recomp == null || i3.r.top < recomp.r.top)) {
                        if (dy < bestDy) {
                            bestDy = dy;
                            best = h;
                        }
                    }
                }
            }
        }
        return best;
    }

    private long gapAfterTask() {
        this.noScaleNext = true;
        int pe = this.prefs.pauseEvery();
        if (pe > 0 && sessionDone > 0 && sessionDone % pe == 0) {
            long ms = ((long) (this.prefs.pauseMinS() + this.rnd.nextInt((this.prefs.pauseMaxS() - this.prefs.pauseMinS()) + 1))) * 1000;
            setStatus("Pause de " + (ms / 1000) + " s (protection du compte)");
            return ms;
        }
        int a = this.prefs.minGapS();
        int b = this.prefs.maxGapS();
        long minimumMs = ((long) a) * 1000;
        long sampledMs = (((long) (this.rnd.nextInt((b - a) + 1) + a)) * 1000) + ((long) this.rnd.nextInt(500));
        float gapFactor = Math.max(1.0f, this.speedF);
        long ms2 = minimumMs + Math.round((sampledMs - minimumMs) / gapFactor);
        setStatus("En cours · prochaine tâche dans " + (ms2 / 1000) + " s");
        return ms2;
    }

    private void doubleTapForce(float x, float y) {
        try {
            Path p1 = new Path();
            p1.moveTo(x, y);
            Path p2 = new Path();
            p2.moveTo(x, y);
            GestureDescription.Builder b = new GestureDescription.Builder();
            b.addStroke(new GestureDescription.StrokeDescription(p1, 0L, 50L));
            b.addStroke(new GestureDescription.StrokeDescription(p2, 140L, 50L));
            markAct(2500L);
            dispatchGesture(b.build(), null, null);
        } catch (Throwable t) {
            log("Double appui impossible : " + t.getClass().getSimpleName());
        }
    }

    private boolean ttColorSupported() {
        return Build.VERSION.SDK_INT >= 30 && !this.ttShotUnsupported;
    }

    private void ttColorReset() {
        this.ttSampleState = 0;
        this.ttSampleAt = 0L;
        this.ttPreSince = 0L;
        this.ttTaps = 0;
        this.ttHeartRect = null;
    }

    private void ttRequest(Rect rr, long now) {
        if (!ttColorSupported() || this.ttShotBusy || now - this.ttSampleReqAt < 1100 || rr == null) {
            return;
        }
        final Rect r = new Rect(rr);
        this.ttSampleReqAt = now;
        this.ttShotBusy = true;
        try {
            takeScreenshot(0, getMainExecutor(), new TakeScreenshotCallback() { // from class: mg.turbobot.TurboBotService.4
                @Override // android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
                public void onSuccess(ScreenshotResult res) {
                    int tot;
                    try {
                        Bitmap hw = Bitmap.wrapHardwareBuffer(res.getHardwareBuffer(), res.getColorSpace());
                        Bitmap bmp = hw == null ? null : hw.copy(Bitmap.Config.ARGB_8888, false);
                        try {
                            res.getHardwareBuffer().close();
                        } catch (Throwable th) {
                        }
                        if (bmp != null) {
                            int red = 0;
                            int white = 0;
                            int tot2 = 0;
                            int x0 = Math.max(0, r.left);
                            int x1 = Math.min(bmp.getWidth() - 1, r.right);
                            int y0 = Math.max(0, r.top);
                            int y1 = Math.min(bmp.getHeight() - 1, r.bottom);
                            for (int y = y0; y <= y1; y += 3) {
                                int x = x0;
                                while (x <= x1) {
                                    int p = bmp.getPixel(x, y);
                                    int cr = (p >> 16) & 255;
                                    int cg = (p >> 8) & 255;
                                    int cb = p & 255;
                                    int tot3 = tot2 + 1;
                                    Bitmap hw2 = hw;
                                    if (cr <= 200 || cg >= 110 || cb >= 140) {
                                        tot = tot3;
                                    } else {
                                        tot = tot3;
                                        if (cr - cg > 110) {
                                            red++;
                                        }
                                        x += 3;
                                        hw = hw2;
                                        tot2 = tot;
                                    }
                                    if (cr > 215 && cg > 215 && cb > 215) {
                                        white++;
                                    }
                                    x += 3;
                                    hw = hw2;
                                    tot2 = tot;
                                }
                            }
                            bmp.recycle();
                            double ww = 0.0d;
                            double rr2 = tot2 == 0 ? 0.0d : ((double) red) / ((double) tot2);
                            if (tot2 != 0) {
                                ww = ((double) white) / ((double) tot2);
                            }
                            int st = rr2 >= 0.02d ? 2 : (ww < 0.03d || rr2 >= 0.005d) ? 0 : 1;
                            TurboBotService.this.ttSampleState = st;
                            TurboBotService.this.ttSampleAt = SystemClock.uptimeMillis();
                            TurboBotService.this.ttShotFails = 0;
                            TurboBotService.log(new StringBuilder().append("Cœur : couleur : rouge ").append(Math.round(rr2 * 100.0d)).append(" % · blanc ").append(Math.round(100.0d * ww)).append(" % -> ").append(st == 2 ? "ROUGE (aimé)" : st == 1 ? "BLANC (pas aimé)" : "indécis").toString());
                        }
                    } catch (Throwable t) {
                        try {
                            TurboBotService.log("TikTok : lecture de la couleur impossible : " + t.getClass().getSimpleName());
                            TurboBotService turboBotService = TurboBotService.this;
                            int i = turboBotService.ttShotFails + 1;
                            turboBotService.ttShotFails = i;
                            if (i >= 3) {
                                TurboBotService.this.ttShotUnsupported = true;
                            }
                        } finally {
                            TurboBotService.this.ttShotBusy = false;
                        }
                    }
                }

                @Override // android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
                public void onFailure(int code) {
                    TurboBotService.this.ttShotBusy = false;
                    if (code == 3) {
                        return;
                    }
                    TurboBotService.this.ttShotFails++;
                    if (code == 2 || TurboBotService.this.ttShotFails >= 3) {
                        TurboBotService.this.ttShotUnsupported = true;
                        TurboBotService.log("TikTok : capture de couleur refusée (code " + code + ") : appui simple sans lecture de couleur" + (code == 2 ? " ; désactivez puis réactivez le service d'accessibilité TurboBot une fois" : ""));
                    }
                }
            });
        } catch (Throwable t) {
            this.ttShotBusy = false;
            this.ttShotUnsupported = true;
            log("TikTok : capture de couleur indisponible : " + t.getClass().getSimpleName());
        }
    }

    private boolean ttLikeSettled(long now) {
        long el = now - this.ttClickAt;
        if (this.ttHeartRect == null || !ttColorSupported()) {
            return el > 1500;
        }
        if (el < 1200) {
            return false;
        }
        if (this.ttSampleAt > this.ttClickAt + 1100) {
            if (this.ttSampleState == 2) {
                log("TikTok : cœur ROUGE : J'aime confirmé");
                return true;
            }
            if (this.ttSampleState != 1 || this.ttTaps >= 3) {
                return el > 3000;
            }
            this.ttTaps++;
            this.ttClickAt = now;
            log("TikTok : cœur encore BLANC : nouvel appui (" + this.ttTaps + "/3)");
            pushEvent("TikTok : nouvel appui sur le cœur (" + this.ttTaps + "/3)");
            tapForce(this.ttHeartRect.centerX(), this.ttHeartRect.centerY());
            markAct(2000L);
            return false;
        }
        ttRequest(this.ttHeartRect, now);
        return el > 6000;
    }

    private long stepTikTok(Screen s) {
        boolean z;
        boolean done;
        this.igTicks++;
        this.igVisited = true;
        setPhase(2);
        this.intentLaunchedAt = 0L;
        char c = 0;
        this.waitingIg = false;
        long now = SystemClock.uptimeMillis();
        if (this.igSince == 0) {
            this.igSince = now;
        }
        long age = now - this.igSince;
        if (this.followDone && this.needProof && !this.shotTaken && !this.failedLink && !this.abortTask && !this.ttBack) {
            return stepShot();
        }
        if (this.followDone && this.needProof && this.shotTaken
                && this.curKind == Rules.KIND_TIKTOK_WATCH && this.ttWatchAt != 0L
                && !this.failedLink && !this.abortTask && !this.ttBack) {
            long watched = now - this.ttWatchAt;
            if (watched < TIKTOK_WATCH_MS) {
                long remaining = TIKTOK_WATCH_MS - watched;
                setStatus("TikTok : capture faite, retour dans " + Math.max(1, (remaining + 999L) / 1000L) + " s");
                return Math.min(500L, remaining);
            }
        }
        if (this.followDone || this.failedLink || this.abortTask || this.ttBack) {
            return goBack();
        }
        if (s.has(UNAVAIL)) {
            this.abortTask = true;
            log("TikTok : profil / vidéo indisponible : tâche annulée (jamais « Le lien ne fonctionne pas »)");
            return goBack();
        }
        int[] sc = screen();
        boolean feed = false;
        for (Item x : s.items) {
            if (x.t.equals("pour toi") || x.t.equals("for you")) {
                feed = true;
                break;
            }
        }
        boolean watchVideoVisible = false;
        if (this.curKind == Rules.KIND_TIKTOK_WATCH) {
            for (Item x : s.items) {
                if (Rules.isTtHeartNode(x.t) && x.r.centerX() >= sc[0] * 0.72f
                        && x.r.centerY() >= sc[1] * 0.28f && x.r.centerY() <= sc[1] * 0.85f) {
                    watchVideoVisible = true;
                    break;
                }
            }
        }
        if (feed && age > 2500
                && (this.curKind != Rules.KIND_TIKTOK_WATCH || !watchVideoVisible)) {
            if (this.ttRelinks < 1) {
                this.ttRelinks++;
                this.ttBack = true;
                log("TikTok : fil « Pour toi » au lieu de la cible : retour, le lien sera rouvert une seule fois");
                return goBack();
            }
            this.abortTask = true;
            log("TikTok : la cible ne s'ouvre pas (2e fois) : tâche annulée (pas de vérification)");
            pushEvent("TikTok : cible introuvable, tâche annulée");
            return goBack();
        }
        if (age > 45000) {
            this.abortTask = true;
            log("TikTok illisible après 45 s : tâche annulée");
            return goBack();
        }
        if (age >= 9000) {
            logSample("tiktok", s);
        }
        if (this.curKind == Rules.KIND_TIKTOK_WATCH) {
            if (this.ttWatchAt == 0L) {
                if (!watchVideoVisible && age < TIKTOK_CAPTURE_AFTER_MS) {
                    setStatus("TikTok : j'attends l'ouverture de la vidéo…");
                    return 400L;
                }
                this.ttWatchAt = now;
                log(watchVideoVisible
                        ? "TikTok : vidéo ouverte, visionnage pendant 10 s"
                        : "TikTok : écran vidéo stable, visionnage pendant 10 s");
            }
            long watched = now - this.ttWatchAt;
            if (watched < TIKTOK_CAPTURE_AFTER_MS) {
                setStatus("TikTok : visionnage… "
                        + Math.max(1, (TIKTOK_WATCH_MS - watched + 999L) / 1000L) + " s");
                return Math.min(500L, TIKTOK_CAPTURE_AFTER_MS - watched);
            }
            this.followDone = true;
            this.needProof = true;
            setPhase(3);
            log("TikTok : capture pendant les 10 s de visionnage");
            setStatus("TikTok : capture d'écran…");
            return 300L;
        }
        if (this.followClicked) {
            if (this.curKind == 2) {
                done = ttLikeSettled(now);
            } else {
                done = s.has(FOLLOWED);
                if (!done) {
                    boolean fol2 = false;
                    boolean msg2 = false;
                    for (Item x2 : s.items) {
                        if (x2.r.top > 0) {
                            if (Rules.isTtFollowBtn(x2.t) && x2.r.width() >= sc[c] * 0.2f) {
                                fol2 = true;
                            }
                            if (Rules.isTtMessageBtn(x2.t) && x2.r.centerY() < sc[1] * 0.75f && x2.r.width() >= sc[0] * 0.12f) {
                                msg2 = true;
                            }
                            c = 0;
                        }
                    }
                    if (msg2 && !fol2) {
                        done = true;
                    } else if (now - this.ttClickAt > 7000) {
                        if (fol2) {
                            if (this.ttFollowRetry < 1) {
                                this.ttFollowRetry++;
                                this.followClicked = false;
                                log("TikTok : Suivre sans effet après 7 s, nouvel appui");
                                return 400L;
                            }
                            this.abortTask = true;
                            log("TikTok : Suivre sans effet après 2 essais : tâche annulée (pas de vérification)");
                            pushEvent("TikTok : suivre sans effet, annulé");
                            return 400L;
                        }
                        done = true;
                    }
                }
            }
            if (!done) {
                return 300L;
            }
            this.followDone = true;
            setPhase(3);
            setStatus("TikTok : fait, retour à " + this.prefs.siteName() + "…");
            return 300L;
        }
        if (this.curKind == 2) {
            if (age < 1200) {
                setStatus("TikTok : j'attends l'écran…");
                return 300L;
            }
            Item h = null;
            for (Item x3 : s.items) {
                if (Rules.isTtHeartNode(x3.t) && x3.r.centerX() >= sc[0] * 0.72f && x3.r.centerY() >= sc[1] * 0.28f && x3.r.centerY() <= sc[1] * 0.85f && (h == null || x3.r.top < h.r.top)) {
                    h = x3;
                }
            }
            if (h != null) {
                if (this.ttPreSince == 0) {
                    this.ttPreSince = now;
                }
                boolean liked = Rules.isTtLikedNode(h.t);
                if (!liked && ttColorSupported()) {
                    Item h2 = h;
                    if (this.ttSampleAt <= this.ttPreSince) {
                        h = h2;
                        ttRequest(h.r, now);
                        if (now - this.ttPreSince < 3500) {
                            setStatus("TikTok : lecture de la couleur du cœur…");
                            return 250L;
                        }
                    } else {
                        h = h2;
                        if (this.ttSampleState == 2) {
                            liked = true;
                        }
                    }
                }
                if (liked) {
                    this.followDone = true;
                    setPhase(3);
                    log("TikTok : cœur déjà rouge, aucun appui : retour à " + this.prefs.siteName() + " pour vérifier");
                    setStatus("TikTok : déjà aimé, retour à " + this.prefs.siteName() + "…");
                    return 300L;
                }
                if (!igStable(h)) {
                    setStatus("TikTok : j'attends que le cœur arrête de bouger…");
                    return 250L;
                }
                click(h);
                this.ttHeartRect = new Rect(h.r);
                this.ttTaps = 1;
                log("TikTok : J'aime (coeur)");
                z = true;
            } else if (age >= 7000) {
                z = true;
                doubleTapForce(sc[0] * 0.5f, sc[1] * 0.42f);
                log("TikTok : cœur introuvable, double appui sur la vidéo");
            } else {
                setStatus("TikTok : recherche du cœur…");
                return 400L;
            }
            this.followClicked = z;
            this.ttClickAt = now;
            setStatus("TikTok : J'aime");
            return 800L;
        }
        if (s.has(FOLLOWED)) {
            this.followDone = true;
            setPhase(3);
            setStatus("TikTok : déjà suivi, retour à " + this.prefs.siteName() + "…");
            return 300L;
        }
        boolean fol = false;
        boolean msg = false;
        for (Item x4 : s.items) {
            if (x4.r.top > 0) {
                if (Rules.isTtFollowBtn(x4.t) && x4.r.width() >= sc[0] * 0.2f) {
                    fol = true;
                }
                if (Rules.isTtMessageBtn(x4.t) && x4.r.centerY() < sc[1] * 0.75f) {
                    if (x4.r.width() >= sc[0] * 0.12f) {
                        msg = true;
                    }
                }
            }
        }
        if (msg && !fol && !feed && age >= 2500) {
            if (this.ttMsgSince == 0) {
                this.ttMsgSince = now;
            }
            if (now - this.ttMsgSince >= 1200) {
                this.followDone = true;
                setPhase(3);
                log("TikTok : « Message » à la place de « Suivre » : abonnement fait, retour pour vérifier");
                setStatus("TikTok : déjà suivi (Message), retour à " + this.prefs.siteName() + "…");
                return 300L;
            }
            setStatus("TikTok : « Message » vu, je confirme…");
            return 300L;
        }
        this.ttMsgSince = 0L;
        Item f = null;
        for (Item x5 : s.items) {
            if (Rules.isTtFollowBtn(x5.t) && x5.r.top > 0 && x5.r.width() >= sc[0] * 0.2f && (f == null || x5.r.width() > f.r.width())) {
                f = x5;
            }
        }
        if (f != null) {
            if (age < 2000 || !igStable(f)) {
                setStatus("TikTok : j'attends que le profil arrête de bouger…");
                return 250L;
            }
            click(f);
            this.followClicked = true;
            this.ttClickAt = now;
            setStatus("TikTok : Suivre" + (!this.taskHandle.isEmpty() ? " @" + this.taskHandle : ""));
            return 800L;
        }
        setStatus("TikTok : j'attends le profil…");
        return 400L;
    }

    private long xcPrepare(Screen s) {
        boolean ordered;
        int iF;
        int[] sw0;
        List<Item> geo;
        long nowR;
        List<Item> geo2;
        Item head = null;
        Item foot = null;
        for (Item x : s.items) {
            if (x.r.top > 0) {
                if (x.t.startsWith("copiez le commentaire") && (head == null || x.r.top < head.r.top)) {
                    head = x;
                }
                if (x.t.startsWith("publiez-le exactement") && (foot == null || x.r.top < foot.r.top)) {
                    foot = x;
                }
            }
        }
        if (this.xcAcct.isEmpty() && head != null) {
            for (int ix = 0; ix < s.items.size() - 1 && this.xcAcct.isEmpty(); ix++) {
                Item x2 = s.items.get(ix);
                if (!x2.edit && x2.t.equals("compte")) {
                    for (int j = ix + 1; j < Math.min(ix + 4, s.items.size()); j++) {
                        String h = s.items.get(j).t;
                        if (h.matches("@[a-z0-9_]{1,15}")) {
                            this.xcAcct = h.substring(1);
                            break;
                        }
                    }
                }
            }
            if (!this.xcAcct.isEmpty()) {
                log("X : compte de la tâche : @" + this.xcAcct);
                if (!this.xcAcct.equals(this.prefs.xHandle())) {
                    this.prefs.setXHandle(this.xcAcct);
                }
            }
        }
        if (this.commentText.isEmpty()) {
            if (head == null || foot == null) {
                this.xcReadTries++;
                if (this.xcReadTries > 6) {
                    return abandonTask(s, "texte du commentaire X introuvable (cadre « Copiez le commentaire »)");
                }
                setStatus("Commentaire X : j'attends le texte…");
                if (this.xcReadTries == 3) {
                    int[] sw = screen();
                    swipe(sw[0] * 0.5f, sw[1] * 0.45f, sw[0] * 0.5f, sw[1] * 0.7f);
                    return 600L;
                }
                return 600L;
            }
            int[] sw1 = screen();
            long nowR2 = SystemClock.uptimeMillis();
            String sigR = head.r.top + "," + foot.r.top;
            String str = "";
            if (this.xcWaitN < 20) {
                if (!sigR.equals(this.xcSheetSig)) {
                    this.xcSheetSig = sigR;
                    this.xcSheetAt = nowR2;
                    this.xcReadPrev = "";
                    this.xcWaitN++;
                    setStatus("Commentaire X : j'attends que la fenêtre se stabilise…");
                    return 350L;
                }
                if (nowR2 - this.xcSheetAt < 800) {
                    return 250L;
                }
            }
            int ih = s.items.indexOf(head);
            int iF2 = s.items.indexOf(foot);
            boolean ordered2 = ih >= 0 && iF2 > ih;
            this.xcCand.clear();
            List<Item> parts = new ArrayList<>();
            List<Item> geo3 = new ArrayList<>();
            int ix2 = 0;
            while (true) {
                String sigR2 = sigR;
                if (ix2 >= s.items.size()) {
                    break;
                }
                Item x3 = s.items.get(ix2);
                String str2 = str;
                if (x3.edit) {
                    nowR = nowR2;
                    geo2 = geo3;
                } else {
                    nowR = nowR2;
                    if (x3.t.length() < 2) {
                        geo2 = geo3;
                    } else if (x3.r.top <= 0) {
                        geo2 = geo3;
                    } else if (x3.r.top < head.r.bottom - 6) {
                        geo2 = geo3;
                    } else if (x3.r.bottom > foot.r.top + 6) {
                        geo2 = geo3;
                    } else if (x3.t.startsWith("copiez le commentaire") || x3.t.startsWith("publiez-le") || x3.t.startsWith("le texte apparaît") || x3.t.startsWith("copier")) {
                        geo2 = geo3;
                    } else if (x3.t.startsWith("copy")) {
                        geo2 = geo3;
                    } else if (x3.t.startsWith("commenter sur") || x3.t.startsWith("commentaire sur") || x3.t.startsWith("ouvrez la publication") || x3.t.contains(" places :")) {
                        geo2 = geo3;
                    } else if (x3.t.startsWith("x.com/") || x3.t.startsWith("twitter.com/")) {
                        geo2 = geo3;
                    } else if (x3.t.startsWith("https://")) {
                        geo2 = geo3;
                    } else if (x3.r.width() > sw1[0] * 0.95f) {
                        geo2 = geo3;
                    } else {
                        String ca = alnumOnly(x3.t);
                        if (!ca.isEmpty()) {
                            this.xcCand.add(ca);
                        }
                        geo2 = geo3;
                        geo2.add(x3);
                        if (!ordered2 || (ix2 > ih && ix2 < iF2)) {
                            parts.add(x3);
                        }
                    }
                }
                ix2++;
                geo3 = geo2;
                sigR = sigR2;
                str = str2;
                nowR2 = nowR;
            }
            String str3 = str;
            List<Item> geo4 = geo3;
            if (ordered2 && parts.isEmpty() && !geo4.isEmpty()) {
                parts.addAll(geo4);
                ordered = false;
            } else {
                ordered = ordered2;
            }
            this.xcReadHigh = ordered;
            List<Item> keep = new ArrayList<>();
            int i = 0;
            while (i < parts.size()) {
                String pa = alnumOnly(parts.get(i).t);
                boolean sub = pa.isEmpty();
                int ih2 = ih;
                int ih3 = 0;
                while (true) {
                    iF = iF2;
                    if (ih3 >= parts.size() || sub) {
                        break;
                    }
                    if (i == ih3) {
                        sw0 = sw1;
                        geo = geo4;
                    } else {
                        String pb = alnumOnly(parts.get(ih3).t);
                        sw0 = sw1;
                        geo = geo4;
                        if (pb.length() <= pa.length() || !pb.contains(pa)) {
                            boolean sub2 = pb.equals(pa);
                            if (sub2 && ih3 < i) {
                                sub = true;
                            }
                        } else {
                            sub = true;
                        }
                    }
                    ih3++;
                    iF2 = iF;
                    sw1 = sw0;
                    geo4 = geo;
                }
                int[] sw2 = sw1;
                List<Item> geo5 = geo4;
                if (!sub) {
                    keep.add(parts.get(i));
                }
                i++;
                ih = ih2;
                iF2 = iF;
                sw1 = sw2;
                geo4 = geo5;
            }
            Collections.sort(keep, new Comparator<Item>() { // from class: mg.turbobot.TurboBotService.5
                @Override // java.util.Comparator
                public int compare(Item p, Item q) {
                    int d = p.r.top - q.r.top;
                    return d != 0 ? d : p.r.left - q.r.left;
                }
            });
            StringBuilder sbc = new StringBuilder();
            for (Item x4 : keep) {
                String piece = ((x4.raw == null || x4.raw.isEmpty()) ? x4.t : x4.raw).trim();
                if (!piece.isEmpty()) {
                    if (sbc.length() > 0) {
                        sbc.append(' ');
                    }
                    sbc.append(piece);
                }
            }
            if (sbc.length() <= 0) {
                this.xcReadTries++;
                if (this.xcReadTries > 6) {
                    return abandonTask(s, "texte du commentaire X illisible");
                }
                setStatus("Commentaire X : lecture du texte…");
                return 700L;
            }
            String txtR = sbc.toString().trim();
            if (this.xcWaitN < 20 && !txtR.equals(this.xcReadPrev)) {
                this.xcReadPrev = txtR;
                this.xcWaitN++;
                setStatus("Commentaire X : lecture du texte…");
                return 400L;
            }
            this.commentText = txtR;
            log("Commentaire X lu : " + Rules.clip(this.commentText, 40) + (ordered ? str3 : " (ordre de lecture non vérifié)"));
        }
        if (!this.xcCopied) {
            Item icon = null;
            int[] sc = screen();
            if (head != null) {
                for (Item x5 : s.items) {
                    if (x5.t.isEmpty() || x5.t.startsWith("copier") || x5.t.startsWith("copy")) {
                        if (x5.isClk() && x5.r.top > 0 && x5.r.centerX() >= sc[0] * 0.8f && x5.r.centerY() >= head.r.bottom && (foot == null || x5.r.centerY() <= foot.r.top)) {
                            if (icon == null || x5.r.top < icon.r.top) {
                                icon = x5;
                            }
                        }
                    }
                }
            }
            this.xcCopyTries++;
            if (icon == null && head != null && foot != null && this.xcCopyTries >= 2) {
                this.xcCopied = true;
                float cx = sc[0] * 0.873f;
                float cy = (head.r.bottom + foot.r.top) / 2.0f;
                log("Commentaire X : « copier » touché (position)");
                setStatus("Commentaire X : copie du texte");
                xcClipMark();
                tap(cx, cy);
                markAct(1500L);
                return 1000L;
            }
            if (icon != null) {
                this.xcCopied = true;
                log("Commentaire X : « copier » touché");
                setStatus("Commentaire X : copie du texte");
                xcClipMark();
                click(icon);
                markAct(1500L);
                return 1000L;
            }
            if (this.xcCopyTries >= 3) {
                this.xcCopied = true;
                log("Commentaire X : icône « copier » introuvable (le texte sera saisi directement)");
                return 0L;
            }
            return 500L;
        }
        return 0L;
    }

    private boolean xcReopenPost() {
        if (this.xcReopened || this.xPostUrl.isEmpty()) {
            return false;
        }
        this.xcReopened = true;
        try {
            String use = installedPkg(new String[]{"com.twitter.android", "com.twitter.android.lite"});
            if (use.isEmpty()) {
                return false;
            }
            Intent i = new Intent("android.intent.action.VIEW", Uri.parse(this.xPostUrl));
            i.setPackage(use);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            log("X : publication rouverte : " + Rules.clip(this.xPostUrl, 50));
            markAct(2500L);
            return true;
        } catch (Throwable t) {
            log("X : réouverture impossible : " + t.getClass().getSimpleName());
            return false;
        }
    }

    private long stepXComment(Screen s, long now, long age, int[] sc) {
        boolean z;
        Item open;
        Iterator<Item> it;
        boolean shortTxt;
        boolean shortTxt2;
        if (this.commentText.isEmpty()) {
            this.abortTask = true;
            log("Commentaire X : texte inconnu (non lu dans PR.SOCIAL) : tâche abandonnée");
            return 500L;
        }
        String key = Rules.norm(this.commentText);
        String probe = alnumOnly(key);
        if (probe.length() > 16) {
            probe = probe.substring(0, 16);
        }
        String probe2 = probe;
        Item lowEdit = null;
        Item lowEdit2 = null;
        for (Item x : s.items) {
            if (x.edit && x.r.top > 0) {
                if (x.r.centerY() > sc[1] * 0.6f) {
                    if (lowEdit == null) {
                        lowEdit = x;
                    }
                } else if (lowEdit2 == null) {
                    lowEdit2 = x;
                }
            }
        }
        if (!this.cmSent) {
            Item lowEdit3 = lowEdit;
            if (lowEdit2 == null) {
                Item open2 = null;
                for (Item x2 : s.items) {
                    if (!x2.edit && x2.r.top > 0 && (x2.t.startsWith("postez votre réponse") || x2.t.startsWith("postez votre reponse") || x2.t.startsWith("post your reply"))) {
                        open2 = x2;
                        break;
                    }
                }
                if (open2 == null && lowEdit3 != null) {
                    open2 = lowEdit3;
                }
                if (open2 == null && age > 6000) {
                    Iterator<Item> it2 = s.items.iterator();
                    open = open2;
                    while (it2.hasNext()) {
                        Item x3 = it2.next();
                        if (x3.edit) {
                            it = it2;
                        } else {
                            it = it2;
                            if (x3.r.top > sc[1] * 0.25f) {
                                if ((x3.t.endsWith("répondre") || x3.t.endsWith(". reply") || x3.t.equals("répondre") || x3.t.equals("reply")) && (open == null || x3.r.top < open.r.top)) {
                                    open = x3;
                                }
                                it2 = it;
                            }
                        }
                        it2 = it;
                    }
                } else {
                    open = open2;
                }
                if (open == null || now - this.cmAt <= 2200) {
                    if (age > 12000) {
                        logSample("x-commentaire", s);
                    }
                    setStatus("X : j'attends la publication…");
                    return 700L;
                }
                this.cmAt = now;
                setStatus("X : ouverture de la réponse");
                click(open);
                return 1100L;
            }
            if (!this.cmTyped) {
                if (this.xcCopied && !this.cmPasteTried) {
                    this.cmPasteTried = true;
                    boolean pasted = false;
                    try {
                        if (lowEdit2.node != null) {
                            lowEdit2.node.performAction(1);
                            pasted = lowEdit2.node.performAction(32768);
                        }
                    } catch (Throwable th) {
                    }
                    this.cmAt = now;
                    log("Commentaire X : collage du texte copié (" + (pasted ? "ok" : "refusé") + ")");
                    setStatus("X : collage du commentaire");
                    return 900L;
                }
                if (this.cmPasteTried && !this.cmPasteChecked) {
                    this.cmPasteChecked = true;
                    String paste = alnumOnly(lowEdit2.t);
                    if (paste.equals(alnumOnly(key))) {
                        this.cmTyped = true;
                        this.cmAt = now;
                        log("Commentaire X collé : texte identique, vérifié");
                        return 500L;
                    }
                    boolean markerLeft = paste.contains("turbocopieenattente");
                    boolean known = false;
                    if (!markerLeft && paste.length() >= 6) {
                        for (String cd : this.xcCand) {
                            if (cd.equals(paste)) {
                                known = true;
                                break;
                            }
                        }
                    }
                    if (known) {
                        if (lowEdit2.raw != null && !lowEdit2.raw.trim().isEmpty()) {
                            this.commentText = lowEdit2.raw.trim();
                        }
                        this.cmTyped = true;
                        this.cmAt = now;
                        log("Commentaire X collé : texte du cadre « Copiez le commentaire » (lecture corrigée), vérifié");
                        return 500L;
                    }
                    if (markerLeft) {
                        log("Commentaire X : la copie n'a pas abouti (presse-papiers inchangé) : saisie directe du texte lu");
                    } else {
                        log("Commentaire X : le collage ne donne pas le texte attendu : saisie directe du texte lu");
                    }
                }
                setStatus("X : saisie du commentaire");
                if (setEditText(lowEdit2, this.commentText)) {
                    this.cmTyped = true;
                    this.cmAt = now;
                    log("Commentaire X saisi : " + Rules.clip(this.commentText, 30));
                    return 1100L;
                }
                this.cmTypeTries++;
                if (this.cmTypeTries > 4) {
                    this.abortTask = true;
                    log("Saisie du commentaire X impossible : tâche abandonnée");
                    return 700L;
                }
                return 700L;
            }
            if (this.prefs.testMode()) {
                stopInternal("mode test : commentaire saisi, non envoyé");
                return 1000L;
            }
            Item send = null;
            for (Item x4 : s.items) {
                if (!x4.edit && x4.r.top > 0 && x4.r.centerX() >= sc[0] * 0.55f && x4.r.centerY() <= sc[1] * 0.25f) {
                    if (x4.t.equals("répondre") || x4.t.equals("reply") || x4.t.equals("poster") || x4.t.equals("publier")) {
                        send = x4;
                        break;
                    }
                }
            }
            setStatus("X : envoi de la réponse");
            if (this.cmSendPhase == 0) {
                this.cmSendPhase = 1;
                setOverlayHidden(true);
                this.xcHudHold = true;
                this.xcHudHoldAt = now;
                log("X : bloc flottant masqué (jusqu'au retour sur PR.SOCIAL) pour toucher « Répondre »");
                return 450L;
            }
            boolean sentOk = false;
            if (send != null && send.clk != null) {
                try {
                    sentOk = send.clk.performAction(16);
                } catch (Throwable th2) {
                }
            }
            if (sentOk) {
                z = true;
            } else if (send != null) {
                click(send);
                z = true;
            } else {
                z = true;
                tap(sc[0] * 0.84f, sc[1] * 0.079f);
            }
            this.cmSent = z;
            this.cmAt = now;
            this.cmSendPhase = 0;
            return 250L;
        }
        if (!this.xcDupSeen) {
            for (Item x5 : s.items) {
                if (x5.t.startsWith("post non envoyé") || x5.t.startsWith("post non envoye") || x5.t.contains("déjà dit") || x5.t.contains("deja dit") || x5.t.contains("already said")) {
                    this.xcDupSeen = true;
                    log("X : « déjà dit » : ma réponse existe déjà, je rouvre la publication pour la retrouver");
                    setStatus("X : réponse déjà publiée, je la retrouve…");
                    this.cmAt = now;
                    xcReopenPost();
                    return 1800L;
                }
            }
        }
        if (now - this.cmAt < 12000 && now - this.xcViewAt > 3000) {
            for (Item x6 : s.items) {
                if (!x6.edit && x6.r.top > 0 && (x6.t.equals("voir le post") || x6.t.equals("voir la publication") || x6.t.equals("voir le tweet") || x6.t.equals("view post") || x6.t.equals("view") || x6.t.equals("afficher"))) {
                    this.xcViewAt = now;
                    log("X : « " + Rules.clip(x6.raw, 20) + " » touché (ma réponse)");
                    click(x6);
                    return 900L;
                }
            }
        }
        if (lowEdit2 == null) {
            String stamp = xcMyDetailStamp(s);
            if (stamp != null) {
                if (this.xcDetailAt == 0) {
                    this.xcDetailAt = now;
                }
                boolean own = false;
                for (Item x7 : s.items) {
                    if (!x7.edit && (x7.t.equals("booster") || x7.t.equals("boost") || x7.t.equals("promote") || x7.t.equals("promouvoir"))) {
                        own = true;
                        break;
                    }
                }
                if (now - this.xcDetailAt < (own ? 1000L : 3000L)) {
                    setStatus("X : ma réponse est ouverte, j'attends qu'elle s'affiche…");
                    return 300L;
                }
                this.followDone = true;
                setPhase(3);
                log("X : page de ma réponse reconnue (« " + Rules.clip(stamp, 24) + " ») " + (own ? "« Booster » vu" : "propriétaire non confirmé") + " : capture");
                setStatus("X : réponse publiée, capture…");
                return 600L;
            }
            this.xcDetailAt = 0L;
        }
        if (lowEdit2 == null) {
            Item mine = null;
            boolean shortTxt3 = probe2.length() < 8;
            String myH = xcMyHandle();
            int ix = 0;
            while (ix < s.items.size()) {
                Item x8 = s.items.get(ix);
                if (x8.edit) {
                    shortTxt = shortTxt3;
                } else if (x8.r.top > 0) {
                    String a = alnumOnly(x8.t);
                    if (shortTxt3) {
                        if (a.equals(probe2)) {
                            shortTxt = shortTxt3;
                        } else {
                            if (a.endsWith(probe2)) {
                                shortTxt = shortTxt3;
                                if (a.length() < probe2.length() + 40) {
                                }
                            } else {
                                shortTxt = shortTxt3;
                            }
                            shortTxt2 = false;
                        }
                        shortTxt2 = true;
                    } else {
                        shortTxt = shortTxt3;
                        shortTxt2 = a.contains(probe2);
                    }
                    if (shortTxt2 && x8.r.centerY() >= sc[1] * 0.14f && x8.r.centerY() <= sc[1] * 0.8f) {
                        String ch = xcCellHandle(s, ix);
                        if (!myH.isEmpty() && ch.equals(myH)) {
                            mine = x8;
                            break;
                        }
                        if (!myH.isEmpty() && !ch.isEmpty()) {
                            if (now - this.cmAt < 10000) {
                            }
                        }
                        if (mine == null) {
                            mine = x8;
                        }
                    }
                } else {
                    shortTxt = shortTxt3;
                }
                ix++;
                shortTxt3 = shortTxt;
            }
            if (mine != null) {
                if (!igStable(mine)) {
                    setStatus("X : j'attends que la réponse se stabilise…");
                    return 300L;
                }
                if (!this.xcMineClicked && this.xcViewAt == 0) {
                    this.xcMineClicked = true;
                    this.xcMineClickAt = now;
                    log("X : ma réponse est apparue : touchée");
                    setStatus("X : j'ouvre ma réponse…");
                    xcOpenCell(mine, false);
                    return 1300L;
                }
                if (this.xcViewAt != 0 || this.xcMineClickAt == 0 || now - this.xcMineClickAt >= 3500) {
                    if (this.xcViewAt == 0 && this.xcMineClickAt != 0 && this.xcMineRetries < 1) {
                        this.xcMineRetries++;
                        this.xcMineClickAt = now;
                        log("X : ma réponse ne s'est pas ouverte : 2e essai");
                        xcOpenCell(mine, true);
                        return 1300L;
                    }
                    if (this.xcViewAt == 0 && this.xcMineClickAt != 0 && now - this.xcMineClickAt < 3500) {
                        return 400L;
                    }
                    this.followDone = true;
                    setPhase(3);
                    log("X : réponse visible : capture");
                    setStatus("X : réponse publiée, capture…");
                    return 600L;
                }
                setStatus("X : j'attends l'ouverture de ma réponse…");
                return 400L;
            }
        }
        long since = now - this.cmAt;
        if (since < 2500) {
            setStatus("X : envoi de la réponse…");
            return 250L;
        }
        if (since > 12000) {
            logSample("x-réponse", s);
        }
        if (since > 30000) {
            this.abortTask = true;
            log("X : réponse non retrouvée après 30 s : tâche abandonnée");
            return 500L;
        }
        if (since > 9000 && lowEdit2 == null && !this.xcReopened && xcReopenPost()) {
            this.cmAt = now;
            return 1800L;
        }
        if (since > 9000 && lowEdit2 == null && now - this.xcScrollAt > 1800) {
            this.xcScrollAt = now;
            setStatus("X : je cherche ma réponse…");
            swipe(sc[0] * 0.5f, sc[1] * 0.72f, sc[0] * 0.5f, sc[1] * 0.46f);
            return 350L;
        }
        return 350L;
    }

    private long prChipStep(Screen screen, long j) {
        String str;
        if ((this.prefs.netIg() ? 1 : 0) + (this.prefs.netTt() ? 1 : 0) + (this.prefs.netX() ? 1 : 0) == 1) {
            if (this.prefs.netIg()) {
                str = "ig";
            } else {
                str = this.prefs.netTt() ? "tt" : "x";
            }
        } else {
            str = "tous";
        }
        if (str.equals("tous") && (this.prChipLast.isEmpty() || this.prChipLast.equals("tous"))) {
            return 0L;
        }
        if (str.equals(this.prChipLast) && j - this.prChipAt < 600000) {
            return 0L;
        }
        if (j - this.prChipAt > 600000) {
            this.prChipTries = 0;
        }
        if (this.prChipTries < 3 && j - this.prChipAt >= 4000) {
            int[] iArrScreen = screen();
            Item item = null;
            for (Item item2 : screen.items) {
                if (!item2.edit && !item2.t.isEmpty()) {
                    if (item2.r.top <= 0) {
                        continue;
                    } else if (item2.r.centerY() >= iArrScreen[1] * 0.14f && item2.r.centerY() <= iArrScreen[1] * 0.31f && item2.r.width() <= iArrScreen[0] * 0.3f) {
                        if (item2.isClk() || item2.node != null) {
                            if (Rules.prChipNet(item2.t).equals(str)) {
                                item = item2;
                                break;
                            }
                        }
                    }
                }
            }
            if (item == null) {
                return 0L;
            }
            this.prChipTries++;
            this.prChipAt = j;
            this.prChipLast = str;
            log("Filtre réseau : puce « " + Rules.clip(item.t, 16) + " » touchée (" + (str.equals("tous") ? "retour à Tous" : "un seul réseau coché") + ")");
            setStatus("Filtre réseau : " + Rules.clip(item.t, 16));
            clickWeb(item);
            return 1600L;
        }
        return 0L;
    }

    private void xcResetState() {
        this.xcSheetSig = "";
        this.xcReadPrev = "";
        this.xcSheetAt = 0L;
        this.xcDetailAt = 0L;
        this.xcWaitN = 0;
        this.xcReadHigh = false;
        this.xcCand.clear();
        this.xcMineClickAt = 0L;
        this.xcMineRetries = 0;
        this.xcAcct = "";
    }

    private String xcMyHandle() {
        return !this.xcAcct.isEmpty() ? this.xcAcct : this.prefs.xHandle().toLowerCase(Locale.ROOT);
    }

    private String xcCellHandle(Screen s, int idx) {
        for (int j = idx - 1; j >= 0 && j >= idx - 8; j--) {
            String t = s.items.get(j).t;
            if (!t.equals("partager") && !t.equals("share")) {
                if (t.matches("@[a-z0-9_]{1,15}")) {
                    return t.substring(1);
                }
            } else {
                return "";
            }
        }
        return "";
    }

    private void xcOpenCell(Item it, boolean forceTap) {
        boolean ok = false;
        if (!forceTap && it.clk != null) {
            try {
                ok = it.clk.performAction(16);
            } catch (Throwable th) {
            }
        }
        log("Clic « " + Rules.clip(it.t, 24) + " » " + (ok ? "(cellule)" : "(début du texte)") + " " + it.r.centerX() + "," + it.r.top);
        if (ok) {
            markAct(2200L);
            return;
        }
        float px = it.r.left + Math.min(it.r.width() * 0.12f, 70.0f);
        float py = it.r.top + Math.min(it.r.height() * 0.25f, 40.0f);
        tap(px, py);
        markAct(2200L);
    }

    private void xcClipMark() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("c", "turbo-copie-en-attente"));
            }
        } catch (Throwable th) {
        }
    }

    private String xcMyDetailStamp(Screen s) {
        Calendar c = Calendar.getInstance();
        int nowMin = (c.get(11) * 60) + c.get(12);
        int nowDay = c.get(5);
        for (Item x : s.items) {
            if (!x.edit && x.r.top > 0 && !x.t.isEmpty() && Rules.stampIsNow(x.t, nowMin, nowDay, 8)) {
                return x.raw.isEmpty() ? x.t : x.raw;
            }
        }
        return null;
    }

    private static String alnumOnly(String t) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                b.append(c);
            }
        }
        return b.toString();
    }

    private long stepX(Screen s) {
        this.igTicks++;
        this.igVisited = true;
        setPhase(2);
        this.intentLaunchedAt = 0L;
        this.waitingIg = false;
        long now = SystemClock.uptimeMillis();
        if (this.igSince == 0) {
            this.igSince = now;
        }
        long age = now - this.igSince;
        if (this.followDone && this.needProof && !this.shotTaken && !this.failedLink && !this.abortTask) {
            return stepShot();
        }
        if (this.followDone || this.failedLink || this.abortTask) {
            return goBack();
        }
        Iterator<Item> it = s.items.iterator();
        while (it.hasNext()) {
            if (Rules.isXUnavailable(it.next().t)) {
                this.abortTask = true;
                log("X : compte / publication indisponible : tâche annulée (jamais « Le lien ne marche pas »)");
                return goBack();
            }
        }
        if (age > (this.curKind == 3 ? 75000L : 40000L)) {
            this.abortTask = true;
            log("X illisible après " + (this.curKind == 3 ? 75 : 40) + " s : tâche annulée");
            return goBack();
        }
        if (age >= 9000) {
            logSample("x", s);
        }
        int[] sc = screen();
        if (this.curKind == 3) {
            return stepXComment(s, now, age, sc);
        }
        if (!this.followClicked) {
            if (this.curKind != 2) {
                for (Item x : s.items) {
                    if (Rules.isXFollowed(x.t) && x.r.top > 0 && x.r.centerY() > sc[1] * 0.08f && x.r.centerY() < sc[1] * 0.6f && x.r.width() >= sc[0] * 0.05f) {
                        this.followDone = true;
                        setPhase(3);
                        setStatus("X : déjà abonné, retour à " + this.prefs.siteName() + "…");
                        return 300L;
                    }
                }
                Item f = null;
                for (Item x2 : s.items) {
                    if (Rules.isXFollowBtn(x2.t) && x2.r.top > 0 && x2.r.centerY() >= sc[1] * 0.1f && x2.r.centerY() <= sc[1] * 0.7f && x2.r.width() >= sc[0] * 0.05f && (f == null || x2.r.top < f.r.top)) {
                        f = x2;
                    }
                }
                if (f != null) {
                    if (age < 2000 || !igStable(f)) {
                        setStatus("X : j'attends que le profil arrête de bouger…");
                        return 250L;
                    }
                    click(f);
                    this.followClicked = true;
                    this.ttClickAt = now;
                    log("X : Suivre" + (!this.taskHandle.isEmpty() ? " @" + this.taskHandle : ""));
                    setStatus("X : Suivre" + (this.taskHandle.isEmpty() ? "" : " @" + this.taskHandle));
                    return 800L;
                }
                setStatus("X : j'attends le profil…");
                return 500L;
            }
            if (age < 2500) {
                setStatus("X : j'attends que la publication se charge…");
                return 300L;
            }
            for (Item x3 : s.items) {
                if (Rules.isXLiked(x3.t) && x3.r.top > 0 && x3.r.centerY() > sc[1] * 0.1f && x3.r.centerY() < sc[1] * 0.92f) {
                    this.followDone = true;
                    log("X : publication déjà aimée");
                    return 300L;
                }
            }
            Item h = null;
            for (Item x4 : s.items) {
                if (Rules.isXLikeBtn(x4.t) && x4.r.top > 0 && x4.r.centerY() >= sc[1] * 0.12f && x4.r.centerY() <= sc[1] * 0.92f && (h == null || x4.r.top < h.r.top)) {
                    h = x4;
                }
            }
            if (h == null) {
                setStatus("X : recherche du coeur…");
                return 500L;
            }
            if (!igStable(h)) {
                setStatus("X : j'attends que la publication arrête de bouger…");
                return 250L;
            }
            this.xLikeBtnText = h.t;
            this.xLikeBtnY = h.r.centerY();
            click(h);
            this.followClicked = true;
            this.ttClickAt = now;
            log("X : J'aime (coeur)");
            setStatus("X : J'aime");
            return 800L;
        }
        boolean done = false;
        if (this.curKind == 2) {
            for (Item x5 : s.items) {
                if (x5.r.top > 0 && x5.r.centerY() >= sc[1] * 0.1f && x5.r.centerY() <= sc[1] * 0.92f) {
                    if (Rules.isXLiked(x5.t)) {
                        done = true;
                        break;
                    }
                }
            }
            if (!done && now - this.ttClickAt > 1400) {
                boolean still = false;
                for (Item x6 : s.items) {
                    if (x6.r.top > 0 && x6.t.equals(this.xLikeBtnText) && Math.abs(x6.r.centerY() - this.xLikeBtnY) < sc[1] * 0.04f) {
                        still = true;
                        break;
                    }
                }
                if (!still) {
                    done = true;
                }
            }
            if (done) {
                log("X : J'aime vérifié (le coeur a changé)");
            } else if (now - this.ttClickAt > 5000) {
                if (this.xLikeRetries < 1) {
                    this.xLikeRetries++;
                    this.followClicked = false;
                    log("X : J'aime non confirmé : nouvel essai");
                    return 400L;
                }
                this.abortTask = true;
                log("X : J'aime non confirmé après 2 essais : tâche annulée");
                return goBack();
            }
        } else {
            done = now - this.ttClickAt > 2200;
            if (!done) {
                for (Item x7 : s.items) {
                    if (Rules.isXFollowed(x7.t) && x7.r.top > 0) {
                        done = true;
                        break;
                    }
                }
            }
        }
        if (done) {
            this.followDone = true;
            setPhase(3);
            setStatus("X : fait, retour à " + this.prefs.siteName() + "…");
            return 300L;
        }
        return 300L;
    }

    private long stepFacebook(Screen s) {
        this.igTicks++;
        this.igVisited = true;
        setPhase(2);
        this.intentLaunchedAt = 0L;
        this.waitingIg = false;
        long now = SystemClock.uptimeMillis();
        if (this.igSince == 0) {
            this.igSince = now;
        }
        long age = now - this.igSince;
        boolean optSheet = false;
        Iterator<Item> it = s.items.iterator();
        while (it.hasNext()) {
            if (Rules.isFbOptionsSheet(it.next().t)) {
                optSheet = true;
                break;
            }
        }
        if (optSheet && !this.failedLink && !this.abortTask) {
            if (!this.followDone) {
                this.followDone = true;
                setPhase(3);
            }
            if (this.fbSheetBacks < 5) {
                this.fbSheetBacks++;
                log("Facebook : fenêtre d'options de suivi (profil déjà suivi) : fermée par Retour (" + this.fbSheetBacks + "/5), rien touché dedans");
                setStatus("Facebook : suivi acquis, je ferme la fenêtre d'options…");
                performGlobalAction(1);
                markAct(1500L);
                return 1100L;
            }
        }
        if (this.followDone && this.needProof && !this.shotTaken && !this.failedLink && !this.abortTask) {
            return stepShot();
        }
        if (this.followDone || this.failedLink || this.abortTask) {
            return goBack();
        }
        Iterator<Item> it2 = s.items.iterator();
        while (it2.hasNext()) {
            if (Rules.isFbUnavailable(it2.next().t)) {
                this.abortTask = true;
                log("Facebook : page indisponible : tâche annulée (jamais « Le lien ne marche pas »)");
                return goBack();
            }
        }
        if (age > 45000) {
            this.abortTask = true;
            log("Facebook illisible après 45 s : tâche annulée");
            return goBack();
        }
        if (age >= 9000) {
            logSample("facebook", s);
        }
        int[] sc = screen();
        Item done = null;
        for (Item x : s.items) {
            if (Rules.isFbFollowed(x.t) && x.r.top > 0) {
                if (x.r.centerY() >= sc[1] * 0.12f && x.r.centerY() <= sc[1] * 0.72f) {
                    if (x.r.width() >= sc[0] * 0.12f) {
                        done = x;
                        break;
                    }
                }
            }
        }
        if (done != null) {
            if (this.followClicked && now - this.ttClickAt < 1500) {
                setStatus("Facebook : j'attends l'affichage de « " + Rules.clip(done.raw, 12) + " »…");
                return 300L;
            }
            this.followDone = true;
            setPhase(3);
            log("Facebook : « " + Rules.clip(done.raw, 14) + " » affiché : " + (this.needProof ? "capture du profil" : "retour"));
            setStatus("Facebook : fait, " + (this.needProof ? "capture du profil…" : "retour à " + this.prefs.siteName() + "…"));
            return 400L;
        }
        Item f = null;
        for (Item x2 : s.items) {
            if (Rules.isFbFollowBtn(x2.t) && x2.r.top > 0 && x2.r.width() >= sc[0] * 0.45f && x2.r.centerY() >= sc[1] * 0.12f && x2.r.centerY() <= sc[1] * 0.8f) {
                if (f == null || x2.r.width() > f.r.width()) {
                    f = x2;
                }
            }
        }
        if (f == null) {
            for (Item x3 : s.items) {
                if (Rules.isFbFollowBtn(x3.t) && x3.r.top > 0 && x3.r.width() >= sc[0] * 0.22f && x3.r.centerY() >= sc[1] * 0.12f && x3.r.centerY() <= sc[1] * 0.66f && (f == null || x3.r.top < f.r.top)) {
                    f = x3;
                }
            }
        }
        if (f == null) {
            if (this.fbMoreTries > 0 && now - this.fbMoreAt < 15000) {
                Item mf = null;
                boolean menuOpen = false;
                for (Item x4 : s.items) {
                    if (x4.t.startsWith("bloquer") || x4.t.startsWith("signaler") || x4.t.contains("copier le lien") || x4.t.startsWith("block") || x4.t.startsWith("report") || x4.t.contains("copy link") || x4.t.startsWith("ne plus suivre") || x4.t.startsWith("unfollow")) {
                        menuOpen = true;
                        break;
                    }
                }
                for (Item x5 : s.items) {
                    if (!menuOpen) {
                        break;
                    }
                    if (!x5.edit && x5.r.top > 0 && Rules.isFbMenuFollow(x5.t) && x5.r.centerY() >= sc[1] * 0.3f && x5.r.centerY() <= sc[1] * 0.97f && x5.r.width() >= sc[0] * 0.45f) {
                        if (mf == null || x5.r.top > mf.r.top) {
                            mf = x5;
                        }
                    }
                }
                if (mf != null && this.fbMenuClicks < 3) {
                    this.fbMenuClicks++;
                    click(mf);
                    this.followClicked = true;
                    this.ttClickAt = now;
                    log("Facebook : menu « ··· » → « " + Rules.clip(mf.raw, 20) + " »");
                    setStatus("Facebook : Suivre (menu)");
                    return 1000L;
                }
            }
            if (age > 6000 && this.fbMoreTries < 3 && now - this.fbMoreAt > 5000) {
                Item more = null;
                for (Item x6 : s.items) {
                    if (!x6.edit && x6.r.top > 0 && Rules.isFbMoreBtn(x6.t) && x6.r.centerY() >= sc[1] * 0.05f && x6.r.centerY() <= sc[1] * 0.62f && x6.r.width() <= sc[0] * 0.3f && (more == null || Math.abs(x6.r.centerY() - (sc[1] * 0.45f)) < Math.abs(more.r.centerY() - (sc[1] * 0.45f)))) {
                        more = x6;
                    }
                }
                if (more != null) {
                    this.fbMoreTries++;
                    this.fbMoreAt = now;
                    this.fbMenuClicks = 0;
                    click(more);
                    log("Facebook : pas de bouton « Suivre » : menu « " + Rules.clip(more.raw, 14) + " » (" + this.fbMoreTries + "/3)");
                    setStatus("Facebook : menu « ··· »");
                    return 1200L;
                }
                if (age > 9000) {
                    logSample("facebook-sans-suivre", s);
                }
            }
            setStatus("Facebook : j'attends le profil…");
            return 500L;
        }
        if (this.followClicked && now - this.ttClickAt < 6000) {
            setStatus("Facebook : j'attends le résultat…");
            return 400L;
        }
        if (this.followClicked) {
            this.followRetries++;
            if (this.followRetries >= 3) {
                this.abortTask = true;
                log("Facebook : Suivre sans effet après 3 essais : tâche annulée (pas de vérification)");
                pushEvent("Facebook : suivre sans effet, annulé");
                return 400L;
            }
        }
        if (age < 2000 || !igStable(f)) {
            setStatus("Facebook : j'attends que le profil arrête de bouger…");
            return 250L;
        }
        click(f);
        this.followClicked = true;
        this.ttClickAt = now;
        log("Facebook : Suivre");
        setStatus("Facebook : Suivre");
        return 900L;
    }

    private boolean igStable(Item t) {
        long n = SystemClock.uptimeMillis();
        int y = t.r.centerY();
        if (this.stabY >= 0 && Math.abs(y - this.stabY) <= 8) {
            return n - this.stabSince >= 800;
        }
        this.stabY = y;
        this.stabSince = n;
        return false;
    }

    private long stepInstagram(Screen s) {
        this.igTicks++;
        this.igVisited = true;
        setPhase(2);
        this.intentLaunchedAt = 0L;
        this.waitingIg = false;
        long nowIg = SystemClock.uptimeMillis();
        if (this.igSince == 0) {
            this.igSince = nowIg;
        }
        long igAge = nowIg - this.igSince;
        if (s.has(BLOCKED)) {
            stopInternal("Instagram a limité l'action (réessayez plus tard, baissez la limite/jour)");
            return 1000L;
        }
        if (this.abortTask && !this.abortDumped) {
            this.abortDumped = true;
            autoDump("Instagram : tâche abandonnée (écran Instagram)");
        }
        if (this.followDone && this.needProof && !this.shotTaken && !this.failedLink && !this.abortTask) {
            return stepShot();
        }
        if (this.followDone || this.failedLink || this.abortTask) {
            return goBack();
        }
        if (s.has(UNAVAIL)) {
            if (!this.curLinkKey.isEmpty()) {
                this.badLinks.add(this.curLinkKey);
            }
            this.abortTask = true;
            log("Profil/publication indisponible : tâche annulée (jamais « Le lien ne marche pas »)");
            return goBack();
        }
        if (!s.has(RESTRICTED)) {
            if (this.curKind == 2) {
                return stepInstagramLike(s);
            }
            if (this.curKind == 3) {
                return stepInstagramComment(s);
            }
            for (Item x : s.items) {
                if (!x.t.isEmpty() && x.r.top > 0 && Rules.isFollowAnyway(x.t)) {
                    if (nowIg - this.lastExamineAt <= 1200) {
                        return 350L;
                    }
                    this.lastExamineAt = nowIg;
                    log("« Connaissez-vous… ? » : Suivre quand même");
                    click(x);
                    this.followClicked = true;
                    this.igClickAt = nowIg;
                    setStatus("Instagram : Suivre quand même (confirmation)");
                    return 700L;
                }
            }
            long subWait = igSubscribeRecovery(s, nowIg);
            if (subWait > 0) {
                return subWait;
            }
            Item f = null;
            boolean examine = s.has(EXAMINE);
            for (Item x2 : s.items) {
                if (Rules.isFollowBtn(x2.t) && x2.r.top > 0 && (!Rules.isSubscribeWord(x2.t) || examine || (!this.igSubTrap && !suivreOnSameRow(s, x2)))) {
                    if (examine) {
                        if (f == null || x2.r.top > f.r.top) {
                            f = x2;
                        }
                    } else if (f == null || x2.r.top < f.r.top) {
                        f = x2;
                    }
                }
            }
            boolean followed = s.has(FOLLOWED) && !examine;
            if (followed) {
                this.followDone = true;
                setPhase(3);
                setStatus(this.followClicked ? "Abonnement effectué, retour à " + this.prefs.siteName() + "…" : "Déjà suivi, retour à " + this.prefs.siteName() + "…");
                return this.rnd.nextInt(300) + 300;
            }
            if (examine && f != null) {
                if (!igStable(f)) {
                    setStatus("Instagram : j'attends que la fenêtre se stabilise…");
                    return 250L;
                }
                if (nowIg - this.lastExamineAt <= 1200) {
                    return 350L;
                }
                this.lastExamineAt = nowIg;
                log("« Examinez ce compte » : Suivre");
                click(f);
                this.followClicked = true;
                this.igClickAt = nowIg;
                setStatus("Instagram : Suivre (fenêtre « Examinez ce compte »)");
                return 600L;
            }
            if (f == null || this.followClicked) {
                if (f == null || !this.followClicked) {
                    if (igAge >= 8000) {
                        logSample("instagram", s);
                    }
                    if (igAge > 30000) {
                        this.abortTask = true;
                        log("Profil Instagram illisible après 30 s : tâche annulée");
                        return 800L;
                    }
                    return 800L;
                }
                if (nowIg - this.igClickAt < 6000) {
                    setStatus("Instagram : j'attends que le suivi s'affiche…");
                    return 400L;
                }
                this.followRetries++;
                if (this.followRetries < 2) {
                    this.followClicked = false;
                    log("Suivre : sans effet après 6 s, nouvel appui");
                    return 700L;
                }
                logSample("instagram", s);
                this.abortTask = true;
                log("Suivre : sans effet après 2 essais : tâche annulée (pas de vérification)");
                pushEvent("Suivre sans effet : tâche annulée");
                return 700L;
            }
            if (igAge < 1500 || !igStable(f)) {
                setStatus("Instagram : j'attends que le profil arrête de bouger…");
                return 250L;
            }
            click(f);
            this.followClicked = true;
            this.igClickAt = nowIg;
            setStatus("Instagram : Suivre" + ((!this.pr || this.taskHandle.isEmpty()) ? "" : " @" + this.taskHandle));
            return this.rnd.nextInt(400) + 700;
        }
        if (!this.curLinkKey.isEmpty()) {
            this.badLinks.add(this.curLinkKey);
        }
        this.abortTask = true;
        log("Profil restreint (âge minimum / accès limité) : tâche laissée, retour (jamais « Le lien ne marche pas »)");
        pushEvent("Profil restreint : tâche laissée");
        return goBack();
    }

    private boolean suivreOnSameRow(Screen s, Item sub) {
        for (Item y : s.items) {
            if (y != sub && !y.t.isEmpty() && y.r.top > 0 && Rules.isFollowBtn(y.t) && !Rules.isSubscribeWord(y.t) && Math.abs(y.r.centerY() - sub.r.centerY()) <= Math.max(MAX_DEPTH, sub.r.height())) {
                return true;
            }
        }
        return false;
    }

    private long igSubscribeRecovery(Screen s, long nowIg) {
        boolean err = false;
        boolean sub = false;
        int subN = 0;
        Item ok = null;
        for (Item x : s.items) {
            if (!x.t.isEmpty()) {
                if (Rules.isIgSubError(x.t)) {
                    err = true;
                }
                if (Rules.isIgSubPage(x.t) && (subN = subN + 1) >= 2) {
                    sub = true;
                }
                if (x.t.equals("ok") || x.t.equals("d'accord")) {
                    if (x.r.top > 0 && ok == null) {
                        ok = x;
                    }
                }
            }
        }
        if (!sub && (!err || ok == null)) {
            return 0L;
        }
        if (!this.igSubTrap) {
            this.igSubTrap = true;
            this.followClicked = false;
            this.followRetries = 0;
            log("Abonnement payant ouvert par erreur (« S'abonner ») : retour au profil puis « Suivre »");
            pushEvent("Abonnement payant ouvert : retour, puis Suivre");
        }
        if (nowIg - this.igSubAt < 900) {
            return 300L;
        }
        this.igSubAt = nowIg;
        this.igSubBacks++;
        if (this.igSubBacks > 6) {
            this.abortTask = true;
            log("Abonnement payant : impossible de revenir au profil après 6 essais, tâche annulée");
            return 600L;
        }
        if (err && ok != null) {
            setStatus("Instagram : erreur d'abonnement, « OK »");
            click(ok);
            return 900L;
        }
        setStatus("Instagram : page d'abonnement, retour au profil");
        performGlobalAction(1);
        markAct(1500L);
        return 1000L;
    }

    private Item postHeart(Screen s, boolean liked) {
        int[] sc = screen();
        boolean sameCol = false;
        float f = sc[0];
        Item best = null;
        for (Item x : s.items) {
            if (x.r.top > 0) {
                String str = x.t;
                boolean match = liked ? Rules.isLikedIg(str) : Rules.isLikeBtn(str);
                if (match) {
                    boolean bar = false;
                    for (Item y : s.items) {
                        if (y == x) {
                            sameCol = false;
                        } else if (y.t.isEmpty()) {
                            continue;
                        } else {
                            String t = y.t;
                            if (t.startsWith("commenter") || t.startsWith("partager") || t.startsWith("envoyer") || t.startsWith("comment") || t.startsWith("share") || t.startsWith("repartager")) {
                                boolean sameRow = Math.abs(y.r.centerY() - x.r.centerY()) <= 120 ? true : sameCol;
                                boolean sameCol2 = Math.abs(y.r.centerX() - x.r.centerX()) <= 90 && Math.abs(y.r.centerY() - x.r.centerY()) <= 420;
                                if (sameRow || sameCol2) {
                                    bar = true;
                                    break;
                                }
                                sameCol = false;
                            }
                        }
                    }
                    if (bar) {
                        if (best == null || x.r.top < best.r.top) {
                            best = x;
                        }
                        sameCol = false;
                    }
                }
            }
            sameCol = false;
        }
        if (best == null && !liked) {
            int minTop = Math.round(sc[1] * 0.12f);
            for (Item x2 : s.items) {
                if (Rules.isLikeBtn(x2.t) && x2.r.top > minTop && (best == null || x2.r.top < best.r.top)) {
                    best = x2;
                }
            }
        }
        if (!liked) {
            this.heartGuess = false;
            if (best == null) {
                best = guessHeart(s);
                this.heartGuess = best != null;
            }
        }
        if (best != null && !liked) {
            log("Coeur du post" + (this.heartGuess ? " (deviné à côté de « Commenter »)" : "") + " : " + best.r.centerX() + "," + best.r.centerY());
        }
        return best;
    }

    private Item guessHeart(Screen s) {
        int[] sc = screen();
        Item cm = null;
        for (Item x : s.items) {
            if (x.r.top > sc[1] * 0.1f && !x.t.isEmpty() && Rules.isCommentBtn(x.t) && (cm == null || x.r.top < cm.r.top)) {
                cm = x;
            }
        }
        if (cm == null) {
            return null;
        }
        boolean reel = ((float) cm.r.centerX()) > ((float) sc[0]) * 0.7f;
        Item best = null;
        for (Item y : s.items) {
            if (y != cm && !y.edit && y.r.top > 0 && y.r.width() <= sc[0] * 0.3f) {
                boolean okText = y.t.isEmpty() || Rules.isLikeBtn(y.t);
                if (okText && y.isClk()) {
                    int dy = cm.r.centerY() - y.r.centerY();
                    int dx = cm.r.centerX() - y.r.centerX();
                    if (reel) {
                        if (Math.abs(dx) <= 90 && dy >= 60 && dy <= 320 && (best == null || y.r.centerY() > best.r.centerY())) {
                            best = y;
                        }
                    } else if (Math.abs(dy) <= MAX_DEPTH && dx >= 40 && dx <= 330 && (best == null || y.r.centerX() > best.r.centerX())) {
                        best = y;
                    }
                }
            }
        }
        return best;
    }

    private void igHeartReset() {
        this.igCountBefore = -1;
        this.igHeartSeenAt = 0L;
        this.igRetryTap = false;
    }

    static int parseCountText(String t) {
        if (t == null) {
            return -1;
        }
        Matcher m = Pattern.compile("(\\d[\\d\\s.,  ]*)\\s*([km])?\\s*$").matcher(t);
        if (!m.find()) {
            return -1;
        }
        String num = m.group(1).replaceAll("[\\s  ]", "");
        try {
            if (m.group(2) != null) {
                return -1;
            }
            return Integer.parseInt(num.replaceAll("[.,]", ""));
        } catch (Exception e) {
            return -1;
        }
    }

    private int heartCount(Screen s, Item h) {
        int c = parseCountText(h.t);
        if (c >= 0) {
            return c;
        }
        Item best = null;
        for (Item x : s.items) {
            if (x != h && x.r.top > 0 && Rules.isCountText(x.t)) {
                int dy = x.r.centerY() - h.r.centerY();
                int dx = Math.abs(x.r.centerX() - h.r.centerX());
                if (dx <= 110 && dy > 0 && dy <= 200 && (best == null || dy < best.r.centerY() - h.r.centerY())) {
                    best = x;
                }
            }
        }
        if (best == null) {
            return -1;
        }
        return parseCountText(best.t);
    }

    private long stepInstagramLike(Screen s) {
        boolean liked;
        long nowL = SystemClock.uptimeMillis();
        Item h = postHeart(s, false);
        Item likedItem = postHeart(s, true);
        if (likedItem == null && (h != null || !s.has(LIKED))) {
            liked = false;
        } else {
            liked = true;
        }
        if (liked && (this.followClicked || h == null || (this.heartGuess && likedItem != null))) {
            this.followDone = true;
            setStatus("Like effectué, retour à TurboAbonnes…");
            return this.rnd.nextInt(300) + 300;
        }
        int cnt = -1;
        int st = 0;
        if (h != null) {
            if (this.igHeartSeenAt == 0) {
                this.igHeartSeenAt = nowL;
            }
            cnt = heartCount(s, h);
            if (!this.followClicked && cnt >= 0) {
                this.igCountBefore = cnt;
            }
            ttRequest(h.r, nowL);
            if (this.ttSampleAt > Math.max(this.igHeartSeenAt, this.igClickAt)) {
                st = this.ttSampleState;
            }
        }
        boolean likedNow = st == 2 || (this.followClicked && this.igCountBefore >= 0 && cnt > this.igCountBefore);
        if (h != null && !this.followClicked) {
            if (st == 2) {
                this.followDone = true;
                log("J'aime : cœur déjà rouge, aucun appui : retour à " + this.prefs.siteName() + " pour vérifier");
                return 300L;
            }
            if (nowL - this.igSince < 1500 || !igStable(h)) {
                setStatus("Instagram : j'attends que la publication arrête de bouger…");
                return 250L;
            }
            if (st == 0 && ttColorSupported()) {
                if (nowL - this.igHeartSeenAt < (this.likeTapped ? 3500L : 2000L)) {
                    setStatus("Instagram : lecture de la couleur du cœur…");
                    return 250L;
                }
            }
            if (!this.likeTapped || st == 1 || this.igRetryTap) {
                click(h);
                this.followClicked = true;
                this.likeTapped = true;
                this.igRetryTap = false;
                this.igClickAt = SystemClock.uptimeMillis();
                setStatus("Instagram : J'aime");
                return this.rnd.nextInt(400) + 700;
            }
            this.followDone = true;
            log("J'aime : cœur déjà touché pour cette tâche (état illisible), aucun nouvel appui : retour à " + this.prefs.siteName() + " pour vérifier");
            return 300L;
        }
        if (h == null || !this.followClicked) {
            long igAgeL = SystemClock.uptimeMillis() - this.igSince;
            if (h == null && !this.followClicked) {
                int[] sc = screen();
                boolean reel = false;
                for (Item x : s.items) {
                    long nowL2 = nowL;
                    if (x.r.top > 0 && !x.t.isEmpty() && Rules.isCommentBtn(x.t)) {
                        if (x.r.centerX() > sc[0] * 0.7f) {
                            reel = true;
                            break;
                        }
                    }
                    nowL = nowL2;
                }
                if (reel || igAgeL < 3500 || igAgeL >= 16000 || this.igFindScrolls >= 4 || SystemClock.uptimeMillis() - this.igFindAt < 1700) {
                    if (igAgeL >= 14000 && !this.igDoubleTapped) {
                        this.igDoubleTapped = true;
                        doubleTapForce(sc[0] * 0.5f, sc[1] * (reel ? 0.45f : 0.36f));
                        log("J'aime : coeur introuvable, double appui sur la publication");
                        pushEvent("J'aime : double appui");
                        this.igClickAt = SystemClock.uptimeMillis();
                        return 1200L;
                    }
                    if (this.igDoubleTapped && SystemClock.uptimeMillis() - this.igClickAt >= 2500) {
                        this.followDone = true;
                        log("J'aime : double appui fait, retour à " + this.prefs.siteName() + " pour vérifier");
                        return 300L;
                    }
                } else {
                    this.igFindAt = SystemClock.uptimeMillis();
                    this.igFindScrolls++;
                    setStatus("Instagram : je descends pour trouver le coeur…");
                    swipe(sc[0] * 0.5f, sc[1] * 0.74f, sc[0] * 0.5f, sc[1] * 0.4f);
                    return 900L;
                }
            }
            if (igAgeL >= 8000) {
                logSample("instagram", s);
            }
            if (igAgeL > 30000) {
                this.abortTask = true;
                log("Publication Instagram illisible après 30 s : tâche annulée");
                return 800L;
            }
            return 800L;
        }
        long el = nowL - this.igClickAt;
        if (likedNow) {
            this.followDone = true;
            log("J'aime : confirmé (" + (st == 2 ? "cœur rouge" : "compteur " + this.igCountBefore + " → " + cnt) + "), retour à " + this.prefs.siteName() + " pour vérifier");
            return 300L;
        }
        if (el < 2500) {
            setStatus("Instagram : j'attends que le J'aime s'affiche…");
            return 400L;
        }
        boolean notMoved = st == 1 || (st == 0 && this.igCountBefore >= 0 && cnt == this.igCountBefore);
        if (!notMoved) {
            if (el < ((this.heartGuess || !ttColorSupported()) ? 2500L : 4500L)) {
                setStatus("Instagram : j'attends que le J'aime s'affiche…");
                return 400L;
            }
            this.followDone = true;
            log("J'aime : état du cœur illisible, un seul appui fait : retour à " + this.prefs.siteName() + " pour vérifier");
            return 300L;
        }
        if (el < 4500) {
            setStatus("Instagram : j'attends que le J'aime s'affiche…");
            return 400L;
        }
        this.followRetries++;
        if (this.followRetries < 2) {
            this.followClicked = false;
            this.igRetryTap = true;
            log("J'aime : sans effet après 4,5 s (" + (st == 1 ? "cœur blanc" : "compteur inchangé") + "), nouvel appui");
            return 700L;
        }
        this.abortTask = true;
        log("J'aime : sans effet après 2 essais : tâche annulée (pas de vérification)");
        pushEvent("J'aime sans effet : tâche annulée");
        return 700L;
    }

    private long stepProof(Screen s, Item add, Item send, Item att) {
        long now = SystemClock.uptimeMillis();
        this.idleTicks = 0;
        this.noRowTicks = 0;
        int k = s.kind();
        if (k != 0) {
            this.curKind = k;
        }
        for (Item x : s.items) {
            if (!x.edit && Rules.isSendFailed(x.t)) {
                if (!this.unknownLogged) {
                    this.unknownLogged = true;
                    log("Envoi de la capture échoué (« " + Rules.clip(x.raw, 40) + " ») : annulation (« Annuler la tâche »)");
                    pushEvent("Envoi échoué : tâche annulée");
                }
                return abandonTask(s, "envoi de la capture échoué");
            }
        }
        if (s.has(OTHER_LINK) && !s.has(LINK)) {
            this.prefs.statAdd(5);
            return hardCancel(s, "autre réseau (TikTok, YouTube…) : non pris en charge");
        }
        if (this.curKind == 0 && prSheetIsXComment(s)) {
            this.curKind = 3;
        }
        if (this.curKind == 0) {
            return cancelTask(s, "tâche inconnue (capture)");
        }
        grabReward(s);
        if (!this.needProof) {
            logSample("preuve", s);
        }
        if (!this.needProof) {
            this.needProof = true;
            log("Tâche avec capture d'écran requise");
            pushEvent("Capture d'écran requise");
        }
        if (this.curKind == 0 && prSheetIsXComment(s)) {
            this.curKind = 3;
        }
        if (this.abortTask) {
            return cancelTask(s, "Instagram n'a pas répondu");
        }
        if (this.pr && this.curKind == 3 && !this.followDone) {
            long xr = xcPrepare(s);
            if (xr > 0) {
                return xr;
            }
        }
        if (this.followDone && !this.igVisited) {
            this.followDone = false;
            log("Capture : Instagram pas encore ouvert pour cette tâche");
        }
        if (!(this.followDone && this.igVisited) && att == null) {
            return openLink(s);
        }
        if (!this.shotTaken && att == null) {
            this.proofNoShot++;
            if (this.proofNoShot > 2) {
                return cancelTask(s, "capture d'écran jamais prise après 2 retours");
            }
            this.followDone = false;
            log("Retour sans capture : on rouvre le réseau (" + this.proofNoShot + "/2)");
            return openLink(s);
        }
        setPhase(3);
        if (now - this.proofLogAt > 6000) {
            this.proofLogAt = now;
            log("Preuve : followDone=" + this.followDone + " capture=" + this.shotTaken + " ajouter=" + (add != null) + " jointe=" + (att != null) + " envoyer=" + (send != null) + " essais=" + this.addTries + "/" + this.sendTries);
        }
        if (att != null) {
            this.picking = false;
            if (this.staleTries < 2 && now - this.staleAt > 5000) {
                long st = -1;
                for (Item x2 : s.items) {
                    if (!x2.t.isEmpty() && !x2.edit) {
                        long v = Rules.parseShotStamp(x2.t);
                        if (v > 0) {
                            st = v;
                            break;
                        }
                    }
                }
                if (st > 0 && Math.abs(System.currentTimeMillis() - st) > 480000) {
                    this.staleTries++;
                    this.staleAt = now;
                    Item chg = null;
                    for (Item x3 : s.items) {
                        if (x3.t.equals("changer") && !x3.edit && x3.r.top > 0) {
                            chg = x3;
                            break;
                        }
                    }
                    if (chg == null) {
                        chg = att;
                    }
                    log("Capture jointe trop ancienne (" + ((System.currentTimeMillis() - st) / 60000) + " min) : je rechoisis la plus récente (" + this.staleTries + "/2)");
                    this.pickTapped = false;
                    this.pickOk = 0;
                    this.pickTaps = 0;
                    this.picking = true;
                    this.pickAt = now;
                    clickWeb(chg);
                    markAct(3000L);
                    return 900L;
                }
            }
            if (send == null || !btnSafe(send)) {
                setStatus("Capture jointe : je cherche « Envoyer pour vérification »…");
                if (now - this.proofScrollAt > 1300) {
                    this.proofScrollAt = now;
                    this.proofScrolls++;
                    int[] sw = screen();
                    if (send != null) {
                        scrollTowardsButton(send);
                        return 600L;
                    }
                    if ((this.proofScrolls / 4) % 2 == 0) {
                        swipe(sw[0] * 0.5f, sw[1] * 0.78f, sw[0] * 0.5f, sw[1] * 0.42f);
                        return 600L;
                    }
                    swipe(sw[0] * 0.5f, sw[1] * 0.42f, sw[0] * 0.5f, sw[1] * 0.78f);
                    return 600L;
                }
                return 600L;
            }
            this.proofScrolls = 0;
            if (this.prefs.testMode()) {
                stopInternal("mode test : capture jointe, « Envoyer » non touché");
                return 1000L;
            }
            this.sendTries++;
            if (this.sendTries > 5) {
                return cancelTask(s, "envoi de la capture sans résultat");
            }
            setStatus("Envoyer pour vérification (essai " + this.sendTries + "/5)");
            clickWeb(send);
            if (this.guardBlocked) {
                this.sendTries--;
                return 500L;
            }
            markAct(6000L);
            return 700L;
        }
        if (this.picking && now - this.pickAt < 7000) {
            setStatus("Sélecteur de photos : choix de la capture…");
            return 500L;
        }
        if (add == null || !btnSafe(add)) {
            setStatus("Preuve : je cherche « Ajouter une capture »…");
            if (now - this.proofScrollAt > 1500) {
                this.proofScrollAt = now;
                this.proofScrolls++;
                int[] sw2 = screen();
                boolean down = (this.proofScrolls / 3) % 2 == 0;
                if (add != null) {
                    scrollTowardsButton(add);
                } else if (down) {
                    swipe(sw2[0] * 0.5f, sw2[1] * 0.78f, sw2[0] * 0.5f, sw2[1] * 0.42f);
                } else {
                    swipe(sw2[0] * 0.5f, sw2[1] * 0.42f, sw2[0] * 0.5f, sw2[1] * 0.78f);
                }
            }
            return 700L;
        }
        this.addTries++;
        if (this.addTries > 6) {
            return cancelTask(s, "ajout de la capture impossible");
        }
        setStatus("Ajouter une capture (essai " + this.addTries + "/6)");
        this.pickTapped = false;
        this.pickOk = 0;
        this.pickTaps = 0;
        clickWeb(add);
        if (this.guardBlocked) {
            this.addTries--;
            return 500L;
        }
        this.picking = true;
        this.pickAt = now;
        markAct(3000L);
        return 900L;
    }

    private boolean btnSafe(Item it) {
        int[] sc = screen();
        return ((float) it.r.centerY()) >= ((float) sc[1]) * 0.1f && ((float) it.r.centerY()) <= ((float) sc[1]) * 0.9f && ((float) it.r.bottom) <= ((float) sc[1]) * 0.935f;
    }

    private void scrollTowardsButton(Item it) {
        int[] sw = screen();
        if (it == null || it.r.centerY() >= sw[1] * 0.1f) {
            swipe(sw[0] * 0.5f, sw[1] * 0.78f, sw[0] * 0.5f, sw[1] * 0.42f);
        } else {
            swipe(sw[0] * 0.5f, sw[1] * 0.42f, sw[0] * 0.5f, sw[1] * 0.78f);
        }
    }

    private void setOverlayHidden(final boolean hide) {
        if (this.handler == null) {
            return;
        }
        this.handler.post(new Runnable() { // from class: mg.turbobot.TurboBotService.6
            @Override // java.lang.Runnable
            public void run() {
                try {
                    int v = hide ? View.INVISIBLE : View.VISIBLE;
                    if (TurboBotService.this.stopBtn != null) {
                        TurboBotService.this.stopBtn.setVisibility(v);
                    }
                    if (TurboBotService.this.cursorView != null) {
                        TurboBotService.this.cursorView.setVisibility(v);
                    }
                } catch (Throwable th) {
                }
            }
        });
    }

    private long stepShot() {
        long now = SystemClock.uptimeMillis();
        this.noScaleNext = true;
        if (this.shotPhase != 0) {
            if (this.shotPhase != 1) {
                if (now - this.shotAt < 4000) {
                    return 400L;
                }
                if (!this.xcHudHold) {
                    setOverlayHidden(false);
                }
                this.shotPhase = 0;
                this.shotTaken = true;
                return 300L;
            }
            boolean ok = false;
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    ok = performGlobalAction(9);
                } catch (Throwable th) {
                }
            }
            log("Capture d'écran : " + (ok ? "prise" : "refusée par Android (version < 9 ?)"));
            pushEvent(ok ? "Capture d'écran prise" : "Capture d'écran refusée");
            if (!ok) {
                this.shotFails++;
                if (this.shotFails < 3) {
                    return 1500L;
                }
                this.shotFails = 0;
                this.shotPhase = 0;
                setOverlayHidden(false);
                this.abortTask = true;
                log("Capture d'écran impossible (3 refus) : tâche abandonnée, aucune ancienne photo ne sera envoyée");
                return 500L;
            }
            this.shotFails = 0;
            this.shotPhase = 2;
            this.shotAt = now;
            return 1500L;
        }
        this.shotPhase = 1;
        this.shotAt = now;
        setOverlayHidden(true);
        setStatus("Capture d'écran…");
        return 700L;
    }

    private boolean looksLikePicker(String pkg, Screen s) {
        if (Rules.isPickerPkg(pkg)) {
            return true;
        }
        boolean cam = false;
        boolean sel = false;
        for (Item x : s.items) {
            if (!x.t.isEmpty()) {
                if (Rules.isCameraTile(x.t)) {
                    cam = true;
                }
                if (Rules.isPickerSel(x.t)) {
                    sel = true;
                }
            }
        }
        return cam || sel;
    }

    /* JADX WARN: Code duplicated, block: B:190:0x0262 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:192:0x0256 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:91:0x0251  */
    /* JADX WARN: Code duplicated, block: B:93:0x0255  */
    private long stepPicker(Screen s) {
        Screen screen2 = s;
        long now = SystemClock.uptimeMillis();
        int[] sc = screen();
        float W = sc[0];
        float H = sc[1];
        Item sel = null;
        Item ok2 = null;
        Item prev = null;
        List<Item> oks = new ArrayList<>();
        for (Item x : screen2.items) {
            if (!x.t.isEmpty()) {
                if (Rules.isPickerSel(x.t)) {
                    sel = x;
                } else if (Rules.isPickerPreview(x.t)) {
                    prev = x;
                } else if (Rules.isOkBtn(x.t)) {
                    oks.add(x);
                }
            }
        }
        if (!oks.isEmpty()) {
            float[] cys = new float[oks.size()];
            for (int i = 0; i < cys.length; i++) {
                cys[i] = oks.get(i).r.centerY();
            }
            int oi = Rules.chooseOk(cys, prev != null ? prev.r.centerY() : Float.NaN, H);
            if (oi >= 0) {
                ok2 = oks.get(oi);
                if (this.pickOk == 0 && ok2.r.centerY() >= 0.5f * H) {
                    log("Sélecteur : bouton OK en bas de l'écran " + ok2.r.centerX() + "," + ok2.r.centerY());
                }
            }
        }
        setStatus("Sélecteur de photos…");
        if (sel != null || this.pickTapped) {
            if (now - this.pickAt < 1300) {
                return 300L;
            }
            Item bar = pickerBarButton(s, W, H);
            if (this.pickTapped && sel == null && prev == null && ok2 == null && bar == null) {
                if (now - this.pickAt < 5000L) {
                    setStatus("Sélecteur : vérification de la capture choisie…");
                    return 400L;
                }
                this.pickTapped = false;
                this.pickOk = 0;
                return 200L;
            }
            if (this.pickOk < 8) {
                this.pickOk++;
                this.pickAt = now;
                setStatus("Capture choisie : « OK »");
                if (ok2 != null) {
                    click(ok2);
                } else {
                    if (bar != null && this.pickOk % 3 != 0) {
                        log("Sélecteur : bouton du bas (sans texte « OK ») " + bar.r.centerX() + "," + bar.r.centerY());
                        click(bar);
                    } else {
                        List<float[]> pts = new ArrayList<>();
                        if (prev != null) {
                            pts.add(new float[]{0.8f * W, prev.r.centerY()});
                            pts.add(new float[]{0.9f * W, prev.r.centerY()});
                        }
                        pts.add(new float[]{W * 0.86f, 0.905f * H});
                        pts.add(new float[]{W * 0.86f, 0.88f * H});
                        pts.add(new float[]{0.86f * W, 0.93f * H});
                        pts.add(new float[]{0.92f * W, 0.075f * H});
                        float[] pt = pts.get((this.pickOk - 1) % pts.size());
                        log("Sélecteur : OK introuvable, appui à l'emplacement habituel " + Math.round(pt[0]) + "," + Math.round(pt[1]) + " (essai " + this.pickOk + ")");
                        tap(pt[0], pt[1]);
                    }
                }
                markAct(2500L);
                return 1200L;
            }
            log("Sélecteur : OK sans effet, retour");
            performGlobalAction(1);
            this.picking = false;
            markAct(1500L);
            return 1500L;
        }
        Item latest = latestPickerTile(screen2, W, H);
        if (latest == null) {
            if (now - this.pickAt > 12000L) {
                log("Sélecteur : aucune image récente visible après 12 s, retour");
                performGlobalAction(1);
                this.picking = false;
                markAct(1500L);
                return 1500L;
            }
            setStatus("Sélecteur : j'attends la capture récente…");
            return 700L;
        }
        if (this.pickTaps >= 4) {
            log("Sélecteur : aucune image choisie après 4 essais, retour");
            performGlobalAction(1);
            this.picking = false;
            markAct(1500L);
            return 1500L;
        }
        this.pickTaps++;
        this.pickTapped = true;
        this.pickAt = now;
        this.pickOk = 0;
        log("Sélecteur : dernière capture visible " + latest.r.centerX() + "," + latest.r.centerY());
        tap(latest.r.centerX(), latest.r.centerY());
        markAct(2000L);
        return 1000L;
    }

    private Item latestPickerTile(Screen s, float W, float H) {
        List<Item> tiles = new ArrayList<>();
        List<Item> cameraLabels = new ArrayList<>();
        for (Item item : s.items) {
            if (!item.t.isEmpty() && Rules.isCameraTile(item.t)) {
                cameraLabels.add(item);
            }
        }
        for (Item item : s.items) {
            int width = item.r.width();
            int height = item.r.height();
            if (item.edit || item.r.top < 0.1f * H || width < 0.16f * W || width > 0.42f * W
                    || Math.abs(width - height) > width * 0.28f || Rules.isCameraTile(item.t)) {
                continue;
            }
            boolean cameraTile = false;
            for (Item label : cameraLabels) {
                if (item.r.contains(label.r.centerX(), label.r.centerY())) {
                    cameraTile = true;
                    break;
                }
            }
            if (cameraTile) {
                continue;
            }
            boolean duplicate = false;
            for (Item existing : tiles) {
                if (Math.abs(existing.r.centerX() - item.r.centerX()) < 12
                        && Math.abs(existing.r.centerY() - item.r.centerY()) < 12) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                tiles.add(item);
            }
        }
        if (tiles.isEmpty()) {
            return null;
        }
        Item latestStamped = null;
        long latestStamp = -1L;
        for (Item tile : tiles) {
            long stamp = Math.max(Rules.parseShotStamp(tile.raw), Rules.parseShotStamp(tile.t));
            if (stamp > latestStamp) {
                latestStamp = stamp;
                latestStamped = tile;
            }
        }
        if (latestStamped != null && latestStamp > 0L) {
            return latestStamped;
        }
        Collections.sort(tiles, new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                if (a.r.top != b.r.top) {
                    return a.r.top < b.r.top ? -1 : 1;
                }
                return Integer.compare(a.r.left, b.r.left);
            }
        });
        return tiles.get(0);
    }

    private Item pickerBarButton(Screen s, float W, float H) {
        Item best = null;
        for (Item x : s.items) {
            if (!x.edit && x.isClk() && x.r.top > 0 && x.r.centerY() >= 0.8f * H && x.r.centerY() <= 0.97f * H && x.r.centerX() >= 0.62f * W && x.r.width() <= 0.45f * W && x.r.width() >= 0.05f * W && (x.t.isEmpty() || (!Rules.isPickerPreview(x.t) && !x.t.equals("×") && !x.t.equals("x") && !x.t.startsWith("annuler") && !x.t.startsWith("cancel") && !x.t.startsWith("fermer")))) {
                if (best == null || x.r.centerX() > best.r.centerX()) {
                    best = x;
                }
            }
        }
        return best;
    }

    private boolean setEditText(Item f, String txt) {
        AccessibilityNodeInfo n = f.node;
        if (n == null) {
            return false;
        }
        try {
            n.performAction(1);
            Bundle b = new Bundle();
            b.putCharSequence("ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE", txt);
            if (n.performAction(2097152, b)) {
                return true;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("c", txt));
            return n.performAction(32768);
        } catch (Throwable th) {
            return false;
        }
    }

    private long stepInstagramComment(Screen s) {
        long now = SystemClock.uptimeMillis();
        int[] sc = screen();
        if (this.commentText.isEmpty()) {
            this.commentText = this.prefs.pickComment();
        }
        if (this.commentText.isEmpty()) {
            this.abortTask = true;
            log("Aucun commentaire dans les réglages : tâche annulée");
            return 500L;
        }
        String key = Rules.norm(this.commentText);
        String probe = key.length() > 18 ? key.substring(0, 18) : key;
        Item field = null;
        for (Item x : s.items) {
            if (x.edit && x.r.top > 0) {
                field = x;
                break;
            }
        }
        if (this.cmSent) {
            for (Item x2 : s.items) {
                if (!x2.edit && x2.r.top > 0 && x2.t.contains(probe)) {
                    this.followDone = true;
                    setPhase(3);
                    setStatus("Commentaire publié");
                    log("Commentaire publié");
                    return 700L;
                }
            }
            if (now - this.cmAt < 6500) {
                return 500L;
            }
            this.cmSendTries++;
            if (this.cmSendTries < 3) {
                this.cmSent = false;
            } else {
                this.followDone = true;
                log("Commentaire : publication non confirmée, retour (la vérification décidera)");
                return 500L;
            }
        }
        if (field == null) {
            Item open = null;
            for (Item x3 : s.items) {
                if (!x3.edit && x3.r.top > 0 && (x3.t.startsWith("ajoutez un commentaire") || x3.t.startsWith("add a comment") || x3.t.startsWith("qu'en pensez-vous"))) {
                    open = x3;
                    break;
                }
            }
            if (open == null) {
                for (Item x4 : s.items) {
                    if (!x4.edit && x4.r.top > sc[1] * 0.12f && (x4.t.startsWith("commenter") || x4.t.equals("comment") || x4.t.startsWith("comment,") || x4.t.startsWith("comment "))) {
                        if (open == null || x4.r.top < open.r.top) {
                            open = x4;
                        }
                    }
                }
            }
            if (open != null && now - this.cmAt > 2200) {
                this.cmAt = now;
                setStatus("Instagram : ouverture des commentaires");
                click(open);
                return 1000L;
            }
            if (SystemClock.uptimeMillis() - this.igSince > 12000) {
                logSample("commentaire", s);
            }
            if (SystemClock.uptimeMillis() - this.igSince > 40000) {
                this.abortTask = true;
                log("Zone de commentaire introuvable : tâche annulée");
                return 800L;
            }
            return 800L;
        }
        if (!this.cmTyped) {
            setStatus("Instagram : saisie du commentaire");
            if (!setEditText(field, this.commentText)) {
                this.cmTypeTries++;
                if (this.cmTypeTries > 4) {
                    this.abortTask = true;
                    log("Saisie du commentaire impossible : tâche annulée");
                }
                return 700L;
            }
            this.cmTyped = true;
            this.cmAt = now;
            log("Commentaire saisi : " + Rules.clip(this.commentText, 24));
            return 1100L;
        }
        if (this.prefs.testMode()) {
            stopInternal("mode test : commentaire collé, non envoyé");
            return 1000L;
        }
        Item send = null;
        for (Item x5 : s.items) {
            if (!x5.edit && x5.r.centerX() >= sc[0] * 0.65f && x5.r.top > 0 && (x5.t.equals("publier") || x5.t.equals("post") || x5.t.equals("envoyer") || x5.t.equals("send") || x5.t.startsWith("publier"))) {
                send = x5;
                break;
            }
        }
        setStatus("Instagram : envoi du commentaire");
        if (send != null) {
            click(send);
        } else {
            tap(sc[0] * 0.905f, field.r.centerY());
        }
        this.cmSent = true;
        this.cmAt = now;
        return 1300L;
    }

    private void logSample(String tag, Screen s) {
        String sm = s.sample(14);
        long now = SystemClock.uptimeMillis();
        if (!sm.equals(this.lastSample) || now - this.lastSampleAt >= 15000) {
            this.lastSample = sm;
            this.lastSampleAt = now;
            log("Vu (" + tag + ", " + s.items.size() + " él.) : " + sm);
        }
    }

    private Item findTasksTab(Screen s) {
        int[] sc = screen();
        Item tab = null;
        for (Item x : s.items) {
            if (!x.t.isEmpty() && Rules.isTasksTab(x.t) && x.r.centerY() >= sc[1] * 0.8f && (tab == null || x.r.centerY() > tab.r.centerY())) {
                tab = x;
            }
        }
        if (tab != null) {
            return tab;
        }
        Item mes = null;
        Item port = null;
        for (Item x2 : s.items) {
            if (!x2.t.isEmpty() && x2.r.centerY() >= sc[1] * 0.8f) {
                if (x2.t.equals("mes tâches") || x2.t.equals("mes taches")) {
                    mes = x2;
                } else if (x2.t.equals("portefeuille")) {
                    port = x2;
                }
            }
        }
        if (mes == null || port == null || port.r.centerX() <= mes.r.centerX()) {
            return null;
        }
        int dx = port.r.centerX() - mes.r.centerX();
        Item f = new Item();
        f.t = "tâches";
        f.raw = "Tâches";
        int cx = mes.r.centerX() - dx;
        int cy = mes.r.centerY();
        f.r.set(cx - 40, cy - 40, cx + 40, cy + 40);
        return f;
    }

    private long stepElsewhere(String pkg, Screen s, boolean otherSite) {
        int i;
        boolean z;
        String bp = siteHost();
        long now = SystemClock.uptimeMillis();
        char c = 1;
        boolean returning = this.followDone || this.failedLink || this.abortTask || this.ttBack;
        boolean browserPkg = Rules.isKnownBrowser(pkg);
        boolean igWeb = s.has(OPEN_IG) || !(!s.has(IG_URL) || s.has(MARK) || s.has(PR_MARK));
        if (browserPkg && !returning && s.has(OPEN_IG)) {
            Item o = null;
            for (Item x : s.items) {
                if (x.t.equals("ouvrir instagram") || x.t.equals("open instagram")) {
                    o = x;
                    break;
                }
            }
            if (o == null) {
                o = s.first(OPEN_IG);
            }
            if (o != null && now - this.lastIgOpenAt > 3500) {
                this.lastIgOpenAt = now;
                setStatus("Page web Instagram : « Ouvrir Instagram »");
                clickWeb(o);
                this.waitingIg = false;
                this.linkAt = now;
                return 2000L;
            }
            return 800L;
        }
        if ((pkg.equals(bp) || browserPkg) && !igWeb && !otherSite && this.notOursSince != 0 && now - this.notOursSince < 7000) {
            setStatus("Lecture de la page " + this.prefs.siteName() + "…");
            return 800L;
        }
        if (returning) {
            if (pkg.equals(bp) && !igWeb && !otherSite) {
                this.returnTries = 0;
                this.returnWait++;
                setStatus("Retour effectué, chargement de " + this.prefs.siteName() + "…");
                if (this.returnWait == 6) {
                    logSample("retour", s);
                }
                if (this.returnWait < 9) {
                    return 1000L;
                }
            }
            if (browserPkg && igWeb && this.igBacks < 3 && now - this.lastBackAt > 2500 && this.stableCount >= 3) {
                this.igBacks++;
                this.lastBackAt = now;
                setStatus("Fermeture de la page web Instagram…");
                pushEvent("Retour : fermeture de la page Instagram");
                int[] scx = screen();
                Item xBtn = null;
                for (Item x2 : s.items) {
                    if (x2.r.centerY() <= scx[c] * 0.12f) {
                        z = false;
                        if (x2.r.centerX() <= scx[0] * 0.25f) {
                            if (x2.t.equals("fermer") || x2.t.equals("close") || x2.t.equals("fermer l'onglet") || x2.t.equals("x") || x2.t.equals("×")) {
                                xBtn = x2;
                                break;
                            }
                            c = 1;
                        }
                    } else {
                        z = false;
                    }
                    c = 1;
                }
                if (xBtn != null) {
                    i = 1;
                    if (this.igBacks == 1) {
                        clickWeb(xBtn);
                        return 1500L;
                    }
                } else {
                    i = 1;
                }
                performGlobalAction(i);
                markAct(2000L);
                return 1500L;
            }
            if (pkg.equals(bp) || browserPkg) {
                this.returnWait++;
                return recoverSite(pkg, s, bp, now);
            }
            return goBack();
        }
        if (webOn() && pkg.equals(getPackageName()) && TurboWebActivity.isResumed()) {
            return webUnknown(s);
        }
        if (pkg.equals(getPackageName()) && !bp.isEmpty()) {
            if (now - this.lastLaunchAt > 6000) {
                this.lastLaunchAt = now;
                launchSiteApp(bp);
            }
            setStatus("Ouverture de " + this.prefs.siteName() + "…");
            return 1500L;
        }
        if (pkg.equals(bp) || browserPkg) {
            return recoverSite(pkg, s, bp, now);
        }
        if (now - this.lastLaunchAt <= 8000 || bp.isEmpty() || Rules.isSocial(pkg)) {
            setStatus("En pause : ouvrez " + this.prefs.siteName() + " (page Tâches). Écran lu : " + pkg);
            return 1500L;
        }
        this.lastLaunchAt = now;
        launchSiteApp(bp);
        setStatus("Ouverture de " + this.prefs.siteName() + "…");
        return 1500L;
    }

    private boolean isLoginScreen(Screen s) {
        int n = 0;
        for (Item x : s.items) {
            if (!x.t.isEmpty() && Rules.isLoginMarker(x.t)) {
                n++;
            }
            if (n >= 2) {
                return true;
            }
        }
        return false;
    }

    private boolean webOn() {
        return !this.pr && this.prefs.turboWeb();
    }

    private boolean webReady() {
        return webOn() && TurboWebActivity.isResumed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String siteHost() {
        if (webOn()) {
            return getPackageName();
        }
        String b = this.prefs.browserPkg();
        if (this.pr && !this.prefs.browserManual() && Rules.isKnownBrowser(b)) {
            String w = pwaPkgCached();
            if (!w.isEmpty()) {
                this.prefs.setBrowserPkg(w);
                return w;
            }
        }
        return b;
    }

    private Intent siteLaunchIntent(String bp) {
        if (webOn()) {
            Intent i = new Intent(this, (Class<?>) TurboWebActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            return i;
        }
        return getPackageManager().getLaunchIntentForPackage(bp);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private Screen scanWeb() {
        Screen screen = new Screen();
        TurboWebActivity turboWebActivityCurrent = TurboWebActivity.current();
        if (turboWebActivityCurrent == null) {
            return screen;
        }
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - this.lastWebSnapReq > 250) {
            this.lastWebSnapReq = jUptimeMillis;
            TurboWebActivity.requestSnap();
        }
        String strSnapshotJson = turboWebActivityCurrent.snapshotJson();
        if (strSnapshotJson == null) {
            return screen;
        }
        try {
            JSONObject jSONObject = new JSONObject(strSnapshotJson);
            float fOptDouble = (float) jSONObject.optDouble("dpr", 1.0d);
            int iOriginX = turboWebActivityCurrent.originX();
            int iOriginY = turboWebActivityCurrent.originY();
            JSONArray jSONArray = jSONObject.getJSONArray("i");
            int i = 0;
            while (i < jSONArray.length()) {
                JSONArray jSONArray2 = jSONArray.getJSONArray(i);
                Item item = new Item();
                item.raw = jSONArray2.getString(0);
                item.t = Rules.norm(item.raw);
                boolean z = true;
                item.r.set(Math.round(((float) jSONArray2.getDouble(1)) * fOptDouble) + iOriginX, Math.round(((float) jSONArray2.getDouble(2)) * fOptDouble) + iOriginY, Math.round(((float) jSONArray2.getDouble(3)) * fOptDouble) + iOriginX, Math.round(((float) jSONArray2.getDouble(4)) * fOptDouble) + iOriginY);
                int iOptInt = jSONArray2.optInt(5, 0);
                item.webClk = (iOptInt & 1) != 0;
                if ((iOptInt & 2) == 0) {
                    z = false;
                }
                item.edit = z;
                screen.items.add(item);
                i++;
            }
        } catch (Throwable th) {
            log("Lecture WebView illisible : " + th.getClass().getSimpleName());
        }
        if (!this.pr) {
            mergeTurboRowsFromAccessibility(screen);
        }
        return screen;
    }

    private void mergeTurboRowsFromAccessibility(Screen webScreen) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return;
        }
        Screen nativeScreen = null;
        try {
            nativeScreen = scan(root);
            if (webScreen.has(SHEET) || webScreen.has(START) || webScreen.has(VERIFY)) {
                return;
            }
            for (Item item : nativeScreen.items) {
                int kind = Rules.rowKind(item.t);
                if (item.r.top <= 0 || (kind != 1 && kind != 2 && kind != Rules.KIND_TIKTOK_WATCH)) {
                    continue;
                }
                boolean duplicate = false;
                for (Item existing : webScreen.items) {
                    int existingKind = Rules.rowKind(existing.t);
                    if (existing.r.top > 0 && (existingKind == 1 || existingKind == 2 || existingKind == Rules.KIND_TIKTOK_WATCH)
                            && Math.abs(existing.r.centerY() - item.r.centerY()) <= Math.max(24, item.r.height() / 2)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    Item row = new Item();
                    row.raw = item.raw;
                    row.t = item.t;
                    row.r.set(item.r);
                    row.webClk = true;
                    webScreen.items.add(row);
                }
            }
        } finally {
            if (nativeScreen != null) {
                nativeScreen.release();
            }
            safeRecycle(root);
        }
    }

    private long webUnknown(Screen s) {
        Item tb;
        if (isLoginScreen(s)) {
            setStatus("Connectez-vous à " + this.prefs.siteName() + " : j'attends…");
            return 1500L;
        }
        this.webUnk++;
        setStatus("Page non reconnue (WebView) : " + s.sample(4));
        if (this.webUnk == 3 || this.webUnk % 10 == 0) {
            logSample("WebView non reconnue " + TurboWebActivity.currentUrl(), s);
        }
        if (this.webUnk % 4 == 0 && this.webUnk % 3 != 0 && this.webUnk % 8 != 0 && (tb = findTasksTab(s)) != null) {
            setStatus("Page inconnue : retour à l'onglet Tâches");
            log("WebView : page inconnue, onglet Tâches touché");
            clickWeb(tb);
            return 1500L;
        }
        if (this.webUnk % 3 == 0 && this.webUnk % 8 != 0) {
            int[] sc = screen();
            if ((this.webUnk / 3) % 4 < 2) {
                swipe(sc[0] * 0.5f, sc[1] * 0.74f, sc[0] * 0.5f, sc[1] * 0.34f);
            } else {
                swipe(sc[0] * 0.5f, sc[1] * 0.34f, sc[0] * 0.5f, sc[1] * 0.74f);
            }
            return 1200L;
        }
        if (this.webUnk % 8 != 0) {
            return 1200L;
        }
        pushEvent("Rechargement de la page Tâches");
        log("WebView : page non reconnue depuis " + this.webUnk + " lectures, rechargement de la page Tâches");
        TurboWebActivity.openTasks();
        markAct(3000L);
        return 3000L;
    }

    private void logTreeDigest(String tag) {
        AccessibilityNodeInfo root = null;
        try {
            root = getRootInActiveWindow();
            if (root == null) {
                log("Arbre (" + tag + ") : aucune fenêtre lisible");
                safeRecycle(root);
                return;
            }
            StringBuilder sb = new StringBuilder();
            int[] cnt = {0, 0, 0, 0};
            digestNode(root, 0, sb, cnt);
            log("Arbre (" + tag + ") " + ((Object) root.getPackageName()) + " : " + cnt[0] + " nœuds, " + cnt[1] + " visibles, " + cnt[2] + " textes, " + cnt[3] + " marqueur(s) de fenêtre invisible(s)");
            String d = sb.toString();
            for (int i = 0; i < d.length() && i < 3000; i += 300) {
                log("  " + d.substring(i, Math.min(d.length(), i + 300)));
            }
        } catch (Throwable t) {
            try {
                log("Arbre illisible : " + t.getClass().getSimpleName());
            } finally {
                safeRecycle(null);
            }
        }
    }

    private void digestNode(AccessibilityNodeInfo n, int depth, StringBuilder sb, int[] cnt) {
        if (n == null || depth > MAX_DEPTH || cnt[0] >= MAX_NODES) {
            return;
        }
        cnt[0] = cnt[0] + 1;
        boolean v = n.isVisibleToUser();
        if (v) {
            cnt[1] = cnt[1] + 1;
        }
        String t = Rules.norm(n.getText());
        if (t.isEmpty()) {
            t = Rules.norm(n.getContentDescription());
        }
        if (!t.isEmpty()) {
            cnt[2] = cnt[2] + 1;
            if (!v && (Rules.isTurboOnly(t) || Rules.isVerify(t) || Rules.isStart(t) || Rules.isNext(t))) {
                cnt[3] = cnt[3] + 1;
            }
            if (sb.length() < 3000) {
                Rect b = new Rect();
                n.getBoundsInScreen(b);
                sb.append(v ? "" : "~").append(Rules.clip(t, 24)).append('@').append(b.centerY()).append(" | ");
            }
        }
        int cc = n.getChildCount();
        for (int k = 0; k < cc; k++) {
            AccessibilityNodeInfo c = n.getChild(k);
            if (c != null) {
                try {
                    digestNode(c, depth + 1, sb, cnt);
                    safeRecycle(c);
                } catch (Throwable th) {
                    safeRecycle(c);
                    throw th;
                }
            }
        }
    }

    private void launchSiteApp(String bp) {
        try {
            Intent i = siteLaunchIntent(bp);
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                startActivity(i);
                log("Ouverture de " + this.prefs.siteName() + (webOn() ? " (WebView)" : ""));
                markAct(2500L);
            }
        } catch (Throwable t) {
            log("Ouverture impossible : " + t.getClass().getSimpleName());
        }
    }

    private String findPwaPkg() {
        String str = "";
        try {
            Intent q = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
            String webApk = "";
            for (ResolveInfo ri : getPackageManager().queryIntentActivities(q, 0)) {
                CharSequence lb = ri.loadLabel(getPackageManager());
                if (lb != null) {
                    String n = lb.toString().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
                    if (n.contains("prsocial")) {
                        str = ri.activityInfo.packageName;
                        return str;
                    }
                    if (n.equals("pr") && ri.activityInfo.packageName.startsWith("org.chromium.webapk")) {
                        webApk = ri.activityInfo.packageName;
                    }
                }
            }
            return webApk;
        } catch (Throwable th) {
            return str;
        }
    }

    private String pwaPkgCached() {
        long n = SystemClock.uptimeMillis();
        if (this.pwaCacheAt == 0 || n - this.pwaCacheAt > 30000) {
            this.pwaCacheAt = n;
            this.pwaCache = findPwaPkg();
        }
        return this.pwaCache;
    }

    private long recoverSite(String pkg, Screen s, String bp, long now) {
        Item tab;
        String bp2 = bp;
        if (webOn() && pkg.equals(getPackageName())) {
            if (TurboWebActivity.isResumed()) {
                return webUnknown(s);
            }
            if (now - this.lastLaunchAt > 4000) {
                this.lastLaunchAt = now;
                launchSiteApp(bp2);
            }
            return 1500L;
        }
        if (now - this.lastRecoverAt < 2200) {
            return 600L;
        }
        this.diagSeen++;
        if (this.diagSeen % 3 == 1) {
            logSample("non reconnue (" + pkg + ")", s);
        }
        if (this.diagSeen % 3 == 1) {
            pushEvent("Vu : " + s.sample(4));
        }
        setStatus("Page non reconnue : " + s.sample(5));
        if (this.pr) {
            int texts = 0;
            for (Item x : s.items) {
                if (!x.t.isEmpty()) {
                    texts++;
                }
            }
            if (!bp.isEmpty() && pkg.equals(bp2) && texts <= 4) {
                int i = this.splashTicks;
                this.splashTicks = i + 1;
                if (i < 40) {
                    setStatus("PR.SOCIAL : démarrage de l'appli…");
                    return 500L;
                }
            }
            if (texts > 4) {
                this.splashTicks = 0;
            }
            if (bp.isEmpty() || (Rules.isKnownBrowser(bp) && !this.prefs.browserManual())) {
                String w = findPwaPkg();
                if (!w.isEmpty()) {
                    this.prefs.setBrowserPkg(w);
                    bp2 = w;
                }
            }
            this.lastRecoverAt = now;
            setStatus("Ouverture de l'appli PR.SOCIAL…");
            pushEvent("Ouverture de PR.SOCIAL (appli)");
            if (!bp2.isEmpty() && !pkg.equals(bp2)) {
                launchSiteApp(bp2);
                return 1800L;
            }
            if ((this.followDone || this.igVisited) && pkg.equals(bp2)) {
                if (this.unknownTaskSince == 0) {
                    this.unknownTaskSince = now;
                }
                if (now - this.unknownTaskSince < 25000) {
                    setStatus("Lecture de la page " + this.prefs.siteName() + "…");
                    logSample("page inconnue", s);
                    return 1200L;
                }
            } else {
                this.unknownTaskSince = 0L;
            }
            Item tab2 = findTasksTab(s);
            if (tab2 != null) {
                clickWeb(tab2);
                return 1500L;
            }
            launchSiteApp(bp2);
            return 1800L;
        }
        if (!Rules.isKnownBrowser(pkg)) {
            this.lastRecoverAt = now;
            if (!bp.isEmpty()) {
                launchSiteApp(bp2);
            }
            return 1800L;
        }
        this.lastRecoverAt = now;
        this.turboUnkRounds++;
        int[] scr = screen();
        if (this.turboUnkRounds == 3 || this.turboUnkRounds % 12 == 0) {
            logTreeDigest("non reconnue " + this.turboUnkRounds);
        }
        if (this.turboUnkRounds % 20 == 10) {
            setStatus("Page non reconnue : je rouvre Chrome…");
            pushEvent("Chrome : retour accueil puis réouverture");
            log("Page non reconnue depuis " + this.turboUnkRounds + " lectures : accueil puis réouverture de Chrome");
            performGlobalAction(2);
            markAct(1500L);
            return 1800L;
        }
        if (this.turboUnkRounds % 20 == 0) {
            setStatus("Page non reconnue : je recharge la page Tâches…");
            pushEvent("Rechargement de la page Tâches");
            log("Page non reconnue depuis " + this.turboUnkRounds + " lectures : rechargement de la page Tâches");
            try {
                Intent v = new Intent("android.intent.action.VIEW", Uri.parse("https://app.turboabonnes.com/tasks"));
                v.setPackage(pkg);
                v.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(v);
                markAct(3000L);
            } catch (Throwable t) {
                log("Rechargement impossible : " + t.getClass().getSimpleName());
                launchSiteApp(bp2);
            }
            return 3000L;
        }
        int phaseU = this.turboUnkRounds % 5;
        if (phaseU == 1) {
            setStatus("Page non reconnue : je la lis…");
            wakePage(s);
            return 1300L;
        }
        if (phaseU == 2) {
            setStatus("Page non reconnue : défilement vers le bas…");
            swipe(scr[0] * 0.5f, scr[1] * 0.66f, scr[0] * 0.5f, scr[1] * 0.4f);
            return 1100L;
        }
        if (phaseU == 3) {
            setStatus("Page non reconnue : défilement vers le haut…");
            swipe(scr[0] * 0.5f, scr[1] * 0.4f, scr[0] * 0.5f, scr[1] * 0.7f);
            return 1100L;
        }
        if (phaseU != 4 || this.turboUnkRounds != 9 || (tab = findTasksTab(s)) == null || chromeBottomBar(s, tab)) {
            setStatus("Page non reconnue : j'attends la page Tâches de " + this.prefs.siteName() + "…");
            return 1200L;
        }
        setStatus("Page non reconnue : onglet Tâches du site…");
        clickWeb(tab);
        return 1500L;
    }

    private boolean chromeBottomBar(Screen s, Item x) {
        for (Item y : s.items) {
            if (y != x && !y.t.isEmpty() && Math.abs(y.r.centerY() - x.r.centerY()) <= MAX_DEPTH) {
                String t = y.t;
                if (t.contains("nouvel onglet") || t.contains("new tab") || t.contains("accueil") || t.equals("home") || t.contains("plus d'options") || t.contains("more options") || t.contains("personnaliser") || t.contains("customize") || t.equals("menu") || t.contains("onglet") || t.contains("tabs")) {
                    return true;
                }
            }
        }
        return Rules.isTabButtonDesc(x.t);
    }

    private Item findTabButton(Screen s) {
        int[] sc = screen();
        Item num = null;
        for (Item x : s.items) {
            if (!x.t.isEmpty()) {
                boolean top = ((float) x.r.centerY()) <= ((float) sc[1]) * 0.105f;
                boolean bottom = ((float) x.r.centerY()) >= ((float) sc[1]) * 0.9f && chromeBottomBar(s, x);
                if (top || bottom) {
                    if (Rules.isTabButtonDesc(x.t)) {
                        return x;
                    }
                    if (x.t.matches("\\d{1,3}") && x.r.centerX() > sc[0] * 0.5f && (num == null || x.r.centerX() > num.r.centerX())) {
                        num = x;
                    }
                }
            }
        }
        return num;
    }

    private long stepTabSwitcher(Screen s) {
        int[] sc = screen();
        Item best = null;
        for (Item x : s.items) {
            if (!x.t.isEmpty() && x.t.contains("turboab") && !x.t.contains("ferm") && !x.t.contains("close") && !x.t.contains("recherch") && x.r.centerY() >= sc[1] * 0.17f && x.r.centerY() <= sc[1] * 0.93f && (best == null || x.t.startsWith("tâches") || x.t.startsWith("taches"))) {
                if (best == null || (!best.t.startsWith("tâches") && !best.t.startsWith("taches"))) {
                    best = x;
                }
            }
        }
        if (best != null) {
            setStatus("Onglet TurboAbonnes trouvé");
            pushEvent("Onglet TurboAbonnes trouvé");
            this.tabScroll = 0;
            clickWeb(best);
            return 1800L;
        }
        int p = this.tabScroll % 40;
        this.tabScroll++;
        if (this.tabScroll > 130) {
            this.tabScroll = 0;
            try {
                Intent v = new Intent("android.intent.action.VIEW", Uri.parse("https://app.turboabonnes.com/tasks"));
                if (!this.prefs.browserPkg().isEmpty()) {
                    v.setPackage(this.prefs.browserPkg());
                }
                v.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(v);
                log("Onglet TurboAbonnes introuvable : ouverture de la page Tâches");
                pushEvent("Nouvel onglet TurboAbonnes");
                return 2500L;
            } catch (Throwable th) {
                log("Ouverture de la page impossible");
                return 2500L;
            }
        }
        setStatus("Recherche de l'onglet TurboAbonnes (défilement)…");
        if (p < 10 || p >= 26) {
            swipe(sc[0] * 0.5f, sc[1] * 0.8f, sc[0] * 0.5f, sc[1] * 0.38f);
            return 900L;
        }
        swipe(sc[0] * 0.5f, sc[1] * 0.36f, sc[0] * 0.5f, sc[1] * 0.82f);
        return 900L;
    }

    private void pgReset() {
        this.pgInfoPrev = "";
        this.pgClicked = false;
        this.pgWrap = false;
        this.pgSame = 0;
        this.pgTop = 0;
        this.pgSearch = 0;
    }

    private boolean arrowEnabled(Item x) {
        try {
            return x.clk == null || x.clk.isEnabled();
        } catch (Throwable th) {
            return true;
        }
    }

    private Item pagerArrow(Screen s, Item info, boolean next) {
        if (info == null) {
            return null;
        }
        int[] sc = screen();
        Item best = null;
        for (Item x : s.items) {
            if (x != info && !x.edit && !x.t.isEmpty() && x.r.top > 0 && arrowEnabled(x)
                    && Math.abs(x.r.centerY() - info.r.centerY()) <= (info.r.height() * 2) + 60
                    && x.r.width() <= sc[0] * 0.3f && x.r.height() <= sc[1] * 0.12f) {
                String str = x.t;
                if (next) {
                    if (Rules.isNextArrowText(str) && x.r.centerX() > info.r.centerX()) {
                        if (best == null || x.r.centerX() > best.r.centerX()) {
                            best = x;
                        }
                    }
                } else if (Rules.isPrevArrowText(str) && x.r.centerX() < info.r.centerX()) {
                    if (best == null || x.r.centerX() < best.r.centerX()) {
                        best = x;
                    }
                }
            }
        }
        if (best != null) {
            return best;
        }
        for (Item x2 : s.items) {
            if (x2 != info && !x2.edit && x2.r.top > 0 && arrowEnabled(x2) && Math.abs(x2.r.centerY() - info.r.centerY()) <= (info.r.height() * 2) + 60 && x2.r.width() <= sc[0] * 0.3f && x2.r.height() <= sc[1] * 0.12f && (x2.t.isEmpty() || Rules.isNextArrowText(x2.t) || Rules.isPrevArrowText(x2.t))) {
                if (next) {
                    if ((x2.t.isEmpty() || Rules.isNextArrowText(x2.t)) && x2.r.centerX() > info.r.centerX() && (best == null || x2.r.centerX() > best.r.centerX())) {
                        best = x2;
                    }
                } else if ((x2.t.isEmpty() || Rules.isPrevArrowText(x2.t)) && x2.r.centerX() < info.r.centerX() && (best == null || x2.r.centerX() < best.r.centerX())) {
                    best = x2;
                }
            }
        }
        return best;
    }

    private boolean clickNextPage(Screen s) {
        Item info = null;
        for (Item x : s.items) {
            if (!x.t.isEmpty() && Rules.isPageInfo(x.t)) {
                info = x;
                break;
            }
        }
        String cur = info == null ? "" : info.t;
        if (this.pgClicked) {
            if (cur.isEmpty() || !cur.equals(this.pgInfoPrev)) {
                this.pgSame = 0;
            } else {
                this.pgSame++;
            }
        }
        this.pgClicked = false;
        if (info == null) {
            return false;
        }
        int[] nums = Rules.pageNumbers(info.t);
        boolean last = nums != null && nums[1] >= nums[2];
        boolean first = nums != null && nums[0] <= 1;
        if (last && !this.pgWrap && !first) {
            this.pgWrap = true;
            this.pgSame = 0;
            this.pgSearch = 0;
            log("Dernière page de la liste (" + Rules.clip(info.raw, 18) + ") : retour à la première page puis on recommence");
            pushEvent("Liste : retour à la 1re page");
        }
        if (this.pgWrap) {
            if (nums == null) {
                int i = this.pgSearch + 1;
                this.pgSearch = i;
                if (i > 8) {
                    this.pgWrap = false;
                    this.pgSearch = 0;
                    this.pgInfoPrev = "";
                    return false;
                }
                int[] sw = screen();
                swipe(sw[0] * 0.5f, sw[1] * 0.74f, sw[0] * 0.5f, sw[1] * 0.34f);
                return true;
            }
            this.pgSearch = 0;
            if (first) {
                this.pgWrap = false;
                this.pgSame = 0;
                this.pgInfoPrev = "";
                this.pgTop = 3;
                log("Retour à la 1re page : on recommence la recherche");
                return true;
            }
            Item pv = pagerArrow(s, info, false);
            if (pv == null || this.pgSame >= 3) {
                this.pgWrap = false;
                this.pgSame = 0;
                this.pgInfoPrev = "";
                log("Retour à la 1re page : flèche de gauche inutilisable, j'utilise un autre onglet");
                return false;
            }
            this.pgInfoPrev = cur;
            this.pgClicked = true;
            setStatus("Liste parcourue : retour à la première page (" + Rules.clip(info.raw, 16) + ")");
            clickWeb(pv);
            return true;
        }
        Item best = pagerArrow(s, info, true);
        if (best == null) {
            return false;
        }
        if (this.pgSame >= 3) {
            this.pgSame = 0;
            this.pgInfoPrev = "";
            log("« Page suivante » sans effet (3 appuis) : autre moyen");
            return false;
        }
        this.pgInfoPrev = cur;
        this.pgClicked = true;
        setStatus("Liste épuisée : page suivante" + (info != null ? " (" + Rules.clip(info.raw, 16) + ")" : ""));
        pushEvent("Liste : page suivante");
        clickWeb(best);
        this.pgTop = 3;
        return true;
    }

    private int zoomState(Screen s) {
        int[] sc = screen();
        float w = sc[0];
        for (Item i : s.items) {
            if (!i.t.isEmpty() && (Rules.isStart(i.t) || Rules.isVerify(i.t) || Rules.isNext(i.t))) {
                if (i.r.width() > 1.12f * w || i.r.left < (-w) * 0.08f || i.r.right > 1.08f * w) {
                    this.zoomWhy = "« " + Rules.clip(i.t, 20) + " » x=" + i.r.left + ".." + i.r.right + " écran=" + Math.round(w);
                    return 1;
                }
            }
        }
        return 0;
    }

    private long fixZoomIfNeeded(Screen s, long now) {
        int z = zoomState(s);
        if (z == 0) {
            this.zoomFixes = 0;
            this.zoomWaitUntil = 0L;
            return 0L;
        }
        if (now < this.zoomWaitUntil) {
            return 0L;
        }
        if (now - this.lastZoomFixAt < 2500) {
            return 500L;
        }
        if (this.zoomFixes >= 5) {
            this.zoomFixes = 0;
            this.zoomWaitUntil = 30000 + now;
            log("Zoom persistant après 5 pincements : on continue 30 s puis on réessaie");
            return 0L;
        }
        this.lastZoomFixAt = now;
        this.zoomFixes++;
        log("Page zoomée détectée (" + this.zoomWhy + ") : pincement " + this.zoomFixes + "/5");
        setStatus("Remise de la page à la taille normale…");
        pinchIn();
        markAct(3000L);
        return 1200L;
    }

    private void pinchIn() {
        int[] sc = screen();
        float cx = sc[0] * 0.5f;
        float y = sc[1] * 0.5f;
        float d0 = sc[0] * 0.86f;
        float d1 = 0.35f * d0;
        Path a = new Path();
        a.moveTo(cx - (d0 / 2.0f), y);
        a.lineTo(cx - (d1 / 2.0f), y);
        Path b = new Path();
        b.moveTo((d0 / 2.0f) + cx, y);
        b.lineTo((d1 / 2.0f) + cx, y);
        GestureDescription.Builder g = new GestureDescription.Builder();
        g.addStroke(new GestureDescription.StrokeDescription(a, 0L, 420L));
        g.addStroke(new GestureDescription.StrokeDescription(b, 0L, 420L));
        this.gestureBusy = true;
        this.gestureStartedAt = SystemClock.uptimeMillis();
        this.lastGestureAt = this.gestureStartedAt;
        boolean accepted = false;
        try {
            accepted = dispatchGesture(g.build(), new GestureResultCallback() { // from class: mg.turbobot.TurboBotService.8
                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                public void onCompleted(GestureDescription d) {
                    TurboBotService.this.gestureBusy = false;
                }

                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                public void onCancelled(GestureDescription d) {
                    TurboBotService.this.gestureBusy = false;
                }
            }, this.handler);
        } catch (Throwable t) {
            log("Pincement impossible : " + t.getMessage());
        }
        if (!accepted) {
            this.gestureBusy = false;
        }
    }

    private static long sigOf(String pkg, Screen s) {
        long h = -3750763034362895579L;
        for (int i = 0; i < pkg.length(); i++) {
            h = (h ^ ((long) pkg.charAt(i))) * 1099511628211L;
        }
        for (Item it : s.items) {
            if (!it.t.isEmpty()) {
                String t = Rules.sigText(it.t);
                for (int i2 = 0; i2 < t.length(); i2++) {
                    h = (h ^ ((long) t.charAt(i2))) * 1099511628211L;
                }
                h = (h ^ 124) * 1099511628211L;
            }
        }
        return h;
    }

    private long goBack() {
        if (SystemClock.uptimeMillis() < this.recentsUntil) {
            return 300L;
        }
        setPhase(3);
        this.lastReturnAt = SystemClock.uptimeMillis();
        this.returnTries++;
        if (this.returnTries == 1) {
            pushEvent("Retour vers " + this.prefs.siteName() + "…");
        }
        if (this.returnTries > 12) {
            this.returnTries = 0;
            this.returnCycles++;
            if (this.returnCycles >= 4) {
                this.returnCycles = 0;
                log("Retour impossible depuis 4 cycles : pause de 60 s puis on recommence");
                pushEvent("Retour impossible : nouvel essai dans 60 s");
                return 60000L;
            }
            log("Retour difficile : pause de 20 s puis nouvel essai (" + this.returnCycles + "/4)");
            return 20000L;
        }
        String bp = siteHost();
        int m = (this.returnTries - 1) % 3;
        if (m == 0 && !bp.isEmpty()) {
            try {
                Intent i = siteLaunchIntent(bp);
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    startActivity(i);
                    log("Retour : ouverture du navigateur");
                    markAct(3000L);
                    return 800L;
                }
            } catch (Throwable t) {
                log("Retour direct impossible : " + t.getClass().getSimpleName());
            }
            m = 1;
        }
        if (m == 1) {
            performGlobalAction(3);
            this.recentsUntil = SystemClock.uptimeMillis() + 2600;
            final int[] sc = screen();
            this.handler.postDelayed(new Runnable() { // from class: mg.turbobot.TurboBotService.9
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (TurboBotService.this.running) {
                            AccessibilityNodeInfo r2 = TurboBotService.this.getRootInActiveWindow();
                            String string = "";
                            String p2 = "";
                            if (r2 != null) {
                                CharSequence c2 = r2.getPackageName();
                                if (c2 != null) {
                                    string = c2.toString();
                                }
                                p2 = string;
                                TurboBotService.safeRecycle(r2);
                            }
                            if (p2.isEmpty() || p2.equals(TurboBotService.this.siteHost()) || Rules.isSocial(p2)) {
                                return;
                            }
                            TurboBotService.this.tapForce(sc[0] * 0.035f, sc[1] * 0.45f);
                        }
                    } catch (Throwable t2) {
                        TurboBotService.log("Retour (récentes) : erreur " + t2.getClass().getSimpleName());
                    }
                }
            }, 1100L);
            log("Retour : applications récentes");
            return 2600L;
        }
        performGlobalAction(1);
        log("Retour : touche précédent");
        markAct(2500L);
        return 800L;
    }

    private static final class Item {
        AccessibilityNodeInfo clk;
        boolean edit;
        AccessibilityNodeInfo node;
        Rect r;
        String raw;
        String t;
        boolean webClk;

        private Item() {
            this.raw = "";
            this.r = new Rect();
        }

        boolean isClk() {
            return this.clk != null || this.webClk;
        }
    }

    private static final class Screen {
        final List<Item> items;
        final List<AccessibilityNodeInfo> nodes;

        private Screen() {
            this.items = new ArrayList();
            this.nodes = new ArrayList();
        }

        boolean has(Pred p) {
            return first(p) != null;
        }

        int kind() {
            int k;
            for (Item i : this.items) {
                if (!i.t.isEmpty() && (k = Rules.kindOf(i.t)) != 0) {
                    return k;
                }
            }
            return 0;
        }

        Item first(Pred p) {
            for (Item i : this.items) {
                if (!i.t.isEmpty() && p.ok(i.t)) {
                    return i;
                }
            }
            return null;
        }

        String sample(int max) {
            StringBuilder b = new StringBuilder();
            int n = 0;
            for (Item i : this.items) {
                if (!i.t.isEmpty()) {
                    if (n >= max) {
                        break;
                    }
                    if (b.length() > 0) {
                        b.append(" | ");
                    }
                    b.append(i.t.length() > 26 ? i.t.substring(0, 26) : i.t);
                    n++;
                }
            }
            return b.toString();
        }

        void release() {
            for (AccessibilityNodeInfo n : this.nodes) {
                TurboBotService.safeRecycle(n);
            }
            this.nodes.clear();
            this.items.clear();
        }
    }

    private Screen scan(AccessibilityNodeInfo root) {
        Screen s = new Screen();
        int[] counter = {0};
        scanNode(root, null, 0, s, counter);
        return s;
    }

    private void scanNode(AccessibilityNodeInfo n, AccessibilityNodeInfo clkAnc, int depth, Screen s, int[] counter) {
        if (n == null || depth > MAX_DEPTH) {
            return;
        }
        boolean icon = false;
        if (counter[0] >= MAX_NODES) {
            return;
        }
        counter[0] = counter[0] + 1;
        AccessibilityNodeInfo clk = n.isClickable() ? n : clkAnc;
        if (n.isVisibleToUser()) {
            Rect b = new Rect();
            n.getBoundsInScreen(b);
            String t = Rules.norm(n.getText());
            if (t.isEmpty()) {
                t = Rules.norm(n.getContentDescription());
            }
            if (t.isEmpty() && n.isClickable() && n.getChildCount() == 0) {
                icon = true;
            }
            boolean ed = n.isEditable();
            if ((!t.isEmpty() || icon || ed) && b.width() > 0 && b.height() > 0) {
                Item i = new Item();
                i.node = n;
                i.edit = ed;
                i.t = t;
                CharSequence rc = n.getText();
                if (rc == null || rc.length() == 0) {
                    rc = n.getContentDescription();
                }
                i.raw = rc == null ? "" : rc.toString();
                i.r.set(b);
                i.clk = clk;
                s.items.add(i);
            }
        }
        int cc = n.getChildCount();
        for (int k = 0; k < cc; k++) {
            AccessibilityNodeInfo c = n.getChild(k);
            if (c != null) {
                s.nodes.add(c);
                scanNode(c, clk, depth + 1, s, counter);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void safeRecycle(AccessibilityNodeInfo n) {
        if (n == null) {
            return;
        }
        try {
            n.recycle();
        } catch (Throwable th) {
        }
    }

    private boolean click(Item it) {
        if (!it.t.isEmpty() && (Rules.isBrokenLink(it.t) || Rules.isLogout(it.t) || (Rules.isConfirmReport(it.t) && !this.allowReport))) {
            log("Clic refusé : « " + Rules.clip(it.t, 30) + " » est interdit");
            return false;
        }
        if (!it.t.isEmpty() && Rules.isUnfollowText(it.t)) {
            log("Clic refusé : « " + Rules.clip(it.t, 30) + " » (désabonnement) est interdit");
            return false;
        }
        String str = "(icône)";
        if (this.sitePageNow && topIconZone(it)) {
            log("Clic refusé : « " + Rules.clip(it.t.isEmpty() ? "(icône)" : it.t, 20) + " » est une icône du haut de la page (jamais touchée)");
            return false;
        }
        log("Clic « " + Rules.clip(it.t.isEmpty() ? "(icône)" : it.t, 30) + " » " + it.r.centerX() + "," + it.r.centerY());
        String key = it.t + "@" + it.r.centerX() + "," + it.r.centerY();
        if (key.equals(this.lastClickKey)) {
            this.clickRepeat++;
        } else {
            this.lastClickKey = key;
            this.clickRepeat = 0;
        }
        StringBuilder sbAppend = new StringBuilder().append(this.clickRepeat == 0 ? "Appui : " : "Nouvel appui (" + (this.clickRepeat + 1) + ") : ");
        if (!it.t.isEmpty()) {
            str = it.raw.isEmpty() ? it.t : it.raw;
        }
        pushEvent(sbAppend.append(Rules.clip(str, 26)).toString());
        boolean tapFirst = this.clickRepeat % 2 == 0;
        boolean ok = false;
        if (!tapFirst && it.clk != null) {
            showCursor(it.r.centerX(), it.r.centerY(), it.r.centerX(), it.r.centerY(), Math.max(110L, Math.round(240.0f / Math.max(1.0f, this.speedF))), 0L);
            try {
                ok = it.clk.performAction(16);
            } catch (Throwable th) {
            }
            if (ok) {
                markAct(2200L);
            }
        }
        if (!ok) {
            float px = it.r.centerX();
            float py = it.r.centerY();
            if (!it.t.isEmpty() && ((Rules.isStart(it.t) || Rules.isVerify(it.t) || Rules.isNext(it.t)) && it.r.width() > screen()[0] * 0.6f)) {
                px = it.r.left + (it.r.width() * 0.07f);
            }
            return it.t.isEmpty() ? tap(px, py) : tapForce(px, py);
        }
        return ok;
    }

    private boolean clickNode(Item it) {
        if (it == null || it.clk == null) {
            return false;
        }
        boolean ok = false;
        showCursor(it.r.centerX(), it.r.centerY(), it.r.centerX(), it.r.centerY(), Math.max(110L, Math.round(240.0f / Math.max(1.0f, this.speedF))), 0L);
        try {
            ok = it.clk.performAction(16);
        } catch (Throwable th) {
        }
        if (ok) {
            markAct(3000L);
        }
        log("Clic accessibilité « " + Rules.clip(it.t, 30) + " » : " + (ok ? "accepté" : "refusé"));
        return ok;
    }

    private boolean topIconZone(Item it) {
        if (it == null || it.r == null) {
            return false;
        }
        int[] sc = screen();
        if (it.r.centerY() >= sc[1] * 0.24f) {
            return false;
        }
        String t = it.t == null ? "" : it.t;
        if (t.isEmpty()) {
            return true;
        }
        return t.matches("[\\$€£]\\s*[0-9][0-9 ., ]*") || t.matches("[0-9][0-9 ., ]*\\s*[\\$€£]");
    }

    private boolean clickWeb(Item it) {
        boolean ok;
        long now = SystemClock.uptimeMillis();
        int i = 0;
        this.guardBlocked = false;
        if (this.sitePageNow && topIconZone(it)) {
            log("Clic refusé : « " + Rules.clip(it.t.isEmpty() ? "(icône)" : it.t, 20) + " » est une icône du haut de la page (jamais touchée)");
            return false;
        }
        if (!it.t.isEmpty() && ((Rules.isStart(it.t) || Rules.isVerify(it.t) || Rules.isNext(it.t) || Rules.isCancelTask(it.t) || Rules.isConfirmCancel(it.t) || Rules.isConfirmReport(it.t) || Rules.isKeep(it.t)) && !stillThere(it))) {
            log("Bouton « " + Rules.clip(it.t, 24) + " » déplacé ou page zoomée : on relit avant de toucher");
            this.guardBlocked = true;
            return false;
        }
        if (!it.t.isEmpty() && (Rules.isProofAdd(it.t) || Rules.isProofSend(it.t))) {
            if (inDanger(it.r.centerX(), it.r.centerY())) {
                log("Appui refusé : « " + Rules.clip(it.t, 24) + " » " + it.r.centerX() + "," + it.r.centerY() + " est dans la zone d'« Annuler la tâche » : je relis");
                this.guardBlocked = true;
                return false;
            }
            if (!stillThere(it)) {
                log("Bouton « " + Rules.clip(it.t, 24) + " » déplacé : on relit avant de toucher");
                this.guardBlocked = true;
                return false;
            }
        }
        String key = it.t + "@" + it.r.centerX() + "," + it.r.centerY();
        if (!key.equals(this.webKey) || now - this.webAt >= 30000) {
            this.webKey = key;
        } else {
            i = this.webRepeat + 1;
        }
        this.webRepeat = i;
        this.webAt = now;
        boolean ok2 = false;
        if (this.webRepeat % 2 == 1 && webReady() && it.webClk && !inDanger(it.r.centerX(), it.r.centerY())) {
            showCursor(it.r.centerX(), it.r.centerY(), it.r.centerX(), it.r.centerY(), Math.max(110L, Math.round(240.0f / Math.max(1.0f, this.speedF))), 0L);
            ok = TurboWebActivity.jsClickAt(it.r.centerX(), it.r.centerY());
            log("Clic WebView « " + Rules.clip(it.t, 30) + " » : " + (ok ? "envoyé" : "refusé"));
        } else if (this.webRepeat % 2 == 1 && it.clk != null) {
            showCursor(it.r.centerX(), it.r.centerY(), it.r.centerX(), it.r.centerY(), Math.max(110L, Math.round(240.0f / Math.max(1.0f, this.speedF))), 0L);
            try {
                ok2 = it.clk.performAction(16);
            } catch (Throwable th) {
            }
            log("Clic accessibilité « " + Rules.clip(it.t, 30) + " » : " + (ok2 ? "accepté" : "refusé"));
            ok = ok2;
        } else {
            ok = click(it);
        }
        markAct(this.webRepeat == 0 ? 4500L : 6000L);
        return ok;
    }

    private boolean stillThere(Item it) {
        if (webReady()) {
            Screen wf = scanWeb();
            int tolw = Math.max(8, it.r.height() / 4);
            for (Item x : wf.items) {
                if (x.t.equals(it.t) && Math.abs(x.r.centerX() - it.r.centerX()) <= tolw && Math.abs(x.r.centerY() - it.r.centerY()) <= tolw) {
                    return true;
                }
            }
            return false;
        }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return false;
        }
        Screen f = null;
        try {
            f = scan(root);
            if (SystemClock.uptimeMillis() >= this.zoomWaitUntil && zoomState(f) != 0) {
                return false;
            }
            int tol = Math.max(8, it.r.height() / 4);
            for (Item x2 : f.items) {
                if (x2.t.equals(it.t) && Math.abs(x2.r.centerX() - it.r.centerX()) <= tol && Math.abs(x2.r.centerY() - it.r.centerY()) <= tol) {
                    return true;
                }
            }
            return false;
        } finally {
            if (f != null) {
                f.release();
            }
            safeRecycle(root);
        }
    }

    private void resetMagnification(long now) {
        if (now - this.lastMagCheck < 1000) {
            return;
        }
        this.lastMagCheck = now;
        try {
            MagnificationController mc = getMagnificationController();
            if (mc != null && mc.getScale() > 1.02f) {
                mc.reset(false);
                log("Loupe d'accessibilité active : remise à 100 %");
            }
        } catch (Throwable th) {
        }
    }

    private boolean swipe(float x0, float y0, float x1, float y1) {
        Path p = new Path();
        p.moveTo(x0, y0);
        p.lineTo(x1, y1);
        markAct(1600L);
        return gesture(p, Math.max(140L, Math.round(260.0f / Math.max(1.0f, this.speedF))));
    }

    private void computeDanger(Screen s) {
        this.danger.clear();
        for (Item i : s.items) {
            if (!i.t.isEmpty() && (Rules.isBrokenLink(i.t) || Rules.isCancelTask(i.t) || Rules.isCopy(i.t) || Rules.isConfirmReport(i.t) || Rules.isConfirmCancel(i.t))) {
                Rect r = new Rect(i.r.left, i.r.top, i.r.right, i.r.bottom);
                int m = Math.max(10, i.r.height() / 4);
                r.left -= m;
                r.right += m;
                r.top -= m;
                r.bottom += m;
                this.danger.add(r);
            }
        }
    }

    private boolean inDanger(float x, float y) {
        for (Rect r : this.danger) {
            if (r.contains(Math.round(x), Math.round(y))) {
                return true;
            }
        }
        return false;
    }

    private boolean tap(float x, float y) {
        if (this.sitePageNow && y < screen()[1] * 0.165f) {
            this.tapRefused = true;
            log("Tap refusé (haut de la page, sous le bloc flottant) " + Math.round(x) + "," + Math.round(y));
            return false;
        }
        if (inDanger(x, y)) {
            this.tapRefused = true;
            log("Tap refusé (zone dangereuse) " + Math.round(x) + "," + Math.round(y));
            return false;
        }
        return tapForce(x, y);
    }

    private boolean tapLong(float x, float y) {
        if (inDanger(x, y)) {
            this.tapRefused = true;
            log("Tap refusé (zone dangereuse) " + Math.round(x) + "," + Math.round(y));
            return false;
        }
        Path p = new Path();
        p.moveTo(x, y);
        p.lineTo(x + 1.0f, 1.0f + y);
        markAct(3000L);
        pushEvent("Appui sur le lien (essai " + this.linkTries + ")");
        log("Tap appuyé " + Math.round(x) + "," + Math.round(y));
        return gesture(p, 110L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean tapForce(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        markAct(2200L);
        return gesture(p, 60L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r15v1 */
    /* JADX WARN: Type inference failed for: r15v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r15v3 */
    /* JADX WARN: Type inference failed for: r15v4 */
    /* JADX WARN: Type inference failed for: r15v5 */
    public boolean gesture(final Path p, final long durationMs) {
        int r15 = 1;
        boolean accepted;
        boolean okPos;
        if (this.stopBtn != null && !this.deferredGesture) {
            float[] pos = new float[2];
            try {
                if (new PathMeasure(p, false).getPosTan(0.0f, pos, null) && overlayCovers(pos[0], pos[1])) {
                    parkStop(pos[0], pos[1]);
                    this.gestureBusy = true;
                    this.gestureStartedAt = SystemClock.uptimeMillis();
                    this.lastGestureAt = this.gestureStartedAt;
                    this.handler.postDelayed(new Runnable() { // from class: mg.turbobot.TurboBotService.63
                        @Override // java.lang.Runnable
                        public void run() {
                            TurboBotService.this.gestureBusy = false;
                            if (TurboBotService.this.running) {
                                TurboBotService.this.deferredGesture = true;
                                try {
                                    TurboBotService.this.gesture(p, durationMs);
                                } finally {
                                    TurboBotService.this.deferredGesture = false;
                                }
                            }
                        }
                    }, 180L);
                    return true;
                }
            } catch (Throwable th) {
            }
        }
        if (!this.prefs.cursor() || this.cursorReady || !this.running) {
            r15 = 1;
        } else {
            try {
                PathMeasure pm = new PathMeasure(p, false);
                float[] a0 = new float[2];
                float[] a1 = new float[2];
                boolean okPos2 = pm.getPosTan(0.0f, a0, null) && pm.getPosTan(pm.getLength(), a1, null);
                if (okPos2) {
                    okPos = okPos2;
                } else {
                    RectF bb = new RectF();
                    p.computeBounds(bb, true);
                    float fCenterX = bb.centerX();
                    a1[0] = fCenterX;
                    a0[0] = fCenterX;
                    float fCenterY = bb.centerY();
                    a1[1] = fCenterY;
                    a0[1] = fCenterY;
                    okPos = true;
                }
                if (okPos) {
                    long glide = Math.max(110L, Math.round(240.0f / Math.max(1.0f, this.speedF)));
                    r15 = 1;
                    try {
                        showCursor(a0[0], a0[1], a1[0], a1[1], glide, durationMs);
                        this.gestureBusy = true;
                        this.gestureStartedAt = SystemClock.uptimeMillis();
                        this.lastGestureAt = this.gestureStartedAt;
                        this.handler.postDelayed(new Runnable() { // from class: mg.turbobot.TurboBotService.64
                            @Override // java.lang.Runnable
                            public void run() {
                                TurboBotService.this.gestureBusy = false;
                                if (TurboBotService.this.running) {
                                    TurboBotService.this.cursorReady = true;
                                    try {
                                        TurboBotService.this.gesture(p, durationMs);
                                    } finally {
                                        TurboBotService.this.cursorReady = false;
                                    }
                                }
                            }
                        }, glide + 40);
                        return true;
                    } catch (Throwable th2) {
                    }
                } else {
                    r15 = 1;
                }
            } catch (Throwable th3) {
                r15 = 1;
            }
        }
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(p, 0L, Math.max(1L, durationMs)));
        this.gestureBusy = r15 != 0;
        this.gestureStartedAt = SystemClock.uptimeMillis();
        this.lastGestureAt = this.gestureStartedAt;
        try {
            accepted = dispatchGesture(b.build(), new GestureResultCallback() { // from class: mg.turbobot.TurboBotService.65
                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                public void onCompleted(GestureDescription d) {
                    TurboBotService.this.gestureBusy = false;
                    TurboBotService.this.gestureFails = 0;
                    TurboBotService.this.gestureCycles = 0;
                }

                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                public void onCancelled(GestureDescription d) {
                    TurboBotService.this.gestureBusy = false;
                    TurboBotService.this.gestureFails++;
                    TurboBotService.log("Geste annulé par le système");
                }
            }, this.handler);
        } catch (Throwable t) {
            log("dispatchGesture a échoué : " + t.getMessage());
            accepted = false;
        }
        if (!accepted) {
            this.gestureBusy = false;
            this.gestureFails += r15;
        }
        return accepted;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int[] screen() {
        DisplayMetrics dm = new DisplayMetrics();
        WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        wm.getDefaultDisplay().getRealMetrics(dm);
        return new int[]{dm.widthPixels, dm.heightPixels};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int statusBarH() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : dp(24);
    }

    private GradientDrawable rounded(int fill, int radiusDp, int stroke, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            g.setStroke(dp(strokeDp), stroke);
        }
        return g;
    }

    private GradientDrawable clay(int top, int bottom, int radiusDp, int stroke, int strokeDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            g.setStroke(dp(strokeDp), stroke);
        }
        return g;
    }

    private Drawable clayPanel() {
        return rounded(HUD_BG, 18, HUD_BORDER, 1);
    }

    private void hudAccentText(TextView v) {
        v.getPaint().setShader(null);
        v.setTextColor(HUD_ACCENT);
        v.setShadowLayer(0.0f, 0.0f, 0.0f, 0);
    }

    private Drawable hudIcon(int res, int color, int sizeDp) {
        Drawable d = ResourcesCompat.getDrawable(getResources(), res, null).mutate();
        d.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        d.setBounds(0, 0, dp(sizeDp), dp(sizeDp));
        return d;
    }

    private TextView hudText(String t, float sp, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        if (bold) {
            v.setTypeface(this.hudBold);
        } else {
            v.setTypeface(this.hudRegular);
        }
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hudToggleKind(String net, int k) {
        boolean nowOn;
        boolean netOn = netAllows(net);
        boolean kOn = this.prefs.kindOn(net, k);
        if (netOn && kOn) {
            this.prefs.setKind(net, k, false);
            nowOn = false;
        } else {
            if (!netOn) {
                setNetPref(net, true);
            }
            this.prefs.setKind(net, k, true);
            nowOn = true;
        }
        log("Menu : " + net + " type " + k + (nowOn ? " coché" : " décoché"));
        hudRefresh(true);
    }

    private TextView hudButton(String label, int color, int borderColor, Runnable act) {
        TextView b = hudText(label, 12.0f, color, true);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 10, borderColor, 1));
        b.setPadding(dp(9), dp(2), dp(9), dp(2));
        this.ctlViews.add(b);
        this.ctlActs.add(act);
        return b;
    }

    private ImageView hudIconButton(int res, int color, int borderColor, Runnable act) {
        ImageView b = new ImageView(this);
        b.setImageResource(res);
        b.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        b.setPadding(dp(7), dp(5), dp(7), dp(5));
        b.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 10, borderColor, 1));
        this.ctlViews.add(b);
        this.ctlActs.add(act);
        return b;
    }

    private void showOverlay() {
        boolean z;
        if (this.stopBtn != null) {
            return;
        }
        final WindowManager windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        this.ctlViews.clear();
        this.ctlActs.clear();
        try {
            LinearLayout linearLayout = new HudTouchLayout(this);
            linearLayout.setOrientation(LinearLayout.HORIZONTAL);
            linearLayout.setGravity(Gravity.CENTER_VERTICAL);
            boolean z2 = false;
            int iMin = -2;
            if (this.prefs.hud()) {
                try {
                    View viewBuildHudBox = buildHudBox();
                    linearLayout.addView(viewBuildHudBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    this.hudPanel = viewBuildHudBox;
                    View viewBuildHudCompact = buildHudCompact();
                    linearLayout.addView(viewBuildHudCompact, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    this.hudCompact = viewBuildHudCompact;
                    boolean zHudBig = this.prefs.hudBig();
                    viewBuildHudBox.setVisibility(zHudBig ? View.VISIBLE : View.GONE);
                    viewBuildHudCompact.setVisibility(zHudBig ? View.GONE : View.VISIBLE);
                    z2 = true;
                } catch (Throwable th) {
                    this.hudPanel = null;
                    this.hudCompact = null;
                    this.ctlViews.clear();
                    this.ctlActs.clear();
                    log("Panneau de mouvement indisponible : " + th.getMessage());
                }
            }
            if (!z2) {
                ImageView imageView = new ImageView(this);
                imageView.setImageResource(R.drawable.ic_hud_stop);
                imageView.setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                imageView.setPadding(dp(13), dp(13), dp(13), dp(13));
                GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFFFF6B98, 0xFFC83669});
                gradientDrawable.setShape(GradientDrawable.OVAL);
                gradientDrawable.setStroke(dp(2), HUD_ACCENT);
                imageView.setBackground(gradientDrawable);
                imageView.setContentDescription("Arrêter TurboPR");
                this.ctlViews.add(imageView);
                this.ctlActs.add(new Runnable() { // from class: mg.turbobot.TurboBotService.66
                    @Override // java.lang.Runnable
                    public void run() {
                        TurboBotService.this.stopInternal("arrêt manuel (bouton flottant)");
                    }
                });
                linearLayout.addView(imageView, new LinearLayout.LayoutParams(dp(48), dp(48)));
            }
            int i3 = screen()[0];
            if (z2 && this.prefs.hudBig()) {
                z = true;
            } else {
                z = false;
            }
            if (z2) {
                iMin = z ? Math.min(i3 - dp(12), dp(470)) : dp(HUD_SQ);
            }
            final WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(iMin, -2, 2032, 168, -3);
            layoutParams.gravity = Gravity.TOP | Gravity.START;
            int iDp = z2 ? layoutParams.width : dp(48);
            layoutParams.x = (!z2 || z) ? (i3 - iDp) / 2 : (i3 - iDp) - dp(6);
            layoutParams.y = dp(4);
            if (this.prefs.dockX() >= 0 && this.prefs.dockY() >= 0) {
                layoutParams.x = Math.max(0, Math.min(this.prefs.dockX(), i3 - iDp));
                layoutParams.y = Math.max(0, Math.min(this.prefs.dockY(), screen()[1] - dp(80)));
            } else if (!z2) {
                layoutParams.x = (i3 - dp(48)) - dp(6);
                layoutParams.y = Math.round(screen()[1] * 0.5f);
            }
            int estimatedHeight = z ? dp(300) : dp(122);
            layoutParams.y = Math.max(0, Math.min(layoutParams.y, screen()[1] - estimatedHeight));
            this.stopLp = layoutParams;
            final int scaledTouchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
            linearLayout.setOnTouchListener(new View.OnTouchListener() { // from class: mg.turbobot.TurboBotService.67
                private float downX;
                private float downY;
                private int hit = -1;
                private boolean moved;
                private int startX;
                private int startY;

                private int controlAt(float rx, float ry) {
                    int[] l = new int[2];
                    int pad = TurboBotService.this.dp(5);
                    for (int i4 = 0; i4 < TurboBotService.this.ctlViews.size(); i4++) {
                        View c = (View) TurboBotService.this.ctlViews.get(i4);
                        if (c.getVisibility() == View.VISIBLE && c.isShown() && c.getWidth() > 0) {
                            c.getLocationOnScreen(l);
                            if (rx >= l[0] - pad && rx <= l[0] + c.getWidth() + pad && ry >= l[1] - pad && ry <= l[1] + c.getHeight() + pad) {
                                return i4;
                            }
                        }
                    }
                    return -1;
                }

                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View v, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case 0:
                            this.downX = e.getRawX();
                            this.downY = e.getRawY();
                            this.startX = layoutParams.x;
                            this.startY = layoutParams.y;
                            this.moved = false;
                            this.hit = controlAt(this.downX, this.downY);
                            return true;
                        case 1:
                            if (this.moved) {
                                TurboBotService.this.prefs.setDock(layoutParams.x, layoutParams.y);
                            } else if (this.hit >= 0 && this.hit < TurboBotService.this.ctlActs.size()) {
                                Runnable act = (Runnable) TurboBotService.this.ctlActs.get(this.hit);
                                TurboBotService.this.handler.post(act);
                                v.performClick();
                            }
                            return true;
                        case 2:
                            float dx = e.getRawX() - this.downX;
                            float dy = e.getRawY() - this.downY;
                            if (Math.abs(dx) > scaledTouchSlop || Math.abs(dy) > scaledTouchSlop) {
                                this.moved = true;
                            }
                            if (this.moved) {
                                int[] sc = TurboBotService.this.screen();
                                layoutParams.x = Math.max(0, Math.min(this.startX + Math.round(dx), sc[0] - v.getWidth()));
                                layoutParams.y = Math.max(0, Math.min(this.startY + Math.round(dy), sc[1] - v.getHeight()));
                                try {
                                    windowManager.updateViewLayout(v, layoutParams);
                                    break;
                                } catch (Throwable th2) {
                                }
                            }
                            return true;
                        default:
                            return false;
                    }
                    return true;
                }
            });
            windowManager.addView(linearLayout, layoutParams);
            this.stopBtn = linearLayout;
        } catch (Throwable th2) {
            this.stopBtn = null;
            this.hudPanel = null;
            this.hudCompact = null;
            log("Bloc flottant indisponible : " + th2.getMessage());
        }
        hudRefresh(true);
    }

    private static final class HudTouchLayout extends LinearLayout {
        HudTouchLayout(Context context) {
            super(context);
            setClickable(true);
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private View buildHudBox() {
        int i;
        char c;
        char c2;
        String[] fNet;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        Arrays.fill(this.hudStepState, -1);
        linearLayout.setBackground(clayPanel());
        linearLayout.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        this.hudMode = hudText(this.pr ? "PR.SOCIAL" : "TURBOABONNES", 11.0f, HUD_ACCENT, true);
        this.hudMode.setLetterSpacing(0.045f);
        hudAccentText(this.hudMode);
        View sp = new View(this);
        this.hudCount = hudText("", 10.0f, HUD_TEXT, true);
        this.hudCount.setCompoundDrawables(hudIcon(R.drawable.ic_hud_check, HUD_GREEN, 13), null, null, null);
        this.hudCount.setCompoundDrawablePadding(dp(4));
        ImageView hudBackIv = hudIconButton(R.drawable.ic_hud_back, HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.68
            @Override // java.lang.Runnable
            public void run() {
                if (!TurboBotService.this.paused) {
                    TurboBotService.this.togglePause();
                }
                try {
                    Intent bi = new Intent(TurboBotService.this, (Class<?>) MainActivity.class);
                    bi.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    TurboBotService.this.startActivity(bi);
                } catch (Throwable t) {
                    TurboBotService.log("Retour TurboPR impossible : " + t.getClass().getSimpleName());
                }
            }
        });
        hudBackIv.setContentDescription("Retour sur TurboPR");
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(34), dp(32));
        backLp.rightMargin = dp(9);
        top.addView(hudBackIv, backLp);
        top.addView(this.hudMode, new LinearLayout.LayoutParams(-2, -2));
        top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1.0f));
        top.addView(this.hudCount, new LinearLayout.LayoutParams(-2, -2));
        this.hudPauseIv = hudIconButton(R.drawable.ic_hud_pause, HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.69
            @Override // java.lang.Runnable
            public void run() {
                TurboBotService.this.togglePause();
            }
        });
        this.hudSpeedTv = hudButton("×1", HUD_TEXT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.70
            @Override // java.lang.Runnable
            public void run() {
                if (TurboBotService.this.hudSpeedRow != null) {
                    TurboBotService.this.hudSpeedRow.setVisibility(
                            TurboBotService.this.hudSpeedRow.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                }
                if (TurboBotService.this.hudFilterRow != null) {
                    TurboBotService.this.hudFilterRow.setVisibility(View.GONE);
                }
                TurboBotService.this.hudRefresh(true);
            }
        });
        TextView stopTv = hudButton("ARRÊTER", HUD_TEXT, HUD_PINK, new Runnable() { // from class: mg.turbobot.TurboBotService.71
            @Override // java.lang.Runnable
            public void run() {
                TurboBotService.this.stopInternal("arrêt manuel (bouton flottant)");
            }
        });
        stopTv.setBackground(clay(0xFF8C3151, 0xFF62243D, 10, HUD_PINK, 1));
        stopTv.setCompoundDrawables(hudIcon(R.drawable.ic_hud_stop, HUD_TEXT, 13), null, null, null);
        stopTv.setCompoundDrawablePadding(dp(5));
        stopTv.setContentDescription("Arrêter TurboPR");
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-2, dp(26));
        bl.leftMargin = dp(6);
        LinearLayout.LayoutParams pbl = new LinearLayout.LayoutParams(dp(30), dp(26));
        pbl.leftMargin = dp(6);
        this.hudMenuIv = hudIconButton(R.drawable.ic_hud_menu, HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.72
            @Override // java.lang.Runnable
            public void run() {
                if (TurboBotService.this.hudFilterRow != null) {
                    TurboBotService.this.hudFilterRow.setVisibility(
                            TurboBotService.this.hudFilterRow.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                }
                if (TurboBotService.this.hudSpeedRow != null) {
                    TurboBotService.this.hudSpeedRow.setVisibility(View.GONE);
                }
                TurboBotService.this.hudRefresh(true);
            }
        });
        this.hudMenuIv.setContentDescription("Réseaux et types de tâches");
        linearLayout.addView(top);
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams controlsLp = new LinearLayout.LayoutParams(-1, -2);
        controlsLp.topMargin = dp(8);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(38), dp(34));
        this.hudPauseIv.setContentDescription("Pause / reprise");
        controls.addView(this.hudPauseIv, iconLp);
        LinearLayout.LayoutParams speedLp = new LinearLayout.LayoutParams(0, dp(34), 1.0f);
        speedLp.leftMargin = dp(6);
        this.hudSpeedTv.setTextSize(11.0f);
        controls.addView(this.hudSpeedTv, speedLp);
        LinearLayout.LayoutParams menuLp = new LinearLayout.LayoutParams(dp(38), dp(34));
        menuLp.leftMargin = dp(6);
        controls.addView(this.hudMenuIv, menuLp);
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(dp(82), dp(34));
        stopLp.leftMargin = dp(6);
        controls.addView(stopTv, stopLp);
        linearLayout.addView(controls, controlsLp);
        LinearLayout steps = new LinearLayout(this);
        steps.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams slp0 = new LinearLayout.LayoutParams(-1, -2);
        slp0.topMargin = dp(8);
        int i2 = 0;
        while (i2 < 5) {
            TextView t = hudText(PHASES[i2], 8.5f, HUD_MUTED, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(2), dp(5), dp(2), dp(5));
            int i3 = i2;
            LinearLayout.LayoutParams slp1 = slp0;
            LinearLayout steps2 = steps;
            LinearLayout.LayoutParams pbl2 = pbl;
            t.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 8, HUD_BORDER, 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            lp.leftMargin = i3 == 0 ? 0 : dp(3);
            steps2.addView(t, lp);
            this.hudSteps[i3] = t;
            i2 = i3 + 1;
            steps = steps2;
            slp0 = slp1;
            pbl = pbl2;
        }
        LinearLayout.LayoutParams slp2 = slp0;
        LinearLayout steps3 = steps;
        linearLayout.addView(steps3, slp2);
        this.hudSpeedRow = new LinearLayout(this);
        this.hudSpeedRow.setOrientation(LinearLayout.HORIZONTAL);
        this.hudSpeedRow.setVisibility(View.GONE);
        LinearLayout.LayoutParams srl = new LinearLayout.LayoutParams(-1, -2);
        srl.topMargin = dp(5);
        int i4 = 0;
        for (int i5 = 5; i4 < i5; i5 = 5) {
            final int lv = i4 + 1;
            TextView c3 = hudButton(Prefs.speedName(lv), HUD_MUTED, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.73
                @Override // java.lang.Runnable
                public void run() {
                    TurboBotService.this.setSpeedLevel(lv);
                }
            });
            c3.setTextSize(10.0f);
            c3.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, dp(32), 1.0f);
            cl.leftMargin = i4 == 0 ? 0 : dp(3);
            this.hudSpeedRow.addView(c3, cl);
            this.hudSpeedChips[i4] = c3;
            i4++;
        }
        linearLayout.addView(this.hudSpeedRow, srl);
        this.hudFilterRow = new LinearLayout(this);
        this.hudFilterRow.setOrientation(android.widget.LinearLayout.VERTICAL);
        this.hudFilterRow.setVisibility(View.GONE);
        if (this.pr) {
            i = 3;
            c = 0;
            c2 = 1;
            fNet = new String[]{"ig", "tt", "x"};
        } else {
            i = 3;
            c = 0;
            c2 = 1;
            fNet = new String[]{"ig", "tt", "fb"};
        }
        String[] strArr = new String[i];
        strArr[c] = "Instagram";
        strArr[c2] = "TikTok";
        strArr[2] = this.pr ? "X" : "Facebook";
        String[] fNetLabel = strArr;
        int[][] fKinds = {new int[]{1, 2}, new int[]{1, 2, Rules.KIND_TIKTOK_WATCH}, this.pr ? new int[]{1, 2, 3} : new int[]{1}};
        int chipIdx = 0;
        int ni = 0;
        while (ni < 3) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            String[] fNetLabel2 = fNetLabel;
            LinearLayout steps4 = steps3;
            TextView nl = hudText(fNetLabel[ni], 10.0f, HUD_MUTED, true);
            nl.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams srl2 = srl;
            line.addView(nl, new LinearLayout.LayoutParams(0, dp(24), 1.15f));
            int j = 0;
            while (j < fKinds[ni].length) {
                final String fnet = fNet[ni];
                final int fk = fKinds[ni][j];
                TextView nl2 = nl;
                int[][] fKinds2 = fKinds;
                TextView c4 = hudButton(fk == 1 ? "Abonnement" : fk == 2 ? "J'aime" : fk == Rules.KIND_TIKTOK_WATCH ? "Regarder" : "Commentaire", HUD_MUTED, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.74
                    @Override // java.lang.Runnable
                    public void run() {
                        TurboBotService.this.hudToggleKind(fnet, fk);
                    }
                });
                c4.setTextSize(9.0f);
                c4.setPadding(0, 0, 0, 0);
                LinearLayout.LayoutParams cl2 = new LinearLayout.LayoutParams(0, dp(30), 1.0f);
                cl2.leftMargin = dp(3);
                line.addView(c4, cl2);
                this.hudFilterNet[chipIdx] = fnet;
                this.hudFilterKind[chipIdx] = fk;
                this.hudFilterChips[chipIdx] = c4;
                chipIdx++;
                j++;
                fNet = fNet;
                nl = nl2;
                fKinds = fKinds2;
                stopTv = stopTv;
            }
            int[][] fKinds3 = fKinds;
            String[] fNet2 = fNet;
            TextView stopTv2 = stopTv;
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-1, -2);
            ll.topMargin = ni == 0 ? 0 : dp(3);
            this.hudFilterRow.addView(line, ll);
            ni++;
            fNet = fNet2;
            fNetLabel = fNetLabel2;
            steps3 = steps4;
            srl = srl2;
            fKinds = fKinds3;
            stopTv = stopTv2;
        }
        LinearLayout.LayoutParams frl = new LinearLayout.LayoutParams(-1, -2);
        frl.topMargin = dp(4);
        linearLayout.addView(this.hudFilterRow, frl);
        this.hudMsg = hudText("", 11.5f, HUD_TEXT, true);
        this.hudMsg.setMaxLines(2);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-1, -2);
        mlp.topMargin = dp(8);
        LinearLayout msgRow = new LinearLayout(this);
        msgRow.setOrientation(LinearLayout.HORIZONTAL);
        msgRow.setGravity(Gravity.CENTER_VERTICAL);
        msgRow.setBackground(clay(0xFF17263A, 0xFF111E30, 10, 0x5536D9F4, 1));
        msgRow.setPadding(dp(10), dp(5), dp(6), dp(5));
        msgRow.addView(this.hudMsg, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView shrinkTv = hudButton("RÉDUIRE", HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.75
            @Override // java.lang.Runnable
            public void run() {
                TurboBotService.this.hudSetBig(false);
            }
        });
        shrinkTv.setTextSize(9.0f);
        shrinkTv.setPadding(dp(9), 0, dp(9), 0);
        shrinkTv.setContentDescription("Réduire le panneau en petit carré");
        LinearLayout.LayoutParams shl = new LinearLayout.LayoutParams(-2, dp(28));
        shl.leftMargin = dp(6);
        msgRow.addView(shrinkTv, shl);
        linearLayout.addView(msgRow, mlp);
        this.hudMsg2 = hudText("", 9.5f, HUD_MUTED, false);
        linearLayout.addView(this.hudMsg2);
        return linearLayout;
    }

    private View buildHudCompact() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        linearLayout.setGravity(Gravity.CENTER);
        linearLayout.setBackground(clayPanel());
        linearLayout.setPadding(dp(9), dp(8), dp(9), dp(9));
        linearLayout.setMinimumHeight(dp(HUD_SQ));
        this.hudCState = -2;
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView mode = hudText(this.pr ? "PR.SOCIAL" : "TURBO", 9.0f, HUD_ACCENT, true);
        mode.setLetterSpacing(0.025f);
        hudAccentText(mode);
        this.hudCCount = hudText("", 9.5f, HUD_TEXT, true);
        this.hudCCount.setCompoundDrawables(hudIcon(R.drawable.ic_hud_check, HUD_GREEN, 10), null, null, null);
        this.hudCCount.setCompoundDrawablePadding(dp(2));
        head.addView(mode, new LinearLayout.LayoutParams(0, -2, 1.0f));
        head.addView(this.hudCCount, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(head, new LinearLayout.LayoutParams(-1, -2));
        this.hudCPhase = hudText("…", 10.5f, HUD_MUTED, true);
        this.hudCPhase.setGravity(Gravity.CENTER);
        this.hudCPhase.setPadding(dp(4), dp(7), dp(4), dp(7));
        this.hudCPhase.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 9, HUD_BORDER, 1));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = dp(8);
        linearLayout.addView(this.hudCPhase, plp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        this.hudCPauseIv = hudIconButton(R.drawable.ic_hud_pause, HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.76
            @Override // java.lang.Runnable
            public void run() {
                TurboBotService.this.togglePause();
            }
        });
        this.hudCPauseIv.setContentDescription("Pause / reprise");
        row.addView(this.hudCPauseIv, new LinearLayout.LayoutParams(dp(38), dp(32)));
        TextView show = hudButton("AFFICHER", HUD_ACCENT, HUD_BORDER, new Runnable() { // from class: mg.turbobot.TurboBotService.77
            @Override // java.lang.Runnable
            public void run() {
                TurboBotService.this.hudSetBig(true);
            }
        });
        show.setTextSize(9.0f);
        show.setPadding(dp(6), 0, dp(6), 0);
        show.setContentDescription("Afficher le grand panneau");
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, dp(32), 1.0f);
        sl.leftMargin = dp(4);
        row.addView(show, sl);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(7);
        linearLayout.addView(row, rlp);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hudSetBig(boolean big) {
        this.prefs.setHudBig(big);
        hudApplySize();
        hudRefresh(true);
    }

    private void hudApplySize() {
        if (this.stopBtn == null || this.stopLp == null || this.hudPanel == null || this.hudCompact == null) {
            return;
        }
        try {
            boolean big = this.prefs.hudBig();
            this.hudPanel.setVisibility(big ? View.VISIBLE : View.GONE);
            this.hudCompact.setVisibility(big ? View.GONE : View.VISIBLE);
            int[] sc = screen();
            int w = big ? Math.min(sc[0] - dp(12), dp(470)) : dp(HUD_SQ);
            this.stopLp.width = w;
            this.stopLp.x = Math.max(0, Math.min(this.stopLp.x, sc[0] - w));
            int estimatedHeight = big ? dp(300) : dp(122);
            this.stopLp.y = Math.max(0, Math.min(this.stopLp.y, sc[1] - estimatedHeight));
            ((WindowManager) getSystemService(Context.WINDOW_SERVICE)).updateViewLayout(this.stopBtn, this.stopLp);
        } catch (Throwable t) {
            log("Panneau : changement de taille impossible : " + t.getClass().getSimpleName());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hudRefresh(boolean force) {
        int i;
        if (this.hudPanel == null) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (force || now - this.lastHudAt >= 120) {
            this.lastHudAt = now;
            try {
                long sec = Math.max(0L, (SystemClock.elapsedRealtime() - sessionStartMs) / 1000);
                this.hudCount.setText(getString(R.string.hud_count, sessionDone,
                        String.format(Locale.US, "%02d:%02d", Long.valueOf(sec / 60), Long.valueOf(sec % 60))));
                int p = phase;
                int i2 = 0;
                while (true) {
                    int i3 = 0;
                    if (i2 >= 5) {
                        break;
                    }
                    TextView t = this.hudSteps[i2];
                    if (i2 == p) {
                        i3 = 2;
                    } else if (i2 < p) {
                        i3 = 1;
                    }
                    int st = i3;
                    if (this.hudStepState[i2] != st) {
                        this.hudStepState[i2] = st;
                        if (st == 2) {
                            t.setBackground(clay(HUD_SELECTED_CYAN, 0xFF245B75, 8, HUD_ACCENT, 1));
                            t.setTextColor(HUD_TEXT);
                        } else if (st == 1) {
                            t.setBackground(clay(HUD_DONE, 0xFF10352D, 8, HUD_GREEN, 1));
                            t.setTextColor(HUD_GREEN);
                        } else {
                            t.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 8, HUD_BORDER, 1));
                            t.setTextColor(HUD_MUTED);
                        }
                    }
                    i2++;
                }
                if (this.hudPauseIv != null) {
                    this.hudPauseIv.setImageResource(this.paused ? R.drawable.ic_hud_play : R.drawable.ic_hud_pause);
                    this.hudPauseIv.setColorFilter(this.paused ? HUD_GREEN : HUD_ACCENT, PorterDuff.Mode.SRC_IN);
                }
                if (this.hudSpeedTv != null) {
                    this.hudSpeedTv.setText(getString(R.string.hud_speed_factor,
                            String.valueOf(Prefs.speedFactor(this.prefs.speed()))));
                }
                int curSp = this.prefs.speed();
                int i4 = 0;
                for (i = 5; i4 < i; i = 5) {
                    TextView c = this.hudSpeedChips[i4];
                    if (c != null) {
                        boolean on = i4 + 1 == curSp;
                        c.setTextColor(on ? 0xFF07111F : HUD_MUTED);
                        ((GradientDrawable) c.getBackground()).setColors(on
                                ? new int[]{HUD_SELECTED_TOP, HUD_SELECTED_BOTTOM}
                                : new int[]{HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM});
                    }
                    i4++;
                }
                for (int i5 = 0; i5 < this.hudFilterChips.length; i5++) {
                    TextView c2 = this.hudFilterChips[i5];
                    if (c2 != null && this.hudFilterNet[i5] != null) {
                        boolean on2 = netAllows(this.hudFilterNet[i5]) && this.prefs.kindOn(this.hudFilterNet[i5], this.hudFilterKind[i5]);
                        c2.setTextColor(on2 ? 0xFF07111F : HUD_MUTED);
                        ((GradientDrawable) c2.getBackground()).setColors(on2
                                ? new int[]{HUD_SELECTED_CYAN, 0xFF245B75}
                                : new int[]{HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM});
                    }
                }
                String[] ev = recentEvents();
                this.hudMsg.setText(this.paused ? "En pause" : ev.length > 0 ? ev[0] : status);
                this.hudMsg2.setText(ev.length > 1 ? ev[1] : "");
                hudRefreshCompact();
            } catch (Throwable th) {
            }
        }
    }

    private void hudRefreshCompact() {
        int cs;
        if (this.hudCompact == null || this.hudCPhase == null) {
            return;
        }
        if (this.hudCCount != null) {
            this.hudCCount.setText(String.valueOf(sessionDone));
        }
        if (this.hudCPauseIv != null) {
            this.hudCPauseIv.setImageResource(this.paused ? R.drawable.ic_hud_play : R.drawable.ic_hud_pause);
            this.hudCPauseIv.setColorFilter(this.paused ? HUD_GREEN : HUD_ACCENT, PorterDuff.Mode.SRC_IN);
        }
        int p = phase;
        if (this.paused) {
            cs = 9;
        } else {
            cs = (p < 0 || p >= PHASES.length) ? -1 : p;
        }
        if (cs == this.hudCState) {
            return;
        }
        this.hudCState = cs;
        if (cs == 9) {
            this.hudCPhase.setText(R.string.hud_pause);
            this.hudCPhase.setTextColor(0xFF07111F);
            this.hudCPhase.setBackground(clay(HUD_SELECTED_TOP, HUD_SELECTED_BOTTOM, 9, HUD_GREEN, 1));
        } else if (cs >= 0) {
            this.hudCPhase.setText(PHASES[cs]);
            this.hudCPhase.setTextColor(HUD_TEXT);
            this.hudCPhase.setBackground(clay(HUD_SELECTED_CYAN, 0xFF245B75, 9, HUD_ACCENT, 1));
        } else {
            this.hudCPhase.setText("…");
            this.hudCPhase.setTextColor(HUD_MUTED);
            this.hudCPhase.setBackground(clay(HUD_BUTTON_TOP, HUD_BUTTON_BOTTOM, 9, HUD_BORDER, 1));
        }
    }

    private Rect dockRect() {
        if (this.stopBtn == null) {
            return null;
        }
        int[] loc = new int[2];
        try {
            this.stopBtn.getLocationOnScreen(loc);
            int w = this.stopBtn.getWidth() > 0 ? this.stopBtn.getWidth() : dp(300);
            int h = this.stopBtn.getHeight() > 0 ? this.stopBtn.getHeight() : dp(60);
            return new Rect(loc[0], loc[1], loc[0] + w, loc[1] + h);
        } catch (Throwable th) {
            return null;
        }
    }

    private boolean overlayCovers(float x, float y) {
        Rect r = dockRect();
        if (r == null) {
            return false;
        }
        int m = dp(8);
        return x >= ((float) (r.left - m)) && x <= ((float) (r.right + m)) && y >= ((float) (r.top - m)) && y <= ((float) (r.bottom + m));
    }

    private void parkStop(float x, float y) {
        Rect r = dockRect();
        if (r == null || this.stopLp == null) {
            return;
        }
        int[] sc = screen();
        int w = r.width();
        int h = r.height();
        int offY = r.top - this.stopLp.y;
        int offX = r.left - this.stopLp.x;
        int[][] spots = {new int[]{(sc[0] - w) / 2, statusBarH() + dp(4)}, new int[]{(sc[0] - w) / 2, (sc[1] - h) - dp(110)}, new int[]{(sc[0] - w) / 2, Math.round(sc[1] * 0.4f)}, new int[]{(sc[0] - w) / 2, Math.round(sc[1] * 0.62f)}};
        int m = dp(8);
        for (int[] sp : spots) {
            boolean hit = x >= ((float) (sp[0] - m)) && x <= ((float) ((sp[0] + w) + m)) && y >= ((float) (sp[1] - m)) && y <= ((float) ((sp[1] + h) + m));
            if (!hit) {
                this.stopLp.x = Math.max(0, sp[0] - offX);
                this.stopLp.y = Math.max(0, sp[1] - offY);
                try {
                    ((WindowManager) getSystemService(Context.WINDOW_SERVICE)).updateViewLayout(this.stopBtn, this.stopLp);
                    log("Bloc flottant déplacé (il couvrait le point à toucher)");
                    return;
                } catch (Throwable th) {
                    return;
                }
            }
        }
    }

    private void hideOverlay() {
        View o = this.stopBtn;
        this.stopBtn = null;
        this.hudPanel = null;
        this.hudCompact = null;
        this.hudCPhase = null;
        this.hudCPauseIv = null;
        this.hudCCount = null;
        this.stopLp = null;
        WindowManager wm = (WindowManager) getSystemService(android.content.Context.WINDOW_SERVICE);
        if (o != null) {
            try {
                wm.removeViewImmediate(o);
            } catch (Throwable th) {
            }
        }
        hideCursor();
    }

    private static final class CursorView extends View {
        private final Path arrow;
        private final float d;
        private final Paint edge;
        private final Paint fill;
        float ripple;
        private final Paint wave;

        CursorView(Context c) {
            super(c);
            this.fill = new Paint(1);
            this.edge = new Paint(1);
            this.wave = new Paint(1);
            this.arrow = new Path();
            this.ripple = 0.0f;
            this.d = c.getResources().getDisplayMetrics().density;
            this.fill.setStyle(Paint.Style.FILL);
            this.fill.setColor(-1);
            this.edge.setStyle(Paint.Style.STROKE);
            this.edge.setStrokeWidth(this.d * 1.4f);
            this.edge.setStrokeJoin(Paint.Join.ROUND);
            this.edge.setColor(-16447731);
            this.wave.setStyle(Paint.Style.STROKE);
            this.wave.setStrokeWidth(this.d * 3.0f);
            float k = this.d * 1.35f;
            this.arrow.moveTo(0.0f, 0.0f);
            this.arrow.lineTo(0.0f, 17.0f * k);
            this.arrow.lineTo(4.3f * k, 13.2f * k);
            this.arrow.lineTo(7.4f * k, 20.2f * k);
            this.arrow.lineTo(10.0f * k, 19.0f * k);
            this.arrow.lineTo(6.9f * k, k * 12.3f);
            this.arrow.lineTo(12.2f * k, 12.3f * k);
            this.arrow.close();
        }

        @Override // android.view.View
        protected void onDraw(Canvas cv) {
            float cx = this.d * 32.0f;
            float cy = this.d * 32.0f;
            if (this.ripple > 0.0f) {
                this.wave.setColor((((int) ((1.0f - this.ripple) * 200.0f)) << 24) | 16722902);
                cv.drawCircle(cx, cy, ((this.ripple * 24.0f) + 6.0f) * this.d, this.wave);
                this.fill.setColor((((int) ((1.0f - this.ripple) * 90.0f)) << 24) | 2286847);
                cv.drawCircle(cx, cy, ((this.ripple * 14.0f) + 4.0f) * this.d, this.fill);
                this.fill.setColor(-1);
            }
            cv.save();
            cv.translate(cx, cy);
            cv.drawPath(this.arrow, this.fill);
            cv.drawPath(this.arrow, this.edge);
            cv.restore();
        }
    }

    /* JADX INFO: renamed from: mg.turbobot.TurboBotService$78, reason: invalid class name */
    class AnonymousClass78 implements Runnable {
        final /* synthetic */ boolean val$click;
        final /* synthetic */ long val$dur;
        final /* synthetic */ long val$glide;
        final /* synthetic */ float val$x0;
        final /* synthetic */ float val$x1;
        final /* synthetic */ float val$y0;
        final /* synthetic */ float val$y1;

        AnonymousClass78(float f, float f2, float f3, float f4, long j, long j2, boolean z) {
            this.val$x0 = f;
            this.val$y0 = f2;
            this.val$x1 = f3;
            this.val$y1 = f4;
            this.val$glide = j;
            this.val$dur = j2;
            this.val$click = z;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (TurboBotService.this.running) {
                try {
                    WindowManager wm = (WindowManager) TurboBotService.this.getSystemService(Context.WINDOW_SERVICE);
                    if (TurboBotService.this.cursorView == null) {
                        TurboBotService.this.cursorView = new CursorView(TurboBotService.this);
                        TurboBotService.this.cursorLp = new WindowManager.LayoutParams(TurboBotService.this.dp(64), TurboBotService.this.dp(64), 2032, 824, -3);
                        TurboBotService.this.cursorLp.gravity = Gravity.TOP | Gravity.START;
                        TurboBotService.this.cursorLp.x = Math.round(this.val$x0) - TurboBotService.this.dp(32);
                        TurboBotService.this.cursorLp.y = Math.round(this.val$y0) - TurboBotService.this.dp(32);
                        wm.addView(TurboBotService.this.cursorView, TurboBotService.this.cursorLp);
                        TurboBotService.this.curX = this.val$x0;
                        TurboBotService.this.curY = this.val$y0;
                    }
                    if (TurboBotService.this.cursorAnim != null) {
                        TurboBotService.this.cursorAnim.cancel();
                    }
                    TurboBotService.this.cursorSeq++;
                    int mySeq = TurboBotService.this.cursorSeq;
                    final float sx = TurboBotService.this.curX < 0.0f ? this.val$x0 : TurboBotService.this.curX;
                    final float sy = TurboBotService.this.curY < 0.0f ? this.val$y0 : TurboBotService.this.curY;
                    boolean swipe = Math.abs(this.val$x1 - this.val$x0) + Math.abs(this.val$y1 - this.val$y0) > ((float) TurboBotService.this.dp(24));
                    final float tx = swipe ? this.val$x1 : this.val$x0;
                    final float ty = swipe ? this.val$y1 : this.val$y0;
                    ValueAnimator va = ValueAnimator.ofFloat(0.0f, 1.0f);
                    va.setDuration(this.val$glide + (swipe ? Math.max(120L, this.val$dur) : 0L));
                    va.setInterpolator(new AccelerateDecelerateInterpolator());
                    final float split = swipe ? (float) this.val$glide / (this.val$glide + Math.max(120L, this.val$dur)) : 1.0f;
                    va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: mg.turbobot.TurboBotService.78.1
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public void onAnimationUpdate(ValueAnimator a) {
                            float px;
                            float py;
                            float f = ((Float) a.getAnimatedValue()).floatValue();
                            if (f <= split) {
                                float g = f / split;
                                px = sx + ((AnonymousClass78.this.val$x0 - sx) * g);
                                py = sy + ((AnonymousClass78.this.val$y0 - sy) * g);
                            } else {
                                float g2 = (f - split) / (1.0f - split);
                                px = AnonymousClass78.this.val$x0 + ((tx - AnonymousClass78.this.val$x0) * g2);
                                py = AnonymousClass78.this.val$y0 + ((ty - AnonymousClass78.this.val$y0) * g2);
                            }
                            if (TurboBotService.this.cursorView == null) {
                                return;
                            }
                            TurboBotService.this.cursorLp.x = Math.round(px) - TurboBotService.this.dp(32);
                            TurboBotService.this.cursorLp.y = Math.round(py) - TurboBotService.this.dp(32);
                            TurboBotService.this.curX = px;
                            TurboBotService.this.curY = py;
                            try {
                                ((WindowManager) TurboBotService.this.getSystemService(Context.WINDOW_SERVICE)).updateViewLayout(TurboBotService.this.cursorView, TurboBotService.this.cursorLp);
                            } catch (Throwable th) {
                            }
                            TurboBotService.this.cursorView.invalidate();
                        }
                    });
                    boolean[] cancelled = {false};
                    va.addListener(new AnonymousClass2(cancelled, mySeq));
                    TurboBotService.this.cursorAnim = va;
                    va.start();
                } catch (Throwable t) {
                    TurboBotService.log("Curseur indisponible : " + t.getMessage());
                }
            }
        }

        /* JADX INFO: renamed from: mg.turbobot.TurboBotService$78$2, reason: invalid class name */
        class AnonymousClass2 extends AnimatorListenerAdapter {
            final /* synthetic */ boolean[] val$cancelled;
            final /* synthetic */ int val$mySeq;

            AnonymousClass2(boolean[] zArr, int i) {
                this.val$cancelled = zArr;
                this.val$mySeq = i;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator an) {
                this.val$cancelled[0] = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator an) {
                if (!AnonymousClass78.this.val$click || this.val$cancelled[0] || TurboBotService.this.cursorView == null) {
                    return;
                }
                ValueAnimator rv = ValueAnimator.ofFloat(0.5f, 1.0f);
                rv.setDuration(260L);
                rv.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: mg.turbobot.TurboBotService.78.2.1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator a) {
                        if (TurboBotService.this.cursorView == null) {
                            return;
                        }
                        float v = ((Float) a.getAnimatedValue()).floatValue();
                        TurboBotService.this.cursorView.ripple = v >= 1.0f ? 0.0f : v;
                        TurboBotService.this.cursorView.invalidate();
                    }
                });
                rv.start();
                TurboBotService.this.handler.postDelayed(new Runnable() { // from class: mg.turbobot.TurboBotService.78.2.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (AnonymousClass2.this.val$mySeq != TurboBotService.this.cursorSeq || TurboBotService.this.cursorView == null || !TurboBotService.this.running) {
                            return;
                        }
                        final float fx = TurboBotService.this.curX;
                        final float fy = TurboBotService.this.curY;
                        final float ex = TurboBotService.this.screen()[0] - TurboBotService.this.dp(10);
                        ValueAnimator pv = ValueAnimator.ofFloat(0.0f, 1.0f);
                        pv.setDuration(380L);
                        pv.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: mg.turbobot.TurboBotService.78.2.2.1
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator a) {
                                if (TurboBotService.this.cursorView == null || AnonymousClass2.this.val$mySeq != TurboBotService.this.cursorSeq) {
                                    return;
                                }
                                float g = (Float) a.getAnimatedValue();
                                TurboBotService.this.curX = fx + ((ex - fx) * g);
                                TurboBotService.this.curY = fy;
                                TurboBotService.this.cursorLp.x = Math.round(TurboBotService.this.curX) - TurboBotService.this.dp(32);
                                TurboBotService.this.cursorLp.y = Math.round(TurboBotService.this.curY) - TurboBotService.this.dp(32);
                                try {
                                    ((WindowManager) TurboBotService.this.getSystemService(Context.WINDOW_SERVICE)).updateViewLayout(TurboBotService.this.cursorView, TurboBotService.this.cursorLp);
                                } catch (Throwable th) {
                                }
                            }
                        });
                        TurboBotService.this.cursorAnim = pv;
                        pv.start();
                    }
                }, 650L);
            }
        }
    }

    private void showCursor(float x0, float y0, float x1, float y1, long glide, long dur) {
        if (this.prefs.cursor()) {
            this.handler.post(new AnonymousClass78(x0, y0, x1, y1, glide, dur, true));
        }
    }

    private void hideCursor() {
        CursorView v = this.cursorView;
        this.cursorView = null;
        this.curX = -1.0f;
        this.curY = -1.0f;
        if (v == null) {
            return;
        }
        try {
            if (this.cursorAnim != null) {
                this.cursorAnim.cancel();
            }
        } catch (Throwable ignored) {
        }
        try {
            ((WindowManager) getSystemService(Context.WINDOW_SERVICE)).removeViewImmediate(v);
        } catch (Throwable th2) {
        }
    }

    private boolean rowIsInstagram(Screen s, Item x) {
        if (netName(x.t)) {
            return true;
        }
        if (x.t.contains("instagram") || x.t.contains("tiktok") || x.t.contains("facebook")) {
            return false;
        }
        int band = Math.max(150, x.r.height() * 3);
        for (Item y : s.items) {
            if (y != x && !y.t.isEmpty() && Math.abs(y.r.centerY() - x.r.centerY()) <= band && netName(y.t)) {
                return true;
            }
        }
        for (Item y2 : s.items) {
            if (y2 != x && !y2.t.isEmpty() && Math.abs(y2.r.centerY() - x.r.centerY()) <= band && Rules.isOtherNetwork(y2.t)) {
                return false;
            }
        }
        return true;
    }

    private boolean netName(String t) {
        return (this.prefs.netIg() && t.contains("instagram")) || (this.prefs.netTt() && t.contains("tiktok")) || (!this.prefs.isPr() && this.prefs.netFb() && t.contains("facebook"));
    }

    private void grabReward(Screen s) {
        Item rec = null;
        for (Item x : s.items) {
            if (x.t.equals("récompense") || x.t.equals("recompense")) {
                rec = x;
                break;
            }
        }
        if (rec == null) {
            return;
        }
        Item best = null;
        for (Item x2 : s.items) {
            if (!x2.t.isEmpty() && Rules.rewardOf(x2.t) >= 0.0d && x2.r.centerY() >= rec.r.centerY() && x2.r.centerY() <= rec.r.centerY() + 260 && Math.abs(x2.r.centerX() - rec.r.centerX()) <= 320 && (best == null || x2.r.centerY() < best.r.centerY())) {
                best = x2;
            }
        }
        if (best != null) {
            this.rewardPending = Rules.rewardOf(best.t);
        }
    }

    private void autoDump(String why) {
        long now = SystemClock.uptimeMillis();
        if (now - this.lastAutoDumpAt < 15000) {
            return;
        }
        this.lastAutoDumpAt = now;
        AccessibilityNodeInfo r = null;
        try {
            r = getRootInActiveWindow();
            StringBuilder sb = new StringBuilder(16384);
            sb.append("DUMP AUTOMATIQUE : ").append(why).append('\n');
            sb.append("site=").append(this.prefs.siteName()).append(" type=").append(this.curKind).append(" preuve=").append(this.needProof).append(" lienOuvert=").append(this.igVisited).append(" actionFaite=").append(this.followDone).append(" capture=").append(this.shotTaken).append('\n');
            sb.append("--- journal récent ---\n");
            String lt = logText();
            if (lt.length() > 6000) {
                lt = lt.substring(lt.length() - 6000);
            }
            sb.append(lt).append("--- écran ---\n");
            if (r == null) {
                sb.append("(aucune fenêtre lisible)\n");
            } else {
                sb.append(buildDump(r));
            }
            FileOutputStream out = new FileOutputStream(dumpFile(this));
            try {
                out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                out.close();
                log("Dump automatique enregistré : " + Rules.clip(why, 50));
            } catch (Throwable th) {
                try {
                    out.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable t) {
            try {
                log("Dump automatique impossible : " + t.getClass().getSimpleName());
            } finally {
                safeRecycle(r);
            }
        }
    }

    private void notifyAlert(String title, String text) {
        if (this.prefs == null || !this.prefs.notif()) {
            return;
        }
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel("turbobot_alerts", "Alertes TurboPR", NotificationManager.IMPORTANCE_HIGH));
            }
            Intent i = new Intent(this, (Class<?>) MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(this, 0, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "turbobot_alerts") : new Notification.Builder(this);
            b.setSmallIcon(android.R.drawable.stat_sys_warning).setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).setContentIntent(pi);
            nm.notify(1001, b.build());
        } catch (Throwable t) {
            log("Notification impossible : " + t.getClass().getSimpleName());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDump() {
        String text;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            text = "Aucune fenêtre active lisible au moment du dump.\n";
        } else {
            try {
                text = buildDump(root);
            } catch (Throwable t) {
                try {
                    text = "Erreur pendant le dump : " + t + "\n";
                } catch (Throwable th) {
                    safeRecycle(root);
                    throw th;
                }
            }
            safeRecycle(root);
        }
        try {
            FileOutputStream out = new FileOutputStream(dumpFile(this));
            try {
                out.write(text.getBytes(StandardCharsets.UTF_8));
                out.close();
            } catch (Throwable th2) {
                try {
                    out.close();
                } catch (Throwable th3) {
                    th2.addSuppressed(th3);
                }
                throw th2;
            }
        } catch (Throwable t2) {
            log("Écriture du dump impossible : " + t2.getMessage());
        }
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("turbobot-dump", text));
            }
        } catch (Throwable th4) {
        }
        log("Dump enregistré (" + text.length() + " caractères)");
        Toast.makeText(getApplicationContext(), "Dump copié (" + text.length() + " car.). Collez-le ou partagez-le.", Toast.LENGTH_LONG).show();
    }

    private String buildDump(AccessibilityNodeInfo root) {
        int[] sc = screen();
        StringBuilder sb = new StringBuilder(8192);
        sb.append("TurboPR dump\n");
        sb.append("date=").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())).append('\n');
        sb.append("package=").append(root.getPackageName()).append('\n');
        sb.append("navigateur=").append(this.prefs.browserPkg()).append('\n');
        sb.append("ecran=").append(sc[0]).append('x').append(sc[1]).append(" sdk=").append(Build.VERSION.SDK_INT).append(" appareil=").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        sb.append("legende: C=cliquable L=clic long S=defilable V=visible\n---\n");
        int[] counter = {0};
        dumpNode(root, 0, sb, counter);
        sb.append("---\nnoeuds=").append(counter[0]).append('\n');
        return sb.toString();
    }

    private void dumpNode(AccessibilityNodeInfo n, int depth, StringBuilder sb, int[] counter) {
        if (n == null || depth > MAX_DEPTH || counter[0] >= MAX_NODES || sb.length() > 140000) {
            return;
        }
        counter[0] = counter[0] + 1;
        Rect b = new Rect();
        n.getBoundsInScreen(b);
        for (int i = 0; i < depth && i < 30; i++) {
            sb.append(' ');
        }
        sb.append(Rules.simpleName(n.getClassName() == null ? null : n.getClassName().toString()));
        String id = n.getViewIdResourceName();
        if (id != null) {
            sb.append(" id=").append(id);
        }
        CharSequence t = n.getText();
        if (t != null && t.length() > 0) {
            sb.append(" text=\"").append(Rules.clip(t, 60)).append('\"');
        }
        CharSequence d = n.getContentDescription();
        if (d != null && d.length() > 0) {
            sb.append(" desc=\"").append(Rules.clip(d, 60)).append('\"');
        }
        sb.append(" [").append(b.left).append(',').append(b.top).append(',').append(b.right).append(',').append(b.bottom).append("] ");
        if (n.isClickable()) {
            sb.append('C');
        }
        if (n.isLongClickable()) {
            sb.append('L');
        }
        if (n.isScrollable()) {
            sb.append('S');
        }
        if (n.isVisibleToUser()) {
            sb.append('V');
        }
        sb.append('\n');
        int cc = n.getChildCount();
        for (int i2 = 0; i2 < cc; i2++) {
            AccessibilityNodeInfo c = n.getChild(i2);
            if (c != null) {
                try {
                    dumpNode(c, depth + 1, sb, counter);
                    safeRecycle(c);
                } catch (Throwable th) {
                    safeRecycle(c);
                    throw th;
                }
            }
        }
    }
}
