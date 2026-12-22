package it.gov.pagopa.pu.bff.connector.process_executions.client;

import it.gov.pagopa.pu.bff.connector.process_executions.config.ProcessExecutionsApisHolder;
import it.gov.pagopa.pu.bff.dto.ExportFileFiltersDTO;
import it.gov.pagopa.pu.bff.utils.DateUtils;
import it.gov.pagopa.pu.bff.utils.PageUtils;
import it.gov.pagopa.pu.processexecutions.dto.generated.PagedModelExportFile;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ExportFileSearchClient {

  private final ProcessExecutionsApisHolder processExecutionsApisHolder;

  public ExportFileSearchClient(
    ProcessExecutionsApisHolder processExecutionsApisHolder) {
    this.processExecutionsApisHolder = processExecutionsApisHolder;
  }

  public PagedModelExportFile getExportFiles(
    ExportFileFiltersDTO exportFileFilters, String operatorExternalId,
    Pageable pageable, String accessToken) {
    return processExecutionsApisHolder.getExportFileSearchControllerApi(
        accessToken)
      .crudExportFilesFindByOrganizationIDFlowTypeCreateDate(
        exportFileFilters.getOrganizationId(),
        exportFileFilters.getExportFileType().toString(),
        DateUtils.toLocalDateTime(exportFileFilters.getCreationDate().getFrom()),
        DateUtils.toLocalDateTime(exportFileFilters.getCreationDate().getTo()),
        operatorExternalId,
        exportFileFilters.getStatus(),
        exportFileFilters.getFileName(),
        PageUtils.getPageNumber(pageable),
        PageUtils.getPageSize(pageable),
        PageUtils.getSortList(pageable));
  }

}
