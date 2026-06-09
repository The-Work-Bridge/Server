package com.ccp.WorkBridge.file.controller;

import com.ccp.WorkBridge.dto.CustomUserDetails;
import com.ccp.WorkBridge.dto.GenerateUploadUrlRequest;
import com.ccp.WorkBridge.dto.PresignedUploadResponse;
import com.ccp.WorkBridge.enums.FileType;
import com.ccp.WorkBridge.file.FileEntity;
import com.ccp.WorkBridge.file.dto.FileDto;
import com.ccp.WorkBridge.file.service.FileService;
import com.ccp.WorkBridge.file.service.FileStorageService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {
    private final FileStorageService storageService;
    private final FileService fileService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile( // 👈 Змінено на <String>
                                              @Parameter(description = "File to upload")
                                              @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal CustomUserDetails userDetails) {

        FileEntity entity = fileService.upload(file, userDetails.user(), FileType.ATTACHMENT);
        return ResponseEntity.ok(entity.getStorageKey()); // 👈 Повертаємо тільки унікальний ключ
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam String key) {
        return storageService.downloadFile(key).toResponseEntity();
    }

    @PostMapping("/upload-url")
    public PresignedUploadResponse getUploadUrl(
            @RequestBody GenerateUploadUrlRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return fileService.generateUploadUrl(
                request.fileName(),
                request.contentType(),
                userDetails.user(),
                FileType.ATTACHMENT
        );
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/confirm-upload")
    public ResponseEntity<FileDto> confirmUpload(@RequestParam String key) {
        FileEntity fileEntity = fileService.confirmUpload(key);
        FileDto dto = new FileDto(
                fileEntity.getId(),
                storageService.generateDownloadUrl(fileEntity.getStorageKey()),
                fileEntity.getStorageKey(),
                fileEntity.getSizeBytes(),
                fileEntity.getOriginalName(),
                fileEntity.getMimeType()
        );

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/download-url")
    public ResponseEntity<Map<String, String>> getDownloadUrl(
            @RequestParam String key
    ) {
        String url = storageService.generateDownloadUrl(key);
        Map<String, String> response = Map.of("downloadUrl", url);
        return ResponseEntity.ok(response);
    }
}