package it.gov.pagopa.pu.bff.connector.process_executions.config;

import it.gov.pagopa.pu.bff.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pu.bff.connector.process_executions.mapper.ProcessExecutionsErrorDTOMapper;
import it.gov.pagopa.pu.processexecutions.generated.ApiClient;
import it.gov.pagopa.pu.processexecutions.client.generated.ExportFileControllerApi;
import it.gov.pagopa.pu.processexecutions.client.generated.ExportFileSearchControllerApi;
import it.gov.pagopa.pu.processexecutions.client.generated.IngestionFlowFileSearchControllerApi;
import it.gov.pagopa.pu.processexecutions.dto.generated.ProcessExecutionsErrorDTO;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProcessExecutionsApisHolder {

    private final IngestionFlowFileSearchControllerApi ingestionFlowFileSearchControllerApi;
    private final ExportFileSearchControllerApi exportFileSearchControllerApi;
    private final ExportFileControllerApi exportFileControllerApi;
    private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

    public ProcessExecutionsApisHolder(
        ProcessExecutionsApiClientConfig clientConfig,
        RestClient.Builder restClientBuilder,
        JsonMapper jsonMapper
    ) {
      RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
          new HttpClientErrorJsonBodyHandler<>(jsonMapper, "PROCESS-EXECUTIONS", ProcessExecutionsErrorDTO.class, ProcessExecutionsErrorDTOMapper::map));
        ApiClient apiClient = new ApiClient(restClient);
        apiClient.setBasePath(clientConfig.getBaseUrl());
        apiClient.setBearerToken(bearerTokenHolder::get);

        this.ingestionFlowFileSearchControllerApi = new IngestionFlowFileSearchControllerApi(apiClient);
        this.exportFileSearchControllerApi = new ExportFileSearchControllerApi(apiClient);
        this.exportFileControllerApi = new ExportFileControllerApi(apiClient);
    }

    @PreDestroy
    public void unload(){
        bearerTokenHolder.remove();
    }

    /** It will return a {@link IngestionFlowFileSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public IngestionFlowFileSearchControllerApi getIngestionFlowFileSearchControllerApi(String accessToken){
        return getApi(accessToken, ingestionFlowFileSearchControllerApi);
    }

    /** It will return a {@link ExportFileSearchControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public ExportFileSearchControllerApi getExportFileSearchControllerApi(String accessToken){
        return getApi(accessToken, exportFileSearchControllerApi);
    }

    /** It will return a {@link ExportFileControllerApi} instrumented with the provided accessToken. Use null if auth is not required */
    public ExportFileControllerApi getExportFileControllerApi(String accessToken) {
      return getApi(accessToken, exportFileControllerApi);
    }

    private <T> T getApi(String accessToken, T api) {
        bearerTokenHolder.set(accessToken);
        return api;
    }
}
