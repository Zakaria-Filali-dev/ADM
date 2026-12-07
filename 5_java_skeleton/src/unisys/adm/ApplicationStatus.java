package unisys.adm;

/** Life cycle of an application, from submission to enrollment. */
public enum ApplicationStatus {
    SUBMITTED,      // F1: received, waiting for an officer
    UNDER_REVIEW,   // F2: an officer started the review
    ACCEPTED,       // F2: seat offered, waiting for confirmation (F3)
    WAITLISTED,     // F2: eligible but no free seat
    REJECTED,       // F2: refused, with a reason
    ENROLLED,       // F3: confirmed and paid, a Student exists
    EXPIRED         // F3: confirmation deadline missed, seat released
}
