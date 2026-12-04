package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.fms.app.helpdesk.models.HelpDeskProblemDescription;
import com.fms.app.helpdesk.repository.HelpDeskPdRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class HelpDeskPdServiceTest {
    @Mock private HelpDeskPdRepository repository;
    @InjectMocks private HelpDeskPdService service;

    @Test
    void delegatesProblemDescriptionOperations() {
        HelpDeskProblemDescription data = new HelpDeskProblemDescription();
        when(repository.findAll()).thenReturn(Arrays.asList(data));
        when(repository.findById(1)).thenReturn(Optional.of(data));
        when(repository.existsByPdDescription("Leak")).thenReturn(true);

        service.saveOrUpdate(data);
        assertEquals(1, service.getAllPd().size());
        assertSame(data, service.getByPdId(1));
        assertTrue(service.checkPdExist("Leak"));
        service.deleteById(1);

        verify(repository).save(data);
        verify(repository).deleteById(1);
    }

    @Test
    void paginatesProblemDescriptionsInBothSortDirections() {
        HelpDeskProblemDescription data = new HelpDeskProblemDescription();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(4);
        pagination.setSortBy(new String[] { "pdDescription" });
        filter.setPaginationDTO(pagination);
        Page<HelpDeskProblemDescription> page = new PageImpl<>(Arrays.asList(data), PageRequest.of(0, 4), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<HelpDeskProblemDescription> ascending = service.getAllPdPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<HelpDeskProblemDescription> descending = service.getAllPdPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("pdDescription").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("pdDescription").getDirection());
    }
}
