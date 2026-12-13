package org.telegram.owpengram;

import android.net.Uri;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;

import java.util.Locale;

/**
 * The app talks to one server only: Orbit. The address and the RSA key are compiled in and are
 * never read from the network, from links or from preferences.
 */
public class OwpengramServers {

    private static final String HOST = "162.35.161.106";
    private static final int PORT = 2398;
    private static final int MAIN_DC_ID = 2;

    private static final String RSA_KEY =
        "-----BEGIN RSA PUBLIC KEY-----\n" +
        "MIIBCgKCAQEAt13t9FJGJL+Olnv7/KPMvpNwMmV99HITIglVLbpvWH1Hc0UiyK/C\n" +
        "j0PIGPq4QQJwedZ1UtEIhYg+TCjomGhXm1A8ZPsU+y2LvJfd1RTFDcHOXswF+rIN\n" +
        "lolk33qFPaeADT0mE1nHgHY/68FqLSTgABu+o0D8CGBXa1npywYYOAC4wg/cKLG0\n" +
        "QM4RP83fwVvrdL7ThmREnLP283oG5V7JCN0TdQQWor2a1X9h0/t8vucP8mUyOysQ\n" +
        "Ml5AVleS4flsILU9JOeJtMl43gZzrm9hUaJbYOCcwrQRxZweMUovoIZnwSjPKekj\n" +
        "85+zhg9RJJi6eZLOceva+kxqIgzEsMsBmQIDAQAB\n" +
        "-----END RSA PUBLIC KEY-----";

    /** Host of public links: https://getorbit.click/username and so on. */
    public static final String LINK_HOST = "getorbit.click";
    public static final String SITE_URL = "https://getorbit.click";
    public static final String GET_NUMBER_URL = "https://t.me/orbit_login_bot";

    /** Stable key of the per-server local state (emoji, photo caches). Must not change. */
    private static final String SCOPE_KEY = "orbit";

    /**
     * Points the account at Orbit. resetKeys drops the auth keys and is only for a slot without an
     * authorized user; false keeps the existing session.
     */
    public static void applyToAccount(int account, boolean resetKeys) {
        // Fingerprint 0: the native layer calculates it from the key.
        ConnectionsManager.native_applyServerConfig(account, HOST, PORT, false, MAIN_DC_ID, RSA_KEY, 0, resetKeys);
    }

    public static String serverScopeKeyForAccount(int account) {
        return SCOPE_KEY;
    }

    /** Premium, Stars and Business are shown only when the server does not block them in its app config. */
    public static boolean serverSupportsPremium(int account) {
        final MessagesController controller = MessagesController.getInstance(account);
        return !controller.premiumLocked || !controller.starsLocked;
    }

    /** The server signs users up by email instead of a phone number (email_signup_enabled in app config). */
    public static boolean serverHasEmailSignup(int account) {
        return MessagesController.getInstance(account).emailSignupEnabled;
    }

    /** First unused account slot, or -1 if all are taken. */
    public static int firstFreeAccountSlot() {
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            if (!UserConfig.getInstance(a).isClientActivated()) {
                return a;
            }
        }
        return -1;
    }

    /** True when links on this host open inside the app. */
    public static boolean isOrbitHost(String host) {
        if (TextUtils.isEmpty(host)) {
            return false;
        }
        host = host.toLowerCase(Locale.US);
        if (host.equals(LINK_HOST) || host.equals("www." + LINK_HOST) || host.equals(HOST)) {
            return true;
        }
        final String prefix = MessagesController.getInstance(UserConfig.selectedAccount).linkPrefix;
        return !TextUtils.isEmpty(prefix) && !isTelegramHost(prefix) && host.equalsIgnoreCase(prefix);
    }

    /** Links of the Telegram network: they always open outside the app. */
    public static boolean isTelegramHost(String host) {
        if (TextUtils.isEmpty(host)) {
            return false;
        }
        host = host.toLowerCase(Locale.US);
        return host.equals("t.me") || host.endsWith(".t.me") || host.equals("telegram.me") || host.equals("telegram.dog");
    }

    /** Rewrites any Orbit host to LINK_HOST, so that link parsers have to know only one. */
    public static Uri normalizeLink(Uri uri) {
        if (uri == null || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            return uri;
        }
        final String host = AndroidUtilities.getHostAuthority(uri);
        if (host == null || host.equalsIgnoreCase(LINK_HOST) || !isOrbitHost(host)) {
            return uri;
        }
        return uri.buildUpon().scheme("https").encodedAuthority(LINK_HOST).build();
    }
}
