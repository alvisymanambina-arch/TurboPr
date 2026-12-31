package mg.turbobot.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.util.Locale;
import java.lang.ref.WeakReference;

public class TurboWebActivity extends Activity {
    public static final String HOME_URL = "https://app.turboabonnes.com/tasks";
    private static final String HOST = "turboabonnes.com";
    private static final String SNAP_JS = "(function(){if(window.__tbSnap){return;}var CL='button,a,[role=button],[role=link],[onclick],input,select,textarea,summary,label';function inl(d){return d.indexOf('inline')===0||d==='contents';}function norm(s){return (s||'').replace(/\\s+/g,' ').trim();}function rel(e,top){if(top===e||e.contains(top)||top.contains(e))return true;var ca=e.closest?e.closest(CL):null;if(ca&&ca.contains(top))return true;var cs=getComputedStyle(top);if(parseFloat(cs.opacity)===0)return true;var lb=top.closest?top.closest('label'):null;if(lb&&lb.contains(e))return true;var pe=top.parentElement;if(pe&&pe.contains(e)&&top.tagName==='INPUT')return true;return false;}function vis(e,r){var vw=innerWidth,vh=innerHeight;if(r.right<=0||r.bottom<=0||r.left>=vw||r.top>=vh||r.width<1||r.height<1)return null;var l=Math.max(0,r.left),t=Math.max(0,r.top),rr=Math.min(vw,r.right),b=Math.min(vh,r.bottom);var cx=Math.min(Math.max((l+rr)/2,1),vw-1),cy=Math.min(Math.max((t+b)/2,1),vh-1);var top=document.elementFromPoint(cx,cy);if(!top||!rel(e,top))return null;return [l,t,rr,b];}function hasTxt(e){var t=e.textContent;return !!t&&t.trim().length>0;}function block(e){var kids=e.children;for(var i=0;i<kids.length;i++){var k=kids[i];var tg=k.tagName;if(tg==='SCRIPT'||tg==='STYLE'||tg==='svg'||tg==='SVG'||tg==='IMG'||tg==='BR')continue;if(k.matches&&k.matches('button,[role=button],input,select,textarea')){if(k.tagName==='INPUT'&&(k.type==='file'||(e.tagName==='LABEL'&&(getComputedStyle(k).display==='none'||parseFloat(getComputedStyle(k).opacity)===0))))continue;return false;}if(!hasTxt(k))continue;var d=getComputedStyle(k).display;if(!inl(d))return false;if(!block(k))return false;}return true;}function walk(e,out,n){if(out.length>=400||n.c>6000)return;n.c++;var cs=getComputedStyle(e);if(cs.display==='none'||cs.visibility==='hidden'||parseFloat(cs.opacity)===0)return;var tg=e.tagName;if(tg==='SCRIPT'||tg==='STYLE'||tg==='NOSCRIPT'||tg==='svg'||tg==='SVG'||tg==='IMG'||tg==='CANVAS'||tg==='VIDEO')return;var r=e.getBoundingClientRect();var txt=hasTxt(e);if(txt&&block(e)){var v=vis(e,r);if(v){var s=norm(e.textContent);if(s.length>300)s=s.slice(0,300);var c=(e.closest&&e.closest(CL))?1:(cs.cursor==='pointer'?1:0);out.push([s,v[0],v[1],v[2],v[3],c]);}return;}if(!txt&&e.matches&&e.matches(CL)&&(tg!=='LABEL')&&r.width<=innerWidth*0.5&&r.height<=innerHeight*0.25){var v2=vis(e,r);if(v2){var al=norm(e.getAttribute('aria-label')||e.getAttribute('title')||'');out.push([al,v2[0],v2[1],v2[2],v2[3],1|((tg==='INPUT'||tg==='TEXTAREA')?2:0)]);}return;}if(tg==='INPUT'||tg==='TEXTAREA'){var v3=vis(e,r);if(v3){out.push([norm(e.value||e.placeholder||''),v3[0],v3[1],v3[2],v3[3],3]);}return;}var kids=e.children;for(var i=0;i<kids.length;i++)walk(kids[i],out,n);}function fbAdd(out){try{var re=/ajout[a-z]* une capture/i;var hs=false;for(var i=0;i<out.length;i++){if(re.test(out[i][0]))return;if(/envoyer pour v/i.test(out[i][0]))hs=true;}if(!hs)return;var w=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT,null);var nd;var g=0;while((nd=w.nextNode())&&g<4000){g++;var tv=nd.nodeValue||'';if(!re.test(tv))continue;var p=nd.parentElement;if(!p)continue;var pc=getComputedStyle(p);if(pc.display==='none'||pc.visibility==='hidden'||parseFloat(pc.opacity)===0)continue;var rg=document.createRange();rg.selectNodeContents(nd);var rr2=rg.getBoundingClientRect();var q=vis(p,rr2);if(q){out.push([norm(tv),q[0],q[1],q[2],q[3],1]);return;}}}catch(x){}}window.__tbSnap=function(){try{if(document.hidden||!document.body)return;var out=[];walk(document.body,out,{c:0});fbAdd(out);TB.snap(JSON.stringify({dpr:window.devicePixelRatio||1,w:innerWidth,h:innerHeight,u:location.href,i:out}));}catch(x){}};setInterval(window.__tbSnap,300);window.__tbSnap();})();";
    private static volatile WeakReference<TurboWebActivity> cur = new WeakReference<>(null);
    private static volatile boolean resumed;
    private ValueCallback<Uri[]> fileCb;
    private volatile int originX;
    private volatile int originY;
    private volatile long snapAt;
    private volatile String snapJson = "";
    private WebView web;

