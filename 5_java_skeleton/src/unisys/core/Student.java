package unisys.core;

/** SHARED CORE: a person enrolled at the university. */
public class Student extends Person {

    private final String registrationNumber;
    private String level;
    private String specialty;

    public Student(String id, String firstName, String lastName, String email,
                   String registrationNumber, String level, String specialty) {
        super(id, firstName, lastName, email);
        this.registrationNumber = registrationNumber;
        this.level = level;
        this.specialty = specialty;
    }

    public String getRegistrationNumber() { return registrationNumber; }

    public String getLevel() { return level; }

    public String getSpecialty() { return specialty; }
}
