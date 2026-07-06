package ui;

import dao.DoctorDAO;
import model.Doctor;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Lets a new doctor register themselves with basic details, a specialization
 * picked from a fixed list, and a password they set for themselves (used to
 * gate login afterwards — the name dropdown on login stays visible, but a
 * correct password is still required to actually sign in).
 */
public class DoctorRegisterDialog extends JDialog {

    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> specializationBox = new JComboBox<>(Specializations.LIST);
    private final JTextField phoneField = new JTextField(14);
    private final JTextField fromField = new JTextField(6);
    private final JTextField toField = new JTextField(6);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmPasswordField = new JPasswordField(18);

    private boolean registered = false;

    public DoctorRegisterDialog(JFrame parent) {
        super(parent, "Register as a Doctor", true);
        setSize(460, 560);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.APP_BG);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("New Doctor Registration", AppIcons.doctor(Theme.PRIMARY), SwingConstants.LEFT);
        title.setIconTextGap(8);
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.TEXT_DARK);

        JLabel hint = new JLabel("<html>Enter your details and choose a password —<br>"
                + "you'll select your name from a list and enter this password to log in.</html>");
        hint.setFont(Theme.FONT_SUBTITLE);
        hint.setForeground(Theme.TEXT_MUTED);

        JPanel headerWrap = new JPanel();
        headerWrap.setOpaque(false);
        headerWrap.setLayout(new BoxLayout(headerWrap, BoxLayout.Y_AXIS));
        headerWrap.add(title);
        headerWrap.add(Box.createVerticalStrut(6));
        headerWrap.add(hint);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        specializationBox.setFont(Theme.FONT_BODY);

        addRow(form, gbc, 0, "Full Name:", nameField);
        addRow(form, gbc, 1, "Specialization:", specializationBox);
        addRow(form, gbc, 2, "Phone:", phoneField);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        form.add(new JLabel("Available From (HH:MM):"), gbc);
        gbc.gridx = 1;
        form.add(fromField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        form.add(new JLabel("Available To (HH:MM):"), gbc);
        gbc.gridx = 1;
        form.add(toField, gbc);

        addRow(form, gbc, 5, "Set Password:", passwordField);
        addRow(form, gbc, 6, "Confirm Password:", confirmPasswordField);

        RoundedButton registerBtn = new RoundedButton("Register", Theme.PRIMARY);
        registerBtn.setIcon(AppIcons.plus(Color.WHITE));
        registerBtn.setIconTextGap(8);
        registerBtn.setHorizontalTextPosition(SwingConstants.LEFT);

        RoundedButton cancelBtn = RoundedButton.outline("Cancel", Theme.TEXT_MUTED);
        registerBtn.addActionListener(e -> register());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(cancelBtn);
        btnRow.add(registerBtn);

        root.add(headerWrap, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void register() {
        String name = nameField.getText().trim();
        String specialization = (String) specializationBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || phone.isEmpty() || from.isEmpty() || to.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please set a password.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            LocalTime f = LocalTime.parse(from);
            LocalTime t = LocalTime.parse(to);
            if (!f.isBefore(t)) {
                JOptionPane.showMessageDialog(this, "'Available From' must be earlier than 'Available To'.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Times must be in HH:MM 24-hour format, e.g. 09:00.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Doctor d = new Doctor();
        d.setName(name);
        d.setSpecialization(specialization);
        d.setPhone(phone);
        d.setAvailableFrom(from);
        d.setAvailableTo(to);
        d.setPassword(password);

        try {
            new DoctorDAO().addDoctor(d);
            registered = true;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isRegistered() {
        return registered;
    }
}
