package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.sql.Time;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.RequestLog;
import com.fms.app.helpdesk.models.RequestParts;
import com.fms.app.helpdesk.models.SlaResponseParameters;
import com.fms.app.helpdesk.models.Wr;
import com.fms.app.helpdesk.models.dto.EscalationDateTimeDTO;
import com.fms.app.helpdesk.models.dto.RequestDateTimeDTO;
import com.fms.app.helpdesk.models.dto.RequestLogOutPutDto;
import com.fms.app.helpdesk.models.dto.RequestPartsDto;
import com.fms.app.helpdesk.models.dto.RequestReportEqDto;
import com.fms.app.helpdesk.models.dto.TechnicianTimeUsageDto;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.helpdesk.models.dto.WrFilterDTO;
import com.fms.app.helpdesk.services.ProblemTypeServices;
import com.fms.app.helpdesk.services.RequestLogServices;
import com.fms.app.helpdesk.services.RequestNotificationsStepsService;
import com.fms.app.helpdesk.services.RequestPartsService;
import com.fms.app.helpdesk.services.RequestStepsLogService;
import com.fms.app.helpdesk.services.RequestTechnicianService;
import com.fms.app.helpdesk.services.SlaResponseParametersServices;
import com.fms.app.helpdesk.services.WrServices;
import com.fms.app.notification.controllers.RequestNotificationsController;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;

@ExtendWith(MockitoExtension.class)
class WrControllerTest {
    @Mock private WrServices service;
    @Mock private ProblemTypeServices problemTypeServices;
    @Mock private ModelMapper mapper;
    @Mock private RequestLogServices requestLogService;
    @Mock private AuthorizeUserInfo userInfo;
    @Mock private RequestStepsLogService requestStepsLogService;
    @Mock private RequestNotificationsController requestController;
    @Mock private RequestNotificationsStepsService requestNotificationsStepsService;
    @Mock private SlaResponseParametersServices slaResponseParametersServ;
    @Mock private RequestTechnicianService requestTechnicianService;
    @Mock private RequestTechnicianService requestTechnicianServive;
    @Mock private RequestPartsService requestPartsService;
    @InjectMocks private WrController controller;

