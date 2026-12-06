package org.sid.ordercommandservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateOrderRequest(
    @NotBlank String customerId,
    String dateLivraison,
    @NotBlank String adresseLivraison,
    @NotEmpty List<@Valid OrderLineRequest> lignes
) {}