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

import com.fms.app.helpdesk.models.Tools;
import com.fms.app.helpdesk.repository.ToolsRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class ToolsServicesTest {
    @Mock private ToolsRepository repository;
    @InjectMocks private ToolsServices service;

    @Test
    void delegatesToolOperations() {
        Tools tool = new Tools();
        when(repository.findAll()).thenReturn(Arrays.asList(tool));
        when(repository.findById(4)).thenReturn(Optional.of(tool));
        when(repository.existsById(4)).thenReturn(true);

        service.saveOrUpdate(tool);
        assertEquals(1, service.getAll().size());
        assertSame(tool, service.getById(4));
        assertTrue(service.checkToolExists(4));
        service.deleteById(4);
        verify(repository).save(tool);
        verify(repository).deleteById(4);
    }

    @Test
    void paginatesToolsInBothSortDirections() {
        Tools tool = new Tools();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(5);
        pagination.setSortBy(new String[] { "tool" });
        filter.setPaginationDTO(pagination);
        Page<Tools> page = new PageImpl<>(Arrays.asList(tool), PageRequest.of(0, 5), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<Tools> ascending = service.getAllPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<Tools> descending = service.getAllPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("tool").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("tool").getDirection());
    }
}
