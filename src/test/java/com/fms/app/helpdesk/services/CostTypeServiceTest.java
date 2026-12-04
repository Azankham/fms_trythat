package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.fms.app.helpdesk.models.CostType;
import com.fms.app.helpdesk.repository.ICostTypeRepository;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.paginator.models.FilterCriteria;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class CostTypeServiceTest {

    @Mock
    private ICostTypeRepository costTypeRepository;

    @Mock
    private AuthorizeUserInfo userInfo;

    @InjectMocks
    private CostTypeService costTypeService;

    // 1. saveOrUpdate()

    @Test
    void testSaveOrUpdate() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        when(costTypeRepository.save(costType))
                .thenReturn(costType);

        CostType result = costTypeService.saveOrUpdate(costType);

        assertNotNull(result);
        assertEquals(1, result.getCostTypeId());
        assertEquals("Repair", result.getCostType());

        verify(costTypeRepository).save(costType);
    }

    // 2. getAllCostTypes()

    @Test
    void testGetAllCostTypes() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        when(costTypeRepository.findAll())
                .thenReturn(Arrays.asList(costType));

        java.util.List<CostType> result = costTypeService.getAllCostTypes();

        assertEquals(1, result.size());
        assertEquals("Repair", result.get(0).getCostType());

        verify(costTypeRepository).findAll();
    }

    // 3. getAllCostTypesPaginated() - ASC

    @Test
    void testGetAllCostTypesPaginatedAscending() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        PaginationDTO paginationDTO = new PaginationDTO();
        paginationDTO.setPageNo(0);
        paginationDTO.setPageSize(10);
        paginationDTO.setSortBy(new String[] { "costType" });
        paginationDTO.setSortOrder("ASC");

        FilterDTOCopy filterDTO = new FilterDTOCopy();
        filterDTO.setPaginationDTO(paginationDTO);
        filterDTO.setFilterCriteria(Collections.emptyList());

        Page<CostType> page = new PageImpl<>(
                Arrays.asList(costType),
                PageRequest.of(0, 10),
                1);

        when(costTypeRepository.findAll(
                any(Specification.class),
                any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<CostType> result = costTypeService.getAllCostTypesPaginated(filterDTO);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.hasContent());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        verify(costTypeRepository).findAll(
                any(Specification.class),
                pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
        assertEquals(
                Sort.Direction.ASC,
                pageable.getSort().getOrderFor("costType").getDirection());
    }

    // 4. getAllCostTypesPaginated() - DESC

    @Test
    void testGetAllCostTypesPaginatedDescending() {

        CostType costType = new CostType(2, "Cleaning", "Cleaning cost");

        PaginationDTO paginationDTO = new PaginationDTO();
        paginationDTO.setPageNo(1);
        paginationDTO.setPageSize(5);
        paginationDTO.setSortBy(new String[] { "costType" });
        paginationDTO.setSortOrder("DESC");

        FilterDTOCopy filterDTO = new FilterDTOCopy();
        filterDTO.setPaginationDTO(paginationDTO);
        filterDTO.setFilterCriteria(Collections.emptyList());

        Page<CostType> page = new PageImpl<>(
                Arrays.asList(costType),
                PageRequest.of(1, 5),
                6);

        when(costTypeRepository.findAll(
                any(Specification.class),
                any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<CostType> result = costTypeService.getAllCostTypesPaginated(filterDTO);

        assertNotNull(result);
        assertEquals(6, result.getTotalElements());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        verify(costTypeRepository).findAll(
                any(Specification.class),
                pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(1, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        assertEquals(
                Sort.Direction.DESC,
                pageable.getSort().getOrderFor("costType").getDirection());
    }

    // 5. getByCostTypeId() - Record exists

    @Test
    void testGetByCostTypeIdWhenExists() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        when(costTypeRepository.findById(1))
                .thenReturn(Optional.of(costType));

        CostType result = costTypeService.getByCostTypeId(1);

        assertNotNull(result);
        assertEquals(1, result.getCostTypeId());
        assertEquals("Repair", result.getCostType());

        verify(costTypeRepository).findById(1);
    }

    // 6. getByCostTypeId() - Record does not exist

    @Test
    void testGetByCostTypeIdWhenNotExists() {

        when(costTypeRepository.findById(999))
                .thenReturn(Optional.empty());

        CostType result = costTypeService.getByCostTypeId(999);

        assertNotNull(result);
        assertNull(result.getCostTypeId());
        assertNull(result.getCostType());

        verify(costTypeRepository).findById(999);
    }

    // 7. getByCostType()

    @Test
    void testGetByCostType() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        when(costTypeRepository.getCostTypeByCostType("Repair"))
                .thenReturn(costType);

        CostType result = costTypeService.getByCostType("Repair");

        assertNotNull(result);
        assertEquals("Repair", result.getCostType());

        verify(costTypeRepository)
                .getCostTypeByCostType("Repair");
    }

    // 8. deleteByCostType()

    @Test
    void testDeleteByCostType() {

        CostType costType = new CostType(1, "Repair", "Repair cost");

        costTypeService.deleteByCostType(costType);

        verify(costTypeRepository).delete(costType);
    }

    // 9. checkCostTypeByCostType() - True

    @Test
    void testCheckCostTypeByCostTypeTrue() {

        when(costTypeRepository.existsByCostType("Repair"))
                .thenReturn(true);

        boolean result = costTypeService.checkCostTypeByCostType("Repair");

        assertTrue(result);

        verify(costTypeRepository).existsByCostType("Repair");
    }

    // 10. checkCostTypeByCostType() - False

    @Test
    void testCheckCostTypeByCostTypeFalse() {

        when(costTypeRepository.existsByCostType("Repair"))
                .thenReturn(false);

        boolean result = costTypeService.checkCostTypeByCostType("Repair");

        assertFalse(result);

        verify(costTypeRepository).existsByCostType("Repair");
    }
}