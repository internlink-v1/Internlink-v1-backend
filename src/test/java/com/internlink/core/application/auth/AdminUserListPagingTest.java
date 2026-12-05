package com.internlink.core.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.internlink.core.domain.auth.User;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;
import com.internlink.core.shared.enums.UserRole;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/** L6: danh sách người dùng của admin được phân trang và lọc ở DB. */
class AdminUserListPagingTest {
    private final JpaUserRepository users = mock(JpaUserRepository.class);
    private final AdminUserManagementService service =
            new AdminUserManagementService(users, null, null, null, null, null);

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Collection<UserRole>> rolesCaptor() {
        return ArgumentCaptor.forClass(Collection.class);
    }

    @Test
    void passesRoleSearchAndClampedPageToRepository() {
        User user = User.builder().email("a@ctu.edu.vn").fullName("A").role(UserRole.STUDENT).isActive(true).build();
        user.setId(UUID.randomUUID());
        when(users.searchForAdmin(any(), anyString(), any()))
                .thenReturn(new PageImpl<>(List.of(user), org.springframework.data.domain.PageRequest.of(0, 1), 31));

        var page = service.list(-3, 500, "  Nguyễn ", UserRole.STUDENT);

        var roles = rolesCaptor();
        var pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(users).searchForAdmin(roles.capture(), eq("%nguyễn%"), pageable.capture());
        assertThat(roles.getValue()).containsExactly(UserRole.STUDENT);
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(AdminUserManagementService.MAX_PAGE_SIZE);
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(31);
    }

    @Test
    void noRoleFilterMeansAllRoles() {
        when(users.searchForAdmin(any(), anyString(), any())).thenReturn(Page.empty());

        service.list(0, 10, null, null);

        var roles = rolesCaptor();
        verify(users).searchForAdmin(roles.capture(), eq("%%"), any());
        assertThat(roles.getValue()).containsExactlyInAnyOrderElementsOf(EnumSet.allOf(UserRole.class));
    }

    @Test
    void likeWildcardsTypedByUserAreEscaped() {
        assertThat(AdminUserManagementService.likePattern("50%_a!")).isEqualTo("%50!%!_a!!%");
    }
}
