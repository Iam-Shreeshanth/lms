package dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class HolidayResponse {

    private Long id;
    private String name;
    private LocalDate date;
    private String description;
}
