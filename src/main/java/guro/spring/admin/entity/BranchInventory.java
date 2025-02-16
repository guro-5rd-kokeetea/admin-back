package guro.spring.admin.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
public class BranchInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Ingredient ingredient;

    //재고 판매 불가 옵션
    @Column(nullable = false)
    private boolean unavailable;

    // 생성자
    @Builder
    public BranchInventory(Branch branch, Ingredient ingredient, int quantity) {
        this.branch = branch;
        this.ingredient = ingredient;
        this.quantity = quantity;
        this.unavailable = false;
    }

    // 재고 수량 업데이트
    public void updateQuantity(int newQuantity) {
        this.quantity = newQuantity;
    }
}

