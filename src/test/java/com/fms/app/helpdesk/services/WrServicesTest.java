package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fms.app.helpdesk.models.dto.TechnicianTimeUsageDto;
import com.fms.app.helpdesk.models.dto.RequestReportEqDto;

import javax.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

import com.fms.app.helpdesk.models.SlaResponseParameters;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.Wr;
import com.fms.app.helpdesk.models.RequestParts;
import com.fms.app.helpdesk.repository.IWrRepository;
import com.fms.app.reservation.services.ReservationNativeQueryServices;
import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;
import com.fms.app.Equipment.models.Equipment;
import com.fms.app.spaceManagement.models.Bl;
import com.fms.app.spaceManagement.models.Fl;
import com.fms.app.spaceManagement.models.Rm;
import com.fms.paginator.models.FilterDTO;
import com.fms.paginator.models.FilterCriteria;
import com.fms.paginator.models.PaginationDTO;
import org.modelmapper.ModelMapper;

import java.sql.Time;
import java.time.LocalDateTime;

import com.fms.app.helpdesk.models.SlaResponseParameters;
import com.fms.app.helpdesk.models.dto.EscalationDateTimeDTO;
import com.fms.app.helpdesk.models.dto.RequestDateTimeDTO;
import com.fms.app.helpdesk.models.dto.RequestReportEqDto;
import com.fms.app.helpdesk.models.dto.TechnicianTimeUsageDto;
import com.fms.app.helpdesk.models.dto.WrDto;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.mockito.ArgumentCaptor;

import com.fms.app.security.AuthorizeUserInfo;
import com.fms.app.security.UserDetailsImpl;
import com.fms.app.reservation.services.ReservationNativeQueryServices;
import com.fms.app.helpdesk.models.dto.WrFilterDTO;

