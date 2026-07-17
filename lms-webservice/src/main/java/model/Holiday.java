package model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "holidays")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Holiday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 500)
    private String description;

    @Column(length = 50)
    private String location; // Optional: for region-specific holidays

    @Column(nullable = false)
    private boolean isPaid = true;

    @PrePersist
    @PreUpdate
    private void validateDate() {
        if (date == null) {
            throw new IllegalArgumentException("Holiday date cannot be null");
        }
    }
}
