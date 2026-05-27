import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TaskManagerWindow extends JFrame {

    JTable table;
    DefaultTableModel model;

    public TaskManagerWindow() {

        setTitle("Task Manager");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));

        // TITLE
        JLabel title = new JLabel("TASK MANAGER", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(52, 73, 94));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // TABLE
        model = new DefaultTableModel();

        model.setColumnIdentifiers(
                new String[]{
                        "ID",
                        "Task",
                        "Status"
                }
        );

        table = new JTable(model);

        table.setRowHeight(30);

        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        JScrollPane scrollPane = new JScrollPane(table);

        // BUTTONS
        JButton addButton = new JButton("Add Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton refreshButton = new JButton("Refresh");

        styleButton(addButton, new Color(46, 204, 113));
        styleButton(deleteButton, new Color(231, 76, 60));
        styleButton(refreshButton, new Color(52, 152, 219));

        JPanel buttonPanel = new JPanel();

        buttonPanel.setBackground(new Color(245, 245, 245));

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // ADD COMPONENTS
        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addTask());

        deleteButton.addActionListener(e -> deleteTask());

        refreshButton.addActionListener(e -> loadTasks());

        loadTasks();
    }

    // BUTTON DESIGN
    private void styleButton(JButton button, Color color) {

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(new Font("Arial", Font.BOLD, 14));

        button.setPreferredSize(new Dimension(140, 40));
    }

    // LOAD TASKS
    private void loadTasks() {

        model.setRowCount(0);

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "SELECT * FROM tasks";

            Statement stmt =
                    conn.createStatement();

            ResultSet rs =
                    stmt.executeQuery(sql);

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("id"),

                        rs.getString("title"),

                        rs.getString("status")
                });
            }

            conn.close();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    // ADD TASK
    private void addTask() {

        JTextField taskField = new JTextField();

        String[] statuses = {
                "Pending",
                "In Progress",
                "Completed"
        };

        JComboBox<String> statusBox =
                new JComboBox<>(statuses);

        JPanel panel = new JPanel(new GridLayout(0, 1));

        panel.add(new JLabel("Task Name:"));
        panel.add(taskField);

        panel.add(new JLabel("Status:"));
        panel.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add Task",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String task = taskField.getText();

            String status =
                    statusBox.getSelectedItem().toString();

            if (task.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Task cannot be empty!"
                );

                return;
            }

            try {

                Connection conn =
                        DatabaseConnection.getConnection();

                String sql =
                        "INSERT INTO tasks(title,status) VALUES(?,?)";

                PreparedStatement pstmt =
                        conn.prepareStatement(sql);

                pstmt.setString(1, task);

                pstmt.setString(2, status);

                pstmt.executeUpdate();

                conn.close();

                loadTasks();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage()
                );
            }
        }
    }

    // DELETE TASK
    private void deleteTask() {

        int row =
                table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select task first!"
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected task?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id =
                (int) model.getValueAt(row, 0);

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "DELETE FROM tasks WHERE id=?";

            PreparedStatement pstmt =
                    conn.prepareStatement(sql);

            pstmt.setInt(1, id);

            pstmt.executeUpdate();

            conn.close();

            loadTasks();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }
}