package com.chris.core.aspectj;

import com.chris.core.annotation.Log;
import com.chris.core.exception.ServiceException;
import com.chris.core.service.TokenService;
import com.chris.core.util.ServletUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Operation Log Recording Aspect
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Configure pointcut
    @Pointcut("@annotation(com.chris.core.annotation.Log)")
    public void logPointCut() {
    }

    /**
     * Handle after method execution
     */
    @AfterReturning(pointcut = "logPointCut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        handleLog(joinPoint, null, result);
    }

    /**
     * Handle method exceptions
     */
    @AfterThrowing(value = "logPointCut()", throwing = "exception")
    public void doAfterThrowing(JoinPoint joinPoint, Exception exception) {
        handleLog(joinPoint, exception, null);
    }


    /**
     * Operation Log Entity
     */
    @Data
    @NoArgsConstructor
    @Accessors(chain = true)
    static class OperationLog {
        private Long id;
        private String title;
        private Log.BusinessType businessType;
        private String methodName;
        private String requestMethod;
        private String requestUrl;
        private String requestParams;
        private String responseData;
        private String operatorName;
        private String operationIp;
        private String status;
        private String errorMessage;
        private LocalDateTime operationTime;
    }

    /**
     * Main log handling method
     */
    protected void handleLog(JoinPoint joinPoint, Exception exception, Object result) {
        try {
            Log logAnnotation = getLogAnnotation(joinPoint);
            if (logAnnotation == null) {
                return;
            }

            // Get current user info
            String currentUser;
            try {
                currentUser = TokenService.getLoginUser().getUsername();
            } catch (ServiceException se) {
                currentUser = "N / A";
            }

            // Build operation log
            OperationLog operationLog = buildOperationLog(joinPoint, logAnnotation, ServletUtil.getRequest(),
                    currentUser, exception, result);

            // Async save log to avoid blocking main thread
            saveLogAsync(operationLog);

        } catch (Exception e) {
            logger.error("Log aspect exception: {}", e.getMessage(), e);
        }
    }

    /**
     * Build operation log object
     */
    private OperationLog buildOperationLog(JoinPoint joinPoint, Log logAnnotation,
                                           HttpServletRequest request, String currentUser,
                                           Exception exception, Object result) {
        OperationLog log = new OperationLog();

        // Basic info
        log.setTitle(logAnnotation.title())
                .setBusinessType(logAnnotation.businessType())
                .setOperationTime(LocalDateTime.now())
                .setOperatorName(currentUser)
                .setOperationIp(getClientIpAddress(request))
                .setRequestUrl(request.getRequestURI())
                .setRequestMethod(request.getMethod());

        // Method info
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        log.setMethodName(className + "." + methodName + "()");

        // Parameters
        log.setRequestParams(getRequestParameters(joinPoint, request));

        // Result and status
        if (exception != null) {
            log.setStatus("FAIL");
            log.setErrorMessage(truncateString(exception.getMessage()));
        } else {
            log.setStatus("SUCCESS");
            log.setResponseData(serializeResult(result));
        }

        return log;
    }

    /**
     * Get client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP",
                "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED",
                "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR",
                "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.contains(",") ? ip.split(",")[0].trim() : ip;
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * Get request parameters
     */
    private String getRequestParameters(JoinPoint joinPoint, HttpServletRequest request) {
        String method = request.getMethod();

        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)) {
            return serializeMethodArgs(joinPoint.getArgs());
        } else {
            Map<String, String[]> paramMap = request.getParameterMap();
            try {
                return objectMapper.writeValueAsString(paramMap);
            } catch (Exception e) {
                return paramMap.toString();
            }
        }
    }

    /**
     * Serialize method arguments
     */
    private String serializeMethodArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (!isFilterObject(arg)) {
                try {
                    sb.append(objectMapper.writeValueAsString(arg)).append(" ");
                } catch (Exception e) {
                    sb.append(arg).append(" ");
                }
            }
        }
        return truncateString(sb.toString().trim());
    }

    /**
     * Serialize result object
     */
    private String serializeResult(Object result) {
        if (result == null) {
            return null;
        }

        try {
            return truncateString(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            return truncateString(result.toString());
        }
    }

    /**
     * Check if object should be filtered out from logging
     */
    private boolean isFilterObject(Object obj) {
        if (obj == null) {
            return true;
        }

        if (obj instanceof HttpServletRequest || obj instanceof HttpServletResponse ||
                obj instanceof MultipartFile) {
            return true;
        }

        Class<?> clazz = obj.getClass();
        if (clazz.isArray()) {
            return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
        }

        if (obj instanceof Collection<?> collection) {
            return collection.stream().anyMatch(item -> item instanceof MultipartFile);
        }

        if (obj instanceof Map<?, ?> map) {
            return map.values().stream().anyMatch(item -> item instanceof MultipartFile);
        }

        return false;
    }

    /**
     * Get Log annotation from method
     */
    private Log getLogAnnotation(JoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            return method.getAnnotation(Log.class);
        } catch (Exception e) {
            logger.error("Failed to get log annotation: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Truncate string to specified length
     */
    private String truncateString(String str) {
        if (str == null || str.length() <= 2000) {
            return str;
        }
        return str.substring(0, 2000);
    }

    /**
     * Save log asynchronously
     */
    private void saveLogAsync(OperationLog operationLog) {
        CompletableFuture.runAsync(() -> {
            try {
                saveLog(operationLog);
            } catch (Exception e) {
                logger.error("Failed to save operation log: {}", e.getMessage(), e);
            }
        });
    }

    /**
     * Save log to storage (database, file, etc.)
     * Implement this method based on your storage requirements
     */
    private void saveLog(OperationLog operationLog) {
        // Option 1: Log to file
        logger.info("Operation Log: {}", formatLogForOutput(operationLog));

        // Option 2: Save to database
        // operationLogService.save(operationLog);

        // Option 3: Send to message queue
        // messageService.send("operation-log", operationLog);
    }

    /**
     * Format log for readable output
     */
    private String formatLogForOutput(OperationLog log) {
        return String.format(
                "User: %s | Operation: %s | Method: %s | URL: %s | IP: %s | Status: %s | Time: %s",
                log.getOperatorName(), log.getTitle(), log.getMethodName(),
                log.getRequestUrl(), log.getOperationIp(), log.getStatus(), log.getOperationTime()
        );
    }
}
