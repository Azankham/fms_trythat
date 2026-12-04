package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.SlaRequestSteps;
import com.fms.app.helpdesk.repository.SlaRequestStepsRepository;

@ExtendWith(MockitoExtension.class)
class SlaRequestStepsServicesTest {
    @Mock private SlaRequestStepsRepository repository;
    @Mock private EntityManager entityManager;
    @InjectMocks private SlaRequestStepsServices service;

    @Test
    void delegatesSlaStepOperationsAndFormatsRestrictions() {
        SlaRequestSteps step = new SlaRequestSteps();
        when(repository.save(step)).thenReturn(step);
        when(repository.findAllBySlaResponseParametersId(4)).thenReturn(Arrays.asList(step));
        when(repository.findAllBySlaResponseParametersIdAndWrStatus(4, "Open"))
                .thenReturn(Arrays.asList(step));

        assertSame(step, service.saveOrUpdate(step));
        assertSame(step, service.getAllBySlaResponseParamId(4).get(0));
        assertSame(step, service.getAllBySlaResponseParamIdAndWrStatus(4, "Open").get(0));
        assertEquals("step_type = 'Approval'", service.createStringRestriction("step_type", "Approval"));
        assertEquals("team_id is null", service.createIntRestriction("team_id", null));
        service.delete(6);
        verify(repository).deleteById(6);
    }

    @Test
    void checksStepExistenceForNullAndPopulatedIdentifiers() {
        SlaRequestSteps step = new SlaRequestSteps();
        step.setSlaRequestStepsId(11);
        step.setSlaResponseParametersId(4);
        step.setStepType("Approval");
        step.setWrStatus("Open");
        step.setEmId(9);
        step.setCfId(12);
        step.setTeamId(7);
        Query query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1L, 0L);

        assertTrue(service.checkIsExist(step));
        step.setEmId(null);
        step.setCfId(null);
        step.setTeamId(null);
        step.setStepType(null);
        step.setWrStatus(null);
        assertFalse(service.checkIsExist(step));

        assertEquals("step_type is null", service.createStringRestriction("step_type", null));
        assertEquals("team_id = '7'", service.createIntRestriction("team_id", 7));
    }
}
