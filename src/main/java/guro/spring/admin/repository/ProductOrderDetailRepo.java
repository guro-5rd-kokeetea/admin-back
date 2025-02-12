package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.ProductOrderDetail;

public interface ProductOrderDetailRepo extends JpaRepository<ProductOrderDetail, Long> {
    
}
