package guro.spring.admin.controller;

import org.springframework.http.ResponseEntity;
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
public class ProductController {
    private final ProductBranchService pbService;
    
    @GetMapping
    public ResponseEntity<?> working(@RequestParam("branchId") long branchId) {
        return ResponseEntity.ok(pbService.getProductDetailsByBranch(branchId));
    }

    @PostMapping("/{productId}/unavailable-toggle")
    public ResponseEntity<?> toggleProductAvailability(@PathVariable("productId") long productId, @RequestParam("branchId") long branchId) {
        pbService.updateProductAvailability(branchId, productId);
        return ResponseEntity.ok().build();
    }
}
