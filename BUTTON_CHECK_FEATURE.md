# Chức năng mới: Kiểm tra Button trong WebView

## Mô tả
Khi nhấn nút tai nghe, app sẽ:
1. Hiển thị Toast notification
2. Kiểm tra xem có button với class `chakra-button css-kr1g65` trong trang web hay không
3. Hiển thị alert popup với kết quả

## Code JavaScript đã thêm

```javascript
// Tìm button với class cụ thể
var button = document.querySelector('button.chakra-button.css-kr1g65');
var buttonExists = button !== null;

// Tạo message
var message = 'Headset Button: HEADSETHOOK\n\n';

if (buttonExists) {
    message += 'Có button chakra-button css-kr1g65';
} else {
    message += 'Không có button chakra-button css-kr1g65';
}

// Hiển thị alert
alert(message);

// Gọi callback nếu có
if (typeof window.onHeadsetButtonPressed === 'function') {
    window.onHeadsetButtonPressed('HEADSETHOOK', 79, buttonExists);
}
```

## Kết quả khi test

### Trường hợp 1: Button TỒN TẠI
Khi nhấn nút tai nghe, sẽ hiện popup:
```
Headset Button: HEADSETHOOK

Có button chakra-button css-kr1g65
```

### Trường hợp 2: Button KHÔNG TỒN TẠI
Khi nhấn nút tai nghe, sẽ hiện popup:
```
Headset Button: HEADSETHOOK

Không có button chakra-button css-kr1g65
```

## Selector sử dụng
```css
button.chakra-button.css-kr1g65
```

Selector này tìm element:
- Tag: `<button>`
- Class 1: `chakra-button`
- Class 2: `css-kr1g65`

## Cách hoạt động

1. **User nhấn nút tai nghe** → `onKeyDown()` hoặc `MediaSession callback` được gọi
2. **notifyWebView()** được thực thi
3. **Toast hiện ra** với text "Headset Button: XXX"
4. **JavaScript được inject** vào WebView
5. **document.querySelector()** tìm button
6. **alert()** hiển thị kết quả
7. **Callback** (nếu có) được gọi với 3 tham số:
   - `buttonType`: "HEADSETHOOK", "PLAY", etc.
   - `keyCode`: Mã số phím (79, 126, etc.)
   - `buttonExists`: true/false

## Test
1. Build và chạy app
2. Đợi trang https://chat.bitalk-app.com/ load xong
3. Nhấn nút trên tai nghe
4. Xem Toast và Alert popup

## Lưu ý
- Alert sẽ hiển thị NGAY LẬP TỨC khi nhấn nút
- Nếu trang chưa load xong, có thể button chưa tồn tại
- Selector có thể cần thay đổi nếu website thay đổi class name
- Website có thể implement `window.onHeadsetButtonPressed` để xử lý thêm

## Modify selector nếu cần
Để thay đổi selector tìm button, sửa dòng:
```java
"  var button = document.querySelector('button.chakra-button.css-kr1g65');" +
```

Thành selector mới, ví dụ:
```java
// Tìm theo ID
"  var button = document.querySelector('#myButton');" +

// Tìm theo attribute
"  var button = document.querySelector('button[type=\"button\"]');" +

// Tìm nhiều class
"  var button = document.querySelector('button.class1.class2.class3');" +

// Tìm theo structure
"  var button = document.querySelector('div.container > button');" +
```

