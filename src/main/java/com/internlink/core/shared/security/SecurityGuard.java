package com.internlink.core.shared.security;

import com.internlink.core.shared.enums.UserRole;
import com.internlink.core.shared.exception.ForbiddenException;
import com.internlink.core.infrastructure.security.CustomUserDetail;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * SecurityGuard — kiểm tra phân quyền theo từng thực thể hồ sơ (Resource-level Authorization).
 *
 * <p>Dùng để chống lỗ hổng IDOR (Insecure Direct Object Reference):
 * người dùng chỉ được thao tác trên dữ liệu thuộc quyền của họ,
 * không phụ thuộc vào việc họ biết UUID của thực thể hay không.</p>
 *
 * <p>Cách dùng trong Service:</p>
 * <pre>{@code
 *   securityGuard.requireSelf(currentUserId, targetOwnerUserId, "Offer");
 * }</pre>
 *
 * <p>L4: không có helper "chính chủ hoặc admin" chung — FACULTY_ADMIN chỉ quản lý khoa của mình,
 * nên quyền admin phải kiểm tra theo phạm vi khoa ở từng service, không coi là admin toàn cục.</p>
 */
@Component
public class SecurityGuard {

    /**
     * Lấy thông tin người dùng đang đăng nhập từ Spring Security Context.
     *
     * @return CustomUserDetail của người dùng hiện tại
     * @throws ForbiddenException nếu chưa đăng nhập hoặc token không hợp lệ
     */
    public CustomUserDetail currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetail)) {
            throw new ForbiddenException("Phiên đăng nhập không hợp lệ hoặc đã hết hạn");
        }
        return (CustomUserDetail) authentication.getPrincipal();
    }

    /**
     * Yêu cầu người dùng hiện tại phải là chính chủ của thực thể (chống IDOR thuần túy).
     *
     * @param currentUserId  ID người đang thao tác (lấy từ token JWT)
     * @param ownerUserId    ID chủ sở hữu thực thể cần kiểm tra
     * @param resourceName   Tên thực thể để đưa vào thông báo lỗi
     * @throws ForbiddenException nếu không phải chính chủ
     */
    public void requireSelf(UUID currentUserId, UUID ownerUserId, String resourceName) {
        if (!currentUserId.equals(ownerUserId)) {
            throw new ForbiddenException(
                "Bạn không có quyền thao tác trên " + resourceName + " này"
            );
        }
    }

    /**
     * Yêu cầu người dùng hiện tại có vai trò trong danh sách cho phép.
     *
     * @param allowedRoles danh sách vai trò được phép
     * @throws ForbiddenException nếu không có vai trò phù hợp
     */
    public void requireRole(UserRole... allowedRoles) {
        CustomUserDetail user = currentUser();
        for (UserRole role : allowedRoles) {
            if (user.getRole() == role) return;
        }
        throw new ForbiddenException("Bạn không có quyền thực hiện thao tác này");
    }
}
