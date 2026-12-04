package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.Equipment.models.Equipment;
import com.fms.app.EquipmentService.EquipmentService;
import com.fms.app.common.models.Enums;
import com.fms.app.employee.models.Employee;
import com.fms.app.employee.services.EmployeeService;
import com.fms.app.helpdesk.models.CraftsPerson;
import com.fms.app.helpdesk.models.Team;
import com.fms.app.helpdesk.models.Wr;
import com.fms.app.helpdesk.models.dto.HelpDeskReportsFilterDTO;
import com.fms.app.helpdesk.models.dto.WrDto;
import com.fms.app.helpdesk.models.dto.WrFilterDTO;
import com.fms.app.reservation.services.ReservationNativeQueryServices;
import com.fms.app.spaceManagement.models.Bl;
import com.fms.app.spaceManagement.models.Site;
import com.fms.app.spaceManagement.services.BlService;
import com.fms.app.spaceManagement.services.SiteService;

@ExtendWith(MockitoExtension.class)
class FacilitiesHelpDeskReportsServiceTest {

    @Mock private ReservationNativeQueryServices reservationNativeQueryServices;
    @Mock private EntityManager entityManager;
    @Mock private ProblemTypeServices problemTypeServices;
    @Mock private CraftsPersonService technicianService;
    @Mock private EmployeeService employeeService;
    @Mock private WrServices wrServices;
    @Mock private SiteService siteService;
    @Mock private BlService blService;
    @Mock private EquipmentService equipmentService;
    @Mock private TeamServices teamService;
    @InjectMocks private FacilitiesHelpDeskReportsService service;

    @Test
    void createsIdRestrictionOnlyForPositiveIds() {
        assertEquals("site_id = 12  ", service.createRestriction("site_id", 12));
        assertEquals("1=1", service.createRestriction("site_id", null));
        assertEquals("1=1", service.createRestriction("site_id", 0));
        assertEquals("1=1", service.createRestriction("site_id", -1));
    }

