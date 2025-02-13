package guro.spring.admin.entity;

import lombok.*;

import jakarta.persistence.*;
import java.time.LocalDate;

import guro.spring.admin.enums.StockOrderStatus;

@Entity
@Getter
@NoArgsConstructor
public class StockOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockOrderStatus stockOrderStatus;

    @Column(nullable = false)
    private int payment;

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = true)
    private LocalDate modifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Ingredient ingredient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Branch branch;

    // 생성자
    @Builder
    public StockOrder(int quantity, int payment, LocalDate createdAt, Ingredient ingredient, Branch branch) {
        this.quantity = quantity;
        this.stockOrderStatus = StockOrderStatus.대기;
        this.payment = payment;
        this.createdAt = createdAt;
        this.ingredient = ingredient;
        this.branch = branch;
    }

    // 발주 상태 변경 및 수정일자 저장 메소드
    public void updateStatus(StockOrderStatus newStatus) {
        this.stockOrderStatus = newStatus;
        this.modifiedAt = LocalDate.now();
    }
}
