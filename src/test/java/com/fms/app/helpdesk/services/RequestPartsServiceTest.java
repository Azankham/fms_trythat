package com.fms.app.helpdesk.services;

import com.fms.app.helpdesk.models.Parts;
import com.fms.app.helpdesk.models.RequestParts;
import com.fms.app.helpdesk.repository.RequestPartsRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestPartsServiceTest {

    @Mock
    private RequestPartsRepository requestPartsRepository;

    @Mock
    private AuthorizeUserInfo userInfo;

    @Mock
    private PartsService partsService;

    @InjectMocks
    private RequestPartsService requestPartsService;


    // ==========================================
    // 1. saveOrUpdate()
    // ==========================================

    @Test
    void testSaveOrUpdateWhenAddedByIsNull() {

        RequestParts data = new RequestParts();

        UserDetailsImpl user = mock(UserDetailsImpl.class);

        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(10);

        requestPartsService.saveOrUpdate(data);

        assertEquals(10, data.getAddedBy());

        verify(requestPartsRepository).save(data);
    }


    @Test
    void testSaveOrUpdateWhenAddedByIsZero() {

        RequestParts data = new RequestParts();
        data.setAddedBy(0);

        UserDetailsImpl user = mock(UserDetailsImpl.class);

        when(userInfo.getUserIfo()).thenReturn(user);
        when(user.getUserId()).thenReturn(20);

        requestPartsService.saveOrUpdate(data);

        assertEquals(20, data.getAddedBy());

        verify(requestPartsRepository).save(data);
    }


    @Test
    void testSaveOrUpdateWhenAddedByAlreadyExists() {

        RequestParts data = new RequestParts();
        data.setAddedBy(5);

        requestPartsService.saveOrUpdate(data);

        assertEquals(5, data.getAddedBy());

        verify(requestPartsRepository).save(data);

        verify(userInfo, never()).getUserIfo();
    }


    // ==========================================
    // 2. getByRequestId()
    // ==========================================

    @Test
    void testGetByRequestId() {

        int requestId = 101;

        List<RequestParts> mockData = Arrays.asList(
                new RequestParts(),
                new RequestParts()
        );

        when(requestPartsRepository.findByRequestId(requestId))
                .thenReturn(mockData);

        List<RequestParts> result =
                requestPartsService.getByRequestId(requestId);

        assertEquals(2, result.size());

        verify(requestPartsRepository).findByRequestId(requestId);
    }


    // ==========================================
    // 3. deleteById()
    // ==========================================

    @Test
    void testDeleteById() {

        int id = 1;

        requestPartsService.deleteById(id);

        verify(requestPartsRepository).deleteById(id);
    }


    // ==========================================
    // 4. getById()
    // ==========================================

    @Test
    void testGetByIdWhenRecordExists() {

        int id = 1;

        RequestParts data = new RequestParts();

        when(requestPartsRepository.findById(id))
                .thenReturn(Optional.of(data));

        RequestParts result = requestPartsService.getById(id);

        assertNotNull(result);
        assertSame(data, result);

        verify(requestPartsRepository).findById(id);
    }


    @Test
    void testGetByIdWhenRecordDoesNotExist() {

        int id = 2;

        when(requestPartsRepository.findById(id))
                .thenReturn(Optional.empty());

        RequestParts result = requestPartsService.getById(id);

        assertNull(result);

        verify(requestPartsRepository).findById(id);
    }


    // ==========================================
    // 5. checkIsPartExist()
    // ==========================================

    @Test
    void testCheckIsPartExistWhenTrue() {

        when(requestPartsRepository.existsByRequestIdAndPartId(101, 5))
                .thenReturn(true);

        boolean result =
                requestPartsService.checkIsPartExist(101, 5);

        assertTrue(result);
    }


    @Test
    void testCheckIsPartExistWhenFalse() {

        when(requestPartsRepository.existsByRequestIdAndPartId(101, 5))
                .thenReturn(false);

        boolean result =
                requestPartsService.checkIsPartExist(101, 5);

        assertFalse(result);
    }


    // ==========================================
    // 6. updatePartUsage()
    // ==========================================

    @Test
    void testUpdatePartUsageWhenRequestPartsAreEmpty() {

        int requestId = 101;

        when(requestPartsRepository.findByRequestId(requestId))
                .thenReturn(Collections.emptyList());

        requestPartsService.updatePartUsage(requestId);

        verify(requestPartsRepository).findByRequestId(requestId);

        verify(partsService, never()).getByPartId(anyInt());

        verify(partsService, never()).saveOrUpdate(any(Parts.class));
    }


    @Test
    void testUpdatePartUsageWhenActualQuantityIsNull() {

        int requestId = 101;

        RequestParts requestPart = new RequestParts();

        requestPart.setPartId(5);
        requestPart.setReqQuantity(5);
        requestPart.setActualQuantityUsed(null);

        Parts part = new Parts();

        part.setQutOnHand(20);

        when(requestPartsRepository.findByRequestId(requestId))
                .thenReturn(Arrays.asList(requestPart));

        when(partsService.getByPartId(5))
                .thenReturn(part);

        requestPartsService.updatePartUsage(requestId);

        // 20 + (5 - 0) = 25
        assertEquals(25, part.getQutOnHand());

        verify(partsService).getByPartId(5);

        verify(partsService).saveOrUpdate(part);
    }


    @Test
    void testUpdatePartUsageWhenActualQuantityExists() {

        int requestId = 101;

        RequestParts requestPart = new RequestParts();

        requestPart.setPartId(5);
        requestPart.setReqQuantity(5);
        requestPart.setActualQuantityUsed(3);

        Parts part = new Parts();

        part.setQutOnHand(20);

        when(requestPartsRepository.findByRequestId(requestId))
                .thenReturn(Arrays.asList(requestPart));

        when(partsService.getByPartId(5))
                .thenReturn(part);

        requestPartsService.updatePartUsage(requestId);

        // 20 + (5 - 3) = 22
        assertEquals(22, part.getQutOnHand());

        verify(partsService).getByPartId(5);

        verify(partsService).saveOrUpdate(part);
    }


    // ==========================================
    // 7. getByRequestIdAndPartId()
    // ==========================================

    @Test
    void testGetByRequestIdAndPartId() {

        int requestId = 101;
        int partId = 5;

        RequestParts data = new RequestParts();

        when(requestPartsRepository.findByRequestIdAndPartId(
                requestId, partId))
                .thenReturn(data);

        RequestParts result =
                requestPartsService.getByRequestIdAndPartId(
                        requestId, partId);

        assertNotNull(result);
        assertSame(data, result);

        verify(requestPartsRepository)
                .findByRequestIdAndPartId(requestId, partId);
    }

}