package ma.gov.finances.fos.backendprestation.config;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.security.cert.X509Certificate;
import java.time.Duration;

/**
 * Client HTTP dédié au gateway Massar. Volontairement isolé du reste de
 * l'application : la tolérance TLS ne doit valoir que pour cet appel.
 */
@Configuration
@EnableConfigurationProperties(MassarProperties.class)
public class MassarRestConfig {

    @Bean("massarRestTemplate")
    public RestTemplate massarRestTemplate(MassarProperties props) throws Exception {
        SSLConnectionSocketFactoryBuilder sslBuilder = SSLConnectionSocketFactoryBuilder.create();

        if (!props.isVerifierTls()) {
            // Certificat interne auto-signé. À remplacer par un truststore dès que possible.
            SSLContext contexte = SSLContextBuilder.create()
                    .loadTrustMaterial((X509Certificate[] chaine, String type) -> true)
                    .build();
            sslBuilder.setSslContext(contexte)
                    .setHostnameVerifier(NoopHostnameVerifier.INSTANCE);
        }

        CloseableHttpClient client = HttpClients.custom()
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setSSLSocketFactory(sslBuilder.build())
                        .setMaxConnTotal(20)
                        .setMaxConnPerRoute(10)
                        .build())
                .build();

        HttpComponentsClientHttpRequestFactory fabrique =
                new HttpComponentsClientHttpRequestFactory(client);
        fabrique.setConnectTimeout(Duration.ofSeconds(15));
        fabrique.setConnectionRequestTimeout(Duration.ofSeconds(10));
        fabrique.setReadTimeout(Duration.ofSeconds(props.getTimeoutSeconds()));

        return new RestTemplate(fabrique);
    }
}