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

    @Transactional
    public void newBranch(BranchRegisterReq req) {
        Branch branch = branchService.registerBranch(req);
        List<Ingredient> ingredients = ingredientService.findAllIngredients();
        biService.initializeBranchInventories(branch, ingredients);
    }
}
