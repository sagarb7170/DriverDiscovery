package com.example.driverdiscovery;

import android.content.Context;
import android.net.Uri;
import android.os.AsyncTask;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import java.io.File;
import java.util.Map;

public class CloudinaryHelper {

    public interface OnImageUploadListener {
        void onSuccess(String imageUrl);
        void onError(String error);
    }

    private static Cloudinary cloudinary;

    // Initialize Cloudinary with ONLY cloud_name (safe for client)
    public static void init(Context context) {
        if (cloudinary == null) {
            cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", "dfg5wsgoy"   // ✅ Replace
            ));
        }
    }

    public static void uploadImage(Context context, Uri imageUri, String publicId,
                                   OnImageUploadListener listener) {
        init(context);

        new AsyncTask<Void, Void, String>() {
            private String errorMsg;

            @Override
            protected String doInBackground(Void... voids) {
                try {
                    File file = new File(FileUtils.getPath(context, imageUri));

                    // Use unsigned upload preset
                    Map uploadResult = cloudinary.uploader().unsignedUpload(
                            file,
                            "driverImages", // ✅ your unsigned preset name
                            ObjectUtils.asMap(
                                    "public_id", publicId,
                                    "resource_type", "image"
                            )
                    );

                    return (String) uploadResult.get("secure_url");
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String imageUrl) {
                if (imageUrl != null) {
                    listener.onSuccess(imageUrl);
                } else {
                    listener.onError(errorMsg);
                }
            }
        }.execute();
    }
}
