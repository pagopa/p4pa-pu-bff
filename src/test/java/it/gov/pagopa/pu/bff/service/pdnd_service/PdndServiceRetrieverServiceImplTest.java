package it.gov.pagopa.pu.bff.service.pdnd_service;

import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.bff.connector.organization.PdndServiceService;
import it.gov.pagopa.pu.bff.service.AuthorizationService;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.organization.dto.generated.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PdndServiceRetrieverServiceImplTest {

  private static final Long ORGANIZATION_ID = 123L;
  private static final String SUB_UNIT_CODE = "SUB_UNIT_001";
  private static final String SUB_UNIT_NAME = "SUB_UNIT_001_NAME";
  private static final String ACCESS_TOKEN = "fakeAccessToken";

  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();
  private static final UserInfo USER_INFO = podamFactory.manufacturePojo(UserInfo.class);

  @Mock
  private AuthorizationService authorizationServiceMock;
  @Mock
  private PdndServiceService pdndServiceServiceMock;
  @InjectMocks
  private PdndServiceRetrieverServiceImpl pdndServiceRetriever;

  @AfterEach
  void tearDown() {
    verifyNoMoreInteractions(
      authorizationServiceMock,
      pdndServiceServiceMock
    );
  }

  @Test
  void givenAuthorizedAdminWhenCreatePdndServiceThenReturnService() {
    PdndServiceRequestDTO pdndServiceRequestDTO = podamFactory.manufacturePojo(PdndServiceRequestDTO.class);
    PdndService expectedResult = podamFactory.manufacturePojo(PdndService.class);

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    when(pdndServiceServiceMock.savePdndService(ORGANIZATION_ID, pdndServiceRequestDTO, SUB_UNIT_CODE, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    PdndService result = pdndServiceRetriever.createPdndService(ORGANIZATION_ID, pdndServiceRequestDTO, SUB_UNIT_CODE, USER_INFO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenAuthorizedAdminWhenGetPdndServiceThenReturnService() {
    String purposeId = "PURPOSE_001";
    PdndServiceView expectedResult = podamFactory.manufacturePojo(PdndServiceView.class);

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    when(pdndServiceServiceMock.getPdndService(ORGANIZATION_ID, purposeId, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    PdndServiceView result = pdndServiceRetriever.getPdndService(ORGANIZATION_ID, purposeId, USER_INFO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenAuthorizedAdminWhenGetPdndServicesThenReturnServices() {
    List<PdndServiceView> expectedResult = List.of(podamFactory.manufacturePojo(PdndServiceView.class));

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    when(pdndServiceServiceMock.getPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, PdndServiceType.SEND, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    List<PdndServiceView> result = pdndServiceRetriever.getPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, PdndServiceType.SEND, USER_INFO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenAuthorizedAdminWhenGetPdndClientServicesThenOk() {
    String clientId = "clientId";
    PdndServiceType serviceType = PdndServiceType.SEND;
    List<PdndService> expectedResult = List.of(podamFactory.manufacturePojo(PdndService.class));

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);
    when(pdndServiceServiceMock.findByOrganizationIdAndClientId(ORGANIZATION_ID, clientId, serviceType, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    List<PdndService> result = pdndServiceRetriever.getPdndClientServices(ORGANIZATION_ID, clientId, serviceType, USER_INFO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenAuthorizedAdminWhenDeletePdndServiceThenDeleteService() {
    String purposeId = "PURPOSE_001";

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    doNothing().when(pdndServiceServiceMock)
      .deletePdndService(ORGANIZATION_ID, purposeId, ACCESS_TOKEN);

    pdndServiceRetriever.deletePdndService(ORGANIZATION_ID, purposeId, USER_INFO, ACCESS_TOKEN);
  }

  @Test
  void whenGetOrgSubUnitsPdndServicesThenReturnOk() {
    Pageable pageable = Pageable.ofSize(5);
    PagedPdndServiceView expectedResult = PagedPdndServiceView.builder()
      .content(List.of(new PdndServiceView()))
      .size(5L)
      .number(0L)
      .totalPages(1L)
      .totalElements(1L)
      .build();

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    when(pdndServiceServiceMock.getOrgSubUnitsPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE,
      SUB_UNIT_NAME, pageable, ACCESS_TOKEN)).thenReturn(expectedResult);

    PagedPdndServiceView result = pdndServiceRetriever
      .getOrgSubUnitsPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, SUB_UNIT_NAME, pageable, USER_INFO, ACCESS_TOKEN);

    assertNotNull(result);
    assertSame(expectedResult, result);
  }

  @Test
  void whenUpdatePdndServiceThenOk() {
    String purposeId = "purposeId";
    PdndServiceUpdateDTO pdndServiceUpdateDTO = podamFactory.manufacturePojo(PdndServiceUpdateDTO.class);
    PdndService expectedResult = podamFactory.manufacturePojo(PdndService.class);

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(ORGANIZATION_ID, USER_INFO);

    when(pdndServiceServiceMock.updatePdndService(purposeId, pdndServiceUpdateDTO, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    PdndService result = pdndServiceRetriever.updatePdndService(ORGANIZATION_ID, purposeId, pdndServiceUpdateDTO, USER_INFO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }
}
