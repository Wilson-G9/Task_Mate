package com.example.taskmate.network;
import java.io.IOException;
import org.json.JSONObject;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseAuthApi {
    private static final String SUPABASE_URL = "https://avzjpimebqevaulgdrzp.supabase.co";
    private static final String ANON_KEY = "sb_publishable_hgDdnREhjq3bDfVXuUSW6g_TGOgZkD8";

    private final OkHttpClient client = new OkHttpClient();

    public interface Callback {
        void onSuccess(String accessToken, String userId);
        void onError(String msg);
    }

    public void signUp(String email, String password, Callback cb) {
        String url = SUPABASE_URL + "/auth/v1/signup";

        String json = "{\"email\":\""+email+"\",\"password\":\""+password+"\"}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

        Request req = new Request.Builder()
                .url(url)
                .addHeader("apikey", ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { cb.onError(e.getMessage()); }

            @Override public void onResponse(Call call, Response res) throws IOException {
                String s = res.body().string();
                if (!res.isSuccessful()) { cb.onError(s); return; }

                // signup có thể trả session hoặc không tuỳ cấu hình email confirm
                // Để đơn giản: đăng ký xong gọi login luôn ở UI
                cb.onSuccess(null, null);
            }
        });
    }

    public void login(String email, String password, Callback cb) {
        String url = SUPABASE_URL + "/auth/v1/token?grant_type=password";

        String json = "{\"email\":\""+email+"\",\"password\":\""+password+"\"}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

        Request req = new Request.Builder()
                .url(url)
                .addHeader("apikey", ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(req).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(Call call, IOException e) { cb.onError(e.getMessage()); }

            @Override public void onResponse(Call call, Response res) throws IOException {
                String s = res.body().string();
                if (!res.isSuccessful()) { cb.onError(s); return; }

                try {
                    JSONObject obj = new JSONObject(s);
                    String access = obj.getString("access_token");
                    String userId = obj.getJSONObject("user").getString("id");
                    cb.onSuccess(access, userId);
                } catch (Exception ex) {
                    cb.onError("Parse error: " + ex.getMessage());
                }
            }
        });
    }
}
