package in.ashokit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class InventoryResponse {
    private String skuCode ;
    private Boolean isInStock ;
    private Integer quantity;
}
