package com.fms.app.helpdesk.models;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.junit.jupiter.api.Test;

public abstract class ModelContractTestSupport {
    protected abstract Class<?> modelType();

    @Test
    void exercisesConstructorsAndBeanProperties() throws Exception {
        Class<?> type = modelType();
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            construct(constructor);
        }

        Object bean = construct(type);
        for (PropertyDescriptor property : Introspector.getBeanInfo(type).getPropertyDescriptors()) {
            Method getter = property.getReadMethod();
            Method setter = property.getWriteMethod();
            if (getter == null || setter == null || Modifier.isStatic(setter.getModifiers())) {
                continue;
            }

            Object expected = sampleValue(property.getPropertyType());
            setter.invoke(bean, expected);
            Object actual = getter.invoke(bean);
            assertTrue(Objects.deepEquals(expected, actual),
                    type.getSimpleName() + "." + property.getName() + " should retain its assigned value");
        }
    }

    private static Object construct(Class<?> type) throws Exception {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Constructor<?> selected = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() < selected.getParameterCount()) {
                selected = constructor;
            }
        }
        return construct(selected);
    }

    private static Object construct(Constructor<?> constructor) throws Exception {
        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = sampleValue(parameterTypes[i]);
        }
        return constructor.newInstance(arguments);
    }

    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "model-test";
        }
        if (type == Integer.class || type == int.class) {
            return 7;
        }
        if (type == Long.class || type == long.class) {
            return 7L;
        }
        if (type == Double.class || type == double.class) {
            return 7.5d;
        }
        if (type == Float.class || type == float.class) {
            return 7.5f;
        }
        if (type == Short.class || type == short.class) {
            return (short) 7;
        }
        if (type == Byte.class || type == byte.class) {
            return (byte) 7;
        }
        if (type == Boolean.class || type == boolean.class) {
            return true;
        }
        if (type == Character.class || type == char.class) {
            return 'm';
        }
        if (Date.class.isAssignableFrom(type)) {
            return type == Date.class ? new Date(123456L) : dateValue(type);
        }
        if (type == LocalDate.class) {
            return LocalDate.of(2024, 1, 2);
        }
        if (type == LocalTime.class) {
            return LocalTime.of(3, 4, 5);
        }
        if (type == LocalDateTime.class) {
            return LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<>();
        }
        return null;
    }

    private static Object dateValue(Class<?> type) {
        if (type == java.sql.Date.class) {
            return new java.sql.Date(123456L);
        }
        if (type == java.sql.Time.class) {
            return new java.sql.Time(123456L);
        }
        if (type == java.sql.Timestamp.class) {
            return new java.sql.Timestamp(123456L);
        }
        return null;
    }
}
