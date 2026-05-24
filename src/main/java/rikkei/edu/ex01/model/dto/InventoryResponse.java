package rikkei.edu.ex01.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryResponse {

    private Integer totalQuantity;

    private Double totalValue;
}