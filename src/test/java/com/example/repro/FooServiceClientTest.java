package com.example.repro;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnableWireMock({
        @ConfigureWireMock(
                name = "foo-service",
                baseUrlProperties = "foo.service.url"
        )
})
class FooServiceClientTest {

    @Autowired
    private FooServiceClient client;

    @Autowired
    private FooServiceProperties properties;

    @InjectWireMock("foo-service")
    private WireMockServer fooServiceMock;

    @Test
    void getGreeting_returnsStubbedValue() {
        // Diagnostic: print what the @ConfigurationProperties bean actually bound to
        System.out.println("DEBUG bound url     = " + properties.getUrl());
        System.out.println("DEBUG wiremock url  = " + fooServiceMock.baseUrl());

        fooServiceMock.stubFor(get("/v1/greeting")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("hello")));

        String result = client.getGreeting();

        assertThat(result).isEqualTo("hello");
    }
}
