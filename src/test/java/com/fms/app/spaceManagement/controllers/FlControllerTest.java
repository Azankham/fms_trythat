package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.spaceManagement.models.Bl;
import com.fms.app.spaceManagement.models.Fl;
import com.fms.app.spaceManagement.models.Site;
import com.fms.app.spaceManagement.models.dto.FLFilterInputDTO;
import com.fms.app.spaceManagement.services.FlService;
import com.fms.app.utils.ResponseUtil;

class FlControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return FlController.class;
    }

    @Test
    void floorExistenceChecksCoverIdCodeAndMissingInputCases() {
        FlController controller = new FlController();
        FlService service = mock(FlService.class);
        ReflectionTestUtils.setField(controller, "flService", service);
        when(service.checkFlExistForSvgName("plan.svg")).thenReturn(true);
        when(service.checkFlExistForFlIdAndBlId(2, 1)).thenReturn(true);
        when(service.checkFlExistForFlCodeAndBlId("F2", 1)).thenReturn(true);

        assertEquals("true", responseData(controller.checkFloorExistsforSvg("plan.svg")));
        assertEquals("false", responseData(controller.checkFloorExistsforSvg("")));
        assertEquals("false", responseData(controller.checkFloorExistsforSvg(null)));

        FLFilterInputDTO byId = new FLFilterInputDTO();
        byId.setFlId(2);
        byId.setBlId(1);
        assertEquals("true", responseData(controller.checkFlIdExists(byId)));

        FLFilterInputDTO byIdWithoutBuilding = new FLFilterInputDTO();
        byIdWithoutBuilding.setFlId(2);
        byIdWithoutBuilding.setBlId(0);
        byIdWithoutBuilding.setFlCode("F2");
        assertEquals("false", responseData(controller.checkFlIdExists(byIdWithoutBuilding)));

        FLFilterInputDTO nullFloorId = new FLFilterInputDTO();
        nullFloorId.setBlId(1);
        nullFloorId.setFlCode("F2");
        assertEquals("true", responseData(controller.checkFlIdExists(nullFloorId)));

        FLFilterInputDTO nullBuildingId = new FLFilterInputDTO();
        nullBuildingId.setFlId(2);
        nullBuildingId.setFlCode("F2");
        assertEquals("false", responseData(controller.checkFlIdExists(nullBuildingId)));

        FLFilterInputDTO byCode = new FLFilterInputDTO();
        byCode.setFlId(0);
        byCode.setFlCode("F2");
        byCode.setBlId(1);
        assertEquals("true", responseData(controller.checkFlIdExists(byCode)));

        FLFilterInputDTO missingCode = new FLFilterInputDTO();
        missingCode.setFlId(0);
        missingCode.setBlId(1);
        assertEquals("false", responseData(controller.checkFlIdExists(missingCode)));

        FLFilterInputDTO nullCode = new FLFilterInputDTO();
        nullCode.setFlId(0);
        nullCode.setBlId(1);
        assertEquals("false", responseData(controller.checkFlIdExists(nullCode)));

        FLFilterInputDTO missingBuildingForCode = new FLFilterInputDTO();
        missingBuildingForCode.setFlId(0);
        missingBuildingForCode.setFlCode("F2");
        missingBuildingForCode.setBlId(0);
        assertEquals("false", responseData(controller.checkFlIdExists(missingBuildingForCode)));

        FLFilterInputDTO incomplete = new FLFilterInputDTO();
        incomplete.setFlId(0);
        incomplete.setFlCode("");
        incomplete.setBlId(1);
        assertEquals("false", responseData(controller.checkFlIdExists(incomplete)));

        verify(service).checkFlExistForSvgName("plan.svg");
        verify(service).checkFlExistForFlIdAndBlId(2, 1);
        verify(service, times(2)).checkFlExistForFlCodeAndBlId("F2", 1);
    }

    @Test
    void floorListConversionFormatsPresentAndMissingNames() {
        FlController controller = new FlController();
        FlService service = mock(FlService.class);
        ReflectionTestUtils.setField(controller, "flService", service);
        when(service.getAllFl()).thenReturn(
                Arrays.asList(floorWithNames("Floor", "Building", "Campus"), floorWithNames(null, null, null),
                        floorWithNames("", "Building", "Campus")));

        ResponseEntity<?> response = ReflectionTestUtils.invokeMethod(controller, "getAllFl");
        List<?> content = (List<?>) response.getBody();
        FLFilterInputDTO named = (FLFilterInputDTO) content.get(0);
        FLFilterInputDTO unnamed = (FLFilterInputDTO) content.get(1);
        FLFilterInputDTO emptyName = (FLFilterInputDTO) content.get(2);

        assertEquals("BL - FL - Floor", named.getFlNameString());
        assertEquals("BL - Building", named.getBlNameString());
        assertEquals("Site - Campus", named.getSiteNameString());
        assertEquals("BL - FL", unnamed.getFlNameString());
        assertEquals("BL", unnamed.getBlNameString());
        assertEquals("Site", unnamed.getSiteNameString());
        assertEquals("BL - FL", emptyName.getFlNameString());
    }

    private Fl floorWithNames(String floorName, String buildingName, String siteName) {
        Site site = new Site();
        site.setSiteCode("Site");
        site.setSiteName(siteName);
        Bl building = new Bl();
        building.setBlId(1);
        building.setBlCode("BL");
        building.setBlName(buildingName);
        building.setSite(site);
        Fl floor = new Fl();
        floor.setFlId(2);
        floor.setFlCode("FL");
        floor.setFlName(floorName);
        floor.setBl(building);
        return floor;
    }

    private String responseData(ResponseEntity<?> response) {
        return ((ResponseUtil<?>) response.getBody()).getText();
    }
}
