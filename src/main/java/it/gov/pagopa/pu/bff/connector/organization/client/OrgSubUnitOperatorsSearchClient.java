package it.gov.pagopa.pu.bff.connector.organization.client;

import it.gov.pagopa.pu.bff.connector.organization.config.OrganizationApisHolder;
import it.gov.pagopa.pu.bff.utils.PageUtils;
import it.gov.pagopa.pu.organization.dto.generated.PagedModelOrgSubUnitOperators;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OrgSubUnitOperatorsSearchClient {

  private final OrganizationApisHolder organizationApisHolder;

  public OrgSubUnitOperatorsSearchClient(OrganizationApisHolder organizationApisHolder) {
    this.organizationApisHolder = organizationApisHolder;
  }

  public PagedModelOrgSubUnitOperators findByOrganizationIdAndSubUnitCode(Long organizationId, String subUnitCode, Pageable pageable, String accessToken) {
    return organizationApisHolder.getOrgSubUnitOperatorsSearchControllerApi(accessToken)
      .crudOrgSubUnitOperatorsFindByOrganizationIdAndSubUnitCode(
        organizationId,
        subUnitCode,
        PageUtils.getPageNumber(pageable),
        PageUtils.getPageSize(pageable),
        PageUtils.getSortList(pageable)
      );
  }

  public PagedModelOrgSubUnitOperators findByOrganizationIdAndSubUnitCodeAndOperatorExternalUserIdIn(Long organizationId, String subUnitCode, Set<String> mappedExternalUserIds, Pageable pageable, String accessToken) {
    return organizationApisHolder.getOrgSubUnitOperatorsSearchControllerApi(accessToken)
      .crudOrgSubUnitOperatorsFindByOrganizationIdAndSubUnitCodeAndOperatorExternalUserIdIn(
      organizationId,
      subUnitCode,
      mappedExternalUserIds,
      PageUtils.getPageNumber(pageable),
      PageUtils.getPageSize(pageable),
      PageUtils.getSortList(pageable)
    );
  }
}
