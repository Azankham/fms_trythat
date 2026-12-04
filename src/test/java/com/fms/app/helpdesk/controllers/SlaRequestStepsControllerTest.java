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

import com.fms.app.helpdesk.models.SlaRequestSteps;
import com.fms.app.helpdesk.services.SlaRequestStepsServices;

@ExtendWith(MockitoExtension.class)
class SlaRequestStepsControllerTest {
    @Mock private SlaRequestStepsServices service;
    @InjectMocks private SlaRequestStepsController controller;

    @Test
    void savesUniqueStepsAndRejectsDuplicates() {
        SlaRequestSteps step = new SlaRequestSteps();
        when(service.checkIsExist(step)).thenReturn(false);
        when(service.saveOrUpdate(step)).thenReturn(step);
        when(service.getAllBySlaResponseParamId(3)).thenReturn(Arrays.asList(step));

        assertSame(step, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveslaRequestStep", step).getBody());
        when(service.checkIsExist(step)).thenReturn(true);
        assertEquals(HttpStatus.PARTIAL_CONTENT, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveslaRequestStep", step).getStatusCode());
        assertEquals(Arrays.asList(step), controller.getAll(3).getBody());
        assertEquals(HttpStatus.OK, controller.deleteById(8).getStatusCode());
        verify(service).delete(8);
    }

    @Test
    void convertsSlaStepServiceFailuresToErrorResponses() {
        SlaRequestSteps step = new SlaRequestSteps();
        when(service.checkIsExist(step)).thenReturn(false);
        when(service.saveOrUpdate(step)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAllBySlaResponseParamId(3)).thenThrow(new IllegalStateException("list failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).delete(8);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveslaRequestStep", step).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAll(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteById(8).getStatusCode());
    }
}
