package ui;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<Patient> patientBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);  // YYYY-MM-DD
    private final JTextField timeField = new JTextField(6);   // HH:MM
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"SCHEDULED", "COMPLETED", "CANCELLED"});

    private int selectedAppointmentId = -1;

    public AppointmentPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.APP_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formCard = UiUtil.card("Book / Update Appointment");
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(formPanel, gbc, 0, "Patient:", patientBox);
        addFormRow(formPanel, gbc, 1, "Doctor:", doctorBox);
        addFormRow(formPanel, gbc, 2, "Date (YYYY-MM-DD):", dateField);
        addFormRow(formPanel, gbc, 3, "Time (HH:MM):", timeField);
        addFormRow(formPanel, gbc, 4, "Status:", statusBox);

        RoundedButton bookBtn = new RoundedButton("Book Appointment", Theme.PRIMARY);
        bookBtn.setIcon(AppIcons.appointment(Color.WHITE));
        bookBtn.setIconTextGap(8);
        bookBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton updateBtn = new RoundedButton("Update", Theme.ACCENT);
        RoundedButton deleteBtn = new RoundedButton("Delete", Theme.DANGER);
        RoundedButton clearBtn = RoundedButton.outline("Clear", Theme.TEXT_MUTED);

        RoundedButton refreshListsBtn = RoundedButton.outline("Refresh Patients/Doctors", Theme.PRIMARY);
        refreshListsBtn.setIcon(AppIcons.refresh(Theme.PRIMARY));
        refreshListsBtn.setIconTextGap(8);
        refreshListsBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnPanel.setOpaque(false);
        btnPanel.add(bookBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(refreshListsBtn);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);
        formCard.add(formPanel, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiUtil.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        JPanel tableCard = UiUtil.card("All Appointments");
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        bookBtn.addActionListener(e -> bookAppointment());
        updateBtn.addActionListener(e -> updateAppointment());
        deleteBtn.addActionListener(e -> deleteAppointment());
        clearBtn.addActionListener(e -> clearForm());
        refreshListsBtn.addActionListener(e -> loadComboBoxes());

        loadComboBoxes();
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

    /** Call this whenever the Patients or Doctors tab changes data, to keep combo boxes current. */
    public void loadComboBoxes() {
        patientBox.removeAllItems();
        doctorBox.removeAllItems();
        try {
            List<Patient> patients = patientDAO.getAllPatients();
            for (Patient p : patients) {
                patientBox.addItem(p);
            }
            List<Doctor> doctors = doctorDAO.getAllDoctors();
            for (Doctor d : doctors) {
                doctorBox.addItem(d);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }
        selectedAppointmentId = (int) tableModel.getValueAt(row, 0);
        String dateStr = (String) tableModel.getValueAt(row, 3);
        String timeStr = (String) tableModel.getValueAt(row, 4);
        String status = (String) tableModel.getValueAt(row, 5);
        dateField.setText(dateStr);
        timeField.setText(timeStr);
        statusBox.setSelectedItem(status);
        // Select matching patient/doctor in combo boxes by ID, looked up from underlying data
        // (Patient/Doctor name strings in the table aren't enough to match uniquely, so re-fetch the appointment list)
        try {
            for (Appointment a : appointmentDAO.getAllAppointments()) {
                if (a.getAppointmentId() == selectedAppointmentId) {
                    selectComboItemById(patientBox, a.getPatientId());
                    selectComboItemById(doctorBox, a.getDoctorId());
                    break;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectComboItemById(JComboBox<?> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            if (item instanceof Patient && ((Patient) item).getPatientId() == id) {
                box.setSelectedIndex(i);
                return;
            }
            if (item instanceof Doctor && ((Doctor) item).getDoctorId() == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void bookAppointment() {
        try {
            Appointment a = readFormAsAppointment();
            appointmentDAO.bookAppointment(a);
            JOptionPane.showMessageDialog(this, "Appointment booked successfully.");
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAppointment() {
        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return;
        }
        try {
            Appointment a = readFormAsAppointment();
            a.setAppointmentId(selectedAppointmentId);
            appointmentDAO.updateAppointment(a);
            JOptionPane.showMessageDialog(this, "Appointment updated successfully.");
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAppointment() {
        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this appointment?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            appointmentDAO.deleteAppointment(selectedAppointmentId);
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Appointment readFormAsAppointment() {
        Patient patient = (Patient) patientBox.getSelectedItem();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("Please add at least one patient and one doctor first (see other tabs).");
        }
        if (date.isEmpty() || time.isEmpty()) {
            throw new IllegalArgumentException("Date and time are required.");
        }

        try {
            LocalDate parsedDate = LocalDate.parse(date);
            if (parsedDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Appointment date cannot be in the past.");
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date must be in YYYY-MM-DD format.");
        }

        try {
            LocalTime.parse(time);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Time must be in HH:MM 24-hour format, e.g. 14:30.");
        }

        Appointment a = new Appointment();
        a.setPatientId(patient.getPatientId());
        a.setDoctorId(doctor.getDoctorId());
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setStatus(status);
        return a;
    }

    private void clearForm() {
        selectedAppointmentId = -1;
        dateField.setText("");
        timeField.setText("");
        statusBox.setSelectedIndex(0);
        if (patientBox.getItemCount() > 0) patientBox.setSelectedIndex(0);
        if (doctorBox.getItemCount() > 0) doctorBox.setSelectedIndex(0);
        table.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Appointment> appointments = appointmentDAO.getAllAppointments();
            for (Appointment a : appointments) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                        a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
