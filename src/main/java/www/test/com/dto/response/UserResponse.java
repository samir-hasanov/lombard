package www.test.com.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        String username,
        String email,
        String phoneNumber,
        Set<String> roles,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
        Instant createdAt
) {}
