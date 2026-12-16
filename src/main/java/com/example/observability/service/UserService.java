package com.example.observability.service;

import com.example.observability.dto.UserRequest;
import com.example.observability.dto.UserResponse;
import com.example.observability.entity.User;
import com.example.observability.exception.DuplicateEmailException;
import com.example.observability.exception.UserNotFoundException;
import com.example.observability.repository.UserRepository;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Function;

/**
 * Service layer that contains business logic for User operations.
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final AttributeKey<String> OPERATION_KEY = AttributeKey.stringKey("operation");
    private static final AttributeKey<String> STATUS_KEY = AttributeKey.stringKey("status");

    private final UserRepository userRepository;
    private final Tracer tracer;
    private final LongCounter operationCounter;
    private final DoubleHistogram operationDuration;

    public UserService(UserRepository userRepository, Tracer tracer, Meter meter) {
        this.userRepository = userRepository;
        this.tracer = tracer;
        this.operationCounter = meter.counterBuilder("users.operation.count")
                .setDescription("Count of user operations")
                .setUnit("{operation}")
                .build();
        this.operationDuration = meter.histogramBuilder("users.operation.duration")
                .setDescription("Duration of user operations")
                .setUnit("s")
                .build();
    }

    /**
     * Create a new user.
     *
     * This is the primary manual-instrumentation target for the assignment.
     * Candidates should add a manual span around this method when implementing
     * observability.
     *
     * @param request request containing name and email
     * @return created user response
     */
    @Transactional
    public UserResponse createUser(UserRequest request) {
        return executeMonitored("create", null, true, span -> {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateEmailException("Email already exists: " + request.getEmail());
            }

            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());

            User saved = userRepository.save(user);
            if (saved.getId() != null) {
                span.setAttribute("user.id", saved.getId());
            }
            return toResponse(saved);
        });
    }

    /**
     * Retrieve a user by id.
     *
     * This endpoint is a primary target for automatic instrumentation verification —
     * candidates should run the application with their chosen instrumentation tooling
     * to verify that HTTP, controller and JDBC/framework-level spans are generated automatically.
     *
     * @param id user id
     * @return user response
     */
    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        // TODO: Auto-instrumentation verification target
        // - Configure OpenTelemetry Java Agent externally to verify automatic spans
        // - Do NOT create duplicate manual HTTP spans for this endpoint in the skeleton
        return executeMonitored("get", id, false, span -> {
            User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
            return toResponse(user);
        });
    }

    /**
     * Delete a user by id.
     *
     * This operation is intended to demonstrate coexistence of automatic and
     * manual instrumentation: framework-level tooling may produce the top-level HTTP span
     * while the candidate can add a business-level span around the delete operation.
     *
     * @param id user id
     */
    @Transactional
    public void deleteUser(Long id) {
        executeMonitored("delete", id, true, span -> {
            User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
            userRepository.delete(user);
            return null;
        });
    }

    private <T> T executeMonitored(String operation, Long userId, boolean traced, Function<Span, T> action) {
        long startNanos = System.nanoTime();
        String status = "success";
        Span span = null;
        Scope scope = null;

        if (traced) {
            SpanBuilder spanBuilder = tracer.spanBuilder(operation + "-user")
                    .setAttribute("operation.name", operation + "-user");
            if (userId != null) {
                spanBuilder.setAttribute("user.id", userId);
            }
            span = spanBuilder.startSpan();
            scope = span.makeCurrent();
        }

        try {
            // Logging Started
            if (userId != null) {
                log.info("Operation started: operation=" + operation + " user.id=" + userId);
            } else {
                log.info("Operation started: operation=" + operation);
            }
            T result = action.apply(span);
            Long resolvedUserId = userId;
            if (resolvedUserId == null && result instanceof UserResponse response) {
                resolvedUserId = response.getId();
            }
            // Logging Completed
            if (userId != null) {
                log.info("Operation success: operation=" + operation + " user.id=" + userId);
            } else {
                log.info("Operation success: operation=" + operation);
            }
            return result;
        } catch (RuntimeException | Error ex) {
            status = "error";
            // Logging
            if (userId != null) {
                log.error("Operation failed: operation:" + operation + " user.id=" + userId + " error:" + ex.getMessage());
            } else {
                log.error("Operation failed: operation:" + operation + " error:" + ex.getMessage());
            }

            if (span != null) {
                span.recordException(ex);
                span.setStatus(StatusCode.ERROR, ex.getMessage());
            }
            throw ex;
        } finally {
            if (scope != null) {
                scope.close();
            }
            if (span != null) {
                span.end();
            }
            double durationSeconds = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            Attributes attributes = Attributes.of(OPERATION_KEY, operation, STATUS_KEY, status);
            operationCounter.add(1, attributes);
            operationDuration.record(durationSeconds, attributes);
        }
    }

    /**
     * Map entity to response DTO.
     */
    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
