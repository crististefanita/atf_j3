package ro.atf.speech.android;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.webkit.PermissionRequest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Presents the shared Speech Lab page and mediates document selection and export. */
public final class SpeechActivity extends Activity {
    private static final int PICK_AUDIO = 1;
    private static final int SAVE_TEXT = 2;
    private static final int RECORD_AUDIO = 3;
    private static final String DEFAULT_ADDRESS = "https://crististefanita.github.io/atf_j3/";
    private static final String SAVE = "speech-lab://save";
    private static final String SAVE_LIVE = "speech-lab://save-live";

    private LinearLayout connection;
    private EditText address;
    private Button changeAddress;
    private TextView message;
    private WebView web;
    private URI origin;
    private ValueCallback<Uri[]> selection;
    private byte[] pendingExport;
    private PermissionRequest microphone;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        var root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff262522);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                var system = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout() | android.view.WindowInsets.Type.ime());
                view.setPadding(system.left, system.top, system.right, system.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        connection = new LinearLayout(this);
        connection.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(16 * getResources().getDisplayMetrics().density);
        connection.setPadding(padding, padding, padding, 0);

        var label = new TextView(this);
        label.setText(R.string.address);
        address = new EditText(this);
        address.setId(View.generateViewId());
        address.setSingleLine(true);
        address.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        address.setText(getPreferences(MODE_PRIVATE).getString("origin", DEFAULT_ADDRESS));
        label.setLabelFor(address.getId());
        var connect = new Button(this);
        connect.setText(R.string.connect);
        connect.setOnClickListener(view -> connect());
        connection.addView(label);
        connection.addView(address);
        connection.addView(connect);
        root.addView(connection);

        changeAddress = new Button(this);
        changeAddress.setText(R.string.change_address);
        changeAddress.setOnClickListener(view -> showConnection(0));
        changeAddress.setVisibility(View.GONE);
        root.addView(changeAddress);
        message = new TextView(this);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        message.setVisibility(View.GONE);
        root.addView(message);

        web = new WebView(this);
        web.setVisibility(View.GONE);
        web.setBackgroundColor(0xff262522);
        var settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setUserAgentString(settings.getUserAgentString() + " SpeechLabAndroid/1");
        web.setWebViewClient(new Page());
        web.setWebChromeClient(new Documents());
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        connect();
    }

    private void connect() {
        try {
            origin = trustedOrigin(address.getText().toString());
        } catch (IllegalArgumentException failure) {
            address.setError(getString(R.string.invalid_address));
            return;
        }
        getPreferences(MODE_PRIVATE).edit().putString("origin", origin.toString()).apply();
        connection.setVisibility(View.GONE);
        message.setVisibility(View.GONE);
        changeAddress.setVisibility(View.VISIBLE);
        web.setVisibility(View.VISIBLE);
        web.loadUrl(origin.toString());
    }

    private static URI trustedOrigin(String input) {
        URI url = URI.create(input.trim());
        String scheme = url.getScheme();
        String host = url.getHost();
        boolean loopback = "http".equalsIgnoreCase(scheme) && "127.0.0.1".equals(host) && url.getPort() > 0;
        if ((!loopback && !"https".equalsIgnoreCase(scheme)) || host == null || url.getUserInfo() != null
                || url.getPort() > 65535 || url.getPort() == 0 || url.getQuery() != null || url.getFragment() != null
                || !(url.getRawPath().isEmpty() || url.getRawPath().equals("/")
                    || DEFAULT_ADDRESS.equals(url.toString()))) {
            throw new IllegalArgumentException("Expected a trusted service origin");
        }
        int port = url.getPort();
        String portSuffix = port == -1 || ("https".equalsIgnoreCase(scheme) && port == 443) ? "" : ":" + port;
        return URI.create(scheme.toLowerCase(Locale.ROOT) + "://" + host.toLowerCase(Locale.ROOT) + portSuffix + (url.getRawPath().isEmpty() ? "/" : url.getRawPath()));
    }

    private void showConnection(int error) {
        cancelMicrophoneRequest();
        origin = null;
        web.stopLoading();
        web.getSettings().setAllowContentAccess(false);
        web.loadUrl("about:blank");
        web.setVisibility(View.GONE);
        changeAddress.setVisibility(View.GONE);
        connection.setVisibility(View.VISIBLE);
        message.setVisibility(error == 0 ? View.GONE : View.VISIBLE);
        if (error != 0) message.setText(error);
    }

    private boolean fromService(Uri url) {
        URI expected = origin;
        return expected != null && expected.getScheme().equals(url.getScheme())
                && expected.getRawAuthority().equalsIgnoreCase(url.getEncodedAuthority());
    }

    private boolean isServicePage(Uri url) {
        return fromService(url) && url.getEncodedUserInfo() == null && origin.getRawPath().equals(url.getEncodedPath());
    }

    private boolean canUseMicrophone(PermissionRequest request) {
        String page = web.getUrl();
        return page != null && isServicePage(Uri.parse(page)) && fromService(request.getOrigin())
                && java.util.Arrays.equals(request.getResources(), new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
    }

    private void cancelMicrophoneRequest() {
        if (microphone != null) {
            microphone.deny();
            microphone = null;
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != RECORD_AUDIO || microphone == null) return;
        PermissionRequest request = microphone;
        microphone = null;
        if (results.length == 1 && results[0] == PackageManager.PERMISSION_GRANTED && canUseMicrophone(request)) {
            request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
        } else {
            request.deny();
        }
    }

    private final class Page extends WebViewClient {
        @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri destination = request.getUrl();
            if (SAVE.equals(destination.toString()) || SAVE_LIVE.equals(destination.toString())) {
                if (request.isForMainFrame() && request.hasGesture() && view.getUrl() != null
                        && isServicePage(Uri.parse(view.getUrl()))) downloadText(SAVE_LIVE.equals(destination.toString()));
                return true;
            }
            return request.isForMainFrame() ? !isServicePage(destination) : !fromService(destination);
        }

        @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            String scheme = request.getUrl().getScheme();
            if (("http".equals(scheme) || "https".equals(scheme)) && (!fromService(request.getUrl()) || (request.isForMainFrame() && !isServicePage(request.getUrl())))) {
                return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", java.util.Collections.emptyMap(), null);
            }
            return null;
        }

        @Override public void onPageFinished(WebView view, String url) {
            if (!isServicePage(Uri.parse(url))) return;
            view.evaluateJavascript("""
                    (() => {
                        const save = document.getElementById('mic-save');
                        if (!save || save.dataset.androidExport) return;
                        save.dataset.androidExport = 'true';
                        const nativeExport = () => {
                            if (!save.getAttribute('href')?.startsWith('blob:')) return;
                            save.removeAttribute('download');
                            save.href = 'speech-lab://save-live';
                        };
                        new MutationObserver(nativeExport).observe(save, {attributes:true, attributeFilter:['href']});
                        nativeExport();
                    })()
                    """, null);
        }

        @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame() && fromService(request.getUrl())) showConnection(R.string.connection_error);
        }
    }

    private final class Documents extends WebChromeClient {
        @Override public void onPermissionRequest(PermissionRequest request) {
            if (!canUseMicrophone(request) || microphone != null) {
                request.deny();
            } else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            } else {
                microphone = request;
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO);
            }
        }

        @Override public void onPermissionRequestCanceled(PermissionRequest request) {
            if (microphone == request) microphone = null;
        }

        @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams request) {
            if (view.getUrl() == null || !isServicePage(Uri.parse(view.getUrl()))) {
                callback.onReceiveValue(null);
                return true;
            }
            if (selection != null) selection.onReceiveValue(null);
            web.getSettings().setAllowContentAccess(false);
            selection = callback;
            var intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/*", "video/mp4", "application/octet-stream"});
            try {
                startActivityForResult(intent, PICK_AUDIO);
            } catch (ActivityNotFoundException failure) {
                selection = null;
                callback.onReceiveValue(null);
                toast(R.string.picker_error);
            }
            return true;
        }
    }

    private void downloadText(boolean live) {
        if (pendingExport != null) return;
        String expression = live
                ? "document.querySelector('#mic-status[data-state=done]') && document.getElementById('live-text')?.value"
                : "document.getElementById('text')?.dataset.transcript";
        URI selected = origin;
        web.evaluateJavascript(expression, encoded -> {
            if (pendingExport != null || selected == null || !selected.equals(origin)) return;
            try {
                Object value = new JSONArray("[" + encoded + "]").opt(0);
                if (!(value instanceof String text) || text.length() > 8_000_000) throw new IOException("Invalid TXT");
                pendingExport = text.getBytes(StandardCharsets.UTF_8);
                var intent = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain");
                intent.putExtra(Intent.EXTRA_TITLE, getString(R.string.transcript_name));
                startActivityForResult(intent, SAVE_TEXT);
            } catch (Exception failure) {
                pendingExport = null;
                toast(R.string.save_error);
            }
        });
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
        if (uri != null && !"content".equals(uri.getScheme())) uri = null;
        if (request == PICK_AUDIO && selection != null) {
            var callback = selection;
            selection = null;
            web.getSettings().setAllowContentAccess(uri != null);
            callback.onReceiveValue(uri == null ? null : new Uri[]{uri});
        } else if (request == SAVE_TEXT && pendingExport != null) {
            byte[] bytes = pendingExport;
            pendingExport = null;
            if (uri != null) {
                Uri destination = uri;
                Thread writer = new Thread(() -> export(destination, bytes), "speech-txt-export");
                writer.start();
            }
        }
    }

    private void export(Uri destination, byte[] bytes) {
        try (var output = getContentResolver().openOutputStream(destination, "wt")) {
            if (output == null) throw new IOException("Document unavailable");
            output.write(bytes);
        } catch (IOException | SecurityException failure) {
            runOnUiThread(() -> toast(R.string.save_error));
            return;
        }
        runOnUiThread(() -> toast(R.string.saved));
    }

    private void toast(int id) { Toast.makeText(this, id, Toast.LENGTH_LONG).show(); }

    @Override protected void onDestroy() {
        cancelMicrophoneRequest();
        if (selection != null) selection.onReceiveValue(null);
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
