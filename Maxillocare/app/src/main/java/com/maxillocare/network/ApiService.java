package com.maxillocare.network;

import com.maxillocare.models.*;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;

public interface ApiService {

    // Authentication
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @GET("api/auth/me")
    Call<User> getCurrentUser();

    // Patients
    @POST("api/patients")
    Call<Patient> createPatient(@Body Patient patient);

    @GET("api/patients")
    Call<List<Patient>> getAllPatients();

    @GET("api/patients/me")
    Call<Patient> getMyProfile();

    @GET("api/patients/{id}")
    Call<Patient> getPatient(@Path("id") int id);

    @PUT("api/patients/{id}")
    Call<Patient> updatePatient(@Path("id") int id, @Body Patient patient);

    @DELETE("api/patients/{id}")
    Call<Void> deletePatient(@Path("id") int id);

    // Appointments
    @POST("api/appointments")
    Call<Appointment> createAppointment(@Body Appointment appointment);

    @GET("api/appointments")
    Call<List<Appointment>> getAppointments();

    @GET("api/appointments/{id}")
    Call<Appointment> getAppointment(@Path("id") int id);

    @PUT("api/appointments/{id}")
    Call<Appointment> updateAppointment(@Path("id") int id, @Body Appointment appointment);

    @DELETE("api/appointments/{id}")
    Call<Void> deleteAppointment(@Path("id") int id);

    // Questionnaires
    @POST("api/questionnaire")
    Call<Questionnaire> createQuestionnaire(@Body Questionnaire questionnaire);

    @GET("api/questionnaire")
    Call<List<Questionnaire>> getQuestionnaires();

    @GET("api/questionnaire/{id}")
    Call<Questionnaire> getQuestionnaire(@Path("id") int id);

    @PUT("api/questionnaire/{id}")
    Call<Questionnaire> updateQuestionnaire(@Path("id") int id, @Body Questionnaire questionnaire);

    @DELETE("api/questionnaire/{id}")
    Call<Void> deleteQuestionnaire(@Path("id") int id);

    @POST("api/questionnaire/{id}/respond")
    Call<QuestionnaireResponse> submitResponse(@Path("id") int id, @Body QuestionnaireResponse response);

    @GET("api/questionnaire/responses/patient/{patient_id}")
    Call<List<QuestionnaireResponse>> getPatientResponses(@Path("patient_id") int patientId);

    @GET("api/questionnaire/responses/{response_id}")
    Call<QuestionnaireResponse> getResponse(@Path("response_id") int responseId);

    // Images
    @Multipart
    @POST("api/images/upload")
    Call<HealingImage> uploadImage(
            @Part MultipartBody.Part image,
            @Part("patient_id") RequestBody patientId
    );

    @GET("api/images/patient/{patient_id}")
    Call<List<HealingImage>> getPatientImages(@Path("patient_id") int patientId);

    @GET("api/images/{id}")
    Call<HealingImage> getImage(@Path("id") int id);

    @DELETE("api/images/{id}")
    Call<Void> deleteImage(@Path("id") int id);

    // AI Analysis
    @POST("api/ai-analysis/analyze/{image_id}")
    Call<AIAnalysisResult> analyzeImage(@Path("image_id") int imageId);

    @GET("api/ai-analysis/results/{image_id}")
    Call<AIAnalysisResult> getAnalysisResults(@Path("image_id") int imageId);

    @GET("api/ai-analysis/history/{patient_id}")
    Call<List<AIAnalysisResult>> getHealingHistory(@Path("patient_id") int patientId);

    // Messages
    @POST("api/messages")
    Call<Message> sendMessage(@Body Message message);

    @GET("api/messages/conversation/{patient_id}")
    Call<List<Message>> getConversation(@Path("patient_id") int patientId);

    @GET("api/messages/unread")
    Call<Integer> getUnreadCount();

    @PUT("api/messages/{message_id}/read")
    Call<Message> markAsRead(@Path("message_id") int messageId);

    @DELETE("api/messages/{message_id}")
    Call<Void> deleteMessage(@Path("message_id") int messageId);
}