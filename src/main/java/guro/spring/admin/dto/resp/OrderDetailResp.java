package guro.spring.admin.dto.resp;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;

@Builder
public record OrderDetailResp(
    long id, // 주문 ID
    LocalDateTime date, // 주문 일시
    int billedAmount, // 청구 금액
    List<ProductDTO> products // 주문 제품 목록
) {
    @Builder
    public static record ProductDTO(
        String name, // 제품 이름
        int price, // 제품 가격
        int quantity, // 제품 수량
        List<OptionDTO> options // 제품 옵션 목록
    ) {}

    @Builder
    public static record OptionDTO(
        String name, // 옵션 이름
        int price // 옵션 가격
    ) {}
}
