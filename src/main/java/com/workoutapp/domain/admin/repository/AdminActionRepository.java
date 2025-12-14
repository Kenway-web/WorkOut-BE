package com.workoutapp.domain.admin.repository;

import com.workoutapp.domain.admin.entity.AdminAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AdminActionRepository extends JpaRepository<AdminAction, UUID> {
    Page<AdminAction> findByAdminUserIdOrderByCreatedAtDesc(UUID adminUserId, Pageable pageable);
}


