package edu.university.studentmanagement.gui;

/**
 * Names and titles for the three sidebar views.
 */
public final class GuiNavigation {

    public static final String DASHBOARD = "dashboard";
    public static final String STUDENTS = "students";
    public static final String MANAGEMENT = "management";

    private GuiNavigation() {
    }

    public static String sectionTitle(String view) {
        return switch (view) {
            case DASHBOARD -> "Dashboard";
            case STUDENTS -> "Students";
            case MANAGEMENT -> "Student management";
            default -> throw new IllegalArgumentException("Unknown view: " + view);
        };
    }

    public static boolean isKnownView(String view) {
        return DASHBOARD.equals(view) || STUDENTS.equals(view) || MANAGEMENT.equals(view);
    }
}
