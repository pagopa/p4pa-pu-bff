package it.gov.pagopa.pu.bff.connector.organization.client;

import it.gov.pagopa.pu.bff.connector.organization.config.OrganizationApisHolder;
import it.gov.pagopa.pu.bff.utils.PageUtils;
import it.gov.pagopa.pu.bff.utils.TestUtils;
import it.gov.pagopa.pu.organization.client.generated.PdndServiceApi;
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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PdndServiceClientTest {

  private static final Long ORGANIZATION_ID = 123L;
  private static final String SUB_UNIT_CODE = "SUB_UNIT_001";
  private static final String SUB_UNIT_NAME = "SUB_UNIT_001_NAME";
  private static final String ACCESS_TOKEN = "accessToken";
  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();

  @Mock
  private OrganizationApisHolder organizationApisHolderMock;
  @Mock
  private PdndServiceApi pdndServiceApiMock;

  @InjectMocks
  private PdndServiceClient pdndServiceClient;


  @AfterEach
  void tearDown() {
    verifyNoMoreInteractions(
      organizationApisHolderMock,
      pdndServiceApiMock
    );
  }

  @Test
  void givenPdndServiceRequestDTOWhenSavePdndServiceThenReturnSavedPdndService() {
    PdndServiceRequestDTO pdndServiceRequestDTO = new PdndServiceRequestDTO();
    PdndService expectedResult = new PdndService();

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);

    when(pdndServiceApiMock.savePdndService(ORGANIZATION_ID, pdndServiceRequestDTO, SUB_UNIT_CODE))
      .thenReturn(expectedResult);

    PdndService result = pdndServiceClient.savePdndService(ORGANIZATION_ID, pdndServiceRequestDTO, SUB_UNIT_CODE, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenOrganizationIdAndPurposeIdWhenGetPdndServiceThenReturnPdndService() {
    String purposeId = "PURPOSE_001";
    PdndServiceView expectedResult = new PdndServiceView();

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);

    when(pdndServiceApiMock.getPdndService(ORGANIZATION_ID, purposeId))
      .thenReturn(expectedResult);

    PdndServiceView result = pdndServiceClient.getPdndService(ORGANIZATION_ID, purposeId, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenOrganizationIdAndServiceTypeWhenGetPdndServicesThenReturnPdndServices() {
    List<PdndServiceView> expectedResult = List.of(new PdndServiceView());

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);

    when(pdndServiceApiMock.getPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, PdndServiceType.SEND))
      .thenReturn(expectedResult);

    List<PdndServiceView> result = pdndServiceClient.getPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, PdndServiceType.SEND, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void givenOrganizationIdAndPurposeIdWhenDeletePdndServiceThenDeletePdndService() {
    String purposeId = "PURPOSE_001";

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);

    pdndServiceClient.deletePdndService(ORGANIZATION_ID, purposeId, ACCESS_TOKEN);

    verify(pdndServiceApiMock).deletePdndService(ORGANIZATION_ID, purposeId);
  }


  @Test
  void givenOrganizationIdWhenGetOrgSubUnitsPdndServicesThenReturnPagedPdndServiceView() {
    Pageable pageable = Pageable.ofSize(5);
    PagedPdndServiceView expectedResult = PagedPdndServiceView.builder()
      .content(List.of(new PdndServiceView()))
      .size(5L)
      .number(0L)
      .totalPages(1L)
      .totalElements(1L)
      .build();

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);

    when(pdndServiceApiMock.getOrgSubUnitsPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, SUB_UNIT_NAME,
      PageUtils.getPageNumber(pageable),
      PageUtils.getPageSize(pageable),
      PageUtils.getSortList(pageable)))
      .thenReturn(expectedResult);

    PagedPdndServiceView result = pdndServiceClient.getOrgSubUnitsPdndServices(ORGANIZATION_ID, SUB_UNIT_CODE, SUB_UNIT_NAME, pageable, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }

  @Test
  void whenUpdatePdndServiceThenOk() {
    String purposeId = "purposeId";
    PdndServiceUpdateDTO pdndServiceUpdateDTO = podamFactory.manufacturePojo(PdndServiceUpdateDTO.class);
    PdndService expectedResult = podamFactory.manufacturePojo(PdndService.class);

    when(organizationApisHolderMock.getPdndServiceApi(ACCESS_TOKEN))
      .thenReturn(pdndServiceApiMock);
    when(pdndServiceApiMock.updatePdndService(purposeId, pdndServiceUpdateDTO))
      .thenReturn(expectedResult);

    PdndService result = pdndServiceClient.updatePdndService(purposeId, pdndServiceUpdateDTO, ACCESS_TOKEN);

    assertSame(expectedResult, result);
  }
}
