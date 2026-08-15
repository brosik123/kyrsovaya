package com.example.kyrsovayawork;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AppDao {

    @Insert
    void registerUser(User user);

    @Query("SELECT * FROM users_table WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users_table WHERE email = :email AND password = :password LIMIT 1")
    User loginUser(String email, String password);

    @Insert
    void insertNote(Note note);

    @Query("SELECT * FROM notes_table ORDER BY id DESC")
    List<Note> getAllNotes();

    @Query("SELECT * FROM notes_table WHERE userId = :currentUserId ORDER BY id DESC")
    List<Note> getNotesForUser(int currentUserId);

    @Query("SELECT * FROM notes_table WHERE userId = :currentUserId ORDER BY id ASC")
    List<Note> getNotesForUserOldest(int currentUserId);

    @Query("SELECT * FROM notes_table WHERE userId = :currentUserId ORDER BY title COLLATE NOCASE ASC")
    List<Note> getNotesForUserByAlphabet(int currentUserId);

    @Query("DELETE FROM notes_table WHERE id = :id")
    void deleteNoteById(int id);

    @Query("DELETE FROM notes_table WHERE userId = :currentUserId")
    void deleteNotesForUser(int currentUserId);

    @Query("SELECT * FROM users_table WHERE id = :userId LIMIT 1")
    User getUserById(int userId);

    @Update
    void updateUserProfile(User user);

    @Query("SELECT COUNT(*) FROM notes_table WHERE userId = :userId")
    int getTotalNotesCountForUser(int userId);

    @Update
    void update(Note updatedNote);
}
