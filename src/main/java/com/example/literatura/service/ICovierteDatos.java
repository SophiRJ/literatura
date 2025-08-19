package com.example.literatura.service;

public interface ICovierteDatos {
    <T> T obtenerDatos(String json, Class<T> clase);
}
