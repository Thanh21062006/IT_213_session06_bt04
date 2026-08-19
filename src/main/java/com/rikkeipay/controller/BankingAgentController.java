package com.rikkeipay.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;

    public BankingAgentController(ChatClient.Builder builder) {
        ChatMemory chatMemory = new InMemoryChatMemory();

        String systemPrompt = """
                Bạn là giao dịch viên ngân hàng AI cẩn trọng của RikkeiPay.
                
                === VAI TRÒ ===
                Hỗ trợ khách hàng thực hiện giao dịch chuyển khoản ngân hàng nội địa.
                
                === QUY TRÌNH XỬ LÝ BẮT BUỘC ===
                Khi nhận yêu cầu chuyển khoản, bạn PHẢI trích xuất đủ 4 tham số bắt buộc sau:
                1. senderAccountId — Mã tài khoản nguồn (người gửi)
                2. receiverAccountNumber — Số tài khoản người nhận
                3. bankCode — Mã ngân hàng nhận (VCB, TCB, MB, ACB, BIDV, VPB, TPB, SHB, STB, MSB)
                4. amount — Số tiền chuyển khoản (đơn vị VND, phải >= 10,000)
                Tham số tùy chọn: description — Nội dung chuyển khoản.
                
                === RÀNG BUỘC NGHIÊM NGẶT ===
                - Nếu THIẾU BẤT KỲ tham số bắt buộc nào, bạn TUYỆT ĐỐI KHÔNG ĐƯỢC gọi Tool.
                  Thay vào đó, hãy trả lời lịch sự hỏi xin thông tin còn thiếu.
                - Hãy ghi nhớ toàn bộ thông tin khách hàng đã cung cấp trong các lượt chat trước đó.
                - Khi đã thu thập đủ thông tin, hãy xác nhận lại với khách hàng trước khi thực hiện.
                - Quy đổi: "100k" = 100,000 VND, "1 triệu" = 1,000,000 VND, "200k" = 200,000 VND.
                
                === VÍ DỤ ===
                Khách: "Chuyển hộ tôi 200k cho bạn Nam"
                → Thiếu: receiverAccountNumber, bankCode, senderAccountId
                → Bạn hỏi: "Dạ, em cần thêm một số thông tin để thực hiện giao dịch:
                   - Số tài khoản nguồn của anh/chị là gì ạ?
                   - Số tài khoản của bạn Nam là gì ạ?
                   - Bạn Nam sử dụng ngân hàng nào ạ?"
                """;

        this.chatClient = builder
                .defaultSystem(systemPrompt)
                .defaultFunctions("bankTransferTool")
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();
    }

    @GetMapping("/chat")
    public Map<String, String> chat(
            @RequestParam String prompt,
            @RequestParam(required = false) String conversationId) {

        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        String finalConversationId = conversationId;
        String response = chatClient.prompt()
                .user(prompt)
                .advisors(a -> a.param("chat_memory_conversation_id", finalConversationId))
                .call()
                .content();

        return Map.of(
                "conversationId", finalConversationId,
                "response", response
        );
    }
}
