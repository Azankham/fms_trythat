package com.fms.app.spaceManagement.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fms.app.documents.models.Document;
import com.fms.app.spaceManagement.models.Bl;
import com.fms.app.spaceManagement.models.Fl;
import com.fms.app.spaceManagement.models.Rm;
import com.fms.app.spaceManagement.models.RmTeams;
import com.fms.app.spaceManagement.models.Site;
import com.fms.app.spaceManagement.models.dto.RMFilterInputDTO;
import com.fms.app.spaceManagement.models.dto.RMOutputDTO;
import com.fms.app.spaceManagement.models.dto.SpaceFilterReportDTO;
import com.fms.app.spaceManagement.repository.RmTeamsRepository;
import com.fms.app.spaceManagement.services.RmService;
import com.fms.app.utils.ResponseUtil;
import com.fms.app.utils.CommonUtil;

class RmControllerTest extends ControllerMethodTestSupport {
    @Override
    protected Class<?> controllerType() {
        return RmController.class;
    }

    @Test
    void parameterColorRoutesEverySupportedParameterAndIgnoresUnknownValues() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        RmTeamsRepository teamsRepository = mock(RmTeamsRepository.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        ReflectionTestUtils.setField(controller, "rmteamsrepo", teamsRepository);
        ReflectionTestUtils.setField(controller, "mapper", new ModelMapper());
        List<?> expected = Collections.emptyList();
        when(service.getrmwithdivisioncolor(1, 2)).thenReturn(Collections.emptyList());
        when(service.getrmwithdepartmentcolor(1, 2)).thenReturn(Collections.emptyList());
        when(service.getrmwithrmcatcolor(1, 2)).thenReturn(Collections.emptyList());
        when(service.getrmwithrmtypecolor(1, 2)).thenReturn(Collections.emptyList());

        for (String parameter : new String[] { "division", "department", "rmcat", "rmtype", "other" }) {
            RMFilterInputDTO input = new RMFilterInputDTO();
            input.setBlId(1);
            input.setFlId(2);
            input.setParameterName(parameter);
            ResponseEntity<?> response = controller.getrmlistwithparamcolor(input);
            assertEquals("other".equals(parameter) ? null : expected, response.getBody(), parameter);
        }

        verify(service).getrmwithdivisioncolor(1, 2);
        verify(service).getrmwithdepartmentcolor(1, 2);
        verify(service).getrmwithrmcatcolor(1, 2);
        verify(service).getrmwithrmtypecolor(1, 2);
    }

    @Test
    void checkRoomIdExistsCallsServiceOnlyWhenAllIdsArePositive() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        when(service.checkRmIdExistForCode(3, 1, 2)).thenReturn(true);

        RMFilterInputDTO complete = new RMFilterInputDTO();
        complete.setRmId(3);
        complete.setBlId(1);
        complete.setFlId(2);
        RMFilterInputDTO incomplete = new RMFilterInputDTO();
        incomplete.setRmId(0);
        incomplete.setBlId(1);
        incomplete.setFlId(2);
        RMFilterInputDTO missingBuilding = new RMFilterInputDTO();
        missingBuilding.setRmId(3);
        missingBuilding.setBlId(0);
        missingBuilding.setFlId(2);
        RMFilterInputDTO missingFloor = new RMFilterInputDTO();
        missingFloor.setRmId(3);
        missingFloor.setBlId(1);
        missingFloor.setFlId(0);

