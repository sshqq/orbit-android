package org.telegram.owpengram;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LoginActivity;

/** Prepares an account slot for Orbit and opens the login screen. */
public class OrbitLogin {

    // The login screen works without the answer: it only decides between a phone and an email field.
    private static final long CONFIG_TIMEOUT_MS = 4000;

    /** Opens the login screen for a free account slot. */
    public static void open(BaseFragment fragment, int account) {
        prepare(fragment, account, emailSignupEnabled -> {
            // LoginActivity(n) later calls switchToAccount(n), which does nothing for the selected account.
            final LoginActivity login = account != UserConfig.selectedAccount ? new LoginActivity(account) : new LoginActivity();
            fragment.presentFragment(login.setEmailSignupEnabled(emailSignupEnabled));
        });
    }

    /** Applies the server with fresh keys and asks it how users sign up. Always answers on the UI thread. */
    public static void prepare(BaseFragment fragment, int account, Utilities.Callback<Boolean> whenReady) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        if (!UserConfig.getInstance(account).isClientActivated()) {
            OwpengramServers.applyToAccount(account, true);
        }
        ConnectionsManager.getInstance(account).resumeNetworkMaybe();

        final AlertDialog progress = new AlertDialog(fragment.getParentActivity(), AlertDialog.ALERT_TYPE_SPINNER);
        progress.setCanCancel(false);
        progress.showDelayed(300);

        final boolean[] done = new boolean[1];
        final Utilities.Callback<Boolean> finish = emailSignupEnabled -> {
            if (done[0]) {
                return;
            }
            done[0] = true;
            try {
                progress.dismiss();
            } catch (Exception ignore) {}
            if (fragment.getParentActivity() != null) {
                whenReady.run(emailSignupEnabled);
            }
        };
        AndroidUtilities.runOnUIThread(() -> finish.run(false), CONFIG_TIMEOUT_MS);

        // MessagesController.loadAppConfig() does not work before login, so this is a separate request.
        final TLRPC.TL_help_getAppConfig req = new TLRPC.TL_help_getAppConfig();
        req.hash = 0;
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
            final boolean emailSignupEnabled = isEmailSignupEnabled(response);
            AndroidUtilities.runOnUIThread(() -> finish.run(emailSignupEnabled));
        }, ConnectionsManager.RequestFlagWithoutLogin | ConnectionsManager.RequestFlagEnableUnauthorized | ConnectionsManager.RequestFlagFailOnServerErrors);
    }

    private static boolean isEmailSignupEnabled(Object response) {
        if (!(response instanceof TLRPC.TL_help_appConfig)) {
            return false;
        }
        final TLRPC.JSONValue config = ((TLRPC.TL_help_appConfig) response).config;
        if (!(config instanceof TLRPC.TL_jsonObject)) {
            return false;
        }
        for (TLRPC.TL_jsonObjectValue entry : ((TLRPC.TL_jsonObject) config).value) {
            if ("email_signup_enabled".equals(entry.key) && entry.value instanceof TLRPC.TL_jsonBool) {
                return ((TLRPC.TL_jsonBool) entry.value).value;
            }
        }
        return false;
    }
}
