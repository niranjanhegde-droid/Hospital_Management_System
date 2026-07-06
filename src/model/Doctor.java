package model;

public class Doctor {
    private int doctorId;
    private String name;
    private String specialization;
    private String phone;
    private String availableFrom; // HH:MM
    private String availableTo;   // HH:MM
    private String password;

    public Doctor() {
    }

    public Doctor(int doctorId, String name, String specialization, String phone,
                  String availableFrom, String availableTo, String password) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
        this.availableFrom = availableFrom;
        this.availableTo = availableTo;
        this.password = password;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(String availableFrom) {
        this.availableFrom = availableFrom;
    }

    public String getAvailableTo() {
        return availableTo;
    }

    public void setAvailableTo(String availableTo) {
        this.availableTo = availableTo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return doctorId + " - Dr. " + name + " (" + specialization + ")";
    }
}
