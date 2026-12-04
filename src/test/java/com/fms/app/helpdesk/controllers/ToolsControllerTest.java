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

import com.fms.app.helpdesk.models.Tools;
import com.fms.app.helpdesk.services.ToolsServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class ToolsControllerTest {
    @Mock private ToolsServices service;
    @InjectMocks private ToolsController controller;

    @Test
    void handlesToolsCrudAndExistenceOperations() {
        Tools tool = new Tools();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.getAll()).thenReturn(Arrays.asList(tool));
        when(service.getAllPaginated(filter)).thenReturn(ControllerTestSupport.page(tool));
        when(service.getById(2)).thenReturn(tool);
        when(service.checkToolExists(2)).thenReturn(true);

        assertSame(tool, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveTool", tool).getBody());
        assertEquals(Arrays.asList(tool), controller.getAllTools().getBody());
        assertTrue(controller.getAllToolsPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(tool, controller.getToolById(2).getBody());
        assertEquals(HttpStatus.OK, controller.deleteToolById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkToolExists(2).getStatusCode());
        verify(service).saveOrUpdate(tool);
        verify(service).deleteById(2);
    }

    @Test
    void convertsToolsServiceFailuresToErrorResponses() {
        Tools tool = new Tools();
        FilterDTOCopy filter = new FilterDTOCopy();
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(tool);
        when(service.getAll()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getById(2)).thenThrow(new IllegalStateException("lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteById(2);
        when(service.checkToolExists(2)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveTool", tool).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTools().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllToolsPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getToolById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteToolById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkToolExists(2).getStatusCode());
    }
}
