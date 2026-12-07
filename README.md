# UniSys – ADM (Admissions)

**Software Engineering II · Mini-project · L3 Computer Systems 2026/2027 · Univ. Djilali Bounaama, Khemis Miliana**

| | |
|---|---|
| **Group / Team** | Group 01 / Team 01 |
| **Subsystem** | ADM – Admissions |
| **Members** | Filali Zakaria, Mechali Abderrahman |

## 1. What ADM does

ADM takes a candidate from application to enrollment. It has three features:

| Feature | Use case | Sequence diagram | Exception that is modeled |
|---|---|---|---|
| F1 Submit an application | UC-ADM-01 | SD-ADM-F1 | A late application is refused |
| F2 Review and decide | UC-ADM-02 | SD-ADM-F2 | An acceptance beyond the capacity is denied |
| F3 Enroll an admitted applicant | UC-ADM-03, extended by UC-ADM-04 | SD-ADM-F3 | A late confirmation expires the acceptance and frees the seat |

## 2. Files

```
README.md
1_requirements/        ADM_Requirements.md  +  ADM_Requirements.pdf
2_use_case_diagram/    ADM_UseCaseDiagram.puml / .png / .pdf
3_class_diagram/       ADM_ClassDiagram.puml / .png / .pdf
4_sequence_diagrams/   SD-ADM-F1, SD-ADM-F2, SD-ADM-F3  (.puml / .png / .pdf each)
5_java_skeleton/src/   unisys/core/  (6 shared core classes, unchanged)
                       unisys/adm/   (ADM classes, services, interfaces, AdmissionDemo)
```

`AdmissionDemo` is a small runnable example, not part of the UML model. It plays F1, F2 and F3 with a capacity of one seat, so that the waitlist, the refusal beyond capacity, the late confirmation and the promotion can be seen.

## 6. From UML to Java (how each relationship was translated)

| UML | In the diagram | In the Java code |
|---|---|---|
| Inheritance | hollow-triangle arrow from `Applicant` to `Person` | `class Applicant extends Person` |
| Abstract class | `Person` in italics | `public abstract class Person` |
| Composition (strong ownership) | `AdmissionCampaign ◆→ Application` (0..*) | `private final List<Application> applications = new ArrayList<>()` in the campaign; applications are only reachable through it |
| Composition | `Application ◆→ Document` (4..*) | `private final List<Document> documents` in `Application`; `getDocuments()` returns an unmodifiable view |
| Aggregation (shared parts) | `AdmissionCampaign ◇→ Specialty` (1..*) | `private final List<Specialty> specialties`, filled by `addSpecialty`; a `Specialty` exists without the campaign |
| Association, multiplicity 1 | `Application → Applicant` | `private final Applicant applicant` |
| Association, multiplicity 0..1 | `Application → Staff` (decided by), `Application → Student` | fields `decidedBy` and `student`, `null` until the decision or enrollment |
| Navigability | arrows go from the class that holds the field | `Application` knows `Applicant`; `Applicant` does not know `Application` |
| Interface | «external actor» interfaces | `public interface NotificationService { boolean send(...); }` |
| Dependency «create» | `ApplicationService ..> Application` | `new Application(...)` inside `submitApplication` |
| Enumeration | `ApplicationStatus`, `DocumentType`, `Decision` | `public enum ...` |
| Visibility `-` / `+` | attributes private, operations public | `private` fields, `public` methods |

## 7. Exchange with another subsystem: ADM → Timetabling (TIM)

- **When**: at the end of F3, after the payment and the creation of the Student.
- **What**: ADM sends the new `Student` (registration number, level, specialty) with `TimetablingService.registerStudent(student)`.
- **Why**: TIM owns groups and timetables, and needs to know that the student exists to assign a group. ADM does not decide anything about the group.
- **In the diagrams**: TIM is a secondary actor of UC-ADM-03 and a lifeline of SD-ADM-F3. In the code it is an interface, because TIM is not part of ADM.

## 8. Assumptions

The complete list is in `1_requirements/ADM_Requirements.md` (section 7). The main ones:

- The campaign (dates, delay, fee), the specialties and their capacities are entered beforehand (A-01).
- Applicants are identified by a portal outside ADM (A-02).
- The score is the baccalaureate average on 20 (A-04). All admitted students start in level L1 (A-05).
- An application is for exactly one specialty and one campaign (BR-ADM-02).
- The ADM project sheet was not available to us; the actors, features and rules of ADM are our own reading of "Admissions", written in the same form as the ATT example of the course.

## 11. Who did what

| Deliverable | Filali Zakaria | Mechali Abderrahman |
|---|---|---|
| 1 Requirements | | x |
| 2 Use case diagram | | x |
| 3 Class diagram | x | |
| 4 Sequence diagrams | x | |
| 5 Java skeleton | x | x |
| 6 README | x | x |
