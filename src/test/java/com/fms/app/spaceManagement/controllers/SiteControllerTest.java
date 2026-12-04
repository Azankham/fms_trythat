package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.documents.models.Document;
import com.fms.app.spaceManagement.models.Site;
import com.fms.app.spaceManagement.models.dto.SiteFilterInputDTO;
import com.fms.app.spaceManagement.services.SiteService;
import com.fms.app.utils.CommonUtil;
import com.fms.app.utils.ResponseUtil;

class SiteControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return SiteController.class;
    }

    @Test
    void siteListConversionHandlesNamedNullAndEmptyNames() {
        SiteController controller = new SiteController();
        SiteService service = mock(SiteService.class);
        ReflectionTestUtils.setField(controller, "siteService", service);
        when(service.getAllSite()).thenReturn(Arrays.asList(
                site("Headquarters"), site(null), site("")));

        ResponseEntity<?> response = controller.getSitesList();
        List<?> content = (List<?>) response.getBody();
        assertEquals("HQ - Headquarters", ((SiteFilterInputDTO) content.get(0)).getSiteNameString());
        assertEquals("HQ", ((SiteFilterInputDTO) content.get(1)).getSiteNameString());
        assertEquals("HQ", ((SiteFilterInputDTO) content.get(2)).getSiteNameString());
    }

    @Test
    void siteByIdHandlesNullRecordsAndConditionalPhotoDecoding() {
        SiteController controller = new SiteController();
        SiteService service = mock(SiteService.class);
        ReflectionTestUtils.setField(controller, "siteService", service);
        byte[] photo = new byte[] { 7, 8, 9 };
        Site withoutDocument = site("Campus");
        Site withDocumentButNoPhoto = site("Campus");
        withDocumentButNoPhoto.setDoc(document(photo));
        withDocumentButNoPhoto.setSitePhoto(0);
        Site withPhoto = site("Campus");
        withPhoto.setDoc(document(photo));
        withPhoto.setSitePhoto(1);
        when(service.getSiteById(1)).thenReturn(null);
        when(service.getSiteById(2)).thenReturn(withoutDocument);
        when(service.getSiteById(3)).thenReturn(withDocumentButNoPhoto);
        when(service.getSiteById(4)).thenReturn(withPhoto);

        Map<?, ?> missing = (Map<?, ?>) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getSiteById", 1)).getBody();
        assertTrue(missing.containsKey("site"));
        assertFalse(missing.containsKey("sitePhoto"));
        Map<?, ?> noDocument = (Map<?, ?>) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getSiteById", 2)).getBody();
        assertFalse(noDocument.containsKey("sitePhoto"));
        Map<?, ?> noPhoto = (Map<?, ?>) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getSiteById", 3)).getBody();
        assertFalse(noPhoto.containsKey("sitePhoto"));
        Map<?, ?> decoded = (Map<?, ?>) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getSiteById", 4)).getBody();
        assertArrayEquals(photo, (byte[]) decoded.get("sitePhoto"));
    }

    @Test
    void siteIdExistsOnlyForPositiveIds() {
        SiteController controller = new SiteController();
        SiteService service = mock(SiteService.class);
        ReflectionTestUtils.setField(controller, "siteService", service);
        when(service.checkSiteIdExistForCode(1)).thenReturn(true);

        SiteFilterInputDTO valid = new SiteFilterInputDTO();
        valid.setSiteId(1);
        SiteFilterInputDTO zero = new SiteFilterInputDTO();
        zero.setSiteId(0);

        assertEquals("true", responseData(controller.checkSiteIdExists(valid)));
        assertEquals("false", responseData(controller.checkSiteIdExists(zero)));
        verify(service).checkSiteIdExistForCode(1);
    }

    private Site site(String name) {
        Site site = new Site();
        site.setSiteId(1);
        site.setSiteCode("HQ");
        site.setSiteName(name);
        site.setSitePhoto(1);
        return site;
    }

    private Document document(byte[] content) {
        Document document = new Document();
        document.setFileContent(CommonUtil.compressBytes(content));
        return document;
    }

    private String responseData(ResponseEntity<?> response) {
        return ((ResponseUtil<?>) response.getBody()).getText();
    }
}
