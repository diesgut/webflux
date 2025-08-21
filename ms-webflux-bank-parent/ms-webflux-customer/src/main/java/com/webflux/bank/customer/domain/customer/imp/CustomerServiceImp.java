package com.webflux.bank.customer.domain.customer.imp;

import com.webflux.bank.customer.common.exception.ResourceNotFoundException;
import com.webflux.bank.customer.domain.customer.CustomerEntity;
import com.webflux.bank.customer.domain.customer.CustomerEntityRepository;
import com.webflux.bank.customer.domain.customer.CustomerService;
import com.webflux.bank.customer.domain.customer.dto.CreateCustomerDto;
import com.webflux.bank.customer.domain.customer.dto.CustomerDto;
import com.webflux.bank.customer.domain.customer.dto.CustomerPersonDto;
import com.webflux.bank.customer.domain.customer.dto.UpdateCustomerDto;
import com.webflux.bank.customer.domain.customer.mapper.CreateCustomerEntityMapper;
import com.webflux.bank.customer.domain.customer.mapper.CustomerEntityMapper;
import com.webflux.bank.customer.domain.customer.mapper.UpdateCustomerEntityMapper;
import com.webflux.bank.customer.domain.person.PersonEntity;
import com.webflux.bank.customer.domain.person.PersonEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Transactional
@Service
@RequiredArgsConstructor
public class CustomerServiceImp implements CustomerService {
    private final CustomerEntityRepository repository;
    private final CreateCustomerEntityMapper createEntityMapper;
    private final UpdateCustomerEntityMapper updateEntityMapper;
    private final CustomerEntityMapper entityMapper;
    private final PersonEntityRepository personEntityRepository;

    @Override
    public Mono<CustomerDto> create(CreateCustomerDto dto) {
        // La cadena inicia buscando una persona. Esto devuelve un Mono<PersonEntity>.
        return personEntityRepository.findByTransactionUuid(dto.getPerson().getTransactionUuid())
                // --- Operador: switchIfEmpty ---
                // Se usa para manejar el caso en que el Mono anterior esté vacío (persona no encontrada).
                // "Cambia" el flujo a un Mono que emite un error, deteniendo la ejecución de forma controlada.
                // Es la forma reactiva idiomática de decir "si no lo encuentras, falla con esta excepción".
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Persona not found with ID: " + dto.getPerson().getTransactionUuid())))
                // --- Operador: flatMap ---
                // Esencial para encadenar operaciones asíncronas. Se usa aquí porque la operación interna
                // (repository.save y addPersonToCustomer) devuelve otro Mono. `flatMap` se suscribe
                // a ese Mono interno y "aplana" el resultado para evitar un Mono<Mono<CustomerDto>>.
                .flatMap(personEntity -> {
                    // << Sensei's Note: Sigo viendo aquí la mutación del DTO de entrada. >>
                    // Como discutimos, esto es un efecto secundario (side-effect) que deberíamos evitar.
                    dto.getPerson().setId(personEntity.getId());
                    CustomerEntity newCustomer = createEntityMapper.toEntity(dto);

                    // Guardamos el cliente y, en lugar de devolverlo directamente, encadenamos
                    // la llamada para enriquecerlo con los datos de la persona.
                    return repository.save(newCustomer)
                            .flatMap(this::addPersonToCustomer); // Otro flatMap porque addPersonToCustomer devuelve Mono.
                });
    }

    @Override
    public Flux<CustomerDto> findAll() {
        // Inicia el flujo obteniendo todos los clientes de la base de datos. Devuelve un Flux<CustomerEntity>.
        return repository.findAll()
                // --- Operador: flatMap ---
                // Se aplica a CADA elemento emitido por el Flux. Para cada `CustomerEntity`, se llama
                // a `addPersonToCustomer`, que es una operación asíncrona que devuelve un `Mono`.
                // `flatMap` maneja la asincronía de cada elemento y fusiona los resultados en un único `Flux<CustomerDto>` de salida.
                //
                // << ⚠️ Sensei's Performance Warning: N+1 Query Problem >>
                // Este código es funcionalmente correcto, pero es un anti-patrón de rendimiento.
                // Si tienes 1000 clientes, este `flatMap` ejecutará 1000 consultas adicionales a la BD
                // para buscar la persona de cada cliente (1 para `findAll` + 1000 para `findById`).
                // La solución óptima que discutimos (bulk fetch) es la que se debe usar en producción.
                .flatMap(this::addPersonToCustomer);
    }

