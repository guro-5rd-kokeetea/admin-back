package guro.spring.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Product;
import guro.spring.admin.entity.ProductUnavailable;

public interface ProductUnavailableRepo extends JpaRepository<ProductUnavailable, Long> {
    List<ProductUnavailable> findAllByBranch(Branch branch);
    Optional<ProductUnavailable> findByProductAndBranch(Product product, Branch branch);
}
