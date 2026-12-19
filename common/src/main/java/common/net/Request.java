package common.net;

import java.io.Serializable;

public class Request implements Serializable {
    private Method method;
    private Serializable body;

    public Request() {}

    public Request(Method method, Serializable body) {
        this.method = method;
        this.body = body;
    }

    public Method getMethod() {
        return method;
    }

    public void setMethod(Method method) {
        this.method = method;
    }

    public Object getBody() {
        return body;
    }

    public void setBody(Serializable body) {
        this.body = body;
    }
}
