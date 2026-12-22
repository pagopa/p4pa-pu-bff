package it.gov.pagopa.pu.bff.controller;

import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.bff.dto.generated.*;
import it.gov.pagopa.pu.bff.security.SecurityUtilsTest;
import it.gov.pagopa.pu.bff.service.organization.OrganizationRetrieverService;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKey;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeyType;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationApiKeys;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationUpdateDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationControllerTest {

  @Mock
  private OrganizationRetrieverService organizationRetrieverServiceMock;

  @InjectMocks
  private OrganizationController organizationController;

  private final String accessToken = "fakeAccessToken";
  private final UserInfo loggedUser = TestUtils.getPodamFactory().manufacturePojo(UserInfo.class);

  private List<OrganizationDTO> organizationDTOList;

  @BeforeEach
  void setUp() {
    SecurityUtilsTest.configureSecurityContext(accessToken, loggedUser);

    organizationDTOList = new ArrayList<>();
    OperatorRole operatorRole = OperatorRole.ROLE_ADMIN;

    OrganizationDTO organizationDTO = OrganizationDTO.builder()
      .organizationId(123L)
      .ipaCode("IPA001")
      .orgName("Test Organization")
      .operatorRole(operatorRole)
      .build();

    organizationDTOList.add(organizationDTO);
  }

  @AfterEach
  void verifyNoMoreInteractions() {
    Mockito.verifyNoMoreInteractions(
      organizationRetrieverServiceMock
    );
  }

  @AfterEach
  void clearContext() {
    SecurityUtilsTest.clearSecurityContext();
  }

  @Test
  void testGetOrganizations() {
    when(organizationRetrieverServiceMock.getOrganizations(Mockito.same(loggedUser), Mockito.same(accessToken))).thenReturn(organizationDTOList);

    ResponseEntity<List<OrganizationDTO>> response = organizationController.getOrganizations();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(1, response.getBody().size());
    assertEquals("Test Organization", response.getBody().getFirst().getOrgName());
    assertEquals(OperatorRole.ROLE_ADMIN, response.getBody().getFirst().getOperatorRole());
  }

  @Test
  void testGetOrganizationsWithDebtPositionTypeOrgCount() {
    PagedOrganizationWithDebtPositionTypeOrgCount expected = PagedOrganizationWithDebtPositionTypeOrgCount.builder()
      .content(List.of(
        OrganizationWithDebtPositionTypeOrgCount.builder().organizationId(1L)
          .organizationName("orgName").ipaCode("ipaCode")
          .debtPositionTypeOrgCount(3).build()))
      .size(1L)
      .totalElements(1L)
      .totalPages(1L)
      .number(0L)
      .build();
    when(organizationRetrieverServiceMock.getOrganizationsWithDebtPositionTypeOrgCount(eq(1L), eq("orgName"), any(), Mockito.same(loggedUser), Mockito.same(accessToken)))
      .thenReturn(expected);

    ResponseEntity<PagedOrganizationWithDebtPositionTypeOrgCount> response = organizationController.getOrganizationsWithDebtPositionTypeOrgCount(1L, "orgName", Pageable.unpaged());

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(1, response.getBody().getContent().size());
    assertEquals("orgName", response.getBody().getContent().getFirst().getOrganizationName());
    assertEquals(3, response.getBody().getContent().getFirst().getDebtPositionTypeOrgCount());
  }

  @Test
  void givenPageableWhenGetOrganizationsByBrokerIdAndFiltersThenReturnPagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount() {
    //given
    String orgName = "TestOrg";
    String ipaCode = "IPA123";
    String orgFiscalCode = "FISC123";
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount = new PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount();
    Mockito.when(organizationRetrieverServiceMock.getOrganizationsByBrokerIdAndFilters(eq(loggedUser), eq(orgName), eq(ipaCode), eq(orgFiscalCode), any(Pageable.class), eq(accessToken))).thenReturn(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount);
    //when
    ResponseEntity<PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount> result = organizationController.getOrganizationsByBrokerIdAndFilters(orgName, ipaCode, orgFiscalCode, Pageable.ofSize(1));
    //then
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertNotNull(result.getBody());
    assertEquals(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount, result.getBody());
  }

  @Test
  void givenCorrectRequestWhenUpdateOrganizationThenOk() {
    Long organizationId = 1L;
    OrganizationUpdateDTO organization = new OrganizationUpdateDTO();

    doNothing().when(organizationRetrieverServiceMock).updateOrganization(organizationId, organization, loggedUser, accessToken);

    ResponseEntity<Void> response = organizationController.updateOrganization(organizationId, organization);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  @Test
  void givenOrganizationIdWhenGetOrganizationDetailThenReturnOrganizationDetailDTO() {
    OrganizationDetail organizationDetailDTO = new OrganizationDetail();
    Long organizationId = 1L;

    Mockito.when(organizationRetrieverServiceMock.getOrganizationDetail(organizationId, loggedUser, accessToken)).thenReturn(organizationDetailDTO);

    ResponseEntity<OrganizationDetail> result = organizationController.getOrganizationDetail(organizationId);

    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertNotNull(result.getBody());
    assertEquals(organizationDetailDTO, result.getBody());
  }

  @Test
  void givenOrgIdAndSubUnitCodeWhenGetOrganizationApiKeysThenReturnListOrgApiKeys() {
    List<OrganizationApiKey> expectedResult = List.of(new OrganizationApiKey());
    Long organizationId = 123L;
    String subUnitCode = "CODE";

    when(organizationRetrieverServiceMock.getOrganizationApiKeys(organizationId, subUnitCode, loggedUser, accessToken)).thenReturn(expectedResult);

    ResponseEntity<List<OrganizationApiKey>> result = organizationController.getOrganizationApiKeys(organizationId, subUnitCode);

    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertNotNull(result.getBody());
    assertEquals(expectedResult, result.getBody());
  }

  @Test
  void givenCorrectRequestWhenEncryptAndSaveApiKeyThenOk() {
    Long organizationId = 1L;
    String subUnitCode = "CODE";
    OrganizationApiKeys organizationApiKeys = new OrganizationApiKeys();

    doNothing().when(organizationRetrieverServiceMock)
      .encryptAndSaveApiKey(organizationId, organizationApiKeys, subUnitCode, loggedUser, accessToken);

    ResponseEntity<Void> response = organizationController.encryptAndSaveApiKey(organizationId, organizationApiKeys, subUnitCode);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  @Test
  void givenOrgIdAndSubUnitCodeWhenGetOrganizationApiKeyThenReturnApiKey() {
    OrganizationApiKeys expectedResult = new OrganizationApiKeys();
    Long organizationId = 123L;
    String subUnitCode = "CODE";

    when(organizationRetrieverServiceMock.getOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, loggedUser, accessToken))
      .thenReturn(expectedResult);

    ResponseEntity<OrganizationApiKeys> result = organizationController.getOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode);

    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertNotNull(result.getBody());
    assertEquals(expectedResult, result.getBody());
  }

  @Test
  void givenValidRequestWhenDeleteOrganizationApiKeyThenNoContent() {
    Long organizationId = 1L;
    String subUnitCode = "CODE";

    doNothing().when(organizationRetrieverServiceMock)
      .deleteOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, loggedUser, accessToken);

    ResponseEntity<Void> response = organizationController.deleteOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
  }
}
