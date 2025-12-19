package com.fintech.wallet.walletservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.security.SecuritySchemes;
import io.swagger.v3.oas.annotations.servers.Server;
@OpenAPIDefinition(
        info = @Info(
                contact = @Contact(
                        name = "9JA Settlement Engineering Team",
                        email = "humanresources@9jasettlement.com",
                        url = "https://9jasettlement.com/"
                ),
                description = "REST API for managing wallet operations including creation, credit/debit transactions, and atomic transfers. Implemented as part of the Backend Engineer recruitment assessment.",
                title = "Wallet Service API Specification - 9JA Settlement",
                version = "1.0.0",
                license = @License(
                        name = "Proprietary - 9JA Settlement Assessment",
                        url = "https://9jasettlement.com/"
                )
        ),
        servers = {
                @Server(
                        description = "Development Environment",
                        url = "http://localhost:8080/api/"
                ),
                @Server(
                        description = "UAT (Placeholder)",
                        url = "https://api.9jasettlement.com/v1"
                )
        }
)

public class OpenApiConfig {

}
