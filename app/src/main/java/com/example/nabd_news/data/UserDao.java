package com.example.nabd_news.data;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

/** Accès aux comptes locaux. */
@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UserAccount user);

    /** @param login username or e-mail */
    @Nullable
    @Query("SELECT * FROM users WHERE username = :login OR email = :login LIMIT 1")
    UserAccount findByLogin(String login);

    @Nullable
    @Query("SELECT * FROM users WHERE id = :id")
    UserAccount findById(long id);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
    boolean usernameExists(String username);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    boolean emailExists(String email);
}
