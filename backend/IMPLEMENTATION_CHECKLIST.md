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
- [x] `application/user/service/UserApplicationService`
  - [x] `UserProfileResponse getCurrentUserProfile()`
  - [x] `UserProfileResponse getUserProfile(Long userId)`
  - [x] `UpdateUserProfileResponse updateUserProfile(Long userId, UpdateUserProfileRequest request)`
  - [x] `UpdateUserAvatarResponse updateUserAvatar(Long userId, UpdateUserAvatarRequest request)`
  - [x] `void updateUserPassword(Long userId, UpdateUserPasswordRequest request)`
  - [x] `void deleteUserAccount(Long userId)`
- [x] `interfaces/user/UserController`
  - [x] `GET /api/users/me`
  - [x] `GET /api/users/{userId}`
  - [x] `PUT /api/users/{userId}/profile`
  - [x] `PUT /api/users/{userId}/avatar`
  - [x] `PUT /api/users/{userId}/password`
  - [x] `DELETE /api/users/{userId}`
- [x] 领域对象 `User` 补充资料更新、密码变更、注销、身份/状态控制的调用链校验。

### 2.2 管理端用户能力
- [x] `application/user/service/UserAdminApplicationService`
  - [x] `AdminUserPageResponse listUsers(AdminUserListQuery query)`
  - [x] `UpdateUserStatusResponse updateUserStatus(Long userId, UpdateUserStatusRequest request, Long adminId)`
- [x] `interfaces/user/UserAdminController`
  - [x] `GET /api/admin/users`
  - [x] `PATCH /api/admin/users/{userId}/status`
- [x] 用户状态、封禁、注销相关错误码与 `docs/P4/代码开发指导文档/User模块指导文档.md` 对齐。

### 2.3 User 域 DTO
- [x] `RegisterRequest` / `RegisterResponse`
- [x] `LoginRequest` / `LoginResponse`
- [x] `UserProfileResponse`
- [x] `UpdateUserProfileRequest` / `UpdateUserProfileResponse`
- [x] `UpdateUserAvatarRequest` / `UpdateUserAvatarResponse`
- [x] `UpdateUserPasswordRequest`
- [x] `AdminUserListQuery` / `AdminUserPageResponse` / `AdminUserListItemResponse`
- [x] `UpdateUserStatusRequest` / `UpdateUserStatusResponse`

## 3. Image 基座域
- [x] `domain/image/model/Image`
  - [x] 统一承载图片元数据与生命周期
  - [x] 覆盖 `imageId`、`url`、`name`、`size`、`mimeType`、`description`、`uploadedDate`
- [x] `domain/image/repository/ImageRepository`
  - [x] `Optional<Image> findById(Long imageId)`
  - [x] `void save(Image image)`
  - [x] `void deleteById(Long imageId)`
- [x] `application/image/service/ImageApplicationService`
  - [x] `ImageItemResponse upload(UploadImageRequest request, Long currentUserId)`
  - [x] `ImageItemResponse getById(Long imageId, Long currentUserId)`
  - [x] `void delete(Long imageId, Long currentUserId)`
- [x] `interfaces/image/ImageController`
  - [x] `POST /api/images`
  - [x] `GET /api/images/{imageId}`
  - [x] `DELETE /api/images/{imageId}`
- [x] `UploadImageRequest`
- [x] `ImageItemResponse`
- [x] 物理存储与元数据删除必须解耦：上层只处理 `imageId`，不直接接触文件系统细节。

## 4. InformationContent 资讯域
- [x] 领域对象拆分并落库：
  - [x] `Content`（公共抽象）
  - [x] `InformationContent`
  - [x] `Favorite`
  - [x] `Comment`（与评论域复用同一实体语义）
- [x] 资讯特有枚举：`ContentStatus`、`CommentTargetType`、信息标签枚举/值对象
- [x] `domain/content/repository/ContentRepository`
  - [x] `Optional<InformationContent> findInformationById(Long contentId)`
  - [x] `List<InformationContent> findInformation(InformationListQuery query)`
  - [x] `long countInformation(InformationListQuery query)`
  - [x] `void saveInformation(InformationContent information)`
- [x] `domain/content/repository/FavoriteRepository`
  - [x] `Optional<Favorite> findByUserIdAndContentId(Long userId, Long contentId)`
  - [x] `List<Favorite> findByUserId(Long userId, FavoriteListQuery query)`
  - [x] `long countByUserId(Long userId, String contentType)`
  - [x] `void save(Favorite favorite)`
  - [x] `void deleteByUserIdAndContentId(Long userId, Long contentId)`
- [x] `application/content/service/ContentApplicationService`
  - [x] `CreateDemandResponse publishDemand(CreateDemandRequest request)`
  - [x] `CreateInformationResponse publishInformation(CreateInformationRequest request)`
  - [x] `DemandDetailResponse getDemandDetail(Long contentId)`
  - [x] `InformationDetailResponse getInformationDetail(Long contentId)`
  - [x] `List<DemandListItemResponse> listDemands(DemandListQuery query)`
  - [x] `List<InformationListItemResponse> listInformation(InformationListQuery query)`
  - [x] `FavoriteResponse addFavorite(Long userId, Long contentId)`
  - [x] `void removeFavorite(Long userId, Long contentId)`
  - [x] `List<FavoriteListItemResponse> listFavorites(Long userId, FavoriteListQuery query)`
- [x] `interfaces/content/ContentController`
  - [x] 需求发布、信息发布、列表、详情、收藏/取消收藏相关接口
