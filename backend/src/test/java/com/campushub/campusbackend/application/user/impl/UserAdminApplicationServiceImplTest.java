package com.campushub.campusbackend.application.user.impl;

import com.campushub.campusbackend.application.user.dto.request.AdminUserListQuery;
import com.campushub.campusbackend.application.user.dto.request.UpdateUserStatusRequest;
import com.campushub.campusbackend.application.user.dto.response.AdminUserPageResponse;
import com.campushub.campusbackend.application.user.dto.response.UpdateUserStatusResponse;
import com.campushub.campusbackend.common.exception.BusinessException;
import com.campushub.campusbackend.domain.user.enums.Campus;
import com.campushub.campusbackend.domain.user.enums.Identity;
import com.campushub.campusbackend.domain.user.enums.UserStatus;
import com.campushub.campusbackend.domain.user.model.User;
import com.campushub.campusbackend.domain.user.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAdminApplicationServiceImplTest {
    private final InMemoryUserRepository userRepository = new InMemoryUserRepository();
    private UserAdminApplicationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserAdminApplicationServiceImpl(userRepository);
        userRepository.clear();
    }

    @Test
    void listUsersShouldFilterByKeywordAndStatus() {
        userRepository.save(createUser(1L, "alice", Campus.GULOU, UserStatus.NORMAL, Identity.ADMIN));
        userRepository.save(createUser(2L, "bob", Campus.PUKOU, UserStatus.BANNED, Identity.REGULAR));
        userRepository.save(createUser(3L, "alina", Campus.XIANLIN, UserStatus.NORMAL, Identity.REGULAR));

        AdminUserListQuery query = new AdminUserListQuery();
        query.setKeyword("ali");
        query.setStatus(UserStatus.NORMAL);
        query.setPage(1);
        query.setPageSize(10);

        AdminUserPageResponse response = service.listUsers(query, 1L);

        assertEquals(2, response.getTotal());
        assertEquals(2, response.getItems().size());
        assertEquals("alina", response.getItems().get(0).getNickname());
    }

    @Test
    void updateUserStatusShouldRequireAdminAndUpdateTargetUser() {
        userRepository.save(createUser(1L, "admin", Campus.GULOU, UserStatus.NORMAL, Identity.ADMIN));
        userRepository.save(createUser(2L, "user", Campus.PUKOU, UserStatus.NORMAL, Identity.REGULAR));

        UpdateUserStatusRequest request = new UpdateUserStatusRequest();
        request.setStatus(UserStatus.BANNED);
        request.setReason("violation");

        UpdateUserStatusResponse response = service.updateUserStatus(2L, request, 1L);

        assertEquals(UserStatus.BANNED, response.getStatus());
        assertEquals(UserStatus.BANNED, userRepository.findById(2L).orElseThrow().getStatus());
    }

    @Test
    void updateUserStatusShouldRejectNonAdminCaller() {
        userRepository.save(createUser(1L, "user", Campus.GULOU, UserStatus.NORMAL, Identity.REGULAR));
        userRepository.save(createUser(2L, "target", Campus.PUKOU, UserStatus.NORMAL, Identity.REGULAR));

        UpdateUserStatusRequest request = new UpdateUserStatusRequest();
        request.setStatus(UserStatus.BANNED);
        request.setReason("violation");

        assertThrows(BusinessException.class, () -> service.updateUserStatus(2L, request, 1L));
    }

    private User createUser(Long id, String nickname, Campus campus, UserStatus status, Identity identity) {
        User user = new User();
        user.setUserId(id);
        user.setPasswordHash("encoded:password");
        user.setNickname(nickname);
        user.setCampus(campus);
        user.setStudentId("2024000" + id);
        user.setIdentity(identity);
        user.setStatus(status);
        user.setRegistrationDate(LocalDateTime.of(2024, 1, id.intValue(), 0, 0));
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
}

