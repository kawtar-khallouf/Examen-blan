package org.sid.inventorycommandservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.sid.inventorycommandservice.enums.ProductState;

public record CreateProductRequest(
        @NotBlank String nom,
        @NotBlank String categoryId,
        @NotNull @DecimalMin("0.0") BigDecimal prix,
        @Min(0) int quantiteStock,
        @NotNull ProductState etat
) {
}