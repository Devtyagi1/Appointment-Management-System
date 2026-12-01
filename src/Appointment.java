import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id, patientId, doctorId;
    private final LocalDate date;
    private final LocalTime time;

    public Appointment(int id, int patientId, int doctorId, LocalDate date, LocalTime time) {
        this.id = id; this.patientId = patientId; this.doctorId = doctorId;
        this.date = date; this.time = time;
    }
    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
}
