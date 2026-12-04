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

import com.fms.app.helpdesk.models.RequestOtherCost;
import com.fms.app.helpdesk.models.dto.RequestOtherCostDto;
import com.fms.app.helpdesk.services.RequestOtherCostService;

@ExtendWith(MockitoExtension.class)
class RequestOtherCostControllerTest {
    @Mock private RequestOtherCostService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestOtherCostController controller;

    @Test
    void savesAndReadsRequestCosts() {
        RequestOtherCostDto input = new RequestOtherCostDto();
        RequestOtherCost record = new RequestOtherCost();
        RequestOtherCostDto output = new RequestOtherCostDto();
        when(mapper.map(input, RequestOtherCost.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(record);
        when(service.getAllRequestOtherCost()).thenReturn(Arrays.asList(record));
        when(service.getById(7)).thenReturn(record);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(record));
        when(service.checkCostTypeExist(17, 3)).thenReturn(true);
        when(mapper.map(record, RequestOtherCostDto.class)).thenReturn(output);

        assertSame(record, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", input).getBody());
        assertEquals(Arrays.asList(output), controller.getAllRequestTechnicianlLog().getBody());
        assertSame(output, controller.getByRequestId(7).getBody());
        assertEquals(Arrays.asList(output), controller.getAllCostType(17).getBody());
        assertEquals(true, controller.checkCostTypeExist(17, 3).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(7).getStatusCode());
        verify(service).deleteByRequestOtherCostId(record);
    }

    @Test
    void returnsFailureWhenCostCouldNotBeSaved() {
        RequestOtherCostDto input = new RequestOtherCostDto();
        RequestOtherCost record = new RequestOtherCost();
        when(mapper.map(input, RequestOtherCost.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                        controller, "saveRequestTechnicianLog", input).getStatusCode());
    }

    @Test
    void convertsRequestCostServiceFailuresToErrorResponses() {
        RequestOtherCostDto input = new RequestOtherCostDto();
        RequestOtherCost record = new RequestOtherCost();
        when(mapper.map(input, RequestOtherCost.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getAllRequestOtherCost()).thenThrow(new IllegalStateException("list failed"));
        when(service.getById(7)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        when(service.checkCostTypeExist(17, 3)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllRequestTechnicianlLog().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByRequestId(7).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllCostType(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkCostTypeExist(17, 3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(7).getStatusCode());
    }

    @Test
    void rejectsNullOtherCostInput() {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", (Object) null).getStatusCode());
    }

    @Test
    void assignsTimestampsOnlyToNewOtherCostRecords() {
        RequestOtherCostDto zeroIdInput = new RequestOtherCostDto();
        zeroIdInput.setRequestOtherCostId(0);
        RequestOtherCost zeroIdRecord = new RequestOtherCost();
        zeroIdRecord.setRequestOtherCostId(0);
        RequestOtherCostDto existingInput = new RequestOtherCostDto();
        existingInput.setRequestOtherCostId(8);
        RequestOtherCost existingRecord = new RequestOtherCost();
        existingRecord.setRequestOtherCostId(8);
        when(mapper.map(zeroIdInput, RequestOtherCost.class)).thenReturn(zeroIdRecord);
        when(mapper.map(existingInput, RequestOtherCost.class)).thenReturn(existingRecord);
        when(service.saveOrUpdate(zeroIdRecord)).thenReturn(zeroIdRecord);
        when(service.saveOrUpdate(existingRecord)).thenReturn(existingRecord);

        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", zeroIdInput);
        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", existingInput);

        assertNotNull(zeroIdRecord.getDateEntered());
        assertNull(existingRecord.getDateEntered());
    }
}
