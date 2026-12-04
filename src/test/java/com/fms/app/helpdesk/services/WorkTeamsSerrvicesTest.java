package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.WorkTeams;
import com.fms.app.helpdesk.repository.WorkTeamsRepository;
import com.fms.app.reservation.services.ReservationNativeQueryServices;

@ExtendWith(MockitoExtension.class)
class WorkTeamsSerrvicesTest {
    @Mock private WorkTeamsRepository repository;
    @Mock private ReservationNativeQueryServices nativeQueryServices;
    @Mock private EntityManager entityManager;
    @InjectMocks private WorkTeamsSerrvices service;

    @Test
    void savesAndRetrievesWorkTeamAssignments() {
        WorkTeams assignment = new WorkTeams();
        when(repository.findAllByTeamId(9)).thenReturn(Arrays.asList(assignment));

        service.saveOrUpdate(Arrays.asList(assignment));
        assertSame(assignment, service.getAllByTeamId(9).get(0));

        verify(repository).saveAll(Arrays.asList(assignment));
    }

    @Test
    void deletesAssignmentsUsingAllIdRestrictions() {
        Query query = mock(Query.class);
        when(nativeQueryServices.createIdRestriction("team_id", 2)).thenReturn(" AND team_id = 2");
        when(nativeQueryServices.createIdRestriction("cf_id", 3)).thenReturn(" AND cf_id = 3");
        when(nativeQueryServices.createIdRestriction("em_id", null)).thenReturn(" AND em_id IS NULL");
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.executeUpdate()).thenReturn(1);

        service.delete(2, 3, null);

        verify(entityManager).createNativeQuery(
                "delete from work_teams where (1=1)  AND team_id = 2 AND cf_id = 3 AND em_id IS NULL");
        verify(query).executeUpdate();
    }
}
