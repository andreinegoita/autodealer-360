package ro.autodealer.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceAuditAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceAuditAspect.class);

    @Around("execution(* ro.autodealer.service..*(..))")
    public Object auditServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();
        log.info("[AUDIT] Executing {}", methodName);
        try {
            Object result = joinPoint.proceed();
            long durationMs = System.currentTimeMillis() - startTime;
            log.info("[AUDIT] Completed {} in {} ms", methodName, durationMs);
            return result;
        } catch (Throwable ex) {
            long durationMs = System.currentTimeMillis() - startTime;
            log.warn("[AUDIT] Failed {} after {} ms with {}: {}",
                    methodName, durationMs, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }
}
