package ui;

/**
 * App-wide configuration constants.
 *
 * RECEPTIONIST_PASSWORD is a single shared password for front-desk access,
 * since the project doesn't have a concept of multiple receptionist
 * accounts. Change this value to whatever your front desk should use.
 */
public final class AppConfig {

    public static final String RECEPTIONIST_PASSWORD = "reception123";

    private AppConfig() {
    }
}
