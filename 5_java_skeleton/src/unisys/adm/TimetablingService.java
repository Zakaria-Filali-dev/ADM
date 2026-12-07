package unisys.adm;

import unisys.core.Student;

/** External actor: the Timetabling subsystem (TIM), which owns groups and timetables. */
public interface TimetablingService {

    /** Tells TIM that a new student exists so that TIM can assign a group. */
    void registerStudent(Student student);
}
