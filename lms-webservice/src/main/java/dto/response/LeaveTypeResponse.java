package dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeaveTypeResponse {

    private Long id;
    private String name;
    private String code;
    private Integer defaultDaysPerYear;
    private Boolean carryForwardAllowed;
    private Integer maxCarryForwardDays;
    private Boolean requiresDocument;
    private Boolean paid;
}
