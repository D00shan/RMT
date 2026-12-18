package common.net;

import java.io.Serializable;

public class Response implements Serializable {
    private Object body;
    private Exception exception;
    private boolean valid;

    public Response(Object body) {
        this.body = body;
        valid = true;
    }

    public Response(Exception exception) {
        this.exception = exception;
        valid = false;
    }

    public Object getBody() {
        return body;
    }

    public Exception getException() {
        return exception;
    }

    public boolean isValid() {
        return valid;
    }
}
