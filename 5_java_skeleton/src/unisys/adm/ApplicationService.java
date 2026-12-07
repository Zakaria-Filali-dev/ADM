package unisys.adm;

import java.time.LocalDate;
import java.util.List;

/** Feature F1 - Submit an application (UC-ADM-01, SD-ADM-F1). */
public class ApplicationService {

    private final AdmissionCampaign campaign;
    private final NotificationService notificationService;
    private int nextNumber = 1;

    public ApplicationService(AdmissionCampaign campaign, NotificationService notificationService) {
        this.campaign = campaign;
        this.notificationService = notificationService;
    }

    /**
     * Registers the application of an applicant if the campaign rules allow it.
     * throws AdmissionException campaign closed (BR-ADM-01), specialty not offered,
     *         second application (BR-ADM-02) or missing document (BR-ADM-03)
     */
    public Application submitApplication(Applicant applicant, Specialty specialty,
                                         List<Document> documents, LocalDate today) {
        if (!campaign.isOpen(today)) {
            throw new AdmissionException("Applications are closed on " + today);
        }
        if (!campaign.offers(specialty)) {
            throw new AdmissionException("Specialty " + specialty.getCode() + " is not offered");
        }
        if (campaign.findApplicationOf(applicant).isPresent()) {
            throw new AdmissionException(applicant.getFullName() + " already has an application");
        }

        Application application =
                new Application(newApplicationNumber(), applicant, specialty, today);
        for (Document document : documents) {
            application.addDocument(document);
        }
        if (!application.isComplete()) {
            throw new AdmissionException("The application must contain every required document");
        }

        campaign.addApplication(application);
        // The result is ignored on purpose: a failed notification never changes
        // the application (NFR-ADM-02). Retrying is the job of the Notification Service.
        notificationService.send(applicant,
                "Application " + application.getApplicationNumber() + " received.");
        return application;
    }

    private String newApplicationNumber() {
        return String.format("APP-%04d", nextNumber++);
    }
}