- [x] 资讯点赞表 `information_likes` 与资讯详情中的 `likeCount`、`commentCount` 字段联动。
- [x] 内容图片关联表 `content_images` 需要只引用稳定的 `imageId`。

## 5. Comment 多级互动域
- [x] 领域对象 `Comment`
  - [x] 支持 `CONTENT` / `DISPUTE` 两类目标
  - [x] 支持无限级父子评论关系
  - [x] 支持 `ACTIVE` / `DELETED` 状态
- [x] 枚举 `CommentStatus`
- [x] 枚举 `CommentTargetType`
  - [x] 预留 `DISPUTE` 契约，不与纠纷域耦合实现细节
- [x] `domain/comment/repository/CommentRepository`
  - [x] `Optional<Comment> findById(Long commentId)`
  - [x] `List<Comment> findTopLevelByTarget(Long targetId, String targetType, int page, int pageSize)`
  - [x] `List<Comment> findRepliesByParentId(Long parentCommentId)`
  - [x] `long countTopLevelByTarget(Long targetId, String targetType)`
  - [x] `void save(Comment comment)`
  - [x] `void deleteById(Long commentId)`
  - [x] `boolean existsById(Long commentId)`
- [x] `application/comment/service/CommentApplicationService`
  - [x] `CreateCommentResponse createComment(Long currentUserId, CreateCommentRequest request)`
  - [x] `CommentPageResponse listComments(Long targetId, String targetType, int page, int pageSize)`
  - [x] `void deleteComment(Long currentUserId, Long commentId)`
  - [x] `CommentLikeResponse likeComment(Long currentUserId, Long commentId)`
- [x] `interfaces/comment/CommentController`
  - [x] `POST /api/comments`
  - [x] `GET /api/comments`
  - [x] `POST /api/comments/{commentId}/like`
  - [x] `DELETE /api/comments/{commentId}/like`
  - [x] `DELETE /api/comments/{commentId}`
- [x] 树状导航实现必须支持“顶层评论 + 多级回复”递归组装，且避免重复查询爆炸。

## 6. 通用基础设施与横切能力
- [x] `common/exception/ErrorCode`
  - [x] 补齐各模块统一错误码
- [x] `common/exception/BusinessException`
- [x] `interfaces/common/exception/GlobalExceptionHandler`
  - [x] 统一映射业务异常、参数异常、未知异常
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
> 你只能修改backend文件夹中的内容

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
15. [x] `ContentApplicationService.publishInformation(request)`
    - 依赖：`ContentRepository.saveInformation`、`ImageRepository.findById`
    - 功能：发布资讯并关联图片。
16. [x] `ContentApplicationService.getInformationDetail(contentId)`
    - 依赖：`ContentRepository.findInformationById`
    - 功能：返回资讯详情。
17. [x] `ContentApplicationService.listInformation(query)`
    - 依赖：`ContentRepository.findInformation`、`countInformation`
    - 功能：返回资讯分页列表。
18. [x] `ContentApplicationService.addFavorite(userId, contentId)`
    - 依赖：`FavoriteRepository.findByUserIdAndContentId`、`FavoriteRepository.save`
    - 功能：收藏内容并避免重复收藏。
19. [x] `ContentApplicationService.removeFavorite(userId, contentId)`
    - 依赖：`FavoriteRepository.deleteByUserIdAndContentId`
    - 功能：取消收藏。
20. [x] `ContentApplicationService.listFavorites(userId, query)`
    - 依赖：`FavoriteRepository.findByUserId`、`countByUserId`
    - 功能：返回收藏列表。

### 9.4 Comment
21. [x] `CommentApplicationService.createComment(currentUserId, request)`
    - 依赖：`CommentRepository.save`、`CommentTargetType`
    - 功能：创建内容/纠纷评论或回复。
22. [x] `CommentApplicationService.listComments(targetId, targetType, page, pageSize)`
    - 依赖：`CommentRepository.findTopLevelByTarget`、`findRepliesByParentId`
    - 功能：递归组装树状评论。
23. [x] `CommentApplicationService.likeComment(currentUserId, commentId)`
    - 依赖：`CommentRepository.findById`、`CommentRepository.save`、`CommentLikeRepository`
    - 功能：点赞评论（去重）。
24. [x] `CommentApplicationService.unlikeComment(currentUserId, commentId)`
    - 依赖：`CommentLikeRepository`
    - 功能：取消点赞并同步计数。
25. [x] `CommentApplicationService.deleteComment(currentUserId, commentId)`
    - 依赖：`CommentRepository.findById`、`CommentRepository.save`
    - 功能：软删除评论。

### 9.5 Common 收尾
26. [x] `GlobalExceptionHandler.handleBusiness(ex)` / `handleIllegalArgument(ex)` / `handleException(ex)`
   - 依赖：`BusinessException`、`ErrorCode`
   - 功能：统一异常映射为 `ApiResponse`。
27. [x] `ErrorCode` 新增/对齐各模块错误码
   - 依赖：各服务抛出的业务场景
   - 功能：保持前后端错误码一致。

### 9.6 执行规则
- [ ] 按上述顺序逐个函数落地；同一函数对应的 DTO / Controller / Repository 先补接口再补实现。
- [ ] 每完成一组函数就跑 `clean compile`，通过后再进入下一组。
- [ ] `Comment` 与 `Image` 相关函数优先补测试骨架，避免后续联动返工。
