package mg.turbobot.license;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Arrays;
import java.util.Locale;

public final class LicenseCodec {
    public static final String B32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final String DEVICE_CODE_PREFIX = "AMN-";
    public static final int BAD_FORMAT = 1;
    public static final int BAD_SIGNATURE = 2;
    public static final long DATE_BASE_EPOCH_DAY = 18262;
    public static final int HEADER_LEN = 15;
    public static final int LEGACY_VERSION = 1;
    public static final int LEGACY_VERSION_UNTIL = 2;
    public static final int MAX_DATE_OFFSET = 65535;
    public static final int MAX_DAYS = 3650;
    public static final int OK = 0;
    public static final int SIG_LEN = 64;
    public static final int TOKEN_LEN = 79;
    public static final int UNITS_PER_DAY = 144;
    public static final long UNIT_MS = 600000;
    public static final int VERSION = 3;
    public static final int VERSION_UNTIL = 4;
    public static final int VERSION_UNTIL_AT = 5;

    private LicenseCodec() {
    }

    public static final class Token {
        public final boolean absolute;
        public final int days;
        public final byte[] device;
        public final byte[] id;
        public final boolean legacy;
        public final long untilEpochDay;
        public final int untilUnits;

        public Token(byte[] id, int days, byte[] device) {
            this(id, days, device, false);
        }

        public Token(byte[] id, int days, byte[] device, boolean legacy) {
            this.id = id;
            this.days = days;
            this.device = device;
            this.absolute = false;
            this.untilEpochDay = 0L;
            this.legacy = legacy;
            this.untilUnits = LicenseCodec.UNITS_PER_DAY;
        }

        private Token(byte[] id, long untilEpochDay, int units, byte[] device, boolean legacy) {
            this.id = id;
            this.days = LicenseCodec.OK;
            this.device = device;
            this.absolute = true;
            this.untilEpochDay = untilEpochDay;
            this.legacy = legacy;
            this.untilUnits = units;
        }

        public static Token until(byte[] id, long untilEpochDay, byte[] device) {
            return new Token(id, untilEpochDay, LicenseCodec.UNITS_PER_DAY, device, false);
        }

        public static Token until(byte[] id, long untilEpochDay, byte[] device, boolean legacy) {
            return new Token(id, untilEpochDay, LicenseCodec.UNITS_PER_DAY, device, legacy);
        }

        public static Token untilAt(byte[] id, long untilEpochDay, int units, byte[] device) {
            return new Token(id, untilEpochDay, units, device, false);
        }

        public String idHex() {
            return LicenseCodec.hex(this.id);
        }

        public boolean isDeviceBound() {
            byte[] bArr = this.device;
            int length = bArr.length;
            for (int i = LicenseCodec.OK; i < length; i++) {
                byte b = bArr[i];
                if (b != 0) {
                    return true;
                }
            }
            return false;
        }
    }

    public static final class Result {
        public final int code;
        public final Token token;

        public Result(int code, Token token) {
            this.code = code;
            this.token = token;
        }
    }

    public static String create(PrivateKey priv, byte[] id, int days, byte[] device) throws GeneralSecurityException {
        return createDuration(priv, VERSION, id, days, device);
    }

    public static String createLegacy(PrivateKey priv, byte[] id, int days, byte[] device) throws GeneralSecurityException {
        return createDuration(priv, 1, id, days, device);
    }

    private static String createDuration(PrivateKey priv, int version, byte[] id, int days, byte[] device) throws GeneralSecurityException {
        if (id == null || id.length != 8) {
            throw new IllegalArgumentException("id : 8 octets");
        }
        if (device == null || device.length != VERSION_UNTIL) {
            throw new IllegalArgumentException("device : 4 octets");
        }
        if (days < 1 || days > MAX_DAYS) {
            throw new IllegalArgumentException("duree hors limites");
        }
        byte[] head = new byte[HEADER_LEN];
        head[OK] = (byte) version;
        System.arraycopy(id, OK, head, 1, 8);
        head[9] = (byte) (days >> 8);
        head[10] = (byte) days;
        System.arraycopy(device, OK, head, 11, VERSION_UNTIL);
        return signAndEncode(priv, head);
    }

