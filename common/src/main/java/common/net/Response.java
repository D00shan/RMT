package common.net;

import java.io.Serializable;

public class Response implements Serializable {
    private Serializable body;
    private Exception exception;

    public Response(Serializable body) {
        this.body = body;
    }

    public Response(Exception exception) {
        this.exception = exception;
    }

    public Serializable getBody() {
        return body;
    }

    public Exception getException() {
        return exception;
    }

    public boolean isValid() {
        return exception == null;
    }
}
