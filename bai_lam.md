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

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Giải thích luồng tìm kiếm `/api/books?keyword=...` từ controller đến repository. | `BookService` chuẩn hóa keyword rồi gọi truy vấn; truy vấn hiện chỉ kiểm tra title. | Dùng giải thích để định vị lỗi, không sửa controller vì controller đã chuyển keyword đúng. | Test API `keyword=holmes` và `keyword=hawking` trong `LoiHoiQuyTest`. |
| 2 | Xem cách tính dueDate, vì sao mượn hôm nay mà hạn trả cách vài tháng? | Hằng số là 14 ngày nhưng lại truyền vào `plusWeeks`, thành 14 tuần. | Chấp nhận đề xuất đổi sang `plusDays(LOAN_DAYS)`, đúng đơn vị yêu cầu. | Test so sánh `dueDate` với ngày hiện tại cộng 14 ngày. |
| 3 | Đọc luồng trả sách và giải thích vì sao availableCopies giảm. | Mượn giảm số bản đúng; trả sách cũng đang dùng phép trừ nên sai chiều. | Chấp nhận đổi phép cập nhật trong nhánh trả thành cộng 1; giữ phép trừ khi mượn. | Test mượn, trả, rồi đọc lại `availableCopies`. |
| 4 | Đề nghị cách sửa nhỏ và các test cần có, không thay đổi API. | Sửa predicate keyword cho title/author, ngày hạn trả và phép cộng khi trả; kiểm tra qua MockMvc. | Giữ phạm vi sửa tối thiểu; thêm test riêng, không sửa test kiểm tra có sẵn. | Xem xét `git diff`/các thay đổi và chạy `./gradlew.bat test`. |
| 5 | Tổng hợp kết quả sau khi tự chạy lại toàn bộ test. | Kiểm tra cả ba lỗi và test nền; báo lỗi nếu bất kỳ test nào thất bại. | Chỉ ghi nhận kết quả thực tế từ Gradle, không dựa riêng vào câu trả lời AI. | `BUILD SUCCESSFUL`; 5 tests, 0 failures (3 test hồi quy và 2 test có sẵn). |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | `src/main/java/vn/rikkei/libra/book/BookRepository.java:13-15`: keyword chỉ được so khớp với title, không so với author; so khớp cũng phân biệt hoa thường tùy collation. | So khớp keyword không phân biệt hoa thường trên cả title và author. | `LoiHoiQuyTest.timSachTheoTenVaTacGiaKhongPhanBietHoaThuong`: gọi API với `holmes` và `hawking`, kiểm tra trả về sách tương ứng / 2 sách của Hawking. |
| B2 | `src/main/java/vn/rikkei/libra/loan/LoanService.java:39`: `LOAN_DAYS = 14` nhưng dùng `plusWeeks`, tính thành 14 tuần. | Dùng `today.plusDays(LOAN_DAYS)`. | `LoiHoiQuyTest.hanTraLaMuoiBonNgaySauNgayMuon`: kiểm tra `dueDate` đúng bằng hôm nay + 14 ngày. |
| B3 | `src/main/java/vn/rikkei/libra/loan/LoanService.java:51`: khi trả sách, `availableCopies` bị trừ thêm 1. | Đổi phép trừ thành cộng 1; phép trừ lúc mượn vẫn giữ nguyên. | `LoiHoiQuyTest.traSachLamTangSoBanConLai`: mượn rồi trả, kiểm tra số bản còn trở lại 3. |

Lệnh kiểm chứng cuối: `./gradlew.bat test` — **BUILD SUCCESSFUL**, 5 tests, 0 failures (bao gồm 2 test có sẵn).

## 3. Tính năng AI POST /api/ai/recommendations (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