    @Override
    public Mono<CustomerDto> findByTransactionUuid(String id) {
        // Reutilizamos nuestro método privado para encontrar la entidad o fallar.
        return findEntityByUuid(id)
                // --- Operador: flatMap ---
                // Exactamente el mismo caso de uso que en los otros métodos. Una vez que tenemos el `CustomerEntity`
                // del Mono anterior, necesitamos realizar otra operación asíncrona (`addPersonToCustomer`)
                // para enriquecerlo. `flatMap` es el conector para estas operaciones en cadena.
                .flatMap(this::addPersonToCustomer);
    }

    @Override
    public Mono<CustomerDto> update(String id, UpdateCustomerDto dto) {
        // Empezamos buscando la entidad que se va a actualizar.
        return findEntityByUuid(id)
                // --- Operador: doOnNext ---
                // Este operador es para ejecutar "efectos secundarios" (side-effects). Permite "espiar" el
                // elemento que pasa por el flujo (la `existingEntity`) y realizar una acción con él,
                // como modificarlo. Es importante entender que `doOnNext` NO transforma el elemento,
                // solo ejecuta una acción. Se usa aquí correctamente para actualizar la entidad en memoria.
                .doOnNext(existingEntity -> updateEntityMapper.partialUpdate(dto, existingEntity))
                // --- Operador: flatMap ---
                // Después de que `doOnNext` modificó la entidad, la pasamos al `flatMap`. Se usa `flatMap`
                // porque `repository::save` es una operación asíncrona que devuelve un `Mono`.
                .flatMap(repository::save)
                // Y finalmente, encadenamos con otro `flatMap` para enriquecer el cliente actualizado con los datos de la persona.
                .flatMap(this::addPersonToCustomer);
    }

    @Override
    public Mono<Void> delete(String uuid) {
        // Buscamos la entidad a eliminar.
        return findEntityByUuid(uuid)
                // --- Operador: flatMap ---
                // El método `delete` del repositorio también es asíncrono y devuelve un `Mono<Void>` para
                // señalar que la operación se completó. `flatMap` toma la entidad encontrada y la pasa
                // como argumento a `repository::delete`, devolviendo el `Mono<Void>` final.
                .flatMap(repository::delete);
    }

    /**
     * Busca un CustomerEntity por su transactionUuid, emitiendo una ResourceNotFoundException si no se encuentra.
     * Este método auxiliar privado encarna el principio DRY (Don't Repeat Yourself).
     * << Sensei's Note: ¡Excelente trabajo aplicando DRY aquí! Centralizar esta lógica es una práctica de código limpio. >>
     */
    private Mono<CustomerEntity> findEntityByUuid(String id) {
        return repository.findByTransactionUuid(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Customer not found with id: " + id)));
    }

    /**
     * Método de enriquecimiento que toma un CustomerEntity y le adjunta la información de su PersonEntity.
     */
    private Mono<CustomerDto> addPersonToCustomer(CustomerEntity customer) {
        // Busca a la persona por su ID.
        return personEntityRepository.findById(customer.getPerson_id())
                // --- Operador: defaultIfEmpty ---
                // Un mecanismo de defensa. Si `findById` devuelve un Mono vacío (la persona no existe por alguna
                // inconsistencia de datos), este operador provee un valor por defecto (un PersonEntity vacío)
                // en lugar de dejar que el flujo termine. Esto hace que tu servicio sea más resiliente.
                .defaultIfEmpty(new PersonEntity())
                // --- Operador: map ---
                // El paso final. `map` se usa para una transformación SÍNCRONA. Una vez que tenemos la `PersonEntity`
                // (sea la real o la vacía por defecto), la transformamos en el `CustomerDto` final.
                // Como esta lógica de mapeo no devuelve un Mono o Flux, `map` es el operador correcto y eficiente.
                .map(person -> {
                    CustomerDto dto = entityMapper.toDto(customer);
                    if (person.getTransactionUuid() != null) {
                        CustomerPersonDto personDto = CustomerPersonDto.builder().transactionUuid(person.getTransactionUuid()).build();
                        dto.setPerson(personDto);
                    }
                    return dto;
                });
    }
}