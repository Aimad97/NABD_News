package com.example.nabd_news.utils;

import java.nio.charset.StandardCharsets;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Hachage des mots de passe avec bcrypt : seul le résultat (sel compris) est enregistré
 * dans la base. Volontairement lent, donc à appeler hors du thread UI.
 */
public class PasswordHasher {

    /** bcrypt ignores what comes after this many bytes, so longer passwords are refused. */
    public static final int MAX_BYTES = 71;

    private static final int DEFAULT_COST = 12;

    private final int cost;

    public PasswordHasher() {
        this(DEFAULT_COST);
    }

    public PasswordHasher(int cost) {
        this.cost = cost;
    }

    public String hash(String password) {
        return BCrypt.withDefaults().hashToString(cost, password.toCharArray());
    }

    public boolean matches(String password, String hash) {
        return !isTooLong(password)
                && BCrypt.verifyer().verify(password.toCharArray(), hash).verified;
    }

    public static boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES;
    }
}
