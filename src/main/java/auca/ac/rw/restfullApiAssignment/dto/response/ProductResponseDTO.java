package auca.ac.rw.restfullApiAssignment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String sku;
    private Double price;
    private Long categoryId;
    private String categoryName;
    private int stockQuantity;
    private String brand;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
