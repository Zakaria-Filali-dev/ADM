package unisys.adm;

import unisys.core.Person;

/**
 * A person who applies to the university. An applicant is not a Student yet:
 * the Student is created only when the enrollment is confirmed (F3).
 */
public class Applicant extends Person {

    private final double baccalaureateAverage; // on a scale of 20

    public Applicant(String id, String firstName, String lastName, String email,
                     double baccalaureateAverage) {
        super(id, firstName, lastName, email);
        if (baccalaureateAverage < 0 || baccalaureateAverage > 20) {
            throw new IllegalArgumentException("The average must be between 0 and 20");
        }
        this.baccalaureateAverage = baccalaureateAverage;
    }

    public double getBaccalaureateAverage() { return baccalaureateAverage; }
}
