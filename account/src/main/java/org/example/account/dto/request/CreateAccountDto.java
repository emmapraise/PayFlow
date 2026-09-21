package org.example.account.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record CreateAccountDto(
        @NotBlank
        @JsonProperty("user_id")
        String userId,

        @NotBlank
        @JsonProperty("owner_type")
        String ownerType
) {
}
