package com.zeroauth.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.Connector;
import org.apache.tomcat.util.net.SSLHostConfig;
import org.apache.tomcat.util.net.SSLHostConfigCertificate;
import org.apache.tomcat.util.net.SSLHostConfig.ClientAuth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class SslConfig {
    @Value("${server.ssl.key-store-password:changeit}")
    private String keystorePassword;
    
    @Value("${server.ssl.trust-store-password:changeit}")
    private String truststorePassword;

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> sslCustomizer() {
        return factory -> {
            factory.addConnectorCustomizers(connector -> {
                connector.setScheme("https");
                connector.setSecure(true);
            });
            
            factory.setSslStoreProvider(null);
            SSLHostConfig sslHostConfig = new SSLHostConfig();
            sslHostConfig.setClientAuth(ClientAuth.NEED);
            
            SSLHostConfigCertificate cert = new SSLHostConfigCertificate(
                sslHostConfig, SSLHostConfigCertificate.Type.RSA);
            cert.setCertificateKeystoreFile("classpath:keystore.p12");
            cert.setCertificateKeystorePassword(keystorePassword);
            cert.setCertificateKeystoreType("PKCS12");
            sslHostConfig.addCertificate(cert);
            
            sslHostConfig.setTruststoreFile("classpath:truststore.p12");
            sslHostConfig.setTruststorePassword(truststorePassword);
            sslHostConfig.setTruststoreType("PKCS12");
            
            sslHostConfig.addSslProtocol("TLSv1.3");
            sslHostConfig.addSslProtocol("TLSv1.2");
            
            factory.addEngineValves();
            log.info("mTLS configured — ClientAuth.NEED — client certs required");
        };
    }
}
