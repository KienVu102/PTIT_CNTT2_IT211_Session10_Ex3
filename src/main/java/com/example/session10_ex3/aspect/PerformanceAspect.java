package com.example.session10_ex3.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* com.example.session10_ex3.service.InventoryService.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            log.info("Hàm {} chạy mất {} ms.", methodName, executionTime);

            if (executionTime > 500) {
                log.warn("[Performance Alert] Hàm {} quá chậm ({} ms).", methodName, executionTime);
            }

            return result;
        } catch (IllegalArgumentException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.warn("Hàm {} ném ra IllegalArgumentException sau {} ms: {}", methodName, executionTime, e.getMessage());
            throw e;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("Hàm {} gặp lỗi hệ thống sau {} ms: {}", methodName, executionTime, e.getMessage());
            throw e;
        }
    }
}
