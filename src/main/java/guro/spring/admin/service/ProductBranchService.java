package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.resp.ProductDetailsResponse;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductUnavailable;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductBranchService {
    private final BranchService branchService;
    private final ProductService productService;
    private final ProductUnavailableService puService;

    public List<ProductDetailsResponse> getProductDetailsByBranch(long branchId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        List<Product> products = productService.fetchAllProducts();
        List<ProductUnavailable> unavailableProducts = puService.getUnavailableProductsByBranch(branch);

        return products.stream()
                .map(product -> {
                    boolean isUnavailable = unavailableProducts.stream()
                            .anyMatch(unavailableProduct -> unavailableProduct.getProduct().equals(product));
                    return ProductDetailsResponse.builder()
                            .productId(product.getId())
                            .productName(product.getName())
                            .imageUrl(product.getImage())
                            .unavailable(isUnavailable)
                            .build();
                }).toList();
    }

    @Transactional
    public void updateProductAvailability(long branchId, long productId) {
        Branch branch = branchService.findBranchIdOrException(branchId);
        Product product = productService.getProductById(productId);
        ProductUnavailable isUnavailable = puService.checkProductAvailabilityInBranch(product, branch);
        if (isUnavailable != null) {
            puService.removeProductUnavailable(isUnavailable);
        } else {
            puService.markProductUnavailable(branch, product);
        }
    }
}
