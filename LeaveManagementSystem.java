import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

class Employee {
    int id;
    String name;
    int leaveBalance;

    public Employee(int id, String name, int leaveBalance) {
        this.id = id;
        this.name = name;
        this.leaveBalance = leaveBalance;
    }
}

class LeaveRequest {
    int empId;
    String empName;
    int daysRequested;
    String status;

    public LeaveRequest(int empId, String empName, int daysRequested) {
        this.empId = empId;
        this.empName = empName;
        this.daysRequested = daysRequested;
        this.status = "Pending";
    }
}

public class LeaveManagementSystem {
    private static final java.util.List<Employee> employees = new ArrayList<>();
    private static final java.util.List<LeaveRequest> requests = new ArrayList<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LeaveManagementSystem::showLoginScreen);
    }

    // ---------- LOGIN SCREEN ----------
    private static void showLoginScreen() {
        JFrame loginFrame = new JFrame("Login - Leave Management System");
        loginFrame.setSize(400, 200);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JButton empBtn = new JButton("Login as Employee");
        JButton adminBtn = new JButton("Login as Admin");

        panel.add(new JLabel("Employee ID (for employee login):"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(empBtn);
        panel.add(adminBtn);

        empBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String name = nameField.getText();
                Employee emp = findEmployee(id);
                if (emp != null && emp.name.equalsIgnoreCase(name)) {
                    loginFrame.dispose();
                    showEmployeeUI(emp);
                } else {
                    JOptionPane.showMessageDialog(loginFrame, "Employee not found!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(loginFrame, "Invalid input!");
            }
        });

        adminBtn.addActionListener(e -> {
            loginFrame.dispose();
            showAdminUI();
        });

        loginFrame.add(panel);
        loginFrame.setVisible(true);
    }

    // ---------- EMPLOYEE UI ----------
    private static void showEmployeeUI(Employee emp) {
        JFrame empFrame = new JFrame("Employee Panel - " + emp.name);
        empFrame.setSize(600, 400);
        empFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        empFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // TOP: Show Leave Balance
        JLabel balanceLabel = new JLabel("Leave Balance: " + emp.leaveBalance);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(balanceLabel, BorderLayout.NORTH);

        // CENTER: Table for leave requests
        DefaultTableModel reqModel = new DefaultTableModel(
                new String[]{"Days Requested", "Status"}, 0);
        JTable reqTable = new JTable(reqModel);

        // Load employee requests
        for (LeaveRequest r : requests) {
            if (r.empId == emp.id) {
                reqModel.addRow(new Object[]{r.daysRequested, r.status});
            }
        }
        JScrollPane scrollPane = new JScrollPane(reqTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // BOTTOM: Request form + buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JTextField daysField = new JTextField(5);
        JButton reqBtn = new JButton("Request Leave");
        JButton logoutBtn = new JButton("Logout");

        bottomPanel.add(new JLabel("Leave Days:"));
        bottomPanel.add(daysField);
        bottomPanel.add(reqBtn);
        bottomPanel.add(logoutBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Request button action
        reqBtn.addActionListener(e -> {
            try {
                int days = Integer.parseInt(daysField.getText());
                LeaveRequest req = new LeaveRequest(emp.id, emp.name, days);
                requests.add(req);
                reqModel.addRow(new Object[]{days, "Pending"});
                daysField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(empFrame, "Invalid input!");
            }
        });

        // Logout button action
        logoutBtn.addActionListener(e -> {
            empFrame.dispose();
            showLoginScreen();
        });

        empFrame.add(panel);
        empFrame.setVisible(true);
    }


    // ---------- ADMIN UI ----------
    private static void showAdminUI() {
        JFrame adminFrame = new JFrame("Admin Panel");
        adminFrame.setSize(800, 500);
        adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminFrame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // Employees Tab
        JPanel empPanel = new JPanel(new BorderLayout());
        DefaultTableModel empModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Leave Balance"}, 0);
        JTable empTable = new JTable(empModel);

        // load existing employees
        for (Employee e : employees) {
            empModel.addRow(new Object[]{e.id, e.name, e.leaveBalance});
        }

        JScrollPane empScroll = new JScrollPane(empTable);
        JPanel empForm = new JPanel();
        JTextField empIdField = new JTextField(5);
        JTextField empNameField = new JTextField(10);
        JTextField empLeaveField = new JTextField(5);
        JButton addEmpBtn = new JButton("Add Employee");

        empForm.add(new JLabel("ID:"));
        empForm.add(empIdField);
        empForm.add(new JLabel("Name:"));
        empForm.add(empNameField);
        empForm.add(new JLabel("Leaves:"));
        empForm.add(empLeaveField);
        empForm.add(addEmpBtn);

        empPanel.add(empScroll, BorderLayout.CENTER);
        empPanel.add(empForm, BorderLayout.SOUTH);

        addEmpBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(empIdField.getText());
                String name = empNameField.getText();
                int balance = Integer.parseInt(empLeaveField.getText());
                Employee emp = new Employee(id, name, balance);
                employees.add(emp);
                empModel.addRow(new Object[]{id, name, balance});
                empIdField.setText("");
                empNameField.setText("");
                empLeaveField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(adminFrame, "Invalid input!");
            }
        });

        // Requests Tab
        JPanel reqPanel = new JPanel(new BorderLayout());
        DefaultTableModel reqModel = new DefaultTableModel(
                new String[]{"Emp ID", "Name", "Days", "Status"}, 0);
        JTable reqTable = new JTable(reqModel);

        // load requests
        for (LeaveRequest r : requests) {
            reqModel.addRow(new Object[]{r.empId, r.empName, r.daysRequested, r.status});
        }

        JScrollPane reqScroll = new JScrollPane(reqTable);
        JPanel reqBtns = new JPanel();
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        reqBtns.add(approveBtn);
        reqBtns.add(rejectBtn);

        reqPanel.add(reqScroll, BorderLayout.CENTER);
        reqPanel.add(reqBtns, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> updateRequest(reqTable, reqModel, "Approved", empModel));
        rejectBtn.addActionListener(e -> updateRequest(reqTable, reqModel, "Rejected", empModel));

        tabs.add("Employees", empPanel);
        tabs.add("Leave Requests", reqPanel);

        adminFrame.add(tabs, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            adminFrame.dispose();  // close admin window
            showLoginScreen();     // go back to login screen
        });
        adminFrame.add(logoutBtn, BorderLayout.SOUTH);

        adminFrame.setVisible(true);
    }

    private static Employee findEmployee(int id) {
        for (Employee e : employees) {
            if (e.id == id) return e;
        }
        return null;
    }

    private static void updateRequest(JTable reqTable, DefaultTableModel reqModel,
                                      String status, DefaultTableModel empModel) {
        int row = reqTable.getSelectedRow();
        if (row >= 0) {
            int empId = (int) reqModel.getValueAt(row, 0);
            int days = (int) reqModel.getValueAt(row, 2);
            Employee emp = findEmployee(empId);

            if (status.equals("Approved")) {
                if (emp.leaveBalance >= days) {
                    emp.leaveBalance -= days;
                    reqModel.setValueAt("Approved", row, 3);
                    updateEmployeeTable(emp, empModel);
                } else {
                    JOptionPane.showMessageDialog(null, "Insufficient leave balance!");
                }
            } else {
                reqModel.setValueAt("Rejected", row, 3);
            }
            reqModel.fireTableDataChanged();
        } else {
            JOptionPane.showMessageDialog(null, "Select a request!");
        }
    }

    private static void updateEmployeeTable(Employee emp, DefaultTableModel empModel) {
        for (int i = 0; i < empModel.getRowCount(); i++) {
            if ((int) empModel.getValueAt(i, 0) == emp.id) {
                empModel.setValueAt(emp.leaveBalance, i, 2);
                break;
            }
        }
        empModel.fireTableDataChanged();
    }
}
