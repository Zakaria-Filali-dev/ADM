package unisys.core;

/** SHARED CORE: a teacher. Not used by ADM, kept so the core stays complete. */
public class Teacher extends Person {

    private String grade;

    public Teacher(String id, String firstName, String lastName, String email, String grade) {
        super(id, firstName, lastName, email);
        this.grade = grade;
    }

    public String getGrade() { return grade; }
}
