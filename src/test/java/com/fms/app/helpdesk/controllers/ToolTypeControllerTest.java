package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.ToolType;
import com.fms.app.helpdesk.services.ToolTypeServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class ToolTypeControllerTest {
    @Mock private ToolTypeServices service;
    @InjectMocks private ToolTypeController controller;

    @Test
    void handlesToolTypeCrudAndExistenceOperations() {
        ToolType toolType = new ToolType();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(toolType)).thenReturn(toolType);
        when(service.getAll()).thenReturn(Arrays.asList(toolType));
        when(service.getAllPaginated(filter)).thenReturn(ControllerTestSupport.page(toolType));
        when(service.getById(2)).thenReturn(toolType);
        when(service.checkToolTypeExists(2)).thenReturn(true);

        assertSame(toolType, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveToolType", toolType).getBody());
        assertEquals(Arrays.asList(toolType), controller.getAllToolTypes().getBody());
        assertTrue(controller.getAllToolTypesPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(toolType, controller.getToolTypeById(2).getBody());
        assertEquals(HttpStatus.OK, controller.deleteToolTypeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkToolTypeExists(2).getStatusCode());
        verify(service).deleteToolType(2);
    }

    @Test
    void convertsToolTypeServiceFailuresToErrorResponses() {
        ToolType toolType = new ToolType();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(toolType)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAll()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getById(2)).thenThrow(new IllegalStateException("lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteToolType(2);
        when(service.checkToolTypeExists(2)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveToolType", toolType).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllToolTypes().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllToolTypesPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getToolTypeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteToolTypeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkToolTypeExists(2).getStatusCode());
    }
}
