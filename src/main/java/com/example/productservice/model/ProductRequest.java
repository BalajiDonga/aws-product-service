package com.example.productservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(name = "ProductRequest", description = "Payload used when creating new products")
public class ProductRequest {

    @NotBlank
    @Schema(description = "Display name of the product", example = "Noise Cancelling Headphones")
    private String name;

    @NotBlank
    @Schema(description = "Product category", example = "electronics")
    private String category;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Schema(description = "Price in USD", example = "199.99")
    private BigDecimal price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
