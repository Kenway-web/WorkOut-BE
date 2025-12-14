package middleware

import (
	"net/http"
	"strings"
	"time"
	"workoutapp/internal/common/errors"
	"workoutapp/internal/config"

	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
	"github.com/redis/go-redis/v9"
)

func RateLimitMiddleware(redisClient *redis.Client, cfg config.AppConfig) gin.HandlerFunc {
	return func(c *gin.Context) {
		if !cfg.RateLimitEnabled {
			c.Next()
			return
		}

		// Skip rate limiting for health checks and public endpoints
		path := c.Request.URL.Path
		if strings.HasPrefix(path, "/actuator") || strings.HasPrefix(path, "/swagger") || strings.HasPrefix(path, "/v3/api-docs") {
			c.Next()
			return
		}

		var key string
		if userID, exists := c.Get("user_id"); exists {
			key = "rate_limit:user:" + userID.(uuid.UUID).String()
		} else {
			key = "rate_limit:ip:" + c.ClientIP()
		}

		ctx := c.Request.Context()
		count, err := redisClient.Incr(ctx, key).Result()
		if err != nil {
			c.Next()
			return
		}

		if count == 1 {
			redisClient.Expire(ctx, key, time.Minute)
		}

		if count > int64(cfg.RateLimitRPM) {
			c.Error(errors.NewAppError(http.StatusTooManyRequests, "Rate limit exceeded"))
			c.Abort()
			return
		}

		c.Next()
	}
}

