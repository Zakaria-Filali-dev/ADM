package unisys.core;

/** SHARED CORE: an administrative staff member, attached to a service (office). */
public class Staff extends Person {

    private String service;

    public Staff(String id, String firstName, String lastName, String email, String service) {
        super(id, firstName, lastName, email);
        this.service = service;
    }

    public String getService() { return service; }
}
