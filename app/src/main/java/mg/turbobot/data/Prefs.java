package mg.turbobot.data;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public final class Prefs {
    public static final String DEF_COMMENTS = "";
    public static final int DEF_MAX_GAP_S = 6;
    public static final int DEF_MAX_PER_DAY = 0;
    public static final int DEF_MIN_GAP_S = 3;
    public static final int DEF_PAUSE_EVERY = 40;
    public static final int DEF_PAUSE_MAX_S = 120;
    public static final int DEF_PAUSE_MIN_S = 60;
    public static final int DEF_SPEED = 3;
    private static final String FILE = "turbobot";
    public static final String SAMPLE_COMMENTS = "Great post, really enjoyed this!\nLove the vibe of this one.\nNice shot, the colors are beautiful.\nThis is really well done, keep it up!\nAmazing content, thanks for sharing.\nSuch a cool idea, I like it a lot.\nVery inspiring, great work!\nThis made my day, well done.\nSolid post, looking forward to more.\nBeautiful composition, great job.\nThanks for sharing this, really nice.\nWow, this looks fantastic!\nReally like the style here.\nClean and simple, well done.\nThis is exactly what I needed to see today.\nGreat energy in this one.\nSuper quality, keep going!\nSuch a nice moment captured.\nImpressive work, congrats!\nNice content, I will follow for more.\nThe details here are great.\nReally creative, I like your approach.\nGood vibes all around.\nWell put together, thank you!\nThis is a great one, thanks.\nLooks awesome, nice job.\nHonestly one of the best I have seen today.\nLovely post, have a great day!\nVery cool, great job on this.\nFresh and original, I like it.\nGreat picture, love the light.\nThanks for the inspiration!\nThis is really good, well done.\nNice work, you should be proud.\nGreat message, thanks for posting.";
    public static final String SITE_PR = "pr";
    public static final String SITE_TURBO = "turbo";
    public static final String SITE_AVISO = "aviso";
    public static final int ST_CANCEL = 4;
    public static final int ST_COMMENT = 3;
    public static final int ST_DONE = 0;
    public static final int ST_EARN = 6;
    public static final int ST_FOLLOW = 1;
    public static final int ST_LIKE = 2;
    public static final int ST_SKIP = 5;
    private final Context ctx;
    private Set<String> homePkgs = new HashSet();
    private long homePkgsAt;
    private final SharedPreferences sp;

    public Prefs(Context c) {
        this.ctx = c.getApplicationContext();
        this.sp = this.ctx.getSharedPreferences(FILE, 0);
        if (this.sp.getInt("mig_v180", 0) < ST_FOLLOW) {
            this.sp.edit().remove("max_day").putInt("mig_v180", ST_FOLLOW).apply();
        }
        if (this.sp.getInt("mig_v1126", 0) < ST_FOLLOW) {
            SharedPreferences.Editor ed = this.sp.edit();
            for (String k : this.sp.getAll().keySet()) {
                if (k.startsWith("net_") || k.startsWith("kind_") || k.equals("x_comment")) {
                    ed.remove(k);
                }
            }
            ed.putInt("mig_v1126", ST_FOLLOW).apply();
        }
    }

    public boolean isBadHost(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return false;
        }
        if (pkg.equals(this.ctx.getPackageName()) || pkg.startsWith("com.android.systemui") || pkg.equals("android") || pkg.contains("launcher")) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (now - this.homePkgsAt > 60000) {
            this.homePkgsAt = now;
            Set<String> set = new HashSet<>();
            try {
                PackageManager pm = this.ctx.getPackageManager();
                Intent h = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME");
                for (ResolveInfo ri : pm.queryIntentActivities(h, 0)) {
                    if (ri.activityInfo != null && ri.activityInfo.packageName != null) {
                        set.add(ri.activityInfo.packageName);
                    }
                }
                ResolveInfo def = pm.resolveActivity(h, 65536);
                if (def != null && def.activityInfo != null && def.activityInfo.packageName != null) {
                    set.add(def.activityInfo.packageName);
                }
            } catch (Throwable th) {
            }
            this.homePkgs = set;
        }
        return this.homePkgs.contains(pkg);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public int maxPerDay() {
        return clamp(this.sp.getInt("max_day", 0), 0, 100000);
    }

    public int minGapS() {
        return clamp(this.sp.getInt("min_gap", 3), ST_FOLLOW, 3600);
    }

    public int maxGapS() {
        return Math.max(minGapS(), clamp(this.sp.getInt("max_gap", 6), ST_FOLLOW, 7200));
    }

    public int pauseEvery() {
        return clamp(this.sp.getInt("pause_every", DEF_PAUSE_EVERY), 0, 10000);
    }

    public int pauseMinS() {
        return clamp(this.sp.getInt("pause_min", DEF_PAUSE_MIN_S), ST_FOLLOW, 3600);
    }

    public int pauseMaxS() {
        return Math.max(pauseMinS(), clamp(this.sp.getInt("pause_max", DEF_PAUSE_MAX_S), ST_FOLLOW, 7200));
    }

    public String comments() {
        return this.sp.getString("comments", DEF_COMMENTS);
    }

    public void setComments(String v) {
        this.sp.edit().putString("comments", v == null ? DEF_COMMENTS : v).apply();
    }

    public List<String> commentList() {
        List<String> out = new ArrayList<>();
        String[] strArrSplit = comments().split("\\r?\\n");
        int length = strArrSplit.length;
        for (int i = 0; i < length; i += ST_FOLLOW) {
            String l = strArrSplit[i];
            String t = l.trim();
            if (t.length() > 0) {
                out.add(t);
            }
        }
        return out;
    }

    public boolean commentsOn() {
        return !commentList().isEmpty();
    }

    public String pickComment() {
        List<String> l = commentList();
        return l.isEmpty() ? DEF_COMMENTS : l.get(new Random().nextInt(l.size()));
    }

    public String site() {
        String s = this.sp.getString("site", SITE_TURBO);
        if (SITE_PR.equals(s)) return SITE_PR;
        if (SITE_AVISO.equals(s)) return SITE_AVISO;
        return SITE_TURBO;
    }

    public boolean isPr() {
        return SITE_PR.equals(site());
    }

    public boolean isAviso() {
        return SITE_AVISO.equals(site());
    }

    public void setSite(String s) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        String str = SITE_TURBO;
        if (SITE_PR.equals(s)) {
            str = SITE_PR;
        } else if (SITE_AVISO.equals(s)) {
            str = SITE_AVISO;
        }
        editorEdit.putString("site", str).apply();
    }

    public String siteName() {
        if (isPr()) return "PR.SOCIAL";
        if (isAviso()) return "AVISO";
        return "TurboAbonnes";
    }

    private String browserKey() {
        if (isPr()) return "browser_pr";
        if (isAviso()) return "browser_aviso";
        return "browser";
    }

    public boolean netIg() {
        return this.sp.getBoolean("net_ig", true);
    }

    public boolean netTt() {
        return this.sp.getBoolean("net_tt", true);
    }

    public void setNetIg(boolean v) {
        this.sp.edit().putBoolean("net_ig", v).apply();
    }

    public void setNetTt(boolean v) {
        this.sp.edit().putBoolean("net_tt", v).apply();
    }

    public String net() {
        boolean a = netIg();
        boolean b = netTt();
        if (a == b) {
            return a ? "all" : "none";
        }
        return b ? "tt" : "ig";
    }

    public boolean netX() {
        return this.sp.getBoolean("net_x", true);
    }

    public boolean netFb() {
        return this.sp.getBoolean("net_fb", true);
    }

    public boolean kindFollow() {
        return this.sp.getBoolean("kind_follow", true);
    }

    public boolean kindLike() {
        return this.sp.getBoolean("kind_like", true);
    }

    public void setKindFollow(boolean v) {
        this.sp.edit().putBoolean("kind_follow", v).apply();
    }

    public void setKindLike(boolean v) {
        this.sp.edit().putBoolean("kind_like", v).apply();
    }

    public boolean kindOn(String net, int k) {
        if ("x".equals(net) && k == 3) {
            return xComment();
        }
        SharedPreferences sharedPreferences = this.sp;
        String str = "kind_" + net + "_" + k;
        boolean zKindLike = true;
        if (k == ST_FOLLOW) {
            zKindLike = kindFollow();
        } else if (k == 2) {
            zKindLike = kindLike();
        }
        return sharedPreferences.getBoolean(str, zKindLike);
    }

    public void setKind(String net, int k, boolean v) {
        if ("x".equals(net) && k == 3) {
            setXComment(v);
        } else {
            this.sp.edit().putBoolean("kind_" + net + "_" + k, v).apply();
        }
    }

    public String xHandle() {
        return this.sp.getString("x_handle", DEF_COMMENTS);
    }

    public void setXHandle(String h) {
        this.sp.edit().putString("x_handle", h == null ? DEF_COMMENTS : h).apply();
    }

    public boolean xComment() {
        return this.sp.getBoolean("x_comment", true);
    }

    public void setXComment(boolean v) {
        this.sp.edit().putBoolean("x_comment", v).apply();
    }

    public void setNetX(boolean v) {
        this.sp.edit().putBoolean("net_x", v).apply();
    }

    public void setNetFb(boolean v) {
        this.sp.edit().putBoolean("net_fb", v).apply();
    }

    public boolean turboWeb() {
        return this.sp.getBoolean("turbo_web", true);
    }

    public void setTurboWeb(boolean v) {
        this.sp.edit().putBoolean("turbo_web", v).apply();
    }

    public String browserPkg() {
        String p = this.sp.getString(browserKey(), DEF_COMMENTS);
        if (!p.isEmpty() && isBadHost(p)) {
            this.sp.edit().putString(browserKey(), DEF_COMMENTS).putBoolean(browserKey() + "_manual", false).apply();
            return DEF_COMMENTS;
        }
        return p;
    }

    public boolean browserManual() {
        return this.sp.getBoolean(browserKey() + "_manual", false);
    }

    public void setBrowserManual(boolean v) {
        this.sp.edit().putBoolean(browserKey() + "_manual", v).apply();
    }

    public void setBrowserPkg(String p) {
        this.sp.edit().putString(browserKey(), (p == null || isBadHost(p)) ? DEF_COMMENTS : p).apply();
    }

    public int speed() {
        return clamp(this.sp.getInt("speed", DEF_SPEED), ST_FOLLOW, ST_SKIP);
    }

    public void setSpeed(int v) {
        this.sp.edit().putInt("speed", clamp(v, ST_FOLLOW, ST_SKIP)).apply();
    }

    public static float speedFactor(int level) {
        switch (clamp(level, ST_FOLLOW, ST_SKIP)) {
            case ST_FOLLOW /* 1 */:
                return 0.65f;
            case 2:
                return 1.0f;
            case 3:
                return 1.5f;
            case ST_CANCEL /* 4 */:
                return 2.2f;
            default:
                return 3.5f;
        }
    }

    public static String speedName(int level) {
        switch (clamp(level, ST_FOLLOW, ST_SKIP)) {
            case ST_FOLLOW /* 1 */:
                return "Prudent";
            case 2:
                return "Normal";
            case 3:
                return "Rapide";
            case ST_CANCEL /* 4 */:
                return "Turbo";
            default:
                return "Ultra Pro";
        }
    }

    public boolean hud() {
        return this.sp.getBoolean("hud", true);
    }

    public void setHud(boolean v) {
        this.sp.edit().putBoolean("hud", v).apply();
    }

    public boolean hudBig() {
        return this.sp.getBoolean("hud_big", false);
    }

    public void setHudBig(boolean v) {
        this.sp.edit().putBoolean("hud_big", v).apply();
    }

    public boolean uiLight() {
        return this.sp.getBoolean("ui_light", true);
    }

    public void setUiLight(boolean v) {
        this.sp.edit().putBoolean("ui_light", v).apply();
    }

    public boolean cursor() {
        return this.sp.getBoolean("cursor", true);
    }

    public void setCursor(boolean v) {
        this.sp.edit().putBoolean("cursor", v).apply();
    }

    public int dockX() {
        return this.sp.getInt("dock_x", -1);
    }

    public int dockY() {
        return this.sp.getInt("dock_y", -1);
    }

    public void setDock(int x, int y) {
        this.sp.edit().putInt("dock_x", x).putInt("dock_y", y).apply();
    }

    public void resetDock() {
        this.sp.edit().remove("dock_x").remove("dock_y").apply();
    }

    public void save(int maxDay, int minGap, int maxGap, int pauseEvery, int pauseMin, int pauseMax) {
        this.sp.edit().putInt("max_day", maxDay).putInt("min_gap", minGap).putInt("max_gap", maxGap).putInt("pause_every", pauseEvery).putInt("pause_min", pauseMin).putInt("pause_max", pauseMax).apply();
    }

    public void resetDefaults() {
        save(0, 3, 6, DEF_PAUSE_EVERY, DEF_PAUSE_MIN_S, DEF_PAUSE_MAX_S);
    }

    public boolean notif() {
        return this.sp.getBoolean("notif", true);
    }

    public boolean dnd() {
        return this.sp.getBoolean("dnd", true);
    }

    public void setDnd(boolean v) {
        this.sp.edit().putBoolean("dnd", v).apply();
    }

    public boolean dndSet() {
        return this.sp.getBoolean("dnd_set", false);
    }

    public void setDndSet(boolean v) {
        this.sp.edit().putBoolean("dnd_set", v).apply();
    }

    public void setNotif(boolean v) {
        this.sp.edit().putBoolean("notif", v).apply();
    }

    public boolean testMode() {
        return this.sp.getBoolean("test_mode", false);
    }

    public void setTestMode(boolean v) {
        this.sp.edit().putBoolean("test_mode", v).apply();
    }

    private String stKey(String site, String day) {
        return "st_" + site + "_" + day;
    }

    private long[] stGet(String key) {
        long[] a = new long[7];
        String[] p = this.sp.getString(key, DEF_COMMENTS).split(",");
        for (int i = 0; i < 7 && i < p.length; i += ST_FOLLOW) {
            try {
                a[i] = Long.parseLong(p[i].trim());
            } catch (Throwable th) {
            }
        }
        return a;
    }

    private void stAdd(int idx, long n) {
        String k = stKey(site(), today());
        long[] a = stGet(k);
        a[idx] = a[idx] + n;
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 7; i += ST_FOLLOW) {
            if (i > 0) {
                b.append(',');
            }
            b.append(a[i]);
        }
        this.sp.edit().putString(k, b.toString()).apply();
    }

    public void statAdd(int idx) {
        stAdd(idx, 1L);
    }

    public void statDone(int kind) {
        stAdd(0, 1L);
        int i = ST_FOLLOW;
        if (kind != ST_FOLLOW) {
            i = 2;
            if (kind != 2) {
                i = 3;
                if (kind != 3) {
                    return;
                }
            }
        }
        stAdd(i, 1L);
    }

    public void statEarn(double amount) {
        if (amount <= 0.0d || amount >= 1000.0d) {
            return;
        }
        stAdd(6, Math.round(1000000.0d * amount));
    }

    public String statsText() {
        String cur;
        StringBuilder out = new StringBuilder();
        String cur2 = isPr() ? "$" : "€";
        Calendar cal = Calendar.getInstance();
        long td = 0;
        long tc = 0;
        long ts = 0;
        long te = 0;
        SimpleDateFormat key = new SimpleDateFormat("yyyyMMdd", Locale.US);
        SimpleDateFormat show = new SimpleDateFormat("dd/MM", Locale.US);
        int i = 0;
        while (true) {
            String cur3 = cur2;
            if (i < 7) {
                long[] a = stGet(stKey(site(), key.format(cal.getTime())));
                long td2 = td + a[0];
                long tc2 = tc + a[ST_CANCEL];
                ts += a[ST_SKIP];
                te += a[6];
                StringBuilder sbAppend = out.append(i == 0 ? "Aujourd'hui" : show.format(cal.getTime())).append(" : ");
                long td3 = a[0];
                sbAppend.append(td3).append(" ✓");
                if (a[0] > 0) {
                    out.append(" (").append(a[ST_FOLLOW]).append(" abonn., ").append(a[2]).append(" likes, ").append(a[3]).append(" comm.)");
                }
                if (a[ST_CANCEL] > 0) {
                    out.append(" · ").append(a[ST_CANCEL]).append(" annulée(s)");
                }
                if (a[ST_SKIP] > 0) {
                    out.append(" · ").append(a[ST_SKIP]).append(" ignorée(s)");
                }
                if (a[6] > 0) {
                    cur = cur3;
                    out.append(" · +").append(String.format(Locale.US, "%.4f", Double.valueOf(a[6] / 1000000.0d))).append(' ').append(cur);
                } else {
                    cur = cur3;
                }
                out.append('\n');
                cal.add(6, -1);
                i += ST_FOLLOW;
                cur2 = cur;
                td = td2;
                tc = tc2;
            } else {
                out.append("7 jours : ").append(td).append(" validées, ").append(tc).append(" annulées, ").append(ts).append(" ignorées, gain ≈ ").append(String.format(Locale.US, "%.4f", Double.valueOf(te / 1000000.0d))).append(' ').append(cur3);
                return out.toString();
            }
        }
    }

    private static String today() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    public int doneToday() {
        if (today().equals(this.sp.getString("day", DEF_COMMENTS))) {
            return this.sp.getInt("day_count", 0);
        }
        return 0;
    }

    public long total() {
        return this.sp.getLong("total", 0L);
    }

    public void addDone() {
        this.sp.edit().putString("day", today()).putInt("day_count", doneToday() + ST_FOLLOW).putLong("total", total() + 1).apply();
    }
}
