package com.diesgut.webflux.security.authentication.api;

import com.diesgut.webflux.security.common.constants.ApiConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.nest;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class AuthRouter {

    private static final String BASE_PATH = ApiConstants.API_V1_VERSION + "login";

    @Bean
    public RouterFunction<ServerResponse> bankAccountRoutes(AuthHandler handler) {
        return nest(path(BASE_PATH),
                route(POST(""), handler::login)
        );
    }
}
