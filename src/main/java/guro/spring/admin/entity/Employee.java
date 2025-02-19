package guro.spring.admin.entity;

import java.util.ArrayList;
import java.util.List;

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

    @Column(nullable = false)
    private String cardUuid; // 카드 UUID

    @OneToMany(mappedBy = "employee", cascade = CascadeType.REMOVE)
    private List<Attendance> attendances = new ArrayList<>(); // 출퇴근 기록

    // 직원 정보(이름, 연락처, 직책, 카드 UUID) 수정 메소드
    public void updateName(String newName) {
        this.name = newName;
    }

    public void updatePhone(String newPhone) {
        this.phone = newPhone;
    }

    public void updatePosition(Position newPosition) {
        this.position = newPosition;
    }

    public void updateCardUuid(String newCardUuid) {
        this.cardUuid = newCardUuid;
    }

    // 급여 업데이트
    public void updateSalary(int newSalary) {
        this.salary = newSalary;
    }

    // 생성자 메소드
    @Builder
    public Employee(String name, String phone, Branch branch, Position position, String cardUuid) {
        this.name = name;
        this.phone = phone;
        this.position = position;
        this.salary = position.getSalary(); // 직급의 기본 급여로 초기화
        this.branch = branch;
        this.cardUuid = cardUuid;
    }
}
