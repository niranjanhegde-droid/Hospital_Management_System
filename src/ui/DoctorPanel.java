package ui;

import dao.DoctorDAO;
import model.Doctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DoctorPanel extends JPanel {

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField = new JTextField(15);
    private final JComboBox<String> specializationBox = new JComboBox<>(Specializations.LIST);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField fromField = new JTextField(6); // HH:MM
    private final JTextField toField = new JTextField(6);   // HH:MM
    private final JPasswordField passwordField = new JPasswordField(15);

    private int selectedDoctorId = -1;

    public DoctorPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.APP_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formCard = UiUtil.card("Doctor Details");
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        specializationBox.setFont(Theme.FONT_BODY);

        addFormRow(formPanel, gbc, 0, "Name:", nameField);
        addFormRow(formPanel, gbc, 1, "Specialization:", specializationBox);
        addFormRow(formPanel, gbc, 2, "Phone:", phoneField);
        addFormRow(formPanel, gbc, 3, "Available From (HH:MM):", fromField);
        addFormRow(formPanel, gbc, 4, "Available To (HH:MM):", toField);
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

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Specialization", "Phone", "From", "To"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiUtil.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        JPanel tableCard = UiUtil.card("All Doctors");
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        addBtn.addActionListener(e -> addDoctor());
        updateBtn.addActionListener(e -> updateDoctor());
        deleteBtn.addActionListener(e -> deleteDoctor());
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
        selectedDoctorId = (int) tableModel.getValueAt(row, 0);
        nameField.setText((String) tableModel.getValueAt(row, 1));
        specializationBox.setSelectedItem(tableModel.getValueAt(row, 2));
        phoneField.setText((String) tableModel.getValueAt(row, 3));
        fromField.setText((String) tableModel.getValueAt(row, 4));
        toField.setText((String) tableModel.getValueAt(row, 5));
        passwordField.setText("");
    }

    private void addDoctor() {
        try {
            Doctor d = readFormAsDoctor();
            String password = new String(passwordField.getPassword());
            if (password.isEmpty()) {
                throw new IllegalArgumentException("Please set a password for this doctor's login.");
            }
            d.setPassword(password);
            doctorDAO.addDoctor(d);
            JOptionPane.showMessageDialog(this, "Doctor added successfully.");
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDoctor() {
        if (selectedDoctorId == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor from the table first.");
            return;
        }
        try {
            Doctor d = readFormAsDoctor();
            d.setDoctorId(selectedDoctorId);
            // Password is intentionally left untouched by updates made here —
            // only the doctor themselves changes their own password.
            doctorDAO.updateDoctor(d);
            JOptionPane.showMessageDialog(this, "Doctor updated successfully.");
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDoctor() {
        if (selectedDoctorId == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this doctor? This also removes their appointments.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            doctorDAO.deleteDoctor(selectedDoctorId);
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Sets/resets the password for the selected doctor — mainly for accounts created before login required one. */
    private void setPassword() {
        if (selectedDoctorId == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor from the table first.");
            return;
        }
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type the new password into the Password field first.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            doctorDAO.setPassword(selectedDoctorId, password);
            JOptionPane.showMessageDialog(this, "Password updated for this doctor.");
            passwordField.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Doctor readFormAsDoctor() {
        String name = nameField.getText().trim();
        String specialization = (String) specializationBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String from = fromField.getText().trim();
        String to = toField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || from.isEmpty() || to.isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }

        try {
            LocalTime f = LocalTime.parse(from);
            LocalTime t = LocalTime.parse(to);
            if (!f.isBefore(t)) {
                throw new IllegalArgumentException("'Available From' must be earlier than 'Available To'.");
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Times must be in HH:MM 24-hour format, e.g. 09:00.");
        }

        Doctor d = new Doctor();
        d.setName(name);
        d.setSpecialization(specialization);
        d.setPhone(phone);
        d.setAvailableFrom(from);
        d.setAvailableTo(to);
        return d;
    }

    private void clearForm() {
        selectedDoctorId = -1;
        nameField.setText("");
        specializationBox.setSelectedIndex(0);
        phoneField.setText("");
        fromField.setText("");
        toField.setText("");
        passwordField.setText("");
        table.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Doctor> doctors = doctorDAO.getAllDoctors();
            for (Doctor d : doctors) {
                tableModel.addRow(new Object[]{
                        d.getDoctorId(), d.getName(), d.getSpecialization(), d.getPhone(),
                        d.getAvailableFrom(), d.getAvailableTo()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
