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

import com.fms.app.helpdesk.models.CraftsPerson;
import com.fms.app.helpdesk.repository.CraftsPersonRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class CraftsPersonServiceTest {
    @Mock private CraftsPersonRepository repository;
    @Mock private EntityManager entityManager;
    @InjectMocks private CraftsPersonService service;

    @Test
    void savesListsGetsAndDeletesCraftspeople() {
        CraftsPerson person = new CraftsPerson();
        when(repository.save(person)).thenReturn(person);
        when(repository.findAll()).thenReturn(Arrays.asList(person));
        when(repository.findById(3)).thenReturn(Optional.of(person));
        when(repository.findById(4)).thenReturn(Optional.empty());

        assertSame(person, service.saveOrUpdate(person));
        assertSame(person, service.getAllCraftsperson().get(0));
        assertSame(person, service.getCraftspersonById(3));
        assertNotNull(service.getCraftspersonById(4));
        service.deleteCraftsperosn(person);

        verify(repository).delete(person);
    }

    @Test
    void paginatesCraftspeopleInBothSortDirections() {
        CraftsPerson person = new CraftsPerson();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(3);
        pagination.setSortBy(new String[] { "name" });
        filter.setPaginationDTO(pagination);
        Page<CraftsPerson> page = new PageImpl<>(Arrays.asList(person), PageRequest.of(0, 3), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<CraftsPerson> ascending = service.getAllCraftspersonPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<CraftsPerson> descending = service.getAllCraftspersonPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("name").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("name").getDirection());
    }

    @Test
    void getsTechniciansByTrade() {
        CraftsPerson technician = new CraftsPerson();
        when(repository.findAllByPrimaryTrade(4)).thenReturn(Arrays.asList(technician));

        assertSame(technician, service.getAllTechniciansByTradeId(4).get(0));
        verify(repository).findAllByPrimaryTrade(4);
    }

    @Test
    void buildsRestrictionsAndChecksExistingRecords() {
        when(repository.existsByName("Alex")).thenReturn(true);
        when(repository.existsByEmail("alex@example.test")).thenReturn(false);

        assertEquals("technician_id != 4", service.createRestriction("technician_id", 4));
        assertEquals("1=1", service.createRestriction("technician_id", null));
        assertTrue(service.getCraftspersonByCfNameAndComp("Alex"));
        assertFalse(service.getCraftspersonByEmail("alex@example.test"));
    }

    @Test
    void queriesUnassignedTechniciansAndReturnsAnEmptyListWhenNoneExist() {
        CraftsPerson technician = new CraftsPerson();
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(CraftsPerson.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList(technician), Collections.emptyList());

        assertSame(technician, service.getAllUnAssignTechnician(5).get(0));
        assertTrue(service.getAllUnAssignTechnician(null).isEmpty());

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(2)).createNativeQuery(captor.capture(), eq(CraftsPerson.class));
        assertTrue(captor.getAllValues().get(0).contains("technician_id != 5"));
        assertTrue(captor.getAllValues().get(1).contains("WHERE 1=1 AND technician_id IS NOT NULL"));
    }
}
