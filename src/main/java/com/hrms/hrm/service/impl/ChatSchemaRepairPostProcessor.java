package com.hrms.hrm.service.impl;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class ChatSchemaRepairPostProcessor
        implements BeanFactoryPostProcessor, EnvironmentAware, PriorityOrdered {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory)
            throws BeansException {

        if (!isRepairEnabled()) {
            return;
        }

        String jdbcUrl = environment.getProperty("spring.datasource.url");
        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");

        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalStateException(
                    "Chat schema repair is enabled but spring.datasource.url is missing");
        }

        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password);
             Statement statement = connection.createStatement()) {

            statement.execute("DROP TABLE IF EXISTS chat_attachments");
            statement.execute("DROP TABLE IF EXISTS chat_messages");
            statement.execute("DROP TABLE IF EXISTS chat_participants");
            statement.execute("DROP TABLE IF EXISTS chat_rooms");

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to repair chat schema before startup", exception);
        }
    }

    private boolean isRepairEnabled() {
        String enabled = environment.getProperty("chat.schema.repair.enabled", "false");
        return "true".equalsIgnoreCase(enabled.trim());
    }
}
