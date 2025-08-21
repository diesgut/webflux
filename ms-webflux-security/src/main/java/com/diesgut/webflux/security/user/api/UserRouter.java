package com.diesgut.webflux.security.user.api;

import com.diesgut.webflux.security.common.constants.ApiConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.nest;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class UserRouter {
    private static final String BASE_PATH = ApiConstants.API_V1_VERSION + "users";
    private static final String ID_PATH = "/{id}";

    @Bean
    public RouterFunction<ServerResponse> userRoutes(UserHandler handler) {
        return nest(path(BASE_PATH),
                route(GET(""), handler::getAll)
                        .andRoute(POST(""), handler::create)
                        .andRoute(GET(ID_PATH), handler::getById)
        );
    }
}