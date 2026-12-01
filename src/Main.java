import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final String DATA_FILE = "appointment-data.ser";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static DataStore data = DataStore.load(DATA_FILE);

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       HOSPITAL APPOINTMENT MANAGEMENT");
        System.out.println("==============================================");
        while (true) {
            System.out.println("\\nMAIN MENU");
            System.out.println("1. Patient");
            System.out.println("2. Doctor");
            System.out.println("3. Exit");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> doctorMenu();
                case 3 -> {
                    data.save(DATA_FILE);
                    System.out.println("Thank you. Your data has been saved.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please select 1-3.");
            }
        }
    }

    private static void patientMenu() {
        while (true) {
            System.out.println("\\nPATIENT MENU");
            System.out.println("1. Register as a new patient");
            System.out.println("2. View doctors");
            System.out.println("3. Book an appointment");
            System.out.println("4. View my appointments");
            System.out.println("5. Back to main menu");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> showDoctors();
                case 3 -> bookAppointment();
                case 4 -> viewPatientAppointments();
                case 5 -> { return; }
                default -> System.out.println("Invalid choice. Please select 1-5.");
            }
        }
    }

    private static void doctorMenu() {
        while (true) {
            System.out.println("\\nDOCTOR MENU");
            System.out.println("1. Register a doctor");
            System.out.println("2. Doctor login / view booked patients");
            System.out.println("3. View all doctors");
            System.out.println("4. Back to main menu");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> registerDoctor();
                case 2 -> doctorLogin();
                case 3 -> showDoctors();
                case 4 -> { return; }
                default -> System.out.println("Invalid choice. Please select 1-4.");
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\\n--- PATIENT REGISTRATION ---");
        String name = readText("Full name: ");
        String age = readText("Age: ");
        String gender = readText("Gender: ");
        String phone = readText("Phone number: ");
        int id = nextPatientId();
        data.getPatients().add(new Patient(id, name, age, gender, phone));
        data.save(DATA_FILE);
        System.out.println("Registration successful. Your Patient ID is: " + id);
        System.out.println("Keep this ID to book and view appointments.");
    }

    private static void registerDoctor() {
        System.out.println("\\n--- DOCTOR REGISTRATION ---");
        String name = readText("Doctor name: ");
        String department = readText("Department (e.g. Cardiology): ");
        String phone = readText("Phone number: ");
        String days = readText("Working days (e.g. MONDAY,WEDNESDAY,FRIDAY): ").toUpperCase();
        LocalTime start = readTime("Starting time (24-hour HH:mm, e.g. 09:00): ");
        LocalTime end = readTime("Ending time (24-hour HH:mm, e.g. 17:00): ");
        if (!start.isBefore(end)) {
            System.out.println("Ending time must be later than starting time. Doctor not registered.");
            return;
        }
        if (!validDays(days)) {
            System.out.println("Invalid working days. Use comma-separated full names, e.g. MONDAY,FRIDAY.");
            return;
        }
        int id = nextDoctorId();
        data.getDoctors().add(new Doctor(id, name, department, phone, days, start, end));
        data.save(DATA_FILE);
        System.out.println("Doctor registered successfully. Doctor ID: " + id);
    }

    private static boolean validDays(String days) {
        try {
            for (String day : days.split(",")) DayOfWeek.valueOf(day.trim());
            return !days.isBlank();
        } catch (IllegalArgumentException e) { return false; }
    }

    private static void showDoctors() {
        System.out.println("\\n--- AVAILABLE DOCTORS ---");
        if (data.getDoctors().isEmpty()) {
            System.out.println("No doctors registered yet.");
            return;
        }
        System.out.printf("%-8s %-22s %-20s %-28s %-16s%n",
                "ID", "NAME", "DEPARTMENT", "WORKING DAYS", "TIMING");
        System.out.println("-----------------------------------------------------------------------------------------------");
        for (Doctor d : data.getDoctors()) {
            System.out.printf("%-8d %-22s %-20s %-28s %s-%s%n",
                    d.getId(), d.getName(), d.getDepartment(), d.getWorkingDays(),
                    d.getStartTime().format(TIME_FORMAT), d.getEndTime().format(TIME_FORMAT));
        }
        System.out.println("Appointments are booked in 30-minute slots.");
    }

    private static void bookAppointment() {
        System.out.println("\\n--- BOOK APPOINTMENT ---");
        if (data.getPatients().isEmpty()) {
            System.out.println("No patients registered. Please register first.");
            return;
        }
        if (data.getDoctors().isEmpty()) {
            System.out.println("No doctors available. Please check again later.");
            return;
        }
        int patientId = readInt("Enter your Patient ID: ");
        Patient patient = findPatient(patientId);
        if (patient == null) {
            System.out.println("Patient ID not found. Please register first.");
            return;
        }
        showDoctors();
        int doctorId = readInt("Enter Doctor ID: ");
        Doctor doctor = findDoctor(doctorId);
        if (doctor == null) {
            System.out.println("Doctor ID not found.");
            return;
        }

        LocalDate date = readDate("Appointment date (yyyy-MM-dd): ");
        if (date.isBefore(LocalDate.now())) {
            System.out.println("You cannot book an appointment in the past.");
            return;
        }
        String day = date.getDayOfWeek().name();
        boolean worksThatDay = false;
        for (String d : doctor.getWorkingDays().split(",")) {
            if (d.trim().equals(day)) worksThatDay = true;
        }
        if (!worksThatDay) {
            System.out.println("This doctor does not work on " + day + ".");
            return;
        }

        LocalTime time = readTime("Appointment time (HH:mm, 24-hour format): ");
        if (time.isBefore(doctor.getStartTime()) || !time.isBefore(doctor.getEndTime())
                || time.getMinute() % 30 != 0 || time.getSecond() != 0) {
            System.out.println("Choose a 30-minute slot within " + doctor.getStartTime()
                    + " and " + doctor.getEndTime() + " (ending time is excluded).");
            return;
        }
        if (date.equals(LocalDate.now()) && !time.isAfter(LocalTime.now())) {
            System.out.println("Please choose a future time.");
            return;
        }
        for (Appointment a : data.getAppointments()) {
            if (a.getDoctorId() == doctorId && a.getDate().equals(date) && a.getTime().equals(time)) {
                System.out.println("Sorry, this doctor's slot is already booked.");
                return;
            }
        }
        int appointmentId = nextAppointmentId();
        data.getAppointments().add(new Appointment(appointmentId, patientId, doctorId, date, time));
        data.save(DATA_FILE);
        System.out.println("\\nAppointment booked successfully!");
        System.out.println("Appointment ID: " + appointmentId);
        System.out.println("Patient: " + patient.getName());
        System.out.println("Doctor: " + doctor.getName() + " (" + doctor.getDepartment() + ")");
        System.out.println("Date: " + date + " | Time: " + time.format(TIME_FORMAT));
    }

    private static void viewPatientAppointments() {
        int patientId = readInt("Enter your Patient ID: ");
        Patient patient = findPatient(patientId);
        if (patient == null) {
            System.out.println("Patient ID not found.");
            return;
        }
        System.out.println("\\nAppointments for " + patient.getName() + ":");
        boolean found = false;
        for (Appointment a : data.getAppointments()) {
            if (a.getPatientId() == patientId) {
                Doctor d = findDoctor(a.getDoctorId());
                System.out.printf("Appointment #%d | Dr. %s | %s | %s%n",
                        a.getId(), d == null ? "Unknown" : d.getName(),
                        a.getDate(), a.getTime().format(TIME_FORMAT));
                found = true;
            }
        }
        if (!found) System.out.println("You have no appointments yet.");
    }

    private static void doctorLogin() {
        int doctorId = readInt("Enter your Doctor ID: ");
        Doctor doctor = findDoctor(doctorId);
        if (doctor == null) {
            System.out.println("Doctor ID not found. Please register first.");
            return;
        }
        System.out.println("\\nAppointments for Dr. " + doctor.getName()
                + " (" + doctor.getDepartment() + ")");
        boolean found = false;
        for (Appointment a : data.getAppointments()) {
            if (a.getDoctorId() == doctorId) {
                Patient p = findPatient(a.getPatientId());
                System.out.printf("Appointment #%d | Patient: %s | Age: %s | Phone: %s | Date: %s | Time: %s%n",
                        a.getId(), p == null ? "Unknown" : p.getName(),
                        p == null ? "-" : p.getAge(), p == null ? "-" : p.getPhone(),
                        a.getDate(), a.getTime().format(TIME_FORMAT));
                found = true;
            }
        }
        if (!found) System.out.println("No patients have booked appointments with you yet.");
    }

    private static Patient findPatient(int id) {
        for (Patient p : data.getPatients()) if (p.getId() == id) return p;
        return null;
    }
    private static Doctor findDoctor(int id) {
        for (Doctor d : data.getDoctors()) if (d.getId() == id) return d;
        return null;
    }
    private static int nextPatientId() {
        int max = 1000; for (Patient p : data.getPatients()) max = Math.max(max, p.getId());
        return max + 1;
    }
    private static int nextDoctorId() {
        int max = 2000; for (Doctor d : data.getDoctors()) max = Math.max(max, d.getId());
        return max + 1;
    }
    private static int nextAppointmentId() {
        int max = 3000; for (Appointment a : data.getAppointments()) max = Math.max(max, a.getId());
        return max + 1;
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid whole number."); }
        }
    }
    private static LocalTime readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return LocalTime.parse(sc.nextLine().trim(), TIME_FORMAT); }
            catch (DateTimeParseException e) { System.out.println("Invalid time. Use HH:mm, for example 09:30."); }
        }
    }
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return LocalDate.parse(sc.nextLine().trim()); }
            catch (DateTimeParseException e) { System.out.println("Invalid date. Use yyyy-MM-dd, for example 2026-12-15."); }
        }
    }
}
