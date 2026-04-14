package com.app.yono_app.auth;

import com.app.yono_app.account.UserAccount;
import com.app.yono_app.account.UserAccountRepository;
import com.app.yono_app.common.ApiException;
import com.app.yono_app.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public RegisterResponse register(RegisterRequest request) {
        if (request.getInitialDeposit() == null || request.getInitialDeposit().doubleValue() < 1000.0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "can't open 0 balance account");
        }
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (userAccountRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (userAccountRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new ApiException(HttpStatus.CONFLICT, "Mobile number already exists");
        }

        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setBalance(request.getInitialDeposit());
        user.setAccountNumber(generateAccountNumber());
        user.setActive(true);
        user.setDebitCard(false);
        user.setChequeBook(false);
        user.setPassbook(false);

        userAccountRepository.save(user);
        return new RegisterResponse("Account opened successfully", user.getAccountNumber());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtService.generateToken(request.getUsername());
        return new AuthResponse(token);
    }

    private String generateAccountNumber() {
        SecureRandom secureRandom = new SecureRandom();
        String accountNumber;
        do {
            StringBuilder builder = new StringBuilder("10");
            for (int i = 0; i < 10; i++) {
                builder.append(secureRandom.nextInt(10));
            }
            accountNumber = builder.toString();
        } while (userAccountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}

