package it.gov.pagopa.pu.bff.controller;

import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.bff.security.SecurityUtilsTest;
import it.gov.pagopa.pu.bff.service.pdnd_service.PdndServiceRetrieverService;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.organization.dto.generated.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PdndServiceControllerTest {

  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();
  @Mock
  private PdndServiceRetrieverService pdndServiceRetrieverServiceMock;

  @InjectMocks
  private PdndServiceController controller;

  private static final Long ORGANIZATION_ID = 123L;
  private static final String ORG_SUB_UNIT_CODE = "SUB_UNIT_001";
  private static final String SUB_UNIT_NAME = "SUB_UNIT_001_NAME";
  private static final String ACCESS_TOKEN = "fakeAccessToken";
  private final UserInfo loggedUser = podamFactory.manufacturePojo(UserInfo.class);

  @BeforeEach
  void setUp() {
    SecurityUtilsTest.configureSecurityContext(ACCESS_TOKEN, loggedUser);
  }

  @AfterEach
  void tearDown() {
    verifyNoMoreInteractions(pdndServiceRetrieverServiceMock);
    SecurityUtilsTest.clearSecurityContext();
  }

  @Test
  void givenOrganizationIdAndPdndServiceRequestDTOWhenCreatePdndServiceThenReturnCreatedPdndService() {
    PdndServiceRequestDTO body = podamFactory.manufacturePojo(PdndServiceRequestDTO.class);
    PdndService expectedClient = podamFactory.manufacturePojo(PdndService.class);

    when(pdndServiceRetrieverServiceMock.createPdndService(ORGANIZATION_ID, body, ORG_SUB_UNIT_CODE, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedClient);

    ResponseEntity<PdndService> result = controller.createPdndService(ORGANIZATION_ID, body, ORG_SUB_UNIT_CODE);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedClient, result.getBody());
  }

  @Test
  void givenOrganizationIdPurposeIdAndSubUnitCodeWhenGetPdndServiceThenReturnPdndService() {
    String purposeId = "PURPOSE_001";
    PdndServiceView expectedService = podamFactory.manufacturePojo(PdndServiceView.class);

    when(pdndServiceRetrieverServiceMock.getPdndService(ORGANIZATION_ID, purposeId, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedService);

    ResponseEntity<PdndServiceView> result = controller.getPdndService(ORGANIZATION_ID, purposeId, ORG_SUB_UNIT_CODE);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedService, result.getBody());
  }

  @Test
  void givenOrganizationIdAndServiceTypeAndSubUnitCodeWhenGetPdndServicesThenReturnPdndServices() {
    List<PdndServiceView> expectedResult = List.of(podamFactory.manufacturePojo(PdndServiceView.class));

    when(pdndServiceRetrieverServiceMock.getPdndServices(ORGANIZATION_ID, ORG_SUB_UNIT_CODE, PdndServiceType.SEND, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    ResponseEntity<List<PdndServiceView>> result = controller.getPdndServices(ORGANIZATION_ID, ORG_SUB_UNIT_CODE, PdndServiceType.SEND);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedResult, result.getBody());
  }

  @Test
  void whenGetPdndClientServicesThenReturnOk() {
    String clientId = "clientId";
    PdndServiceType serviceType = PdndServiceType.SEND;
    List<PdndService> expectedResult = List.of(podamFactory.manufacturePojo(PdndService.class));

    when(pdndServiceRetrieverServiceMock.getPdndClientServices(ORGANIZATION_ID, clientId, serviceType, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    ResponseEntity<List<PdndService>> result = controller.getPdndClientServices(ORGANIZATION_ID, clientId, serviceType);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedResult, result.getBody());
  }

  @Test
  void givenOrganizationIdPurposeIdAndSubUnitCodeWhenDeletePdndServiceThenReturnOk() {
    String purposeId = "PURPOSE_001";

    ResponseEntity<Void> result = controller.deletePdndService(ORGANIZATION_ID, purposeId, ORG_SUB_UNIT_CODE);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertNull(result.getBody());
    verify(pdndServiceRetrieverServiceMock)
      .deletePdndService(ORGANIZATION_ID, purposeId, loggedUser, ACCESS_TOKEN);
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

    when(pdndServiceRetrieverServiceMock.getOrgSubUnitsPdndServices(ORGANIZATION_ID, ORG_SUB_UNIT_CODE,
      SUB_UNIT_NAME, pageable, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    ResponseEntity<PagedPdndServiceView> result = controller.getOrgSubUnitsPdndServices(ORGANIZATION_ID, ORG_SUB_UNIT_CODE,
      SUB_UNIT_NAME, pageable);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedResult, result.getBody());
  }

  @Test
  void whenUpdatePdndServiceThenOk() {
    String purposeId = "purposeId";
    PdndServiceUpdateDTO body = podamFactory.manufacturePojo(PdndServiceUpdateDTO.class);
    PdndService expectedService = podamFactory.manufacturePojo(PdndService.class);

    when(pdndServiceRetrieverServiceMock.updatePdndService(ORGANIZATION_ID, purposeId, body, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedService);

    ResponseEntity<PdndService> result = controller.updatePdndService(ORGANIZATION_ID, purposeId, body);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedService, result.getBody());
  }
}
