package com.oracle.soapexample.config;

import javax.net.ssl.SSLContext;

import org.apache.http.client.HttpClient;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.transport.WebServiceMessageSender;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;
import org.springframework.ws.transport.http.HttpComponentsMessageSender.RemoveSoapHeadersInterceptor;

import com.oracle.soapexample.Client.ASMTicketClient;
import com.oracle.soapexample.Client.FindAccountByIdClient;
import com.oracle.soapexample.Client.GetAccountBillingClient;
import com.oracle.soapexample.Client.RetrieveOnlyAccountClient;

@Configuration
public class BackendConfig {
	@Value("${service.timeout:3000}")
    private int timeout;
	
	@Value("${trust.store.isactive:false}")
    private boolean isActive;
	
	@Value("${trust.store.location:}")
    private Resource resourceLocation;
	
	@Value("${trust.store.password:}")
	private String resourcePassword;
	
	@Value("${service.url.asmticket}")
    private String ASMTicketUrl;
	
	@Value("${service.url.retrieveonlyaccount}")
    private String RetrieveOnlyAccountUrl;
	
	@Value("${service.url.getaccountbilling}")
    private String GetAccountBillingUrl;
	
	@Value("${service.url.findaccountbyid}")
    private String FindAccountByIdUrl;
	
	@Bean("ASMTicketMessageSender")
    public WebServiceMessageSender ASMTicketMessageSender() throws Exception {
        HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
        httpComponentsMessageSender.setConnectionTimeout(timeout);
        httpComponentsMessageSender.setReadTimeout(timeout);
        httpComponentsMessageSender.setHttpClient(httpClient());
        return httpComponentsMessageSender;
    }
	
	@Bean("FindAccountMessageSender")
    public WebServiceMessageSender FindAccountMessageSender() throws Exception {
        HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
        httpComponentsMessageSender.setConnectionTimeout(timeout);
        httpComponentsMessageSender.setReadTimeout(timeout);
        httpComponentsMessageSender.setHttpClient(httpsClient());
        return httpComponentsMessageSender;
    }
	
	@Bean("GetAccountMessageSender")
    public WebServiceMessageSender GetAccountMessageSender() throws Exception {
        HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
        httpComponentsMessageSender.setConnectionTimeout(timeout);
        httpComponentsMessageSender.setReadTimeout(timeout);
        httpComponentsMessageSender.setHttpClient(httpsClient());
        return httpComponentsMessageSender;
    }

	@Bean("RetrieveAccountMessageSender")
    public WebServiceMessageSender RetrieveAccountMessageSender() throws Exception {
        HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
        httpComponentsMessageSender.setConnectionTimeout(timeout);
        httpComponentsMessageSender.setReadTimeout(timeout);
        httpComponentsMessageSender.setHttpClient(httpsClient());
        return httpComponentsMessageSender;
    }

	//https
		public HttpClient httpsClient() throws Exception {
		      return HttpClientBuilder.create().setSSLSocketFactory(sslConnectionSocketFactoryHttps())
		          .addInterceptorFirst(new RemoveSoapHeadersInterceptor()).build();
		    }
		
		 public SSLConnectionSocketFactory sslConnectionSocketFactoryHttps() throws Exception {
		      // NoopHostnameVerifier essentially turns hostname verification off as otherwise following error
		      // is thrown: java.security.cert.CertificateException: No name matching localhost found
		      return new SSLConnectionSocketFactory(sslContextHttps(), NoopHostnameVerifier.INSTANCE);
		    }
		 
		 public SSLContext sslContextHttps() throws Exception {
			 if(isActive) {
			 		return SSLContextBuilder.create()
				              .loadTrustMaterial(resourceLocation.getURL(), resourcePassword.toCharArray()).build();
			 	}else {
			 		return SSLContextBuilder.create()
				              .loadTrustMaterial(new TrustAllStrategy()).build();
			 	}
		    }
		 
		 
		 	//http
			public HttpClient httpClient() throws Exception {
			      return HttpClientBuilder.create().setSSLSocketFactory(sslConnectionSocketFactory())
			          .addInterceptorFirst(new RemoveSoapHeadersInterceptor()).build();
			    }
			