    public static String createUntil(PrivateKey priv, byte[] id, long untilEpochDay, byte[] device) throws GeneralSecurityException {
        return createUntilVersion(priv, VERSION_UNTIL, id, untilEpochDay, device);
    }

    public static String createUntilAt(PrivateKey priv, byte[] id, long untilEpochDay, int units, byte[] device) throws GeneralSecurityException {
        if (id == null || id.length != 8) {
            throw new IllegalArgumentException("id : 8 octets");
        }
        if (device == null || device.length != VERSION_UNTIL) {
            throw new IllegalArgumentException("device : 4 octets");
        }
        if (units < 1 || units > UNITS_PER_DAY) {
            throw new IllegalArgumentException("heure hors limites");
        }
        long off = untilEpochDay - DATE_BASE_EPOCH_DAY;
        if (off < 0 || off > 65535) {
            throw new IllegalArgumentException("date hors limites");
        }
        byte[] head = new byte[HEADER_LEN];
        head[OK] = 5;
        System.arraycopy(id, OK, head, 1, 7);
        head[8] = (byte) units;
        head[9] = (byte) (off >> 8);
        head[10] = (byte) off;
        System.arraycopy(device, OK, head, 11, VERSION_UNTIL);
        return signAndEncode(priv, head);
    }

    public static String createLegacyUntil(PrivateKey priv, byte[] id, long untilEpochDay, byte[] device) throws GeneralSecurityException {
        return createUntilVersion(priv, 2, id, untilEpochDay, device);
    }

    private static String createUntilVersion(PrivateKey priv, int version, byte[] id, long untilEpochDay, byte[] device) throws GeneralSecurityException {
        if (id == null || id.length != 8) {
            throw new IllegalArgumentException("id : 8 octets");
        }
        if (device == null || device.length != VERSION_UNTIL) {
            throw new IllegalArgumentException("device : 4 octets");
        }
        long off = untilEpochDay - DATE_BASE_EPOCH_DAY;
        if (off < 0 || off > 65535) {
            throw new IllegalArgumentException("date hors limites");
        }
        byte[] head = new byte[HEADER_LEN];
        head[OK] = (byte) version;
        System.arraycopy(id, OK, head, 1, 8);
        head[9] = (byte) (off >> 8);
        head[10] = (byte) off;
        System.arraycopy(device, OK, head, 11, VERSION_UNTIL);
        return signAndEncode(priv, head);
    }

    private static String signAndEncode(PrivateKey priv, byte[] head) throws GeneralSecurityException {
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(priv);
        s.update(head);
        byte[] raw = derToRaw(s.sign());
        byte[] all = new byte[TOKEN_LEN];
        System.arraycopy(head, OK, all, OK, HEADER_LEN);
        System.arraycopy(raw, OK, all, HEADER_LEN, SIG_LEN);
        return group(base32(all));
    }

