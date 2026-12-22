package common.dto;

import common.domain.StartPaket;
import common.domain.Trka;

import java.io.Serializable;

public record TrkaDTO(
        Trka trka,
        int brojSlobodnihMesta,
        int brojSlobodnihVipMesta
) implements Serializable {
    public boolean imaMesta(StartPaket paket) {
        return paket == StartPaket.VIP ? brojSlobodnihVipMesta > 0 : brojSlobodnihMesta > 0;
    }
}
