---
title: "UniSys – ADM (Admissions) – Requirements Specification"
---

**Software Engineering II · Mini-project UniSys · L3 Computer Systems · 2026/2027**\
**Group 01 · Team 01 · Subsystem ADM – Admissions**\
**Members: Filali Zakaria, Mechali Abderrahman**

# 1. Context and problem

UniSys manages student life from admission to graduation. The **ADM** subsystem covers the first step: a candidate applies to a first-year specialty, the admissions office decides, and an admitted candidate becomes a **Student** of the shared core. ADM ends at the moment the Student exists; everything after (groups, timetables, housing, attendance) belongs to other subsystems.

ADM is split in three features, as required by the project sheet:

| Feature | Use case | What it does |
|---|---|---|
| **F1** Submit an application | UC-ADM-01 | The applicant applies to one specialty with the required documents. |
| **F2** Review and decide | UC-ADM-02 | An admissions officer verifies the documents and accepts, waitlists or rejects. |
| **F3** Enroll an admitted applicant | UC-ADM-03 (extended by UC-ADM-04) | The accepted applicant confirms and pays; the system creates the Student. A missed deadline frees the seat for the next waitlisted applicant. |

**Exceptions to model** (one per feature, drawn in the sequence diagrams): a *late application is refused* (F1); *an acceptance beyond the capacity is denied* (F2); *a late confirmation expires the acceptance and frees the seat* (F3).

# 2. Objectives

- **O-1** Every application of a campaign is stored once, with its documents and a score, and can be found again.
- **O-2** Decisions are fair: applications are examined best score first, and no specialty receives more admitted candidates than its capacity.
- **O-3** An accepted applicant becomes a Student, with a university account, only after paying the registration fee.
- **O-4** Seats left unused after the confirmation deadline are given to waitlisted applicants.

# 3. Stakeholders and actors

| Actor | Kind | Role in ADM |
|---|---|---|
| **Applicant** | Human, primary | Submits an application (F1) and confirms the enrollment (F3). Not yet a Student. |
| **Admissions Officer** | Human, primary | A *Staff* member of the *Admissions* service. Reviews and decides (F2). |
| **Notification Service** | Non-human, secondary (shared) | Delivers the messages sent to applicants in F1, F2 and F3. |
| **Payment Gateway** (CCP / Edahabia) | Non-human, secondary (shared) | Collects the registration fee in F3. |
| **University Identity Service** | Non-human, secondary (shared) | Creates the account of the new Student in F3. |
| **Timetabling (TIM)** | Non-human, secondary (other subsystem) | Receives the new Student so that a group can be assigned. This is the **exchange with another subsystem**. |

Other interested parties (not actors): the Admissions Office (owns the rules), the Finance Office (registration fee), departments (offer the specialties).

# 4. Functional requirements

## 4.1 Description of the features (use cases)

The structure follows the lecture "Description of use cases" (Cockburn).

### UC-ADM-01 – Submit application (F1)

