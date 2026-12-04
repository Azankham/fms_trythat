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

import com.fms.app.helpdesk.models.RequestTrades;
import com.fms.app.helpdesk.models.dto.RequestTradesDto;
import com.fms.app.helpdesk.services.RequestTradesServices;

@ExtendWith(MockitoExtension.class)
class RequestTradesControllerTest {
    @Mock private RequestTradesServices service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestTradesController controller;

    @Test
    void savesReadsDeletesAndChecksRequestTrades() {
        RequestTradesDto input = new RequestTradesDto();
        RequestTrades record = new RequestTrades();
        RequestTradesDto output = new RequestTradesDto();
        when(mapper.map(input, RequestTrades.class)).thenReturn(record);
        when(mapper.map(record, RequestTradesDto.class)).thenReturn(output);
        when(service.getById(3)).thenReturn(record);
        when(service.getAllByRequestId(17)).thenReturn(Arrays.asList(record));
        when(service.checkTradeExists(17, 5)).thenReturn(true);

        assertSame(record, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTrades", input).getBody());
        assertSame(output, controller.getByRequestTradeId(3).getBody());
        assertEquals(Arrays.asList(output), controller.getByAllByRequestId(17).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTradeId(3).getStatusCode());
        assertEquals(true, controller.checkIsTradeExists(17, 5).getBody());
        verify(service).saveOrUpdate(record);
        verify(service).deleteById(3);
    }

    @Test
    void convertsRequestTradeServiceFailuresToErrorResponses() {
        RequestTradesDto input = new RequestTradesDto();
        when(mapper.map(input, RequestTrades.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getById(3)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getAllByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteById(3);
        when(service.checkTradeExists(17, 5)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTrades", input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByRequestTradeId(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByAllByRequestId(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTradeId(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsTradeExists(17, 5).getStatusCode());
    }

    @Test
    void preservesAssignmentTimestampsForExistingTrades() {
        RequestTradesDto input = new RequestTradesDto();
        RequestTrades record = new RequestTrades();
        record.setRequestTradeId(12);
        when(mapper.map(input, RequestTrades.class)).thenReturn(record);

        assertSame(record, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTrades", input).getBody());
        assertNull(record.getDateAssign());
        assertNull(record.getTimeAssign());
        verify(service).saveOrUpdate(record);
    }

    @Test
    void assignsTimestampsWhenTradeIdIsZero() {
        RequestTradesDto input = new RequestTradesDto();
        RequestTrades record = new RequestTrades();
        record.setRequestTradeId(0);
        when(mapper.map(input, RequestTrades.class)).thenReturn(record);

        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTrades", input);

        assertNotNull(record.getDateAssign());
        assertNotNull(record.getTimeAssign());
    }
}
