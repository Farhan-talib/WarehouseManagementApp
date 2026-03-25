package in.co.sagarfood.warehousemanagement;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.DataSetObserver;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import in.co.sagarfood.warehousemanagement.Models.PickOrders;

public class PickerDashboard extends AppCompatActivity {
    SharedPreferences sharedPreferences;
    ListView lvActiveOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_picker_dashboard);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
        lvActiveOrders = findViewById(R.id.listTasks);
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        GetActiveOrders();
    }
    public void DoLogout(View v){
        //sharedPreferences = getSharedPreferences("YourPrefName", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();  // This removes all data
        editor.apply();  // Or editor.commit();

        Intent intent = new Intent(PickerDashboard.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    public void GetActiveOrders(){
        ProgressDialog pd=new ProgressDialog(this);
        pd.setTitle("Please Wait");
        pd.setCancelable(false);
        pd.show();
        try{

            JSONObject object=new JSONObject();
            object.put("callerId",sharedPreferences.getInt("userid",0));
            object.put("callerType","PICKER");

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    APIHelper.GET_ACTIVE_ORDERS,
                    object,
                    response -> {
                        try{
                            List<PickOrders> activeOrders = new ArrayList<>();
                            pd.dismiss();
                            JSONObject jsonResponse = response.getJSONObject("d");
                            if(jsonResponse.getBoolean("success")){
                                JSONArray arr = jsonResponse.getJSONArray("data");
                                for(int i=0;i<arr.length();i++){
                                    JSONObject obj=arr.getJSONObject(i);

                                    PickOrders po = new PickOrders();
                                    po.setPickOrderId(obj.getInt("PickOrderId"));
                                    po.setGateId(obj.getInt("GateId"));
                                    po.setGateName(obj.getString("GateName"));
                                    po.setPickerId(obj.getInt("PickerId"));
                                    po.setPickerName(obj.getString("PickerName"));
                                    po.setDateCreated(obj.getString("DateCreated"));
                                    po.setNoOfItems(obj.getInt("noOfItems"));
                                    po.setTotalPicked(obj.getInt("totalPicked"));
                                    activeOrders.add(po);
                                }
                                lvActiveOrders.setAdapter(new PickerDashboard.SetActiveOrders(activeOrders));
                            }
                        }
                        catch (Exception ex){
                            Log.e("Picker Dashboard", "Volley error: " + ex.getMessage());
                            Toast.makeText(PickerDashboard.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                    },
                    error -> {
                        Log.e("Picker Dashboard", "Volley error: " + error.toString());
                        Toast.makeText(PickerDashboard.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
                        pd.dismiss();
                    }
            ){
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }
            };
            Volley.newRequestQueue(this).add(jsonObjectRequest);
        }
        catch (Exception ex){
            Log.e("Picker Dashboard", "Volley error: " + ex.getMessage());
            Toast.makeText(PickerDashboard.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
            pd.dismiss();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        GetActiveOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        GetActiveOrders();
    }

    public class SetActiveOrders implements ListAdapter {
        List<PickOrders> activeOrders;

        public SetActiveOrders(List<PickOrders> activeOrders) {
            this.activeOrders = activeOrders;
        }

        @Override
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override
        public boolean isEnabled(int i) {
            return false;
        }

        @Override
        public int getCount() {
            return activeOrders.size();
        }

        @Override
        public Object getItem(int i) {
            return null;
        }

        @Override
        public long getItemId(int i) {
            return 0;
        }

        @Override
        public int getItemViewType(int i) {
            return 0;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            View v = getLayoutInflater().inflate(R.layout.helper_active_orders,null);
            PickOrders po = activeOrders.get(i);
            TextView tvNoOfItems = v.findViewById(R.id.tvNoOfItems);
            TextView tvCreatedOn = v.findViewById(R.id.tvCreatedOn);
            TextView tvGateName = v.findViewById(R.id.tvGateName);
            TextView tvPicker = v.findViewById(R.id.tvPicker);
            TextView tvStatus = v.findViewById(R.id.tvStatus);

            tvNoOfItems.setText(po.getNoOfItems()+"");
            tvCreatedOn.setText(po.getDateCreated().split(" ")[0]);
            tvGateName.setText(po.getGateName());
            tvPicker.setText(po.getPickerName());
            tvStatus.setText(po.getTotalPicked()+"/"+po.getNoOfItems());

            Button btn = v.findViewById(R.id.btnViewItems);
            btn.setOnClickListener(new View.OnClickListener(){
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(PickerDashboard.this,CompletePick.class);
                    intent.putExtra("PickOrderId",po.getPickOrderId());
                    intent.putExtra("GateId",po.getGateId());
                    intent.putExtra("GateName",po.getGateName());
                    intent.putExtra("PickerId",po.getPickerId());
                    intent.putExtra("PickerName",po.getPickerName());
                    intent.putExtra("DateCreated",po.getDateCreated());
                    intent.putExtra("NoOfItems",po.getNoOfItems());
                    startActivity(intent);
                }
            });

            return v;
        }

        @Override
        public int getViewTypeCount() {
            return 1;
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public void registerDataSetObserver(DataSetObserver dataSetObserver) {

        }

        @Override
        public void unregisterDataSetObserver(DataSetObserver dataSetObserver) {

        }
    }
}