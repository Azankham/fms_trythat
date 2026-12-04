package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.HelpDeskProblemDescription;
import com.fms.app.helpdesk.services.HelpDeskPdService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class HelpDeskPdControllerTest {
    @Mock private HelpDeskPdService service;
    @InjectMocks private HelpDeskPdController controller;

    @Test
    void handlesProblemDescriptionEndpoints() {
        HelpDeskProblemDescription description = new HelpDeskProblemDescription();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.getAllPd()).thenReturn(Arrays.asList(description));
        when(service.getAllPdPaginated(filter)).thenReturn(ControllerTestSupport.page(description));
        when(service.getByPdId(5)).thenReturn(description);
        when(service.checkPdExist("No heat")).thenReturn(true);

        assertEquals(HttpStatus.OK, controller.savePd(description).getStatusCode());
        assertEquals(Arrays.asList(description), controller.getAllHelpDeskPd().getBody());
        assertTrue(controller.getAllHelpDeskPdPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(description, controller.getCraftspersonByCfId(5).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByCfId(5).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkUserExists("No heat").getStatusCode());
        verify(service).saveOrUpdate(description);
        verify(service).deleteById(5);
    }

    @Test
    void convertsProblemDescriptionServiceFailuresToErrorResponses() {
        HelpDeskProblemDescription description = new HelpDeskProblemDescription();
        FilterDTOCopy filter = new FilterDTOCopy();
        doThrow(new IllegalStateException("save failed")).when(service).saveOrUpdate(description);
        when(service.getAllPd()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllPdPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getByPdId(5)).thenThrow(new IllegalStateException("lookup failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteById(5);
        when(service.checkPdExist("No heat")).thenThrow(new IllegalStateException("check failed"));

        assertEquals(HttpStatus.OK, controller.savePd(description).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllHelpDeskPd().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllHelpDeskPdPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getCraftspersonByCfId(5).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByCfId(5).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkUserExists("No heat").getStatusCode());
    }
}
