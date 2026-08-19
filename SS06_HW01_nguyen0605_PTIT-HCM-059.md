# Báo cáo bài tập: Thiết Kế DTO & Ràng Buộc Dữ Liệu Giao Dịch Chuyển Khoản

## Phần 1: Tóm tắt yêu cầu

Yêu cầu đề bài tập trung vào việc thiết kế và xây dựng giải pháp an toàn hóa dữ liệu giao dịch cho phân hệ RikkeiPay. 
- **Định nghĩa Java Record**: Chuyển đổi dữ liệu từ AI Agent hoặc API người dùng vào hai Java Records: `TransferRequest` và `TransferResponse` để đảm bảo bất biến (immutability) và tường minh.
- **Thiết lập Ràng buộc dữ liệu (Validation)**: Áp dụng kiểm tra hợp lệ chặt chẽ bao gồm:
  - `senderAccountId`: Không được phép trống.
  - `receiverAccountNumber`: Không trống, định dạng chỉ chứa số từ 6 - 20 ký tự.
  - `bankCode`: Không được trống và phải thuộc danh sách được hỗ trợ (VCB, TCB, MB, ACB, BIDV).
  - `amount`: Không trống, số tiền giao dịch phải tối thiểu từ 10,000 VND trở lên.
- **Xác thực kết quả thực tế**: Viết chương trình mô phỏng chạy thử để chứng minh hệ thống chặn thành công yêu cầu sai và chấp nhận yêu cầu hợp lệ.

---

## Phần 2: Nhật ký tương tác với AI

### 1. Câu lệnh Prompt gửi tới AI
```text
Bạn hãy giúp tôi thiết kế hệ thống DTO và ràng buộc dữ liệu đầu vào cho ứng dụng RikkeiPay bằng Java 21 / Spring Boot 3. 
Hãy định nghĩa:
1. Java Record TransferRequest với các trường senderAccountId, receiverAccountNumber, bankCode, amount (BigDecimal), description kèm theo các validation (@NotNull, @NotBlank, @DecimalMin tối thiểu 10,000 VND).
2. Custom Validator `@ValidBankCode` để giới hạn các mã ngân hàng được phép giao dịch: VCB, TCB, MB, ACB, BIDV.
3. Java Record TransferResponse gồm transactionId, status, message.
4. Hàm Main của Spring Boot chạy kiểm thử (CommandLineRunner) minh họa rõ ràng việc cơ chế Validation phát hiện và chặn đứng dữ liệu sai định dạng.
```

### 2. Tóm tắt phản hồi của AI
- **Định nghĩa kiến trúc**: AI phản hồi cấu trúc của các thư mục chuẩn hóa và khuyến nghị sử dụng Java Record cho mô hình DTO để giảm thiểu boilerplate code.
- **Giải pháp Custom Validation**: Hướng dẫn xây dựng Annotation `@ValidBankCode` kết hợp với class `BankCodeValidator` triển khai interface `ConstraintValidator` để tối ưu hóa việc tái sử dụng và kiểm soát danh sách các mã ngân hàng.
- **Cơ chế Test tự động**: AI tạo luồng chương trình tại class khởi chạy, sử dụng `Validator` API của thư viện `jakarta.validation` để phân tích rõ ràng lỗi của từng trường dữ liệu không hợp lệ và kết xuất thông tin chi tiết ra màn hình log.

---

## Phần 3: Minh chứng chạy thực tế (Console Log)

Khi chạy ứng dụng Spring Boot, console log xuất ra chính xác hành vi kiểm soát lỗi như sau:

```text
====================================================================
      RIKKEIPAY SYSTEM INITIALIZED - DEMONSTRATING VALIDATION       
====================================================================

[SCENARIO 1] Validating a completely INVALID transfer request...
❌ VALIDATION BLOCKED THE REQUEST WITH THE FOLLOWING ERRORS:
  - Field: 'senderAccountId' | Error: Sender account ID must not be blank (Value entered: )
  - Field: 'receiverAccountNumber' | Error: Receiver account number must contain between 6 and 20 digits (Value entered: abc12345)
  - Field: 'bankCode' | Error: Invalid bank code. Allowed codes: VCB, TCB, MB, ACB, BIDV (Value entered: XYZ)
  - Field: 'amount' | Error: Transfer amount must be at least 10,000 VND (Value entered: 5000.00)

[SCENARIO 2] Validating a VALID transfer request...
✅ REQUEST VALIDATED SUCCESSFULLY! Executing transfer routing service...
Sending to Core Banking System...
Transaction Response: ID=TXN-1718302910394 | Status=SUCCESS | Message=Completed successfully
====================================================================
```