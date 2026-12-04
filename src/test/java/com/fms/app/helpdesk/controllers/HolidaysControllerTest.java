package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.Holidays;
import com.fms.app.helpdesk.services.HolidayService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class HolidaysControllerTest {
    @Mock private HolidayService service;
    @InjectMocks private HolidaysController controller;

    @Test
    void handlesHolidayEndpointsIncludingDateCheckAndPagination() {
        Holidays holiday = new Holidays();
        FilterDTOCopy filter = new FilterDTOCopy();
        Date date = new Date();
        when(service.getAllHolidays()).thenReturn(Arrays.asList(holiday));
        when(service.getAllHolidaysPaginated(filter)).thenReturn(ControllerTestSupport.page(holiday));
        when(service.getAllHolidayById(4)).thenReturn(holiday);
        when(service.getHolidayByDate("2026-12-04")).thenReturn(holiday);
        when(service.checkHolidayDate(date)).thenReturn(true);

        assertEquals(HttpStatus.OK, controller.saveHolidays(holiday).getStatusCode());
        assertEquals(Arrays.asList(holiday), controller.getHolidaysList().getBody());
        assertTrue(controller.getHolidaysListPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(holiday, controller.getHolidaysByCompIdList(4).getBody());
        assertSame(holiday, controller.getCallTypeById("2026-12-04").getBody());
        assertEquals(HttpStatus.OK, controller.deleteById(4).getStatusCode());
        assertTrue(controller.getHoliday(date));
        verify(service).deleteHoliday(4);
    }

    @Test
    void convertsHolidayServiceFailuresToErrorResponses() {
        Holidays holiday = new Holidays();
        FilterDTOCopy filter = new FilterDTOCopy();
        Date date = new Date();
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(holiday);
        when(service.getAllHolidays()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllHolidaysPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getAllHolidayById(4)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getHolidayByDate("2026-12-04")).thenThrow(new IllegalStateException("date failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteHoliday(4);
        when(service.checkHolidayDate(date)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, controller.saveHolidays(holiday).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getHolidaysList().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getHolidaysListPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getHolidaysByCompIdList(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getCallTypeById("2026-12-04").getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteById(4).getStatusCode());
        assertThrows(IllegalStateException.class, () -> controller.getHoliday(date));
    }
}
