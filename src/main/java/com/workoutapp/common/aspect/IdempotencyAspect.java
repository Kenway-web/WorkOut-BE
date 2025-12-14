package com.workoutapp.common.aspect;

import com.workoutapp.common.annotation.Idempotent;
import com.workoutapp.common.exception.BadRequestException;
import com.workoutapp.common.util.IdempotencyKeyValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotencyAspect {

    private final IdempotencyKeyValidator idempotencyKeyValidator;

    @Around("@annotation(idempotent)")
    public Object checkIdempotency(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String idempotencyKey = request.getHeader(idempotent.headerName());

        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            throw new BadRequestException("Idempotency-Key header is required");
        }

        if (idempotencyKeyValidator.isKeyProcessed(idempotencyKey)) {
            log.warn("Duplicate request detected with idempotency key: {}", idempotencyKey);
            throw new BadRequestException("This request has already been processed");
        }

        try {
            Object result = joinPoint.proceed();
            idempotencyKeyValidator.markKeyAsProcessed(idempotencyKey);
            return result;
        } catch (Exception e) {
            // Don't mark as processed if there was an error
            throw e;
        }
    }
}


