package mg.turbobot.license;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import mg.turbobot.util.NetTime;

public final class LicenseManager {
    // Temporary bypass; switch back on when token issuance is ready.
    public static final boolean ENFORCEMENT_ENABLED = false;
    public static final int ACTIVE = 1;
    public static final int A_ALREADY_USED = 4;
    public static final int A_BAD_FORMAT = 1;
    public static final int A_BAD_SIGNATURE = 2;
    public static final int A_CLOCK = 5;
    public static final int A_DATE_PASSED = 7;
    public static final int A_NOT_BOUND = 9;
    public static final int A_NO_KEY = 6;
    public static final int A_NO_NET = 10;
    public static final int A_OK = 0;
    public static final int A_OLD_TOKEN = 8;
    public static final int A_PUBLIC_LONG = 11;
    public static final int A_WRONG_DEVICE = 3;
    public static final int CLOCK = 3;
    public static final long DAY_MS = 86400000;
    public static final int EXPIRED = 2;
    private static final String FILE = "turbobot_license";
    public static final Object LOCK = new Object();
    public static final int NONE = 0;
    public static final int NO_KEY = 4;
    private static final String SALT = "turbobot-license-seal-v1";
    public static final int TAMPERED = 5;
    private static PublicKey cachedKey;
    private static boolean keyLoaded;
    public static long nextSyncAt;
    public static boolean syncing;
    private final Context ctx;
    private final SharedPreferences sp;

    public LicenseManager(Context c) {
        this.ctx = c.getApplicationContext();
        this.sp = this.ctx.getSharedPreferences(FILE, 0);
    }

