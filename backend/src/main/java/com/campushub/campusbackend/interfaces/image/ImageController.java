package com.campushub.campusbackend.interfaces.image;

import com.campushub.campusbackend.application.image.dto.request.UploadImageRequest;
import com.campushub.campusbackend.application.image.dto.response.ImageItemResponse;
import com.campushub.campusbackend.application.image.service.ImageApplicationService;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.common.exception.ErrorCode;
import com.campushub.campusbackend.domain.user.service.TokenService;
import com.campushub.campusbackend.interfaces.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图片接口。
 */
@RestController
@RequestMapping("/api/images")
public class ImageController {
    private final ImageApplicationService imageApplicationService;
    private final TokenService tokenService;

    public ImageController(ImageApplicationService imageApplicationService, TokenService tokenService) {
        this.imageApplicationService = imageApplicationService;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ImageItemResponse>> uploadImage(
        @RequestBody UploadImageRequest request,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        ImageItemResponse response = imageApplicationService.upload(request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("上传成功", response));
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<ApiResponse<ImageItemResponse>> getImage(
        @PathVariable Long imageId,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        ImageItemResponse response = imageApplicationService.getById(imageId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("获取成功", response));
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
        @PathVariable Long imageId,
        @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        Long currentUserId = requireCurrentUserId(authorizationHeader);
        imageApplicationService.delete(imageId, currentUserId);
        return ResponseEntity.ok(ApiResponse.success("图片删除成功", null));
    }

    private Long requireCurrentUserId(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        if (!tokenService.validateToken(token)) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        Long currentUserId = tokenService.resolveUserId(token);
        if (currentUserId == null) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        return currentUserId;
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_MISSING, "认证令牌缺失");
        }

        String prefix = "Bearer ";
        if (authorizationHeader.startsWith(prefix)) {
            return authorizationHeader.substring(prefix.length()).trim();
        }

        return authorizationHeader.trim();
    }
}

