package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SubscriberSearchResultInfo;
import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.service.CommonService;



public class RetrieveOnlyAccountClient extends WebServiceGatewaySupport {
public static Logger logger = LoggerFactory.getLogger(RetrieveOnlyAccountClient.class);
@Autowired
private CommonService commonService;

	
	public L9RetrieveOnlyAccountIdByResourceResponse retrieveOnlyAccountResponse(L9RetrieveOnlyAccountIdByResource request) {
        Long startTimemilis = System.currentTimeMillis();
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "L9RetrieveOnlyAccountId: [Service] Start L9RetrieveOnlyAccountId");
     
        L9RetrieveOnlyAccountIdByResourceResponse response = (L9RetrieveOnlyAccountIdByResourceResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, "L9RetrieveOnlyAccountId: [Service] End L9RetrieveOnlyAccountIdResponse " + (System.currentTimeMillis() - startTimemilis) + " ms");
               
      return response;
      		
}
}
