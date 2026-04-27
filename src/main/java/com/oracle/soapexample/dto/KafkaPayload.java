package com.oracle.soapexample.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KafkaPayload {
	private String logTimestamp;
	private String serviceTimestamp;
	private String logOperation;
	private String channelTransactionId;
	private String orderId;
	private String transactionId;
	private String adn;
	private String orderType;
	private String reasonCode;
	private String salesPerson;
	private String msisdnA;
	private String msisdnB;
	private String serviceName;
	private String serviceOperation;
	private String payload;
	private String httpCode;
	private String statusCode;
	private String statusDescription;
	private String responseTime;
	private String processTime;
	private String logClass;
	private String serverIp;
}
