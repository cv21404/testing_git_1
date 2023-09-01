package com.oracle.soapexample.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.AccountDetailsScreenDt;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.AccountIdInfoDt;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.AccountResultsScreenDt;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountById;
import com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.FindAccountByIdResponse;
import com.oracle.example.testing.soap.ws.ASMTicket.GetToken;
import com.oracle.example.testing.soap.ws.ASMTicket.GetTokenResponse;
import com.oracle.example.testing.soap.ws.CM_AccountServices.AccountIdInfo;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementList;
import com.oracle.example.testing.soap.ws.CM_AccountServices.GetAccountBillingArrangementListResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.JFWebServiceHeader;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.L9RetrieveOnlyAccountIdByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.ObjectFactory;
import com.oracle.example.testing.soap.ws.CM_SearchServices.ResourceSearchInputInfo;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SubscriberSearchResultInfo;
import com.oracle.example.testing.soap.ws.CM_SearchServices.YesNoIndicatorInfo;
import com.oracle.example.testing.soap.ws.soap.AuthenticationHeader;
import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRq;
import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRs;

import jakarta.xml.bind.JAXBElement;

@Service
public class WebServiceService {
	public static Logger logger = LoggerFactory.getLogger(WebServiceService.class);
	@Autowired 
	private BackendService backendService;
	
