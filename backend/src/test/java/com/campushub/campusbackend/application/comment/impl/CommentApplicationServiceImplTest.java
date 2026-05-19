package com.campushub.campusbackend.application.comment.impl;

import com.campushub.campusbackend.application.comment.dto.request.CreateCommentRequest;
import com.campushub.campusbackend.application.comment.dto.response.CommentLikeResponse;
import com.campushub.campusbackend.application.comment.dto.response.CommentPageResponse;
import com.campushub.campusbackend.application.comment.dto.response.CreateCommentResponse;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.domain.comment.enums.CommentStatus;
import com.campushub.campusbackend.domain.comment.enums.CommentTargetType;
import com.campushub.campusbackend.domain.comment.model.Comment;
import com.campushub.campusbackend.domain.comment.repository.CommentRepository;
import com.campushub.campusbackend.domain.content.model.InformationContent;
import com.campushub.campusbackend.domain.content.repository.ContentRepository;
import com.campushub.campusbackend.domain.user.enums.Campus;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.enums.UserStatus;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import com.campushub.campusbackend.domain.comment.repository.CommentLikeRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommentApplicationServiceImplTest {
    @Test
    void createCommentShouldPersistAndReturnResponse() {
        InMemoryCommentRepository commentRepository = new InMemoryCommentRepository();
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L, Identity.REGULAR));

        InformationContent information = new InformationContent();
        information.setAuthorId(1L);
        information.setTitle("title");
        information.setDescription("desc");
        contentRepository.saveInformation(information);

        CommentApplicationServiceImpl service = new CommentApplicationServiceImpl(
            commentRepository,
            contentRepository,
            userRepository,
            new InMemoryCommentLikeRepository()
        );

        CreateCommentRequest request = new CreateCommentRequest();
        request.setTargetId(information.getContentId());
        request.setTargetType("CONTENT");
        request.setText("hello");

        CreateCommentResponse response = service.createComment(1L, request);

        assertNotNull(response.getCommentId());
        assertEquals("CONTENT", response.getTargetType());
        assertEquals("hello", response.getText());
        assertEquals(1L, commentRepository.countTopLevelByTarget(information.getContentId(), "CONTENT"));
    }

    @Test
    void listCommentsShouldReturnReplies() {
        InMemoryCommentRepository commentRepository = new InMemoryCommentRepository();
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L, Identity.REGULAR));

        InformationContent information = new InformationContent();
        information.setAuthorId(1L);
        information.setTitle("title");
        information.setDescription("desc");
        contentRepository.saveInformation(information);

        Comment top = Comment.create(CommentTargetType.CONTENT, information.getContentId(), 1L, null, "top");
        commentRepository.save(top);
        Comment reply = Comment.create(CommentTargetType.CONTENT, information.getContentId(), 1L, top.getCommentId(), "reply");
        commentRepository.save(reply);

        CommentApplicationServiceImpl service = new CommentApplicationServiceImpl(
            commentRepository,
            contentRepository,
            userRepository,
            new InMemoryCommentLikeRepository()
        );

        CommentPageResponse response = service.listComments(information.getContentId(), "CONTENT", 1, 10);

        assertEquals(1, response.getItems().size());
        assertEquals(1, response.getItems().get(0).getReplies().size());
    }

    @Test
    void deleteCommentShouldMarkDeleted() {
        InMemoryCommentRepository commentRepository = new InMemoryCommentRepository();
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L, Identity.REGULAR));

        Comment comment = Comment.create(CommentTargetType.CONTENT, 1L, 1L, null, "text");
        commentRepository.save(comment);

        CommentApplicationServiceImpl service = new CommentApplicationServiceImpl(
            commentRepository,
            contentRepository,
            userRepository,
            new InMemoryCommentLikeRepository()
        );

        service.deleteComment(1L, comment.getCommentId());

        Comment saved = commentRepository.findById(comment.getCommentId()).orElseThrow();
        assertEquals(CommentStatus.DELETED, saved.getStatus());
    }

    @Test
    void likeCommentShouldIncreaseCount() {
        InMemoryCommentRepository commentRepository = new InMemoryCommentRepository();
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L, Identity.REGULAR));

        Comment comment = Comment.create(CommentTargetType.CONTENT, 1L, 1L, null, "text");
        commentRepository.save(comment);

        CommentApplicationServiceImpl service = new CommentApplicationServiceImpl(
            commentRepository,
            contentRepository,
            userRepository,
            new InMemoryCommentLikeRepository()
        );

        CommentLikeResponse response = service.likeComment(1L, comment.getCommentId());
        CommentLikeResponse again = service.likeComment(1L, comment.getCommentId());
        CommentLikeResponse unlike = service.unlikeComment(1L, comment.getCommentId());

        assertEquals(1L, response.getLikeCount());
        assertEquals(1L, again.getLikeCount());
        assertEquals(0L, unlike.getLikeCount());
    }

    @Test
    void createCommentShouldRejectMissingText() {
        InMemoryCommentRepository commentRepository = new InMemoryCommentRepository();
        InMemoryContentRepository contentRepository = new InMemoryContentRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        userRepository.save(createUser(1L, Identity.REGULAR));

        CommentApplicationServiceImpl service = new CommentApplicationServiceImpl(
            commentRepository,
            contentRepository,
            userRepository,
            new InMemoryCommentLikeRepository()
        );

        CreateCommentRequest request = new CreateCommentRequest();
        request.setTargetId(1L);
        request.setTargetType("CONTENT");
        request.setText(" ");

        assertThrows(BusinessException.class, () -> service.createComment(1L, request));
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

    private static final class InMemoryCommentRepository implements CommentRepository {
        private final Map<Long, Comment> comments = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1L);

        @Override
        public Optional<Comment> findById(Long commentId) {
            return Optional.ofNullable(comments.get(commentId));
        }

        @Override
        public List<Comment> findTopLevelByTarget(Long targetId, String targetType, int page, int pageSize) {
            return comments.values().stream()
                .filter(comment -> comment.getTargetId().equals(targetId))
                .filter(comment -> comment.getTargetType().name().equals(targetType))
                .filter(comment -> comment.getParentCommentId() == null)
                .toList();
        }

        @Override
        public List<Comment> findRepliesByParentId(Long parentCommentId) {
            return comments.values().stream()
                .filter(comment -> parentCommentId.equals(comment.getParentCommentId()))
                .toList();
        }

        @Override
        public long countTopLevelByTarget(Long targetId, String targetType) {
            return comments.values().stream()
                .filter(comment -> comment.getTargetId().equals(targetId))
                .filter(comment -> comment.getTargetType().name().equals(targetType))
                .filter(comment -> comment.getParentCommentId() == null)
                .count();
        }

        @Override
        public void save(Comment comment) {
            if (comment.getCommentId() == null) {
                comment.setCommentId(sequence.getAndIncrement());
            }
            comments.put(comment.getCommentId(), comment);
        }

        @Override
        public void deleteById(Long commentId) {
            comments.remove(commentId);
        }

        @Override
        public boolean existsById(Long commentId) {
            return comments.containsKey(commentId);
        }
    }

    private static final class InMemoryContentRepository implements ContentRepository {
        private final Map<Long, InformationContent> informationMap = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(1L);

        @Override
        public Optional<com.campushub.campusbackend.domain.content.model.DemandContent> findDemandById(Long contentId) {
            return Optional.empty();
        }

        @Override
        public Optional<InformationContent> findInformationById(Long contentId) {
            return Optional.ofNullable(informationMap.get(contentId));
        }

        @Override
        public List<com.campushub.campusbackend.domain.content.model.DemandContent> findDemands(
            com.campushub.campusbackend.application.content.dto.request.DemandListQuery query
        ) {
            return List.of();
        }

        @Override
        public List<InformationContent> findInformation(
            com.campushub.campusbackend.application.content.dto.request.InformationListQuery query
        ) {
            return List.of();
        }

        @Override
        public long countDemands(com.campushub.campusbackend.application.content.dto.request.DemandListQuery query) {
            return 0;
        }

        @Override
        public long countInformation(com.campushub.campusbackend.application.content.dto.request.InformationListQuery query) {
            return informationMap.size();
        }

        @Override
        public void saveDemand(com.campushub.campusbackend.domain.content.model.DemandContent demand) {
            // not used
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
            informationMap.remove(contentId);
        }

        @Override
        public boolean existsById(Long contentId) {
            return informationMap.containsKey(contentId);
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

    private static final class InMemoryCommentLikeRepository implements CommentLikeRepository {
        private final Map<Long, Long> likeKeys = new HashMap<>();

        @Override
        public boolean existsByCommentIdAndUserId(Long commentId, Long userId) {
            return likeKeys.containsKey(buildKey(commentId, userId));
        }

        @Override
        public void save(Long commentId, Long userId) {
            likeKeys.put(buildKey(commentId, userId), commentId);
        }

        @Override
        public void deleteByCommentIdAndUserId(Long commentId, Long userId) {
            likeKeys.remove(buildKey(commentId, userId));
        }

        @Override
        public long countByCommentId(Long commentId) {
            return likeKeys.values().stream().filter(id -> id.equals(commentId)).count();
        }

        private Long buildKey(Long commentId, Long userId) {
            return commentId * 1_000_000_000L + userId;
        }
    }
}
