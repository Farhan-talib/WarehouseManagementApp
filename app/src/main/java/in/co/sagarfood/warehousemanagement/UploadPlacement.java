package in.co.sagarfood.warehousemanagement;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import in.co.sagarfood.warehousemanagement.Models.PlacementModel;
public class UploadPlacement extends AppCompatActivity {
    private static final int PICK_FILE_REQUEST = 1;
    Button btnSelectFile, btnUpload;
    TextView txtFileName;
    ListView listPreview;
    Uri fileUri;
    List<PlacementModel> placementList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_upload_placement);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnUpload = findViewById(R.id.btnUpload);
        txtFileName = findViewById(R.id.txtFileName);
        listPreview = findViewById(R.id.listPreview);

        btnSelectFile.setOnClickListener(v -> selectFile());
        btnUpload.setOnClickListener(v -> uploadData());
    }
    // 📂 Select Excel File
    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            txtFileName.setText(fileUri.getLastPathSegment());

            readExcelFile();
        }
    }
    // 📊 Read Excel
    private void readExcelFile() {
        placementList.clear();

        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                PlacementModel item = new PlacementModel();

                item.ManufacturerName = getCellValue(row.getCell(0));
                item.ProductName = getCellValue(row.getCell(1));
                item.Zone = getCellValue(row.getCell(2));
                item.Section = getCellValue(row.getCell(3));

                // Validation
                if (item.ProductName.isEmpty() || item.Zone.isEmpty())
                    continue;

                placementList.add(item);
            }

            workbook.close();

            showPreview();

            Toast.makeText(this,
                    "Loaded " + placementList.size() + " rows",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error reading file", Toast.LENGTH_SHORT).show();
        }
    }
    // 🔍 Preview Top 10 Rows
    private void showPreview() {
        List<String> preview = new ArrayList<>();

        for (int i = 0; i < Math.min(10, placementList.size()); i++) {
            PlacementModel p = placementList.get(i);
            preview.add(p.ManufacturerName + " | " + p.ProductName + " | " + p.Zone + "-" + p.Section);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                preview
        );

        listPreview.setAdapter(adapter);
    }

    private void uploadData() {
        try {
            if (placementList.isEmpty()) {
                Toast.makeText(this, "No data to upload", Toast.LENGTH_SHORT).show();
                return;
            }

            Gson gson = new Gson();
            String json = gson.toJson(placementList);
            //System.out.println(json);
            JSONObject reqObj = new JSONObject();
            reqObj.put("data", json);
            String url = APIHelper.UPLOAD_PLACEMENT;

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    reqObj,
                    response -> {
                        try {
                            JSONObject jsonResponse = response.getJSONObject("d");
                            boolean success = jsonResponse.getBoolean("success");
                            if(success) {
                                Toast.makeText(UploadPlacement.this, "Placement of "+jsonResponse.getInt("count")+" items saved successfully", Toast.LENGTH_SHORT).show();
                            } else{
                                Toast.makeText(UploadPlacement.this, "Placement upload failed", Toast.LENGTH_SHORT).show();
                            }
                        }
                        catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    },
                    error -> {
                        Log.e("Login", "Volley error: " + error.toString());
                        Toast.makeText(UploadPlacement.this, "Placement Upload Failed failed!", Toast.LENGTH_SHORT).show();
                        //pd.dismiss();
                    }
            ){
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }
            };
            Volley.newRequestQueue(this).add(jsonObjectRequest);
        }
        catch (JSONException ex) {
            Log.e("Upload Placement", "Volley error: " + ex.toString());
            Toast.makeText(this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
        }
        catch (Exception ex){
            Log.e("Upload Placement", "Volley error: " + ex.toString());
            Toast.makeText(this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
        }
    }

    // 🔧 Cell Reader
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
}