    public static Result verify(PublicKey pub, String text) throws SignatureException {
        boolean ok;
        byte[] all = unbase32(text);
        if (all == null || all.length != TOKEN_LEN || !knownVersion(all[OK])) {
            return new Result(1, null);
        }
        byte[] head = Arrays.copyOfRange(all, OK, HEADER_LEN);
        byte[] raw = Arrays.copyOfRange(all, HEADER_LEN, TOKEN_LEN);
        try {
            Signature s = Signature.getInstance("SHA256withECDSA");
            try {
                s.initVerify(pub);
                s.update(head);
                ok = s.verify(rawToDer(raw));
            } catch (RuntimeException e) {
                ok = false;
            } catch (GeneralSecurityException e2) {
                ok = false;
            }
        } catch (RuntimeException | GeneralSecurityException e3) {
            ok = false;
        }
        if (!ok) {
            return new Result(2, null);
        }
        int field = ((head[9] & 255) << 8) | (head[10] & 255);
        byte[] id = Arrays.copyOfRange(head, 1, 9);
        byte[] dev = Arrays.copyOfRange(head, 11, HEADER_LEN);
        if (head[OK] == VERSION_UNTIL_AT) {
            int units = head[8] & 255;
            if (units < 1 || units > UNITS_PER_DAY) {
                return new Result(1, null);
            }
            id[7] = 0;
            return new Result(OK, Token.untilAt(id, ((long) field) + DATE_BASE_EPOCH_DAY, units, dev));
        }
        boolean legacy = head[OK] != VERSION_UNTIL;
        if (head[OK] == VERSION_UNTIL || head[OK] == 2) {
            return new Result(OK, Token.until(id, ((long) field) + DATE_BASE_EPOCH_DAY, dev, legacy));
        }
        if (field < 1 || field > MAX_DAYS) {
            return new Result(1, null);
        }
        return new Result(OK, new Token(id, field, dev, legacy));
    }

    private static boolean knownVersion(int v) {
        return v == VERSION || v == VERSION_UNTIL || v == VERSION_UNTIL_AT || v == 1 || v == 2;
    }

    public static int generationOf(String text) {
        byte[] all = unbase32(text);
        if (all == null || all.length != TOKEN_LEN) {
            return OK;
        }
        int v = all[OK];
        if (v == VERSION_UNTIL || v == VERSION_UNTIL_AT) {
            return 2;
        }
        if (v == VERSION || v == 1 || v == 2) {
            return 1;
        }
        return OK;
    }

    public static String base32(byte[] data) {
        StringBuilder sb = new StringBuilder(((data.length * 8) + VERSION_UNTIL) / VERSION_UNTIL_AT);
        int buffer = OK;
        int bits = OK;
        int length = data.length;
        for (int i = OK; i < length; i++) {
            byte b = data[i];
            int buffer2 = (buffer << 8) | (b & 255);
            bits += 8;
            while (bits >= VERSION_UNTIL_AT) {
                sb.append(B32.charAt((buffer2 >> (bits - 5)) & 31));
                bits -= 5;
            }
            buffer = buffer2 & ((1 << bits) - 1);
        }
        if (bits > 0) {
            sb.append(B32.charAt((buffer << (5 - bits)) & 31));
        }
        return sb.toString();
    }

