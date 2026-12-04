package com.fms.app.helpdesk.services;

import com.fms.app.helpdesk.models.ProblemType;
import com.fms.app.helpdesk.models.dto.ProblemTypeDto;
import com.fms.app.helpdesk.repository.ProblemTypeRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.utils.CommonConstant;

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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProblemTypeServicesTest {

    @Mock
    private ProblemTypeRepository problemTypeRepository;

    @Mock
    private AuthorizeUserInfo userInfo;

    @InjectMocks
    private ProblemTypeServices problemTypeServices;

    // ==========================================
    // 1. getAll()
    // ==========================================

    @Test
    void testGetAll() {

        List<ProblemType> mockData = Arrays.asList(
                new ProblemType(1, "Electrical", "Electrical issues", 1, null),
                new ProblemType(2, "Plumbing", "Plumbing issues", 2, null));

        when(problemTypeRepository.findAll()).thenReturn(mockData);

        List<ProblemType> result = problemTypeServices.getAll();

        assertEquals(2, result.size());
        assertSame(mockData, result);

        verify(problemTypeRepository).findAll();
    }

    // ==========================================
    // 2. saveOrUpdate()
    // ==========================================

    @Test
    void testSaveOrUpdate() {

        ProblemType data = new ProblemType(
                1, "Electrical", "Electrical issues", 1, null);

        problemTypeServices.saveOrUpdate(data);

        verify(problemTypeRepository).save(data);
    }

    // ==========================================
    // 3. getProblemTypeHierarchy()
    // ==========================================

    @Test
    void testGetProblemTypeHierarchyWhenNoRootsExist() {

        when(problemTypeRepository.findByParentIdIsNull())
                .thenReturn(Collections.emptyList());

        List<ProblemTypeDto> result = problemTypeServices.getProblemTypeHierarchy();

        assertTrue(result.isEmpty());

        verify(problemTypeRepository).findByParentIdIsNull();
    }

    @Test
    void testGetProblemTypeHierarchyWithChildren() {

        ProblemType root = new ProblemType(
                1, "Maintenance", "Maintenance issues", 1, null);

        ProblemType child = new ProblemType(
                2, "Electrical", "Electrical issues", 2, 1);

        ProblemType grandChild = new ProblemType(
                3, "Lighting", "Lighting issues", 3, 2);

        when(problemTypeRepository.findByParentIdIsNull())
                .thenReturn(Arrays.asList(root));

        when(problemTypeRepository.findByParentId(1))
                .thenReturn(Arrays.asList(child));

        when(problemTypeRepository.findByParentId(2))
                .thenReturn(Arrays.asList(grandChild));

        when(problemTypeRepository.findByParentId(3))
                .thenReturn(Collections.emptyList());

        List<ProblemTypeDto> result = problemTypeServices.getProblemTypeHierarchy();

        assertEquals(1, result.size());

        ProblemTypeDto rootDto = result.get(0);

        assertEquals(1, rootDto.getKey());
        assertEquals("Maintenance", rootDto.getLabel());
        assertSame(root, rootDto.getData());

        assertEquals(1, rootDto.getChildren().size());

        ProblemTypeDto childDto = rootDto.getChildren().get(0);

        assertEquals("Electrical", childDto.getLabel());

        assertEquals(1, childDto.getChildren().size());

        ProblemTypeDto grandChildDto = childDto.getChildren().get(0);

        assertEquals("Lighting", grandChildDto.getLabel());

        assertNull(grandChildDto.getChildren());

        verify(problemTypeRepository).findByParentIdIsNull();
        verify(problemTypeRepository).findByParentId(1);
        verify(problemTypeRepository).findByParentId(2);
        verify(problemTypeRepository).findByParentId(3);
    }

    // ==========================================
    // 4. getByProblemType()
    // ==========================================

    @Test
    void testGetByProblemTypeWhenIdIsPositive() {

        ProblemType data = new ProblemType(
                1, "Electrical", "Electrical issues", 1, null);

        when(problemTypeRepository.findByProblemTypeId(1))
                .thenReturn(data);

        ProblemType result = problemTypeServices.getByProblemType(1);

        assertSame(data, result);

        verify(problemTypeRepository).findByProblemTypeId(1);
    }

    @Test
    void testGetByProblemTypeWhenIdIsZero() {

        ProblemType result = problemTypeServices.getByProblemType(0);

        assertNotNull(result);
        assertNull(result.getProblemTypeId());

        verify(problemTypeRepository, never())
                .findByProblemTypeId(anyInt());
    }

    @Test
    void testGetByProblemTypeWhenIdIsNegative() {

        ProblemType result = problemTypeServices.getByProblemType(-1);

        assertNotNull(result);

        verify(problemTypeRepository, never())
                .findByProblemTypeId(anyInt());
    }

    // ==========================================
    // 5. getParentRecordsById()
    // ==========================================

    @Test
    void testGetParentRecordsByIdWithParentHierarchy() {

        ProblemType parent = new ProblemType(
                1, "Maintenance", "Main category", 1, null);

        ProblemType child = new ProblemType(
                2, "Electrical", "Electrical category", 2, 1);

        when(problemTypeRepository.findById(2))
                .thenReturn(Optional.of(child));

        when(problemTypeRepository.findById(1))
                .thenReturn(Optional.of(parent));

        List<ProblemType> result = problemTypeServices.getParentRecordsById(2);

        assertEquals(2, result.size());

        assertEquals(2, result.get(0).getProblemTypeId());
        assertEquals(1, result.get(1).getProblemTypeId());

        verify(problemTypeRepository).findById(2);
        verify(problemTypeRepository).findById(1);
    }

    @Test
    void testGetParentRecordsByIdWhenRecordDoesNotExist() {

        when(problemTypeRepository.findById(10))
                .thenReturn(Optional.empty());

        List<ProblemType> result = problemTypeServices.getParentRecordsById(10);

        assertTrue(result.isEmpty());

        verify(problemTypeRepository).findById(10);
    }

    // ==========================================
    // 6. getProblemTypeString()
    // ==========================================

    @Test
    void testGetProblemTypeStringWithoutParent() {

        ProblemType data = new ProblemType(
                1, "Electrical", "Electrical issues", 1, null);

        when(problemTypeRepository.findByProblemTypeId(1))
                .thenReturn(data);

        String result = problemTypeServices.getProblemTypeString(1);

        assertEquals("Electrical", result);

        verify(problemTypeRepository).findByProblemTypeId(1);
    }

    @Test
    void testGetProblemTypeStringWithParentHierarchy() {

        ProblemType root = new ProblemType(
                1, "Maintenance", "Main category", 1, null);

        ProblemType child = new ProblemType(
                2, "Electrical", "Electrical category", 2, 1);

        ProblemType grandChild = new ProblemType(
                3, "Lighting", "Lighting category", 3, 2);

        when(problemTypeRepository.findByProblemTypeId(3))
                .thenReturn(grandChild);

        when(problemTypeRepository.findById(2))
                .thenReturn(Optional.of(child));

        when(problemTypeRepository.findById(1))
                .thenReturn(Optional.of(root));

        String result = problemTypeServices.getProblemTypeString(3);

        assertEquals(
                "Maintenance | Electrical | Lighting",
                result);

        verify(problemTypeRepository).findByProblemTypeId(3);
        verify(problemTypeRepository).findById(2);
        verify(problemTypeRepository).findById(1);
    }

    // ==========================================
    // 7. getStringByParentData()
    // ==========================================

    @Test
    void testGetStringByParentDataWithMultipleRecords() {

        ProblemType first = new ProblemType(
                1, "Maintenance", "Main category", 1, null);

        ProblemType second = new ProblemType(
                2, "Electrical", "Electrical category", 2, 1);

        List<ProblemType> data = Arrays.asList(first, second);

        String result = problemTypeServices.getStringByParentData(data);

        assertEquals("Maintenance | Electrical", result);
    }

    @Test
    void testGetStringByParentDataWhenDataIsNull() {

        String result = problemTypeServices.getStringByParentData(null);

        assertEquals("", result);
    }

    @Test
    void testGetStringByParentDataWhenListIsEmpty() {

        String result = problemTypeServices.getStringByParentData(
                Collections.emptyList());

        assertEquals("", result);
    }

    // ==========================================
    // 8. getPreventiveManitenanceProbType()
    // ==========================================

    @Test
    void testGetPreventiveManitenanceProbType() {

        ProblemType data = new ProblemType(
                5,
                "Preventive Maintenance",
                "Preventive maintenance category",
                1,
                null);

        when(problemTypeRepository.findByProbType(
                CommonConstant.PREVENTIVE_MAINTENANCE)).thenReturn(data);

        ProblemType result = problemTypeServices.getPreventiveManitenanceProbType();

        assertSame(data, result);

        verify(problemTypeRepository).findByProbType(
                CommonConstant.PREVENTIVE_MAINTENANCE);
    }

    @Test
    void testGetProblemTypeStringWhenRecordDoesNotExist() {

        when(problemTypeRepository.findByProblemTypeId(999))
                .thenReturn(null);

        String result = problemTypeServices.getProblemTypeString(999);

        assertEquals("", result);

        verify(problemTypeRepository).findByProblemTypeId(999);
    }

}