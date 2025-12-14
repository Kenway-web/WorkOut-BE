package config

import (
	"fmt"
	"os"
	"strconv"
	"time"

	"github.com/joho/godotenv"
	"github.com/spf13/viper"
)

type Config struct {
	Server   ServerConfig
	Database DatabaseConfig
	Redis    RedisConfig
	JWT      JWTConfig
	App      AppConfig
}

type ServerConfig struct {
	Port         string
	ReadTimeout  time.Duration
	WriteTimeout time.Duration
}

type DatabaseConfig struct {
	Host            string
	Port            string
	User            string
	Password        string
	DBName          string
	SSLMode         string
	MaxOpenConns    int
	MaxIdleConns    int
	ConnMaxLifetime time.Duration
}

type RedisConfig struct {
	Host     string
	Port     string
	Password string
	DB       int
}

type JWTConfig struct {
	Secret           string
	AccessExpiration time.Duration
	RefreshExpiration time.Duration
}

type AppConfig struct {
	Environment     string
	RateLimitEnabled bool
	RateLimitRPM    int
}

func Load() (*Config, error) {
	// Load .env file if exists
	_ = godotenv.Load()

	viper.SetDefault("server.port", "8080")
	viper.SetDefault("server.read_timeout", "15s")
	viper.SetDefault("server.write_timeout", "15s")

	viper.SetDefault("database.host", "localhost")
	viper.SetDefault("database.port", "5432")
	viper.SetDefault("database.user", "workoutapp")
	viper.SetDefault("database.password", "workoutapp")
	viper.SetDefault("database.dbname", "workoutapp")
	viper.SetDefault("database.sslmode", "disable")
	viper.SetDefault("database.max_open_conns", 20)
	viper.SetDefault("database.max_idle_conns", 5)
	viper.SetDefault("database.conn_max_lifetime", "30m")

	viper.SetDefault("redis.host", "localhost")
	viper.SetDefault("redis.port", "6379")
	viper.SetDefault("redis.password", "")
	viper.SetDefault("redis.db", 0)

	viper.SetDefault("jwt.secret", "your-256-bit-secret-key-change-in-production-minimum-32-characters")
	viper.SetDefault("jwt.access_expiration", "24h")
	viper.SetDefault("jwt.refresh_expiration", "168h") // 7 days

	viper.SetDefault("app.environment", "dev")
	viper.SetDefault("app.rate_limit_enabled", true)
	viper.SetDefault("app.rate_limit_rpm", 60)

	// Read from environment variables
	viper.AutomaticEnv()
	viper.SetEnvPrefix("")

	// Override with environment variables
	if port := os.Getenv("SERVER_PORT"); port != "" {
		viper.Set("server.port", port)
	}
	if dbURL := os.Getenv("DATABASE_URL"); dbURL != "" {
		viper.Set("database.url", dbURL)
	}
	if jwtSecret := os.Getenv("JWT_SECRET"); jwtSecret != "" {
		viper.Set("jwt.secret", jwtSecret)
	}

	cfg := &Config{
		Server: ServerConfig{
			Port:         viper.GetString("server.port"),
			ReadTimeout:  viper.GetDuration("server.read_timeout"),
			WriteTimeout: viper.GetDuration("server.write_timeout"),
		},
		Database: DatabaseConfig{
			Host:            getEnv("DATABASE_HOST", viper.GetString("database.host")),
			Port:            getEnv("DATABASE_PORT", viper.GetString("database.port")),
			User:            getEnv("DATABASE_USERNAME", viper.GetString("database.user")),
			Password:        getEnv("DATABASE_PASSWORD", viper.GetString("database.password")),
			DBName:          getEnv("DATABASE_NAME", viper.GetString("database.dbname")),
			SSLMode:         viper.GetString("database.sslmode"),
			MaxOpenConns:    viper.GetInt("database.max_open_conns"),
			MaxIdleConns:    viper.GetInt("database.max_idle_conns"),
			ConnMaxLifetime: viper.GetDuration("database.conn_max_lifetime"),
		},
		Redis: RedisConfig{
			Host:     getEnv("REDIS_HOST", viper.GetString("redis.host")),
			Port:     getEnv("REDIS_PORT", viper.GetString("redis.port")),
			Password: getEnv("REDIS_PASSWORD", viper.GetString("redis.password")),
			DB:       getEnvInt("REDIS_DB", viper.GetInt("redis.db")),
		},
		JWT: JWTConfig{
			Secret:            getEnv("JWT_SECRET", viper.GetString("jwt.secret")),
			AccessExpiration:   viper.GetDuration("jwt.access_expiration"),
			RefreshExpiration:  viper.GetDuration("jwt.refresh_expiration"),
		},
		App: AppConfig{
			Environment:      getEnv("ENVIRONMENT", viper.GetString("app.environment")),
			RateLimitEnabled: viper.GetBool("app.rate_limit_enabled"),
			RateLimitRPM:     viper.GetInt("app.rate_limit_rpm"),
		},
	}

	if len(cfg.JWT.Secret) < 32 {
		return nil, fmt.Errorf("JWT_SECRET must be at least 32 characters")
	}

	return cfg, nil
}

func getEnv(key, defaultValue string) string {
	if value := os.Getenv(key); value != "" {
		return value
	}
	return defaultValue
}

func getEnvInt(key string, defaultValue int) int {
	if value := os.Getenv(key); value != "" {
		if intValue, err := strconv.Atoi(value); err == nil {
			return intValue
		}
	}
	return defaultValue
}


