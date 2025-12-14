package com.workoutapp.domain.nutrition.service;

import com.workoutapp.domain.nutrition.entity.MacroLog;
import com.workoutapp.domain.nutrition.repository.MacroLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final MacroLogRepository macroLogRepository;

    @Transactional
    public MacroLog logMacros(MacroLog macroLog) {
        if (macroLog.getLoggedDate() == null) {
            macroLog.setLoggedDate(LocalDate.now());
        }
        
        macroLogRepository.findByUserIdAndLoggedDate(
                macroLog.getUserId(), macroLog.getLoggedDate())
                .ifPresent(existing -> macroLog.setId(existing.getId()));
        
        return macroLogRepository.save(macroLog);
    }

    @Transactional(readOnly = true)
    public Page<MacroLog> getUserMacroLogs(UUID userId, Pageable pageable) {
        return macroLogRepository.findByUserIdOrderByLoggedDateDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public MacroLog getMacroLogByDate(UUID userId, LocalDate date) {
        return macroLogRepository.findByUserIdAndLoggedDate(userId, date)
                .orElse(null);
    }
}


