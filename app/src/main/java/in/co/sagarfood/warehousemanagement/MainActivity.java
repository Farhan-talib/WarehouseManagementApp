package in.co.sagarfood.warehousemanagement;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    EditText txtLoginId, txtPassword;
    Button btnLogin;
    private SharedPreferences sharedPreferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
//        EdgeToEdge.enable(this);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        // ✅ Check if user is already logged in
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            // Auto-login
            String savedUsername = sharedPreferences.getString("loginid", null);
            String savedPassword = sharedPreferences.getString("password", null);

            if (sharedPreferences.getBoolean("isLoggedIn", false) && savedUsername != null && savedPassword != null) {
                loginUser(savedUsername,savedPassword);
            }
        }

        txtLoginId = findViewById(R.id.txtLoginId);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String loginId = txtLoginId.getText().toString().trim();
                String password = txtPassword.getText().toString().trim();

                if(loginId.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Enter login ID and password",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                loginUser(loginId, password);
            }
        });
    }
    private void loginUser(String loginId, String password) {

        // Here you will call your ASP.NET WebMethod
        Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show();

        // Example call (you will replace with actual API call)

        ProgressDialog pd=new ProgressDialog(this);
        pd.setTitle("Please Wait");
        pd.setCancelable(false);
        pd.show();
        try {


            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("loginid", loginId);
            jsonRequest.put("password", password);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    APIHelper.LOGIN_URL,
                    jsonRequest,
                    response -> {
                        try {
                            JSONObject jsonResponse = response.getJSONObject("d"); // .asmx returns { "d": { ... } }

                            boolean valid = jsonResponse.getBoolean("valid");
                            if (valid) {
                                SQLHelper.UserInfo user = new SQLHelper.UserInfo();
                                user.setValid(valid);
                                user.setUserid(jsonResponse.getInt("userid"));
                                user.setUsername(jsonResponse.getString("username"));
                                user.setPassword(jsonResponse.getString("password"));
                                user.setLoginId(jsonResponse.getString("loginid"));
                                user.setRole(jsonResponse.getString("role"));
                                user.setIsActive(jsonResponse.getString("isActive"));
                                user.setAssignedGate(jsonResponse.getString("assignedGate"));
                                user.setAssignedGateId(jsonResponse.getInt("assignedGateId"));

                                //System.out.println(response.toString());

                                if(user.getUserid()==0 || (!user.getRole().toUpperCase().equals("PICKER") && !user.getRole().toUpperCase().equals("SUPERVISOR")&& !user.getRole().equals("ADMIN"))){
                                    throw new Exception(user.getIsActive());
                                }

                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putBoolean("isLoggedIn", true);
                                editor.putInt("userid", user.getUserid());
                                editor.putString("username", user.getUsername());
                                editor.putString("username", user.getUsername());
                                editor.putString("password", user.getPassword());
                                editor.putString("loginid", user.getLoginId());
                                editor.putString("assignedGate", user.getAssignedGate());
                                editor.putInt("assignedGateId", user.getAssignedGateId());
                                editor.apply();

//                                if(user.getRole().equals("PICKER")) {
//                                    Intent i = new Intent(MainActivity.this, PickerDashboard.class);
//                                    finishAffinity();
//                                    startActivity(i);
//                                } else if(user.getRole().equals("SUPERVISOR")){
//                                    Intent i = new Intent(MainActivity.this, SupervisorDashboard.class);
//                                    finishAffinity();
//                                    startActivity(i);
//                                } else if(user.getRole().equals("ADMIN")){
//                                    Intent i = new Intent(MainActivity.this, AdminDashboard.class);
//                                    finishAffinity();
//                                    startActivity(i);
//                                }

                                Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(MainActivity.this, "Invalid login credentials!", Toast.LENGTH_SHORT).show();
                            }
                            pd.dismiss();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Response parsing failed!", Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                        catch (Exception ex){
                            ex.printStackTrace();
                            Toast.makeText(MainActivity.this, ex.getMessage(), Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                    },
                    error -> {
                        Log.e("Login", "Volley error: " + error.toString());
                        Toast.makeText(MainActivity.this, "Login failed!", Toast.LENGTH_SHORT).show();
                        pd.dismiss();
                    }
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }
            };

            // Add to request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);
        }
        catch (JSONException ex){
            ex.printStackTrace();
            Toast.makeText(MainActivity.this, "Error parsing response!", Toast.LENGTH_SHORT).show();
            pd.dismiss();
        }
        catch (Exception ex){
            ex.printStackTrace();
            Toast.makeText(MainActivity.this, "Error parsing response!", Toast.LENGTH_SHORT).show();
            pd.dismiss();
        }


    }
}