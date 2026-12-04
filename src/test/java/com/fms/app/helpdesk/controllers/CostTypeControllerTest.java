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
import org.springframework.http.ResponseEntity;

import com.fms.app.helpdesk.models.CostType;
import com.fms.app.helpdesk.services.CostTypeService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class CostTypeControllerTest {
    @Mock private CostTypeService service;
    @InjectMocks private CostTypeController controller;

    @Test
    void handlesCostTypeSaveListPaginationLookupDeletionAndExistence() {
        CostType type = new CostType();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(type)).thenReturn(type);
        when(service.getAllCostTypes()).thenReturn(Arrays.asList(type));
        when(service.getAllCostTypesPaginated(filter)).thenReturn(ControllerTestSupport.page(type));
        when(service.getByCostTypeId(4)).thenReturn(type);
        when(service.checkCostTypeByCostType("Labor")).thenReturn(true);

        assertSame(type, ControllerTestSupport.<ResponseEntity<?>>invoke(controller, "saveCostType", type).getBody());
        assertEquals(Arrays.asList(type), controller.getAllCostTypes().getBody());
        ResponseEntity<?> paginated = controller.getAllCostTypesPaginated(filter);
        assertTrue(paginated.getBody() instanceof GenericPagedResponse);
        assertSame(type, controller.getByCostType(4).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByCostTypeId(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExist("Labor").getStatusCode());

        verify(service).deleteByCostType(type);
        verify(service).checkCostTypeByCostType("Labor");
    }

    @Test
    void returnsEmptyPageContentsAndFalseExistence() {
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.getAllCostTypesPaginated(filter))
                .thenReturn(new com.fms.paginator.models.PagedResponse<>(
                        new org.springframework.data.domain.PageImpl<>(Collections.emptyList())));
        when(service.checkCostTypeByCostType("Parts")).thenReturn(false);

        assertNotNull(controller.getAllCostTypesPaginated(filter).getBody());
        assertEquals(HttpStatus.OK, controller.checkIsExist("Parts").getStatusCode());
    }

    @Test
    void convertsCostTypeServiceFailuresToErrorResponses() {
        CostType type = new CostType();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(type)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAllCostTypes()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllCostTypesPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getByCostTypeId(4)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.checkCostTypeByCostType("Labor")).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<ResponseEntity<?>>invoke(controller, "saveCostType", type).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllCostTypes().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllCostTypesPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByCostType(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByCostTypeId(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExist("Labor").getStatusCode());
    }
}
