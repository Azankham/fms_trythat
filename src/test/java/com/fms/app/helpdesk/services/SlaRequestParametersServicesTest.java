package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.fms.app.EquipmentService.EquipmentService;
import com.fms.app.Equipment.models.Equipment;
import com.fms.app.helpdesk.models.ProblemType;
import com.fms.app.helpdesk.models.SlaRequestParameters;
import com.fms.app.helpdesk.models.dto.FilterApplicableSlaDto;
import com.fms.app.helpdesk.models.dto.SlaRequestParameterDto;
import com.fms.app.helpdesk.repository.ISlaRequestParametersRepository;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;
import com.fms.paginator.models.PagedResponse;

@ExtendWith(MockitoExtension.class)
class SlaRequestParametersServicesTest {
    @Mock private ISlaRequestParametersRepository repository;
    @Mock private EntityManager entityManager;
    @Mock private Query query;
    @Mock private ModelMapper mapper;
    @Mock private ProblemTypeServices problemTypeServices;
    @Mock private EquipmentService equipmentService;
    @InjectMocks private SlaRequestParametersServices service;

    @Test
    void mapsSlaParametersForIdAndListAndSavesChanges() {
        SlaRequestParameters typed = new SlaRequestParameters();
        typed.setProbTypeId(4);
        SlaRequestParameters zeroType = new SlaRequestParameters();
        zeroType.setProbTypeId(0);
        SlaRequestParameters untyped = new SlaRequestParameters();
        SlaRequestParameters withoutType = new SlaRequestParameters();
        SlaRequestParameterDto requestDto = new SlaRequestParameterDto();
        requestDto.setProblemTypeString("Mapped type");
        when(repository.findBySlaRequestParametersId(1)).thenReturn(typed);
        when(repository.findBySlaRequestParametersId(2)).thenReturn(untyped);
        when(repository.findBySlaRequestParametersId(3)).thenReturn(zeroType);
        when(repository.findAll()).thenReturn(Arrays.asList(typed, zeroType, withoutType));
        when(problemTypeServices.getProblemTypeString(4)).thenReturn("Electrical");
        when(mapper.map(any(SlaRequestParameters.class), eq(SlaRequestParameterDto.class)))
                .thenAnswer(invocation -> new SlaRequestParameterDto());
        when(mapper.map(requestDto, SlaRequestParameters.class)).thenReturn(typed);
        when(repository.save(typed)).thenReturn(typed);

        assertEquals("Electrical", service.getSlaRequestParametersId(1).getProblemTypeString());
        assertEquals(" ", service.getSlaRequestParametersId(2).getProblemTypeString());
        assertEquals(" ", service.getSlaRequestParametersId(3).getProblemTypeString());
        assertEquals(Arrays.asList("Electrical", " ", " "),
                Arrays.asList(service.getAllSlaRequestParameters().get(0).getProblemTypeString(),
                        service.getAllSlaRequestParameters().get(1).getProblemTypeString(),
                        service.getAllSlaRequestParameters().get(2).getProblemTypeString()));

        when(mapper.map(typed, SlaRequestParameterDto.class)).thenReturn(requestDto);
        assertSame(requestDto, service.saveOrUpdate(requestDto));
        assertNull(typed.getProbType());
        assertEquals("Mapped type", requestDto.getProblemTypeString());
        verify(repository).save(typed);
    }

