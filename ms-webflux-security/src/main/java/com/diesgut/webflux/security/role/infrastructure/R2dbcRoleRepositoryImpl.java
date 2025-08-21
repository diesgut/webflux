package com.diesgut.webflux.security.role.infrastructure;

import com.diesgut.webflux.security.role.domain.RoleEntity;
import com.diesgut.webflux.security.role.domain.RoleRepository;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

@Component
@RequiredArgsConstructor
@Slf4j
public class R2dbcRoleRepositoryImpl implements RoleRepository {

    private final DatabaseClient databaseClient;

    // Función de mapeo reutilizable para convertir una fila de la base de datos en un objeto Role.
    // Aplicamos el principio DRY (Don't Repeat Yourself).
    private static final BiFunction<Row, RowMetadata, RoleEntity> MAPPING_FUNCTION = (row, metadata) -> new RoleEntity(
            row.get("id", Long.class),
            row.get("name", String.class)
    );

    @Override
    public Flux<RoleEntity> findByNames(List<String> names) {
        if (names == null || names.isEmpty()) {
            return Flux.empty();
        }

        // La cláusula IN (:names) es la forma en que R2DBC maneja listas de parámetros.
        String sql = "SELECT * FROM roles WHERE name IN (:names)";

        log.info("Executing SQL: {} with names: {}", sql, names);

        return databaseClient.sql(sql)
                .bind("names", names)
                .map(MAPPING_FUNCTION)
                .all();
    }

    @Override
    public Flux<RoleEntity> findByUserId(Long userId) {
        // Hacemos un JOIN con la tabla de unión para encontrar los roles de un usuario específico.
        String sql = """
            SELECT r.id, r.name
            FROM roles r
            INNER JOIN user_roles ur ON r.id = ur.role_id
            WHERE ur.user_id = :userId
        """;

        log.info("Executing SQL to find roles for userId: {}", userId);

        return databaseClient.sql(sql)
                .bind("userId", userId)
                .map(MAPPING_FUNCTION)
                .all();
    }
}