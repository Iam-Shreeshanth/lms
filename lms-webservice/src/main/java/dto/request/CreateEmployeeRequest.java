package dto.request;

import enums.EmploymentType;
import enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateEmployeeRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be less than 50 characters")
    private String firstName;

    @Size(max = 50, message = "Last name must be less than 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Department is required")
    private String department;

    @Size(max = 100, message = "Designation must be less than 100 characters")
    private String designation;

    @NotNull(message = "Joining date is required")
    @Past(message = "Joining date must be in the past")
    private LocalDate joiningDate;

    @NotNull(message = "Role is required")
    private Role role;

    @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;

    private Long managerId;

    private Boolean active = true;
}
