package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.RequestLog;
import com.fms.app.helpdesk.repository.RequestLogRepository;

@ExtendWith(MockitoExtension.class)
class RequestLogServicesTest {
    @Mock private RequestLogRepository repository;
    @InjectMocks private RequestLogServices service;

    @Test
    void savesAndRetrievesLogsForARequest() {
        RequestLog log = new RequestLog();
        when(repository.save(log)).thenReturn(log);
        when(repository.findAllByRequestId(17)).thenReturn(Arrays.asList(log));

        assertSame(log, service.saveOrUpdate(log));
        assertSame(log, service.getAllRequestLogByRequestId(17).get(0));
    }
}
