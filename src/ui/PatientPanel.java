package ui;

import dao.PatientDAO;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PatientPanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField = new JTextField(15);
    private final JTextField ageField = new JTextField(5);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = new JTextField(12);
    private final JTextField addressField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(15);

    private int selectedPatientId = -1;

    public PatientPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.APP_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formCard = UiUtil.card("Patient Details");
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(formPanel, gbc, 0, "Name:", nameField);
        addFormRow(formPanel, gbc, 1, "Age:", ageField);
        addFormRow(formPanel, gbc, 2, "Gender:", genderBox);
        addFormRow(formPanel, gbc, 3, "Phone:", phoneField);
        addFormRow(formPanel, gbc, 4, "Address:", addressField);
        addFormRow(formPanel, gbc, 5, "Password (for Add / Set Password):", passwordField);

        RoundedButton addBtn = new RoundedButton("Add", Theme.PRIMARY);
        addBtn.setIcon(AppIcons.plus(Color.WHITE));
        addBtn.setIconTextGap(6);
        RoundedButton updateBtn = new RoundedButton("Update", Theme.ACCENT);
        RoundedButton deleteBtn = new RoundedButton("Delete", Theme.DANGER);
        RoundedButton setPasswordBtn = RoundedButton.outline("Set Password", Theme.PRIMARY);
        RoundedButton clearBtn = RoundedButton.outline("Clear", Theme.TEXT_MUTED);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnPanel.setOpaque(false);
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(setPasswordBtn);
        btnPanel.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);
        formCard.add(formPanel, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Age", "Gender", "Phone", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiUtil.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        JPanel tableCard = UiUtil.card("All Patients");
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        addBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());
        setPasswordBtn.addActionListener(e -> setPassword());
        clearBtn.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }
        selectedPatientId = (int) tableModel.getValueAt(row, 0);
        nameField.setText((String) tableModel.getValueAt(row, 1));
        ageField.setText(tableModel.getValueAt(row, 2).toString());
        genderBox.setSelectedItem(tableModel.getValueAt(row, 3));
        phoneField.setText((String) tableModel.getValueAt(row, 4));
        addressField.setText((String) tableModel.getValueAt(row, 5));
        passwordField.setText("");
    }

    private void addPatient() {
        try {
            String name = nameField.getText().trim();
            if (patientDAO.nameExists(name)) {
                JOptionPane.showMessageDialog(this,
                        "A patient with that name already exists. Use a slightly different name "
                                + "(e.g. add a last name) so logins aren't ambiguous.",
                        "Name Already Used", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Patient p = readFormAsPatient();
            String password = new String(passwordField.getPassword());
            if (password.isEmpty()) {
                throw new IllegalArgumentException("Please set a password for this patient's login.");
            }
            p.setPassword(password);
            patientDAO.addPatient(p);
            JOptionPane.showMessageDialog(this, "Patient added successfully.");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePatient() {
        if (selectedPatientId == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return;
        }
        try {
            Patient p = readFormAsPatient();
            p.setPatientId(selectedPatientId);
            // Password is intentionally left untouched by updates made here —
            // only the patient themselves changes their own password.
            patientDAO.updatePatient(p);
            JOptionPane.showMessageDialog(this, "Patient updated successfully.");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePatient() {
        if (selectedPatientId == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this patient? This also removes their appointments.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            patientDAO.deletePatient(selectedPatientId);
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Sets/resets the password for the selected patient — mainly for accounts created before login required one. */
    private void setPassword() {
        if (selectedPatientId == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return;
        }
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type the new password into the Password field first.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            patientDAO.setPassword(selectedPatientId, password);
            JOptionPane.showMessageDialog(this, "Password updated for this patient.");
            passwordField.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Patient readFormAsPatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty()) {
            throw new IllegalArgumentException("Name, Age, and Phone are required fields.");
        }
        int age = Integer.parseInt(ageText);
        if (age <= 0 || age > 130) {
            throw new IllegalArgumentException("Please enter a realistic age.");
        }

        Patient p = new Patient();
        p.setName(name);
        p.setAge(age);
        p.setGender(gender);
        p.setPhone(phone);
        p.setAddress(address);
        return p;
    }

    private void clearForm() {
        selectedPatientId = -1;
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        passwordField.setText("");
        table.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Patient> patients = patientDAO.getAllPatients();
            for (Patient p : patients) {
                tableModel.addRow(new Object[]{
                        p.getPatientId(), p.getName(), p.getAge(), p.getGender(), p.getPhone(), p.getAddress()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
