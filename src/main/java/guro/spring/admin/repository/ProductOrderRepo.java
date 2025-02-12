package guro.spring.admin.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Long> {
    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate = :date AND p.branch = :branch")
    public long getBranchSalesFromDate(@Param("date") LocalDate date, @Param("branch") Branch branch);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate = :date")
    public long getSalesFromDate(@Param("date") LocalDate date);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.branch = :branch AND p.orderDate BETWEEN :startDate AND :endDate")
    public long getBranchSalesBetweenDates(@Param("branch") Branch branch, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.billedAmount) FROM ProductOrder p WHERE p.orderDate BETWEEN :startDate AND :endDate")
    public long getSalesBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    public List<ProductOrder> findByBranch(Branch branch, Pageable pageable);
}
