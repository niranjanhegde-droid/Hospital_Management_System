package ui;

import model.Doctor;
import model.Patient;

import javax.swing.*;
import java.awt.*;

/**
 * The single, persistent top-level window for the whole application.
 *
 * Rather than disposing the window and creating a brand new JFrame on every
 * login/logout (which on some platforms can lose or fail to reapply the
 * maximized state), this window is created ONCE and stays open for the
 * entire run of the program. Navigating between screens just swaps out the
 * content panel — the window itself (its size, position, and maximized
 * state) is never touched, so whatever the user set it to stays exactly
 * that way forever, through any number of logins/logouts.
 */
public class AppWindow extends JFrame {

    private static AppWindow instance;

    private AppWindow() {
        setTitle("Hospital Appointment Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1180, 720);
        setLocationRelativeTo(null);
    }

    public static AppWindow getInstance() {
        if (instance == null) {
            instance = new AppWindow();
        }
        return instance;
    }

    /** Swap the window's content for any screen built as a JPanel. */
    public void showScreen(JPanel screen) {
        setContentPane(screen);
        revalidate();
        repaint();
    }

    public void showLogin() {
        showScreen(new LoginScreen(this));
    }

    public void showReceptionist() {
        showScreen(new ReceptionistDashboard(this));
    }

    public void showDoctor(Doctor doctor) {
        showScreen(new DoctorDashboard(this, doctor));
    }

    public void showPatient(Patient patient) {
        showScreen(new PatientDashboard(this, patient));
    }
}
