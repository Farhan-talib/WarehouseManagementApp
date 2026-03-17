package in.co.sagarfood.warehousemanagement.Models;

public class PlacementModel {
    public String ManufacturerName;
    public String ProductName;
    public String Zone;
    public String Section;

    public PlacementModel(){

    }

    public String getManufacturerName() {
        return ManufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.ManufacturerName = manufacturerName;
    }

    public String getProductName() {
        return ProductName;
    }

    public void setProductName(String productName) {
        this.ProductName = productName;
    }

    public String getZone() {
        return Zone;
    }

    public void setZone(String zone) {
        this.Zone = zone;
    }

    public String getSection() {
        return Section;
    }

    public void setSection(String section) {
        this.Section = section;
    }
}
