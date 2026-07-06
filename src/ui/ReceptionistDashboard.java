package ui;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Front-desk dashboard: view Patients, Doctors (with availability), and all Appointments
 * (including live status updates made by doctors — Completed / Cancelled).
 * Uses a sidebar + CardLayout instead of plain tabs for a more "real app" feel.
 *
 * This is a JPanel swapped into the single persistent AppWindow, so logging
 * out never touches the window's size or maximized state.
 */
public class ReceptionistDashboard extends JPanel {

    private final AppWindow appWindow;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final PatientPanel patientPanel = new PatientPanel();
    private final DoctorPanel doctorPanel = new DoctorPanel();
    private final AppointmentPanel appointmentPanel = new AppointmentPanel();
    private final JPanel overviewPanel = new JPanel();

    private JButton activeNavButton;

    private JLabel statTotalDoctors;
    private JLabel statTotalPatients;
    private JLabel statTodayAppointments;
    private JLabel statCompleted;

    public ReceptionistDashboard(AppWindow appWindow) {
        this.appWindow = appWindow;
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);

        buildOverviewPanel();

        cardPanel.add(overviewPanel, "OVERVIEW");
        cardPanel.add(patientPanel, "PATIENTS");
        cardPanel.add(doctorPanel, "DOCTORS");
        cardPanel.add(appointmentPanel, "APPOINTMENTS");
        cardPanel.setBackground(Theme.APP_BG);
        add(cardPanel, BorderLayout.CENTER);

        cardLayout.show(cardPanel, "OVERVIEW");
        refreshOverviewStats();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("HealthDesk — Front Office", AppIcons.medical(Color.WHITE), SwingConstants.LEFT);
        title.setIconTextGap(10);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage patients, doctors and appointments");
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

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton overviewBtn = navButton("Overview", AppIcons.overview(Theme.SIDEBAR_TEXT));
        JButton patientsBtn = navButton("Patients", AppIcons.patient(Theme.SIDEBAR_TEXT));
        JButton doctorsBtn = navButton("Doctors", AppIcons.doctor(Theme.SIDEBAR_TEXT));
        JButton appointmentsBtn = navButton("Appointments", AppIcons.appointment(Theme.SIDEBAR_TEXT));

        overviewBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "OVERVIEW");
            refreshOverviewStats();
            setActive(overviewBtn);
        });
        patientsBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "PATIENTS");
            patientPanel.refreshTable();
            setActive(patientsBtn);
        });
        doctorsBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "DOCTORS");
            doctorPanel.refreshTable();
            setActive(doctorsBtn);
        });
        appointmentsBtn.addActionListener(e -> {
            cardLayout.show(cardPanel, "APPOINTMENTS");
            appointmentPanel.loadComboBoxes();
            appointmentPanel.refreshTable();
            setActive(appointmentsBtn);
        });

        sidebar.add(overviewBtn);
        sidebar.add(patientsBtn);
        sidebar.add(doctorsBtn);
        sidebar.add(appointmentsBtn);
        sidebar.add(Box.createVerticalGlue());

        setActive(overviewBtn);
        return sidebar;
    }

    private JButton navButton(String text, Icon icon) {
        JButton btn = new JButton(text, icon);
        btn.setFont(Theme.FONT_NAV);
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 50));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setBorder(BorderFactory.createEmptyBorder(15, 24, 15, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addChangeListener(e -> {
            if (btn.getModel().isRollover() && btn != activeNavButton) {
                btn.setBackground(Theme.SIDEBAR_HOVER);
            } else if (btn != activeNavButton) {
                btn.setBackground(Theme.SIDEBAR_BG);
            }
        });
        return btn;
    }

    private void setActive(JButton btn) {
        if (activeNavButton != null) {
            activeNavButton.setBackground(Theme.SIDEBAR_BG);
        }
        btn.setBackground(Theme.PRIMARY);
        activeNavButton = btn;
    }

    private void buildOverviewPanel() {
        overviewPanel.setLayout(new BorderLayout(16, 16));
        overviewPanel.setBackground(Theme.APP_BG);
        overviewPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);

        JPanel doctorsCard = UiUtil.statCard("Total Doctors", "0", Theme.PRIMARY);
        JPanel patientsCard = UiUtil.statCard("Total Patients", "0", Theme.ACCENT);
        JPanel todayCard = UiUtil.statCard("Today's Appointments", "0", Theme.WARNING);
        JPanel completedCard = UiUtil.statCard("Completed (All Time)", "0", Theme.ACCENT_GREEN);

        // Grab the value labels so we can update them later
        statTotalDoctors = (JLabel) doctorsCard.getComponent(0);
        statTotalPatients = (JLabel) patientsCard.getComponent(0);
        statTodayAppointments = (JLabel) todayCard.getComponent(0);
        statCompleted = (JLabel) completedCard.getComponent(0);

        statsRow.add(doctorsCard);
        statsRow.add(patientsCard);
        statsRow.add(todayCard);
        statsRow.add(completedCard);

        JPanel infoCard = UiUtil.card("Welcome");
        JLabel info = new JLabel("<html><div style='width:600px;'>"
                + "Use the sidebar to manage <b>Patients</b>, <b>Doctors</b>, and <b>Appointments</b>.<br><br>"
                + "Patients and doctors can also register and book for themselves from the login screen — "
                + "anything they do (including doctors marking visits Completed or Cancelled) shows up here instantly."
                + "</div></html>");
        info.setFont(Theme.FONT_BODY);
        info.setForeground(Theme.TEXT_MUTED);
        infoCard.add(info, BorderLayout.CENTER);

        overviewPanel.add(statsRow, BorderLayout.NORTH);
        overviewPanel.add(infoCard, BorderLayout.CENTER);
    }

    private void refreshOverviewStats() {
        try {
            int doctorCount = new DoctorDAO().getAllDoctors().size();
            int patientCount = new PatientDAO().getAllPatients().size();
            List<Appointment> all = new AppointmentDAO().getAllAppointments();
            String today = LocalDate.now().toString();

            long todayCount = all.stream().filter(a -> today.equals(a.getAppointmentDate())).count();
            long completedCount = all.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();

            statTotalDoctors.setText(String.valueOf(doctorCount));
            statTotalPatients.setText(String.valueOf(patientCount));
            statTodayAppointments.setText(String.valueOf(todayCount));
            statCompleted.setText(String.valueOf(completedCount));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
