package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.ASMTicket.GetToken;
import com.oracle.example.testing.soap.ws.ASMTicket.GetTokenResponse;
import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.service.CommonService;



public class ASMTicketClient extends WebServiceGatewaySupport {
	public static Logger logger = LoggerFactory.getLogger(ASMTicketClient.class);
	
	public GetTokenResponse getTokenResponse(GetToken request, CommonService commonService) {
		Long startTimemilis = System.currentTimeMillis(); 
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "ASMTicket: [Service] Start ASMTicket");
        
        GetTokenResponse response = (GetTokenResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "Response ASMTicket: Ticket(" + response.getTicket() + ") - UserID(" + response.getUserID() + ")");
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "ASMTicket: [Service] End ASMTicketResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
        
        return response;

    }
}
