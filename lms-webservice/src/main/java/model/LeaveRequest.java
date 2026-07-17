package model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import enums.LeaveStatus;

@Entity
public class LeaveRequest {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Employee employee;

    @ManyToOne
    private LeaveType leaveType;

    private LocalDate startDate;
    private LocalDate endDate;
    private int numberOfDays;        // calculated, excluding weekends/holidays
    private String reason;
    private String documentUrl;      // uploaded attachment if required

    @Enumerated(EnumType.STRING)
    private LeaveStatus status;      // PENDING, APPROVED, REJECTED, CANCELLED

    @ManyToOne
    private Employee reviewedBy;

    private String reviewComment;
    private LocalDateTime appliedAt;
    private LocalDateTime reviewedAt;
}

