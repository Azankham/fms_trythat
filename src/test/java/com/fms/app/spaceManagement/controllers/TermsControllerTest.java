package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.spaceManagement.models.RmTrans;
import com.fms.app.spaceManagement.models.dto.TermsInputDTO;
import com.fms.app.spaceManagement.services.RmTransService;
import com.fms.app.spaceManagement.services.TermsService;
import com.fms.app.utils.ResponseUtil;

class TermsControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return TermsController.class;
    }

    @Test
    void termDeleteDeletesOnlyWhenNoTransactionsReferToIt() {
        TermsController controller = new TermsController();
        TermsService termsService = mock(TermsService.class);
        RmTransService transactionService = mock(RmTransService.class);
        ReflectionTestUtils.setField(controller, "termsservice", termsService);
        ReflectionTestUtils.setField(controller, "rmtransservice", transactionService);
        ReflectionTestUtils.setField(controller, "mapper", new ModelMapper());
        TermsInputDTO input = new TermsInputDTO();
        input.setTermId(5);

        when(transactionService.getRmTransByTermId(5)).thenReturn(Collections.<RmTrans>emptyList());
        ResponseEntity<?> deleted = ReflectionTestUtils.invokeMethod(controller, "deleteTermById", input);
        assertEquals(200, ((ResponseUtil<?>) deleted.getBody()).getCode());
        verify(termsService).deleteTerm(org.mockito.ArgumentMatchers.any());

        when(transactionService.getRmTransByTermId(5)).thenReturn(Collections.singletonList(new RmTrans()));
        ResponseEntity<?> blocked = ReflectionTestUtils.invokeMethod(controller, "deleteTermById", input);
        assertEquals(500, ((ResponseUtil<?>) blocked.getBody()).getCode());
        verify(termsService, times(1)).deleteTerm(org.mockito.ArgumentMatchers.any());
    }
}
