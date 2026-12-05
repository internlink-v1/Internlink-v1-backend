package com.internlink.core.application.recruitment.impl;

import com.internlink.core.application.system.NotificationService;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.recruitment.JobApplication;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.shared.enums.UserRole;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Gửi thông báo về offer cho phía công ty. Gửi cho mọi đại diện (COMPANY_REP) của công ty,
 * không chỉ người tạo tin; nếu công ty chưa có đại diện thì gửi cho người tạo tin.
 */
class OfferNotifier {

    private final NotificationService notificationService;
    private final JpaUserRepository userRepository;

    OfferNotifier(NotificationService notificationService, JpaUserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    void notifyCompany(JobApplication application, String type, String title, String message, String link) {
        for (UUID recipient : companyRecipients(application)) {
            notificationService.sendNotification(recipient, type, title, message, link);
        }
    }

    void notifyStudent(JobApplication application, String type, String title, String message, String link) {
        notificationService.sendNotification(application.getStudent().getId(), type, title, message, link);
    }

    private Set<UUID> companyRecipients(JobApplication application) {
        Set<UUID> ids = new LinkedHashSet<>();
        var company = application.getJob().getCompany();
        if (company != null && company.getId() != null) {
            userRepository.findByCompanyIdAndRole(company.getId(), UserRole.COMPANY_REP).stream()
                .filter(u -> !Boolean.FALSE.equals(u.getIsActive()))
                .map(User::getId)
                .forEach(ids::add);
        }
        User creator = application.getJob().getCreatedBy();
        if (ids.isEmpty() && creator != null) {
            ids.add(creator.getId());
        }
        return ids;
    }
}
