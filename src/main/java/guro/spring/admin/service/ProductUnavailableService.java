package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductUnavailable;
import guro.spring.admin.repository.ProductUnavailableRepo;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductUnavailableService {
    private final ProductUnavailableRepo productUnavailableRepo;

    public List<ProductUnavailable> getUnavailableProductsByBranch(Branch branch) {
        return productUnavailableRepo.findAllByBranch(branch);
    }   

    @Transactional
    public void markProductUnavailable(Branch branch, Product product) {
        ProductUnavailable productUnavailable = ProductUnavailable.builder()
            .product(product)
            .branch(branch)
            .build();
        productUnavailableRepo.save(productUnavailable);
    }
    
    public ProductUnavailable checkProductAvailabilityInBranch(Product product, Branch branch) {
        return productUnavailableRepo.findByProductAndBranch(product, branch).orElse(null);
    }

    @Transactional
    public void removeProductUnavailable(ProductUnavailable productUnavailable) {
        productUnavailableRepo.delete(productUnavailable);
    }
}
