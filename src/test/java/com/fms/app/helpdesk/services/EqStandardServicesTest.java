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

import com.fms.app.helpdesk.models.EqStandard;
import com.fms.app.helpdesk.repository.EqStandardRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class EqStandardServicesTest {
    @Mock private EqStandardRepository repository;
    @InjectMocks private EqStandardServices service;

    @Test
    void delegatesEquipmentStandardOperations() {
        EqStandard data = new EqStandard();
        when(repository.save(data)).thenReturn(data);
        when(repository.findAll()).thenReturn(Arrays.asList(data));
        when(repository.findById(1)).thenReturn(Optional.of(data));
        when(repository.findByEqStdContaining("STD")).thenReturn(Arrays.asList(data));
        when(repository.existsByEqStdId(1)).thenReturn(true);

        assertSame(data, service.saveOrUpdate(data));
        assertEquals(1, service.getAllEqStandards().size());
        assertSame(data, service.getEqStandardById(1));
        assertSame(data, service.getEqStandardByEqstd("STD").get(0));
        assertTrue(service.checkEqStandardExists(1));
        service.deleteEqStandard(data);

        verify(repository).delete(data);
    }

    @Test
    void paginatesEquipmentStandardsInBothSortDirections() {
        EqStandard data = new EqStandard();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(4);
        pagination.setSortBy(new String[] { "eqStd" });
        filter.setPaginationDTO(pagination);
        Page<EqStandard> page = new PageImpl<>(Arrays.asList(data), PageRequest.of(0, 4), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<EqStandard> ascending = service.getAllEqStandardsPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<EqStandard> descending = service.getAllEqStandardsPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("eqStd").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("eqStd").getDirection());
    }
}
