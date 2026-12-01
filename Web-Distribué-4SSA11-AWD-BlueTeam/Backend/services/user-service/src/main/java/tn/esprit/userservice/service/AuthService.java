package tn.esprit.userservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.userservice.dto.LoginRequest;
import tn.esprit.userservice.dto.LoginResponse;
import tn.esprit.userservice.entity.User;
import tn.esprit.userservice.exception.InvalidCredentialsException;
import tn.esprit.userservice.repository.UserRepository;
import tn.esprit.userservice.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new);

        // BCrypt recalcule le hash du mot de passe saisi et le compare au hash stocké
        if (user.getPasswordHash() == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds(),
                user.getId(), user.getEmail(), user.getRole());
    }
}
