package com.ai.collection.collection;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;

/**
 * 催收服务测试配置类
 */
@TestConfiguration
@EnableScheduling
public class CollectionTestConfiguration {

    /**
     * 测试数据源配置
     */
    @Bean
    @Primary
    public DataSource testDataSource() {
        // 使用H2内存数据库进行测试
        org.springframework.boot.jdbc.DataSourceBuilder<?> dataSourceBuilder = 
                org.springframework.boot.jdbc.DataSourceBuilder.create();
        dataSourceBuilder.driverClassName("org.h2.Driver");
        dataSourceBuilder.url("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        dataSourceBuilder.username("sa");
        dataSourceBuilder.password("");
        return dataSourceBuilder.build();
    }
}