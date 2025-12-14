package service

import (
	"time"
	apperrors "workoutapp/internal/common/errors"
	"workoutapp/internal/config"
	"workoutapp/internal/domain/identity/dto"
	"workoutapp/internal/domain/identity/model"
	"workoutapp/internal/domain/identity/repository"

	"github.com/google/uuid"
	"golang.org/x/crypto/bcrypt"
)

type AuthService struct {
	userRepo         *repository.UserRepository
	refreshTokenRepo *repository.RefreshTokenRepository
	deviceSessionRepo *repository.DeviceSessionRepository
	jwtConfig        config.JWTConfig
}

func NewAuthService(
	userRepo *repository.UserRepository,
	refreshTokenRepo *repository.RefreshTokenRepository,
	deviceSessionRepo *repository.DeviceSessionRepository,
	jwtConfig config.JWTConfig,
) *AuthService {
	return &AuthService{
		userRepo:          userRepo,
		refreshTokenRepo:  refreshTokenRepo,
		deviceSessionRepo: deviceSessionRepo,
		jwtConfig:         jwtConfig,
	}
}

func (s *AuthService) Signup(req dto.SignupRequest) (*dto.AuthResponse, error) {
	// Check if user exists
	existing, _ := s.userRepo.FindByEmail(req.Email)
	if existing != nil {
		return nil, apperrors.NewConflict("User already exists with email: " + req.Email)
	}

	// Hash password
	hashedPassword, err := bcrypt.GenerateFromPassword([]byte(req.Password), bcrypt.DefaultCost)
	if err != nil {
		return nil, apperrors.NewInternalError(err)
	}

	// Create user
	user := &model.User{
		Email:         req.Email,
		PasswordHash:  string(hashedPassword),
		Role:          "USER",
		EmailVerified: false,
		Enabled:       true,
	}

	if err := s.userRepo.Create(user); err != nil {
		return nil, apperrors.NewInternalError(err)
	}

	return s.generateAuthResponse(user, "", "")
}

func (s *AuthService) Login(req dto.LoginRequest, deviceInfo, ipAddress string) (*dto.AuthResponse, error) {
	user, err := s.userRepo.FindByEmail(req.Email)
	if err != nil {
		return nil, apperrors.NewUnauthorized("Invalid credentials")
	}

	// Verify password
	if err := bcrypt.CompareHashAndPassword([]byte(user.PasswordHash), []byte(req.Password)); err != nil {
		return nil, apperrors.NewUnauthorized("Invalid credentials")
	}

	if !user.Enabled {
		return nil, apperrors.NewBadRequest("Account is disabled")
	}

	return s.generateAuthResponse(user, deviceInfo, ipAddress)
}

func (s *AuthService) RefreshToken(req dto.RefreshTokenRequest) (*dto.AuthResponse, error) {
	refreshToken, err := s.refreshTokenRepo.FindByToken(req.RefreshToken)
	if err != nil {
		return nil, apperrors.NewBadRequest("Invalid refresh token")
	}

	if refreshToken.IsExpired() {
		s.refreshTokenRepo.Delete(refreshToken.ID)
		return nil, apperrors.NewBadRequest("Refresh token has expired")
	}

	user, err := s.userRepo.FindByID(refreshToken.UserID)
	if err != nil {
		return nil, apperrors.NewNotFound("User", refreshToken.UserID)
	}

	if !user.Enabled {
		return nil, apperrors.NewBadRequest("Account is disabled")
	}

	// Delete old refresh token
	s.refreshTokenRepo.Delete(refreshToken.ID)

	// Generate new tokens
	return s.generateAuthResponse(user, "", "")
}

func (s *AuthService) Logout(refreshToken string) error {
	token, err := s.refreshTokenRepo.FindByToken(refreshToken)
	if err != nil {
		return nil // Token doesn't exist, consider it logged out
	}
	return s.refreshTokenRepo.Delete(token.ID)
}

func (s *AuthService) generateAuthResponse(user *model.User, deviceInfo, ipAddress string) (*dto.AuthResponse, error) {
	accessToken, err := s.generateAccessToken(user)
	if err != nil {
		return nil, apperrors.NewInternalError(err)
	}

	refreshToken, err := s.generateRefreshToken(user)
	if err != nil {
		return nil, apperrors.NewInternalError(err)
	}

	// Save refresh token
	refreshTokenModel := &model.RefreshToken{
		UserID:    user.ID,
		Token:     refreshToken,
		ExpiresAt: time.Now().Add(s.jwtConfig.RefreshExpiration),
		DeviceInfo: deviceInfo,
		IPAddress:  ipAddress,
	}
	if err := s.refreshTokenRepo.Create(refreshTokenModel); err != nil {
		return nil, apperrors.NewInternalError(err)
	}

	// Track device session
	if deviceInfo != "" {
		s.trackDeviceSession(user.ID, deviceInfo, ipAddress)
	}

	return &dto.AuthResponse{
		UserID:       user.ID.String(),
		Email:        user.Email,
		Role:         user.Role,
		AccessToken:  accessToken,
		RefreshToken: refreshToken,
		ExpiresIn:    int64(s.jwtConfig.AccessExpiration.Seconds()),
	}, nil
}

func (s *AuthService) trackDeviceSession(userID uuid.UUID, deviceID, deviceName string) {
	session, _ := s.deviceSessionRepo.FindByUserAndDevice(userID, deviceID)
	if session != nil {
		session.LastActiveAt = time.Now()
		s.deviceSessionRepo.Update(session)
	} else {
		session = &model.DeviceSession{
			UserID:       userID,
			DeviceID:     deviceID,
			DeviceType:   deviceID,
			DeviceName:   deviceName,
			LastActiveAt: time.Now(),
		}
		s.deviceSessionRepo.Create(session)
	}
}

