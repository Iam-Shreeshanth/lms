package enums;

/**
 * Enumeration representing the status of a leave request.
 */
public enum LeaveStatus {

    /**
     * Leave request has been submitted but not yet reviewed.
     */
    PENDING,

    /**
     * Leave request has been approved by manager/HR.
     */
    APPROVED,

    /**
     * Leave request has been rejected by manager/HR.
     */
    REJECTED,

    /**
     * Leave request has been cancelled by the employee (before approval)
     * or by admin/HR in special cases.
     */
    CANCELLED
}
