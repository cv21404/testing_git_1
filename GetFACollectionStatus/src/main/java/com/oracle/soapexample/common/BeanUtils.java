package com.oracle.soapexample.common;

import org.springframework.context.ApplicationContext;


import com.oracle.soapexample.Client.ASMTicketClient;
import com.oracle.soapexample.Client.FindAccountByIdClient;
import com.oracle.soapexample.Client.GetAccountBillingClient;
import com.oracle.soapexample.Client.RetrieveOnlyAccountClient;
import com.oracle.soapexample.Client.*;

public class BeanUtils {
	public static Object getBeanContext(Class beanName) {
		ApplicationContext appCtx = ApplicationContextUtils.getApplicationContext();
		Object bean = (Object) appCtx.getBean(beanName);
		return bean;
	}

	public static Object getBeanContext(String beanName) {
		ApplicationContext appCtx = ApplicationContextUtils.getApplicationContext();
		Object bean = (Object) appCtx.getBean(beanName);
		return bean;
	}
	
	public static ASMTicketClient getASMTicketClientContext() {
		ASMTicketClient getASMTicketClient = (ASMTicketClient) getBeanContext("ASMTicketClient");
        return getASMTicketClient;
    }
	
	public static RetrieveOnlyAccountClient retrieveOnlyAccountContext() {
		RetrieveOnlyAccountClient retrieveOnlyAccountClient = (RetrieveOnlyAccountClient) getBeanContext("RetrieveOnlyAccountClient");
        return retrieveOnlyAccountClient;
    }
	
	public static GetAccountBillingClient getAccountBillingClientContext() {
		GetAccountBillingClient getAccountBillingClient = (GetAccountBillingClient) getBeanContext("GetAccountBillingClient");
        return getAccountBillingClient;
    }
	
	public static FindAccountByIdClient  findAccountByIdClientContext() {
		FindAccountByIdClient findAccountByIdClient = (FindAccountByIdClient) getBeanContext("FindAccountByIdClient");
        return findAccountByIdClient;
    }
	
	public static SearchAccountByResourceClient searchAccountByResource(){
        return (SearchAccountByResourceClient) getBeanContext("SearchAccountByResourceClient");
	}

}
