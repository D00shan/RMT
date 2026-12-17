package common.domain;

import java.time.LocalDate;

public class JMBG {
    private String jmbgString;

    public JMBG(String jmbgString) {
        if(!jmbgString.matches("^(0[1-9]|[12][0-9]|3[01])(0[1-9]|1[0-2])\\d{9}$")) {
            throw new IllegalArgumentException("Jmbg format invalid");
        }
        this.jmbgString = jmbgString;
    }

    @Override
    public String toString() {
        return jmbgString;
    }
}
