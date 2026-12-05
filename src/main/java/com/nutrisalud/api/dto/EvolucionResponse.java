package com.nutrisalud.api.dto;

import java.util.List;

public record EvolucionResponse(String trabajador, String dni, String empresa,
        List<PuntoImc> imc, List<PuntoSalto> salto) {
	
}