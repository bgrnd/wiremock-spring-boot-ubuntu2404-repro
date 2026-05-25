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
        @ConfigureWireMock(name = "foo-service", baseUrlProperties = "foo.service.url"),
        @ConfigureWireMock(name = "extra-10", baseUrlProperties = "extra.ten.url"),
        @ConfigureWireMock(name = "extra-11", baseUrlProperties = "extra.eleven.url"),
        @ConfigureWireMock(name = "extra-12", baseUrlProperties = "extra.twelve.url")
})
class Test06ContextLoaderTest {

    @Autowired
    private FooServiceClient client;

    @InjectWireMock("foo-service")
    private WireMockServer fooServiceMock;

    @Test
    void exercisesWireMock() {
        fooServiceMock.stubFor(get("/v1/greeting")
                .willReturn(aResponse().withStatus(200).withBody("ok-06")));
        assertThat(client.getGreeting()).isEqualTo("ok-06");
    }
}
