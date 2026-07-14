package com.tutorvirtual.tutorvirtual_backend.Registro;

public interface AdminRepository {
boolean existsByEmail(String email);
    void save(Object admin);
}
