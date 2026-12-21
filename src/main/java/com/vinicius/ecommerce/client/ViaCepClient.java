package com.vinicius.ecommerce.client;

import com.vinicius.ecommerce.exception.CepNaoEncontradoException;
import com.vinicius.ecommerce.exception.ViaCepUnavailableException;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ViaCepClient {
    private final RestClient restClient;

    public ViaCepClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .baseUrl("https://viacep.com.br")
                .requestFactory(requestFactory)
                .build();
    }

    public ViaCepResponse consultar(String cep) {
        try {
            ViaCepResponse response = restClient.get()
                    .uri("/ws/{cep}/json/", cep)
                    .retrieve()
                    .body(ViaCepResponse.class);
            if (response == null || Boolean.TRUE.equals(response.erro())) {
                throw new CepNaoEncontradoException("CEP não encontrado: " + cep);
            }
            return response;
        } catch (CepNaoEncontradoException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new ViaCepUnavailableException(ex);
        }
    }
}
