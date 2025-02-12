package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.ProductUnavailable;

public interface ProductUnavailableRepo extends JpaRepository<ProductUnavailable, Long> {
    
}
