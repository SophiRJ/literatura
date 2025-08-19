package com.example.literatura.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class ConvierteDatos implements ICovierteDatos{
    private ObjectMapper objectMapper= new ObjectMapper();
    @Override
    public <T> T obtenerDatos(String json, Class<T> clase) {
        try {
            return objectMapper.readValue(json,clase);//retorna lee json
            // y lo transforma en la clase que le vamos a pasar
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
