package userservice.auth.user;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import userservice.auth.dto.ApiResponse;
import userservice.auth.dto.ForgetPassword;
import userservice.auth.dto.LoginRequest;
import userservice.auth.dto.RegisterRequest;
import userservice.auth.dto.ResetPassword;
import userservice.auth.dto.UserSummary;
import userservice.auth.dto.VerifyEmail;


@RestController
@AllArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping("/")
    public String welcomeMethod() {
        return "Welcome to the Interview AI Backend Application!";
    }

    // Testing authentication
    @GetMapping("/auth/test")
    public String getMethodName() {
        return "Authentication successful! You have access to this protected endpoint.";
    }
    

    // For Login User will send EMAIL and PASSWORD
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserSummary>> login(@Valid @RequestBody LoginRequest dto) {
        ApiResponse<UserSummary> loggedIn = service.doLogin(dto);
        return ResponseEntity.ok(loggedIn);
    }

    // For register user will send : NAME, EMAIL and PASSWORD
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest dto) {
        ApiResponse<Void> registered = service.doRegister(dto);
        return ResponseEntity.ok(registered);
    }

    // For email verification, User will send : EMAIL and OTP
    @PostMapping("verify-email")
    public ResponseEntity<ApiResponse<UserSummary>> verifyEmail(@RequestBody VerifyEmail dto) {
        ApiResponse<UserSummary> verified = service.emailVerification(dto);
        return new ResponseEntity<ApiResponse<UserSummary>>(verified, HttpStatus.CREATED);
    }

    // For forgetting password, User will send EMAIL
    @PostMapping("/forget-password")
    public ResponseEntity<ApiResponse<Void>> forgetPassword(@Valid @RequestBody ForgetPassword dto) {
        ApiResponse<Void> response = service.otpForForgotPassword(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPassword dto) {
        ApiResponse<Void> response = service.setNewPassword(dto);
        return ResponseEntity.ok(response);
    }

    
    
    
}
