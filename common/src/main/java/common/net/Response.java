package common.net;

import java.io.Serializable;

public class Response implements Serializable {
    private Serializable body;
    private Exception exception;
    private boolean valid;

    public Response(Serializable body) {
        this.body = body;
        valid = true;
    }

    public Response(Exception exception) {
        this.exception = exception;
        valid = false;
    }

    public Serializable getBody() {
        return body;
    }

    public Exception getException() {
        return exception;
    }

    public boolean isValid() {
        return valid;
    }
}
