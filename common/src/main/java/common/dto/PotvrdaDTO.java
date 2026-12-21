package common.dto;

import common.domain.AnonimnaPrijava;

import java.io.Serializable;

public record PotvrdaDTO(AnonimnaPrijava prijava, boolean placaStartninu) implements Serializable {}
