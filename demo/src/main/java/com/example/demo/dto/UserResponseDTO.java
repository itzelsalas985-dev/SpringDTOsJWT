
package com.example.demo.dto;

import java.util.Set;

public record UserResponseDTO(
    String id,
    String username,
    Set<String> roles
) {}
