package www.test.com.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.test.com.dto.request.LogoutRequest;
import www.test.com.dto.request.RefreshTokenRequest;
import www.test.com.dto.request.RegisterRequest;
import www.test.com.dto.request.UserUpdateRequest;
import www.test.com.dto.request.AuthRequest;
import www.test.com.dto.response.AuthResponse;
import www.test.com.entity.User;
import www.test.com.entity.Token;
import www.test.com.entity.TokenType;
import www.test.com.repository.TokenRepository;
import www.test.com.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    private final RoleService roleService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsernameOrEmail(request.username(), request.email())) {
            throw new RuntimeException("Username or email already exists");
        }

        var user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .active(true)
                .createdAt(Instant.now())
                .build();

        // Default role assignment
        var userRole = roleService.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Default role not found"));
        user.addRole(userRole);

        var savedUser = userRepository.save(user);
        var jwtToken = jwtService.generateAccessToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);

        saveUserToken(savedUser, jwtToken);
        cacheUserDetails(savedUser);

        return AuthMapper.toAuthResponse(jwtToken, refreshToken, savedUser);
    }

    @Transactional
    public AuthResponse authenticate(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        var user = (User) authentication.getPrincipal();
        var jwtToken = jwtService.generateAccessToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserTokens(user);
        saveUserToken(user, jwtToken);
        cacheUserDetails(user);

        return AuthMapper.toAuthResponse(jwtToken, refreshToken, user);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        var storedToken = tokenRepository.findByToken(request.token())
                .orElse(null);

        if (storedToken != null) {
            storedToken.setExpired(true);
            storedToken.setRevoked(true);
            tokenRepository.save(storedToken);

            // Clear from Redis cache if available
            if (redisTemplate != null) {
                redisTemplate.delete("user:" + storedToken.getUser().getUsername());
            }
        }
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        final String refreshToken = request.refreshToken();
        final String username = jwtService.extractUsername(refreshToken);

        if (username != null) {
            var user = getUserFromCacheOrDb(username);

            if (jwtService.isTokenValid(refreshToken, user)) {
                var accessToken = jwtService.generateAccessToken(user);

                revokeAllUserTokens(user);
                saveUserToken(user, accessToken);
                cacheUserDetails(user);

                return AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .build();
            }
        }
        throw new RuntimeException("Invalid refresh token");
    }

    @Transactional
    public void addRoleToUser(String username, String roleName) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var role = roleService.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        user.addRole(role);
        userRepository.save(user);

        // Update cache
        cacheUserDetails(user);
    }

    @Transactional
    public void removeRoleFromUser(String username, String roleName) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var role = roleService.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        user.removeRole(role);
        userRepository.save(user);

        // Update cache
        cacheUserDetails(user);
    }

    @Transactional
    public void updateUser(String username, UserUpdateRequest request) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.email() != null) {
            user.setEmail(request.email());
        }

        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        userRepository.save(user);
        cacheUserDetails(user);
    }

    @Transactional
    public void deleteUser(String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        revokeAllUserTokens(user);
        userRepository.delete(user);

        // Clear from cache if available
        if (redisTemplate != null) {
            redisTemplate.delete("user:" + username);
        }
    }

    private void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .createdAt(Instant.now())
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(User user) {
        var validUserTokens = tokenRepository.findAllByUser_IdAndExpiredFalseAndRevokedFalse(user.getId());
        if (validUserTokens.isEmpty()) return;

        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }

    @Cacheable(value = "users", key = "#user.username")
    private void cacheUserDetails(User user) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(
                    "user:" + user.getUsername(),
                    user,
                    1,
                    TimeUnit.HOURS
            );
        }
    }

    @Cacheable(value = "users", key = "#username")
    public User getUserFromCacheOrDb(String username) {
        if (redisTemplate != null) {
            var cachedUser = (User) redisTemplate.opsForValue().get("user:" + username);
            if (cachedUser != null) {
                return cachedUser;
            }
        }

        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        cacheUserDetails(user);
        return user;
    }
}
