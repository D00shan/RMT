package common.domain;

import java.time.DateTimeException;
import java.time.LocalDate;

public final class JMBG {
    private final String jmbgString;
    private final LocalDate rodjendan;

    public JMBG(String jmbgString) {
        if (jmbgString == null || !jmbgString.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("JMBG must contain exactly 13 digits");
        }

        int day = Integer.parseInt(jmbgString.substring(0, 2));
        int month = Integer.parseInt(jmbgString.substring(2, 4));
        int year = Integer.parseInt(jmbgString.substring(4, 7));
        year += year >= 900 ? 1000 : 2000;

        try {
            rodjendan = LocalDate.of(year, month, day);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Invalid birth date in JMBG", e);
        }
        this.jmbgString = jmbgString;
    }

    public LocalDate getRodjendan() {
        return rodjendan;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof JMBG other && jmbgString.equals(other.jmbgString);
    }

    @Override
    public int hashCode() {
        return jmbgString.hashCode();
    }

    @Override
    public String toString() {
        return jmbgString;
    }
}
