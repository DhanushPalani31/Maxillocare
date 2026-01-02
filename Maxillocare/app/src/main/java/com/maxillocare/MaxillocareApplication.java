package com.maxillocare;

import android.app.Application;
import com.maxillocare.network.RetrofitClient;

public class MaxillocareApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
    }
}