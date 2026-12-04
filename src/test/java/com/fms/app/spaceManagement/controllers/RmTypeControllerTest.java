package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.spaceManagement.services.RmTypeService;
import com.fms.app.utils.ResponseUtil;

class RmTypeControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return RmTypeController.class;
    }

    @Test
    void deleteRoomTypeRejectsNonPositiveIds() {
        RmTypeController controller = new RmTypeController();
        RmTypeService service = mock(RmTypeService.class);
        ReflectionTestUtils.setField(controller, "rmtypeService", service);

        ResponseEntity<?> invalid = ReflectionTestUtils.invokeMethod(controller, "deleteRmcat", 4, 0);
        assertEquals(500, ((ResponseUtil<?>) invalid.getBody()).getCode());
        verify(service, org.mockito.Mockito.never()).deleteRmTypeByID(0, 4);

        ResponseEntity<?> valid = ReflectionTestUtils.invokeMethod(controller, "deleteRmcat", 4, 2);
        assertEquals(200, ((ResponseUtil<?>) valid.getBody()).getCode());
        verify(service).deleteRmTypeByID(2, 4);
    }
}
