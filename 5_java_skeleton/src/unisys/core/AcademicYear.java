package unisys.core;

import java.time.LocalDate;

/** SHARED CORE: one academic year, for example "2026/2027". */
public class AcademicYear {

    private final String label;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public AcademicYear(String label, LocalDate startDate, LocalDate endDate) {
        this.label = label;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getLabel() { return label; }

    public LocalDate getStartDate() { return startDate; }

    public LocalDate getEndDate() { return endDate; }
}
