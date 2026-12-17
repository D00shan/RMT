package common.domain;

public final class Email {
    private final String mailString;

    public Email(String mailString) {
        if (mailString == null || !mailString.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Provided mail is of incorrect format");
        }
        this.mailString = mailString;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Email other && mailString.equals(other.mailString);
    }

    @Override
    public int hashCode() {
        return mailString.hashCode();
    }

    @Override
    public String toString() {
        return mailString;
    }
}
