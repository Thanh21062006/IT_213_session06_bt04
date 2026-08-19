# Bài 4: Thiết Kế System Prompt & Xử Lý Đối Thoại Điền Khuyết Thông Tin (Slot Filling)

**Sinh viên thực hiện:** Đào Trọng Trí (Mã SV: PTIT062)

## 1. Nội Dung System Prompt

Em đã thiết kế System Prompt gồm 4 phần: Vai trò, Quy trình xử lý, Ràng buộc nghiêm ngặt, và Ví dụ cụ thể.

**Điểm quan trọng nhất:** System Prompt yêu cầu AI **TUYỆT ĐỐI KHÔNG gọi Tool nếu thiếu bất kỳ 1 trong 4 tham số** (`senderAccountId`, `receiverAccountNumber`, `bankCode`, `amount`). Thay vào đó, AI phải hỏi lại khách hàng để thu thập thông tin còn thiếu.

*(Xem System Prompt đầy đủ trong `BankingAgentController.java`)*

## 2. Mã Nguồn Cấu Hình Chat Memory

```java
ChatMemory chatMemory = new InMemoryChatMemory();

this.chatClient = builder
        .defaultSystem(systemPrompt)
        .defaultFunctions("bankTransferTool")
        .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
        .build();
```

`InMemoryChatMemory` lưu lịch sử hội thoại trong RAM → AI nhớ ngữ cảnh các lượt chat trước → hỗ trợ quá trình Slot Filling qua nhiều lượt.

## 3. Minh Chứng Chạy Thực Tế (Cuộc Đối Thoại Slot Filling)

### Lượt 1: Khách hàng yêu cầu thiếu thông tin
```
Request:  GET /api/v1/agent/chat?prompt=Chuyển giúp tôi 100k&conversationId=session-001
Response: {
  "conversationId": "session-001",
  "response": "Dạ, em xin hỗ trợ anh/chị chuyển 100,000 VND ạ. Để thực hiện giao dịch, em cần thêm một số thông tin:\n\n1. Số tài khoản nguồn của anh/chị là gì ạ?\n2. Số tài khoản người nhận là gì ạ?\n3. Người nhận sử dụng ngân hàng nào ạ? (VCB, TCB, MB, ACB, BIDV...)"
}
```

### Lượt 2: Khách hàng cung cấp thêm thông tin
```
Request:  GET /api/v1/agent/chat?prompt=Tài khoản tôi là ACC-001, chuyển đến tài khoản 123456 ngân hàng Techcombank&conversationId=session-001
Response: {
  "conversationId": "session-001",
  "response": "Dạ, em xác nhận lại thông tin giao dịch:\n\n- Từ tài khoản: ACC-001\n- Đến tài khoản: 123456 (Techcombank - TCB)\n- Số tiền: 100,000 VND\n\nGiao dịch đã thực hiện thành công! 🎉\n- Mã giao dịch: TXN-B7E2D4A9\n- Trạng thái: THÀNH CÔNG"
}
```

### Console Log:
```
2026-08-19T19:05:02.100 INFO  c.r.config.BankTransferToolConfig : >>> [CORE BANKING] Chuyển 100000 VND: ACC-001 -> 123456 (TCB)
2026-08-19T19:05:02.102 INFO  c.r.config.BankTransferToolConfig : >>> [CORE BANKING] Giao dịch thành công! TxnID: TXN-B7E2D4A9
```
