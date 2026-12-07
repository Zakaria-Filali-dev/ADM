package unisys.adm;

import java.time.LocalDate;
import java.util.Optional;

import unisys.core.Student;

/** Feature F3 - Enroll an admitted applicant (UC-ADM-03, UC-ADM-04, SD-ADM-F3). */
public class EnrollmentService {

    private static final String ENTRY_LEVEL = "L1";

    private final AdmissionCampaign campaign;
    private final PaymentGateway paymentGateway;
    private final UniversityIdentityService identityService;
    private final TimetablingService timetablingService;
    private final NotificationService notificationService;
    private int nextSequence = 1;

    public EnrollmentService(AdmissionCampaign campaign, PaymentGateway paymentGateway,
                             UniversityIdentityService identityService,
                             TimetablingService timetablingService,
                             NotificationService notificationService) {
        this.campaign = campaign;
        this.paymentGateway = paymentGateway;
        this.identityService = identityService;
        this.timetablingService = timetablingService;
        this.notificationService = notificationService;
    }

    /**
     * The applicant confirms and pays: the application becomes ENROLLED and a Student exists.
     * If the deadline is over, the seat is released (see releaseSeat) and the call is refused.
     * @throws AdmissionException application not ACCEPTED, deadline missed (BR-ADM-08)
     *         or payment refused (the application then stays ACCEPTED)
     */
    public Student confirmEnrollment(Application application, LocalDate today) {
        if (!application.isConfirmationOpen(today)) {
            if (application.getStatus() == ApplicationStatus.ACCEPTED) {
                releaseSeat(application, today);
                throw new AdmissionException("The confirmation deadline was missed: seat released");
            }
            throw new AdmissionException("Only an ACCEPTED application can be confirmed");
        }

        Applicant applicant = application.getApplicant();
        if (!paymentGateway.charge(applicant, campaign.getRegistrationFee())) {
            throw new AdmissionException("The payment was refused: the application stays ACCEPTED");
        }

        Student student = new Student(applicant.getId(), applicant.getFirstName(),
                applicant.getLastName(), applicant.getEmail(),
                newRegistrationNumber(application.getSpecialty()), ENTRY_LEVEL,
                application.getSpecialty().getName());
        identityService.createAccount(student);
        timetablingService.registerStudent(student);
        application.confirmEnrollment(student);

        notificationService.send(applicant,
                "Welcome! Your registration number is " + student.getRegistrationNumber() + ".");
        return student;
    }

    /**
     * Ends an unconfirmed acceptance and offers the seat to the best waitlisted
     * application of the same specialty, if there is one (UC-ADM-04, BR-ADM-09).
     */
    public void releaseSeat(Application application, LocalDate today) {
        application.expire();
        Optional<Application> next = campaign.findNextWaitlisted(application.getSpecialty());
        if (next.isPresent()) {
            Application promoted = next.get();
            promoted.promote(campaign.confirmationDeadline(today));
            notificationService.send(promoted.getApplicant(),
                    "A seat is available for you: confirm before "
                            + promoted.getConfirmationDeadline() + ".");
        }
    }

    private String newRegistrationNumber(Specialty specialty) {
        int year = campaign.getAcademicYear().getStartDate().getYear();
        return String.format("%d-%s-%04d", year, specialty.getCode(), nextSequence++);
    }
}
