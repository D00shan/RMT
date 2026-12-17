package common.domain;

final class Validacija {
    private Validacija() {
    }

    static String tekst(String vrednost, String polje) {
        if (vrednost == null || vrednost.isBlank()) {
            throw new IllegalArgumentException(polje + " must not be blank");
        }
        return vrednost;
    }
}
