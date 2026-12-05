package com.internlink.core.presentation.placement.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** SV chỉnh nội dung thỏa thuận 3 bên khi còn nháp hoặc được Khoa yêu cầu sửa. */
public record AgreementUpdateRequest(
    @NotNull(message = "Số tín chỉ thực tập không được để trống")
    @Min(value = 1, message = "Số tín chỉ tối thiểu là 1")
    Integer targetCredits,
    @NotBlank(message = "Mục tiêu học tập không được để trống")
    @Size(max = 5000, message = "Mục tiêu học tập tối đa 5000 ký tự")
    String learningObjectives) {}
