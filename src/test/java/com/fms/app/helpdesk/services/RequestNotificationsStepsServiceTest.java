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

import com.fms.app.employee.models.Employee;
import com.fms.app.employee.services.EmployeeService;
import com.fms.app.helpdesk.models.CraftsPerson;
import com.fms.app.helpdesk.models.SlaRequestSteps;
import com.fms.app.helpdesk.models.WorkTeams;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.notification.controllers.RequestNotificationsController;

@ExtendWith(MockitoExtension.class)
class RequestNotificationsStepsServiceTest {
    @Mock private WorkTeamsSerrvices workTeamsService;
    @Mock private EmployeeService employeeService;
    @Mock private CraftsPersonService technicianService;
    @Mock private RequestNotificationsController notificationsController;
    @InjectMocks private RequestNotificationsStepsService service;

    @Test
    void getsResponsibleEmployeeEmail() {
        SlaRequestSteps step = new SlaRequestSteps();
        step.setEmId(9);
        Employee employee = mock(Employee.class);
        when(employeeService.getEmployeeByID(9)).thenReturn(employee);
        when(employee.getEmail()).thenReturn("employee@example.test");

        assertEquals(Arrays.asList("employee@example.test"), service.getResponsibleMails(step));
    }

    @Test
    void sendsNotificationWhenResponsibleHasEmail() {
        SlaRequestSteps step = new SlaRequestSteps();
        step.setEmId(9);
        Employee employee = mock(Employee.class);
        WrDto request = new WrDto();
        when(employeeService.getEmployeeByID(9)).thenReturn(employee);
        when(employee.getEmail()).thenReturn("employee@example.test");

        service.sendNotifications(request, step, "Approval");

        verify(notificationsController).sendNotificationforRequest(
                request, Arrays.asList("employee@example.test"), "Approval");
    }

    @Test
    void resolvesTechnicianAndTeamResponsibilitiesAndSkipsEmptyNotifications() {
        SlaRequestSteps technicianStep = new SlaRequestSteps();
        technicianStep.setEmId(0);
        technicianStep.setCfId(12);
        CraftsPerson technician = mock(CraftsPerson.class);
        when(technicianService.getCraftspersonById(12)).thenReturn(technician);
        when(technician.getEmail()).thenReturn("tech@example.test");
        assertEquals(Arrays.asList("tech@example.test"), service.getResponsibleMails(technicianStep));

        SlaRequestSteps teamStep = new SlaRequestSteps();
        teamStep.setTeamId(7);
        WorkTeams employeeAssignment = new WorkTeams();
        employeeAssignment.setEmId(9);
        WorkTeams technicianAssignment = new WorkTeams();
        technicianAssignment.setEmId(0);
        technicianAssignment.setCfId(12);
        WorkTeams ignoredAssignment = new WorkTeams();
        ignoredAssignment.setEmId(0);
        when(workTeamsService.getAllByTeamId(7))
                .thenReturn(Arrays.asList(employeeAssignment, technicianAssignment, ignoredAssignment));
        Employee employee = mock(Employee.class);
        when(employeeService.getEmployeeByID(9)).thenReturn(employee);
        when(employee.getEmail()).thenReturn("team-member@example.test");
        assertEquals(Arrays.asList("team-member@example.test", "tech@example.test"),
                service.getResponsibleMails(teamStep));

        when(workTeamsService.getAllByTeamId(8)).thenReturn(Collections.emptyList());
        assertTrue(service.getTeamMembersMails(8).isEmpty());

        SlaRequestSteps emptyEmployee = new SlaRequestSteps();
        emptyEmployee.setEmId(0);
        assertTrue(service.getResponsibleMails(emptyEmployee).isEmpty());
        SlaRequestSteps emptyTechnician = new SlaRequestSteps();
        emptyTechnician.setEmId(0);
        emptyTechnician.setCfId(0);
        assertTrue(service.getResponsibleMails(emptyTechnician).isEmpty());
        SlaRequestSteps emptyTeam = new SlaRequestSteps();
        emptyTeam.setEmId(0);
        emptyTeam.setCfId(0);
        emptyTeam.setTeamId(0);
        assertTrue(service.getResponsibleMails(emptyTeam).isEmpty());

        service.sendNotifications(new WrDto(), new SlaRequestSteps(), "Approval");
        verifyNoMoreInteractions(notificationsController);
    }
}
