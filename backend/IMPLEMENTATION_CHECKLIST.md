# CampusHub Backend 实现清单

> 依据 `README.md`、`docs/development-setup.md`、`docs/project-structure.md`、`docs/P2/架构设计文档.md`、`docs/P3/API规范文档.md`、`docs/P3/详细设计文档.md`、`docs/P3/类图设计.md`、`docs/P3/Create_table.sql`、`docs/P4/代码开发指导文档/User模块指导文档.md` 汇总。

## 0. 先决约束
- [x] 保持分层依赖：`interfaces/` → `application/` → `domain/` → `infrustructure/`。
- [x] 统一返回体使用 `interfaces/common/ApiResponse`，成功码固定为 `2000`。
- [x] 预期业务异常统一抛 `BusinessException`，由 `GlobalExceptionHandler` 转成标准响应。
- [x] JWT 令牌通过 `Authorization: Bearer <token>` 传递。
- [x] MySQL 表结构以 `docs/P3/Create_table.sql` 为准，`ddl-auto: none`。

## 1. 已完成的 User & Auth 基座
- [x] `interfaces/user/AuthController`
  - [x] `POST /api/auth/register`
  - [x] `POST /api/auth/login`
  - [x] `POST /api/auth/logout`
- [x] `application/user/service/AuthApplicationService`
  - [x] `RegisterResponse register(RegisterRequest request)`
  - [x] `LoginResponse login(LoginRequest request)`
  - [x] `void logout(String token)`
- [x] `domain/user/service/AuthService`
  - [x] `User register(String studentId, String rawPassword, String nickname, Campus campus)`
  - [x] `LoginResult login(String studentId, String rawPassword)`
  - [x] `void logout(String token)` / `void invalidateToken(String token)`
- [x] `domain/user/repository/UserRepository`
  - [x] `Optional<User> findByStudentId(String studentId)`
  - [x] `Optional<User> findById(Long userId)`
  - [x] `boolean existsByStudentId(String studentId)`
  - [x] `User save(User user)`
- [x] `domain/user/service/PasswordService`
- [x] `domain/user/service/TokenService`
- [x] `infrustructure/user/security/BCryptPasswordService`
- [x] `infrustructure/user/security/JwtTokenService`
- [x] `infrustructure/user/persistence/MysqlUserRepository`
- [x] `infrustructure/user/jpa/UserJpaEntity`
- [x] `infrustructure/user/jpa/SpringDataUserJpaRepository`

## 2. User 域还需要补齐的实现
### 2.1 个人中心与资料管理
- [ ] `application/user/service/UserApplicationService`
  - [ ] `UserProfileResponse getCurrentUserProfile()`
  - [ ] `UserProfileResponse getUserProfile(Long userId)`
  - [ ] `UpdateUserProfileResponse updateUserProfile(Long userId, UpdateUserProfileRequest request)`
  - [ ] `UpdateUserAvatarResponse updateUserAvatar(Long userId, UpdateUserAvatarRequest request)`
  - [ ] `void updateUserPassword(Long userId, UpdateUserPasswordRequest request)`
  - [ ] `void deleteUserAccount(Long userId)`
- [ ] `interfaces/user/UserController`
  - [ ] `GET /api/users/me`
  - [ ] `GET /api/users/{userId}`
  - [ ] `PUT /api/users/{userId}/profile`
  - [ ] `PUT /api/users/{userId}/avatar`
  - [ ] `PUT /api/users/{userId}/password`
  - [ ] `DELETE /api/users/{userId}`
- [ ] 领域对象 `User` 补充资料更新、密码变更、注销、身份/状态控制的调用链校验。

### 2.2 管理端用户能力
- [ ] `application/user/service/UserAdminApplicationService`
  - [ ] `AdminUserPageResponse listUsers(AdminUserListQuery query)`
  - [ ] `UpdateUserStatusResponse updateUserStatus(Long userId, UpdateUserStatusRequest request, Long adminId)`
- [ ] `interfaces/user/UserAdminController`
  - [ ] `GET /api/admin/users`
  - [ ] `PATCH /api/admin/users/{userId}/status`
- [ ] 用户状态、封禁、注销相关错误码与 `docs/P4/代码开发指导文档/User模块指导文档.md` 对齐。

