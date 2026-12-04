package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.common.models.Enums;
import com.fms.app.employee.models.Employee;
import com.fms.app.employee.services.EmployeeService;
import com.fms.app.helpdesk.models.RequestStepsLog;
import com.fms.app.helpdesk.models.SlaRequestSteps;
import com.fms.app.helpdesk.models.SlaResponseParameters;
import com.fms.app.helpdesk.models.WorkTeams;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.helpdesk.repository.IRequestStepsLogRepository;
import com.fms.app.notification.controllers.RequestNotificationsController;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;
import com.fms.app.userModels.User;
import com.fms.app.userServices.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class RequestStepsLogServiceTest {
    @Mock private EntityManager entityManager;
    @Mock private IRequestStepsLogRepository repository;
    @Mock private SlaRequestStepsServices slaRequestStepsServices;
    @Mock private UserServiceImpl userService;
    @Mock private WorkTeamsSerrvices workTeamsService;
    @Mock private SlaResponseParametersServices slaResponseParametersService;
    @Mock private RequestNotificationsController notificationsController;
    @Mock private EmployeeService employeeService;
    @Mock private RequestNotificationsStepsService notificationStepsService;
    @Mock private CraftsPersonService technicianService;
    @Mock private RequestTechnicianService requestTechnicianService;
    @Mock private AuthorizeUserInfo userInfo;
    @Mock private UserDetailsImpl loggedInUser;
    @InjectMocks private RequestStepsLogService service;

    @Test
    void returnsZeroWhenStatusEnumIsMissing() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(com.fms.app.common.models.Enums.class)))
                .thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertEquals(0, service.getEnumIdByStatus("Open", "wr", "status"));
    }

    @Test
    void resolvesEnumUsersAndTeamMembership() {
        Query enumQuery = mock(Query.class);
        Enums status = new Enums();
        status.setEnumListId(14);
        when(entityManager.createNativeQuery(anyString(), eq(Enums.class))).thenReturn(enumQuery);
        when(enumQuery.getResultList()).thenReturn(Arrays.asList(status));
        assertEquals(14, service.getEnumIdByStatus("Open", "wr", "status"));

        User user = mock(User.class);
        when(userService.getUserByEmId(9)).thenReturn(user);
        when(userService.getUserByTechnicianId(12)).thenReturn(user);
        when(user.getUserId()).thenReturn(30);
        assertEquals(30, service.getUserByEmId(9));
        assertEquals(30, service.getUserByTechnicianId(12));

        WorkTeams assignment = new WorkTeams();
        when(workTeamsService.getAllByTeamId(7)).thenReturn(Arrays.asList(assignment));
        assertSame(assignment, service.getTeamsByTeamId(7).get(0));
    }

    @Test
    void savesApprovalRecordsForEmployeesTechniciansAndTeamMembers() {
        User user = mock(User.class);
        when(userService.getUserByEmId(9)).thenReturn(user);
        when(userService.getUserByTechnicianId(12)).thenReturn(user);
        when(user.getUserId()).thenReturn(30);

        RequestStepsLog log = new RequestStepsLog();
        SlaRequestSteps employeeStep = step(9, 0, 0);
        service.saveRecordsByEm(log, employeeStep);
        assertEquals("Employee", log.getResponsible());
        assertEquals(9, log.getEmId());

        SlaRequestSteps technicianStep = step(0, 12, 0);
        service.saveRecordsByTechnician(log, technicianStep);
        assertEquals("Technician", log.getResponsible());
        assertEquals(12, log.getTechnicianId());

        WorkTeams employee = new WorkTeams();
        employee.setEmId(9);
        WorkTeams technician = new WorkTeams();
        technician.setEmId(0);
        technician.setCfId(12);
        WorkTeams ignored = new WorkTeams();
        ignored.setEmId(0);
        ignored.setCfId(null);
        service.saveRecordsByTeam(Arrays.asList(employee, technician, ignored),
                new WrDto(), step(0, 0, 7), log);
        assertEquals("Team", log.getResponsible());
        verify(repository, times(4)).save(log);
    }

    @Test
    void routesStepLoggingByResponsibleParty() {
        User user = mock(User.class);
        when(userService.getUserByEmId(9)).thenReturn(user);
        when(userService.getUserByTechnicianId(12)).thenReturn(user);
        when(user.getUserId()).thenReturn(30);

        WrDto wr = new WrDto();
        SlaRequestSteps employeeStep = step(9, 0, 0);
        service.saveRequestStepsLog(employeeStep, new RequestStepsLog(), wr);

        WorkTeams teamMember = new WorkTeams();
        teamMember.setEmId(9);
        when(workTeamsService.getAllByTeamId(7)).thenReturn(Arrays.asList(teamMember));
        service.saveRequestStepsLog(step(0, 0, 7), new RequestStepsLog(), wr);
        when(workTeamsService.getAllByTeamId(8)).thenReturn(Collections.emptyList());
        service.saveRequestStepsLog(step(0, 0, 8), new RequestStepsLog(), wr);

        service.saveRequestStepsLog(step(0, 12, 0), new RequestStepsLog(), wr);
        service.saveRequestStepsLog(step(0, 0, 0), new RequestStepsLog(), wr);
        when(workTeamsService.getAllByTeamId(9)).thenReturn(null);
        service.saveRequestStepsLog(step(0, 0, 9), new RequestStepsLog(), wr);

        verify(repository, times(3)).save(any(RequestStepsLog.class));
    }

    @Test
    void completesPendingApprovalStepsAndSkipsEmptyResults() {
        RequestStepsLog pending = new RequestStepsLog();
        WrDto wr = new WrDto();
        wr.setStatus("Approved");
        when(userInfo.getUserIfo()).thenReturn(loggedInUser);
        when(loggedInUser.getUserId()).thenReturn(44);
        service.completeApprovalSteps(Arrays.asList(pending), wr);
        assertEquals("Completed", pending.getStepStatus());
        assertEquals("Approved", pending.getRequestStatus());
        assertEquals(44, pending.getUserId());

        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestStepsLog.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList(), Arrays.asList(pending));
        service.getAllByRequestIdAndStatus(wr);
        service.getAllByRequestIdAndStatus(wr);
        verify(repository, times(2)).save(pending);
    }

    @Test
    void createsLogsAndRoutesRequestAndStepNotifications() {
        WrDto wr = new WrDto();
        wr.setWrId(22);
        wr.setRequestedBy(5);
        wr.setRequestedFor(8);
        wr.setStatus("Open");
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setNotifyRequestor("Yes");
        when(slaResponseParametersService.getById(3)).thenReturn(sla);
        Employee requestedBy = mock(Employee.class);
        Employee requestedFor = mock(Employee.class);
        when(employeeService.getEmployeeByID(5)).thenReturn(requestedBy);
        when(employeeService.getEmployeeByID(8)).thenReturn(requestedFor);
        when(requestedBy.getEmail()).thenReturn("by@example.test");
        when(requestedFor.getEmail()).thenReturn("for@example.test");

        SlaRequestSteps approval = step(9, 0, 0);
        approval.setStepType("Approval");
        approval.setWrStatus("Open");
        approval.setNotifyResponsable("Yes");
        SlaRequestSteps notification = step(0, 0, 0);
        notification.setStepType("Notification");
        notification.setWrStatus("Open");
        notification.setNotifyResponsable("No");
        SlaRequestSteps unnotified = step(0, 0, 0);
        unnotified.setStepType("Work");
        unnotified.setWrStatus("Open");
        unnotified.setNotifyResponsable("Yes");
        SlaRequestSteps skipped = step(0, 0, 0);
        skipped.setStepType("Work");
        skipped.setWrStatus("Open");
        skipped.setNotifyResponsable("No");
        when(slaRequestStepsServices.getAllBySlaResponseParamIdAndWrStatus(3, "Open"))
                .thenReturn(Arrays.asList(approval, notification, unnotified, skipped));
        User user = mock(User.class);
        when(userService.getUserByEmId(9)).thenReturn(user);
        when(user.getUserId()).thenReturn(30);

        service.saveRequestStepsLogAndSendNotifications(wr, 3);

        verify(notificationsController).sendNotificationforRequest(
                wr, Arrays.asList("by@example.test", "for@example.test"), null);
        verify(notificationStepsService).sendNotifications(wr, approval, "Approval");
        verify(notificationStepsService).sendNotifications(wr, notification, null);
        verify(notificationStepsService).sendNotifications(wr, unnotified, null);
        verify(notificationStepsService, never()).sendNotifications(wr, skipped, null);
        verify(repository).save(any(RequestStepsLog.class));

        wr.setRequestedFor(5);
        sla.setNotifyRequestor("No");
        clearInvocations(notificationsController);
        when(slaRequestStepsServices.getAllBySlaResponseParamIdAndWrStatus(3, "Open"))
                .thenReturn(Collections.emptyList());
        service.saveRequestStepsLogAndSendNotifications(wr, 3);
        verifyNoMoreInteractions(notificationsController);

        wr.setRequestedFor(5);
        sla.setNotifyRequestor("Yes");
        clearInvocations(notificationsController);
        when(slaRequestStepsServices.getAllBySlaResponseParamIdAndWrStatus(3, "Open")).thenReturn(null);
        service.saveRequestStepsLogAndSendNotifications(wr, 3);
        verify(notificationsController).sendNotificationforRequest(wr, Arrays.asList("by@example.test"), null);
    }

    @Test
    void deletesPriorStepsForRequest() {
        service.deletePreviousLoggedSteps(17);

        verify(repository).deleteAllByRequestId(17);
    }

    private SlaRequestSteps step(Integer employeeId, Integer technicianId, Integer teamId) {
        SlaRequestSteps step = new SlaRequestSteps();
        step.setEmId(employeeId);
        step.setCfId(technicianId);
        step.setTeamId(teamId);
        return step;
    }
}
