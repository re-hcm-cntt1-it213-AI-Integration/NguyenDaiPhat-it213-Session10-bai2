package com.rikkeipay.service;

import io.langfuse.client.LangfuseClient;
import io.langfuse.client.model.Trace;
import com.rikkeipay.util.PiiMasker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    @Autowired
    private LangfuseClient langfuseClient;

    /**
     * Xu ly giao dich chuyen tien voi dinh danh phien/nguoi dung va masking PII.
     *
     * @param userId Nguoi dung thuc hien giao dich (UserID de trace tren Langfuse)
     * @param sessionId ID cua phien giao dich
     * @param toAccount Tai khoan nhan tien
     * @param amount So tien giao dich
     */
    public void processTransfer(String userId, String sessionId, String toAccount, double amount) {
        // Masking du lieu nhay cam truoc khi ghi nhan vao Telemetry System
        String maskedUser = PiiMasker.maskName(userId);
        String maskedAccount = PiiMasker.maskAccount(toAccount);

        // Thiet lap trace voi day du phan vung session va user nham giam sat hanh vi tap trung
        Trace trace = langfuseClient.trace(new Trace()
            .name("bank-transfer")
            .userId(userId) // Gan ID thuc te de truy van tim kiem theo nguoi dung hoac customer journey
            .sessionId(sessionId) // Phuc vu lien ket cac hanh dong cung mot phien giao dich
            .input("User " + maskedUser + " requested transfer to account " + maskedAccount + " of amount: " + amount));

        System.out.println("Processing transfer...");

        // Che giau dau ra cua luong tracing de dam bao tieu chuan PCI-DSS/GDPR
        trace.output("Successfully processed transfer of " + amount + " from " + maskedUser + " to " + maskedAccount);
    }
}