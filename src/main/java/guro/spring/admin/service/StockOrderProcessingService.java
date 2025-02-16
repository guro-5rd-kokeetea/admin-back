package guro.spring.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.req.StockOrderReq;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Ingredient;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockOrderProcessingService {
    private final BranchService branchService;
    private final IngredientService ingredientService;
    private final StockOrderService stockOrderService;

    /**
     * 42번
     * 특정 지점에서 발주 요청 (지점만 가능)
     * 
     * @param branchId     발주 요청을 하는 지점의 ID
     * @param ingredientId 발주할 재료의 ID
     * @param quantity     발주 수량
     * @throws CustomException 지점 ID 또는 재료 ID가 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND
     *                         또는 ErrorEnum.INGREDIENT_NOT_FOUND와 함께 발생
     */
    @Transactional
    public void requestStockOrder(long branchId, StockOrderReq req) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        Ingredient ingredient = ingredientService.findIngredientIdOrException(req.ingredientId());
        stockOrderService.requestStockOrder(branch, ingredient, req.quantity());
    }
}
