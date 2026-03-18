package in.co.sagarfood.warehousemanagement;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import in.co.sagarfood.warehousemanagement.Models.*;
public class UploadBillSummary extends AppCompatActivity {
    AutoCompleteTextView spManufacturer, spProduct;
    EditText txtQty;
    RecyclerView recyclerItems;
    Spinner spGate, spPicker;
    Button btnAdd, btnUploadExcel, btnSend;
    List<OrderItem> itemList;
    List<String> manuNames;
    List<String> filteredProducts;
    List<String> gateNames;
    List<String> pickerNames;
    List<Product> productList;
    List<Manufacturer>manufacturerList;
    List<Gates> gateList;
    List<GateUser> gateUserList;
    private static final int PICK_FILE_REQUEST = 1;
    Uri fileUri;
    OrderItemAdapter adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_bill_summary);
        try {
            spManufacturer = findViewById(R.id.spManufacturer);
            spProduct = findViewById(R.id.spProduct);
            txtQty = findViewById(R.id.txtQty);
            recyclerItems = findViewById(R.id.recyclerItems);
            spGate = findViewById(R.id.spGate);
            spPicker = findViewById(R.id.spPicker);
            btnAdd = findViewById(R.id.btnAdd);
            btnUploadExcel = findViewById(R.id.btnUploadExcel);
            btnSend = findViewById(R.id.btnSend);
            // 1️⃣ Layout Manager (MANDATORY)
            recyclerItems.setLayoutManager(new LinearLayoutManager(this));
            itemList = new ArrayList<>();
            adapter = new OrderItemAdapter(itemList);
            recyclerItems.setAdapter(adapter);

            spManufacturer.setOnItemClickListener((parent, view, position, id) -> {
                String selectedName = spManufacturer.getText().toString();// manuNames.get(position);
                int selectedManId = 0;
                for (Manufacturer m : manufacturerList) {
                    if (m.manufacturerName.equalsIgnoreCase(selectedName)) {
                        selectedManId = m.manufacturerId;
                        break;
                    }
                }
                if(selectedManId==0){
                    spProduct.setEnabled(false);
                    return;
                }

                filteredProducts = new ArrayList<>();
                List<Product> tempProductList = new ArrayList<>();

                for (Product p : productList) {
                    if (p.ManufacturerId == selectedManId) {
                        filteredProducts.add(p.ProductName);
                        tempProductList.add(p);
                    }
                }

                ArrayAdapter<String> prodAdapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        filteredProducts
                );
                spProduct.setAdapter(prodAdapter);
                spProduct.setEnabled(true);

                // store tempProductList globally if needed
            });
            spProduct.setOnItemClickListener((parent, view, position, id) -> {
                String selectedProduct = spProduct.getText().toString();
                int selectedProductId=0;
                for (Product p : productList) {
                    if (p.ProductName.equalsIgnoreCase(selectedProduct)) {
                        // You now have:
                        int productId = p.ProductId;
                        String zone = p.ZoneName;
                        String section = p.SectionName;
                        selectedProductId = productId;
                        break;
                    }
                }
                if(selectedProductId==0){
                    txtQty.setEnabled(false);
                } else
                    txtQty.setEnabled(true);
            });
            spGate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    int gateId = gateList.get(position).GateId;
                    pickerNames = new ArrayList<>();
                    for (GateUser gu : gateUserList) {
                        if (gu.GateID == gateId) {
                            pickerNames.add(gu.UserName);
                        }
                    }
                    if(gateId==0){
                        spPicker.setEnabled(false);
                        return;
                    }
                    
                    spPicker.setEnabled(true);
                    spPicker.setSelection(0);

                    ArrayAdapter<String> pickerAdapter = new ArrayAdapter<>(
                            getApplicationContext(),
                            android.R.layout.simple_spinner_item,
                            pickerNames
                    );

                    pickerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spPicker.setAdapter(pickerAdapter);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            btnAdd.setOnClickListener(new View.OnClickListener(){
                @Override
                public void onClick(View v) {
                    String qtyStr = txtQty.getText().toString().trim();

                    if (qtyStr.isEmpty()) {
                        Toast.makeText(UploadBillSummary.this, "Enter quantity", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    OrderItem item = new OrderItem();
                    item.manufacturerName = spManufacturer.getText().toString();
                    item.productName = spProduct.getText().toString();
                    item.quantity = Integer.parseInt(qtyStr);

                    int manId=0,proId=0;
                    for(Manufacturer m:manufacturerList){
                        if(m.manufacturerName.equalsIgnoreCase(item.manufacturerName)){
                            manId=m.manufacturerId;
                            break;
                        }
                    }
                    for(Product p:productList){
                        if(p.ProductName.equalsIgnoreCase(item.productName) && ((manId!=0 && p.ManufacturerId==manId) || manId==0)){
                            proId = p.ProductId;
                            break;
                        }
                    }
                    item.manufacturerId = manId;
                    item.productId = proId;

                    itemList.add(item);
                    adapter.notifyDataSetChanged();
                    spManufacturer.setText("");
                    spProduct.setText("");
                    txtQty.setText("");

                    spProduct.setEnabled(false);
                    txtQty.setEnabled(false);
                }
            });

            btnUploadExcel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("*/*");
                    startActivityForResult(intent, PICK_FILE_REQUEST);
                }
            });

            doInitialization();
        }
        catch (Exception ex){
            ex.printStackTrace();
            Toast.makeText(this, "Error parsing response!", Toast.LENGTH_SHORT).show();
        }
    }
    String selectedExcelName="";
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            selectedExcelName =(fileUri.getLastPathSegment());
            readExcelFile();
        }
    }
    private void readExcelFile() {
        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                OrderItem item = new OrderItem();

                item.manufacturerName = getCellValue(row.getCell(0));
                item.productName = getCellValue(row.getCell(1));
                item.quantity = parseIntSafe(getCellValue(row.getCell(2)));
                int manId=0,proId=0;

                for(Manufacturer m:manufacturerList){
                    if(m.manufacturerName.equals(item.manufacturerName)){
                        manId=m.manufacturerId;
                        break;
                    }
                }
                for(Product p:productList){
                    if(p.ProductName==item.productName && ((manId!=0 && p.ManufacturerId==manId) || manId==0)){
                        proId = p.ProductId;
                    }
                }
                item.manufacturerId = manId;
                item.productId = proId;

                // Validation
                if (item.manufacturerName.isEmpty() || item.productName.isEmpty() || item.quantity == 0)
                    continue;

                itemList.add(item);
            }
            adapter.notifyDataSetChanged();
            workbook.close();
            Toast.makeText(this, "Loaded " + itemList.size() + " rows", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error reading file", Toast.LENGTH_SHORT).show();
        }
    }
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            default:
                return "";
        }
    }
    private int parseIntSafe(String value) {
        if (value == null) return 0;

        value = value.trim();

        if (value.isEmpty()) return 0;

        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
    public void doInitialization() {
        ProgressDialog pd=new ProgressDialog(this);
        pd.setTitle("Please Wait");
        pd.setCancelable(false);
        pd.show();
        try{

            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("uid", "-");

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    APIHelper.GET_INIT_DATA,
                    jsonRequest,
                    response -> {
                        try{
                            JSONObject res = new JSONObject(response.toString());
                            JSONObject d = res.getJSONObject("d");

                            JSONArray manuArr = d.getJSONArray("Manufacturers");
                            JSONArray prodArr = d.getJSONArray("Products");
                            JSONArray gateArr = d.getJSONArray("Gates");
                            JSONArray gateUserArr = d.getJSONArray("GateUsers");

                            manufacturerList = new ArrayList<>();
                            productList = new ArrayList<>();
                            gateList = new ArrayList<>();
                            gateUserList = new ArrayList<>();

                            for (int i = 0; i < manuArr.length(); i++) {
                                JSONObject obj = manuArr.getJSONObject(i);
                                Manufacturer m = new Manufacturer();
                                m.manufacturerId = obj.getInt("ManufacturerId");
                                m.manufacturerName = obj.getString("ManufacturerName");
                                manufacturerList.add(m);
                            }
                            for (int i = 0; i < prodArr.length(); i++) {
                                JSONObject obj = prodArr.getJSONObject(i);
                                Product p = new Product();
                                p.ProductId = obj.getInt("ProductId");
                                p.ProductName = obj.getString("ProductName");
                                p.ManufacturerId = obj.getInt("ManufacturerId");
                                p.ZoneId = obj.getString("ZoneId");
                                p.SectionId = obj.getString("SectionId");
                                p.ZoneName = obj.getString("ZoneName");
                                p.SectionName = obj.getString("SectionName");
                                productList.add(p);
                            }
                            for (int i = 0; i < gateArr.length(); i++) {
                                JSONObject obj = gateArr.getJSONObject(i);
                                Gates g = new Gates();
                                g.GateId = obj.getInt("GateID");
                                g.GateName = obj.getString("GateName");
                                gateList.add(g);
                            }
                            for (int i = 0; i < gateUserArr.length(); i++) {
                                JSONObject obj = gateUserArr.getJSONObject(i);
                                GateUser gu = new GateUser();
                                gu.UserID = obj.getInt("UserID");
                                gu.UserName = obj.getString("UserName");
                                gu.GateID = obj.getInt("GateID");
                                gu.GateName = obj.getString("GateName");
                                gateUserList.add(gu);
                            }

                            manuNames = new ArrayList<>();
                            for (Manufacturer m : manufacturerList) {
                                manuNames.add(m.manufacturerName);
                            }
                            ArrayAdapter<String> manuAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, manuNames);
                            spManufacturer.setAdapter(manuAdapter);

                            gateNames = new ArrayList<>();
                            for (Gates g : gateList) {
                                gateNames.add(g.GateName);
                            }

                            ArrayAdapter<String> gateAdapter = new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    gateNames
                            );

                            gateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spGate.setAdapter(gateAdapter);


                            pd.dismiss();
                        }
                        catch (JSONException ex){
                            Log.e("Upload Bill Summary", "Volley error: " + ex.toString());
                            Toast.makeText(UploadBillSummary.this, "Login failed!", Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                        catch(Exception ex){
                            Log.e("Upload Bill Summary", "Volley error: " + ex.toString());
                            Toast.makeText(UploadBillSummary.this, "Login failed!", Toast.LENGTH_SHORT).show();
                            pd.dismiss();
                        }
                    },
                    error -> {
                    }
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }
            };
            Volley.newRequestQueue(this).add(jsonObjectRequest);
        }
        catch(JSONException ex){
            Log.e("Upload Bill Summary", "error: " + ex.toString());
            Toast.makeText(UploadBillSummary.this, "Login failed!", Toast.LENGTH_SHORT).show();
            pd.dismiss();
        }
        catch (Exception ex){
            Log.e("Upload Bill Summary", "error: " + ex.toString());
            Toast.makeText(UploadBillSummary.this, "Login failed!", Toast.LENGTH_SHORT).show();
            pd.dismiss();
        }
    }

    public void UploadData(){

    }
}