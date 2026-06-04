package com.ccp.WorkBridge.order.dto;


public record OrderCreateReviewDto(
        Long orderId,
        String comment,
        Integer rating
) {
}
