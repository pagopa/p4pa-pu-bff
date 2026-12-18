package it.gov.pagopa.pu.bff.connector.registries.config;

import it.gov.pagopa.pu.bff.config.json.JsonConfig;
import it.gov.pagopa.pu.bff.connector.BaseApiHolderTest;
import it.gov.pagopa.pu.registries.dto.generated.RegistryOutcome;
import it.gov.pagopa.pu.registries.dto.generated.RegistryPagoPaEventType;
import it.gov.pagopa.pu.registries.dto.generated.RegistrySilEventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Collections;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistriesApisHolderTest extends BaseApiHolderTest {
  @Mock
  private RestTemplateBuilder restTemplateBuilderMock;

  private RegistriesApisHolder apisHolder;
  private RegistriesApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = RegistriesApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new RegistriesApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getDebtPositionRegistrySearchControllerApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getDebtPositionRegistrySearchControllerApi(accessToken)
        .crudDebtPositionRegistriesFindAllByDebtPositionId(null)
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getDebtPositionRegistrySearchControllerApi(accessToken)
        .crudDebtPositionRegistriesFindAllByDebtPositionId(null)
    );
  }

  @Test
  void whenGetDebtPositionRegistrySearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getDebtPositionRegistrySearchControllerApi(accessToken)
        .crudDebtPositionRegistriesFindAllByDebtPositionId(null),
      apisHolder::unload);
  }

  @Test
  void whenGetInstallmentRegistrySearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getInstallmentRegistrySearchControllerApi(accessToken)
        .crudInstallmentRegistriesFindAllByDebtPositionId(null),
      apisHolder::unload);
  }

  @Test
  void whenGetPagoPaRegistrySearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getPagoPaRegistrySearchControllerApi(accessToken)
        .crudPagopaRegistriesSearchByFilters(RegistryPagoPaEventType.GPD_createPosition, OffsetDateTime.now(), OffsetDateTime.now(), "orgFiscalCode", "iuv", RegistryOutcome.OK, 0, 10, Collections.emptyList()),
      apisHolder::unload);
  }

  @Test
  void whenGetSilRegistryApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getSilRegistryApi(accessToken)
        .getSilRegistry("666"),
      apisHolder::unload);
  }

  @Test
  void whenGetPagoPaRegistryApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getPagoPaRegistryApi(accessToken)
        .getPagoPaRegistry("pagoPaRegistryId"),
      apisHolder::unload);
  }

  @Test
  void whenGetSilRegistrySearchControllerApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getSilRegistrySearchControllerApi(accessToken)
        .crudSilRegistriesSearchByFilters(RegistrySilEventType.PTPR_pivotSILAutorizzaImportFlusso, OffsetDateTime.now(), OffsetDateTime.now(), "orgFiscalCode", "iuv", RegistryOutcome.OK, 0, 10, Collections.emptyList()),
      apisHolder::unload);
  }
}
