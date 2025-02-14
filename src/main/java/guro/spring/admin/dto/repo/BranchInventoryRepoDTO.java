package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

public class BranchInventoryRepoDTO {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static record Ingredients (
            Long id, // 재료 ID
            String name, // 재료 이름
            int quantity, // 재료 수량
            int price, // 재료 단가
            String branchName // 지점 이름 (본사 조회 시 사용)
    ) {}
}
