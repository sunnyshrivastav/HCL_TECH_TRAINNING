package org.example;

import java.util.ArrayList;
import java.util.List;

public class Student extends Person{
    private int studentId;
    private List<String> enrolledCourses;
    static int studentCount = 0;

    public Student(String name, int age, int studentId) throws InvalidAgeException {
        super(name, age);
        this.studentId = studentId;
        this.enrolledCourses = new ArrayList<>();
        studentCount++;
    }

    public int getStudentId() {
        return studentId;
    }

    public void enrollCourse(String courseName) {
        enrolledCourses.add(courseName);
    }

    public List<String> getEnrolledCourses() {
        return enrolledCourses;
    }

    @Override
    public String getDetails() {
        return "Student ID: " + studentId + ", Name: " + getName() + ", Age: " + getAge()
                + ", Courses: " + enrolledCourses;
    }
}
