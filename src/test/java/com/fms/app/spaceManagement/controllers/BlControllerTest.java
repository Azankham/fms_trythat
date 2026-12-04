package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.documents.models.Document;
import com.fms.app.spaceManagement.models.Bl;
import com.fms.app.spaceManagement.models.Site;
import com.fms.app.spaceManagement.models.dto.BLFilterInputDTO;
import com.fms.app.spaceManagement.services.BlService;
import com.fms.app.utils.CommonUtil;
import com.fms.app.utils.ResponseUtil;
import com.fms.paginator.models.FilterCriteria;

class BlControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return BlController.class;
    }

    @Test
    void buildingExistenceCheckUsesIdPairOrCodePairAndHandlesMissingInput() {
        BlController controller = new BlController();
        BlService service = mock(BlService.class);
        ReflectionTestUtils.setField(controller, "blService", service);
        when(service.checkBlExistForBlIdAndSiteId(4, 2)).thenReturn(true);
        when(service.checkBlExistForBlCodeAndSiteCode("B4", "S2")).thenReturn(true);

        BLFilterInputDTO byId = new BLFilterInputDTO();
        byId.setBlId(4);
        byId.setSiteId(2);
        assertEquals("true", responseData(controller.checkBlIdExists(byId)));

        BLFilterInputDTO byCode = new BLFilterInputDTO();
        byCode.setBlId(0);
        byCode.setSiteId(0);
        byCode.setBlCode("B4");
        byCode.setSiteCode("S2");
        assertEquals("true", responseData(controller.checkBlIdExists(byCode)));

        BLFilterInputDTO missingSiteForId = new BLFilterInputDTO();
        missingSiteForId.setBlId(4);
        missingSiteForId.setSiteId(0);
        missingSiteForId.setBlCode("B4");
        missingSiteForId.setSiteCode("S2");
        assertEquals("true", responseData(controller.checkBlIdExists(missingSiteForId)));

        BLFilterInputDTO nullBuildingId = new BLFilterInputDTO();
        nullBuildingId.setSiteId(2);
        nullBuildingId.setBlCode("B4");
        nullBuildingId.setSiteCode("S2");
        assertEquals("true", responseData(controller.checkBlIdExists(nullBuildingId)));

        BLFilterInputDTO nullSiteId = new BLFilterInputDTO();
        nullSiteId.setBlId(4);
        nullSiteId.setBlCode("B4");
        nullSiteId.setSiteCode("S2");
        assertEquals("true", responseData(controller.checkBlIdExists(nullSiteId)));

        BLFilterInputDTO nullSiteCode = new BLFilterInputDTO();
        nullSiteCode.setBlId(0);
        nullSiteCode.setSiteId(0);
        nullSiteCode.setBlCode("B4");
        assertEquals("false", responseData(controller.checkBlIdExists(nullSiteCode)));

        BLFilterInputDTO emptySiteCode = new BLFilterInputDTO();
        emptySiteCode.setBlId(0);
        emptySiteCode.setSiteId(0);
        emptySiteCode.setSiteCode("");
        emptySiteCode.setBlCode("B4");
        assertEquals("false", responseData(controller.checkBlIdExists(emptySiteCode)));

        BLFilterInputDTO missingCode = new BLFilterInputDTO();
        missingCode.setBlId(0);
        missingCode.setSiteId(0);
        missingCode.setSiteCode("S2");
        assertEquals("false", responseData(controller.checkBlIdExists(missingCode)));

        BLFilterInputDTO incomplete = new BLFilterInputDTO();
        incomplete.setBlId(0);
        incomplete.setSiteId(0);
        incomplete.setBlCode("");
        incomplete.setSiteCode("S2");
        assertEquals("false", responseData(controller.checkBlIdExists(incomplete)));

        verify(service).checkBlExistForBlIdAndSiteId(4, 2);
        verify(service, times(4)).checkBlExistForBlCodeAndSiteCode("B4", "S2");
    }

    @Test
    void buildingListConversionFormatsPresentAndMissingNamesAndHandlesNullList() {
        BlController controller = new BlController();
        BlService service = mock(BlService.class);
        ReflectionTestUtils.setField(controller, "blService", service);
        when(service.getAllBl()).thenReturn(
                Arrays.asList(buildingWithNames("Building", true), buildingWithNames(null, false),
                        buildingWithNames("", true)));

        ResponseEntity<?> response = ReflectionTestUtils.invokeMethod(controller, "getAllBl");
        List<?> content = (List<?>) response.getBody();
        BLFilterInputDTO named = (BLFilterInputDTO) content.get(0);
        BLFilterInputDTO unnamed = (BLFilterInputDTO) content.get(1);
        BLFilterInputDTO emptyName = (BLFilterInputDTO) content.get(2);
        assertEquals("BL - Building", named.getBlNameString());
        assertEquals("Site - Campus", named.getSiteNameString());
        assertEquals("BL", unnamed.getBlNameString());
        assertEquals("BL", emptyName.getBlNameString());
        assertEquals("Site", unnamed.getSiteNameString());

        when(service.getAllBl()).thenReturn(null);
        ResponseEntity<?> nullListResponse = ReflectionTestUtils.invokeMethod(controller, "getAllBl");
        assertEquals(0, ((List<?>) nullListResponse.getBody()).size());
    }

    @Test
    void buildingByIdAndSearchAndScrollHandleMissingRecords() {
        BlController controller = new BlController();
        BlService service = mock(BlService.class);
        ReflectionTestUtils.setField(controller, "blService", service);
        when(service.getBlById(1)).thenReturn(null);
        when(service.getAllBl("none")).thenReturn(null);
        when(service.getBlOnScroll(org.mockito.ArgumentMatchers.any(FilterCriteria.class))).thenReturn(null);

        ResponseEntity<?> byId = ReflectionTestUtils.invokeMethod(controller, "getBlById", 1);
        assertEquals(200, byId.getStatusCodeValue());
        assertEquals(0, ((com.fms.app.spaceManagement.models.dto.BLOutputDTO) byId.getBody()).getBlPhoto() == null
                ? 0
                : 1);

        ResponseEntity<?> search = ReflectionTestUtils.invokeMethod(controller, "searchBuilding", "none");
        assertEquals(0, ((List<?>) search.getBody()).size());

        ResponseEntity<?> scroll = ReflectionTestUtils.invokeMethod(controller, "getAllBlByScroll", new FilterCriteria());
        assertEquals(0, ((List<?>) scroll.getBody()).size());
    }

    @Test
    void buildingByIdDecodesPhotoOnlyForPositivePhotoId() {
        BlController controller = new BlController();
        BlService service = mock(BlService.class);
        ReflectionTestUtils.setField(controller, "blService", service);
        byte[] photo = new byte[] { 4, 5, 6 };

        Bl withDocumentButNoPhoto = new Bl();
        withDocumentButNoPhoto.setDoc(document(photo));
        withDocumentButNoPhoto.setBlPhoto(0);
        when(service.getBlById(2)).thenReturn(withDocumentButNoPhoto);
        com.fms.app.spaceManagement.models.dto.BLOutputDTO noPhoto = (com.fms.app.spaceManagement.models.dto.BLOutputDTO)
                ((ResponseEntity<?>) ReflectionTestUtils.invokeMethod(controller, "getBlById", 2)).getBody();
        assertNull(noPhoto.getBlPhoto());

        when(service.getBlById(4)).thenReturn(new Bl());
        com.fms.app.spaceManagement.models.dto.BLOutputDTO withoutDocument =
                (com.fms.app.spaceManagement.models.dto.BLOutputDTO)
                        ((ResponseEntity<?>) ReflectionTestUtils.invokeMethod(controller, "getBlById", 4)).getBody();
        assertNull(withoutDocument.getBlPhoto());

        Bl withPhoto = new Bl();
        withPhoto.setDoc(document(photo));
        withPhoto.setBlPhoto(1);
        when(service.getBlById(3)).thenReturn(withPhoto);
        com.fms.app.spaceManagement.models.dto.BLOutputDTO decoded = (com.fms.app.spaceManagement.models.dto.BLOutputDTO)
                ((ResponseEntity<?>) ReflectionTestUtils.invokeMethod(controller, "getBlById", 3)).getBody();
        assertArrayEquals(photo, decoded.getBlPhoto());
    }

    private Bl buildingWithNames(String buildingName, boolean siteNamePresent) {
        Site site = new Site();
        site.setSiteCode("Site");
        site.setSiteName(siteNamePresent ? "Campus" : null);
        Bl building = new Bl();
        building.setBlId(1);
        building.setBlCode("BL");
        building.setBlName(buildingName);
        building.setSite(site);
        return building;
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
