package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class ServiceLoggingAspect {

    @Pointcut("execution(public * tn.esprit.autoloc.service.*Impl.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void beforeServiceMethod(JoinPoint joinPoint) {
        log.info("[BEFORE] Appel de {} avec les paramètres {}",
                joinPoint.getSignature().toShortString(), Arrays.toString(joinPoint.getArgs()));
    }

    @After("serviceMethods()")
    public void afterServiceMethod(JoinPoint joinPoint) {
        log.info("[AFTER] Exécution terminée pour {}",
                joinPoint.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void afterReturningServiceMethod(JoinPoint joinPoint, Object result) {
        log.info("[AFTER RETURNING] {} a retourné : {}",
                joinPoint.getSignature().toShortString(), result);
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void afterThrowingServiceMethod(JoinPoint joinPoint, Throwable exception) {
        log.error("[AFTER THROWING] Exception dans {} : {}",
                joinPoint.getSignature().toShortString(), exception.getMessage(), exception);
    }

    @Around("serviceMethods()")
    public Object measureServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            log.info("[AROUND] {} exécutée en {} ms",
                    joinPoint.getSignature().toShortString(), durationMs);
            return result;
        } catch (Throwable exception) {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            log.warn("[AROUND] {} a échoué après {} ms",
                    joinPoint.getSignature().toShortString(), durationMs);
            throw exception;
        }
    }
}

