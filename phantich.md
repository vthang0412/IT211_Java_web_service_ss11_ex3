# Phân tích nghiệp vụ kiểm thử ShoppingCartService

# 1. Bối cảnh

Hệ thống thương mại điện tử cho phép:

- thêm sản phẩm vào giỏ hàng
- cập nhật số lượng sản phẩm
- xóa sản phẩm khỏi giỏ

Tuy nhiên trong môi trường thực tế:

- nhiều người dùng có thể thao tác cùng lúc
- tồn kho thay đổi liên tục
- giá sản phẩm có thể thay đổi bất kỳ lúc nào

Điều này dễ gây:
- dữ liệu giỏ hàng không đồng bộ
- tồn kho âm
- thanh toán sai giá
- lỗi khi sản phẩm đã bị xóa khỏi hệ thống

---

# 2. Kịch bản phức tạp

## Tình huống thực tế

### Bước 1

Người dùng A thêm sản phẩm X vào giỏ:

```text
Số lượng: 5
Tồn kho hiện tại: 10
```

→ thao tác hợp lệ.

---

### Bước 2

Người dùng B mua:

```text
3 sản phẩm X
```

Tồn kho mới:

```text
10 - 3 = 7
```

---

### Bước 3

Người dùng A cập nhật giỏ:

```text
5 -> 7 sản phẩm
```

---

# 3. Vấn đề tiềm ẩn

## 3.1 Không kiểm tra tồn kho mới nhất

Nếu ShoppingCartService:
- chỉ kiểm tra tồn kho lúc thêm vào giỏ
- không kiểm tra lại lúc update

thì hệ thống có thể:

```text
Cho phép mua vượt tồn kho
```

---

## Ví dụ

### Tồn kho thực tế

```text
7
```

### Người dùng A muốn cập nhật

```text
7 sản phẩm
```

Nhưng:
- còn người khác cũng đang checkout
- tồn kho thực tế có thể chỉ còn 5

Nếu không kiểm tra realtime:
- hệ thống overselling
- dữ liệu kho sai

---

# 3.2 Race Condition

Trong môi trường nhiều người dùng:

```text
User A đọc tồn kho = 7
User B đọc tồn kho = 7
```

Cả hai cùng checkout:

```text
A mua 7
B mua 7
```

→ hệ thống bán 14 sản phẩm trong khi chỉ còn 7.

---

# 3.3 Giá sản phẩm không đồng bộ

Theo nghiệp vụ:

```text
Giá phải lấy theo giá hiện hành
```

Nếu ShoppingCartService:
- lưu giá cũ trong CartItem
- không cập nhật lại từ ProductRepository

thì:
- khách thanh toán sai giá
- dễ gây thất thoát doanh thu

---

## Ví dụ

### Giá cũ

```text
100.000
```

### Giá mới

```text
120.000
```

Nếu giỏ hàng vẫn dùng giá cũ:
- hệ thống tính sai tổng tiền

---

# 3.4 Sản phẩm bị xóa khỏi hệ thống

Một sản phẩm:
- đã ngừng kinh doanh
- bị xóa khỏi ProductRepository

nhưng vẫn còn trong giỏ hàng.

---

## Nếu không xử lý tốt

Có thể xảy ra:

- NullPointerException
- Không thể xóa sản phẩm khỏi giỏ
- Không thể checkout
- Giỏ hàng bị lỗi vĩnh viễn

---

# 3.5 Không validate số lượng

Nếu cho phép:

```text
quantity <= 0
```

có thể xảy ra:

| Input | Hậu quả |
|---|---|
| 0 | Giỏ hàng vô nghĩa |
| -1 | Tổng tiền âm |
| -100 | Phá logic hệ thống |

---

# 4. Các lỗi có thể xảy ra

| Lỗi | Hậu quả |
|---|---|
| Không kiểm tra tồn kho realtime | Overselling |
| Không khóa dữ liệu | Race condition |
| Không cập nhật giá mới | Thanh toán sai |
| Không xử lý sản phẩm bị xóa | Crash hệ thống |
| Không validate quantity | Dữ liệu giỏ hàng sai |

---

# 5. Kết luận

ShoppingCartService là module quan trọng trong hệ thống thương mại điện tử vì:

- liên quan trực tiếp tới doanh thu
- ảnh hưởng trải nghiệm người dùng
- dễ phát sinh lỗi đồng thời

Do đó cần:
- kiểm thử kỹ Happy Path
- kiểm thử đầy đủ Unhappy Path
- mock dependency bằng Mockito
- verify tương tác Repository
- kiểm tra dữ liệu save bằng ArgumentCaptor

để đảm bảo hệ thống hoạt động ổn định và chính xác.