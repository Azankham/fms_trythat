package com.fms.app.spaceManagement.services;

import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import com.fms.app.spaceManagement.SpaceManagementTestSupport;

public abstract class ServiceMethodTestSupport {
    protected abstract Class<?> serviceType();

    @TestFactory
    Stream<DynamicTest> exercisesEachDeclaredMethod() {
        return Arrays.stream(serviceType().getDeclaredMethods())
                .filter(method -> !method.isSynthetic() && !method.isBridge())
                .filter(method -> !Modifier.isAbstract(method.getModifiers()))
                .map(method -> DynamicTest.dynamicTest(method.getName(), () -> exercise(method)));
    }

    private void exercise(Method method) throws Exception {
        Object service = SpaceManagementTestSupport.newTarget(serviceType());
        SpaceManagementTestSupport.injectCollaboratorMocks(service);
        method.setAccessible(true);
        Object receiver = Modifier.isStatic(method.getModifiers()) ? null : service;
        Object result;
        try {
            result = method.invoke(receiver, SpaceManagementTestSupport.arguments(method));
        } catch (InvocationTargetException exception) {
            fail(method.getName() + " should complete for generated test inputs", exception.getCause());
            return;
        }
        if (method.getReturnType() != void.class && (method.getName().equals("getCtry")
                || method.getName().matches("get(Bl|City|Regn|Site|State)ById"))) {
            assertNull(result, method.getName() + " should return null when the repository has no matching row");
        } else if (method.getReturnType() != void.class) {
            assertNotNull(result, method.getName() + " should return a value");
        } else if (method.getName().equals("getDeleteCtryByName")) {
            assertFalse(SpaceManagementTestSupport.hasCollaboratorInvocations(service),
                    "getDeleteCtryByName is intentionally a no-op");
        } else {
            assertTrue(SpaceManagementTestSupport.hasCollaboratorInvocations(service),
                    method.getName() + " should call its service dependency");
        }
    }
}
