package com.example.nabd_news.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.nabd_news.utils.PasswordHasher;

/**
 * Inscription et connexion sur les comptes locaux (SQLite).
 * Both methods query Room and hash a password: call them through AppExecutors.diskIO().
 */
public class AuthRepository {

    public enum Registration { CREATED, USERNAME_TAKEN, EMAIL_TAKEN }

    private final UserDao users;
    private final PasswordHasher hasher;

    public AuthRepository(Context context) {
        this(AppDatabase.getInstance(context).userDao(), new PasswordHasher());
    }

    public AuthRepository(UserDao users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public Registration register(String username, String email, String password) {
        if (users.usernameExists(username)) {
            return Registration.USERNAME_TAKEN;
        }
        if (users.emailExists(email)) {
            return Registration.EMAIL_TAKEN;
        }
        users.insert(new UserAccount(0, username, email, hasher.hash(password)));
        return Registration.CREATED;
    }

    /**
     * @param login username or e-mail
     * @return the account, or null when the login or the password is wrong
     */
    @Nullable
    public UserAccount login(String login, String password) {
        UserAccount user = users.findByLogin(login);
        return user != null && hasher.matches(password, user.getPasswordHash()) ? user : null;
    }
}
