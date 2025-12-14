package repository

import (
	"workoutapp/internal/domain/identity/model"

	"gorm.io/gorm"
)

type RefreshTokenRepository struct {
	db *gorm.DB
}

func NewRefreshTokenRepository(db *gorm.DB) *RefreshTokenRepository {
	return &RefreshTokenRepository{db: db}
}

func (r *RefreshTokenRepository) Create(token *model.RefreshToken) error {
	return r.db.Create(token).Error
}

func (r *RefreshTokenRepository) FindByToken(token string) (*model.RefreshToken, error) {
	var refreshToken model.RefreshToken
	err := r.db.Where("token = ?", token).First(&refreshToken).Error
	if err != nil {
		return nil, err
	}
	return &refreshToken, nil
}

func (r *RefreshTokenRepository) Delete(id interface{}) error {
	return r.db.Delete(&model.RefreshToken{}, id).Error
}

func (r *RefreshTokenRepository) DeleteByUserID(userID interface{}) error {
	return r.db.Where("user_id = ?", userID).Delete(&model.RefreshToken{}).Error
}


