package model

import (
	"time"
	"workoutapp/internal/common/entity"

	"github.com/google/uuid"
	"gorm.io/gorm"
)

type User struct {
	entity.BaseEntity
	Email         string    `gorm:"uniqueIndex;not null" json:"email"`
	PasswordHash  string    `gorm:"column:password_hash;not null" json:"-"`
	Role          string    `gorm:"not null;default:'USER'" json:"role"`
	EmailVerified bool      `gorm:"column:email_verified;default:false" json:"email_verified"`
	Enabled       bool      `gorm:"default:true" json:"enabled"`
}

func (User) TableName() string {
	return "users"
}

type RefreshToken struct {
	entity.BaseEntity
	UserID    uuid.UUID `gorm:"column:user_id;not null;index" json:"user_id"`
	Token     string    `gorm:"uniqueIndex;not null" json:"token"`
	ExpiresAt time.Time `gorm:"column:expires_at;not null;index" json:"expires_at"`
	DeviceInfo string   `gorm:"column:device_info" json:"device_info"`
	IPAddress  string   `gorm:"column:ip_address" json:"ip_address"`
}

func (RefreshToken) TableName() string {
	return "refresh_tokens"
}

func (r *RefreshToken) IsExpired() bool {
	return time.Now().After(r.ExpiresAt)
}

type DeviceSession struct {
	entity.BaseEntity
	UserID       uuid.UUID `gorm:"column:user_id;not null;index" json:"user_id"`
	DeviceID     string    `gorm:"column:device_id;not null" json:"device_id"`
	DeviceType   string    `gorm:"column:device_type" json:"device_type"`
	DeviceName   string    `gorm:"column:device_name" json:"device_name"`
	LastActiveAt time.Time `gorm:"column:last_active_at;not null" json:"last_active_at"`
}

func (DeviceSession) TableName() string {
	return "device_sessions"
}

func (DeviceSession) UniqueIndex() []string {
	return []string{"user_id", "device_id"}
}


