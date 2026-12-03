# Bài làm Applied AI

Họ tên:
Mã sinh viên:
Lớp:
Repository:
Công cụ AI đã dùng (ví dụ ChatGPT, Gemini, Claude, Copilot):

## 1. Nhật ký dùng AI (Mục 4.4)

Quy trình: đưa hiện tượng và đoạn mã liên quan để AI giải thích luồng trước; sau đó hỏi nguyên nhân, đề nghị sửa tối thiểu, viết test và tự chạy lại để kiểm chứng.

### Prompt 1:

Bạn là trợ lý lập trình Java/Spring cơ bản; hiện tại mã nguồn này đang gặp 1 số vấn đề: API thư viện đang có ba lỗi: tìm sách theo tên tác giả không được, hạn trả quá xa và trả sách làm giảm số bản còn, trong đó đoạn mã liên quan là truy vấn tìm sách và `LoanService`; hãy giải thích luồng xử lý trước, sau đó xác định nguyên nhân từng lỗi, đề xuất cách sửa tối thiểu và test hồi quy; chỉ sửa trong phạm vi yêu cầu, giữ nguyên hành vi API hiện có, không đoán kết quả test, và trình bày nguyên nhân, tệp/dòng, thay đổi, test cần chạy cùng kết quả kiểm chứng.

### Prompt 2 (tiếp nối Prompt 1):

Dựa trên luồng `LoanController` và `LoanService` vừa phân tích, hãy bổ sung riêng `POST /api/loans/{id}/renew`: gia hạn thêm 7 ngày, tăng `renewCount`, trả 200 cùng lượt mượn; kiểm tra lần lượt không tìm thấy, đã trả, quá hạn và đã gia hạn 2 lần, đồng thời cho phép gia hạn nếu dueDate là hôm nay. Đề xuất thay đổi tối thiểu và test MockMvc cho các trường hợp hợp lệ, lỗi và biên; giữ nguyên API hiện có.

### Prompt 3 (tiếp nối Prompt 2):

Tiếp tục với phần lượt mượn, hãy bổ sung riêng `GET /api/readers/{email}/loans?status=` theo đặc tả: trả danh sách sắp theo dueDate rồi id, tính status, overdueDays và lateFee, lọc theo status hợp lệ, trả mảng rỗng nếu bạn đọc chưa mượn; giá trị status khác ba loại quy định phải trả 400. Hãy đề xuất cấu trúc response và test MockMvc cho các trạng thái, phí trễ, lọc, thứ tự và trường hợp biên, không làm thay đổi API cũ.

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Giải thích luồng tìm kiếm `/api/books?keyword=...` từ controller đến repository. | `BookService` chuẩn hóa keyword rồi gọi truy vấn; truy vấn hiện chỉ kiểm tra title. | Dùng giải thích để định vị lỗi, không sửa controller vì controller đã chuyển keyword đúng. | Test API `keyword=holmes` và `keyword=hawking` trong `LoiHoiQuyTest`. |
| 2 | Xem cách tính dueDate, vì sao mượn hôm nay mà hạn trả cách vài tháng? | Hằng số là 14 ngày nhưng lại truyền vào `plusWeeks`, thành 14 tuần. | Chấp nhận đề xuất đổi sang `plusDays(LOAN_DAYS)`, đúng đơn vị yêu cầu. | Test so sánh `dueDate` với ngày hiện tại cộng 14 ngày. |
| 3 | Đọc luồng trả sách và giải thích vì sao availableCopies giảm. | Mượn giảm số bản đúng; trả sách cũng đang dùng phép trừ nên sai chiều. | Chấp nhận đổi phép cập nhật trong nhánh trả thành cộng 1; giữ phép trừ khi mượn. | Test mượn, trả, rồi đọc lại `availableCopies`. |
| 4 | Đề nghị cách sửa nhỏ và các test cần có, không thay đổi API. | Sửa predicate keyword cho title/author, ngày hạn trả và phép cộng khi trả; kiểm tra qua MockMvc. | Giữ phạm vi sửa tối thiểu; thêm test riêng, không sửa test kiểm tra có sẵn. | Xem xét `git diff`/các thay đổi và chạy `./gradlew.bat test`. |
| 5 | Tổng hợp kết quả sau khi tự chạy lại toàn bộ test. | Kiểm tra cả ba lỗi và test nền; báo lỗi nếu bất kỳ test nào thất bại. | Chỉ ghi nhận kết quả thực tế từ Gradle, không dựa riêng vào câu trả lời AI. | `BUILD SUCCESSFUL`; 5 tests, 0 failures (3 test hồi quy và 2 test có sẵn). |
| 6 | Với Prompt 2, yêu cầu chỉ thêm endpoint gia hạn và phân tích thứ tự các điều kiện. | Thêm route trong `LoanController`; tìm lượt mượn, kiểm tra đã trả, quá hạn, giới hạn gia hạn; hạn hôm nay chưa phải quá hạn. | Dùng service sẵn có và giữ response theo `LoanResponse`, không tạo luồng mượn mới. | Các test gia hạn thành công, 404, ba lỗi 409 và hạn đúng hôm nay. |
| 7 | Với Prompt 3, chuyển sang API danh sách lượt mượn; yêu cầu xác định response, trạng thái và cách tính phí. | Trạng thái phụ thuộc returnedAt và dueDate; ngày trễ tính tới hôm nay hoặc ngày trả; phí bằng ngày trễ nhân 5.000. | Tạo response riêng cho danh sách, giữ các trường đúng theo đề và không đổi response API mượn. | So sánh status, overdueDays, lateFee và thứ tự trong response JSON. |
| 8 | Đề nghị cách xử lý status query sai và người đọc không có lượt mượn. | Status không hợp lệ trả `400 BAD_REQUEST`; người đọc không có lượt mượn vẫn trả mảng rỗng. | Dùng `BadRequestException` hiện có; không trả lỗi cho danh sách rỗng. | Test status `LATE` và email không có dữ liệu. |
| 9 | Lập danh sách test tập trung cho lọc status, ngày đến hạn hôm nay và lượt có cùng dueDate. | Bao phủ ACTIVE, OVERDUE, RETURNED, phí trễ, lọc, thứ tự id khi trùng hạn và các trường hợp biên. | Bổ sung kiểm thử vào file test riêng, dùng `@Transactional` để cô lập dữ liệu. | Chạy test hồi quy MockMvc cùng test có sẵn. |
| 10 | Sau khi thêm tính năng, hãy đối chiếu kết quả test thật với yêu cầu, không tự suy diễn. | Đối chiếu thành công khi lệnh Gradle xanh và các assertion kiểm tra đủ trường hợp. | Chỉ ghi kết quả Gradle thực tế vào bài làm. | `./gradlew.bat test` — **BUILD SUCCESSFUL**, 11 tests, 0 failures. |

