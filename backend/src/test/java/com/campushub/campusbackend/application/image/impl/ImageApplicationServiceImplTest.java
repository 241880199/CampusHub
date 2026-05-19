package com.campushub.campusbackend.application.image.impl;

import com.campushub.campusbackend.application.image.dto.request.UploadImageRequest;
import com.campushub.campusbackend.application.image.dto.response.ImageItemResponse;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.domain.image.model.Image;
import com.campushub.campusbackend.domain.image.repository.ImageRepository;
import com.campushub.campusbackend.domain.user.enums.Campus;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.enums.UserStatus;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.infrustructure.image.storage.FileSystemImageStorageService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageApplicationServiceImplTest {
    @Test
    void uploadShouldPersistImageAndWriteFile() throws Exception {
        Path tempDir = Files.createTempDirectory("campushub-images-");
        try {
            InMemoryImageRepository imageRepository = new InMemoryImageRepository();
            InMemoryUserRepository userRepository = new InMemoryUserRepository();
            userRepository.save(createUser(1L, Identity.REGULAR));
            ImageApplicationServiceImpl service = new ImageApplicationServiceImpl(
                imageRepository,
                userRepository,
                new FileSystemImageStorageService(tempDir.toString(), "/uploads/images")
            );

            byte[] content = "image-bytes".getBytes();
            UploadImageRequest request = new UploadImageRequest();
            request.setFileName("avatar.png");
            request.setMimeType("image/png");
            request.setSize((long) content.length);
            request.setBase64Content(Base64.getEncoder().encodeToString(content));

            ImageItemResponse response = service.upload(request, 1L);

            assertNotNull(response.getImageId());
            assertTrue(response.getUrl().startsWith("/uploads/images/"));
            assertEquals("avatar.png", response.getName());
            assertEquals(content.length, response.getSize());
            assertEquals("image/png", response.getMimeType());
            try (var paths = Files.list(tempDir)) {
                assertTrue(paths.findAny().isPresent());
            }
            assertTrue(imageRepository.findById(response.getImageId()).isPresent());
        } finally {
            deleteDirectory(tempDir);
        }
    }

    @Test
    void getByIdShouldReturnMetadata() throws Exception {
        Path tempDir = Files.createTempDirectory("campushub-images-");
        try {
            InMemoryImageRepository imageRepository = new InMemoryImageRepository();
            InMemoryUserRepository userRepository = new InMemoryUserRepository();
            userRepository.save(createUser(1L, Identity.REGULAR));
            Image image = Image.uploadImage(1L, "/uploads/images/test.png", "test.png", 16L, "image/png", "desc");
            image.setImageId(7L);
            imageRepository.save(image);
            ImageApplicationServiceImpl service = new ImageApplicationServiceImpl(
                imageRepository,
                userRepository,
                new FileSystemImageStorageService(tempDir.toString(), "/uploads/images")
            );

            ImageItemResponse response = service.getById(7L, 1L);

            assertEquals(7L, response.getImageId());
            assertEquals("/uploads/images/test.png", response.getUrl());
            assertEquals("desc", response.getDescription());
        } finally {
            deleteDirectory(tempDir);
        }
    }

    @Test
    void deleteShouldAllowUploaderAndRemoveFile() throws Exception {
        Path tempDir = Files.createTempDirectory("campushub-images-");
        try {
            InMemoryImageRepository imageRepository = new InMemoryImageRepository();
            InMemoryUserRepository userRepository = new InMemoryUserRepository();
            userRepository.save(createUser(1L, Identity.REGULAR));
            byte[] content = "delete-me".getBytes();
            FileSystemImageStorageService storageService = new FileSystemImageStorageService(tempDir.toString(), "/uploads/images");
            String url = storageService.store("delete.png", "image/png", content);
            Image image = Image.uploadImage(1L, url, "delete.png", (long) content.length, "image/png", null);
            image.setImageId(9L);
            imageRepository.save(image);
            ImageApplicationServiceImpl service = new ImageApplicationServiceImpl(imageRepository, userRepository, storageService);

            service.delete(9L, 1L);

            assertFalse(imageRepository.findById(9L).isPresent());
            try (var paths = Files.list(tempDir)) {
                assertTrue(paths.findAny().isEmpty());
            }
        } finally {
            deleteDirectory(tempDir);
        }
    }

    @Test
    void deleteShouldRejectNonOwnerNonAdmin() throws Exception {
        Path tempDir = Files.createTempDirectory("campushub-images-");
        try {
            InMemoryImageRepository imageRepository = new InMemoryImageRepository();
            InMemoryUserRepository userRepository = new InMemoryUserRepository();
            userRepository.save(createUser(1L, Identity.REGULAR));
            userRepository.save(createUser(2L, Identity.REGULAR));
            Image image = Image.uploadImage(1L, "/uploads/images/test.png", "test.png", 16L, "image/png", null);
            image.setImageId(7L);
            imageRepository.save(image);
            ImageApplicationServiceImpl service = new ImageApplicationServiceImpl(
                imageRepository,
                userRepository,
                new FileSystemImageStorageService(tempDir.toString(), "/uploads/images")
            );

            assertThrows(BusinessException.class, () -> service.delete(7L, 2L));
        } finally {
            deleteDirectory(tempDir);
        }
    }

    private User createUser(Long id, Identity identity) {
        User user = new User();
        user.setUserId(id);
        user.setPasswordHash("encoded:password");
        user.setNickname("user-" + id);
        user.setCampus(Campus.GULOU);
        user.setStudentId("2024000" + id);
        user.setIdentity(identity);
        user.setStatus(UserStatus.NORMAL);
        return user;
    }

    private void deleteDirectory(Path dir) throws Exception {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (var paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (Exception ignored) {
                    // ignore cleanup failures in tests
                }
            });
        }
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
    }

    private static final class InMemoryImageRepository implements ImageRepository {
        private final Map<Long, Image> images = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1L);

        @Override
        public Optional<Image> findById(Long imageId) {
            return Optional.ofNullable(images.get(imageId));
        }

        @Override
        public void save(Image image) {
            if (image.getImageId() == null) {
                image.setImageId(sequence.getAndIncrement());
            }
            images.put(image.getImageId(), image);
        }

        @Override
        public void deleteById(Long imageId) {
            images.remove(imageId);
        }
    }
}

