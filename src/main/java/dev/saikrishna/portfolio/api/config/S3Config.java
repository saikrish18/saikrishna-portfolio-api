package dev.saikrishna.portfolio.api.config;

import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * Configures the AWS S3 SDK against Cloudflare R2's S3-compatible API — R2 has no real AWS
 * region, so "auto" is used (per Cloudflare's own integration docs), and path-style access is
 * required since R2 doesn't support virtual-hosted-style bucket addressing the way AWS S3 does.
 */
@Configuration
public class S3Config {

    @Bean
    public S3Client s3Client(StorageProperties properties) {
        return S3Client.builder()
            .endpointOverride(URI.create(properties.getEndpoint()))
            .region(Region.of("auto"))
            .credentialsProvider(credentialsProvider(properties))
            .forcePathStyle(true)
            .build();
    }

    @Bean
    public S3Presigner s3Presigner(StorageProperties properties) {
        return S3Presigner.builder()
            .endpointOverride(URI.create(properties.getEndpoint()))
            .region(Region.of("auto"))
            .credentialsProvider(credentialsProvider(properties))
            .build();
    }

    private StaticCredentialsProvider credentialsProvider(StorageProperties properties) {
        return StaticCredentialsProvider.create(
            AwsBasicCredentials.create(properties.getAccessKey(), properties.getSecretKey()));
    }
}
