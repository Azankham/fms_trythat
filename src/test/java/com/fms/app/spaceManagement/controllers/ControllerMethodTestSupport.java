package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fms.app.spaceManagement.SpaceManagementTestSupport;
import com.fms.app.utils.ResponseUtil;

public abstract class ControllerMethodTestSupport {
    protected abstract Class<?> controllerType();

    @TestFactory
    Stream<DynamicTest> exercisesEachDeclaredMethod() {
        return Arrays.stream(controllerType().getDeclaredMethods())
                .filter(method -> !method.isSynthetic() && !method.isBridge())
                .map(method -> DynamicTest.dynamicTest(method.getName(), () -> exercise(method)));
    }

    @TestFactory
    Stream<DynamicTest> handlesDependencyFailuresForEndpoints() {
        return Arrays.stream(controllerType().getDeclaredMethods())
                .filter(method -> !method.isSynthetic() && !method.isBridge())
                .filter(this::isRequestHandler)
                .map(method -> DynamicTest.dynamicTest(method.getName() + " handles dependency failure",
                        () -> exerciseDependencyFailure(method)));
    }

    private boolean isRequestHandler(Method method) {
        return method.isAnnotationPresent(RequestMapping.class)
                || Arrays.stream(method.getAnnotations())
                        .anyMatch(annotation -> annotation.annotationType().getSimpleName().endsWith("Mapping"));
    }

    private void exerciseDependencyFailure(Method method) throws Exception {
        Object controller = SpaceManagementTestSupport.newTarget(controllerType());
        SpaceManagementTestSupport.injectFailingCollaboratorMocks(controller);
        method.setAccessible(true);
        Object receiver = Modifier.isStatic(method.getModifiers()) ? null : controller;
        Object result;
        try {
            result = method.invoke(receiver, SpaceManagementTestSupport.arguments(method));
        } catch (InvocationTargetException exception) {
            assertTrue(exception.getCause() instanceof IllegalStateException,
                    method.getName() + " should propagate the dependency failure");
            return;
        }

        if (result instanceof ResponseEntity<?>) {
            ResponseEntity<?> response = (ResponseEntity<?>) result;
            assertEquals(HttpStatus.OK, response.getStatusCode());
            if (SpaceManagementTestSupport.hasCollaboratorInvocations(controller)) {
                assertTrue(response.getBody() instanceof ResponseUtil,
                        method.getName() + " should return an error response when a dependency fails");
                assertEquals(HttpStatus.CONFLICT.value(), ((ResponseUtil<?>) response.getBody()).getCode());
            }
        } else if (method.getReturnType() != void.class && result == null) {
            assertEquals("getRmcatById", method.getName(),
                    method.getName() + " should return null only when its service failure is caught");
        } else if (method.getReturnType() != void.class) {
            assertNotNull(result, method.getName() + " should return a value after a dependency failure");
        }
    }

    private void exercise(Method method) throws Exception {
        Object controller = SpaceManagementTestSupport.newTarget(controllerType());
        SpaceManagementTestSupport.injectCollaboratorMocks(controller);
        method.setAccessible(true);
        Object receiver = Modifier.isStatic(method.getModifiers()) ? null : controller;
        Object result;
        try {
            result = method.invoke(receiver, SpaceManagementTestSupport.arguments(method));
        } catch (InvocationTargetException exception) {
            fail(method.getName() + " should complete for generated test inputs", exception.getCause());
            return;
        }
        if (method.getReturnType() != void.class && !Modifier.isStatic(method.getModifiers())) {
            assertNotNull(result, method.getName() + " should return a value");
        }
        if (result instanceof ResponseEntity<?>) {
            assertEquals(HttpStatus.OK, ((ResponseEntity<?>) result).getStatusCode());
        }
        if (method.getReturnType() == void.class && !Modifier.isStatic(method.getModifiers())) {
            assertTrue(SpaceManagementTestSupport.hasCollaboratorInvocations(controller),
                    method.getName() + " should call its controller dependency");
        }
        if (result instanceof Predicate<?>) {
            @SuppressWarnings("unchecked")
            Predicate<Object> predicate = (Predicate<Object>) result;
            assertTrue(predicate.test("first"));
            assertFalse(predicate.test("first"));
        }
    }

}
