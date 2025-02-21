package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import guro.spring.admin.service.ProductBranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
@PreAuthorize("isAuthenticated()")
public class ProductController {
    private final ProductBranchService pbService;
    
    /**
     * 특정 지점의 제품 세부 정보를 검색합니다.
     *
     * @param branchId 제품 세부 정보를 검색할 지점의 ID
     * @return 지정된 지점의 제품 세부 정보를 포함하는 ResponseEntity
     */
    @GetMapping
    public ResponseEntity<?> getProductDetails(@RequestParam("branchId") long branchId) {
        return ResponseEntity.ok(pbService.getProductDetailsByBranch(branchId));
    }

    /**
     * 특정 제품의 가용성을 토글합니다.
     *
     * @param productId 가용성을 토글할 제품의 ID
     * @param branchId 제품이 속한 지점의 ID
     * @return 가용성 토글 작업의 결과를 포함하는 ResponseEntity
     */
    @PostMapping("/{productId}/unavailable-toggle")
    public ResponseEntity<?> toggleProductAvailability(@PathVariable("productId") long productId, @RequestParam("branchId") long branchId) {
        pbService.updateProductAvailability(branchId, productId);
        return ResponseEntity.ok().build();
    }
}
