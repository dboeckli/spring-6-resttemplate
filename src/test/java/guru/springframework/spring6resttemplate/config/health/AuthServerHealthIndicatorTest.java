package guru.springframework.spring6resttemplate.config.health;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Health;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuthServerHealthIndicatorTest {

    private static final String AUTH_SERVER_URL = "http://localhost:9000";

    private static final String HEALTH_URL = AUTH_SERVER_URL + "/actuator/health";

    private MockRestServiceServer mockServer;

    private AuthServerHealthIndicator indicator;

    @BeforeEach
    void setUp() {
        indicator = new AuthServerHealthIndicator(AUTH_SERVER_URL);
        RestTemplate restTemplate = (RestTemplate) ReflectionTestUtils.getField(indicator, "restTemplate");
        mockServer = MockRestServiceServer.bindTo(restTemplate).build();
    }

    @Test
    void returnsUpWhenServerReportsUp() {
        mockServer.expect(requestTo(HEALTH_URL))
            .andRespond(withSuccess("{\"status\":\"UP\"}", MediaType.APPLICATION_JSON));

        Health health = indicator.health();

        assertThat(health.getStatus().getCode()).isEqualTo("UP");
        mockServer.verify();
    }

    @Test
    void returnsDownWhenServerDoesNotReportUp() {
        mockServer.expect(requestTo(HEALTH_URL))
            .andRespond(withSuccess("{\"status\":\"DOWN\"}", MediaType.APPLICATION_JSON));

        Health health = indicator.health();

        assertThat(health.getStatus().getCode()).isEqualTo("DOWN");
        mockServer.verify();
    }

    @Test
    void returnsDownWhenServerReturnsNoContent() {
        mockServer.expect(requestTo(HEALTH_URL)).andRespond(withStatus(HttpStatus.NO_CONTENT));

        Health health = indicator.health();

        assertThat(health.getStatus().getCode()).isEqualTo("DOWN");
        mockServer.verify();
    }

    @Test
    void returnsDownWithExceptionWhenServerIsUnreachable() {
        mockServer.expect(requestTo(HEALTH_URL)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        Health health = indicator.health();

        assertThat(health.getStatus().getCode()).isEqualTo("DOWN");
        assertThat(health.getDetails()).containsKey("error");
        mockServer.verify();
    }

    @Test
    void staysUpAcrossConsecutiveSuccessfulChecks() {
        mockServer.expect(requestTo(HEALTH_URL))
            .andRespond(withSuccess("{\"status\":\"UP\"}", MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(HEALTH_URL))
            .andRespond(withSuccess("{\"status\":\"UP\"}", MediaType.APPLICATION_JSON));

        assertThat(indicator.health().getStatus().getCode()).isEqualTo("UP");
        assertThat(indicator.health().getStatus().getCode()).isEqualTo("UP");
        mockServer.verify();
    }

}
