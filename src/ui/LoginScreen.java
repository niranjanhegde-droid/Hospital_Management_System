package ui;

import dao.DoctorDAO;
import dao.PatientDAO;
import model.Doctor;
import model.Patient;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Landing screen. Lets the user choose a role:
 *  - Receptionist: shared front-desk password.
 *  - Doctor: pick your name from the list (names are not sensitive for
 *    doctors) and enter your password, or register as a new doctor.
 *  - Patient: type your name and password (NOT a dropdown — other patients'
 *    names are never shown), or register as a new patient.
 *
 * This is a JPanel that gets swapped into the single persistent AppWindow,
 * so the window's size / maximized state is never disturbed by logging in.
 */
public class LoginScreen extends JPanel {

    private final AppWindow appWindow;

    private final CardLayout roleCards = new CardLayout();
    private final JPanel roleCardPanel = new JPanel(roleCards);

    private JComboBox<Doctor> doctorBox;
    private JPasswordField doctorPasswordField;
    private JPasswordField receptionistPasswordField;
    private JTextField patientNameField;
    private JPasswordField patientPasswordField;

    private RoundedButton receptionistBtn;
    private RoundedButton doctorBtn;
    private RoundedButton patientBtn;

    public LoginScreen(AppWindow appWindow) {
        this.appWindow = appWindow;

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        selectRole("RECEPTIONIST");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(28, 30, 24, 30));

