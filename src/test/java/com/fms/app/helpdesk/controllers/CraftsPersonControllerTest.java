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

import com.fms.app.helpdesk.models.CraftsPerson;
import com.fms.app.helpdesk.services.CraftsPersonService;
import com.fms.paginator.models.FilterDTOCopy;
import com.fms.paginator.models.GenericPagedResponse;

@ExtendWith(MockitoExtension.class)
class CraftsPersonControllerTest {
    @Mock private CraftsPersonService service;
    @InjectMocks private CraftsPersonController controller;

    @Test
    void handlesCraftspersonCrudSearchAndTechnicianQueries() {
        CraftsPerson craftsPerson = new CraftsPerson();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(craftsPerson)).thenReturn(craftsPerson);
        when(service.getAllCraftsperson()).thenReturn(Arrays.asList(craftsPerson));
        when(service.getAllCraftspersonPaginated(filter)).thenReturn(ControllerTestSupport.page(craftsPerson));
        when(service.getCraftspersonById(2)).thenReturn(craftsPerson);
        when(service.getCraftspersonByCfNameAndComp("Riley")).thenReturn(true);
        when(service.getCraftspersonByEmail("riley@example.test")).thenReturn(false);
        when(service.getAllUnAssignTechnician(4)).thenReturn(Arrays.asList(craftsPerson));
        when(service.getAllTechniciansByTradeId(5)).thenReturn(Arrays.asList(craftsPerson));

        assertSame(craftsPerson, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveCraftsperson", craftsPerson).getBody());
        assertEquals(Arrays.asList(craftsPerson), controller.getAllCraftsperson().getBody());
        assertTrue(controller.getAllCraftspersonPaginated(filter).getBody() instanceof GenericPagedResponse);
        assertSame(craftsPerson, controller.getCraftspersonByCfId(2).getBody());
        assertEquals(HttpStatus.OK, controller.deleteByCfId(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExistCfByName("Riley").getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExistCfByEmail("riley@example.test").getStatusCode());
        assertEquals(Arrays.asList(craftsPerson), controller.getAllUnAssignTechnician(4).getBody());
        assertEquals(Arrays.asList(craftsPerson), controller.getAllTechniciansByTradeId(5).getBody());
        verify(service).deleteCraftsperosn(craftsPerson);
    }

    @Test
    void convertsCraftspersonServiceFailuresToErrorResponses() {
        CraftsPerson craftsPerson = new CraftsPerson();
        FilterDTOCopy filter = new FilterDTOCopy();
        when(service.saveOrUpdate(craftsPerson)).thenThrow(new IllegalStateException("save failed"));
        when(service.getAllCraftsperson()).thenThrow(new IllegalStateException("list failed"));
        when(service.getAllCraftspersonPaginated(filter)).thenThrow(new IllegalStateException("page failed"));
        when(service.getCraftspersonById(2)).thenThrow(new IllegalStateException("lookup failed"));
        when(service.getCraftspersonById(3)).thenReturn(craftsPerson);
        doThrow(new IllegalStateException("delete failed")).when(service).deleteCraftsperosn(any());
        when(service.getCraftspersonByCfNameAndComp("Riley")).thenThrow(new IllegalStateException("name failed"));
        when(service.getCraftspersonByEmail("riley@example.test")).thenThrow(new IllegalStateException("email failed"));
        when(service.getAllUnAssignTechnician(4)).thenThrow(new IllegalStateException("unassigned failed"));
        when(service.getAllTechniciansByTradeId(5)).thenThrow(new IllegalStateException("trade lookup failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveCraftsperson", craftsPerson).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllCraftsperson().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllCraftspersonPaginated(filter).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getCraftspersonByCfId(2).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteByCfId(3).getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExistCfByName("Riley").getStatusCode());
        assertEquals(HttpStatus.OK, controller.checkIsExistCfByEmail("riley@example.test").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllUnAssignTechnician(4).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getAllTechniciansByTradeId(5).getStatusCode());
    }
}
