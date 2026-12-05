package com.internlink.core.application.system.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.internlink.core.application.system.impl.NotificationServiceImpl;
import com.internlink.core.domain.auth.User;
import com.internlink.core.domain.system.Notification;
import com.internlink.core.infrastructure.persistence.jpa.JpaNotificationRepository;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.shared.enums.UserRole;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

class NotificationContentTest {

    private final JpaNotificationRepository repository = mock(JpaNotificationRepository.class);
    private final JpaUserRepository users = mock(JpaUserRepository.class);
    private final NotificationServiceImpl service =
        new NotificationServiceImpl(repository, users, mock(EmailOutboxService.class));

    private User activeStudent() {
        User user = User.builder().role(UserRole.STUDENT).isActive(true).build();
        user.setId(UUID.randomUUID());
        when(users.findById(user.getId())).thenReturn(Optional.of(user));
        when(repository.saveAndFlush(any())).thenAnswer(call -> {
            Notification n = call.getArgument(0);
            n.setId(UUID.randomUUID());
            return n;
        });
        return user;
    }

    @Test
    void longTitleIsTruncatedInsteadOfBreakingTheCallerTransaction() {
        User student = activeStudent();
        String longJobTitle = "Thực tập sinh ".repeat(40); // ~560 ký tự

        assertThatCode(() -> service.sendNotification(student.getId(), "INTERVIEW_RESULT",
                "Kết quả phỏng vấn: " + longJobTitle, "Nội dung", "/student/applications"))
            .doesNotThrowAnyException();

        verify(repository).saveAndFlush(argThat(n ->
            n.getTitle().codePointCount(0, n.getTitle().length()) == NotificationContent.MAX_TITLE
                && n.getTitle().endsWith("…")
                && n.getTitle().startsWith("Kết quả phỏng vấn: ")));
    }

    @Test
    void missingRecipientIsSkippedWithoutThrowing() {
        UUID ghost = UUID.randomUUID();
        when(users.findById(ghost)).thenReturn(Optional.empty());

        assertThatCode(() -> service.sendNotification(ghost, "OFFER_RESPONSE", "Tiêu đề", "Nội dung", null))
            .doesNotThrowAnyException();
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void blankTitleAndNullMessageGetSafeDefaults() {
        User student = activeStudent();

        service.sendNotification(student.getId(), "SYSTEM_UPDATE", "   ", null, null);

        verify(repository).saveAndFlush(argThat(n ->
            "Thông báo".equals(n.getTitle()) && "".equals(n.getMessage())));
    }

    @Test
    void malformedTypeIsNormalized() {
        assertThat(NotificationContent.normalizeType("offer-expired")).isEqualTo("OFFER_EXPIRED");
        assertThat(NotificationContent.normalizeType(null)).isEqualTo("GENERAL");
        assertThat(NotificationContent.normalizeType("---")).isEqualTo("GENERAL");
        assertThat(NotificationContent.normalizeType("A".repeat(80))).hasSize(NotificationContent.MAX_TYPE);
    }

    @Test
    void truncationCountsRealCharactersAndKeepsShortTextUntouched() {
        assertThat(NotificationContent.truncate("Ngắn gọn", 255)).isEqualTo("Ngắn gọn");
        String emojis = "😀".repeat(300); // mỗi emoji = 2 đơn vị UTF-16
        String cut = NotificationContent.truncate(emojis, 255);
        assertThat(cut.codePointCount(0, cut.length())).isEqualTo(255);
        assertThat(cut).endsWith("😀…");
    }
}
