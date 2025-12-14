package repository

import (
	"github.com/google/uuid"
	"workoutapp/internal/domain/identity/model"

	"gorm.io/gorm"
)

type DeviceSessionRepository struct {
	db *gorm.DB
}

func NewDeviceSessionRepository(db *gorm.DB) *DeviceSessionRepository {
	return &DeviceSessionRepository{db: db}
}

func (r *DeviceSessionRepository) Create(session *model.DeviceSession) error {
	return r.db.Create(session).Error
}

func (r *DeviceSessionRepository) FindByUserAndDevice(userID uuid.UUID, deviceID string) (*model.DeviceSession, error) {
	var session model.DeviceSession
	err := r.db.Where("user_id = ? AND device_id = ?", userID, deviceID).First(&session).Error
	if err != nil {
		return nil, err
	}
	return &session, nil
}

func (r *DeviceSessionRepository) Update(session *model.DeviceSession) error {
	return r.db.Save(session).Error
}