### 2.3 User 域 DTO
- [ ] `RegisterRequest` / `RegisterResponse`
- [ ] `LoginRequest` / `LoginResponse`
- [ ] `UserProfileResponse`
- [ ] `UpdateUserProfileRequest` / `UpdateUserProfileResponse`
- [ ] `UpdateUserAvatarRequest` / `UpdateUserAvatarResponse`
- [ ] `UpdateUserPasswordRequest`
- [ ] `AdminUserListQuery` / `AdminUserPageResponse` / `AdminUserListItemResponse`
- [ ] `UpdateUserStatusRequest` / `UpdateUserStatusResponse`

## 3. Image 基座域
- [ ] `domain/image/model/Image`
  - [ ] 统一承载图片元数据与生命周期
  - [ ] 覆盖 `imageId`、`url`、`name`、`size`、`mimeType`、`description`、`uploadedDate`
- [ ] `domain/image/repository/ImageRepository`
  - [ ] `Optional<Image> findById(Long imageId)`
  - [ ] `void save(Image image)`
  - [ ] `void deleteById(Long imageId)`
- [ ] `application/image/service/ImageApplicationService`
  - [ ] `ImageItemResponse upload(UploadImageRequest request, Long currentUserId)`
  - [ ] `ImageItemResponse getById(Long imageId, Long currentUserId)`
  - [ ] `void delete(Long imageId, Long currentUserId)`
- [ ] `interfaces/image/ImageController`
  - [ ] `POST /api/images`
  - [ ] `GET /api/images/{imageId}`
  - [ ] `DELETE /api/images/{imageId}`
- [ ] `UploadImageRequest`
- [ ] `ImageItemResponse`
- [ ] 物理存储与元数据删除必须解耦：上层只处理 `imageId`，不直接接触文件系统细节。

## 4. InformationContent 资讯域
- [ ] 领域对象拆分并落库：
  - [ ] `Content`（公共抽象）
  - [ ] `InformationContent`
  - [ ] `Favorite`
  - [ ] `Comment`（与评论域复用同一实体语义）
- [ ] 资讯特有枚举：`ContentStatus`、`CommentTargetType`、信息标签枚举/值对象
- [ ] `domain/content/repository/ContentRepository`
  - [ ] `Optional<InformationContent> findInformationById(Long contentId)`
  - [ ] `List<InformationContent> findInformation(InformationListQuery query)`
  - [ ] `long countInformation(InformationListQuery query)`
  - [ ] `void saveInformation(InformationContent information)`
- [ ] `domain/content/repository/FavoriteRepository`
  - [ ] `Optional<Favorite> findByUserIdAndContentId(Long userId, Long contentId)`
  - [ ] `List<Favorite> findByUserId(Long userId, FavoriteListQuery query)`
  - [ ] `long countByUserId(Long userId, String contentType)`
  - [ ] `void save(Favorite favorite)`
  - [ ] `void deleteByUserIdAndContentId(Long userId, Long contentId)`
- [ ] `application/content/service/ContentApplicationService`
  - [ ] `CreateDemandResponse publishDemand(CreateDemandRequest request)`
  - [ ] `CreateInformationResponse publishInformation(CreateInformationRequest request)`
  - [ ] `DemandDetailResponse getDemandDetail(Long contentId)`
  - [ ] `InformationDetailResponse getInformationDetail(Long contentId)`
  - [ ] `List<DemandListItemResponse> listDemands(DemandListQuery query)`
  - [ ] `List<InformationListItemResponse> listInformation(InformationListQuery query)`
  - [ ] `FavoriteResponse addFavorite(Long userId, Long contentId, String contentType)`
  - [ ] `void removeFavorite(Long userId, Long contentId)`
  - [ ] `List<FavoriteListItemResponse> listFavorites(Long userId, FavoriteListQuery query)`
- [ ] `interfaces/content/ContentController`
  - [ ] 需求发布、信息发布、列表、详情、收藏/取消收藏相关接口
- [ ] 资讯点赞表 `information_likes` 与资讯详情中的 `likeCount`、`commentCount` 字段联动。
- [ ] 内容图片关联表 `content_images` 需要只引用稳定的 `imageId`。

## 5. Comment 多级互动域
- [ ] 领域对象 `Comment`
  - [ ] 支持 `CONTENT` / `DISPUTE` 两类目标
  - [ ] 支持无限级父子评论关系
  - [ ] 支持 `ACTIVE` / `DELETED` 状态
