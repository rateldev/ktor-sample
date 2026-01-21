package com.example

import IRefreshTokenRepository
import com.example.repositories.auth.interfaces.IUserRepository
import RefreshTokenRepository
import com.example.pluginsConfigure.*
import com.example.pluginsConfigure.configureApiDocs
import com.example.repositories.auth.UserRepository
import com.example.repositories.auth.VerificationCodeRepository
import com.example.repositories.auth.interfaces.IVerificationCodeRepository
import com.example.repositories.collection.CommentRepository
import com.example.repositories.collection.WorkRepository
import com.example.repositories.collection.interfaces.ICommentRepository
import com.example.repositories.collection.interfaces.IWorkRepository
import com.example.repositories.community.*
import com.example.repositories.community.interfaces.*
import com.example.repositories.notification.INotificationRepository
import com.example.repositories.notification.NotificationRepository
import com.example.routes.*
import com.example.services.dataAccessServices.auth.AuthService
import com.example.services.dataAccessServices.auth.TokenService
import com.example.services.dataAccessServices.auth.UserService
import com.example.services.dataAccessServices.auth.interfaces.IAuthService
import com.example.services.dataAccessServices.auth.interfaces.ITokenService
import com.example.services.dataAccessServices.auth.interfaces.IUserService
import com.example.services.dataAccessServices.collection.CommentService
import com.example.services.dataAccessServices.collection.WorkService
import com.example.services.dataAccessServices.collection.interfaces.ICommentService
import com.example.services.dataAccessServices.collection.interfaces.IWorkService
import com.example.services.dataAccessServices.common.INotificationService
import com.example.services.dataAccessServices.common.NotificationService
import com.example.services.dataAccessServices.community.*
import com.example.services.dataAccessServices.community.interfaces.*
import com.example.services.resourceUploadService.UploadService
import com.example.services.runtimeService.TokenCleanupService
import com.example.services.runtimeService.VerificationCodesCleanupService
import com.example.utils.database.DatabaseConfig
import com.example.utils.database.DatabaseTables
import com.example.utils.etc.DotenvLoader
import com.example.utils.etc.Env
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {

    DotenvLoader.load()
    DatabaseConfig.init()
    DatabaseTables.initAll()

    install(CORS) {
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
    }

    configureApiDocs()
    configureDoubleReceive()
    configureRateLimit()
    configureAutoHeadResponse()
    configureXHttpMethodOverride()
    configureCallLogging()
    configureContentNegotiation()
    configureStatusPages()
    configureWebSockets()

    val notificationRepository: INotificationRepository = NotificationRepository()
    val messageRepository: IMessageRepository = MessageRepository()
    val friendshipRepository: IFriendshipRepository = FriendshipRepository()
    val userRepository: IUserRepository = UserRepository()
    val postRepository: IPostRepository = PostRepository()
    val verificationCodeRepository: IVerificationCodeRepository = VerificationCodeRepository()
    val userCommentRepository: IUserCommentRepository = UserCommentRepository()
    val userLikeRepository: IUserLikeRepository = UserLikeRepository()
    val userFavoriteRepository: IUserFavoriteRepository = UserFavoriteRepository()
    val refreshTokenRepository: IRefreshTokenRepository = RefreshTokenRepository()
    val postStatsRepository: IPostStatsRepository = PostStatsRepository()
    val commentRepository: ICommentRepository = CommentRepository()
    val workRepository: IWorkRepository = WorkRepository()

    val notificationService: INotificationService = NotificationService(notificationRepository)
    val collectionCommentService: ICommentService = CommentService(commentRepository)
    val collectionWorkService: IWorkService = WorkService(workRepository, userRepository)
    val messageService: IMessageService = MessageService(messageRepository)
    val friendshipService: IFriendshipService = FriendshipService(friendshipRepository)
    val postStatService: IPostStatService = PostStatService(postStatsRepository)
    val contentRepository: IContentRepository = ContentRepository()
    val verificationCodesCleanupService = VerificationCodesCleanupService(verificationCodeRepository)
    val postService: IPostService = PostService(postRepository, contentRepository, postStatService)
    val commentService: IUserCommentService = UserCommentService(userCommentRepository)
    val likeService: IUserLikeService = UserLikeService(userLikeRepository)
    val favoriteService: IUserFavoriteService = UserFavoriteService(userFavoriteRepository)


    val jwtSecret = Env.get("JWT_SECRET")
    val jwtIssuer = Env.get("JWT_ISSUER")
    val jwtRealm = Env.get("JWT_REALM")
    val accessTokenValidityMs = Env.getLong("JWT_ACCESS_TOKEN_VALIDITY_MS")
    val refreshTokenValidityMs = Env.getLong("JWT_REFRESH_TOKEN_VALIDITY_MS")

    val tokenService: ITokenService = TokenService(
        secret = jwtSecret,
        issuer = jwtIssuer,
        accessTokenValidityMs = accessTokenValidityMs,
        refreshTokenValidityMs = refreshTokenValidityMs,
        userRepository = userRepository,
        refreshTokenRepo = refreshTokenRepository
    )
    val tokenCleanupService = TokenCleanupService(refreshTokenRepository)
    val userService: IUserService = UserService(userRepository)

    val uploadService = UploadService()

    val authService: IAuthService = AuthService(
        tokenService = tokenService,
        userRepository = userRepository,
        verificationCodeRepository = verificationCodeRepository,
        refreshTokenService = tokenService // 可重用 TokenService 实现 refreshToken 功能
    )


    // 启动应用...
    verificationCodesCleanupService.startCleanupJob()
    tokenCleanupService.startCleanupJob()

    monitor.subscribe(ApplicationStopping) {
        verificationCodesCleanupService.stopCleanupJob()
        tokenCleanupService.stopCleanupJob()
    }

    configureSocialAuth(authService)

    authRoutes(
        authService,
    )

    communityRoutes(
        postService,
        commentService,
        likeService,
        favoriteService,
        postStatService,
    )

    chatRoutes(
        messageService,
        friendshipService,
        notificationService
    )

    collectionRoutes(
        collectionWorkService,
        collectionCommentService,
        userService,
        notificationService
    )

    notificationRoutes(
        notificationService
    )

    userRoutes(
        userService,
    )

    uploadRoutes(
        uploadService,
    )
}
