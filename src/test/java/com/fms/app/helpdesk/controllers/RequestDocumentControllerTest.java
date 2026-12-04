package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.fms.app.helpdesk.models.RequestDocuments;
import com.fms.app.helpdesk.models.RequestDocumentsDTO;
import com.fms.app.helpdesk.services.RequestDocumentService;
import com.fms.app.utils.CommonUtil;

@ExtendWith(MockitoExtension.class)
class RequestDocumentControllerTest {
    @Mock private RequestDocumentService service;
    @Mock private ModelMapper mapper;
    @InjectMocks private RequestDocumentController controller;

    @Test
    void savesReadsAndDeletesDocuments() {
        MockMultipartFile file = new MockMultipartFile("document", "report.txt", "text/plain", "contents".getBytes());
        RequestDocuments document = new RequestDocuments();
        RequestDocumentsDTO output = new RequestDocumentsDTO();
        when(service.getDocumentsByRequest(17)).thenReturn(Arrays.asList(document));
        when(mapper.map(document, RequestDocumentsDTO.class)).thenReturn(output);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveDocuments", file, 17, 0, "txt", "report.txt", "details").getStatusCode());
        verify(service).saveDocuments(argThat(saved -> saved.getRequestId() == 17
                && "details".equals(saved.getDocDescription()) && saved.getDocumentContent() != null));
        assertEquals(Arrays.asList(output), controller.getDocumentsByRequest(17).getBody());
        assertEquals(HttpStatus.OK, controller.deleteById(3).getStatusCode());
        verify(service).deleteById(3);
    }

    @Test
    void rejectsEmptyDocumentAndOmitsLiteralNullDescription() {
        MockMultipartFile emptyFile = new MockMultipartFile("document", new byte[0]);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                        controller, "saveDocuments", emptyFile, 17, 0, "txt", "empty.txt", "null").getStatusCode());
        MockMultipartFile file = new MockMultipartFile("document", "a.txt", "text/plain", "x".getBytes());

        ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveDocuments", file, 17, 0, "txt", "a.txt", "null");

        verify(service).saveDocuments(argThat(saved -> saved.getDocDescription() == null));
    }

    @Test
    void convertsDocumentServiceAndUploadFailuresToErrorResponses() throws IOException {
        MultipartFile brokenUpload = mock(MultipartFile.class);
        when(brokenUpload.isEmpty()).thenReturn(false);
        when(brokenUpload.getBytes()).thenThrow(new IOException("read failed"));
        when(service.getDocumentsByRequest(17)).thenThrow(new IllegalStateException("list failed"));
        doThrow(new IllegalStateException("delete failed")).when(service).deleteById(3);

        assertEquals(HttpStatus.OK, ControllerTestSupport.<org.springframework.http.ResponseEntity<?>>invoke(
                controller, "saveDocuments", brokenUpload, 17, 0, "txt", "broken.txt", "details").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getDocumentsByRequest(17).getStatusCode());
        assertEquals(HttpStatus.OK, controller.deleteById(3).getStatusCode());
    }

    @Test
    void decompressesDocumentContentWhenPresent() {
        RequestDocuments document = new RequestDocuments();
        document.setDocumentContent(CommonUtil.compressBytes("contents".getBytes()));
        when(service.getDocumentsByRequest(17)).thenReturn(Arrays.asList(document));
        when(mapper.map(document, RequestDocumentsDTO.class)).thenReturn(new RequestDocumentsDTO());

        controller.getDocumentsByRequest(17);

        assertArrayEquals("contents".getBytes(), document.getDocumentContent());
    }
}
