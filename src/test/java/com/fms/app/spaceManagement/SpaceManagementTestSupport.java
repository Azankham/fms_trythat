package com.fms.app.spaceManagement;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.modelmapper.ModelMapper;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

public final class SpaceManagementTestSupport {
    private SpaceManagementTestSupport() {
    }

    public static Object[] arguments(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Type[] genericTypes = method.getGenericParameterTypes();
        java.lang.reflect.Parameter[] parameters = method.getParameters();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            String name = parameters[i].isNamePresent() ? parameters[i].getName() : "";
            arguments[i] = argumentValue(parameterTypes[i], genericTypes[i], name, method.getName());
        }
        return arguments;
    }

    public static void injectCollaboratorMocks(Object target) {
        Answer<Object> answer = SpaceManagementTestSupport::dependencyResult;
        injectMocks(target, answer, false);
    }

    public static void injectFailingCollaboratorMocks(Object target) {
        injectMocks(target, invocation -> {
            throw new IllegalStateException("Simulated controller dependency failure");
        }, true);
    }

    private static void injectMocks(Object target, Answer<Object> answer, boolean mockModelMapper) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                Object collaborator = field.getType() == ModelMapper.class && !mockModelMapper
                        ? new ModelMapper()
                        : Mockito.mock(field.getType(), Mockito.withSettings().defaultAnswer(answer));
                try {
                    field.setAccessible(true);
                    field.set(target, collaborator);
                } catch (IllegalAccessException exception) {
                    throw new IllegalStateException("Unable to inject test collaborator " + field.getName(), exception);
                }
            }
        }
    }

    public static boolean hasCollaboratorInvocations(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object collaborator = field.get(target);
                    if (collaborator != null && Mockito.mockingDetails(collaborator).isMock()
                            && !Mockito.mockingDetails(collaborator).getInvocations().isEmpty()) {
                        return true;
                    }
                } catch (IllegalAccessException exception) {
                    throw new IllegalStateException("Unable to inspect test collaborator " + field.getName(),
                            exception);
                }
            }
        }
        return false;
    }

    public static Object newTarget(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create test target " + type.getName(), exception);
        }
    }

    private static Object argumentValue(Class<?> type, Type genericType, String parameterName, String methodName) {
        if (type == Function.class) {
            return Function.identity();
        }
        if (List.class.isAssignableFrom(type) && (methodName.startsWith("converObject")
                || methodName.startsWith("converobject"))) {
            return Arrays.<Object>asList(1, "code", 2, "floor", new BigDecimal("1.5"), 3, "category", 4,
                    "type", "color", "room", "label", "value");
        }
        if (Map.class.isAssignableFrom(type) && methodName.equals("getDtoObject")) {
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("blId", 1);
            values.put("flId", 2);
            values.put("rmId", 3);
            values.put("rmcatId", 4);
            values.put("rmtypeId", 5);
            values.put("divId", 6);
            values.put("depId", 7);
            values.put("svgElementId", "svg");
            values.put("rmArea", new BigDecimal("12.5"));
            values.put("highlightColor", "#123456");
            values.put("rmCode", "R-1");
            values.put("rmCat", "category");
            values.put("rmType", "type");
            return values;
        }
        return value(type, genericType, parameterName, 0);
    }

    private static Object dependencyResult(InvocationOnMock invocation) {
        Method method = invocation.getMethod();
        Class<?> returnType = method.getReturnType();
        if (returnType == void.class) {
            return null;
        }
        if ("save".equals(method.getName()) && invocation.getArguments().length > 0) {
            return invocation.getArgument(0);
        }
        if (Optional.class.isAssignableFrom(returnType)) {
            Type resultType = method.getGenericReturnType();
            if (resultType instanceof ParameterizedType) {
                Type valueType = ((ParameterizedType) resultType).getActualTypeArguments()[0];
                if (valueType instanceof Class<?>) {
                    return Optional.ofNullable(value((Class<?>) valueType, valueType, "repositoryResult", 0));
                }
            }
            return Optional.empty();
        }
        if (method.getName().equals("getResultList")) {
            return Collections.emptyList();
        }
        if (List.class.isAssignableFrom(returnType)) {
            Class<?> elementType = genericElementType(method.getGenericReturnType());
            if (elementType == null) {
                elementType = repositoryEntityType(invocation.getMock().getClass());
            }
            if (elementType == null) {
                return Collections.emptyList();
            }
            Object element = value(elementType, elementType, "", 0);
            return element == null ? Collections.emptyList() : Collections.singletonList(element);
        }
        if (Page.class.isAssignableFrom(returnType)) {
            return new PageImpl<>(pageContent(method.getGenericReturnType()), PageRequest.of(0, 1), 1);
        }
        if (returnType.getName().equals("com.fms.paginator.models.PagedResponse")) {
            return new com.fms.paginator.models.PagedResponse<>(
                    new PageImpl<>(pageContent(method.getGenericReturnType()), PageRequest.of(0, 1), 1));
        }
        if (returnType == Query.class) {
            return Mockito.mock(Query.class, Mockito.withSettings()
                    .defaultAnswer(SpaceManagementTestSupport::dependencyResult));
        }
        if (returnType == Query.class || Query.class.isAssignableFrom(returnType)) {
            return Mockito.mock(returnType, Mockito.withSettings()
                    .defaultAnswer(SpaceManagementTestSupport::dependencyResult));
        }
        return value(returnType, method.getGenericReturnType(), method.getName(), 0);
    }

    private static List<?> pageContent(Type genericType) {
        Class<?> elementType = genericElementType(genericType);
        if (elementType == null) {
            return Collections.emptyList();
        }
        Object element = value(elementType, elementType, "", 0);
        return element == null ? Collections.emptyList() : Collections.singletonList(element);
    }

    private static Class<?> genericElementType(Type genericType) {
        if (genericType instanceof ParameterizedType) {
            Type elementType = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (elementType instanceof Class<?>) {
                return (Class<?>) elementType;
            }
        }
        return null;
    }

    private static Class<?> repositoryEntityType(Class<?> mockType) {
        for (Class<?> contract : mockType.getInterfaces()) {
            String name = contract.getSimpleName();
            if (name.startsWith("I") && name.endsWith("Repository")) {
                name = name.substring(1);
            }
            if (!name.endsWith("Repository")) {
                continue;
            }
            name = name.substring(0, name.length() - "Repository".length());
            try {
                return Class.forName("com.fms.app.spaceManagement.models." + name);
            } catch (ClassNotFoundException ignored) {
                continue;
            }
        }
        return null;
    }

    private static Object value(Class<?> type, Type genericType, String name, int depth) {
        if (type == void.class) {
            return null;
        }
        if (type == String.class) {
            return stringValue(name);
        }
        if (type == String[].class) {
            return new String[] { "id" };
        }
        if (type == Integer.class || type == int.class) {
            if (name.toLowerCase().contains("photo")) {
                return 0;
            }
            return 1;
        }
        if (type == Long.class || type == long.class) {
            return 1L;
        }
        if (type == Double.class || type == double.class) {
            return 1.5d;
        }
        if (type == Float.class || type == float.class) {
            return 1.5f;
        }
        if (type == Short.class || type == short.class) {
            return (short) 1;
        }
        if (type == Byte.class || type == byte.class) {
            return (byte) 1;
        }
        if (type == Boolean.class || type == boolean.class) {
            return true;
        }
        if (type == Character.class || type == char.class) {
            return 's';
        }
        if (type == BigDecimal.class) {
            return new BigDecimal("1.5");
        }
        if (type == BigInteger.class) {
            return BigInteger.ONE;
        }
        if (Date.class.isAssignableFrom(type)) {
            return dateValue(type);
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
        if (type == PageRequest.class) {
            return PageRequest.of(0, 1);
        }
        if (Page.class.isAssignableFrom(type)) {
            return new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 1), 0);
        }
        if (type == Query.class) {
            return Mockito.mock(Query.class, Mockito.withSettings()
                    .defaultAnswer(SpaceManagementTestSupport::dependencyResult));
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (type.isArray()) {
            if (type.getComponentType() == String.class) {
                return new String[] { "id" };
            }
            return Array.newInstance(type.getComponentType(), 0);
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
        if (type.getName().equals("com.fms.paginator.models.PagedResponse")) {
            return new com.fms.paginator.models.PagedResponse<>(
                    new PageImpl<>(pageContent(genericType), PageRequest.of(0, 1), 1));
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (type.getName().startsWith("java.") || type.isInterface() || depth > 4) {
            return null;
        }
        return beanValue(type, depth);
    }

    private static Object beanValue(Class<?> type, int depth) {
        Object bean = construct(type, depth);
        if (bean == null || depth >= 4) {
            return bean;
        }
        try {
            for (PropertyDescriptor property : Introspector.getBeanInfo(type).getPropertyDescriptors()) {
                Method setter = property.getWriteMethod();
                if (setter == null || Modifier.isStatic(setter.getModifiers())) {
                    continue;
                }
                Object value = value(property.getPropertyType(), setter.getGenericParameterTypes()[0],
                        property.getName(), depth + 1);
                if (value != null || property.getPropertyType().isPrimitive()) {
                    setter.invoke(bean, value);
                }
            }
        } catch (ReflectiveOperationException | java.beans.IntrospectionException exception) {
            throw new IllegalStateException("Unable to populate test input " + type.getName(), exception);
        }
        return bean;
    }

    private static Object construct(Class<?> type, int depth) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        if (constructors.length == 0) {
            return null;
        }
        Constructor<?> selected = constructors[0];
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() < selected.getParameterCount()) {
                selected = constructor;
            }
        }
        try {
            selected.setAccessible(true);
            Class<?>[] parameterTypes = selected.getParameterTypes();
            Type[] genericTypes = selected.getGenericParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = value(parameterTypes[i], genericTypes[i], "", depth + 1);
            }
            return selected.newInstance(arguments);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create test input " + type.getName(), exception);
        }
    }

    private static String stringValue(String propertyName) {
        String normalized = propertyName.toLowerCase();
        if (normalized.contains("sortorder")) {
            return "ASC";
        }
        if (normalized.contains("datefrom")) {
            return "2024-01-01";
        }
        if (normalized.contains("dateto")) {
            return "2024-01-07";
        }
        if (normalized.contains("viewby")) {
            return "bl_id";
        }
        if (normalized.contains("parametername")) {
            return "division";
        }
        if (normalized.contains("commonareatype")) {
            return "None";
        }
        return "test";
    }

    private static Object dateValue(Class<?> type) {
        if (type == Date.class) {
            return new Date(123456L);
        }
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
