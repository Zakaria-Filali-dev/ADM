package unisys.adm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import unisys.core.Staff;
import unisys.core.Student;

/**
 * An application of one applicant to one specialty.
 * It owns its documents (composition) and protects its own life cycle:
 * every status change goes through a method that checks the current status.
 */
public class Application {

    /** Best score first; for equal scores, the earlier submission first (BR-ADM-09). */
    public static final Comparator<Application> BY_MERIT =
            Comparator.comparingDouble(Application::getScore).reversed()
                    .thenComparing(Application::getSubmissionDate);

    private final String applicationNumber;
    private final Applicant applicant;
    private final Specialty specialty;
    private final LocalDate submissionDate;
    private final double score;
    private ApplicationStatus status;
    private final List<Document> documents = new ArrayList<Document>();
    private Staff decidedBy;
    private LocalDate decisionDate;
    private String decisionNote;
    private LocalDate confirmationDeadline;
    private Student student;

    public Application(String applicationNumber, Applicant applicant, Specialty specialty,
                       LocalDate submissionDate) {
        this.applicationNumber = applicationNumber;
        this.applicant = applicant;
        this.specialty = specialty;
        this.submissionDate = submissionDate;
        this.score = applicant.getBaccalaureateAverage();   // FR-ADM-06
        this.status = ApplicationStatus.SUBMITTED;           // FR-ADM-05
    }

    // ---------- F1 : submission ----------

    public void addDocument(Document document) {
        requireStatus(ApplicationStatus.SUBMITTED);
        documents.add(document);
    }

    /** True if the application holds one document of each required type (BR-ADM-03). */
    public boolean isComplete() {
        for (DocumentType type : DocumentType.values()) {
            if (!hasDocumentOfType(type)) {
                return false;
            }
        }
        return true;
    }

    // ---------- F2 : review and decision ----------

    public boolean allDocumentsVerified() {
        for (Document document : documents) {
            if (!document.isVerified()) {
                return false;
            }
        }
        return !documents.isEmpty();
    }

    public void startReview() {
        requireStatus(ApplicationStatus.SUBMITTED);
        status = ApplicationStatus.UNDER_REVIEW;
    }

    public void accept(Staff officer, LocalDate decisionDate, LocalDate confirmationDeadline) {
        requireStatus(ApplicationStatus.UNDER_REVIEW);
        requireVerifiedDocuments();
        this.status = ApplicationStatus.ACCEPTED;
        this.decidedBy = officer;
        this.decisionDate = decisionDate;
        this.confirmationDeadline = confirmationDeadline;
    }

    public void waitlist(Staff officer, LocalDate decisionDate) {
        requireStatus(ApplicationStatus.UNDER_REVIEW);
        requireVerifiedDocuments();
        this.status = ApplicationStatus.WAITLISTED;
        this.decidedBy = officer;
        this.decisionDate = decisionDate;
    }

    public void reject(Staff officer, LocalDate decisionDate, String reason) {
        requireStatus(ApplicationStatus.UNDER_REVIEW);
        if (reason == null || reason.trim().isEmpty()) {
            throw new AdmissionException("A rejection needs a reason");
        }
        this.status = ApplicationStatus.REJECTED;
        this.decidedBy = officer;
        this.decisionDate = decisionDate;
        this.decisionNote = reason;
    }

    // ---------- F3 : enrollment ----------

    /** True if the application is ACCEPTED and the deadline is not over (BR-ADM-08). */
    public boolean isConfirmationOpen(LocalDate today) {
        return status == ApplicationStatus.ACCEPTED && !today.isAfter(confirmationDeadline);
    }

    public void confirmEnrollment(Student student) {
        requireStatus(ApplicationStatus.ACCEPTED);
        this.student = student;
        this.status = ApplicationStatus.ENROLLED;
    }

    /** The accepted applicant missed the deadline: the application ends. */
    public void expire() {
        requireStatus(ApplicationStatus.ACCEPTED);
        this.status = ApplicationStatus.EXPIRED;
    }

    /** A seat was freed: a waitlisted application becomes ACCEPTED with a new deadline. */
    public void promote(LocalDate newConfirmationDeadline) {
        requireStatus(ApplicationStatus.WAITLISTED);
        this.status = ApplicationStatus.ACCEPTED;
        this.confirmationDeadline = newConfirmationDeadline;
    }

    // ---------- helpers ----------

    private boolean hasDocumentOfType(DocumentType type) {
        for (Document document : documents) {
            if (document.getType() == type) {
                return true;
            }
        }
        return false;
    }

    private void requireStatus(ApplicationStatus expected) {
        if (status != expected) {
            throw new AdmissionException("Application " + applicationNumber + " is "
                    + status + " but " + expected + " is required");
        }
    }

    private void requireVerifiedDocuments() {
        if (!allDocumentsVerified()) {
            throw new AdmissionException("All documents must be verified first (BR-ADM-07)");
        }
    }

    // ---------- getters ----------

    public String getApplicationNumber() { return applicationNumber; }

    public Applicant getApplicant() { return applicant; }

    public Specialty getSpecialty() { return specialty; }

    public LocalDate getSubmissionDate() { return submissionDate; }

    public double getScore() { return score; }

    public ApplicationStatus getStatus() { return status; }

    public List<Document> getDocuments() { return Collections.unmodifiableList(documents); }

    public Staff getDecidedBy() { return decidedBy; }

    public LocalDate getDecisionDate() { return decisionDate; }

    public String getDecisionNote() { return decisionNote; }

    public LocalDate getConfirmationDeadline() { return confirmationDeadline; }

    public Student getStudent() { return student; }
}
