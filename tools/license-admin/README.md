# Administration des licences TurboPR

Cet outil Java fonctionne hors ligne. Il génère des jetons liés à un appareil et à une durée de validité. La fenêtre d’administration évite de retaper la longue commande à chaque émission.

## Ouvrir la fenêtre d’administration

Depuis la racine du projet, lancez :

```sh
./tools/license-admin/run.sh
```

Dans la fenêtre :

1. Vérifiez le chemin de `private.pem` ou sélectionnez le fichier.
2. Copiez le code appareil affiché dans TurboPR.
3. Choisissez la durée de validité en jours.
4. Cliquez sur **Générer le jeton**, puis sur **Copier le jeton**.

Envoyez le jeton à l’utilisateur. L’outil n’a pas besoin d’Internet. Ne partagez jamais `private.pem` et ne l’ajoutez ni à l’APK ni à Git.

Le script `run.sh` compile l’outil dans `/tmp/turbopr-license-admin` avant de l’ouvrir.

## Créer une nouvelle paire de clés

Cette opération ne doit être faite qu’une seule fois. La clé privée est enregistrée hors du projet dans `/home/alvisy/.config/turbopr-license/private.pem`. La clé publique est installée dans les ressources de l’application.

```sh
java -cp /tmp/turbopr-license-admin LicenseAdmin keygen /home/alvisy/.config/turbopr-license/private.pem app/src/main/assets/license_pubkey.txt --replace-public
```

Une nouvelle paire remplace la clé publique utilisée par l’application. Il faut alors construire et installer un nouvel APK avant que les jetons signés avec la nouvelle clé privée puissent être utilisés. Gardez une sauvegarde sûre de `private.pem` et ne la partagez jamais.

## Émettre un jeton depuis le terminal

```sh
java -cp /tmp/turbopr-license-admin LicenseAdmin issue /home/alvisy/.config/turbopr-license/private.pem AMN-0QTB-0000-1001-0110-0110 30
```

Remplacez le code d’exemple par le code exact affiché dans l’application et `30` par le nombre de jours souhaité. Les anciens codes commençant par `TB-` et l’ancien format `AMN-...-######` restent acceptés.