    public static TurboWebActivity current() {
        return cur.get();
    }

    public static boolean isResumed() {
        return resumed && current() != null;
    }

    public String snapshotJson() {
        String j = this.snapJson;
        if (j == null || j.isEmpty() || SystemClock.uptimeMillis() - this.snapAt > 4000) {
            return null;
        }
        return j;
    }

    public int originX() {
        return this.originX;
    }

    public int originY() {
        return this.originY;
    }

    public static void requestSnap() {
        TurboWebActivity a = current();
        if (a == null || a.web == null) {
            return;
        }
        a.web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    a.web.evaluateJavascript("window.__tbSnap&&window.__tbSnap()", null);
                } catch (Throwable th) {
                }
            }
        });
    }

    public static boolean jsClickAt(float px, float py) {
        TurboWebActivity a = current();
        if (a == null || a.web == null) {
            return false;
        }
        float d = a.getResources().getDisplayMetrics().density;
        final float x = (px - a.originX) / d;
        final float y = (py - a.originY) / d;
        a.web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    a.web.evaluateJavascript("(function(){var e=document.elementFromPoint(" + x + "," + y + ");if(e){var c=e.closest&&e.closest('button,a,[role=button],[onclick]');(c||e).click();}})()", null);
                } catch (Throwable th) {
                }
            }
        });
        return true;
    }

    public static void openTasks() {
        TurboWebActivity a = current();
        if (a == null || a.web == null) {
            return;
        }
        a.web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    a.web.loadUrl(TurboWebActivity.HOME_URL);
                } catch (Throwable th) {
                }
            }
        });
    }

    public static void reload() {
        TurboWebActivity a = current();
        if (a == null || a.web == null) {
            return;
        }
        a.web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    a.web.reload();
                } catch (Throwable th) {
                }
            }
        });
    }

    public static String currentUrl() {
        TurboWebActivity a = current();
        if (a != null) {
            try {
                return a.web == null ? "" : String.valueOf(a.web.getUrl());
            } catch (Throwable th) {
                return "";
            }
        }
        return "";
    }

    public static boolean isOnTasksPage() {
        TurboWebActivity a = current();
        if (a == null || a.web == null) {
            return false;
        }
        try {
            Uri uri = Uri.parse(a.web.getUrl());
            String host = uri.getHost();
            String path = uri.getPath();
            return "https".equalsIgnoreCase(uri.getScheme())
                    && "app.turboabonnes.com".equalsIgnoreCase(host)
                    && ("/tasks".equals(path) || (path != null && path.startsWith("/tasks/")));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private final class Bridge {
        private Bridge() {
        }

        @JavascriptInterface
        public void snap(String json) {
            TurboWebActivity.this.snapJson = json;
            TurboWebActivity.this.snapAt = SystemClock.uptimeMillis();
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(128);
        FrameLayout root = new FrameLayout(this);
        this.web = new WebView(this);
        root.addView(this.web, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        WebSettings ws = this.web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setSupportZoom(false);
        ws.setBuiltInZoomControls(false);
        ws.setDisplayZoomControls(false);
        ws.setLoadWithOverviewMode(false);
        ws.setUseWideViewPort(false);
        ws.setTextZoom(100);
        ws.setMediaPlaybackRequiresUserGesture(true);
        ws.setSupportMultipleWindows(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);
        try {
            String ua = ws.getUserAgentString();
            if (ua != null) {
                ws.setUserAgentString(ua.replace("; wv)", ")").replace("Version/4.0 ", ""));
            }
        } catch (Throwable th) {
        }
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            cm.setAcceptThirdPartyCookies(this.web, true);
        } catch (Throwable th2) {
        }
        this.web.addJavascriptInterface(new Bridge(), "TB");
        this.web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return TurboWebActivity.this.route(r.getUrl() == null ? "" : r.getUrl().toString());
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                try {
                    v.evaluateJavascript(TurboWebActivity.SNAP_JS, null);
                } catch (Throwable th3) {
                }
                try {
                    CookieManager.getInstance().flush();
                } catch (Throwable th4) {
                }
            }

            @Override
            public void onPageStarted(WebView v, String url, Bitmap f) {
                TurboWebActivity.this.snapAt = 0L;
            }
        });
        this.web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, WebChromeClient.FileChooserParams p) {
                Intent in;
                if (TurboWebActivity.this.fileCb != null) {
                    try {
                        TurboWebActivity.this.fileCb.onReceiveValue(null);
                    } catch (Throwable th3) {
                    }
                }
                TurboWebActivity.this.fileCb = cb;
                try {
                    try {
                        in = p.createIntent();
                    } catch (Throwable th4) {
                        Intent in2 = new Intent("android.intent.action.GET_CONTENT");
                        in2.addCategory("android.intent.category.OPENABLE");
                        in2.setType("image/*");
                        in = in2;
                    }
                    TurboWebActivity.this.startActivityForResult(in, 4711);
                    return true;
                } catch (Throwable th5) {
                    try {
                        TurboWebActivity.this.fileCb.onReceiveValue(null);
                    } catch (Throwable th6) {
                    }
                    TurboWebActivity.this.fileCb = null;
                    return false;
                }
            }

            @Override
            public boolean onCreateWindow(WebView v, boolean dialog, boolean gesture, Message msg) {
                WebView tmp = new WebView(TurboWebActivity.this);
                tmp.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r) {
                        TurboWebActivity.this.route(r.getUrl() == null ? "" : r.getUrl().toString());
                        try {
                            w.destroy();
                            return true;
                        } catch (Throwable th3) {
                            return true;
                        }
                    }

                    @Override
                    public void onPageStarted(WebView w, String url, Bitmap f) {
                        if (url != null && !url.equals("about:blank")) {
                            TurboWebActivity.this.route(url);
                            try {
                                w.stopLoading();
                                w.destroy();
                            } catch (Throwable th3) {
                            }
                        }
                    }
                });
                try {
                    WebView.WebViewTransport t = (WebView.WebViewTransport) msg.obj;
                    t.setWebView(tmp);
                    msg.sendToTarget();
                    return true;
                } catch (Throwable th3) {
                    return false;
                }
            }
        });
        View decor = getWindow().getDecorView();
        decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                TurboWebActivity.this.updateOrigin();
            }
        });
        Intent in = getIntent();
        String start = (in == null || in.getData() == null) ? HOME_URL : in.getData().toString();
        this.web.loadUrl(start);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 4711) {
            ValueCallback<Uri[]> cb = this.fileCb;
            this.fileCb = null;
            if (cb != null) {
                Uri[] r = null;
                r = WebChromeClient.FileChooserParams.parseResult(res, data);
                try {
                    cb.onReceiveValue(r);
                    return;
                } catch (Throwable th) {
                    return;
                }
            }
            return;
        }
        super.onActivityResult(req, res, data);
    }

    public void updateOrigin() {
        try {
            int[] loc = new int[2];
            this.web.getLocationOnScreen(loc);
            this.originX = loc[0];
            this.originY = loc[1];
        } catch (Throwable th) {
        }
    }

    public boolean route(String url) {
        if (url == null || url.isEmpty()) {
            return true;
        }
        try {
            Uri u = Uri.parse(url);
            String app = "";
            String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            if (((!scheme.equals("http") && !scheme.equals("https")) || (!host.equals(HOST) && !host.endsWith(".turboabonnes.com"))) && !scheme.equals("about") && !scheme.equals("data") && !scheme.equals("blob") && !scheme.equals("javascript")) {
                Intent i = scheme.equals("intent")
                        ? Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                        : new Intent("android.intent.action.VIEW", u);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (host.equals("x.com") || host.endsWith(".x.com") || host.equals("twitter.com") || host.endsWith(".twitter.com")) {
                    app = "com.twitter.android";
                } else if (host.equals("facebook.com") || host.endsWith(".facebook.com") || host.equals("fb.com") || host.endsWith(".fb.com")) {
                    app = "com.facebook.katana";
                }
                if (!app.isEmpty() && !scheme.equals("intent")) {
                    try {
                        getPackageManager().getPackageInfo(app, 0);
                        Intent j = new Intent(i);
                        j.setPackage(app);
                        startActivity(j);
                        return true;
                    } catch (Throwable th) {
                    }
                }
                startActivity(i);
                return true;
            }
            return false;
        } catch (ActivityNotFoundException e) {
            return false;
        } catch (Throwable th2) {
            return false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cur = new WeakReference<>(this);
        resumed = true;
        try {
            this.web.onResume();
        } catch (Throwable th) {
        }
        updateOrigin();
    }

    @Override
    protected void onPause() {
        resumed = false;
        try {
            CookieManager.getInstance().flush();
        } catch (Throwable th) {
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (current() == this) {
            cur = new WeakReference<>(null);
            resumed = false;
        }
        try {
            this.web.removeJavascriptInterface("TB");
            this.web.destroy();
        } catch (Throwable th) {
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (this.web == null || !this.web.canGoBack()) {
            super.onBackPressed();
        } else {
            this.web.goBack();
        }
    }
}
