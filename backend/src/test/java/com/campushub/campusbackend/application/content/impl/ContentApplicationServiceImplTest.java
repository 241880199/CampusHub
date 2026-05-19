package com.campushub.campusbackend.application.content.impl;

import com.campushub.campusbackend.application.content.dto.request.CreateInformationRequest;
import com.campushub.campusbackend.application.content.dto.request.FavoriteListQuery;
import com.campushub.campusbackend.application.content.dto.response.CreateInformationResponse;
import com.campushub.campusbackend.application.content.dto.response.FavoritePageResponse;
import com.campushub.campusbackend.application.content.dto.response.FavoriteResponse;
import com.campushub.campusbackend.application.content.dto.response.LikeResponse;
import com.campushub.campusbackend.domain.content.enums.ContentStatus;
import com.campushub.campusbackend.domain.content.enums.ContentType;
import com.campushub.campusbackend.domain.content.model.DemandContent;
import com.campushub.campusbackend.domain.content.model.Favorite;
import com.campushub.campusbackend.domain.content.model.InformationContent;
import com.campushub.campusbackend.domain.content.repository.ContentRepository;
import com.campushub.campusbackend.domain.content.repository.FavoriteRepository;
import com.campushub.campusbackend.domain.content.repository.InformationLikeRepository;
import com.campushub.campusbackend.domain.image.model.Image;
import com.campushub.campusbackend.domain.image.repository.ImageRepository;
import com.campushub.campusbackend.domain.user.enums.Campus;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.enums.UserStatus;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContentApplicationServiceImplTest {
    @Test
    void publishInformationShouldPersistImages() {
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryFavoriteRepository favoriteRepository = new InMemoryFavoriteRepository();
        InMemoryImageRepository imageRepository = new InMemoryImageRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L));

        Image image = Image.uploadImage(1L, "/uploads/images/info.png", "info.png", 10L, "image/png", null);
        image.setImageId(7L);
        imageRepository.save(image);

        InMemoryInformationLikeRepository informationLikeRepository = new InMemoryInformationLikeRepository();
        ContentApplicationServiceImpl service = new ContentApplicationServiceImpl(
            contentRepository,
            favoriteRepository,
            imageRepository,
            userRepository,
            informationLikeRepository
        );

        CreateInformationRequest request = new CreateInformationRequest();
        request.setTitle("title");
        request.setDescription("desc");
        request.setTags(List.of("tag1"));
        request.setImageIds(List.of(7L));

        CreateInformationResponse response = service.publishInformation(1L, request);

        assertNotNull(response.getContentId());
        assertEquals("title", response.getTitle());
        assertEquals(1, response.getImages().size());
        assertEquals(7L, response.getImages().get(0).getImageId());
        InformationContent saved = contentRepository.findInformationById(response.getContentId()).orElseThrow();
        assertEquals(1, saved.getImageIds().size());
        assertEquals(7L, saved.getImageIds().get(0));
    }

    @Test
    void addFavoriteShouldIncreaseCount() {
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryFavoriteRepository favoriteRepository = new InMemoryFavoriteRepository();
        InMemoryImageRepository imageRepository = new InMemoryImageRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L));

        InformationContent information = new InformationContent();
        information.setAuthorId(1L);
        information.setTitle("title");
        information.setDescription("desc");
        information.setStatus(ContentStatus.PUBLISHED);
        contentRepository.saveInformation(information);

        InMemoryInformationLikeRepository informationLikeRepository = new InMemoryInformationLikeRepository();
        ContentApplicationServiceImpl service = new ContentApplicationServiceImpl(
            contentRepository,
            favoriteRepository,
            imageRepository,
            userRepository,
            informationLikeRepository
        );

        FavoriteResponse response = service.addFavorite(1L, information.getContentId());

        assertNotNull(response.getFavoriteId());
        InformationContent saved = contentRepository.findInformationById(information.getContentId()).orElseThrow();
        assertEquals(1L, saved.getFavoriteCount());
        assertTrue(favoriteRepository.existsByUserIdAndContentId(1L, information.getContentId()));

        FavoritePageResponse favorites = service.listFavorites(1L, new FavoriteListQuery());
        assertEquals(1, favorites.getItems().size());
        assertEquals(information.getContentId(), favorites.getItems().get(0).getContentId());
    }

    @Test
    void likeAndUnlikeInformationShouldSyncCount() {
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryFavoriteRepository favoriteRepository = new InMemoryFavoriteRepository();
        InMemoryImageRepository imageRepository = new InMemoryImageRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L));

        InformationContent information = new InformationContent();
        information.setAuthorId(1L);
        information.setTitle("title");
        information.setDescription("desc");
        information.setStatus(ContentStatus.PUBLISHED);
        contentRepository.saveInformation(information);

        InMemoryInformationLikeRepository informationLikeRepository = new InMemoryInformationLikeRepository();
        ContentApplicationServiceImpl service = new ContentApplicationServiceImpl(
            contentRepository,
            favoriteRepository,
            imageRepository,
            userRepository,
            informationLikeRepository
        );

        LikeResponse likeResponse = service.likeInformation(1L, information.getContentId());
        assertEquals(1L, likeResponse.getLikeCount());
        LikeResponse unlikeResponse = service.unlikeInformation(1L, information.getContentId());
        assertEquals(0L, unlikeResponse.getLikeCount());
    }

    private User createUser(Long id) {
        User user = new User();
        user.setUserId(id);
        user.setPasswordHash("encoded:password");
        user.setNickname("user-" + id);
        user.setCampus(Campus.GULOU);
        user.setStudentId("2024000" + id);
        user.setIdentity(Identity.REGULAR);
        user.setStatus(UserStatus.NORMAL);
        return user;
    }

    private static final class InMemoryContentRepository implements ContentRepository {
        private final Map<Long, DemandContent> demands = new HashMap<>();
        private final Map<Long, InformationContent> informationMap = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1L);

        @Override
        public Optional<DemandContent> findDemandById(Long contentId) {
            return Optional.ofNullable(demands.get(contentId));
        }

        @Override
        public Optional<InformationContent> findInformationById(Long contentId) {
            return Optional.ofNullable(informationMap.get(contentId));
        }

        @Override
        public List<DemandContent> findDemands(com.campushub.campusbackend.application.content.dto.request.DemandListQuery query) {
            return new ArrayList<>(demands.values());
        }

        @Override
        public List<InformationContent> findInformation(com.campushub.campusbackend.application.content.dto.request.InformationListQuery query) {
            return new ArrayList<>(informationMap.values());
        }

        @Override
        public long countDemands(com.campushub.campusbackend.application.content.dto.request.DemandListQuery query) {
            return demands.size();
        }

        @Override
        public long countInformation(com.campushub.campusbackend.application.content.dto.request.InformationListQuery query) {
            return informationMap.size();
        }

        @Override
        public void saveDemand(DemandContent demand) {
            if (demand.getContentId() == null) {
                demand.setContentId(sequence.getAndIncrement());
            }
            demands.put(demand.getContentId(), demand);
        }

        @Override
        public void saveInformation(InformationContent information) {
            if (information.getContentId() == null) {
                information.setContentId(sequence.getAndIncrement());
            }
            informationMap.put(information.getContentId(), information);
        }

        @Override
        public void deleteById(Long contentId) {
            demands.remove(contentId);
            informationMap.remove(contentId);
        }

        @Override
        public boolean existsById(Long contentId) {
            return demands.containsKey(contentId) || informationMap.containsKey(contentId);
        }
    }

    private static final class InMemoryFavoriteRepository implements FavoriteRepository {
        private final Map<Long, Favorite> favorites = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1L);

        @Override
        public Optional<Favorite> findByUserIdAndContentId(Long userId, Long contentId) {
            return favorites.values().stream()
                .filter(favorite -> favorite.getUserId().equals(userId) && favorite.getContentId().equals(contentId))
                .findFirst();
        }

        @Override
        public List<Favorite> findByUserId(Long userId, FavoriteListQuery query) {
            return favorites.values().stream()
                .filter(favorite -> favorite.getUserId().equals(userId))
                .toList();
        }

        @Override
        public long countByUserId(Long userId, String contentType) {
            return favorites.values().stream()
                .filter(favorite -> favorite.getUserId().equals(userId))
                .filter(favorite -> contentType == null || contentType.isBlank()
                    || favorite.getContentType().name().equalsIgnoreCase(contentType))
                .count();
        }

        @Override
        public void save(Favorite favorite) {
            if (favorite.getFavoriteId() == null) {
                favorite.setFavoriteId(sequence.getAndIncrement());
            }
            favorites.put(favorite.getFavoriteId(), favorite);
        }

        @Override
        public void deleteByUserIdAndContentId(Long userId, Long contentId) {
            findByUserIdAndContentId(userId, contentId).ifPresent(fav -> favorites.remove(fav.getFavoriteId()));
        }

        @Override
        public boolean existsByUserIdAndContentId(Long userId, Long contentId) {
            return findByUserIdAndContentId(userId, contentId).isPresent();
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
            return new ArrayList<>(users.values());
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

    private static final class InMemoryInformationLikeRepository implements InformationLikeRepository {
        private final Map<Long, Long> likeKeys = new HashMap<>();

        @Override
        public boolean existsByUserIdAndContentId(Long userId, Long contentId) {
            return likeKeys.containsKey(buildKey(userId, contentId));
        }

        @Override
        public void save(Long userId, Long contentId) {
            likeKeys.put(buildKey(userId, contentId), contentId);
        }

        @Override
        public void deleteByUserIdAndContentId(Long userId, Long contentId) {
            likeKeys.remove(buildKey(userId, contentId));
        }

        @Override
        public long countByContentId(Long contentId) {
            return likeKeys.values().stream().filter(id -> id.equals(contentId)).count();
        }

        private Long buildKey(Long userId, Long contentId) {
            return userId * 1_000_000_000L + contentId;
        }
    }
}
