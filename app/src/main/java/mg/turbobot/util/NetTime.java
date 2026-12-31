package mg.turbobot.util;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

public final class NetTime {
    private static final String[] HOSTS = {"https://www.google.com/", "https://www.cloudflare.com/", "https://github.com/"};

    private NetTime() {
    }

    public static long fetch() {
        for (String h : HOSTS) {
            long t = fetchOne(h);
            if (t > 0) {
                return t;
            }
        }
        return -1L;
    }

    private static long fetchOne(String url) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod("HEAD");
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setRequestProperty("Connection", "close");
            c.getResponseCode();
            long httpDate = parseHttpDate(c.getHeaderField("Date"));
            if (c != null) {
                try {
                    c.disconnect();
                } catch (Throwable th) {
                }
            }
            return httpDate;
        } catch (Throwable th2) {
            if (c == null) {
                return -1L;
            }
            try {
                c.disconnect();
                return -1L;
            } catch (Throwable th3) {
                return -1L;
            }
        }
    }

    public static long parseHttpDate(String s) {
        if (s == null) {
            return -1L;
        }
        try {
            SimpleDateFormat f = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("GMT"));
            f.setLenient(false);
            return f.parse(s.trim()).getTime();
        } catch (Throwable th) {
            return -1L;
        }
    }
}
