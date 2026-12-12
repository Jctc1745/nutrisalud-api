package com.nutrisalud.api.dto;

public record ArchivoReporte(String nombre, String contentType, byte[] contenido) {
}