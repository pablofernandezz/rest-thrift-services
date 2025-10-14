package es.udc.ws.app.model.appservice.exceptions;

public class InstanceNotFoundException extends ModelException {

    private final Object key;
    private final String className;

    public InstanceNotFoundException(Object key, String className) {
        super("Instance not found (key = '" + key + "') in " + className + ".");
        this.key = key;
        this.className = className;
    }

    public Object getKey() {
        return key;
    }

    public String getClassName() {
        return className;
    }
}