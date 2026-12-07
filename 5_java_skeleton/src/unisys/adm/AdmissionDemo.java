package unisys.adm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import unisys.core.AcademicYear;
import unisys.core.Department;
import unisys.core.Person;
import unisys.core.Staff;
import unisys.core.Student;

/**
 * Runnable example (not part of the UML model): plays F1, F2 and F3 with a capacity of
 * ONE seat, so that the waitlist and the seat release can be seen.
 * Run: java -cp out unisys.adm.AdmissionDemo
 */
public class AdmissionDemo {

    public static void main(String[] args) {
        // --- fake external actors (lambdas, because each interface has one method) ---
        NotificationService notifications = (Person to, String text) -> {
            System.out.println("      [notification -> " + to.getFullName() + "] " + text);
            return true;
        };
        PaymentGateway payment = (payer, amount) -> {
            System.out.println("      [payment] " + payer.getFullName() + " pays " + amount);
            return true;
        };
        UniversityIdentityService identity = student ->
                System.out.println("      [identity] account created for " + student.getFullName());
        TimetablingService timetabling = student ->
                System.out.println("      [TIM] new student " + student.getRegistrationNumber());

        // --- data given beforehand (assumption A-01) ---
        Department computerScience = new Department("CS", "Computer Science");
        Specialty informationSystems = new Specialty("SI", "Information Systems", 1, computerScience);
        AcademicYear year = new AcademicYear("2026/2027",
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        AdmissionCampaign campaign = new AdmissionCampaign(year,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 15), 7, 2000.0);
        campaign.addSpecialty(informationSystems);

        ApplicationService applicationService = new ApplicationService(campaign, notifications);
        ReviewService reviewService = new ReviewService(campaign, notifications);
        EnrollmentService enrollmentService =
                new EnrollmentService(campaign, payment, identity, timetabling, notifications);

        Applicant amina = new Applicant("P1", "Amina", "Benali", "amina@mail.dz", 16.5);
        Applicant karim = new Applicant("P2", "Karim", "Saidi", "karim@mail.dz", 15.2);
        Applicant lina = new Applicant("P3", "Lina", "Mansouri", "lina@mail.dz", 14.0);
        Staff officer = new Staff("S1", "Samir", "Haddad", "samir@univ.dz", "Admissions");

        // ================= F1 : submit =================
        System.out.println("F1 - submit (2026-07-10)");
        List<Application> applications = new ArrayList<Application>();
        for (Applicant applicant : new Applicant[] {karim, lina, amina}) {
            applications.add(applicationService.submitApplication(
                    applicant, informationSystems, allDocuments(), LocalDate.of(2026, 7, 10)));
        }
        try {
            applicationService.submitApplication(new Applicant("P4", "Nadia", "Cherif",
                    "nadia@mail.dz", 17.0), informationSystems, allDocuments(), LocalDate.of(2026, 7, 16));
        } catch (AdmissionException e) {
            System.out.println("   refused: " + e.getMessage());
        }

        // ================= F2 : review and decide =================
        LocalDate reviewDay = LocalDate.of(2026, 7, 20);
        System.out.println("F2 - review and decide (" + reviewDay + "), best score first");
        for (Application application : reviewService.listPendingApplications(informationSystems)) {
            reviewService.startReview(application, officer);
            for (Document document : application.getDocuments()) {
                reviewService.verifyDocument(application, document, officer);
            }
            System.out.println("   " + application.getApplicant().getFullName()
                    + " (" + application.getScore() + ")");
            try {
                reviewService.decide(application, officer, Decision.ACCEPT, null, reviewDay);
            } catch (AdmissionException e) {
                System.out.println("      refused: " + e.getMessage());
                reviewService.decide(application, officer, Decision.WAITLIST, null, reviewDay);
            }
        }

        // ================= F3 : enroll =================
        Application aminaApplication = applications.get(2);
        Application karimApplication = applications.get(0);
        System.out.println("F3 - Amina confirms too late (deadline "
                + aminaApplication.getConfirmationDeadline() + ")");
        try {
            enrollmentService.confirmEnrollment(aminaApplication, LocalDate.of(2026, 7, 30));
        } catch (AdmissionException e) {
            System.out.println("   refused: " + e.getMessage());
        }
        System.out.println("F3 - Karim, promoted from the waitlist, confirms in time");
        Student karimStudent = enrollmentService.confirmEnrollment(karimApplication, LocalDate.of(2026, 8, 1));

        System.out.println("Final statuses");
        for (Application application : applications) {
            System.out.println("   " + application.getApplicant().getFullName() + ": " + application.getStatus());
        }
        System.out.println("   Karim is student " + karimStudent.getRegistrationNumber()
                + " in " + karimStudent.getSpecialty() + " (" + karimStudent.getLevel() + ")");
    }

    private static List<Document> allDocuments() {
        List<Document> documents = new ArrayList<Document>();
        for (DocumentType type : DocumentType.values()) {
            documents.add(new Document(type, type.name().toLowerCase() + ".pdf"));
        }
        return documents;
    }
}
