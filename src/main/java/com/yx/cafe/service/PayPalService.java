package com.yx.cafe.service;

import com.paypal.api.payments.*;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import com.yx.cafe.dto.response.PayPalPaymentExecuteResponse;
import com.yx.cafe.dto.response.PayPalPaymentInitiateResponse;
import com.yx.cafe.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PayPalService {

    @Value("${FRONTEND_URL}")
    private String frontendUrl;

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    @Value("${paypal.mode}")
    private String mode;

    private APIContext apiContext;

    @PostConstruct
    private void init() {
        this.apiContext = new APIContext(clientId, clientSecret, mode);
    }

    public PayPalPaymentInitiateResponse createPayment(Double total, String currency, String description) {
        try {
            Amount amount = new Amount();
            amount.setCurrency(currency);
            amount.setTotal(String.format("%.2f", total));

            Transaction transaction = new Transaction();
            transaction.setDescription(description);
            transaction.setAmount(amount);

            List<Transaction> transactions = new ArrayList<>();
            transactions.add(transaction);

            Payer payer = new Payer();
            payer.setPaymentMethod("paypal");

            Payment paypalPayment = new Payment();
            paypalPayment.setIntent("sale");
            paypalPayment.setPayer(payer);
            paypalPayment.setTransactions(transactions);

            RedirectUrls redirectUrls = new RedirectUrls();
            redirectUrls.setCancelUrl(frontendUrl+"/cancel");
            redirectUrls.setReturnUrl(frontendUrl+"/success");
            paypalPayment.setRedirectUrls(redirectUrls);

            Payment createdPayment = paypalPayment.create(apiContext);

            return new PayPalPaymentInitiateResponse(
                    createdPayment.getId(),
                    createdPayment.getLinks().stream()
                            .filter(link -> link.getRel().equals("approval_url"))
                            .findFirst()
                            .orElseThrow(() -> new BusinessException("Approval URL not found"))
                            .getHref()
            );

        } catch (PayPalRESTException e) {
            throw new BusinessException("Failed to create PayPal payment: " + e.getMessage());
        }
    }

    public PayPalPaymentExecuteResponse executePayment(String paymentId, String payerId) {
        try {
            Payment payment = new Payment();
            payment.setId(paymentId);

            PaymentExecution paymentExecute = new PaymentExecution();
            paymentExecute.setPayerId(payerId);

            Payment executedPayment = payment.execute(apiContext, paymentExecute);

            return new PayPalPaymentExecuteResponse(
                    executedPayment.getPayer().getPayerInfo().getPayerId(),
                    executedPayment.getPayer().getPayerInfo().getEmail(),
                    executedPayment.getState(),
                    executedPayment.toJSON()
            );

        } catch (PayPalRESTException e) {
            throw new BusinessException("Failed to execute PayPal payment: " + e.getMessage());
        }
    }
}