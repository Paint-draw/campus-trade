package com.campus.gateway.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

@Slf4j
@Data
@Component
@ConfigurationProperties(prefix = "security")
public class WhiteListConfig {

    private List<String> whiteList;

    @PostConstruct
    public void init() {
        log.debug("[白名单初始化] whiteList = {}", whiteList);
    }
}
