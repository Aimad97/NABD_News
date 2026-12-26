package com.example.nabd_news.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.nabd_news.utils.PasswordHasher;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static com.example.nabd_news.data.AuthRepository.Registration.CREATED;
import static com.example.nabd_news.data.AuthRepository.Registration.EMAIL_TAKEN;
import static com.example.nabd_news.data.AuthRepository.Registration.USERNAME_TAKEN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Accounts on a real SQLite database, kept in memory. */
@RunWith(AndroidJUnit4.class)
public class AuthRepositoryTest {

    private AppDatabase database;
    private UserDao users;
    private AuthRepository accounts;

    @Before
    public void openDatabase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).build();
        users = database.userDao();
        accounts = new AuthRepository(users, new PasswordHasher(4));
        assertEquals(CREATED, accounts.register("Aimad", "aimad@example.com", "secret123"));
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void registeredAccountIsStoredWithAHashedPassword() {
        UserAccount stored = users.findByLogin("Aimad");

        assertTrue(stored.getId() > 0);
        assertEquals("aimad@example.com", stored.getEmail());
        assertTrue(stored.getPasswordHash().startsWith("$2a$"));
        assertEquals(stored.getUsername(), users.findById(stored.getId()).getUsername());
    }

    @Test
    public void logsInWithUsernameOrEmailIgnoringCase() {
        assertNotNull(accounts.login("Aimad", "secret123"));
        assertNotNull(accounts.login("aimad@example.com", "secret123"));
        assertNotNull(accounts.login("AIMAD", "secret123"));
        assertNotNull(accounts.login("Aimad@Example.com", "secret123"));
    }

    @Test
    public void refusesWrongPasswordAndUnknownAccount() {
        assertNull(accounts.login("Aimad", "Secret123"));
        assertNull(accounts.login("Aimad", ""));
        assertNull(accounts.login("nobody", "secret123"));
        assertNull(accounts.login("' OR '1'='1", "secret123"));
    }

    @Test
    public void usernameAndEmailAreUnique() {
        assertEquals(USERNAME_TAKEN, accounts.register("aimad", "other@example.com", "secret123"));
        assertEquals(EMAIL_TAKEN, accounts.register("other", "AIMAD@example.com", "secret123"));
        assertEquals(CREATED, accounts.register("other", "other@example.com", "secret123"));
    }

    @Test
    public void theDatabaseItselfRefusesDuplicates() {
        assertThrows(SQLiteConstraintException.class,
                () -> users.insert(new UserAccount(0, "AIMAD", "new@example.com", "hash")));
        assertThrows(SQLiteConstraintException.class,
                () -> users.insert(new UserAccount(0, "new", "AIMAD@example.com", "hash")));
    }
}
