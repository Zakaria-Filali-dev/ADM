package unisys.adm;

import unisys.core.Department;

/** A field of study offered in first year, with a limited number of seats. */
public class Specialty {

    private final String code;
    private final String name;
    private final int capacity;
    private final Department department;

    public Specialty(String code, String name, int capacity, Department department) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("The capacity must be positive");
        }
        this.code = code;
        this.name = name;
        this.capacity = capacity;
        this.department = department;
    }

    public String getCode() { return code; }

    public String getName() { return name; }

    public int getCapacity() { return capacity; }

    public Department getDepartment() { return department; }
}
