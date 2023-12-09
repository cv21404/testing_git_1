package com.oracle.soapexample.Client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;


import com.oracle.soapexample.common.CommonUtils;
import com.oracle.soapexample.dto.KafkaPayload;
import com.oracle.soapexample.dto.KafkaRequest;
import com.oracle.soapexample.service.CommonService;

@Service
public class SendToKafkaClient {

	public static Logger logger = LoggerFactory.getLogger(SendToKafkaClient.class);
	
	@Autowired
    private RestTemplate restTemplate;
	
	@Value("${logger.service:false}")
	private boolean isEnableLog;
	
	@Value("${logger.topic:}")
	private String topic;
	
	@Value("${logger.url:}")
	private String urlKafka;
	
	@Value("${logger.ipport:null}")
	private String ipPort;
	
	@Value("${logger.class:SOUTHBOUND}")
	private String logClass;
	
	@Autowired
	private CommonService commonService;
	
	@Async
	public void sendKafka(String logOperation, String payloadString, String timeStamp, String conversationId, String orderId, String orderType, String reasonCode, String salesPerson, String serviceNumber, String projectName, String serviceName, String emap, String resDesc, long responseTime, long requestTime) {
		if(isEnableLog) {
			KafkaPayload payload = new KafkaPayload();
			payload.setLogTimestamp(timeStamp);
			payload.setServiceTimestamp(timeStamp);
			payload.setLogOperation(logOperation); 
			payload.setChannelTransactionId(conversationId); 
			payload.setOrderId(orderId);
			payload.setTransactionId(conversationId); 
			payload.setAdn(null);
			payload.setOrderType(orderType); 
			payload.setReasonCode(reasonCode); 
			payload.setSalesPerson(salesPerson); 
			payload.setMsisdnA(serviceNumber);
			payload.setMsisdnB(null);
			payload.setServiceName(projectName);
			payload.setServiceOperation(serviceName); 
			payload.setPayload(payloadString);
			payload.setHttpCode(null);
			payload.setStatusCode(emap); 
			payload.setStatusDescription(resDesc); 
			payload.setResponseTime(Long.toString(responseTime == 0 ? 0 : responseTime - requestTime)); //jdi detik
			payload.setProcessTime(Long.toString(responseTime == 0 ? 0 : responseTime - requestTime)); //jdi detik
			payload.setLogClass(logClass);
			payload.setServerIp(ipPort); 
			
			
			KafkaRequest request = new KafkaRequest();
			request.setTopics(topic);
			request.setPayload(commonService.generateObjectToJsonString(payload));
			HttpEntity<Object> requestEntity = new HttpEntity<>(request);
			try {
				commonService.createLog(logger, CommonUtils.LOGGER_INFO , "Kafka: payload : " + request.getPayload()); 
				commonService.createLog(logger, CommonUtils.LOGGER_INFO , "Kafka: Trying to send message to kafka... " + commonService.generateObjectToJsonString(request)); 
				ResponseEntity<String> response = restTemplate.exchange(urlKafka, HttpMethod.POST, requestEntity, String.class);
				commonService.createLog(logger, CommonUtils.LOGGER_INFO , "Kafka: Success send message to kafka with response " + response.getBody());
			} catch (Exception e) {
				e.printStackTrace();
				commonService.createLog(logger, CommonUtils.LOGGER_ERROR , "Kafka: Failed to send message to kafka");
			}
	        
		}
	 }

}
