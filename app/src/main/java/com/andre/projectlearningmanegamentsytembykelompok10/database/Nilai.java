package com.andre.projectlearningmanegamentsytembykelompok10.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "nilai")
public class Nilai {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int siswaId;
    public int quizId;
    public int score;
    public int jumlahBenar;
    public int jumlahSalah;
    public String grade;
    public String predikat;
    public String mataPelajaran;
    public long date;

    public Nilai(int siswaId, int quizId, int score, int jumlahBenar, int jumlahSalah, String grade, String predikat, String mataPelajaran, long date) {
        this.siswaId = siswaId;
        this.quizId = quizId;
        this.score = score;
        this.jumlahBenar = jumlahBenar;
        this.jumlahSalah = jumlahSalah;
        this.grade = grade;
        this.predikat = predikat;
        this.mataPelajaran = mataPelajaran;
        this.date = date;
    }
}