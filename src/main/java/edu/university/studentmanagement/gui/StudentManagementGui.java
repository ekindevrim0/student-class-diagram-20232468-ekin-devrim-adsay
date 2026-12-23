package edu.university.studentmanagement.gui;

import com.formdev.flatlaf.FlatLightLaf;
import edu.university.studentmanagement.api.dto.StudentRequest;
import edu.university.studentmanagement.api.dto.StudentResponse;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.RenderingHints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Desktop window for managing students through the existing REST API.
 */
public class StudentManagementGui extends JFrame {

    private static final Color BACKGROUND = new Color(0xF5F7FB);
    private static final Color SIDEBAR = new Color(0x172B4D);
    private static final Color PRIMARY = new Color(0x2563EB);
    private static final Color PRIMARY_SOFT = new Color(0xDBEAFE);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(0x1E293B);
    private static final Color MUTED = new Color(0x64748B);
    private static final Color BORDER = new Color(0xE2E8F0);
    private static final Color SUCCESS = new Color(0x16A34A);
    private static final Color DANGER = new Color(0xDC2626);
    private static final Color WARNING = new Color(0xF59E0B);
    private static final Color ROW_ALT = new Color(0xF8FAFC);
    private static final Color SIDEBAR_TEXT = new Color(0xE2E8F0);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private final StudentApiClient apiClient;
    private final StudentTableModel tableModel = new StudentTableModel();

    private final JTextField studentIdField = new JTextField();
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField majorField = new JTextField();
    private final JTextField searchField = new JTextField();
    private final JTable studentTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel validationLabel = new JLabel(" ");
    private final JLabel apiStatusLabel = new JLabel("Checking API");
    private final JLabel apiStatusDot = new JLabel("●");
    private final JLabel totalStudentsValue = new JLabel("—");
    private final JLabel connectionValue = new JLabel("Checking");
    private final JLabel emptyStateLabel = new JLabel("No students available.", SwingConstants.CENTER);
    private final JLabel sectionLabel = new JLabel("Dashboard");
    private final JLabel dashboardStatusLabel = new JLabel("Open a section to manage student records.");
    private final JLabel selectedStudentLabel = new JLabel("No student selected.");
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableCardBody = new JPanel(tableCards);
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewPanel = new JPanel(viewCards);

    private final JButton addButton = new JButton("Add Student");
    private final JButton updateButton = new JButton("Update Student");
    private final JButton deleteButton = new JButton("Delete Student");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton searchButton = new JButton("Search");
    private final JButton clearButton = new JButton("Clear Form");
    private final JButton dashboardNav = new JButton("Dashboard");
    private final JButton studentsNav = new JButton("Students");
    private final JButton managementNav = new JButton("Student Management");
    private final JButton dashboardStudentsButton = new JButton("Open Students");
    private final JButton dashboardManagementButton = new JButton("Open Student Management");
    private final JButton dashboardRefreshButton = new JButton("Refresh Dashboard");
    private final JButton openStudentButton = new JButton("Open Student");

    private boolean busy;
    private int totalStudents;
    private String currentView = GuiNavigation.DASHBOARD;
    private String selectedStudentId;
    private List<StudentResponse> allStudents = new ArrayList<>();

