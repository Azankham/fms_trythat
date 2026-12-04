package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.spaceManagement.models.RmTeams;
import com.fms.app.spaceManagement.services.RmTeamsServices;

class RmTeamsControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return RmTeamsController.class;
    }

    @Test
    void saveTeamCreatesNewTeamWhenNoExistingRows() {
        RmTeamsController controller = new RmTeamsController();
        RmTeamsServices service = mock(RmTeamsServices.class);
        ReflectionTestUtils.setField(controller, "rmteamservice", service);
        RmTeams input = new RmTeams(null, 1, 2, 3, 4, 25);
        when(service.findRmteam(input)).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = ReflectionTestUtils.invokeMethod(controller, "saveTeam", input);

        assertEquals(input, response.getBody());
        verify(service).saveOrUpdate(input);
    }

    @Test
    void saveTeamAddsAllocationToExistingTeamAndSkipsNullRow() {
        RmTeamsController controller = new RmTeamsController();
        RmTeamsServices service = mock(RmTeamsServices.class);
        ReflectionTestUtils.setField(controller, "rmteamservice", service);
        RmTeams input = new RmTeams(null, 1, 2, 3, 4, 25);
        RmTeams existing = new RmTeams(null, 1, 2, 3, 4, 10);
        when(service.findRmteam(input)).thenReturn(Collections.singletonList(existing));

        ReflectionTestUtils.invokeMethod(controller, "saveTeam", input);

        assertEquals(35, existing.getAllocation());
        verify(service).saveOrUpdate(existing);

        RmTeamsController nullRowController = new RmTeamsController();
        RmTeamsServices nullRowService = mock(RmTeamsServices.class);
        ReflectionTestUtils.setField(nullRowController, "rmteamservice", nullRowService);
        when(nullRowService.findRmteam(input)).thenReturn(Collections.singletonList(null));
        ReflectionTestUtils.invokeMethod(nullRowController, "saveTeam", input);
        verify(nullRowService, never()).saveOrUpdate(input);
    }
}
