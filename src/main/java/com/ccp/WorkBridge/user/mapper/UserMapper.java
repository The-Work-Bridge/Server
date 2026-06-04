package com.ccp.WorkBridge.user.mapper;

import com.ccp.WorkBridge.file.service.FileStorageService;
import com.ccp.WorkBridge.user.User;
import com.ccp.WorkBridge.user.dto.SkillResponse;
import com.ccp.WorkBridge.user.dto.UserResponse;

import java.util.List;

public class UserMapper {

    public static UserResponse toResponse(
            User user,
            FileStorageService storageService
    ) {

        String avatarUrl = null;

        if (user.getAvatarUrl() != null) {
            avatarUrl = storageService.generateDownloadUrl(
                    user.getAvatarUrl()
            );
        }
        List<SkillResponse> skills = user.getSkills()
                .stream()
                .map(us -> new SkillResponse(
                        us.getSkill().getId(),
                        us.getSkill().getSkillName(),
                        us.getAverageProficiency(),
                        us.getReviewCount()
                ))
                .toList();

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                avatarUrl,
                user.getPhoneNumber(),
                user.getTimeZone() != null ? user.getTimeZone().toString() : null,
                skills
        );
    }
}