    @Test
    void exercisesWorkRequestReadsWritesReportsAndBudgetEndpoints() {
        Wr record = new Wr();
        record.setWrId(8);
        record.setProbTypeId(2);
        record.setStatus("Requested");
        record.setDateRequested(Date.valueOf("2025-01-02"));
        record.setTimeRequested(Time.valueOf("10:15:00"));
        WrDto dto = new WrDto();
        when(service.getWrId(8)).thenReturn(record);
        when(problemTypeServices.getProblemTypeString(2)).thenReturn("Electrical");
        when(mapper.map(record, WrDto.class)).thenReturn(dto);
        when(service.getAllWr()).thenReturn(Arrays.asList(record));
        when(service.getAllWrBySearchFilter(any(WrFilterDTO.class))).thenReturn(Arrays.asList(record));
        when(service.convertToDtoWithProblemTypeString(Arrays.asList(record))).thenReturn(Arrays.asList(dto));

        assertSame(dto, controller.getWrId(8).getBody());
        assertEquals("Electrical", dto.getProblemTypeString());
        assertEquals(Arrays.asList(dto), controller.getAllWr().getBody());
        WrDto input = new WrDto();
        Wr mapped = new Wr();
        Wr saved = new Wr();
        saved.setWrId(9);
        saved.setStatus("Requested");
        saved.setDateRequested(record.getDateRequested());
        saved.setTimeRequested(record.getTimeRequested());
        when(mapper.map(input, Wr.class)).thenReturn(mapped);
        when(service.saveOrUpdate(mapped)).thenReturn(saved);
        assertSame(saved, controller.saveWr(input).getBody());
        assertEquals(9, input.getWrId());

        WrFilterDTO filter = new WrFilterDTO();
        assertEquals(Arrays.asList(dto), controller.getAllWr(filter).getBody());
        Map<String, Object> page = new HashMap<>();
        page.put("content", Arrays.asList(record));
        when(service.getAllWrBySearchFilterPaginated(filter)).thenReturn(page);
        Map<?, ?> paginatedResult = (Map<?, ?>) controller.getAllWrPaginated(filter).getBody();
        assertEquals(Arrays.asList(dto), paginatedResult.get("content"));

        RequestLog log = new RequestLog();
        RequestLogOutPutDto logDto = new RequestLogOutPutDto();
        when(requestLogService.getAllRequestLogByRequestId(9)).thenReturn(Arrays.asList(log));
        when(mapper.map(log, RequestLogOutPutDto.class)).thenReturn(logDto);
        assertEquals(Arrays.asList(logDto), controller.getRequestLogByRequestId(9).getBody());

        RequestDateTimeDTO dateFilter = new RequestDateTimeDTO();
        EscalationDateTimeDTO escalation = new EscalationDateTimeDTO();
        when(service.getEscalatedRespondAndCompleteDateTime(dateFilter)).thenReturn(escalation);
        assertSame(escalation, controller.getEscalatedRespondAndCompleteDateTime(dateFilter).getBody());
        RequestReportEqDto reportFilter = new RequestReportEqDto();
        when(service.getRequestCountByEquipmentId(reportFilter)).thenReturn(Collections.emptyList());
        when(service.getRequestByEquipmentId(reportFilter)).thenReturn(Arrays.asList(record));
        assertEquals(Collections.emptyList(), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestCountByEqId", reportFilter).getBody());
        assertEquals(Arrays.asList(dto), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByEqId", reportFilter).getBody());

        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setAutoApproval("No");
        sla.setAutoIssue("No");
        when(slaResponseParametersServ.getById(6)).thenReturn(sla);
        controller.checkIsAutoApprovalOrAutoIssue(new WrDto(), 6, record);
        when(slaResponseParametersServ.getById(7)).thenReturn(sla);
        when(userInfo.getUserIfo()).thenReturn(new UserDetailsImpl(0, 12, "tester", "password",
                Collections.emptyList(), 0, 0));
        WrDto statusUpdate = new WrDto();
        statusUpdate.setWrId(9);
        statusUpdate.setStatus("In Process");
        statusUpdate.setComments("started");
        statusUpdate.setSlaResponseParametersId(7);
        controller.addStatusLog(statusUpdate);
        verify(requestLogService).saveOrUpdate(any(RequestLog.class));

        RequestParts requestPart = new RequestParts();
        RequestPartsDto requestPartDto = new RequestPartsDto();
        Map<String, Object> partPage = new HashMap<>();
        partPage.put("content", Arrays.asList(requestPart));
        when(service.getRequestByPartCode(reportFilter)).thenReturn(partPage);
        when(mapper.map(requestPart, RequestPartsDto.class)).thenReturn(requestPartDto);
        assertEquals(Arrays.asList(requestPartDto), ((Map<?, ?>) ControllerTestSupport
                .<org.springframework.http.ResponseEntity<?>>invoke(controller, "getRequestByPartCode", reportFilter)
                .getBody()).get("content"));
        TechnicianTimeUsageDto usage = new TechnicianTimeUsageDto();
        when(service.getRequestByTechnicianTimeUsageAnalysis(reportFilter)).thenReturn(Arrays.asList(usage));
        when(service.getWorkingHoursByTechnicianIdAndRequestId(reportFilter)).thenReturn(Arrays.asList(usage));
        assertEquals(Arrays.asList(usage), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByTechnicianTimeUsageAnalysis", reportFilter).getBody());
        assertEquals(Arrays.asList(usage), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getWorkingHoursByTechnicianIdAndRequestId", reportFilter).getBody());

        List<Map<String, Object>> budgetRows = Collections.singletonList(Collections.<String, Object>singletonMap("sum", 10));
        when(service.getBudgetForTechnician(9)).thenReturn(budgetRows);
        when(service.getBudgetForParts(9)).thenReturn(budgetRows);
        when(service.getBudgetForTools(9)).thenReturn(budgetRows);
        when(service.getBudgetForOtherCost(9)).thenReturn(budgetRows);
        when(service.getBudgetForTrade(9)).thenReturn(budgetRows);
        assertEquals(9, controller.getRequestByBudgetData(9).get("RequestId"));
        filter.setWrId(9);
        List<?> selectedBudget = (List<?>) ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getAllRequestId", filter).getBody();
        assertEquals(1, selectedBudget.size());
        filter.setWrId(null);
        List<?> filteredBudget = (List<?>) ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getAllRequestId", filter).getBody();
        assertEquals(1, filteredBudget.size());
        when(service.getAllWrStatusCountBySearchFilter(filter)).thenReturn(Collections.emptyList());
        assertEquals(Collections.emptyList(), controller.getAllStatusWithCount(filter).getBody());
    }

    @Test
    void returnsErrorResponsesWhenWorkRequestDependenciesFail() {
        WrFilterDTO filter = new WrFilterDTO();
        RequestReportEqDto reportFilter = new RequestReportEqDto();
        RequestDateTimeDTO dateFilter = new RequestDateTimeDTO();
        WrDto input = new WrDto();

        when(service.getWrId(8)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getAllWr()).thenThrow(new IllegalStateException("list failed"));
        when(mapper.map(input, Wr.class)).thenThrow(new IllegalStateException("mapping failed"));
        when(service.getAllWrBySearchFilter(filter)).thenThrow(new IllegalStateException("filter failed"));
        when(service.getAllWrBySearchFilterPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(requestLogService.getAllRequestLogByRequestId(8)).thenThrow(new IllegalStateException("logs failed"));
        when(service.getEscalatedRespondAndCompleteDateTime(dateFilter))
                .thenThrow(new IllegalStateException("escalation failed"));
        when(service.getRequestCountByEquipmentId(reportFilter)).thenThrow(new IllegalStateException("count failed"));
        when(service.getRequestByEquipmentId(reportFilter)).thenThrow(new IllegalStateException("equipment failed"));
        when(slaResponseParametersServ.getById(8)).thenThrow(new IllegalStateException("sla failed"));
        when(service.getRequestByPartCode(reportFilter)).thenThrow(new IllegalStateException("parts failed"));
        when(service.getRequestByTechnicianTimeUsageAnalysis(reportFilter))
                .thenThrow(new IllegalStateException("technician analysis failed"));
        when(service.getWorkingHoursByTechnicianIdAndRequestId(reportFilter))
                .thenThrow(new IllegalStateException("hours failed"));
        when(service.getAllWrStatusCountBySearchFilter(filter))
                .thenThrow(new IllegalStateException("status counts failed"));

        assertEquals(HttpStatus.OK, controller.getWrId(8).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllWr().getStatusCode());
        assertEquals(HttpStatus.OK, controller.saveWr(input).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllWr(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllWrPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getRequestLogByRequestId(8).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, controller.getEscalatedRespondAndCompleteDateTime(dateFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestCountByEqId", reportFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByEqId", reportFilter).getStatusCode());
        controller.checkIsAutoApprovalOrAutoIssue(input, 8, new Wr());
        controller.addStatusLog(input);
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByPartCode", reportFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByTechnicianTimeUsageAnalysis", reportFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getWorkingHoursByTechnicianIdAndRequestId", reportFilter).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getAllRequestId", filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllStatusWithCount(filter).getStatusCode());
    }

    @Test
    void updatesWorkRequestStatusAndRunsCompletionSideEffects() {
        WrDto input = new WrDto();
        input.setWrId(21);
        input.setStatus("Completed");
        input.setSlaResponseParametersId(6);
        input.setLoggedInTechnicianId(12);
        Wr mapped = new Wr();
        mapped.setWrId(21);
        mapped.setStatus("Completed");
        Wr previous = new Wr();
        previous.setStatus("In Process");
        previous.setSlaResponseParametersId(5);
        Wr saved = new Wr();
        saved.setWrId(21);
        saved.setStatus("Completed");
        saved.setDateRequested(Date.valueOf("2025-03-04"));
        saved.setTimeRequested(Time.valueOf("08:30:00"));
        when(mapper.map(input, Wr.class)).thenReturn(mapped);
        when(service.getWrId(21)).thenReturn(previous);
        when(service.saveOrUpdate(mapped)).thenReturn(saved);
        when(slaResponseParametersServ.getById(5)).thenReturn(new SlaResponseParameters());

        assertSame(saved, controller.saveWr(input).getBody());

        verify(requestPartsService).updatePartUsage(21);
        verify(requestTechnicianServive).updateRequestTechncian(mapped, 12);
        verify(requestStepsLogService).saveRequestStepsLogAndSendNotifications(input, 6);
    }

    @Test
    void startsApprovalStepsForNewRequestWithSelectedSla() {
        WrDto input = new WrDto();
        input.setStatus("Requested");
        input.setSlaResponseParametersId(6);
        Wr mapped = new Wr();
        mapped.setStatus("Requested");
        Wr saved = new Wr();
        saved.setWrId(24);
        saved.setStatus("Requested");
        saved.setDateRequested(Date.valueOf("2025-03-04"));
        saved.setTimeRequested(Time.valueOf("08:30:00"));
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setAutoApproval("No");
        sla.setAutoIssue("No");
        when(mapper.map(input, Wr.class)).thenReturn(mapped);
        when(service.saveOrUpdate(mapped)).thenReturn(saved);
        when(slaResponseParametersServ.getById(6)).thenReturn(sla);
        when(userInfo.getUserIfo()).thenReturn(new UserDetailsImpl(0, 12, "tester", "password",
                Collections.emptyList(), 0, 0));

        assertSame(saved, controller.saveWr(input).getBody());

        verify(requestStepsLogService).deletePreviousLoggedSteps(24);
        verify(requestStepsLogService).saveRequestStepsLogAndSendNotifications(input, 6);
    }

    @Test
    void appliesAutomaticApprovalAndIssueActions() {
        WrDto request = new WrDto();
        request.setWrId(30);
        request.setSlaResponseParametersId(7);
        Wr saved = new Wr();
        saved.setWrId(30);
        saved.setDateRequested(Date.valueOf("2025-03-04"));
        saved.setTimeRequested(Time.valueOf("08:30:00"));
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setAutoApproval("Yes");
        sla.setAutoIssue("Yes");
        sla.setDayStartTime(Time.valueOf("08:00:00"));
        sla.setDayEndTime(Time.valueOf("17:00:00"));
        sla.setTeamId(4);
        sla.setTechnicianId(5);
        when(slaResponseParametersServ.getById(7)).thenReturn(sla);

        controller.checkIsAutoApprovalOrAutoIssue(request, 7, saved);

        assertEquals("In Process", request.getStatus());
        assertEquals("In Process", saved.getStatus());
        assertEquals(Date.valueOf("2025-03-04"), saved.getDateResponded());
        verify(service, times(2)).saveOrUpdate(saved);
        verify(requestTechnicianService).AssignResponsibleTechnicians(4, 5, 9.0, request);
    }

    @Test
    void returnsEmptyWorkRequestResultsWhenServicesReturnNull() {
        WrFilterDTO filter = new WrFilterDTO();
        RequestReportEqDto reportFilter = new RequestReportEqDto();
        when(service.getAllWr()).thenReturn(null);
        when(service.getAllWrBySearchFilter(filter)).thenReturn(null);
        Map<String, Object> page = new HashMap<>();
        page.put("content", null);
        when(service.getAllWrBySearchFilterPaginated(filter)).thenReturn(page);
        when(service.getRequestByEquipmentId(reportFilter)).thenReturn(null);

        assertEquals(Collections.emptyList(), controller.getAllWr().getBody());
        assertEquals(Collections.emptyList(), controller.getAllWr(filter).getBody());
        assertEquals(Collections.emptyList(), ((Map<?, ?>) controller.getAllWrPaginated(filter).getBody()).get("content"));
        assertEquals(Collections.emptyList(), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getRequestByEqId", reportFilter).getBody());
        filter.setWrId(0);
        assertEquals(Collections.emptyList(), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getAllRequestId", filter).getBody());
    }

    @Test
    void logsApprovalAndRejectionStatusChanges() {
        WrDto approvedInput = new WrDto();
        approvedInput.setWrId(31);
        approvedInput.setStatus("Approved");
        Wr approvedMapped = new Wr();
        approvedMapped.setWrId(31);
        approvedMapped.setStatus("Approved");
        Wr approvedPrevious = new Wr();
        approvedPrevious.setStatus("Requested");
        Wr approvedSaved = savedRequest(31, "Approved");
        WrDto rejectedInput = new WrDto();
        rejectedInput.setWrId(32);
        rejectedInput.setStatus("Rejected");
        Wr rejectedMapped = new Wr();
        rejectedMapped.setWrId(32);
        rejectedMapped.setStatus("Rejected");
        Wr rejectedPrevious = new Wr();
        rejectedPrevious.setStatus("Requested");
        Wr rejectedSaved = savedRequest(32, "Rejected");
        when(mapper.map(approvedInput, Wr.class)).thenReturn(approvedMapped);
        when(mapper.map(rejectedInput, Wr.class)).thenReturn(rejectedMapped);
        when(service.getWrId(31)).thenReturn(approvedPrevious);
        when(service.getWrId(32)).thenReturn(rejectedPrevious);
        when(service.saveOrUpdate(approvedMapped)).thenReturn(approvedSaved);
        when(service.saveOrUpdate(rejectedMapped)).thenReturn(rejectedSaved);

        assertSame(approvedSaved, controller.saveWr(approvedInput).getBody());
        assertSame(rejectedSaved, controller.saveWr(rejectedInput).getBody());

        verify(requestStepsLogService, times(2)).getAllByRequestIdAndStatus(any(WrDto.class));
        verify(requestPartsService).updatePartUsage(32);
    }

    @Test
    void skipsStatusLogWhenExistingRequestStatusIsUnchanged() {
        WrDto input = new WrDto();
        input.setWrId(41);
        input.setStatus("Requested");
        input.setSlaResponseParametersId(5);
        Wr mapped = new Wr();
        mapped.setWrId(41);
        mapped.setStatus("Requested");
        Wr previous = new Wr();
        previous.setStatus("Requested");
        previous.setSlaResponseParametersId(5);
        Wr saved = savedRequest(41, "Requested");
        when(mapper.map(input, Wr.class)).thenReturn(mapped);
        when(service.getWrId(41)).thenReturn(previous);
        when(service.saveOrUpdate(mapped)).thenReturn(saved);

        assertSame(saved, controller.saveWr(input).getBody());

        verify(requestLogService, never()).saveOrUpdate(any(RequestLog.class));
    }

    @Test
    void recordsNullActorWhenStatusLogHasNoAuthenticatedUser() {
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setAutoApproval("No");
        sla.setAutoIssue("No");
        WrDto input = new WrDto();
        input.setWrId(42);
        input.setStatus("Requested");
        input.setSlaResponseParametersId(8);
        when(slaResponseParametersServ.getById(8)).thenReturn(sla);
        when(userInfo.getUserIfo()).thenReturn(new UserDetailsImpl(0, 0, "anonymous", "password",
                Collections.emptyList(), 0, 0));

        controller.addStatusLog(input);

        verify(requestLogService).saveOrUpdate(argThat(log -> log.getChangedBy() == null));
    }

    @Test
    void coversCancelledAndUnassignedCompletionStatusChanges() {
        WrDto cancelledInput = new WrDto();
        cancelledInput.setWrId(51);
        cancelledInput.setStatus("Cancelled");
        Wr cancelledMapped = new Wr();
        cancelledMapped.setWrId(51);
        cancelledMapped.setStatus("Cancelled");
        Wr cancelledPrevious = new Wr();
        cancelledPrevious.setStatus("In Process");
        Wr cancelledSaved = savedRequest(51, "Cancelled");
        WrDto completedInput = new WrDto();
        completedInput.setWrId(52);
        completedInput.setStatus("Completed");
        Wr completedMapped = new Wr();
        completedMapped.setWrId(52);
        completedMapped.setStatus("Completed");
        Wr completedPrevious = new Wr();
        completedPrevious.setStatus("Requested");
        Wr completedSaved = savedRequest(52, "Completed");
        when(mapper.map(cancelledInput, Wr.class)).thenReturn(cancelledMapped);
        when(mapper.map(completedInput, Wr.class)).thenReturn(completedMapped);
        when(service.getWrId(51)).thenReturn(cancelledPrevious);
        when(service.getWrId(52)).thenReturn(completedPrevious);
        when(service.saveOrUpdate(cancelledMapped)).thenReturn(cancelledSaved);
        when(service.saveOrUpdate(completedMapped)).thenReturn(completedSaved);

        assertSame(cancelledSaved, controller.saveWr(cancelledInput).getBody());
        assertSame(completedSaved, controller.saveWr(completedInput).getBody());

        verify(requestPartsService, times(2)).updatePartUsage(anyInt());
        verify(requestTechnicianServive, never()).updateRequestTechncian(any(Wr.class), anyInt());
    }

    @Test
    void handlesZeroRequestIdAndUnmatchedAutoIssueStatus() {
        WrDto input = new WrDto();
        input.setWrId(0);
        input.setStatus("Requested");
        Wr mapped = new Wr();
        mapped.setWrId(0);
        mapped.setStatus("Requested");
        Wr saved = savedRequest(0, "Requested");
        when(mapper.map(input, Wr.class)).thenReturn(mapped);
        when(service.saveOrUpdate(mapped)).thenReturn(saved);

        assertSame(saved, controller.saveWr(input).getBody());

        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setAutoApproval("No");
        sla.setAutoIssue("Yes");
        when(slaResponseParametersServ.getById(9)).thenReturn(sla);
        when(userInfo.getUserIfo()).thenReturn(new UserDetailsImpl(0, 3, "user", "password",
                Collections.emptyList(), 0, 0));
        WrDto unchangedStatus = new WrDto();
        unchangedStatus.setWrId(53);
        unchangedStatus.setStatus("Requested");
        unchangedStatus.setSlaResponseParametersId(9);

        controller.addStatusLog(unchangedStatus);

        verify(requestLogService).saveOrUpdate(argThat(log -> Integer.valueOf(3).equals(log.getChangedBy())));
    }

    private Wr savedRequest(int id, String status) {
        Wr saved = new Wr();
        saved.setWrId(id);
        saved.setStatus(status);
        saved.setDateRequested(Date.valueOf("2025-03-04"));
        saved.setTimeRequested(Time.valueOf("08:30:00"));
        return saved;
    }
}