    private PublicKey publicKey() {
        synchronized (LOCK) {
            if (keyLoaded) {
                return cachedKey;
            }
            keyLoaded = true;
            try {
                InputStream in = this.ctx.getAssets().open("license_pubkey.txt");
                try {
                    ByteArrayOutputStream bo = new ByteArrayOutputStream();
                    byte[] buf = new byte[1024];
                    while (true) {
                        int n = in.read(buf);
                        if (n <= 0) {
                            break;
                        }
                        bo.write(buf, 0, n);
                    }
                    String b64 = new String(bo.toByteArray(), StandardCharsets.UTF_8).replaceAll("\\s+", "");
                    if (!b64.isEmpty() && !b64.startsWith("NON_CONFIGUREE")) {
                        byte[] der = Base64.decode(b64, 0);
                        cachedKey = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(der));
                        if (in != null) {
                            in.close();
                        }
                        return cachedKey;
                    }
                    if (in != null) {
                        in.close();
                    }
                    return null;
                } catch (Throwable th) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                cachedKey = null;
            }
            return null;
        }
    }

    private byte[] deviceTag() {
        String seed = null;
        try {
            seed = Settings.Secure.getString(this.ctx.getContentResolver(), "android_id");
        } catch (Throwable th) {
        }
        if ((seed == null || seed.isEmpty()) && (seed = this.sp.getString("fallback_id", null)) == null) {
            seed = UUID.randomUUID().toString();
            this.sp.edit().putString("fallback_id", seed).apply();
        }
        return LicenseCodec.deviceTag(seed);
    }

    public String deviceCode() {
        return "TB-" + LicenseCodec.deviceCode(deviceTag());
    }

    public static final class State {
        public boolean tampered;
        public final LicenseLogic.State v;

        public State() {
            this.v = new LicenseLogic.State();
        }
    }

    private String seal(State s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String data = s.v.exp + "|" + s.v.act + "|" + s.v.last + "|" + s.v.used + "|" + deviceCode() + (s.v.net != 0 ? "|net" + s.v.net : "") + "|" + SALT;
            byte[] h = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return LicenseCodec.hex(Arrays.copyOf(h, 16));
        } catch (Throwable th) {
            return "";
        }
    }

    public State load() {
        if (!this.sp.contains("exp") && !this.sp.contains("used")) {
            return null;
        }
        State s = new State();
        s.v.exp = this.sp.getLong("exp", 0L);
        s.v.act = this.sp.getLong("act", 0L);
        s.v.last = this.sp.getLong("last", 0L);
        s.v.used = this.sp.getString("used", "");
        s.v.net = this.sp.getLong("net", 0L);
        String mac = this.sp.getString("mac", "");
        s.tampered = !mac.equals(seal(s));
        return s;
    }

    public void save(State s) {
        this.sp.edit().putLong("exp", s.v.exp).putLong("act", s.v.act).putLong("last", s.v.last).putString("used", s.v.used).putLong("net", s.v.net).putString("mac", seal(s)).apply();
    }

    public int status() {
        synchronized (LOCK) {
            if (publicKey() == null) {
                return 4;
            }
            State s = load();
            if (s == null) {
                return 0;
            }
            if (s.tampered) {
                return 5;
            }
            long before = s.v.last;
            int st = LicenseLogic.status(s.v, System.currentTimeMillis());
            if (s.v.last > 60000 + before) {
                save(s);
            }
            syncAsync();
            return st;
        }
    }

    public boolean isActive() {
        return !ENFORCEMENT_ENABLED || status() == ACTIVE;
    }

    public long expiresAt() {
        long j;
        synchronized (LOCK) {
            State s = load();
            j = s == null ? 0L : s.v.exp;
        }
        return j;
    }

    public long remainingMs() {
        long left = expiresAt() - System.currentTimeMillis();
        return Math.max(0L, left);
    }

    public int activate(String rawToken) throws Throwable {
        PublicKey pubKey;
        synchronized (LOCK) {
            pubKey = publicKey();
            if (pubKey == null) {
                return A_NO_KEY;
            }
            LicenseCodec.Result res = LicenseCodec.verify(pubKey, rawToken);
            if (res.code == 1) {
                return A_BAD_FORMAT;
            }
            if (res.code != 0) {
                return A_BAD_SIGNATURE;
            }
            int pre = LicenseLogic.precheck(res.token, deviceTag());
            if (pre != 0) {
                return pre;
            }
            long netTime = NetTime.fetch();
            if (netTime <= 0) {
                return A_NO_NET;
            }
            State state = load();
            if (state == null || state.tampered) {
                state = new State();
            }
            long tzOffset = TimeZone.getDefault().getOffset(netTime);
            int code = LicenseLogic.activate(state.v, res.token, deviceTag(), netTime, tzOffset);
            if (code == 0) {
                save(state);
            }
            return code;
        }
    }

    private void syncAsync() {
        synchronized (LOCK) {
            long t = SystemClock.elapsedRealtime();
            if (!syncing && t >= nextSyncAt) {
                State s = load();
                if (s != null && !s.tampered && s.v.exp != 0) {
                    syncing = true;
                    nextSyncAt = 600000 + t;
                    Thread th = new Thread(new Runnable() {
                        @Override
                        public void run() {
                            long net = -1;
                            try {
                                net = NetTime.fetch();
                            } catch (Throwable th2) {
                            }
                            synchronized (LicenseManager.LOCK) {
                                LicenseManager.syncing = false;
                                if (net > 0) {
                                    LicenseManager.nextSyncAt = SystemClock.elapsedRealtime() + 1800000;
                                    try {
                                        State s2 = LicenseManager.this.load();
                                        if (s2 != null && !s2.tampered && LicenseLogic.sync(s2.v, net)) {
                                            LicenseManager.this.save(s2);
                                        }
                                    } catch (Throwable th3) {
                                    }
                                }
                            }
                        }
                    }, "turbobot-nettime");
                    th.setDaemon(true);
                    th.start();
                }
            }
        }
    }

    public static String describeActivation(int code) {
        switch (code) {
            case 0:
                return "Jeton accepté : licence activée.";
            case 1:
                return "Jeton illisible. Copiez-le en entier, sans rien ajouter.";
            case 2:
                return "Jeton invalide (il n'a pas été créé par l'administrateur).";
            case 3:
                return "Ce jeton est réservé à un autre appareil.";
            case 4:
                return "Ce jeton a déjà été utilisé. Demandez-en un nouveau.";
            case 5:
                return "L'heure du téléphone a été reculée. Remettez l'heure exacte puis réessayez.";
            case A_NO_KEY /* 6 */:
            default:
                return "Licence non configurée dans cette version de l'application.";
            case A_DATE_PASSED /* 7 */:
                return "Ce jeton n'est plus valable : sa date limite est dépassée. Demandez-en un nouveau.";
            case A_OLD_TOKEN /* 8 */:
                return "Ce jeton est d'un ancien format : cette version de TurboBot ne l'accepte plus. Demandez un nouveau jeton à l'administrateur (avec votre code appareil).";
            case A_NOT_BOUND /* 9 */:
                return "Ce jeton n'est lié à aucun appareil : il n'est plus accepté. Envoyez votre code appareil (affiché dans « Licence ») à l'administrateur pour recevoir un jeton personnel.";
            case A_NO_NET /* 10 */:
                return "Connexion Internet nécessaire pour activer le jeton (vérification de la date). Connectez-vous puis réessayez.";
            case A_PUBLIC_LONG /* 11 */:
                return "Ce jeton public est valable trop longtemps : il n'est pas accepté. Demandez un jeton personnel à l'administrateur.";
        }
    }

    public static String formatRemaining(long ms) {
        long min = ms / 60000;
        long d = min / 1440;
        long h = (min % 1440) / 60;
        long m = min % 60;
        if (d > 0) {
            return d + " j " + h + " h";
        }
        return h > 0 ? h + " h " + m + " min" : Math.max(1L, m) + " min";
    }

    public static String formatDate(long ms) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(new Date(ms));
    }
}
