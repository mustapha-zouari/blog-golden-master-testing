package com.example.facadeinterceptor;

public record FacadeCallTrace(
        String className,
        String methodName,
        Object[] parameters,
        Object result,
        String exceptionType,
        String capturedAt) {
}
