package com.studentapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StudentManagementApp extends JFrame {

    private final Database database;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField courseField;
    private JTextField gpaField;
    private JTextField searchField;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    private int selectedStudentId = -1;

    public StudentManagementApp() {

        database = new Database();

        setTitle("Student Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createUI();
        loadStudents();
    }

    private void createUI() {

        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "STUDENT MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setBorder(BorderFactory.createEmptyBorder(
                20, 10, 20, 10));

        add(heading, BorderLayout.NORTH);

        // Student form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Student Details"));

        nameField = new JTextField();
        emailField = new JTextField();
        courseField = new JTextField();
        gpaField = new JTextField();
        searchField = new JTextField();

        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseField);

        formPanel.add(new JLabel("GPA (0.0 - 4.0):"));
        formPanel.add(gpaField);

        formPanel.add(new JLabel("Search:"));
        formPanel.add(searchField);

        // Buttons
        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 8, 8));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(
                0, 15, 10, 15));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);

        // Student table
        String[] columns = {
                "ID", "Name", "Email", "Course", "GPA"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Registered Students"));

        add(scrollPane, BorderLayout.SOUTH);
        scrollPane.setPreferredSize(new Dimension(900, 250));

        // Button actions
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadStudents());
        searchButton.addActionListener(e -> searchStudents());

        studentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && studentTable.getSelectedRow() != -1) {

                int row = studentTable.getSelectedRow();

                selectedStudentId =
                        Integer.parseInt(tableModel.getValueAt(
                                row, 0).toString());

                nameField.setText(
                        tableModel.getValueAt(row, 1).toString());

                emailField.setText(
                        tableModel.getValueAt(row, 2).toString());

                courseField.setText(
                        tableModel.getValueAt(row, 3).toString());

                gpaField.setText(
                        tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    // Input validation
    private Student getStudentFromForm() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String course = courseField.getText().trim();
        String gpaText = gpaField.getText().trim();

        if (name.isEmpty() || email.isEmpty()
                || course.isEmpty() || gpaText.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill in all fields.");
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        double gpa;

        try {
            gpa = Double.parseDouble(gpaText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "GPA must be a valid number.");
        }

        if (gpa < 0 || gpa > 4.0) {
            throw new IllegalArgumentException(
                    "GPA must be between 0.0 and 4.0.");
        }

        return new Student(name, email, course, gpa);
    }

    // ADD
    private void addStudent() {

        try {
            Student student = getStudentFromForm();

            database.addStudent(student);

            JOptionPane.showMessageDialog(
                    this, "Student added successfully!");

            clearFields();
            loadStudents();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Validation Error",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Database error: " + e.getMessage());
        }
    }

    // UPDATE
    private void updateStudent() {

        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a student first.");
            return;
        }

        try {
            Student student = getStudentFromForm();
            student.setId(selectedStudentId);

            database.updateStudent(student);

            JOptionPane.showMessageDialog(
                    this, "Student updated successfully!");

            clearFields();
            loadStudents();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Database error: " + e.getMessage());
        }
    }

    // DELETE
    private void deleteStudent() {

        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a student first.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            database.deleteStudent(selectedStudentId);

            JOptionPane.showMessageDialog(
                    this, "Student deleted successfully!");

            clearFields();
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Database error: " + e.getMessage());
        }
    }

    // READ
    private void loadStudents() {

        try {
            tableModel.setRowCount(0);

            List<Student> students = database.getAllStudents();

            for (Student student : students) {

                tableModel.addRow(new Object[]{
                        student.getId(),
                        student.getName(),
                        student.getEmail(),
                        student.getCourse(),
                        student.getGpa()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Unable to load students: " + e.getMessage());
        }
    }

    // SEARCH
    private void searchStudents() {

        String keyword = searchField.getText()
                .trim().toLowerCase();

        try {
            tableModel.setRowCount(0);

            List<Student> students = database.getAllStudents();

            for (Student student : students) {

                if (student.getName().toLowerCase()
                        .contains(keyword)
                        || student.getEmail().toLowerCase()
                        .contains(keyword)
                        || student.getCourse().toLowerCase()
                        .contains(keyword)
                        || String.valueOf(student.getId())
                        .contains(keyword)) {

                    tableModel.addRow(new Object[]{
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            student.getCourse(),
                            student.getGpa()
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Search error: " + e.getMessage());
        }
    }

    // CLEAR
    private void clearFields() {

        nameField.setText("");
        emailField.setText("");
        courseField.setText("");
        gpaField.setText("");
        searchField.setText("");

        selectedStudentId = -1;
        studentTable.clearSelection();

        loadStudents();
    }
}