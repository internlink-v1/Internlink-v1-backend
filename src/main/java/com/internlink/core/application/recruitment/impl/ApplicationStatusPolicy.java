package com.internlink.core.application.recruitment.impl;

import com.internlink.core.shared.enums.ApplicationStatus;
import com.internlink.core.shared.enums.InterviewRoundResult;
import com.internlink.core.shared.exception.BadRequestException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Một nguồn luật duy nhất cho trạng thái hồ sơ ứng tuyển phía công ty.
 * <pre>
 * SUBMITTED    → REVIEWING | INTERVIEWING | REJECTED
 * REVIEWING    → INTERVIEWING | REJECTED
 * INTERVIEWING → INTERVIEWING (thêm vòng) | REJECTED
 * OFFERED / REJECTED / WITHDRAWN: do luồng offer hoặc SV quyết định, công ty không đổi tay.
 * </pre>
 * Vào INTERVIEWING chỉ bằng cách lên lịch phỏng vấn (phải có vòng), không đổi trạng thái tay.
 */
final class ApplicationStatusPolicy {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        TRANSITIONS.put(ApplicationStatus.SUBMITTED, EnumSet.of(
            ApplicationStatus.REVIEWING, ApplicationStatus.INTERVIEWING, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.REVIEWING, EnumSet.of(
            ApplicationStatus.INTERVIEWING, ApplicationStatus.REJECTED));
        TRANSITIONS.put(ApplicationStatus.INTERVIEWING, EnumSet.of(
            ApplicationStatus.INTERVIEWING, ApplicationStatus.REJECTED));
    }

    private ApplicationStatusPolicy() {
    }

    static boolean canTransition(ApplicationStatus current, ApplicationStatus next) {
        return TRANSITIONS.getOrDefault(current, Set.of()).contains(next);
    }

    /** Đổi trạng thái tay (kéo thẻ / bấm nút) — không được dùng để vào INTERVIEWING. */
    static void requireManualTransition(ApplicationStatus current, ApplicationStatus next) {
        if (next == ApplicationStatus.INTERVIEWING) {
            throw new BadRequestException("Hãy lên lịch phỏng vấn để chuyển hồ sơ sang INTERVIEWING");
        }
        requireTransition(current, next);
    }

    static void requireCanScheduleInterview(ApplicationStatus current) {
        if (!canTransition(current, ApplicationStatus.INTERVIEWING)) {
            throw new BadRequestException("Không thể lên lịch phỏng vấn cho hồ sơ ở trạng thái " + current);
        }
    }

    /** Vòng chưa có kết quả (nếu có): lên lịch lúc này nghĩa là dời lịch vòng đó, không mở vòng mới. */
    static Map<String, Object> pendingRound(List<Map<String, Object>> rounds) {
        return rounds.stream().filter(ApplicationStatusPolicy::isPending).findFirst().orElse(null);
    }

    static void requireCanRecordResult(ApplicationStatus current, Map<String, Object> round) {
        if (current != ApplicationStatus.INTERVIEWING) {
            throw new BadRequestException("Chỉ ghi kết quả phỏng vấn khi hồ sơ đang ở trạng thái INTERVIEWING (hiện tại: " + current + ")");
        }
        if (!isPending(round)) {
            throw new BadRequestException("Vòng phỏng vấn này đã có kết quả");
        }
    }

    /** Số vòng do máy chủ cấp: lớn nhất hiện có + 1, không nhận từ client để tránh trùng. */
    static int nextRoundNumber(List<Map<String, Object>> rounds) {
        return rounds.stream()
            .map(r -> r.get("roundNumber"))
            .filter(v -> v != null)
            .mapToInt(v -> Integer.parseInt(v.toString()))
            .max().orElse(0) + 1;
    }

    private static void requireTransition(ApplicationStatus current, ApplicationStatus next) {
        if (!canTransition(current, next)) {
            throw new BadRequestException("Chuyển trạng thái hồ sơ không hợp lệ: " + current + " -> " + next);
        }
    }

    private static boolean isPending(Map<String, Object> round) {
        Object result = round.get("result");
        return result == null || InterviewRoundResult.PENDING.name().equals(result.toString());
    }
}