@ExtendWith(MockitoExtension.class)
class WrServicesTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private ReservationNativeQueryServices reservationNativeQueryServices;

    @Mock
    private AuthorizeUserInfo userInfo;

    @Mock
    private UserDetailsImpl userDetails;

    @Mock
    private SlaResponseParametersServices slaResponseService;

    @Mock
    private HolidayService holidayService;

    @Mock
    private IWrRepository repository;

    @Mock
    private ProblemTypeServices problemTypeServices;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private WrServices wrServices;

    // 1. Test getWrId() - record found
    @Test
    void testGetWrId_RecordFound() {

        Wr wr = new Wr();

        when(repository.findByWrId(1)).thenReturn(wr);

        Wr result = wrServices.getWrId(1);

        assertNotNull(result);
        assertSame(wr, result);

        verify(repository).findByWrId(1);
    }

    // 2. Test getWrId() - record not found
    @Test
    void testGetWrId_RecordNotFound() {

        when(repository.findByWrId(100)).thenReturn(null);

        Wr result = wrServices.getWrId(100);

        assertNull(result);

        verify(repository).findByWrId(100);
    }

    // 3. Test getAllWr() - records found
    @Test
    void testGetAllWr_RecordsFound() {

        Wr wr1 = new Wr();
        Wr wr2 = new Wr();

        List<Wr> wrList = Arrays.asList(wr1, wr2);

        when(repository.findAll()).thenReturn(wrList);

        List<Wr> result = wrServices.getAllWr();

        assertEquals(2, result.size());
        assertSame(wrList, result);

        verify(repository).findAll();
    }

    // 4. Test getAllWr() - empty records
    @Test
    void testGetAllWr_EmptyRecords() {

        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<Wr> result = wrServices.getAllWr();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository).findAll();
    }

    // 5. Test saveOrUpdate()
    @Test
    void testSaveOrUpdate() {

        Wr wr = new Wr();

        when(repository.save(wr)).thenReturn(wr);

        Wr result = wrServices.saveOrUpdate(wr);

        assertNotNull(result);
        assertSame(wr, result);

        verify(repository).save(wr);
    }

    // ================= BATCH 2 =================

    // 1. getMinutes()

    @Test
    void testGetMinutes_EightHours() {
        int result = wrServices.getMinutes(
                0,
                8,
                LocalTime.of(8, 0),
                LocalTime.of(16, 0));

        assertEquals(480, result);
    }

    @Test
    void testGetMinutes_DaysAndHours() {
        int result = wrServices.getMinutes(
                2,
                3,
                LocalTime.of(8, 0),
                LocalTime.of(16, 0));

        assertEquals(1140, result);
    }

    @Test
    void testGetMinutes_ZeroDuration() {
        int result = wrServices.getMinutes(
                0,
                0,
                LocalTime.of(8, 0),
                LocalTime.of(16, 0));

        assertEquals(0, result);
    }

    // 2. getWorkingWeekDaysList()

    @Test
    void testGetWorkingWeekDaysList_AllDays() {
        List<String> result = wrServices.getWorkingWeekDaysList(
                "1,1,1,1,1,1,1");

        assertEquals(7, result.size());
        assertTrue(result.contains("SUNDAY"));
        assertTrue(result.contains("MONDAY"));
        assertTrue(result.contains("SATURDAY"));
    }

    @Test
    void testGetWorkingWeekDaysList_NoWorkingDays() {
        List<String> result = wrServices.getWorkingWeekDaysList(
                "0,0,0,0,0,0,0");

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetWorkingWeekDaysList_SelectedDays() {
        List<String> result = wrServices.getWorkingWeekDaysList(
                "0,1,0,1,0,1,0");

        assertEquals(3, result.size());
        assertEquals(
                Arrays.asList("MONDAY", "WEDNESDAY", "FRIDAY"),
                result);
    }

    // 3. getNextWorkingDay()

    @Test
    void testGetNextWorkingDay_CurrentDayIsWorkingDay() {
        LocalDate monday = LocalDate.of(2026, 11, 30);

        List<LocalDate> holidays = new ArrayList<>();
        List<String> workingDays = Arrays.asList("MONDAY", "TUESDAY");

        LocalDate result = wrServices.getNextWorkingDay(
                monday,
                holidays,
                workingDays);

        assertEquals(monday, result);
    }

    @Test
    void testGetNextWorkingDay_CurrentDayIsHoliday() {
        LocalDate monday = LocalDate.of(2026, 11, 30);

        List<LocalDate> holidays = Arrays.asList(monday);
        List<String> workingDays = Arrays.asList("MONDAY", "TUESDAY");

        LocalDate result = wrServices.getNextWorkingDay(
                monday,
                holidays,
                workingDays);

        assertEquals(LocalDate.of(2026, 12, 1), result);
    }

    @Test
    void testGetNextWorkingDay_CurrentDayIsNotWorkingDay() {
        LocalDate sunday = LocalDate.of(2026, 11, 29);

        List<LocalDate> holidays = new ArrayList<>();
        List<String> workingDays = Arrays.asList("MONDAY", "TUESDAY");

        LocalDate result = wrServices.getNextWorkingDay(
                sunday,
                holidays,
                workingDays);

        assertEquals(LocalDate.of(2026, 11, 30), result);
    }

    // 4. getShowRequestTypeRestriction()

    @Test
    void testGetShowRequestTypeRestriction_Null() {
        String result = wrServices.getShowRequestTypeRestriction(null);

        assertNotNull(result);
    }

    @Test
    void testGetShowRequestTypeRestriction_Facilities() {
        String result = wrServices.getShowRequestTypeRestriction("facilities");

        assertNotNull(result);
    }

    @Test
    void testGetShowRequestTypeRestriction_Ppm() {
        String result = wrServices.getShowRequestTypeRestriction("ppm");

        assertNotNull(result);
    }

    @Test
    void testGetShowRequestTypeRestriction_PmPlanner() {
        String result = wrServices.getShowRequestTypeRestriction("pmPlanner");

        assertNotNull(result);
    }

    @Test
    void testGetShowRequestTypeRestriction_Unknown() {
        String result = wrServices.getShowRequestTypeRestriction("unknown");

        assertNotNull(result);
    }

    // 5. getHolidayDatesList()

    @Test
    void testGetHolidayDatesList_CanWorkOnHoliday() {
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setCanWorkOnHoliday(1);

        LocalDate requestDate = LocalDate.of(2026, 12, 1);

        List<LocalDate> result = wrServices.getHolidayDatesList(
                sla,
                requestDate);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(holidayService, never()).getHolidayDateList(any());
    }

    @Test
    void testGetHolidayDatesList_CannotWorkOnHoliday() {
        SlaResponseParameters sla = new SlaResponseParameters();
        sla.setCanWorkOnHoliday(0);

        LocalDate requestDate = LocalDate.of(2026, 12, 1);

        List<LocalDate> holidays = Arrays.asList(
                LocalDate.of(2026, 12, 5),
                LocalDate.of(2026, 12, 6));

        when(holidayService.getHolidayDateList(requestDate))
                .thenReturn(holidays);

        List<LocalDate> result = wrServices.getHolidayDatesList(
                sla,
                requestDate);

        assertEquals(2, result.size());
        assertEquals(holidays, result);

        verify(holidayService).getHolidayDateList(requestDate);
    }

    // ================= BATCH 3 =================

    // Request during working hours
    @Test
    void testGetEscalatedDateTime_DuringWorkingHours() {

        LocalDate date = LocalDate.of(2026, 11, 30);

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                Collections.emptyList(),
                date,
                LocalTime.of(10, 0),
                Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY",
                        "THURSDAY", "FRIDAY"),
                60);

        assertEquals(
                LocalDateTime.of(2026, 11, 30, 11, 0),
                result);
    }

    // Request before working hours
    @Test
    void testGetEscalatedDateTime_BeforeWorkingHours() {

        LocalDate date = LocalDate.of(2026, 11, 30);

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                Collections.emptyList(),
                date,
                LocalTime.of(8, 0),
                Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY",
                        "THURSDAY", "FRIDAY"),
                60);

        assertEquals(
                LocalDateTime.of(2026, 11, 30, 10, 0),
                result);
    }

    // Request after working hours
    @Test
    void testGetEscalatedDateTime_AfterWorkingHours() {

        LocalDate date = LocalDate.of(2026, 11, 30);

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                Collections.emptyList(),
                date,
                LocalTime.of(18, 0),
                Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY",
                        "THURSDAY", "FRIDAY"),
                60);

        assertEquals(
                LocalDateTime.of(2026, 12, 1, 10, 0),
                result);
    }

    // Escalation exactly reaches the end of working hours
    @Test
    void testGetEscalatedDateTime_ExactlyEndOfWorkingHours() {

        LocalDate date = LocalDate.of(2026, 11, 30);

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                Collections.emptyList(),
                date,
                LocalTime.of(10, 0),
                Arrays.asList("MONDAY", "TUESDAY", "WEDNESDAY",
                        "THURSDAY", "FRIDAY"),
                420);

        assertEquals(
                LocalDateTime.of(2026, 11, 30, 17, 0),
                result);
    }

    // Escalation crosses weekend and holiday
    @Test
    void testGetEscalatedDateTime_CrossesWeekendAndHoliday() {

        LocalDate friday = LocalDate.of(2026, 12, 4);
        LocalDate monday = LocalDate.of(2026, 12, 7);

        List<LocalDate> holidays = Arrays.asList(monday);

        List<String> workingDays = Arrays.asList(
                "MONDAY", "TUESDAY", "WEDNESDAY",
                "THURSDAY", "FRIDAY");

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                holidays,
                friday,
                LocalTime.of(16, 0),
                workingDays,
                600);

        assertEquals(
                LocalDateTime.of(2026, 12, 9, 10, 0),
                result);
    }

    // Zero escalation minutes
    @Test
    void testGetEscalatedDateTime_ZeroMinutes() {

        LocalDate date = LocalDate.of(2026, 11, 30);

        LocalDateTime result = wrServices.getEscalatedDateTime(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                Collections.emptyList(),
                date,
                LocalTime.of(10, 0),
                Arrays.asList("MONDAY", "TUESDAY"),
                0);

        assertEquals(
                LocalDateTime.of(2026, 11, 30, 10, 0),
                result);
    }

    @Test
    void testGetEscalatedRespondAndCompleteDateTime_Success() {

        LocalDate requestDate = LocalDate.of(2026, 11, 30);

        SlaResponseParameters sla = new SlaResponseParameters();

        sla.setDayStartTime(Time.valueOf("09:00:00"));
        sla.setDayEndTime(Time.valueOf("17:00:00"));

        sla.setWorkingDays("0,1,1,1,1,1,0");
        sla.setCanWorkOnHoliday(0);

        sla.setTimeToResponseDays(0);
        sla.setTimeToResponseHours(1);

        sla.setTimeToCompleteDays(0);
        sla.setTimeToCompleteHours(2);

        when(slaResponseService.getById(1)).thenReturn(sla);

        when(holidayService.getHolidayDateList(requestDate))
                .thenReturn(Collections.emptyList());

        RequestDateTimeDTO request = new RequestDateTimeDTO();

        request.setRequestDate(requestDate);
        request.setRequestTime(LocalTime.of(10, 0));
        request.setSelectedSlaResponseId(1);

        EscalationDateTimeDTO result = wrServices.getEscalatedRespondAndCompleteDateTime(request);

        assertNotNull(result);

        assertEquals(
                "2026-11-30T11:00",
                result.getResponseDateTime());

        assertEquals(
                "2026-11-30T12:00",
                result.getCompleteDateTime());

        verify(slaResponseService).getById(1);
        verify(holidayService).getHolidayDateList(requestDate);
    }

    private void mockLoggedInUser() {
        when(userInfo.getUserIfo()).thenReturn(userDetails);

        when(userDetails.getEmId()).thenReturn(10);
        when(userDetails.getUserId()).thenReturn(20);
    }

    // ================= BATCH 4 =================

    @Test
    void testCreateQueryToGetUserBasedChecks_StatusCountTrue() {

        mockLoggedInUser();

        String result = wrServices.createQueryToGetUserBasedChecks(true);

        assertNotNull(result);
        assertTrue(result.contains("requested_by = 10"));
        assertTrue(result.contains("requested_for = 10"));
        assertTrue(result.contains("user_id = 20"));
        assertTrue(result.contains(",wr_id,status"));
        assertFalse(result.contains(",wr.*"));
    }

    @Test
    void testCreateQueryToGetUserBasedChecks_StatusCountFalse() {

        mockLoggedInUser();

        String result = wrServices.createQueryToGetUserBasedChecks(false);

        assertNotNull(result);
        assertTrue(result.contains("requested_by = 10"));
        assertTrue(result.contains("requested_for = 10"));
        assertTrue(result.contains(",wr.*"));
        assertFalse(result.contains(",wr_id,status"));
    }

    @Test
    void testGetAllWrBySearchFilter_RecordsFound() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        Wr wr = new Wr();

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Arrays.asList(wr));

        List<Wr> result = wrServices.getAllWrBySearchFilter(filter);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(wr, result.get(0));
    }

    @Test
    void testGetAllWrBySearchFilter_NoRecords() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<Wr> result = wrServices.getAllWrBySearchFilter(filter);

        assertNull(result);
    }

    @Test
    void testGetAllWrStatusCountBySearchFilter_NoRecords() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString()))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = wrServices.getAllWrStatusCountBySearchFilter(filter);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllWrStatusCountBySearchFilter_WithRecords() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        Query query = mock(Query.class);
        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(
                Collections.singletonList(new Object[] { "Open", 3L }));

        List<Map<String, Object>> result =
                wrServices.getAllWrStatusCountBySearchFilter(filter);

        assertEquals(1, result.size());
        assertEquals("Open", result.get(0).get("status"));
        assertEquals(3L, result.get(0).get("count"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginated() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        FilterDTO filterDTO = new FilterDTO();
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(2);
        pagination.setPageSize(5);
        filterDTO.setPaginationDTO(pagination);
        filter.setFilterDto(filterDTO);
        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Wr row = new Wr();
        Query pageQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(pageQuery, countQuery);
        when(pageQuery.getResultList()).thenReturn(Collections.singletonList(row));
        when(countQuery.getResultList()).thenReturn(Arrays.asList(new Wr(), new Wr(), new Wr()));

        Map<String, Object> result = wrServices.getAllWrBySearchFilterPaginated(filter);

        assertEquals(Collections.singletonList(row), result.get("content"));
        assertEquals(3, result.get("totalElements"));
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, times(2)).createNativeQuery(queryCaptor.capture(), eq(Wr.class));
        assertTrue(queryCaptor.getAllValues().get(0).contains("OFFSET 10 ROWS FETCH NEXT 5 ROWS ONLY"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithWrIdFilter() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        FilterDTO filterDTO = new FilterDTO();
        FilterCriteria criteria = new FilterCriteria();
        criteria.setFieldName("wr_id");
        criteria.setValue("42");
        criteria.setMatchMode("equals");
        filterDTO.setFilterCriteria(criteria);
        filter.setFilterDto(filterDTO);
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        wrServices.getAllWrBySearchFilterPaginated(filter);

        String query = capturePaginatedWrQuery();
        assertTrue(query.contains("and  wr_id = '42'  )"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithEquipmentCodeFilter() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        FilterDTO filterDTO = new FilterDTO();
        FilterCriteria criteria = new FilterCriteria();
        criteria.setFieldName("eq_code");
        criteria.setValue("EQ");
        criteria.setMatchMode("startswith");
        filterDTO.setFilterCriteria(criteria);
        filter.setFilterDto(filterDTO);
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        wrServices.getAllWrBySearchFilterPaginated(filter);

        String query = capturePaginatedWrQuery();
        assertTrue(query.contains("eq_id in (select eq_id from eq where"));
        assertTrue(query.contains("eq_code LIKE 'EQ%'"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithOtherFilterAndNoPagination() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        FilterDTO filterDTO = new FilterDTO();
        FilterCriteria criteria = new FilterCriteria();
        criteria.setFieldName("description");
        criteria.setValue("broken");
        criteria.setMatchMode("contains");
        filterDTO.setFilterCriteria(criteria);
        filter.setFilterDto(filterDTO);
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        wrServices.getAllWrBySearchFilterPaginated(filter);

        String query = capturePaginatedWrQuery();
        assertTrue(query.contains("WHERE description LIKE '%broken%'"));
        assertFalse(query.contains("OFFSET"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithoutFilterDto() {
        mockLoggedInUser();
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        Map<String, Object> result =
                wrServices.getAllWrBySearchFilterPaginated(new WrFilterDTO());

        assertEquals(1, result.get("totalElements"));
        assertFalse(capturePaginatedWrQuery().contains("OFFSET"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithFilterDtoWithoutCriteria() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        filter.setFilterDto(new FilterDTO());
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        wrServices.getAllWrBySearchFilterPaginated(filter);

        assertFalse(capturePaginatedWrQuery().contains("OFFSET"));
    }

    @Test
    void testGetAllWrBySearchFilterPaginatedWithCriteriaWithoutFieldName() {
        mockLoggedInUser();
        WrFilterDTO filter = new WrFilterDTO();
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setFilterCriteria(new FilterCriteria());
        filter.setFilterDto(filterDTO);
        stubWrSearchRestrictions();
        stubPaginatedWrQueries();

        wrServices.getAllWrBySearchFilterPaginated(filter);

        assertFalse(capturePaginatedWrQuery().contains("OFFSET"));
    }

    @Test
    void testGetWrSearchFilterQuery_WithWrIdAndDateRange() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();

        filter.setWrId(100);
        filter.setDateRequestedFrom("2026-01-01");
        filter.setDateRequestedTo("2026-12-31");

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        wrServices.getAllWrBySearchFilter(filter);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        verify(entityManager).createNativeQuery(captor.capture(), eq(Wr.class));

        String sql = captor.getValue();

        assertTrue(sql.contains("wr_id = 100"));
        assertTrue(sql.contains("date_requested BETWEEN"));
    }

    @Test
    void testGetWrSearchFilterQuery_WithoutWrIdAndDateRange() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();

        filter.setWrId(0);

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        wrServices.getAllWrBySearchFilter(filter);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        verify(entityManager).createNativeQuery(captor.capture(), eq(Wr.class));

        String sql = captor.getValue();

        assertTrue(sql.contains("1=1"));
        assertTrue(sql.contains("and 1=1"));
    }

    @Test
    void testGetWrSearchFilterQuery_NullWrId() {

        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();
        filter.setWrId(null);

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");

        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.emptyList());

        wrServices.getAllWrBySearchFilter(filter);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        verify(entityManager).createNativeQuery(captor.capture(), eq(Wr.class));

        assertTrue(captor.getValue().contains("1=1"));
    }

    @Test
    void testGetRequestCountByEquipmentId() {
        RequestReportEqDto filter = new RequestReportEqDto();

        when(reservationNativeQueryServices.createIdRestriction(
                eq("bl_id"), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createIdRestriction(
                eq("fl_id"), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), eq("date_requested"), eq(">="))).thenReturn("");
        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), eq("date_requested"), eq("<="))).thenReturn("");

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);

        when(query.getResultList()).thenReturn(
                Collections.singletonList(new Object[] { 101, 5L }));

        List<Map<String, Object>> result = wrServices.getRequestCountByEquipmentId(filter);

        assertEquals(1, result.size());
        assertEquals(101, result.get(0).get("eqId"));
        assertEquals(5L, result.get(0).get("requestCount"));
    }

    @Test
    void testGetRequestByEquipmentId() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setEqId(101);

        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");

        Query query = mock(Query.class);
        Wr wr = new Wr();

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);

        when(query.getResultList()).thenReturn(Collections.singletonList(wr));

        List<Wr> result = wrServices.getRequestByEquipmentId(filter);

        assertEquals(1, result.size());
        assertSame(wr, result.get(0));
    }

    @Test
    void testGetAllAppliesSearchSpecification() {
        Wr first = new Wr();
        List<Wr> expected = Collections.singletonList(first);
        Map<String, Object> filter = new java.util.HashMap<>();
        filter.put("from", Date.valueOf("2026-01-01"));
        filter.put("to", Date.valueOf("2026-12-31"));
        filter.put("eqId", 101);
        when(repository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(expected);

        List<Wr> result = wrServices.getAll(filter);

        assertSame(expected, result);
        verify(repository).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    @Test
    void testGetAllWithNoFilters() {
        when(repository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(Collections.emptyList());

        assertTrue(wrServices.getAll(Collections.<String, Object>emptyMap()).isEmpty());
        verify(repository).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    @Test
    void testGetRequestByPartCodeBuildsResultAndCount() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setPartId(8);
        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");
        when(reservationNativeQueryServices.createIdWithoutAndRestriction(
                eq("part_id"), eq(8))).thenReturn("part_id = 8");

        RequestParts part = new RequestParts();
        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.singletonList(part));
        when(countQuery.getSingleResult()).thenReturn(1L);

        Map<String, Object> result = wrServices.getRequestByPartCode(filter);

        assertEquals(Collections.singletonList(part), result.get("content"));
        assertEquals(1, result.get("totalElements"));
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertTrue(queryCaptor.getValue().contains("part_id = 8"));
    }

    @Test
    void testGetRequestByPartCodeWithPartCodeFilterAndPagination() {
        RequestReportEqDto filter = new RequestReportEqDto();
        FilterDTO filterDTO = new FilterDTO();
        PaginationDTO pagination = new PaginationDTO();
        pagination.setPageNo(1);
        pagination.setPageSize(10);
        filterDTO.setPaginationDTO(pagination);
        filterDTO.setFilterCriteria(filterCriteria("part_code", "P-1", "contains"));
        filter.setFilterDto(filterDTO);
        stubPartCodeRestrictions();

        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.emptyList());
        when(countQuery.getSingleResult()).thenReturn(2L);

        Map<String, Object> result = wrServices.getRequestByPartCode(filter);

        assertEquals(2, result.get("totalElements"));
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertTrue(queryCaptor.getValue().contains("part_id in ( select part_id from parts"));
        assertTrue(queryCaptor.getValue().contains("OFFSET 10 ROWS FETCH NEXT 10 ROWS ONLY"));
    }

    @Test
    void testGetRequestByPartCodeWithRequestIdFilterAndNullCount() {
        RequestReportEqDto filter = new RequestReportEqDto();
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setFilterCriteria(filterCriteria("request_id", "17", "equals"));
        filter.setFilterDto(filterDTO);
        stubPartCodeRestrictions();

        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.emptyList());
        when(countQuery.getSingleResult()).thenReturn(null);

        Map<String, Object> result = wrServices.getRequestByPartCode(filter);

        assertEquals(0, result.get("totalElements"));
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertTrue(queryCaptor.getValue().contains("and  request_id = '17'"));
    }

    @Test
    void testGetRequestByPartCodeWithOtherFilter() {
        RequestReportEqDto filter = new RequestReportEqDto();
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setFilterCriteria(filterCriteria("description", "leak", "contains"));
        filter.setFilterDto(filterDTO);
        stubPartCodeRestrictions();

        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.emptyList());
        when(countQuery.getSingleResult()).thenReturn(1L);

        wrServices.getRequestByPartCode(filter);

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertTrue(queryCaptor.getValue().contains("WHERE description LIKE '%leak%'"));
    }

    @Test
    void testGetRequestByPartCodeWithMissingFilterFieldName() {
        RequestReportEqDto filter = new RequestReportEqDto();
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setFilterCriteria(new FilterCriteria());
        filter.setFilterDto(filterDTO);
        stubPartCodeRestrictions();

        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.emptyList());
        when(countQuery.getSingleResult()).thenReturn(0);

        wrServices.getRequestByPartCode(filter);

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertFalse(queryCaptor.getValue().contains("WHERE description"));
        assertFalse(queryCaptor.getValue().contains("OFFSET"));
    }

    @Test
    void testGetRequestByPartCodeWithFilterDtoWithoutCriteria() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setFilterDto(new FilterDTO());
        stubPartCodeRestrictions();

        Query partsQuery = mock(Query.class);
        Query countQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(RequestParts.class))).thenReturn(partsQuery);
        when(entityManager.createNativeQuery(anyString())).thenReturn(countQuery);
        when(partsQuery.getResultList()).thenReturn(Collections.emptyList());
        when(countQuery.getSingleResult()).thenReturn(0);

        wrServices.getRequestByPartCode(filter);

        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture(), eq(RequestParts.class));
        assertFalse(queryCaptor.getValue().contains("OFFSET"));
        assertFalse(queryCaptor.getValue().contains("WHERE description"));
    }

    @Test
    void testGetRequestByTechnicianTimeUsageAnalysis() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setTechnicianId(10);

        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");

        Query query = mock(Query.class);

        Object[] row = {
                100, 10, "2026-12-01", "09:00:00",
                8.0, 5.0, 2.0, 1.0, "Regular"
        };

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(
                Collections.singletonList(row));

        List<TechnicianTimeUsageDto> result = wrServices.getRequestByTechnicianTimeUsageAnalysis(filter);

        assertEquals(1, result.size());

        TechnicianTimeUsageDto dto = result.get(0);

        assertEquals(100, dto.getRequestId());
        assertEquals(10, dto.getTechnicianId());
        assertEquals("2026-12-01", dto.getDateAssign());
        assertEquals("09:00:00", dto.getTimeAssign());
        assertEquals(8.0, dto.getHoursRequired());
        assertEquals(5.0, dto.getActualHoursStd());
        assertEquals(2.0, dto.getActualHoursDouble());
        assertEquals(1.0, dto.getActualHoursOvertime());
        assertEquals("Regular", dto.getWorkType());
    }

    @Test
    void testGetWorkingHoursByTechnicianIdAndRequestId() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setRequestId(100);
        filter.setTechnicianId(10);

        when(reservationNativeQueryServices.createIdRestriction(
                eq("technician_id"), nullable(Integer.class))).thenReturn("");

        Query query = mock(Query.class);

        Object[] row = {
                "Regular", 5.0, 2.0, 1.0
        };

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(
                Collections.singletonList(row));

        List<TechnicianTimeUsageDto> result = wrServices.getWorkingHoursByTechnicianIdAndRequestId(filter);

        assertEquals(1, result.size());

        TechnicianTimeUsageDto dto = result.get(0);

        assertEquals("Regular", dto.getWorkType());
        assertEquals(5.0, dto.getActualHoursStd());
        assertEquals(2.0, dto.getActualHoursDouble());
        assertEquals(1.0, dto.getActualHoursOvertime());
    }

    @Test
    void testConvertToDtoWithProblemTypeString() {
        Wr record = new Wr();
        record.setBl(new Bl());
        record.getBl().setBlCode("BL-1");
        record.setProbTypeId(7);
        WrDto dto = new WrDto();
        when(mapper.map(record, WrDto.class)).thenReturn(dto);
        when(problemTypeServices.getProblemTypeString(7)).thenReturn("Maintenance | Electrical");

        List<WrDto> result = wrServices.convertToDtoWithProblemTypeString(
                Collections.singletonList(record));

        assertEquals(1, result.size());
        assertEquals("Maintenance | Electrical", result.get(0).getProblemTypeString());
        assertEquals("BL-1", result.get(0).getBuilding());
    }

    @Test
    void testConvertToDtoWithMissingOrNonPositiveProblemType() {
        Wr noProblemType = new Wr();
        noProblemType.setBl(new Bl());
        noProblemType.getBl().setBlCode("BL-1");
        Wr zeroProblemType = new Wr();
        zeroProblemType.setBl(new Bl());
        zeroProblemType.getBl().setBlCode("BL-2");
        zeroProblemType.setProbTypeId(0);
        WrDto firstDto = new WrDto();
        WrDto secondDto = new WrDto();
        when(mapper.map(noProblemType, WrDto.class)).thenReturn(firstDto);
        when(mapper.map(zeroProblemType, WrDto.class)).thenReturn(secondDto);

        List<WrDto> result = wrServices.convertToDtoWithProblemTypeString(
                Arrays.asList(noProblemType, zeroProblemType));

        assertEquals("", result.get(0).getProblemTypeString());
        assertEquals("", result.get(1).getProblemTypeString());
        verify(problemTypeServices, never()).getProblemTypeString(anyInt());
    }

    @Test
    void testGetBudgetForTechnician() {
        Query estimateQuery = mock(Query.class);
        Query actualQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(estimateQuery, actualQuery);
        when(estimateQuery.getSingleResult()).thenReturn(125.5);
        when(actualQuery.getSingleResult()).thenReturn(92.25);

        List<Map<String, Object>> result = wrServices.getBudgetForTechnician(18);

        assertEquals(1, result.size());
        assertEquals(125.5, result.get(0).get("EstimateCost"));
        assertEquals(92.25, result.get(0).get("ActualCost"));
        verify(entityManager, times(2)).createNativeQuery(anyString());
    }

    @Test
    void testGetBudgetForTechnicianWhenQueriesReturnNull() {
        Query estimateQuery = mock(Query.class);
        Query actualQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(estimateQuery, actualQuery);
        when(estimateQuery.getSingleResult()).thenReturn(null);
        when(actualQuery.getSingleResult()).thenReturn(null);

        List<Map<String, Object>> result = wrServices.getBudgetForTechnician(18);

        assertEquals(0.0, result.get(0).get("EstimateCost"));
        assertEquals(0.0, result.get(0).get("ActualCost"));
    }

    @Test
    void testGetBudgetForParts() {
        assertBudgetQueryDefaults("parts", "request_parts", () -> wrServices.getBudgetForParts(18));
    }

    @Test
    void testGetBudgetForTools() {
        assertBudgetQueryDefaults("tools", "request_tools", () -> wrServices.getBudgetForTools(18));
    }

    @Test
    void testGetBudgetForOtherCost() {
        assertBudgetQueryDefaults("request_other_cost", "request_other_cost",
                () -> wrServices.getBudgetForOtherCost(18));
    }

    @Test
    void testGetBudgetForTrade() {
        assertBudgetQueryDefaults("trades", "request_trade", () -> wrServices.getBudgetForTrade(18));
    }

    @Test
    void testExecuteBudgetQueryMapsCostsAndHandlesNoRows() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(
                Collections.singletonList(new Object[] { 12.5, 8.25 }));

        List<Map<String, Object>> result = wrServices.executeBudgetQuery("budget query");

        assertEquals(12.5, result.get(0).get("EstimateCost"));
        assertEquals(8.25, result.get(0).get("ActualCost"));
        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<Map<String, Object>> emptyResult = wrServices.executeBudgetQuery("empty query");
        assertEquals(0.0, emptyResult.get(0).get("EstimateCost"));
        assertEquals(0.0, emptyResult.get(0).get("ActualCost"));
    }

    @Test
    void testSetLocationDetailsMapsBuildingFloorRoomAndEquipment() {
        Wr record = new Wr();
        Bl building = new Bl();
        building.setBlCode("BL-1");
        building.setBlName("North");
        Fl floor = new Fl();
        floor.setFlCode("F-2");
        floor.setFlName("Second");
        Rm room = new Rm();
        room.setRmCode("R-3");
        room.setRmName("Office");
        Equipment equipment = new Equipment();
        equipment.setEqCode("EQ-4");
        record.setBl(building);
        record.setFl(floor);
        record.setRm(room);
        record.setEq(equipment);

        WrDto dto = new WrDto();
        dto.setFlId(2);
        dto.setRmId(3);
        dto.setEqId(4);
        when(mapper.map(record, WrDto.class)).thenReturn(dto);

        WrDto result = wrServices.setLocationDetails(record);

        assertEquals("BL-1 - North", result.getBuilding());
        assertEquals("F-2 - Second", result.getFloor());
        assertEquals("R-3 - Office", result.getRoom());
        assertEquals("EQ-4", result.getEqCode());
    }

    @Test
    void testSetLocationDetailsWithNullNames() {
        Wr record = new Wr();
        Bl building = new Bl();
        building.setBlCode("BL-1");
        Fl floor = new Fl();
        floor.setFlCode("F-2");
        Rm room = new Rm();
        room.setRmCode("R-3");
        Equipment equipment = new Equipment();
        equipment.setEqCode("EQ-4");
        record.setBl(building);
        record.setFl(floor);
        record.setRm(room);
        record.setEq(equipment);

        WrDto dto = new WrDto();
        dto.setFlId(2);
        dto.setRmId(3);
        dto.setEqId(4);
        when(mapper.map(record, WrDto.class)).thenReturn(dto);

        WrDto result = wrServices.setLocationDetails(record);

        assertEquals("BL-1", result.getBuilding());
        assertEquals("F-2", result.getFloor());
        assertEquals("R-3", result.getRoom());
        assertEquals("EQ-4", result.getEqCode());
    }

    @Test
    void testSetLocationDetailsWhenLocationIdsAreNullOrZero() {
        Wr nullIdRecord = new Wr();
        nullIdRecord.setBl(new Bl());
        nullIdRecord.getBl().setBlCode("BL-1");
        WrDto nullIdDto = new WrDto();
        when(mapper.map(nullIdRecord, WrDto.class)).thenReturn(nullIdDto);

        Wr zeroIdRecord = new Wr();
        zeroIdRecord.setBl(new Bl());
        zeroIdRecord.getBl().setBlCode("BL-2");
        WrDto zeroIdDto = new WrDto();
        zeroIdDto.setFlId(0);
        zeroIdDto.setRmId(0);
        zeroIdDto.setEqId(0);
        when(mapper.map(zeroIdRecord, WrDto.class)).thenReturn(zeroIdDto);

        assertEquals("BL-1", wrServices.setLocationDetails(nullIdRecord).getBuilding());
        assertEquals("BL-2", wrServices.setLocationDetails(zeroIdRecord).getBuilding());
        assertNull(nullIdDto.getFloor());
        assertNull(nullIdDto.getRoom());
        assertNull(nullIdDto.getEqCode());
        assertNull(zeroIdDto.getFloor());
        assertNull(zeroIdDto.getRoom());
        assertNull(zeroIdDto.getEqCode());
    }

    private void stubWrSearchRestrictions() {
        when(reservationNativeQueryServices.createIdRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");
        when(reservationNativeQueryServices.createRestriction(
                anyString(), nullable(String.class))).thenReturn("");
    }

    private void stubPaginatedWrQueries() {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString(), eq(Wr.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.singletonList(new Wr()));
    }

    private String capturePaginatedWrQuery() {
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager, atLeastOnce()).createNativeQuery(queryCaptor.capture(), eq(Wr.class));
        return queryCaptor.getAllValues().get(0);
    }

    private void stubPartCodeRestrictions() {
        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");
        when(reservationNativeQueryServices.createIdWithoutAndRestriction(
                anyString(), nullable(Integer.class))).thenReturn("");
    }

    private FilterCriteria filterCriteria(String field, String value, String matchMode) {
        FilterCriteria criteria = new FilterCriteria();
        criteria.setFieldName(field);
        criteria.setValue(value);
        criteria.setMatchMode(matchMode);
        return criteria;
    }

    private void assertBudgetQueryDefaults(
            String expectedTable, String expectedJoinTable,
            java.util.function.Supplier<List<Map<String, Object>>> budgetCall) {
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = budgetCall.get();

        assertEquals(0.0, result.get(0).get("EstimateCost"));
        assertEquals(0.0, result.get(0).get("ActualCost"));
        ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(queryCaptor.capture());
        assertTrue(queryCaptor.getValue().contains(expectedTable));
        assertTrue(queryCaptor.getValue().contains(expectedJoinTable));
        assertTrue(queryCaptor.getValue().contains("18"));
    }

    @Test
    void testGetRequestByTechnicianTimeUsageAnalysis_NullTechnicianId() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setTechnicianId(null);

        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");

        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<TechnicianTimeUsageDto> result = wrServices.getRequestByTechnicianTimeUsageAnalysis(filter);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetRequestByTechnicianTimeUsageAnalysis_ZeroTechnicianId() {
        RequestReportEqDto filter = new RequestReportEqDto();
        filter.setTechnicianId(0);

        when(reservationNativeQueryServices.createDateRestriction(
                nullable(Date.class), anyString(), anyString())).thenReturn("");

        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<TechnicianTimeUsageDto> result = wrServices.getRequestByTechnicianTimeUsageAnalysis(filter);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllWrBySearchFilter_OnlyFromDatePresent() {
        mockLoggedInUser();

        WrFilterDTO filter = new WrFilterDTO();
        filter.setDateRequestedFrom("2026-12-01");
        filter.setDateRequestedTo(null);

        Query query = mock(Query.class);

        when(entityManager.createNativeQuery(anyString(), eq(Wr.class)))
                .thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.emptyList());

        List<Wr> result = wrServices.getAllWrBySearchFilter(filter);

        assertNull(result);
    }

}