package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.fms.app.helpdesk.models.Team;
import com.fms.app.helpdesk.repository.TeamRepository;
import com.fms.app.reservation.services.ReservationNativeQueryServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class TeamServicesTest {
    @Mock private TeamRepository repository;
    @Mock private ReservationNativeQueryServices nativeQueryServices;
    @Mock private EntityManager entityManager;
    @InjectMocks private TeamServices service;

    @Test
    void delegatesTeamCrudOperations() {
        Team team = new Team();
        when(repository.findAll()).thenReturn(Arrays.asList(team));
        when(repository.findById(4)).thenReturn(Optional.of(team));
        when(repository.existsByTeamId(4)).thenReturn(true);

        service.saveOrUpdate(team);
        assertEquals(1, service.getAll().size());
        assertSame(team, service.getById(4));
        assertTrue(service.checkToolExists(4));
        service.deleteById(4);

        verify(repository).save(team);
        verify(repository).deleteById(4);
    }

    @Test
    void paginatesTeamsInBothSortDirections() {
        Team team = new Team();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(3);
        pagination.setSortBy(new String[] { "teamName" });
        filter.setPaginationDTO(pagination);
        Page<Team> page = new PageImpl<>(Arrays.asList(team), PageRequest.of(0, 3), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<Team> ascending = service.getAllPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<Team> descending = service.getAllPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), pageable.capture());
        assertEquals(Sort.Direction.ASC, pageable.getAllValues().get(0).getSort().getOrderFor("teamName").getDirection());
        assertEquals(Sort.Direction.DESC, pageable.getAllValues().get(1).getSort().getOrderFor("teamName").getDirection());
    }

    @Test
    void queriesAssignedAndUnassignedTeamsAndTeamTypes() {
        Team team = new Team();
        Query query = mock(Query.class);
        when(nativeQueryServices.createIdRestriction("cf_id", 5)).thenReturn(" AND cf_id = 5");
        when(nativeQueryServices.createIdRestriction("em_id", 8)).thenReturn(" AND em_id = 8");
        when(entityManager.createNativeQuery(anyString(), eq(Team.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList(team), Collections.emptyList(),
                Arrays.asList(team), Collections.emptyList(), Arrays.asList(team), Collections.emptyList(),
                Arrays.asList(team), Collections.emptyList());

        assertSame(team, service.getUnAssignedTeams(5, 8, "Technician").get(0));
        assertNull(service.getUnAssignedTeams(5, 8, "Technician"));
        assertSame(team, service.getAssignedTeams(5, 8).get(0));
        assertNull(service.getAssignedTeams(5, 8));
        assertSame(team, service.getTeamsHavingTechnicians().get(0));
        assertTrue(service.getTeamsHavingTechnicians().isEmpty());
        assertSame(team, service.getTeamsHavingEmployes().get(0));
        assertTrue(service.getTeamsHavingEmployes().isEmpty());

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(8)).createNativeQuery(queryCaptor.capture(), eq(Team.class));
        assertTrue(queryCaptor.getAllValues().get(0).contains("team_type= 'Technician'"));
        assertTrue(queryCaptor.getAllValues().get(2).contains("team_id in"));
        assertEquals("SELECT * FROM team WHERE team_type ='Technician'", queryCaptor.getAllValues().get(4));
        assertEquals("SELECT * FROM team WHERE team_type = 'Employee'", queryCaptor.getAllValues().get(6));
    }
}
