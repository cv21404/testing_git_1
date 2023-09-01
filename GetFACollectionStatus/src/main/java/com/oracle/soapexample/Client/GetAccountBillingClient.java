package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementList;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementListResponse;


public class GetAccountBillingClient extends WebServiceGatewaySupport{
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
	
	public GetAccountBillingArrangementListResponse getAccountBillingResponse(GetAccountBillingArrangementList request) {
        Long startTimemilis = System.currentTimeMillis();
        logger.info("GetAccountBillingArrangementList: [Service] Start getAccountBillingResponse");

        GetAccountBillingArrangementListResponse response = (GetAccountBillingArrangementListResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
       
        logger.info("GetAccountBillingArrangementList: [Service] End getExtendedResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
		
        
      return response;
      		
}
}
