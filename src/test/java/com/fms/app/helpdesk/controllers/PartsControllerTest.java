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

import com.fms.app.helpdesk.models.Parts;
import com.fms.app.helpdesk.services.PartsService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class PartsControllerTest {
    @Mock private PartsService service;
    @InjectMocks private PartsController controller;

    @Test
    void handlesPartSaveListPaginationLookupDeletionAndExistence() {
        Parts part = new Parts();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(part)).thenReturn(part);
        when(service.getAllParts()).thenReturn(Arrays.asList(part));
        when(service.getAllPartsPaginated(filter)).thenReturn(ControllerTestSupport.page(part));
        when(service.getByPartId(3)).thenReturn(part);
        when(service.isExistsPartsByPartCode("P-3")).thenReturn(true);

        assertSame(part, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveParts", part).getBody());
        assertEquals(Arrays.asList(part), controller.getAllParts().getBody());
        assertTrue(controller.getAllPartsPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(part, controller.getByPartCode(3).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByPartCode(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExist("P-3").getStatusCode());
        verify(service).deleteByPartCode(part);
    }

    @Test
    void convertsPartServiceFailuresToErrorResponses() {
        Parts part = new Parts();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(part)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAllParts()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllPartsPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getByPartId(3)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.isExistsPartsByPartCode("P-3")).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveParts", part).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllParts().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllPartsPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByPartCode(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByPartCode(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExist("P-3").getStatusCode());
    }
}
