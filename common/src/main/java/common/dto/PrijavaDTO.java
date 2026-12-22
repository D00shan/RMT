package common.dto;

import common.domain.Prijava;
import common.domain.StatusPrijave;

import java.io.Serializable;

public record PrijavaDTO(
        Prijava prijava,
        StatusPrijave status
) implements Serializable {}
