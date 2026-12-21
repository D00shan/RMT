package common.dto;

import common.domain.AnonimnaPrijava;
import common.domain.StatusPrijave;

import java.io.Serializable;

public record PrijavaDTO(
        AnonimnaPrijava prijava,
        StatusPrijave status
) implements Serializable {}
