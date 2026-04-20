package com.wealth.portfolio.common.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EntityScan(basePackages = {
    "com.wealth.portfolio.user.model",
    "com.wealth.portfolio.portfolio.model"
})
@EnableJpaRepositories(basePackages = {
    "com.wealth.portfolio.user.repository",
    "com.wealth.portfolio.portfolio.repository",
    "com.wealth.portfolio.goal.repository"
})
@EnableMongoRepositories(basePackages = {
    "com.wealth.portfolio.audit.repository",
    "com.wealth.portfolio.recommendation.repository",
    "com.wealth.portfolio.marketdata.repository"
})
public class PersistenceConfig {
}
