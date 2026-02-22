package auca.ac.rw.restfullApiAssignment.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductPatchDTO {

    private String name;

    private String description;

    @Positive(message = "Price must be greater than zero")
    private Double price;

    private Long categoryId;

    @Min(value = 0, message = "Stock quantity cannot be less than zero")
    private Integer stockQuantity;

    private String brand;
}
