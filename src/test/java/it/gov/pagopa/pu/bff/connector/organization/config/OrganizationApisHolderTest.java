package it.gov.pagopa.pu.bff.connector.organization.config;

import it.gov.pagopa.pu.bff.config.json.JsonConfig;
import it.gov.pagopa.pu.bff.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.organization.dto.generated.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizationApisHolderTest extends BaseApiHolderTest {
  @Mock
  private RestTemplateBuilder restTemplateBuilderMock;

  private OrganizationApisHolder apisHolder;
  private OrganizationApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = OrganizationApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new OrganizationApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getOrganizationSearchControllerApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByIpaCode("IPACODE")
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByIpaCode("IPACODE")
    );
  }

  @Test
  void whenGetOrganizationSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationSearchControllerApi(accessToken)
        .crudOrganizationsFindByIpaCode("IPACODE"),
      apisHolder::unload);
  }

  @Test
  void whenGetAuthnApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getBrokerEntityControllerApi(accessToken)
        .crudGetBroker("BROKERID"),
      apisHolder::unload);
  }

  @Test
  void whenGetTaxonomyThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getTaxonomy(accessToken)
        .crudGetTaxonomy("123"),
      apisHolder::unload
    );
  }

  @Test
  void whenGetTaxonomySearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getTaxonomySearchControllerApi(accessToken)
        .crudTaxonomiesFindByTaxonomyCode(null),
      apisHolder::unload);
  }

  @Test
  void whenGetTaxonomyEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getTaxonomyEntityControllerApi(accessToken)
        .crudTaxonomiesCollectionReasonFindCollectionReasons(null,null,null),
      apisHolder::unload);
  }

  @Test
  void whenGetMacroAreaThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getMacroArea(accessToken)
        .crudTaxonomiesMacroAreaFindMacroAreaCodes(null),
      apisHolder::unload);
  }

  @Test
  void whenGetOrganizationTypesThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationTypes(accessToken)
        .crudTaxonomiesOrganizationTypesFindOrganizationTypes(),
      apisHolder::unload);
  }

  @Test
  void whenGetServiceTypeThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getServiceType(accessToken)
        .crudTaxonomiesServiceTypeFindServiceTypeCodes(null,null),
      apisHolder::unload);
  }

  @Test
  void whenGetTaxonomyCodeThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getTaxonomyCode(accessToken)
        .crudTaxonomiesTaxonomyCodeFindTaxonomyCodes(null,null,null,null),
      apisHolder::unload);
  }

  @Test
  void whenGetOrganizationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationEntityControllerApi(accessToken)
        .crudGetOrganization("1"),
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSilServiceSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrgSilServiceSearchControllerApi(accessToken)
        .crudOrgSilServicesFindAllByOrganizationIdAndServiceType(1L, OrgSilServiceType.ACTUALIZATION),
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSilServiceEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrgSilServiceEntityControllerApi(accessToken)
        .crudGetOrgsilservice(String.valueOf(1L)),
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSilServiceViewSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrgSilServiceViewSearchControllerApi(accessToken)
        .crudOrgSilServicesViewFindOrgSilServicesByFilters(
          1L,"appName",OrgSilServiceType.ACTUALIZATION,true,0,0,Collections.emptyList()),
      apisHolder::unload);
  }

  @Test
  void whenGetOrganizationSilServiceApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrganizationSilServiceApi(accessToken)
        .getOrgSilService(1L),
      apisHolder::unload);
  }

  @Test
  void whenGetOrganizationApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken ->{
        apisHolder.getOrganizationApi(accessToken)
                .updateOrganization(new OrganizationUpdateDTO());
        return voidMock;
      },
      apisHolder::unload);
  }

  @Test
  void whenGetBrokerConfigurationEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getBrokerConfigurationEntityControllerApi(accessToken)
        .crudGetBrokerconfiguration("1"),
      apisHolder::unload);
  }

  @Test
  void whenOrgSubUnitEntityControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getOrgSubUnitEntityControllerApi(accessToken)
        .crudGetOrgsubunit("ID"),
      apisHolder::unload);
  }

  @Test
  void whenGetPdndClientApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getPdndClientApi(accessToken)
        .getPdndClientsByOrganizationIdAndSubUnitCode(1L, "subUnitCode"),
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSubUnitEntityExtendedControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> {
        apisHolder.getOrgSubUnitEntityExtendedControllerApi(accessToken)
          .updateStatus(1L, "subUnitCode", OrgSubUnitStatus.CANCELLED);
        return voidMock;
      },
      apisHolder::unload);
  }

  @Test
  void whenGetPdndServiceApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getPdndServiceApi(accessToken)
        .savePdndService(1L, new PdndServiceRequestDTO(), "subUnitCode"),
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSubUnitSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken ->
        apisHolder.getOrgSubUnitSearchControllerApi(accessToken)
          .crudOrgSubUnitFindAllByOrganizationId(1L)
      ,
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSubUnitOperatorsSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken ->
        apisHolder.getOrgSubUnitOperatorsSearchControllerApi(accessToken)
          .crudOrgSubUnitOperatorsFindByOrganizationIdAndSubUnitCode(1L, "subUnitCode", 0,0,Collections.emptyList())
      ,
      apisHolder::unload);
  }

  @Test
  void whenGetPdndServiceSearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken ->
        apisHolder.getPdndServiceSearchControllerApi(accessToken)
          .crudPdndServicesFindByOrganizationIdAndClientId(1L, "clientId", null)
      ,
      apisHolder::unload);
  }

  @Test
  void whenGetOrgSubUnitApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken ->
        apisHolder.getOrgSubUnitApi(accessToken)
          .getOrgSubUnitWithNoServiceType(1L, PdndServiceType.SEND)
      ,
      apisHolder::unload);
  }
}
