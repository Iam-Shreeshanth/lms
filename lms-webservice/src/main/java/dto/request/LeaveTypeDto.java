package dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LeaveTypeDto {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Code is required")
    private String code;

    @NotNull(message = "Default days per year is required")
    private Integer defaultDaysPerYear;

    private Boolean carryForwardAllowed = false;

    private Integer maxCarryForwardDays = 0;

    private Boolean requiresDocument = false;

    private Boolean paid = true;
}