package com.example.freshmarket.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Emulador: 10.0.2.2 = localhost del PC. Móvil físico: IP local del PC (ej. 192.168.1.X)
    private static final String BASE_URL = "http://10.0.2.2/freshmarket_api/";

    private static ApiService service;

    public static synchronized ApiService getService() {
        if (service == null) {
            service = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return service;
    }
}
