package com.ai.collection.customer;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@TestConfiguration
@EntityScan(basePackages = "com.ai.collection.common.entity")
@EnableJpaRepositories(basePackages = "com.ai.collection.customer.repository")
public class CustomerTestConfiguration {
}