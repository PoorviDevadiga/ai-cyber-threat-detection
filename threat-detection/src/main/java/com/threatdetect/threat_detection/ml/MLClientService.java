package com.threatdetect.threat_detection.ml;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Service
public class MLClientService {

    private final RestClient restClient;

    public MLClientService(@Value("${ml.service.url}") String mlServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(mlServiceUrl)
                .build();
    }

    public Optional<MLPredictionResponse> getPrediction(MLPredictionRequest request) {
        try {
            MLPredictionResponse response = restClient.post()
                    .uri("/predict")
                    .body(request)
                    .retrieve()
                    .body(MLPredictionResponse.class);

            return Optional.ofNullable(response);

        } catch (RestClientException e) {
            // ML service down, unreachable, or returned an error
            return Optional.empty();
        }
    }
}