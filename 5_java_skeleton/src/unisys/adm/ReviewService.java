package unisys.adm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import unisys.core.Staff;

/** Feature F2 - Review and decide an application (UC-ADM-02, SD-ADM-F2). */
public class ReviewService {

    /** Only staff attached to this service may review and decide (BR-ADM-06). */
    public static final String ADMISSIONS_SERVICE = "Admissions";

    private final AdmissionCampaign campaign;
    private final NotificationService notificationService;

    public ReviewService(AdmissionCampaign campaign, NotificationService notificationService) {
        this.campaign = campaign;
        this.notificationService = notificationService;
    }

    /** Applications of a specialty still to decide, best score first (FR-ADM-08). */
    public List<Application> listPendingApplications(Specialty specialty) {
        List<Application> pending = new ArrayList<Application>();
        for (Application application : campaign.getApplicationsFor(specialty)) {
            ApplicationStatus status = application.getStatus();
            if (status == ApplicationStatus.SUBMITTED || status == ApplicationStatus.UNDER_REVIEW) {
                pending.add(application);
            }
        }
        Collections.sort(pending, Application.BY_MERIT);
        return pending;
    }

    public void startReview(Application application, Staff officer) {
        requireAdmissionsOfficer(officer);
        application.startReview();
    }

    public void verifyDocument(Application application, Document document, Staff officer) {
        requireAdmissionsOfficer(officer);
        if (application.getStatus() != ApplicationStatus.UNDER_REVIEW
                || !application.getDocuments().contains(document)) {
            throw new AdmissionException("The document must belong to an application under review");
        }
        document.verify();
    }

    /**
     * Records the decision of the officer.
     * @throws AdmissionException officer not from Admissions (BR-ADM-06), campaign still open
     *         (BR-ADM-04), no free seat for an ACCEPT (BR-ADM-05) or a refused status change
     */
    public void decide(Application application, Staff officer, Decision decision,
                       String note, LocalDate today) {
        requireAdmissionsOfficer(officer);
        if (!campaign.hasClosed(today)) {
            throw new AdmissionException("Decisions are allowed only after the campaign has closed");
        }

        switch (decision) {
            case ACCEPT:
                if (!campaign.hasFreeSeat(application.getSpecialty())) {
                    throw new AdmissionException("No free seat left in "
                            + application.getSpecialty().getName() + ": waitlist the application");
                }
                application.accept(officer, today, campaign.confirmationDeadline(today));
                break;
            case WAITLIST:
                application.waitlist(officer, today);
                break;
            case REJECT:
                application.reject(officer, today, note);
                break;
            default:
                throw new AdmissionException("Unknown decision " + decision);
        }

        notificationService.send(application.getApplicant(),
                "Application " + application.getApplicationNumber()
                        + ": " + application.getStatus() + ".");
    }

    private void requireAdmissionsOfficer(Staff officer) {
        if (!ADMISSIONS_SERVICE.equals(officer.getService())) {
            throw new AdmissionException("Only staff of the Admissions service can do this");
        }
    }
}
