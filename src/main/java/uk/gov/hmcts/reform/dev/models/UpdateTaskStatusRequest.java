package uk.gov.hmcts.reform.dev.models;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTaskStatusRequest {

    @NotNull(message = "Status must not be null")
    private TaskStatus status;
}
