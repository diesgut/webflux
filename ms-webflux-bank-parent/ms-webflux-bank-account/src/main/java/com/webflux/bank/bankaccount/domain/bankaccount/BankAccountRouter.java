package com.webflux.bank.bankaccount.domain.bankaccount;

import com.webflux.bank.bankaccount.common.constants.ApiConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.nest;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class BankAccountRouter {
    private static final String BASE_PATH = ApiConstants.API_V1_VERSION + "bank-accounts";
    private static final String ID_PATH = "/{id}";

    @Bean
    public RouterFunction<ServerResponse> bankAccountRoutes(BankAccountHandler handler) {
        return nest(path(BASE_PATH),
                route(GET(""), handler::getAll)
                        .andRoute(POST(""), handler::create)
                        .andRoute(GET(ID_PATH), handler::getById)
                        .andRoute(PUT(ID_PATH), handler::update)
                        .andRoute(DELETE(ID_PATH), handler::delete)
        );
    }
}
