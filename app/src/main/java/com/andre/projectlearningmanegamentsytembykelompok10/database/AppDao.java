package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppDao {
    // User operations
    @Insert
    void registerUser(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    // Materi operations
    @Insert
    void insertMateri(Materi materi);

    @Query("SELECT * FROM materi ORDER BY timestamp DESC")
    List<Materi> getAllMateri();

    @Query("DELETE FROM materi WHERE id = :materiId")
    void deleteMateri(int materiId);

    // Quiz operations
    @Insert
    void insertQuiz(Quiz quiz);

    @Query("SELECT * FROM quizzes")
    List<Quiz> getAllQuizzes();

    // Question operations
    @Insert
    void insertQuestion(Question question);

    @Query("SELECT * FROM questions WHERE quizId = :quizId")
    List<Question> getQuestionsForQuiz(int quizId);

    // Nilai operations
    @Insert
    void insertNilai(Nilai nilai);

    @Query("SELECT * FROM nilai WHERE siswaId = :siswaId")
    List<Nilai> getNilaiBySiswa(int siswaId);

    // Forum operations
    @Insert
    void insertForum(Forum forum);

    @Query("SELECT * FROM forums ORDER BY timestamp DESC")
    List<Forum> getAllForums();

    // Video operations
    @Insert
    void insertVideo(Video video);

    @Query("SELECT * FROM videos ORDER BY timestamp DESC")
    List<Video> getAllVideos();
}