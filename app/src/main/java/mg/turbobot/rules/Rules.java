package mg.turbobot.rules;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mg.turbobot.data.Prefs;

public final class Rules {
    public static final int KIND_TIKTOK_WATCH = 4;
    public static final String FB_LINK = ".*(^|[^a-z0-9])(facebook\\.com|fb\\.com|fb\\.watch|fb\\.me)/.*";
    public static final String IG_LITE = "com.instagram.lite";
    public static final String IG_PKG = "com.instagram.android";
    public static final String X_LINK = ".*(^|[^a-z0-9])(x\\.com|twitter\\.com)/.*";
    public static volatile String net = "ig";
    public static volatile boolean netX = false;
    public static volatile boolean netFb = false;

    private Rules() {
    }

    public static boolean isTt(String pkg) {
        return pkg != null && (pkg.startsWith("com.zhiliaoapp.musically") || pkg.startsWith("com.ss.android.ugc.trill") || pkg.startsWith("com.tiktok"));
    }

    public static boolean isSocial(String pkg) {
        return isIg(pkg) || isTt(pkg) || isX(pkg) || isFb(pkg);
    }

    public static boolean isX(String pkg) {
        return pkg != null && (pkg.equals("com.twitter.android") || pkg.equals("com.twitter.android.lite"));
    }

    public static boolean isXToastView(String t, boolean low) {
        if (t == null) {
            return false;
        }
        String s = t.trim().replace((char) 233, 'e').replace((char) 232, 'e').replace((char) 234, 'e').replace((char) 8217, '\'');
        while (true) {
            if (!s.endsWith(".") && !s.endsWith("!") && !s.endsWith("…")) {
                break;
            }
            s = s.substring(0, s.length() - 1).trim();
        }
        if (s.isEmpty() || s.length() > 80) {
            return false;
        }
        String[] strong = {"voir le post", "voir la publication", "voir le tweet", "voir la reponse", "voir ma reponse", "voir votre reponse", "voir votre post", "view post", "view the post", "view reply", "view your post", "view your reply", "see post", "see reply"};
        for (String w : strong) {
            if (s.equals(w)) {
                return true;
            }
            if (s.endsWith(w) && s.length() > w.length() && !Character.isLetter(s.charAt((s.length() - w.length()) - 1))) {
                return true;
            }
        }
        if (low) {
            return s.equals("voir") || s.equals("view") || s.equals("afficher") || s.equals("see");
        }
        return false;
    }

    public static boolean isFb(String pkg) {
        return pkg != null && (pkg.equals("com.facebook.katana") || pkg.equals("com.facebook.lite"));
    }

    public static String rowNet(String t) {
        if (t.contains("tiktok")) {
            return "tt";
        }
        if (t.contains("facebook")) {
            return "fb";
        }
        if (isXTitle(t) || t.contains("twitter") || t.matches(".*\\bsur x\\b.*")) {
            return "x";
        }
        return "ig";
    }

    private static boolean xStart(String t, String p) {
        if (!t.startsWith(p)) {
            return false;
        }
        if (t.length() == p.length()) {
            return true;
        }
        return !Character.isLetterOrDigit(t.charAt(p.length()));
    }

    public static boolean isXFollowTitle(String t) {
        return xStart(t, "abonnement sur x") || xStart(t, "suivez-nous sur x") || xStart(t, "suivez nous sur x") || xStart(t, "suivez sur x") || xStart(t, "abonnez-vous sur x") || xStart(t, "follow us on x") || xStart(t, "follow on x") || xStart(t, "subscription on x");
    }

    public static boolean isXLikeTitle(String t) {
        return xStart(t, "j'aime sur x") || xStart(t, "aimez sur x") || xStart(t, "aimez-nous sur x") || xStart(t, "like on x");
    }

    public static boolean isXCommentTitle(String t) {
        return xStart(t, "commenter sur x") || xStart(t, "commentaire sur x") || xStart(t, "comment on x") || xStart(t, "répondre sur x") || xStart(t, "repondre sur x");
    }

    public static boolean isXTitle(String t) {
        return isXFollowTitle(t) || isXLikeTitle(t) || isXCommentTitle(t);
    }

    public static boolean isXFollowBtn(String t) {
        return t.equals("suivre") || t.equals("follow") || t.equals("suivre en retour") || t.equals("follow back") || t.startsWith("suivre @") || t.startsWith("follow @");
    }

    public static boolean isXFollowed(String t) {
        return t.equals("abonné") || t.equals("abonné(e)") || t.equals("following") || t.equals("suivi") || t.equals("suivi(e)") || t.equals("demande envoyée") || t.equals("pending") || t.equals("en attente") || t.startsWith("abonné @") || t.startsWith("following @") || t.startsWith("se désabonner") || t.startsWith("unfollow");
    }

    public static boolean isXLiked(String t) {
        return t.equals("aimé") || t.equals("liked") || t.startsWith("aimé ") || t.startsWith("j'aime retiré") || t.startsWith("liked ") || t.contains("n'aime plus") || t.startsWith("retirer le j'aime") || t.startsWith("annuler le j'aime") || t.startsWith("unlike") || t.endsWith(". aimé") || t.endsWith(". liked");
    }

    public static boolean isXUnavailable(String t) {
        return t.contains("ce compte n'existe pas") || t.contains("this account doesn't exist") || t.contains("compte suspendu") || t.contains("account suspended") || t.contains("cette publication n'existe pas") || t.contains("this post is unavailable") || t.contains("cette page n'existe pas") || t.contains("hmm...this page doesn't exist");
    }

    public static boolean isFbFollowBtn(String t) {
        return t.equals("suivre") || t.equals("follow") || t.equals("suivre la page") || t.equals("follow page") || t.equals("s'abonner") || t.equals("s’abonner");
    }

    public static boolean isFbMenuFollow(String t) {
        return t.equals("suivre") || t.equals("follow") || (t.startsWith("suivre ") && !t.startsWith("suivre en ")) || t.startsWith("follow ");
    }

    public static boolean isFbMoreBtn(String t) {
        return t.equals("···") || t.equals("…") || t.equals("...") || t.equals("•••") || t.equals("plus d'options") || t.equals("autres options") || t.equals("more options") || t.equals("options du profil") || t.equals("voir les options du profil") || t.equals("plus d’options") || t.equals("more") || t.equals("plus");
    }

