package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.dto.HelpDeskReportsFilterDTO;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.helpdesk.models.dto.WrFilterDTO;
import com.fms.app.helpdesk.services.FacilitiesHelpDeskReportsService;

@ExtendWith(MockitoExtension.class)
class FacilitiesHelpDeskReportsControllerTest {
    @Mock private FacilitiesHelpDeskReportsService service;
    @InjectMocks private FacilitiesHelpDeskReportsController controller;

    @Test
    void returnsBothReportTypes() {
        HelpDeskReportsFilterDTO groupFilter = new HelpDeskReportsFilterDTO();
        WrFilterDTO requestFilter = new WrFilterDTO();
        Map<String, Object> row = Collections.singletonMap("count", 2);
        WrDto request = new WrDto();
        when(service.getReportsByGroup(groupFilter)).thenReturn(Arrays.asList(row));
        when(service.getRequestTechnicianOrTeamReport(requestFilter)).thenReturn(Arrays.asList(request));

        assertEquals(Arrays.asList(row), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getReports", groupFilter).getBody());
        assertEquals(Arrays.asList(request), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestTechnicianOrTeamReport", requestFilter).getBody());
        verify(service).getReportsByGroup(groupFilter);
        verify(service).getRequestTechnicianOrTeamReport(requestFilter);
    }

    @Test
    void convertsReportServiceFailuresToErrorResponses() {
        HelpDeskReportsFilterDTO groupFilter = new HelpDeskReportsFilterDTO();
        WrFilterDTO requestFilter = new WrFilterDTO();
        when(service.getReportsByGroup(groupFilter)).thenThrow(new IllegalStateException("group report failed"));
        when(service.getRequestTechnicianOrTeamReport(requestFilter))
                .thenThrow(new IllegalStateException("technician report failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getReports", groupFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestTechnicianOrTeamReport", requestFilter).getStatusCode());
    }
}
