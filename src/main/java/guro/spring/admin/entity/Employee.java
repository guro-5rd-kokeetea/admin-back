package guro.spring.admin.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //long -> Long로 변경

    @Column(nullable = false)
    private String name; // 직원 이름

    @Column(nullable = false)
    private String phone; // 전화번호

    @Column(nullable = false)
    private int salary; // 이번달 급여

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Branch branch; // 속한 지점

    //position 외래키 참조(n:1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Position position; // 직급
}