    public StudentManagementGui(StudentApiClient apiClient) {
        super("Student Management System");
        this.apiClient = apiClient;
        buildWindow();
    }

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : StudentApiClient.DEFAULT_BASE_URL;
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            StudentManagementGui window = new StudentManagementGui(new StudentApiClient(baseUrl));
            window.setVisible(true);
            window.refreshDashboard(false);
        });
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        fitToScreen();
        getContentPane().setBackground(BACKGROUND);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);
        setContentPane(root);

        configureTable();
        studentTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                rememberSelection();
            }
        });
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && studentTable.getSelectedRow() >= 0) {
                    showView(GuiNavigation.MANAGEMENT);
                }
            }
        });

        addButton.addActionListener(event -> addStudent());
        updateButton.addActionListener(event -> updateStudent());
        deleteButton.addActionListener(event -> deleteStudent());
        refreshButton.addActionListener(event -> refreshStudents(true));
        searchButton.addActionListener(event -> searchStudents());
        clearButton.addActionListener(event -> clearForm());
        searchField.addActionListener(event -> searchStudents());
        dashboardNav.addActionListener(event -> showView(GuiNavigation.DASHBOARD));
        studentsNav.addActionListener(event -> showView(GuiNavigation.STUDENTS));
        managementNav.addActionListener(event -> showView(GuiNavigation.MANAGEMENT));
        dashboardStudentsButton.addActionListener(event -> showView(GuiNavigation.STUDENTS));
        dashboardManagementButton.addActionListener(event -> showView(GuiNavigation.MANAGEMENT));
        dashboardRefreshButton.addActionListener(event -> refreshDashboard(true));
        openStudentButton.addActionListener(event -> openSelectedStudent());
        showView(GuiNavigation.DASHBOARD);
        setConnectionState(ConnectionState.CHECKING);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(new EmptyBorder(16, 16, 14, 16));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 2));
        brand.setOpaque(false);
        JLabel brandTitle = new JLabel("Student Admin");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandTitle.setForeground(Color.WHITE);
        JLabel brandSubtitle = new JLabel("University records");
        brandSubtitle.setFont(SMALL_FONT);
        brandSubtitle.setForeground(new Color(0x94A3B8));
        brand.add(brandTitle);
        brand.add(brandSubtitle);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new GridLayout(3, 1, 0, 8));
        nav.setBorder(new EmptyBorder(18, 0, 0, 0));
        styleNavButton(dashboardNav);
        styleNavButton(studentsNav);
        styleNavButton(managementNav);
        nav.add(dashboardNav);
        nav.add(studentsNav);
        nav.add(managementNav);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(brand, BorderLayout.NORTH);
        top.add(nav, BorderLayout.CENTER);

        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 2));
        footer.setOpaque(false);
        JLabel name = new JLabel("Ekin Devrim Adsay");
        name.setFont(BODY_FONT.deriveFont(Font.BOLD));
        name.setForeground(Color.WHITE);
        JLabel studentId = new JLabel("Student ID: 20232468");
        studentId.setFont(SMALL_FONT);
        studentId.setForeground(new Color(0x94A3B8));
        footer.add(name);
        footer.add(studentId);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(12, 16, 12, 16));
        main.add(createHeader(), BorderLayout.NORTH);

        viewPanel.setOpaque(false);
        viewPanel.add(createDashboardView(), GuiNavigation.DASHBOARD);
        viewPanel.add(createStudentsView(), GuiNavigation.STUDENTS);
        viewPanel.add(createManagementView(), GuiNavigation.MANAGEMENT);
        main.add(viewPanel, BorderLayout.CENTER);
        return main;
    }

    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 16));
        dashboard.setOpaque(false);
        dashboard.add(createSummaryRow(), BorderLayout.NORTH);

        JPanel overview = createCard();
        overview.setLayout(new BorderLayout(0, 16));
        JLabel heading = new JLabel("Overview");
        heading.setFont(HEADING_FONT);
        heading.setForeground(TEXT);

        JLabel description = new JLabel("<html>Student totals and API status come from the live REST API.<br>"
                + "Use the shortcuts below to open the student list or the management form.</html>");
        description.setFont(BODY_FONT);
        description.setForeground(MUTED);

        dashboardStatusLabel.setFont(BODY_FONT);
        dashboardStatusLabel.setForeground(TEXT);
        selectedStudentLabel.setFont(BODY_FONT);
        selectedStudentLabel.setForeground(MUTED);

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 8));
        details.setOpaque(false);
        details.add(description);
        details.add(dashboardStatusLabel);
        details.add(selectedStudentLabel);

        JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        shortcuts.setOpaque(false);
        styleButton(dashboardStudentsButton, PRIMARY, Color.WHITE);
        styleButton(dashboardManagementButton, PRIMARY_SOFT, PRIMARY);
        styleButton(dashboardRefreshButton, new Color(0xF1F5F9), TEXT);
        dashboardStudentsButton.setPreferredSize(new Dimension(160, 36));
        dashboardManagementButton.setPreferredSize(new Dimension(220, 36));
        dashboardRefreshButton.setPreferredSize(new Dimension(180, 36));
        shortcuts.add(dashboardStudentsButton);
        shortcuts.add(dashboardManagementButton);
        shortcuts.add(dashboardRefreshButton);

        overview.add(heading, BorderLayout.NORTH);
        overview.add(details, BorderLayout.CENTER);
        overview.add(shortcuts, BorderLayout.SOUTH);
        dashboard.add(overview, BorderLayout.CENTER);
        return dashboard;
    }

    private JPanel createStudentsView() {
        JPanel students = new JPanel(new BorderLayout());
        students.setOpaque(false);
        students.add(createTableCard(), BorderLayout.CENTER);
        return students;
    }

    private JPanel createManagementView() {
        JPanel management = new JPanel(new BorderLayout());
        management.setOpaque(false);
        management.add(createFormCard(), BorderLayout.CENTER);
        return management;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel(new GridLayout(3, 1, 0, 2));
        titles.setOpaque(false);
        JLabel title = new JLabel("Student Management System");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Manage and organize student records");
        subtitle.setFont(BODY_FONT);
        subtitle.setForeground(MUTED);
        sectionLabel.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        sectionLabel.setForeground(PRIMARY);
        titles.add(title);
        titles.add(subtitle);
        titles.add(sectionLabel);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        status.setOpaque(false);
        apiStatusDot.setFont(BODY_FONT);
        apiStatusLabel.setFont(BODY_FONT.deriveFont(Font.BOLD));
        status.add(apiStatusDot);
        status.add(apiStatusLabel);

        header.add(titles, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel createSummaryRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.add(createSummaryCard("Total Students", totalStudentsValue, PRIMARY));
        row.add(createSummaryCard("API Connection Status", connectionValue, SUCCESS));
        return row;
    }

    private JPanel createSummaryCard(String label, JLabel value, Color accent) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 6));
        JLabel caption = new JLabel(label);
        caption.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        caption.setForeground(MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(TEXT);
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(4, 0));
        card.add(accentBar, BorderLayout.WEST);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(0, 12, 0, 0));
        text.add(caption);
        text.add(value);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));

        JLabel heading = new JLabel("Student Information");
        heading.setFont(HEADING_FONT);
        heading.setForeground(TEXT);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        addField(fields, constraints, 0, "Student ID", studentIdField);
        addField(fields, constraints, 2, "First name", firstNameField);
        addField(fields, constraints, 4, "Last name", lastNameField);
        addField(fields, constraints, 6, "Email", emailField);
        addField(fields, constraints, 8, "Major", majorField);

        validationLabel.setFont(SMALL_FONT);
        validationLabel.setForeground(DANGER);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        styleButton(addButton, PRIMARY, Color.WHITE);
        styleButton(updateButton, PRIMARY_SOFT, PRIMARY);
        styleButton(deleteButton, DANGER, Color.WHITE);
        styleButton(clearButton, new Color(0xF1F5F9), TEXT);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(validationLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        JPanel formBody = new JPanel(new BorderLayout(0, 16));
        formBody.setOpaque(false);
        formBody.add(fields, BorderLayout.NORTH);
        JPanel buttonHolder = new JPanel(new BorderLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(bottom, BorderLayout.NORTH);
        formBody.add(buttonHolder, BorderLayout.CENTER);
        JScrollPane formScroll = new JScrollPane(formBody);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        card.add(heading, BorderLayout.NORTH);
        card.add(formScroll, BorderLayout.CENTER);
        return card;
    }

    private void addField(JPanel fields, GridBagConstraints constraints, int row, String label, JTextField field) {
        constraints.gridy = row;
        constraints.insets = new Insets(row == 0 ? 0 : 6, 0, 2, 0);
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        fieldLabel.setForeground(MUTED);
        fields.add(fieldLabel, constraints);

        constraints.gridy = row + 1;
        constraints.insets = new Insets(0, 0, 0, 0);
        styleField(field);
        fields.add(field, constraints);
    }

    private JPanel createTableCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JLabel heading = new JLabel("All Students");
        heading.setFont(HEADING_FONT);
        heading.setForeground(TEXT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        styleField(searchField);
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.setBackground(new Color(0xF8FAFC));
        searchField.putClientProperty("JTextField.placeholderText", "Search by ID or name");
        searchField.setToolTipText("Search by ID or name");
        styleButton(searchButton, PRIMARY_SOFT, PRIMARY);
        styleButton(refreshButton, PRIMARY, Color.WHITE);
        styleButton(openStudentButton, PRIMARY_SOFT, PRIMARY);
        openStudentButton.setPreferredSize(new Dimension(140, 36));
        actions.add(searchField);
        actions.add(searchButton);
        actions.add(refreshButton);
        actions.add(openStudentButton);
        toolbar.add(heading, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        emptyStateLabel.setFont(BODY_FONT);
        emptyStateLabel.setForeground(MUTED);
        emptyStateLabel.setOpaque(true);
        emptyStateLabel.setBackground(CARD);
        tableCardBody.add(scrollPane, "table");
        tableCardBody.add(emptyStateLabel, "empty");

        statusLabel.setFont(SMALL_FONT);
        statusLabel.setForeground(MUTED);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(tableCardBody, BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        return card;
    }

    private void configureTable() {
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(40);
        studentTable.setFont(BODY_FONT);
        studentTable.setShowGrid(false);
        studentTable.setIntercellSpacing(new Dimension(0, 0));
        studentTable.setFillsViewportHeight(true);
        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        studentTable.setSelectionBackground(PRIMARY_SOFT);
        studentTable.setSelectionForeground(TEXT);
        studentTable.setDefaultRenderer(Object.class, new AlternatingRowRenderer());

        JTableHeader header = studentTable.getTableHeader();
        header.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(MUTED);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(240);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(170);
    }

    private JPanel createCard() {
        JPanel card = new RoundedCard();
        card.setOpaque(false);
        card.setBackground(CARD);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        return card;
    }

    private void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBackground(CARD);
        field.setPreferredSize(new Dimension(160, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 10, 6, 10)));
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(BODY_FONT.deriveFont(Font.BOLD));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 36));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    private void styleNavButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(SIDEBAR_TEXT);
        button.setBackground(SIDEBAR);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(true);
    }

    private void selectNav(JButton selected) {
        for (JButton button : List.of(dashboardNav, studentsNav, managementNav)) {
            boolean active = button == selected;
            button.setBackground(active ? new Color(0x1E3A5F) : SIDEBAR);
            button.setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
        }
    }

    private void showView(String view) {
        if (!GuiNavigation.isKnownView(view)) {
            return;
        }
        currentView = view;
        viewCards.show(viewPanel, view);
        sectionLabel.setText(GuiNavigation.sectionTitle(view));
        if (GuiNavigation.DASHBOARD.equals(view)) {
            selectNav(dashboardNav);
            updateDashboardLabels();
            refreshDashboard(false);
        } else if (GuiNavigation.STUDENTS.equals(view)) {
            selectNav(studentsNav);
            if (searchField.getText().isBlank()) {
                showStudents(allStudents);
            }
            restoreTableSelection();
            studentTable.requestFocusInWindow();
        } else {
            selectNav(managementNav);
            prepareManagementForm();
            firstNameField.requestFocusInWindow();
        }
    }

    private void openSelectedStudent() {
        if (selectedStudentId == null) {
            showValidation("Select a student in the table before opening Student Management.");
            return;
        }
        showView(GuiNavigation.MANAGEMENT);
    }

    private void prepareManagementForm() {
        if (selectedStudentId == null) {
            clearFormFields();
            studentIdField.setEditable(true);
            return;
        }
        StudentResponse selected = findStudent(selectedStudentId);
        if (selected != null) {
            fillForm(selected);
        }
    }

    private void rememberSelection() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        StudentResponse student = tableModel.getStudentAt(selectedRow);
        selectedStudentId = student.studentId();
        fillForm(student);
        updateDashboardLabels();
        statusLabel.setText("Selected " + student.fullName() + ".");
    }

    private void restoreTableSelection() {
        if (selectedStudentId == null) {
            return;
        }
        int row = tableModel.indexOfStudentId(selectedStudentId);
        if (row >= 0) {
            studentTable.setRowSelectionInterval(row, row);
        }
    }

    private StudentResponse findStudent(String studentId) {
        for (StudentResponse student : allStudents) {
            if (student.studentId().equals(studentId)) {
                return student;
            }
        }
        int row = tableModel.indexOfStudentId(studentId);
        return row >= 0 ? tableModel.getStudentAt(row) : null;
    }

    private void updateDashboardLabels() {
        if (totalStudentsValue.getText().equals("—")) {
            dashboardStatusLabel.setText("Waiting for student data from the REST API.");
        } else {
            dashboardStatusLabel.setText(totalStudents + " student(s) loaded from the REST API.");
        }
        if (selectedStudentId == null) {
            selectedStudentLabel.setText("No student selected.");
            return;
        }
        StudentResponse selected = findStudent(selectedStudentId);
        selectedStudentLabel.setText(selected == null
                ? "Selected student ID: " + selectedStudentId
                : "Selected student: " + selected.fullName() + " (" + selected.studentId() + ")");
    }

    private void addStudent() {
        StudentRequest request = readForm(true);
        if (request == null) {
            return;
        }
        runRequest("Adding student...", () -> apiClient.createStudent(request), created -> {
            clearForm();
            refreshStudents(false);
            showInfo("Student added successfully.");
        });
    }

    private void updateStudent() {
        if (selectedStudentId == null) {
            showValidation("Select a student before updating.");
            return;
        }
        String selectedId = selectedStudentId;
        StudentRequest request = readForm(false);
        if (request == null) {
            return;
        }
        runRequest("Updating student...", () -> apiClient.updateStudent(selectedId, request), updated -> {
            selectedStudentId = updated.studentId();
            refreshAndSelect(updated.studentId());
            showInfo("Student information updated successfully.");
        });
    }

    private void deleteStudent() {
        if (selectedStudentId == null) {
            showValidation("Select a student before deleting.");
            return;
        }
        StudentResponse selected = findStudent(selectedStudentId);
        if (selected == null) {
            showValidation("Select a student before deleting.");
            return;
        }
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
            showInfo("Student deleted successfully.");
        });
    }

    private void refreshStudents(boolean announce) {
        runRequest("Loading students...", apiClient::listStudents, students -> {
            searchField.setText("");
            rememberStudents(students);
            showStudents(students);
            restoreTableSelection();
            if (announce) {
                showInfo("Student list refreshed. " + students.size() + " student(s) loaded.");
            }
        });
    }

    private void refreshDashboard(boolean announce) {
        runRequest("Loading dashboard...", apiClient::listStudents, students -> {
            rememberStudents(students);
            if (GuiNavigation.STUDENTS.equals(currentView) && searchField.getText().isBlank()) {
                showStudents(students);
                restoreTableSelection();
            }
            if (announce) {
                showInfo("Dashboard refreshed. " + students.size() + " student(s) loaded.");
            }
        });
    }

    private void searchStudents() {
        String query = searchField.getText();
        runRequest("Searching students...", apiClient::listStudents, students -> {
            rememberStudents(students);
            List<StudentResponse> matches = StudentSearch.filter(students, query);
            showStudents(matches);
            restoreTableSelection();
            statusLabel.setText(matches.size() + " matching student(s) for \"" + query.trim() + "\".");
        });
    }

    private void rememberStudents(List<StudentResponse> students) {
        allStudents = new ArrayList<>(students);
        totalStudents = students.size();
        totalStudentsValue.setText(String.valueOf(totalStudents));
        setConnectionState(ConnectionState.CONNECTED);
        if (selectedStudentId != null && findStudent(selectedStudentId) == null) {
            selectedStudentId = null;
        }
        updateDashboardLabels();
    }

    private void clearForm() {
        selectedStudentId = null;
        studentTable.clearSelection();
        clearFormFields();
        studentIdField.setEditable(true);
        validationLabel.setText(" ");
        statusLabel.setText("Form cleared.");
        updateDashboardLabels();
    }

    private void clearFormFields() {
        studentIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        majorField.setText("");
    }

    private void fillForm(StudentResponse student) {
        studentIdField.setText(student.studentId());
        firstNameField.setText(student.firstName());
        lastNameField.setText(student.lastName());
        emailField.setText(student.email());
        majorField.setText(student.major());
        studentIdField.setEditable(false);
        validationLabel.setText(" ");
    }

    private StudentRequest readForm(boolean includeStudentId) {
        List<String> missing = StudentFormValidator.missingFields(
                studentIdField.getText(),
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                majorField.getText());
        if (!missing.isEmpty()) {
            showValidation("Please fill in: " + String.join(", ", missing) + ".");
            return null;
        }
        validationLabel.setText(" ");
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
            rememberStudents(students);
            showStudents(students);
            selectedStudentId = studentId;
            restoreTableSelection();
            prepareManagementForm();
        });
    }

    private void showStudents(List<StudentResponse> students) {
        tableModel.setStudents(students);
        boolean empty = students.isEmpty();
        emptyStateLabel.setText(searchField.getText().isBlank()
                ? "No students available."
                : "No students match this search.");
        tableCards.show(tableCardBody, empty ? "empty" : "table");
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
            if (apiException.isConnectionError()) {
                setConnectionState(ConnectionState.DISCONNECTED);
                showError("Unable to connect to the Student API. Please make sure the server is running.");
                statusLabel.setText("The student API is not available.");
                return;
            }
            setConnectionState(ConnectionState.CONNECTED);
            showError(apiException.getMessage());
            statusLabel.setText("The request failed.");
            return;
        }
        showError("The request failed: " + cause.getMessage());
        statusLabel.setText("The request failed.");
    }

    private void setConnectionState(ConnectionState state) {
        switch (state) {
            case CHECKING -> {
                apiStatusDot.setForeground(WARNING);
                apiStatusLabel.setText("Checking API");
                apiStatusLabel.setForeground(WARNING);
                connectionValue.setText("Checking");
                connectionValue.setForeground(WARNING);
            }
            case CONNECTED -> {
                apiStatusDot.setForeground(SUCCESS);
                apiStatusLabel.setText("API connected");
                apiStatusLabel.setForeground(SUCCESS);
                connectionValue.setText("Connected");
                connectionValue.setForeground(SUCCESS);
            }
            case DISCONNECTED -> {
                apiStatusDot.setForeground(DANGER);
                apiStatusLabel.setText("API unavailable");
                apiStatusLabel.setForeground(DANGER);
                connectionValue.setText("Disconnected");
                connectionValue.setForeground(DANGER);
                totalStudentsValue.setText("—");
            }
        }
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        dashboardRefreshButton.setEnabled(!busy);
        openStudentButton.setEnabled(!busy);
    }

    private void showValidation(String message) {
        validationLabel.setText(message);
        showError(message);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Management System", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Management System", JOptionPane.ERROR_MESSAGE);
    }

    private void fitToScreen() {
        java.awt.Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(1480, screen.width - 16);
        int height = Math.min(800, screen.height - 8);
        setSize(width, height);
        setLocationRelativeTo(null);
    }

    private static void installLookAndFeel() {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("Table.showHorizontalLines", false);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.selectionBackground", PRIMARY_SOFT);
            UIManager.put("Table.selectionForeground", TEXT);
            UIManager.put("TableHeader.background", ROW_ALT);
            UIManager.put("TableHeader.foreground", MUTED);
        } catch (Exception ignored) {
            // The window still opens with the default look and feel if FlatLaf cannot start.
        }
    }

    private static final class RoundedCard extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    private final class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            if (selected) {
                component.setBackground(PRIMARY_SOFT);
                component.setForeground(TEXT);
            } else {
                component.setBackground(row % 2 == 0 ? CARD : ROW_ALT);
                component.setForeground(TEXT);
            }
            return component;
        }
    }

    private enum ConnectionState {
        CHECKING,
        CONNECTED,
        DISCONNECTED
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
