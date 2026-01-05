package com.example.webhook.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

/**
 * 认证配置包装类，支持多种认证类型
 */
@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = SignatureAuthConfig.class, name = "signature"),
    @JsonSubTypes.Type(value = BasicAuthConfig.class, name = "basic"),
    @JsonSubTypes.Type(value = OAuth2Config.class, name = "oauth2")
})
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class AuthenticationConfigWrapper {

    /**
     * 是否启用认证
     */
    private Boolean enabled;

    /**
     * 认证类型
     */
    private String type;
}