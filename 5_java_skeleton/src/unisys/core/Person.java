package unisys.core;

/**
 * SHARED CORE (same for all 20 UniSys teams, not redesigned by ADM).
 * Abstract parent of every human actor stored in the system.
 */
public abstract class Person {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final String email;

    protected Person(String id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getId() { return id; }

    public String getFirstName() { return firstName; }

    public String getLastName() { return lastName; }

    public String getEmail() { return email; }

    public String getFullName() { return firstName + " " + lastName; }
}
