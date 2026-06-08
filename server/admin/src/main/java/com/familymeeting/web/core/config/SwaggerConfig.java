package com.familymeeting.web.core.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.familymeeting.common.config.FamilyMeetingConfig;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig
{
    @Autowired
    private FamilyMeetingConfig appConfig;

    @Bean
    public OpenAPI customOpenApi()
    {
        return new OpenAPI().components(new Components()
            .addSecuritySchemes("apikey", securityScheme()))
            .addSecurityItem(new SecurityRequirement().addList("apikey"))
            .info(getApiInfo());
    }

    @Bean
    public SecurityScheme securityScheme()
    {
        return new SecurityScheme()
            .type(SecurityScheme.Type.APIKEY)
            .name("Authorization")
            .in(SecurityScheme.In.HEADER)
            .scheme("Bearer");
    }

    public Info getApiInfo()
    {
        return new Info()
            .title("家晤 (Family Meeting) — 接口文档")
            .description("家庭亲子关系成长智能平台 API")
            .contact(new Contact().name(appConfig.getName()))
            .version("版本号:" + appConfig.getVersion());
    }
}
