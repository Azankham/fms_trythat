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

import com.fms.app.helpdesk.models.ToolType;
import com.fms.app.helpdesk.repository.ToolTypeRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class ToolTypeServicesTest {
    @Mock private ToolTypeRepository repository;
    @InjectMocks private ToolTypeServices service;

    @Test
    void delegatesToolTypeOperations() {
        ToolType type = new ToolType();
        when(repository.save(type)).thenReturn(type);
        when(repository.findAll()).thenReturn(Arrays.asList(type));
        when(repository.findById(4)).thenReturn(Optional.of(type));
        when(repository.existsById(4)).thenReturn(true);

        assertSame(type, service.saveOrUpdate(type));
        assertEquals(1, service.getAll().size());
        assertSame(type, service.getById(4));
        assertTrue(service.checkToolTypeExists(4));
        service.deleteToolType(4);
        verify(repository).deleteById(4);
    }

    @Test
    void paginatesToolTypesInBothSortDirections() {
        ToolType type = new ToolType();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(5);
        pagination.setSortBy(new String[] { "toolType" });
        filter.setPaginationDTO(pagination);
        Page<ToolType> page = new PageImpl<>(Arrays.asList(type), PageRequest.of(0, 5), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<ToolType> ascending = service.getAllPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<ToolType> descending = service.getAllPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("toolType").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("toolType").getDirection());
    }
}
