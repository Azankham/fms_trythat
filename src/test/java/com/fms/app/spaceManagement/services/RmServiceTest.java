package com.fms.app.spaceManagement.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.common.services.EnumsService;
import com.fms.app.spaceManagement.models.dto.SpaceAllocationFilterInputDTO;
import com.fms.app.spaceManagement.models.dto.SpaceReportInputDTO;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.PaginationDTO;

class RmServiceTest extends ServiceMethodTestSupport {
    private static final String[] REPORT_VIEWS = {
            "bl_id", "fl_id", "div_id", "dep_id", "rm_cat", "rm_type", "space_standard", "rm_use", "sub_dep_id",
            "team_id"
    };
    private static final String[] ALLOCATION_VIEWS = {
            "bl_id", "fl_id", "div_id", "dep_id", "sub_dep_id"
    };

    private RmService service;
    private EntityManager entityManager;
    private Query query;
    private EnumsService enumsService;

    @Override
    protected Class<?> serviceType() {
        return RmService.class;
    }

    @BeforeEach
    void setUp() {
        service = new RmService();
        entityManager = mock(EntityManager.class);
        query = mock(Query.class);
        enumsService = mock(EnumsService.class);
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
        ReflectionTestUtils.setField(service, "enumservice", enumsService);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(enumsService.getEnumKeyByEnumDetails(anyString(), anyString(), anyString())).thenReturn("N");
    }

    @Test
    void reportsByGroupMapsEverySupportedView() {
        String[] labels = {
                "Building", "Floor", "Division", "Department", "Room Category", "Room Type", "Space Standard",
                "Room Use", "Sub Department", "Team"
        };
        int[] rowLengths = { 3, 5, 3, 5, 3, 5, 3, 3, 7, 2 };

        for (int i = 0; i < REPORT_VIEWS.length; i++) {
            when(query.getResultList()).thenReturn(Collections.singletonList(values(rowLengths[i])));
            List<Map<String, Object>> result = service.getReportsByGroup(reportFilter(REPORT_VIEWS[i], false));

            assertEquals(1, result.size(), REPORT_VIEWS[i]);
            assertEquals(labels[i], result.get(0).get("label"), REPORT_VIEWS[i]);
            assertTrue(result.get(0).containsKey("value"), REPORT_VIEWS[i]);
        }
    }

    @Test
    void paginatedReportsMapEverySupportedViewAndReturnCount() {
        int[] rowLengths = { 3, 5, 3, 5, 3, 5, 3, 3, 7, 2 };

        for (int i = 0; i < REPORT_VIEWS.length; i++) {
            when(query.getResultList()).thenReturn(Collections.singletonList(values(rowLengths[i])));
            when(query.getSingleResult()).thenReturn(23L);
            Map<String, Object> result = service.getReportsByGroupPaginated(reportFilter(REPORT_VIEWS[i], true));

            assertEquals(1, ((List<?>) result.get("content")).size(), REPORT_VIEWS[i]);
            assertEquals(23, result.get("totalElements"), REPORT_VIEWS[i]);
        }
    }

    @Test
    void allocationStatisticsMapEverySupportedView() {
        int[] rowLengths = { 6, 8, 6, 8, 10 };

        for (int i = 0; i < ALLOCATION_VIEWS.length; i++) {
            when(query.getResultList()).thenReturn(Collections.singletonList(values(rowLengths[i])));
            List<Map<String, Object>> result = service.getspaceallocationbystatistics(allocationFilter(
                    ALLOCATION_VIEWS[i], false));

            assertEquals(1, result.size(), ALLOCATION_VIEWS[i]);
            String idKey = "bl_id".equals(ALLOCATION_VIEWS[i]) || "fl_id".equals(ALLOCATION_VIEWS[i])
                    ? "blId"
                    : "divId";
            assertEquals("v0", result.get(0).get(idKey),
                    ALLOCATION_VIEWS[i]);
        }
    }

    @Test
    void paginatedAllocationStatisticsMapEverySupportedViewAndReturnCount() {
        int[] rowLengths = { 6, 8, 6, 8, 10 };

        for (int i = 0; i < ALLOCATION_VIEWS.length; i++) {
            when(query.getResultList()).thenReturn(Collections.singletonList(values(rowLengths[i])));
            when(query.getSingleResult()).thenReturn(31);
            Map<String, Object> result = service.getspaceallocationbystatisticspaginated(allocationFilter(
                    ALLOCATION_VIEWS[i], true));

            assertEquals(1, ((List<?>) result.get("content")).size(), ALLOCATION_VIEWS[i]);
            assertEquals(31, result.get("totalElements"), ALLOCATION_VIEWS[i]);
        }
    }

