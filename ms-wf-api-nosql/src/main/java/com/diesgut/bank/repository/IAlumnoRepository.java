package com.diesgut.bank.repository;

import com.diesgut.bank.model.Alumno;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IAlumnoRepository extends MongoRepository<Alumno, String> {
}