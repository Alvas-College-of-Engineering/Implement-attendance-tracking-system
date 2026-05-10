import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

class SubjectAttendance {
    private final String subjectName;
    private int totalClasses;
    private int attendedClasses;

    public SubjectAttendance(String subjectName, int totalClasses, int attendedClasses) {
        this.subjectName = subjectName;
        this.totalClasses = Math.max(totalClasses, 0);
        this.attendedClasses = Math.max(Math.min(attendedClasses, this.totalClasses), 0);
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    public double getAttendancePercentage() {
        if (totalClasses == 0) {
            return 0.0;
        }
        return (attendedClasses * 100.0) / totalClasses;
    }

    public boolean isEligible(double minimumPercentage) {
        return getAttendancePercentage() >= minimumPercentage;
    }

    public void updateAttendance(int additionalTotal, int additionalAttended) {
        if (additionalTotal < 0 || additionalAttended < 0) {
            return;
        }
        this.totalClasses += additionalTotal;
        this.attendedClasses += Math.min(additionalAttended, additionalTotal);
    }
}

class Student {
    private final String name;
    private final Map<String, SubjectAttendance> attendanceMap = new LinkedHashMap<>();

    public Student(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addSubjectAttendance(SubjectAttendance subjectAttendance) {
        attendanceMap.put(subjectAttendance.getSubjectName(), subjectAttendance);
    }

    public Iterable<SubjectAttendance> getSubjectAttendances() {
        return attendanceMap.values();
    }

    public double calculateAverageAttendance() {
        if (attendanceMap.isEmpty()) {
            return 0.0;
        }
        double percentageSum = 0.0;
        for (SubjectAttendance record : attendanceMap.values()) {
            percentageSum += record.getAttendancePercentage();
        }
        return percentageSum / attendanceMap.size();
    }

    public boolean isOverallEligible(double minimumPercentage) {
        if (attendanceMap.isEmpty()) {
            return false;
        }
        for (SubjectAttendance record : attendanceMap.values()) {
            if (!record.isEligible(minimumPercentage)) {
                return false;
            }
        }
        return true;
    }

    public void displayReport(double minimumPercentage) {
        System.out.println("\nAttendance report for: " + name);
        System.out.println("------------------------------------------------");
        System.out.printf("%-20s %-15s %-15s %-10s %-10s%n", "Subject", "Attended", "Total", "Percent", "Status");

        for (SubjectAttendance record : attendanceMap.values()) {
            String status = record.isEligible(minimumPercentage) ? "Eligible" : "Not Eligible";
            System.out.printf(
                "%-20s %-15d %-15d %-9.2f%% %-10s%n",
                record.getSubjectName(),
                record.getAttendedClasses(),
                record.getTotalClasses(),
                record.getAttendancePercentage(),
                status
            );
        }

        System.out.println("------------------------------------------------");
        System.out.printf("Average attendance: %.2f%%%n", calculateAverageAttendance());
        System.out.println("Overall eligibility: " + (isOverallEligible(minimumPercentage) ? "Eligible" : "Not Eligible"));
    }
}

public class AttendanceTracker {
    private static final double DEFAULT_MINIMUM_PERCENTAGE = 75.0;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--cli")) {
            runConsole();
        } else {
            SwingUtilities.invokeLater(AttendanceTracker::createAndShowGui);
        }
    }

    private static void runConsole() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Attendance Tracking System");
        System.out.print("Enter minimum attendance percentage required for eligibility (or press Enter for 75%): ");
        String minimumInput = scanner.nextLine().trim();
        double minimumPercentage = parsePercentageOrDefault(minimumInput, DEFAULT_MINIMUM_PERCENTAGE);

        System.out.print("Enter number of students to record: ");
        int studentCount = readPositiveInteger(scanner);

        for (int i = 1; i <= studentCount; i++) {
            System.out.println("\nStudent " + i + " details:");
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            Student student = new Student(name.isEmpty() ? "Unknown Student" : name);

            System.out.print("Number of subjects: ");
            int subjectCount = readPositiveInteger(scanner);

            for (int j = 1; j <= subjectCount; j++) {
                System.out.println("\nSubject " + j + " details:");
                System.out.print("Subject name: ");
                String subjectName = scanner.nextLine().trim();
                if (subjectName.isEmpty()) {
                    subjectName = "Subject " + j;
                }
                System.out.print("Total classes held: ");
                int totalClasses = readNonNegativeInteger(scanner);
                System.out.print("Classes attended: ");
                int attendedClasses = readNonNegativeInteger(scanner);

                SubjectAttendance attendance = new SubjectAttendance(subjectName, totalClasses, attendedClasses);
                student.addSubjectAttendance(attendance);
            }

            student.displayReport(minimumPercentage);
        }

