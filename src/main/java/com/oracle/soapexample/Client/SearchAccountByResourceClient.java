package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.service.CommonService;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResourceResponse;


public class SearchAccountByResourceClient extends WebServiceGatewaySupport {

    @Autowired
    private CommonService commonService;

    public static Logger logger = LoggerFactory.getLogger(SearchAccountByResourceClient.class);

    public SearchAccountByResourceResponse searchAccountByResource(SearchAccountByResource request) {
        long currentTimeMillis = System.currentTimeMillis();
        String projectName = "TC";
        String serviceName = "SEARCH_ACCOUNT_BY_RESOURCE";

        commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("%s: [Service] Start %s", projectName, serviceName));
        SearchAccountByResourceResponse response = (SearchAccountByResourceResponse) this.getWebServiceTemplate().marshalSendAndReceive(request);
        commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("%s: [Service] End %s ", projectName, serviceName)
                + (System.currentTimeMillis() - currentTimeMillis) + " ms");

        return response;
    }
}



