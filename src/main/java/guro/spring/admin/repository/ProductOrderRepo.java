package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Long> {
    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate = :date AND p.branch = :branch")
    public Long getSalesFromDate(@Param("date") LocalDate date, @Param("branch") Branch branch);
}
