package com.example.nabd_news.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Compte utilisateur enregistré localement (Room / SQLite).
 * Username and e-mail are both unique, ignoring case.
 */
@Entity(tableName = "users", indices = {
        @Index(value = "username", unique = true),
        @Index(value = "email", unique = true)
})
public class UserAccount {

    @PrimaryKey(autoGenerate = true)
    private final long id;

    @NonNull
    @ColumnInfo(collate = ColumnInfo.NOCASE)
    private final String username;

    @NonNull
    @ColumnInfo(collate = ColumnInfo.NOCASE)
    private final String email;

    @NonNull
    @ColumnInfo(name = "password_hash")
    private final String passwordHash;

    /** @param id 0 for a new account: SQLite then chooses it */
    public UserAccount(long id, @NonNull String username, @NonNull String email,
                       @NonNull String passwordHash) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public long getId() { return id; }
    @NonNull public String getUsername() { return username; }
    @NonNull public String getEmail() { return email; }
    @NonNull public String getPasswordHash() { return passwordHash; }
}