### Phần 4.2 đã bổ sung

- `POST /api/loans/{id}/renew`: gia hạn 7 ngày, tăng `renewCount`; xử lý `NOT_FOUND`, `ALREADY_RETURNED`, `OVERDUE`, `RENEW_LIMIT`; dueDate hôm nay vẫn được gia hạn.
- `GET /api/readers/{email}/loans`: trả danh sách theo hạn và id, lọc `ACTIVE` / `OVERDUE` / `RETURNED`, tính `overdueDays` và `lateFee`; email không có lượt mượn trả mảng rỗng.
- Kiểm chứng bằng `./gradlew.bat test`: 11 tests, 0 failures.

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `src/main/java/vn/rikkei/libra/book/BookRepository.java:13-15`: keyword chỉ được so khớp với title, không so với author; so khớp cũng phân biệt hoa thường tùy collation. | So khớp keyword không phân biệt hoa thường trên cả title và author. | `LoiHoiQuyTest.timSachTheoTenVaTacGiaKhongPhanBietHoaThuong`: gọi API với `holmes` và `hawking`, kiểm tra trả về sách tương ứng / 2 sách của Hawking. |
| B2 | `src/main/java/vn/rikkei/libra/loan/LoanService.java:39`: `LOAN_DAYS = 14` nhưng dùng `plusWeeks`, tính thành 14 tuần. | Dùng `today.plusDays(LOAN_DAYS)`. | `LoiHoiQuyTest.hanTraLaMuoiBonNgaySauNgayMuon`: kiểm tra `dueDate` đúng bằng hôm nay + 14 ngày. |
| B3 | `src/main/java/vn/rikkei/libra/loan/LoanService.java:51`: khi trả sách, `availableCopies` bị trừ thêm 1. | Đổi phép trừ thành cộng 1; phép trừ lúc mượn vẫn giữ nguyên. | `LoiHoiQuyTest.traSachLamTangSoBanConLai`: mượn rồi trả, kiểm tra số bản còn trở lại 3. |

Lệnh kiểm chứng cuối: `./gradlew.bat test` — **BUILD SUCCESSFUL**, 11 tests, 0 failures (bao gồm 2 test có sẵn).

## 3. Tính năng AI POST /api/ai/recommendations (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
