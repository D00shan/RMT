package common.dto;

import common.domain.StartPaket;
import common.domain.Velicina;

import java.io.Serializable;

public record IzmenaPrijaveDTO(
        long prijavaID,
        long trkaID,
        Velicina velicinaMajice,
        StartPaket startPaket
) implements Serializable {}
