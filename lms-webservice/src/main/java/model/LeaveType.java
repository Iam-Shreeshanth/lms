package model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class LeaveType {
    @Id
    @GeneratedValue
    private Long id;
    private String name;             // e.g., Annual, Sick, Maternity
    private String code;             // e.g., AL, SL, ML
    private int defaultDaysPerYear;
    private boolean carryForwardAllowed;
    private int maxCarryForwardDays;
    private boolean requiresDocument; // medical cert, etc.
    private boolean paid;
}

