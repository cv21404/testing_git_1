package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.ASMTicket.GetToken;
import com.oracle.example.testing.soap.ws.ASMTicket.GetTokenResponse;



public class ASMTicketClient extends WebServiceGatewaySupport {
	public static Logger logger = LoggerFactory.getLogger(ASMTicketClient.class);
	
	public GetTokenResponse getTokenResponse(GetToken request) {
        Long startTimemilis = System.currentTimeMillis();
        logger.info("ASMTicket: [Service] Start getTokenResponse");
        
        GetTokenResponse response = (GetTokenResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        logger.info("Response ASMTicket: Ticket(" + response.getTicket() + ") - UserID(" + response.getUserID() + ")");
        logger.info("ASMTicket: [Service] End getTokenResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
        
        return response;

    }
}
