package ui;

import dao.PatientDAO;
import model.Patient;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Lets a new patient register themselves with basic details and a password
 * they set for themselves. Patients log in afterwards by typing their name
 * and password (not by picking from a visible list), so each patient's name
 * is required to be unique to avoid login ambiguity.
 */
public class PatientRegisterDialog extends JDialog {

    private final JTextField nameField = new JTextField(18);
    private final JTextField ageField = new JTextField(6);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = new JTextField(14);
    private final JTextField addressField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmPasswordField = new JPasswordField(18);

    private boolean registered = false;

    public PatientRegisterDialog(JFrame parent) {
        super(parent, "Register as a Patient", true);
        setSize(460, 520);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.APP_BG);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("New Patient Registration", AppIcons.patient(Theme.PRIMARY), SwingConstants.LEFT);
        title.setIconTextGap(8);
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.TEXT_DARK);

        JLabel hint = new JLabel("<html>Enter your details and choose a password —<br>"
                + "you'll log in afterwards with your name and this password.</html>");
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

        addRow(form, gbc, 0, "Full Name:", nameField);
        addRow(form, gbc, 1, "Age:", ageField);
        addRow(form, gbc, 2, "Gender:", genderBox);
        addRow(form, gbc, 3, "Phone:", phoneField);
        addRow(form, gbc, 4, "Address:", addressField);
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
        String ageText = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Age, and Phone are required fields.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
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

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (age <= 0 || age > 130) {
            JOptionPane.showMessageDialog(this, "Please enter a realistic age.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            PatientDAO dao = new PatientDAO();
            if (dao.nameExists(name)) {
                JOptionPane.showMessageDialog(this,
                        "That name is already registered. Please log in instead, or use a slightly different name "
                                + "(e.g. add your last name) if this is a different person.",
                        "Name Already Used", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Patient p = new Patient();
            p.setName(name);
            p.setAge(age);
            p.setGender(gender);
            p.setPhone(phone);
            p.setAddress(address);
            p.setPassword(password);

            dao.addPatient(p);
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
