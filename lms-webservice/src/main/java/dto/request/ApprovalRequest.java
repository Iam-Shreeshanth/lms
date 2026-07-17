package dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApprovalRequest {

    @Size(max = 500, message = "Comment must be less than 500 characters")
    private String comment;

    // Optional: additional fields like reviewedBy, etc. can be added
}
