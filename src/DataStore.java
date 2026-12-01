import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Patient> patients = new ArrayList<>();
    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();

    public List<Patient> getPatients() { return patients; }
    public List<Doctor> getDoctors() { return doctors; }
    public List<Appointment> getAppointments() { return appointments; }

    public static DataStore load(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) return new DataStore();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (DataStore) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Could not read saved data. Starting with an empty database.");
            return new DataStore();
        }
    }

    public void save(String fileName) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.out.println("Warning: data could not be saved: " + e.getMessage());
        }
    }
}
