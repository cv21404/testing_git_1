package com.oracle.soapexample.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountById;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountByIdResponse;
import com.oracle.example.testing.soap.ws.ASMTicket.GetToken;
import com.oracle.example.testing.soap.ws.ASMTicket.GetTokenResponse;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementList;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementListResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResourceResponse;
import com.oracle.soapexample.Client.ASMTicketClient;
import com.oracle.soapexample.Client.FindAccountByIdClient;
import com.oracle.soapexample.Client.GetAccountBillingClient;
import com.oracle.soapexample.Client.RetrieveOnlyAccountClient;
import com.oracle.soapexample.Client.*;
import com.oracle.soapexample.common.BeanUtils;

@Service
public class BackendService {
	public static Logger logger = LoggerFactory.getLogger(BackendService.class);
	@Autowired
	private CommonService commonService;
	public GetTokenResponse execuGetTokenResponse(GetToken request) {

		ASMTicketClient client = BeanUtils.getASMTicketClientContext();
		GetTokenResponse response = client.getTokenResponse(request, commonService);
		return response;
	}

	public L9RetrieveOnlyAccountIdByResourceResponse execuRetrieveOnlyAccountResponse(L9RetrieveOnlyAccountIdByResource request) {

		RetrieveOnlyAccountClient client = BeanUtils.retrieveOnlyAccountContext();
		L9RetrieveOnlyAccountIdByResourceResponse response = client.retrieveOnlyAccountResponse(request);
		return response;
	}
	
	
    public SearchAccountByResourceResponse execSearchAccountByResource(SearchAccountByResource request){
        SearchAccountByResourceClient client = BeanUtils.searchAccountByResource();
        return client.searchAccountByResource(request);
    }

	
	public GetAccountBillingArrangementListResponse execuGetAccountBillingResponse(GetAccountBillingArrangementList request) {

		GetAccountBillingClient client = BeanUtils.getAccountBillingClientContext();
		GetAccountBillingArrangementListResponse response = client.getAccountBillingResponse(request);
		return response;
	}
	
	public FindAccountByIdResponse execuFindAccountByIdResponse(FindAccountById request) {

		FindAccountByIdClient client = BeanUtils.findAccountByIdClientContext();
		FindAccountByIdResponse response = client.findAccountByIdResponse(request);
		return response;
	}
	
}
