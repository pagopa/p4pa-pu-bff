package it.gov.pagopa.pu.bff.service;

import it.gov.pagopa.pu.auth.dto.generated.OperatorDTO;
import it.gov.pagopa.pu.auth.dto.generated.OperatorsPage;
import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.auth.dto.generated.UserOrganizationRoles;
import it.gov.pagopa.pu.bff.connector.auth.AuthzService;
import it.gov.pagopa.pu.bff.connector.debt_position.DebtPositionTypeOrgService;
import it.gov.pagopa.pu.bff.connector.organization.OrganizationService;
import it.gov.pagopa.pu.bff.dto.generated.*;
import it.gov.pagopa.pu.bff.exception.InvalidOrganizationException;
import it.gov.pagopa.pu.bff.exception.common.NotFoundException;
import it.gov.pagopa.pu.bff.mapper.OrganizationDTOMapper;
import it.gov.pagopa.pu.bff.mapper.OrganizationDetailMapper;
import it.gov.pagopa.pu.bff.mapper.OrganizationWithDebtPositionTypeOrgCountMapper;
import it.gov.pagopa.pu.bff.mapper.PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapper;
import it.gov.pagopa.pu.bff.service.organization.OrganizationRetrieverServiceImpl;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.dto.generated.CollectionModelDebtPositionTypeOrgCountByOrganizationId;
import it.gov.pagopa.pu.debtpositions.dto.generated.CollectionModelDebtPositionTypeOrgCountByOrganizationIdEmbedded;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionTypeOrgCountByOrganizationId;
import it.gov.pagopa.pu.organization.dto.generated.*;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationRetrieverServiceImplTest {

  @Mock
  private AuthorizationService authorizationServiceMock;
  @Mock
  private OrganizationService organizationServiceMock;
  @Mock
  private DebtPositionTypeOrgService debtPositionTypeOrgServiceMock;
  @Mock
  private OrganizationDTOMapper organizationDTOMapperMock;
  @Mock
  private OrganizationWithDebtPositionTypeOrgCountMapper organizationWithDebtPositionTypeOrgCountMapperMock;
  @Mock
  private PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapper pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock;
  @Mock
  private AuthzService authzServiceMock;
  @Mock
  private OrganizationDetailMapper organizationDetailMapperMock;

  private OrganizationRetrieverServiceImpl organizationService;
  private UserInfo userInfo;
  private UserOrganizationRoles userOrganizationRoles;
  private Organization entityModelOrganization;
  private OrganizationDTO organizationDTO;
  private final String accessToken = "TOKEN";
  private static final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @AfterEach
  void mockito(){
    Mockito.verifyNoMoreInteractions(
      authorizationServiceMock,
      organizationServiceMock,
      debtPositionTypeOrgServiceMock,
      organizationDTOMapperMock,
      organizationWithDebtPositionTypeOrgCountMapperMock,
      authzServiceMock,
      pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock,
      organizationDetailMapperMock);
  }

  @BeforeEach
  void setUp() {
    userOrganizationRoles = new UserOrganizationRoles();
    userOrganizationRoles.setOrganizationIpaCode("testIpaCode");
    userOrganizationRoles.setRoles(Collections.singletonList("ROLE_ADMIN"));

    userInfo = new UserInfo();
    userInfo.setOrganizations(Collections.singletonList(userOrganizationRoles));
    userInfo.setBrokerId(1L);

    entityModelOrganization = new Organization();
    entityModelOrganization.setOrganizationId(123L);
    entityModelOrganization.setIpaCode("testIpaCode");
    entityModelOrganization.setOrgName("Test Organization");

    organizationDTO = OrganizationDTO.builder()
      .organizationId(123L)
      .ipaCode("testIpaCode")
      .orgName("Test Organization")
      .operatorRole(OperatorRole.ROLE_ADMIN)
      .build();

    organizationService = new OrganizationRetrieverServiceImpl(
      authorizationServiceMock,
      organizationServiceMock,
      debtPositionTypeOrgServiceMock,
      organizationDTOMapperMock,
      organizationWithDebtPositionTypeOrgCountMapperMock,
      authzServiceMock,
      pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock,
      organizationDetailMapperMock);
  }

  @Test
  void testGetOrganizations() {
    userInfo.setBrokerId(1L);
    entityModelOrganization.setBrokerId(1L);

    when(organizationServiceMock.getOrganizationByIpaCode(anyString(), anyString()))
      .thenReturn(entityModelOrganization);
    when(organizationDTOMapperMock.mapToOrganizationDTO(any(Organization.class), anyList()))
      .thenReturn(organizationDTO);

    List<OrganizationDTO> result = organizationService.getOrganizations(userInfo, accessToken);

    assertEquals(1, result.size());
    assertEquals(123L, result.getFirst().getOrganizationId());
    assertEquals("testIpaCode", result.getFirst().getIpaCode());
    assertEquals("Test Organization", result.getFirst().getOrgName());
    assertEquals(OperatorRole.ROLE_ADMIN, result.getFirst().getOperatorRole());
  }

  @Test
  void testGetOrganizationsWhenBrokerMismatch() {
    userInfo.setBrokerId(10L);
    entityModelOrganization.setBrokerId(20L);

    when(organizationServiceMock.getOrganizationByIpaCode(anyString(), anyString()))
      .thenReturn(entityModelOrganization);

    List<OrganizationDTO> result = organizationService.getOrganizations(userInfo, accessToken);

    assertTrue(result.isEmpty());
    verify(organizationDTOMapperMock, never()).mapToOrganizationDTO(any(), anyList());
  }

  @Test
  void testGetOrganizations_EmptyList() {
    userInfo.setOrganizations(Collections.emptyList());

    List<OrganizationDTO> result = organizationService.getOrganizations(userInfo, accessToken);

    assertEquals(0, result.size());
  }

  @Test
  void testGetOrganizations_GivenNullOrganization() {
    userOrganizationRoles.setRoles(Collections.emptyList());

    when(organizationServiceMock.getOrganizationByIpaCode(anyString(), anyString()))
      .thenReturn(null);

    List<OrganizationDTO> result = organizationService.getOrganizations(userInfo, accessToken);

    assertTrue(result.isEmpty());
  }

  @Test
  void testGetOrganizations_NotFound() {
    when(organizationServiceMock.getOrganizationByIpaCode(anyString(), anyString()))
      .thenReturn(null);

    List<OrganizationDTO> result = organizationService.getOrganizations(userInfo, accessToken);

    assertTrue(result.isEmpty());
  }

  @Test
  void givenOrganizationsWithDebtPositionTyprOrgCountWhenGetOrganizationsWithDebtPositionTypeOrgCountThenOk() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    String orgName = "orgName";

    Mockito.doNothing().when(authorizationServiceMock)
      .validateBrokerAdminRole(any(UserInfo.class));

    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    List<Organization> organizations = List.of(new Organization());
    pagedModelOrganization.setEmbedded(
      PagedModelOrganizationEmbedded.builder().organizations(organizations)
        .build());
    when(
      organizationServiceMock.getOrganizationByBrokerIdAndOrgName(same(userInfo.getBrokerId()),
        same(orgName), any(
          Pageable.class), eq(null))).thenReturn(pagedModelOrganization);

    CollectionModelDebtPositionTypeOrgCountByOrganizationId collectionDptoCountByOrgId = new CollectionModelDebtPositionTypeOrgCountByOrganizationId();
    List<DebtPositionTypeOrgCountByOrganizationId> debtPositionTypeOrgCountByOrganizationIds = List.of(
      new DebtPositionTypeOrgCountByOrganizationId());
    collectionDptoCountByOrgId.setEmbedded(
      CollectionModelDebtPositionTypeOrgCountByOrganizationIdEmbedded.builder()
        .debtPositionTypeOrgCountByOrganizationIds(
          debtPositionTypeOrgCountByOrganizationIds).build());
    when(
      debtPositionTypeOrgServiceMock.getDebtPositionTypeOrgCountByOrganizationId(
        anyList(), eq(null))).thenReturn(collectionDptoCountByOrgId);

    PagedOrganizationWithDebtPositionTypeOrgCount expectedResult = new PagedOrganizationWithDebtPositionTypeOrgCount();
    when(
      organizationWithDebtPositionTypeOrgCountMapperMock.mapToPagedOrganizationWithDebtPositionTypeOrgCount(
        eq(organizations), eq(debtPositionTypeOrgCountByOrganizationIds), any())).thenReturn(expectedResult);

    PagedOrganizationWithDebtPositionTypeOrgCount result = organizationService.getOrganizationsWithDebtPositionTypeOrgCount(
      1L, orgName, Pageable.unpaged(), loggedUser, null);

    assertEquals(expectedResult, result);
  }

  @Test
  void givenNullPagedModelOrganizationWhenGetOrganizationsWithDebtPositionTypeOrgCountThenReturnEmptyContent() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    String orgName = "orgName";

    Mockito.doNothing().when(authorizationServiceMock)
      .validateBrokerAdminRole(any(UserInfo.class));

    when(
      organizationServiceMock.getOrganizationByBrokerIdAndOrgName(same(userInfo.getBrokerId()),
        same(orgName), any(Pageable.class), eq(null))).thenReturn(null);

    PagedOrganizationWithDebtPositionTypeOrgCount result = organizationService.getOrganizationsWithDebtPositionTypeOrgCount(
      1L, orgName, Pageable.unpaged(), loggedUser, null);

    assertNotNull(result);
    assertTrue(result.getContent().isEmpty());
  }

  @Test
  void givenEmptyOrganizationsWhenGetOrganizationsWithDebtPositionTypeOrgCountThenReturnEmptyContent() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    String orgName = "orgName";

    Mockito.doNothing().when(authorizationServiceMock)
      .validateBrokerAdminRole(any(UserInfo.class));

    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    pagedModelOrganization.setEmbedded(
      PagedModelOrganizationEmbedded.builder().organizations(Collections.emptyList())
        .build());
    when(
      organizationServiceMock.getOrganizationByBrokerIdAndOrgName(same(loggedUser.getBrokerId()),
        same(orgName), any(
          Pageable.class), eq(null))).thenReturn(pagedModelOrganization);

    PagedOrganizationWithDebtPositionTypeOrgCount result = organizationService.getOrganizationsWithDebtPositionTypeOrgCount(
      1L, orgName, Pageable.unpaged(), loggedUser, null);

    assertNotNull(result);
    assertTrue(result.getContent().isEmpty());
  }

  @Test
  void givenMatchingBrokerIdWhenGetOrgFiscalCodeThenOk(){
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    Organization organization = podamFactory.manufacturePojo(Organization.class);
    organization.setBrokerId(loggedUser.getBrokerId());

    when(organizationServiceMock.getOrganizationByOrganizationId(organization.getOrganizationId(),accessToken))
      .thenReturn(organization);

    String result = organizationService.getOrgFiscalCode(organization.getOrganizationId(), loggedUser, accessToken);

    assertNotNull(result);
    assertEquals(organization.getOrgFiscalCode(),result);
  }

  @Test
  void givenNoMatchingBrokerIdWhenGetOrgFiscalCodeThenResourceNotFound(){
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    Organization organization = podamFactory.manufacturePojo(Organization.class);
    organization.setBrokerId(loggedUser.getBrokerId()+1);
    Long organizationId = organization.getOrganizationId();

    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken))
      .thenReturn(organization);

    assertThrows(NotFoundException.class,()->organizationService.getOrgFiscalCode(organizationId, loggedUser, accessToken));
  }

  @Test
  void givenNoOrganizationBrokerIdWhenGetOrgFiscalCodeThenResourceNotFound(){
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    Organization organization = podamFactory.manufacturePojo(Organization.class);
    organization.setBrokerId(null);
    Long organizationId = organization.getOrganizationId();

    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken))
      .thenReturn(organization);

    assertThrows(NotFoundException.class,()->organizationService.getOrgFiscalCode(organizationId, loggedUser, accessToken));
  }

  @Test
  void givenNoOrganizationWhenGetOrgFiscalCodeThenResourceNotFound(){
    UserInfo loggedUser = new UserInfo();
    loggedUser.setBrokerId(1L);
    Long organizationId = 2L;

    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken))
      .thenReturn(null);

    assertThrows(NotFoundException.class,()->organizationService.getOrgFiscalCode(organizationId, loggedUser, accessToken));
  }

  @Test
  void givenPagedModelOrganizationWhenGetOrganizationsByBrokerIdAndFiltersThenReturnCorrectPagedDto() {
    // Given
    Long expectedOrgId = 123L;
    UserOrganizationRoles role = new UserOrganizationRoles();
    role.setOrganizationId(expectedOrgId);
    userInfo.setOrganizations(List.of(role));
    String orgName = "TestOrg";
    String ipaCode = "IPA123";
    String orgFiscalCode = "FISC123";
    Organization organization = new Organization();
    organization.setOrganizationId(123L);
    organization.setIpaCode("testIpaCode");
    List<Organization> organizationsList = Collections.singletonList(organization);

    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    pagedModelOrganization.setEmbedded(
      PagedModelOrganizationEmbedded.builder().organizations(organizationsList).build());

    Set<Long> allowedOrganizationIds = Set.of(expectedOrgId);

    Mockito.doNothing().when(authorizationServiceMock).validateBrokerAdminRole(userInfo);
    when(organizationServiceMock.getOrganizationsByBrokerIdAndFilters(
        userInfo.getBrokerId(), orgName, ipaCode, orgFiscalCode, allowedOrganizationIds, Pageable.ofSize(1), accessToken))
      .thenReturn(pagedModelOrganization);

    DebtPositionTypeOrgCountByOrganizationId mockDptoCount = new DebtPositionTypeOrgCountByOrganizationId();
    mockDptoCount.setOrganizationId(123L);
    mockDptoCount.setActiveOrganizations(10);
    CollectionModelDebtPositionTypeOrgCountByOrganizationId collectionModelDebtPositionTypeOrgCountByOrganizationId = new CollectionModelDebtPositionTypeOrgCountByOrganizationId();
    collectionModelDebtPositionTypeOrgCountByOrganizationId.setEmbedded(new CollectionModelDebtPositionTypeOrgCountByOrganizationIdEmbedded());
    collectionModelDebtPositionTypeOrgCountByOrganizationId.getEmbedded().setDebtPositionTypeOrgCountByOrganizationIds(Collections.singletonList(mockDptoCount));
    when(debtPositionTypeOrgServiceMock.getDebtPositionTypeOrgCountByOrganizationId(
        List.of(123L), accessToken))
      .thenReturn(collectionModelDebtPositionTypeOrgCountByOrganizationId);

    OperatorsPage mockOperatorsPage = new OperatorsPage();
    mockOperatorsPage.setContent(Collections.singletonList(new OperatorDTO()));
    mockOperatorsPage.setTotalElements(5);
    when(authzServiceMock.getOrganizationOperators(
        "testIpaCode", null, null, null, null, PageRequest.of(0, 1), accessToken))
      .thenReturn(mockOperatorsPage);

    Map<Long, Integer> expectedDptoMap = Map.of(123L, 10);
    Map<Long, OperatorsPage> expectedOperatorsMap = Map.of(123L, mockOperatorsPage);
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount expectedResult = new PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount();
    expectedResult.setTotalElements(5L);

    when(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock.map(
        pagedModelOrganization, expectedDptoMap, expectedOperatorsMap))
      .thenReturn(expectedResult);

    // When
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount result = organizationService.getOrganizationsByBrokerIdAndFilters(userInfo, orgName, ipaCode, orgFiscalCode, Pageable.ofSize(1), accessToken);

    // Then
    assertNotNull(result);
    assertEquals(expectedResult, result);
  }

  @Test
  void givenNullOrganizationsWhenGetOrganizationsByBrokerIdAndFiltersThenReturnEmptyPagedDto() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);

    Mockito.doNothing().when(authorizationServiceMock).validateBrokerAdminRole(userInfo);

    when(organizationServiceMock.getOrganizationsByBrokerIdAndFilters(
        eq(userInfo.getBrokerId()), isNull(), isNull(), isNull(), anySet(), eq(pageable), eq(accessToken)))
      .thenReturn(null);

    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount expectedResult = PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount.builder()
      .content(Collections.emptyList())
      .size(0L)
      .totalPages(0L)
      .totalElements(0L)
      .number(0L)
      .build();

    when(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock.map(
        Mockito.isNull(), eq(Collections.emptyMap()), eq(Collections.emptyMap())))
      .thenReturn(expectedResult);

    // When
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount result = organizationService.getOrganizationsByBrokerIdAndFilters(userInfo, null, null, null, pageable, accessToken);

    // Then
    assertNotNull(result);
    assertTrue(result.getContent().isEmpty());
    assertEquals(0L, result.getSize());
    assertEquals(0L, result.getTotalElements());
    assertEquals(0L, result.getTotalPages());
    assertEquals(0L, result.getNumber());
  }

  @Test
  void givenEmbeddedNullWhenGetOrganizationsByBrokerIdAndFiltersThenReturnEmptyPagedDto() {
    // Given
    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    pagedModelOrganization.setEmbedded(null);
    Pageable pageable = Pageable.ofSize(1);

    Mockito.doNothing().when(authorizationServiceMock).validateBrokerAdminRole(userInfo);
    when(organizationServiceMock.getOrganizationsByBrokerIdAndFilters(
        eq(userInfo.getBrokerId()), isNull(), isNull(), isNull(), anySet(), eq(pageable), eq(accessToken)))
      .thenReturn(pagedModelOrganization);

    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount expectedResult =
      new PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount();
    when(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock
        .map(pagedModelOrganization, Collections.emptyMap(), Collections.emptyMap()))
      .thenReturn(expectedResult);

    // When
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount result =
      organizationService.getOrganizationsByBrokerIdAndFilters(
        userInfo, null, null, null, pageable, accessToken);

    // Then
    assertNotNull(result);
    assertEquals(expectedResult, result);
  }

  @Test
  void givenOrganizationsNullWhenGetOrganizationsByBrokerIdAndFiltersThenReturnEmptyPagedDto() {
    // Given
    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    pagedModelOrganization.setEmbedded(new PagedModelOrganizationEmbedded());
    pagedModelOrganization.getEmbedded().setOrganizations(null);
    Pageable pageable = Pageable.ofSize(1);

    Mockito.doNothing().when(authorizationServiceMock).validateBrokerAdminRole(userInfo);
    when(organizationServiceMock.getOrganizationsByBrokerIdAndFilters(
        eq(userInfo.getBrokerId()), isNull(), isNull(), isNull(), anySet(), eq(pageable), eq(accessToken)))
      .thenReturn(pagedModelOrganization);

    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount expectedResult =
      new PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount();
    when(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock
        .map(pagedModelOrganization, Collections.emptyMap(), Collections.emptyMap()))
      .thenReturn(expectedResult);

    // When
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount result =
      organizationService.getOrganizationsByBrokerIdAndFilters(
        userInfo, null, null, null, pageable, accessToken);

    // Then
    assertNotNull(result);
    assertEquals(expectedResult, result);
  }

  @Test
  void givenEmptyOrganizationsListWhenGetOrganizationsByBrokerIdAndFiltersThenReturnEmptyPagedDto() {
    // Given
    PagedModelOrganization pagedModelOrganization = new PagedModelOrganization();
    pagedModelOrganization.setEmbedded(
      PagedModelOrganizationEmbedded.builder().organizations(Collections.emptyList()).build());
    Pageable pageable = Pageable.ofSize(1);

    Mockito.doNothing().when(authorizationServiceMock).validateBrokerAdminRole(userInfo);
    when(organizationServiceMock.getOrganizationsByBrokerIdAndFilters(
        eq(userInfo.getBrokerId()), isNull(), isNull(), isNull(), anySet(), eq(pageable), eq(accessToken)))
      .thenReturn(pagedModelOrganization);

    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount expectedResult =
      new PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount();
    when(pagedOrganizationWithDebtPositionTypeOrgAndOperatorsCountMapperMock
        .map(pagedModelOrganization, Collections.emptyMap(), Collections.emptyMap()))
      .thenReturn(expectedResult);

    // When
    PagedOrganizationWithDebtPositionTypeOrgAndOperatorsCount result =
      organizationService.getOrganizationsByBrokerIdAndFilters(
        userInfo, null, null, null, pageable, accessToken);

    // Then
    assertNotNull(result);
    assertEquals(expectedResult, result);
  }

  @Test
  void givenAdminRoleWhenUpdateOrganizationThenOk() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setUserId("user-123");
    loggedUser.setMappedExternalUserId("operatorExternalUserId");

    Long organizationId = 1L;
    OrganizationUpdateDTO orgDTO = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);
    orgDTO.setOrganizationId(organizationId);
    Organization organization = podamFactory.manufacturePojo(Organization.class);
    organization.setBrokerId(orgDTO.getBrokerId());
    organization.setExternalOrganizationId(orgDTO.getExternalOrganizationId());
    organization.setIpaCode(orgDTO.getIpaCode());
    organization.setOrgFiscalCode(orgDTO.getOrgFiscalCode());
    organization.setOrgName(orgDTO.getOrgName());
    organization.setOrgTypeCode(orgDTO.getOrgTypeCode());

    doNothing().when(authorizationServiceMock).validateAdminRole(organizationId,loggedUser);
    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken)).thenReturn(organization);
    doNothing().when(organizationServiceMock).updateOrganization(orgDTO, accessToken);

    organizationService.updateOrganization(organizationId, orgDTO, loggedUser, accessToken);
  }

  @Test
  void givenUpdatedReadOnlyFieldWhenUpdateOrganizationThenValidationException() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setUserId("user-123");
    loggedUser.setMappedExternalUserId("operatorExternalUserId");

    Long organizationId = 1L;
    OrganizationUpdateDTO orgDTO = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);
    orgDTO.setOrganizationId(organizationId);
    Organization organization = podamFactory.manufacturePojo(Organization.class);
    organization.setBrokerId(orgDTO.getBrokerId());
    organization.setExternalOrganizationId(orgDTO.getExternalOrganizationId());
    organization.setIpaCode(orgDTO.getIpaCode());
    organization.setOrgFiscalCode(orgDTO.getOrgFiscalCode());
    organization.setOrgName(orgDTO.getOrgName());
    organization.setOrgTypeCode(orgDTO.getOrgTypeCode()+"old");

    doNothing().when(authorizationServiceMock).validateAdminRole(organizationId,loggedUser);
    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken)).thenReturn(organization);

    Assertions.assertThrows(ValidationException.class,() -> organizationService.updateOrganization(organizationId, orgDTO, loggedUser, accessToken));
  }

  @Test
  void givenNoExistingOrganizationWhenUpdateOrganizationThenResourceNotFound() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setUserId("user-123");
    loggedUser.setMappedExternalUserId("operatorExternalUserId");

    Long organizationId = 1L;
    OrganizationUpdateDTO orgDTO = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);
    orgDTO.setOrganizationId(organizationId);

    doNothing().when(authorizationServiceMock).validateAdminRole(organizationId,loggedUser);
    when(organizationServiceMock.getOrganizationByOrganizationId(organizationId,accessToken)).thenReturn(null);

    Assertions.assertThrows(NotFoundException.class,() -> organizationService.updateOrganization(organizationId, orgDTO, loggedUser, accessToken));
  }

  @Test
  void givenWrongOrganizationIdWhenUpdateOrganizationThenInvalidOrganizationException() {
    UserInfo loggedUser = new UserInfo();
    loggedUser.setUserId("user-123");
    loggedUser.setMappedExternalUserId("operatorExternalUserId");

    Long organizationId = 1L;
    OrganizationUpdateDTO orgDTO = podamFactory.manufacturePojo(OrganizationUpdateDTO.class);
    orgDTO.setOrganizationId(organizationId+1);

    doNothing().when(authorizationServiceMock).validateAdminRole(organizationId,loggedUser);

    Assertions.assertThrows(InvalidOrganizationException.class,() -> organizationService.updateOrganization(organizationId, orgDTO, loggedUser, accessToken));
  }

  @Test
  void givenExistingOrganizationIdWhenGetOrganizationDetailThenReturnMappedOrganizationDetailDTO() {
    Long organizationId = 123L;
    String ipaCode = "IPA123";

    OrganizationDetailDTO orgDetail = podamFactory.manufacturePojo(OrganizationDetailDTO.class);
    orgDetail.setOrganizationId(organizationId);
    orgDetail.setIpaCode(ipaCode);

    OrganizationDetail expectedDetail = podamFactory.manufacturePojo(OrganizationDetail.class);

    doNothing().when(authorizationServiceMock).validateAdminRole(organizationId, userInfo);

    when(organizationServiceMock.getOrganizationDetail(organizationId, accessToken))
      .thenReturn(orgDetail);

    when(organizationDetailMapperMock.mapToBffDTO(orgDetail))
      .thenReturn(expectedDetail);

    DebtPositionTypeOrgCountByOrganizationId mockDptoCount = new DebtPositionTypeOrgCountByOrganizationId();
    mockDptoCount.setOrganizationId(organizationId);
    mockDptoCount.setActiveOrganizations(7);

    CollectionModelDebtPositionTypeOrgCountByOrganizationId collectionModel =
      new CollectionModelDebtPositionTypeOrgCountByOrganizationId();

    collectionModel.setEmbedded(new CollectionModelDebtPositionTypeOrgCountByOrganizationIdEmbedded());
    collectionModel.getEmbedded().setDebtPositionTypeOrgCountByOrganizationIds(Collections.singletonList(mockDptoCount));

    when(debtPositionTypeOrgServiceMock.getDebtPositionTypeOrgCountByOrganizationId(
      List.of(organizationId), accessToken))
      .thenReturn(collectionModel);

    OperatorsPage mockOperatorsPage = new OperatorsPage();
    mockOperatorsPage.setContent(Collections.singletonList(new OperatorDTO()));
    mockOperatorsPage.setTotalElements(5);

    when(authzServiceMock.getOrganizationOperators(ipaCode, null, null, null, null, PageRequest.of(0, 1), accessToken))
      .thenReturn(mockOperatorsPage);

    OrganizationDetail result = organizationService.getOrganizationDetail(organizationId, userInfo, accessToken);

    assertNotNull(result);
    assertEquals(expectedDetail, result);
    assertEquals(7, result.getDebtPositionTypeOrgCount());
    assertEquals(5, result.getOperatorsCount());
  }

  @Test
  void givenNonExistingOrganizationIdWhenGetOrganizationDetailThenThrowResourceNotFoundException() {
    Long organizationId = 123L;

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(organizationId, userInfo);

    when(organizationServiceMock.getOrganizationDetail(organizationId, accessToken))
      .thenReturn(null);

    NotFoundException ex = assertThrows(NotFoundException.class,
      () -> organizationService.getOrganizationDetail(organizationId, userInfo, accessToken));

    assertTrue(ex.getMessage().contains("Organization having organizationId " + organizationId + " not found"));
  }

  @Test
  void  givenOrgIdAndSubUnitCodeWhenGetOrganizationApiKeysThenReturnListOrgKeys(){
    Long organizationId = 123L;
    String subUnitCode = "CODE";
    List<OrganizationApiKey> expectedResult = List.of(new OrganizationApiKey());

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(organizationId, userInfo);
    when(organizationServiceMock.getOrganizationApiKeys(organizationId, subUnitCode, accessToken))
      .thenReturn(expectedResult);

    List<OrganizationApiKey> result = organizationService.getOrganizationApiKeys(organizationId, subUnitCode, userInfo, accessToken);

    assertNotNull(result);
    assertSame(expectedResult, result);
  }

  @Test
  void  givenApiKeysRequestWhenEncryptAndSaveApiKeyThenOk(){
    Long organizationId = 123L;
    String subUnitCode = "CODE";
    OrganizationApiKeys organizationApiKeys = new OrganizationApiKeys();

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(organizationId, userInfo);
    doNothing().when(organizationServiceMock)
      .encryptAndSaveApiKey(organizationId, organizationApiKeys, subUnitCode, accessToken);

    assertDoesNotThrow(() ->
      organizationService.encryptAndSaveApiKey(organizationId, organizationApiKeys, subUnitCode, userInfo, accessToken));
  }

  @Test
  void  givenOrgIdAndSubUnitCodeWhenGetOrganizationApiKeyThenReturnKey(){
    Long organizationId = 123L;
    String subUnitCode = "CODE";
    OrganizationApiKeys expectedResult = new OrganizationApiKeys();

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(organizationId, userInfo);
    when(organizationServiceMock.getOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, accessToken))
      .thenReturn(expectedResult);

    OrganizationApiKeys result = organizationService.getOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, userInfo, accessToken);

    assertNotNull(result);
    assertSame(expectedResult, result);
  }

  @Test
  void  givenOrgIdAndSubUnitCodeWhenDeleteOrganizationApiKeyThenDoesNotThrow(){
    Long organizationId = 123L;
    String subUnitCode = "CODE";

    doNothing().when(authorizationServiceMock)
      .validateAdminRole(organizationId, userInfo);
    doNothing().when(organizationServiceMock)
      .deleteOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, accessToken);

    assertDoesNotThrow(() -> organizationService.deleteOrganizationApiKey(organizationId, OrganizationApiKeyType.IO, subUnitCode, userInfo, accessToken));
  }
}
