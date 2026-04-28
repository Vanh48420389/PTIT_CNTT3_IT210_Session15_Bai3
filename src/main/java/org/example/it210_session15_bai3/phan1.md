1. Phân tích I/O (Input / Output)

Input (Nhận từ Query Parameters trên URL):

userId (Long): Lấy từ Session của người dùng đang đăng nhập (ẩn dưới Backend).

status (String): Trạng thái đơn hàng (Ví dụ: ALL, PROCESSING, DELIVERED, CANCELLED). Mặc định: ALL.

page (int): Số trang hiện tại khách hàng muốn xem. Mặc định: 1.

size (int): Số lượng đơn hàng trên một trang. Mặc định: 10.

sortBy (String): Cột cần sắp xếp (createdAt hoặc totalAmount). Mặc định: createdAt.

sortDir (String): Chiều sắp xếp (ASC hoặc DESC). Mặc định: DESC (Mới nhất lên đầu).

Output (Đẩy xuống Model cho Thymeleaf/JSP hiển thị):

orders: Danh sách đơn hàng của trang hiện tại (List<Order>).

currentPage: Trang hiện tại (để highlight nút phân trang).

totalPages: Tổng số trang (để vẽ danh sách nút 1, 2, 3...).

totalItems: Tổng số đơn hàng thỏa mãn điều kiện.

currentStatus, currentSort: Lưu lại trạng thái lọc/sắp xếp hiện tại để giữ trạng thái trên giao diện khi chuyển trang.

2. Đề xuất giải pháp bằng Spring Data JPA

Hệ thống sẽ sử dụng 3 thành phần cốt lõi của Spring Data JPA:

Sort: Khởi tạo đối tượng định nghĩa tiêu chí và chiều sắp xếp.

PageRequest (implement Pageable): Kết hợp số trang, kích thước trang và đối tượng Sort ở trên thành một parameter thống nhất.

Page<T>: Kiểu trả về của Repository. Đối tượng này chứa sẵn danh sách dữ liệu (getContent()) và các hàm metadata hỗ trợ đắc lực cho View như getTotalPages(), getTotalElements().

3. Thiết kế luồng xử lý (Execution Flow)

Trình duyệt: Gửi request HTTP GET /orders/history?status=DELIVERED&page=2&sortBy=totalAmount.

Controller: Lấy tham số qua @RequestParam. Lấy userId từ Security Context/Session. Gọi xuống Service.

Service (Bẫy lỗi):

Ép page < 1 về 1 (Chống số âm).

Kiểm tra sortBy có nằm trong danh sách White-list (createdAt, totalAmount) không. Nếu truyền bậy bạ -> Ép về createdAt.

Tạo đối tượng Pageable và gọi Repository.

Nhận kết quả Page<Order>. Nếu page yêu cầu > totalPages (Tràn viền) -> Gán page = totalPages và gọi query DB lần 2 để lấy trang cuối.

Repository: Dịch Pageable thành câu lệnh SQL LIMIT, OFFSET và ORDER BY an toàn, thực thi truy vấn.

Controller: Đóng gói đối tượng Page và các tham số Input vào Model.

View: Thymeleaf đọc Model, render bảng dữ liệu và thanh phân trang HTML trả về cho người dùng.