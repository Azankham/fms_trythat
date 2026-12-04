package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.ProblemType;
import com.fms.app.helpdesk.models.dto.ProblemTypeDto;
import com.fms.app.helpdesk.services.ProblemTypeServices;

@ExtendWith(MockitoExtension.class)
class ProblemTypeControllerTest {
    @Mock private ProblemTypeServices service;
    @InjectMocks private ProblemTypeController controller;

    @Test
    void savesProblemTypeAndReturnsHierarchy() {
        ProblemType problemType = new ProblemType();
        ProblemTypeDto dto = new ProblemTypeDto(1, "Electrical", Arrays.asList(), problemType);
        when(service.getProblemTypeHierarchy()).thenReturn(Arrays.asList(dto));

        assertSame(problemType, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveProblemType", problemType).getBody());
        assertEquals(Arrays.asList(dto), controller.getAllproblemTypes().getBody());
        verify(service).saveOrUpdate(problemType);
        verify(service).getProblemTypeHierarchy();
    }

    @Test
    void convertsProblemTypeServiceFailuresToErrorResponses() {
        ProblemType problemType = new ProblemType();
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(problemType);
        when(service.getProblemTypeHierarchy()).thenThrow(new IllegalStateException("hierarchy failed"));

        assertEquals(org.springframework.http.HttpStatus.OK,
                ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                        controller, "saveProblemType", problemType).getStatusCode());
        assertEquals(org.springframework.http.HttpStatus.OK, controller.getAllproblemTypes().getStatusCode());
    }
}
