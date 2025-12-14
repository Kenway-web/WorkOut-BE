package router

import (
	"workoutapp/internal/api/v1/auth"
	"workoutapp/internal/common/middleware"
	"workoutapp/internal/config"
	"workoutapp/internal/domain/identity/repository"
	"workoutapp/internal/domain/identity/service"

	"github.com/gin-gonic/gin"
	"github.com/redis/go-redis/v9"
	"gorm.io/gorm"
)

func Setup(cfg *config.Config, db *gorm.DB, redisClient *redis.Client) *gin.Engine {
	if cfg.App.Environment == "prod" {
		gin.SetMode(gin.ReleaseMode)
	}

	r := gin.New()
	r.Use(gin.Logger())
	r.Use(gin.Recovery())
	r.Use(middleware.ErrorHandler())
	r.Use(middleware.RateLimitMiddleware(redisClient, cfg.App))

	// Initialize repositories
	userRepo := repository.NewUserRepository(db)
	refreshTokenRepo := repository.NewRefreshTokenRepository(db)
	deviceSessionRepo := repository.NewDeviceSessionRepository(db)

	// Initialize services
	authService := service.NewAuthService(userRepo, refreshTokenRepo, deviceSessionRepo, cfg.JWT)

	// Initialize handlers
	authHandler := auth.NewHandler(authService)

	// Health check
	r.GET("/actuator/health", func(c *gin.Context) {
		c.JSON(200, gin.H{"status": "UP"})
	})

	// API v1 routes
	v1 := r.Group("/api/v1")
	{
		// Auth routes (public)
		authGroup := v1.Group("/auth")
		{
			authGroup.POST("/signup", authHandler.Signup)
			authGroup.POST("/login", authHandler.Login)
			authGroup.POST("/refresh", authHandler.RefreshToken)
			authGroup.POST("/logout", authHandler.Logout)
		}

		// Protected routes
		protected := v1.Group("")
		protected.Use(middleware.AuthMiddleware(authService))
		{
			// Add other protected routes here
		}
	}

	return r
}


