package edu.university.studentmanagement.gui;

import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.dto.StudentResponse;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Desktop window for managing students through the existing REST API.
 */
public class StudentManagementGui extends JFrame {

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Color BACKGROUND = new Color(0xF4F6F8);
    private static final Color PANEL = Color.WHITE;
    private static final Color TEXT = new Color(0x1F2933);
    private static final Color MUTED = new Color(0x52606D);

    private final StudentApiClient apiClient;
    private final StudentTableModel tableModel = new StudentTableModel();

    private final JTextField studentIdField = new JTextField(18);
    private final JTextField firstNameField = new JTextField(18);
    private final JTextField lastNameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField majorField = new JTextField(18);
    private final JTextField searchField = new JTextField(18);
    private final JTable studentTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Ready");

    private final JButton addButton = new JButton("Add Student");
    private final JButton updateButton = new JButton("Update Student");
    private final JButton deleteButton = new JButton("Delete Student");
    private final JButton refreshButton = new JButton("Refresh Students");
    private final JButton searchButton = new JButton("Search Student");
    private final JButton clearButton = new JButton("Clear Form");

    private boolean busy;

    public StudentManagementGui(StudentApiClient apiClient) {
        super("Student Management System");
        this.apiClient = apiClient;
        buildWindow();
    }

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : StudentApiClient.DEFAULT_BASE_URL;
        SwingUtilities.invokeLater(() -> {
            setLookAndFeel();
            StudentManagementGui window = new StudentManagementGui(new StudentApiClient(baseUrl));
            window.setVisible(true);
            window.refreshStudents(false);
        });
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 640));
        setSize(1340, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(16, 16, 12, 16));
        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createFormPanel(), BorderLayout.WEST);
        root.add(createTablePanel(), BorderLayout.CENTER);
        setContentPane(root);

        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(26);
        studentTable.setFont(BODY_FONT);
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] columnWidths = {100, 130, 120, 250, 180};
        for (int column = 0; column < columnWidths.length; column++) {
            studentTable.getColumnModel().getColumn(column).setPreferredWidth(columnWidths[column]);
            studentTable.getColumnModel().getColumn(column).setMinWidth(80);
        }
        studentTable.setFillsViewportHeight(true);
        studentTable.getTableHeader().setFont(BODY_FONT.deriveFont(Font.BOLD));
        studentTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        addButton.addActionListener(event -> addStudent());
        updateButton.addActionListener(event -> updateStudent());
        deleteButton.addActionListener(event -> deleteStudent());
        refreshButton.addActionListener(event -> refreshStudents(true));
        searchButton.addActionListener(event -> searchStudents());
        clearButton.addActionListener(event -> clearForm());
        searchField.addActionListener(event -> searchStudents());
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Student Management System");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Ekin Devrim Adsay  ·  20232468  ·  " + apiClient.getBaseUrl());
        subtitle.setFont(BODY_FONT);
        subtitle.setForeground(MUTED);
        header.add(title, BorderLayout.NORTH);
        JPanel headerBottom = new JPanel(new BorderLayout());
        headerBottom.setOpaque(false);
        JPanel headerText = new JPanel(new BorderLayout());
        headerText.setOpaque(false);
        headerText.add(subtitle, BorderLayout.NORTH);
        statusLabel.setFont(BODY_FONT);
        statusLabel.setForeground(MUTED);
        headerText.add(statusLabel, BorderLayout.SOUTH);
        headerBottom.add(headerText, BorderLayout.WEST);
        header.add(headerBottom, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD9E2EC)),
                new EmptyBorder(14, 14, 14, 14)));
        form.setPreferredSize(new Dimension(300, 400));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 10, 0);
        JLabel heading = new JLabel("Student information");
        heading.setFont(BODY_FONT.deriveFont(Font.BOLD, 15));
        form.add(heading, constraints);

        addField(form, constraints, 1, "Student ID", studentIdField);
        addField(form, constraints, 2, "First name", firstNameField);
        addField(form, constraints, 3, "Last name", lastNameField);
        addField(form, constraints, 4, "Email", emailField);
        addField(form, constraints, 5, "Major", majorField);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;
        buttonConstraints.insets = new Insets(4, 0, 4, 0);
        buttonConstraints.weightx = 1;
        buttonConstraints.gridx = 0;
        buttonConstraints.gridy = 0;
        buttons.add(addButton, buttonConstraints);
        buttonConstraints.gridy = 1;
        buttons.add(updateButton, buttonConstraints);
        buttonConstraints.gridy = 2;
        buttons.add(deleteButton, buttonConstraints);
        buttonConstraints.gridy = 3;
        buttons.add(clearButton, buttonConstraints);
        buttonConstraints.gridy = 4;
        buttons.add(refreshButton, buttonConstraints);

        constraints.gridy = 6;
        constraints.gridwidth = 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(12, 0, 0, 0);
        form.add(buttons, constraints);

        constraints.gridy = 7;
        constraints.weighty = 1;
        form.add(new JLabel(), constraints);
        styleButtons();
        return form;
    }

    private void addField(JPanel form, GridBagConstraints constraints, int row, String label, JTextField field) {
        constraints.gridy = row;
        constraints.gridwidth = 1;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.insets = new Insets(4, 0, 4, 8);
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(BODY_FONT);
        form.add(fieldLabel, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(4, 0, 4, 0);
        field.setFont(BODY_FONT);
        form.add(field, constraints);
        constraints.gridx = 0;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        JLabel searchLabel = new JLabel("Search by ID or name");
        searchLabel.setFont(BODY_FONT);
        searchField.setFont(BODY_FONT);
        searchField.setPreferredSize(new Dimension(180, 28));
        searchBar.add(searchLabel);
        searchBar.add(searchField);
        searchBar.add(searchButton);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xD9E2EC)));
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void styleButtons() {
        for (JButton button : List.of(addButton, updateButton, deleteButton, refreshButton, searchButton, clearButton)) {
            button.setFont(BODY_FONT);
            button.setFocusPainted(false);
        }
    }

    private void addStudent() {
        StudentRequest request = readForm(true);
        if (request == null) {
            return;
        }
        runRequest("Adding student...", () -> apiClient.createStudent(request), created -> {
            clearForm();
            refreshStudents(false);
            showInfo("Student added: " + created.fullName() + " (" + created.studentId() + ").");
        });
    }

    private void updateStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select a student in the table before updating.");
            return;
        }
        String selectedId = tableModel.getStudentAt(selectedRow).studentId();
        StudentRequest request = readForm(false);
        if (request == null) {
            return;
        }
        runRequest("Updating student...", () -> apiClient.updateStudent(selectedId, request), updated -> {
            refreshAndSelect(updated.studentId());
            showInfo("Student updated: " + updated.fullName() + " (" + updated.studentId() + ").");
        });
    }

    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select a student in the table before deleting.");
            return;
        }
        StudentResponse selected = tableModel.getStudentAt(selectedRow);
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selected.fullName() + " (" + selected.studentId() + ")?",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        runRequest("Deleting student...", () -> {
            apiClient.deleteStudent(selected.studentId());
            return selected;
        }, deleted -> {
            clearForm();
            refreshStudents(false);
            showInfo("Student deleted: " + deleted.fullName() + " (" + deleted.studentId() + ").");
        });
    }

    private void refreshStudents(boolean announce) {
        runRequest("Loading students...", apiClient::listStudents, students -> {
            searchField.setText("");
            showStudents(students);
            if (announce) {
                showInfo("Student list refreshed. " + students.size() + " student(s) loaded.");
            }
        });
    }

    private void searchStudents() {
        String query = searchField.getText();
        runRequest("Searching students...", apiClient::listStudents, students -> {
            List<StudentResponse> matches = StudentSearch.filter(students, query);
            showStudents(matches);
            statusLabel.setText(matches.size() + " matching student(s) for \"" + query.trim() + "\".");
        });
    }

    private void clearForm() {
        studentTable.clearSelection();
        studentIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        majorField.setText("");
        studentIdField.setEditable(true);
        statusLabel.setText("Form cleared.");
    }

    private void fillFormFromSelection() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        StudentResponse student = tableModel.getStudentAt(selectedRow);
        studentIdField.setText(student.studentId());
        firstNameField.setText(student.firstName());
        lastNameField.setText(student.lastName());
        emailField.setText(student.email());
        majorField.setText(student.major());
        studentIdField.setEditable(false);
        statusLabel.setText("Selected " + student.fullName() + ".");
    }

    private StudentRequest readForm(boolean includeStudentId) {
        List<String> missing = StudentFormValidator.missingFields(
                studentIdField.getText(),
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                majorField.getText());
        if (!missing.isEmpty()) {
            showError("Please fill in: " + String.join(", ", missing) + ".");
            return null;
        }
        String studentId = includeStudentId ? studentIdField.getText().trim() : null;
        return new StudentRequest(
                studentId,
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                emailField.getText().trim(),
                majorField.getText().trim());
    }

    private void refreshAndSelect(String studentId) {
        runRequest("Loading students...", apiClient::listStudents, students -> {
            showStudents(students);
            int row = tableModel.indexOfStudentId(studentId);
            if (row >= 0) {
                studentTable.setRowSelectionInterval(row, row);
            }
        });
    }

    private void showStudents(List<StudentResponse> students) {
        tableModel.setStudents(students);
        statusLabel.setText(students.size() + " student(s) shown.");
    }

    private <T> void runRequest(String status, Request<T> request, Success<T> onSuccess) {
        if (busy) {
            return;
        }
        setBusy(true);
        statusLabel.setText(status);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return request.run();
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("The request was interrupted.");
                } catch (ExecutionException exception) {
                    showRequestError(exception.getCause());
                }
            }
        }.execute();
    }

    private void showRequestError(Throwable cause) {
        if (cause instanceof StudentApiException apiException) {
            showError(apiException.getMessage());
            statusLabel.setText(apiException.isConnectionError()
                    ? "The student API is not available."
                    : "The request failed.");
            return;
        }
        showError("The request failed: " + cause.getMessage());
        statusLabel.setText("The request failed.");
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Management System", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Management System", JOptionPane.ERROR_MESSAGE);
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default look and feel is acceptable if the system one is unavailable.
        }
    }

    @FunctionalInterface
    private interface Request<T> {
        T run();
    }

    @FunctionalInterface
    private interface Success<T> {
        void accept(T value);
    }
}
