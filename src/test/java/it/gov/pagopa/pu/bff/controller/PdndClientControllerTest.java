package it.gov.pagopa.pu.bff.controller;

import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.bff.security.SecurityUtilsTest;
import it.gov.pagopa.pu.bff.service.pdnd_client.PdndClientRetrieverService;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.organization.dto.generated.PagedPdndClientView;
import it.gov.pagopa.pu.organization.dto.generated.PdndClientDTO;
import it.gov.pagopa.pu.organization.dto.generated.PdndClientNoSecretDTO;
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
class PdndClientControllerTest {
  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @Mock
  private PdndClientRetrieverService pdndClientRetrieverServiceMock;

  @InjectMocks
  private PdndClientController controller;

  private static final String CLIENT_ID = "CLIENT_001";
  private static final Long ORGANIZATION_ID = 123L;
  private static final String ORG_SUB_UNIT_CODE = "SUB_UNIT_001";
  private static final String SUB_UNIT_NAME = "SUB_UNIT_001_NAME";
  private static final String ACCESS_TOKEN = "fakeAccessToken";
  private final UserInfo loggedUser = TestUtils.getPodamFactory().manufacturePojo(UserInfo.class);

  @BeforeEach
  void setUp() {
    SecurityUtilsTest.configureSecurityContext(ACCESS_TOKEN, loggedUser);
  }

  @AfterEach
  void tearDown() {
    verifyNoMoreInteractions(pdndClientRetrieverServiceMock);
    SecurityUtilsTest.clearSecurityContext();
  }

  @Test
  void givenOrganizationIdAndOrgSubUnitCodeWhenGetPdndClientsThenReturnClients() {
    PdndClientNoSecretDTO expectedClient = TestUtils.getPodamFactory().manufacturePojo(PdndClientNoSecretDTO.class);

    List<PdndClientNoSecretDTO> expectedClients = List.of(expectedClient);

    when(pdndClientRetrieverServiceMock.getPdndClientsByOrganizationIdAndSubUnitCode(ORGANIZATION_ID, ORG_SUB_UNIT_CODE, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedClients);

    ResponseEntity<List<PdndClientNoSecretDTO>> result = controller.getPdndClientsByOrgSubUnitCode(ORGANIZATION_ID, ORG_SUB_UNIT_CODE);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedClients, result.getBody());
  }

  @Test
  void givenOrganizationIdAndClientIdWhenGetPdndClientThenReturnClient() {
    PdndClientNoSecretDTO expectedClient = TestUtils.getPodamFactory().manufacturePojo(PdndClientNoSecretDTO.class);

    when(pdndClientRetrieverServiceMock.getPdndClient(ORGANIZATION_ID, CLIENT_ID, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedClient);

    ResponseEntity<PdndClientNoSecretDTO> result = controller.getPdndClient(ORGANIZATION_ID, CLIENT_ID);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedClient, result.getBody());
  }

  @Test
  void givenOrganizationIdAndPdndClientDTOWhenSavePdndClientThenReturnCreatedClient() {
    PdndClientDTO body = TestUtils.getPodamFactory().manufacturePojo(PdndClientDTO.class);
    PdndClientNoSecretDTO expectedClient = TestUtils.getPodamFactory().manufacturePojo(PdndClientNoSecretDTO.class);

    when(pdndClientRetrieverServiceMock.savePdndClient(ORGANIZATION_ID, body, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedClient);

    ResponseEntity<PdndClientNoSecretDTO> result = controller.savePdndClient(ORGANIZATION_ID, body);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedClient, result.getBody());
  }

  @Test
  void givenOrganizationIdAndClientIdWhenDeletePdndClientThenOk() {
    doNothing().when(pdndClientRetrieverServiceMock)
      .deletePdndClient(ORGANIZATION_ID, CLIENT_ID, loggedUser, ACCESS_TOKEN);

    ResponseEntity<Void> result = controller.deletePdndClient(ORGANIZATION_ID,CLIENT_ID);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
  }

  @Test
  void whenGetOrgSubUnitsPdndClientsThenReturnOk() {
    Pageable pageable = Pageable.ofSize(5);
    PagedPdndClientView expectedResult = podamFactory.manufacturePojo(PagedPdndClientView.class);

    when(pdndClientRetrieverServiceMock.getOrgSubUnitsPdndClients(ORGANIZATION_ID, ORG_SUB_UNIT_CODE,
      SUB_UNIT_NAME, pageable, loggedUser, ACCESS_TOKEN))
      .thenReturn(expectedResult);

    ResponseEntity<PagedPdndClientView> result = controller.getOrgSubUnitsPdndClients(ORGANIZATION_ID, ORG_SUB_UNIT_CODE,
      SUB_UNIT_NAME, pageable);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertSame(expectedResult, result.getBody());
  }
}
