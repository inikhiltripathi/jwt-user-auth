package userservice.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyEmail {

    @Email(message = "Invalid email format")   
    @NotBlank(message = "Email cannot be blank")
    private String email;
    @NotBlank(message = "OTP cannot be blank")
    private String otp;

}
