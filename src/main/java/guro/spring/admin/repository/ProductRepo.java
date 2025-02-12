package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Product;

public interface ProductRepo extends JpaRepository<Product, Long> {
    
}
