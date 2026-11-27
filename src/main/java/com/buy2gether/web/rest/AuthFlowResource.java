package com.buy2gether.web.rest;

import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.service.OtpService;
import com.buy2gether.service.UserService;
import com.buy2gether.service.dto.AdminUserDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sign-up, email verification, resend code, and forgot-password.
 * Everything under /api/auth/** is open to logged-out users (see SecurityConfiguration).
 */
@RestController
@RequestMapping("/api/auth")
@Transactional
public class AuthFlowResource {

    private static final String SIGNUP = "SIGNUP";
    private static final String RESET = "RESET";

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserProfileLookupRepository profileRepository;
    private final OtpService otpService;

    public AuthFlowResource(
        UserService userService,
        UserRepository userRepository,
        UserProfileLookupRepository profileRepository,
        OtpService otpService
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.otpService = otpService;
    }

    public record SignupRequest(
        @NotBlank @Email @Size(max = 50) String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Size(max = 15) String phone,
        @NotNull AccountType accountType
    ) {}

    public record VerifyRequest(@NotBlank String email, @NotBlank @Size(min = 6, max = 6) String code) {}

    public record EmailRequest(@NotBlank String email) {}

    public record ResetRequest(
        @NotBlank String email,
        @NotBlank @Size(min = 6, max = 6) String code,
        @NotBlank @Size(min = 8, max = 100) String newPassword
    ) {}

    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@Valid @RequestBody SignupRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.findOneByLogin(email).isPresent() || userRepository.findOneByEmailIgnoreCase(email).isPresent()) {
            return msg(HttpStatus.CONFLICT, "This email is already registered. Verify it with the code, or use resend-otp.");
        }
        AdminUserDTO dto = new AdminUserDTO();
        dto.setLogin(email);
        dto.setEmail(email);
        dto.setFirstName(req.firstName());
        dto.setLastName(req.lastName());
        dto.setLangKey("en");
        User user = userService.registerUser(dto, req.password());

        UserProfile profile = new UserProfile();
        profile.setAccountType(req.accountType());
        profile.setPhone(req.phone());
        profile.setEmailVerified(false);
        profile.setPhoneVerified(false);
        profile.setApproved(true);
        profile.setProfileComplete(false);
        profile.setUser(user);
        profileRepository.save(profile);

        otpService.sendOtp(email, "EMAIL", SIGNUP);
        return msg(HttpStatus.CREATED, "Account created. We sent a 6-digit code to your email.");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@Valid @RequestBody VerifyRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findOneByLogin(email).orElse(null);
        if (user == null || !otpService.verifyOtp(email, SIGNUP, req.code())) {
            return msg(HttpStatus.BAD_REQUEST, "Invalid or expired code.");
        }
        if (user.getActivationKey() != null) {
            userService.activateRegistration(user.getActivationKey());
        }
        profileRepository
            .findOneByUserId(user.getId())
            .ifPresent(p -> {
                p.setEmailVerified(true);
                profileRepository.save(p);
            });
        return msg(HttpStatus.OK, "Email verified. You can log in now.");
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<Map<String, Object>> resendOtp(@Valid @RequestBody EmailRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.findOneByLogin(email).isEmpty()) {
            return msg(HttpStatus.OK, "If this email is registered, a new code has been sent.");
        }
        if (!otpService.sendOtp(email, "EMAIL", SIGNUP)) {
            return msg(HttpStatus.TOO_MANY_REQUESTS, "Too many codes requested. Try again in an hour.");
        }
        return msg(HttpStatus.OK, "If this email is registered, a new code has been sent.");
    }

    /** Step 1 of forgot password: email a 6-digit code. Always gives the same answer, so nobody can probe who has an account. */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@Valid @RequestBody EmailRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findOneByLogin(email).orElse(null);
        if (user != null && user.isActivated()) {
            otpService.sendOtp(email, "EMAIL", RESET);
        }
        return msg(HttpStatus.OK, "If this email is registered, a reset code has been sent.");
    }

    /** Step 2 of forgot password: check the code, then save the new password. */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@Valid @RequestBody ResetRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findOneByLogin(email).orElse(null);
        if (user == null || !user.isActivated() || !otpService.verifyOtp(email, RESET, req.code())) {
            return msg(HttpStatus.BAD_REQUEST, "Invalid or expired code.");
        }
        User withKey = userService.requestPasswordReset(email).orElse(null);
        if (withKey == null || userService.completePasswordReset(req.newPassword(), withKey.getResetKey()).isEmpty()) {
            return msg(HttpStatus.BAD_REQUEST, "Could not reset the password. Please try again.");
        }
        return msg(HttpStatus.OK, "Password changed. You can log in now.");
    }

    private ResponseEntity<Map<String, Object>> msg(HttpStatus status, String text) {
        return ResponseEntity.status(status).body(Map.of("message", text));
    }
}