        JLabel icon = new JLabel("HealthDesk", AppIcons.medical(Color.WHITE), SwingConstants.LEFT);
        icon.setIconTextGap(10);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 26));
        icon.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Hospital Appointment Management System");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(new Color(0xCFEFEA));

        header.add(icon);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(Theme.APP_BG);
        body.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        body.add(buildRoleSwitcher(), BorderLayout.NORTH);
        body.add(buildRoleCards(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildRoleSwitcher() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);

        receptionistBtn = new RoundedButton("Receptionist", Theme.PRIMARY);
        doctorBtn = RoundedButton.outline("Doctor", Theme.PRIMARY);
        patientBtn = RoundedButton.outline("Patient", Theme.PRIMARY);

        receptionistBtn.setIcon(AppIcons.desk(Color.WHITE));
        doctorBtn.setIcon(AppIcons.doctor(Theme.PRIMARY));
        patientBtn.setIcon(AppIcons.patient(Theme.PRIMARY));
        receptionistBtn.setIconTextGap(10);
        doctorBtn.setIconTextGap(10);
        patientBtn.setIconTextGap(10);

        receptionistBtn.addActionListener(e -> selectRole("RECEPTIONIST"));
        doctorBtn.addActionListener(e -> selectRole("DOCTOR"));
        patientBtn.addActionListener(e -> selectRole("PATIENT"));

        row.add(receptionistBtn);
        row.add(doctorBtn);
        row.add(patientBtn);
        return row;
    }

    private void selectRole(String role) {
        receptionistBtn.setOutline(true);
        doctorBtn.setOutline(true);
        patientBtn.setOutline(true);
        receptionistBtn.setIcon(AppIcons.desk(Theme.PRIMARY));
        doctorBtn.setIcon(AppIcons.doctor(Theme.PRIMARY));
        patientBtn.setIcon(AppIcons.patient(Theme.PRIMARY));

        switch (role) {
            case "RECEPTIONIST":
                receptionistBtn.setOutline(false);
                receptionistBtn.setIcon(AppIcons.desk(Color.WHITE));
                break;
            case "DOCTOR":
                doctorBtn.setOutline(false);
                doctorBtn.setIcon(AppIcons.doctor(Color.WHITE));
                loadDoctors();
                break;
            case "PATIENT":
                patientBtn.setOutline(false);
                patientBtn.setIcon(AppIcons.patient(Color.WHITE));
                break;
        }
        roleCards.show(roleCardPanel, role);
    }

    private JPanel buildRoleCards() {
        roleCardPanel.setOpaque(false);
        roleCardPanel.add(buildReceptionistCard(), "RECEPTIONIST");
        roleCardPanel.add(buildDoctorCard(), "DOCTOR");
        roleCardPanel.add(buildPatientCard(), "PATIENT");
        return roleCardPanel;
    }

    // ---------- Receptionist ----------
    private JPanel buildReceptionistCard() {
        JPanel card = UiUtil.card("Receptionist Login");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        receptionistPasswordField = new JPasswordField(18);
        receptionistPasswordField.addActionListener(e -> receptionistLogin());

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(receptionistPasswordField, gbc);

        RoundedButton loginBtn = new RoundedButton("Continue as Receptionist", Theme.PRIMARY);
        loginBtn.setIcon(AppIcons.arrowRight(Color.WHITE));
        loginBtn.setIconTextGap(10);
        loginBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        loginBtn.addActionListener(e -> receptionistLogin());

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 6, 6);
        form.add(loginBtn, gbc);

        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.add(Box.createVerticalGlue());
        JPanel centerRow = new JPanel();
        centerRow.setOpaque(false);
        centerRow.add(form);
        wrap.add(centerRow);
        wrap.add(Box.createVerticalGlue());

        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private void receptionistLogin() {
        String password = new String(receptionistPasswordField.getPassword());
        if (!AppConfig.RECEPTIONIST_PASSWORD.equals(password)) {
            JOptionPane.showMessageDialog(this, "Incorrect password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            receptionistPasswordField.setText("");
            return;
        }
        receptionistPasswordField.setText("");
        appWindow.showReceptionist();
    }

    // ---------- Doctor ----------
    private JPanel buildDoctorCard() {
        JPanel card = UiUtil.card("Doctor Login");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        doctorBox = new JComboBox<>();
        doctorBox.setFont(Theme.FONT_BODY);
        doctorPasswordField = new JPasswordField(18);
        doctorPasswordField.addActionListener(e -> doctorLogin());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel hint = new JLabel("Select your name from the list:");
        hint.setFont(Theme.FONT_BODY);
        hint.setForeground(Theme.TEXT_MUTED);
        form.add(hint, gbc);

        gbc.gridy = 1;
        form.add(doctorBox, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(doctorPasswordField, gbc);

        RoundedButton loginBtn = new RoundedButton("Login", Theme.PRIMARY);
        loginBtn.setIcon(AppIcons.arrowRight(Color.WHITE));
        loginBtn.setIconTextGap(10);
        loginBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton registerBtn = RoundedButton.outline("Register as New Doctor", Theme.PRIMARY);
        registerBtn.setIcon(AppIcons.plus(Theme.PRIMARY));
        registerBtn.setIconTextGap(8);
        registerBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(loginBtn, gbc);
        gbc.gridy = 4;
        form.add(registerBtn, gbc);

        loginBtn.addActionListener(e -> doctorLogin());
        registerBtn.addActionListener(e -> {
            DoctorRegisterDialog dialog = new DoctorRegisterDialog(appWindow);
            dialog.setVisible(true);
            if (dialog.isRegistered()) {
                loadDoctors();
                JOptionPane.showMessageDialog(this,
                        "Registration successful! Select your name, enter your password, and log in.",
                        "Welcome", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void loadDoctors() {
        doctorBox.removeAllItems();
        try {
            List<Doctor> list = new DoctorDAO().getAllDoctors();
            for (Doctor d : list) {
                doctorBox.addItem(d);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    private void doctorLogin() {
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "No doctors found. Please register first.");
            return;
        }
        String password = new String(doctorPasswordField.getPassword());
        try {
            if (!new DoctorDAO().checkPassword(doctor.getDoctorId(), password)) {
                JOptionPane.showMessageDialog(this, "Incorrect password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                doctorPasswordField.setText("");
                return;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        doctorPasswordField.setText("");
        appWindow.showDoctor(doctor);
    }

    // ---------- Patient ----------
    private JPanel buildPatientCard() {
        JPanel card = UiUtil.card("Patient Login");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        patientNameField = new JTextField(18);
        patientPasswordField = new JPasswordField(18);
        patientPasswordField.addActionListener(e -> patientLogin());

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Your Name:"), gbc);
        gbc.gridx = 1;
        form.add(patientNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(patientPasswordField, gbc);

        RoundedButton loginBtn = new RoundedButton("Login", Theme.PRIMARY);
        loginBtn.setIcon(AppIcons.arrowRight(Color.WHITE));
        loginBtn.setIconTextGap(10);
        loginBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton registerBtn = RoundedButton.outline("Register as New Patient", Theme.PRIMARY);
        registerBtn.setIcon(AppIcons.plus(Theme.PRIMARY));
        registerBtn.setIconTextGap(8);
        registerBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(loginBtn, gbc);
        gbc.gridy = 3;
        form.add(registerBtn, gbc);

        loginBtn.addActionListener(e -> patientLogin());
        registerBtn.addActionListener(e -> {
            PatientRegisterDialog dialog = new PatientRegisterDialog(appWindow);
            dialog.setVisible(true);
            if (dialog.isRegistered()) {
                JOptionPane.showMessageDialog(this,
                        "Registration successful! Enter your name and password to log in.",
                        "Welcome", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void patientLogin() {
        String name = patientNameField.getText().trim();
        String password = new String(patientPasswordField.getPassword());

        if (name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both your name and password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Patient patient = new PatientDAO().findByNameAndPassword(name, password);
            if (patient == null) {
                // Deliberately generic — never reveals whether the name exists,
                // which keeps other patients' names from being guessable.
                JOptionPane.showMessageDialog(this, "Incorrect name or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                patientPasswordField.setText("");
                return;
            }
            patientPasswordField.setText("");
            appWindow.showPatient(patient);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
