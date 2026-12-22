package common.dto;

import common.domain.Email;
import common.domain.Gradjanin;
import common.domain.StartPaket;
import common.domain.Velicina;

import java.io.Serializable;

public record NovaPrijavaDTO(
        Gradjanin gradjanin,
        Email email,
        long trkaID,
        Velicina velicinaMajice,
        StartPaket startPaket
) implements Serializable {}