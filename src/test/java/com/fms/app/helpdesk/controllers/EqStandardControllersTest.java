package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.EqStandard;
import com.fms.app.helpdesk.models.dto.EqStdFilterDTO;
import com.fms.app.helpdesk.services.EqStandardServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class EqStandardControllersTest {
    @Mock private EqStandardServices service;
    @InjectMocks private EqStandardControllers controller;

    @Test
    void handlesEquipmentStandardEndpointsAndOptionalFilter() {
        EqStandard standard = new EqStandard();
        standard.setEqStd("HVAC");
        FilterDTOCopy pageFilter = new FilterDTOCopy();
        when(service.getAllEqStandards()).thenReturn(Arrays.asList(standard));
        when(service.getAllEqStandardsPaginated(pageFilter)).thenReturn(ControllerTestSupport.page(standard));
        when(service.saveOrUpdate(standard)).thenReturn(standard);
        when(service.getEqStandardById(3)).thenReturn(standard);
        when(service.getEqStandardByEqstd("HVAC")).thenReturn(Arrays.asList(standard));
        when(service.checkEqStandardExists(3)).thenReturn(true);

        assertEquals(Arrays.asList(standard), controller.getAllEqStandards().getBody());
        assertTrue(controller.getAllEqStandardsPaginated(pageFilter).getBody() instanceof GenericPagedResponse);
        assertSame(standard, controller.saveEqStandard(standard).getBody());
        assertSame(standard, controller.getEqStandardById(3).getBody());
        assertEquals(Arrays.asList(standard), controller.getEqStandardByEqstd("HVAC").getBody());
        assertEquals(HttpStatus.OK, controller.checkEqStandardExists(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByEqStd(3).getStatusCode());

        EqStdFilterDTO blank = new EqStdFilterDTO();
        assertEquals(Arrays.asList(standard), controller.getAllEquipments(blank).getBody());
        EqStdFilterDTO filter = new EqStdFilterDTO();
        filter.setEqStd("HVAC");
        assertEquals(Arrays.asList(standard), controller.getAllEquipments(filter).getBody());
        EqStdFilterDTO oneCharacterFilter = new EqStdFilterDTO();
        oneCharacterFilter.setEqStd("H");
        assertEquals(Arrays.asList(standard), controller.getAllEquipments(oneCharacterFilter).getBody());
        verify(service).deleteEqStandard(standard);
    }

    @Test
    void filtersOutNonmatchingStandards() {
        EqStandard standard = new EqStandard();
        standard.setEqStd("Electrical");
        when(service.getAllEqStandards()).thenReturn(Arrays.asList(standard));
        EqStdFilterDTO filter = new EqStdFilterDTO();
        filter.setEqStd("HVAC");

        assertEquals(Collections.emptyList(), controller.getAllEquipments(filter).getBody());
    }

    @Test
    void convertsEquipmentStandardServiceFailuresToErrorResponses() {
        EqStandard standard = new EqStandard();
        FilterDTOCopy pageFilter = new FilterDTOCopy();
        EqStdFilterDTO filter = new EqStdFilterDTO();
        when(service.getAllEqStandards()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllEqStandardsPaginated(pageFilter)).thenThrow(new IllegalStateException("page failed"));
        when(service.saveOrUpdate(standard)).thenThrow(new IllegalStateException("save failed"));
        when(service.getEqStandardById(3)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getEqStandardByEqstd("HVAC")).thenThrow(new IllegalStateException("search failed"));
        when(service.checkEqStandardExists(3)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, controller.getAllEqStandards().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllEqStandardsPaginated(pageFilter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.saveEqStandard(standard).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getEqStandardById(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getEqStandardByEqstd("HVAC").getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkEqStandardExists(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByEqStd(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllEquipments(filter).getStatusCode());
    }
}