			 public SSLConnectionSocketFactory sslConnectionSocketFactory() throws Exception {
			      // NoopHostnameVerifier essentially turns hostname verification off as otherwise following error
			      // is thrown: java.security.cert.CertificateException: No name matching localhost found
			      return new SSLConnectionSocketFactory(sslContext(), NoopHostnameVerifier.INSTANCE);
			    }
			 
			 public SSLContext sslContext() throws Exception {
				 		return SSLContextBuilder.create()
					              .loadTrustMaterial(new TrustAllStrategy()).build();
			    }
		  
	 @Bean("ASMTicketMarshaller")
	    public Jaxb2Marshaller asmTicketMarshaller() {
	        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
	        marshaller.setContextPath("com.oracle.example.testing.soap.ws.ASMTicket");
	        return marshaller;
	    }
	 
	@Bean("ASMTicketClient")
	    public  ASMTicketClient asmTicketClient(@Qualifier("ASMTicketMarshaller") Jaxb2Marshaller marshaller, @Qualifier("ASMTicketMessageSender") WebServiceMessageSender ASMTicketMessageSender) {
	    	ASMTicketClient client = new ASMTicketClient();
	        client.setDefaultUri(ASMTicketUrl);
	        client.setMarshaller(marshaller);
	        client.setUnmarshaller(marshaller);
	        client.setMessageSender(ASMTicketMessageSender);
	        return client;
	    }
	
	 @Bean("RetrieveOnlyAccountMarshaller")
	    public Jaxb2Marshaller RetrieveOnlyAccountMarshaller() {
	        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
	        marshaller.setContextPath("com.oracle.example.testing.soap.ws.CM_SearchServices");
	        return marshaller;
	    }
	 
	 @Bean("RetrieveOnlyAccountClient")
	 public RetrieveOnlyAccountClient retrieveOnlyAccountClient(@Qualifier("RetrieveOnlyAccountMarshaller") Jaxb2Marshaller marshaller, @Qualifier("RetrieveAccountMessageSender") WebServiceMessageSender RetrieveAccountMessageSender) {
		 RetrieveOnlyAccountClient client = new RetrieveOnlyAccountClient();
	    	client.setDefaultUri(RetrieveOnlyAccountUrl);
	    	client.setMarshaller(marshaller);
	    	client.setUnmarshaller(marshaller);
	    	client.setMessageSender(RetrieveAccountMessageSender);
	        return client;
	    }
	
	@Bean("GetAccountBillingMarshaller")
    public Jaxb2Marshaller getAccountBillingMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.oracle.example.testing.soap.ws.CM_AccountServices");
        return marshaller;
    }
 
@Bean("GetAccountBillingClient")
    public  GetAccountBillingClient getExtendedClient(@Qualifier("GetAccountBillingMarshaller") Jaxb2Marshaller marshaller, @Qualifier("GetAccountMessageSender") WebServiceMessageSender GetAccountMessageSender) {
	GetAccountBillingClient client = new GetAccountBillingClient();
    	client.setDefaultUri(GetAccountBillingUrl);
    	client.setMarshaller(marshaller);
    	client.setUnmarshaller(marshaller);
    	client.setMessageSender(GetAccountMessageSender);
        return client;
    }

@Bean("FindAccountByIdMarshaller")
public Jaxb2Marshaller findAccountByIdMarshaller() {
    Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
    marshaller.setContextPath("com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices");
    return marshaller;
}

@Bean("FindAccountByIdClient")
public  FindAccountByIdClient findAccountByIdClient(@Qualifier("FindAccountByIdMarshaller") Jaxb2Marshaller marshaller, @Qualifier("FindAccountMessageSender") WebServiceMessageSender FindAccountMessageSender) {
	FindAccountByIdClient client = new FindAccountByIdClient();
	client.setDefaultUri(FindAccountByIdUrl);
	client.setMarshaller(marshaller);
	client.setUnmarshaller(marshaller);
	client.setMessageSender(FindAccountMessageSender);
    return client;
}
}
