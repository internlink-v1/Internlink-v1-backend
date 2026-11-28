package com.internlink.core.presentation.placement.dto.request;

import com.internlink.core.domain.placement.SealedEnvelopeStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SealedEnvelopeRequest(
    @NotNull SealedEnvelopeStatus status,
    @Size(max = 2000) String note
) {}
