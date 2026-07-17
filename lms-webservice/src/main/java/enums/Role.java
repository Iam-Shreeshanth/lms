package enums;

/**
 * Enumeration representing user roles in the leave management system.
 * Roles determine access levels and permissions.
 */
public enum Role {

    /**
     * Regular employee: can apply for leave, view own balance and history,
     * and cancel own pending requests.
     */
    EMPLOYEE,

    /**
     * Manager: can do everything an EMPLOYEE can, plus approve/reject
     * leave requests for their team and view team leave calendar.
     */
    MANAGER,

    /**
     * HR: can manage all employees, adjust leave balances, manage leave types,
     * and override/approve requests across the organization.
     */
    HR,

    /**
     * Admin: full system access including configuration, holidays,
     * user management, and administrative operations.
     */
    ADMIN
}
