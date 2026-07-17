package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class LeaveBalance {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Employee employee;

    @ManyToOne
    private LeaveType leaveType;

    private int year;
    private float allocated;
    private float used;
    private float pending;           // days in PENDING requests
    private float available;         // allocated - used - pending
    private float carriedForward;
}

