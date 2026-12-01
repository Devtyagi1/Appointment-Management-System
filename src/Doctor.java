import java.io.Serializable;
import java.time.LocalTime;

public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final String name, department, phone, workingDays;
    private final LocalTime startTime, endTime;

    public Doctor(int id, String name, String department, String phone,
                  String workingDays, LocalTime startTime, LocalTime endTime) {
        this.id = id; this.name = name; this.department = department; this.phone = phone;
        this.workingDays = workingDays; this.startTime = startTime; this.endTime = endTime;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }
    public String getWorkingDays() { return workingDays; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
}