    @Test
    void allocationReportMapsEverySupportedView() {
        int[] rowLengths = { 5, 7, 5, 7, 9 };

        for (int i = 0; i < ALLOCATION_VIEWS.length; i++) {
            when(query.getResultList()).thenReturn(Collections.singletonList(values(rowLengths[i])));
            List<Map<String, Object>> result = service.getspaceallocationreportbyblfldivdep(allocationFilter(
                    ALLOCATION_VIEWS[i], false));

            assertEquals(1, result.size(), ALLOCATION_VIEWS[i]);
            assertTrue(result.get(0).containsKey("allocatedArea"), ALLOCATION_VIEWS[i]);
            assertTrue(result.get(0).containsKey("area"), ALLOCATION_VIEWS[i]);
        }
    }

    @Test
    void roomAllocationDetailsMapsAllSelectedColumns() {
        when(query.getResultList()).thenReturn(Collections.singletonList(values(18)));

        List<Map<String, Object>> result = service.getspaceallocationbystatisticsrmdata(
                allocationFilter("bl_id", false));

        assertEquals(1, result.size());
        Map<String, Object> row = result.get(0);
        assertEquals("v0", row.get("blId"));
        assertEquals("v7", row.get("emCode"));
        assertEquals("v13", row.get("subDepCode"));
        assertEquals("v17", row.get("allocatedPercentage"));
        assertEquals(18, row.size());
    }

    @Test
    void whereRestrictionHandlesBuildingFloorAndUnfilteredCases() {
        SpaceReportInputDTO filter = new SpaceReportInputDTO();
        filter.setViewBy("bl_id");
        assertEquals(" where 1=1", service.createWhereRestriction(filter));

        filter.setBlId(4);
        assertEquals(" where bl_id=4", service.createWhereRestriction(filter));

        filter.setViewBy("team_id");
        assertEquals(" where rm.bl_id=4", service.createWhereRestriction(filter));

        filter.setFlId(7);
        assertEquals(" where rm.bl_id=4 and rm.fl_id=7", service.createWhereRestriction(filter));
        filter.setViewBy("fl_id");
        assertEquals(" where bl_id=4 and fl_id=7", service.createWhereRestriction(filter));

        filter.setBlId(0);
        assertEquals(" where 1=1", service.createWhereRestriction(filter));
        assertFalse(service.createWhereRestriction(filter).contains("bl_id=0"));
    }

    private SpaceReportInputDTO reportFilter(String viewBy, boolean paginated) {
        SpaceReportInputDTO filter = new SpaceReportInputDTO();
        filter.setViewBy(viewBy);
        filter.setBlId(4);
        filter.setFlId(7);
        if (paginated) {
            filter.setFilterDto(filterDto(10, 2));
        }
        return filter;
    }

    private SpaceAllocationFilterInputDTO allocationFilter(String viewBy, boolean paginated) {
        SpaceAllocationFilterInputDTO filter = new SpaceAllocationFilterInputDTO();
        filter.setViewBy(viewBy);
        filter.setDateFrom("2024-01-01");
        filter.setDateTo("2024-01-31");
        filter.setBlId(4);
        filter.setFlId(7);
        filter.setDivId(8);
        filter.setDepId(9);
        filter.setSubDepId(10);
        if (paginated) {
            filter.setFilterDto(filterDto(10, 2));
        }
        return filter;
    }

    private FilterDTOCopy filterDto(int pageSize, int pageNo) {
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageSize(pageSize);
        pagination.setPageNo(pageNo);
        pagination.setSortBy(new String[] { "id" });
        pagination.setSortOrder("ASC");
        FilterDTOCopy filterDto = new FilterDTOCopy();
        filterDto.setPaginationDTO(pagination);
        return filterDto;
    }

    private Object[] values(int size) {
        Object[] values = new Object[size];
        for (int i = 0; i < size; i++) {
            values[i] = "v" + i;
        }
        return values;
    }
}
