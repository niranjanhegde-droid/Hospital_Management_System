package ui;

/**
 * A fixed list of common medical specializations, used as a dropdown during
 * doctor registration instead of free-text (avoids typos / inconsistent
 * naming like "Heart" vs "Cardiology" vs "cardio").
 */
public final class Specializations {

    public static final String[] LIST = {
            "General Physician",
            "Cardiology",
            "Dermatology",
            "Neurology",
            "Orthopedics",
            "Pediatrics",
            "Gynecology",
            "ENT (Ear, Nose & Throat)",
            "Ophthalmology",
            "Psychiatry",
            "Dentistry",
            "Urology",
            "Nephrology",
            "Gastroenterology",
            "Pulmonology",
            "Oncology",
            "Endocrinology",
            "General Surgery",
            "Radiology",
            "Anesthesiology"
    };

    private Specializations() {
    }
}