        scanner.close();
        System.out.println("\nAttendance tracking complete.");
    }

    private static void createAndShowGui() {
        JFrame frame = new JFrame("Attendance Tracking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.add(new JLabel("Student Name:"));
        JTextField studentNameField = new JTextField(18);
        topPanel.add(studentNameField);
        topPanel.add(new JLabel("Minimum Attendance (%):"));
        SpinnerNumberModel percentageModel = new SpinnerNumberModel(DEFAULT_MINIMUM_PERCENTAGE, 0.0, 100.0, 1.0);
        JSpinner minimumSpinner = new JSpinner(percentageModel);
        topPanel.add(minimumSpinner);

        contentPane.add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"Subject", "Total Classes", "Attended Classes"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1 || columnIndex == 2) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        JTable subjectTable = new JTable(tableModel);
        subjectTable.setFillsViewportHeight(true);
        JScrollPane tableScrollPane = new JScrollPane(subjectTable);

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.add(new JLabel("Subjects"), BorderLayout.NORTH);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        JPanel subjectButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton addSubjectButton = new JButton("Add Subject");
        JButton removeSubjectButton = new JButton("Remove Selected");
        subjectButtons.add(addSubjectButton);
        subjectButtons.add(removeSubjectButton);
        centerPanel.add(subjectButtons, BorderLayout.SOUTH);

        contentPane.add(centerPanel, BorderLayout.CENTER);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane reportScrollPane = new JScrollPane(reportArea);
        reportScrollPane.setPreferredSize(new Dimension(780, 220));

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.add(reportScrollPane, BorderLayout.CENTER);

        JButton calculateButton = new JButton("Calculate Attendance");
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.add(calculateButton);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        contentPane.add(bottomPanel, BorderLayout.SOUTH);

        addSubjectButton.addActionListener(e -> tableModel.addRow(new Object[]{"New Subject", 0, 0}));
        removeSubjectButton.addActionListener(e -> {
            int selectedRow = subjectTable.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.removeRow(selectedRow);
            }
        });

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (subjectTable.isEditing()) {
                    subjectTable.getCellEditor().stopCellEditing();
                }

                String studentName = studentNameField.getText().trim();
                if (studentName.isEmpty()) {
                    studentName = "Unknown Student";
                }

                Student student = new Student(studentName);
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    Object subjectNameValue = tableModel.getValueAt(row, 0);
                    Object totalValue = tableModel.getValueAt(row, 1);
                    Object attendedValue = tableModel.getValueAt(row, 2);

                    String subjectName = subjectNameValue != null ? subjectNameValue.toString().trim() : "Subject " + (row + 1);
                    int totalClasses = parseInteger(totalValue, 0);
                    int attendedClasses = parseInteger(attendedValue, 0);

                    if (totalClasses < 0) {
                        totalClasses = 0;
                    }
                    if (attendedClasses < 0) {
                        attendedClasses = 0;
                    }
                    if (attendedClasses > totalClasses) {
                        attendedClasses = totalClasses;
                    }

                    student.addSubjectAttendance(new SubjectAttendance(subjectName.isEmpty() ? "Subject " + (row + 1) : subjectName, totalClasses, attendedClasses));
                }

                reportArea.setText(buildReport(student, (double) minimumSpinner.getValue()));
            }
        });

        frame.setContentPane(contentPane);
        frame.setVisible(true);
    }

    private static int parseInteger(Object value, int fallback) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    private static String buildReport(Student student, double minimumPercentage) {
        StringBuilder builder = new StringBuilder();
        builder.append("Attendance report for: ").append(student.getName()).append("\n");
        builder.append("------------------------------------------------\n");
        builder.append(String.format("%-20s %-15s %-15s %-10s %-10s%n", "Subject", "Attended", "Total", "Percent", "Status"));
        for (SubjectAttendance record : student.getSubjectAttendances()) {
            String status = record.isEligible(minimumPercentage) ? "Eligible" : "Not Eligible";
            builder.append(String.format(
                "%-20s %-15d %-15d %-9.2f%% %-10s%n",
                record.getSubjectName(),
                record.getAttendedClasses(),
                record.getTotalClasses(),
                record.getAttendancePercentage(),
                status
            ));
        }
        builder.append("------------------------------------------------\n");
        builder.append(String.format("Average attendance: %.2f%%%n", student.calculateAverageAttendance()));
        builder.append("Overall eligibility: ").append(student.isOverallEligible(minimumPercentage) ? "Eligible" : "Not Eligible");
        return builder.toString();
    }

    private static double parsePercentageOrDefault(String input, double defaultValue) {
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            double percentage = Double.parseDouble(input);
            if (percentage < 0.0) {
                return defaultValue;
            }
            return percentage;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static int readPositiveInteger(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Please enter a positive whole number: ");
        }
    }

    private static int readNonNegativeInteger(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Please enter a non-negative whole number: ");
        }
    }
}
