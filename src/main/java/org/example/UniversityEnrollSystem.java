package org.example;
import java.sql.*;
import java.util.*;

public class UniversityEnrollSystem {
    static class Course {

        private String courseName;
        private int capacity;

        public Course(String courseName, int capacity) {
            this.courseName = courseName;
            this.capacity = capacity;
        }

        public String getCourseName() {
            return courseName;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    static Connection conn;

    public UniversityEnrollSystem(Connection conn) {
        this.conn = conn;
    }

    static void addStudent(String name, int age, int id) throws Exception {

        if (age < 18){
            throw new InvalidAgeException("Invalid age");
        }

        Student s = new Student(name, age, id);

        PreparedStatement ps = conn.prepareStatement("INSERT INTO students VALUES (?, ?, ?)");

        ps.setInt(1, s.getStudentId());
        ps.setString(2, s.getName());
        ps.setInt(3, s.getAge());
        ps.executeUpdate();
    }

    static void enroll(int id, String courseName) throws Exception {

        PreparedStatement ps = conn.prepareStatement("SELECT capacity FROM courses WHERE course_name = ?");

        ps.setString(1, courseName);

        ResultSet rs = ps.executeQuery();
        rs.next();

        Course course = new Course(courseName, rs.getInt("capacity"));

        ps = conn.prepareStatement("SELECT COUNT(*) FROM enrollments WHERE course_name = ?");
        ps.setString(1, courseName);
        rs = ps.executeQuery();
        rs.next();

        if (rs.getInt(1) >= course.getCapacity()) {
            throw new CourseException("Course is full");
        }

        ps = conn.prepareStatement("INSERT INTO enrollments VALUES (?, ?)");
        ps.setInt(1, id);
        ps.setString(2, courseName);
        ps.executeUpdate();
    }


    static void viewAll() throws Exception {

        String sql = "SELECT * FROM students ORDER BY student_id";

        ResultSet rs = conn.createStatement().executeQuery(sql);

        while (rs.next()) {

            Student s = new Student(rs.getString("name"), rs.getInt("age"), rs.getInt("student_id"));

            PreparedStatement ps = conn.prepareStatement("SELECT course_name FROM enrollments WHERE student_id = ?");
            ps.setInt(1, s.getStudentId());

            ResultSet cr = ps.executeQuery();

            while (cr.next()){
                s.enrollCourse(cr.getString("course_name"));
            }

            System.out.println(s.getDetails());
        }
    }



    static void delete(int id) throws Exception {

        PreparedStatement ps = conn.prepareStatement("DELETE FROM enrollments WHERE student_id = ?");
        ps.setInt(1, id);
        ps.executeUpdate();

        ps = conn.prepareStatement("DELETE FROM students WHERE student_id = ?");
        ps.setInt(1, id);

        if (ps.executeUpdate() > 0){
            System.out.println("Student deleted successfully");
        }
        else{
            System.out.println("Student not found");
        }
    }

    public static void main(String[] args) throws Exception {

        conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/university", "******", "*******");

        Scanner sc = new Scanner(System.in);

        int n = Integer.parseInt(sc.nextLine().trim());

        for (int i = 0; i < n; i++) {

            String[] p = sc.nextLine().trim().split(" ");

            try {
                if (p[0].equals("ADD")) {

                    addStudent(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                    System.out.println("Student added successfully");

                }
                else if (p[0].equals("ENROLL")) {

                    enroll(Integer.parseInt(p[1]), p[2]);
                    System.out.println("Enrolled successfully");
                }
                else if (p[0].equals("VIEW_ALL")) {

                    viewAll();
                }
                else if (p[0].equals("DELETE")) {

                    delete(Integer.parseInt(p[1]));
                }
            }
            catch (InvalidAgeException | CourseException e) {

                System.out.println(e.getMessage());
            }
            catch (SQLException e) {

                System.out.println("Database error: " + e.getMessage());
            }
        }
        conn.close();
    }
}
