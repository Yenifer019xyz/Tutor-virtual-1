package com.tutorvirtual.tutorvirtual_backend.Registro;

public class AdminRegistrationService {

    public AdminRegistrationService(Object repo) {
    }

    public boolean register(String email, String password, String confirmPassword) {

       if (!password.equals(confirmPassword)) {
    throw new IllegalArgumentException("La contraseña no coincide");
}
        return false;
    }
}