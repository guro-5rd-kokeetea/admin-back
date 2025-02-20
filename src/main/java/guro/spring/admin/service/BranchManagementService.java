package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.req.BranchRegisterReq;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Ingredient;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class BranchManagementService {
    private final BranchService branchService;
    private final BranchInventoryService biService;
    private final IngredientService ingredientService;

    /**
     * 새로운 지점을 등록합니다.
     *
     * @param req 지점 등록 요청 객체
     */
    @Transactional
    public void newBranch(BranchRegisterReq req) {
        Branch branch = branchService.registerBranch(req);
        List<Ingredient> ingredients = ingredientService.findAllIngredients();
        biService.initializeBranchInventories(branch, ingredients);
    }
}
