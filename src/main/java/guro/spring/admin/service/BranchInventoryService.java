package guro.spring.admin.service;

import guro.spring.admin.dto.repo.BranchInventoryRepoDTO;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.BranchInventory;
import guro.spring.admin.entity.Ingredient;
import guro.spring.admin.entity.StockOrder;
import guro.spring.admin.repository.BranchInventoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchInventoryService {
    private final BranchInventoryRepo branchInventoryRepo;

    /**
     * 지점 재고 조회
     * - 특정 지점이 주어지면 해당 지점의 재고 목록 반환
     * - 특정 지점이 NULL이면 전체 지점의 재고 목록 반환 (본사 기준)
     */
    @Transactional(readOnly = true)
    public List<BranchInventoryRepoDTO.Ingredients> getBranchInventories(Branch branch) {
        return (branch != null)
                ? branchInventoryRepo.findInventoryByBranch(branch)  // 특정 지점 재고 조회
                : branchInventoryRepo.findAllBranchInventories();   // 전체 지점 재고 조회 (본사)
    }

    /**
     * 지점 재고 업데이트 (발주 승인 시 실행)
     */
    @Transactional
    public void updateBranchInventory(StockOrder stockOrder) {
        // 발주 정보에서 지점 및 재료 가져오기
        Branch branch = stockOrder.getBranch();
        Ingredient ingredient = stockOrder.getIngredient();
        int quantity = stockOrder.getQuantity();

        // 기존 재고 확인
        var existingInventory = branchInventoryRepo.findByBranchAndIngredient(branch, ingredient);

        if (existingInventory.isPresent()) {
            // 기존 재고가 있으면 수량 업데이트
            BranchInventory inventory = existingInventory.get();
            inventory.updateQuantity(inventory.getQuantity() + quantity);
            branchInventoryRepo.save(inventory);
        } else {
            // 기존 재고가 없으면 새로운 재고 추가
            BranchInventory newInventory = BranchInventory.builder()
                    .branch(branch)
                    .ingredient(ingredient)
                    .quantity(quantity)
                    .build();
            branchInventoryRepo.save(newInventory);
        }
    }

    /**
     * 주어진 지점과 재료 목록을 사용하여 지점 재고를 초기화합니다.
     *
     * @param branch 초기화할 지점
     * @param ingredients 초기화할 재료 목록
     */
    @Transactional
    public void initializeBranchInventories(Branch branch, List<Ingredient> ingredients) {
        List<BranchInventory> branchInventories = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            BranchInventory branchInventory = BranchInventory.builder()
                    .branch(branch)
                    .ingredient(ingredient)
                    .quantity(0)
                    .build();
            branchInventories.add(branchInventory);
        }
        branchInventoryRepo.saveAll(branchInventories);
    }
}
