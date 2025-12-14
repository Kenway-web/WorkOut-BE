package com.workoutapp.domain.program.service;

import com.workoutapp.common.exception.ResourceNotFoundException;
import com.workoutapp.domain.program.entity.Program;
import com.workoutapp.domain.program.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;

    @Transactional(readOnly = true)
    public Page<Program> getUserPrograms(UUID userId, Pageable pageable) {
        return programRepository.findByCreatedByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Program> getPublicPrograms(Pageable pageable) {
        return programRepository.findByIsPublicTrue(pageable);
    }

    @Transactional(readOnly = true)
    public Program getProgramById(UUID id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program", id));
    }

    @Transactional
    public Program createProgram(Program program) {
        return programRepository.save(program);
    }
}


