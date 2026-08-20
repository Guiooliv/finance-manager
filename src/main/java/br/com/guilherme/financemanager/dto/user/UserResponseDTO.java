package br.com.guilherme.financemanager.dto.user;

import br.com.guilherme.financemanager.entity.UserEntity;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;

    private String name;

    private String email;

    public static UserResponseDTO from(@NonNull UserEntity entity) {
        return UserResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .build();
    }
}
