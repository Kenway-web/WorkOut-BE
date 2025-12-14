package com.workoutapp.domain.admin.service;

import com.workoutapp.domain.admin.entity.AdminAction;
import com.workoutapp.domain.admin.repository.AdminActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminActionRepository adminActionRepository;

    @Transactional
    public AdminAction logAction(AdminAction action) {
        return adminActionRepository.save(action);
    }

    @Transactional(readOnly = true)
    public Page<AdminAction> getAdminActions(UUID adminUserId, Pageable pageable) {
        return adminActionRepository.findByAdminUserIdOrderByCreatedAtDesc(adminUserId, pageable);
    }
}


