package common.dto;

import common.domain.Velicina;

import java.io.Serializable;

public record NovaPrijavaDTO(
        String ime, String prezime, String jmbg, String email,
        long trkaID, Velicina velicinaMajice
) implements Serializable {}
