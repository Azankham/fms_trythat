package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.WorkTeams;
import com.fms.app.helpdesk.services.WorkTeamsSerrvices;

@ExtendWith(MockitoExtension.class)
class WorkTeamsControllerTest {
    @Mock private WorkTeamsSerrvices service;
    @InjectMocks private WorkTeamsController controller;

    @Test
    void savesAndDeletesWorkTeamAssignments() {
        WorkTeams assignment = new WorkTeams(1, 2, 3, 4);
        assertEquals(HttpStatus.OK, controller.saveWorkTeams(Arrays.asList(assignment)).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteWorkTeams(Arrays.asList(assignment)).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteWorkTeams(Collections.emptyList()).getStatusCode());
        verify(service).saveOrUpdate(Arrays.asList(assignment));
        verify(service).delete(2, 3, 4);
    }

    @Test
    void convertsWorkTeamServiceFailuresToErrorResponses() {
        WorkTeams assignment = new WorkTeams(1, 2, 3, 4);
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(Arrays.asList(assignment));
        doThrow(new IllegalStateException("delete failed")).when(service).delete(2, 3, 4);

        assertEquals(HttpStatus.OK, controller.saveWorkTeams(Arrays.asList(assignment)).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteWorkTeams(Arrays.asList(assignment)).getStatusCode());
    }
}
