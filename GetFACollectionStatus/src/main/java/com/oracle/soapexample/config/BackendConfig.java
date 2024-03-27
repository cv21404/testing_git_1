package com.oracle.soapexample.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.transport.WebServiceMessageSender;
import org.springframework.ws.transport.http.HttpComponents5MessageSender;
import org.springframework.ws.transport.http.HttpComponents5MessageSender.RemoveSoapHeadersInterceptor;

import com.oracle.soapexample.Client.ASMTicketClient;
import com.oracle.soapexample.Client.FindAccountByIdClient;
import com.oracle.soapexample.Client.GetAccountBillingClient;
import com.oracle.soapexample.Client.RetrieveOnlyAccountClient;
import com.oracle.soapexample.Client.*;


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
	
    @Value("${service.url.searchAccountByResource}")
    private String searchAccountByResourceUrl;
	
	@Bean("ASMTicketMessageSender")
    public WebServiceMessageSender ASMTicketMessageSender() throws Exception {
		HttpComponents5MessageSender httpComponents5MessageSender = new HttpComponents5MessageSender(httpClient());
        return httpComponents5MessageSender;
    }
	
	@Bean("FindAccountMessageSender")
    public WebServiceMessageSender FindAccountMessageSender() throws Exception {
		HttpComponents5MessageSender httpComponents5MessageSender = new HttpComponents5MessageSender(httpsClient());
        return httpComponents5MessageSender;
    }
	
	@Bean("GetAccountMessageSender")
    public WebServiceMessageSender GetAccountMessageSender() throws Exception {
		HttpComponents5MessageSender httpComponents5MessageSender = new HttpComponents5MessageSender(httpsClient());
        return httpComponents5MessageSender;
    }

	@Bean("RetrieveAccountMessageSender")
    public WebServiceMessageSender RetrieveAccountMessageSender() throws Exception {
		HttpComponents5MessageSender httpComponents5MessageSender = new HttpComponents5MessageSender(httpsClient());
        return httpComponents5MessageSender;
    }
	
	@Bean("SearchAccountMessageSender")
    public WebServiceMessageSender SearchAccountMessageSender() throws Exception {
		HttpComponents5MessageSender httpComponents5MessageSender = new HttpComponents5MessageSender(httpsClient());
        return httpComponents5MessageSender;
    }

	//http 	
	public HttpClient httpClient() throws Exception {
		try {
			RequestConfig config = RequestConfig.custom().setResponseTimeout(timeout, TimeUnit.MILLISECONDS).setConnectionRequestTimeout(timeout, TimeUnit.MILLISECONDS).setConnectTimeout(timeout, TimeUnit.MILLISECONDS).build();
			SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(new TrustAllStrategy()).build();
			SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());
			HttpClientConnectionManager httpClient = PoolingHttpClientConnectionManagerBuilder.create().setSSLSocketFactory(sslSocketFactory).build();
			CloseableHttpClient test = HttpClients.custom().setConnectionManager(httpClient).setDefaultRequestConfig(config).addRequestInterceptorFirst(new RemoveSoapHeadersInterceptor()).build();
			
			return test;
		} catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException e) {
			 e.printStackTrace();
			 throw e;
		}
	}
	
	 //https
	public HttpClient httpsClient() throws Exception {
		try {
			RequestConfig config = RequestConfig.custom().setResponseTimeout(timeout, TimeUnit.MILLISECONDS).setConnectionRequestTimeout(timeout, TimeUnit.MILLISECONDS).setConnectTimeout(timeout, TimeUnit.MILLISECONDS).build();
			SSLContext sslContext = null;
			if(isActive) {
				sslContext = SSLContexts.custom().loadTrustMaterial(resourceLocation.getURL(), resourcePassword.toCharArray()).build();
			}else {
				sslContext = SSLContexts.custom().loadTrustMaterial(new TrustAllStrategy()).build();
			}
			SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());
			HttpClientConnectionManager httpClient = PoolingHttpClientConnectionManagerBuilder.create().setSSLSocketFactory(sslSocketFactory).build();
			CloseableHttpClient test = HttpClients.custom().setConnectionManager(httpClient).setDefaultRequestConfig(config).addRequestInterceptorFirst(new RemoveSoapHeadersInterceptor()).build();
			
			return test;
		} catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException e) {
			 e.printStackTrace();
			 throw e;
		}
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

@Bean("SearchAccountByResourceMarshaller")
public Jaxb2Marshaller searchAccountByResourceMarshaller() {
    Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
    marshaller.setContextPath("com.oracle.example.testing.soap.ws.CM_SearchServices");
    return marshaller;
}


@Bean("SearchAccountByResourceClient")
public SearchAccountByResourceClient
searchAccountByResourceClient(@Qualifier("SearchAccountByResourceMarshaller") Jaxb2Marshaller marshaller,
                              @Qualifier("SearchAccountMessageSender") WebServiceMessageSender SearchAccountMessageSender) {
    SearchAccountByResourceClient client = new SearchAccountByResourceClient();
    client.setDefaultUri(searchAccountByResourceUrl);
    client.setMarshaller(marshaller);
    client.setUnmarshaller(marshaller);
    client.setMessageSender(SearchAccountMessageSender);
    return client;
}

}
