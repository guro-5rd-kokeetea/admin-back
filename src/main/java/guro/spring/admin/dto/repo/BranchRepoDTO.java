package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;

public class BranchRepoDTO {
    @Builder
    public static record BranchAndTotalSales(
        @JsonProperty("branch_name")
        String branchName, 
        @JsonProperty("total_sales")
        long totalSales) {}
}
