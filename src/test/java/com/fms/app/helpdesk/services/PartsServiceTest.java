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

import com.fms.app.helpdesk.models.Parts;
import com.fms.app.helpdesk.repository.IPartsRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class PartsServiceTest {
    @Mock private IPartsRepository repository;
    @InjectMocks private PartsService service;

    @Test
    void delegatesPartsOperations() {
        Parts part = new Parts();
        when(repository.save(part)).thenReturn(part);
        when(repository.findAll()).thenReturn(Arrays.asList(part));
        when(repository.findById(1)).thenReturn(Optional.of(part));
        when(repository.findByPartCode("P-1")).thenReturn(part);
        when(repository.existsByPartCode("P-1")).thenReturn(true);

        assertSame(part, service.saveOrUpdate(part));
        assertEquals(1, service.getAllParts().size());
        assertSame(part, service.getByPartId(1));
        assertSame(part, service.getByPartCode("P-1"));
        assertTrue(service.isExistsPartsByPartCode("P-1"));
        service.deleteByPartCode(part);
        verify(repository).delete(part);
    }

    @Test
    void paginatesPartsInBothSortDirections() {
        Parts part = new Parts();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(3);
        pagination.setSortBy(new String[] { "partCode" });
        filter.setPaginationDTO(pagination);
        Page<Parts> page = new PageImpl<>(Arrays.asList(part), PageRequest.of(0, 3), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<Parts> ascending = service.getAllPartsPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<Parts> descending = service.getAllPartsPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("partCode").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("partCode").getDirection());
    }
}
