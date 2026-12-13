package org.paroisse.chorale;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import androidx.core.content.FileProvider;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> picker;
    private byte[] pendingBytes = new byte[0];
    private String pendingMime = "application/json";
    private boolean pendingBackup = true;
    private PermissionRequest pendingPerm = null;
    private static final String HOST = "appassets.androidplatform.net";

    class Bridge {
        @JavascriptInterface
        public void save(String name, String text) {
            saveBytes(name, "application/json", text.getBytes(StandardCharsets.UTF_8), true);
        }

        @JavascriptInterface
        public void saveFile(String name, String mime, String b64) {
            saveBytes(name, mime, Base64.decode(b64, Base64.DEFAULT), false);
        }

        @JavascriptInterface
        public void shareText(final String text) {
            runOnUiThread(() -> {
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(Intent.createChooser(i, "Partager"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Partage impossible", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void setBars(final String status, final String nav, final boolean lightStatus, final boolean lightNav) {
            runOnUiThread(() -> {
                try {
                    getWindow().setStatusBarColor(Color.parseColor(status));
                    getWindow().setNavigationBarColor(Color.parseColor(nav));
                    View d = getWindow().getDecorView();
                    int f = d.getSystemUiVisibility();
                    f = lightStatus ? (f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) : (f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                    if (Build.VERSION.SDK_INT >= 26)
                        f = lightNav ? (f | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR) : (f & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                    d.setSystemUiVisibility(f);
                } catch (Exception e) { }
            });
        }

        @JavascriptInterface
        public void openWhatsApp(final String phone, final String text) {
            runOnUiThread(() -> {
                try {
                    Uri uri = Uri.parse("https://wa.me/" + phone + "?text=" + Uri.encode(text));
                    String[] pkgs = {"com.whatsapp", "com.whatsapp.w4b"};
                    for (String pkg : pkgs) {
                        try {
                            Intent i = new Intent(Intent.ACTION_VIEW, uri);
                            i.setPackage(pkg);
                            startActivity(i);
                            return;
                        } catch (ActivityNotFoundException e) { }
                    }
                    Intent s = new Intent(Intent.ACTION_SEND);
                    s.setType("text/plain");
                    s.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(Intent.createChooser(s, "Partager"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "WhatsApp indisponible", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public boolean biometricAvailable() {
            try {
                if (Build.VERSION.SDK_INT < 28) return false;
                if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) return false;
                if (Build.VERSION.SDK_INT >= 29) {
                    android.hardware.biometrics.BiometricManager bm =
                        getSystemService(android.hardware.biometrics.BiometricManager.class);
                    if (bm == null) return false;
                    int r = Build.VERSION.SDK_INT >= 30
                        ? bm.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        : bm.canAuthenticate();
                    return r == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS;
                }
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void biometric(final String title) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT < 28) { bioResult(false, "Non disponible"); return; }
                try {
                    android.hardware.biometrics.BiometricPrompt prompt =
                        new android.hardware.biometrics.BiometricPrompt.Builder(MainActivity.this)
                            .setTitle(title)
                            .setNegativeButton("Utiliser le mot de passe", getMainExecutor(), (d, w) -> bioResult(false, "Annulé"))
                            .build();
                    prompt.authenticate(new CancellationSignal(), getMainExecutor(),
                        new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult r) {
                                bioResult(true, "");
                            }
                            @Override
                            public void onAuthenticationError(int code, CharSequence msg) {
                                bioResult(false, String.valueOf(msg));
                            }
                        });
                } catch (Exception e) {
                    bioResult(false, String.valueOf(e.getMessage()));
                }
            });
        }

        @JavascriptInterface
        public void dial(final String phone) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                        startActivity(i);
                    } catch (Exception e) { }
                }
            });
        }

        @JavascriptInterface
        public void scheduleReminders(String json) { Reminders.save(getApplicationContext(), json); }

        @JavascriptInterface
        public void askNotifPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 4);
            });
        }

        @JavascriptInterface
        public void shareFile(String name, String mime, String b64) { fileIntent(name, mime, b64, true); }

        @JavascriptInterface
        public void openFile(String name, String mime, String b64) { fileIntent(name, mime, b64, false); }
    }

    private void bioResult(boolean ok, String msg) {
        web.evaluateJavascript("window.onBio&&window.onBio(" + ok + "," + JSONObject.quote(msg) + ")", null);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == 3 && pendingPerm != null) {
            if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED)
                pendingPerm.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            else pendingPerm.deny();
            pendingPerm = null;
        }
    }

    private void saveBytes(final String name, String mime, byte[] data, boolean backup) {
        pendingBytes = data;
        pendingMime = mime;
        pendingBackup = backup;
        runOnUiThread(() -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(pendingMime);
            i.putExtra(Intent.EXTRA_TITLE, name);
            startActivityForResult(i, 2);
        });
    }

    private void fileIntent(String name, String mime, String b64, boolean share) {
        try {
            byte[] data = Base64.decode(b64, Base64.DEFAULT);
            File dir = new File(getCacheDir(), "shared");
            dir.mkdirs();
            File f = new File(dir, name.replaceAll("[^A-Za-z0-9._-]", "_"));
            try (FileOutputStream o = new FileOutputStream(f)) { o.write(data); }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            final Intent i = new Intent(share ? Intent.ACTION_SEND : Intent.ACTION_VIEW);
            if (share) {
                i.setType(mime);
                i.putExtra(Intent.EXTRA_STREAM, uri);
                i.setClipData(ClipData.newRawUri(name, uri));
            } else {
                i.setDataAndType(uri, mime);
            }
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            final Intent go = share ? Intent.createChooser(i, "Partager") : i;
            go.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            runOnUiThread(() -> {
                try { startActivity(go); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "Aucune application pour ouvrir ce fichier", Toast.LENGTH_LONG).show(); }
            });
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Fichier impossible à préparer", Toast.LENGTH_LONG).show());
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return loader.shouldInterceptRequest(r.getUrl());
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                String sc = u.getScheme();
                if (sc == null || !(sc.equals("https") || sc.equals("http") || sc.equals("tel") || sc.equals("mailto"))) return true;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> {
                    boolean audio = false;
                    for (String r : request.getResources()) if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) audio = true;
                    if (!audio || !HOST.equals(request.getOrigin().getHost())) { request.deny(); return; }
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                    } else {
                        pendingPerm = request;
                        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 3);
                    }
                });
            }
            @Override
            public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                try { startActivityForResult(p.createIntent(), 1); }
                catch (Exception e) { picker = null; return false; }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/assets/index.html");
    }

    @Override
    protected void onActivityResult(int rq, int rs, Intent d) {
        if (rq == 1 && picker != null) {
            picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(rs, d));
            picker = null;
        } else if (rq == 2 && rs == RESULT_OK && d != null && d.getData() != null) {
            try (OutputStream o = getContentResolver().openOutputStream(d.getData())) {
                o.write(pendingBytes);
                web.evaluateJavascript(pendingBackup ? "window.onBackupSaved&&window.onBackupSaved()" : "toast(\"Fichier enregistré\")", null);
            } catch (Exception e) {
                Toast.makeText(this, "Échec de la sauvegarde", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
