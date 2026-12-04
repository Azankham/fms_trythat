package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.SlaResponseParameters;
import com.fms.app.helpdesk.services.SlaResponseParametersServices;

@ExtendWith(MockitoExtension.class)
class SlaResponseParametersControllerTest {
    @Mock private SlaResponseParametersServices service;
    @InjectMocks private SlaResponseParametersController controller;

    @Test
    void handlesSlaResponseOperationsAndPriorityUpdates() {
        SlaResponseParameters response = new SlaResponseParameters();
        response.setSlaResponseParametersId(4);
        SlaResponseParameters noId = new SlaResponseParameters();
        noId.setSlaResponseParametersId(0);
        when(service.getAll()).thenReturn(Arrays.asList(response));
        when(service.getById(4)).thenReturn(response);
        when(service.getPriorities("High")).thenReturn(Arrays.asList("High"));
        when(service.getAllSlaResponseParametersBySlaRequestId(3)).thenReturn(Arrays.asList(response));

        assertSame(response, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaResponseParameter", response).getBody());
        verify(service).checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);
        assertEquals(Arrays.asList(response), controller.getAllslaResponseParameters().getBody());
        assertSame(response, controller.getToolById(4).getBody());
        assertEquals(Arrays.asList("High"), controller.getPriorityBySearch("High").getBody());
        assertEquals(Arrays.asList(response), controller.getAllSlaResponseParametersBySlaRequestId(3).getBody());
        assertEquals(Arrays.asList(response, noId), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "updateAllPriorities", Arrays.asList(response, noId)).getBody());
        assertEquals(Collections.emptyList(), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "updateAllPriorities", Collections.emptyList()).getBody());
        verify(service, times(2)).saveOrUpdate(response);
        verify(service).saveOrUpdate(noId);
    }

    @Test
    void skipsAutomaticCleanupWhenResponseHasNoPersistedId() {
        SlaResponseParameters response = new SlaResponseParameters();
        response.setSlaResponseParametersId(0);

        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaResponseParameter", response);

        verify(service).saveOrUpdate(response);
        verify(service, never()).checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);
    }

    @Test
    void convertsSlaResponseServiceFailuresToErrorResponses() {
        SlaResponseParameters response = new SlaResponseParameters();
        List<SlaResponseParameters> priorities = Arrays.asList(response);
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(response);
        when(service.getAll()).thenThrow(new IllegalStateException("list failed"));
        when(service.getById(4)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getPriorities("High")).thenThrow(new IllegalStateException("search failed"));
        when(service.getAllSlaResponseParametersBySlaRequestId(3))
                .thenThrow(new IllegalStateException("request lookup failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaResponseParameter", response).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllslaResponseParameters().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getToolById(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getPriorityBySearch("High").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllSlaResponseParametersBySlaRequestId(3).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "updateAllPriorities", priorities).getStatusCode());
    }
}