    public static boolean isFbFollowed(String t) {
        return t.equals("suivi(e)") || t.equals("suivi") || t.equals("favoris") || t.equals("abonné(e)") || t.equals("abonné") || t.equals("following") || t.equals("favorites") || t.equals("demande envoyée");
    }

    public static boolean isOpenWithTitle(String t) {
        return t.equals("ouvrir avec") || t.equals("ouvrir avec :") || t.equals("open with") || t.equals("ouvrir avec…") || t.equals("ouvrir avec...");
    }

    public static boolean isOpenWithRemember(String t) {
        return t.startsWith("se souvenir de mon choix") || t.startsWith("remember my choice") || t.startsWith("mémoriser mon choix") || t.startsWith("memoriser mon choix");
    }

    public static boolean isOpenWithAlways(String t) {
        return t.equals("toujours") || t.equals("always") || t.equals("toujours utiliser") || t.equals("always use");
    }

    public static boolean isUnfollowText(String t) {
        return t.equals("ne plus suivre") || t.startsWith("ne plus suivre ") || t.equals("unfollow") || t.startsWith("unfollow ") || t.equals("se désabonner") || t.equals("se desabonner") || t.startsWith("se désabonner de ") || t.equals("ne plus être abonné");
    }

    public static boolean isOpenWithApp(String t, String net2) {
        if (t.isEmpty() || t.length() > 24) {
            return false;
        }
        boolean fb = t.startsWith("facebook");
        boolean tt = t.startsWith("tiktok");
        boolean ig = t.startsWith("instagram");
        boolean x = t.equals("x") || t.startsWith("twitter") || t.equals("x (twitter)");
        if ("fb".equals(net2)) {
            return fb;
        }
        if ("tt".equals(net2)) {
            return tt;
        }
        if ("ig".equals(net2)) {
            return ig;
        }
        if ("x".equals(net2)) {
            return x;
        }
        return fb || tt || ig || x;
    }

    public static boolean isSendFailed(String t) {
        if (t.isEmpty() || t.length() > 120 || !t.contains("envoi")) {
            return false;
        }
        return t.contains("échoué") || t.contains("echoué") || t.contains("echoue") || t.contains("a échoué");
    }

    public static boolean isXLikeBtn(String t) {
        if (isLikeBtn(t)) {
            return true;
        }
        if (t.isEmpty() || t.length() > 70) {
            return false;
        }
        int i = t.lastIndexOf(". ");
        return i > 0 && isLikeBtn(t.substring(i + 2).trim());
    }

    public static boolean isOpenWithFacebook(String t) {
        return t.equals("facebook") || t.equals("facebook lite") || (t.startsWith("facebook") && t.length() <= 16);
    }

    public static boolean isFbOptionsSheet(String t) {
        return t.equals("par défaut") || t.equals("ne plus suivre") || t.equals("dans votre fil") || t.equals("unfollow") || t.equals("default") || t.startsWith("paramètres de suivi") || t.startsWith("parametres de suivi") || t.startsWith("follow settings") || t.startsWith("following settings");
    }

    public static boolean isFbUnavailable(String t) {
        return t.contains("ce contenu n'est pas disponible") || t.contains("this content isn't available") || t.contains("cette page n'est pas disponible") || t.contains("page introuvable") || t.contains("contenu indisponible") || t.contains("ce lien est peut-être rompu");
    }

    public static boolean isTtMessageBtn(String t) {
        return t.equals("message") || t.equals("messages") || t.equals("envoyer un message") || t.equals("send message") || t.equals("mensaje") || t.equals("nachricht");
    }

    public static boolean isTtFollowBtn(String t) {
        return t.equals("suivre") || t.equals("follow") || t.equals("suivre en retour") || t.equals("follow back") || t.equals("seguir") || t.equals("folgen") || t.equals("takip et") || t.equals("ikuti");
    }

    public static boolean isTtLikeNode(String t) {
        if (t.isEmpty() || t.length() > 90 || t.contains("commentaire") || t.contains("comment") || t.contains("partag") || t.contains("share") || t.contains("enregistr") || t.contains("favori") || t.contains("save") || t.contains("bookmark")) {
            return false;
        }
        return t.startsWith("aimer") || t.startsWith("j'aime") || t.startsWith("like") || t.contains("mentions j'aime") || t.contains(" likes");
    }

    public static boolean isTtLikedNode(String t) {
        if (t.isEmpty() || t.length() > 120 || t.contains("commentaire") || t.contains("comment") || t.contains("partag") || t.contains("share") || t.contains("enregistr") || t.contains("favori") || t.contains("save") || t.contains("bookmark")) {
            return false;
        }
        return t.contains("retirer le j'aime") || t.contains("retirer j'aime") || t.contains("annuler le j'aime") || t.contains("annuler j'aime") || t.contains("n'aime plus") || t.contains("unlike") || t.contains("remove like") || t.contains("undo like") || t.contains("vidéo aimée") || t.contains("video aimée") || t.contains("video aimee") || t.contains("vidéo aimee") || t.startsWith("aimé") || t.startsWith("aimée") || t.startsWith("liked");
    }

    public static boolean isTtHeartNode(String t) {
        return isTtLikeNode(t) || isTtLikedNode(t);
    }

    public static boolean isIg(String pkg) {
        return IG_PKG.equals(pkg) || IG_LITE.equals(pkg);
    }

