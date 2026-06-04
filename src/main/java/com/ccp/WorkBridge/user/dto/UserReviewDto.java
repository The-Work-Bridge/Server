package com.ccp.WorkBridge.user.dto;

public record UserReviewDto(
        Long id,
        Long userId,
        String comment,
        Integer rating,
        String avatarUrl
        ) {

}
