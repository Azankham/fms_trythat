package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.WrComments;
import com.fms.app.helpdesk.repository.IWrCommentsRepository;

@ExtendWith(MockitoExtension.class)
class WrCommentsServiceTest {
    @Mock private IWrCommentsRepository repository;
    @InjectMocks private WrCommentsService service;

    @Test
    void savesAndRetrievesComments() {
        WrComments comment = new WrComments();
        when(repository.save(comment)).thenReturn(comment);
        when(repository.findByWrId(9)).thenReturn(Arrays.asList(comment));
        when(repository.findById(2)).thenReturn(Optional.of(comment));

        assertSame(comment, service.saveOrUpdate(comment));
        assertSame(comment, service.getWrCommentsByWrId(9).get(0));
        assertSame(comment, service.getById(2));
    }
}
