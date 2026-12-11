package com.khalidlatif.kyc.config;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;
@Configuration
@OpenAPIDefinition(
    info = @Info(title = "KYC Verification API", version = "1.0.0",
        description = "Fintech KYC verification portfolio demo. Send X-API-Key: demo-api-key-change-me"),
    security = @SecurityRequirement(name = "ApiKey"))
@SecurityScheme(name = "ApiKey", type = SecuritySchemeType.APIKEY, paramName = "X-API-Key", in = io.swagger.v3.oas.annotations.enums.SecuritySchemeIn.HEADER)
public class OpenApiConfig {}
