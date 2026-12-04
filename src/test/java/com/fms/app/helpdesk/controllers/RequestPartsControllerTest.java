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

import com.fms.app.helpdesk.models.Parts;
import com.fms.app.helpdesk.models.RequestParts;
import com.fms.app.helpdesk.models.dto.RequestPartsDto;
import com.fms.app.helpdesk.services.PartsService;
import com.fms.app.helpdesk.services.RequestPartsService;

@ExtendWith(MockitoExtension.class)
class RequestPartsControllerTest {
    @Mock private RequestPartsService service;
    @Mock private PartsService partsService;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestPartsController controller;

    @Test
    void savesPartsAndHandlesReadDeleteAndExistenceOperations() {
        RequestPartsDto input = new RequestPartsDto();
        input.setReducePartQnty(2);
        RequestParts requestPart = new RequestParts();
        requestPart.setPartId(6);
        requestPart.setReqQuantity(2);
        Parts part = new Parts();
        part.setQutOnHand(5);
        RequestPartsDto output = new RequestPartsDto();
        when(mapper.map(input, RequestParts.class)).thenReturn(requestPart);
        when(mapper.map(requestPart, RequestPartsDto.class)).thenReturn(output);
        when(partsService.getByPartId(6)).thenReturn(part);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(requestPart));
        when(service.getById(8)).thenReturn(requestPart);
        when(service.checkIsPartExist(17, 6)).thenReturn(true);

        assertSame(input, controller.saveRequestPart(input).getBody());
        assertEquals(3, part.getQutOnHand());
        assertEquals(Arrays.asList(output), controller.getReqPartsByRequestId(17).getBody());
        assertSame(output, controller.getReqPartById(8).getBody());
        assertEquals(HttpStatus.OK, controller.deleteById(8).getStatusCode());
        assertEquals(true, controller.checkIsPartExist(17, 6).getBody());
        verify(service).saveOrUpdate(requestPart);
        verify(service).deleteById(8);
        verify(partsService, times(2)).saveOrUpdate(part);
    }

    @Test
    void rejectsUnavailableParts() {
        RequestPartsDto input = new RequestPartsDto();
        input.setReducePartQnty(1);
        RequestParts requestPart = new RequestParts();
        requestPart.setPartId(6);
        when(mapper.map(input, RequestParts.class)).thenReturn(requestPart);
        when(partsService.getByPartId(6)).thenReturn(null);

        assertEquals(HttpStatus.OK, controller.saveRequestPart(input).getStatusCode());
        verify(service, never()).saveOrUpdate(requestPart);
    }

    @Test
    void convertsPartAssignmentServiceFailuresToErrorResponses() {
        RequestPartsDto input = new RequestPartsDto();
        input.setReducePartQnty(1);
        RequestParts requestPart = new RequestParts();
        requestPart.setPartId(6);
        when(mapper.map(input, RequestParts.class)).thenReturn(requestPart);
        when(partsService.getByPartId(6)).thenThrow(new IllegalStateException("part lookup failed"));
        when(service.getByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        when(service.getById(8)).thenThrow(new IllegalStateException("assignment lookup failed"));
        when(service.checkIsPartExist(17, 6)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, controller.saveRequestPart(input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getReqPartsByRequestId(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getReqPartById(8).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteById(8).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsPartExist(17, 6).getStatusCode());
    }

    @Test
    void rejectsRequestedQuantityAboveAvailableStock() {
        RequestPartsDto input = new RequestPartsDto();
        input.setReducePartQnty(6);
        RequestParts requestPart = new RequestParts();
        requestPart.setPartId(6);
        Parts part = new Parts();
        part.setQutOnHand(5);
        when(mapper.map(input, RequestParts.class)).thenReturn(requestPart);
        when(partsService.getByPartId(6)).thenReturn(part);

        assertEquals(HttpStatus.OK, controller.saveRequestPart(input).getStatusCode());
        verify(service, never()).saveOrUpdate(requestPart);
    }

    @Test
    void assignsTimestampsOnlyToNewPartAssignments() {
        RequestPartsDto zeroIdInput = new RequestPartsDto();
        zeroIdInput.setRequestPartId(0);
        zeroIdInput.setReducePartQnty(1);
        RequestParts zeroIdRecord = new RequestParts();
        zeroIdRecord.setRequestPartId(0);
        zeroIdRecord.setPartId(6);
        zeroIdRecord.setReqQuantity(1);
        RequestPartsDto existingInput = new RequestPartsDto();
        existingInput.setRequestPartId(7);
        existingInput.setReducePartQnty(1);
        RequestParts existingRecord = new RequestParts();
        existingRecord.setRequestPartId(7);
        existingRecord.setPartId(6);
        existingRecord.setReqQuantity(1);
        Parts part = new Parts();
        part.setQutOnHand(10);
        when(mapper.map(zeroIdInput, RequestParts.class)).thenReturn(zeroIdRecord);
        when(mapper.map(existingInput, RequestParts.class)).thenReturn(existingRecord);
        when(partsService.getByPartId(6)).thenReturn(part);

        assertEquals(HttpStatus.OK, controller.saveRequestPart(zeroIdInput).getStatusCode());
        assertNotNull(zeroIdRecord.getDateAssigned());
        assertEquals(HttpStatus.OK, controller.saveRequestPart(existingInput).getStatusCode());
        assertNull(existingRecord.getDateAssigned());
    }
}
