package com.example.studentmanager;

public class Grade {
    private int id;
    private int studentId;
    private String subject;
    private double grade;

    public Grade(int id, int studentId, String subject, double grade) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getSubject() {
        return subject;
    }

    public double getGrade() {
        return grade;
    }

    @Override
    public String toString() {
        return subject + " : " + grade;
    }
}