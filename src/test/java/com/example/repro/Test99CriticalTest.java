package com.example.repro;

import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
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
class Test99CriticalTest {

    @Autowired
    private FooServiceClient client;

    @Autowired
    private AsyncCaller asyncCaller;

    @Autowired
    private FooServiceProperties properties;

    @InjectWireMock("foo-service")
    private WireMockServer fooServiceMock;

    @Test
    void syncCall_returnsStubbedValue() {
        System.out.println("DEBUG[sync]  bound url    = " + properties.getUrl());
        System.out.println("DEBUG[sync]  wiremock url = " + fooServiceMock.baseUrl());

        fooServiceMock.stubFor(get("/v1/greeting")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("hello-sync")));

        assertThat(client.getGreeting()).isEqualTo("hello-sync");
    }

    @Test
    void asyncCall_returnsStubbedValue() throws InterruptedException, ExecutionException, TimeoutException {
        System.out.println("DEBUG[async] bound url    = " + properties.getUrl());
        System.out.println("DEBUG[async] wiremock url = " + fooServiceMock.baseUrl());

        fooServiceMock.stubFor(get("/v1/greeting")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("hello-async")));

        String result = asyncCaller.callAsync().get(10, TimeUnit.SECONDS);

        assertThat(result).isEqualTo("hello-async");
    }
}
