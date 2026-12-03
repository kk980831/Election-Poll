package com.electionpoll.vote.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kms.KmsClient;

@Configuration
public class AwsConfig {

    @Bean
    public KmsClient kmsClient() {
        // Credentials resolved via the default provider chain: IAM role on
        // ECS/EKS task in production, ~/.aws/credentials locally. Never
        // hardcode access keys.
        return KmsClient.builder()
            .region(Region.AP_SOUTH_1) // Mumbai — keep vote data in-region
            .build();
    }
}
