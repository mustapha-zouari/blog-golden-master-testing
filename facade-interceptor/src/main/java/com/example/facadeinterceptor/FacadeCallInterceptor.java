package com.example.facadeinterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Interceptor
@CaptureFacadeCall
@Priority(Interceptor.Priority.APPLICATION)
public class FacadeCallInterceptor {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Path traceDirectory = Path.of(System.getProperty("java.io.tmpdir"), "facade-call-traces").normalize();

    @AroundInvoke
    public Object capture(final InvocationContext context) throws Exception {
        final var startedAt = Instant.now();
        Object result = null;
        Throwable failure = null;

        try {
            result = context.proceed();
            return result;
        } catch (final Throwable throwable) {
            failure = throwable;
            throw throwable;
        } finally {
            Files.createDirectories(traceDirectory);

            final var trace = new FacadeCallTrace(
                    context.getTarget().getClass().getName(),
                    context.getMethod().getName(),
                    context.getParameters(),
                    result,
                    failure == null ? null : failure.getClass().getName(),
                    DateTimeFormatter.ISO_INSTANT.format(startedAt));

            final var traceFile = traceDirectory.resolve(UUID.randomUUID() + ".json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(traceFile.toFile(), trace);
        }
    }
}
