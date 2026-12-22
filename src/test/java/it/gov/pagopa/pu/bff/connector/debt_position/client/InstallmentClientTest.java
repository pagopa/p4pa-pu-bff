package it.gov.pagopa.pu.bff.connector.debt_position.client;

import it.gov.pagopa.pu.bff.connector.debt_position.config.DebtPositionApisHolder;
import it.gov.pagopa.pu.bff.dto.InstallmentViewFiltersDTO;
import it.gov.pagopa.pu.bff.dto.LocalDateIntervalFilter;
import it.gov.pagopa.pu.bff.exception.common.RestInvokeNotFoundException;
import it.gov.pagopa.pu.bff.utils.PageUtils;
import it.gov.pagopa.pu.debtpositions.client.generated.InstallmentApi;
import it.gov.pagopa.pu.debtpositions.client.generated.InstallmentNoPiiSearchControllerApi;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDetailDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentNoPII;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentStatus;
import it.gov.pagopa.pu.debtpositions.dto.generated.PagedInstallmentsView;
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
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InstallmentClientTest {

  @Mock
  private DebtPositionApisHolder debtPositionApisHolderMock;
  @Mock
  private InstallmentNoPiiSearchControllerApi installmentNoPiiSearchControllerApi;
  @Mock
  private InstallmentApi installmentApiMock;

  private InstallmentClient installmentClient;

  @BeforeEach
  void setUp() {
    installmentClient = new InstallmentClient(debtPositionApisHolderMock);
  }

  @AfterEach
  void verifyNoMoreInteractions() {
    Mockito.verifyNoMoreInteractions(
      debtPositionApisHolderMock,
      installmentApiMock
    );
  }

  @Test
  void whenGetInstallmentsThenInvokeWithAccessToken() {
    String accessToken = "ACCESSTOKEN";
    PagedInstallmentsView expectedResult = new PagedInstallmentsView();

    LocalDate dueDateFrom = LocalDate.now().minusDays(30);
    LocalDate dueDateTo = LocalDate.now();
    LocalDateIntervalFilter dueDateFilter = new LocalDateIntervalFilter(dueDateFrom, dueDateTo);

    InstallmentViewFiltersDTO filtersDTO = new InstallmentViewFiltersDTO(
      1L, "operatorExternalUserId", dueDateFilter, "iuv", "iud", "fiscalCode", Collections.emptyList(), 2L, InstallmentStatus.PAID);
    Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());

    when(debtPositionApisHolderMock.getInstallmentApi(accessToken))
      .thenReturn(installmentApiMock);

    when(installmentApiMock.getInstallmentsByFilters(
      filtersDTO.getOrganizationId(),
      filtersDTO.getOperatorExternalUserId(),
      filtersDTO.getDueDate().getFrom(),
      filtersDTO.getDueDate().getTo(),
      filtersDTO.getIuv(),
      filtersDTO.getIud(),
      filtersDTO.getFiscalCode(),
      filtersDTO.getDebtPositionOrigins(),
      filtersDTO.getDebtPositionTypeOrgId(),
      filtersDTO.getStatus(),
      PageUtils.getPageNumber(pageable),
      PageUtils.getPageSize(pageable),
      PageUtils.getSortList(pageable)))
      .thenReturn(expectedResult);

    PagedInstallmentsView result = installmentClient.getInstallments(filtersDTO, pageable, accessToken);

    assertSame(expectedResult, result);
  }

  @Test
  void whenGetInstallmentDetailThenInvokeWithAccessToken() {
    Long installmentId = 123L;
    String operatorExternalUserId = "operatorExternalUserId";
    String accessToken = "ACCESSTOKEN";
    InstallmentDetailDTO expectedResult = new InstallmentDetailDTO();

    when(debtPositionApisHolderMock.getInstallmentApi(accessToken))
      .thenReturn(installmentApiMock);
    when(installmentApiMock.getInstallmentDetail(installmentId, operatorExternalUserId))
      .thenReturn(expectedResult);

    InstallmentDetailDTO result = installmentClient.getInstallmentDetail(installmentId, operatorExternalUserId, accessToken);

    assertSame(expectedResult, result);
  }

  @Test
  void givenExceptionWhenGetInstallmentDetailThenReturnNull() {
    Long installmentId = 123L;
    String operatorExternalUserId = "operatorExternalUserId";
    String accessToken = "ACCESSTOKEN";

    when(debtPositionApisHolderMock.getInstallmentApi(accessToken))
      .thenReturn(installmentApiMock);
    when(installmentApiMock.getInstallmentDetail(installmentId, operatorExternalUserId))
      .thenThrow(new RestInvokeNotFoundException("APPNAME", HttpStatus.NOT_FOUND, "ERROR", "ERRORCODE", "ERRORMESSAGE", "BODY"));

    InstallmentDetailDTO result = installmentClient.getInstallmentDetail(installmentId, operatorExternalUserId, accessToken);

    Assertions.assertNull(result);
  }

  @Test
  void whenGetInstallmentFromTransferSemanticKeyThenInvokeWithAccessToken() {
    Long organizationId = 1L;
    String iuv = "iuv";
    String iur = "iur";
    Integer transferIndex = 2;
    String operatorExternalUserId = "operatorExternalUserId";
    String accessToken = "ACCESSTOKEN";
    InstallmentNoPII expectedResult = new InstallmentNoPII();

    when(debtPositionApisHolderMock.getInstallmentNoPiiSearchControllerApi(accessToken))
      .thenReturn(installmentNoPiiSearchControllerApi);
    when(installmentNoPiiSearchControllerApi.crudInstallmentsFindAuthorizedByTransferSemanticKey(organizationId, iuv, iur, transferIndex, operatorExternalUserId, null))
      .thenReturn(expectedResult);

    InstallmentNoPII result = installmentClient.getInstallmentFromTransferSemanticKey(organizationId, iuv, iur, transferIndex, operatorExternalUserId, null, accessToken);

    assertSame(expectedResult, result);
  }

  @Test
  void givenExceptionWhenGetInstallmentFromTransferSemanticKeyThenReturnNull() {
    Long organizationId = 1L;
    String iuv = "iuv";
    String iur = "iur";
    Integer transferIndex = 2;
    String operatorExternalUserId = "operatorExternalUserId";
    String accessToken = "ACCESSTOKEN";

    when(debtPositionApisHolderMock.getInstallmentNoPiiSearchControllerApi(accessToken))
      .thenReturn(installmentNoPiiSearchControllerApi);
    when(installmentNoPiiSearchControllerApi.crudInstallmentsFindAuthorizedByTransferSemanticKey(organizationId, iuv, iur, transferIndex, operatorExternalUserId, null))
      .thenThrow(new RestInvokeNotFoundException("APPNAME", HttpStatus.NOT_FOUND, "ERROR", "ERRORCODE", "ERRORMESSAGE", "BODY"));

    InstallmentNoPII result = installmentClient.getInstallmentFromTransferSemanticKey(organizationId, iuv, iur, transferIndex, operatorExternalUserId, null, accessToken);

    Assertions.assertNull(result);
  }

}
