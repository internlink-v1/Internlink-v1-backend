package com.internlink.core.presentation.placement.dto.request;

import com.internlink.core.shared.enums.AgreementStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Khoa rà soát thỏa thuận 3 bên: yêu cầu chỉnh sửa hoặc hủy, luôn kèm lý do. */
public record AgreementReviewRequest(
    @NotNull(message = "Kết quả rà soát không được để trống")
    AgreementStatus status,
    @NotBlank(message = "Cần nêu lý do yêu cầu chỉnh sửa hoặc hủy thỏa thuận")
    @Size(max = 1000, message = "Lý do tối đa 1000 ký tự")
    String reason) {}