- [ ] 枚举 `CommentStatus`
- [ ] 枚举 `CommentTargetType`
  - [ ] 预留 `DISPUTE` 契约，不与纠纷域耦合实现细节
- [ ] `domain/comment/repository/CommentRepository`
  - [ ] `Optional<Comment> findById(Long commentId)`
  - [ ] `List<Comment> findTopLevelByTarget(Long targetId, String targetType, int page, int pageSize)`
  - [ ] `List<Comment> findRepliesByParentId(Long parentCommentId)`
  - [ ] `long countTopLevelByTarget(Long targetId, String targetType)`
  - [ ] `void save(Comment comment)`
  - [ ] `void deleteById(Long commentId)`
  - [ ] `boolean existsById(Long commentId)`
- [ ] `application/comment/service/CommentApplicationService`
  - [ ] `CreateCommentResponse createComment(CreateCommentRequest request)`
  - [ ] `List<CommentListItemResponse> listComments(Long targetId, String targetType, int page, int pageSize)`
  - [ ] `void deleteComment(Long commentId)`
  - [ ] `void likeComment(Long commentId)`
- [ ] `interfaces/comment/CommentController`
  - [ ] `POST /api/comments`
  - [ ] `GET /api/comments`
  - [ ] `POST /api/comments/{commentId}/like`
  - [ ] `DELETE /api/comments/{commentId}`
- [ ] 树状导航实现必须支持“顶层评论 + 多级回复”递归组装，且避免重复查询爆炸。

## 6. 通用基础设施与横切能力
- [ ] `common/exception/ErrorCode`
  - [ ] 补齐各模块统一错误码
- [ ] `common/exception/BusinessException`
- [ ] `interfaces/common/exception/GlobalExceptionHandler`
  - [ ] 统一映射业务异常、参数异常、未知异常
- [ ] 认证上下文封装
  - [ ] 从 JWT 解析当前用户 ID/学号/身份，供各 `application` 层复用
- [ ] `PasswordService`、`TokenService`、`UserRepository`、`ImageRepository` 等端口必须保持领域语义，不直接暴露技术细节。

## 7. 推荐实现顺序
1. [ ] 先补齐 `User` 资料/管理接口，确保登录后闭环可用。
2. [ ] 再实现 `Image`，因为头像、内容附图、证据图都依赖它。
3. [ ] 然后实现 `InformationContent` 与收藏/点赞链路。
4. [ ] 最后实现 `Comment` 的树结构递归与 `DISPUTE` 预留契约。

## 8. 每完成一批后的验收命令
```powershell
cd backend
.\mvnw.cmd clean compile
.\mvnw.cmd checkstyle:check
.\mvnw.cmd test
```

## 9. 函数级执行顺序（精简版）

> 只保留“函数名 + 依赖 + 功能”，agent 可按顺序逐个完成。

### 9.1 User & Auth
1. [ ] `AuthService.register(studentId, rawPassword, nickname, campus)`
   - 依赖：`UserRepository.existsByStudentId`、`PasswordService.encode`
   - 功能：校验重复学号、加密密码、创建并保存用户。
2. [ ] `AuthService.login(studentId, rawPassword)`
   - 依赖：`UserRepository.findByStudentId`、`PasswordService.matches`、`TokenService.issueToken`
   - 功能：校验用户状态与密码，签发登录令牌。
3. [ ] `AuthService.logout(token)` / `invalidateToken(token)`
   - 依赖：`TokenService.invalidateToken`
   - 功能：使当前令牌失效。
4. [ ] `AuthApplicationService.register(Login/RegisterRequest)` / `login(LoginRequest)` / `logout(String token)`
   - 依赖：`AuthService`
   - 功能：做请求校验与 DTO 组装。
5. [ ] `UserApplicationService.getCurrentUserProfile()` / `getUserProfile(userId)`
   - 依赖：`UserRepository.findById`
   - 功能：查询并返回用户资料。
6. [ ] `UserApplicationService.updateUserProfile(userId, request)`
   - 依赖：`UserRepository.findById`、`UserRepository.save`
   - 功能：更新昵称、校区、邮箱。
7. [ ] `UserApplicationService.updateUserAvatar(userId, request)`
   - 依赖：`UserRepository.findById`、`ImageRepository.findById`
   - 功能：把头像绑定到稳定 `imageId`。
