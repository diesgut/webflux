package com.webflux.bank.customer.domain.person.imp;

import com.webflux.bank.customer.common.exception.BusinessException;
import com.webflux.bank.customer.common.exception.ResourceNotFoundException;
import com.webflux.bank.customer.domain.person.PersonEntity;
import com.webflux.bank.customer.domain.person.PersonEntityRepository;
import com.webflux.bank.customer.domain.person.PersonService;
import com.webflux.bank.customer.domain.person.dto.CreatePersonDto;
import com.webflux.bank.customer.domain.person.dto.PersonDto;
import com.webflux.bank.customer.domain.person.dto.UpdatePersonDto;
import com.webflux.bank.customer.domain.person.mapper.CreatePersonEntityMapper;
import com.webflux.bank.customer.domain.person.mapper.PersonEntityMapper;
import com.webflux.bank.customer.domain.person.mapper.UpdatePersonEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Transactional
@Service
@RequiredArgsConstructor
public class PersonServiceImp implements PersonService {
    private final PersonEntityRepository repository;
    private final CreatePersonEntityMapper createEntityMapper;
    private final UpdatePersonEntityMapper updateEntityMapper;
    private final PersonEntityMapper entityMapper;

    @Override
    public Mono<PersonDto> create(CreatePersonDto dto) {
        // La cadena inicia buscando si ya existe una persona con el mismo tipo y número de documento.
        return repository.findByDocumentTypeAndDocumentNumber(dto.documentType(), dto.documentNumber())
                // --- Operador: flatMap ---
                // Este operador se ejecuta SOLAMENTE si el Mono anterior emite un valor (es decir, si la persona YA EXISTE).
                // Su propósito aquí es transformar un evento de "éxito" (encontrar una persona) en un evento de "error".
                // Es un patrón elegante para manejar validaciones de negocio: "si encuentras esto, falla".
                .flatMap(existingEntity ->
                        Mono.error(new BusinessException("person", "Person already exists with document type: " + dto.documentType() + " and number: " + dto.documentNumber(), HttpStatus.CONFLICT))
                )
                // --- Operador: switchIfEmpty ---
                // Este operador se ejecuta SOLAMENTE si el Mono original (findByDocumentTypeAndDocumentNumber) estaba VACÍO.
                // Es el camino feliz: "si no encontraste a la persona, entonces procede a crearla".
                // Cambia el flujo a un nuevo Mono que se encargará de la lógica de creación.
                .switchIfEmpty(
                        // --- Operador: Mono.defer ---
                        // ¡Este es un operador sutil pero muy importante! `defer` se asegura de que el código de su interior
                        // (crear la entidad y guardarla) se ejecute de forma PEREZOSA (lazy), es decir, solo cuando un suscriptor
                        // se conecta. Sin `defer`, `repository.save()` podría ser invocado prematuramente al construir la cadena
                        // reactiva. `defer` garantiza la ejecución en el momento adecuado.
                        Mono.defer(() -> {
                            PersonEntity newPerson = createEntityMapper.toEntity(dto);
                            return repository.save(newPerson);
                        })
                )
                // --- Operador: cast ---
                // Este operador es una ayuda para el compilador. Debido a la complejidad del flujo (una rama emite error,
                // la otra emite una entidad), el tipo de dato inferido por el compilador puede ser ambiguo (ej. `Mono<Object>`).
                // `cast` asegura explícitamente que cualquier elemento que pase por este punto del flujo es de tipo `PersonEntity`.
                // Si por alguna razón no lo fuera, lanzaría un ClassCastException.
                .cast(PersonEntity.class)
                // --- Operador: map ---
                // El paso final. Una vez que tenemos la `PersonEntity` (ya sea la recién creada), usamos `map` para
                // una transformación síncrona final: de `PersonEntity` a `PersonDto`.
                .map(entityMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public Flux<PersonDto> findAll() {
        // Inicia el flujo obteniendo todas las personas. Devuelve un Flux<PersonEntity>.
        return repository.findAll()
                // --- Operador: map ---
                // Se aplica a cada elemento emitido por el Flux. Para cada `PersonEntity`, se realiza una
                // transformación síncrona a `PersonDto`. Es el operador ideal para conversiones 1 a 1
                // que no involucran operaciones asíncronas.
                .map(entityMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public Mono<PersonDto> findByTransactionUuid(String id) {
        // Reutiliza el método auxiliar para encontrar la entidad.
        return findEntityByUuid(id)
                // --- Operador: map ---
                // Al igual que en findAll, `map` se usa para la transformación final y síncrona
                // del objeto `PersonEntity` (una vez encontrado) al DTO `PersonDto` que se devolverá al cliente.
                .map(entityMapper::toDto);
    }

    @Override
    public Mono<PersonDto> update(String uuid, UpdatePersonDto dto) {
        // Busca la entidad a actualizar, o falla si no la encuentra.
        return findEntityByUuid(uuid)
                // --- Operador: doOnNext ---
                // Se usa para realizar un "efecto secundario" (side-effect). "Espía" el elemento
                // emitido por el Mono (`existingEntity`) y ejecuta una acción sobre él (actualizar sus campos)
                // sin alterar el flujo. El elemento que sale de `doOnNext` es el mismo que entró (la entidad ya modificada).
                .doOnNext(existingEntity -> updateEntityMapper.partialUpdate(dto, existingEntity))
                // --- Operador: flatMap ---
                // Se necesita porque `repository.save()` es una operación asíncrona que devuelve un `Mono`.
                // `flatMap` se suscribe a este `Mono` interno y emite su resultado (la entidad guardada)
                // para continuar la cadena.
                .flatMap(repository::save)
                // --- Operador: map ---
                // Transformación síncrona final de la entidad actualizada al DTO de respuesta.
                .map(entityMapper::toDto);
    }

    @Override
    public Mono<Void> delete(String uuid) {
        // Busca la entidad a eliminar.
        return findEntityByUuid(uuid)
                // --- Operador: flatMap ---
                // Se usa para encadenar la operación de borrado. El método `delete` del repositorio devuelve
                // un `Mono<Void>` para indicar la finalización. `flatMap` toma la entidad encontrada y la pasa
                // a `repository::delete`, propagando la señal de completado.
                .flatMap(repository::delete);
    }

    @Transactional(readOnly = true)
    private Mono<PersonEntity> findEntityByUuid(String uuid) {
        // Busca la persona por su UUID.
        return repository.findByTransactionUuid(uuid)
                // --- Operador: doOnNext ---
                // Sensei's Note: Como ya tienes en tus comentarios, este operador es perfecto para logging o debugging.
                // Se ejecuta solo si el `Mono` emite un valor (éxito), permitiéndote realizar acciones
                // como registrar un log sin interrumpir ni modificar el dato que fluye por la cadena.
                .doOnNext(personEntity -> {
                    log.info("Success! Person found for UUID {}, ID {}", uuid, personEntity.getId());
                })
                // --- Operador: switchIfEmpty ---
                // El patrón "find-or-fail". Si el `Mono` de `findByTransactionUuid` resulta estar vacío,
                // `switchIfEmpty` cambia el flujo a un `Mono` que emite un error, lo cual es la forma
                // correcta de señalar que un recurso no fue encontrado.
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Person not found with id: " + uuid)));
    }
}