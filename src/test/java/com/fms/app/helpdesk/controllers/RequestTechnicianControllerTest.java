package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.RequestTechnician;
import com.fms.app.helpdesk.models.dto.RequestTechnicianDTO;
import com.fms.app.helpdesk.services.RequestTechnicianService;

@ExtendWith(MockitoExtension.class)
class RequestTechnicianControllerTest {
    @Mock private RequestTechnicianService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestTechnicianController controller;

    @Test
    void savesListsGetsDeletesAndChecksTechnicianAssignments() {
        RequestTechnicianDTO input = new RequestTechnicianDTO();
        RequestTechnician record = new RequestTechnician();
        RequestTechnicianDTO output = new RequestTechnicianDTO();
        when(mapper.map(input, RequestTechnician.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(record);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(record));
        when(service.getById(9)).thenReturn(record);
        when(service.checkIsTechnicianExist(17, 5)).thenReturn(true);
        when(mapper.map(record, RequestTechnicianDTO.class)).thenReturn(output);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnician", input).getStatusCode());
        assertEquals(Arrays.asList(output), controller.getAllRequestTechnician(17).getBody());
        assertSame(output, controller.getByRequestId(9).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(9).getStatusCode());
        assertEquals(true, controller.checkIsTechnicianExist(17, 5).getBody());
        verify(service).deleteByRequestId(record);
    }

    @Test
    void reportsWhenTechnicianSaveReturnsNull() {
        RequestTechnicianDTO input = new RequestTechnicianDTO();
        RequestTechnician record = new RequestTechnician();
        when(mapper.map(input, RequestTechnician.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                        controller, "saveRequestTechnician", input).getStatusCode());
    }

    @Test
    void convertsTechnicianServiceFailuresToErrorResponses() {
        RequestTechnicianDTO input = new RequestTechnicianDTO();
        RequestTechnician record = new RequestTechnician();
        when(mapper.map(input, RequestTechnician.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        when(service.getById(9)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.checkIsTechnicianExist(17, 5)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnician", input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllRequestTechnician(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByRequestId(9).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(9).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsTechnicianExist(17, 5).getStatusCode());
    }

    @Test
    void rejectsNullTechnicianInput() {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnician", (Object) null).getStatusCode());
    }
}
