package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountById;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountByIdResponse;

public class FindAccountByIdClient extends WebServiceGatewaySupport{
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
	
	public FindAccountByIdResponse findAccountByIdResponse(FindAccountById request) {
        Long startTimemilis = System.currentTimeMillis();
        logger.info("FindAccountById: [Service] Start findAccountByIdResponse");

        FindAccountByIdResponse response = (FindAccountByIdResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
       
        logger.info("FindAccountById: [Service] End FindAccountByIdResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
		
        
      return response;
      		
}
}
