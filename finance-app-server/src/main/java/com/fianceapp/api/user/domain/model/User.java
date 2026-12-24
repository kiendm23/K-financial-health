package com.fianceapp.api.user.domain.model;

import java.time.LocalDateTime;

public record User(Long id, String email, String phoneNumber, String passwordHash, String fullName,
                      Role role, boolean active, String avatarUrl,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static User register(String email, String phoneNumber, String passwordHash,
                                   String fullName, LocalDateTime now) {
        String cleanEmail = email == null || email.isBlank() ? null : email.strip();
        String cleanPhone = phoneNumber == null ? null : phoneNumber.strip();
        if (cleanEmail != null && (cleanEmail.length() > 255
                || !cleanEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (cleanPhone == null || !cleanPhone.matches("^(?:0|\\+?84)[35789]\\d{8}$")) {
            throw new IllegalArgumentException("Số điện thoại Việt Nam không hợp lệ.");
        }
        requireText(fullName, "Họ tên", 3, 50);
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu đã mã hóa không được để trống.");
        }
        return new User(null, cleanEmail, cleanPhone, passwordHash, fullName.strip(),
                Role.ROLE_USER, true, null, now, now);
    }

    public String username() {
        return email == null || email.isBlank() ? phoneNumber : email;
    }

    @Override
    public String toString() {
        return "User[id=" + id + ", role=" + role + ", active=" + active + "]";
    }

    public User updateProfile(String newFullName, String newAvatarUrl, LocalDateTime now) {
        if (newFullName != null) {
            requireText(newFullName, "Họ tên", 1, 100);
        }
        if (newAvatarUrl != null && newAvatarUrl.length() > 255) {
            throw new IllegalArgumentException("Đường dẫn ảnh không được vượt quá 255 ký tự.");
        }
        return new User(id, email, phoneNumber, passwordHash,
                newFullName == null ? fullName : newFullName.strip(), role, active,
                newAvatarUrl == null ? avatarUrl : newAvatarUrl, createdAt, now);
    }

    public User withActiveStatus(boolean active, LocalDateTime now) {
        return new User(id, email, phoneNumber, passwordHash, fullName, role, active, avatarUrl, createdAt, now);
    }

    private static void requireText(String value, String field, int min, int max) {
        if (value == null || value.strip().length() < min || value.strip().length() > max) {
            throw new IllegalArgumentException(field + " phải có từ " + min + " đến " + max + " ký tự.");
        }
    }
}
