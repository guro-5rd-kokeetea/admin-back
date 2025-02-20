package guro.spring.admin.dto.resp;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;

@Builder
public record OrderResponse(
    List<Orders> orders,
    @JsonProperty("total_page")
    int totalPage
) {
    @Builder
    public static record Orders(
        long id,
        LocalDateTime date,
        int price,
        String branchName
    ) {
    }
}
