package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import guro.spring.admin.dto.resp.ProductDetailsResponse;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductUnavailable;
import guro.spring.admin.exception.CustomException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductBranchService {
    private final BranchService branchService;
    private final ProductService productService;
    private final ProductUnavailableService puService;

    /**
     * 특정 지점에 대한 모든 제품의 세부 정보를 검색하고, 해당 제품의 가용 상태를 포함합니다.
     *
     * @param branchId 제품 세부 정보를 검색할 지점의 ID
     * @return 제품 세부 정보와 가용 상태를 포함하는 {@link ProductDetailsResponse} 목록
     * @throws CustomException 주어진 ID의 지점을 찾을 수 없는 경우
     */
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

    /**
     * 특정 지점에서 제품의 가용성을 업데이트합니다.
     * 제품이 현재 지점에서 사용 불가능으로 표시된 경우, 사용 가능으로 표시됩니다.
     * 제품이 현재 사용 가능한 경우, 사용 불가능으로 표시됩니다.
     *
     * @param branchId  가용성을 업데이트할 지점의 ID
     * @param productId 가용성을 업데이트할 제품의 ID
     * @throws CustomException 주어진 ID의 지점이나 제품을 찾을 수 없는 경우
     */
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
