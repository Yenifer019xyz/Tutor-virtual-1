package com.tutorvirtual.tutorvirtual_backend.dto;

public class ResetPasswordRequestDTO {

    private String token;
    private String nuevaContraseña;
    private String confirmarContraseña;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getNuevaContraseña() { return nuevaContraseña; }
    public void setNuevaContraseña(String nuevaContraseña) { this.nuevaContraseña = nuevaContraseña; }

    public String getConfirmarContraseña() { return confirmarContraseña; }
    public void setConfirmarContraseña(String confirmarContraseña) { this.confirmarContraseña = confirmarContraseña; }
}
