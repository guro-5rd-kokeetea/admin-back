package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Long> {
    
}
