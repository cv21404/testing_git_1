package com.oracle.soapexample.service;

import javax.xml.datatype.XMLGregorianCalendar;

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
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchAccountByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResource;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SearchSubscriberByResourceResponse;
import com.oracle.example.testing.soap.ws.CM_SearchServices.SubscriberSearchResultInfo;
import com.oracle.example.testing.soap.ws.CM_SearchServices.YesNoIndicatorInfo;
import com.oracle.example.testing.soap.ws.soap.AuthenticationHeader;
import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRq;
import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRs;
import com.oracle.soapexample.Client.SendToKafkaClient;
import com.oracle.soapexample.common.CommonUtils;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;

@Service
public class WebServiceService {
	public static Logger logger = LoggerFactory.getLogger(WebServiceService.class);
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private SendToKafkaClient kafkaClient;
	
	@Autowired 
	private BackendService backendService;
	
	public GetFACollectionStatusRs service(GetFACollectionStatusRq request, AuthenticationHeader header)  {
		String rq = null;
		try {
			rq = CommonService.objectToXmlString(request);
		} catch (JAXBException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		commonService.createLog(logger, CommonUtils.LOGGER_INFO , String.format("Request received. GetFACollectionStatus DTO: %s", rq));
		
		String serviceName = CommonUtils.SERVICENAME_GETFACOLLECTIONSTATUS;
		String systemName = CommonUtils.SYSTEMNAME_TC;
		String projectName = CommonUtils.PROJECTNAME_GETFACOLLECTIONSTATUS;
		Boolean isError = false;
		
		GetFACollectionStatusRs response = new GetFACollectionStatusRs();
		
		if ("osb".equalsIgnoreCase(header.getUserName()) && "welcome1".equalsIgnoreCase(header.getPassWord())) {
			if (Boolean.FALSE.equals(isError)) { // if error not true, continue. Otherwise skip all steps
			try {
				commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("Steps 1 - generate ASM Ticket"));
				XMLGregorianCalendar dateReqTime = commonService.generateXmlGregorianDateNow();
				
				//Build request to hit ASMTicket
				GetToken reqGetToken = new GetToken();
				reqGetToken.setApplicationName("TC");

				String logOutASMTicket = null;
				try {
					logOutASMTicket = CommonService.objectToXmlString(reqGetToken);
				} catch (JAXBException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload OUT ASMTicket : %n%s", logOutASMTicket));
				
				long requestTimeASMTicket = dateReqTime.toGregorianCalendar().getTimeInMillis() / 1000;
				kafkaClient.sendKafka(CommonUtils.LOG_OUT, logOutASMTicket, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, 0, requestTimeASMTicket);
				
				//Hit API ASMTicket
				GetTokenResponse getTokenResp = backendService.execuGetTokenResponse(reqGetToken);

				String logInASMTicket = null;
				try {
					logInASMTicket = CommonService.objectToXmlString(getTokenResp);
				} catch (JAXBException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				XMLGregorianCalendar dateResTime = commonService.generateXmlGregorianDateNow();
				long responseTime = dateResTime.toGregorianCalendar().getTimeInMillis() / 1000;
				commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload IN ASMTicket : %n%s", logInASMTicket));
				kafkaClient.sendKafka(CommonUtils.LOG_IN, logInASMTicket, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, responseTime, requestTimeASMTicket);
								
				SearchAccountByResourceResponse searchAccountByResourceRs = new SearchAccountByResourceResponse();

				
				if (request.getMSISDN() != null) {
					try {
						commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("Steps 2 - call L9RetrieveOnlyAccountIdByResource"));
						
						//Build request to hit l9RetrieveOnlyAccountIdByResource
						ObjectFactory objFactory = new ObjectFactory();
						
						ResourceSearchInputInfo resourceSearchInputInfo = new ResourceSearchInputInfo();

	                    //input resourceSearchInputInfo
	                    resourceSearchInputInfo.setParameterType(objFactory.createResourceSearchInputInfoParameterType("BB"));
	                    resourceSearchInputInfo.setParameterValue(objFactory.createResourceSearchInputInfoParameterValue(request.getMSISDN()));
						
						JFWebServiceHeader hdr = new JFWebServiceHeader();
						hdr.setSecuredTicket(objFactory.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
					
						
						SearchAccountByResource searchAccount = new SearchAccountByResource();
						searchAccount.setAwsiHeader(objFactory.createSearchAccountByResourceAwsiHeader(hdr));
						searchAccount.setResourceSearchInputInfo(objFactory
		                            .createSearchAccountByResourceResourceSearchInputInfo(resourceSearchInputInfo));


						String logOutSearchAccountByResource = null;
						try {
							logOutSearchAccountByResource = CommonService.objectToXmlString(searchAccount);
						} catch (JAXBException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload OUT SearchAccountByResource : %n%s", logOutSearchAccountByResource));
						long requestTimeRetrieveSubs = dateReqTime.toGregorianCalendar().getTimeInMillis() / 1000;
						kafkaClient.sendKafka(CommonUtils.LOG_OUT, logOutSearchAccountByResource, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, 0, requestTimeRetrieveSubs);
				
						//Hit API SearchSubsByResource
						searchAccountByResourceRs = backendService.execSearchAccountByResource(searchAccount);

						String logInSearchAccountByResource = null;
						try {
							logInSearchAccountByResource = CommonService.objectToXmlString(searchAccountByResourceRs);
						} catch (JAXBException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						XMLGregorianCalendar dateResTime2 = commonService.generateXmlGregorianDateNow();
						long responseTime2 = dateResTime2.toGregorianCalendar().getTimeInMillis() / 1000;
						
						commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload IN SearchAccountByResource : %n%s", logInSearchAccountByResource));
						kafkaClient.sendKafka(CommonUtils.LOG_IN, logInSearchAccountByResource, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, responseTime2, requestTimeRetrieveSubs);
						
					} catch (Exception searchSubscriber) {
						searchSubscriber.printStackTrace();
						commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format("Error. Stacktrace:%n%s", searchSubscriber));
						response.setErrorCode("0003");
						response.setErrorMsg(searchSubscriber.getMessage());
						commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format(
								"Error happened. Skipping all steps. : ReturnCode:%s, ReturnMessage:%s",
								response.getErrorCode(), response.getErrorMsg()));
					}
				} 	
				
				//Build request to hit getAccountBillingArrangementList
				try {
					commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("Steps 3 - call GetAccountBillingArrangementList"));
					
					GetAccountBillingArrangementList getAccountBilling = new GetAccountBillingArrangementList();
					com.oracle.example.testing.soap.ws.CM_AccountServices.ObjectFactory objFactoryGetAcc = new com.oracle.example.testing.soap.ws.CM_AccountServices.ObjectFactory();
					
					AccountIdInfo accIdInfo = new AccountIdInfo();
					if (request.getMSISDN() != null) {
						if (searchAccountByResourceRs.getSearchAccountByResourceReturn().get(0) == null) {
							response.setIsInCollection("Y");
							response.setErrorCode("0000");
							response.setErrorMsg("Success");
							response.setTrxId(request.getTrxId());
						} else {
							accIdInfo.setAccountNo(searchAccountByResourceRs.getSearchAccountByResourceReturn().get(0).getAccountNo());
						}
						
					} else {
						int faid = Integer.parseInt(request.getFAID());
						accIdInfo.setAccountNo(faid);
					}
				
					com.oracle.example.testing.soap.ws.CM_AccountServices.JFWebServiceHeader hdr2 = new com.oracle.example.testing.soap.ws.CM_AccountServices.JFWebServiceHeader();
					hdr2.setSecuredTicket(objFactoryGetAcc.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
					
					getAccountBilling.setAccountIdInfo(objFactoryGetAcc.createGetAccountBillingArrangementListAccountIdInfo(accIdInfo));
					getAccountBilling.setAwsiHeader(objFactoryGetAcc.createGetAccountProductsNotInClAwsiHeader(hdr2));

					String logOutGetAccountBillingArrangementList = null;
					try {
						logOutGetAccountBillingArrangementList = CommonService.objectToXmlString(getAccountBilling);
					} catch (JAXBException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload OUT GetAccountBillingArrangementList : %n%s", logOutGetAccountBillingArrangementList));
					long requestTimeGetAcc = dateReqTime.toGregorianCalendar().getTimeInMillis() / 1000;
					kafkaClient.sendKafka(CommonUtils.LOG_OUT, logOutGetAccountBillingArrangementList, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, 0, requestTimeGetAcc);
					
					//Hit API getAccountBillingArrangementList
					GetAccountBillingArrangementListResponse getAccountBillingArrangementListRs = backendService.execuGetAccountBillingResponse(getAccountBilling);
					
					String logInGetAccountBillingArrangementList = null;
					try {
						logInGetAccountBillingArrangementList = CommonService.objectToXmlString(getAccountBillingArrangementListRs);
					} catch (JAXBException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					XMLGregorianCalendar dateResTime3 = commonService.generateXmlGregorianDateNow();
					long responseTime3 = dateResTime3.toGregorianCalendar().getTimeInMillis() / 1000;
					
					commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload IN GetAccountBillingArrangementList : %n%s", logInGetAccountBillingArrangementList));
					kafkaClient.sendKafka(CommonUtils.LOG_IN, logInGetAccountBillingArrangementList, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, responseTime3, requestTimeGetAcc);
					
					if (getAccountBillingArrangementListRs.getGetAccountBillingArrangementListReturn() != null) {
						//Build Request FindAccountById
						try {
							commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format("Steps 4 - call FindAccountById"));
							
							FindAccountById findAcc = new FindAccountById();
							com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.ObjectFactory objFactoryFindAcc = new com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.ObjectFactory();
							
							AccountIdInfoDt accountIdInfo = new AccountIdInfoDt();
							if (request.getMSISDN() != null) {
								Long accountNo = Long.valueOf(searchAccountByResourceRs.getSearchAccountByResourceReturn().get(0).getAccountNo());
								accountIdInfo.setAccountId(accountNo);
							} else {
								Long accountNo = Long.valueOf(request.getFAID());
								accountIdInfo.setAccountId(accountNo);
							}
							
							com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.JFWebServiceHeader hdr3 = new com.oracle.example.testing.soap.ws.AR_ARBIRAccountServices.JFWebServiceHeader();
							hdr3.setSecuredTicket(objFactoryFindAcc.createJFWebServiceHeaderSecuredTicket(getTokenResp.getTicket()));
							
							findAcc.setAccountIdInfo(objFactoryFindAcc.createSearchBackoutsByAccountIdAccountIdInfo(accountIdInfo));
							findAcc.setAwsiHeader(objFactoryFindAcc.createSearchBackoutsByAccountIdAwsiHeader(hdr3));

							String logOutFindAccountById = null;
							try {
								logOutFindAccountById = CommonService.objectToXmlString(findAcc);
							} catch (JAXBException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload OUT FindAccountById : %n%s", logOutFindAccountById));
							long requestTimeFindAcc = dateReqTime.toGregorianCalendar().getTimeInMillis() / 1000;
							kafkaClient.sendKafka(CommonUtils.LOG_OUT, logOutFindAccountById, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, 0, requestTimeFindAcc);
							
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

							String logInFindAccountById = null;
							try {
								logInFindAccountById = CommonService.objectToXmlString(findAccountByIdRs);
							} catch (JAXBException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							XMLGregorianCalendar dateResTime4 = commonService.generateXmlGregorianDateNow();
							long responseTime4 = dateResTime4.toGregorianCalendar().getTimeInMillis() / 1000;
							
							commonService.createLog(logger, CommonUtils.LOGGER_INFO, String.format(request.getMSISDN() + " | Payload IN FindAccountById : %n%s", logInFindAccountById));
							kafkaClient.sendKafka(CommonUtils.LOG_IN, logInFindAccountById, dateReqTime.toString(), request.getTrxId(), null, null, null, null, request.getMSISDN(), projectName, serviceName, null, null, responseTime4, requestTimeFindAcc);
							
							response.setErrorCode("0000");
							response.setErrorMsg("Success");
							response.setTrxId(request.getTrxId());
						} catch (Exception findAccountById) {
							findAccountById.printStackTrace();
							commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format("Error. Stacktrace:%n%s", getAccountBilling));
							response.setErrorCode("0005");
							response.setErrorMsg(findAccountById.getMessage());
							commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format(
									"Error happened. Skipping all steps. : ReturnCode:%s, ReturnMessage:%s",
									response.getErrorCode(), response.getErrorMsg()));
						}
					} else {
						response.setIsInCollection("Y");
						response.setErrorCode("0000");
						response.setErrorMsg("Success");
						response.setTrxId(request.getTrxId());
					}
				} catch (Exception getAccountBilling) {
					getAccountBilling.printStackTrace();
					commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format("Error. Stacktrace:%n%s", getAccountBilling));
					response.setErrorCode("0004");
					response.setErrorMsg(getAccountBilling.getMessage());
					commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format(
							"Error happened. Skipping all steps. : ReturnCode:%s, ReturnMessage:%s",
							response.getErrorCode(), response.getErrorMsg()));
				}
			} catch (Exception e) {
				e.printStackTrace();
				commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format("Error. Stacktrace:%n%s", e));
				response.setErrorCode("0002");
				response.setErrorMsg(e.getMessage());
				response.setTrxId(request.getTrxId());
				commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format(
						"Error happened. Skipping all steps. : ReturnCode:%s, ReturnMessage:%s",
						response.getErrorCode(), response.getErrorMsg()));
			}
			}
		}
		else {
			commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format("Error. Stacktrace:%n%s", "Authentication Error"));
			response.setErrorCode("0001");
			response.setErrorMsg("Authentication Error");
			response.setTrxId(request.getTrxId());
			commonService.createLog(logger, CommonUtils.LOGGER_ERROR, String.format(
					"Error happened. Skipping all steps. : ReturnCode:%s, ReturnMessage:%s",
					response.getErrorCode(), response.getErrorMsg()));
		}
			
		
		return response;
		
		
	}
}
