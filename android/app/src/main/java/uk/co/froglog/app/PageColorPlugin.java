package uk.co.froglog.app;

import android.graphics.Color;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Gives the WebView the page's own background colour.
 *
 * It is white by default, and shows wherever a fast scroll gets ahead of the drawing.
 */
@CapacitorPlugin(name = "PageColor")
public class PageColorPlugin extends Plugin {
    @PluginMethod
    public void set(PluginCall call) {
        int color = Color.rgb(call.getInt("red", 0), call.getInt("green", 0), call.getInt("blue", 0));
        getBridge().executeOnMainThread(() -> {
            getBridge().getWebView().setBackgroundColor(color);
            call.resolve();
        });
    }
}
