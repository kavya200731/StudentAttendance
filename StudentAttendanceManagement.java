
import java.sql.*;
import java.util.Scanner;

public class StudentAttendanceManagement {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/attendance_db";
        String username = "root";
        String password = "admin@123";

        try (Scanner sc = new Scanner(System.in);
             Connection con = DriverManager.getConnection(
                 url, username, password)) {

            System.out.println("Database Connected Successfully!");

            // 1. Insert attendance details
            String insert = "INSERT INTO attendance VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(insert);

            System.out.print("Enter Attendance ID: ");
            int aid = sc.nextInt();

            System.out.print("Enter Student ID: ");
            int sid = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Student Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Total Classes: ");
            int total = sc.nextInt();

            System.out.print("Enter Attended Classes: ");
            int attended = sc.nextInt();

            double percentage = (attended * 100.0) / total;

            ps.setInt(1, aid);
            ps.setInt(2, sid);
            ps.setString(3, name);
            ps.setInt(4, total);
            ps.setInt(5, attended);
            ps.setDouble(6, percentage);

            ps.executeUpdate();

            System.out.println("Attendance Inserted Successfully!");

            // 2. Display all attendance records
            System.out.println("\nAll Attendance Records:");

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM attendance");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("attendance_id") + " " +
                    rs.getInt("student_id") + " " +
                    rs.getString("student_name") + " " +
                    rs.getInt("total_classes") + " " +
                    rs.getInt("attended_classes") + " " +
                    rs.getDouble("attendance_percentage")
                );
            }

            // 3. Search attendance using student ID
            System.out.print("\nEnter Student ID to Search: ");
            int searchId = sc.nextInt();

            ps = con.prepareStatement(
                "SELECT * FROM attendance WHERE student_id = ?");

            ps.setInt(1, searchId);

            rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                    "Student Name: " + rs.getString("student_name") +
                    "\nAttendance: " +
                    rs.getDouble("attendance_percentage") + "%"
                );
            }

            // 4. Calculate attendance percentage
            System.out.println("\nAttendance Percentages:");

            rs = st.executeQuery(
                "SELECT student_name, " +
                "(attended_classes * 100.0 / total_classes) AS percentage " +
                "FROM attendance WHERE total_classes > 0");

            while (rs.next()) {
                System.out.println(
                    rs.getString("student_name") + " : " +
                    rs.getDouble("percentage") + "%"
                );
            }

            // 5. Update attendance after a new class
            System.out.print("\nEnter Student ID to Update: ");
            int updateId = sc.nextInt();

            ps = con.prepareStatement(
                "UPDATE attendance SET total_classes = total_classes + 1, " +
                "attended_classes = attended_classes + 1, " +
                "attendance_percentage = " +
                "((attended_classes + 1) * 100.0 / (total_classes + 1)) " +
                "WHERE student_id = ?");

            ps.setInt(1, updateId);

            int updated = ps.executeUpdate();

            if (updated > 0) {
                System.out.println("Attendance Updated Successfully!");
            } else {
                System.out.println("Student ID Not Found!");
            }

            // 6. Students below 75%
            System.out.println("\nStudents Below 75% Attendance:");

            rs = st.executeQuery(
                "SELECT * FROM attendance " +
                "WHERE attendance_percentage < 75");

            while (rs.next()) {
                System.out.println(
                    rs.getString("student_name") + " - " +
                    rs.getDouble("attendance_percentage") + "%"
                );
            }

            // 7. Students above 90%
            System.out.println("\nStudents Above 90% Attendance:");

            rs = st.executeQuery(
                "SELECT * FROM attendance " +
                "WHERE attendance_percentage > 90");

            while (rs.next()) {
                System.out.println(
                    rs.getString("student_name") + " - " +
                    rs.getDouble("attendance_percentage") + "%"
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
