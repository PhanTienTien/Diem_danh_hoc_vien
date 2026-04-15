package com.tientien.core.aspect;

import com.tientien.core.aspect.annotation.Loggable;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;
import java.util.stream.IntStream;

@Slf4j
@Aspect
@Component
public class LoggingAspect {
    
    @Around("@annotation(loggable)")
    public Object logMethod(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        
        String operationName = loggable.value().isEmpty() ? 
            className + "." + methodName : loggable.value();
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        try {
            // Log method entry
            logMethodEntry(loggable.level(), operationName, joinPoint, loggable.logArgs());
            
            // Proceed with method execution
            Object result = joinPoint.proceed();
            
            stopWatch.stop();
            
            // Log method exit
            logMethodExit(loggable.level(), operationName, stopWatch.getTotalTimeMillis(), 
                         result, loggable.logResult());
            
            return result;
            
        } catch (Exception e) {
            stopWatch.stop();
            
            if (loggable.logException()) {
                logException(loggable.level(), operationName, stopWatch.getTotalTimeMillis(), e);
            }
            
            throw e;
        }
    }
    
    private void logMethodEntry(Loggable.LogLevel level, String operationName, 
                               ProceedingJoinPoint joinPoint, boolean logArgs) {
        StringBuilder message = new StringBuilder();
        message.append("Entering ").append(operationName);
        
        if (logArgs && joinPoint.getArgs().length > 0) {
            message.append(" with args: ");
            message.append(formatArguments(joinPoint.getArgs()));
        }
        
        logWithLevel(level, message.toString());
    }
    
    private void logMethodExit(Loggable.LogLevel level, String operationName, long executionTime, 
                              Object result, boolean logResult) {
        StringBuilder message = new StringBuilder();
        message.append("Exiting ").append(operationName);
        message.append(" - Execution time: ").append(executionTime).append("ms");
        
        if (logResult && result != null) {
            message.append(" - Result: ").append(formatResult(result));
        }
        
        logWithLevel(level, message.toString());
    }
    
    private void logException(Loggable.LogLevel level, String operationName, long executionTime, 
                              Exception e) {
        StringBuilder message = new StringBuilder();
        message.append("Exception in ").append(operationName);
        message.append(" - Execution time: ").append(executionTime).append("ms");
        message.append(" - Exception: ").append(e.getClass().getSimpleName());
        message.append(" - Message: ").append(e.getMessage());
        
        logWithLevel(level, message.toString());
        
        // Log stack trace at DEBUG level
        if (level.ordinal() <= Loggable.LogLevel.DEBUG.ordinal()) {
            log.debug("Stack trace for {}: ", operationName, e);
        }
    }
    
    private String formatArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        IntStream.range(0, args.length)
                .forEach(i -> {
                    if (i > 0) sb.append(", ");
                    sb.append(formatArgument(args[i]));
                });
        sb.append("]");
        
        return sb.toString();
    }
    
    private String formatArgument(Object arg) {
        if (arg == null) {
            return "null";
        }
        
        String className = arg.getClass().getSimpleName();
        String result = arg.toString();
        
        // Truncate long strings
        if (result.length() > 100) {
            result = result.substring(0, 97) + "...";
        }
        
        return className + ":" + result;
    }
    
    private String formatResult(Object result) {
        if (result == null) {
            return "null";
        }
        
        String className = result.getClass().getSimpleName();
        String resultStr = result.toString();
        
        // Truncate long strings
        if (resultStr.length() > 100) {
            resultStr = resultStr.substring(0, 97) + "...";
        }
        
        return className + ":" + resultStr;
    }
    
    private void logWithLevel(Loggable.LogLevel level, String message) {
        switch (level) {
            case TRACE:
                log.trace(message);
                break;
            case DEBUG:
                log.debug(message);
                break;
            case INFO:
                log.info(message);
                break;
            case WARN:
                log.warn(message);
                break;
            case ERROR:
                log.error(message);
                break;
        }
    }
}