    public static byte[] unbase32(String text) {
        if (text == null) {
            return null;
        }
        StringBuilder clean = new StringBuilder(text.length());
        for (int i = OK; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '-' && !Character.isWhitespace(c) && c != 160 && c != 8203) {
                clean.append(Character.toUpperCase(c));
            }
        }
        int n = clean.length();
        if (n == 0) {
            return null;
        }
        byte[] out = new byte[(n * VERSION_UNTIL_AT) / 8];
        int buffer = OK;
        int bits = OK;
        int idx = OK;
        for (int i2 = OK; i2 < n; i2++) {
            int v = B32.indexOf(clean.charAt(i2));
            if (v < 0) {
                return null;
            }
            buffer = (buffer << VERSION_UNTIL_AT) | v;
            bits += VERSION_UNTIL_AT;
            if (bits >= 8) {
                if (idx < out.length) {
                    out[idx] = (byte) ((buffer >> (bits - 8)) & 255);
                    idx++;
                }
                bits -= 8;
                buffer &= (1 << bits) - 1;
            }
        }
        if (idx == out.length) {
            return out;
        }
        return null;
    }

    public static String group(String s) {
        StringBuilder sb = new StringBuilder(s.length() + (s.length() / 8));
        for (int i = OK; i < s.length(); i++) {
            if (i > 0 && i % 8 == 0) {
                sb.append('-');
            }
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    public static byte[] derToRaw(byte[] der) throws GeneralSecurityException {
        int p = OK + 1;
        try {
            if ((der[OK] & 255) != 48) {
                throw new GeneralSecurityException("DER");
            }
            int p2 = p + 1;
            int seqLen = der[p] & 255;
            if (seqLen == 129) {
                p2++;
            }
            int p3 = p2 + 1;
            if ((der[p2] & 255) != 2) {
                throw new GeneralSecurityException("DER r");
            }
            int p4 = p3 + 1;
            int rl = der[p3] & 255;
            byte[] r = Arrays.copyOfRange(der, p4, p4 + rl);
            int p5 = p4 + rl;
            int p6 = p5 + 1;
            if ((der[p5] & 255) != 2) {
                throw new GeneralSecurityException("DER s");
            }
            int p7 = p6 + 1;
            int sl = der[p6] & 255;
            byte[] s = Arrays.copyOfRange(der, p7, p7 + sl);
            byte[] out = new byte[SIG_LEN];
            copyTo32(r, out, OK);
            copyTo32(s, out, 32);
            return out;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new GeneralSecurityException("DER tronque");
        }
    }

    private static void copyTo32(byte[] src, byte[] dst, int off) throws GeneralSecurityException {
        int start = OK;
        while (start < src.length - 1 && src[start] == 0) {
            start++;
        }
        int len = src.length - start;
        if (len > 32) {
            throw new GeneralSecurityException("entier trop long");
        }
        System.arraycopy(src, start, dst, (off + 32) - len, len);
    }

    public static byte[] rawToDer(byte[] raw) {
        byte[] r = derInt(Arrays.copyOfRange(raw, OK, 32));
        byte[] s = derInt(Arrays.copyOfRange(raw, 32, SIG_LEN));
        int total = r.length + 2 + 2 + s.length;
        byte[] der = new byte[total + 2];
        int p = OK + 1;
        der[OK] = 48;
        int p2 = p + 1;
        der[p] = (byte) total;
        int p3 = p2 + 1;
        der[p2] = 2;
        int p4 = p3 + 1;
        der[p3] = (byte) r.length;
        System.arraycopy(r, OK, der, p4, r.length);
        int p5 = p4 + r.length;
        int p6 = p5 + 1;
        der[p5] = 2;
        der[p6] = (byte) s.length;
        System.arraycopy(s, OK, der, p6 + 1, s.length);
        return der;
    }

    private static byte[] derInt(byte[] v32) {
        int start = OK;
        while (true) {
            if (start >= v32.length - 1 || v32[start] != 0) {
                break;
            }
            start++;
        }
        int len = v32.length - start;
        boolean pad = (v32[start] & 128) != 0;
        byte[] out = new byte[(pad ? 1 : OK) + len];
        System.arraycopy(v32, start, out, pad ? 1 : OK, len);
        return out;
    }

    public static byte[] deviceTag(String seed) {
        byte[] out = new byte[VERSION_UNTIL];
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(("turbobot-device:" + seed).getBytes(StandardCharsets.UTF_8));
            System.arraycopy(h, OK, out, OK, VERSION_UNTIL);
            if (out[OK] == 0 && out[1] == 0 && out[2] == 0 && out[VERSION] == 0) {
                out[VERSION] = 1;
            }
            return out;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String deviceCode(byte[] tag) {
        if (tag == null || tag.length != VERSION_UNTIL) {
            throw new IllegalArgumentException("device : 4 octets");
        }
        long value = ((tag[OK] & 255L) << 24) | ((tag[1] & 255L) << 16)
                | ((tag[2] & 255L) << 8) | (tag[VERSION] & 255L);
        String mixed = Integer.toString((int) ((value >>> 16) & 65535L), 36).toUpperCase(Locale.ROOT);
        mixed = String.format(Locale.ROOT, "%4s", mixed).replace(' ', '0');
        String binary = String.format(Locale.ROOT, "%16s", Long.toBinaryString(value & 65535L)).replace(' ', '0');
        return mixed + "-" + binary.substring(OK, 4) + "-" + binary.substring(4, 8)
                + "-" + binary.substring(8, 12) + "-" + binary.substring(12, 16);
    }

    public static byte[] parseDeviceCode(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.trim().toUpperCase(Locale.ROOT);
        boolean currentFormat = normalized.startsWith(DEVICE_CODE_PREFIX);
        boolean oldPrefix = normalized.startsWith("TB-");
        if (normalized.startsWith(DEVICE_CODE_PREFIX)) {
            normalized = normalized.substring(DEVICE_CODE_PREFIX.length());
        } else if (oldPrefix) {
            normalized = normalized.substring(3);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = OK; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (c != '-' && !Character.isWhitespace(c)) {
                sb.append(c);
            }
        }
        byte[] out = new byte[VERSION_UNTIL];
        if (currentFormat) {
            if (sb.length() < 4) {
                return null;
            }
            int high;
            try {
                high = Integer.parseInt(sb.substring(OK, 4), 36);
            } catch (NumberFormatException e) {
                return null;
            }
            if (high > 65535) {
                return null;
            }
            int low;
            if (sb.length() == 20) {
                String binary = sb.substring(4);
                for (int i = OK; i < binary.length(); i++) {
                    if (binary.charAt(i) != '0' && binary.charAt(i) != '1') {
                        return null;
                    }
                }
                low = Integer.parseInt(binary, 2);
            } else if (sb.length() == 10) {
                String number = sb.substring(4, 9);
                for (int i = OK; i < number.length(); i++) {
                    if (!Character.isDigit(number.charAt(i))) {
                        return null;
                    }
                }
                if (!Character.isDigit(sb.charAt(9)) || sb.charAt(9) - '0' != decimalCheckDigit(number)) {
                    return null;
                }
                try {
                    low = Integer.parseInt(number);
                } catch (NumberFormatException e) {
                    return null;
                }
                if (low > 65535) {
                    return null;
                }
            } else {
                return null;
            }
            long value = ((long) high << 16) | (low & 65535L);
            out[OK] = (byte) (value >>> 24);
            out[1] = (byte) (value >>> 16);
            out[2] = (byte) (value >>> 8);
            out[VERSION] = (byte) value;
            return out;
        }
        if (sb.length() == 11) {
            String digits = sb.toString();
            for (int i = OK; i < digits.length(); i++) {
                if (!Character.isDigit(digits.charAt(i))) {
                    return null;
                }
            }
            String payload = digits.substring(OK, 10);
            if (digits.charAt(10) - '0' != decimalCheckDigit(payload)) {
                return null;
            }
            long value;
            try {
                value = Long.parseLong(payload);
            } catch (NumberFormatException e) {
                return null;
            }
            if (value > 4294967295L) {
                return null;
            }
            out[OK] = (byte) (value >>> 24);
            out[1] = (byte) (value >>> 16);
            out[2] = (byte) (value >>> 8);
            out[VERSION] = (byte) value;
            return out;
        }
        if (sb.length() != 8) {
            return null;
        }
        for (int i3 = OK; i3 < VERSION_UNTIL; i3++) {
            int hi = Character.digit(sb.charAt(i3 * 2), 16);
            int lo = Character.digit(sb.charAt((i3 * 2) + 1), 16);
            if (hi < 0 || lo < 0) {
                return null;
            }
            out[i3] = (byte) ((hi << VERSION_UNTIL) | lo);
        }
        return out;
    }

    private static int decimalCheckDigit(String digits) {
        int sum = OK;
        boolean doubleDigit = true;
        for (int i = digits.length() - 1; i >= OK; i--) {
            int digit = digits.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return (10 - (sum % 10)) % 10;
    }

    public static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        int length = b.length;
        for (int i = OK; i < length; i++) {
            byte x = b[i];
            sb.append(String.format(Locale.ROOT, "%02x", Integer.valueOf(x & 255)));
        }
        return sb.toString();
    }
}
