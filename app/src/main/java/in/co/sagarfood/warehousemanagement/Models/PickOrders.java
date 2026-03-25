package in.co.sagarfood.warehousemanagement.Models;

public class PickOrders {
//    "PickOrderId": 1,
//            "GateId": 2,
//            "GateName": "Gate B",
//            "PickerId": 4,
//            "PickerName": "Picker 2",
//            "DateCreated": "25-03-2026 01:31:22 AM",
//            "noOfItems": 5,
//            "totalPicked": 0
    public int PickOrderId,GateId,PickerId,noOfItems,totalPicked;
    public String GateName,PickerName,DateCreated;
    public int getPickOrderId() {
        return PickOrderId;
    }

    public void setPickOrderId(int pickOrderId) {
        PickOrderId = pickOrderId;
    }

    public int getGateId() {
        return GateId;
    }

    public void setGateId(int gateId) {
        GateId = gateId;
    }

    public int getPickerId() {
        return PickerId;
    }

    public void setPickerId(int pickerId) {
        PickerId = pickerId;
    }

    public int getNoOfItems() {
        return noOfItems;
    }

    public void setNoOfItems(int noOfItems) {
        this.noOfItems = noOfItems;
    }

    public int getTotalPicked() {
        return totalPicked;
    }

    public void setTotalPicked(int totalPicked) {
        this.totalPicked = totalPicked;
    }

    public String getGateName() {
        return GateName;
    }

    public void setGateName(String gateName) {
        GateName = gateName;
    }

    public String getPickerName() {
        return PickerName;
    }

    public void setPickerName(String pickerName) {
        PickerName = pickerName;
    }

    public String getDateCreated() {
        return DateCreated;
    }

    public void setDateCreated(String dateCreated) {
        DateCreated = dateCreated;
    }
}
