package org.sid.inventorycommandservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        @NotBlank String nom,
        String description
) {
}