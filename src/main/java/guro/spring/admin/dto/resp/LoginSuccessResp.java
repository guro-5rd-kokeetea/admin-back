package guro.spring.admin.dto.resp;

import com.fasterxml.jackson.databind.annotation.JsonNaming;

import guro.spring.admin.enums.Authority;
import lombok.Builder;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Builder
public record LoginSuccessResp(
    String branchName,
    String token,
    long branchId,
    Authority authority
) {
    
}
