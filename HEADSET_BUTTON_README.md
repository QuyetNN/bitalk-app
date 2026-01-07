# BitalkChat - Headset Button Event Handler

## Mô tả
App này tích hợp WebView để hiển thị https://chat.bitalk-app.com/ và bắt sự kiện từ nút tai nghe (headset button) thông qua MediaSessionCompat.

## Tính năng

### 1. WebView
- Hiển thị https://chat.bitalk-app.com/
- Hỗ trợ JavaScript và DOM Storage
- Xử lý nút back để điều hướng lịch sử WebView

### 2. MediaSessionCompat - Bắt sự kiện nút tai nghe
Khi người dùng nhấn nút trên tai nghe, app sẽ:
- Bắt sự kiện từ các loại nút:
  - `HEADSETHOOK` - Nút hook trên tai nghe
  - `PLAY` - Nút phát
  - `PAUSE` - Nút tạm dừng
  - `PLAY_PAUSE` - Nút phát/tạm dừng
  - `STOP` - Nút dừng
  - `NEXT` - Nút tiếp theo
  - `PREVIOUS` - Nút trước
  - `CALL` - Nút gọi

- Gửi thông báo đến WebView thông qua JavaScript

## Cách hoạt động

### Android (MainActivity.java)
```java
// Khi bắt được sự kiện nút tai nghe:
private void notifyWebView(String buttonType, int keyCode) {
    // Gọi function JavaScript trong WebView
    window.onHeadsetButtonPressed(buttonType, keyCode);
    // Hoặc hiển thị alert nếu function không tồn tại
}
```

### JavaScript (Website)
Website cần implement function này để nhận sự kiện:

```javascript
// Thêm vào website của bạn
window.onHeadsetButtonPressed = function(buttonType, keyCode) {
    console.log('Headset button pressed:', buttonType, keyCode);
    
    // Xử lý sự kiện theo nhu cầu
    switch(buttonType) {
        case 'HEADSETHOOK':
            // Xử lý nút hook
            break;
        case 'PLAY':
            // Xử lý nút play
            break;
        case 'PAUSE':
            // Xử lý nút pause
            break;
        // ... các case khác
    }
};
```

## File test
Tôi đã tạo file `/app/src/main/assets/test.html` để test chức năng này.

Để test:
1. Thay đổi URL trong MainActivity.java từ:
   ```java
   webView.loadUrl("https://chat.bitalk-app.com/");
   ```
   thành:
   ```java
   webView.loadUrl("file:///android_asset/test.html");
   ```

2. Chạy app và nhấn nút trên tai nghe để xem log

## Permissions
App cần permission:
- `INTERNET` - Để load website

## Dependencies
- `androidx.media:media` - Để sử dụng MediaSessionCompat
- `androidx.appcompat` - AppCompat library
- `androidx.activity` - Activity library

## Build
```bash
./gradlew clean build
```

## Lưu ý
- Sync Gradle sau khi thêm dependency `androidx.media:media`
- MediaSession sẽ tự động active khi app khởi động
- MediaSession sẽ tự động release khi app đóng
- Nếu website không implement `window.onHeadsetButtonPressed`, sự kiện sẽ hiển thị bằng alert

## Cấu trúc code

### MainActivity.java
- `setupMediaSession()` - Khởi tạo MediaSession
- `getButtonType(int keyCode)` - Convert keyCode thành tên button
- `notifyWebView(String buttonType, int keyCode)` - Gửi sự kiện đến WebView qua JavaScript

### AndroidManifest.xml
- Thêm `INTERNET` permission

### build.gradle.kts
- Thêm dependency `androidx.media:media`

