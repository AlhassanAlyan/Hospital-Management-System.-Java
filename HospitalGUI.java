import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

// Patient Class with full requirement support
class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    String id, name, doctor;
    List<String> medicalHistory = new ArrayList<>(); // To store diagnosis and treatment

    public Patient(String id, String name) {
        this.id = id;
        this.name = name;
        this.doctor = "Not Assigned";
    }

    public void addRecord(String diagnosis, String treatment) {
        medicalHistory.add("Diagnosis: " + diagnosis + " | Treatment: " + treatment); //[cite: 6]
    }
}

public class HospitalGUI {
    private static Map<String, Patient> database = new HashMap<>();
    private static final String FILE_NAME = "hospital_data.bin";
    private static DefaultTableModel tableModel;
    private static String currentRole = "";

    public static void main(String[] args) {
        loadData();
        showLoginWindow();
    }

    public static void showLoginWindow() {
        JFrame loginFrame = new JFrame("Secure Login");
        loginFrame.setSize(350, 200);
        loginFrame.setLayout(new GridLayout(3, 2, 10, 10));
        loginFrame.setLocationRelativeTo(null);
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        loginFrame.add(new JLabel(" Username:")); loginFrame.add(userField);
        loginFrame.add(new JLabel(" Password:")); loginFrame.add(passField);
        loginFrame.add(new JLabel("")); loginFrame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            if (userField.getText().equals("admin") && new String(passField.getPassword()).equals("admin")) {
                currentRole = "ADMIN"; loginFrame.dispose(); showMainWindow();
            } else if (userField.getText().equals("staff") && new String(passField.getPassword()).equals("123")) {
                currentRole = "STAFF"; loginFrame.dispose(); showMainWindow();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid Access!");
            }
        });
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setVisible(true);
    }

    public static void showMainWindow() {
        JFrame mainFrame = new JFrame("Hospital System - Role: " + currentRole);
        mainFrame.setSize(800, 500);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setLocationRelativeTo(null);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Registration & Assignment"));
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField docField = new JTextField();
        inputPanel.add(new JLabel("Patient ID:")); inputPanel.add(idField);
        inputPanel.add(new JLabel("Patient Name:")); inputPanel.add(nameField);
        inputPanel.add(new JLabel("Assign Doctor:")); inputPanel.add(docField);

        // Table
        String[] cols = {"ID", "Name", "Assigned Doctor"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        refreshTable();

        // Control Buttons
        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add/Update Patient");
        JButton diagBtn = new JButton("Add Diagnosis & Treatment"); // Requirement #3[cite: 6]
        JButton viewBtn = new JButton("Show Patient History"); // Requirement #4[cite: 6]
        JButton deleteBtn = new JButton("Delete Record");

        if (currentRole.equals("STAFF")) deleteBtn.setEnabled(false);

        // 1 & 2. Add and Assign Logic
        addBtn.addActionListener(e -> {
            String id = idField.getText();
            if (!id.isEmpty()) {
                Patient p = database.getOrDefault(id, new Patient(id, nameField.getText()));
                if (!nameField.getText().isEmpty()) p.name = nameField.getText();
                if (!docField.getText().isEmpty()) p.doctor = docField.getText();
                database.put(id, p);
                saveData(); refreshTable();
                JOptionPane.showMessageDialog(mainFrame, "Data Saved!");
            }
        });

        // 3. Store Diagnosis and Treatment Logic[cite: 6]
        diagBtn.addActionListener(e -> {
            String id = idField.getText();
            if (database.containsKey(id)) {
                String diag = JOptionPane.showInputDialog(mainFrame, "Enter Diagnosis:");
                String treat = JOptionPane.showInputDialog(mainFrame, "Enter Treatment/Medicine:");
                if (diag != null && treat != null) {
                    database.get(id).addRecord(diag, treat);
                    saveData();
                    JOptionPane.showMessageDialog(mainFrame, "Medical Record Added!");
                }
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Please enter a valid Patient ID first.");
            }
        });

        // 4. Show History Logic[cite: 6]
        viewBtn.addActionListener(e -> {
            String id = idField.getText();
            if (database.containsKey(id)) {
                Patient p = database.get(id);
                StringBuilder history = new StringBuilder("Medical History for " + p.name + ":\n");
                if (p.medicalHistory.isEmpty()) history.append("No records found.");
                else p.medicalHistory.forEach(r -> history.append("- ").append(r).append("\n"));
                JOptionPane.showMessageDialog(mainFrame, history.toString());
            }
        });

        deleteBtn.addActionListener(e -> {
            if (database.remove(idField.getText()) != null) {
                saveData(); refreshTable();
            }
        });

        btnPanel.add(addBtn); btnPanel.add(diagBtn); btnPanel.add(viewBtn); btnPanel.add(deleteBtn);
        mainFrame.add(inputPanel, BorderLayout.NORTH);
        mainFrame.add(new JScrollPane(table), BorderLayout.CENTER);
        mainFrame.add(btnPanel, BorderLayout.SOUTH);
        mainFrame.setVisible(true);
    }

    private static void refreshTable() {
        if (tableModel != null) {
            tableModel.setRowCount(0);
            database.values().forEach(p -> tableModel.addRow(new Object[]{p.id, p.name, p.doctor}));
        }
    }

    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(database);
        } catch (Exception e) {}
    }

    private static void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            database = (Map<String, Patient>) ois.readObject();
        } catch (Exception e) { database = new HashMap<>(); }
    }
}