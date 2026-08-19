package com.rikkeipay.config;
import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;

@Configuration
public class BankTransferToolConfig {
    private static final Logger log = LoggerFactory.getLogger(BankTransferToolConfig.class);
    private static final BigDecimal MOCK_BALANCE = new BigDecimal("10000000");

    @Bean
    @Description("Thực hiện chuyển khoản ngân hàng nội địa. Tham số: senderAccountId, receiverAccountNumber, bankCode (VCB/TCB/MB/ACB/BIDV), amount (VND, >10000), description.")
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info(">>> [CORE BANKING] Chuyển {} VND: {} -> {} ({})", request.amount(), request.senderAccountId(), request.receiverAccountNumber(), request.bankCode());
            if (request.amount().compareTo(MOCK_BALANCE) > 0) {
                return new TransferResponse(null, "FAILED", "Số dư không đủ. Yêu cầu: " + request.amount() + ", Số dư: " + MOCK_BALANCE);
            }
            String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            return new TransferResponse(txnId, "SUCCESS", "Chuyển " + request.amount() + " VND đến " + request.receiverAccountNumber() + " tại " + request.bankCode() + " thành công. ND: " + request.description());
        };
    }
}