    @Test
    void paginatesSlaRequestParametersInBothSortDirections() {
        SlaRequestParameters data = new SlaRequestParameters();
        FilterDTOCopy filter = new FilterDTOCopy();
        filter.setFilterCriteria(Collections.emptyList());
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(0);
        pagination.setPageSize(3);
        pagination.setSortBy(new String[] { "slaRequestParametersId" });
        filter.setPaginationDTO(pagination);
        Page<SlaRequestParameters> page =
                new PageImpl<>(Arrays.asList(data), PageRequest.of(0, 3), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        pagination.setSortOrder("ASC");
        PagedResponse<SlaRequestParameters> ascending = service.getAllSlaRequestParametersPaginated(filter);
        pagination.setSortOrder("DESC");
        PagedResponse<SlaRequestParameters> descending = service.getAllSlaRequestParametersPaginated(filter);

        assertEquals(1, ascending.getTotalElements());
        assertEquals(1, descending.getTotalElements());
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(repository, times(2)).findAll(any(Specification.class), pageable.capture());
        assertEquals(Sort.Direction.ASC,
                pageable.getAllValues().get(0).getSort().getOrderFor("slaRequestParametersId").getDirection());
        assertEquals(Sort.Direction.DESC,
                pageable.getAllValues().get(1).getSort().getOrderFor("slaRequestParametersId").getDirection());
    }

    @Test
    void checksForDuplicateSlaParametersAndBuildsRestrictions() {
        SlaRequestParameterDto dto = new SlaRequestParameterDto();
        dto.setSlaRequestParametersId(15);
        dto.setProbTypeId(2);
        dto.setEqId(3);
        dto.setEqStdId(4);
        dto.setSiteId(5);
        dto.setBlId(6);
        dto.setFlId(7);
        dto.setRmId(8);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1L, 0L);

        assertTrue(service.checkIsSlaRequestExist(dto));
        assertFalse(service.checkIsSlaRequestExist(dto));
        assertEquals("site_id = 'HQ'", service.createRestriction("site_id", "HQ"));
        assertEquals("site_id is null", service.createRestriction("site_id", null));
        assertEquals("eq_id = 7", service.createIntRestriction("eq_id", 7));
        assertEquals("eq_id is null", service.createIntRestriction("eq_id", 0));
        assertEquals("eq_id is null", service.createIntRestriction("eq_id", null));

        ArgumentCaptor<String> queryText = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(2)).createNativeQuery(queryText.capture());
        assertTrue(queryText.getAllValues().get(0).contains("sla_request_parameters_id != 15"));
        assertTrue(queryText.getAllValues().get(0).contains("rm_id = 8"));
    }

    @Test
    void resolvesDefaultAndSpecificSlasIncludingFallbackCriteria() {
        FilterApplicableSlaDto noType = new FilterApplicableSlaDto();
        Query defaultQuery = mock(Query.class);
        when(entityManager.createNativeQuery(contains("problem_type_id is null"), eq(SlaRequestParameters.class)))
                .thenReturn(defaultQuery);
        SlaRequestParameters defaultSla = new SlaRequestParameters();
        when(defaultQuery.getResultList()).thenReturn(Arrays.asList(defaultSla));
        assertSame(defaultSla, service.getApplicableSLA(noType).get(0));

        FilterApplicableSlaDto request = applicableSlaRequest();
        SlaRequestParameters building = sla(30, 10, 20);
        SlaRequestParameters differentStandard = sla(31, 10, 20);
        Query specificQuery = mock(Query.class);
        when(entityManager.createNativeQuery(contains("problem_type_id = 7"), eq(SlaRequestParameters.class)))
                .thenReturn(specificQuery);
        when(specificQuery.getResultList()).thenReturn(Arrays.asList(building, differentStandard));
        when(problemTypeServices.getByProblemType(7)).thenReturn(new ProblemType(7, "P", "P", 1, null));
        when(equipmentService.getEquipmentByEqId(9)).thenReturn(equipmentWithStandard(30));
        assertSame(building, service.getApplicableSLA(request).get(0));
    }

    @Test
    void triesSlaFallbacksForSiteBuildingAssetAndProblemTypeOnly() {
        FilterApplicableSlaDto request = applicableSlaRequest();
        when(problemTypeServices.getByProblemType(7)).thenReturn(new ProblemType(7, "P", "P", 1, null));
        when(equipmentService.getEquipmentByEqId(9)).thenReturn(equipmentWithStandard(30));
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(SlaRequestParameters.class))).thenReturn(query);

        SlaRequestParameters siteAndBuilding = sla(null, 10, 20);
        when(query.getResultList()).thenReturn(Arrays.asList(
                siteAndBuilding, sla(null, 11, 20), sla(null, 10, 21), sla(31, 10, 20)));
        assertSame(siteAndBuilding, service.getApplicableSLA(request).get(0));

        SlaRequestParameters assetAndSite = sla(30, 10, null);
        when(query.getResultList()).thenReturn(Arrays.asList(assetAndSite, sla(31, 10, null),
                sla(30, 11, null), sla(30, 10, 21)));
        assertSame(assetAndSite, service.getApplicableSLA(request).get(0));

        SlaRequestParameters siteOnly = sla(null, 10, null);
        when(query.getResultList()).thenReturn(Arrays.asList(siteOnly, sla(null, 11, null),
                sla(null, 10, 21), sla(30, 10, 21), sla(31, 10, null)));
        assertSame(siteOnly, service.getApplicableSLA(request).get(0));

        SlaRequestParameters assetOnly = sla(30, null, null);
        when(query.getResultList()).thenReturn(Arrays.asList(assetOnly, sla(31, null, null),
                sla(30, null, 21), sla(30, 11, null)));
        assertSame(assetOnly, service.getApplicableSLA(request).get(0));

        FilterApplicableSlaDto noParameters = new FilterApplicableSlaDto();
        noParameters.setProbType(7);
        when(query.getResultList()).thenReturn(Arrays.asList(sla(30, 11, 21), sla(null, 11, null),
                sla(null, null, 21), sla(31, 11, 21), sla(null, null, null)));
        assertEquals(1, service.getApplicableSLA(noParameters).size());

        FilterApplicableSlaDto contextualRequest = applicableSlaRequest();
        SlaRequestParameters problemTypeOnly = sla(null, null, null);
        when(query.getResultList()).thenReturn(Arrays.asList(problemTypeOnly, sla(31, 11, 21),
                sla(null, 11, null), sla(null, null, 21)));
        assertSame(problemTypeOnly, service.getApplicableSLA(contextualRequest).get(0));

        FilterApplicableSlaDto noMatch = new FilterApplicableSlaDto();
        noMatch.setProbType(0);
        assertEquals(4, service.getApplicableSLA(noMatch).size());

        ProblemType child = new ProblemType(7, "Child", "Child", 1, 6);
        ProblemType root = new ProblemType(6, "Root", "Root", 1, null);
        when(problemTypeServices.getByProblemType(7)).thenReturn(child);
        when(problemTypeServices.getByProblemType(6)).thenReturn(root);
        when(query.getResultList()).thenReturn(Collections.emptyList());
        assertTrue(service.getApplicableSLA(request).isEmpty());
    }

    @Test
    void handlesZeroLocationAndEquipmentIdentifiers() {
        FilterApplicableSlaDto request = new FilterApplicableSlaDto();
        request.setProbType(7);
        request.setSiteId(0);
        request.setBlId(0);
        request.setEqId(0);
        when(problemTypeServices.getByProblemType(7)).thenReturn(new ProblemType(7, "P", "P", 1, null));
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(SlaRequestParameters.class))).thenReturn(query);
        SlaRequestParameters allZero = sla(0, 0, 0);
        when(query.getResultList()).thenReturn(Arrays.asList(
                allZero, sla(0, null, 0), sla(0, 0, null), sla(null, null, null)));

        assertSame(allZero, service.getApplicableSLA(request).get(0));
    }

    @Test
    void fallsBackWhenSeveralSlasMatchTheSameProblemType() {
        FilterApplicableSlaDto request = applicableSlaRequest();
        Query specificQuery = mock(Query.class);
        Query defaultQuery = mock(Query.class);
        when(entityManager.createNativeQuery(contains("problem_type_id = 7"), eq(SlaRequestParameters.class)))
                .thenReturn(specificQuery);
        when(entityManager.createNativeQuery(contains("problem_type_id is null"), eq(SlaRequestParameters.class)))
                .thenReturn(defaultQuery);
        when(problemTypeServices.getByProblemType(7)).thenReturn(new ProblemType(7, "P", "P", 1, null));
        when(equipmentService.getEquipmentByEqId(9)).thenReturn(equipmentWithStandard(30));
        when(specificQuery.getResultList()).thenReturn(Arrays.asList(sla(30, 10, 20), sla(30, 10, 20)));
        SlaRequestParameters fallback = new SlaRequestParameters();
        when(defaultQuery.getResultList()).thenReturn(Arrays.asList(fallback));

        assertSame(fallback, service.getApplicableSLA(request).get(0));
    }

    private FilterApplicableSlaDto applicableSlaRequest() {
        FilterApplicableSlaDto request = new FilterApplicableSlaDto();
        request.setProbType(7);
        request.setSiteId(10);
        request.setBlId(20);
        request.setEqId(9);
        return request;
    }

    private SlaRequestParameters sla(Integer standard, Integer site, Integer building) {
        SlaRequestParameters sla = new SlaRequestParameters();
        sla.setEqStdId(standard);
        sla.setSiteId(site);
        sla.setBlId(building);
        return sla;
    }

    private Equipment equipmentWithStandard(int standardId) {
        Equipment equipment = new Equipment();
        equipment.setEqStdId(standardId);
        return equipment;
    }
}
