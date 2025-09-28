package br.com.codeborges.todolist.user;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class UserResponseDTO {

    private UUID id;
    private String username;
    private String name;
    private String passwordHash;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String token;

    public UserResponseDTO(UserModel user, String token) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.passwordHash = user.getPassword();
        this.name = user.getName();
        this.createdAt = user.getCreatedAt();
        this.token = token;
    }
}
