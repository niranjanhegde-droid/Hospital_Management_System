package ui;

import dao.AppointmentDAO;
import dao.DoctorDAO;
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
import java.util.Set;

/**
 * Patient-facing dashboard.
 *  - Pick a doctor and a date, see that doctor's hours rendered as clickable 30-min slot buttons
 *    (green = open, grey = already booked), click one, and confirm to book.
 *  - See a table of their own appointments and current status (updated live by doctor actions).
 *
 * This is a JPanel swapped into the single persistent AppWindow, so logging
 * out never touches the window's size or maximized state.
 */
public class PatientDashboard extends JPanel {

    private final AppWindow appWindow;
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final Patient patient;

    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JPanel slotGrid = new JPanel();
    private JToggleButton selectedSlotButton = null;
    private String selectedSlotTime = null;

    private DefaultTableModel tableModel;
    private JTable table;

    public PatientDashboard(AppWindow appWindow, Patient patient) {
        this.appWindow = appWindow;
        this.patient = patient;
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(Theme.APP_BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        content.add(buildBookingPanel(), BorderLayout.NORTH);
        content.add(buildMyAppointmentsPanel(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        loadDoctors();
        loadSlots();
        refreshTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel(patient.getName(), AppIcons.patient(Color.WHITE), SwingConstants.LEFT);
        title.setIconTextGap(10);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Book appointments & track your visits");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(0xCFEFEA));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(subtitle);
        header.add(textPanel, BorderLayout.WEST);

        RoundedButton logoutBtn = new RoundedButton("Log Out", Theme.DANGER);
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

    private JPanel buildBookingPanel() {
        JPanel card = UiUtil.card("Book a New Appointment");
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel selectorRow = new JPanel(new GridBagLayout());
        selectorRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        doctorBox.setFont(Theme.FONT_BODY);
        dateField.setText(LocalDate.now().toString());
        doctorBox.addActionListener(e -> loadSlots());

        gbc.gridx = 0; gbc.gridy = 0;
        selectorRow.add(new JLabel("Doctor:"), gbc);
        gbc.gridx = 1;
        selectorRow.add(doctorBox, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        selectorRow.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3;
        selectorRow.add(dateField, gbc);

        RoundedButton loadSlotsBtn = new RoundedButton("Show Available Slots", Theme.PRIMARY);
        loadSlotsBtn.setIcon(AppIcons.clock(Color.WHITE));
        loadSlotsBtn.setIconTextGap(8);
        loadSlotsBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        gbc.gridx = 4; gbc.gridy = 0;
        selectorRow.add(loadSlotsBtn, gbc);
        loadSlotsBtn.addActionListener(e -> loadSlots());

        slotGrid.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 8));
        slotGrid.setOpaque(false);
        slotGrid.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        JScrollPane slotScroll = new JScrollPane(slotGrid);
        slotScroll.setBorder(BorderFactory.createEmptyBorder());
        slotScroll.setPreferredSize(new Dimension(100, 130));
        slotScroll.getViewport().setOpaque(false);
        slotScroll.setOpaque(false);

        JPanel legendRow = buildLegend();

        RoundedButton confirmBtn = new RoundedButton("Confirm Booking", Theme.ACCENT_GREEN);
        confirmBtn.setIcon(AppIcons.checkmark(Color.WHITE));
        confirmBtn.setIconTextGap(8);
        confirmBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        confirmBtn.addActionListener(e -> confirmBooking());
        JPanel confirmWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        confirmWrap.setOpaque(false);
        confirmWrap.add(confirmBtn);

        wrap.add(selectorRow);
        wrap.add(legendRow);
        wrap.add(slotScroll);
        wrap.add(confirmWrap);

        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        legend.setOpaque(false);
        legend.add(legendDot(Theme.SLOT_OPEN_BG, Theme.SLOT_OPEN_BORDER, "Available"));
        legend.add(legendDot(Theme.SLOT_SELECTED_BG, Theme.PRIMARY_DARK, "Selected"));
        legend.add(legendDot(Theme.SLOT_TAKEN_BG, Theme.SLOT_TAKEN_BG, "Booked"));
        return legend;
    }

    private JPanel legendDot(Color fill, Color border, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(14, 14));
        dot.setBackground(fill);
        dot.setBorder(BorderFactory.createLineBorder(border, 1, true));
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SUBTITLE);
        lbl.setForeground(Theme.TEXT_MUTED);
        p.add(dot);
        p.add(lbl);
        return p;
    }

    private void loadDoctors() {
        doctorBox.removeAllItems();
        try {
            List<Doctor> doctors = doctorDAO.getAllDoctors();
            for (Doctor d : doctors) {
                doctorBox.addItem(d);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Builds 30-minute slot buttons spanning the selected doctor's available hours for the chosen date. */
    private void loadSlots() {
        slotGrid.removeAll();
        selectedSlotButton = null;
        selectedSlotTime = null;

        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        String dateText = dateField.getText().trim();

        if (doctor == null) {
            slotGrid.add(new JLabel("No doctors available yet."));
            slotGrid.revalidate();
            slotGrid.repaint();
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            slotGrid.add(new JLabel("Enter a valid date (YYYY-MM-DD) above, then click 'Show Available Slots'."));
            slotGrid.revalidate();
            slotGrid.repaint();
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            slotGrid.add(new JLabel("Please choose today or a future date."));
            slotGrid.revalidate();
            slotGrid.repaint();
            return;
        }

        try {
            Set<String> booked = appointmentDAO.getBookedTimes(doctor.getDoctorId(), dateText);
            LocalTime from = LocalTime.parse(doctor.getAvailableFrom());
            LocalTime to = LocalTime.parse(doctor.getAvailableTo());
            ButtonGroup slotGroup = new ButtonGroup();

            LocalTime cursor = from;
            int count = 0;
            while (cursor.isBefore(to)) {
                String timeStr = cursor.toString();
                boolean taken = booked.contains(timeStr);
                JToggleButton slotBtn = UiUtil.slotButton(timeStr, taken);
                if (!taken) {
                    slotGroup.add(slotBtn);
                    slotBtn.addActionListener(e -> {
                        selectedSlotButton = slotBtn;
                        selectedSlotTime = timeStr;
                    });
                }
                slotGrid.add(slotBtn);
                cursor = cursor.plusMinutes(30);
                count++;
            }
            if (count == 0) {
                slotGrid.add(new JLabel("This doctor has no available hours configured."));
            }
        } catch (Exception ex) {
            slotGrid.add(new JLabel("Could not load slots: " + ex.getMessage()));
        }

        slotGrid.revalidate();
        slotGrid.repaint();
    }

    private void confirmBooking() {
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        String dateText = dateField.getText().trim();

        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor.");
            return;
        }
        if (selectedSlotTime == null) {
            JOptionPane.showMessageDialog(this, "Please click an available (green) time slot first.");
            return;
        }

        Appointment a = new Appointment();
        a.setPatientId(patient.getPatientId());
        a.setDoctorId(doctor.getDoctorId());
        a.setAppointmentDate(dateText);
        a.setAppointmentTime(selectedSlotTime);
        a.setStatus("SCHEDULED");

        try {
            appointmentDAO.bookAppointment(a);
            JOptionPane.showMessageDialog(this,
                    "Appointment booked with Dr. " + doctor.getName() + " on " + dateText + " at " + selectedSlotTime + ".",
                    "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
            loadSlots();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            loadSlots();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildMyAppointmentsPanel() {
        JPanel card = UiUtil.card("My Appointments");

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Doctor", "Date", "Time", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiUtil.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        RoundedButton refreshBtn = new RoundedButton("Refresh", Theme.PRIMARY);
        refreshBtn.setIcon(AppIcons.refresh(Color.WHITE));
        refreshBtn.setIconTextGap(8);
        refreshBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        refreshBtn.addActionListener(e -> refreshTable());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshBtn);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Appointment> appointments = appointmentDAO.getAppointmentsByPatient(patient.getPatientId());
            for (Appointment a : appointments) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getDoctorName(), a.getAppointmentDate(),
                        a.getAppointmentTime(), a.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
