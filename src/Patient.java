import java.io.Serializable;

public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final String name, age, gender, phone;

    public Patient(int id, String name, String age, String gender, String phone) {
        this.id = id; this.name = name; this.age = age; this.gender = gender; this.phone = phone;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getAge() { return age; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
}
