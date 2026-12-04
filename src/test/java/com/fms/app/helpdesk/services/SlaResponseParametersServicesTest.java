package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.SlaRequestSteps;
import com.fms.app.helpdesk.models.SlaResponseParameters;
import com.fms.app.helpdesk.repository.SlaResponseParametersRepository;

@ExtendWith(MockitoExtension.class)
class SlaResponseParametersServicesTest {
    @Mock private SlaResponseParametersRepository repository;
    @Mock private RequestStepsLogService requestStepsLogService;
    @Mock private SlaRequestStepsServices stepsService;
    @InjectMocks private SlaResponseParametersServices service;

    @Test
    void retrievesSlaResponsesAndPriorities() {
        SlaResponseParameters data = new SlaResponseParameters();
        when(repository.findById(2)).thenReturn(java.util.Optional.of(data));
        when(repository.findAll()).thenReturn(Arrays.asList(data));
        when(repository.findDistinctPriorityLike("High"))
                .thenReturn(java.util.Collections.singletonList(new Object[] { "High" }));
        when(repository.findAllBySlaRequestParametersId(5)).thenReturn(Arrays.asList(data));

        assertSame(data, service.getById(2));
        assertEquals(1, service.getAll().size());
        assertEquals(Collections.singletonList("High"), service.getPriorities("High"));
        assertSame(data, service.getAllSlaResponseParametersBySlaRequestId(5).get(0));
    }

    @Test
    void removesExistingApprovalStepsWhenAutoApprovalIsEnabled() {
        SlaResponseParameters response = new SlaResponseParameters();
        response.setAutoIssue("No");
        response.setAutoApproval("Yes");
        response.setSlaResponseParametersId(3);
        SlaRequestSteps requested = new SlaRequestSteps();
        requested.setSlaRequestStepsId(6);
        requested.setWrStatus("Requested");
        when(stepsService.getAllBySlaResponseParamId(3)).thenReturn(Arrays.asList(requested));

        service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);

        verify(stepsService).delete(6);
    }

    @Test
    void appliesAllAutomaticStepCleanupConditions() {
        SlaResponseParameters response = new SlaResponseParameters();
        response.setSlaResponseParametersId(3);
        response.setAutoIssue("Yes");
        response.setAutoApproval("Yes");
        SlaRequestSteps requested = step(1, "Requested");
        SlaRequestSteps approved = step(2, "Approved");
        SlaRequestSteps rejected = step(3, "Rejected");
        SlaRequestSteps other = step(4, "In Progress");
        SlaRequestSteps noId = step(0, "Requested");
        when(stepsService.getAllBySlaResponseParamId(3))
                .thenReturn(Arrays.asList(requested, approved, rejected, other, noId));

        service.saveOrUpdate(response);
        service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);

        verify(repository).save(response);
        verify(stepsService).delete(1);
        verify(stepsService).delete(2);
        verify(stepsService).delete(3);
        verify(stepsService, never()).delete(4);
        verify(stepsService, never()).delete(0);

        response.setAutoIssue("No");
        response.setAutoApproval("No");
        service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);
        verify(stepsService, times(1)).getAllBySlaResponseParamId(3);
    }

    @Test
    void distinguishesAutoIssueFromApprovalOnlyCleanup() {
        SlaResponseParameters response = new SlaResponseParameters();
        response.setSlaResponseParametersId(4);
        response.setAutoIssue("Yes");
        response.setAutoApproval("No");
        SlaRequestSteps requested = step(11, "Requested");
        SlaRequestSteps approved = step(12, "Approved");
        SlaRequestSteps rejected = step(13, "Rejected");
        SlaRequestSteps other = step(16, "In Progress");
        when(stepsService.getAllBySlaResponseParamId(4))
                .thenReturn(Arrays.asList(requested, approved, rejected, other));

        service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);

        verify(stepsService).delete(11);
        verify(stepsService).delete(12);
        verify(stepsService).delete(13);
        verify(stepsService, never()).delete(16);

        response.setAutoIssue("No");
        response.setAutoApproval("Yes");
        SlaRequestSteps approvalOnly = step(14, "Approved");
        SlaRequestSteps approvalRejected = step(15, "Rejected");
        when(stepsService.getAllBySlaResponseParamId(4)).thenReturn(Arrays.asList(approvalOnly, approvalRejected));

        service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response);

        verify(stepsService, never()).delete(14);
        verify(stepsService).delete(15);

        response.setAutoIssue("Yes");
        response.setAutoApproval("No");
        response.setSlaResponseParametersId(5);
        when(stepsService.getAllBySlaResponseParamId(5)).thenReturn(null);
        assertDoesNotThrow(() -> service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response));

        response.setSlaResponseParametersId(6);
        when(stepsService.getAllBySlaResponseParamId(6)).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> service.checkIsAutoIssueAutoApprovalAndDeleteExistingSteps(response));
        verify(stepsService, times(2)).getAllBySlaResponseParamId(4);
    }

    private SlaRequestSteps step(int id, String status) {
        SlaRequestSteps step = new SlaRequestSteps();
        step.setSlaRequestStepsId(id);
        step.setWrStatus(status);
        return step;
    }
}
