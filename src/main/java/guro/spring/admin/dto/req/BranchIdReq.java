package guro.spring.admin.dto.req;

import jakarta.validation.constraints.NotNull;

public record BranchIdReq(
    @NotNull Long branchId
) {
    
}
