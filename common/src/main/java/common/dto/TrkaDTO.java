package common.dto;

import common.domain.Trka;

import java.io.Serializable;

public record TrkaDTO(
        Trka trka,
        int brojSlobodnihMesta
) implements Serializable {}
