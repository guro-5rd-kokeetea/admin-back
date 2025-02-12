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
}
