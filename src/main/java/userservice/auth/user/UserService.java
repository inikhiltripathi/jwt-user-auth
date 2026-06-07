package userservice.auth.user;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import userservice.auth.dto.ApiResponse;
import userservice.auth.dto.ForgetPassword;
import userservice.auth.dto.LoginRequest;
import userservice.auth.dto.RegisterRequest;
import userservice.auth.dto.ResetPassword;
import userservice.auth.dto.UserSummary;
import userservice.auth.dto.VerifyEmail;
import userservice.auth.security.JwtService;
import userservice.auth.util.EmailService;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final PasswordEncoder passwordEncoder;
    private final EmailService mail;


    // ** Login Code :-
    public ApiResponse<UserSummary> doLogin(LoginRequest dto) {

        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        System.out.println(authentication.toString());

        UserEntity userEntity = (UserEntity) authentication.getPrincipal();
        String jwtToken = jwtService.generateJwtToken(userEntity);

        UserSummary data = UserSummary.map(userEntity, jwtToken);

        return ApiResponse.success("Login Successful", data);
    }

    // ** Register Code :-
    public ApiResponse<Void> doRegister(RegisterRequest dto) {

        String otp = mail.generateOtp();
        UserEntity user = UserEntity.builder().name(dto.getName()).email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .otp(otp).otpexpiry(LocalDateTime.now().plusMinutes(5)).build();

        UserEntity savedEntity = userRepo.save(user);

        mail.sendOtpToEmail(savedEntity.getEmail(), otp);

        return ApiResponse.message("PENDING", "Otp sent to your email for verification.");

    }

    // ** Verify OTP Code :-
    public ApiResponse<UserSummary> emailVerification(VerifyEmail dto) {

        UserEntity userEntity = userRepo.findByEmail(dto.getEmail()).orElseThrow(
            () -> new UsernameNotFoundException("User not found")
        );

        if (userEntity.getOtp() == null || !userEntity.getOtp().equals(dto.getOtp())) {
            return ApiResponse.failure("Invalid OTP entered.", "INVALID_OTP");
        }
        if (userEntity.getOtpexpiry().isBefore(LocalDateTime.now())) {
            return ApiResponse.failure("OTP has expired. Please request a new one.", "OTP_EXPIRED");
        }

        userEntity.setOtp(null);
        userEntity.setOtpexpiry(null);
        userEntity.setEnabled(true);
        UserEntity savedEntity = userRepo.save(userEntity);
        String jwtToken = jwtService.generateJwtToken(savedEntity);

        UserSummary data = UserSummary.map(savedEntity, jwtToken);

        return ApiResponse.success("User created successfully", data);

    }


    // ** Forget Password Code :-
    public ApiResponse<Void> otpForForgotPassword(ForgetPassword dto) {

        String otp = mail.generateOtp();
        Optional<UserEntity> optionalEntity = userRepo.findByEmail(dto.getEmail());

        if (optionalEntity.isEmpty()) {
            return ApiResponse.failure("If this email is regestered you will receive an OTP", 
            "USER_NOT_FOUND");
        }

        UserEntity userEntity = optionalEntity.get();
        userEntity.setOtp(otp);
        userEntity.setOtpexpiry(LocalDateTime.now().plusMinutes(5));
        userRepo.save(userEntity);

        mail.sendOtpToEmail(userEntity.getEmail(), otp);

        return ApiResponse.message("SUCCESS",
                "If this email is regestered you will receive an OTP");
    }

    // ** Reset Password Code :-
    public ApiResponse<Void> setNewPassword(ResetPassword dto) {
        Optional<UserEntity> optionalEntity = userRepo.findByEmail(dto.getEmail());

        if (optionalEntity.isEmpty()) {
            return ApiResponse.failure("Invalid request or OTP.", "USER_NOT_FOUND");
        }

        UserEntity userEntity = optionalEntity.get();

        if (userEntity.getOtp() == null || !userEntity.getOtp().equals(dto.getOtp())) {
            return ApiResponse.failure("Invalid OTP entered.", "INVALID_OTP");
        }
        if (userEntity.getOtpexpiry().isBefore(LocalDateTime.now())) {
            return ApiResponse.failure("OTP has expired. Please request a new one.", "OTP_EXPIRED");
        }

        userEntity.setPassword(passwordEncoder.encode(dto.getPassword()));
        userEntity.setOtp(null);
        userEntity.setOtpexpiry(null);
        userRepo.save(userEntity);

        return ApiResponse.message("SUCCESS", "Password reset successful.");
    }

}
