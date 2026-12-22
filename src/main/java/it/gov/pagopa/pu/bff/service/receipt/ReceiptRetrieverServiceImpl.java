package it.gov.pagopa.pu.bff.service.receipt;

import it.gov.pagopa.pu.auth.dto.generated.UserInfo;
import it.gov.pagopa.pu.bff.connector.debt_position.ReceiptService;
import it.gov.pagopa.pu.bff.dto.FileResourceDTO;
import it.gov.pagopa.pu.bff.dto.ReceiptViewFiltersDTO;
import it.gov.pagopa.pu.bff.dto.generated.PagedReceiptView;
import it.gov.pagopa.pu.bff.dto.generated.ReceiptDetailDTO;
import it.gov.pagopa.pu.bff.mapper.ReceiptDetailDTOMapper;
import it.gov.pagopa.pu.bff.mapper.ReceiptViewMapper;
import it.gov.pagopa.pu.bff.service.AuthorizationService;
import it.gov.pagopa.pu.bff.utils.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReceiptRetrieverServiceImpl implements ReceiptRetrieverService {
  public static final String LIMITED_SCOPE_RESOURCE_RECEIPT = "receipt";
  private final ReceiptService receiptService;
  private final ReceiptViewMapper receiptViewMapper;
  private final ReceiptDetailDTOMapper receiptDetailDTOMapper;
  private final AuthorizationService authorizationService;

  public ReceiptRetrieverServiceImpl(ReceiptService receiptService,
                                     ReceiptViewMapper receiptViewMapper,
                                     ReceiptDetailDTOMapper receiptDetailDTOMapper, AuthorizationService authorizationService) {
    this.receiptService = receiptService;
    this.receiptViewMapper = receiptViewMapper;
    this.receiptDetailDTOMapper = receiptDetailDTOMapper;
    this.authorizationService = authorizationService;
  }

  @Override
  public PagedReceiptView getReceipts(ReceiptViewFiltersDTO receiptViewFiltersDTO, Pageable pageable, UserInfo loggedUser, String accessToken) {
    AuthorizationService.validateUserForOrganizationId(receiptViewFiltersDTO.getOrganizationId(), loggedUser);

    validateReceiptViewFilters(receiptViewFiltersDTO);

    return receiptViewMapper.mapToPagedReceiptView(
      receiptService.getReceipts(receiptViewFiltersDTO, pageable, accessToken));
  }

  private void validateReceiptViewFilters(ReceiptViewFiltersDTO filtersDTO) {
    if ((filtersDTO.getReceiptOrigins() == null || filtersDTO.getReceiptOrigins().isEmpty()) &&
      StringUtils.isBlank(filtersDTO.getIuv()) &&
      StringUtils.isBlank(filtersDTO.getIur()) &&
      StringUtils.isBlank(filtersDTO.getIud()) &&
      filtersDTO.getDebtPositionTypeOrgId() == null &&
      StringUtils.isBlank(filtersDTO.getFiscalCode()) &&
      (filtersDTO.getPaymentDateTime() == null ||
        DateUtils.isNullOrInvalidOffsetDateTimeRange(filtersDTO.getPaymentDateTime().getFrom(), filtersDTO.getPaymentDateTime().getTo()))) {
      throw new IllegalArgumentException("At least one of the research fields must be provided, and both 'from' and 'to' payment dates must be set together");
    }
  }

  @Override
  public ReceiptDetailDTO getReceiptDetail(Long organizationId, Long receiptId, String iud, UserInfo loggedUser, String accessToken) {
    AuthorizationService.validateUserForOrganizationId(organizationId, loggedUser);
    return receiptDetailDTOMapper.mapToReceiptDetailDTO(
      receiptService.getReceiptDetail(receiptId, loggedUser.getMappedExternalUserId(), organizationId, iud, accessToken));
  }

  @Override
  public FileResourceDTO getReceiptPdf(Long receiptId, Long organizationId, UserInfo loggedUser, String accessToken) {
    authorizationService.validateLimitedScopeUserForResource(organizationId, loggedUser, LIMITED_SCOPE_RESOURCE_RECEIPT, receiptId.toString());
    return receiptService.getReceiptPdf(receiptId, organizationId, accessToken);
  }
}
