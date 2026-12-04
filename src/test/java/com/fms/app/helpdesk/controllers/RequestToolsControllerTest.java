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

import com.fms.app.helpdesk.models.RequestTools;
import com.fms.app.helpdesk.models.dto.RequestToolsDto;
import com.fms.app.helpdesk.services.RequestToolsService;

@ExtendWith(MockitoExtension.class)
class RequestToolsControllerTest {
    @Mock private RequestToolsService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestToolsController controller;

    @Test
    void savesReadsDeletesAndChecksRequestTools() {
        RequestToolsDto input = new RequestToolsDto();
        RequestTools record = new RequestTools();
        RequestToolsDto output = new RequestToolsDto();
        when(mapper.map(input, RequestTools.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(record);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(record));
        when(service.getById(4)).thenReturn(record);
        when(service.checkIsToolsExist(17, 3)).thenReturn(true);
        when(mapper.map(record, RequestToolsDto.class)).thenReturn(output);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", input).getStatusCode());
        assertEquals(Arrays.asList(output), controller.getAllRequestTools(17).getBody());
        assertSame(record, controller.getByRequestId(4).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByRequestToolsId(4).getStatusCode());
        assertEquals(true, controller.checkIsToolExist(17, 3).getBody());
        verify(service).deleteByRequestId(record);
    }

    @Test
    void convertsRequestToolServiceFailuresToErrorResponses() {
        RequestToolsDto input = new RequestToolsDto();
        RequestTools record = new RequestTools();
        when(mapper.map(input, RequestTools.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        when(service.getById(4)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.checkIsToolsExist(17, 3)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllRequestTools(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByRequestId(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByRequestToolsId(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsToolExist(17, 3).getStatusCode());
    }

    @Test
    void handlesNullInputAndNullSaveResult() {
        RequestToolsDto input = new RequestToolsDto();
        RequestTools record = new RequestTools();
        when(mapper.map(input, RequestTools.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", input).getStatusCode());
    }

    @Test
    void rejectsNullRequestToolInput() {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", (Object) null).getStatusCode());
    }

    @Test
    void assignsTimestampsOnlyToNewRequestTools() {
        RequestToolsDto zeroIdInput = new RequestToolsDto();
        zeroIdInput.setReqToolId(0);
        RequestTools zeroIdRecord = new RequestTools();
        RequestToolsDto existingInput = new RequestToolsDto();
        existingInput.setReqToolId(9);
        RequestTools existingRecord = new RequestTools();
        when(mapper.map(zeroIdInput, RequestTools.class)).thenReturn(zeroIdRecord);
        when(mapper.map(existingInput, RequestTools.class)).thenReturn(existingRecord);
        when(service.saveOrUpdate(zeroIdRecord)).thenReturn(zeroIdRecord);
        when(service.saveOrUpdate(existingRecord)).thenReturn(existingRecord);

        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", zeroIdInput);
        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTools", existingInput);

        assertNotNull(zeroIdRecord.getDateAssign());
        assertNull(existingRecord.getDateAssign());
    }
}
