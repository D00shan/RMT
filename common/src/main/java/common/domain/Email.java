package common.domain;

import java.io.Serializable;

public class Email implements Serializable {
    private String mailString;

    public Email(String mailString) {
        if(!mailString.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            throw new IllegalArgumentException("Provided mail is of incorrect format");
        this.mailString = mailString;
    }

    @Override
    public String toString() {
        return mailString;
    }
}
