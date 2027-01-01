# Fitaovana admin hamokarana jeton TurboPR

Fitaovana Java mandeha offline ity. Mamorona key pair EC P-256 iray indray mandeha izy, ary mamorona jeton mifamatotra amin'ny code appareil sy ny isan'ny andro.

## Fanamboarana

Ao amin'ny fototry ny project no alefaso:

```sh
mkdir -p /tmp/turbopr-license-admin
javac -d /tmp/turbopr-license-admin app/src/main/java/mg/turbobot/license/LicenseCodec.java tools/license-admin/LicenseAdmin.java
```

## Mamorona key pair vaovao

Ataovy indray mandeha ihany. Ny private key dia tehirizina any ivelan'ny project, ao amin'ny `/home/alvisy/.config/turbopr-license/private.pem`; ny public key kosa apetraka ao amin'ny asset ampiasain'ny app.

```sh
java -cp /tmp/turbopr-license-admin LicenseAdmin keygen /home/alvisy/.config/turbopr-license/private.pem app/src/main/assets/license_pubkey.txt --replace-public
```

Ny famoronana key pair vaovao dia manova ny public key ampiasain'ny app. Mila amboarina sy apetraka amin'ny utilisateurs ny APK vaovao vao hiasa ireo jeton foronina amin'ilay private key vaovao. Aza zaraina, aza ampidirina Git, ary tehirizo amin'ny backup azo antoka ny `private.pem`.

## Mamorona jeton

```sh
java -cp /tmp/turbopr-license-admin LicenseAdmin issue /home/alvisy/.config/turbopr-license/private.pem TB-12345-67890-1 30
```

Soloy amin'ny code appareil tena izy sy ny isan'ny andro irina ny `TB-12345-67890-1` sy `30`. Ekena koa ny code taloha `TB-ABCD-EF12`. Alefaso amin'ny utilisateur ilay jeton asehon'ny baiko farany.
