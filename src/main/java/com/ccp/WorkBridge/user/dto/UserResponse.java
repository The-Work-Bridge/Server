package com.ccp.WorkBridge.user.dto;

import com.ccp.WorkBridge.user.User;

import java.util.List;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String avatarUrl,
        String phoneNumber,
        String timeZone,
        List<SkillResponse> skills
) {
}
