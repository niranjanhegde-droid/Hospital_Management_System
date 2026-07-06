package ui;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import model.Appointment;
import model.Doctor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Doctor-facing dashboard. A doctor logs in (selects their name) and can:
 *  - see only their own appointments,
 *  - mark an appointment Completed or Cancelled,
 *  - edit their own available hours (schedule).
 * This is what makes appointments "doctor manageable" rather than receptionist-only.
 *
 * This is a JPanel swapped into the single persistent AppWindow, so logging
 * out never touches the window's size or maximized state.
 */
public class DoctorDashboard extends JPanel {

    private final AppWindow appWindow;
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final Doctor doctor;

    private DefaultTableModel tableModel;
    private JTable table;
    private int selectedAppointmentId = -1;

    private final JTextField fromField = new JTextField(6);
    private final JTextField toField = new JTextField(6);

    public DoctorDashboard(AppWindow appWindow, Doctor doctor) {
        this.appWindow = appWindow;
        this.doctor = doctor;
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setBackground(Theme.APP_BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        content.add(buildSchedulePanel(), BorderLayout.NORTH);
        content.add(buildAppointmentsPanel(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Dr. " + doctor.getName() + "  \u2022  " + doctor.getSpecialization(),
                AppIcons.doctor(Color.WHITE), SwingConstants.LEFT);
        title.setIconTextGap(10);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("My Appointments & Schedule");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(0xCFEFEA));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(subtitle);
        header.add(textPanel, BorderLayout.WEST);

        JButton logoutBtn = new RoundedButton("Log Out", Theme.DANGER);
        logoutBtn.setIcon(AppIcons.logout(Color.WHITE));
        logoutBtn.setIconTextGap(8);
        logoutBtn.setHorizontalTextPosition(SwingConstants.RIGHT);
        logoutBtn.addActionListener(e -> appWindow.showLogin());
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JPanel buildSchedulePanel() {
        JPanel card = UiUtil.card("My Available Hours");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fromField.setText(doctor.getAvailableFrom());
        toField.setText(doctor.getAvailableTo());

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Available From (HH:MM):"), gbc);
        gbc.gridx = 1;
        form.add(fromField, gbc);
        gbc.gridx = 2; gbc.gridy = 0;
        form.add(new JLabel("Available To (HH:MM):"), gbc);
        gbc.gridx = 3;
        form.add(toField, gbc);

        RoundedButton saveBtn = new RoundedButton("Save Schedule", Theme.ACCENT_GREEN);
        gbc.gridx = 4; gbc.gridy = 0;
        form.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> saveSchedule());

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void saveSchedule() {
        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        try {
            LocalTime f = LocalTime.parse(from);
            LocalTime t = LocalTime.parse(to);
            if (!f.isBefore(t)) {
                throw new IllegalArgumentException("'Available From' must be earlier than 'Available To'.");
            }
            doctor.setAvailableFrom(from);
            doctor.setAvailableTo(to);
            doctorDAO.updateDoctor(doctor);
            JOptionPane.showMessageDialog(this, "Schedule updated. New bookings will use these hours.");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Times must be in HH:MM 24-hour format, e.g. 09:00.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildAppointmentsPanel() {
        JPanel card = UiUtil.card("My Appointments");

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Patient", "Date", "Time", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiUtil.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            selectedAppointmentId = row == -1 ? -1 : (int) tableModel.getValueAt(row, 0);
        });

        RoundedButton completeBtn = new RoundedButton("Mark Completed", Theme.ACCENT_GREEN);
        completeBtn.setIcon(AppIcons.checkmark(Color.WHITE));
        completeBtn.setIconTextGap(8);
        completeBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton cancelBtn = new RoundedButton("Cancel Appointment", Theme.DANGER);
        cancelBtn.setIcon(AppIcons.cancel(Color.WHITE));
        cancelBtn.setIconTextGap(8);
        cancelBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton refreshBtn = RoundedButton.outline("Refresh", Theme.PRIMARY);
        refreshBtn.setIcon(AppIcons.refresh(Theme.PRIMARY));
        refreshBtn.setIconTextGap(8);
        refreshBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        completeBtn.addActionListener(e -> setStatus("COMPLETED"));
        cancelBtn.addActionListener(e -> setStatus("CANCELLED"));
        refreshBtn.addActionListener(e -> refreshTable());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);
        btnPanel.add(completeBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(refreshBtn);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private void setStatus(String status) {
        if (selectedAppointmentId == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return;
        }
        try {
            appointmentDAO.updateStatus(selectedAppointmentId, status);
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Appointment> appointments = appointmentDAO.getAppointmentsByDoctor(doctor.getDoctorId());
            for (Appointment a : appointments) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getPatientName(), a.getAppointmentDate(),
                        a.getAppointmentTime(), a.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
