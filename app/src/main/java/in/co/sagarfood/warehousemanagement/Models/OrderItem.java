package in.co.sagarfood.warehousemanagement.Models;

public class OrderItem {
//    "PickItemId": 3,
//            "ProductId": 3,
//            "ProductName": "Chocolate",
//            "ManufacturerId": 2,
//            "ManufacturerName": "Nestle",
//            "Quantity": 20,
//            "AllocationId": 3,
//            "SectionId": 4,
//            "SectionName": "Section 1",
//            "ZoneId": 2,
//            "ZoneName": "Zone 2",
//            "CrrStatus": "PENDING"
    public int pickItemId;
    public int pickOrderId;
    public int manufacturerId;
    public int productId;
    public String manufacturerName;
    public String productName;
    public int quantity;
    public int sectionId;
    public int allocationId;
    public String sectionName;
    public int zoneId;
    public String zoneName;
    public String crrStatus;

    public int getPickItemId() {
        return pickItemId;
    }

    public int getPickOrderId() {
        return pickOrderId;
    }

    public void setPickOrderId(int pickOrderId) {
        this.pickOrderId = pickOrderId;
    }

    public void setPickItemId(int pickItemId) {
        this.pickItemId = pickItemId;
    }

    public int getManufacturerId() {
        return manufacturerId;
    }

    public void setManufacturerId(int manufacturerId) {
        this.manufacturerId = manufacturerId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public void setAllocationId(int allocationId) {
        this.allocationId = allocationId;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public int getZoneId() {
        return zoneId;
    }

    public void setZoneId(int zoneId) {
        this.zoneId = zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getCrrStatus() {
        return crrStatus;
    }

    public void setCrrStatus(String crrStatus) {
        this.crrStatus = crrStatus;
    }
}
