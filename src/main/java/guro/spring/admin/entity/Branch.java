package guro.spring.admin.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import guro.spring.admin.enums.Authority;
import guro.spring.admin.enums.BranchStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor
public class Branch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 지점 ID

    @Column(nullable = false, unique = true)
    private String email; // 이메일

    @Column(nullable = false)
    private String password; // 비밀번호

    @Column(nullable = false)
    private String name; // 지점 이름

    @Column(nullable = false)
    private String address; // 주소

    @Column(nullable = false)
    private String phone; //전화번호

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Authority authority; // 권한 : USER, ADMIN

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BranchStatus status; // 지점 상태

    @Column(nullable = false)
    private String devicePw; // 기기 비밀번호 (초기값: 1234)

    @OneToMany(mappedBy = "branch", fetch = FetchType.LAZY)
    private List<ProductOrder> productOrders = new ArrayList<>(); // 주문

    // 생성자
    @Builder
    public Branch(String email, String password, String name, String address, String phone, BranchStatus status) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.authority = Authority.USER;
        this.status = status;
        this.devicePw = "1234";
    }

    public void updateName(String name) {
        this.name = name;
    }

    public void updatePhone(String phone) {
        this.phone = phone;
    }

    public void updateStatus(BranchStatus status) {
        this.status = status;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(() -> this.authority.name());
        return authorities;
    }
}
