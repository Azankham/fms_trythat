package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.spaceManagement.models.Rmcat;
import com.fms.app.spaceManagement.models.dto.RmcatFilterInputDTO;
import com.fms.app.spaceManagement.services.RmcatService;

class RmcatControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return RmcatController.class;
    }

    @Test
    void roomCategoryListFiltersOnlyForPositiveCategoryId() {
        RmcatController controller = new RmcatController();
        RmcatService service = mock(RmcatService.class);
        ReflectionTestUtils.setField(controller, "rmcatService", service);
        ReflectionTestUtils.setField(controller, "mapper", new ModelMapper());
        Rmcat first = new Rmcat();
        first.setRmcatId(1);
        Rmcat second = new Rmcat();
        second.setRmcatId(2);
        when(service.getAllRmcat()).thenReturn(Arrays.asList(first, second));

        RmcatFilterInputDTO noFilter = new RmcatFilterInputDTO();
        RmcatFilterInputDTO zeroFilter = new RmcatFilterInputDTO();
        zeroFilter.setRmcatId(0);
        RmcatFilterInputDTO matchingFilter = new RmcatFilterInputDTO();
        matchingFilter.setRmcatId(1);

        assertEquals(2, listBody(controller, noFilter).size());
        assertEquals(2, listBody(controller, zeroFilter).size());
        assertEquals(1, listBody(controller, matchingFilter).size());
    }

    private List<?> listBody(RmcatController controller, RmcatFilterInputDTO filter) {
        ResponseEntity<?> response = ReflectionTestUtils.invokeMethod(controller, "getAll", filter);
        return (List<?>) response.getBody();
    }
}
