package com.internlink.core.application.evaluation.impl;

import com.internlink.core.application.organization.TermDepartmentScope;
import com.internlink.core.application.evaluation.FinalResultService;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.evaluation.FinalResult;
import com.internlink.core.domain.organization.InternshipTerm;
import com.internlink.core.domain.placement.InternshipPlacement;
import com.internlink.core.infrastructure.persistence.jpa.JpaFinalResultRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaInternshipTermRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.presentation.evaluation.dto.request.BatchPublishResultRequest;
import com.internlink.core.presentation.evaluation.dto.response.BatchPublishResultResponse;
import com.internlink.core.shared.exception.BadRequestException;
import com.internlink.core.shared.exception.ForbiddenException;
import com.internlink.core.shared.exception.ResourceNotFoundException;
import com.internlink.core.shared.security.ResourceAuthorization;
import com.internlink.core.shared.security.TermGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class FinalResultBatchPublisher {

    private final JpaInternshipTermRepository termRepository;
    private final JpaUserRepository userRepository;
    private final JpaFinalResultRepository finalResultRepository;
    private final TermDepartmentScope termScope;

    public BatchPublishResultResponse publishBatchResults(
        UUID termId,
        BatchPublishResultRequest request,
        UUID facultyAdminId,
        FinalResultService finalResultService
    ) {
        InternshipTerm term = termRepository.findById(termId)
            .orElseThrow(() -> new ResourceNotFoundException("InternshipTerm", "id", termId));
        TermGuard.requireNotClosed(term);

        User admin = userRepository.findById(facultyAdminId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", facultyAdminId));

        // GVHD công bố cho SV mình hướng dẫn; Quản lý Khoa công bố cho SV thuộc khoa.
        List<InternshipPlacement> targetPlacements = termScope.gradablePlacements(termId, admin);
        if (request != null && request.getPlacementIds() != null && !request.getPlacementIds().isEmpty()) {
            Set<UUID> targetIds = new HashSet<>(request.getPlacementIds());
            targetPlacements = targetPlacements.stream().filter(p -> targetIds.contains(p.getId())).toList();
        }

        int publishedCount = 0;
        int skippedCount = 0;
        List<String> messages = new ArrayList<>();

        for (InternshipPlacement p : targetPlacements) {
            FinalResult fr = finalResultRepository.findByPlacementId(p.getId()).orElse(null);
            if (fr == null) {
                try {
                    finalResultService.quickFinalizePlacement(p.getId(), facultyAdminId);
                    fr = finalResultRepository.findByPlacementId(p.getId()).orElse(null);
                } catch (BadRequestException | ForbiddenException | ResourceNotFoundException ex) {
                    skippedCount++;
                    messages.add("SV " + p.getStudent().getFullName() + ": Chưa đủ điều kiện (" + ex.getMessage() + ")");
                    continue;
                } catch (RuntimeException ex) {
                    // L11: lỗi hệ thống không phải lý do nghiệp vụ → log đủ stack, không lộ chi tiết kỹ thuật.
                    log.error("Lỗi khi tổng hợp kết quả placement {}", p.getId(), ex);
                    skippedCount++;
                    messages.add("SV " + p.getStudent().getFullName() + ": Lỗi hệ thống khi tổng hợp kết quả");
                    continue;
                }
            }

            if (fr == null || fr.getPublishedAt() != null) {
                skippedCount++;
                continue;
            }
            // Đi qua đúng đường công bố từng SV: kiểm điều kiện, chuyển trạng thái placement hợp lệ,
            // ghi audit và báo cho SV. Gọi trực tiếp (không qua proxy) nên lỗi của một SV không hủy cả lô.
            try {
                finalResultService.publishFinalResult(p.getId(), admin.getId());
                publishedCount++;
            } catch (BadRequestException | ForbiddenException ex) {
                skippedCount++;
                messages.add("SV " + p.getStudent().getFullName() + ": Không công bố được (" + ex.getMessage() + ")");
            }
        }

        return BatchPublishResultResponse.builder()
            .publishedCount(publishedCount)
            .skippedCount(skippedCount)
            .messages(messages)
            .build();
    }
}
