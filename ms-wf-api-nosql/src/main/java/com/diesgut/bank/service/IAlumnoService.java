package com.diesgut.bank.service;

import com.diesgut.bank.model.Alumno;
import java.util.List;
import java.util.Optional;

public interface IAlumnoService {

    List<Alumno> findAll();

    Optional<Alumno> findById(String id);

    Alumno save(Alumno alumno);

    void deleteById(String id);
}