package com.ccp.WorkBridge.user.service;

import com.ccp.WorkBridge.dto.PresignedUploadResponse;
import com.ccp.WorkBridge.file.FileEntity;
import com.ccp.WorkBridge.file.repo.FileRepository;
import com.ccp.WorkBridge.file.service.FileService;
import com.ccp.WorkBridge.file.service.FileStorageService;
import com.ccp.WorkBridge.order.OrderReview;
import com.ccp.WorkBridge.order.OrderSkill;
import com.ccp.WorkBridge.user.User;
import com.ccp.WorkBridge.user.UserSkill;
import com.ccp.WorkBridge.user.dto.UpdateUserRequest;
import com.ccp.WorkBridge.user.dto.UserResponse;
import com.ccp.WorkBridge.user.dto.UserReviewDto;
import com.ccp.WorkBridge.user.mapper.UserMapper;
import com.ccp.WorkBridge.user.repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final FileService fileService;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public UserResponse update(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (request.name() != null) {
            user.setFullName(request.name());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.timeZone() != null) {
            user.setTimeZone(request.timeZone());
        }
        if (request.phone() != null) {
            user.setPhoneNumber(request.phone());
        }
        return UserMapper.toResponse(user, fileStorageService);
    }


    public String confirmAvatar(String key, Long userId) {
        FileEntity fileEntity = fileService.confirmUpload(key);
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setAvatarUrl(fileEntity.getStorageKey());
        userRepository.save(user);

        return fileStorageService.generateDownloadUrl(fileEntity.getStorageKey());
    }

    public UserResponse getDetailedInfo(Long id) {
        return UserMapper.toResponse(userRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("User not found")),
                fileStorageService);
    }

    public void evaluateUserSkills(Set<OrderSkill> skills, Integer rating, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<Long, UserSkill> userSkillMap = user.getSkills()
                .stream()
                .collect(Collectors.toMap(
                        userSkill -> userSkill.getSkill().getId(),
                        Function.identity()
                ));

        for (OrderSkill orderSkill : skills) {
            Long skillId = orderSkill.getSkill().getId();

            UserSkill userSkill = userSkillMap.get(skillId);

            if (userSkill == null) {
                userSkill = UserSkill.builder()
                        .user(user)
                        .skill(orderSkill.getSkill())
                        .averageProficiency((double) rating)
                        .reviewCount(1)
                        .build();

                user.getSkills().add(userSkill);
                userSkillMap.put(skillId, userSkill);
            } else {
                double currentAverage = userSkill.getAverageProficiency();
                int currentReviews = userSkill.getReviewCount();

                double newAverage =
                        (currentAverage * currentReviews + rating)
                                / (currentReviews + 1);

                userSkill.setAverageProficiency(newAverage);
                userSkill.setReviewCount(currentReviews + 1);
            }
        }
        userRepository.save(user);
    }


    public List<UserReviewDto> getUserReviews(Long id) {
        User user =  userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<OrderReview> reviews = user.getReceivedReviews();
        List<UserReviewDto> result = new ArrayList<>();
        for (OrderReview review : reviews) {
            UserReviewDto reviewDto = new UserReviewDto(
                    review.getId(),
                    user.getId(),
                    review.getComment(),
                    review.getRating(),
                    fileStorageService.generateDownloadUrl(user.getAvatarUrl())

            );
            result.add(reviewDto);
        }
        return result;
    }
}
