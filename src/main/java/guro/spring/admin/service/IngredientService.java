package guro.spring.admin.service;

import guro.spring.admin.entity.Ingredient;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.IngredientRepo;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IngredientService {
    private final IngredientRepo ingredientRepo;

    /**
     * 재료 ID로 재료를 찾거나 예외를 발생시킵니다.
     * @param id 재료 ID
     * @return Ingredient 재료
     * @throws CustomException 재료를 찾을 수 없을 때 발생하는 예외
     */
    public Ingredient findIngredientIdOrException(Long id) {
        return ingredientRepo.findById(id)
                .orElseThrow(() -> new CustomException(ErrorEnum.INGREDIENT_NOT_FOUND));
    }

    public List<Ingredient> findAllIngredients() {
        return ingredientRepo.findAll();
    }
}
