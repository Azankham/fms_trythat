package com.fms.app.requestTimeLogService;

import com.fms.app.requestTimeLog.model.RequestTimeLog;
import com.fms.app.requestTimeLogRepository.RequestTimeLogRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestTimeLogServiceTest {

    @Mock
    private RequestTimeLogRepository requestTimeLogRepo;

    @InjectMocks
    private RequestTimeLogService requestTimeLogService;

    // Test 1: Save RequestTimeLog
    @Test
    void testSaveOrUpdate() {

        RequestTimeLog data = new RequestTimeLog();

        when(requestTimeLogRepo.save(data)).thenReturn(data);

        RequestTimeLog result = requestTimeLogService.saveOrUpdate(data);

        assertSame(data, result);

        verify(requestTimeLogRepo).save(data);
    }

    // Test 2: Repository returns a list
    @Test
    void testGetByRequestTimeLogById() {

        int requestId = 101;

        List<RequestTimeLog> mockData =
                Arrays.asList(new RequestTimeLog(), new RequestTimeLog());

        when(requestTimeLogRepo.findByRequestId(requestId))
                .thenReturn(mockData);

        List<RequestTimeLog> result =
                requestTimeLogService.getByRequestTimeLogById(requestId);

        assertEquals(2, result.size());

        verify(requestTimeLogRepo).findByRequestId(requestId);
    }

    // Test 3: Repository returns null
    @Test
    void testGetByRequestTimeLogByIdWhenNull() {

        int requestId = 101;

        when(requestTimeLogRepo.findByRequestId(requestId))
                .thenReturn(null);

        List<RequestTimeLog> result =
                requestTimeLogService.getByRequestTimeLogById(requestId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}