package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.fms.app.helpdesk.models.Holidays;
import com.fms.app.helpdesk.repository.IHolidaysRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class HolidayServiceTest {
    @Mock private IHolidaysRepository repository;
    @Mock private EntityManager entityManager;
    @InjectMocks private HolidayService service;

    @org.junit.jupiter.api.BeforeEach
    void injectEntityManager() {
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
    }

    @Test
    void delegatesHolidayOperations() {
        Holidays holiday = new Holidays();
        Date date = new Date();
        when(repository.findAll()).thenReturn(Arrays.asList(holiday));
        when(repository.findByHolidayDate(any(Date.class))).thenReturn(holiday);
        when(repository.existsByHolidayDate(date)).thenReturn(true);

        service.saveOrUpdate(holiday);
        assertEquals(1, service.getAllHolidays().size());
        when(repository.findById(1)).thenReturn(Optional.of(holiday));
        assertSame(holiday, service.getAllHolidayById(1));
        assertSame(holiday, service.getHolidayByDate("2026-12-03"));
        assertNotNull(service.getHolidayByDate("not-a-date"));
        assertTrue(service.checkHoiday(date));
        assertTrue(service.checkHolidayDate(date));
        service.deleteHoliday(1);

        verify(repository).save(holiday);
        verify(repository).deleteById(1);
    }

    @Test
    void paginatesHolidaysInBothSortDirections() {
        Holidays holiday = new Holidays();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(3);
        pagination.setSortBy(new String[] { "holidayDate" });
        filter.setPaginationDTO(pagination);
        Page<Holidays> page = new PageImpl<>(Arrays.asList(holiday), PageRequest.of(0, 3), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<Holidays> ascending = service.getAllHolidaysPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<Holidays> descending = service.getAllHolidaysPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), captor.capture());
        assertEquals(Sort.Direction.ASC, captor.getAllValues().get(0).getSort().getOrderFor("holidayDate").getDirection());
        assertEquals(Sort.Direction.DESC, captor.getAllValues().get(1).getSort().getOrderFor("holidayDate").getDirection());
    }

    @Test
    void convertsFutureHolidayDatesToLocalDates() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(contains("2026-12-01"))).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList(java.sql.Date.valueOf("2026-12-24")));

        assertEquals(Arrays.asList(java.time.LocalDate.of(2026, 12, 24)),
                service.getHolidayDateList(java.time.LocalDate.of(2026, 12, 1)));

        when(query.getResultList()).thenReturn(Collections.emptyList());
        assertTrue(service.getHolidayDateList(java.time.LocalDate.of(2026, 12, 1)).isEmpty());
    }
}
