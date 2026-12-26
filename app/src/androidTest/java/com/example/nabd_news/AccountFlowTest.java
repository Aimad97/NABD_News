package com.example.nabd_news;

import android.content.Intent;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.runner.lifecycle.Stage;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Registration, login and logout, as the user does them. */
@RunWith(AndroidJUnit4.class)
public class AccountFlowTest extends AppTestCase {

    private static final String PASSWORD = "secret123";
    private static final String REGISTER = "/api/v1/auth/register";
    private static final String LOGIN = "/api/v1/auth/login";
    private static final String TOKEN = "{\"access_token\":\"jwt-from-server\",\"token_type\":\"bearer\"}";
    private static final String CREDENTIALS = "{\"email\":\"test@example.com\",\"password\":\"secret123\"}";

    @Test
    public void registerThenLogInThenLogOut() {
        server.on(REGISTER, 201, "application/json", TOKEN);
        open(new Intent(context, LoginActivity.class));
        onView(withId(R.id.tvGoToRegister)).perform(click());
        fillRegistration("Test", email, PASSWORD, PASSWORD);
        onView(withId(R.id.btnRegister)).perform(click());

        // Success dialog, whose button leads back to the login screen
        eventually(() -> onView(withText(R.string.dialog_success_title)).check(matches(isDisplayed())));
        onView(withText(R.string.action_go_login)).perform(click());
        assertEquals(CREDENTIALS, server.bodies.get(REGISTER));

        // Wrong password: stays on the login screen, no session
        server.on(LOGIN, 401, "application/json", "{\"detail\":\"Invalid email or password\"}");
        logIn(email, "wrong-password");
        eventually(() -> onView(withText(R.string.error_login_failed)).check(matches(isDisplayed())));
        assertFalse(session.isLoggedIn());

        server.on(LOGIN, 200, "application/json", TOKEN);
        logIn(email, PASSWORD);
        eventually(() -> onView(withId(R.id.tvWelcome)).check(matches(withText(containsString(email)))));
        assertTrue(session.isLoggedIn());
        assertEquals("jwt-from-server", session.getToken());
        assertEquals(CREDENTIALS, server.bodies.get(LOGIN));

        openDrawer();
        onView(withText(R.string.action_logout)).perform(click());

        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isDisplayed())));
        assertFalse(session.isLoggedIn());
        // Back leaves the app: no logged-in screen remains underneath
        assertThrows(NoActivityResumedException.class, Espresso::pressBack);
    }

    @Test
    public void openSessionSkipsTheLoginScreen() {
        openFeedLoggedIn();
        launch(new Intent(context, LoginActivity.class));

        eventually(() -> onView(withId(R.id.tvWelcome)).check(matches(isDisplayed())));
    }

    @Test
    public void feedRequiresASession() {
        launch(new Intent(context, MainActivity.class));

        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isDisplayed())));
    }

    @Test
    public void registrationExplainsWhatIsWrong() {
        server.on(REGISTER, 409, "application/json", "{\"detail\":\"Email already registered\"}");
        open(new Intent(context, RegistreActivity.class));

        expectRegistrationError("", email, PASSWORD, PASSWORD, R.string.error_required);
        expectRegistrationError("new", "not-an-email", PASSWORD, PASSWORD, R.string.error_invalid_email);
        expectRegistrationError("new", "new@example.com", "12345", "12345", R.string.error_short_password);
        expectRegistrationError("new", "new@example.com", PASSWORD, "different", R.string.error_password_mismatch);
        assertFalse("invalid input was sent", server.requested.contains(REGISTER));
        expectRegistrationError("new", email, PASSWORD, PASSWORD, R.string.error_email_taken);
        assertEquals(1, activitiesIn(Stage.RESUMED).size());
    }

    @Test
    public void loginFailsCleanlyWhenTheServerIsDownOrBroken() throws Exception {
        server.on(LOGIN, 500, "text/plain", "Internal Server Error");
        open(new Intent(context, LoginActivity.class));
        logIn(email, PASSWORD);
        eventually(() -> assertTrue(server.requested.contains(LOGIN)));
        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isEnabled())));
        assertFalse(session.isLoggedIn());

        server.close();
        onView(withId(R.id.btnLogin)).perform(click());
        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isEnabled())));
        assertFalse(session.isLoggedIn());
    }

    @Test
    public void sessionOfAPhoneOnlyAccountMustLogInAgain() {
        context.getSharedPreferences("nabd_session", 0).edit()
                .putLong("user_id", 1).putString("username", "aimad").putBoolean("is_logged_in", true).commit();
        launch(new Intent(context, LoginActivity.class));

        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isDisplayed())));
        assertFalse(session.isLoggedIn());
    }

    private void expectRegistrationError(String user, String mail, String password, String confirm, int message) {
        fillRegistration(user, mail, password, confirm);
        onView(withId(R.id.btnRegister)).perform(click());
        eventually(() -> onView(withText(message)).check(matches(isDisplayed())));
    }

    private void fillRegistration(String user, String mail, String password, String confirm) {
        onView(withId(R.id.etUsername)).perform(replaceText(user));
        onView(withId(R.id.etEmail)).perform(replaceText(mail));
        onView(withId(R.id.etPassword)).perform(replaceText(password));
        onView(withId(R.id.etConfirmPassword)).perform(replaceText(confirm));
        Espresso.closeSoftKeyboard();
    }

    private void logIn(String login, String password) {
        onView(withId(R.id.etEmail)).perform(replaceText(login));
        onView(withId(R.id.etPassword)).perform(replaceText(password));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.btnLogin)).perform(click());
    }
}
