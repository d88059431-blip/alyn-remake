package ro.alynsampmobile.game;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class DreamRPResourceInstaller {
    private static final String TAG = "DreamRPInstaller";
    private static final String ASSET_ROOT = "dreamrp-map";

    private DreamRPResourceInstaller() {}

    public static boolean install(Context context, String gameDir) {
        try {
            File root = new File(gameDir);
            if (!root.exists() && !root.mkdirs()) {
                throw new IOException("Cannot create game directory");
            }

            copyTree(context.getAssets(), ASSET_ROOT, root);
            Log.i(TAG, "Dream RP map resources installed.");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Dream RP installation failed", e);
            return false;
        }
    }

    private static void copyTree(AssetManager assets, String assetPath, File destination)
            throws IOException {
        String[] children = assets.list(assetPath);

        if (children != null && children.length > 0) {
            if (!destination.exists() && !destination.mkdirs()) {
                throw new IOException("Cannot create directory: " + destination);
            }

            for (String child : children) {
                copyTree(assets, assetPath + "/" + child,
                        new File(destination, child));
            }
        } else {
            copyFile(assets, assetPath, destination);
        }
    }

    private static void copyFile(AssetManager assets, String assetPath, File destination)
            throws IOException {
        try (InputStream input = assets.open(assetPath)) {
            long expectedSize = input.available();

            if (destination.isFile() && destination.length() == expectedSize) {
                return;
            }

            File parent = destination.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Cannot create directory: " + parent);
            }

            File temp = new File(destination.getAbsolutePath() + ".dreamrp.tmp");

            try (FileOutputStream output = new FileOutputStream(temp)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
                output.flush();
            }

            if (destination.exists() && !destination.delete()) {
                temp.delete();
                throw new IOException("Cannot replace: " + destination);
            }

            if (!temp.renameTo(destination)) {
                temp.delete();
                throw new IOException("Cannot finalize: " + destination);
            }
        }
    }
}
