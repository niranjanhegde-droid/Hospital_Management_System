# Hospital Appointment Management System

A desktop Java Swing application for managing hospital appointments, with three
roles: **Patient**, **Doctor**, and **Receptionist**. Data is stored locally in a
SQLite database file (`hospital.db`), created automatically on first run.

## Features

### Patient
- Register with name, age, gender, phone, address, **and a password you set yourself**.
- Log in afterwards by **typing your name and password** — there is no dropdown
  showing other patients' names, so patient identities stay private from each other.
- Pick a doctor and a date, and see that doctor's available hours rendered as
  clickable time-slot buttons:
  - 🟩 Green = open slot
  - 🟦 Teal (filled) = your current selection
  - ⬜ Grey = already booked by someone else
- Click an open slot and confirm to book instantly — no double-booking is possible.
- View your own appointment history and live status (Scheduled / Completed / Cancelled).

### Doctor
- Register with name, a specialization chosen from a fixed list of ~20
  categories, phone, available hours, and **a password you set yourself**.
- Log in by selecting your name from a dropdown (doctor names are shown to
  each other, unlike patients) **and entering your password**.
- View only your own appointments.
- Mark any appointment **Completed** or **Cancelled**.
- Edit your own available hours at any time (used for future bookings).

### Receptionist
- Front desk access is gated by a single shared password (see `AppConfig.java`
  to change it — default is `reception123`).
- Overview screen with live stats (total doctors, total patients, today's
  appointments, total completed visits).
- Full CRUD on Patients and Doctors, including a **Set Password** action for
  resetting/assigning a password to any existing account.
- View and manage all appointments — including doctor-made status changes,
  which appear here immediately.

## ⚠️ Upgrading from a version without passwords

If you already have a `hospital.db` from before this version, the app will
automatically add a `password` column to existing patients/doctors the first
time it runs (their password starts out blank). **Those existing accounts
can't log in until a password is set for them** — go to the Receptionist →
Patients (or Doctors) screen, select the account, type a new password into
the Password field, and click **Set Password**.

## Project Structure

```
src/
├── Main.java                     # Entry point — creates the one persistent AppWindow
├── dao/                          # Database access layer
│   ├── AppointmentDAO.java
│   ├── DoctorDAO.java
│   └── PatientDAO.java
├── model/                        # Plain data classes
│   ├── Appointment.java
│   ├── Doctor.java
│   └── Patient.java
├── ui/                           # Swing UI (teal/healthcare theme)
│   ├── AppWindow.java                # The ONE top-level JFrame for the whole app
│   ├── AppConfig.java                 # Shared receptionist password constant
│   ├── AppIcons.java                  # Hand-drawn vector icons (no emoji/font dependency)
│   ├── Specializations.java           # ~20 fixed medical specialization categories
│   ├── LoginScreen.java               # 3-role landing screen (JPanel)
│   ├── DoctorRegisterDialog.java     # Doctor self-registration (specialization dropdown + password)
│   ├── PatientRegisterDialog.java    # Patient self-registration (password, unique-name check)
│   ├── PatientDashboard.java         # Slot-button booking + my appointments (JPanel)
│   ├── DoctorDashboard.java          # My appointments + schedule editor (JPanel)
│   ├── ReceptionistDashboard.java    # Overview + sidebar nav (JPanel)
│   ├── PatientPanel.java             # Receptionist: manage patients + Set Password
│   ├── DoctorPanel.java              # Receptionist: manage doctors + Set Password
│   ├── AppointmentPanel.java         # Receptionist: manage appointments
│   ├── Theme.java                    # Color palette & fonts
│   ├── RoundedButton.java            # Reusable styled button (supports icons)
│   ├── StatusCellRenderer.java       # Status pill badges in tables
│   └── UiUtil.java                   # Cards, stat tiles, slot buttons, etc.
└── util/
    └── DBConnection.java          # SQLite connection + schema creation + auto-migration
```

### Icons

All icons in the app (sidebar nav, header, buttons) are drawn directly with
Java2D in `AppIcons.java` rather than using emoji characters. Emoji glyphs
depend on whatever font the OS substitutes for missing characters, and on
many Windows installs that substitution has no color/emoji table — which is
why icons previously showed up as empty boxes (□). Vector icons have no such
dependency and render identically on every machine.

### Window architecture

The app uses a **single persistent window** (`AppWindow`), created once in `Main.java`
and never disposed for the life of the program. Logging in or out doesn't open or
close any windows — it just swaps the content panel inside `AppWindow` (Login ↔
Receptionist ↔ Doctor ↔ Patient). Because the window itself is never recreated,
its size and maximized/restored state are completely unaffected by navigation:
maximize it once and it stays maximized through any number of logins and logouts.

The app launches maximized by default.

## Requirements

- JDK 8 or newer
- **sqlite-jdbc** driver jar (e.g. `sqlite-jdbc-3.45.x.jar`) — download from
  https://github.com/xerial/sqlite-jdbc/releases and place it in a `lib/` folder.

## Compiling & Running

From the project root (with `sqlite-jdbc-*.jar` inside `lib/`):

**Windows:**
```
javac -cp ".;lib/sqlite-jdbc-3.45.0.0.jar" -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp "bin;lib/sqlite-jdbc-3.45.0.0.jar" Main
```

**macOS / Linux:**
```
javac -cp ".:lib/sqlite-jdbc-3.45.0.0.jar" -d bin $(find src -name "*.java")
java -cp "bin:lib/sqlite-jdbc-3.45.0.0.jar" Main
```

If you're using an IDE (IntelliJ / Eclipse / VS Code):
1. Mark `src` as the Sources Root.
2. Add the `sqlite-jdbc` jar to your project's classpath / Build Path / Libraries.
3. Run `Main.java`.

The database file `hospital.db` will be created automatically in the working
directory the first time the app runs, along with the `patients`, `doctors`,
and `appointments` tables.

## Notes on the login model

- **Patients** type their name and password to log in — no list of other
  patients is ever shown, so one patient can't see another's name.
- **Doctors** pick their name from a dropdown (doctor identities aren't
  considered sensitive the same way) and additionally enter their password.
- **Receptionist** access uses one shared password defined in
  `ui/AppConfig.java` (`RECEPTIONIST_PASSWORD`) — change it there to whatever
  your front desk should use.
- The Receptionist's Patients/Doctors screens have a **Set Password** button
  for assigning or resetting a password on any account — useful both for
  accounts that already existed before this feature, and for staff helping
  someone who forgot their password.
Log in as Receptionist (password reception123)

Compile:
javac -cp ".;lib/*" -d bin src\util\*.java src\model\*.java src\dao\*.java src\ui\*.java src\Main.java

run:
java -cp "bin;lib/*" Main

Receptionist password-
reception123