package userservice.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import userservice.auth.user.UserEntity;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserSummary {
                 
    private String name;
    private String email;
    private String accessToken;  
    
    public static UserSummary map(UserEntity user, String token) {
        return UserSummary.builder()
                .name(user.getName())
                .email(user.getEmail())
                .accessToken(token)
                .build();

    }
    
}
