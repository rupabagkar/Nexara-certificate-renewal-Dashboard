package com.nexaracertificaterenewaldashboard.api.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.UrlHandlerFilter;

/**
 * "https://rp2.alfred511.top/hf/api-docs/" and "https://rp2.alfred511.top/hf/api/items/" are served like "/api-docs" and "https://rp2.alfred511.top/hf/api/items".
 * Spring 6+ no longer matches a trailing slash, so a bookmarked or typed URL
 * with one was a 404 next to the working one (Express serves both). The
 * request is handled without the slash — no redirect, so API calls keep
 * their method and body.
 */
@Configuration
public class TrailingSlashConfig {
  @Bean
  public FilterRegistrationBean<UrlHandlerFilter> trailingSlashFilter() {
    FilterRegistrationBean<UrlHandlerFilter> bean =
        new FilterRegistrationBean<>(UrlHandlerFilter.trailingSlashHandler("/**").wrapRequest().build());
    bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
    return bean;
  }
}
