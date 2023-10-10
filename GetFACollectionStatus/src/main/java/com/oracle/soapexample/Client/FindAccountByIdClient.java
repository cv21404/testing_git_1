package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountById;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountByIdResponse;
import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.service.CommonService;

public class FindAccountByIdClient extends WebServiceGatewaySupport{

	@Autowired
	private CommonService commonService;
	
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
	
	public FindAccountByIdResponse findAccountByIdResponse(FindAccountById request) {
        Long startTimemilis = System.currentTimeMillis();
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "FindAccountById: [Service] Start FindAccountById");

        FindAccountByIdResponse response = (FindAccountByIdResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "FindAccountById: [Service] End FindAccountByIdResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
        
      return response;	
}
}
