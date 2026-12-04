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

import com.fms.app.helpdesk.models.RequestTools;
import com.fms.app.helpdesk.repository.RequestToolsRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;

@ExtendWith(MockitoExtension.class)
class RequestToolsServiceTest {
    @Mock private RequestToolsRepository repository;
    @Mock private AuthorizeUserInfo userInfo;
    @Mock private UserDetailsImpl user;
    @InjectMocks private RequestToolsService service;

    @Test
    void assignsCurrentUserAndDelegatesRequestToolOperations() {
        RequestTools data = new RequestTools();
        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(8);
        when(repository.save(data)).thenReturn(data);
        when(repository.findAll()).thenReturn(Arrays.asList(data));
        when(repository.findByRequestId(17)).thenReturn(Arrays.asList(data));
        when(repository.findById(3)).thenReturn(Optional.of(data));
        when(repository.existsByRequestIdAndToolId(17, 4)).thenReturn(true);
        when(repository.findByRequestIdAndToolId(17, 4)).thenReturn(data);

        assertSame(data, service.saveOrUpdate(data));
        assertEquals(8, data.getAddedBy());
        assertEquals(1, service.getAllRequestTools().size());
        assertSame(data, service.getByRequestId(17).get(0));
        assertSame(data, service.getById(3));
        assertTrue(service.checkIsToolsExist(17, 4));
        assertSame(data, service.getByRequestAndToolId(17, 4));
        service.deleteByRequestId(data);
        verify(repository).delete(data);
    }

    @Test
    void preservesAnExistingAddedByValueAndAssignsUserForZero() {
        RequestTools existing = new RequestTools();
        existing.setAddedBy(15);
        RequestTools emptyValue = new RequestTools();
        emptyValue.setAddedBy(0);
        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(8);
        when(repository.save(any(RequestTools.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.saveOrUpdate(existing);
        service.saveOrUpdate(emptyValue);

        assertEquals(15, existing.getAddedBy());
        assertEquals(8, emptyValue.getAddedBy());
        verify(userInfo, times(1)).getUserIfo();
    }
}
