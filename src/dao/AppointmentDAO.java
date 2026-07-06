package dao;

import model.Appointment;
import model.Doctor;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppointmentDAO {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    /**
     * Validates and books an appointment.
     * Throws IllegalArgumentException with a user-friendly message if invalid.
     */
    public int bookAppointment(Appointment a) throws SQLException {
        Doctor doctor = doctorDAO.getDoctorById(a.getDoctorId());
        if (doctor == null) {
            throw new IllegalArgumentException("Selected doctor does not exist.");
        }

        // Validate requested time is within doctor's available hours
        LocalTime requested = LocalTime.parse(a.getAppointmentTime());
        LocalTime from = LocalTime.parse(doctor.getAvailableFrom());
        LocalTime to = LocalTime.parse(doctor.getAvailableTo());
        if (requested.isBefore(from) || requested.isAfter(to)) {
            throw new IllegalArgumentException("Doctor is only available between "
                    + doctor.getAvailableFrom() + " and " + doctor.getAvailableTo() + ".");
        }

        // Validate no double-booking for this doctor at the same date/time
        if (isSlotTaken(a.getDoctorId(), a.getAppointmentDate(), a.getAppointmentTime(), -1)) {
            throw new IllegalArgumentException("This time slot is already booked for the selected doctor.");
        }

        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (?,?,?,?,?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getAppointmentDate());
            ps.setString(4, a.getAppointmentTime());
            ps.setString(5, a.getStatus() == null ? "SCHEDULED" : a.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public void updateAppointment(Appointment a) throws SQLException {
        Doctor doctor = doctorDAO.getDoctorById(a.getDoctorId());
        if (doctor == null) {
            throw new IllegalArgumentException("Selected doctor does not exist.");
        }
        LocalTime requested = LocalTime.parse(a.getAppointmentTime());
        LocalTime from = LocalTime.parse(doctor.getAvailableFrom());
        LocalTime to = LocalTime.parse(doctor.getAvailableTo());
        if (requested.isBefore(from) || requested.isAfter(to)) {
            throw new IllegalArgumentException("Doctor is only available between "
                    + doctor.getAvailableFrom() + " and " + doctor.getAvailableTo() + ".");
        }
        if (isSlotTaken(a.getDoctorId(), a.getAppointmentDate(), a.getAppointmentTime(), a.getAppointmentId())) {
            throw new IllegalArgumentException("This time slot is already booked for the selected doctor.");
        }

        String sql = "UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?, appointment_time=?, status=? WHERE appointment_id=?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getAppointmentDate());
            ps.setString(4, a.getAppointmentTime());
            ps.setString(5, a.getStatus());
            ps.setInt(6, a.getAppointmentId());
            ps.executeUpdate();
        }
    }

    public boolean deleteAppointment(int appointmentId) throws SQLException {
        String sql = "DELETE FROM appointments WHERE appointment_id=?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean isSlotTaken(int doctorId, String date, String time, int excludeAppointmentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=? AND appointment_time=? "
                + "AND status != 'CANCELLED' AND appointment_id != ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setString(2, date);
            ps.setString(3, time);
            ps.setInt(4, excludeAppointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Returns the set of "HH:MM" times already booked (non-cancelled) for a doctor on a given date.
     * Used by the patient booking screen to grey out unavailable slot buttons.
     */
    public Set<String> getBookedTimes(int doctorId, String date) throws SQLException {
        Set<String> taken = new HashSet<>();
        String sql = "SELECT appointment_time FROM appointments WHERE doctor_id=? AND appointment_date=? AND status != 'CANCELLED'";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setString(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    taken.add(rs.getString("appointment_time"));
                }
            }
        }
        return taken;
    }

    /** Returns only the appointments belonging to one doctor — used by the Doctor dashboard. */
    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name "
                + "FROM appointments a "
                + "JOIN patients p ON a.patient_id = p.patient_id "
                + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                + "WHERE a.doctor_id = ? "
                + "ORDER BY a.appointment_date, a.appointment_time";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithNames(rs));
                }
            }
        }
        return list;
    }

    /** Returns only the appointments belonging to one patient — used by the Patient dashboard. */
    public List<Appointment> getAppointmentsByPatient(int patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name "
                + "FROM appointments a "
                + "JOIN patients p ON a.patient_id = p.patient_id "
                + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                + "WHERE a.patient_id = ? "
                + "ORDER BY a.appointment_date, a.appointment_time";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithNames(rs));
                }
            }
        }
        return list;
    }

    /** Lightweight status-only update — used by the Doctor dashboard for Complete/Cancel actions. */
    public void updateStatus(int appointmentId, String newStatus) throws SQLException {
        String sql = "UPDATE appointments SET status=? WHERE appointment_id=?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name "
                + "FROM appointments a "
                + "JOIN patients p ON a.patient_id = p.patient_id "
                + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                + "ORDER BY a.appointment_date, a.appointment_time";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowWithNames(rs));
            }
        }
        return list;
    }

    private Appointment mapRowWithNames(ResultSet rs) throws SQLException {
        Appointment a = new Appointment(
                rs.getInt("appointment_id"),
                rs.getInt("patient_id"),
                rs.getInt("doctor_id"),
                rs.getString("appointment_date"),
                rs.getString("appointment_time"),
                rs.getString("status")
        );
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        return a;
    }
}
