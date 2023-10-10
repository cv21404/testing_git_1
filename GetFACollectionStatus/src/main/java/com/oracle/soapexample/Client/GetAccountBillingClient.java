package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementList;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementListResponse;
import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.service.CommonService;


public class GetAccountBillingClient extends WebServiceGatewaySupport{

	@Autowired
	private CommonService commonService;
	
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
	
	public GetAccountBillingArrangementListResponse getAccountBillingResponse(GetAccountBillingArrangementList request) {
        Long startTimemilis = System.currentTimeMillis();
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "GetAccountBillingArrangementList: [Service] Start GetAccountBillingArrangementList");
       
        GetAccountBillingArrangementListResponse response = (GetAccountBillingArrangementListResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "GetAccountBillingArrangementList: [Service] End GetAccountBillingArrangementListResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
   
        
      return response;
      		
}
}
