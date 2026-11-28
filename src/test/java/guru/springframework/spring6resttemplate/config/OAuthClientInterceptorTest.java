package guru.springframework.spring6resttemplate.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OAuthClientInterceptorTest {

    private static final String REGISTRATION_ID = "springauth";

    private static final String CLIENT_ID = "test-client";

    private static final String TOKEN_VALUE = "test-token";

    private OAuth2AuthorizedClientManager manager;

    private ClientRegistration clientRegistration;

    private OAuthClientInterceptor interceptor;

    @BeforeEach
    void setUp() {
        manager = mock(OAuth2AuthorizedClientManager.class);
        ClientRegistrationRepository repository = mock(ClientRegistrationRepository.class);

        clientRegistration = ClientRegistration.withRegistrationId(REGISTRATION_ID)
            .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
            .clientId(CLIENT_ID)
            .tokenUri("http://localhost:9000/oauth2/token")
            .build();

        when(repository.findByRegistrationId(REGISTRATION_ID)).thenReturn(clientRegistration);

        ConfigurationValues configurationValues = mock(ConfigurationValues.class);
        when(configurationValues.getSpringAuthProviderId()).thenReturn(REGISTRATION_ID);

        interceptor = new OAuthClientInterceptor(manager, repository, configurationValues);
    }

    @Test
    void addsBearerTokenAndDelegatesExecution() throws Exception {
        OAuth2AuthorizedClient authorizedClient = mock(OAuth2AuthorizedClient.class);
        OAuth2AccessToken accessToken = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, TOKEN_VALUE,
                Instant.MIN, Instant.MAX);
        when(authorizedClient.getAccessToken()).thenReturn(accessToken);
        when(manager.authorize(any())).thenReturn(authorizedClient);

        HttpRequest request = mock(HttpRequest.class);
        HttpHeaders headers = new HttpHeaders();
        when(request.getHeaders()).thenReturn(headers);

        var execution = mock(org.springframework.http.client.ClientHttpRequestExecution.class);
        var response = mock(org.springframework.http.client.ClientHttpResponse.class);
        when(execution.execute(eq(request), any(byte[].class))).thenReturn(response);

        var result = interceptor.intercept(request, new byte[0], execution);

        assertThat(result).isSameAs(response);
        assertThat(headers.getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo("Bearer " + TOKEN_VALUE);
        verify(execution).execute(eq(request), any(byte[].class));
    }

    @Test
    void throwsIllegalStateExceptionWhenNoAuthorizedClientIsReturned() {
        when(manager.authorize(any())).thenReturn(null);

        HttpRequest request = mock(HttpRequest.class);
        when(request.getHeaders()).thenReturn(new HttpHeaders());
        var execution = mock(org.springframework.http.client.ClientHttpRequestExecution.class);

        assertThrows(IllegalStateException.class, () -> interceptor.intercept(request, new byte[0], execution));
    }

    @Test
    void principalExposesClientIdAndNoCredentials() {
        Authentication principal = (Authentication) ReflectionTestUtils.getField(interceptor, "principal");

        assertThat(principal).isNotNull();
        assertThat(principal.getName()).isEqualTo(CLIENT_ID);
        assertThat(principal.getPrincipal()).isSameAs(principal);
        assertThat(principal.getAuthorities()).isEmpty();
        assertThat(principal.getCredentials()).isNull();
        assertThat(principal.getDetails()).isNull();
        assertThat(principal.isAuthenticated()).isFalse();
        assertDoesNotThrow(() -> principal.setAuthenticated(true));
    }

}
