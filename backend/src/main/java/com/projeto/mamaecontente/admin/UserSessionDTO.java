package com.projeto.mamaecontente.admin;

import java.time.LocalDateTime;
import java.util.List;

public record UserSessionDTO(
        String id,
        String ipAddress,
        LocalDateTime startedAt,
        LocalDateTime lastAccessAt,
        List<String> clients
) {}
