package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.ProductOrderDetailOption;

public interface ProductOrderDetailOptionRepo extends JpaRepository<ProductOrderDetailOption, Long> {
    
}
