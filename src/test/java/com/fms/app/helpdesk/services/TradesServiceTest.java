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

import com.fms.app.helpdesk.models.Trades;
import com.fms.app.helpdesk.repository.TradesRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class TradesServiceTest {
    @Mock private TradesRepository repository;
    @InjectMocks private TradesService service;

    @Test
    void delegatesTradeOperations() {
        Trades trade = new Trades();
        when(repository.save(trade)).thenReturn(trade);
        when(repository.findAll()).thenReturn(Arrays.asList(trade));
        when(repository.findById(4)).thenReturn(Optional.of(trade));
        when(repository.existsById(4)).thenReturn(true);

        assertSame(trade, service.saveOrUpdate(trade));
        assertEquals(1, service.getAllTrades().size());
        assertSame(trade, service.getTradeById(4));
        assertTrue(service.checkTradeExists(4));
        service.deleteTradeById(trade);
        verify(repository).delete(trade);
    }

    @Test
    void paginatesTradesInBothSortDirections() {
        Trades trade = new Trades();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(5);
        pagination.setSortBy(new String[] { "tradeCode" });
        filter.setPaginationDTO(pagination);
        Page<Trades> page = new PageImpl<>(Arrays.asList(trade), PageRequest.of(0, 5), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<Trades> ascending = service.getAllTradesPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<Trades> descending = service.getAllTradesPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("tradeCode").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("tradeCode").getDirection());
    }
}
