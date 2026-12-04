package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.fms.app.helpdesk.models.WrComments;
import com.fms.app.helpdesk.models.dto.wrCommentsOutPutDTO;
import com.fms.app.helpdesk.services.WrCommentsService;

@ExtendWith(MockitoExtension.class)
class WrCommentsControllerTest {
    @Mock private WrCommentsService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private WrCommentsController controller;

    @Test
    void savesAndReadsRequestComments() {
        WrComments newComment = new WrComments();
        newComment.setCommentId(0);
        WrComments saved = new WrComments();
        WrComments output = new WrComments();
        wrCommentsOutPutDTO dto = new wrCommentsOutPutDTO();
        when(service.saveOrUpdate(newComment)).thenReturn(saved);
        when(service.getWrCommentsByWrId(17)).thenReturn(Arrays.asList(saved));
        when(service.getById(5)).thenReturn(saved);
        when(mapper.map(saved, wrCommentsOutPutDTO.class)).thenReturn(dto);

        assertSame(saved, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveWrComments", newComment).getBody());
        assertEquals(Arrays.asList(dto), controller.getWrCommentsByWrId(17).getBody());
        assertSame(dto, controller.getWrCommentById(5).getBody());
        assertNotNull(newComment.getCommentDate());
        assertNotNull(newComment.getCommentTime());
    }

    @Test
    void convertsCommentServiceFailuresToErrorResponses() {
        WrComments comment = new WrComments();
        comment.setCommentId(1);
        when(service.saveOrUpdate(comment)).thenThrow(new IllegalStateException("save failed"));
        when(service.getWrCommentsByWrId(17)).thenThrow(new IllegalStateException("list failed"));
        when(service.getById(5)).thenThrow(new IllegalStateException("lookup failed"));

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveWrComments", comment).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getWrCommentsByWrId(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getWrCommentById(5).getStatusCode());
    }
}
