package guro.spring.admin.dto.repo;

public class BranchInventoryRepoDTO {
    public static record BranchInventoryStats (
        String branchName, // 지점 이름 (본사 조회 시 사용)
        String ingredientName, // 재료 이름
        int quantity, // 재료 수량
        int price // 재료 단가
    ) {}
}
