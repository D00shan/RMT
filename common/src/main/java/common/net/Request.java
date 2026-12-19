package common.net;

import java.io.Serializable;

public class Request implements Serializable {
    final private Method method;
    final private Serializable body;

    public Request(Method method, Serializable body) {
        this.method = method;
        this.body = body;
    }

    public Method getMethod() {
        return method;
    }

    public Serializable getBody() {
        return body;
    }
}
