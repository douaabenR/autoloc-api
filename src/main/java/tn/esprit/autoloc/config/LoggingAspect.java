package tn.esprit.autoloc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

/** Journalise les appels des services ciblés sans exposer le contenu des entités. */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("""
            execution(public * tn.esprit.autoloc.service.AgenceServiceImpl.*(..))
            || execution(public * tn.esprit.autoloc.service.ContratServiceImpl.*(..))
            || execution(public * tn.esprit.autoloc.service.ReservationServiceImpl.*(..))
            || execution(public * tn.esprit.autoloc.service.VehiculeServiceImpl.*(..))
            """)
    public void targetServiceMethods() {
    }

    @Before("targetServiceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        LOGGER.info("========== AOP BEFORE ==========\nAppel de la méthode : {}()\nClasse : {}",
                joinPoint.getSignature().getName(),
                joinPoint.getSignature().getDeclaringType().getSimpleName());
    }

    @After("targetServiceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        LOGGER.info("========== AOP AFTER ==========\nFin de la méthode : {}()",
                joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = "targetServiceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        LOGGER.info("========== AOP AFTER RETURNING ==========\n"
                        + "La méthode {}() s'est exécutée correctement. Résultat : {}",
                joinPoint.getSignature().getName(), summarize(result));
    }

    @AfterThrowing(pointcut = "targetServiceMethods()", throwing = "exception")
    public void logAfterThrowing(
            JoinPoint joinPoint, Throwable exception) {
        LOGGER.error("========== AOP AFTER THROWING ==========\nErreur dans {}() : {}",
                joinPoint.getSignature().getName(), exception.getMessage());
    }

    @Around("targetServiceMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        long startTime = System.nanoTime();
        LOGGER.info("========== AOP AROUND ==========\nDébut de l'exécution : {}()",
                methodName);

        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
            LOGGER.info("[AROUND] Fin de l'exécution : {}()", methodName);
            LOGGER.info("[TIME] Temps d'exécution : {} ms", elapsedMillis);
        }
    }

    private String summarize(Object result) {
        if (result == null) {
            return "aucun résultat (void/null)";
        }
        if (result instanceof Collection<?> collection) {
            return collection.size() + " élément(s)";
        }
        if (result instanceof Map<?, ?> map) {
            return map.size() + " entrée(s)";
        }
        if (result instanceof Page<?> page) {
            return page.getTotalElements() + " élément(s)";
        }
        if (result.getClass().isArray()) {
            return Array.getLength(result) + " élément(s)";
        }
        return "type " + result.getClass().getSimpleName();
    }
}
