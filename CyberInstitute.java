import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CyberInstitute extends JFrame {

    // DATABASE DETAILS
    static final String URL = "jdbc:mysql://localhost:3306/";
    static final String USER = "root";
    static final String PASS = "8099";
    static final String DB = "cyber_bca";

    // STUDENT COMPONENTS
    JTextField sid, sname, scourse, sfee;
    JTable studentTable;
    DefaultTableModel studentModel;

    // COURSE COMPONENTS
    JTextField cid, cname, cduration;
    JTable courseTable;
    DefaultTableModel courseModel;

    public CyberInstitute() {

        setTitle("Cybersecurity Institute Management System (BCA)");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createDatabaseAndTables();

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Students", studentPanel());
        tabs.add("Courses", coursePanel());
        add(tabs);

        loadStudents();
        loadCourses();
    }

    // CREATE DATABASE & TABLES
    void createDatabaseAndTables() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB);
            stmt.executeUpdate("USE " + DB);

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students(" +
                    "id INT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100)," +
                    "course VARCHAR(100)," +
                    "fee DOUBLE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS courses(" +
                    "id INT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100)," +
                    "duration VARCHAR(50))");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL + DB, USER, PASS);
    }

    // ---------------- STUDENT PANEL ----------------
    JPanel studentPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        sid = new JTextField();
        sname = new JTextField();
        scourse = new JTextField();
        sfee = new JTextField();

        JPanel form = new JPanel(new GridLayout(5,2));
        form.add(new JLabel("ID"));
        form.add(sid);
        form.add(new JLabel("Name"));
        form.add(sname);
        form.add(new JLabel("Course"));
        form.add(scourse);
        form.add(new JLabel("Fee"));
        form.add(sfee);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        form.add(add);
        form.add(update);

        panel.add(form, BorderLayout.NORTH);

        studentModel = new DefaultTableModel(
                new String[]{"ID","Name","Course","Fee"},0);
        studentTable = new JTable(studentModel);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(delete);
        bottom.add(refresh);
        panel.add(bottom, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        refresh.addActionListener(e -> loadStudents());

        studentTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = studentTable.getSelectedRow();
                sid.setText(studentModel.getValueAt(row,0).toString());
                sname.setText(studentModel.getValueAt(row,1).toString());
                scourse.setText(studentModel.getValueAt(row,2).toString());
                sfee.setText(studentModel.getValueAt(row,3).toString());
            }
        });

        return panel;
    }

    // ---------------- COURSE PANEL ----------------
    JPanel coursePanel() {

        JPanel panel = new JPanel(new BorderLayout());

        cid = new JTextField();
        cname = new JTextField();
        cduration = new JTextField();

        JPanel form = new JPanel(new GridLayout(4,2));
        form.add(new JLabel("ID"));
        form.add(cid);
        form.add(new JLabel("Course Name"));
        form.add(cname);
        form.add(new JLabel("Duration"));
        form.add(cduration);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        form.add(add);
        form.add(update);

        panel.add(form, BorderLayout.NORTH);

        courseModel = new DefaultTableModel(
                new String[]{"ID","Course Name","Duration"},0);
        courseTable = new JTable(courseModel);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(delete);
        bottom.add(refresh);
        panel.add(bottom, BorderLayout.SOUTH);

        add.addActionListener(e -> addCourse());
        update.addActionListener(e -> updateCourse());
        delete.addActionListener(e -> deleteCourse());
        refresh.addActionListener(e -> loadCourses());

        courseTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = courseTable.getSelectedRow();
                cid.setText(courseModel.getValueAt(row,0).toString());
                cname.setText(courseModel.getValueAt(row,1).toString());
                cduration.setText(courseModel.getValueAt(row,2).toString());
            }
        });

        return panel;
    }

    // ---------------- STUDENT CRUD ----------------
    void addStudent() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO students(name,course,fee) VALUES(?,?,?)")) {
            ps.setString(1, sname.getText());
            ps.setString(2, scourse.getText());
            ps.setDouble(3, Double.parseDouble(sfee.getText()));
            ps.executeUpdate();
            loadStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void updateStudent() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE students SET name=?,course=?,fee=? WHERE id=?")) {
            ps.setString(1, sname.getText());
            ps.setString(2, scourse.getText());
            ps.setDouble(3, Double.parseDouble(sfee.getText()));
            ps.setInt(4, Integer.parseInt(sid.getText()));
            ps.executeUpdate();
            loadStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void deleteStudent() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM students WHERE id=?")) {
            ps.setInt(1, Integer.parseInt(sid.getText()));
            ps.executeUpdate();
            loadStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void loadStudents() {
        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
            studentModel.setRowCount(0);
            while (rs.next()) {
                studentModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getDouble(4)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    // ---------------- COURSE CRUD ----------------
    void addCourse() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO courses(name,duration) VALUES(?,?)")) {
            ps.setString(1, cname.getText());
            ps.setString(2, cduration.getText());
            ps.executeUpdate();
            loadCourses();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void updateCourse() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE courses SET name=?,duration=? WHERE id=?")) {
            ps.setString(1, cname.getText());
            ps.setString(2, cduration.getText());
            ps.setInt(3, Integer.parseInt(cid.getText()));
            ps.executeUpdate();
            loadCourses();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void deleteCourse() {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM courses WHERE id=?")) {
            ps.setInt(1, Integer.parseInt(cid.getText()));
            ps.executeUpdate();
            loadCourses();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    void loadCourses() {
        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM courses")) {
            courseModel.setRowCount(0);
            while (rs.next()) {
                courseModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new CyberInstitute().setVisible(true));
    }
}
