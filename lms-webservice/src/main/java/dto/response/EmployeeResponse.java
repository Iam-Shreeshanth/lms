package dto.response;

import enums.EmploymentType;
import enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class EmployeeResponse {

    private Long id;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String designation;
    private LocalDate joiningDate;
    private Role role;
    private EmploymentType employmentType;
    private Long managerId;
    private String managerName;
    private Boolean active;
}
