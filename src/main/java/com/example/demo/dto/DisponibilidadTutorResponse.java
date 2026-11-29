package com.example.demo.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Información mínima para mostrar el calendario sin exponer datos personales de otros usuarios. */
public record DisponibilidadTutorResponse(LocalDate fechaSesion, LocalTime horaInicio, LocalTime horaFin) {}
