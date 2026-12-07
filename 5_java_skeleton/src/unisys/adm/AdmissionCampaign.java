package unisys.adm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import unisys.core.AcademicYear;

/**
 * The admission campaign of one academic year: its dates, its fee, the specialties
 * it offers (aggregation) and the applications it receives (composition).
 * It also answers the "how many seats are taken?" questions (BR-ADM-05).
 */
public class AdmissionCampaign {

    private final AcademicYear academicYear;
    private final LocalDate openingDate;
    private final LocalDate closingDate;
    private final int confirmationDelayDays;
    private final double registrationFee;
    private final List<Specialty> specialties = new ArrayList<Specialty>();
    private final List<Application> applications = new ArrayList<Application>();

    public AdmissionCampaign(AcademicYear academicYear, LocalDate openingDate,
                             LocalDate closingDate, int confirmationDelayDays,
                             double registrationFee) {
        if (closingDate.isBefore(openingDate)) {
            throw new IllegalArgumentException("The campaign cannot close before it opens");
        }
        this.academicYear = academicYear;
        this.openingDate = openingDate;
        this.closingDate = closingDate;
        this.confirmationDelayDays = confirmationDelayDays;
        this.registrationFee = registrationFee;
    }

    public void addSpecialty(Specialty specialty) {
        specialties.add(specialty);
    }

    /** True from the opening date to the closing date, both included (BR-ADM-01). */
    public boolean isOpen(LocalDate today) {
        return !today.isBefore(openingDate) && !today.isAfter(closingDate);
    }

    /** True once the closing date is over (BR-ADM-04). */
    public boolean hasClosed(LocalDate today) {
        return today.isAfter(closingDate);
    }

    public boolean offers(Specialty specialty) {
        return specialties.contains(specialty);
    }

    public void addApplication(Application application) {
        applications.add(application);
    }

    /** The application of this applicant in this campaign, if any (BR-ADM-02). */
    public Optional<Application> findApplicationOf(Applicant applicant) {
        for (Application application : applications) {
            if (application.getApplicant() == applicant) {
                return Optional.of(application);
            }
        }
        return Optional.empty();
    }

    public List<Application> getApplicationsFor(Specialty specialty) {
        List<Application> result = new ArrayList<Application>();
        for (Application application : applications) {
            if (application.getSpecialty() == specialty) {
                result.add(application);
            }
        }
        return result;
    }

    /** Seats already given: ACCEPTED and ENROLLED applications of the specialty. */
    public int countSeatsTaken(Specialty specialty) {
        int count = 0;
        for (Application application : getApplicationsFor(specialty)) {
            ApplicationStatus status = application.getStatus();
            if (status == ApplicationStatus.ACCEPTED || status == ApplicationStatus.ENROLLED) {
                count++;
            }
        }
        return count;
    }

    public boolean hasFreeSeat(Specialty specialty) {
        return countSeatsTaken(specialty) < specialty.getCapacity();
    }

    /** The waitlisted application with the best merit, if any (BR-ADM-09). */
    public Optional<Application> findNextWaitlisted(Specialty specialty) {
        Application best = null;
        for (Application application : getApplicationsFor(specialty)) {
            if (application.getStatus() == ApplicationStatus.WAITLISTED
                    && (best == null || Application.BY_MERIT.compare(application, best) < 0)) {
                best = application;
            }
        }
        return Optional.ofNullable(best);
    }

    /** Decision date plus the confirmation delay (BR-ADM-08). */
    public LocalDate confirmationDeadline(LocalDate decisionDate) {
        return decisionDate.plusDays(confirmationDelayDays);
    }

    public AcademicYear getAcademicYear() { return academicYear; }

    public LocalDate getOpeningDate() { return openingDate; }

    public LocalDate getClosingDate() { return closingDate; }

    public int getConfirmationDelayDays() { return confirmationDelayDays; }

    public double getRegistrationFee() { return registrationFee; }

}
