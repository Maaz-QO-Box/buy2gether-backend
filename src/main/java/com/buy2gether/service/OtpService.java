package com.buy2gether.service;

import com.buy2gether.domain.OtpCode;
import com.buy2gether.repository.OtpCodeRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OtpService {

    private static final Logger LOG = LoggerFactory.getLogger(OtpService.class);
    private static final int MAX_PER_HOUR = 5;
    private static final int MAX_ATTEMPTS = 5;
    private static final int EXPIRY_MINUTES = 10;

    private final OtpCodeRepository otpRepo;
    private final PasswordEncoder encoder;
    private final MailService mailService;
    private final Environment env;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpCodeRepository otpRepo, PasswordEncoder encoder, MailService mailService, Environment env) {
        this.otpRepo = otpRepo;
        this.encoder = encoder;
        this.mailService = mailService;
        this.env = env;
    }

    /** Returns false if too many codes were requested in the last hour. */
    public boolean sendOtp(String target, String channel, String purpose) {
        Instant hourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        if (otpRepo.countByTargetAndPurposeAndCreatedAtAfter(target, purpose, hourAgo) >= MAX_PER_HOUR) {
            return false;
        }
        String plain = String.format("%06d", random.nextInt(1_000_000));
        OtpCode otp = new OtpCode();
        otp.setTarget(target);
        otp.setChannel(channel);
        otp.setPurpose(purpose);
        otp.setCodeHash(encoder.encode(plain));
        otp.setExpiresAt(Instant.now().plus(EXPIRY_MINUTES, ChronoUnit.MINUTES));
        otpRepo.save(otp);

        if (env.acceptsProfiles(Profiles.of("dev"))) {
            LOG.info("DEV ONLY - OTP for {} ({}): {}", target, channel, plain);
        }
        if ("EMAIL".equals(channel)) {
            String body = "Your buy2gether code is " + plain + ". It expires in " + EXPIRY_MINUTES + " minutes.";
            try {
                mailService.sendEmail(target, "Your buy2gether verification code", body, false, false);
            } catch (Exception e) {
                LOG.warn("Could not send OTP email to {}: {}", target, e.getMessage());
            }
        }
        return true;
    }

    public boolean verifyOtp(String target, String purpose, String code) {
        Optional<OtpCode> found = otpRepo.findFirstByTargetAndPurposeAndUsedFalseOrderByCreatedAtDesc(target, purpose);
        if (found.isEmpty()) {
            return false;
        }
        OtpCode otp = found.orElseThrow();
        if (otp.getExpiresAt().isBefore(Instant.now()) || otp.getAttempts() >= MAX_ATTEMPTS) {
            return false;
        }
        otp.setAttempts(otp.getAttempts() + 1);
        if (code != null && encoder.matches(code, otp.getCodeHash())) {
            otp.setUsed(true);
            otpRepo.save(otp);
            return true;
        }
        otpRepo.save(otp);
        return false;
    }
}