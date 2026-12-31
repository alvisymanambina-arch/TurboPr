package mg.turbobot.license;

import java.util.Arrays;

public final class LicenseLogic {
    public static final int ACTIVE = 1;
    public static final int A_ALREADY_USED = 4;
    public static final int A_CLOCK = 5;
    public static final int A_DATE_PASSED = 7;
    public static final int A_NOT_BOUND = 9;
    public static final int A_NO_NET = 10;
    public static final int A_OK = 0;
    public static final int A_OLD_TOKEN = 8;
    public static final int A_PUBLIC_LONG = 11;
    public static final int A_WRONG_DEVICE = 3;
    public static final int CLOCK = 3;
    public static final long CLOCK_TOLERANCE_MS = 300000;
    public static final long DAY_MS = 86400000;
    public static final int EXPIRED = 2;
    public static final int NONE = 0;
    public static final long PUBLIC_MAX_MS = 2678400000L;
    public static final long CLOCK_FLOOR_MS = 1796601600000L;
    public static long clockFloorMs = CLOCK_FLOOR_MS;

    private LicenseLogic() {
    }

    public static final class State {
        public long act;
        public long exp;
        public long last;
        public long net;
        public String used = "";

        public State() {
        }

        public boolean hasUsed(String id) {
            if (this.used.isEmpty()) {
                return false;
            }
            String[] strArrSplit = this.used.split(",");
            int length = strArrSplit.length;
            for (int i = 0; i < length; i += LicenseLogic.ACTIVE) {
                String p = strArrSplit[i];
                if (p.equals(id)) {
                    return true;
                }
            }
            return false;
        }
    }

    public static int status(State s, long now) {
        if (s.exp == 0) {
            return 0;
        }
        if (s.net >= s.exp) {
            return EXPIRED;
        }
        if (now < clockFloorMs || CLOCK_TOLERANCE_MS + now < s.last) {
            return 3;
        }
        if (now > s.last) {
            s.last = now;
        }
        return now < s.exp ? ACTIVE : EXPIRED;
    }

    public static long endOfDayMs(long untilEpochDay, long tzOffsetMs) {
        return ((1 + untilEpochDay) * DAY_MS) - tzOffsetMs;
    }

    public static long endMs(long untilEpochDay, int units, long tzOffsetMs) {
        return ((DAY_MS * untilEpochDay) + (((long) units) * 600000)) - tzOffsetMs;
    }

    public static int activate(State s, LicenseCodec.Token t, byte[] myDeviceTag, long now, long tzOffsetMs) {
        if (t.legacy || !t.absolute) {
            return A_OLD_TOKEN;
        }
        boolean pub = !t.isDeviceBound();
        if (!pub && !Arrays.equals(t.device, myDeviceTag)) {
            return 3;
        }
        if (now < clockFloorMs) {
            return A_CLOCK;
        }
        if (s.exp != 0 && CLOCK_TOLERANCE_MS + now < s.last) {
            return A_CLOCK;
        }
        long end = endMs(t.untilEpochDay, t.untilUnits, tzOffsetMs);
        if (now >= end) {
            return A_DATE_PASSED;
        }
        if (pub && end - now > PUBLIC_MAX_MS) {
            return A_PUBLIC_LONG;
        }
        s.exp = Math.max(s.exp, end);
        s.act = now;
        s.last = Math.max(s.last, now);
        s.net = Math.max(s.net, now);
        return 0;
    }

    public static int precheck(LicenseCodec.Token t, byte[] myDeviceTag) {
        if (t.legacy || !t.absolute) {
            return A_OLD_TOKEN;
        }
        return (!t.isDeviceBound() || Arrays.equals(t.device, myDeviceTag)) ? 0 : 3;
    }

    public static boolean sync(State s, long netNow) {
        if (netNow < clockFloorMs) {
            return false;
        }
        boolean changed = netNow > s.net;
        if (changed) {
            s.net = netNow;
        }
        if (netNow <= s.last) {
            return changed;
        }
        s.last = netNow;
        return true;
    }

    public static int activate(State s, LicenseCodec.Token t, byte[] myDeviceTag, long now) {
        return activate(s, t, myDeviceTag, now, 0L);
    }
}
