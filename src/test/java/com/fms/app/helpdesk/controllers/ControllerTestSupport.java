package com.fms.app.helpdesk.controllers;

import java.util.Collections;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.paginator.models.PagedResponse;

final class ControllerTestSupport {
    private ControllerTestSupport() {
    }

    static <T> PagedResponse<T> page(T content) {
        Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());
        return new PagedResponse<>(new PageImpl<>(Collections.singletonList(content), pageable, 1));
    }

    static <T> T invoke(Object target, String methodName, Object... args) {
        return ReflectionTestUtils.invokeMethod(target, methodName, args);
    }
}