    @Test
    void convertsEachSupportedReportGrouping() {
        Query reportQuery = mock(Query.class);
        Query enumQuery = mock(Query.class);
        when(wrServices.getShowRequestTypeRestriction(nullable(String.class))).thenReturn("");
        when(entityManager.createNativeQuery(anyString())).thenReturn(reportQuery);
        when(reportQuery.getResultList()).thenReturn(
                rows(new Object[] { 7, 2L }),
                rows(new Object[] { 10, 3L }),
                rows(new Object[] { 11, 4L }),
                rows(new Object[] { 12, 5L }),
                rows(new Object[] { 13, 6L }),
                rows(new Object[] { 20, 1L }, new Object[] { 21, 2L },
                        new Object[] { 22, 3L }, new Object[] { 23, 4L },
                        new Object[] { 24, 5L }),
                rows(new Object[] { 14, 7L }),
                rows(new Object[] { "O", 8L }));

        Site site = mock(Site.class);
        when(siteService.getSiteById(10)).thenReturn(site);
        when(site.getSiteCode()).thenReturn("HQ");
        when(site.getSiteName()).thenReturn("Headquarters");
        Bl building = mock(Bl.class);
        when(blService.getBlById(11)).thenReturn(building);
        when(building.getBlCode()).thenReturn("BL-1");
        when(building.getBlName()).thenReturn("North");
        Equipment equipment = mock(Equipment.class);
        when(equipmentService.getEquipmentByEqId(12)).thenReturn(equipment);
        when(equipment.getEqCode()).thenReturn("EQ-1");
        CraftsPerson technician = mock(CraftsPerson.class);
        when(technicianService.getCraftspersonById(13)).thenReturn(technician);
        when(technician.getName()).thenReturn("Technician One");
        Team team = mock(Team.class);
        when(teamService.getById(14)).thenReturn(team);
        when(team.getTeamCode()).thenReturn("TEAM-1");
        when(problemTypeServices.getProblemTypeString(7)).thenReturn("Maintenance");

        Employee fullName = employee("Ada", "Lovelace");
        Employee lastNameOnly = employee(null, "Jones");
        Employee emptyFirstName = employee("", "Smith");
        Employee firstNameOnly = employee("Grace", "");
        when(employeeService.getEmployeeByID(20)).thenReturn(fullName);
        when(employeeService.getEmployeeByID(21)).thenReturn(lastNameOnly);
        when(employeeService.getEmployeeByID(22)).thenReturn(emptyFirstName);
        when(employeeService.getEmployeeByID(23)).thenReturn(firstNameOnly);
        Employee nullLastName = employee("Katherine", null);
        when(employeeService.getEmployeeByID(24)).thenReturn(nullLastName);

        Enums status = new Enums();
        status.setEnumValue("Open");
        when(entityManager.createNativeQuery(anyString(), eq(Enums.class))).thenReturn(enumQuery);
        when(enumQuery.getResultList()).thenReturn(Collections.singletonList(status));

        List<Map<String, Object>> problemType = service.getReportsByGroup(filter("prob_type_id"));
        List<Map<String, Object>> siteReport = service.getReportsByGroup(filter("site_id"));
        List<Map<String, Object>> buildingReport = service.getReportsByGroup(filter("bl_id"));
        HelpDeskReportsFilterDTO equipmentFilter = filter("eq_id");
        equipmentFilter.setDateRequestedFrom("2026-01-01");
        equipmentFilter.setDateRequestedTo("2026-12-31");
        List<Map<String, Object>> equipmentReport = service.getReportsByGroup(equipmentFilter);
        HelpDeskReportsFilterDTO technicianFilter = filter("technician_id");
        technicianFilter.setDateRequestedFrom("2026-01-01");
        technicianFilter.setDateRequestedTo("2026-12-31");
        List<Map<String, Object>> technicianReport = service.getReportsByGroup(technicianFilter);
        List<Map<String, Object>> employeeReport = service.getReportsByGroup(filter("requested_for"));
        List<Map<String, Object>> teamReport = service.getReportsByGroup(filter("team_id"));
        List<Map<String, Object>> statusReport = service.getReportsByGroup(filter("status"));

        assertEquals("Maintenance", problemType.get(0).get("value"));
        assertEquals("HQ Headquarters", siteReport.get(0).get("value"));
        assertEquals("BL-1 North", buildingReport.get(0).get("value"));
        assertEquals("EQ-1", equipmentReport.get(0).get("value"));
        assertEquals("Technician One", technicianReport.get(0).get("value"));
        assertEquals(Arrays.asList("Ada Lovelace", "Jones", "Smith", "Grace", "Katherine"),
                Arrays.asList(employeeReport.get(0).get("value"), employeeReport.get(1).get("value"),
                        employeeReport.get(2).get("value"), employeeReport.get(3).get("value"),
                        employeeReport.get(4).get("value")));
        assertEquals("TEAM-1", teamReport.get(0).get("value"));
        assertEquals("Open", statusReport.get(0).get("value"));
        assertEquals(2L, problemType.get(0).get("count"));
        verify(entityManager, times(8)).createNativeQuery(anyString());

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(8)).createNativeQuery(queryCaptor.capture());
        assertTrue(queryCaptor.getAllValues().get(4).contains("date_assign BETWEEN"));
        assertTrue(queryCaptor.getAllValues().get(4).contains("AND 1=1"));
        assertTrue(queryCaptor.getAllValues().get(6).contains("AND team_id IS NOT NULL"));
        assertTrue(queryCaptor.getAllValues().get(6).contains("1=1  AND team_id IS NOT NULL"));
        assertTrue(queryCaptor.getAllValues().get(3).contains("date_to_perform BETWEEN"));
        assertTrue(queryCaptor.getAllValues().get(0).contains("1=1 GROUP BY prob_type_id"));
    }

    @Test
    void coversDateRangeBranchesForEachGroupingCategory() {
        Query reportQuery = mock(Query.class);
        when(wrServices.getShowRequestTypeRestriction(nullable(String.class))).thenReturn("");
        when(entityManager.createNativeQuery(anyString())).thenReturn(reportQuery);
        when(reportQuery.getResultList()).thenReturn(rows(new Object[] { 7, 1L }));

        CraftsPerson technician = mock(CraftsPerson.class);
        when(technicianService.getCraftspersonById(7)).thenReturn(technician);
        when(technician.getName()).thenReturn("Taylor");
        Team team = mock(Team.class);
        when(teamService.getById(7)).thenReturn(team);
        when(team.getTeamCode()).thenReturn("TEAM-7");
        Equipment equipment = mock(Equipment.class);
        when(equipmentService.getEquipmentByEqId(7)).thenReturn(equipment);
        when(equipment.getEqCode()).thenReturn("EQ-7");
        when(problemTypeServices.getProblemTypeString(7)).thenReturn("Problem");
        Site site = mock(Site.class);
        when(siteService.getSiteById(7)).thenReturn(site);
        when(site.getSiteCode()).thenReturn("SITE-7");
        when(site.getSiteName()).thenReturn("Seven");
        Bl building = mock(Bl.class);
        when(blService.getBlById(7)).thenReturn(building);
        when(building.getBlCode()).thenReturn("BL-7");
        when(building.getBlName()).thenReturn("Seven");

        service.getReportsByGroup(filter("technician_id"));
        service.getReportsByGroup(filter("team_id"));
        HelpDeskReportsFilterDTO teamFromOnly = filter("team_id");
        teamFromOnly.setDateRequestedFrom("2026-01-01");
        service.getReportsByGroup(teamFromOnly);
        service.getReportsByGroup(filter("eq_id"));

        HelpDeskReportsFilterDTO eqFromOnly = filter("eq_id");
        eqFromOnly.setDateRequestedFrom("2026-01-01");
        service.getReportsByGroup(eqFromOnly);
        HelpDeskReportsFilterDTO eqToOnly = filter("eq_id");
        eqToOnly.setDateRequestedTo("2026-12-31");
        service.getReportsByGroup(eqToOnly);
        HelpDeskReportsFilterDTO eqBothDates = filter("eq_id");
        eqBothDates.setDateRequestedFrom("2026-01-01");
        eqBothDates.setDateRequestedTo("2026-12-31");
        service.getReportsByGroup(eqBothDates);

        HelpDeskReportsFilterDTO problemTypeBothDates = filter("prob_type_id");
        problemTypeBothDates.setDateRequestedFrom("2026-01-01");
        problemTypeBothDates.setDateRequestedTo("2026-12-31");
        service.getReportsByGroup(problemTypeBothDates);
        HelpDeskReportsFilterDTO siteFromOnly = filter("site_id");
        siteFromOnly.setDateRequestedFrom("2026-01-01");
        service.getReportsByGroup(siteFromOnly);
        HelpDeskReportsFilterDTO buildingToOnly = filter("bl_id");
        buildingToOnly.setDateRequestedTo("2026-12-31");
        service.getReportsByGroup(buildingToOnly);
        HelpDeskReportsFilterDTO teamToOnly = filter("team_id");
        teamToOnly.setDateRequestedTo("2026-12-31");
        service.getReportsByGroup(teamToOnly);

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(11)).createNativeQuery(queryCaptor.capture());
        List<String> queries = queryCaptor.getAllValues().stream()
                .map(this::normalizeWhitespace)
                .collect(java.util.stream.Collectors.toList());
        assertTrue(queries.get(0).contains("AND 1=1"));
        assertTrue(queries.get(1).contains("1=1 AND team_id IS NOT NULL"));
        assertTrue(queries.get(2).contains("1=1 AND team_id IS NOT NULL"));
        assertTrue(queries.get(3).contains("1=1 AND eq_id IS NOT NULL"));
        assertTrue(queries.get(4).contains("1=1 AND eq_id IS NOT NULL"));
        assertTrue(queries.get(5).contains("1=1 AND eq_id IS NOT NULL"));
        assertTrue(queries.get(6).contains("date_to_perform BETWEEN"));
        assertTrue(queries.get(7).contains("date_to_perform BETWEEN"));
        assertTrue(queries.get(8).contains("1=1 GROUP BY site_id"));
        assertTrue(queries.get(9).contains("1=1 GROUP BY bl_id"));
        assertTrue(queries.get(10).contains("1=1 AND team_id IS NOT NULL"));
    }

    @Test
    void returnsEmptyListWhenGroupQueryHasNoRows() {
        Query query = mock(Query.class);
        when(wrServices.getShowRequestTypeRestriction(nullable(String.class))).thenReturn("");
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        assertTrue(service.getReportsByGroup(filter("status")).isEmpty());
    }

    @Test
    void leavesUnknownGroupingConversionEmpty() {
        Query query = mock(Query.class);
        when(wrServices.getShowRequestTypeRestriction(nullable(String.class))).thenReturn("");
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(rows(new Object[] { 1, 2L }));

        List<Map<String, Object>> result = service.getReportsByGroup(filter("other"));

        assertEquals(1, result.size());
        assertTrue(result.get(0).isEmpty());
    }

    @Test
    void buildsTechnicianReportAndReturnsConvertedRows() {
        WrFilterDTO filter = new WrFilterDTO();
        filter.setTechncianId(13);
        filter.setSiteId(2);
        filter.setBlId(3);
        filter.setDateRequestedFrom("2026-01-01");
        filter.setDateRequestedTo("2026-12-31");
        Wr row = new Wr();
        WrDto dto = new WrDto();
        stubRequestTechnicianOrTeamRows(Collections.singletonList(row), Collections.singletonList(dto));

        List<WrDto> result = service.getRequestTechnicianOrTeamReport(filter);

        assertEquals(Collections.singletonList(dto), result);
        String query = captureRequestTechnicianOrTeamQuery();
        assertTrue(query.contains("technician_id = 13"));
        assertTrue(query.contains("date_assign BETWEEN"));
        assertTrue(query.contains("site_id = 2"));
        assertTrue(query.contains("bl_id = 3"));
    }

    @Test
    void buildsTeamReportAndUsesFallbackDateRestriction() {
        WrFilterDTO filter = new WrFilterDTO();
        filter.setTeamId(9);
        filter.setDateRequestedFrom("2026-01-01");
        Wr row = new Wr();
        WrDto dto = new WrDto();
        stubRequestTechnicianOrTeamRows(Collections.singletonList(row), Collections.singletonList(dto));

        List<WrDto> result = service.getRequestTechnicianOrTeamReport(filter);

        assertEquals(Collections.singletonList(dto), result);
        String query = captureRequestTechnicianOrTeamQuery();
        assertTrue(query.contains("team_id = 9"));
        assertTrue(query.contains("AND 1=1"));
    }

    @Test
    void returnsNullWhenNoTechnicianOrTeamIsSelected() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Wr.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());
        when(wrServices.convertToDtoWithProblemTypeString(anyList())).thenReturn(Collections.emptyList());

        assertNull(service.getRequestTechnicianOrTeamReport(new WrFilterDTO()));

        WrFilterDTO zeroIds = new WrFilterDTO();
        zeroIds.setTechncianId(0);
        zeroIds.setTeamId(0);
        zeroIds.setDateRequestedFrom("2026-01-01");
        assertNull(service.getRequestTechnicianOrTeamReport(zeroIds));
        verify(entityManager, times(2)).createNativeQuery(anyString(), eq(Wr.class));
    }

    @Test
    void resolvesStatusEnumValue() {
        Enums status = new Enums();
        status.setEnumValue("Completed");
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Enums.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.singletonList(status));

        assertEquals("Completed", service.getStatusByEnumId("C", "wr", "status"));
        verify(entityManager).createNativeQuery(
                contains("enum_key = 'C'"), eq(Enums.class));
    }

    private HelpDeskReportsFilterDTO filter(String groupBy) {
        HelpDeskReportsFilterDTO filter = new HelpDeskReportsFilterDTO();
        filter.setGroupBy(groupBy);
        filter.setSiteId(1);
        filter.setBlId(2);
        filter.setShowRequestType("facilities");
        return filter;
    }

    private Employee employee(String firstName, String lastName) {
        Employee employee = mock(Employee.class);
        when(employee.getFirstName()).thenReturn(firstName);
        when(employee.getLastName()).thenReturn(lastName);
        return employee;
    }

    private List<Object[]> rows(Object[]... rows) {
        return Arrays.asList(rows);
    }

    private void stubRequestTechnicianOrTeamRows(List<Wr> wrRows, List<WrDto> dtoRows) {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Wr.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(wrRows);
        when(wrServices.convertToDtoWithProblemTypeString(wrRows)).thenReturn(dtoRows);
    }

    private String captureRequestTechnicianOrTeamQuery() {
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(Wr.class));
        return queryCaptor.getValue();
    }

    private String normalizeWhitespace(String value) {
        return value.replaceAll("\\s+", " ");
    }
}
