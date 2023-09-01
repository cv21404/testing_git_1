package com.oracle.soapexample.config;

import java.util.List;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.ws.wsdl.wsdl11.Wsdl11Definition;
import org.springframework.xml.xsd.XsdSchemaCollection;
import org.springframework.xml.xsd.commons.CommonsXsdSchemaCollection;


@EnableWs
@Configuration
public class WebServiceConfig extends WsConfigurerAdapter{
@Bean
public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext applicationContext){
	
	MessageDispatcherServlet servlet = new MessageDispatcherServlet();
	servlet.setApplicationContext(applicationContext);
	servlet.setTransformWsdlLocations(true);
	return new ServletRegistrationBean<>(servlet, "/proxy_service/*");
		
}

@Bean(name = "GetFACollectionStatus")
public Wsdl11Definition GetFACollectionStatusWsdl11Definition() { 
DefaultWsdl11Definition wsdl11Definition = new DefaultWsdl11Definition();
wsdl11Definition.setPortTypeName("GetFACollectionStatusPort");
wsdl11Definition.setLocationUri("/proxy_service");
wsdl11Definition.setTargetNamespace("http://www.telkomsel.com/eai/pro/GetFACollectionStatus/v1.0");
wsdl11Definition.setRequestSuffix("Rq");
wsdl11Definition.setResponseSuffix("Rs");
wsdl11Definition.setSchemaCollection(GetFACollectionStatusSchema());

return wsdl11Definition;


}
@Bean
public XsdSchemaCollection GetFACollectionStatusSchema() {
	CommonsXsdSchemaCollection schema = new CommonsXsdSchemaCollection(
			new ClassPathResource("xsd/MainGetFACollectionStatus.xsd"));
	schema.setInline(true);
	
	return schema;
}

@Override
public void addInterceptors(List<EndpointInterceptor> interceptors) {
}
}

