package com.campushub.campusbackend.application.user.impl;

import com.campushub.campusbackend.application.user.dto.request.UpdateUserAvatarRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserPasswordRequest;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserProfileRequest;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserProfileResponse;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.domain.image.model.Image;
import com.campushub.campusbackend.domain.image.repository.ImageRepository;
import com.campushub.campusbackend.domain.user.enums.Campus;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.enums.UserStatus;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.domain.user.service.PasswordService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserApplicationServiceImplTest {
    private final InMemoryUserRepository userRepository = new InMemoryUserRepository();
    private final InMemoryImageRepository imageRepository = new InMemoryImageRepository();
    private final TestPasswordService passwordService = new TestPasswordService();
    private UserApplicationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserApplicationServiceImpl(userRepository, imageRepository, passwordService);
        userRepository.clear();
        imageRepository.clear();
        passwordService.clear();
    }

    @Test
    void updateUserProfileShouldUpdateNicknameCampusAndEmail() {
        User user = createUser(1L, "hash-1", "oldName", Campus.GULOU, "20240001");
        userRepository.save(user);

        UpdateUserProfileRequest request = new UpdateUserProfileRequest();
        request.setNickname("newName");
        request.setCampus("PUKOU");
        request.setEmail("student@example.com");

        UpdateUserProfileResponse response = service.updateUserProfile(1L, 1L, request);

        assertEquals("newName", response.getNickname());
        assertEquals("PUKOU", response.getCampus());
        assertEquals("student@example.com", response.getEmail());
        assertEquals("newName", userRepository.findById(1L).orElseThrow().getNickname());
    }

    @Test
    void updateUserPasswordShouldChangeHashWhenCurrentPasswordMatches() {
        User user = createUser(1L, "encoded:old-password", "oldName", Campus.GULOU, "20240001");
        userRepository.save(user);

        UpdateUserPasswordRequest request = new UpdateUserPasswordRequest();
        request.setCurrentPassword("old-password");
        request.setNewPassword("new-password");
        request.setConfirmNewPassword("new-password");

        service.updateUserPassword(1L, 1L, request);

        assertEquals("encoded:new-password", userRepository.findById(1L).orElseThrow().getPasswordHash());
    }

    @Test
    void updateUserPasswordShouldRejectWrongCurrentPassword() {
        User user = createUser(1L, "encoded:old-password", "oldName", Campus.GULOU, "20240001");
        userRepository.save(user);

        UpdateUserPasswordRequest request = new UpdateUserPasswordRequest();
        request.setCurrentPassword("wrong-password");
        request.setNewPassword("new-password");
        request.setConfirmNewPassword("new-password");

        assertThrows(BusinessException.class, () -> service.updateUserPassword(1L, 1L, request));
    }

    @Test
    void updateUserAvatarShouldBindAvatarUrlFromImage() {
        User user = createUser(1L, "encoded:old-password", "oldName", Campus.GULOU, "20240001");
        userRepository.save(user);

        Image image = Image.uploadImage(1L, "/uploads/images/avatar.png", "avatar.png", 128L, "image/png", null);
        image.setImageId(88L);
        imageRepository.save(image);

        UpdateUserAvatarRequest request = new UpdateUserAvatarRequest();
        request.setImageId(88L);

        service.updateUserAvatar(1L, 1L, request);

        assertEquals("/uploads/images/avatar.png", userRepository.findById(1L).orElseThrow().getAvatarUrl());
    }

    @Test
    void deleteUserAccountShouldDeactivateTheUser() {
        User user = createUser(1L, "encoded:old-password", "oldName", Campus.GULOU, "20240001");
        userRepository.save(user);

        service.deleteUserAccount(1L, 1L);

        assertEquals(UserStatus.DEACTIVATED, userRepository.findById(1L).orElseThrow().getStatus());
    }

    private User createUser(Long id, String passwordHash, String nickname, Campus campus, String studentId) {
        User user = new User();
        user.setUserId(id);
        user.setPasswordHash(passwordHash);
        user.setNickname(nickname);
        user.setCampus(campus);
        user.setStudentId(studentId);
        user.setIdentity(Identity.REGULAR);
        user.setStatus(UserStatus.NORMAL);
        return user;
    }

    private static final class InMemoryUserRepository implements UserRepository {
        private final Map<Long, User> users = new HashMap<>();

        @Override
        public Optional<User> findByStudentId(String studentId) {
            return users.values().stream().filter(user -> studentId.equals(user.getStudentId())).findFirst();
        }

        @Override
        public Optional<User> findById(Long userId) {
            return Optional.ofNullable(users.get(userId));
        }

        @Override
        public List<User> findAll() {
            return users.values().stream().toList();
        }

        @Override
        public boolean existsByStudentId(String studentId) {
            return users.values().stream().anyMatch(user -> studentId.equals(user.getStudentId()));
        }

        @Override
        public User save(User user) {
            users.put(user.getUserId(), user);
            return user;
        }

        void clear() {
            users.clear();
        }
    }

    private static final class InMemoryImageRepository implements ImageRepository {
        private final Map<Long, Image> images = new HashMap<>();

        @Override
        public Optional<Image> findById(Long imageId) {
            return Optional.ofNullable(images.get(imageId));
        }

        @Override
        public void save(Image image) {
            images.put(image.getImageId(), image);
        }

        @Override
        public void deleteById(Long imageId) {
            images.remove(imageId);
        }

        void clear() {
            images.clear();
        }
    }

    private static final class TestPasswordService implements PasswordService {
        @Override
        public String encode(String rawPassword) {
            return "encoded:" + rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String encodedPassword) {
            return ("encoded:" + rawPassword).equals(encodedPassword);
        }

        void clear() {
            // no-op
        }
    }
}

