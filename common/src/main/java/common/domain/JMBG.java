package common.domain;

import java.io.Serializable;
import java.time.LocalDate;

public class JMBG implements Serializable {
    private String jmbgString;

    public JMBG(String jmbgString) {
        if(!jmbgString.matches("^(0[1-9]|[12][0-9]|3[01])(0[1-9]|1[0-2])\\d{9}$")) {
            throw new IllegalArgumentException("Jmbg format invalid");
        }
        this.jmbgString = jmbgString;

        try {
            getRodjendan();
        } catch (Exception e) {
            throw new IllegalArgumentException("jmbg string must contain valid date");
        }
    }

    public LocalDate getRodjendan() {
        int day = Integer.parseInt(jmbgString.substring(0, 2));
        int month = Integer.parseInt(jmbgString.substring(2, 4));
        int year = Integer.parseInt(jmbgString.substring(4, 7));

        year = year >= 900 ? year + 1000 : year + 2000;

        return LocalDate.of(year, month, day);
    }

    @Override
    public String toString() {
        return jmbgString;
    }
}
