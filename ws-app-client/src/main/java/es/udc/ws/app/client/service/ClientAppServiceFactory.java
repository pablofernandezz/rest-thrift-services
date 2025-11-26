package es.udc.ws.app.client.service;

import es.udc.ws.util.configuration.ConfigurationParametersManager;

public class ClientAppServiceFactory {

    private final static String CLASS_NAME_PARAMETER = "ClientAppServiceFactory.className";
    private static ClientAppService service = null;

    private ClientAppServiceFactory() {
    }

    @SuppressWarnings("rawtypes")
    public static synchronized ClientAppService getService() {

        if (service == null) {
            try {
                String serviceClassName = ConfigurationParametersManager.getParameter(CLASS_NAME_PARAMETER);
                Class serviceClass = Class.forName(serviceClassName);
                service = (ClientAppService) serviceClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return service;
    }
}