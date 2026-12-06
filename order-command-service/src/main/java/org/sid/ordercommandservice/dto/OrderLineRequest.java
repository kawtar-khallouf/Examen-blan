package org.sid.ordercommandservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrderLineRequest(
    @NotBlank String productId,
    @Min(1) int quantite,
    @NotNull @DecimalMin("0.0") BigDecimal prixUnitaire,
    @NotNull @DecimalMin("0.0") BigDecimal remise
) {}