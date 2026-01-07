package com.example.bitalkchat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "BitalkChat";
    private static final int PERMISSION_REQUEST_CODE = 100;
    private WebView webView;
    private MediaSessionCompat mediaSession;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check and request audio permissions
        checkAndRequestPermissions();

        // WebView setup
        webView = findViewById(R.id.webview);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d(TAG, "Page loaded: " + url);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage consoleMessage) {
                Log.d(TAG, "WebView Console: " + consoleMessage.message());
                return true;
            }

            @Override
            public void onPermissionRequest(android.webkit.PermissionRequest request) {
                Log.d(TAG, "WebView permission request: " + java.util.Arrays.toString(request.getResources()));
                // Grant all permissions requested by the WebView
                runOnUiThread(() -> {
                    request.grant(request.getResources());
                    Log.d(TAG, "WebView permissions granted");
                });
            }
        });

        webView.loadUrl("https://chat.bitalk-app.com/");
        Log.d(TAG, "WebView initialized");

        // Setup MediaSession for headset button events
        setupMediaSession();

        // Handle back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "RECORD_AUDIO permission not granted, requesting...");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSION_REQUEST_CODE);
        } else {
            Log.d(TAG, "RECORD_AUDIO permission already granted");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "RECORD_AUDIO permission granted by user");
                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Log.d(TAG, "RECORD_AUDIO permission denied by user");
                Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupMediaSession() {
        Log.d(TAG, "Setting up MediaSession");
        mediaSession = new MediaSessionCompat(this, "BitalkChatMediaSession");
        mediaSession.setFlags(
                MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS |
                MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS
        );

        PlaybackStateCompat state = new PlaybackStateCompat.Builder()
                .setActions(
                        PlaybackStateCompat.ACTION_PLAY |
                        PlaybackStateCompat.ACTION_PAUSE |
                        PlaybackStateCompat.ACTION_PLAY_PAUSE
                )
                .setState(PlaybackStateCompat.STATE_PLAYING, 0, 1.0f)
                .build();
        mediaSession.setPlaybackState(state);

        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public boolean onMediaButtonEvent(android.content.Intent mediaButtonEvent) {
                Log.d(TAG, "onMediaButtonEvent received");
                KeyEvent keyEvent = mediaButtonEvent.getParcelableExtra(android.content.Intent.EXTRA_KEY_EVENT);
                if (keyEvent != null && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                    int keyCode = keyEvent.getKeyCode();
                    String buttonType = getButtonType(keyCode);
                    Log.d(TAG, "Button pressed: " + buttonType + " (keyCode: " + keyCode + ")");
                    notifyWebView(buttonType, keyCode);
                    return true;
                }
                return super.onMediaButtonEvent(mediaButtonEvent);
            }

            @Override
            public void onPlay() {
                Log.d(TAG, "onPlay called");
                notifyWebView("PLAY", KeyEvent.KEYCODE_MEDIA_PLAY);
            }

            @Override
            public void onPause() {
                Log.d(TAG, "onPause called");
                notifyWebView("PAUSE", KeyEvent.KEYCODE_MEDIA_PAUSE);
            }
        });

        mediaSession.setActive(true);
        Log.d(TAG, "MediaSession activated");
    }

    private String getButtonType(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_HEADSETHOOK:
                return "HEADSETHOOK";
            case KeyEvent.KEYCODE_MEDIA_PLAY:
                return "PLAY";
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                return "PAUSE";
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                return "PLAY_PAUSE";
            case KeyEvent.KEYCODE_MEDIA_STOP:
                return "STOP";
            case KeyEvent.KEYCODE_MEDIA_NEXT:
                return "NEXT";
            case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                return "PREVIOUS";
            case KeyEvent.KEYCODE_CALL:
                return "CALL";
            default:
                return "UNKNOWN";
        }
    }

    private void notifyWebView(String buttonType, int keyCode) {
        Log.d(TAG, "notifyWebView called: " + buttonType + " (keyCode: " + keyCode + ")");

        // Show Toast notification
//        runOnUiThread(() -> {
//            Toast.makeText(this, "Headset Button: " + buttonType, Toast.LENGTH_SHORT).show();
//        });

        if (webView != null) {
            // JavaScript to check for buttons, show popup, and click if found
            String js = String.format(
                "javascript:(function() {" +
                "  console.log('Android callback received: %s, %d');" +
                "  " +
                "  var button1 = document.querySelector('button.chakra-button.css-kr1g65');" +
                "  var button2 = document.querySelector('button[aria-label=\"Ghi âm\"]');" +
                "  var message = 'Headset Button: %s\\n\\n';" +
                "  var buttonClicked = null;" +
                "  " +
                "  if (button1 !== null) {" +
                "    message += 'Có button chakra-button css-kr1g65\\nĐã click vào button!';" +
                "    console.log('Found button 1: chakra-button css-kr1g65');" +
                "    button1.click();" +
                "    buttonClicked = 'button1';" +
                "    console.log('Clicked button 1');" +
                "  } else {" +
                "    console.log('Button 1 not found, checking button 2...');" +
                "    if (button2 !== null) {" +
                "      message += 'Có button Ghi âm\\nĐã click vào button Ghi âm!';" +
                "      console.log('Found button 2: Ghi âm');" +
                "      button2.click();" +
                "      buttonClicked = 'button2';" +
                "      console.log('Clicked button 2 (Ghi âm)');" +
                "    } else {" +
                "      message += 'Không có button nào';" +
                "      console.log('No buttons found');" +
                "    }" +
                "  }" +
                "  " +
                "  console.log(message);" +
                "  " +
                "  if (typeof window.onHeadsetButtonPressed === 'function') {" +
                "    window.onHeadsetButtonPressed('%s', %d, button1 !== null, button2 !== null, buttonClicked);" +
                "  }" +
                "})()",
                buttonType, keyCode, buttonType, buttonType, keyCode
            );
            Log.d(TAG, "Executing JavaScript: " + js);
            webView.post(() -> {
                webView.evaluateJavascript(js, value -> {
                    Log.d(TAG, "JavaScript executed, result: " + value);
                });
            });
        } else {
            Log.e(TAG, "WebView is null!");
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        Log.d(TAG, "onKeyDown: keyCode=" + keyCode + ", event=" + event);

        // Check if it's a media button
        if (keyCode == KeyEvent.KEYCODE_HEADSETHOOK ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PLAY ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PAUSE ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE ||
            keyCode == KeyEvent.KEYCODE_MEDIA_STOP ||
            keyCode == KeyEvent.KEYCODE_MEDIA_NEXT ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS ||
            keyCode == KeyEvent.KEYCODE_CALL) {

            String buttonType = getButtonType(keyCode);
            Log.d(TAG, "Media button detected in onKeyDown: " + buttonType);
            notifyWebView(buttonType, keyCode);
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (mediaSession != null) {
            mediaSession.setActive(false);
            mediaSession.release();
            mediaSession = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}