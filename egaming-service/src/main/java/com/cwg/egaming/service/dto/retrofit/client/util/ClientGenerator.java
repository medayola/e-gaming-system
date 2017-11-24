package com.cwg.egaming.service.dto.retrofit.client.util;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import org.apache.commons.codec.binary.Base64;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : May 13, 2016 11:35 AM
 */
public class ClientGenerator {

    private static OkHttpClient.Builder httpClient = new OkHttpClient.Builder();


    private static  HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();

    private static Retrofit.Builder tokenBuilder =
            new Retrofit.Builder()
                  /*  .baseUrl(TOKEN_API_BASE_URL)*/
                    .addConverterFactory(JacksonConverterFactory.create());

    private static Retrofit.Builder builder =
            new Retrofit.Builder()
                    /*.baseUrl(API_BASE_URL)*/
                    .addConverterFactory(JacksonConverterFactory.create());


    public static <S> S createService(Class<S> serviceClass, String baseUrl) {
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.interceptors().add(loggingInterceptor);
        return createService(serviceClass, null ,baseUrl);
    }

    public static <S> S createService(Class<S> serviceClass, String username, String password, String baseUrl) {
        if (username != null && password != null) {
            String credentials = username + ":" + password;
            //    Base64.encodeBase64("Test".getBytes());
            Base64 base64 = new Base64();
            final String basic =
                    "Basic " + base64.encodeToString(credentials.getBytes());



            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();

                    Request.Builder requestBuilder = original.newBuilder()
                            .header("Authorization", basic)
                            .header("Accept", "application/json")
                            .method(original.method(), original.body());

                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });
        }

        tokenBuilder.baseUrl(baseUrl);
     /*   loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.interceptors().add(loggingInterceptor);*/

        OkHttpClient client = httpClient.readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS).build();

        Retrofit retrofit = tokenBuilder.client(client).build();
        return retrofit.create(serviceClass);
    }


    public static <S> S createService(Class<S> serviceClass, final String authToken, String baseUrl) {
        if (authToken != null) {
            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();

                    // Request customization: add request headers
                    Request.Builder requestBuilder = original.newBuilder()
                            .header("Authorization", "Bearer "+authToken)
                            .method(original.method(), original.body());

                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });
        }else{

            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();

                    // Request customization: add request headers
                    Request.Builder requestBuilder = original.newBuilder()
                            .header("Accept", "application/json")
                            .method(original.method(), original.body());

                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });

        }

        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.interceptors().add(loggingInterceptor);

        //sets the base url based on the called from service
        builder.baseUrl(baseUrl);

        //OkHttpClient client = httpClient.build();
        //increased the timeout to 60 seconds
        OkHttpClient client = httpClient.readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS).build();

        Retrofit retrofit = builder.client(client).build();
        return retrofit.create(serviceClass);
    }

}
