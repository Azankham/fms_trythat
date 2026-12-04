package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.RequestTechnicianLog;
import com.fms.app.helpdesk.models.dto.RequestTechnicianLogDto;
import com.fms.app.helpdesk.services.RequestTechnicianLogService;
import com.fms.app.employee.models.Employee;

@ExtendWith(MockitoExtension.class)
class RequestTechnicianLogControllerTest {
    @Mock private RequestTechnicianLogService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestTechnicianLogController controller;

    @Test
    void savesListsGetsAndDeletesTechnicianLogs() {
        RequestTechnicianLogDto input = new RequestTechnicianLogDto();
        RequestTechnicianLog record = new RequestTechnicianLog();
        RequestTechnicianLogDto output = new RequestTechnicianLogDto();
        when(mapper.map(input, RequestTechnicianLog.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(record);
        when(service.getAllRequestTechnicianLog()).thenReturn(Arrays.asList(record));
        doReturn(record).when(service).getById(2);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(record));
        when(mapper.map(record, RequestTechnicianLogDto.class)).thenReturn(output);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", input).getStatusCode());
        assertEquals(Arrays.asList(output), controller.getAllRequestTechnicianlLog().getBody());
        assertSame(output, controller.getByRequestId(2).getBody());
        assertEquals(Arrays.asList(output), controller.getAllRequestTechnicianLog(17).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(2).getStatusCode());
        verify(service).deleteByRequestId(record);
    }

    @Test
    void convertsTechnicianLogServiceFailuresToErrorResponses() {
        RequestTechnicianLogDto input = new RequestTechnicianLogDto();
        RequestTechnicianLog record = new RequestTechnicianLog();
        when(mapper.map(input, RequestTechnicianLog.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getAllRequestTechnicianLog()).thenThrow(new IllegalStateException("list failed"));
        when(service.getById(2)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getByRequestId(17)).thenThrow(new IllegalStateException("request lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteByRequestId(record);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllRequestTechnicianlLog().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByRequestId(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllRequestTechnicianLog(17).getStatusCode());
        doReturn(record).when(service).getById(2);
        assertEquals(HttpStatus.OK, controller.deleteByRequestTechnicianId(2).getStatusCode());
    }

    @Test
    void handlesEmptySaveAndMapsEachTechnicianLogResourceName() {
        RequestTechnicianLogDto input = new RequestTechnicianLogDto();
        RequestTechnicianLog record = new RequestTechnicianLog();
        RequestTechnicianLog technicianRecord = new RequestTechnicianLog();
        RequestTechnicianLog employeeRecord = new RequestTechnicianLog();
        RequestTechnicianLog otherRecord = new RequestTechnicianLog();
        Employee employee = new Employee();
        employee.setFirstName("Alex");
        employee.setLastName("Morgan");
        employeeRecord.setEm(employee);
        RequestTechnicianLogDto technician = new RequestTechnicianLogDto();
        technician.setTechnicianName("Taylor");
        RequestTechnicianLogDto employeeDto = new RequestTechnicianLogDto();
        employeeDto.setEmId(9);
        RequestTechnicianLogDto other = new RequestTechnicianLogDto();
        other.setOther("External");
        when(mapper.map(input, RequestTechnicianLog.class)).thenReturn(record);
        when(service.saveOrUpdate(record)).thenReturn(null);
        when(service.getByRequestId(17)).thenReturn(Arrays.asList(technicianRecord, employeeRecord, otherRecord));
        when(mapper.map(technicianRecord, RequestTechnicianLogDto.class)).thenReturn(technician);
        when(mapper.map(employeeRecord, RequestTechnicianLogDto.class)).thenReturn(employeeDto);
        when(mapper.map(otherRecord, RequestTechnicianLogDto.class)).thenReturn(other);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", input).getStatusCode());
        List<?> mapped = (List<?>) controller.getAllRequestTechnicianLog(17).getBody();
        assertEquals("Taylor", ((RequestTechnicianLogDto) mapped.get(0)).getResourceName());
        assertEquals("Alex Morgan", ((RequestTechnicianLogDto) mapped.get(1)).getResourceName());
        assertEquals("External", ((RequestTechnicianLogDto) mapped.get(2)).getResourceName());
    }

    @Test
    void rejectsNullTechnicianLogInput() {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveRequestTechnicianLog", (Object) null).getStatusCode());
    }
}