	public GetFACollectionStatusRs service(GetFACollectionStatusRq request, AuthenticationHeader header)  {
		GetFACollectionStatusRs response = new GetFACollectionStatusRs();
		
		if ("osb".equalsIgnoreCase(header.getUserName()) && "welcome1".equalsIgnoreCase(header.getPassWord())) {
			try {
				//Build request to hit ASMTicket
				GetToken reqGetToken = new GetToken();
				reqGetToken.setApplicationName("TC");
				
				//Hit API ASMTicket
				GetTokenResponse getTokenResp = backendService.execuGetTokenResponse(reqGetToken);
			
				L9RetrieveOnlyAccountIdByResourceResponse l9RetrieveOnlyAccountRs = new L9RetrieveOnlyAccountIdByResourceResponse();
				if (request.getMSISDN() != null) {
					try {
						//Build request to hit l9RetrieveOnlyAccountIdByResource
						L9RetrieveOnlyAccountIdByResource l9Retrieve = new L9RetrieveOnlyAccountIdByResource();
						ObjectFactory objFactory = new ObjectFactory();
						
						ResourceSearchInputInfo searchInfo = new ResourceSearchInputInfo();
						searchInfo.setParameterType(objFactory.createResourceSearchInputInfoParameterType("C"));
						searchInfo.setParameterValue(objFactory.createResourceSearchInputInfoParameterValue(request.getMSISDN()));
						
						JFWebServiceHeader hdr = new JFWebServiceHeader();
						hdr.setSecuredTicket(objFactory.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
						
						l9Retrieve.setResourceInfo(objFactory.createL9RetrieveOnlyAccountIdByResourceResourceInfo(searchInfo));
						l9Retrieve.setAwsiHeader(objFactory.createL9SearchAccountByResourceAwsiHeader(hdr));
					
						//Hit API SearchSubsByResource
						l9RetrieveOnlyAccountRs = backendService.execuRetrieveOnlyAccountResponse(l9Retrieve);
						
					} catch (Exception l9Retrieve) {
						l9Retrieve.printStackTrace();
						response.setErrorCode("0003");
						response.setErrorMsg(l9Retrieve.getMessage());
					}
				} 	
				
				//Build request to hit getAccountBillingArrangementList
				try {
					GetAccountBillingArrangementList getAccountBilling = new GetAccountBillingArrangementList();
					com.oracle.example.testing.soap.ws.CM_AccountServices.ObjectFactory objFactoryGetAcc = new com.oracle.example.testing.soap.ws.CM_AccountServices.ObjectFactory();
					
					AccountIdInfo accIdInfo = new AccountIdInfo();
					if (request.getMSISDN() != null) {
						if (l9RetrieveOnlyAccountRs.getL9RetrieveOnlyAccountIdByResourceReturn().get(0) == null) {
							response.setIsInCollection("Y");
							response.setErrorCode("0000");
							response.setErrorMsg("Success");
							response.setTrxId(request.getTrxId());
						} else {
							accIdInfo.setAccountNo(l9RetrieveOnlyAccountRs.getL9RetrieveOnlyAccountIdByResourceReturn().get(0).getAccountNo());
						}
						
					} else {
						int faid = Integer.parseInt(request.getFAID());
						accIdInfo.setAccountNo(faid);
					}
				
					com.oracle.example.testing.soap.ws.CM_AccountServices.JFWebServiceHeader hdr2 = new com.oracle.example.testing.soap.ws.CM_AccountServices.JFWebServiceHeader();
					hdr2.setSecuredTicket(objFactoryGetAcc.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
					
					getAccountBilling.setAccountIdInfo(objFactoryGetAcc.createGetAccountBillingArrangementListAccountIdInfo(accIdInfo));
					getAccountBilling.setAwsiHeader(objFactoryGetAcc.createGetAccountProductsNotInClAwsiHeader(hdr2));
					
					//Hit API getAccountBillingArrangementList
					GetAccountBillingArrangementListResponse getAccountBillingArrangementListRs = backendService.execuGetAccountBillingResponse(getAccountBilling);
					if (getAccountBillingArrangementListRs.getGetAccountBillingArrangementListReturn() != null) {
						//Build Request FindAccountById
						try {
							FindAccountById findAcc = new FindAccountById();
							com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.ObjectFactory objFactoryFindAcc = new com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.ObjectFactory();
							
							AccountIdInfoDt accountIdInfo = new AccountIdInfoDt();
							if (request.getMSISDN() != null) {
								Long accountNo = Long.valueOf(l9RetrieveOnlyAccountRs.getL9RetrieveOnlyAccountIdByResourceReturn().get(0).getAccountNo());
								accountIdInfo.setAccountId(accountNo);
							} else {
								Long accountNo = Long.valueOf(request.getFAID());
								accountIdInfo.setAccountId(accountNo);
							}
							
							com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.JFWebServiceHeader hdr3 = new com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.JFWebServiceHeader();
							hdr3.setSecuredTicket(objFactoryFindAcc.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
							
							findAcc.setAccountIdInfo(objFactoryFindAcc.createSearchBackoutsByAccountIdAccountIdInfo(accountIdInfo));
							findAcc.setAwsiHeader(objFactoryFindAcc.createSearchBackoutsByAccountIdAwsiHeader(hdr3));
							
							//Hit API findAccountById
							FindAccountByIdResponse findAccountByIdRs= backendService.execuFindAccountByIdResponse(findAcc);
							
							String faid = String.valueOf(getAccountBillingArrangementListRs.getGetAccountBillingArrangementListReturn().get(0).getBillingArrangementNumberInfo().getValue().getAccountNo());
							response.setFAID(faid);
							
							if (findAccountByIdRs.getFindAccountByIdReturn().getValue().getAccountDetailsScreen().getValue().getCollectionIndicator() == 78) {
								String result = new String("N");
								response.setIsInCollection(result);
							} else if (findAccountByIdRs.getFindAccountByIdReturn().getValue().getAccountDetailsScreen().getValue().getCollectionIndicator() == 65) {
								String result = new String("N");
								response.setIsInCollection(result);
							} else if (findAccountByIdRs.getFindAccountByIdReturn().getValue().getAccountDetailsScreen().getValue().getCollectionIndicator() == 89) {
								String result = new String("Y");
								response.setIsInCollection(result);
							} else {
								String result = new String("N");
								response.setIsInCollection(result);
							}
							
							response.setErrorCode("0000");
							response.setErrorMsg("Success");
							response.setTrxId(request.getTrxId());
						} catch (Exception findAccountById) {
							findAccountById.printStackTrace();
							response.setErrorCode("0000");
							response.setErrorMsg("Success");
						}
					} else {
						response.setIsInCollection("Y");
						response.setErrorCode("0000");
						response.setErrorMsg("Success");
						response.setTrxId(request.getTrxId());
					}
				} catch (Exception getAccountBilling) {
					getAccountBilling.printStackTrace();
					response.setErrorCode("0004");
					response.setErrorMsg(getAccountBilling.getMessage());
				}
			} catch (Exception e) {
				e.printStackTrace();
				response.setErrorCode("0002");
				response.setErrorMsg(e.getMessage());
				response.setTrxId(request.getTrxId());
			}
		}
		else {
			response.setErrorCode("0001");
			response.setErrorMsg("Authentication Error");
			response.setTrxId(request.getTrxId());
		}
			
		
		return response;
		
		
	}
}
