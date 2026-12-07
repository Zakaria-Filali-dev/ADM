package unisys.adm;

import unisys.core.Student;

/** External actor: shared University Identity Service. */
public interface UniversityIdentityService {

    /** Creates the university account (login, mailbox) of a new student. */
    void createAccount(Student student);
}
