package guro.spring.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import guro.spring.admin.entity.Product;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.ProductRepo;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepo productRepo;

    public List<Product> fetchAllProducts() {
        return productRepo.findAll();
    }

    public Product getProductById(long productId) {
        return productRepo.findById(productId).orElseThrow(() -> new CustomException(ErrorEnum.PRODUCT_NOT_FOUND));
    }
}
