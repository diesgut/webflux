package com.webflux.bank.customer.domain.person;

import com.webflux.bank.customer.domain.person.dto.CreatePersonDto;
import com.webflux.bank.customer.domain.person.dto.PersonDto;
import com.webflux.bank.customer.domain.person.imp.PersonServiceImp;
import com.webflux.bank.customer.domain.person.mapper.CreatePersonEntityMapper;
import com.webflux.bank.customer.domain.person.mapper.PersonEntityMapper;
import com.webflux.bank.customer.domain.person.mapper.UpdatePersonEntityMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PersonServiceImpTest {
    @Mock
    private PersonEntityRepository repository;
    @Mock
    private CreatePersonEntityMapper createEntityMapper;
    @Mock
    private UpdatePersonEntityMapper updateEntityMapper;
    @Mock
    private PersonEntityMapper entityMapper;

    @InjectMocks
    private PersonServiceImp personService;


    @Test
    void create_WhenPersonDoesNotExist_ShouldCreateAndReturnPersonDto() {
        CreatePersonDto createPersonDto = new CreatePersonDto(
                "John",
                "Doe",
                PersonConstants.DocumentType.PASSPORT,
                "123456789"
        );
        PersonEntity newPersonEntity = new PersonEntity();

        PersonDto expectedPersonDto = new PersonDto(
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                "John",
                "Doe",
                PersonConstants.DocumentType.PASSPORT,
                "123456789"
        );

        // 1. Simular que NO se encuentra una persona existente.
        when(repository.findByDocumentTypeAndDocumentNumber(eq(PersonConstants.DocumentType.PASSPORT), anyString()))
                .thenReturn(Mono.empty());

        // 2. Simular el mapeo de DTO a entidad.
        when(createEntityMapper.toEntity(createPersonDto)).thenReturn(newPersonEntity);

        // 3. Simular la operación de guardado en el repositorio.
        when(repository.save(newPersonEntity)).thenReturn(Mono.just(newPersonEntity));

        // 4. Simular el mapeo final de entidad a DTO.
        when(entityMapper.toDto(newPersonEntity)).thenReturn(expectedPersonDto);

        // Act & Assert (Actuar y Verificar)
        StepVerifier.create(personService.create(createPersonDto))
                // Esperamos que el Mono emita un único elemento.
                .expectNext(expectedPersonDto)
                // Verificamos que el Mono se complete exitosamente después de emitir el elemento.
                .verifyComplete();
    }
}