    public static String norm(CharSequence cs) {
        return cs == null ? "" : cs.toString().replace((char) 8217, '\'').replace((char) 8216, '\'').replace((char) 160, ' ').replace((char) 8239, ' ').trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isLoginMarker(String t) {
        return t.startsWith("bon retour parmi nous") || t.startsWith("connecte-toi pour retrouver") || t.equals("se connecter") || t.startsWith("mot de passe") || t.startsWith("e-mail ou nom sur le site") || t.startsWith("créer mon compte") || t.startsWith("nouveau site, nouveau compte") || t.equals("créer un compte") || t.startsWith("confirmer le mot de passe");
    }

    public static boolean isWaitBtn(String t) {
        return t.startsWith("take a breath") || t.contains("next task in") || t.contains("prêt dans quelques secondes") || t.contains("pret dans quelques secondes") || t.startsWith("respirez") || t.contains("prochaine tâche dans");
    }

    public static boolean isFollowAnyway(String t) {
        return t.equals("suivre quand même") || t.equals("suivre quand meme") || t.equals("follow anyway") || t.equals("s'abonner quand même") || t.equals("s’abonner quand même") || t.equals("seguir de todos modos") || t.equals("seguir mesmo assim");
    }

    public static boolean isRestricted(String t) {
        return t.contains("profil restreint") || t.contains("restricted profile") || t.matches(".*vous devez avoir au moins \\d+ ans.*") || t.matches(".*you must be at least \\d+ years.*") || t.matches(".*(au moins|at least) \\d+ ans? pour voir.*");
    }

    public static boolean isExamine(String t) {
        return t.startsWith("examinez ce compte") || t.startsWith("review this account");
    }

    public static boolean isRestartBtn(String t) {
        return t.equals("recommencer") || t.startsWith("recommencer ") || t.equals("restart") || t.equals("try again");
    }

    public static boolean isTaskInactive(String t) {
        return t.startsWith("cette tâche n'est plus active") || t.startsWith("cette tache n'est plus active") || t.contains("n'est plus active");
    }

    public static boolean isLikesHidden(String t) {
        return (t.contains("sont masqués") && (t.contains("tiktok") || t.contains("j'aime"))) || t.startsWith("vos j'aime sur tiktok");
    }

    public static boolean isRecheck(String t) {
        return t.equals("revérifier") || t.equals("reverifier") || t.equals("re-vérifier") || t.equals("vérifier à nouveau") || t.equals("verifier a nouveau");
    }

    public static boolean isNext(String t) {
        if (t.startsWith("tâche suivante") || t.startsWith("tache suivante")) {
            return true;
        }
        return (t.startsWith("prochaine tâche") || t.startsWith("prochaine tache")) && !t.contains(" dans ") && !isWaitBtn(t) && t.length() <= 24;
    }

    public static boolean isVerify(String t) {
        return ((t.startsWith("vérifier mon") || t.startsWith("verifier mon") || t.startsWith("consultez mon") || t.startsWith("vérifiez mon") || t.startsWith("check my")) && t.length() <= 40) || t.equals("revérifier") || t.equals("reverifier") || t.equals("re-vérifier");
    }

    public static boolean isTooFast(String t) {
        return t.startsWith("un peu trop vite");
    }

    public static int kindOf(String t) {
        if (t.contains("regarder sur tiktok") || t.contains("watch on tiktok")) {
            return KIND_TIKTOK_WATCH;
        }
        if (t.contains("abonne-toi") || t.contains("confirme ton abonnement") || t.contains("mon abonnement") || t.contains("confirmez votre abonnement") || t.contains("suivez-le") || t.contains("abonnez-vous") || t.contains("confirm your follow") || t.contains("confirm your subscription")) {
            return 1;
        }
        if (t.contains("like-la") || t.contains("confirme ton like") || t.contains("mon like") || t.contains("aimez-la") || t.contains("confirmez votre j'aime") || t.contains("mon j'aime")) {
            return 2;
        }
        if (t.contains("ton propre commentaire") || t.contains("écris ton propre") || t.contains("ecris ton propre")) {
            return 3;
        }
        return 0;
    }

    public static int verifyKind(String t) {
        return kindOf(t);
    }

    private static boolean startsTrunc(String t, String full) {
        if (t.startsWith(full)) {
            return true;
        }
        String c = t.replace("…", "").replace("...", "").trim();
        int min = full.indexOf(" sur ") + 7;
        return c.length() >= min && c.length() < full.length() && full.startsWith(c);
    }

    public static int rowKind(String t) {
        if (t.contains("instagram")) {
            if (t.contains("s'abonner") || t.contains("abonne-toi") || t.contains("follow") || t.contains("subscribe")) {
                return 1;
            }
            if (t.contains("liker") || t.contains("aimer") || t.contains("like")) {
                return 2;
            }
        }
        if (t.contains("tiktok")) {
            if (t.contains("s'abonner") || t.contains("abonne-toi") || t.contains("follow")) {
                return 1;
            }
            if (t.contains("liker") || t.contains("aimer") || t.contains("like")) {
                return 2;
            }
            if (t.contains("regarder") || t.contains("watch")) {
                return KIND_TIKTOK_WATCH;
            }
        }
        if (t.contains("facebook") && (t.contains("s'abonner") || t.contains("follow"))) {
            return 1;
        }
        if (startsTrunc(t, "s'abonner sur instagram") || t.equals("s'abonner")
                || t.startsWith("follow on instagram") || t.startsWith("follow instagram")
                || t.startsWith("subscribe on instagram")) {
            return 1;
        }
        if (startsTrunc(t, "liker sur instagram") || t.equals("liker")
                || t.startsWith("like on instagram") || t.startsWith("like instagram")) {
            return 2;
        }
        if (startsTrunc(t, "commenter sur instagram")) {
            return 3;
        }
        if (t.startsWith("s'abonner sur tiktok") || t.startsWith("follow on tiktok")
                || t.startsWith("follow tiktok")) {
            return 1;
        }
        if (t.startsWith("liker sur tiktok") || t.startsWith("aimer sur tiktok")
                || t.startsWith("like on tiktok") || t.startsWith("like tiktok")) {
            return 2;
        }
        if (startsTrunc(t, "regarder sur tiktok") || t.startsWith("watch on tiktok")
                || t.startsWith("watch tiktok")) {
            return KIND_TIKTOK_WATCH;
        }
        return t.startsWith("s'abonner sur fac") || t.startsWith("follow on facebook")
                || t.startsWith("follow facebook") ? 1 : 0;
    }

    public static boolean isUnsupportedTurboTaskTitle(String t) {
        String title = norm(t);
        return title.startsWith("partager en story")
                || title.startsWith("partager en publication")
                || title.startsWith("partager sur")
                || title.startsWith("partager cette publication")
                || title.startsWith("share to story")
                || title.startsWith("share on")
                || title.startsWith("publish a story")
                || title.startsWith("publier une story")
                || title.startsWith("commenter sur instagram")
                || title.startsWith("commenter sur tiktok")
                || title.startsWith("comment on instagram")
                || title.startsWith("comment on tiktok");
    }

    public static boolean isConfirmCancel(String t) {
        return t.startsWith("oui, l'annuler") || (t.startsWith("oui") && t.contains("annul") && t.length() <= 40);
    }

    public static boolean isConfirmReport(String t) {
        return t.startsWith("oui, le signaler") || (t.startsWith("oui") && t.contains("signal") && t.length() <= 40);
    }

    public static boolean isKeep(String t) {
        return t.startsWith("garder la tâche") || t.startsWith("garder la tache");
    }

    public static boolean isLikeBtn(String t) {
        if (t.isEmpty() || t.length() > 22 || t.contains("n'aime plus") || t.contains("unlike") || t.contains("aimé") || t.contains("déjà") || t.contains("deja") || t.contains("already") || t.equals("liked")) {
            return false;
        }
        if (t.equals("j'aime") || t.equals("like") || t.equals("aimer") || t.equals("me gusta") || t.equals("curtir") || t.equals("gefällt mir") || t.equals("mi piace") || t.equals("нравится") || t.equals("beğen") || t.equals("suka") || t.startsWith("j'aime ") || t.startsWith("like ")) {
            return true;
        }
        return t.matches("(j'aime|aimer|like)([ ,.:·]+(la|cette|ce|le|this|the)?\\s*(publication|vidéo|video|photo|post|reel|réel|reels|clip))?([ ,.:·]+[\\d][\\d\\s.,kmkM]*)?");
    }

    public static boolean isCountText(String t) {
        return !t.isEmpty() && t.length() <= 10 && t.matches("[\\d][\\d\\s.,kmKM  ]*");
    }

    public static boolean isCommentBtn(String t) {
        return t.equals("commenter") || t.startsWith("commenter,") || t.startsWith("commenter ") || t.equals("comment") || t.startsWith("comment,") || t.startsWith("comment ");
    }

    public static boolean isLikedIg(String t) {
        return t.contains("n'aime plus") || t.contains("unlike") || t.contains("j'aime déjà") || t.contains("j'aime deja") || t.contains("déjà aimé") || t.contains("already liked") || t.equals("aimé") || t.equals("aimé(e)") || t.equals("liked") || t.contains("vous aimez");
    }

    public static boolean isNoCaptureNeeded(String t) {
        return t.contains("aucune capture") && t.contains("cessaire");
    }

    public static boolean isProofAdd(String t) {
        if (t.contains("ajouter une capture") || t.contains("ajoutez une capture")) {
            return true;
        }
        return t.length() <= 90 && t.matches(".*\\b(ajoute|ajouter|ajoutez|joindre|joignez|joins|importer|importez|téléverser|télécharger|add|upload|attach)\\s+(une\\s+|la\\s+|ta\\s+|votre\\s+|ma\\s+|a\\s+|your\\s+|the\\s+)?(capture|screenshot|photo d'écran).*");
    }

    public static boolean isProofAttached(String t) {
        return t.contains("appuie pour changer") || t.contains("appuyez pour changer");
    }

    public static boolean isProofFileHint(String t) {
        return t.equals("changer") || t.startsWith("screenshot_") || t.startsWith("screenshot ") || t.matches("\\d+([.,]\\d+)?\\s*(ko|mo|kb|mb|o)");
    }

    public static boolean isProofSend(String t) {
        return t.startsWith("envoyer pour v") && t.length() <= 40;
    }

    public static boolean isProofText(String t) {
        return isProofAdd(t) || isProofAttached(t) || t.startsWith("envoyer pour v") || t.contains("montre que la tâche est faite") || t.contains("nom d'utilisateur est visible") || t.contains("ni rognée");
    }

    public static boolean isNoTasks(String t) {
        return t.startsWith("aucune tâche pour le moment") || t.startsWith("aucune tache pour le moment") || t.startsWith("repasse vers") || t.startsWith("aucune tâche disponible");
    }

    public static boolean isHaveTaken(String t) {
        return t.startsWith("vous avez déjà pris cette tâche") || t.startsWith("vous avez deja pris cette tache");
    }

    public static boolean isOpenMyTasks(String t) {
        return t.startsWith("ouvrir") && (t.contains("mes tâches") || t.contains("mes taches"));
    }

    public static boolean isOtherRunning(String t) {
        return t.startsWith("vous avez une autre tâche en cours") || t.startsWith("vous avez une autre tache en cours");
    }

    public static boolean isOpenOther(String t) {
        return t.startsWith("ouvrir l'autre tâche") || t.startsWith("ouvrir l'autre tache");
    }

    public static boolean isPrComment(String t) {
        return isPrCommentSheet(t);
    }

    public static boolean isPrCommentSheet(String t) {
        return t.startsWith("copiez le commentaire") || t.startsWith("collez le commentaire") || t.contains("le texte apparaît une fois");
    }

    public static boolean isPickerSel(String t) {
        return t.matches(".*\\d+\\s+(élément|element|éléments|elements|photo|photos|image|images|item|items)\\s+(sélectionné|selectionne|sélectionnés|selectionnes|selected).*") || t.contains("élément sélectionné") || t.contains("éléments sélectionnés") || t.matches(".*\\b\\d+\\s+(sélectionné|sélectionnée|sélectionnés|sélectionnées|selected)\\b.*") || t.matches(".*\\b(sélectionné|selected)\\s*:?\\s*\\d+\\b.*") || t.matches(".*\\b\\d+\\s+(sélectionné|selected)\\(s\\).*");
    }

    public static boolean isPickerPreview(String t) {
        return t.equals("prévisualiser") || t.equals("previsualiser") || t.equals("aperçu") || t.equals("apercu") || t.equals("preview") || t.equals("prévisualisation");
    }

    public static int chooseOk(float[] cy, float prevCy, float H) {
        int best = -1;
        if (!Float.isNaN(prevCy)) {
            float bd = Float.MAX_VALUE;
            for (int i = 0; i < cy.length; i++) {
                float d = Math.abs(cy[i] - prevCy);
                if (d <= Math.max(120.0f, 0.06f * H) && d < bd) {
                    bd = d;
                    best = i;
                }
            }
            if (best >= 0) {
                return best;
            }
        }
        for (int i2 = 0; i2 < cy.length; i2++) {
            if (cy[i2] < 0.5f * H) {
                return i2;
            }
        }
        for (int i3 = 0; i3 < cy.length; i3++) {
            if (best < 0 || cy[i3] > cy[best]) {
                best = i3;
            }
        }
        return best;
    }

    public static boolean isOkBtn(String t) {
        return t.equals("ok") || t.equals("terminé") || t.equals("termine") || t.equals("done") || t.equals("ajouter") || t.equals("sélectionner") || t.equals("select") || t.equals("add") || t.equals("choisir") || t.equals("choose") || t.equals("valider") || t.equals("confirmer") || t.equals("confirm") || t.equals("ouvrir") || t.equals("open") || t.equals("terminer") || t.equals("sélectionner (1)") || t.equals("ajouter (1)") || t.equals("ok (1)") || t.equals("done (1)");
    }

    public static long parseShotStamp(String t) {
        if (t == null) {
            return -1L;
        }
        Matcher m = Pattern.compile("(20\\d{2})[-_.]?(\\d{2})[-_.]?(\\d{2})[-_ .tT]?(\\d{2})[-_.:]?(\\d{2})[-_.:]?(\\d{2})").matcher(t);
        if ((!t.contains("screenshot") && !t.contains("capture") && !t.contains("screen") && !t.contains("img") && !t.contains("image")) || !m.find()) {
            return -1L;
        }
        try {
            int mo = Integer.parseInt(m.group(2));
            int d = Integer.parseInt(m.group(3));
            int h = Integer.parseInt(m.group(4));
            int mi = Integer.parseInt(m.group(5));
            int sc = Integer.parseInt(m.group(6));
            if (mo >= 1 && mo <= 12 && d >= 1 && d <= 31 && h <= 23 && mi <= 59 && sc <= 59) {
                Calendar c = Calendar.getInstance();
                c.clear();
                c.set(Integer.parseInt(m.group(1)), mo - 1, d, h, mi, sc);
                return c.getTimeInMillis();
            }
            return -1L;
        } catch (Throwable th) {
            return -1L;
        }
    }

    public static boolean isCameraTile(String t) {
        return t.contains("caméra") || t.contains("camera") || t.contains("appareil photo") || t.contains("parcourir") || t.contains("browse");
    }

    public static boolean isPickerPkg(String p) {
        if (p == null) {
            return false;
        }
        return p.contains("providers.media") || p.contains("documentsui") || p.contains("photopicker") || p.contains("gallery") || p.contains("picker") || p.equals("com.google.android.apps.photos") || p.contains("mediastore") || p.contains(".photos") || p.contains("filemanager") || p.contains("myfiles");
    }

    public static double rewardOf(String t) {
        if (t == null) {
            return -1.0d;
        }
        String x = t.replace((char) 160, ' ').replace((char) 8239, ' ').trim();
        if (!x.matches("^\\+?\\s*[€$]\\s*\\d+([.,]\\d+)?$") && !x.matches("^\\+?\\d+([.,]\\d+)?\\s*[€$]$")) {
            return -1.0d;
        }
        String n = x.replaceAll("[^0-9.,]", "").replace(',', '.');
        try {
            return Double.parseDouble(n);
        } catch (Throwable th) {
            return -1.0d;
        }
    }

    public static boolean isOtherNetwork(String t) {
        if (t == null || t.isEmpty() || t.contains("instagram")) {
            return false;
        }
        if (("tt".equals(net) || "all".equals(net)) && t.contains("tiktok")) {
            return false;
        }
        if (netX && (t.contains("twitter") || isXTitle(t))) {
            return false;
        }
        if (netFb && t.contains("facebook")) {
            return false;
        }
        return t.matches(new StringBuilder().append("^").append("(tiktok|tik tok|youtube|facebook|twitter|telegram|snapchat|threads|spotify|pinterest|linkedin|twitch|discord|reddit|whatsapp|kick|vk|vkontakte|likee|kwai|soundcloud|deezer|max)").append("$").toString()) || t.matches(new StringBuilder().append("^.{0,40}\\b(sur|on|pour)\\s+").append("(tiktok|tik tok|youtube|facebook|twitter|telegram|snapchat|threads|spotify|pinterest|linkedin|twitch|discord|reddit|whatsapp|kick|vk|vkontakte|likee|kwai|soundcloud|deezer|max)").append("\\b.*$").toString());
    }

    public static boolean isOtherNetLink(String t) {
        if (t == null || t.length() > 120 || t.contains("instagram.com")) {
            return false;
        }
        if (("tt".equals(net) || "all".equals(net)) && t.contains("tiktok.com")) {
            return false;
        }
        if (netX && t.matches(X_LINK)) {
            return false;
        }
        if (netFb && t.matches(FB_LINK)) {
            return false;
        }
        return t.matches(".*(^|[^a-z0-9])(tiktok\\.com|youtube\\.com|youtu\\.be|facebook\\.com|fb\\.com|fb\\.watch|twitter\\.com|x\\.com|t\\.me|snapchat\\.com|threads\\.net|spotify\\.com|pinterest\\.[a-z]+|linkedin\\.com|twitch\\.tv|discord\\.(gg|com)|telegram\\.(me|org)|reddit\\.com|vk\\.com|kick\\.com|wa\\.me|whatsapp\\.com|max\\.ru)/.*");
    }

    public static boolean isStart(String t) {
        if (t.length() > 30) {
            return false;
        }
        if (t.startsWith("commencer")) {
            return true;
        }
        return (t.startsWith("début") && !t.startsWith("débuté") && t.contains("·")) || (t.startsWith("debut") && !t.startsWith("debute") && t.contains("·")) || t.startsWith("start ·") || t.equals("start") || t.equals("start task");
    }

    public static boolean isBareStart(String t) {
        return t.equals("début") || t.equals("debut");
    }

    public static boolean isTaskRow(String t) {
        return rowKind(t) != 0;
    }

    public static boolean isLinkText(String t) {
        if (t.length() > 80) {
            return false;
        }
        if (t.contains("instagram.com/") || t.contains("tiktok.com/")) {
            return true;
        }
        if (netX && t.matches(X_LINK)) {
            return true;
        }
        return netFb && t.matches(FB_LINK);
    }

    public static boolean isUnknownSheetText(String t) {
        return t.startsWith("enregistrer ou partager") || t.startsWith("copie le texte") || t.startsWith("publie l'image");
    }

    public static boolean isHistoryMarker(String t) {
        return t.equals("approuvées") || t.equals("refusées") || t.startsWith("gagné :") || t.startsWith("gagné:") || t.equals("7 derniers jours") || t.equals("30 derniers jours") || t.equals("payée") || t.equals("rejetée") || t.equals("toutes les tâches") || t.equals("depuis le début");
    }

    public static boolean isTasksTab(String t) {
        return t.equals("tâches") || t.equals("taches");
    }

    public static boolean isBrokenLink(String t) {
        return t.startsWith("le lien ne marche pas") || t.startsWith("le lien ne fonctionne pas");
    }

    public static boolean isCancelTask(String t) {
        if (t.endsWith("?") || t.length() > 40) {
            return false;
        }
        return t.startsWith("annuler la tâche") || t.startsWith("annuler la tache") || t.startsWith("annuler cette tâche") || t.startsWith("annuler cette tache") || t.equals("annuler tâche") || t.equals("annuler tache") || t.startsWith("cancel task") || t.startsWith("cancel the task") || t.startsWith("cancel this task");
    }

    public static boolean isCopy(String t) {
        return t.equals("copier") || t.startsWith("copier le lien") || t.equals("copy");
    }

    public static boolean isTurboMarker(String t) {
        return isUnknownSheetText(t) || isProofText(t) || isNext(t) || isVerify(t) || isStart(t) || isTaskRow(t) || isBrokenLink(t) || isConfirmCancel(t) || isConfirmReport(t) || isKeep(t) || isCancelTask(t) || t.startsWith("liker sur instagram") || t.equals("ouvertes") || t.startsWith("c'est noté") || t.startsWith("tous les réseaux");
    }

    public static boolean isFollowBtn(String t) {
        return t.equals("suivre") || t.equals("follow") || t.equals("suivre en retour") || t.equals("follow back") || t.equals("s'abonner") || t.equals("s’abonner") || t.equals("seguir") || t.equals("seguir también") || t.equals("seguir tambien") || t.equals("seguir de volta") || t.equals("segui") || t.equals("folgen") || t.equals("zurückfolgen") || t.equals("подписаться") || t.equals("takip et") || t.equals("ikuti");
    }

    public static boolean isSubscribeWord(String t) {
        return t.equals("s'abonner") || t.equals("s’abonner");
    }

    public static boolean isIgSubPage(String t) {
        return t.startsWith("abonnement à ") || t.startsWith("abonnement a ") || t.contains("essai gratuit pendant") || t.equals("contenu exclusif") || t.startsWith("avantages d'abonn") || t.startsWith("avantages d’abonn") || t.startsWith("canal social pour abonn") || t.startsWith("canal de diffusion pour abonn") || t.startsWith("badge d'abonn") || t.contains("réclamant un essai gratuit") || t.contains("reclamant un essai gratuit") || t.startsWith("subscribe to ") || t.contains("free trial for") || t.equals("exclusive content") || t.startsWith("subscriber benefits");
    }

    public static boolean isIgSubError(String t) {
        return t.startsWith("une erreur s'est produite") || t.startsWith("une erreur s’est produite") || t.contains("connexion à google play") || t.contains("connexion a google play") || t.startsWith("code d'erreur") || t.startsWith("something went wrong") || t.contains("google play");
    }

    public static boolean isFollowedText(String t) {
        return t.equals("suivi(e)") || t.equals("suivi") || t.equals("abonné(e)") || t.equals("abonné") || t.equals("following") || t.equals("demande envoyée") || t.equals("demandé") || t.equals("requested") || t.equals("suivi(e) ˅") || t.equals("siguiendo") || t.equals("seguindo") || t.equals("segui già") || t.equals("gefolgt") || t.equals("abonniert") || t.equals("angefragt") || t.equals("solicitado") || t.equals("вы подписаны") || t.equals("запрос отправлен") || t.equals("takip ediliyor") || t.equals("mengikuti");
    }

    public static boolean isActionBlocked(String t) {
        return t.contains("action bloquée") || t.contains("action blocked") || t.contains("réessayer plus tard") || t.contains("try again later") || t.contains("nous limitons certaines activit") || t.contains("we restrict certain activity") || t.contains("temporarily blocked") || t.contains("bloqué temporairement");
    }

    public static boolean isUnavailable(String t) {
        return t.contains("cette page n'est pas disponible") || t.contains("page isn't available") || t.contains("utilisateur introuvable") || t.contains("user not found") || t.contains("le lien sur lequel vous avez cliqué") || t.contains("compte introuvable") || t.contains("couldn't find this account") || t.contains("cette vidéo n'est pas disponible") || t.contains("video currently unavailable");
    }

    public static String clip(CharSequence cs, int max) {
        if (cs == null) {
            return "";
        }
        String s = cs.toString().replace('\n', ' ').replace('\r', ' ').replace('\"', '\'');
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }

    public static String simpleName(String cls) {
        if (cls == null) {
            return "?";
        }
        int i = cls.lastIndexOf(46);
        return i >= 0 ? cls.substring(i + 1) : cls;
    }

    public static boolean isSheetText(String t) {
        return t.startsWith("en cours") || t.equals("récompense") || t.startsWith("confirme ton") || t.startsWith("ouvre le") || t.startsWith("ouvre la") || t.startsWith("envoi") || t.contains("pas de capture") || t.startsWith("depuis le compte") || t.equals("places restantes") || t.startsWith("commencée") || t.startsWith("c'est noté") || t.startsWith("annuler cette") || t.startsWith("le lien n'ouvre pas") || t.equals("compte") || isProofText(t);
    }

    public static boolean isPrSheetText(String t) {
        return t.equals("récompense") || t.startsWith("confirme ton") || t.startsWith("ouvre le") || t.startsWith("ouvre la") || t.startsWith("envoi") || t.contains("pas de capture") || t.startsWith("depuis le compte") || t.equals("places restantes") || t.startsWith("commencée") || t.startsWith("annuler cette") || t.startsWith("le lien n'ouvre pas") || t.equals("compte") || t.startsWith("ouvrez le profil") || t.startsWith("confirmez votre") || t.startsWith("nous vérifions") || t.startsWith("nous le vérifions") || t.contains("aucune capture") || t.equals("débuté") || t.equals("debuté") || t.startsWith("la vérification prend") || t.startsWith("la récompense est ajoutée") || isProofText(t) || isHaveTaken(t) || isOtherRunning(t) || isPrCommentSheet(t);
    }

    public static boolean isTurboRow(String t) {
        return (rowKind(t) == 0 || t.contains("@")) ? false : true;
    }

    public static boolean isTurboOnly(String t) {
        return isUnknownSheetText(t) || isTurboRow(t) || t.startsWith("c'est noté") || t.startsWith("confirme ton") || t.contains("abonne-toi") || t.contains("like-la") || t.startsWith("le lien ne marche pas") || t.equals("ouvertes") || t.equals("acheter") || t.equals("tous les types") || t.startsWith("meilleure récompense") || t.matches(".*\\d[\\s  ]*restantes.*") || t.equals("déconnexion") || t.equals("top membres") || t.startsWith("inviter des membres") || t.contains("turboabonnes.com");
    }

    public static boolean isPrOnly(String t) {
        return isPrRowTitle(t) || isPrPlaces(t) || t.startsWith("le lien ne fonctionne pas") || t.startsWith("ouvrez le profil") || t.startsWith("confirmez votre") || t.startsWith("nous vérifions") || t.startsWith("nous le vérifions") || t.startsWith("la récompense est ajoutée") || t.equals("les mieux payées") || t.matches(".*\\d+ tâches sur \\d+ réseaux.*") || t.contains("tâches · @") || t.contains("taches · @") || t.startsWith("se déconnecter") || t.equals("parrainage") || t.equals("classement") || t.startsWith("pr.social");
    }

    public static boolean isSharedMarker(String t) {
        return isNext(t) || isVerify(t) || isStart(t) || isCancelTask(t) || isConfirmCancel(t) || isConfirmReport(t) || isKeep(t) || isProofText(t) || isNoTasks(t) || isPrRunningBanner(t) || t.equals("portefeuille") || t.equals("mes tâches") || t.equals("mes taches") || t.equals("récompense") || t.equals("places restantes") || t.startsWith("tous les réseaux") || isContinue(t);
    }

    public static boolean isTurboListHead(String t) {
        return t.startsWith("tous les réseaux") || t.equals("tous les types") || t.startsWith("meilleure récompense") || t.startsWith("disponible maintenant") || t.equals("lier un compte");
    }

    public static boolean isTurboListExtra(String t) {
        return t.startsWith("limite horaire") || t.startsWith("touche pour en profiter") || t.matches("(·\\s*)?\\d+\\s+tâches?") || t.startsWith("aucune tâche pour le moment");
    }

    public static boolean isRetryBtn(String t) {
        return t.equals("réessayer") || t.equals("reessayer") || t.equals("retry") || t.startsWith("afficher d'autres");
    }

    public static String prChipNet(String t) {
        if (t == null || t.isEmpty() || t.length() > 26 || t.contains("@") || t.contains(" sur ") || t.contains("place") || t.contains("tâche") || t.contains("tache") || t.contains("réseaux") || t.contains("abonnement") || t.contains("aime") || t.contains("commenter") || t.contains("·")) {
            return "";
        }
        String w = t.trim();
        int sp = w.indexOf(32);
        String first = sp < 0 ? w : w.substring(0, sp);
        String rest = sp < 0 ? "" : w.substring(sp + 1).trim();
        if (!rest.isEmpty() && !rest.matches("[0-9 ., +]*") && (!first.equals("x") || !rest.startsWith("(twitter)"))) {
            return "";
        }
        if (first.equals("tous")) {
            return "tous";
        }
        if (first.equals("instagram")) {
            return "ig";
        }
        if (first.equals("tiktok")) {
            return "tt";
        }
        return (first.equals("x") || first.equals("twitter")) ? "x" : "";
    }

    public static int stampMinutes(String t) {
        if (t == null || t.length() > 70) {
            return -1;
        }
        Matcher m = Pattern.compile("^(\\d{1,2}):(\\d{2})\\s*(am|pm)?\\s*[•·]").matcher(t.trim());
        if (!m.find()) {
            return -1;
        }
        int h = Integer.parseInt(m.group(1));
        int mi = Integer.parseInt(m.group(2));
        if (h > 23 || mi > 59) {
            return -1;
        }
        String ap = m.group(3);
        if (ap != null) {
            if (h < 1 || h > 12) {
                return -1;
            }
            if (ap.equals("pm") && h < 12) {
                h += 12;
            }
            if (ap.equals("am") && h == 12) {
                h = 0;
            }
        }
        return (h * 60) + mi;
    }

    public static int stampDay(String t) {
        int d;
        if (t == null) {
            return -1;
        }
        Matcher m = Pattern.compile("[•·]\\s*(\\d{1,2})\\s+[^\\d\\s]").matcher(t);
        if (m.find() && (d = Integer.parseInt(m.group(1))) >= 1 && d <= 31) {
            return d;
        }
        return -1;
    }

    public static boolean stampIsNow(String t, int nowMin, int nowDay, int maxDiff) {
        int sm = stampMinutes(t);
        if (sm < 0) {
            return false;
        }
        int d = Math.abs(sm - nowMin);
        if (Math.min(d, 1440 - d) > maxDiff) {
            return false;
        }
        int day = stampDay(t);
        if (day > 0 && nowDay > 0 && day != nowDay && Math.abs(sm - nowMin) <= 720) {
            return false;
        }
        return true;
    }

    public static boolean isPageInfo(String t) {
        return t.matches("\\d+\\s*[–—-]\\s*\\d+\\s+sur\\s+\\d+.*");
    }

    public static int[] pageNumbers(String t) {
        Matcher m = Pattern.compile("(\\d+)\\s*[–—-]\\s*(\\d+)\\s+sur\\s+(\\d+)").matcher(t == null ? "" : t);
        if (!m.find()) {
            return null;
        }
        try {
            return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isLastPage(String t) {
        int[] n = pageNumbers(t);
        return n != null && n[1] >= n[2];
    }

    public static boolean isNextArrowText(String t) {
        if (t == null) {
            return false;
        }
        return t.equals("suivant") || t.equals("suivante") || t.equals("next") || t.equals(">") || t.equals("›") || t.equals("»") || t.equals("→") || t.equals("▶") || t.equals("❯") || t.startsWith("page suivante") || t.startsWith("next page") || t.equals("chevron_right") || t.equals("chevron right") || t.equals("arrow_forward") || t.equals("navigate_next") || t.equals("keyboard_arrow_right") || t.equals("arrow_forward_ios") || t.equals("expand_more_right");
    }

    public static boolean isPrevArrowText(String t) {
        if (t == null) {
            return false;
        }
        return t.equals("précédent") || t.equals("precedent") || t.equals("précédente") || t.equals("previous") || t.equals("prev") || t.equals("<") || t.equals("‹") || t.equals("«") || t.equals("←") || t.equals("◀") || t.equals("❮") || t.startsWith("page précédente") || t.startsWith("page precedente") || t.startsWith("previous page") || t.equals("chevron_left") || t.equals("chevron left") || t.equals("arrow_back") || t.equals("navigate_before") || t.equals("keyboard_arrow_left") || t.equals("arrow_back_ios");
    }

    public static boolean isLogout(String t) {
        return t.equals("déconnexion") || t.startsWith("se déconnecter") || t.equals("logout") || t.equals("log out") || t.equals("sign out");
    }

    public static boolean isTabSwitcher(String t) {
        return t.contains("rechercher dans vos onglets") || t.startsWith("fermer l'onglet") || t.startsWith("close tab") || t.contains("search your tabs");
    }

    public static boolean isOpenIgBtn(String t) {
        return t.equals("ouvrir instagram") || t.equals("ouvrir l'application") || t.equals("open instagram") || t.equals("open app") || t.equals("ouvrir l’application");
    }

    public static boolean isKnownBrowser(String p) {
        if (p == null) {
            return false;
        }
        return p.equals("com.android.chrome") || p.startsWith("com.chrome.") || p.equals("com.google.android.apps.chrome") || p.equals("com.sec.android.app.sbrowser") || p.startsWith("org.mozilla.") || p.startsWith("com.brave.") || p.equals("com.microsoft.emmx") || p.startsWith("com.opera.") || p.equals("com.kiwibrowser.browser") || p.equals("com.vivaldi.browser") || p.equals("com.duckduckgo.mobile.android");
    }

    public static boolean isTabButtonDesc(String t) {
        return (t.contains("onglet") && (t.startsWith("changer") || t.startsWith("passer") || t.startsWith("basculer") || t.contains("ouvert") || t.matches(".*\\d+.*"))) || t.contains("switch or close tabs") || t.contains("tabs open");
    }

    public static int prSheetState(String[] t, int[] cy, float k) {
        int rec = -1;
        int cmp = -1;
        for (int i = 0; i < t.length; i++) {
            if (t[i].equals("récompense") && rec < 0) {
                rec = i;
            } else if (t[i].equals("compte") && cmp < 0) {
                cmp = i;
            }
        }
        if (rec < 0 || cmp < 0 || Math.abs(cy[cmp] - cy[rec]) > 40) {
            return 0;
        }
        boolean titleLike = false;
        for (int i2 = 0; i2 < t.length; i2++) {
            if (i2 != rec && !t[i2].isEmpty()) {
                int dy = cy[rec] - cy[i2];
                if (dy >= 80.0f * k && dy <= 260.0f * k) {
                    String x = t[i2];
                    if (x.length() >= 6 && !x.startsWith("@") && !x.startsWith("en ") && !x.equals("récompense") && !x.equals("compte") && !x.startsWith("places") && !x.startsWith("début")) {
                        if (isPrRowTitle(x)) {
                            return 1;
                        }
                        if (x.contains(" sur ") || x.contains(" on ")) {
                            titleLike = true;
                        }
                    }
                }
            }
        }
        return titleLike ? 2 : 1;
    }

    public static int prRowKind(String t) {
        if (isXLikeTitle(t) || t.startsWith("j'aime sur") || t.startsWith("aimez") || t.startsWith("like on")) {
            return 2;
        }
        return 1;
    }

    public static boolean isPrRowTitle(String t) {
        return t.startsWith("abonnement sur instagram") || t.startsWith("j'aime sur instagram") || t.startsWith("suivez-nous sur instagram") || t.startsWith("suivez nous sur instagram") || t.startsWith("suivez sur instagram") || t.startsWith("abonnez-vous sur instagram") || t.startsWith("aimez sur instagram") || t.startsWith("aimez-nous sur instagram") || t.startsWith("follow us on instagram") || t.startsWith("follow on instagram") || t.startsWith("like on instagram") || t.startsWith("subscription on instagram") || t.startsWith("abonnement sur tiktok") || t.startsWith("j'aime sur tiktok") || t.startsWith("suivez-nous sur tiktok") || t.startsWith("follow on tiktok") || t.startsWith("like on tiktok") || t.startsWith("follow us on tiktok") || isXTitle(t);
    }

    public static boolean isPrPlaces(String t) {
        return t.matches(".*places\\s*:\\s*\\d.*") || t.matches(".*\\d[\\s \\u202f]*restants?(?!e).*") || t.matches(".*\\d[\\s \\u202f]*(left|remaining).*");
    }

    public static boolean isContinue(String t) {
        return t.equals("continuer") || t.equals("continuer →");
    }

    public static boolean isPrRunningBanner(String t) {
        return t.startsWith("tâche en cours") || t.startsWith("tache en cours");
    }

    public static boolean isPrHandle(String t) {
        return t.matches("@[a-z0-9_.]{1,30}");
    }

    public static String prHandleOf(String t) {
        char c;
        if (t == null || t.length() < 2 || t.charAt(0) != '@') {
            return "";
        }
        int i = 1;
        while (i < t.length() && i <= 30 && (((c = t.charAt(i)) >= 'a' && c <= 'z') || ((c >= '0' && c <= '9') || c == '_' || c == '.'))) {
            i++;
        }
        String h = t.substring(1, i);
        while (h.endsWith(".")) {
            h = h.substring(0, h.length() - 1);
        }
        return h;
    }

    public static String prOwnHandle(String t) {
        int a;
        int k = t.indexOf("tâches ·");
        if (k < 0) {
            k = t.indexOf("taches ·");
        }
        return (k >= 0 && (a = t.indexOf(64, k)) >= 0) ? prHandleOf(t.substring(a)) : "";
    }

    public static boolean isPrListHead(String t) {
        return t.contains("tâches ·") || t.contains("taches ·") || t.equals("tri") || t.equals("type") || t.equals("les mieux payées") || t.startsWith("tri ") || t.startsWith("type ");
    }

    public static boolean isPrMarker(String t) {
        return isPrRowTitle(t) || isNext(t) || isVerify(t) || isStart(t) || isPrRunningBanner(t) || t.contains("tâches ·") || t.contains("taches ·") || t.equals("portefeuille") || t.equals("mes tâches") || t.equals("mes taches") || t.equals("récompense") || t.equals("places restantes") || t.startsWith("nous vérifions nous-mêmes") || t.startsWith("en vérification") || t.startsWith("ouvrez le profil") || t.startsWith("confirmez votre") || isBrokenLink(t) || isCancelTask(t) || isConfirmCancel(t) || isConfirmReport(t) || isKeep(t);
    }

    public static String sigText(String t) {
        StringBuilder b = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            b.append((c < '0' || c > '9') ? c : '#');
        }
        return b.toString();
    }
}
