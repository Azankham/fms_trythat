package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.RequestTechnicianLog;
import com.fms.app.helpdesk.repository.RequestTechnicianLogRepository;

@ExtendWith(MockitoExtension.class)
class RequestTechnicianLogServiceTest {
    @Mock private RequestTechnicianLogRepository repository;
    @InjectMocks private RequestTechnicianLogService service;

    @Test
    void delegatesTechnicianLogOperations() {
        RequestTechnicianLog log = new RequestTechnicianLog();
        when(repository.save(log)).thenReturn(log);
        when(repository.findAll()).thenReturn(Arrays.asList(log));
        when(repository.findByRequestId(17)).thenReturn(Arrays.asList(log));
        when(repository.findById(3)).thenReturn(Optional.of(log));

        assertSame(log, service.saveOrUpdate(log));
        assertSame(log, service.getAllRequestTechnicianLog().get(0));
        assertSame(log, service.getByRequestId(17).get(0));
        assertSame(log, service.getById(3));
        service.deleteByRequestId(log);
        verify(repository).delete(log);
    }
}
