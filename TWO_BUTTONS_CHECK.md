# Cập nhật: Kiểm tra 2 Button theo thứ tự

## Logic mới

Khi nhấn nút tai nghe, app sẽ kiểm tra theo thứ tự:

### Bước 1: Kiểm tra Button 1
```javascript
var button1 = document.querySelector('button.chakra-button.css-kr1g65');
```

**Nếu TỒN TẠI** → Hiển thị:
```
Headset Button: HEADSETHOOK

Có button chakra-button css-kr1g65
```

### Bước 2: Nếu Button 1 không tồn tại, kiểm tra Button 2
```javascript
var button2 = document.querySelector('button.chakra-button.css-15c7k1a[aria-label="Ghi âm"]');
```

**Nếu TỒN TẠI** → Hiển thị:
```
Headset Button: HEADSETHOOK

Có button Ghi âm (chakra-button css-15c7k1a)
```

### Bước 3: Nếu cả 2 đều không tồn tại
```
Headset Button: HEADSETHOOK

Không có button nào
```

## Sơ đồ quyết định

```
Nhấn nút tai nghe
    ↓
Kiểm tra Button 1 (css-kr1g65)
    ├─ CÓ → Hiển thị "Có button chakra-button css-kr1g65"
    └─ KHÔNG
        ↓
    Kiểm tra Button 2 (css-15c7k1a[aria-label="Ghi âm"])
        ├─ CÓ → Hiển thị "Có button Ghi âm (chakra-button css-15c7k1a)"
        └─ KHÔNG → Hiển thị "Không có button nào"
```

## Chi tiết các Button

### Button 1 (Ưu tiên)
- **Selector**: `button.chakra-button.css-kr1g65`
- **HTML**: `<button type="button" class="chakra-button css-kr1g65">`
- **Mô tả**: Button chính (có thể là nút gửi, gọi, v.v.)

### Button 2 (Dự phòng)
- **Selector**: `button.chakra-button.css-15c7k1a[aria-label="Ghi âm"]`
- **HTML**: `<button type="button" class="chakra-button css-15c7k1a" aria-label="Ghi âm">`
- **Mô tả**: Button ghi âm

## Callback với Website

Nếu website implement `window.onHeadsetButtonPressed`, sẽ nhận được:

```javascript
window.onHeadsetButtonPressed(buttonType, keyCode, button1Exists, button2Exists)
```

**Tham số:**
- `buttonType`: "HEADSETHOOK", "PLAY", "PAUSE", etc.
- `keyCode`: Mã số phím (79, 126, etc.)
- `button1Exists`: `true` nếu button 1 tồn tại, `false` nếu không
- `button2Exists`: `true` nếu button 2 tồn tại, `false` nếu không

**Ví dụ:**
```javascript
// Button 1 có, Button 2 không
window.onHeadsetButtonPressed('HEADSETHOOK', 79, true, false)

// Button 1 không, Button 2 có
window.onHeadsetButtonPressed('HEADSETHOOK', 79, false, true)

// Cả 2 đều không
window.onHeadsetButtonPressed('HEADSETHOOK', 79, false, false)

// Cả 2 đều có
window.onHeadsetButtonPressed('HEADSETHOOK', 79, true, true)
```

## Console Logs

Trong WebView console (xem qua Logcat hoặc Chrome DevTools), bạn sẽ thấy:

### Trường hợp 1: Tìm thấy Button 1
```
Android callback received: HEADSETHOOK, 79
Found button 1: chakra-button css-kr1g65
Headset Button: HEADSETHOOK

Có button chakra-button css-kr1g65
```

### Trường hợp 2: Button 1 không có, tìm thấy Button 2
```
Android callback received: HEADSETHOOK, 79
Button 1 not found, checking button 2...
Found button 2: Ghi âm
Headset Button: HEADSETHOOK

Có button Ghi âm (chakra-button css-15c7k1a)
```

### Trường hợp 3: Không tìm thấy button nào
```
Android callback received: HEADSETHOOK, 79
Button 1 not found, checking button 2...
No buttons found
Headset Button: HEADSETHOOK

Không có button nào
```

## Test

1. **Build và run app**
2. **Đợi trang load xong**
3. **Nhấn nút tai nghe**
4. **Xem popup**:
   - Toast notification sẽ hiện trước
   - Alert popup sẽ hiện với kết quả kiểm tra

## Lưu ý

- **Thứ tự kiểm tra**: Button 1 luôn được kiểm tra trước
- **Dừng ngay khi tìm thấy**: Nếu Button 1 có thì không kiểm tra Button 2
- **Tối ưu**: Chỉ kiểm tra Button 2 khi Button 1 không tồn tại
- **Linh hoạt**: Website có thể biết button nào đang hiện diện qua callback

## Modify

Nếu cần thay đổi selector hoặc thêm button thứ 3, chỉnh sửa trong `notifyWebView()`:

```java
// Thêm button 3
"  var button3 = document.querySelector('button#myButton');" +

// Thêm logic kiểm tra
"    } else if (button3 !== null) {" +
"      message += 'Có button 3';" +
"      console.log('Found button 3');" +
```

