package in.co.sagarfood.warehousemanagement;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.DataSetObserver;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import in.co.sagarfood.warehousemanagement.Models.OrderItem;
import in.co.sagarfood.warehousemanagement.Models.PickOrders;

public class CompletePick extends AppCompatActivity {
    TextView tvGateName, tvNoOfItems;
    RecyclerView rvData;
    SharedPreferences sharedPreferences;
    int pickOrderId,noOfItems;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_complete_pick);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        rvData = findViewById(R.id.rvItems);
        tvGateName = findViewById(R.id.tvGateName);
        tvNoOfItems = findViewById(R.id.tvNoOfItems);
        Intent i=getIntent();
        tvGateName.setText("GATE - "+i.getStringExtra("GateName"));
        tvNoOfItems.setText("Items - "+i.getIntExtra("NoOfItems",0)+" Items");
        pickOrderId = i.getIntExtra("PickOrderId",0);
        orderItems = new ArrayList<>();
        rvData.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SetOrderItems();
        rvData.setAdapter(adapter);

        GetItemsList();
    }
    List<OrderItem> orderItems;
    SetOrderItems adapter;
    public void GetItemsList(){
        ProgressDialog pd=new ProgressDialog(this);
        pd.setTitle("Please Wait");
        pd.setCancelable(false);
        pd.show();
        try{

            JSONObject object=new JSONObject();
            object.put("pickOrderId",pickOrderId);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    APIHelper.GET_ORDER_ITEMS,
                    object,
                    response -> {
                        try{
                            orderItems = new ArrayList<>();
                            pd.dismiss();
                            JSONObject jsonResponse = response.getJSONObject("d");

                            //System.out.println("\n\n"+jsonResponse.toString()+"\n\n");

                            if(jsonResponse.getBoolean("success")){
                                JSONArray arr = jsonResponse.getJSONArray("data");
                                for(int i=0;i<arr.length();i++){
                                    JSONObject obj=arr.getJSONObject(i);

                                    OrderItem oi = new OrderItem();
                                    oi.setPickItemId(obj.getInt("PickItemId"));
                                    oi.setProductId(obj.getInt("ProductId"));
                                    oi.setProductName(obj.getString("ProductName"));
                                    oi.setManufacturerId(obj.getInt("ManufacturerId"));
                                    oi.setManufacturerName(obj.getString("ManufacturerName"));
                                    oi.setQuantity(obj.getInt("Quantity"));
                                    oi.setAllocationId(obj.getInt("AllocationId"));
                                    oi.setSectionId(obj.getInt("SectionId"));
                                    oi.setSectionName(obj.getString("SectionName"));
                                    oi.setZoneId(obj.getInt("ZoneId"));
                                    oi.setZoneName(obj.getString("ZoneName"));
                                    oi.setCrrStatus(obj.getString("CrrStatus"));
                                    orderItems.add(oi);
                                }
                                //System.out.println(orderItems.size());
                                //SetOrderItems lvAdapter = new SetOrderItems(CompletePick.this,orderItems);
                                //lvData.setAdapter(lvAdapter);
                                adapter.notifyDataSetChanged();
                            }
                        }
                        catch (Exception ex){
                            Log.e("Super Dashboard", "Volley error: " + ex.getMessage());
                            Toast.makeText(CompletePick.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                    },
                    error -> {
                        Log.e("Super Dashboard", "Volley error: " + error.toString());
                        Toast.makeText(CompletePick.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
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
            pd.dismiss();
        }
    }
    public class SetOrderItems extends RecyclerView.Adapter<SetOrderItems.ViewHolder> {

        //List<OrderItem> list;
        Context context;
        public SetOrderItems() {
            /*this.list = list;*/
            context = CompletePick.this;
        }

        @Override
        public SetOrderItems.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.helper_pick_details, parent, false);
            return new SetOrderItems.ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(SetOrderItems.ViewHolder holder, int position) {
            OrderItem oi = orderItems.get(position);
            holder.txtProduct.setText(oi.getProductName());
            holder.txtLocation.setText("Zone: " + oi.getZoneName() + " | Section: " + oi.getSectionName());
            holder.txtQty.setText("Required: " + oi.getQuantity());
            //🔹 State handling (DON'T depend on button text)
            if ("DONE".equalsIgnoreCase(oi.crrStatus)) {
                holder.btnConfirm.setText("PICKUP DONE");
                holder.btnConfirm.setEnabled(false);
            } else {
                holder.btnConfirm.setText("CONFIRM PICK");
                holder.btnConfirm.setEnabled(true);
            }

            // 🔹 Click handling
            holder.btnConfirm.setOnClickListener(v -> {

                if (!"DONE".equalsIgnoreCase(oi.crrStatus)) {
                    ProgressDialog pd = new ProgressDialog(CompletePick.this);
                    pd.setTitle("Please Wait");
                    pd.setCancelable(false);
                    pd.show();
                    try {
                        JSONObject objData = new JSONObject();
                        //int pickOrderId, int pickItemId, int pickedBy,int pickedQty, int allocationId, int totalToBePicked
                        objData.put("pickOrderId", pickOrderId);
                        objData.put("pickItemId", oi.getPickItemId());
                        objData.put("pickedBy", sharedPreferences.getInt("userid", 0));
                        objData.put("pickedQty", oi.getQuantity());
                        objData.put("allocationId", oi.getAllocationId());
                        objData.put("totalToBePicked", noOfItems);
                        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                                Request.Method.POST,
                                APIHelper.MARK_AS_PICKED,
                                objData,
                                response -> {
                                    pd.dismiss();
                                    try {
                                        JSONObject jsonResponse = response.getJSONObject("d");
                                        if (jsonResponse.getBoolean("success")) {
                                            Toast.makeText(context, "Picked Successfully", Toast.LENGTH_SHORT).show();

                                            if (jsonResponse.getString("merssage").equalsIgnoreCase("All Done")) {
                                                Toast.makeText(context, "All Done", Toast.LENGTH_SHORT).show();
                                                finish();
                                            } else {
                                                oi.crrStatus = "DONE";
                                                notifyDataSetChanged();
                                            }

                                        } else {
                                            Toast.makeText(context, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                                        }
                                    } catch (Exception ex) {
                                        Log.e("CompletePick", "Volley error: " + ex.getMessage());
                                        Toast.makeText(CompletePick.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                                    }
                                },
                                error -> {
                                    Log.e("CompletePick", "Volley error: " + error.toString());
                                    Toast.makeText(CompletePick.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
                                    pd.dismiss();
                                }
                        ) {
                            @Override
                            public String getBodyContentType() {
                                return "application/json; charset=utf-8";
                            }
                        };
                        Volley.newRequestQueue(context).add(jsonObjectRequest);
                    } catch (Exception ex) {
                        Log.e("CompletePick", "Volley error: " + ex.getMessage());
                        Toast.makeText(CompletePick.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
                        pd.dismiss();
                    }
                } else {
                    Toast.makeText(context, "Already Done", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            return orderItems.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtProduct, txtLocation, txtQty;
            Button btnConfirm;
            public ViewHolder(View convertView) {
                super(convertView);
                txtProduct = convertView.findViewById(R.id.txtProduct);
                txtLocation = convertView.findViewById(R.id.txtLocation);
                txtQty = convertView.findViewById(R.id.txtQty);
                btnConfirm = convertView.findViewById(R.id.btnConfirm);
            }
        }
    }


//    public class SetOrderItems extends BaseAdapter {
//
//        private List<OrderItem> orderItems;
//        private LayoutInflater inflater;
//        private Context context;
//
//        public SetOrderItems(Context context, List<OrderItem> orderItems) {
//            this.context = context;
//            this.orderItems = orderItems;
//            this.inflater = LayoutInflater.from(context);
//        }
//
//        @Override
//        public int getCount() {
//            return orderItems == null ? 0 : orderItems.size();
//        }
//
//        @Override
//        public Object getItem(int position) {
//            return orderItems.get(position);
//        }
//
//        @Override
//        public long getItemId(int position) {
//            return position; // use actual ID if available
//        }
//
//        // 🔥 ViewHolder pattern (must for performance)
//        class ViewHolder {
//            TextView txtProduct, txtLocation, txtQty;
//            Button btnConfirm;
//            public ViewHolder(View convertView) {
//                txtProduct = convertView.findViewById(R.id.txtProduct);
//                txtLocation = convertView.findViewById(R.id.txtLocation);
//                txtQty = convertView.findViewById(R.id.txtQty);
//                btnConfirm = convertView.findViewById(R.id.btnConfirm);
//            }
//        }
//
//        @Override
//        public View getView(int position, View convertView, ViewGroup parent) {
//            View vv=inflater.inflate(R.layout.helper_pick_details,parent,false);
//            try {
//                ViewHolder holder;
//
////                if (convertView == null) {
////                    convertView = inflater.inflate(R.layout.helper_pick_details, parent, false);
////                    holder = new ViewHolder(convertView);
////                    convertView.setTag(holder);
////                } else {
////                    holder = (ViewHolder) convertView.getTag();
////                }
//                holder = new ViewHolder(vv);
//                //v.setTag(holder);
//
//
//                OrderItem oi = orderItems.get(position);
//
//                // 🔹 Bind data
//                holder.txtProduct.setText(oi.getProductName());
//                holder.txtLocation.setText("Zone: " + oi.getZoneName() + " | Section: " + oi.getSectionName());
//                holder.txtQty.setText("Required: " + oi.getQuantity());
//
//                // 🔹 State handling (DON'T depend on button text)
//                if ("DONE".equalsIgnoreCase(oi.crrStatus)) {
//                    holder.btnConfirm.setText("PICKUP DONE");
//                    holder.btnConfirm.setEnabled(false);
//                } else {
//                    holder.btnConfirm.setText("CONFIRM PICK");
//                    holder.btnConfirm.setEnabled(true);
//                }
//
//                // 🔹 Click handling
//                holder.btnConfirm.setOnClickListener(v -> {
//
//                    if (!"DONE".equalsIgnoreCase(oi.crrStatus)) {
//                        ProgressDialog pd = new ProgressDialog(CompletePick.this);
//                        pd.setTitle("Please Wait");
//                        pd.setCancelable(false);
//                        pd.show();
//                        try {
//                            JSONObject objData = new JSONObject();
//                            //int pickOrderId, int pickItemId, int pickedBy,int pickedQty, int allocationId, int totalToBePicked
//                            objData.put("pickOrderId", pickOrderId);
//                            objData.put("pickItemId", oi.getPickItemId());
//                            objData.put("pickedBy", sharedPreferences.getInt("userid", 0));
//                            objData.put("pickedQty", oi.getQuantity());
//                            objData.put("allocationId", oi.getAllocationId());
//                            objData.put("totalToBePicked", noOfItems);
//                            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
//                                    Request.Method.POST,
//                                    APIHelper.MARK_AS_PICKED,
//                                    objData,
//                                    response -> {
//                                        pd.dismiss();
//                                        try {
//                                            JSONObject jsonResponse = response.getJSONObject("d");
//                                            if (jsonResponse.getBoolean("success")) {
//                                                Toast.makeText(context, "Picked Successfully", Toast.LENGTH_SHORT).show();
//
//                                                if (jsonResponse.getString("merssage").equalsIgnoreCase("All Done")) {
//                                                    Toast.makeText(context, "All Done", Toast.LENGTH_SHORT).show();
//                                                    finish();
//                                                } else {
//                                                    oi.crrStatus = "DONE";
//                                                    notifyDataSetChanged();
//                                                }
//
//                                            } else {
//                                                Toast.makeText(context, "Something Went Wrong", Toast.LENGTH_SHORT).show();
//                                            }
//                                        } catch (Exception ex) {
//                                            Log.e("CompletePick", "Volley error: " + ex.getMessage());
//                                            Toast.makeText(CompletePick.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
//                                        }
//                                    },
//                                    error -> {
//                                        Log.e("CompletePick", "Volley error: " + error.toString());
//                                        Toast.makeText(CompletePick.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
//                                        pd.dismiss();
//                                    }
//                            ) {
//                                @Override
//                                public String getBodyContentType() {
//                                    return "application/json; charset=utf-8";
//                                }
//                            };
//                            Volley.newRequestQueue(context).add(jsonObjectRequest);
//                        } catch (Exception ex) {
//                            Log.e("CompletePick", "Volley error: " + ex.getMessage());
//                            Toast.makeText(CompletePick.this, "Fetch Failed!", Toast.LENGTH_SHORT).show();
//                            pd.dismiss();
//                        }
//                    } else {
//                        Toast.makeText(context, "Already Done", Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//            catch (Exception ex){
//                Log.e("CompletePick", "Volley error: " + ex.getMessage());
//                ex.printStackTrace();
//            }
//            return vv;
//        }
//
//        @Override
//        public boolean isEmpty() {
//            return orderItems == null || orderItems.isEmpty();
//        }
//
//        // 🔥 Optional: helper to update entire list
//        public void updateList(List<OrderItem> newList) {
//            this.orderItems.clear();
//            this.orderItems.addAll(newList);
//            notifyDataSetChanged();
//        }
//    }
}