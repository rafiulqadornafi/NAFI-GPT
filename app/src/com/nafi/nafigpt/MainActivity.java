package com.nafi.nafigpt;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
public class MainActivity extends Activity {
    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean pendingVoice = false;
    private ValueCallback<Uri[]> fileCallback;
    private void js(final String code) {
        runOnUiThread(new Runnable() { public void run() {
            if (webView != null) webView.evaluateJavascript(code, null);
        }});
    }
    private void pickFemaleVoice(boolean bangla) {
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return;
            Voice best = null; int bestScore = -1;
            for (Voice v : voices) {
                Locale loc = v.getLocale();
                if (loc == null) continue;
                String lang = loc.getLanguage();
                if (bangla && !"bn".equals(lang)) continue;
                if (!bangla && !"en".equals(lang)) continue;
                String name = v.getName() == null ? "" : v.getName().toLowerCase(Locale.US);
                int score = 0;
                if (name.contains("female") || name.contains("woman")) score += 50;
                if (name.contains("-f-") || name.endsWith("-f") || name.contains("_f_")) score += 30;
                if (name.contains("male") && !name.contains("female")) score -= 50;
                if (!v.isNetworkConnectionRequired()) score += 5;
                if (score > bestScore) { bestScore = score; best = v; }
            }
            if (best != null) tts.setVoice(best);
        } catch (Exception ignored) { }
    }
    public class Bridge {
        @JavascriptInterface public void speak(final String text) {
            runOnUiThread(new Runnable() { public void run() {
                if (tts == null || !ttsReady) { js("window.__ttsDone && window.__ttsDone()"); return; }
                boolean bangla = false;
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    if (c >= 0x0980 && c <= 0x09FF) { bangla = true; break; }
                }
                int r = tts.setLanguage(bangla ? new Locale("bn", "BD") : Locale.US);
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(new Locale("bn", "IN"));
                }
                pickFemaleVoice(bangla);
                tts.setPitch(1.15f);
                tts.setSpeechRate(0.98f);
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nafigpt");
            }});
        }
        @JavascriptInterface public void stopSpeak() {
            runOnUiThread(new Runnable() { public void run() { if (tts != null) tts.stop(); }});
        }
        @JavascriptInterface public void startVoice() {
            runOnUiThread(new Runnable() { public void run() { startVoiceInternal(); }});
        }
    }
    private void startVoiceInternal() {
        if (Build.VERSION.SDK_INT >= 23 &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            pendingVoice = true;
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 3001);
            return;
        }
        launchRecognizer();
    }
    private void launchRecognizer() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "বলুন, নাফি স্যার…");
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        try { startActivityForResult(i, 2001); }
        catch (Exception e) { js("window.__voiceError && window.__voiceError('unavailable')"); }
    }
    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        if (req == 3001) {
            boolean granted = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
            if (granted && pendingVoice) { pendingVoice = false; launchRecognizer(); }
            else { pendingVoice = false; js("window.__voiceError && window.__voiceError('permission')"); }
        }
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            public void onInit(int status) {
                ttsReady = (status == TextToSpeech.SUCCESS);
                if (ttsReady) {
                    tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        public void onStart(String id) { }
                        public void onDone(String id) { js("window.__ttsDone && window.__ttsDone()"); }
                        public void onError(String id) { js("window.__ttsDone && window.__ttsDone()"); }
                    });
                }
            }
        });
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF0D0D12);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(new Runnable() { public void run() { request.grant(request.getResources()); }});
            }
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent;
                try { intent = params.createIntent(); }
                catch (Exception e) {
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                }
                String[] types = params.getAcceptTypes();
                if (types != null && types.length > 0 && types[0] != null && !types[0].isEmpty()) {
                    intent.putExtra(Intent.EXTRA_MIME_TYPES, types);
                }
                try { startActivityForResult(Intent.createChooser(intent, "ছবি বা file বাছুন"), 4001); }
                catch (Exception e) {
                    fileCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });
        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 4001) {
            if (fileCallback == null) return;
            Uri[] result = null;
            if (res == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) result[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
            return;
        }
        if (req != 2001) return;
        if (res == RESULT_OK && data != null) {
            ArrayList<String> list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (list != null && !list.isEmpty() && list.get(0) != null && !list.get(0).trim().isEmpty()) {
                js("window.__voiceResult && window.__voiceResult(" + JSONObject.quote(list.get(0)) + ")");
                return;
            }
        }
        js("window.__voiceError && window.__voiceError('cancelled')");
    }
    @Override public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
