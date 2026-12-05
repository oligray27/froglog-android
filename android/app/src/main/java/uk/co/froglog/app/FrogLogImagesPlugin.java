package uk.co.froglog.app;

import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;

import androidx.core.content.FileProvider;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;

/**
 * Saves or shares images the site made in the page (Year in Review's Export For Socials, frontend ExportForSocials.jsx).
 * The WebView can't save a download or share a file itself, and @capacitor/share only shares files already on disk.
 * Both take { files: [{ name, data }] }, data being base64 JPEG.
 *
 * save() adds them to Download, where the gallery and Recent still show them, and resolves { saved }. It needs Android 10's MediaStore,
 * which asks for no permission; older Android rejects with "UNSUPPORTED", and the site shares instead.
 * share() saves them to the cache and opens the share sheet with them attached. Each call clears the last call's files.
 */
@CapacitorPlugin(name = "FrogLogImages")
public class FrogLogImagesPlugin extends Plugin {
    @PluginMethod
    public void save(PluginCall call) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            call.reject("Saving to the gallery needs Android 10", "UNSUPPORTED");
            return;
        }
        JSArray files = call.getArray("files");
        if (files == null || files.length() == 0) {
            call.reject("No images to save");
            return;
        }
        ContentResolver resolver = getContext().getContentResolver();
        // The Downloads collection, as the Images one can't write to Download
        Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        int saved = 0;
        String name = null;
        try {
            for (int i = 0; i < files.length(); i++) {
                JSONObject file = files.getJSONObject(i);
                name = file.optString("name");
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, file.getString("name"));
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                // Hidden from the gallery until it's written
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = resolver.insert(collection, values);
                if (uri == null) throw new IllegalStateException("The gallery refused the image");
                try (OutputStream stream = resolver.openOutputStream(uri)) {
                    if (stream == null) throw new IllegalStateException("Couldn't open the image");
                    stream.write(Base64.decode(file.getString("data"), Base64.DEFAULT));
                } catch (Exception e) {
                    resolver.delete(uri, null, null);
                    throw e;
                }
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
                saved++;
            }
        } catch (Throwable e) {
            // Throwable, so running out of memory reports back instead of closing the app; the message names the cause
            call.reject("Couldn't save " + name + ": " + e, (String) null, e instanceof Exception ? (Exception) e : null);
            return;
        }
        JSObject result = new JSObject();
        result.put("saved", saved);
        call.resolve(result);
    }

    @PluginMethod
    public void share(PluginCall call) {
        JSArray files = call.getArray("files");
        if (files == null || files.length() == 0) {
            call.reject("No images to share");
            return;
        }
        Context context = getContext();
        File dir = new File(context.getCacheDir(), "exports");
        File[] old = dir.listFiles();
        if (old != null) for (File f : old) f.delete();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            call.reject("Couldn't save the images");
            return;
        }

        ArrayList<Uri> uris = new ArrayList<>();
        try {
            for (int i = 0; i < files.length(); i++) {
                JSONObject file = files.getJSONObject(i);
                // Only a plain file name, so nothing can be written outside the folder
                String name = file.getString("name").replaceAll("[^A-Za-z0-9._-]", "_");
                File out = new File(dir, name.isEmpty() ? "image-" + i + ".jpg" : name);
                try (FileOutputStream stream = new FileOutputStream(out)) {
                    stream.write(Base64.decode(file.getString("data"), Base64.DEFAULT));
                }
                uris.add(FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", out));
            }
        } catch (Exception e) {
            call.reject("Couldn't save the images", e);
            return;
        }

        Intent send = new Intent(uris.size() == 1 ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
        send.setType("image/jpeg");
        if (uris.size() == 1) send.putExtra(Intent.EXTRA_STREAM, uris.get(0));
        else send.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        // The chooser passes read access on through the ClipData
        ClipData clip = ClipData.newRawUri(null, uris.get(0));
        for (int i = 1; i < uris.size(); i++) clip.addItem(new ClipData.Item(uris.get(i)));
        send.setClipData(clip);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        getActivity().startActivity(Intent.createChooser(send, null));
        call.resolve();
    }
}
