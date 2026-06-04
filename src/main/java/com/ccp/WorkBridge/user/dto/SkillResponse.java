package com.ccp.WorkBridge.user.dto;

public record SkillResponse(
        Long skillId,
        String name,
        Double averageProficiency,
        Integer reviewCount
) {}