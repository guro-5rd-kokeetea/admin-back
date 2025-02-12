package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.StockOrder;

public interface StockOrderRepo extends JpaRepository<StockOrder, Long> {
    
}
