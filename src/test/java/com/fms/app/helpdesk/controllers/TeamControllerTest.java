package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.Team;
import com.fms.app.helpdesk.models.dto.AssignUnAssignWorkTeamsDto;
import com.fms.app.helpdesk.services.TeamServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class TeamControllerTest {
    @Mock private TeamServices service;
    @InjectMocks private TeamController controller;

    @Test
    void exercisesTeamOperationsAndAssignments() {
        Team team = new Team();
        FilterDTOCopy filter = new FilterDTOCopy();
        AssignUnAssignWorkTeamsDto assignmentFilter = new AssignUnAssignWorkTeamsDto();
        assignmentFilter.setCfId(0);
        assignmentFilter.setEmId(0);
        assignmentFilter.setEnumValue("0");
        when(service.getAll()).thenReturn(Arrays.asList(team));
        when(service.getAllPaginated(filter)).thenReturn(ControllerTestSupport.page(team));
        when(service.getById(2)).thenReturn(team);
        when(service.checkToolExists(2)).thenReturn(true);
        when(service.getUnAssignedTeams(0, 0, "0")).thenReturn(Arrays.asList(team));
        when(service.getAssignedTeams(0, 0)).thenReturn(Arrays.asList(team));
        when(service.getTeamsHavingTechnicians()).thenReturn(Arrays.asList(team));
        when(service.getTeamsHavingEmployes()).thenReturn(Arrays.asList(team));

        assertSame(team, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveTeam", team).getBody());
        assertEquals(Arrays.asList(team), controller.getAllTeams().getBody());
        assertTrue(controller.getAllTeamsPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(team, controller.getTeamById(2).getBody());
        assertEquals(HttpStatus.OK, controller.deleteTeamById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkTeamExists(2).getStatusCode());
        assertEquals(Arrays.asList(team), controller.getUnAssignedTeams(assignmentFilter).getBody());
        assertEquals(Arrays.asList(team), controller.getAssignedTeams(assignmentFilter).getBody());
        assertEquals(Arrays.asList(team), controller.getTeamsHavingtechnician().getBody());
        assertEquals(Arrays.asList(team), controller.getTeamsHavingemployes().getBody());
    }

    @Test
    void convertsTeamServiceFailuresToErrorResponses() {
        Team team = new Team();
        FilterDTOCopy filter = new FilterDTOCopy();
        AssignUnAssignWorkTeamsDto assignmentFilter = new AssignUnAssignWorkTeamsDto();
        assignmentFilter.setCfId(1);
        assignmentFilter.setEmId(2);
        assignmentFilter.setEnumValue("Technician");
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(team);
        when(service.getAll()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getById(2)).thenThrow(new IllegalStateException("lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteById(2);
        when(service.checkToolExists(2)).thenThrow(new IllegalStateException("check failed"));
        when(service.getUnAssignedTeams(1, 2, "Technician")).thenThrow(new IllegalStateException("unassigned failed"));
        when(service.getAssignedTeams(1, 2)).thenThrow(new IllegalStateException("assigned failed"));
        when(service.getTeamsHavingTechnicians()).thenThrow(new IllegalStateException("technicians failed"));
        when(service.getTeamsHavingEmployes()).thenThrow(new IllegalStateException("employees failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveTeam", team).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTeams().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTeamsPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getTeamById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteTeamById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkTeamExists(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getUnAssignedTeams(assignmentFilter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAssignedTeams(assignmentFilter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getTeamsHavingtechnician().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getTeamsHavingemployes().getStatusCode());
    }
}
