package in.co.sagarfood.warehousemanagement;

public class APIHelper {
    // Note: Use 10.0.2.2 to access localhost from the Android Emulator
    public static String LOGIN_URL="https://management.sagarfood.co.in/API/SuperApp.asmx/ValidateLogin";
    public static String UPLOAD_PLACEMENT="https://management.sagarfood.co.in/API/SuperApp.asmx/UploadPlacement";
    public static String GET_INIT_DATA="https://management.sagarfood.co.in/API/SuperApp.asmx/GetInitData";
    public static String UPLOAD_PICKUP_ORDER="https://management.sagarfood.co.in/API/SuperApp.asmx/SaveNewPickupOrder";
    public static String GET_ACTIVE_ORDERS="https://management.sagarfood.co.in/API/SuperApp.asmx/GetActiveOrders";
    public static String GET_ORDER_ITEMS="https://management.sagarfood.co.in/API/SuperApp.asmx/GetOrderItems";
    public static String MARK_AS_PICKED="https://management.sagarfood.co.in/API/SuperApp.asmx/GetOrderItemsMarkAsPicked";
}
