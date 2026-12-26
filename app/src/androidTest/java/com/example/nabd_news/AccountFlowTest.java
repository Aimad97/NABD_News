package com.example.nabd_news;

import android.content.Intent;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.runner.lifecycle.Stage;

import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.UserAccount;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Registration, login and logout, as the user does them. */
@RunWith(AndroidJUnit4.class)
public class AccountFlowTest extends AppTestCase {

    private static final String PASSWORD = "secret123";

    @Test
    public void registerThenLogInThenLogOut() {
        open(new Intent(context, LoginActivity.class));
        onView(withId(R.id.tvGoToRegister)).perform(click());
        fillRegistration(username, email, PASSWORD, PASSWORD);
        onView(withId(R.id.btnRegister)).perform(click());

        // Success dialog, whose button leads back to the login screen
        eventually(() -> onView(withText(R.string.dialog_success_title)).check(matches(isDisplayed())));
        onView(withText(R.string.action_go_login)).perform(click());
        UserAccount stored = AppDatabase.getInstance(context).userDao().findByLogin(email);
        assertNotEquals(PASSWORD, stored.getPasswordHash());

        // Wrong password: stays on the login screen, no session
        logIn(username, "wrong-password");
        eventually(() -> onView(withText(R.string.error_login_failed)).check(matches(isDisplayed())));
        assertFalse(session.isLoggedIn());

        logIn(email, PASSWORD);
        eventually(() -> onView(withId(R.id.tvWelcome)).check(matches(withText(containsString(username)))));
        assertTrue(session.isLoggedIn());
        assertEquals(stored.getId(), session.getUserId());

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
        AppDatabase.getInstance(context).userDao().insert(new UserAccount(0, username, email, "unused"));
        open(new Intent(context, RegistreActivity.class));

        expectRegistrationError("", email, PASSWORD, PASSWORD, R.string.error_required);
        expectRegistrationError("a@b", email, PASSWORD, PASSWORD, R.string.error_username_at);
        expectRegistrationError("new", "not-an-email", PASSWORD, PASSWORD, R.string.error_invalid_email);
        expectRegistrationError("new", "new@example.com", "12345", "12345", R.string.error_short_password);
        expectRegistrationError("new", "new@example.com", PASSWORD, "different", R.string.error_password_mismatch);
        expectRegistrationError(username, "new@example.com", PASSWORD, PASSWORD, R.string.error_username_taken);
        expectRegistrationError("new", email, PASSWORD, PASSWORD, R.string.error_email_taken);
        assertFalse(AppDatabase.getInstance(context).userDao().usernameExists("new"));
        assertEquals(1, activitiesIn(Stage.RESUMED).size());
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
        onView(withId(R.id.etLogin)).perform(replaceText(login));
        onView(withId(R.id.etPassword)).perform(replaceText(password));
        Espresso.closeSoftKeyboard();
        onView(withId(R.id.btnLogin)).perform(click());
    }
}
