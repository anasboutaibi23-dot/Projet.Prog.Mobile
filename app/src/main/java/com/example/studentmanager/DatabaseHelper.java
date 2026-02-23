package com.example.studentmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Informations de la base
    private static final String DATABASE_NAME = "StudentDB.db";
    private static final int DATABASE_VERSION = 2;  // Incrémenté pour ajouter la table grades

    // Table étudiants
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DEPARTMENT = "department";

    // Table notes
    private static final String TABLE_GRADES = "grades";
    private static final String COLUMN_GRADE_ID = "id";
    private static final String COLUMN_STUDENT_ID = "student_id";
    private static final String COLUMN_SUBJECT = "subject";
    private static final String COLUMN_GRADE = "grade";

    // Requête de création de la table étudiants
    private static final String CREATE_STUDENT_TABLE = "CREATE TABLE " + TABLE_STUDENTS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " TEXT,"
            + COLUMN_DEPARTMENT + " TEXT)";

    // Requête de création de la table notes
    private static final String CREATE_GRADE_TABLE = "CREATE TABLE " + TABLE_GRADES + "("
            + COLUMN_GRADE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_STUDENT_ID + " INTEGER,"
            + COLUMN_SUBJECT + " TEXT,"
            + COLUMN_GRADE + " REAL,"
            + "FOREIGN KEY(" + COLUMN_STUDENT_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + COLUMN_ID + "))";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_STUDENT_TABLE);
        db.execSQL(CREATE_GRADE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Si on passe de la version 1 à 2, on crée la table grades
        if (oldVersion < 2) {
            db.execSQL(CREATE_GRADE_TABLE);
        }
        // Pour d'autres versions, on peut ajouter des migrations
    }

    // -------------------- CRUD pour les étudiants --------------------

    public boolean addStudent(String name, String department) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_DEPARTMENT, department);
        long result = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        return result != -1;
    }

    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_STUDENTS, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String dept = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT));
                studentList.add(new Student(id, name, dept));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return studentList;
    }

    public boolean updateStudent(int id, String name, String department) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_DEPARTMENT, department);
        int rowsAffected = db.update(TABLE_STUDENTS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_STUDENTS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted > 0;
    }

    // -------------------- CRUD pour les notes --------------------

    public boolean addGrade(int studentId, String subject, double grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, studentId);
        values.put(COLUMN_SUBJECT, subject);
        values.put(COLUMN_GRADE, grade);
        long result = db.insert(TABLE_GRADES, null, values);
        db.close();
        return result != -1;
    }

    public List<Grade> getGradesForStudent(int studentId) {
        List<Grade> gradeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GRADES +
                " WHERE " + COLUMN_STUDENT_ID + " = ?", new String[]{String.valueOf(studentId)});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_GRADE_ID));
                String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT));
                double grade = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GRADE));
                gradeList.add(new Grade(id, studentId, subject, grade));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return gradeList;
    }

    public boolean deleteGrade(int gradeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_GRADES, COLUMN_GRADE_ID + " = ?",
                new String[]{String.valueOf(gradeId)});
        db.close();
        return rowsDeleted > 0;
    }

    public boolean updateGrade(int gradeId, String subject, double grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SUBJECT, subject);
        values.put(COLUMN_GRADE, grade);
        int rowsAffected = db.update(TABLE_GRADES, values, COLUMN_GRADE_ID + " = ?",
                new String[]{String.valueOf(gradeId)});
        db.close();
        return rowsAffected > 0;
    }
}