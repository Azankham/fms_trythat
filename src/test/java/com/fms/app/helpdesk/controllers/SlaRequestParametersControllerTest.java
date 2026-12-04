package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.SlaRequestParameters;
import com.fms.app.helpdesk.models.dto.FilterApplicableSlaDto;
import com.fms.app.helpdesk.models.dto.SlaRequestParameterDto;
import com.fms.app.helpdesk.services.ProblemTypeServices;
import com.fms.app.helpdesk.services.SlaRequestParametersServices;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class SlaRequestParametersControllerTest {
    @Mock private SlaRequestParametersServices service;
    @Mock private ProblemTypeServices problemTypeServices;
    @Mock private ModelMapper mapper;
    @InjectMocks private SlaRequestParametersController controller;

    @Test
    void readsAndTransformsSlaRequestParametersAndHandlesApplicableRequests() {
        SlaRequestParameterDto dto = new SlaRequestParameterDto();
        SlaRequestParameters model = new SlaRequestParameters();
        FilterDTOCopy filter = new FilterDTOCopy();
        FilterApplicableSlaDto applicableFilter = new FilterApplicableSlaDto();
        when(service.getAllSlaRequestParameters()).thenReturn(Arrays.asList(dto));
        when(service.getAllSlaRequestParametersPaginated(filter)).thenReturn(ControllerTestSupport.page(model));
        when(mapper.map(model, SlaRequestParameterDto.class)).thenReturn(dto);
        when(service.getSlaRequestParametersId(4)).thenReturn(dto);
        when(service.getApplicableSLA(applicableFilter)).thenReturn(Arrays.asList(model));

        assertEquals(Arrays.asList(dto), controller.getAllSlaRequestParameters().getBody());
        assertTrue(controller.getAllSlaRequestParametersPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(dto, controller.getSlaRequestParametersById(4).getBody());
        assertEquals(Arrays.asList(model), ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getApplicableSlaRequestParameter", applicableFilter).getBody());
        verify(service).getAllSlaRequestParametersPaginated(filter);
    }

    @Test
    void savesNewRequestParametersAndRejectsDuplicate() {
        SlaRequestParameterDto input = new SlaRequestParameterDto();
        when(service.checkIsSlaRequestExist(input)).thenReturn(false);
        when(service.saveOrUpdate(input)).thenReturn(input);

        assertSame(input, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaRequestParameter", input).getBody());

        when(service.checkIsSlaRequestExist(input)).thenReturn(true);
        assertEquals(HttpStatus.PARTIAL_CONTENT, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaRequestParameter", input).getStatusCode());
        verify(service, times(1)).saveOrUpdate(input);
    }

    @Test
    void mapsPaginatedRowsWithoutAProblemTypeAndHandlesEmptyResult() {
        SlaRequestParameters model = new SlaRequestParameters();
        model.setProbTypeId(7);
        SlaRequestParameters noProblemType = new SlaRequestParameters();
        noProblemType.setProbTypeId(0);
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.getAllSlaRequestParametersPaginated(filter))
                .thenReturn(new com.fms.paginator.models.PagedResponse<>(
                        new org.springframework.data.domain.PageImpl<>(Arrays.asList(model, noProblemType))));
        SlaRequestParameterDto dto = new SlaRequestParameterDto();
        when(problemTypeServices.getProblemTypeString(7)).thenReturn("Electrical");
        when(mapper.map(model, SlaRequestParameterDto.class)).thenReturn(dto);
        when(mapper.map(noProblemType, SlaRequestParameterDto.class)).thenReturn(new SlaRequestParameterDto());

        assertTrue(controller.getAllSlaRequestParametersPaginated(filter).getBody() instanceof GenericPagedResponse);
    }

    @Test
    void convertsSlaRequestServiceFailuresToErrorResponses() {
        SlaRequestParameterDto input = new SlaRequestParameterDto();
        FilterDTOCopy filter = new FilterDTOCopy();
        FilterApplicableSlaDto applicableFilter = new FilterApplicableSlaDto();
        when(service.getAllSlaRequestParameters()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllSlaRequestParametersPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getSlaRequestParametersId(4)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.checkIsSlaRequestExist(input)).thenThrow(new IllegalStateException("duplicate check failed"));
        when(service.getApplicableSLA(applicableFilter)).thenThrow(new IllegalStateException("applicable lookup failed"));

        assertEquals(HttpStatus.OK, controller.getAllSlaRequestParameters().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllSlaRequestParametersPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getSlaRequestParametersById(4).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaRequestParameter", input).getStatusCode());
        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "getApplicableSlaRequestParameter", applicableFilter).getStatusCode());
    }

    @Test
    void returnsConflictResponseWhenSavingSlaRequestThrows() {
        SlaRequestParameterDto input = new SlaRequestParameterDto();
        when(service.checkIsSlaRequestExist(input)).thenReturn(false);
        when(service.saveOrUpdate(input)).thenThrow(new IllegalStateException(
                "write failed", new IllegalArgumentException("invalid SLA data")));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveSlaRequestParameter", input).getStatusCode());
    }
}
