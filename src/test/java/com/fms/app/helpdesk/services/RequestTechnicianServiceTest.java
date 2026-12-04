package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.RequestTechnician;
import com.fms.app.helpdesk.models.CraftsPerson;
import com.fms.app.helpdesk.models.WorkTeams;
import com.fms.app.helpdesk.models.Wr;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.helpdesk.repository.RequestTechnicianRepository;
import com.fms.app.notification.controllers.RequestNotificationsController;
import org.modelmapper.ModelMapper;

@ExtendWith(MockitoExtension.class)
class RequestTechnicianServiceTest {
    @Mock private RequestTechnicianRepository repository;
    @Mock private RequestStepsLogService requestStepsLogService;
    @Mock private CraftsPersonService technicianService;
    @Mock private RequestNotificationsController notificationsController;
    @Mock private WrServices wrService;
    @Mock private ModelMapper mapper;
    @Mock private SlaResponseParametersServices slaResponseParametersService;
    @InjectMocks private RequestTechnicianService service;

    @Test
    void delegatesRequestTechnicianOperationsWithoutResendingOnUnchangedTechnician() {
        RequestTechnician technician = new RequestTechnician();
        technician.setRequestTechnicianId(2);
        technician.setTechnicianId(5);
        when(repository.findByRequestTechnicianId(2)).thenReturn(technician);
        when(repository.save(technician)).thenReturn(technician);
        when(repository.findAll()).thenReturn(Arrays.asList(technician));
        when(repository.findByRequestId(17)).thenReturn(Arrays.asList(technician));
        when(repository.findById(2)).thenReturn(Optional.of(technician));
        when(repository.existsByRequestIdAndTechnicianId(17, 5)).thenReturn(true);
        when(repository.findByRequestIdAndTechnicianId(17, 5)).thenReturn(technician);

        assertSame(technician, service.saveOrUpdate(technician));
        assertSame(technician, service.getAllRequestTechnician().get(0));
        assertSame(technician, service.getByRequestId(17).get(0));
        assertSame(technician, service.getById(2));
        assertTrue(service.checkIsTechnicianExist(17, 5));
        assertSame(technician, service.getByRequestIdandTechnicianId(17, 5));
        service.deleteByRequestId(technician);
        verify(repository).delete(technician);
    }

    @Test
    void notifiesWhenCreatingOrChangingTechnicianAssignments() {
        CraftsPerson craftsperson = new CraftsPerson();
        craftsperson.setCfId(5);
        craftsperson.setEmail("tech@example.test");
        Wr request = new Wr();
        WrDto requestDto = new WrDto();
        when(repository.save(any(RequestTechnician.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(wrService.getWrId(17)).thenReturn(request);
        when(mapper.map(request, WrDto.class)).thenReturn(requestDto);
        when(technicianService.getCraftspersonById(5)).thenReturn(craftsperson);

        RequestTechnician created = new RequestTechnician();
        created.setRequestId(17);
        created.setTechnicianId(5);
        service.saveOrUpdate(created);
        RequestTechnician explicitlyNew = new RequestTechnician();
        explicitlyNew.setRequestTechnicianId(0);
        explicitlyNew.setRequestId(17);
        explicitlyNew.setTechnicianId(5);
        service.saveOrUpdate(explicitlyNew);
        RequestTechnician invalidId = new RequestTechnician();
        invalidId.setRequestTechnicianId(-1);
        service.saveOrUpdate(invalidId);
        verify(notificationsController, times(2)).sendNotificationforRequest(
                requestDto, Arrays.asList("tech@example.test"), "Assigned");

        RequestTechnician previous = new RequestTechnician();
        previous.setRequestTechnicianId(3);
        previous.setTechnicianId(4);
        RequestTechnician changed = new RequestTechnician();
        changed.setRequestTechnicianId(3);
        changed.setTechnicianId(5);
        changed.setRequestId(17);
        when(repository.findByRequestTechnicianId(3)).thenReturn(previous);
        service.saveOrUpdate(changed);
        verify(notificationsController, times(3)).sendNotificationforRequest(
                requestDto, Arrays.asList("tech@example.test"), "Assigned");
    }

    @Test
    void assignsTechniciansDirectlyAndThroughTeamMembership() {
        CraftsPerson technician = new CraftsPerson();
        technician.setCfId(5);
        technician.setEmail("tech@example.test");
        Wr request = new Wr();
        WrDto requestDto = new WrDto();
        requestDto.setWrId(17);
        when(technicianService.getCraftspersonById(5)).thenReturn(technician);
        when(wrService.getWrId(17)).thenReturn(request);
        when(mapper.map(request, WrDto.class)).thenReturn(new WrDto());
        when(repository.save(any(RequestTechnician.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.AssignResponsibleTechnicians(2, 5, 1.5, requestDto);
        verify(notificationsController, times(2)).sendNotificationforRequest(
                any(WrDto.class), anyList(), eq("Assigned"));

        WorkTeams noTechnician = new WorkTeams();
        noTechnician.setEmId(9);
        WorkTeams teamTechnician = new WorkTeams();
        teamTechnician.setCfId(5);
        teamTechnician.setEmId(0);
        teamTechnician.setTeamId(8);
        when(requestStepsLogService.getTeamsByTeamId(4)).thenReturn(Arrays.asList(noTechnician, teamTechnician));
        service.AssignResponsibleTechnicians(4, null, 2.5, requestDto);
        verify(requestStepsLogService).getTeamsByTeamId(4);
        verify(notificationsController, times(4)).sendNotificationforRequest(
                any(WrDto.class), anyList(), eq("Assigned"));

        when(requestStepsLogService.getTeamsByTeamId(6)).thenReturn(java.util.Collections.emptyList());
        service.AssignResponsibleTechnicians(6, null, 1.0, requestDto);
        verify(notificationsController, times(5)).sendNotificationforRequest(
                any(WrDto.class), anyList(), eq("Assigned"));
    }

    @Test
    void updatesCompletionOnlyForValidRequestAssignments() {
        RequestTechnician assignment = new RequestTechnician();
        assignment.setRequestId(17);
        assignment.setTechnicianId(5);
        Wr completed = new Wr();
        completed.setWrId(17);
        completed.setDateCompleted(java.sql.Date.valueOf("2026-12-01"));
        completed.setTimeCompleted(java.sql.Time.valueOf("10:30:00"));
        when(repository.findByRequestIdAndTechnicianId(17, 5)).thenReturn(assignment);

        service.updateRequestTechncian(completed, 5);

        assertEquals(completed.getDateCompleted(), assignment.getCompleteDate());
        assertEquals(completed.getTimeCompleted(), assignment.getCompleteTime());
        verify(repository).save(assignment);

        RequestTechnician invalid = new RequestTechnician();
        invalid.setRequestId(0);
        invalid.setTechnicianId(0);
        when(repository.findByRequestIdAndTechnicianId(17, 6)).thenReturn(invalid);
        service.updateRequestTechncian(completed, 6);
        verify(repository, times(1)).save(any(RequestTechnician.class));

        RequestTechnician incomplete = new RequestTechnician();
        incomplete.setRequestId(17);
        incomplete.setTechnicianId(0);
        when(repository.findByRequestIdAndTechnicianId(17, 7)).thenReturn(incomplete);
        service.updateRequestTechncian(completed, 7);
        verify(repository, times(1)).save(any(RequestTechnician.class));
    }
}
