package ar.edu.utn.frba.dds.front_end_app.services.back_services.incentivos;

import ar.edu.utn.frba.dds.front_end_app.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class IncentivosApiService {

    private static final Logger log = LoggerFactory.getLogger(IncentivosApiService.class);
    private final String incentivosServiceUrl;
    private final WebApiCallerService webApiCaller;

    public IncentivosApiService(
            @Value("${incentivos.service.url:http://localhost:8081}") String incentivosServiceUrl,
            WebApiCallerService webApiCaller) {
        this.incentivosServiceUrl = incentivosServiceUrl;
        this.webApiCaller = webApiCaller;
    }
}
