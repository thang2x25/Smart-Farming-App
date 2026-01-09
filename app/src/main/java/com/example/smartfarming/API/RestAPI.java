package com.example.smartfarming.API;

import com.example.smartfarming.Model.s.ApiResponse;
import com.example.smartfarming.Model.s.Gmail;
import com.example.smartfarming.Model.s.SendOtpRequest;
import com.example.smartfarming.Model.s.StatusUserCheck;
import com.example.smartfarming.Model.s.User;
import com.example.smartfarming.Model.s.VerifyOtpRequest;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface RestAPI {
    @POST("createRole")
    Call<User> createRole(@Body Map<String, String> body);

    @POST("deleteUser")
    Call<User> deleteUser(@Body Map<String, String> body);

    @POST("statusUser")
    Call<User> statusUser(@Body Map<String, String> body);

    @GET("getUsers")
    Call<User> getUsers(@Body Map<String, String> body);
    @POST("api/send-reset-otp")
    Call<ApiResponse> sendOtp(@Body SendOtpRequest request);

    @POST("api/verify-otp-reset-password")
    Call<ApiResponse> verifyOtpAndResetPassword(@Body VerifyOtpRequest request);

    @POST("api/send-warning-gmail")
    Call<ApiResponse> sendWarningMail(@Body Gmail request);

    @POST("checkRole")
    Call<ApiResponse> checkRoleThreshold(@Body StatusUserCheck request);
    @GET("health")
    Call<ApiResponse> healthCheck();
}
