package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SubscriberSearchResultInfo;



public class RetrieveOnlyAccountClient extends WebServiceGatewaySupport {
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
	
	public L9RetrieveOnlyAccountIdByResourceResponse retrieveOnlyAccountResponse(L9RetrieveOnlyAccountIdByResource request) {
        Long startTimemilis = System.currentTimeMillis();
        logger.info("RetrieveOnlyAccount: [Service] Start retrieveOnlyAccountResponse");

        L9RetrieveOnlyAccountIdByResourceResponse response = (L9RetrieveOnlyAccountIdByResourceResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
       	
       
        logger.info("RetrieveOnlyAccount: [Service] End retrieveOnlyAccountResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
		
        
      return response;
      		
}
}
