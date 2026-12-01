package com.stk.auth_service.dto;

<<<<<<< Updated upstream
public record UserResponse(
    java.util.UUID id,
    String username,
    String email
) {
=======
import com.stk.auth_service.model.AppUser;

public record UserResponse(String id, String email, String role) {
    public static UserResponse fromUser(AppUser user) {
        return new UserResponse(user.getId().toString(), user.getEmail(), user.getRole());
    }
>>>>>>> Stashed changes
}
