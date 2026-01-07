ập mi# Cập nhật: Click Button và Xử lý Permission Microphone

## Các thay đổi đã thực hiện:

### 1. **AndroidManifest.xml** - Thêm Permissions
```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
```

**Giải thích:**
- `RECORD_AUDIO`: Cho phép app ghi âm từ microphone
- `MODIFY_AUDIO_SETTINGS`: Cho phép thay đổi cài đặt audio

### 2. **MainActivity.java** - Runtime Permission Request

#### Thêm constants:
```java
private static final int PERMISSION_REQUEST_CODE = 100;
```

#### Thêm method check permission:
```java
private void checkAndRequestPermissions() {
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO},
                PERMISSION_REQUEST_CODE);
    }
}
```

#### Thêm callback khi user chọn:
```java
@Override
public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    // Handle permission result
    // Show Toast thông báo kết quả
}
```

### 3. **WebView Permission Handler**

Thêm `onPermissionRequest` trong `WebChromeClient`:
```java
@Override
public void onPermissionRequest(android.webkit.PermissionRequest request) {
    // Tự động grant quyền cho WebView
    request.grant(request.getResources());
}
```

### 4. **JavaScript - Click Button**

#### Button 1 (css-kr1g65):
```javascript
if (button1 !== null) {
    button1.click();  // Click button
    message += 'Có button chakra-button css-kr1g65\nĐã click vào button!';
}
```

#### Button 2 (Ghi âm):
```javascript
if (button2 !== null) {
    button2.click();  // Click button Ghi âm
    message += 'Có button Ghi âm\nĐã click vào button Ghi âm!';
}
```

## Luồng hoạt động:

### Khi app khởi động lần đầu:
```
1. App request RECORD_AUDIO permission
   ↓
2. User chọn Allow/Deny
   ↓
3. Toast notification hiện kết quả
```

### Khi nhấn nút tai nghe:
```
1. Nhấn nút tai nghe (HEADSETHOOK)
   ↓
2. Toast: "Headset Button: HEADSETHOOK"
   ↓
3. Tìm Button 1 (css-kr1g65)
   ├─ CÓ → Click button → Alert "Có button ... Đã click vào button!"
   └─ KHÔNG
       ↓
   4. Tìm Button 2 (Ghi âm)
       ├─ CÓ → Click button → Alert "Có button Ghi âm\nĐã click vào button Ghi âm!"
       └─ KHÔNG → Alert "Không có button nào"
```

### Khi button Ghi âm được click:
```
1. Button.click() được gọi từ JavaScript
   ↓
2. Website request microphone permission
   ↓
3. WebView.onPermissionRequest được gọi
   ↓
4. App tự động grant quyền cho WebView
   ↓
5. Website bắt đầu ghi âm
```

## Popup Messages:

### Trường hợp 1: Tìm thấy Button 1
```
Headset Button: HEADSETHOOK

Có button chakra-button css-kr1g65
Đã click vào button!
```

### Trường hợp 2: Tìm thấy Button 2 (Ghi âm)
```
Headset Button: HEADSETHOOK

Có button Ghi âm
Đã click vào button Ghi âm!
```

### Trường hợp 3: Không tìm thấy button nào
```
Headset Button: HEADSETHOOK

Không có button nào
```

## Callback Parameters:

Website có thể nhận callback với 5 tham số:
```javascript
window.onHeadsetButtonPressed = function(
    buttonType,      // "HEADSETHOOK", "PLAY", etc.
    keyCode,         // 79, 126, etc.
    button1Exists,   // true/false
    button2Exists,   // true/false
    buttonClicked    // "button1", "button2", or null
) {
    console.log('Button clicked:', buttonClicked);
};
```

## Permissions Timeline:

### Lần đầu chạy app:
1. **Android Permission Dialog** hiện ra
   - Title: "Allow BitalkChat to record audio?"
   - Options: "Allow" / "Deny"
   
2. **User chọn Allow**
   - Toast: "Microphone permission granted"
   - Permission được lưu vĩnh viễn

3. **Khi click button Ghi âm**
   - WebView request permission → Auto granted
   - Bắt đầu ghi âm ngay lập tức

### Các lần sau:
- Không cần request permission nữa
- Click button Ghi âm → Ghi âm luôn

## Test Flow:

1. **Uninstall app cũ** (để test permission lại từ đầu)
2. **Install app mới**
3. **Mở app** → Permission dialog hiện ra
4. **Chọn "Allow"** → Toast "Microphone permission granted"
5. **Đợi trang load xong**
6. **Nhấn nút tai nghe**
7. **Xem popup**:
   - Nếu có button → "Đã click vào button..."
   - Button được click tự động
8. **Nếu là button Ghi âm** → Bắt đầu ghi âm

## Lưu ý:

- ✅ **Permission được request tự động** khi app khởi động
- ✅ **WebView auto-grant permission** cho microphone
- ✅ **Button được click tự động** khi tìm thấy
- ✅ **Alert hiển thị** để confirm action
- ✅ **Console log** để debug

## Debug Logs:

Trong Logcat, bạn sẽ thấy:
```
D/BitalkChat: RECORD_AUDIO permission already granted
D/BitalkChat: Page loaded: https://chat.bitalk-app.com/
D/BitalkChat: onKeyDown: keyCode=79, event=...
D/BitalkChat: Media button detected in onKeyDown: HEADSETHOOK
D/BitalkChat: notifyWebView called: HEADSETHOOK (keyCode: 79)
D/BitalkChat: Executing JavaScript: ...
D/BitalkChat: Found button 2: Ghi âm
D/BitalkChat: Clicked button 2 (Ghi âm)
D/BitalkChat: WebView permission request: [android.webkit.resource.AUDIO_CAPTURE]
D/BitalkChat: WebView permissions granted
```

## Troubleshooting:

### Nếu permission không hoạt động:
1. Vào Settings > Apps > BitalkChat > Permissions
2. Kiểm tra "Microphone" có enabled không
3. Nếu denied, enable lại và restart app

### Nếu button không click:
1. Check console log xem có tìm thấy button không
2. Check selector có đúng không
3. Thử click manual để xem button có hoạt động không

### Nếu WebView không ghi âm:
1. Check Android permission đã granted chưa
2. Check WebView permission request có được called không
3. Check website có request microphone permission không

