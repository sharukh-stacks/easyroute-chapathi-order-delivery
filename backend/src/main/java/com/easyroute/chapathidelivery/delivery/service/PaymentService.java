package com.easyroute.chapathidelivery.delivery.service;import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import com.easyroute.chapathidelivery.user.domain.User;
public interface PaymentService{PaymentSummary list(long orderId,User actor);PaymentSummary collect(long orderId,PaymentRequest request,User actor);}
