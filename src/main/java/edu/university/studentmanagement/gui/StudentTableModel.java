package edu.university.studentmanagement.gui;

import edu.university.studentmanagement.api.dto.StudentResponse;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Table model for the students returned by the API.
 */
public class StudentTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
            "Student ID", "First Name", "Last Name", "Email", "Major"
    };

    private final List<StudentResponse> students = new ArrayList<>();

    @Override
    public int getRowCount() {
        return students.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        StudentResponse student = students.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> student.studentId();
            case 1 -> student.firstName();
            case 2 -> student.lastName();
            case 3 -> student.email();
            case 4 -> student.major();
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void setStudents(List<StudentResponse> updatedStudents) {
        students.clear();
        students.addAll(updatedStudents);
        fireTableDataChanged();
    }

    public StudentResponse getStudentAt(int rowIndex) {
        return students.get(rowIndex);
    }

    public int indexOfStudentId(String studentId) {
        for (int index = 0; index < students.size(); index++) {
            if (students.get(index).studentId().equals(studentId)) {
                return index;
            }
        }
        return -1;
    }
}
