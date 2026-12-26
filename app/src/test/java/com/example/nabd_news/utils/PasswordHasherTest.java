package com.example.nabd_news.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordHasherTest {

    // Lowest cost bcrypt accepts: keeps the tests fast
    private final PasswordHasher hasher = new PasswordHasher(4);

    @Test
    public void hashIsBcryptAndDoesNotContainThePassword() {
        String hash = hasher.hash("secret123");

        assertTrue(hash, hash.startsWith("$2a$04$"));
        assertFalse(hash.contains("secret123"));
    }

    @Test
    public void samePasswordGivesDifferentHashes() {
        assertNotEquals(hasher.hash("secret123"), hasher.hash("secret123"));
    }

    @Test
    public void onlyTheOriginalPasswordMatches() {
        String hash = hasher.hash("mot de passe é");

        assertTrue(hasher.matches("mot de passe é", hash));
        assertFalse(hasher.matches("mot de passe e", hash));
        assertFalse(hasher.matches("", hash));
    }

    @Test
    public void defaultCostIsStrongEnough() {
        assertTrue(new PasswordHasher().hash("secret123").startsWith("$2a$12$"));
    }

    @Test
    public void longestAcceptedPasswordIsHashedInFull() {
        String longest = repeat('a', PasswordHasher.MAX_BYTES);

        assertFalse(PasswordHasher.isTooLong(longest));
        assertTrue(hasher.matches(longest, hasher.hash(longest)));
        assertFalse(hasher.matches(longest.substring(1) + "b", hasher.hash(longest)));
    }

    @Test
    public void lengthIsCountedInBytesNotCharacters() {
        assertTrue(PasswordHasher.isTooLong(repeat('a', PasswordHasher.MAX_BYTES + 1)));
        // "é" takes two bytes in UTF-8
        assertTrue(PasswordHasher.isTooLong(repeat('é', PasswordHasher.MAX_BYTES / 2 + 1)));
    }

    @Test
    public void tooLongPasswordNeverMatches() {
        String hash = hasher.hash("secret123");

        assertFalse(hasher.matches(repeat('a', 200), hash));
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(c);
        assertEquals(count, sb.length());
        return sb.toString();
    }
}
