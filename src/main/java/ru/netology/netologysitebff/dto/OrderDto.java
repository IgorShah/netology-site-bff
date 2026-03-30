package ru.netology.netologysitebff.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private Long userId;
    private BigDecimal totalAmount;
    private String currency;
    private List<OrderItemDto> items = List.of();

    public void setItems(List<OrderItemDto> items) {
        this.items = items == null ? List.of() : List.copyOf(items);
    }
}
