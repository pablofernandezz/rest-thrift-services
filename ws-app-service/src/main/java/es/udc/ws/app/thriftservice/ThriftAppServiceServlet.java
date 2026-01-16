package es.udc.ws.app.thriftservice;

import es.udc.ws.app.thrift.ThriftAppService;
import es.udc.ws.util.servlet.ThriftHttpServletTemplate;
import org.apache.thrift.protocol.TBinaryProtocol;

public class ThriftAppServiceServlet extends ThriftHttpServletTemplate {

    public ThriftAppServiceServlet() {
        super(new ThriftAppService.Processor<>(new ThriftAppServiceImpl()),
                new TBinaryProtocol.Factory());
    }
}