8. [ ] `UserApplicationService.updateUserPassword(userId, request)`
   - 依赖：`UserRepository.findById`、`PasswordService.matches`、`PasswordService.encode`、`UserRepository.save`
   - 功能：校验旧密码并更新新密码。
9. [ ] `UserApplicationService.deleteUserAccount(userId)`
   - 依赖：`UserRepository.findById`、`TokenService.invalidateToken`、`UserRepository.save`
   - 功能：注销账户并失效登录态。
10. [ ] `UserAdminApplicationService.listUsers(query)`
    - 依赖：`UserRepository` 查询能力
    - 功能：分页/筛选返回用户列表。
11. [ ] `UserAdminApplicationService.updateUserStatus(userId, request, adminId)`
    - 依赖：`UserRepository.findById`、`UserRepository.save`
    - 功能：管理员封禁/恢复用户。

### 9.2 Image
12. [ ] `ImageApplicationService.upload(request, currentUserId)`
    - 依赖：`ImageRepository.save`、Base64 解析、`image/*` 与大小校验
    - 功能：上传图片并返回 `imageId`。
13. [ ] `ImageApplicationService.getById(imageId, currentUserId)`
    - 依赖：`ImageRepository.findById`
    - 功能：返回图片元数据。
14. [ ] `ImageApplicationService.delete(imageId, currentUserId)`
    - 依赖：`ImageRepository.findById`、`ImageRepository.deleteById`
    - 功能：删除图片元数据并驱动物理清理。

### 9.3 InformationContent
15. [ ] `ContentApplicationService.publishInformation(request)`
    - 依赖：`ContentRepository.saveInformation`、`ImageRepository.findById`
    - 功能：发布资讯并关联图片。
16. [ ] `ContentApplicationService.getInformationDetail(contentId)`
    - 依赖：`ContentRepository.findInformationById`
    - 功能：返回资讯详情。
17. [ ] `ContentApplicationService.listInformation(query)`
    - 依赖：`ContentRepository.findInformation`、`countInformation`
    - 功能：返回资讯分页列表。
18. [ ] `ContentApplicationService.addFavorite(userId, contentId, contentType)`
    - 依赖：`FavoriteRepository.findByUserIdAndContentId`、`FavoriteRepository.save`
    - 功能：收藏内容并避免重复收藏。
19. [ ] `ContentApplicationService.removeFavorite(userId, contentId)`
    - 依赖：`FavoriteRepository.deleteByUserIdAndContentId`
    - 功能：取消收藏。
20. [ ] `ContentApplicationService.listFavorites(userId, query)`
    - 依赖：`FavoriteRepository.findByUserId`、`countByUserId`
    - 功能：返回收藏列表。

### 9.4 Comment
21. [ ] `CommentApplicationService.createComment(request)`
    - 依赖：`CommentRepository.save`、`CommentTargetType`
    - 功能：创建内容/纠纷评论或回复。
22. [ ] `CommentApplicationService.listComments(targetId, targetType, page, pageSize)`
    - 依赖：`CommentRepository.findTopLevelByTarget`、`findRepliesByParentId`
    - 功能：递归组装树状评论。
23. [ ] `CommentApplicationService.likeComment(commentId)`
    - 依赖：`CommentRepository.findById`、`CommentRepository.save`
    - 功能：点赞评论。
24. [ ] `CommentApplicationService.deleteComment(commentId)`
    - 依赖：`CommentRepository.findById`、`CommentRepository.save`
    - 功能：软删除评论。

### 9.5 Common 收尾
25. [ ] `GlobalExceptionHandler.handleBusiness(ex)` / `handleIllegalArgument(ex)` / `handleException(ex)`
   - 依赖：`BusinessException`、`ErrorCode`
   - 功能：统一异常映射为 `ApiResponse`。
26. [ ] `ErrorCode` 新增/对齐各模块错误码
   - 依赖：各服务抛出的业务场景
   - 功能：保持前后端错误码一致。

### 9.6 执行规则
- [ ] 按上述顺序逐个函数落地；同一函数对应的 DTO / Controller / Repository 先补接口再补实现。
- [ ] 每完成一组函数就跑 `clean compile`，通过后再进入下一组。
- [ ] `Comment` 与 `Image` 相关函数优先补测试骨架，避免后续联动返工。

