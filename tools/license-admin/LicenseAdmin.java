import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Set;
import java.nio.file.attribute.PosixFilePermission;

import mg.turbobot.license.LicenseCodec;

/** Offline admin utility for provisioning the app's ECDSA license key and issuing device-bound tokens. */
public final class LicenseAdmin {
    private LicenseAdmin() {
    }

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                usage();
                System.exit(2);
            }
            if ("keygen".equals(args[0])) {
                keygen(args);
            } else if ("issue".equals(args[0])) {
                issue(args);
            } else {
                usage();
                System.exit(2);
            }
        } catch (Exception e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(1);
        }
    }

    private static void keygen(String[] args) throws IOException, GeneralSecurityException {
        if (args.length != 3 && args.length != 4) {
            usage();
            throw new IllegalArgumentException("usage de keygen incorrect");
        }
        Path privatePath = Paths.get(args[1]).toAbsolutePath().normalize();
        Path publicPath = Paths.get(args[2]).toAbsolutePath().normalize();
        boolean replacePublic = args.length == 4 && "--replace-public".equals(args[3]);
        if (args.length == 4 && !replacePublic) {
            throw new IllegalArgumentException("option inconnue : " + args[3]);
        }
        if (privatePath.equals(publicPath)) {
            throw new IllegalArgumentException("les chemins privé et public doivent être différents");
        }
        if (Files.exists(privatePath)) {
            throw new IllegalArgumentException("le fichier privé existe déjà; il ne sera pas écrasé");
        }
        if (Files.exists(publicPath) && !replacePublic) {
            throw new IllegalArgumentException("le fichier public existe déjà; ajoutez --replace-public après vérification");
        }

        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair pair = generator.generateKeyPair();
        String privatePem = pem("PRIVATE KEY", pair.getPrivate().getEncoded());
        String publicBase64 = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()) + System.lineSeparator();

        Path privateParent = privatePath.getParent();
        if (privateParent != null) {
            Files.createDirectories(privateParent);
            setPermissions(privateParent, PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE);
        }
        Path publicParent = publicPath.getParent();
        if (publicParent != null) {
            Files.createDirectories(publicParent);
        }

        Files.write(privatePath, privatePem.getBytes(StandardCharsets.US_ASCII),
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        setPermissions(privatePath, PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
        Files.write(publicPath, publicBase64.getBytes(StandardCharsets.US_ASCII),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

        System.out.println("Public key saved to: " + publicPath);
        System.out.println("Private key saved securely to: " + privatePath);
        System.out.println("Do not share or commit the private key. Build and install the app with this public key before issuing tokens.");
    }

    private static void issue(String[] args) throws IOException, GeneralSecurityException {
        if (args.length != 4) {
            usage();
            throw new IllegalArgumentException("usage de issue incorrect");
        }
        Path privatePath = Paths.get(args[1]);
        String rawDeviceCode = args[2].trim();
        String deviceCode = rawDeviceCode.replaceFirst("(?i)^TB-", "");
        int days;
        try {
            days = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("la durée doit être un nombre entier de jours");
        }
        if (days < 1 || days > LicenseCodec.MAX_DAYS) {
            throw new IllegalArgumentException("la durée doit être comprise entre 1 et " + LicenseCodec.MAX_DAYS + " jours");
        }
        byte[] device = LicenseCodec.parseDeviceCode(deviceCode);
        if (device == null) {
            throw new IllegalArgumentException("code appareil invalide; format attendu : TB-12345-67890-1");
        }

        byte[] privateDer = readPkcs8(privatePath);
        KeyFactory factory = KeyFactory.getInstance("EC");
        java.security.PrivateKey privateKey = factory.generatePrivate(new PKCS8EncodedKeySpec(privateDer));
        byte[] id = new byte[8];
        new SecureRandom().nextBytes(id);
        LocalDate expiresOn = LocalDate.now().plusDays(days);
        String token = LicenseCodec.createUntilAt(privateKey, id, expiresOn.toEpochDay(),
                LicenseCodec.UNITS_PER_DAY, device);

        System.out.println("Appareil : TB-" + LicenseCodec.deviceCode(device));
        System.out.println("Valable jusqu'au : " + expiresOn);
        System.out.println("Jeton :");
        System.out.println(token);
    }

    private static byte[] readPkcs8(Path path) throws IOException {
        String pem = new String(Files.readAllBytes(path), StandardCharsets.US_ASCII).trim();
        if (!pem.startsWith("-----BEGIN PRIVATE KEY-----") || !pem.endsWith("-----END PRIVATE KEY-----")) {
            throw new IllegalArgumentException("clé attendue au format PKCS#8 PEM non chiffré (BEGIN PRIVATE KEY)");
        }
        String encoded = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "").replaceAll("\\s", "");
        try {
            return Base64.getDecoder().decode(encoded);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("contenu base64 de la clé privée invalide");
        }
    }

    private static String pem(String label, byte[] der) {
        String encoded = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(der);
        return "-----BEGIN " + label + "-----\n" + encoded + "\n-----END " + label + "-----\n";
    }

    private static void setPermissions(Path path, PosixFilePermission... permissions) throws IOException {
        Set<PosixFilePermission> set = new java.util.HashSet<>();
        for (PosixFilePermission permission : permissions) {
            set.add(permission);
        }
        try {
            Files.setPosixFilePermissions(path, set);
        } catch (UnsupportedOperationException ignored) {
            // The utility also runs on non-POSIX hosts, where the filesystem controls permissions.
        }
    }

    private static void usage() {
        System.err.println("Usage:");
        System.err.println("  LicenseAdmin keygen <private.pem> <public-key.txt> [--replace-public]");
        System.err.println("  LicenseAdmin issue <private.pem> <device-code> <days>");
    }
}