| Item | Description |
|---|---|
| **Short description** | An applicant applies to one specialty offered by the campaign and attaches the required documents. |
| **Actors** | Applicant (primary). Notification Service (secondary). |
| **Trigger** | The applicant sends the application. |
| **Precondition** | A campaign exists with its dates and its specialties. The applicant is identified (A-02). |
| **Postcondition** | The application is stored with status SUBMITTED, its documents and a score equal to the applicant's baccalaureate average. The applicant is notified. |
| **Standard process** | (1) The applicant chooses a specialty. (2) The applicant attaches one document of each required type. (3) The applicant submits. (4) The system checks that the campaign is open, the specialty is offered, the applicant has no other application and the documents are complete. (5) The system stores the application as SUBMITTED. (6) The system notifies the applicant. |
| **Alternative processes** | **(4') The campaign is closed: the application is refused (late application).** (4'') The specialty is not offered: refused. (4''') The applicant already has an application: refused. (4'''') A required document is missing: refused. |
| **Error situations** | The four refusals above. |
| **System state on error** | Nothing is stored. If the notification of step (6) fails, the application stays stored (NFR-ADM-02). |

### UC-ADM-02 – Review and decide application (F2)

| Item | Description |
|---|---|
| **Short description** | An admissions officer verifies the documents of an application and accepts it, places it on the waitlist or rejects it. |
| **Actors** | Admissions Officer (primary). Notification Service (secondary). |
| **Trigger** | The campaign has closed and the officer starts to process the applications of a specialty. |
| **Precondition** | The officer is authenticated and belongs to the Admissions service. The campaign has closed. The application is SUBMITTED. |
| **Postcondition** | The application is ACCEPTED (with a confirmation deadline), WAITLISTED or REJECTED (with a reason). The officer and the date are recorded. The applicant is notified. |
| **Standard process** | (1) The officer asks for the pending applications of a specialty; the system lists them best score first. (2) The officer opens one; the system sets it UNDER_REVIEW. (3) The officer verifies each document. (4) The officer chooses ACCEPT. (5) The system checks that the campaign has closed and that a seat is free. (6) The system accepts the application and sets its confirmation deadline. (7) The system notifies the applicant. |
| **Alternative processes** | **(5') No seat is free: ACCEPT is denied (acceptance beyond capacity).** (6') The officer chooses WAITLIST instead (all documents verified). (4') A document is invalid: the officer chooses REJECT and gives a reason. |
| **Error situations** | Campaign still open; officer outside the Admissions service; unverified document on ACCEPT or WAITLIST; REJECT without reason; no free seat. |
| **System state on error** | The application keeps its status (SUBMITTED or UNDER_REVIEW). No notification is sent. |

### UC-ADM-03 – Enroll admitted applicant (F3)

| Item | Description |
|---|---|
| **Short description** | An accepted applicant confirms and pays; the system creates the Student and the university account. |
| **Actors** | Applicant (primary). Payment Gateway, University Identity Service, Timetabling (TIM), Notification Service (secondary). |
| **Trigger** | The accepted applicant confirms the enrollment. |
| **Precondition** | The application is ACCEPTED. |
| **Postcondition** | The application is ENROLLED and linked to a new Student (registration number, level L1, specialty). The account exists, TIM knows the Student and the applicant is notified. |
| **Standard process** | (1) The applicant confirms. (2) The system checks that the application is ACCEPTED and that the confirmation deadline is not over. (3) The system charges the registration fee. (4) The system creates the Student. (5) The system requests the account from the University Identity Service. (6) The system sends the Student to TIM. (7) The system sets the application ENROLLED. (8) The system notifies the applicant. |
| **Alternative processes** | **(2') The deadline is over: the confirmation is refused, the application becomes EXPIRED and UC-ADM-04 is executed (late confirmation).** (2'') The application is not ACCEPTED: refused. (3') The payment is refused: the confirmation is refused and the application stays ACCEPTED, so the applicant can try again before the deadline. |
| **Error situations** | Deadline missed; wrong status; payment refused. |
| **System state on error** | No Student and no account are created. Deadline missed: EXPIRED. Other errors: the application keeps its status. |

### UC-ADM-04 – Release seat and promote next waitlisted applicant (F3, «extend» UC-ADM-03)

| Item | Description |
|---|---|
| **Short description** | When an acceptance expires, the freed seat is offered to the waitlisted applicant of the same specialty with the best score. |
| **Extends** | UC-ADM-03 at the extension point *late confirmation*. **Condition:** the confirmation deadline is missed. |
| **Postcondition** | The expired application is EXPIRED. The best waitlisted application becomes ACCEPTED with a new confirmation deadline and its applicant is notified. If nobody is waitlisted, the seat simply stays free. |
| **Justification of the «extend»** | The behaviour is optional: UC-ADM-03 normally ends in an enrollment and never needs it. It runs only under a condition and at a precise point of UC-ADM-03, as the lecture describes. |

**Relationships that were not used, and why.** No «include» is drawn: payment, account creation and notification are *steps* of the use cases, and the lecture warns against turning steps into use cases (functional decomposition). No actor generalization is drawn: the Admissions Officer is a Staff member of the shared core, not a specialization of Applicant.

## 4.2 Functional requirements table

Priority: **M**ust / **S**hould / **C**ould. Source: who asked for it.

### Feature F1 – Submit an application (UC-ADM-01)

| ID | Type | Statement | Priority | Source | Acceptance test |
|---|---|---|---|---|---|
| FR-ADM-01 | Functional | The system shall accept an application only from the opening date to the closing date of the campaign, both included. | M | Admissions Office | Campaign 1–15 July: submit on 15 July, accepted; submit on 16 July, refused. |
| FR-ADM-02 | Functional | An applicant can apply to one specialty offered by the campaign. | M | Applicant | Apply to a specialty that the campaign does not offer: refused. Apply to an offered one: accepted. |
| FR-ADM-03 | Functional | The system shall refuse an application from an applicant who already has an application in the campaign. | M | Admissions Office | Submit twice with the same applicant: the second is refused and the first is unchanged. |
| FR-ADM-04 | Functional | The system shall refuse an application that does not contain one document of each required type (baccalaureate certificate, transcript, national ID, photo). | M | Admissions Office | Submit with three documents: refused. Submit with the four: accepted. |
| FR-ADM-05 | Functional | The system shall store each accepted submission with status SUBMITTED, the submission date and a unique application number. | M | Admissions Officer | After two submissions, both have status SUBMITTED and different numbers. |
| FR-ADM-06 | Functional | The system shall set the score of an application to the baccalaureate average of the applicant at submission. | M | Admissions Office | Applicant with average 15.2: the application has score 15.2. |
| FR-ADM-07 | Functional | The system shall attempt to notify the applicant that the application was received. | S | Applicant | After a submission, a notification record exists for the applicant. |

### Feature F2 – Review and decide (UC-ADM-02)

| ID | Type | Statement | Priority | Source | Acceptance test |
|---|---|---|---|---|---|
| FR-ADM-08 | Functional | An admissions officer can list the applications of a specialty that are still to be decided, best score first. | M | Admissions Officer | Scores 14.0, 16.5, 15.2 are listed 16.5, 15.2, 14.0. For equal scores the earlier submission comes first. |
| FR-ADM-09 | Functional | An admissions officer can start the review of a submitted application, which sets its status to UNDER_REVIEW. | M | Admissions Officer | A SUBMITTED application becomes UNDER_REVIEW. Starting the review of an ACCEPTED application is refused. |
| FR-ADM-10 | Functional | An admissions officer can mark a document of an application under review as verified. | M | Admissions Officer | After the action the document is verified. The same action on an application that is not under review is refused. |
| FR-ADM-11 | Functional | The system shall accept an application only when all its documents are verified. | M | Admissions Office | One document not verified: ACCEPT is refused. All four verified: ACCEPT is allowed. |
| FR-ADM-12 | Functional | The system shall refuse to accept an application when the accepted and enrolled applications of its specialty already equal the capacity. | M | Admissions Office | Capacity 1 and one ACCEPTED application: accepting a second one is refused and it stays UNDER_REVIEW. |
| FR-ADM-13 | Functional | An admissions officer can place an application on the waitlist when all its documents are verified. | M | Admissions Officer | All documents verified: the status becomes WAITLISTED. One document not verified: refused. |
| FR-ADM-14 | Functional | An admissions officer can reject an application under review by giving a reason. | M | Admissions Officer | REJECT without a reason is refused. REJECT with a reason gives status REJECTED and the reason is stored. |
| FR-ADM-15 | Functional | The system shall refuse any decision before the campaign has closed. | M | Admissions Office | Closing date 15 July: a decision on 15 July is refused, on 16 July it is allowed. |
| FR-ADM-16 | Functional | The system shall refuse a review or a decision requested by a staff member who is not in the Admissions service. | M | Admissions Office | A Staff member of service "Library" tries to start a review: refused. |
| FR-ADM-17 | Functional | The system shall record the deciding officer and the decision date with each decision. | M | Admissions Office | After a decision, the application shows the officer and the date. |
| FR-ADM-18 | Functional | When it accepts an application, the system shall set its confirmation deadline to the decision date plus the confirmation delay of the campaign. | M | Admissions Office | Delay 7 days, decision on 20 July: the deadline is 27 July. |
| FR-ADM-19 | Functional | The system shall attempt to notify the applicant of each decision. | S | Applicant | After each decision, a notification record exists for the applicant. |

### Feature F3 – Enroll an admitted applicant (UC-ADM-03, UC-ADM-04)

| ID | Type | Statement | Priority | Source | Acceptance test |
|---|---|---|---|---|---|
| FR-ADM-20 | Functional | An applicant can confirm the enrollment of an ACCEPTED application on or before its confirmation deadline. | M | Applicant | Deadline 27 July: a confirmation on 27 July starts the enrollment. |
| FR-ADM-21 | Functional | The system shall refuse the confirmation of an application whose status is not ACCEPTED. | M | Admissions Office | Confirm a WAITLISTED application: refused and the status is unchanged. |
| FR-ADM-22 | Functional | The system shall charge the registration fee through the Payment Gateway before enrolling the applicant. | M | Finance Office | Payment accepted: the enrollment goes on. Payment refused: the application stays ACCEPTED and no Student exists. |
| FR-ADM-23 | Functional | When the payment succeeds, the system shall create a Student with a unique registration number, the level L1 and the specialty of the application. | M | Admissions Office | The Student exists with level L1 and the right specialty. Two enrollments give different registration numbers. |
| FR-ADM-24 | Functional | The system shall request a university account for the new Student from the University Identity Service. | M | IT Service | The Identity Service receives one request for that Student. |
| FR-ADM-25 | Functional | The system shall send the new Student to the Timetabling subsystem. | S | Timetabling Office | TIM receives the Student with registration number, level and specialty. |
| FR-ADM-26 | Functional | The system shall set the application to ENROLLED and link it to the new Student. | M | Admissions Officer | After the enrollment the status is ENROLLED and the application points to the Student. |
| FR-ADM-27 | Functional | The system shall attempt to notify the applicant of the enrollment and of the registration number. | S | Applicant | After the enrollment, a notification with the registration number exists. |
| FR-ADM-28 | Functional | The system shall refuse a confirmation made after the confirmation deadline and set the application to EXPIRED. | M | Admissions Office | Deadline 27 July: a confirmation on 28 July is refused and the status is EXPIRED. |
| FR-ADM-29 | Functional | When an application expires, the system shall give the freed seat to the waitlisted application of the same specialty with the best score, by setting it to ACCEPTED with a new confirmation deadline. | M | Admissions Office | Waitlist with scores 15.2 and 14.0: the 15.2 application becomes ACCEPTED with deadline = expiry day + delay. |
| FR-ADM-30 | Functional | The system shall attempt to notify the applicant who receives a freed seat. | S | Applicant | After the promotion, a notification record exists for that applicant. |

# 5. Non-functional requirements

| ID | Type | Statement | Priority | Source | Acceptance test |
|---|---|---|---|---|---|
| NFR-ADM-01 | Security | Only authenticated users can start a review or take a decision. Authentication uses the University Identity Service. | M | IT Service | A review request without a valid session is refused. |
| NFR-ADM-02 | Reliability | A notification failure shall not remove or change a stored application. | M | Admissions Office | Simulate a failed send after a submission: the application stays stored with status SUBMITTED. |
| NFR-ADM-03 | Performance | 95% of the listings of the pending applications of a specialty with 2,000 applications shall be returned in under 2 seconds under the agreed lab load. | S | Admissions Officer | Run 100 listings: at least 95 answer in under 2 seconds. |
| NFR-ADM-04 | Privacy | An applicant can read only his or her own application. | M | Applicant | An applicant requests the application of another applicant: refused. |
| NFR-ADM-05 | Usability | A first-time applicant shall complete a submission with at most one prompt from a moderator. | S | Applicant | Five first-time users submit an application: each needs at most one prompt. |

# 6. Business rules

| ID | Type | Statement | Priority | Source | Acceptance test |
|---|---|---|---|---|---|
| BR-ADM-01 | Rule | Applications are accepted only from the opening date to the closing date of the campaign, both included. | M | Admissions Office | An application on the day after the closing date is refused. |
| BR-ADM-02 | Rule | An applicant has at most one application per campaign (one academic year), for one specialty. | M | Admissions Office | A second application of the same applicant is refused. |
| BR-ADM-03 | Rule | An application contains one document of each required type: baccalaureate certificate, transcript, national ID and photo. | M | Admissions Office | An application with a missing photo is refused. |
| BR-ADM-04 | Rule | Decisions are taken only after the closing date, so that all applications compete together. | M | Admissions Office | A decision on the closing date is refused. |
| BR-ADM-05 | Rule | The accepted and enrolled applications of a specialty never exceed its capacity. | M | Admissions Office | With capacity 1, a second ACCEPT is refused. |
| BR-ADM-06 | Rule | Only staff of the Admissions service review applications and take decisions. | M | Admissions Office | Staff of another service are refused. |
| BR-ADM-07 | Rule | An application can be accepted or waitlisted only when all its documents are verified. | M | Admissions Office | ACCEPT with one unverified document is refused. |
| BR-ADM-08 | Rule | An accepted applicant must confirm and pay within the confirmation delay (7 days by default) counted from the decision date. After that the acceptance expires. | M | Admissions Office | Decision on 20 July, delay 7: confirmation on 28 July is refused and the application is EXPIRED. |
| BR-ADM-09 | Rule | A freed seat goes to the waitlisted applicant with the best score; for equal scores, the earlier submission wins. Lists shown to officers use the same order. | M | Admissions Office | Waitlist 15.2 and 14.0: the 15.2 applicant gets the seat. Equal scores: the earlier submission gets it. |

# 7. Assumptions and constraints

**Assumptions**

- **A-01** The campaign (dates, confirmation delay, registration fee), the specialties and their capacities are entered beforehand by the Admissions Office.
- **A-02** Applicants are identified by an applicant portal handled outside ADM; ADM receives an identified Applicant.
- **A-03** A document is a file of which ADM keeps the type and the name; the officer checks its validity and marks it "verified".
- **A-04** The score is the baccalaureate average on a scale of 20, declared at submission and checked by the officer through the transcript.
- **A-05** All admitted students start in level L1.
- **A-06** A specialty belongs to one Department of the shared core, and a campaign belongs to one AcademicYear.
- **A-07** A person who becomes a Student keeps the same id.
- **A-08** The registration fee is the same for all specialties of a campaign (amount in DZD).

**Constraints**

- **C-01** Staff authentication uses the University Identity Service.
- **C-02** Payments use the shared Payment Gateway (CCP / Edahabia).
- **C-03** Notifications use the shared Notification Service.
- **C-04** The shared core classes (Person, Student, Teacher, Staff, Department, AcademicYear) are reused unchanged.

# 8. Out of scope

- **OS-01** Creating and editing campaigns, specialties and capacities.
- **OS-02** Doctoral admissions (subsystem PHD), transfers and procedures for foreign students.
- **OS-03** Appeals against a rejection.
- **OS-04** Refund of the registration fee.
- **OS-05** An automatic nightly job that expires late acceptances. In this design the expiry happens when the applicant confirms late (FR-ADM-28).
- **OS-06** Groups, timetables, housing and scholarships of the new student (other subsystems).
- **OS-07** Authentication of applicants (A-02).

# 9. Traceability

| Use case | Requirements | Business rules | Sequence diagram | Main classes and operations |
|---|---|---|---|---|
| UC-ADM-01 Submit application | FR-ADM-01 to 07, NFR-ADM-02, 04, 05 | BR-ADM-01, 02, 03 | SD-ADM-F1 | ApplicationService.submitApplication; AdmissionCampaign.isOpen, offers, findApplicationOf, addApplication; Application.addDocument, isComplete |
| UC-ADM-02 Review and decide | FR-ADM-08 to 19, NFR-ADM-01, 03 | BR-ADM-04 to 07, 09 | SD-ADM-F2 | ReviewService.listPendingApplications, startReview, verifyDocument, decide; AdmissionCampaign.getApplicationsFor, hasClosed, hasFreeSeat, confirmationDeadline; Application.startReview, accept, waitlist, reject; Document.verify |
| UC-ADM-03 Enroll admitted applicant | FR-ADM-20 to 27 | BR-ADM-08 | SD-ADM-F3 | EnrollmentService.confirmEnrollment; Application.isConfirmationOpen, confirmEnrollment; Student; PaymentGateway.charge; UniversityIdentityService.createAccount; TimetablingService.registerStudent |
| UC-ADM-04 Release seat and promote | FR-ADM-28 to 30 | BR-ADM-08, 09 | SD-ADM-F3 (exception flow) | EnrollmentService.releaseSeat; Application.expire, promote; AdmissionCampaign.findNextWaitlisted |

# Annex – Glossary

| Term | Definition |
|---|---|
| Campaign | The admission period of one academic year: opening and closing dates, confirmation delay, registration fee, offered specialties. |
| Specialty | A first-year field of study with a limited capacity, belonging to a department. |
| Application | One applicant, one specialty, one set of documents, one status, one score. |
| Score | The baccalaureate average of the applicant, on 20, used to rank applications. |
| Capacity | The number of seats of a specialty. |
| Seat | A place given to an application that is ACCEPTED or ENROLLED. |
| Waitlist | The WAITLISTED applications of a specialty, ranked by score. |
| Confirmation deadline | Last day on which an accepted applicant can confirm and pay. |
| Enrollment | Confirmation and payment, which create the Student. |
