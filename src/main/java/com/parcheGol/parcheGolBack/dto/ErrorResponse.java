package com.parcheGol.parcheGolBack.dto;

import java.util.Map;

public record ErrorResponse(int status, String mensaje, Map<String, String> campos) {
}
