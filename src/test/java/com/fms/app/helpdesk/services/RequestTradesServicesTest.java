package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.RequestTrades;
import com.fms.app.helpdesk.repository.RequestTradesRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;

@ExtendWith(MockitoExtension.class)
class RequestTradesServicesTest {
    @Mock private RequestTradesRepository repository;
    @Mock private AuthorizeUserInfo userInfo;
    @Mock private UserDetailsImpl user;
    @InjectMocks private RequestTradesServices service;

    @Test
    void assignsCurrentUserAndDelegatesRequestTradeOperations() {
        RequestTrades data = new RequestTrades();
        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(8);
        when(repository.findById(3)).thenReturn(Optional.of(data));
        when(repository.findAllByRequestId(17)).thenReturn(Arrays.asList(data));
        when(repository.existsByRequestIdAndTradeId(17, 4)).thenReturn(true);
        when(repository.findByRequestIdAndTradeId(17, 4)).thenReturn(data);

        service.saveOrUpdate(data);
        assertEquals(8, data.getAddedBy());
        assertSame(data, service.getById(3));
        assertSame(data, service.getAllByRequestId(17).get(0));
        assertTrue(service.checkTradeExists(17, 4));
        assertSame(data, service.getByRequestIdAndTradeId(17, 4));
        service.deleteById(3);
        verify(repository).save(data);
        verify(repository).deleteById(3);
    }

    @Test
    void preservesAnExistingAddedByValue() {
        RequestTrades data = new RequestTrades();
        data.setAddedBy(15);

        service.saveOrUpdate(data);

        assertEquals(15, data.getAddedBy());
        verify(userInfo, never()).getUserIfo();
        verify(repository).save(data);
    }

    @Test
    void assignsCurrentUserWhenAddedByIsZero() {
        RequestTrades data = new RequestTrades();
        data.setAddedBy(0);
        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(8);

        service.saveOrUpdate(data);

        assertEquals(8, data.getAddedBy());
        verify(repository).save(data);
    }
}
