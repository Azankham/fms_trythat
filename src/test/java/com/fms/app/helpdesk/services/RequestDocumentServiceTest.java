package com.fms.app.helpdesk.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fms.app.helpdesk.models.RequestDocuments;
import com.fms.app.helpdesk.repository.RequestDocumentRepository;

@ExtendWith(MockitoExtension.class)
class RequestDocumentServiceTest {
    @Mock private RequestDocumentRepository repository;
    @InjectMocks private RequestDocumentService service;

    @Test
    void savesListsAndDeletesDocuments() {
        RequestDocuments document = new RequestDocuments();
        when(repository.findByRequestId(17)).thenReturn(Arrays.asList(document));

        service.saveDocuments(document);
        assertSame(document, service.getDocumentsByRequest(17).get(0));
        service.deleteById(3);

        verify(repository).save(document);
        verify(repository).deleteById(3);
    }
}