        assertEquals("true", responseData(controller.checkRmIdExists(complete)));
        assertEquals("false", responseData(controller.checkRmIdExists(incomplete)));
        assertEquals("false", responseData(controller.checkRmIdExists(missingBuilding)));
        assertEquals("false", responseData(controller.checkRmIdExists(missingFloor)));
        verify(service).checkRmIdExistForCode(3, 1, 2);
    }

    @Test
    void roomListConversionFormatsNamedAndUnnamedRooms() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        when(service.getAllRm()).thenReturn(Arrays.asList(
                roomWithNames(true, "Room"), roomWithNames(false, null), roomWithNames(false, "")));

        ResponseEntity<?> response = ReflectionTestUtils.invokeMethod(controller, "getAllRm");
        List<?> content = (List<?>) response.getBody();
        RMFilterInputDTO named = (RMFilterInputDTO) content.get(0);
        RMFilterInputDTO unnamed = (RMFilterInputDTO) content.get(1);
        RMFilterInputDTO emptyName = (RMFilterInputDTO) content.get(2);

        assertEquals("BL - FL - RM - Room", named.getRmNameString());
        assertEquals("Site - Campus", named.getSiteNameString());
        assertEquals("1 - 2 - 3", unnamed.getRmNameString());
        assertEquals("1 - 2 - 3", emptyName.getRmNameString());
        assertEquals("Site", unnamed.getSiteNameString());
        assertEquals("FL", unnamed.getFlNameString());
        assertEquals("BL", unnamed.getBlNameString());
    }

    @Test
    void roomReportFiltersHandleNullAndZeroInputs() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        RmTeamsRepository teamsRepository = mock(RmTeamsRepository.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        ReflectionTestUtils.setField(controller, "rmteamsrepo", teamsRepository);
        ReflectionTestUtils.setField(controller, "mapper", new ModelMapper());
        when(service.getAllRm()).thenReturn(Collections.singletonList(reportRoom()));

        assertEquals(1, ((List<?>) controller.getRoomforreport(new SpaceFilterReportDTO()).getBody()).size());

        SpaceFilterReportDTO zeroValues = new SpaceFilterReportDTO();
        zeroValues.setBlId(0);
        zeroValues.setFlId(0);
        zeroValues.setDivId(0);
        zeroValues.setDepId(0);
        zeroValues.setRmcatId(0);
        zeroValues.setRmtypeId(0);
        zeroValues.setTeamId(0);
        zeroValues.setRmUse("");
        zeroValues.setSpaceStandard("");
        zeroValues.setSubDepId(0);
        assertEquals(1, ((List<?>) controller.getRoomforreport(zeroValues).getBody()).size());

        SpaceFilterReportDTO unassignedTeam = new SpaceFilterReportDTO();
        unassignedTeam.setTeamId(1);
        when(teamsRepository.findAllByTeamId(1)).thenReturn(Collections.emptyList());
        assertEquals(1, ((List<?>) controller.getRoomforreport(unassignedTeam).getBody()).size());
    }

    @Test
    void roomByIdHandlesMissingAndPresentPhotoData() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        byte[] photo = new byte[] { 1, 2, 3 };

        when(service.getRmById(1)).thenReturn(new Rm());
        RMOutputDTO withoutDocument = (RMOutputDTO) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getRmById", 1)).getBody();
        assertEquals(null, withoutDocument.getRmPhoto());

        Rm withDocumentButNoPhoto = new Rm();
        withDocumentButNoPhoto.setDoc(document(photo));
        withDocumentButNoPhoto.setRmPhoto1(0);
        when(service.getRmById(2)).thenReturn(withDocumentButNoPhoto);
        RMOutputDTO noPhoto = (RMOutputDTO) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getRmById", 2)).getBody();
        assertEquals(null, noPhoto.getRmPhoto());

        Rm withPhoto = new Rm();
        withPhoto.setDoc(document(photo));
        withPhoto.setRmPhoto1(1);
        when(service.getRmById(3)).thenReturn(withPhoto);
        RMOutputDTO decoded = (RMOutputDTO) ((ResponseEntity<?>) ReflectionTestUtils
                .invokeMethod(controller, "getRmById", 3)).getBody();
        assertArrayEquals(photo, decoded.getRmPhoto());
    }

    @Test
    void reportFilterAppliesEachConditionAndReturnsOnlyTheMatchingRoom() {
        RmController controller = new RmController();
        RmService service = mock(RmService.class);
        RmTeamsRepository teamsRepository = mock(RmTeamsRepository.class);
        ReflectionTestUtils.setField(controller, "rmService", service);
        ReflectionTestUtils.setField(controller, "rmteamsrepo", teamsRepository);
        ReflectionTestUtils.setField(controller, "mapper", new ModelMapper());

        List<Rm> rooms = new ArrayList<>();
        rooms.add(reportRoom());
        rooms.add(changed(reportRoom(), "blId"));
        rooms.add(changed(reportRoom(), "flId"));
        rooms.add(changed(reportRoom(), "divId"));
        rooms.add(changed(reportRoom(), "depId"));
        rooms.add(changed(reportRoom(), "rmcatId"));
        rooms.add(changed(reportRoom(), "rmtypeId"));
        rooms.add(changed(reportRoom(), "team"));
        rooms.add(changed(reportRoom(), "rmUse"));
        rooms.add(changed(reportRoom(), "spaceStandard"));
        rooms.add(changed(reportRoom(), "subDepId"));
        when(service.getAllRm()).thenReturn(rooms);
        when(teamsRepository.findAllByTeamId(1)).thenReturn(roomTeamsFor(rooms, 1));

        SpaceFilterReportDTO filter = new SpaceFilterReportDTO();
        filter.setBlId(1);
        filter.setFlId(2);
        filter.setDivId(3);
        filter.setDepId(4);
        filter.setRmcatId(5);
        filter.setRmtypeId(6);
        filter.setTeamId(1);
        filter.setRmUse("office");
        filter.setSpaceStandard("standard");
        filter.setSubDepId(7);

        ResponseEntity<?> response = controller.getRoomforreport(filter);
        assertEquals(1, ((List<?>) response.getBody()).size());
    }

    private Rm reportRoom() {
        Rm room = new Rm();
        room.setBlId(1);
        room.setFlId(2);
        room.setRmId(10);
        room.setDivId(3);
        room.setDepId(4);
        room.setRmcatId(5);
        room.setRmtypeId(6);
        room.setSubDepId(7);
        room.setRmUse("office");
        room.setSpaceStandard("standard");
        return room;
    }

    private Rm roomWithNames(boolean namesPresent, String roomName) {
        Site site = new Site();
        site.setSiteCode("Site");
        site.setSiteName(namesPresent ? "Campus" : null);
        Bl building = new Bl();
        building.setBlId(1);
        building.setBlCode("BL");
        building.setBlName(namesPresent ? "Building" : null);
        building.setSiteId(1);
        building.setSite(site);
        Fl floor = new Fl();
        floor.setFlId(2);
        floor.setFlCode("FL");
        floor.setFlName(namesPresent ? "Floor" : null);
        floor.setBl(building);
        Rm room = new Rm();
        room.setRmId(3);
        room.setRmCode("RM");
        room.setRmName(roomName);
        room.setBlId(1);
        room.setFlId(2);
        room.setBl(building);
        room.setFl(floor);
        return room;
    }

    private Document document(byte[] content) {
        Document document = new Document();
        document.setFileContent(CommonUtil.compressBytes(content));
        return document;
    }

    private Rm changed(Rm room, String property) {
        if ("blId".equals(property)) {
            room.setBlId(11);
        } else if ("flId".equals(property)) {
            room.setFlId(12);
        } else if ("divId".equals(property)) {
            room.setDivId(13);
        } else if ("depId".equals(property)) {
            room.setDepId(14);
        } else if ("rmcatId".equals(property)) {
            room.setRmcatId(15);
        } else if ("rmtypeId".equals(property)) {
            room.setRmtypeId(16);
        } else if ("team".equals(property)) {
            room.setRmId(17);
        } else if ("rmUse".equals(property)) {
            room.setRmUse("meeting");
        } else if ("spaceStandard".equals(property)) {
            room.setSpaceStandard("other");
        } else if ("subDepId".equals(property)) {
            room.setSubDepId(18);
        }
        return room;
    }

    private String responseData(ResponseEntity<?> response) {
        return ((ResponseUtil<?>) response.getBody()).getText();
    }

    private List<RmTeams> roomTeamsFor(List<Rm> rooms, int teamId) {
        List<RmTeams> roomTeams = new ArrayList<>();
        for (Rm room : rooms) {
            if (room.getRmId() != 17) {
                roomTeams.add(new RmTeams(null, room.getBlId(), room.getFlId(), room.getRmId(), teamId, 100));
            }
        }
        return roomTeams;
    }
}
