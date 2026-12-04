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

import com.fms.app.helpdesk.models.RequestOtherCost;
import com.fms.app.helpdesk.repository.RequestOtherCostRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;

@ExtendWith(MockitoExtension.class)
class RequestOtherCostServiceTest {
    @Mock private RequestOtherCostRepository repository;
    @Mock private AuthorizeUserInfo userInfo;
    @Mock private UserDetailsImpl user;
    @InjectMocks private RequestOtherCostService service;

    @Test
    void appliesCurrentUserAndDelegatesCostOperations() {
        RequestOtherCost data = new RequestOtherCost();
        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(20);
        when(repository.save(data)).thenReturn(data);
        when(repository.findAll()).thenReturn(Arrays.asList(data));
        when(repository.findByRequestId(10)).thenReturn(Arrays.asList(data));
        when(repository.findById(1)).thenReturn(Optional.of(data));
        when(repository.existsByRequestIdAndCostTypeId(10, 3)).thenReturn(true);

        assertSame(data, service.saveOrUpdate(data));
        assertEquals(20, data.getEnteredBy());
        assertEquals(1, service.getAllRequestOtherCost().size());
        assertSame(data, service.getByRequestId(10).get(0));
        assertSame(data, service.getById(1));
        assertTrue(service.checkCostTypeExist(10, 3));
        service.deleteByRequestOtherCostId(data);
        verify(repository).delete(data);
    }
}
