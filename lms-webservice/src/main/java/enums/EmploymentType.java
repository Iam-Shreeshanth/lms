package enums;

/**
 * Enumeration representing the type of employment for an employee.
 * Used to differentiate between various employment arrangements
 * which may affect leave entitlements and benefits.
 */
public enum EmploymentType {

    /**
     * Full-time employee - typically works standard hours (e.g., 40 hours/week)
     * and receives full benefits including complete leave entitlement.
     */
    FULL_TIME,

    /**
     * Part-time employee - works fewer hours than full-time staff.
     * Leave entitlements are usually prorated based on hours worked.
     */
    PART_TIME,

    /**
     * Contract employee - hired for a fixed term or specific project.
     * May have different leave policies depending on contract terms.
     */
    CONTRACT,

    /**
     * Intern - temporary position, typically for students or trainees.
     * Usually has limited or no leave entitlement.
     */
    INTERN,

    /**
     * Temporary employee - hired for short-term needs or seasonal work.
     * Leave policies vary by organization and local regulations.
     */
    TEMPORARY
}