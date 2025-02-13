package guro.spring.admin.dto.repo;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import guro.spring.admin.enums.BranchStatus;
import lombok.Builder;

public class BranchRepoDTO {
    @Builder
    public static record BranchAndTotalSales(
        @JsonProperty("branch_name")
        String branchName, 
        @JsonProperty("total_sales")
        long totalSales) {}

    public static record BranchInfo(
            String email, // 이메일
            String name, // 지점명
            String address, // 주소
            String phone // 전화번호
    ) {}

    public static record BranchDetail(
            String email, // 이메일
            String name, // 지점명
            String address, // 주소
            String phone, // 전화번호
            BranchStatus status // 지점 상태
    ) {}
}
