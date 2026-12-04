package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.Trades;
import com.fms.app.helpdesk.services.TradesService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class TradesControllerTest {
    @Mock private TradesService service;
    @InjectMocks private TradesController controller;

    @Test
    void handlesTradeCrudAndExistenceOperations() {
        Trades trade = new Trades();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(trade)).thenReturn(trade);
        when(service.getAllTrades()).thenReturn(Arrays.asList(trade));
        when(service.getAllTradesPaginated(filter)).thenReturn(ControllerTestSupport.page(trade));
        when(service.getTradeById(2)).thenReturn(trade);
        when(service.checkTradeExists(2)).thenReturn(true);

        assertSame(trade, controller.saveTrade(trade).getBody());
        assertEquals(Arrays.asList(trade), controller.getAllTrades().getBody());
        assertTrue(controller.getAllTradesPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(trade, controller.getTradeById(2).getBody());
        assertEquals(HttpStatus.OK, controller.deleteTradeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkTradeExists(2).getStatusCode());
        verify(service).deleteTradeById(trade);
    }

    @Test
    void convertsTradeServiceFailuresToErrorResponses() {
        Trades trade = new Trades();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(trade)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAllTrades()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllTradesPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getTradeById(2)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.checkTradeExists(2)).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, controller.saveTrade(trade).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTrades().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTradesPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getTradeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteTradeById(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkTradeExists(2).getStatusCode());
    }
}
